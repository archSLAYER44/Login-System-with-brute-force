import javax.swing.*;
import java.awt.*;

/**
 * 2FA Challenge Window
 * Upgraded to lookup the specific user's TOTP secret to verify against,
 * and added an emergency "Use Backup Code" workflow.
 */
public class TwoFAWindow extends JFrame {
    
    // Store user info
    private final String username;
    private final String email;
    private final AuthManager authManager;

    public TwoFAWindow(String username, String email) {
        this.username = username;
        this.email = email;
        this.authManager = new AuthManager();

        setTitle("2FA Verification");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        JLabel label = new JLabel("Enter 6-digit Authenticator Code:");
        JTextField codeField = new JTextField(10);
        
        JButton verifyBtn = new JButton("Verify Code");
        JButton backupBtn = new JButton("Use Backup Code Instead");
        JButton backBtn = new JButton("Cancel");

        verifyBtn.addActionListener(e -> verifyTotp(codeField.getText().trim()));
        backupBtn.addActionListener(e -> promptBackupCode());
        backBtn.addActionListener(e -> goHome());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(label, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        add(codeField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 1;
        add(backBtn, gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        add(verifyBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        add(backupBtn, gbc);
    }

    private void verifyTotp(String code) {
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Code cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // LOOKUP PER-USER SECRET
        String userTotpSecret = authManager.getTotpSecret(username);
        if (userTotpSecret == null) {
            JOptionPane.showMessageDialog(this, "Error finding 2FA configuration for this user.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate using the user's specific secret
        if (TOTPHelper.verifyCode(userTotpSecret, code)) {
            success();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Authenticator Code", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void promptBackupCode() {
        String backupCode = JOptionPane.showInputDialog(this, 
            "Enter one of your 8-character emergency backup codes:\n(Note: This will consume the code)", 
            "Use Backup Code", JOptionPane.PLAIN_MESSAGE);

        if (backupCode != null && !backupCode.trim().isEmpty()) {
            if (authManager.useBackupCode(username, backupCode)) {
                success();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid or already-used Backup Code.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void success() {
        Logger.log(email, "Login Successful (2FA Passed)");
        new DashboardWindow(username).setVisible(true);
        this.dispose();
    }

    private void goHome() {
        new HomeWindow().setVisible(true);
        this.dispose();
    }
}
