package gui;

import java.awt.*;
import javax.swing.*;

/**
 * AdminLogin - Premium admin login screen
 */
public class AdminLogin extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton backButton;

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    public AdminLogin() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Admin Login");
        setSize(450, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        ThemeManager.styleFrame(this);

        // ── Gradient Header ──
        JPanel headerPanel = ThemeManager.createHeaderPanel("Admin Login", "Authorized Personnel Only");
        add(headerPanel, BorderLayout.NORTH);

        // ── Form Card ──
        ThemeManager.RoundedPanel cardPanel = ThemeManager.createCardPanel();
        cardPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Warning label
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        JLabel warningLabel = ThemeManager.createLabel("Only administrators can access this panel");
        warningLabel.setForeground(ThemeManager.GOLD);
        warningLabel.setFont(ThemeManager.SMALL_FONT);
        warningLabel.setHorizontalAlignment(SwingConstants.CENTER);
        cardPanel.add(warningLabel, gbc);

        // Username
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.gridx = 0;
        JLabel userLabel = ThemeManager.createLabel("Username:");
        userLabel.setForeground(ThemeManager.TEXT_GRAY);
        cardPanel.add(userLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        usernameField = ThemeManager.createTextField(15);
        cardPanel.add(usernameField, gbc);

        // Password
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel passLabel = ThemeManager.createLabel("Password:");
        passLabel.setForeground(ThemeManager.TEXT_GRAY);
        cardPanel.add(passLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        passwordField = ThemeManager.createPasswordField(15);
        cardPanel.add(passwordField, gbc);

        // Login Button
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(22, 10, 6, 10);
        loginButton = ThemeManager.createPrimaryButton("Login as Admin");
        loginButton.setPreferredSize(new Dimension(300, 48));
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrap.setOpaque(false);
        btnWrap.add(loginButton);
        cardPanel.add(btnWrap, gbc);

        // Back Button
        gbc.gridy = 4;
        gbc.insets = new Insets(4, 10, 10, 10);
        backButton = ThemeManager.createFlatButton("Back to Player Login");
        backButton.setPreferredSize(new Dimension(300, 42));
        JPanel backWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        backWrap.setOpaque(false);
        backWrap.add(backButton);
        cardPanel.add(backWrap, gbc);

        // Center wrapper
        JPanel centerPanel = new JPanel(new GridBagLayout());
        ThemeManager.stylePanel(centerPanel);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));
        centerPanel.add(cardPanel);
        add(centerPanel, BorderLayout.CENTER);

        // Events
        loginButton.addActionListener(e -> attemptLogin());
        backButton.addActionListener(e -> backToPlayerLogin());
        passwordField.addActionListener(e -> attemptLogin());
        usernameField.addActionListener(e -> passwordField.requestFocus());
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both username and password!",
                    "Missing Credentials", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (username.equals(ADMIN_USERNAME) && password.equals(ADMIN_PASSWORD)) {
            JOptionPane.showMessageDialog(this,
                    "Welcome, Admin! Access granted.",
                    "Login Successful", JOptionPane.INFORMATION_MESSAGE);
            new Dashboard().setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid admin credentials!\nOnly administrators can access this panel.",
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }

    private void backToPlayerLogin() {
        new Login().setVisible(true);
        dispose();
    }
}
