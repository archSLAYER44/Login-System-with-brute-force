import javax.swing.*;
import java.awt.*;

public class TwoFAWindow extends JFrame {
    public TwoFAWindow(String username, String email) {
        setTitle("2FA Verification");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        JLabel label = new JLabel("Enter 6-digit 2FA code:");
        JTextField codeField = new JTextField(10);
        JButton verifyBtn = new JButton("Verify");
        JButton backBtn = new JButton("Back");

        verifyBtn.addActionListener(e -> {
            String code = codeField.getText().trim();
            if (code.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Code cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (TOTPHelper.verifyCode(code)) {
                Logger.log(email, "Login Successful");
                new DashboardWindow(username).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid 2FA Code", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        backBtn.addActionListener(e -> {
            new HomeWindow().setVisible(true); // Sending back to Home on back
            this.dispose();
        });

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
    }
}
