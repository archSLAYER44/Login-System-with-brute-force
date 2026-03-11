import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * New window shown immediately after registration.
 * Displays the 2FA QR code for scanning and the 5 emergency backup codes.
 */
public class SetupCompleteWindow extends JFrame {
    
    public SetupCompleteWindow(String username, String base32Secret, String backupCodesList) {
        setTitle("Registration Successful - 2FA Setup");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayoutForSpacedLayout());

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Success Message
        JLabel successLabel = new JLabel("Account created successfully!");
        successLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        successLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(successLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // 2. Instructions
        JLabel instructLabel = new JLabel("Scan this QR code with your Authenticator App:");
        instructLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(instructLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // 3. QR Code Display
        BufferedImage qrImage = QRCodeHelper.generateQRCodeImage(username, base32Secret, 200, 200);
        if (qrImage != null) {
            JLabel qrLabel = new JLabel(new ImageIcon(qrImage));
            qrLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            centerPanel.add(qrLabel);
        } else {
            JLabel errorLabel = new JLabel("(Failed to generate QR Code image)");
            errorLabel.setForeground(Color.RED);
            errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            centerPanel.add(errorLabel);
        }
        
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Output textual secret in case user wants to manually type it
        JTextField secretField = new JTextField(base32Secret);
        secretField.setEditable(false);
        secretField.setHorizontalAlignment(JTextField.CENTER);
        secretField.setMaximumSize(new Dimension(300, 30));
        centerPanel.add(secretField);

        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // 4. Backup Codes Display
        JLabel backupLabel = new JLabel("SAVE THESE BACKUP CODES NOW:");
        backupLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        backupLabel.setForeground(Color.RED);
        backupLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(backupLabel);

        JTextArea codesArea = new JTextArea(backupCodesList.replace(',', '\n'));
        codesArea.setEditable(false);
        codesArea.setFont(new Font("Monospaced", Font.BOLD, 16));
        codesArea.setOpaque(false);
        codesArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Wrap codes in a panel to center them under the label nicely
        JPanel codesPanel = new JPanel();
        codesPanel.add(codesArea);
        centerPanel.add(codesPanel);

        add(centerPanel, BorderLayout.CENTER);

        // 5. Continue Button
        JPanel bottomPanel = new JPanel();
        JButton continueBtn = new JButton("I have saved my backup codes & scanned the QR");
        continueBtn.addActionListener(e -> {
            new HomeWindow().setVisible(true);
            this.dispose();
        });
        bottomPanel.add(continueBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    // Quick helper for layout
    private static class BorderLayoutForSpacedLayout extends BorderLayout {
        BorderLayoutForSpacedLayout() { super(10, 10); }
    }
}
