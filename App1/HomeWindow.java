import javax.swing.*;
import java.awt.*;

// Entry screen for end user interactions
public class HomeWindow extends JFrame {
    public HomeWindow() {
        setTitle("Login System");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centered dynamically 
        setLayout(new GridBagLayout());

        JButton registerButton = new JButton("Register");
        JButton loginButton = new JButton("Login");
        JButton exitButton = new JButton("Exit");

        // UI events bindings
        registerButton.addActionListener(e -> {
            new RegisterWindow().setVisible(true);
            this.dispose();
        });

        loginButton.addActionListener(e -> {
            new LoginWindow().setVisible(true);
            this.dispose();
        });

        exitButton.addActionListener(e -> System.exit(0));

        // Format
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(registerButton, gbc);

        gbc.gridy = 1;
        add(loginButton, gbc);

        gbc.gridy = 2;
        add(exitButton, gbc);
    }
}
