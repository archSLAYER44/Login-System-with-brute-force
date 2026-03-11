import javax.swing.*;
import java.awt.*;

/**
 * Login Window
 * Upgraded with: accurate 15-minute lockout timer warning relying on the new AuthManager.
 */
public class LoginWindow extends JFrame {
    public LoginWindow() {
        setTitle("Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new GridBagLayout());

        AuthManager authManager = new AuthManager();

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField(15);
        
        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField(15);
        
        JButton loginBtn = new JButton("Login");
        JButton backBtn = new JButton("Back");

        loginBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            
            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check lock state (which auto-unlocks internally if 15 mins passed)
            if (authManager.isAccountLocked(user)) {
                int minsLeft = authManager.getRemainingLockMinutes(user);
                String email = authManager.getEmailByUsername(user);
                Logger.log(email != null ? email : user, "Blocked — Still Locked");
                
                String msg = "Account Locked: Brute Force Detected.\nPlease try again in " + minsLeft + " minute(s).";
                JOptionPane.showMessageDialog(this, msg, "Account Locked", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (authManager.authenticate(user, pass)) {
                authManager.resetFailedAttempts(user);
                String email = authManager.getEmailByUsername(user);
                // Open upgraded 2FA Window
                new TwoFAWindow(user, email).setVisible(true);
                this.dispose();
            } else {
                int attempts = authManager.incrementFailedAttempts(user);
                if (attempts >= 3) {
                    String email = authManager.getEmailByUsername(user);
                    Logger.log(email != null ? email : user, "Brute Force Detected (Account Locked)");
                    JOptionPane.showMessageDialog(this, 
                        "Account Locked for 15 minutes due to multiple failed attempts.", 
                        "Security Action", JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        backBtn.addActionListener(e -> {
            new HomeWindow().setVisible(true);
            this.dispose();
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        gbc.gridx = 0; gbc.gridy = 0;
        add(userLabel, gbc);
        gbc.gridx = 1;
        add(userField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        add(passLabel, gbc);
        gbc.gridx = 1;
        add(passField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        add(backBtn, gbc);
        gbc.gridx = 1;
        add(loginBtn, gbc);
    }
}
