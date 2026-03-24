package banking;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MainFrame extends JFrame {

    private final JPanel contentPanel;
    private JLabel dateLabel;
    private final ButtonGroup navGroup = new ButtonGroup();
    public static MainFrame instance;

    // Keep references to nav buttons to highlight active one
    private JToggleButton btnDashboard, btnCustomers, btnAccounts, btnTransactions, btnAnalytics;

    public MainFrame() {
        instance = this;
        setTitle("Nexus Bank — Banking System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1300, 820);
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BankTheme.BG_PAGE);

        add(buildSidebar(), BorderLayout.WEST);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BankTheme.BG_PAGE);
        add(contentPanel, BorderLayout.CENTER);

        showPanel(new DashboardPanel());
        btnDashboard.setSelected(true);
        updateNavColors();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SIDEBAR
    // ─────────────────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel();
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBackground(BankTheme.BG_SIDEBAR);
        sb.setPreferredSize(new Dimension(240, 0));
        sb.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // ── Logo / Brand ──────────────────────────────────────────────────────
        JPanel logo = new JPanel(new BorderLayout(14, 0));
        logo.setOpaque(false);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        logo.setBorder(BorderFactory.createEmptyBorder(24, 20, 20, 20));

        // Bank icon (drawn, no emoji)
        JPanel iconBox = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BankTheme.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
                FontMetrics fm = g2.getFontMetrics();
                String t = "N";
                g2.drawString(t, (getWidth()-fm.stringWidth(t))/2, (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        iconBox.setOpaque(false);
        iconBox.setPreferredSize(new Dimension(38, 38));
        iconBox.setMinimumSize(new Dimension(38, 38));
        iconBox.setMaximumSize(new Dimension(38, 38));

        JPanel brandText = new JPanel(new GridLayout(2, 1, 0, 2));
        brandText.setOpaque(false);
        JLabel brandName = new JLabel("Nexus Bank");
        brandName.setFont(new Font("Segoe UI", Font.BOLD, 15));
        brandName.setForeground(Color.WHITE);
        JLabel brandSub = new JLabel("Banking System");
        brandSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        brandSub.setForeground(new Color(0x6B, 0x72, 0x80));
        brandText.add(brandName); brandText.add(brandSub);

        logo.add(iconBox, BorderLayout.WEST);
        logo.add(brandText, BorderLayout.CENTER);
        sb.add(logo);

        // ── Divider ───────────────────────────────────────────────────────────
        sb.add(makeDivider());
        sb.add(Box.createVerticalStrut(8));

        // ── OVERVIEW ─────────────────────────────────────────────────────────
        sb.add(makeSectionLabel("OVERVIEW"));
        btnDashboard = makeNavBtn("Dashboard", "grid");
        btnDashboard.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showPanel(new DashboardPanel()); updateNavColors();
            }
        });
        sb.add(btnDashboard);
        sb.add(Box.createVerticalStrut(4));

        // ── MANAGE ────────────────────────────────────────────────────────────
        sb.add(makeSectionLabel("MANAGE"));

        btnCustomers = makeNavBtn("Customers", "users");
        btnCustomers.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showPanel(new CustomerPanel()); updateNavColors();
            }
        });
        sb.add(btnCustomers);

        btnAccounts = makeNavBtn("Accounts", "bank");
        btnAccounts.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showPanel(new AccountPanel()); updateNavColors();
            }
        });
        sb.add(btnAccounts);

        btnTransactions = makeNavBtn("Transactions", "money");
        btnTransactions.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showPanel(new TransactionPanel()); updateNavColors();
            }
        });
        sb.add(btnTransactions);
        sb.add(Box.createVerticalStrut(4));

        // ── REPORTS ───────────────────────────────────────────────────────────
        sb.add(makeSectionLabel("REPORTS"));
        btnAnalytics = makeNavBtn("Analytics", "chart");
        btnAnalytics.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showPanel(new AnalyticsPanel()); updateNavColors();
            }
        });
        sb.add(btnAnalytics);

        sb.add(Box.createVerticalGlue());

        // ── Bottom: date ─────────────────────────────────────────────────────
        sb.add(makeDivider());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        bottom.setBorder(BorderFactory.createEmptyBorder(12, 20, 14, 20));

        dateLabel = new JLabel();
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dateLabel.setForeground(new Color(0x6B, 0x72, 0x80));
        updateDate();
        // Update date every minute
        new Timer(60000, new ActionListener() {
            public void actionPerformed(ActionEvent e) { updateDate(); }
        }).start();
        bottom.add(dateLabel, BorderLayout.CENTER);
        sb.add(bottom);

        navGroup.add(btnDashboard); navGroup.add(btnCustomers);
        navGroup.add(btnAccounts);  navGroup.add(btnTransactions);
        navGroup.add(btnAnalytics);

        return sb;
    }

    private void updateDate() {
        dateLabel.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d")));
    }

    private Component makeDivider() {
        JPanel div = new JPanel();
        div.setOpaque(false);
        div.setBackground(new Color(0x2D, 0x2D, 0x44));
        div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        div.setPreferredSize(new Dimension(Integer.MAX_VALUE, 1));
        div.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x2A, 0x2A, 0x3E)));
        return div;
    }

    private JLabel makeSectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(new Color(0x6B, 0x72, 0x80));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        // Lots of padding: top space, left indent
        l.setBorder(BorderFactory.createEmptyBorder(14, 20, 6, 20));
        return l;
    }

    private JToggleButton makeNavBtn(String label, final String iconType) {
        final JToggleButton btn = new JToggleButton() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    // Active: green tinted background
                    g2.setColor(new Color(0x16, 0xA3, 0x4A, 25));
                    g2.fillRoundRect(8, 2, getWidth()-16, getHeight()-4, 8, 8);
                    // Left green bar
                    g2.setColor(BankTheme.PRIMARY);
                    g2.fillRoundRect(0, 8, 3, getHeight()-16, 3, 3);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(0xFF, 0xFF, 0xFF, 8));
                    g2.fillRoundRect(8, 2, getWidth()-16, getHeight()-4, 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        // Build content: icon + label
        btn.setLayout(new BorderLayout(14, 0));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Custom drawn icon panel
        JPanel iconPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color iconColor = btn.isSelected()
                    ? BankTheme.PRIMARY
                    : new Color(0x9C, 0xA3, 0xAF);
                g2.setColor(iconColor);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth()/2, cy = getHeight()/2;
                int s = 7; // half-size

                if (iconType.equals("grid")) {
                    // 2x2 grid dots
                    g2.fillRoundRect(cx-s, cy-s, s-1, s-1, 2,2);
                    g2.fillRoundRect(cx+1, cy-s, s-1, s-1, 2,2);
                    g2.fillRoundRect(cx-s, cy+1, s-1, s-1, 2,2);
                    g2.fillRoundRect(cx+1, cy+1, s-1, s-1, 2,2);
                } else if (iconType.equals("users")) {
                    // Person silhouette
                    g2.drawOval(cx-4, cy-s, 8, 8);
                    g2.drawArc(cx-s, cy+2, s*2, s, 0, -180);
                } else if (iconType.equals("bank")) {
                    // Building/columns
                    g2.drawLine(cx-s, cy-s+3, cx+s, cy-s+3);
                    g2.drawLine(cx, cy-s, cx, cy-s+3);
                    g2.drawRect(cx-s, cy-s+3, s*2, s*2-1);
                    g2.drawLine(cx-s+2, cy-s+5, cx-s+2, cy+s-2);
                    g2.drawLine(cx-1, cy-s+5, cx-1, cy+s-2);
                    g2.drawLine(cx+4, cy-s+5, cx+4, cy+s-2);
                } else if (iconType.equals("money")) {
                    // Dollar sign in circle
                    g2.drawOval(cx-s, cy-s, s*2, s*2);
                    g2.drawLine(cx, cy-s+3, cx, cy+s-3);
                    g2.drawArc(cx-3, cy-s+3, 6, 4, 0, 180);
                    g2.drawArc(cx-3, cy-1, 6, 4, 0, -180);
                } else if (iconType.equals("chart")) {
                    // Bar chart
                    g2.fillRect(cx-s, cy+s-3, 4, 3);
                    g2.fillRect(cx-s+5, cy, 4, s);
                    g2.fillRect(cx-s+10, cy-s+2, 4, s*2-2);
                }
            }
        };
        iconPanel.setOpaque(false);
        iconPanel.setPreferredSize(new Dimension(20, 20));

        JLabel textLabel = new JLabel(label);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textLabel.setForeground(btn.isSelected() ? Color.WHITE : new Color(0xD1, 0xD5, 0xDB));

        btn.add(iconPanel, BorderLayout.WEST);
        btn.add(textLabel, BorderLayout.CENTER);

        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setContentAreaFilled(false); btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (!btn.isSelected()) textLabel.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                if (!btn.isSelected()) textLabel.setForeground(new Color(0xD1,0xD5,0xDB));
            }
        });

        // Store text label ref for color updates
        btn.putClientProperty("textLabel", textLabel);
        return btn;
    }

    private void updateNavColors() {
        JToggleButton[] btns = {btnDashboard,btnCustomers,btnAccounts,btnTransactions,btnAnalytics};
        for (JToggleButton b : btns) {
            if (b == null) continue;
            JLabel tl = (JLabel) b.getClientProperty("textLabel");
            if (tl != null) {
                tl.setForeground(b.isSelected() ? Color.WHITE : new Color(0xD1,0xD5,0xDB));
            }
            b.repaint();
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Navigation
    // ─────────────────────────────────────────────────────────────────────────
    public void showPanel(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void navigateTo(String section) {
        if (section.equals("customers")) {
            btnCustomers.setSelected(true); showPanel(new CustomerPanel());
        } else if (section.equals("accounts")) {
            btnAccounts.setSelected(true); showPanel(new AccountPanel());
        } else if (section.equals("transactions")) {
            btnTransactions.setSelected(true); showPanel(new TransactionPanel());
        } else if (section.equals("analytics")) {
            btnAnalytics.setSelected(true); showPanel(new AnalyticsPanel());
        } else {
            btnDashboard.setSelected(true); showPanel(new DashboardPanel());
        }
        updateNavColors();
    }
}
