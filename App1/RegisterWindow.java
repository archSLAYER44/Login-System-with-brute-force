import javax.swing.*;
import java.awt.*;

// Create accounts safely 
public class RegisterWindow extends JFrame {
    public RegisterWindow() {
        setTitle("Register");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centered dynamically 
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
            String email = emailField.getText();
            String user = userField.getText();
            String pass = new String(passField.getPassword());
            
            if (email.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (authManager.checkUserExists(email, user)) {
                JOptionPane.showMessageDialog(this, "Email or Username already taken", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                if (authManager.registerUser(email, user, pass)) {
                    JOptionPane.showMessageDialog(this, "Registration Successful", "Success", JOptionPane.INFORMATION_MESSAGE);
                    new HomeWindow().setVisible(true);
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
