package gui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/**
 * ThemeManager - Premium dark theme with gradient buttons, rounded panels,
 * glow effects, and custom-painted components
 */
public class ThemeManager {

    // ─── Color Palette ───────────────────────────────────────────────
    public static final Color BG_DARK = new Color(15, 15, 30);
    public static final Color BG_MEDIUM = new Color(20, 22, 45);
    public static final Color BG_PANEL = new Color(25, 28, 55);
    public static final Color BG_CARD = new Color(30, 33, 65);
    public static final Color ACCENT_BLUE = new Color(60, 120, 255);
    public static final Color ACCENT_PURPLE = new Color(140, 80, 255);
    public static final Color ACCENT_RED = new Color(255, 75, 110);
    public static final Color ACCENT_GREEN = new Color(0, 210, 140);
    public static final Color ACCENT_CORAL = new Color(255, 120, 90);
    public static final Color TEXT_WHITE = new Color(240, 240, 255);
    public static final Color TEXT_GRAY = new Color(150, 155, 185);
    public static final Color BORDER_COLOR = new Color(55, 60, 100);
    public static final Color INPUT_BG = new Color(30, 33, 60);
    public static final Color GOLD = new Color(255, 210, 65);
    public static final Color TABLE_ROW_ALT = new Color(22, 25, 50);
    public static final Color GLOW_BLUE = new Color(60, 120, 255, 50);
    public static final Color GLOW_PURPLE = new Color(140, 80, 255, 40);

    // Gradient pairs
    public static final Color GRAD_START_BLUE = new Color(40, 100, 255);
    public static final Color GRAD_END_BLUE = new Color(100, 60, 255);
    public static final Color GRAD_START_RED = new Color(255, 65, 100);
    public static final Color GRAD_END_RED = new Color(255, 130, 70);
    public static final Color GRAD_START_GREEN = new Color(0, 200, 130);
    public static final Color GRAD_END_GREEN = new Color(0, 180, 220);
    public static final Color GRAD_START_GOLD = new Color(255, 200, 50);
    public static final Color GRAD_END_GOLD = new Color(255, 140, 50);
    public static final Color GRAD_START_HEADER = new Color(30, 40, 90);
    public static final Color GRAD_END_HEADER = new Color(60, 30, 100);

    // Fonts
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BODY_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font ICON_FONT = new Font("Segoe UI", Font.PLAIN, 18);

    // ─── Gradient Button ─────────────────────────────────────────────
    public static class GradientButton extends JButton {
        private Color gradStart, gradEnd;
        private Color hoverStart, hoverEnd;
        private float hoverAnim = 0f;
        private Timer hoverTimer;
        private boolean hovering = false;
        private int radius = 18;

        public GradientButton(String text, Color start, Color end) {
            super(text);
            this.gradStart = start;
            this.gradEnd = end;
            this.hoverStart = brighter(start, 35);
            this.hoverEnd = brighter(end, 35);
            setFont(BUTTON_FONT);
            setForeground(TEXT_WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(200, 44));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    startHoverAnimation(true);
                }

                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    startHoverAnimation(false);
                }
            });
        }

        private void startHoverAnimation(boolean forward) {
            if (hoverTimer != null)
                hoverTimer.stop();
            hoverTimer = new Timer(16, e -> {
                if (forward) {
                    hoverAnim = Math.min(1f, hoverAnim + 0.12f);
                } else {
                    hoverAnim = Math.max(0f, hoverAnim - 0.08f);
                }
                repaint();
                if ((forward && hoverAnim >= 1f) || (!forward && hoverAnim <= 0f)) {
                    ((Timer) e.getSource()).stop();
                }
            });
            hoverTimer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            Color s = blend(gradStart, hoverStart, hoverAnim);
            Color e = blend(gradEnd, hoverEnd, hoverAnim);

            // Glow effect
            if (hoverAnim > 0.1f) {
                g2.setColor(new Color(s.getRed(), s.getGreen(), s.getBlue(), (int) (40 * hoverAnim)));
                g2.fillRoundRect(-3, 2, w + 6, h + 4, radius + 6, radius + 6);
            }

            // Gradient fill
            GradientPaint gp = new GradientPaint(0, 0, s, w, h, e);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, w, h, radius, radius);

            // Shine line at top
            g2.setColor(new Color(255, 255, 255, (int) (30 + 20 * hoverAnim)));
            g2.fillRoundRect(4, 2, w - 8, h / 3, radius, radius);

            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {
            // no border
        }
    }

    // ─── Rounded Panel ───────────────────────────────────────────────
    public static class RoundedPanel extends JPanel {
        private int radius;
        private Color bgColor;
        private boolean useGradient;
        private Color gradStart, gradEnd;
        private boolean glowEnabled = false;
        private Color glowColor = GLOW_BLUE;

        public RoundedPanel(int radius) {
            this(radius, BG_CARD);
        }

        public RoundedPanel(int radius, Color bg) {
            this.radius = radius;
            this.bgColor = bg;
            this.useGradient = false;
            setOpaque(false);
        }

        public RoundedPanel(int radius, Color start, Color end) {
            this.radius = radius;
            this.gradStart = start;
            this.gradEnd = end;
            this.useGradient = true;
            setOpaque(false);
        }

        public void setGlow(boolean enabled, Color color) {
            this.glowEnabled = enabled;
            this.glowColor = color;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            // Glow shadow
            if (glowEnabled) {
                g2.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 25));
                g2.fillRoundRect(-4, -2, w + 8, h + 6, radius + 8, radius + 8);
            }

            if (useGradient) {
                GradientPaint gp = new GradientPaint(0, 0, gradStart, w, h, gradEnd);
                g2.setPaint(gp);
            } else {
                g2.setColor(bgColor);
            }
            g2.fillRoundRect(0, 0, w, h, radius, radius);

            // Subtle top highlight
            g2.setColor(new Color(255, 255, 255, 8));
            g2.fillRoundRect(0, 0, w, h / 3, radius, radius);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ─── Factory Methods ─────────────────────────────────────────────

    public static void styleFrame(JFrame frame) {
        frame.getContentPane().setBackground(BG_DARK);
    }

    public static void stylePanel(JPanel panel) {
        panel.setBackground(BG_DARK);
        panel.setOpaque(true);
    }

    public static void stylePanelMedium(JPanel panel) {
        panel.setBackground(BG_MEDIUM);
        panel.setOpaque(true);
    }

    /** Create a premium card panel with rounded corners */
    public static RoundedPanel createCardPanel() {
        RoundedPanel panel = new RoundedPanel(20);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        return panel;
    }

    /** Create a card panel with gradient background */
    public static RoundedPanel createGradientCard(Color start, Color end) {
        RoundedPanel panel = new RoundedPanel(20, start, end);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        panel.setGlow(true, start);
        return panel;
    }

    // ─── Buttons ─────────────────────────────────────────────────────

    public static GradientButton createPrimaryButton(String text) {
        return new GradientButton(text, GRAD_START_RED, GRAD_END_RED);
    }

    public static GradientButton createSecondaryButton(String text) {
        return new GradientButton(text, GRAD_START_BLUE, GRAD_END_BLUE);
    }

    public static GradientButton createSuccessButton(String text) {
        return new GradientButton(text, GRAD_START_GREEN, GRAD_END_GREEN);
    }

    public static GradientButton createGoldButton(String text) {
        GradientButton btn = new GradientButton(text, GRAD_START_GOLD, GRAD_END_GOLD);
        btn.setForeground(new Color(30, 20, 10));
        return btn;
    }

    public static JButton createFlatButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(60, 60, 90));
                } else {
                    g2.setColor(new Color(45, 48, 80));
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(BUTTON_FONT);
        button.setForeground(TEXT_WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(200, 42));
        return button;
    }

    // ─── Labels ──────────────────────────────────────────────────────

    public static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY_FONT);
        label.setForeground(TEXT_WHITE);
        return label;
    }

    public static JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(TITLE_FONT);
        label.setForeground(GOLD);
        return label;
    }

    public static JLabel createSubtitleLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(SUBTITLE_FONT);
        label.setForeground(TEXT_WHITE);
        return label;
    }

    // ─── Text Fields ─────────────────────────────────────────────────

    /** Create a premium rounded text field */
    public static JTextField createTextField(int cols) {
        JTextField field = new JTextField(cols) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (hasFocus()) {
                    g2.setColor(ACCENT_BLUE);
                    g2.setStroke(new BasicStroke(2f));
                } else {
                    g2.setColor(BORDER_COLOR);
                    g2.setStroke(new BasicStroke(1f));
                }
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
                g2.dispose();
            }
        };
        field.setFont(BODY_FONT);
        field.setForeground(TEXT_WHITE);
        field.setBackground(INPUT_BG);
        field.setCaretColor(TEXT_WHITE);
        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 40));
        return field;
    }

    /** Create a premium rounded password field */
    public static JPasswordField createPasswordField(int cols) {
        JPasswordField field = new JPasswordField(cols) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (hasFocus()) {
                    g2.setColor(ACCENT_BLUE);
                    g2.setStroke(new BasicStroke(2f));
                } else {
                    g2.setColor(BORDER_COLOR);
                    g2.setStroke(new BasicStroke(1f));
                }
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
                g2.dispose();
            }
        };
        field.setFont(BODY_FONT);
        field.setForeground(TEXT_WHITE);
        field.setBackground(INPUT_BG);
        field.setCaretColor(TEXT_WHITE);
        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 40));
        return field;
    }

    /** Create a styled combo box */
    public static JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(BODY_FONT);
        combo.setForeground(TEXT_WHITE);
        combo.setBackground(INPUT_BG);
        combo.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 40));
        return combo;
    }

    /** Create a styled radio button */
    public static JRadioButton createRadioButton(String text) {
        JRadioButton radio = new JRadioButton(text);
        radio.setFont(BODY_FONT);
        radio.setForeground(TEXT_WHITE);
        radio.setBackground(BG_CARD);
        radio.setFocusPainted(false);
        radio.setOpaque(false);
        radio.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return radio;
    }

    // ─── Table Styling ───────────────────────────────────────────────

    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setForeground(TEXT_WHITE);
        table.setBackground(BG_MEDIUM);
        table.setGridColor(new Color(40, 45, 75));
        table.setSelectionBackground(new Color(60, 120, 255, 60));
        table.setSelectionForeground(TEXT_WHITE);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setFont(BODY_BOLD);
        header.setForeground(GOLD);
        header.setBackground(BG_PANEL);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(60, 120, 255, 80)));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_MEDIUM : TABLE_ROW_ALT);
                    c.setForeground(TEXT_WHITE);
                } else {
                    c.setBackground(new Color(60, 120, 255, 50));
                }
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.getViewport().setBackground(BG_MEDIUM);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(40, 45, 75), 1));
        scrollPane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(70, 75, 110);
                this.trackColor = BG_MEDIUM;
            }
        });
    }

    // ─── Text Area ───────────────────────────────────────────────────

    public static JTextArea createTextArea(int rows, int cols) {
        JTextArea area = new JTextArea(rows, cols);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setForeground(TEXT_WHITE);
        area.setBackground(INPUT_BG);
        area.setCaretColor(TEXT_WHITE);
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        return area;
    }

    // ─── Borders ─────────────────────────────────────────────────────

    public static TitledBorder createTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(60, 120, 255, 60), 1), title);
        border.setTitleColor(GOLD);
        border.setTitleFont(SUBTITLE_FONT);
        return border;
    }

    // ─── Header Panel (Gradient) ─────────────────────────────────────

    /** Create a premium gradient header panel */
    public static JPanel createHeaderPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, GRAD_START_HEADER, getWidth(), 0, GRAD_END_HEADER);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Bottom accent line
                GradientPaint accent = new GradientPaint(0, 0, ACCENT_BLUE, getWidth(), 0, ACCENT_PURPLE);
                g2.setPaint(accent);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));
        JLabel label = createTitleLabel(title);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    /** Create a premium gradient header with subtitle */
    public static JPanel createHeaderPanel(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, GRAD_START_HEADER, getWidth(), 0, GRAD_END_HEADER);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                GradientPaint accent = new GradientPaint(0, 0, ACCENT_BLUE, getWidth(), 0, ACCENT_PURPLE);
                g2.setPaint(accent);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 25, 14, 25));
        JLabel titleLabel = createTitleLabel(title);
        panel.add(titleLabel, BorderLayout.CENTER);
        JLabel subtitleLabel = createSubtitleLabel(subtitle);
        subtitleLabel.setForeground(TEXT_GRAY);
        subtitleLabel.setFont(SMALL_FONT);
        panel.add(subtitleLabel, BorderLayout.SOUTH);
        return panel;
    }

    // ─── Icon Field (label + text field combined) ─────────────────────

    /** Create an icon-prefixed field panel */
    public static JPanel createIconField(String icon, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(ICON_FONT);
        iconLabel.setForeground(TEXT_GRAY);
        iconLabel.setPreferredSize(new Dimension(28, 40));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    // ─── Gradient Progress Bar ───────────────────────────────────────

    /** Create an animated gradient progress bar */
    public static JPanel createProgressBar(double progress, Color start, Color end) {
        JPanel bar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                // Track
                g2.setColor(new Color(35, 38, 65));
                g2.fillRoundRect(0, 0, w, h, h, h);
                // Fill
                int fillW = (int) (w * Math.max(0, Math.min(1, progress)));
                if (fillW > 0) {
                    GradientPaint gp = new GradientPaint(0, 0, start, fillW, 0, end);
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, 0, fillW, h, h, h);
                    // Shine
                    g2.setColor(new Color(255, 255, 255, 40));
                    g2.fillRoundRect(0, 0, fillW, h / 2, h, h);
                }
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 8));
        return bar;
    }

    // ─── Utility ─────────────────────────────────────────────────────

    public static Color brighter(Color c, int amount) {
        return new Color(
                Math.min(255, c.getRed() + amount),
                Math.min(255, c.getGreen() + amount),
                Math.min(255, c.getBlue() + amount));
    }

    public static Color blend(Color c1, Color c2, float ratio) {
        float ir = 1f - ratio;
        return new Color(
                (int) (c1.getRed() * ir + c2.getRed() * ratio),
                (int) (c1.getGreen() * ir + c2.getGreen() * ratio),
                (int) (c1.getBlue() * ir + c2.getBlue() * ratio));
    }

    /** Create a score dot indicator (filled/unfilled) */
    public static JPanel createScoreDots(int scored, int total, Color activeColor) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                // transparent
            }
        };
        panel.setOpaque(false);
        for (int i = 0; i < total; i++) {
            final boolean active = i < scored;
            JLabel dot = new JLabel("●") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (active) {
                        g2.setColor(new Color(activeColor.getRed(), activeColor.getGreen(),
                                activeColor.getBlue(), 40));
                        g2.fillOval(-2, -2, getWidth() + 4, getHeight() + 4);
                    }
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            dot.setFont(new Font("SansSerif", Font.BOLD, 18));
            dot.setForeground(active ? activeColor : new Color(50, 55, 80));
            panel.add(dot);
        }
        return panel;
    }
}
