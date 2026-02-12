package gui;

import backend.*;
import database.*;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.*;

/**
 * Dashboard - Premium admin dashboard with stat cards and styled buttons
 */
public class Dashboard extends JFrame {
    private JButton addQuestionButton;
    private JButton updateQuestionButton;
    private JButton deleteQuestionButton;
    private JButton removeUserButton;
    private JButton viewReportsButton;
    private JButton viewQuestionsButton;
    private JButton backButton;
    private JLabel questionsCountLabel;
    private JLabel playersCountLabel;
    private Manager manager;

    public Dashboard() {
        manager = new Manager();
        initComponents();
        updateStats();
    }

    private void initComponents() {
        setTitle("Admin Panel");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        ThemeManager.styleFrame(this);

        // ── Gradient Header ──
        JPanel headerPanel = ThemeManager.createHeaderPanel("Admin Dashboard");
        add(headerPanel, BorderLayout.NORTH);

        // ── Main Panel ──
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Stat cards row
        JPanel statsRow = new JPanel(new GridLayout(1, 2, 14, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        // Questions stat card
        ThemeManager.RoundedPanel qCard = ThemeManager.createGradientCard(
                ThemeManager.GRAD_START_BLUE, ThemeManager.GRAD_END_BLUE);
        qCard.setLayout(new BorderLayout());
        questionsCountLabel = new JLabel("0", SwingConstants.CENTER);
        questionsCountLabel.setFont(ThemeManager.TITLE_FONT);
        questionsCountLabel.setForeground(ThemeManager.TEXT_WHITE);
        qCard.add(questionsCountLabel, BorderLayout.CENTER);
        JLabel qTitle = new JLabel("Questions", SwingConstants.CENTER);
        qTitle.setFont(ThemeManager.SMALL_FONT);
        qTitle.setForeground(new Color(200, 210, 255));
        qCard.add(qTitle, BorderLayout.SOUTH);
        statsRow.add(qCard);

        // Players stat card
        ThemeManager.RoundedPanel pCard = ThemeManager.createGradientCard(
                ThemeManager.GRAD_START_GREEN, ThemeManager.GRAD_END_GREEN);
        pCard.setLayout(new BorderLayout());
        playersCountLabel = new JLabel("0", SwingConstants.CENTER);
        playersCountLabel.setFont(ThemeManager.TITLE_FONT);
        playersCountLabel.setForeground(ThemeManager.TEXT_WHITE);
        pCard.add(playersCountLabel, BorderLayout.CENTER);
        JLabel pTitle = new JLabel("Players", SwingConstants.CENTER);
        pTitle.setFont(ThemeManager.SMALL_FONT);
        pTitle.setForeground(new Color(200, 255, 230));
        pCard.add(pTitle, BorderLayout.SOUTH);
        statsRow.add(pCard);

        mainPanel.add(statsRow);
        mainPanel.add(Box.createVerticalStrut(20));

        // Action buttons
        viewQuestionsButton = ThemeManager.createSecondaryButton("View All Questions");
        viewQuestionsButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        viewQuestionsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(viewQuestionsButton);
        mainPanel.add(Box.createVerticalStrut(10));

        addQuestionButton = ThemeManager.createSuccessButton("Add Question");
        addQuestionButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        addQuestionButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(addQuestionButton);
        mainPanel.add(Box.createVerticalStrut(10));

        updateQuestionButton = ThemeManager.createSecondaryButton("Update Question");
        updateQuestionButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        updateQuestionButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(updateQuestionButton);
        mainPanel.add(Box.createVerticalStrut(10));

        deleteQuestionButton = ThemeManager.createPrimaryButton("Delete Question");
        deleteQuestionButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        deleteQuestionButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(deleteQuestionButton);
        mainPanel.add(Box.createVerticalStrut(10));

        removeUserButton = ThemeManager.createPrimaryButton("Remove User");
        removeUserButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        removeUserButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(removeUserButton);
        mainPanel.add(Box.createVerticalStrut(10));

        viewReportsButton = ThemeManager.createSecondaryButton("View Reports");
        viewReportsButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        viewReportsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(viewReportsButton);
        mainPanel.add(Box.createVerticalStrut(18));

        backButton = ThemeManager.createFlatButton("Back to Login");
        backButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(backButton);

        JPanel scrollContent = new JPanel(new BorderLayout());
        ThemeManager.stylePanel(scrollContent);
        scrollContent.add(mainPanel, BorderLayout.NORTH);
        add(scrollContent, BorderLayout.CENTER);

        // Events
        viewQuestionsButton.addActionListener(e -> viewQuestions());
        addQuestionButton.addActionListener(e -> addQuestion());
        updateQuestionButton.addActionListener(e -> updateQuestion());
        deleteQuestionButton.addActionListener(e -> deleteQuestion());
        removeUserButton.addActionListener(e -> removeUser());
        viewReportsButton.addActionListener(e -> viewReports());
        backButton.addActionListener(e -> backToLogin());
    }

    private void updateStats() {
        int questionCount = DBOperation.getQuestionCount();
        int competitorCount = DBOperation.getCompetitorCount();
        questionsCountLabel.setText(String.valueOf(questionCount));
        playersCountLabel.setText(String.valueOf(competitorCount));
    }

    private void viewQuestions() {
        JFrame frame = new JFrame("All Questions");
        frame.setSize(850, 450);
        frame.setLocationRelativeTo(this);
        frame.setLayout(new BorderLayout());
        ThemeManager.styleFrame(frame);

        String[] columns = { "ID", "Question", "A", "B", "C", "D", "Answer", "Difficulty" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ArrayList<Question> questions = (ArrayList<Question>) DBFetch.getAllQuestions();
        for (Question q : questions) {
            model.addRow(new Object[] {
                    q.getId(), q.getQuestionText(), q.getOptionA(), q.getOptionB(),
                    q.getOptionC(), q.getOptionD(), q.getCorrectAnswer(), q.getDifficulty()
            });
        }

        JTable table = new JTable(model);
        ThemeManager.styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        ThemeManager.styleScrollPane(scrollPane);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private void addQuestion() {
        JTextField questionField = new JTextField();
        JTextField optionAField = new JTextField();
        JTextField optionBField = new JTextField();
        JTextField optionCField = new JTextField();
        JTextField optionDField = new JTextField();
        JComboBox<String> answerBox = new JComboBox<>(new String[] { "A", "B", "C", "D" });
        JComboBox<String> difficultyBox = new JComboBox<>(new String[] { "Beginner", "Intermediate", "Expert" });

        Object[] message = {
                "Question:", questionField, "Option A:", optionAField,
                "Option B:", optionBField, "Option C:", optionCField,
                "Option D:", optionDField, "Correct Answer:", answerBox,
                "Difficulty:", difficultyBox
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add New Question",
                JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            Question q = new Question(0, questionField.getText(),
                    optionAField.getText(), optionBField.getText(),
                    optionCField.getText(), optionDField.getText(),
                    (String) answerBox.getSelectedItem(), (String) difficultyBox.getSelectedItem());
            if (DBInsert.insertQuestion(q)) {
                JOptionPane.showMessageDialog(this, "Question added successfully!");
                updateStats();
            } else {
                JOptionPane.showMessageDialog(this, "Error adding question!");
            }
        }
    }

    private void updateQuestion() {
        ArrayList<Question> questions = (ArrayList<Question>) DBFetch.getAllQuestions();
        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No questions found!");
            return;
        }

        JDialog dialog = new JDialog(this, "Select Question to Update", true);
        dialog.setSize(750, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(ThemeManager.BG_DARK);

        String[] columns = { "ID", "Question", "Difficulty" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Question q : questions) {
            model.addRow(new Object[] { q.getId(), q.getQuestionText(), q.getDifficulty() });
        }

        JTable table = new JTable(model);
        ThemeManager.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        ThemeManager.styleScrollPane(scrollPane);
        dialog.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        ThemeManager.stylePanel(buttonPanel);
        JButton selectButton = ThemeManager.createPrimaryButton("Select");
        selectButton.setPreferredSize(new Dimension(110, 38));
        JButton cancelButton = ThemeManager.createFlatButton("Cancel");
        cancelButton.setPreferredSize(new Dimension(110, 38));
        buttonPanel.add(selectButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        final Question[] selectedQuestion = { null };
        selectButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                for (Question q : questions) {
                    if (q.getId() == id) {
                        selectedQuestion[0] = q;
                        break;
                    }
                }
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a question!");
            }
        });
        cancelButton.addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);

        if (selectedQuestion[0] == null)
            return;
        Question found = selectedQuestion[0];
        int id = found.getId();

        JTextField questionField = new JTextField(found.getQuestionText());
        JTextField optionAField = new JTextField(found.getOptionA());
        JTextField optionBField = new JTextField(found.getOptionB());
        JTextField optionCField = new JTextField(found.getOptionC());
        JTextField optionDField = new JTextField(found.getOptionD());
        JComboBox<String> answerBox = new JComboBox<>(new String[] { "A", "B", "C", "D" });
        answerBox.setSelectedItem(found.getCorrectAnswer());
        JComboBox<String> difficultyBox = new JComboBox<>(new String[] { "Beginner", "Intermediate", "Expert" });
        difficultyBox.setSelectedItem(found.getDifficulty());

        Object[] message = {
                "Question:", questionField, "Option A:", optionAField,
                "Option B:", optionBField, "Option C:", optionCField,
                "Option D:", optionDField, "Correct Answer:", answerBox,
                "Difficulty:", difficultyBox
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Update Question",
                JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            Question updated = new Question(id, questionField.getText(),
                    optionAField.getText(), optionBField.getText(),
                    optionCField.getText(), optionDField.getText(),
                    (String) answerBox.getSelectedItem(), (String) difficultyBox.getSelectedItem());
            if (DBOperation.updateQuestion(updated)) {
                JOptionPane.showMessageDialog(this, "Question updated successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Error updating question!");
            }
        }
    }

    private void deleteQuestion() {
        ArrayList<Question> questions = (ArrayList<Question>) DBFetch.getAllQuestions();
        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No questions found!");
            return;
        }

        JDialog dialog = new JDialog(this, "Select Question to Delete", true);
        dialog.setSize(750, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(ThemeManager.BG_DARK);

        String[] columns = { "ID", "Question", "Difficulty" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Question q : questions) {
            model.addRow(new Object[] { q.getId(), q.getQuestionText(), q.getDifficulty() });
        }

        JTable table = new JTable(model);
        ThemeManager.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        ThemeManager.styleScrollPane(scrollPane);
        dialog.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        ThemeManager.stylePanel(buttonPanel);
        JButton deleteButton = ThemeManager.createPrimaryButton("Delete");
        deleteButton.setPreferredSize(new Dimension(110, 38));
        JButton cancelButton = ThemeManager.createFlatButton("Cancel");
        cancelButton.setPreferredSize(new Dimension(110, 38));
        buttonPanel.add(deleteButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int qid = (int) model.getValueAt(row, 0);
                String questionText = (String) model.getValueAt(row, 1);
                int confirm = JOptionPane.showConfirmDialog(dialog,
                        "Are you sure you want to delete:\n\"" + questionText + "\"?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (DBOperation.deleteQuestion(qid)) {
                        JOptionPane.showMessageDialog(dialog, "Question deleted successfully!");
                        updateStats();
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Error deleting question!");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a question!");
            }
        });
        cancelButton.addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);
    }

    private void removeUser() {
        manager.loadCompetitors();
        ArrayList<Competitor> competitors = manager.getCompetitorList().getAllCompetitors();
        if (competitors.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No users found in the database!");
            return;
        }

        JFrame frame = new JFrame("Remove User");
        frame.setSize(650, 450);
        frame.setLocationRelativeTo(this);
        frame.setLayout(new BorderLayout());
        ThemeManager.styleFrame(frame);

        String[] columns = { "ID", "Name", "Country", "Level", "Overall Score" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Competitor c : competitors) {
            model.addRow(new Object[] {
                    c.getCompetitorID(), c.getCompetitorName().getFullName(),
                    c.getCountry(), c.getLevel(), String.format("%.1f", c.getOverallScore())
            });
        }

        JTable table = new JTable(model);
        ThemeManager.styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        ThemeManager.styleScrollPane(scrollPane);
        frame.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        ThemeManager.stylePanel(buttonPanel);
        JButton deleteBtn = ThemeManager.createPrimaryButton("Delete Selected");
        deleteBtn.setPreferredSize(new Dimension(150, 38));
        JButton deleteByIdBtn = ThemeManager.createSecondaryButton("Delete by ID");
        deleteByIdBtn.setPreferredSize(new Dimension(130, 38));
        JButton closeBtn = ThemeManager.createFlatButton("Close");
        closeBtn.setPreferredSize(new Dimension(90, 38));

        deleteBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(frame, "Please select a user from the table!");
                return;
            }
            int userId = (int) table.getValueAt(selectedRow, 0);
            String userName = (String) table.getValueAt(selectedRow, 1);
            int confirm = JOptionPane.showConfirmDialog(frame,
                    "Are you sure you want to delete user:\nID: " + userId + "\nName: " + userName,
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (DBOperation.deleteCompetitor(userId)) {
                    JOptionPane.showMessageDialog(frame, "User deleted successfully!");
                    model.removeRow(selectedRow);
                    updateStats();
                } else {
                    JOptionPane.showMessageDialog(frame, "Error deleting user!");
                }
            }
        });

        deleteByIdBtn.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog(frame, "Enter User ID to delete:");
            if (idStr == null || idStr.trim().isEmpty())
                return;
            try {
                int idd = Integer.parseInt(idStr.trim());
                String uName = "Unknown";
                for (int i = 0; i < model.getRowCount(); i++) {
                    if ((int) model.getValueAt(i, 0) == idd) {
                        uName = (String) model.getValueAt(i, 1);
                        break;
                    }
                }
                int confirm = JOptionPane.showConfirmDialog(frame,
                        "Are you sure you want to delete user #" + idd + " (" + uName + ")?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (DBOperation.deleteCompetitor(idd)) {
                        JOptionPane.showMessageDialog(frame, "User deleted successfully!");
                        for (int i = 0; i < model.getRowCount(); i++) {
                            if ((int) model.getValueAt(i, 0) == idd) {
                                model.removeRow(i);
                                break;
                            }
                        }
                        updateStats();
                    } else {
                        JOptionPane.showMessageDialog(frame, "User not found or error deleting!");
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter a valid ID!");
            }
        });

        closeBtn.addActionListener(e -> frame.dispose());
        buttonPanel.add(deleteBtn);
        buttonPanel.add(deleteByIdBtn);
        buttonPanel.add(closeBtn);
        frame.add(buttonPanel, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    private void viewReports() {
        manager.loadCompetitors();
        String report = manager.generateCompetitorReport();
        JTextArea textArea = ThemeManager.createTextArea(20, 60);
        textArea.setText(report);
        JScrollPane scrollPane = new JScrollPane(textArea);
        ThemeManager.styleScrollPane(scrollPane);
        scrollPane.setPreferredSize(new Dimension(550, 400));
        JOptionPane.showMessageDialog(this, scrollPane, "Competition Report", JOptionPane.PLAIN_MESSAGE);
    }

    private void backToLogin() {
        new Login().setVisible(true);
        dispose();
    }
}