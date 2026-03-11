import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// Handles logical auth flows, password manipulation and related DB queries
public class AuthManager extends BaseAuth {

    // Hashes password using SHA-256
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // Check if email or username is already taken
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
        return true; // fail-safe if db error
    }

    // Registers a local account securely
    public boolean registerUser(String email, String username, String password) {
        if (checkUserExists(email, username)) return false;

        String query = "INSERT INTO users (email, username, password_hash) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
             
            pstmt.setString(1, email);
            pstmt.setString(2, username);
            pstmt.setString(3, hashPassword(password));
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Resolves email associated with a username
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

    // Implements verification logic using securely hashed data
    @Override
    public boolean authenticate(String username, String password) {
        String query = "SELECT password_hash FROM users WHERE username = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
             
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                return storedHash.equals(hashPassword(password));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Checks lockout flag from DB
    public boolean isAccountLocked(String username) {
        String query = "SELECT locked FROM failed_attempts WHERE username = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
             
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getBoolean("locked");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Applies brute force protection
    public int incrementFailedAttempts(String username) {
        String checkQuery = "SELECT attempts FROM failed_attempts WHERE username = ?";
        int attempts = 1;
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
             
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                attempts = rs.getInt("attempts");
                attempts++;
                String updateQuery = "UPDATE failed_attempts SET attempts = ?, locked = ? WHERE username = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                    updateStmt.setInt(1, attempts);
                    updateStmt.setBoolean(2, attempts >= 3); // lock logic
                    updateStmt.setString(3, username);
                    updateStmt.executeUpdate();
                }
            } else {
                String insertQuery = "INSERT INTO failed_attempts (username, attempts, locked) VALUES (?, 1, 0)";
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

    // Clear failed state upon successful primary auth
    public void resetFailedAttempts(String username) {
        String query = "UPDATE failed_attempts SET attempts = 0, locked = 0 WHERE username = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
             
            pstmt.setString(1, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
