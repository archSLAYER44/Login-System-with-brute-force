import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardWindow extends JFrame {
    public DashboardWindow(String username) {
        setTitle("Dashboard — Welcome " + username);
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Create Table Model
        DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Email", "Status", "Timestamp"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only
            }
        };

        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Load data from db
        loadLogs(tableModel);

        JPanel bottomPanel = new JPanel();
        JButton logoutBtn = new JButton("Logout");
        bottomPanel.add(logoutBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        logoutBtn.addActionListener(e -> {
            new HomeWindow().setVisible(true);
            this.dispose();
        });
    }

    private void loadLogs(DefaultTableModel model) {
        String query = "SELECT email, status, timestamp FROM login_logs ORDER BY timestamp DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {
             
            while (rs.next()) {
                String email = rs.getString("email");
                String status = rs.getString("status");
                String timestamp = rs.getString("timestamp");
                model.addRow(new Object[]{email, status, timestamp});
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load logs from database.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
