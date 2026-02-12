package gui;

import database.DBFetch;
import java.awt.*;
import javax.swing.*;

/**
 * Login - Premium login/registration screen
 */
public class Login extends JFrame {
    private JTextField nameField;
    private JTextField competitorIdField;
    private JTextField countryField;
    private JComboBox<String> levelCombo;
    private JButton loginButton;

    public Login() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Quiz Game - Login / Register");
        setSize(480, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        ThemeManager.styleFrame(this);

        // ── Gradient Header ──
        JPanel headerPanel = ThemeManager.createHeaderPanel("Quiz Game", "Login or Register to Play");
        add(headerPanel, BorderLayout.NORTH);

        // ── Form Card ──
        ThemeManager.RoundedPanel cardPanel = ThemeManager.createCardPanel();
        cardPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Competitor ID
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        JLabel idLabel = ThemeManager.createLabel("Competitor ID:");
        idLabel.setForeground(ThemeManager.TEXT_GRAY);
        cardPanel.add(idLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        competitorIdField = ThemeManager.createTextField(15);
        cardPanel.add(competitorIdField, gbc);

        // Name
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel nameLabel = ThemeManager.createLabel("Name:");
        nameLabel.setForeground(ThemeManager.TEXT_GRAY);
        cardPanel.add(nameLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        nameField = ThemeManager.createTextField(15);
        cardPanel.add(nameField, gbc);

        // Country
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        JLabel countryLabel = ThemeManager.createLabel("Country:");
        countryLabel.setForeground(ThemeManager.TEXT_GRAY);
        cardPanel.add(countryLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        countryField = ThemeManager.createTextField(15);
        cardPanel.add(countryField, gbc);

        // Level
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        JLabel levelLabel = ThemeManager.createLabel("Level:");
        levelLabel.setForeground(ThemeManager.TEXT_GRAY);
        cardPanel.add(levelLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        levelCombo = ThemeManager.createComboBox(new String[] { "Beginner", "Intermediate", "Expert" });
        cardPanel.add(levelCombo, gbc);

        // Login Button
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(22, 10, 8, 10);
        loginButton = ThemeManager.createPrimaryButton("Login / Register");
        loginButton.setPreferredSize(new Dimension(300, 48));
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrap.setOpaque(false);
        btnWrap.add(loginButton);
        cardPanel.add(btnWrap, gbc);

        // Center wrapper
        JPanel centerPanel = new JPanel(new GridBagLayout());
        ThemeManager.stylePanel(centerPanel);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));
        centerPanel.add(cardPanel);
        add(centerPanel, BorderLayout.CENTER);

        // ── Bottom: Admin button ──
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        ThemeManager.stylePanel(bottomPanel);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 20));
        JButton adminBtn = ThemeManager.createFlatButton("Admin Panel");
        adminBtn.setPreferredSize(new Dimension(140, 36));
        adminBtn.setFont(ThemeManager.SMALL_FONT);
        adminBtn.addActionListener(e -> {
            new AdminLogin().setVisible(true);
            dispose();
        });
        bottomPanel.add(adminBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        // Events
        loginButton.addActionListener(e -> loginOrRegister());
    }

    private void loginOrRegister() {
        String idText = competitorIdField.getText().trim();
        String name = nameField.getText().trim();
        String country = countryField.getText().trim();

        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your Competitor ID!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            competitorIdField.requestFocus();
            return;
        }

        int competitorId;
        try {
            competitorId = Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Competitor ID must be a number!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            competitorIdField.selectAll();
            competitorIdField.requestFocus();
            return;
        }

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your name!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            nameField.requestFocus();
            return;
        }

        if (country.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your country!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            countryField.requestFocus();
            return;
        }

        // Check if ID, name, and country all match -> Login
        String existingLevel = DBFetch.verifyCompetitorLogin(competitorId, name, country);
        if (existingLevel != null) {
            JOptionPane.showMessageDialog(this,
                    "Welcome back, " + name + "!",
                    "Login Successful", JOptionPane.INFORMATION_MESSAGE);
            new Homepage(competitorId, name, country, existingLevel).setVisible(true);
            dispose();
            return;
        }

        // Check if ID exists but credentials don't match
        if (DBFetch.competitorIdExists(competitorId)) {
            String[] existingData = DBFetch.getCompetitorById(competitorId);
            if (existingData != null) {
                JOptionPane.showMessageDialog(this,
                        "Competitor ID " + competitorId + " belongs to:\n" +
                                "Name: " + existingData[0] + "\nCountry: " + existingData[1] +
                                "\n\nPlease enter correct details or use a different ID.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Competitor ID " + competitorId
                                + " already exists!\nPlease enter correct details or use a different ID.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
            competitorIdField.selectAll();
            competitorIdField.requestFocus();
            return;
        }

        // Check if name exists with different ID
        if (DBFetch.competitorNameExists(name)) {
            JOptionPane.showMessageDialog(this,
                    "The name '" + name + "' is already registered with a different ID!\n" +
                            "Please enter your correct ID or use a different name.",
                    "Name Already Exists", JOptionPane.ERROR_MESSAGE);
            nameField.selectAll();
            nameField.requestFocus();
            return;
        }

        // New user - register
        String level = (String) levelCombo.getSelectedItem();
        backend.Name userName = new backend.Name(name);
        int[] defaultScores = { 0, 0, 0, 0, 0 };
        backend.Competitor newCompetitor;
        switch (level) {
            case "Beginner":
                newCompetitor = new backend.BeginnerCompetitor(competitorId, userName, country, defaultScores);
                break;
            case "Intermediate":
                newCompetitor = new backend.IntermediateCompetitor(competitorId, userName, country, defaultScores);
                break;
            case "Expert":
                newCompetitor = new backend.AdvancedCompetitor(competitorId, userName, country, defaultScores);
                break;
            default:
                newCompetitor = new backend.BeginnerCompetitor(competitorId, userName, country, defaultScores);
        }

        if (database.DBInsert.insertCompetitor(newCompetitor)) {
            JOptionPane.showMessageDialog(this,
                    "Welcome, " + name + "! You are registered as a new competitor.",
                    "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            new Homepage(competitorId, name, country, level).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Error registering user. Please try again.",
                    "Registration Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);

        System.out.println("========================================");
        System.out.println("         QUIZ GAME APPLICATION          ");
        System.out.println("========================================");
        System.out.println();
        System.out.println("  1) Press 1 to Open GUI");
        System.out.println("  2) Press 2 to View Report");
        System.out.println();
        System.out.print("Enter your choice: ");

        int choice = 0;
        try {
            choice = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Exiting.");
            return;
        }

        switch (choice) {
            case 1:
                System.out.println("Launching GUI...");
                SwingUtilities.invokeLater(() -> {
                    new Login().setVisible(true);
                });
                break;

            case 2:
                System.out.println();
                System.out.println("========================================");
                System.out.println("         COMPETITION REPORT             ");
                System.out.println("========================================");
                System.out.println();
                backend.Manager reportManager = new backend.Manager();
                reportManager.loadCompetitors();
                String report = reportManager.generateCompetitorReport();
                System.out.println(report);
                System.out.println("========================================");
                break;

            default:
                System.out.println("Invalid choice! Please enter 1 or 2.");
                break;
        }
    }
}