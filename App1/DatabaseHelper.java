import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles connection to SQLite database and table initialization.
 * Updated: added totp_secret + backup_codes to users, lock_time to failed_attempts.
 */
public class DatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:app1.db";

    // Returns a new connection to the SQLite database file
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // Creates all needed tables if they don't already exist
    public static void initializeDatabase() {
        // Users table now stores each user's unique TOTP secret and backup codes
        String usersTable = "CREATE TABLE IF NOT EXISTS users (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "email TEXT UNIQUE," +
                            "username TEXT UNIQUE," +
                            "password_hash TEXT," +
                            "totp_secret TEXT," +
                            "backup_codes TEXT" +
                            ");";

        // Login logs for audit trail
        String logsTable = "CREATE TABLE IF NOT EXISTS login_logs (" +
                           "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                           "email TEXT," +
                           "status TEXT," +
                           "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP" +
                           ");";

        // Failed attempts table now has lock_time to support timed lockouts (15 min)
        String failedAttemptsTable = "CREATE TABLE IF NOT EXISTS failed_attempts (" +
                                     "username TEXT PRIMARY KEY," +
                                     "attempts INTEGER DEFAULT 0," +
                                     "locked BOOLEAN DEFAULT 0," +
                                     "lock_time BIGINT DEFAULT 0" +
                                     ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(usersTable);
            stmt.execute(logsTable);
            stmt.execute(failedAttemptsTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
