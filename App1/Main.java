public class Main {
    public static void main(String[] args) {
        // Initialize SQLite schemas
        DatabaseHelper.initializeDatabase();

        // Launch app
        javax.swing.SwingUtilities.invokeLater(() -> {
            new HomeWindow().setVisible(true);
        });
    }
}
