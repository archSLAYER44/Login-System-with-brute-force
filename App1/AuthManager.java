import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.SecureRandom;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Core authentication engine — fully upgraded.
 * Changes from original:
 *   - BCrypt replaces SHA-256 for password hashing (includes automatic salting)
 *   - Per-user TOTP secrets (Base32) generated at registration
 *   - 5 one-time backup codes generated at registration
 *   - Timed lockout: accounts auto-unlock after 15 minutes
 */
public class AuthManager extends BaseAuth {

    // Lock duration in milliseconds (15 minutes)
    private static final long LOCK_DURATION_MS = 15 * 60 * 1000;

    // ========================
    //  PASSWORD HASHING (BCrypt)
    // ========================

    /**
     * Hashes a password using BCrypt with automatic random salt.
     * BCrypt is much safer than SHA-256 because:
     *   1. It includes a random salt automatically (prevents rainbow table attacks)
     *   2. It's intentionally slow (makes brute-force very expensive)
     */
    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12)); // 12 = cost factor
    }

    /**
     * Checks if a plaintext password matches a BCrypt hash.
     */
    public static boolean checkPassword(String password, String storedHash) {
        return BCrypt.checkpw(password, storedHash);
    }

    // ========================
    //  BACKUP CODES
    // ========================

    /**
     * Generates 5 random 8-character alphanumeric backup codes.
     * These are one-time use codes in case the user loses their authenticator.
     * Returned as a comma-separated string for storage.
     */
    public static String generateBackupCodes() {
        SecureRandom random = new SecureRandom();
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // no I/1/O/0 to avoid confusion
        StringBuilder codes = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            if (i > 0) codes.append(",");
            StringBuilder code = new StringBuilder();
            for (int j = 0; j < 8; j++) {
                code.append(chars.charAt(random.nextInt(chars.length())));
            }
            codes.append(code.toString());
        }
        return codes.toString();
    }

    // ========================
    //  USER EXISTENCE CHECK
    // ========================

    /** Check if email or username is already taken */
    public boolean checkUserExists(String email, String username) {
        String query = "SELECT id FROM users WHERE email = ? OR username = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, email);
            pstmt.setString(2, username);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return true; // fail-safe: assume exists if DB error
    }

    // ========================
    //  REGISTRATION
    // ========================

    /**
     * Registers a new user with BCrypt-hashed password, unique TOTP secret, and backup codes.
     * Returns a String array: [0] = totpSecret, [1] = backupCodes, or null if failed.
     */
    public String[] registerUser(String email, String username, String password) {
        if (checkUserExists(email, username)) return null;

        String totpSecret = TOTPHelper.generateSecret();
        String backupCodes = generateBackupCodes();

        String query = "INSERT INTO users (email, username, password_hash, totp_secret, backup_codes) " +
                       "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, email);
            pstmt.setString(2, username);
            pstmt.setString(3, hashPassword(password));
            pstmt.setString(4, totpSecret);
            pstmt.setString(5, backupCodes);
            pstmt.executeUpdate();
            return new String[]{ totpSecret, backupCodes };
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // ========================
    //  AUTHENTICATION
    // ========================

    /** Resolves email associated with a username */
    public String getEmailByUsername(String username) {
        String query = "SELECT email FROM users WHERE username = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("email");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Authenticates username + password using BCrypt comparison.
     * Overrides the abstract method from BaseAuth.
     */
    @Override
    public boolean authenticate(String username, String password) {
        String query = "SELECT password_hash FROM users WHERE username = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                // BCrypt.checkpw handles salt extraction and comparison automatically
                return checkPassword(password, storedHash);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ========================
    //  TOTP SECRET LOOKUP
    // ========================

    /** Retrieves the Base32 TOTP secret for a specific user */
    public String getTotpSecret(String username) {
        String query = "SELECT totp_secret FROM users WHERE username = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("totp_secret");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ========================
    //  BACKUP CODE MANAGEMENT
    // ========================

    /** Retrieves the remaining backup codes for a user */
    public String getBackupCodes(String username) {
        String query = "SELECT backup_codes FROM users WHERE username = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("backup_codes");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Tries to use a backup code. If the code matches one of the user's codes,
     * removes it (one-time use) and returns true.
     */
    public boolean useBackupCode(String username, String code) {
        String storedCodes = getBackupCodes(username);
        if (storedCodes == null || storedCodes.isEmpty()) return false;

        String[] codes = storedCodes.split(",");
        StringBuilder remaining = new StringBuilder();
        boolean found = false;

        for (String c : codes) {
            if (!found && c.trim().equalsIgnoreCase(code.trim())) {
                found = true; // consume this code (don't add it back)
            } else {
                if (remaining.length() > 0) remaining.append(",");
                remaining.append(c.trim());
            }
        }

        if (found) {
            // Update DB with remaining codes
            String query = "UPDATE users SET backup_codes = ? WHERE username = ?";
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, remaining.toString());
                pstmt.setString(2, username);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return found;
    }

    // ========================
    //  BRUTE-FORCE PROTECTION (with timed lockout)
    // ========================

    /**
     * Checks if account is locked. Now supports auto-unlock after 15 minutes.
     * If lock_time + 15 minutes has passed, automatically unlocks the account.
     */
    public boolean isAccountLocked(String username) {
        String query = "SELECT locked, lock_time FROM failed_attempts WHERE username = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                boolean locked = rs.getBoolean("locked");
                long lockTime = rs.getLong("lock_time");

                if (locked && lockTime > 0) {
                    long elapsed = System.currentTimeMillis() - lockTime;
                    if (elapsed >= LOCK_DURATION_MS) {
                        // Auto-unlock: 15 minutes have passed
                        resetFailedAttempts(username);
                        return false;
                    }
                    return true; // still locked
                }
                return locked;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Returns the remaining lockout time in minutes, or 0 if not locked.
     */
    public int getRemainingLockMinutes(String username) {
        String query = "SELECT lock_time FROM failed_attempts WHERE username = ? AND locked = 1";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                long lockTime = rs.getLong("lock_time");
                long elapsed = System.currentTimeMillis() - lockTime;
                long remaining = LOCK_DURATION_MS - elapsed;
                if (remaining > 0) {
                    return (int) Math.ceil(remaining / 60000.0);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Increments failed login attempts. Locks account after 3 failures
     * and records the lock timestamp for the 15-minute timer.
     */
    public int incrementFailedAttempts(String username) {
        String checkQuery = "SELECT attempts FROM failed_attempts WHERE username = ?";
        int attempts = 1;
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                attempts = rs.getInt("attempts") + 1;
                boolean shouldLock = attempts >= 3;
                String updateQuery = "UPDATE failed_attempts SET attempts = ?, locked = ?, lock_time = ? WHERE username = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                    updateStmt.setInt(1, attempts);
                    updateStmt.setBoolean(2, shouldLock);
                    // Record the current timestamp when locking
                    updateStmt.setLong(3, shouldLock ? System.currentTimeMillis() : 0);
                    updateStmt.setString(4, username);
                    updateStmt.executeUpdate();
                }
            } else {
                String insertQuery = "INSERT INTO failed_attempts (username, attempts, locked, lock_time) VALUES (?, 1, 0, 0)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                    insertStmt.setString(1, username);
                    insertStmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attempts;
    }

    /** Clears failed attempts and lockout state upon successful login */
    public void resetFailedAttempts(String username) {
        String query = "UPDATE failed_attempts SET attempts = 0, locked = 0, lock_time = 0 WHERE username = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
