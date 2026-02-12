package gui;

import backend.Manager;
import database.DBFetch;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Details - Premium results page with gradient score bars and quiz level
 * display
 */
public class Details extends JFrame {
    private Manager manager;
    private String quizDifficulty;
    private JTable leaderboardTable;
    private JButton playAgainButton;
    private JButton exitButton;

    public Details(Manager manager, String quizDifficulty) {
        this.manager = manager;
        this.quizDifficulty = quizDifficulty;
        initComponents();
    }

    public Details(Manager manager) {
        this(manager, manager.getPlayerLevel());
    }

    private void initComponents() {
        setTitle("Quiz Results - " + manager.getPlayerName());
        setSize(640, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        ThemeManager.styleFrame(this);

        double pct = manager.getScorePercentage();
        String result = pct >= 80 ? "Excellent!" : pct >= 50 ? "Good job!" : "Keep trying!";

        // ── Header ──
        JPanel headerPanel = ThemeManager.createHeaderPanel("Quiz Complete!", result);
        add(headerPanel, BorderLayout.NORTH);

        // ── Center content ──
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        // Score Summary Card
        ThemeManager.RoundedPanel scoreCard = ThemeManager.createCardPanel();
        scoreCard.setLayout(new GridBagLayout());
        scoreCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(3, 8, 3, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0;
        gc.weightx = 1.0;

        gc.gridy = 0;
        JLabel idLabel = ThemeManager.createLabel("ID: " + manager.getCompetitorId() +
                "   |   " + manager.getPlayerName());
        scoreCard.add(idLabel, gc);

        gc.gridy = 1;
        JLabel infoLabel = ThemeManager.createLabel("Country: " + manager.getPlayerCountry() +
                "   |   Player Level: " + manager.getPlayerLevel());
        infoLabel.setForeground(ThemeManager.TEXT_GRAY);
        scoreCard.add(infoLabel, gc);

        // Quiz Level
        gc.gridy = 2;
        JLabel quizLevelLabel = ThemeManager.createLabel("Quiz Level: " + quizDifficulty);
        quizLevelLabel.setFont(ThemeManager.BODY_BOLD);
        quizLevelLabel.setForeground(ThemeManager.GOLD);
        scoreCard.add(quizLevelLabel, gc);

        gc.gridy = 3;
        gc.insets = new Insets(8, 8, 3, 8);
        JLabel scoreLabel = ThemeManager.createLabel("Total Score: " + manager.getScore() + " / " +
                manager.getTotalQuestions() + String.format("  (%.1f%%)", manager.getScorePercentage()));
        scoreLabel.setFont(ThemeManager.SUBTITLE_FONT);
        scoreLabel.setForeground(
                pct >= 80 ? ThemeManager.ACCENT_GREEN : pct >= 50 ? ThemeManager.GOLD : ThemeManager.ACCENT_RED);
        scoreCard.add(scoreLabel, gc);

        centerPanel.add(scoreCard);
        centerPanel.add(Box.createVerticalStrut(12));

        // ── Round Scores with Gradient Bars ──
        ThemeManager.RoundedPanel roundPanel = new ThemeManager.RoundedPanel(16, ThemeManager.BG_CARD);
        roundPanel.setLayout(new BoxLayout(roundPanel, BoxLayout.Y_AXIS));
        roundPanel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        roundPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JLabel roundTitle = ThemeManager.createLabel("Round Scores");
        roundTitle.setFont(ThemeManager.SUBTITLE_FONT);
        roundTitle.setForeground(ThemeManager.GOLD);
        roundTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        roundPanel.add(roundTitle);
        roundPanel.add(Box.createVerticalStrut(10));

        int[] groupScores = manager.getGroupScores();
        for (int i = 0; i < 5; i++) {
            JPanel rowPanel = new JPanel(new BorderLayout(10, 0));
            rowPanel.setOpaque(false);
            rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
            rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel rlabel = ThemeManager.createLabel("Round " + (i + 1));
            rlabel.setPreferredSize(new Dimension(70, 22));
            rlabel.setFont(ThemeManager.SMALL_FONT);
            rowPanel.add(rlabel, BorderLayout.WEST);

            double roundPct = groupScores[i] / 5.0;
            Color barStart = roundPct >= 0.8 ? ThemeManager.GRAD_START_GREEN
                    : roundPct >= 0.4 ? ThemeManager.GRAD_START_GOLD : ThemeManager.GRAD_START_RED;
            Color barEnd = roundPct >= 0.8 ? ThemeManager.GRAD_END_GREEN
                    : roundPct >= 0.4 ? ThemeManager.GRAD_END_GOLD : ThemeManager.GRAD_END_RED;
            JPanel bar = ThemeManager.createProgressBar(roundPct, barStart, barEnd);
            bar.setPreferredSize(new Dimension(0, 10));
            rowPanel.add(bar, BorderLayout.CENTER);

            JLabel sLabel = ThemeManager.createLabel(groupScores[i] + "/5");
            sLabel.setFont(ThemeManager.BODY_BOLD);
            sLabel.setPreferredSize(new Dimension(35, 22));
            sLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            rowPanel.add(sLabel, BorderLayout.EAST);

            roundPanel.add(rowPanel);
            if (i < 4)
                roundPanel.add(Box.createVerticalStrut(6));
        }

        // Overall
        roundPanel.add(Box.createVerticalStrut(8));
        JPanel overallRow = new JPanel(new BorderLayout());
        overallRow.setOpaque(false);
        overallRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        overallRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel ovLabel = ThemeManager.createLabel("Overall:");
        ovLabel.setFont(ThemeManager.BODY_BOLD);
        ovLabel.setForeground(ThemeManager.GOLD);
        overallRow.add(ovLabel, BorderLayout.WEST);
        JLabel ovScore = ThemeManager.createLabel(String.format("%.1f", manager.getOverallScore()));
        ovScore.setFont(ThemeManager.SUBTITLE_FONT);
        ovScore.setForeground(ThemeManager.GOLD);
        ovScore.setHorizontalAlignment(SwingConstants.RIGHT);
        overallRow.add(ovScore, BorderLayout.EAST);
        roundPanel.add(overallRow);

        centerPanel.add(roundPanel);
        centerPanel.add(Box.createVerticalStrut(12));

        // ── Leaderboard ──
        JPanel leaderboardPanel = new JPanel(new BorderLayout());
        leaderboardPanel.setOpaque(false);
        leaderboardPanel.setBorder(ThemeManager.createTitledBorder("Top 10 High Scores"));

        String[] columnNames = { "Rank", "Player", "Score", "Date" };
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        leaderboardTable = new JTable(tableModel);
        ThemeManager.styleTable(leaderboardTable);
        loadLeaderboard(tableModel);

        JScrollPane scrollPane = new JScrollPane(leaderboardTable);
        ThemeManager.styleScrollPane(scrollPane);
        leaderboardPanel.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(leaderboardPanel);

        JScrollPane mainScroll = new JScrollPane(centerPanel);
        mainScroll.setBorder(null);
        mainScroll.getViewport().setBackground(ThemeManager.BG_DARK);
        mainScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(mainScroll, BorderLayout.CENTER);

        // ── Buttons ──
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        ThemeManager.stylePanel(buttonPanel);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        playAgainButton = ThemeManager.createPrimaryButton("Back to Home");
        exitButton = ThemeManager.createFlatButton("Exit");
        exitButton.setPreferredSize(new Dimension(160, 44));
        buttonPanel.add(playAgainButton);
        buttonPanel.add(exitButton);
        add(buttonPanel, BorderLayout.SOUTH);

        playAgainButton.addActionListener(e -> playAgain());
        exitButton.addActionListener(e -> System.exit(0));
    }

    private void loadLeaderboard(DefaultTableModel tableModel) {
        List<String[]> topScores = DBFetch.getTopScores(10);
        int rank = 1;
        for (String[] score : topScores) {
            String playerName = score[0];
            String scoreText = score[1] + "/" + score[2];
            String date = score[3].length() >= 10 ? score[3].substring(0, 10) : score[3];
            tableModel.addRow(new Object[] { rank++, playerName, scoreText, date });
        }
    }

    private void playAgain() {
        new Homepage(manager.getCompetitorId(), manager.getPlayerName(),
                manager.getPlayerCountry(), manager.getPlayerLevel()).setVisible(true);
        dispose();
    }
}