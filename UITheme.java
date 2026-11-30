package bugreportingsystem.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Modern Enterprise UI Theme v2.0 — Refined Glassmorphism + Flat Design.
 * Polished color palette, smooth rounded controls, card shadows, and
 * animated sidebar navigation with Unicode icons.
 */
public class UITheme {

    // ─── Color Palette ───────────────────────────────────────────────
    // Primary & Brand
    public static final Color PRIMARY        = new Color(17, 24, 39);       // Gray-900
    public static final Color NAVY_BLUE      = new Color(31, 41, 55);       // Gray-800
    public static final Color ACCENT         = new Color(79, 70, 229);      // Indigo-600
    public static final Color ACCENT_LIGHT   = new Color(129, 140, 248);    // Indigo-400
    public static final Color ACCENT_HOVER   = new Color(99, 102, 241);     // Indigo-500
    public static final Color ROYAL_BLUE     = new Color(37, 99, 235);      // Blue-600
    public static final Color SLATE_GRAY     = new Color(107, 114, 128);    // Gray-500
    public static final Color CRIMSON_RED    = new Color(239, 68, 68);      // Red-500
    public static final Color SUCCESS        = new Color(16, 185, 129);     // Emerald-500
    public static final Color WARNING        = new Color(245, 158, 11);     // Amber-500
    public static final Color INFO           = new Color(6, 182, 212);      // Cyan-500

    // Backgrounds
    public static final Color BG_MAIN        = new Color(243, 244, 246);    // Gray-100
    public static final Color BG_CARD        = Color.WHITE;
    public static final Color BG_DARK        = new Color(17, 24, 39);       // Gray-900
    public static final Color BG_SIDEBAR     = new Color(17, 24, 39);       // Gray-900

    // Sidebar
    public static final Color SIDEBAR_BTN_BG     = new Color(31, 41, 55);   // Gray-800
    public static final Color SIDEBAR_BTN_HOVER  = new Color(55, 65, 81);   // Gray-700
    public static final Color SIDEBAR_BTN_ACTIVE = new Color(79, 70, 229);  // Indigo-600

    // Typography & Borders
    public static final Color TEXT_MAIN      = new Color(17, 24, 39);       // Gray-900
    public static final Color TEXT_CAPTION   = new Color(55, 65, 81);       // Gray-700
    public static final Color TEXT_MUTED     = new Color(107, 114, 128);    // Gray-500
    public static final Color BORDER         = new Color(229, 231, 235);    // Gray-200
    public static final Color INPUT_BORDER   = new Color(209, 213, 219);    // Gray-300
    public static final Color INPUT_FOCUS_BORDER = new Color(79, 70, 229);  // Indigo-600
    public static final Color INPUT_DISABLED_BG  = new Color(249, 250, 251); // Gray-50

    // Status
    public static final Color STATUS_OPEN     = new Color(239, 68, 68);     // Red-500
    public static final Color STATUS_PROGRESS = new Color(245, 158, 11);    // Amber-500
    public static final Color STATUS_RESOLVED = new Color(16, 185, 129);    // Emerald-500
    public static final Color STATUS_CLOSED   = new Color(107, 114, 128);   // Gray-500

    // Zebra row color
    public static final Color TABLE_ROW_ALT  = new Color(249, 250, 251);    // Gray-50

    // ─── Fonts ───────────────────────────────────────────────────────
    public static final Font FONT_TITLE        = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_HEADER       = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BOLD         = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_CAPTION_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_CAPTION      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_REGULAR      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL        = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SIDEBAR      = new Font("Segoe UI", Font.PLAIN, 13);

    // ─── Clean Professional Nav Icons (Compatible with standard system fonts) ────────
    public static final String ICON_COMPLAINTS  = "\u2630";  // ☰ Track Complaints / List
    public static final String ICON_LODGE       = "\u271A";  // ✚ New Complaint
    public static final String ICON_ORDERS      = "\u25A6";  // ▦ Orders
    public static final String ICON_PRODUCTS    = "\u25C6";  // ◆ Products
    public static final String ICON_REQUISITION = "\u2699";  // ⚙ Equipment Requisition
    public static final String ICON_DISPATCH    = "\u25B6";  // ▶ Dispatch
    public static final String ICON_CUSTOMERS   = "\u25C8";  // ◈ Customers
    public static final String ICON_COMPONENTS  = "\u25A3";  // ▣ Components
    public static final String ICON_CENTERS     = "\u2302";  // ⌂ Service Centers
    public static final String ICON_ADMIN       = "\u25D5";  // ◕ Admin Reports
    public static final String ICON_LOGOUT      = "\u27A1";  // ➡ Logout
    public static final String ICON_USER        = "\u25CF";  // ● User

    // ═══════════════════════════════════════════════════════════════
    //                        COMPONENTS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Modern rounded button with gradient hover, smooth shadow and press effect.
     */
    public static class RoundedButton extends JButton {
        private final Color normalColor;
        private final int cornerRadius;
        private float hoverProgress = 0f;

        public RoundedButton(String text, Color bg, int radius) {
            super(text);
            this.normalColor = bg;
            this.cornerRadius = radius;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMinimumSize(new Dimension(100, 38));
            setPreferredSize(new Dimension(Math.max(120, getPreferredSize().width + 24), 40));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hoverProgress = 1f; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hoverProgress = 0f; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            Color fillColor = normalColor;
            if (getModel().isPressed()) {
                fillColor = darker(normalColor, 0.85f);
            } else if (hoverProgress > 0 || getModel().isRollover()) {
                fillColor = brighter(normalColor, 1.12f);
            }

            // Soft shadow
            g2.setColor(new Color(0, 0, 0, 20));
            g2.fillRoundRect(1, 3, w - 2, h - 3, cornerRadius + 2, cornerRadius + 2);

            // Gradient fill
            GradientPaint gp = new GradientPaint(0, 0, brighter(fillColor, 1.08f), 0, h, fillColor);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, w - 1, h - 3, cornerRadius, cornerRadius);

            // Inner highlight line at top
            g2.setColor(new Color(255, 255, 255, 30));
            g2.drawLine(cornerRadius / 2, 1, w - cornerRadius / 2, 1);

            // Text
            g2.setColor(getForeground());
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int sw = fm.stringWidth(getText());
            int sh = fm.getAscent();
            g2.drawString(getText(), (w - sw) / 2, (h + sh) / 2 - 3);

            g2.dispose();
        }
    }

    /**
     * Sidebar navigation button with icon support and smooth rounded highlight.
     */
    public static class SidebarNavButton extends JButton {
        private boolean active = false;
        private String icon = "";

        public SidebarNavButton(String text) {
            this(text, "");
        }

        public SidebarNavButton(String text, String icon) {
            super(text);
            this.icon = icon;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setFont(FONT_SIDEBAR);
            setForeground(new Color(209, 213, 219)); // Gray-300
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setHorizontalAlignment(SwingConstants.LEFT);
            setMaximumSize(new Dimension(230, 44));
            setPreferredSize(new Dimension(230, 44));
        }

        public void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        public boolean isActive() {
            return active;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

            int w = getWidth();
            int h = getHeight();
            Color bg;
            Color fg;

            if (active) {
                bg = SIDEBAR_BTN_ACTIVE;
                fg = Color.WHITE;
            } else if (getModel().isRollover()) {
                bg = SIDEBAR_BTN_HOVER;
                fg = Color.WHITE;
            } else {
                bg = new Color(0, 0, 0, 0);
                fg = new Color(209, 213, 219); // Gray-300
            }

            // Background
            if (bg.getAlpha() > 0) {
                if (active) {
                    // Gradient for active
                    GradientPaint gp = new GradientPaint(0, 0, SIDEBAR_BTN_ACTIVE, w, 0, new Color(99, 102, 241));
                    g2.setPaint(gp);
                } else {
                    g2.setColor(bg);
                }
                g2.fillRoundRect(4, 2, w - 8, h - 4, 10, 10);
            }

            // Active left accent bar
            if (active) {
                g2.setColor(new Color(165, 180, 252)); // Indigo-300
                g2.fillRoundRect(6, 10, 3, h - 20, 3, 3);
            }

            // Icon
            int textX = 18;
            if (!icon.isEmpty()) {
                g2.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 15));
                g2.setColor(active ? new Color(199, 210, 254) : new Color(156, 163, 175));
                g2.drawString(icon, 16, h / 2 + 5);
                textX = 40;
            }

            // Text
            g2.setColor(fg);
            g2.setFont(active ? new Font("Segoe UI", Font.BOLD, 13) : getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), textX, (h + fm.getAscent()) / 2 - 2);

            g2.dispose();
        }
    }

    // ─── Factory Methods ─────────────────────────────────────────────

    public static JButton createButton(String text, Color bg) {
        return new RoundedButton(text, bg, 10);
    }

    public static JButton createPrimaryButton(String text) {
        return new RoundedButton(text, ACCENT, 10);
    }

    public static JButton createSecondaryButton(String text) {
        return new RoundedButton(text, SLATE_GRAY, 10);
    }

    public static JButton createSuccessButton(String text) {
        return new RoundedButton(text, SUCCESS, 10);
    }

    public static JButton createDangerButton(String text) {
        return new RoundedButton(text, CRIMSON_RED, 10);
    }

    public static JButton createOutlineButton(String text, Color borderColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                if (getModel().isRollover()) {
                    g2.setColor(new Color(borderColor.getRed(), borderColor.getGreen(), borderColor.getBlue(), 15));
                    g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
                }

                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

                g2.setColor(getForeground());
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int sw = fm.stringWidth(getText());
                int sh = fm.getAscent();
                g2.drawString(getText(), (w - sw) / 2, (h + sh) / 2 - 2);

                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        btn.setForeground(borderColor);
        btn.setFont(FONT_BOLD);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(Math.max(110, btn.getPreferredSize().width + 20), 40));
        return btn;
    }

    // ─── Text Fields ─────────────────────────────────────────────────

    public static JTextField createTextField(int columns, int alignment) {
        JTextField tf = new JTextField(columns) {
            private boolean focused = false;
            {
                addFocusListener(new java.awt.event.FocusAdapter() {
                    @Override public void focusGained(java.awt.event.FocusEvent e) { focused = true; repaint(); }
                    @Override public void focusLost(java.awt.event.FocusEvent e) { focused = false; repaint(); }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (focused) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(79, 70, 229, 60));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                    g2.dispose();
                }
            }
        };
        tf.setFont(FONT_REGULAR);
        tf.setForeground(TEXT_MAIN);
        tf.setBackground(Color.WHITE);
        tf.setHorizontalAlignment(alignment);
        tf.setPreferredSize(new Dimension(tf.getPreferredSize().width, 38));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        return tf;
    }

    public static JTextField createTextField(int columns) {
        return createTextField(columns, JTextField.LEFT);
    }

    public static JTextField createReadOnlyTextField(int columns, int alignment) {
        JTextField tf = createTextField(columns, alignment);
        tf.setEditable(false);
        tf.setBackground(INPUT_DISABLED_BG);
        tf.setForeground(TEXT_MUTED);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        return tf;
    }

    public static JTextField createReadOnlyTextField(int columns) {
        return createReadOnlyTextField(columns, JTextField.CENTER);
    }

    // ─── Labels ──────────────────────────────────────────────────────

    public static JLabel createCaptionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_CAPTION_BOLD);
        lbl.setForeground(TEXT_CAPTION);
        return lbl;
    }

    public static JLabel createTitleLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(PRIMARY);
        return lbl;
    }

    public static JLabel createHeaderLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_HEADER);
        lbl.setForeground(PRIMARY);
        return lbl;
    }

    // ─── Form 5 Wireframe Container ─────────────────────────────────
    public static final Color NAVY_BORDER = new Color(27, 43, 75);

    /**
     * Creates a standardized Form 5 Wireframe panel wrapper with a Dark Navy
     * top banner, title, section subtitle, navy outline border, and a responsive
     * scroll pane allowing users to scroll down freely on any screen resolution.
     */
    public static JPanel createFormContainer(String bannerTitle, String sectionTitle, Component content) {
        JPanel wrapper = new JPanel(new java.awt.BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY_BORDER, 3),
                BorderFactory.createEmptyBorder(0, 0, 5, 0)
        ));

        // Dark Navy Top Banner
        JPanel headerPanel = new JPanel(new java.awt.BorderLayout());
        headerPanel.setBackground(NAVY_BORDER);
        headerPanel.setPreferredSize(new Dimension(800, 48));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblTitle = new JLabel(bannerTitle);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, java.awt.BorderLayout.WEST);

        wrapper.add(headerPanel, java.awt.BorderLayout.NORTH);

        // Body with optional centered section title
        JPanel bodyPanel = new JPanel(new java.awt.BorderLayout());
        bodyPanel.setBackground(Color.WHITE);

        if (sectionTitle != null && !sectionTitle.trim().isEmpty()) {
            JLabel lblSection = new JLabel(sectionTitle.toUpperCase(), SwingConstants.CENTER);
            lblSection.setFont(new Font("Segoe UI", Font.BOLD, 20));
            lblSection.setForeground(new Color(30, 41, 59));
            lblSection.setBorder(BorderFactory.createEmptyBorder(14, 10, 10, 10));
            bodyPanel.add(lblSection, java.awt.BorderLayout.NORTH);
        }

        // Check if content is already a JScrollPane; if not, wrap in smooth scroll pane
        if (content instanceof JScrollPane) {
            bodyPanel.add(content, java.awt.BorderLayout.CENTER);
        } else {
            JScrollPane scrollPane = new JScrollPane(content);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.getViewport().setBackground(Color.WHITE);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
            bodyPanel.add(scrollPane, java.awt.BorderLayout.CENTER);
        }

        wrapper.add(bodyPanel, java.awt.BorderLayout.CENTER);
        return wrapper;
    }

    /**
     * Helper to wrap any tab component into a scroll pane with smooth scrolling speed.
     */
    public static JScrollPane createScrollableTab(Component c) {
        if (c instanceof JScrollPane sp) {
            sp.getVerticalScrollBar().setUnitIncrement(16);
            sp.getHorizontalScrollBar().setUnitIncrement(16);
            return sp;
        }
        JScrollPane scrollPane = new JScrollPane(c);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BG_MAIN);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    // ─── Card Panel with Shadow ──────────────────────────────────────

    /**
     * Professional card panel with rounded corners and soft box shadow.
     */
    public static JPanel createCard(String title) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Shadow layers (soft multi-layer shadow)
                for (int i = 3; i > 0; i--) {
                    g2.setColor(new Color(0, 0, 0, 6));
                    g2.fillRoundRect(i, i + 1, w - i * 2, h - i, 14, 14);
                }

                // Card fill
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, w - 1, h - 2, 14, 14);

                // Subtle border
                g2.setColor(new Color(229, 231, 235, 120));
                g2.drawRoundRect(0, 0, w - 1, h - 2, 14, 14);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        return card;
    }

    // ─── Table Styling ───────────────────────────────────────────────

    /**
     * Style a JTable with modern clean look: alternating rows, padded headers,
     * centered alignment, and hover-friendly selection colors.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setRowHeight(40);
        table.setGridColor(new Color(243, 244, 246));
        table.setShowGrid(true);
        table.setShowVerticalLines(false);
        table.setBackground(Color.WHITE);
        table.setForeground(TEXT_MAIN);
        table.setSelectionBackground(new Color(224, 231, 255));  // Indigo-100
        table.setSelectionForeground(TEXT_MAIN);
        table.setIntercellSpacing(new Dimension(0, 1));

        // Alternating row renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                java.awt.Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ROW_ALT);
                }
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        });

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(243, 244, 246));
        header.setForeground(new Color(55, 65, 81));
        header.setPreferredSize(new Dimension(header.getWidth(), 44));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(229, 231, 235)));
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                java.awt.Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                c.setBackground(new Color(243, 244, 246));
                c.setForeground(new Color(55, 65, 81));
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 1, new Color(229, 231, 235)),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
                return c;
            }
        });

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        table.setDefaultRenderer(Integer.class, new DefaultTableCellRenderer() {
            {
                setHorizontalAlignment(JLabel.CENTER);
            }
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                java.awt.Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ROW_ALT);
                }
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
    }

    /**
     * Style a JScrollPane to look clean with the card design.
     */
    public static JScrollPane createStyledScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /**
     * Style a JComboBox for modern consistency.
     */
    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_REGULAR);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_MAIN);
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 38));
    }

    // ─── KPI / Stat Card ─────────────────────────────────────────────

    /**
     * Create a KPI card with accent left border, large value, and muted title.
     */
    public static JPanel createKpiCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Shadow
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fillRoundRect(2, 3, w - 4, h - 3, 12, 12);

                // Fill
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, w - 1, h - 2, 12, 12);

                // Left accent bar
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, 5, h - 2, 5, 5);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new java.awt.BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 14));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTitle.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(accentColor);
        valueLabel.setHorizontalAlignment(SwingConstants.LEFT);

        card.add(lblTitle, java.awt.BorderLayout.NORTH);
        card.add(valueLabel, java.awt.BorderLayout.CENTER);
        return card;
    }

    // ─── Section Header ──────────────────────────────────────────────

    /**
     * Create a section header label with an icon and large text.
     */
    public static JLabel createSectionHeader(String icon, String text) {
        JLabel lbl = new JLabel(icon + "  " + text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lbl.setForeground(PRIMARY);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        return lbl;
    }

    // ─── Utility Color Helpers ───────────────────────────────────────

    public static Color brighter(Color c, float factor) {
        return new Color(
            Math.min(255, (int)(c.getRed() * factor)),
            Math.min(255, (int)(c.getGreen() * factor)),
            Math.min(255, (int)(c.getBlue() * factor)),
            c.getAlpha()
        );
    }

    public static Color darker(Color c, float factor) {
        return new Color(
            Math.max(0, (int)(c.getRed() * factor)),
            Math.max(0, (int)(c.getGreen() * factor)),
            Math.max(0, (int)(c.getBlue() * factor)),
            c.getAlpha()
        );
    }
}
