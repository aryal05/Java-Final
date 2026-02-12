package gui;

import backend.Manager;
import backend.Question;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Quiz - Premium quiz interface with gradient progress and styled option cards
 */
public class Quiz extends JFrame {
    private Manager manager;
    private String difficulty;
    private JLabel questionLabel;
    private JLabel questionNumberLabel;
    private JLabel roundLabel;
    private JLabel difficultyLabel;
    private JRadioButton optionA, optionB, optionC, optionD;
    private ButtonGroup optionsGroup;
    private JButton nextButton;
    private JPanel progressBarContainer;

    public Quiz(Manager manager, String difficulty) {
        this.manager = manager;
        this.difficulty = difficulty;
        initComponents();
        displayQuestion();
    }

    public Quiz(Manager manager) {
        this.manager = manager;
        this.difficulty = "Beginner";
        initComponents();
        displayQuestion();
    }

    private void initComponents() {
        setTitle("Quiz Game - " + manager.getPlayerName());
        setSize(640, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        ThemeManager.styleFrame(this);

        // ── Top Panel ──
        JPanel topPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, ThemeManager.GRAD_START_HEADER,
                        getWidth(), 0, ThemeManager.GRAD_END_HEADER);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(14, 22, 10, 22));

        // Info row
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        infoPanel.setOpaque(false);

        questionNumberLabel = ThemeManager.createLabel("");
        questionNumberLabel.setFont(ThemeManager.BODY_BOLD);
        infoPanel.add(questionNumberLabel);

        roundLabel = ThemeManager.createLabel("");
        roundLabel.setForeground(ThemeManager.GOLD);
        roundLabel.setFont(ThemeManager.BODY_BOLD);
        infoPanel.add(roundLabel);

        difficultyLabel = ThemeManager.createLabel("Level: " + difficulty);
        difficultyLabel.setForeground(ThemeManager.TEXT_GRAY);
        difficultyLabel.setFont(ThemeManager.BODY_BOLD);

        JPanel infoRow = new JPanel(new BorderLayout());
        infoRow.setOpaque(false);
        infoRow.add(infoPanel, BorderLayout.WEST);
        infoRow.add(difficultyLabel, BorderLayout.EAST);
        topPanel.add(infoRow, BorderLayout.NORTH);

        // Gradient progress bar
        progressBarContainer = new JPanel(new BorderLayout());
        progressBarContainer.setOpaque(false);
        progressBarContainer.setPreferredSize(new Dimension(0, 10));
        progressBarContainer.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));
        topPanel.add(progressBarContainer, BorderLayout.CENTER);

        // Question text
        questionLabel = new JLabel();
        questionLabel.setFont(ThemeManager.SUBTITLE_FONT);
        questionLabel.setForeground(ThemeManager.TEXT_WHITE);
        questionLabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        topPanel.add(questionLabel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // ── Options Panel ──
        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        optionsPanel.setOpaque(false);
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        optionsGroup = new ButtonGroup();
        optionA = ThemeManager.createRadioButton("");
        optionB = ThemeManager.createRadioButton("");
        optionC = ThemeManager.createRadioButton("");
        optionD = ThemeManager.createRadioButton("");

        optionsPanel.add(createOptionCard(optionA, "A"));
        optionsPanel.add(createOptionCard(optionB, "B"));
        optionsPanel.add(createOptionCard(optionC, "C"));
        optionsPanel.add(createOptionCard(optionD, "D"));

        optionsGroup.add(optionA);
        optionsGroup.add(optionB);
        optionsGroup.add(optionC);
        optionsGroup.add(optionD);

        add(optionsPanel, BorderLayout.CENTER);

        // ── Button Panel ──
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        ThemeManager.stylePanel(buttonPanel);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        nextButton = ThemeManager.createPrimaryButton("Next >");
        nextButton.setPreferredSize(new Dimension(220, 48));
        buttonPanel.add(nextButton);
        add(buttonPanel, BorderLayout.SOUTH);

        nextButton.addActionListener(e -> submitAndNext());
    }

    private JPanel createOptionCard(JRadioButton radio, String letter) {
        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(14, ThemeManager.BG_CARD);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Letter badge
        JLabel badge = new JLabel(letter, SwingConstants.CENTER);
        badge.setFont(ThemeManager.BODY_BOLD);
        badge.setForeground(ThemeManager.ACCENT_BLUE);
        badge.setPreferredSize(new Dimension(30, 30));

        radio.setOpaque(false);
        card.add(badge, BorderLayout.WEST);
        card.add(radio, BorderLayout.CENTER);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeManager.ACCENT_BLUE, 2),
                        BorderFactory.createEmptyBorder(8, 16, 8, 16)));
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
                card.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                radio.setSelected(true);
            }
        });

        return card;
    }

    private void updateProgressBar() {
        progressBarContainer.removeAll();
        int current = manager.getCurrentQuestionNumber();
        int total = manager.getTotalQuestions();
        double progress = (double) (current - 1) / total;
        JPanel bar = ThemeManager.createProgressBar(progress,
                ThemeManager.ACCENT_BLUE, ThemeManager.ACCENT_PURPLE);
        progressBarContainer.add(bar, BorderLayout.CENTER);
        progressBarContainer.revalidate();
        progressBarContainer.repaint();
    }

    private void displayQuestion() {
        if (manager.isStartOfNewRound()) {
            showRoundTransition();
        }

        Question q = manager.getCurrentQuestion();
        if (q != null) {
            int questionInRound = manager.getQuestionInRound();
            int currentRound = manager.getCurrentRound();

            questionNumberLabel.setText("Q" + questionInRound + " of 5");
            roundLabel.setText("Round " + currentRound + " of 5");
            questionLabel.setText("<html>" + q.getQuestionText() + "</html>");
            optionA.setText("A. " + q.getOptionA());
            optionB.setText("B. " + q.getOptionB());
            optionC.setText("C. " + q.getOptionC());
            optionD.setText("D. " + q.getOptionD());
            optionsGroup.clearSelection();
            updateProgressBar();
        }
    }

    private void showRoundTransition() {
        int completedRound = manager.getCurrentRound() - 1;
        int roundScore = manager.getRoundScore(completedRound - 1);
        int nextRound = manager.getCurrentRound();

        JPanel transitionPanel = new JPanel();
        transitionPanel.setLayout(new BoxLayout(transitionPanel, BoxLayout.Y_AXIS));
        transitionPanel.setBackground(ThemeManager.BG_DARK);
        transitionPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel roundCompleteLabel = new JLabel("Round " + completedRound + " Complete!");
        roundCompleteLabel.setFont(ThemeManager.TITLE_FONT);
        roundCompleteLabel.setForeground(ThemeManager.ACCENT_GREEN);
        roundCompleteLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        transitionPanel.add(roundCompleteLabel);
        transitionPanel.add(Box.createVerticalStrut(15));

        JLabel scoreLabel = new JLabel("Score: " + roundScore + " / 5");
        scoreLabel.setFont(ThemeManager.SUBTITLE_FONT);
        scoreLabel.setForeground(roundScore >= 4 ? ThemeManager.ACCENT_GREEN
                : roundScore >= 2 ? ThemeManager.GOLD : ThemeManager.ACCENT_RED);
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        transitionPanel.add(scoreLabel);
        transitionPanel.add(Box.createVerticalStrut(10));

        // Score dots
        Color dotColor = roundScore >= 4 ? ThemeManager.ACCENT_GREEN
                : roundScore >= 2 ? ThemeManager.GOLD : ThemeManager.ACCENT_RED;
        JPanel dots = ThemeManager.createScoreDots(roundScore, 5, dotColor);
        dots.setAlignmentX(Component.CENTER_ALIGNMENT);
        transitionPanel.add(dots);
        transitionPanel.add(Box.createVerticalStrut(15));

        JLabel nextLabel = new JLabel("Starting Round " + nextRound + "...");
        nextLabel.setFont(ThemeManager.BODY_BOLD);
        nextLabel.setForeground(ThemeManager.TEXT_WHITE);
        nextLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        transitionPanel.add(nextLabel);

        JOptionPane.showMessageDialog(this, transitionPanel,
                "Round " + completedRound + " Results", JOptionPane.PLAIN_MESSAGE);
    }

    private void submitAndNext() {
        String selectedAnswer = getSelectedAnswer();
        if (selectedAnswer == null) {
            JOptionPane.showMessageDialog(this, "Please select an answer!");
            return;
        }
        manager.checkAnswer(selectedAnswer);
        manager.nextQuestion();

        if (manager.hasMoreQuestions()) {
            displayQuestion();
        } else {
            showResults();
        }
    }

    private String getSelectedAnswer() {
        if (optionA.isSelected())
            return "A";
        if (optionB.isSelected())
            return "B";
        if (optionC.isSelected())
            return "C";
        if (optionD.isSelected())
            return "D";
        return null;
    }

    private void showResults() {
        manager.saveScore();
        manager.saveAsCompetitor(difficulty);
        new Details(manager, difficulty).setVisible(true);
        dispose();
    }
}