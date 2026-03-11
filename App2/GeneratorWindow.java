import javax.swing.*;
import java.awt.*;

public class GeneratorWindow extends JFrame {
    private JLabel codeLabel;
    private JLabel timerLabel;

    public GeneratorWindow() {
        setTitle("2FA Code Generator");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        codeLabel = new JLabel("------", SwingConstants.CENTER);
        codeLabel.setFont(new Font("Serif", Font.BOLD, 48));

        timerLabel = new JLabel("Refreshes in --s", SwingConstants.CENTER);
        timerLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        timerLabel.setForeground(Color.GRAY);

        add(codeLabel, BorderLayout.CENTER);
        add(timerLabel, BorderLayout.SOUTH);

        // UI timer scheduling sequence 
        startTimer();
    }

    private void startTimer() {
        Timer timer = new Timer(1000, e -> updateUI()); // update every 1s
        timer.start();
        updateUI(); // load view quickly
    }

    private void updateUI() {
        // Automatically inject current string
        codeLabel.setText(TOTPGenerator.generateCurrentTOTP());
        timerLabel.setText("Refreshes in " + TOTPGenerator.getRemainingSeconds() + "s");
    }
}
