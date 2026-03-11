import java.util.UUID;

/**
 * Model representing a single TOTP account inside the Authenticator app.
 * E.g., GitHub, AWS, or our Custom Login System.
 */
public class Account {
    private String id;          // Unique ID for the account (UUID)
    private String issuer;      // Service name (e.g., "GitHub")
    private String accountName; // User's identifier (e.g., "user@email.com")
    private String secret;      // The Base32-encoded TOTP secret

    public Account(String issuer, String accountName, String secret) {
        this.id = UUID.randomUUID().toString();
        this.issuer = issuer;
        this.accountName = accountName;
        this.secret = secret;
    }
    
    // Constructor used when loading from JSON
    public Account(String id, String issuer, String accountName, String secret) {
        this.id = id;
        this.issuer = issuer;
        this.accountName = accountName;
        this.secret = secret;
    }

    public String getId() { return id; }
    public String getIssuer() { return issuer; }
    public String getAccountName() { return accountName; }
    public String getSecret() { return secret; }
    
    // Helps with manual JSON serialization to avoid adding extra libraries
    public String toJson() {
        // Escape quotes just in case
        String escIssuer = issuer.replace("\"", "\\\"");
        String escName = accountName.replace("\"", "\\\"");
        String escSecret = secret.replace("\"", "\\\"");
        return String.format("{\"id\":\"%s\",\"issuer\":\"%s\",\"accountName\":\"%s\",\"secret\":\"%s\"}", 
            id, escIssuer, escName, escSecret);
    }
    
    @Override
    public String toString() {
        return issuer + " (" + accountName + ")";
    }
}
