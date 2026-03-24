package banking;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class DashboardPanel extends JPanel {

    private final CustomerDAO    customerDAO    = new CustomerDAO();
    private final AccountDAO     accountDAO     = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    // Stat value labels
    private JLabel valCustomers, valAccounts, valDeposits, valTxns;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(BankTheme.BG_PAGE);

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildContent(),   BorderLayout.CENTER);
        loadStats();
    }

    // ── Top bar ───────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BankTheme.BG_PAGE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,BankTheme.BORDER),
            BorderFactory.createEmptyBorder(18,28,18,28)));

        JPanel left = new JPanel(new GridLayout(2,1,0,2)); left.setOpaque(false);
        JLabel title = new JLabel("Banking Dashboard");
        title.setFont(new Font("Segoe UI",Font.BOLD,22)); title.setForeground(BankTheme.TEXT_PRIMARY);
        JLabel sub = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
        sub.setFont(BankTheme.FONT_LABEL); sub.setForeground(BankTheme.TEXT_SECOND);
        left.add(title); left.add(sub);
        p.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0)); right.setOpaque(false);
        JLabel liveLabel = new JLabel("● Live");
        liveLabel.setFont(new Font("Segoe UI",Font.BOLD,12)); liveLabel.setForeground(BankTheme.SUCCESS);
        liveLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBB,0xF7,0xD0),1),
            BorderFactory.createEmptyBorder(4,10,4,10)));
        liveLabel.setOpaque(true); liveLabel.setBackground(new Color(0xF0,0xFD,0xF4));

        JButton newBookingBtn = BankTheme.primaryButton("+ New Customer");
        newBookingBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (MainFrame.instance != null) {
                    MainFrame.instance.showPanel(new CustomerPanel());
                    new CustFormDialog(
                        (Frame)SwingUtilities.getWindowAncestor(DashboardPanel.this),
                        null, new CustomerDAO()
                    ).setVisible(true);
                    MainFrame.instance.showPanel(new CustomerPanel());
                }
            }
        });

        right.add(liveLabel); right.add(newBookingBtn);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ── Main content ──────────────────────────────────────────────────────────
    private JPanel buildContent() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BankTheme.BG_PAGE);
        p.setBorder(BorderFactory.createEmptyBorder(24,28,24,28));

        // Stat cards row
        p.add(buildStatCards());
        p.add(Box.createVerticalStrut(20));

        // Middle section
        JPanel mid = new JPanel(new GridLayout(1,2,20,0)); mid.setOpaque(false);
        mid.setMaximumSize(new Dimension(Integer.MAX_VALUE,320));
        mid.add(buildRecentCustomers());
        mid.add(buildQuickActions());
        p.add(mid);

        return p;
    }

    // ── Stat Cards ────────────────────────────────────────────────────────────
    private JPanel buildStatCards() {
        JPanel row = new JPanel(new GridLayout(1,4,16,0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        // Build cards with stored references to value labels
        JPanel c0 = buildStatCard("👥", "—", "Total Customers", "View all customers", BankTheme.TEXT_PRIMARY);
        JPanel c1 = buildStatCard("🏦", "—", "Total Accounts",  "View all accounts",  BankTheme.ACCENT_BLUE);
        JPanel c2 = buildStatCard("💰", "—", "Total Deposits",  "Savings + Checking",  BankTheme.SUCCESS);
        JPanel c3 = buildStatCard("💸", "—", "Today's Txns",    "Processed today",     BankTheme.ACCENT_AMBER);

        // Store label refs - 3rd child is the value label
        valCustomers = findValueLabel(c0);
        valAccounts  = findValueLabel(c1);
        valDeposits  = findValueLabel(c2);
        valTxns      = findValueLabel(c3);

        row.add(c0); row.add(c1); row.add(c2); row.add(c3);
        return row;
    }

    private JPanel buildStatCard(String emoji, String value, String label, String sub, Color numColor) {
        JPanel p = new JPanel(new BorderLayout(0,6));
        p.setBackground(BankTheme.BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BankTheme.BORDER,1),
            BorderFactory.createEmptyBorder(18,20,16,20)));

        JLabel emojiL = new JLabel(emoji);
        emojiL.setFont(new Font("Segoe UI Emoji",Font.PLAIN,26));
        p.add(emojiL, BorderLayout.NORTH);

        JLabel valL = new JLabel(value);
        valL.setFont(new Font("Segoe UI",Font.BOLD,30));
        valL.setForeground(numColor);
        valL.setName("VALUE");
        p.add(valL, BorderLayout.CENTER);

        JPanel btm = new JPanel(new GridLayout(2,1,0,2)); btm.setOpaque(false);
        JLabel lbl = new JLabel(label); lbl.setFont(BankTheme.FONT_LABEL); lbl.setForeground(BankTheme.TEXT_SECOND);
        JLabel lnk = new JLabel("→ " + sub); lnk.setFont(BankTheme.FONT_SMALL); lnk.setForeground(BankTheme.PRIMARY);
        btm.add(lbl); btm.add(lnk);
        p.add(btm, BorderLayout.SOUTH);
        return p;
    }

    private JLabel findValueLabel(JPanel card) {
        for (Component c : card.getComponents()) {
            if (c instanceof JLabel) {
                JLabel l = (JLabel) c;
                if ("VALUE".equals(l.getName())) return l;
            }
        }
        return new JLabel();
    }

    // ── Recent Customers ─────────────────────────────────────────────────────
    private JPanel buildRecentCustomers() {
        JPanel p = new JPanel(new BorderLayout(0,12));
        p.setBackground(BankTheme.BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BankTheme.BORDER,1),
            BorderFactory.createEmptyBorder(20,20,20,20)));

        JPanel hdr = new JPanel(new BorderLayout()); hdr.setOpaque(false);
        JLabel t = new JLabel("Today's Overview"); t.setFont(BankTheme.FONT_HEADING); t.setForeground(BankTheme.TEXT_PRIMARY);
        JLabel link = new JLabel("View all →"); link.setFont(BankTheme.FONT_SMALL); link.setForeground(BankTheme.PRIMARY);
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        link.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { if(MainFrame.instance!=null) MainFrame.instance.showPanel(new CustomerPanel()); }
        });
        hdr.add(t,BorderLayout.WEST); hdr.add(link,BorderLayout.EAST);
        p.add(hdr, BorderLayout.NORTH);

        // Customer list
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);

        try {
            List<Customer> customers = new CustomerDAO().findAll();
            int count = Math.min(customers.size(), 5);
            for (int i = 0; i < count; i++) {
                Customer c = (Customer) customers.get(i);
                list.add(buildCustomerRow(c));
                if (i < count-1) {
                    JSeparator s = new JSeparator();
                    s.setForeground(BankTheme.BORDER);
                    s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                    list.add(s);
                }
            }
            if (customers.isEmpty()) {
                JLabel empty = new JLabel("No customers yet. Add your first customer!");
                empty.setFont(BankTheme.FONT_LABEL); empty.setForeground(BankTheme.TEXT_MUTED);
                empty.setBorder(BorderFactory.createEmptyBorder(20,0,0,0));
                list.add(empty);
            }
        } catch (Exception e) { /* silently fail */ }

        JScrollPane sp = new JScrollPane(list);
        sp.setBorder(null); sp.getViewport().setOpaque(false); sp.setOpaque(false);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildCustomerRow(Customer c) {
        JPanel row = new JPanel(new BorderLayout(12,0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        row.setBorder(BorderFactory.createEmptyBorder(8,0,8,0));

        // Avatar circle
        String initials = (c.getFirstName().isEmpty()?"?":String.valueOf(c.getFirstName().charAt(0))) +
                          (c.getLastName().isEmpty()?"" :String.valueOf(c.getLastName().charAt(0)));
        JLabel avatar = new JLabel(initials.toUpperCase(), SwingConstants.CENTER) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color[] colors = {new Color(0x10,0xB9,0x81),new Color(0x38,0x82,0xF4),new Color(0x8B,0x5C,0xF6),new Color(0xF5,0x9E,0x0B)};
                g2.setColor(colors[Math.abs(getText().hashCode())%colors.length]);
                g2.fillOval(0,0,getWidth(),getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setFont(new Font("Segoe UI",Font.BOLD,12));
        avatar.setForeground(Color.WHITE);
        avatar.setPreferredSize(new Dimension(36,36));
        row.add(avatar, BorderLayout.WEST);

        JPanel info = new JPanel(new GridLayout(2,1,0,1)); info.setOpaque(false);
        JLabel name = new JLabel(c.getFullName()); name.setFont(new Font("Segoe UI",Font.BOLD,13)); name.setForeground(BankTheme.TEXT_PRIMARY);
        JLabel email = new JLabel(c.getEmail()); email.setFont(BankTheme.FONT_SMALL); email.setForeground(BankTheme.TEXT_SECOND);
        info.add(name); info.add(email);
        row.add(info, BorderLayout.CENTER);

        JLabel kyc = new JLabel(c.getKycStatus());
        kyc.setFont(new Font("Segoe UI",Font.BOLD,11));
        kyc.setForeground(BankTheme.statusColor(c.getKycStatus()));
        kyc.setOpaque(true); kyc.setBackground(BankTheme.statusBg(c.getKycStatus()));
        kyc.setBorder(BorderFactory.createEmptyBorder(3,8,3,8));
        row.add(kyc, BorderLayout.EAST);
        return row;
    }

    // ── Quick Actions ─────────────────────────────────────────────────────────
    private JPanel buildQuickActions() {
        JPanel p = new JPanel(new BorderLayout(0,12));
        p.setBackground(BankTheme.BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BankTheme.BORDER,1),
            BorderFactory.createEmptyBorder(20,20,20,20)));

        JLabel t = new JLabel("Quick Actions"); t.setFont(BankTheme.FONT_HEADING); t.setForeground(BankTheme.TEXT_PRIMARY);
        p.add(t, BorderLayout.NORTH);

        JPanel btns = new JPanel(new GridLayout(4,1,0,10));
        btns.setOpaque(false);
        btns.setBorder(BorderFactory.createEmptyBorder(12,0,0,0));

        // Each button navigates to correct panel
        JButton b1 = makeActionBtn("👥  New Customer",       "Register a new customer",     BankTheme.PRIMARY);
        JButton b2 = makeActionBtn("🏦  Open Account",       "Create a bank account",       BankTheme.ACCENT_BLUE);
        JButton b3 = makeActionBtn("💰  Make a Deposit",     "Deposit funds to account",    BankTheme.SUCCESS);
        JButton b4 = makeActionBtn("📋  View Transactions",  "See all transactions",        BankTheme.TEXT_SECOND);

        b1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (MainFrame.instance != null) {
                    MainFrame.instance.showPanel(new CustomerPanel());
                    // Open the new customer form
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            CustFormDialog dlg = new CustFormDialog(
                                (Frame) SwingUtilities.getWindowAncestor(DashboardPanel.this),
                                null, new CustomerDAO());
                            dlg.setVisible(true);
                            if (dlg.isSaved()) MainFrame.instance.showPanel(new CustomerPanel());
                        }
                    });
                }
            }
        });

        b2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (MainFrame.instance != null) {
                    MainFrame.instance.showPanel(new AccountPanel());
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            AccFormDialog dlg = new AccFormDialog(
                                (Frame) SwingUtilities.getWindowAncestor(DashboardPanel.this),
                                null, new AccountDAO(), new CustomerDAO());
                            dlg.setVisible(true);
                            if (dlg.isSaved()) MainFrame.instance.showPanel(new AccountPanel());
                        }
                    });
                }
            }
        });

        b3.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (MainFrame.instance != null)
                    MainFrame.instance.showPanel(new TransactionPanel());
            }
        });

        b4.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (MainFrame.instance != null)
                    MainFrame.instance.showPanel(new TransactionPanel());
            }
        });

        btns.add(b1); btns.add(b2); btns.add(b3); btns.add(b4);
        p.add(btns, BorderLayout.CENTER);
        return p;
    }

    private JButton makeActionBtn(String text, String sub, Color color) {
        JButton b = new JButton() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) g2.setColor(new Color(color.getRed(),color.getGreen(),color.getBlue(),15));
                else g2.setColor(BankTheme.BG_PAGE);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.setColor(BankTheme.BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                // Left color bar
                g2.setColor(color); g2.fillRoundRect(0,8,3,getHeight()-16,2,2);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setLayout(new BorderLayout(8,0));
        JPanel inner = new JPanel(new GridLayout(2,1,0,1)); inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(0,10,0,0));
        JLabel tl = new JLabel(text); tl.setFont(new Font("Segoe UI",Font.BOLD,13)); tl.setForeground(BankTheme.TEXT_PRIMARY);
        JLabel sl = new JLabel(sub);  sl.setFont(BankTheme.FONT_SMALL); sl.setForeground(BankTheme.TEXT_SECOND);
        inner.add(tl); inner.add(sl);
        b.add(inner, BorderLayout.CENTER);
        JLabel arrow = new JLabel("→"); arrow.setForeground(BankTheme.TEXT_MUTED); arrow.setFont(BankTheme.FONT_LABEL);
        b.add(arrow, BorderLayout.EAST);
        b.setFocusPainted(false); b.setBorderPainted(false); b.setContentAreaFilled(false); b.setOpaque(false);
        b.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ── Load stats ────────────────────────────────────────────────────────────
    private void loadStats() {
        SwingWorker worker = new SwingWorker() {
            int customers, accounts, txnToday;
            BigDecimal deposits, txnVol;
            protected Object doInBackground() throws Exception {
                customers = customerDAO.countAll();
                accounts  = accountDAO.countAll();
                deposits  = accountDAO.totalDeposits();
                txnToday  = transactionDAO.countToday();
                txnVol    = transactionDAO.totalVolumeToday();
                return null;
            }
            protected void done() {
                try {
                    get();
                    NumberFormat cf = NumberFormat.getCurrencyInstance(Locale.US);
                    valCustomers.setText(String.valueOf(customers));
                    valAccounts.setText(String.valueOf(accounts));
                    valDeposits.setText(cf.format(deposits));
                    valTxns.setText(String.valueOf(txnToday));
                } catch (Exception ignored) {}
            }
        };
        worker.execute();
    }
}
