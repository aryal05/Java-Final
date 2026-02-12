package gui;

import backend.Manager;
import database.DBCreate;
import database.DBInsert;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Homepage - Premium main menu with icon cards and hover effects
 */
public class Homepage extends JFrame {
    private Manager manager;
    private int competitorId;
    private String playerName;
    private String playerCountry;
    private String playerLevel;

    public Homepage(int competitorId, String playerName, String playerCountry, String playerLevel) {
        this.competitorId = competitorId;
        this.playerName = playerName;
        this.playerCountry = playerCountry;
        this.playerLevel = playerLevel;
        this.manager = new Manager();
        manager.setPlayerInfo(competitorId, playerName, playerCountry, playerLevel);
        initComponents();
    }

    private void initComponents() {
        setTitle("Quiz Game - Homepage");
        setSize(520, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        ThemeManager.styleFrame(this);

        // ── Gradient Header ──
        JPanel headerPanel = ThemeManager.createHeaderPanel("Welcome, " + playerName + "!",
                "ID: " + competitorId + "  |  Level: " + playerLevel);
        add(headerPanel, BorderLayout.NORTH);

        // ── Menu Cards Grid ──
        JPanel gridPanel = new JPanel(new GridLayout(3, 2, 14, 14));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 15, 30));

        gridPanel.add(createMenuCard("START QUIZ", "Test your knowledge",
                ThemeManager.GRAD_START_RED, ThemeManager.GRAD_END_RED, e -> startQuiz()));

        gridPanel.add(createMenuCard("PLAYERS", "See all players",
                ThemeManager.GRAD_START_BLUE, ThemeManager.GRAD_END_BLUE, e -> showPlayerDetails()));

        gridPanel.add(createMenuCard("HIGH SCORES", "View leaderboard",
                ThemeManager.GRAD_START_GOLD, ThemeManager.GRAD_END_GOLD, e -> showHighScore()));

        gridPanel.add(createMenuCard("SETUP DB", "Initialize database",
                ThemeManager.GRAD_START_GREEN, ThemeManager.GRAD_END_GREEN, e -> setupDatabase()));

        gridPanel.add(createMenuCard("EXIT", "Leave the app",
                new Color(70, 70, 95), new Color(50, 50, 75), e -> System.exit(0)));

        JPanel centerWrap = new JPanel(new BorderLayout());
        ThemeManager.stylePanel(centerWrap);
        centerWrap.add(gridPanel, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);
    }

    private JPanel createMenuCard(String title, String subtitle,
            Color gradStart, Color gradEnd, ActionListener action) {

        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(18, gradStart, gradEnd);
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createEmptyBorder(18, 15, 18, 15));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(ThemeManager.BODY_BOLD);
        titleLabel.setForeground(ThemeManager.TEXT_WHITE);
        card.add(titleLabel, BorderLayout.CENTER);

        JLabel subLabel = new JLabel(subtitle, SwingConstants.CENTER);
        subLabel.setFont(ThemeManager.SMALL_FONT);
        subLabel.setForeground(new Color(255, 255, 255, 180));
        card.add(subLabel, BorderLayout.SOUTH);

        // Hover animation
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(255, 255, 255, 80), 2),
                        BorderFactory.createEmptyBorder(16, 13, 16, 13)));
                card.setGlow(true, gradStart);
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createEmptyBorder(18, 15, 18, 15));
                card.setGlow(false, gradStart);
                card.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.actionPerformed(new ActionEvent(card, ActionEvent.ACTION_PERFORMED, title));
            }
        });

        return card;
    }

    private void startQuiz() {
        String[] levels = { "Beginner", "Intermediate", "Expert" };
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setPreferredSize(new Dimension(300, 120));

        JLabel msgLabel = new JLabel(
                "<html><b>Select Quiz Difficulty:</b><br>Choose the level of questions you want to answer.</html>");
        panel.add(msgLabel, BorderLayout.NORTH);

        JComboBox<String> levelBox = new JComboBox<>(levels);
        for (int i = 0; i < levels.length; i++) {
            if (levels[i].equalsIgnoreCase(playerLevel) ||
                    (playerLevel.equals("Advanced") && levels[i].equals("Expert"))) {
                levelBox.setSelectedIndex(i);
                break;
            }
        }
        levelBox.setFont(ThemeManager.BODY_FONT);
        panel.add(levelBox, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(this, panel, "Choose Difficulty",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (result != JOptionPane.OK_OPTION)
            return;

        String selectedDifficulty = (String) levelBox.getSelectedItem();
        manager.loadQuestions(selectedDifficulty);

        if (manager.getTotalQuestions() == 0) {
            JOptionPane.showMessageDialog(this,
                    "No " + selectedDifficulty + " questions available! Please setup database first.");
            return;
        }

        manager.limitQuestions(25);
        new Quiz(manager, selectedDifficulty).setVisible(true);
        dispose();
    }

    private void showPlayerDetails() {
        new PlayerDetails().setVisible(true);
    }

    private void showHighScore() {
        new HighScore().setVisible(true);
    }

    private void setupDatabase() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Setup database with sample data?", "Database Setup", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                DBCreate.resetDatabase();
                DBInsert.insertSampleQuestions();
                DBInsert.insertSampleCompetitors();
                JOptionPane.showMessageDialog(this, "Database setup completed!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
}
