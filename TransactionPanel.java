package banking;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.util.List;

public class TransactionPanel extends JPanel {
    private final TransactionDAO txnDAO     = new TransactionDAO();
    private final AccountDAO     accountDAO = new AccountDAO();
    private DefaultTableModel    tableModel;
    private JTable               table;

    // Form fields
    private JComboBox  typeCombo;
    private JTextField accountField, amountField, descField;
    private JLabel     balanceLabel, statusLabel;
    private JTextArea  receiptArea;

    public TransactionPanel() {
        setLayout(new BorderLayout());
        setBackground(BankTheme.BG_PAGE);
        add(buildTopBar(),   BorderLayout.NORTH);
        add(buildContent(),  BorderLayout.CENTER);
        loadHistory();
    }

    // ── Top bar ───────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BankTheme.BG_PAGE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,BankTheme.BORDER),
            BorderFactory.createEmptyBorder(18,28,18,28)));
        JPanel left = new JPanel(new GridLayout(2,1,0,2)); left.setOpaque(false);
        JLabel title = new JLabel("Transactions");
        title.setFont(new Font("Segoe UI",Font.BOLD,22)); title.setForeground(BankTheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Process deposits and withdrawals");
        sub.setFont(BankTheme.FONT_LABEL); sub.setForeground(BankTheme.TEXT_SECOND);
        left.add(title); left.add(sub);
        p.add(left, BorderLayout.WEST);
        return p;
    }

    // ── Content: form + history ────────────────────────────────────────────────
    private JPanel buildContent() {
        JPanel p = new JPanel(new BorderLayout(20,0));
        p.setBackground(BankTheme.BG_PAGE);
        p.setBorder(BorderFactory.createEmptyBorder(24,28,24,28));
        p.add(buildForm(),    BorderLayout.WEST);
        p.add(buildHistory(), BorderLayout.CENTER);
        return p;
    }

    // ── Transaction Form ──────────────────────────────────────────────────────
    private JPanel buildForm() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setPreferredSize(new Dimension(360, 0));
        outer.setBackground(BankTheme.BG_CARD);
        outer.setBorder(BorderFactory.createLineBorder(BankTheme.BORDER,1));

        // Form header
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(BankTheme.BG_PAGE);
        hdr.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,BankTheme.BORDER),
            BorderFactory.createEmptyBorder(14,20,14,20)));
        JLabel ht = new JLabel("New Transaction");
        ht.setFont(BankTheme.FONT_HEADING); ht.setForeground(BankTheme.TEXT_PRIMARY); hdr.add(ht);
        outer.add(hdr, BorderLayout.NORTH);

        // Form body
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BankTheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1; gc.insets = new Insets(0,0,14,0);

        // Transaction Type - only Deposit and Withdrawal
        gc.gridy=0;
        form.add(BankTheme.fieldLabel("Transaction Type"), gc);
        gc.gridy=1; gc.insets = new Insets(4,0,16,0);
        typeCombo = BankTheme.styledCombo(new String[]{"DEPOSIT","WITHDRAWAL"});
        typeCombo.setPreferredSize(new Dimension(0,40));
        form.add(typeCombo, gc);
        typeCombo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { updateTypeUI(); }
        });

        // Account ID
        gc.gridy=2; gc.insets = new Insets(0,0,4,0);
        form.add(BankTheme.fieldLabel("Account ID"), gc);
        gc.gridy=3; gc.insets = new Insets(4,0,4,0);
        JPanel accRow = new JPanel(new BorderLayout(8,0)); accRow.setOpaque(false);
        accountField = BankTheme.styledField();
        accountField.setPreferredSize(new Dimension(0,40));
        JButton lookupBtn = BankTheme.outlineButton("Look Up");
        lookupBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { lookupAccount(); }
        });
        accRow.add(accountField, BorderLayout.CENTER);
        accRow.add(lookupBtn, BorderLayout.EAST);
        gc.gridy=3; form.add(accRow, gc);

        // Balance display
        gc.gridy=4; gc.insets = new Insets(6,0,16,0);
        balanceLabel = new JLabel("Enter account ID to see balance");
        balanceLabel.setFont(BankTheme.FONT_SMALL); balanceLabel.setForeground(BankTheme.TEXT_MUTED);
        form.add(balanceLabel, gc);

        // Amount
        gc.gridy=5; gc.insets = new Insets(0,0,4,0);
        form.add(BankTheme.fieldLabel("Amount (PHP)"), gc);
        gc.gridy=6; gc.insets = new Insets(4,0,16,0);
        amountField = BankTheme.styledField();
        amountField.setPreferredSize(new Dimension(0,40));
        form.add(amountField, gc);

        // Description
        gc.gridy=7; gc.insets = new Insets(0,0,4,0);
        form.add(BankTheme.fieldLabel("Description (optional)"), gc);
        gc.gridy=8; gc.insets = new Insets(4,0,20,0);
        descField = BankTheme.styledField();
        descField.setPreferredSize(new Dimension(0,40));
        form.add(descField, gc);

        // Status
        gc.gridy=9; gc.insets = new Insets(0,0,8,0);
        statusLabel = new JLabel(" ");
        statusLabel.setFont(BankTheme.FONT_SMALL); form.add(statusLabel, gc);

        // Process button
        gc.gridy=10; gc.insets = new Insets(0,0,0,0);
        JButton processBtn = BankTheme.primaryButton("Process Transaction");
        processBtn.setPreferredSize(new Dimension(0,44));
        processBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { processTransaction(); }
        });
        form.add(processBtn, gc);

        // Receipt
        gc.gridy=11; gc.insets = new Insets(16,0,0,0);
        receiptArea = new JTextArea(5,0);
        receiptArea.setFont(BankTheme.FONT_MONO);
        receiptArea.setBackground(BankTheme.BG_PAGE);
        receiptArea.setForeground(BankTheme.TEXT_SECOND);
        receiptArea.setEditable(false);
        receiptArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BankTheme.BORDER),
            BorderFactory.createEmptyBorder(10,12,10,12)));
        receiptArea.setVisible(false);
        form.add(receiptArea, gc);

        // Filler
        gc.gridy=12; gc.weighty=1;
        form.add(Box.createVerticalGlue(), gc);

        JScrollPane sp = new JScrollPane(form);
        sp.setBorder(null); sp.getViewport().setBackground(BankTheme.BG_CARD);
        outer.add(sp, BorderLayout.CENTER);
        return outer;
    }

    private void updateTypeUI() {
        String type = typeCombo.getSelectedItem().toString();
        balanceLabel.setText("Enter account ID to see balance");
        balanceLabel.setForeground(BankTheme.TEXT_MUTED);
        accountField.setText(""); amountField.setText(""); statusLabel.setText(" ");
    }

    private void lookupAccount() {
        String id = accountField.getText().trim();
        if (id.isEmpty()) { balanceLabel.setText("Please enter an account ID."); return; }
        try {
            Account a = accountDAO.findById(id);
            if (a != null) {
                balanceLabel.setText("Balance: PHP " + String.format("%,.2f", a.getBalance()) +
                    "  |  " + a.getAccountType() + "  |  " + a.getStatus());
                balanceLabel.setForeground("ACTIVE".equals(a.getStatus()) ? BankTheme.SUCCESS : BankTheme.DANGER);
            } else {
                balanceLabel.setText("Account not found.");
                balanceLabel.setForeground(BankTheme.DANGER);
            }
        } catch (Exception e) { balanceLabel.setText("Error: " + e.getMessage()); }
    }

    private void processTransaction() {
        String type   = typeCombo.getSelectedItem().toString();
        String accId  = accountField.getText().trim();
        String amtStr = amountField.getText().trim();

        if (accId.isEmpty()) { setStatus("Please enter an account ID.", BankTheme.DANGER); return; }
        if (amtStr.isEmpty()){ setStatus("Please enter an amount.", BankTheme.DANGER); return; }

        final BigDecimal amount;
        try { amount = new BigDecimal(amtStr); }
        catch (Exception e) { setStatus("Invalid amount. Use numbers only.", BankTheme.DANGER); return; }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            setStatus("Amount must be greater than zero.", BankTheme.DANGER); return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            type + " of PHP " + String.format("%,.2f", amount) + "\nAccount: " + accId + "\n\nProceed?",
            "Confirm Transaction", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        final Transaction t = new Transaction();
        t.setTransactionType(type);
        if (type.equals("DEPOSIT"))    t.setToAccountId(accId);
        else                           t.setFromAccountId(accId);
        t.setAmount(amount);
        t.setDescription(descField.getText().trim());

        SwingWorker worker = new SwingWorker() {
            String txnId;
            protected Object doInBackground() throws Exception { txnId = txnDAO.process(t); return null; }
            protected void done() {
                try {
                    get();
                    setStatus("✓  Transaction successful! ID: " + txnId, BankTheme.SUCCESS);
                    receiptArea.setText(
                        "NEXUS BANK RECEIPT\n" +
                        "----------------------------\n" +
                        "ID:     " + txnId + "\n" +
                        "Type:   " + type + "\n" +
                        "Acct:   " + accId + "\n" +
                        "Amount: PHP " + String.format("%,.2f", amount) + "\n" +
                        "Status: COMPLETED\n" +
                        "Time:   " + new java.util.Date().toString().substring(0,19)
                    );
                    receiptArea.setVisible(true);
                    loadHistory();
                    lookupAccount(); // refresh balance
                    amountField.setText(""); descField.setText("");
                } catch (Exception e) {
                    String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                    setStatus("✗  " + msg, BankTheme.DANGER);
                    receiptArea.setVisible(false);
                }
            }
        };
        worker.execute();
    }

    private void setStatus(String msg, Color color) {
        statusLabel.setText(msg); statusLabel.setForeground(color);
    }

    // ── Transaction History ───────────────────────────────────────────────────
    private JPanel buildHistory() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BankTheme.BG_CARD);
        p.setBorder(BorderFactory.createLineBorder(BankTheme.BORDER,1));

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(BankTheme.BG_PAGE);
        hdr.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,BankTheme.BORDER),
            BorderFactory.createEmptyBorder(14,20,14,20)));
        JPanel hdrLeft = new JPanel(new BorderLayout(12,0)); hdrLeft.setOpaque(false);
        JLabel ht = new JLabel("Transaction History");
        ht.setFont(BankTheme.FONT_HEADING); ht.setForeground(BankTheme.TEXT_PRIMARY);
        JButton ref = BankTheme.outlineButton("↻ Refresh");
        ref.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { loadHistory(); } });
        hdrLeft.add(ht, BorderLayout.CENTER);
        hdr.add(hdrLeft, BorderLayout.WEST); hdr.add(ref, BorderLayout.EAST);
        p.add(hdr, BorderLayout.NORTH);

        String[] cols = {"Transaction ID","Type","Amount (PHP)","Account","Status","Date & Time"};
        tableModel = new DefaultTableModel(cols,0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        BankTheme.styleTable(table);

        // Status badge renderer
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t,v,sel,foc,row,col);
                String s = v==null?"":v.toString();
                setForeground(BankTheme.statusColor(s));
                setBackground(sel? new Color(0xDC,0xFC,0xE7) : BankTheme.statusBg(s));
                setFont(new Font("Segoe UI",Font.BOLD,11));
                setBorder(BorderFactory.createEmptyBorder(0,16,0,16));
                return this;
            }
        });

        // Type renderer
        table.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t,v,sel,foc,row,col);
                String s = v==null?"":v.toString();
                String icon = s.equals("DEPOSIT") ? "↓ " : "↑ ";
                setText(icon + s);
                setForeground(s.equals("DEPOSIT") ? BankTheme.SUCCESS : BankTheme.DANGER);
                setFont(new Font("Segoe UI",Font.BOLD,12));
                setBorder(BorderFactory.createEmptyBorder(0,16,0,16));
                if (!sel) setBackground(row%2==0?BankTheme.BG_CARD:BankTheme.BG_ROW_ALT);
                return this;
            }
        });

        // Amount right-align
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t,v,sel,foc,row,col);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setFont(new Font("Segoe UI",Font.BOLD,13));
                setBorder(BorderFactory.createEmptyBorder(0,16,0,20));
                if (!sel) setBackground(row%2==0?BankTheme.BG_CARD:BankTheme.BG_ROW_ALT);
                return this;
            }
        });

        int[] w = {130,110,120,120,100,160};
        for (int i=0;i<w.length;i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        p.add(BankTheme.scrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private void loadHistory() {
        SwingWorker worker = new SwingWorker() {
            List result;
            protected Object doInBackground() throws Exception { result = txnDAO.findAll(200); return null; }
            protected void done() {
                try {
                    get(); tableModel.setRowCount(0);
                    for (int i=0;i<result.size();i++) {
                        Transaction t = (Transaction) result.get(i);
                        String acct = t.getToAccountId()!=null ? t.getToAccountId() :
                                     (t.getFromAccountId()!=null ? t.getFromAccountId() : "—");
                        tableModel.addRow(new Object[]{
                            t.getTransactionId(), t.getTransactionType(),
                            String.format("%,.2f", t.getAmount()),
                            acct, t.getStatus(),
                            t.getProcessedAt()!=null?t.getProcessedAt().toString().substring(0,16):""
                        });
                    }
                } catch (Exception ignored) {}
            }
        };
        worker.execute();
    }
}
