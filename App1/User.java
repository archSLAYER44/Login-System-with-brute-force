/**
 * Model class representing a user account.
 * Updated: added totpSecret and backupCodes fields for per-user 2FA.
 */
public class User {
    private int id;
    private String email;
    private String username;
    private String passwordHash;
    private String totpSecret;    // Base32-encoded TOTP secret unique to this user
    private String backupCodes;   // Comma-separated one-time backup codes

    // Default constructor
    public User() {}

    // Full constructor
    public User(int id, String email, String username, String passwordHash,
                String totpSecret, String backupCodes) {
        this.id = id;
        this.email = email;
        this.username = username;
        this.passwordHash = passwordHash;
        this.totpSecret = totpSecret;
        this.backupCodes = backupCodes;
    }

    // --- Getters and Setters (Encapsulation) ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getTotpSecret() { return totpSecret; }
    public void setTotpSecret(String totpSecret) { this.totpSecret = totpSecret; }

    public String getBackupCodes() { return backupCodes; }
    public void setBackupCodes(String backupCodes) { this.backupCodes = backupCodes; }
}
