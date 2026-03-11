import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import org.apache.commons.codec.binary.Base32;

/**
 * Window for adding new 2FA accounts.
 * Supports pasting an otpauth:// URI (like from a QR code) or manual entry.
 */
public class AddAccountWindow extends JFrame {
    
    private final AccountStore store;
    private final GeneratorWindow parent;

    public AddAccountWindow(AccountStore store, GeneratorWindow parent) {
        this.store = store;
        this.parent = parent;

        setTitle("Add New Account");
        setSize(400, 350);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Paste URI", createUriPanel());
        tabbedPane.addTab("Manual Entry", createManualPanel());

        add(tabbedPane);
    }

    /**
     * Panel for pasting an otpauth:// URI.
     * Example: otpauth://totp/GitHub:user?secret=JBSWY3DPEHPK3PXP&issuer=GitHub
     */
    private JPanel createUriPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel label = new JLabel("<html>Paste a TOTP URI here:<br/><small>(e.g., otpauth://totp/Issuer:user?secret=XYZ)</small></html>");
        JTextArea uriArea = new JTextArea(4, 20);
        uriArea.setLineWrap(true);
        JScrollPane scroll = new JScrollPane(uriArea);

        JButton addBtn = new JButton("Add Account");
        addBtn.addActionListener(e -> {
            String uriStr = uriArea.getText().trim();
            if (uriStr.isEmpty()) return;

            Account acc = parseOtpAuthUri(uriStr);
            if (acc != null) {
                store.addAccount(acc);
                parent.refreshAccounts();
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid URI format or missing secret code.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(label, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(addBtn, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Panel for manually typing in the Issuer, Username, and Secret Key.
     */
    private JPanel createManualPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField issuerField = new JTextField(15);
        JTextField nameField = new JTextField(15);
        JTextField secretField = new JTextField(15);
        JButton addBtn = new JButton("Add Account");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Issuer (e.g., GitHub):"), gbc);
        gbc.gridx = 1; panel.add(issuerField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Account Name:"), gbc);
        gbc.gridx = 1; panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Secret Key (Base32):"), gbc);
        gbc.gridx = 1; panel.add(secretField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        panel.add(addBtn, gbc);

        addBtn.addActionListener(e -> {
            String issuer = issuerField.getText().trim();
            String name = nameField.getText().trim();
            String secret = secretField.getText().trim().toUpperCase().replace(" ", "");

            if (issuer.isEmpty() || name.isEmpty() || secret.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Test if Base32 valid
            if (!isValidBase32(secret)) {
                JOptionPane.showMessageDialog(this, "Invalid Base32 Secret Key.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            store.addAccount(new Account(issuer, name, secret));
            parent.refreshAccounts();
            this.dispose();
        });

        return panel;
    }

    /**
     * Manually parses an otpauth URI. Very crude but effective for standard formats.
     */
    private Account parseOtpAuthUri(String uriString) {
        try {
            URI uri = new URI(uriString);
            if (!"otpauth".equalsIgnoreCase(uri.getScheme()) || !"totp".equalsIgnoreCase(uri.getAuthority())) {
                return null;
            }

            // Path looks like /Issuer:username
            String path = uri.getPath();
            if (path.startsWith("/")) path = path.substring(1);
            path = URLDecoder.decode(path, "UTF-8");

            String issuer = "Unknown";
            String accountName = path;

            if (path.contains(":")) {
                String[] parts = path.split(":", 2);
                issuer = parts[0];
                accountName = parts[1];
            }

            // Extract secret from query ?secret=XXX&issuer=YYY
            String query = uri.getQuery();
            if (query == null) return null;

            String secret = null;
            for (String param : query.split("&")) {
                String[] pair = param.split("=");
                if (pair.length == 2 && "secret".equalsIgnoreCase(pair[0])) {
                    secret = pair[1].toUpperCase().replace(" ", "");
                } else if (pair.length == 2 && "issuer".equalsIgnoreCase(pair[0])) {
                    issuer = URLDecoder.decode(pair[1], "UTF-8");
                }
            }

            if (secret == null || !isValidBase32(secret)) return null;

            return new Account(issuer, accountName, secret);

        } catch (URISyntaxException | UnsupportedEncodingException e) {
            e.printStackTrace();
            return null;
        }
    }

    private boolean isValidBase32(String secret) {
        Base32 base32 = new Base32();
        return base32.isInAlphabet(secret);
    }
}
