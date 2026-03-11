import javax.swing.*;
import java.awt.*;

/**
 * Registration Window
 * Upgraded with: Password strength validation and routing to SetupCompleteWindow 
 * to show the TOTP QR code and backup codes on successful registration.
 */
public class RegisterWindow extends JFrame {
    public RegisterWindow() {
        setTitle("Register");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new GridBagLayout());

        AuthManager authManager = new AuthManager();

        JLabel emailLabel = new JLabel("Email:");
        JTextField emailField = new JTextField(15);
        
        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField(15);
        
        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField(15);
        
        JButton submitBtn = new JButton("Submit");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> {
            String email = emailField.getText().trim();
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            
            if (email.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // NEW: Password strength validation
            String passError = PasswordValidator.validate(pass);
            if (passError != null) {
                JOptionPane.showMessageDialog(this, passError, "Weak Password", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (authManager.checkUserExists(email, user)) {
                JOptionPane.showMessageDialog(this, "Email or Username already taken", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                // Register and get the generated TOTP secret & backup codes
                String[] secrets = authManager.registerUser(email, user, pass);
                if (secrets != null) {
                    String base32Secret = secrets[0];
                    String backupCodes = secrets[1];
                    
                    // Show the setup completion window with QR code instead of going straight home
                    new SetupCompleteWindow(user, base32Secret, backupCodes).setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "A database error occurred", "Error", JOptionPane.ERROR_MESSAGE);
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
        add(emailLabel, gbc);
        gbc.gridx = 1;
        add(emailField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        add(userLabel, gbc);
        gbc.gridx = 1;
        add(userField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        add(passLabel, gbc);
        gbc.gridx = 1;
        add(passField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        add(backBtn, gbc);
        gbc.gridx = 1;
        add(submitBtn, gbc);
    }
}
