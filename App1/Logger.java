import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

// Manages appending logs appropriately into sqlite
public class Logger {
    public static void log(String email, String status) {
        String query = "INSERT INTO login_logs (email, status) VALUES (?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
             
            pstmt.setString(1, email);
            pstmt.setString(2, status);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
