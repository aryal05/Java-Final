package gui;

import database.DBFetch;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;

/**
 * HighScore - Premium leaderboard with trophy styling and podium highlights
 */
public class HighScore extends JFrame {
    private JTable scoreTable;
    private JLabel titleLabel;
    private boolean ascending = false;

    public HighScore() {
        initComponents();
        loadScores();
    }

    private void initComponents() {
        setTitle("High Scores");
        setSize(660, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        ThemeManager.styleFrame(this);

        // ── Gradient Header ──
        JPanel headerPanel = ThemeManager.createHeaderPanel("Leaderboard");
        add(headerPanel, BorderLayout.NORTH);

        // Sort controls
        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        sortPanel.setOpaque(false);
        sortPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 5, 0));

        titleLabel = ThemeManager.createLabel("Showing: Highest First");
        titleLabel.setForeground(ThemeManager.TEXT_GRAY);
        sortPanel.add(titleLabel);

        JButton descendingBtn = ThemeManager.createSecondaryButton("High to Low");
        descendingBtn.setPreferredSize(new Dimension(130, 34));
        descendingBtn.setFont(ThemeManager.SMALL_FONT);
        JButton ascendingBtn = ThemeManager.createSecondaryButton("Low to High");
        ascendingBtn.setPreferredSize(new Dimension(130, 34));
        ascendingBtn.setFont(ThemeManager.SMALL_FONT);

        descendingBtn.addActionListener(e -> {
            ascending = false;
            titleLabel.setText("Showing: Highest First");
            loadScores();
        });
        ascendingBtn.addActionListener(e -> {
            ascending = true;
            titleLabel.setText("Showing: Lowest First");
            loadScores();
        });

        sortPanel.add(descendingBtn);
        sortPanel.add(ascendingBtn);

        // Table with trophy renderer
        String[] columns = { "Rank", "Player Name", "Score", "Total", "Date" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        scoreTable = new JTable(model);
        ThemeManager.styleTable(scoreTable);

        // Custom renderer for rank column (podium colors)
        scoreTable.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                int rank = (int) value;
                String prefix = rank == 1 ? "#1 " : rank == 2 ? "#2 " : rank == 3 ? "#3 " : "";
                setText(prefix + rank);
                setHorizontalAlignment(SwingConstants.CENTER);

                if (!isSelected) {
                    if (rank == 1) {
                        c.setBackground(new Color(60, 50, 20));
                        c.setForeground(ThemeManager.GOLD);
                    } else if (rank == 2) {
                        c.setBackground(new Color(40, 45, 55));
                        c.setForeground(new Color(200, 210, 220));
                    } else if (rank == 3) {
                        c.setBackground(new Color(50, 35, 25));
                        c.setForeground(new Color(220, 150, 80));
                    } else {
                        c.setBackground(row % 2 == 0 ? ThemeManager.BG_MEDIUM : ThemeManager.TABLE_ROW_ALT);
                        c.setForeground(ThemeManager.TEXT_WHITE);
                    }
                }
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        });

        // Highlight top 3 rows in other columns
        for (int col = 1; col < columns.length; col++) {
            scoreTable.getColumnModel().getColumn(col).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    if (!isSelected) {
                        int rank = row + 1;
                        if (rank == 1) {
                            c.setBackground(new Color(60, 50, 20));
                            c.setForeground(ThemeManager.GOLD);
                        } else if (rank == 2) {
                            c.setBackground(new Color(40, 45, 55));
                            c.setForeground(new Color(200, 210, 220));
                        } else if (rank == 3) {
                            c.setBackground(new Color(50, 35, 25));
                            c.setForeground(new Color(220, 150, 80));
                        } else {
                            c.setBackground(row % 2 == 0 ? ThemeManager.BG_MEDIUM : ThemeManager.TABLE_ROW_ALT);
                            c.setForeground(ThemeManager.TEXT_WHITE);
                        }
                    }
                    ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                    return c;
                }
            });
        }

        JScrollPane scrollPane = new JScrollPane(scoreTable);
        ThemeManager.styleScrollPane(scrollPane);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setOpaque(false);
        tableContainer.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
        tableContainer.add(sortPanel, BorderLayout.NORTH);
        tableContainer.add(scrollPane, BorderLayout.CENTER);
        add(tableContainer, BorderLayout.CENTER);

        // Close button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        ThemeManager.stylePanel(buttonPanel);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        JButton closeButton = ThemeManager.createFlatButton("Close");
        closeButton.setPreferredSize(new Dimension(130, 40));
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadScores() {
        DefaultTableModel model = (DefaultTableModel) scoreTable.getModel();
        model.setRowCount(0);
        List<String[]> scores = DBFetch.getTopScores(20, ascending);
        int rank = 1;
        for (String[] score : scores) {
            String date = score[3].length() >= 10 ? score[3].substring(0, 10) : score[3];
            model.addRow(new Object[] { rank++, score[0], score[1], score[2], date });
        }
    }
}
