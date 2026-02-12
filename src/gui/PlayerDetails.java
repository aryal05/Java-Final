package gui;

import backend.Competitor;
import backend.Manager;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.*;

/**
 * PlayerDetails - Premium player details with improved table and search
 */
public class PlayerDetails extends JFrame {
    private JTable playerTable;
    private JTextField searchField;
    private JButton searchButton;
    private JButton fullDetailsButton;
    private JButton shortDetailsButton;
    private JTextArea detailsArea;
    private Manager manager;

    public PlayerDetails() {
        manager = new Manager();
        manager.loadCompetitors();
        initComponents();
        loadPlayers();
    }

    private void initComponents() {
        setTitle("Player Details");
        setSize(780, 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        ThemeManager.styleFrame(this);

        // ── Gradient Header ──
        JPanel headerPanel = ThemeManager.createHeaderPanel("Player Details");
        add(headerPanel, BorderLayout.NORTH);

        // ── Search Panel ──
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        searchPanel.setOpaque(false);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(8, 15, 5, 15));

        JLabel searchLabel = ThemeManager.createLabel("Search ID:");
        searchLabel.setForeground(ThemeManager.TEXT_GRAY);
        searchPanel.add(searchLabel);

        searchField = ThemeManager.createTextField(8);
        searchPanel.add(searchField);

        searchButton = ThemeManager.createPrimaryButton("Search");
        searchButton.setPreferredSize(new Dimension(100, 38));
        searchButton.setFont(ThemeManager.SMALL_FONT);
        searchPanel.add(searchButton);

        fullDetailsButton = ThemeManager.createSecondaryButton("Full Details");
        fullDetailsButton.setPreferredSize(new Dimension(120, 38));
        fullDetailsButton.setFont(ThemeManager.SMALL_FONT);
        searchPanel.add(fullDetailsButton);

        shortDetailsButton = ThemeManager.createSecondaryButton("Short Details");
        shortDetailsButton.setPreferredSize(new Dimension(125, 38));
        shortDetailsButton.setFont(ThemeManager.SMALL_FONT);
        searchPanel.add(shortDetailsButton);

        // ── Table ──
        String[] columns = { "ID", "Name", "Level", "Country", "Scores", "Overall" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        playerTable = new JTable(model);
        ThemeManager.styleTable(playerTable);

        playerTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        playerTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        playerTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        playerTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        playerTable.getColumnModel().getColumn(4).setPreferredWidth(140);
        playerTable.getColumnModel().getColumn(5).setPreferredWidth(70);

        JScrollPane tableScroll = new JScrollPane(playerTable);
        ThemeManager.styleScrollPane(tableScroll);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setOpaque(false);
        tableContainer.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        tableContainer.add(searchPanel, BorderLayout.NORTH);
        tableContainer.add(tableScroll, BorderLayout.CENTER);
        add(tableContainer, BorderLayout.CENTER);

        // ── Details Panel ──
        detailsArea = ThemeManager.createTextArea(4, 50);
        detailsArea.setBorder(null);
        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        ThemeManager.styleScrollPane(detailsScroll);

        ThemeManager.RoundedPanel detailsCard = new ThemeManager.RoundedPanel(14, ThemeManager.BG_CARD);
        detailsCard.setLayout(new BorderLayout());
        detailsCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        detailsCard.setPreferredSize(new Dimension(0, 130));

        JLabel detailTitle = ThemeManager.createLabel("Player Info");
        detailTitle.setFont(ThemeManager.SUBTITLE_FONT);
        detailTitle.setForeground(ThemeManager.GOLD);
        detailTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        detailsCard.add(detailTitle, BorderLayout.NORTH);
        detailsCard.add(detailsScroll, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        ThemeManager.stylePanel(bottomPanel);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(8, 18, 15, 18));
        bottomPanel.add(detailsCard, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Events
        searchButton.addActionListener(e -> searchPlayer());
        fullDetailsButton.addActionListener(e -> showFullDetails());
        shortDetailsButton.addActionListener(e -> showShortDetails());
        searchField.addActionListener(e -> searchPlayer());

        playerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = playerTable.getSelectedRow();
                if (row >= 0) {
                    String id = playerTable.getValueAt(row, 0).toString();
                    searchField.setText(id);
                }
            }
        });
    }

    private void loadPlayers() {
        DefaultTableModel model = (DefaultTableModel) playerTable.getModel();
        model.setRowCount(0);
        ArrayList<Competitor> competitors = manager.getCompetitorList().getAllCompetitors();
        for (Competitor c : competitors) {
            int[] scores = c.getScoreArray();
            String scoreStr = scores[0] + " " + scores[1] + " " + scores[2] + " " + scores[3] + " " + scores[4];
            model.addRow(new Object[] {
                    c.getCompetitorID(), c.getCompetitorName().getFullName(),
                    c.getLevel(), c.getCountry(), scoreStr,
                    String.format("%.1f", c.getOverallScore())
            });
        }
    }

    private void searchPlayer() {
        String idText = searchField.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Player ID!");
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            Competitor c = manager.findCompetitor(id);
            if (c != null) {
                detailsArea.setText("Player Found!\n\n" + c.getFullDetails());
                for (int i = 0; i < playerTable.getRowCount(); i++) {
                    if (Integer.parseInt(playerTable.getValueAt(i, 0).toString()) == id) {
                        playerTable.setRowSelectionInterval(i, i);
                        break;
                    }
                }
            } else {
                detailsArea.setText("Player with ID " + id + " not found!");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric ID!");
        }
    }

    private void showFullDetails() {
        String idText = searchField.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter or select a Player ID!");
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            Competitor c = manager.findCompetitor(id);
            if (c != null) {
                detailsArea.setText("=== FULL DETAILS ===\n\n" + c.getFullDetails());
            } else {
                detailsArea.setText("Player with ID " + id + " not found!");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric ID!");
        }
    }

    private void showShortDetails() {
        String idText = searchField.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter or select a Player ID!");
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            Competitor c = manager.findCompetitor(id);
            if (c != null) {
                detailsArea.setText("=== SHORT DETAILS ===\n\n" + c.getShortDetails());
            } else {
                detailsArea.setText("Player with ID " + id + " not found!");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric ID!");
        }
    }
}
