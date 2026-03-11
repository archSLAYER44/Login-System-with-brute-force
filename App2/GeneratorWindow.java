import javax.swing.*;
import java.awt.*;

/**
 * Main Authenticator Window
 * Upgraded to show a scrollable list of all saved 2FA accounts.
 * Each account shows its own live, dynamically updating 6-digit code.
 */
public class GeneratorWindow extends JFrame {
    
    private final AccountStore store;
    private JPanel accountsContainer;
    private JLabel timerLabel;
    private Timer refreshTimer;

    public GeneratorWindow() {
        this.store = new AccountStore();

        setTitle("2FA Authenticator");
        setSize(450, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Top Bar (Add Account) ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("Authenticator");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JButton addBtn = new JButton("+ Add Account");
        addBtn.addActionListener(e -> new AddAccountWindow(store, this).setVisible(true));
        topPanel.add(addBtn, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);

        // --- Center (Scrollable Account List) ---
        accountsContainer = new JPanel();
        accountsContainer.setLayout(new BoxLayout(accountsContainer, BoxLayout.Y_AXIS));
        
        JScrollPane scrollPane = new JScrollPane(accountsContainer);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // --- Bottom Bar (Global Timer) ---
        timerLabel = new JLabel("Refreshes in --s", SwingConstants.CENTER);
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        timerLabel.setForeground(Color.GRAY);
        timerLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(timerLabel, BorderLayout.SOUTH);

        refreshAccounts();
        startTimer();
    }

    /**
     * Clears and redraws the list of accounts. Called when accounts are added/deleted.
     */
    public void refreshAccounts() {
        accountsContainer.removeAll();
        
        if (store.getAccounts().isEmpty()) {
            JLabel emptyLabel = new JLabel("No accounts. Click '+ Add Account' above.");
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
            accountsContainer.add(emptyLabel);
        } else {
            for (Account acc : store.getAccounts()) {
                accountsContainer.add(createAccountCard(acc));
            }
        }
        
        accountsContainer.revalidate();
        accountsContainer.repaint();
        updateCodes(); // Immediately generate codes for the new UI elements
    }

    /**
     * Creates a UI "card" panel for a single account showing Issuer, Name, Code, and Delete button.
     */
    private JPanel createAccountCard(Account acc) {
        JPanel card = new JPanel(new BorderLayout(10, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(5, 10, 5, 10),
            BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), acc.getIssuer())
        ));
        card.setMaximumSize(new Dimension(800, 100)); // stop absolute vertical stretching

        // Labels
        JPanel leftPanel = new JPanel(new GridLayout(2, 1));
        JLabel nameLabel = new JLabel(acc.getAccountName());
        nameLabel.setForeground(Color.DARK_GRAY);
        
        // Code specific label — we use a client property to find it easily during updates
        JLabel codeLabel = new JLabel("------");
        codeLabel.setFont(new Font("Monospaced", Font.BOLD, 32));
        codeLabel.setForeground(Color.BLUE);
        codeLabel.putClientProperty("accountId", acc.getId());
        codeLabel.putClientProperty("accountSecret", acc.getSecret());
        
        leftPanel.add(nameLabel);
        leftPanel.add(codeLabel);
        card.add(leftPanel, BorderLayout.CENTER);

        // Delete Button
        JButton delBtn = new JButton("🗑");
        delBtn.setToolTipText("Remove Account");
        delBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Remove " + acc.getIssuer() + "?\nThis will NOT disable 2FA on the remote server.", 
                "Confirm Remove", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                store.removeAccount(acc.getId());
                refreshAccounts();
            }
        });
        
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.add(delBtn);
        card.add(rightPanel, BorderLayout.EAST);

        return card;
    }

    /**
     * Starts the 1-second background tick
     */
    private void startTimer() {
        if (refreshTimer != null) refreshTimer.stop();
        refreshTimer = new Timer(1000, e -> updateCodes());
        refreshTimer.start();
        updateCodes();
    }

    /**
     * Iterates over the UI and updates all TOTP codes and the global countdown timer.
     */
    private void updateCodes() {
        int secondsLeft = TOTPGenerator.getRemainingSeconds();
        timerLabel.setText("All codes refresh in " + secondsLeft + "s");
        
        // If getting close to refresh, turn red to warn user
        if (secondsLeft <= 5) {
            timerLabel.setForeground(Color.RED);
            timerLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        } else {
            timerLabel.setForeground(Color.GRAY);
            timerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        }

        // Find all codeLabels inside the cards and update them
        for (Component comp : accountsContainer.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel card = (JPanel) comp;
                updateLabelsInCard(card);
            }
        }
    }

    /**
     * Recursive scan to find JLabels with our special client properties
     */
    private void updateLabelsInCard(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JLabel) {
                JLabel lbl = (JLabel) c;
                if (lbl.getClientProperty("accountSecret") != null) {
                    String secret = (String) lbl.getClientProperty("accountSecret");
                    String currentTotp = TOTPGenerator.generateCurrentTOTP(secret);
                    
                    // Format code "123456" -> "123 456" for readability
                    if (currentTotp.length() == 6) {
                        currentTotp = currentTotp.substring(0,3) + " " + currentTotp.substring(3);
                    }
                    lbl.setText(currentTotp);
                }
            } else if (c instanceof Container) {
                updateLabelsInCard((Container) c);
            }
        }
    }
}
