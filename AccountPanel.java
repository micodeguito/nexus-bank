package banking;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

public class AccountPanel extends JPanel {
    private final AccountDAO  accountDAO  = new AccountDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    public AccountPanel() {
        setLayout(new BorderLayout()); setBackground(BankTheme.BG_PAGE);
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        loadData(null);
    }

    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(BankTheme.BG_PAGE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,BankTheme.BORDER),
            BorderFactory.createEmptyBorder(18,28,18,28)));
        JPanel left = new JPanel(new GridLayout(2,1,0,2)); left.setOpaque(false);
        JLabel title = new JLabel("Accounts"); title.setFont(new Font("Segoe UI",Font.BOLD,22)); title.setForeground(BankTheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Manage bank accounts"); sub.setFont(BankTheme.FONT_LABEL); sub.setForeground(BankTheme.TEXT_SECOND);
        left.add(title); left.add(sub); p.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0)); right.setOpaque(false);
        searchField = BankTheme.styledField(); searchField.setPreferredSize(new Dimension(220,38));
        JButton sb = BankTheme.outlineButton("🔍  Search"), nb = BankTheme.primaryButton("+ Open Account");
        sb.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){loadData(searchField.getText().trim());}});
        searchField.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){loadData(searchField.getText().trim());}});
        nb.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){openForm(null);}});
        right.add(searchField); right.add(sb); right.add(nb); p.add(right, BorderLayout.EAST);
        return p;
    }

    private JPanel buildContent() {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(BankTheme.BG_PAGE); p.setBorder(BorderFactory.createEmptyBorder(24,28,24,28));
        JPanel card = new JPanel(new BorderLayout()); card.setBackground(BankTheme.BG_CARD); card.setBorder(BorderFactory.createLineBorder(BankTheme.BORDER,1));
        String[] cols = {"Account ID","Customer","Type","Balance (PHP)","Interest %","Status","Currency","Opened"};
        tableModel = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        table = new JTable(tableModel); BankTheme.styleTable(table);

        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(t,v,sel,foc,row,col);
                String s=v==null?"":v.toString();
                setForeground(BankTheme.statusColor(s));
                setBackground(sel?new Color(0xDC,0xFC,0xE7):BankTheme.statusBg(s));
                setFont(new Font("Segoe UI",Font.BOLD,11));
                setBorder(BorderFactory.createEmptyBorder(0,16,0,16)); return this;}});

        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(t,v,sel,foc,row,col);
                setHorizontalAlignment(SwingConstants.RIGHT); setFont(new Font("Segoe UI",Font.BOLD,13));
                setBorder(BorderFactory.createEmptyBorder(0,16,0,20));
                if(!sel) setBackground(row%2==0?BankTheme.BG_CARD:BankTheme.BG_ROW_ALT); return this;}});

        int[] w={120,160,100,130,90,90,80,100}; for(int i=0;i<w.length;i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        card.add(BankTheme.scrollPane(table), BorderLayout.CENTER); card.add(buildFooter(), BorderLayout.SOUTH);
        p.add(card, BorderLayout.CENTER); return p;
    }

    private JPanel buildFooter() {
        JPanel fp = new JPanel(new FlowLayout(FlowLayout.LEFT,10,12)); fp.setBackground(BankTheme.BG_PAGE);
        fp.setBorder(BorderFactory.createMatteBorder(1,0,0,0,BankTheme.BORDER));
        JButton edit=BankTheme.outlineButton("✏  Edit"), close=BankTheme.dangerButton("Close Account"), hist=BankTheme.outlineButton("📋  History"), ref=BankTheme.outlineButton("↻  Refresh");
        edit.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){editSelected();}});
        close.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){closeSelected();}});
        hist.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){viewHistory();}});
        ref.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){loadData(null);}});
        fp.add(edit); fp.add(hist); fp.add(close); fp.add(Box.createHorizontalStrut(16)); fp.add(ref);
        return fp;
    }

    private void loadData(final String keyword) {
        SwingWorker w = new SwingWorker(){
            List result;
            protected Object doInBackground() throws Exception{result=(keyword==null||keyword.isEmpty())?accountDAO.findAll():accountDAO.search(keyword);return null;}
            protected void done(){
                try{get();tableModel.setRowCount(0);
                    for(int i=0;i<result.size();i++){Account a=(Account)result.get(i);
                        tableModel.addRow(new Object[]{a.getAccountId(),a.getCustomerName(),a.getAccountType(),String.format("%,.2f",a.getBalance()),a.getInterestRate()+"%",a.getStatus(),a.getCurrency(),a.getOpenedDate()!=null?a.getOpenedDate().toString():""});
                    }
                }catch(Exception e){JOptionPane.showMessageDialog(AccountPanel.this,"Error: "+e.getMessage());}
            }
        };
        w.execute();
    }

    private void editSelected(){
        int row=table.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Please select an account.");return;}
        try{Account a=accountDAO.findById(tableModel.getValueAt(row,0).toString());if(a!=null)openForm(a);}catch(Exception e){JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());}
    }
    private void closeSelected(){
        int row=table.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Please select an account.");return;}
        if(JOptionPane.showConfirmDialog(this,"Close account "+tableModel.getValueAt(row,0)+"?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            try{accountDAO.close(tableModel.getValueAt(row,0).toString());loadData(null);JOptionPane.showMessageDialog(this,"Account closed.");}catch(Exception e){JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());}
        }
    }
    private void viewHistory(){
        int row=table.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Please select an account.");return;}
        new AccHistDialog((Frame)SwingUtilities.getWindowAncestor(this),tableModel.getValueAt(row,0).toString()).setVisible(true);
    }
    private void openForm(Account existing){
        AccFormDialog dlg=new AccFormDialog((Frame)SwingUtilities.getWindowAncestor(this),existing,accountDAO,customerDAO);
        dlg.setVisible(true);if(dlg.isSaved())loadData(null);
    }
}

class AccFormDialog extends JDialog {
    private boolean saved=false;
    private final AccountDAO accountDAO; private final CustomerDAO customerDAO; private final Account existing;
    private JComboBox customerCombo,typeCombo,statusCombo,currencyCombo;
    private JTextField balanceField,rateField,openedField;
    private List customers;

    public AccFormDialog(Frame owner,Account existing,AccountDAO aDAO,CustomerDAO cDAO){
        super(owner,existing==null?"Open New Account":"Edit Account",true);
        this.existing=existing;this.accountDAO=aDAO;this.customerDAO=cDAO;
        setSize(460,400);setLocationRelativeTo(owner);buildUI();if(existing!=null)populate();
    }

    private void buildUI(){
        JPanel root=new JPanel(new BorderLayout());root.setBackground(BankTheme.BG_PAGE);
        JPanel hdr=new JPanel(new BorderLayout());hdr.setBackground(BankTheme.BG_CARD);
        hdr.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,BankTheme.BORDER),BorderFactory.createEmptyBorder(16,24,16,24)));
        JLabel t=new JLabel(existing==null?"Open New Account":"Edit Account");t.setFont(new Font("Segoe UI",Font.BOLD,18));t.setForeground(BankTheme.TEXT_PRIMARY);hdr.add(t);root.add(hdr,BorderLayout.NORTH);

        JPanel form=new JPanel(new GridBagLayout());form.setBackground(BankTheme.BG_CARD);form.setBorder(BorderFactory.createEmptyBorder(20,24,10,24));
        GridBagConstraints gc=new GridBagConstraints();gc.fill=GridBagConstraints.HORIZONTAL;gc.insets=new Insets(5,4,5,4);

        String[] cnames={"Loading..."};
        try{customers=customerDAO.findAll();cnames=new String[customers.size()];
            for(int i=0;i<customers.size();i++){Customer c=(Customer)customers.get(i);cnames[i]=c.getCustomerId()+" — "+c.getFullName();}
        }catch(Exception ignored){}
        customerCombo=BankTheme.styledCombo(cnames);
        typeCombo=BankTheme.styledCombo(new String[]{"SAVINGS","CHECKING","LOAN","CREDIT"});
        statusCombo=BankTheme.styledCombo(new String[]{"ACTIVE","INACTIVE","FROZEN"});
        currencyCombo=BankTheme.styledCombo(new String[]{"PHP","USD","EUR","GBP","JPY"});
        balanceField=BankTheme.styledField();rateField=BankTheme.styledField();
        openedField=BankTheme.styledField();openedField.setText(new Date(System.currentTimeMillis()).toString());

        int row=0;
        addRow(form,gc,row++,"Customer *",customerCombo);addRow(form,gc,row++,"Account Type *",typeCombo);
        addRow(form,gc,row++,"Initial Balance",balanceField);addRow(form,gc,row++,"Interest Rate (%)",rateField);
        addRow(form,gc,row++,"Currency",currencyCombo);addRow(form,gc,row++,"Status",statusCombo);
        addRow(form,gc,row,"Opened Date",openedField);
        if(existing!=null){customerCombo.setEnabled(false);balanceField.setEnabled(false);}

        JScrollPane sp=new JScrollPane(form);sp.setBorder(null);root.add(sp,BorderLayout.CENTER);
        JPanel footer=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,14));footer.setBackground(BankTheme.BG_CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1,0,0,0,BankTheme.BORDER));
        JButton cancel=BankTheme.outlineButton("Cancel"),save=BankTheme.primaryButton(existing==null?"Open Account":"Save Changes");
        cancel.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){dispose();}});
        save.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){doSave();}});
        footer.add(cancel);footer.add(save);root.add(footer,BorderLayout.SOUTH);setContentPane(root);
    }

    private void addRow(JPanel p,GridBagConstraints gc,int row,String label,JComponent comp){
        gc.gridy=row;gc.gridx=0;gc.weightx=0;p.add(BankTheme.fieldLabel(label),gc);gc.gridx=1;gc.weightx=1;p.add(comp,gc);
    }

    private void populate(){
        if(customers!=null)for(int i=0;i<customers.size();i++){Customer c=(Customer)customers.get(i);if(c.getCustomerId().equals(existing.getCustomerId())){customerCombo.setSelectedIndex(i);break;}}
        typeCombo.setSelectedItem(existing.getAccountType());balanceField.setText(existing.getBalance().toPlainString());
        rateField.setText(existing.getInterestRate().toPlainString());currencyCombo.setSelectedItem(existing.getCurrency());
        statusCombo.setSelectedItem(existing.getStatus());openedField.setText(existing.getOpenedDate()!=null?existing.getOpenedDate().toString():"");
    }

    private void doSave(){
        try{
            Account a=existing!=null?existing:new Account();
            if(existing==null){
                int idx=customerCombo.getSelectedIndex(); Customer c=(Customer)customers.get(idx);
                a.setCustomerId(c.getCustomerId());a.setAccountId(accountDAO.generateId());
                a.setBalance(balanceField.getText().isEmpty()?BigDecimal.ZERO:new BigDecimal(balanceField.getText()));
            }
            a.setAccountType(typeCombo.getSelectedItem().toString());
            a.setInterestRate(rateField.getText().isEmpty()?BigDecimal.ZERO:new BigDecimal(rateField.getText()));
            a.setCreditLimit(BigDecimal.ZERO);a.setCurrency(currencyCombo.getSelectedItem().toString());
            a.setStatus(statusCombo.getSelectedItem().toString());a.setOpenedDate(Date.valueOf(openedField.getText().trim()));
            if(existing==null?accountDAO.insert(a):accountDAO.update(a)){saved=true;JOptionPane.showMessageDialog(this,"Account saved: "+a.getAccountId());dispose();}
        }catch(Exception e){JOptionPane.showMessageDialog(this,"Error: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
    }
    public boolean isSaved(){return saved;}
}

class AccHistDialog extends JDialog {
    public AccHistDialog(Frame owner,String accountId){
        super(owner,"Transaction History — "+accountId,true);setSize(780,440);setLocationRelativeTo(owner);
        JPanel root=new JPanel(new BorderLayout());root.setBackground(BankTheme.BG_PAGE);
        JPanel hdr=new JPanel(new BorderLayout());hdr.setBackground(BankTheme.BG_CARD);
        hdr.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,BankTheme.BORDER),BorderFactory.createEmptyBorder(16,24,16,24)));
        JLabel t=new JLabel("Transaction History: "+accountId);t.setFont(new Font("Segoe UI",Font.BOLD,16));t.setForeground(BankTheme.TEXT_PRIMARY);hdr.add(t);root.add(hdr,BorderLayout.NORTH);
        String[] cols={"TXN ID","Type","Amount","Account","Status","Date"};
        DefaultTableModel model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable table=new JTable(model);BankTheme.styleTable(table);
        try{List txns=new TransactionDAO().findByAccount(accountId);
            for(int i=0;i<txns.size();i++){Transaction txn=(Transaction)txns.get(i);
                String acct=txn.getToAccountId()!=null?txn.getToAccountId():txn.getFromAccountId()!=null?txn.getFromAccountId():"—";
                model.addRow(new Object[]{txn.getTransactionId(),txn.getTransactionType(),String.format("%,.2f",txn.getAmount()),acct,txn.getStatus(),txn.getProcessedAt()!=null?txn.getProcessedAt().toString().substring(0,16):""});}
        }catch(Exception e){JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());}
        root.add(BankTheme.scrollPane(table),BorderLayout.CENTER);
        JButton close=BankTheme.primaryButton("Close");close.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){dispose();}});
        JPanel fp=new JPanel(new FlowLayout(FlowLayout.RIGHT,20,14));fp.setBackground(BankTheme.BG_CARD);fp.setBorder(BorderFactory.createMatteBorder(1,0,0,0,BankTheme.BORDER));fp.add(close);root.add(fp,BorderLayout.SOUTH);setContentPane(root);
    }
}
