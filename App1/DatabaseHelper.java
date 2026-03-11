import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Handles connection to SQLite database and table initialization
public class DatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:app1.db";

    // Returns a connection to the database
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // Creates the needed tables if they don't already exist
    public static void initializeDatabase() {
        String usersTable = "CREATE TABLE IF NOT EXISTS users (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "email TEXT UNIQUE," +
                            "username TEXT UNIQUE," +
                            "password_hash TEXT" +
                            ");";

        String logsTable = "CREATE TABLE IF NOT EXISTS login_logs (" +
                           "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                           "email TEXT," +
                           "status TEXT," +
                           "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP" +
                           ");";

        String failedAttemptsTable = "CREATE TABLE IF NOT EXISTS failed_attempts (" +
                                     "username TEXT PRIMARY KEY," +
                                     "attempts INTEGER DEFAULT 0," +
                                     "locked BOOLEAN DEFAULT 0" +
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
