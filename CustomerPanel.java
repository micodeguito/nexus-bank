package banking;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Date;
import java.util.List;

public class CustomerPanel extends JPanel {
    private final CustomerDAO dao = new CustomerDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    public CustomerPanel() {
        setLayout(new BorderLayout());
        setBackground(BankTheme.BG_PAGE);
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        loadData(null);
    }

    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BankTheme.BG_PAGE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,BankTheme.BORDER),
            BorderFactory.createEmptyBorder(18,28,18,28)));
        JPanel left = new JPanel(new GridLayout(2,1,0,2)); left.setOpaque(false);
        JLabel title = new JLabel("Customers");
        title.setFont(new Font("Segoe UI",Font.BOLD,22)); title.setForeground(BankTheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Manage customer profiles");
        sub.setFont(BankTheme.FONT_LABEL); sub.setForeground(BankTheme.TEXT_SECOND);
        left.add(title); left.add(sub);
        p.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0)); right.setOpaque(false);
        searchField = BankTheme.styledField();
        searchField.setPreferredSize(new Dimension(240,38));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BankTheme.BORDER),
            BorderFactory.createEmptyBorder(0,12,0,12)));
        JButton searchBtn = BankTheme.outlineButton("🔍  Search");
        JButton newBtn    = BankTheme.primaryButton("+ New Customer");
        searchBtn.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { loadData(searchField.getText().trim()); } });
        searchField.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { loadData(searchField.getText().trim()); } });
        newBtn.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { openForm(null); } });
        right.add(searchField); right.add(searchBtn); right.add(newBtn);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JPanel buildContent() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BankTheme.BG_PAGE);
        p.setBorder(BorderFactory.createEmptyBorder(24,28,24,28));

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BankTheme.BG_CARD);
        card.setBorder(BorderFactory.createLineBorder(BankTheme.BORDER,1));

        String[] cols = {"Customer ID","Full Name","Email","Phone","City","KYC Status","Type","Joined"};
        tableModel = new DefaultTableModel(cols,0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        BankTheme.styleTable(table);

        // KYC badge renderer
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t,v,sel,foc,row,col);
                String s = v==null?"":v.toString();
                setForeground(BankTheme.statusColor(s));
                setBackground(sel?new Color(0xDC,0xFC,0xE7):BankTheme.statusBg(s));
                setFont(new Font("Segoe UI",Font.BOLD,11));
                setBorder(BorderFactory.createEmptyBorder(0,16,0,16));
                return this;
            }
        });

        int[] w = {100,160,200,130,100,100,100,100};
        for (int i=0;i<w.length;i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        card.add(BankTheme.scrollPane(table), BorderLayout.CENTER);
        card.add(buildFooter(), BorderLayout.SOUTH);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { if (e.getClickCount()==2) viewSelected(); }
        });
        p.add(card, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildFooter() {
        JPanel fp = new JPanel(new FlowLayout(FlowLayout.LEFT,10,12));
        fp.setBackground(BankTheme.BG_PAGE);
        fp.setBorder(BorderFactory.createMatteBorder(1,0,0,0,BankTheme.BORDER));
        JButton view = BankTheme.outlineButton("👁  View");
        JButton edit = BankTheme.outlineButton("✏  Edit");
        JButton del  = BankTheme.dangerButton("Delete");
        JButton ref  = BankTheme.outlineButton("↻  Refresh");
        view.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { viewSelected(); } });
        edit.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { editSelected(); } });
        del.addActionListener(new ActionListener()  { public void actionPerformed(ActionEvent e) { deleteSelected(); } });
        ref.addActionListener(new ActionListener()  { public void actionPerformed(ActionEvent e) { loadData(null); } });
        fp.add(view); fp.add(edit); fp.add(del);
        fp.add(Box.createHorizontalStrut(16)); fp.add(ref);
        return fp;
    }

    private void loadData(final String keyword) {
        SwingWorker worker = new SwingWorker() {
            List result;
            protected Object doInBackground() throws Exception {
                result = (keyword==null||keyword.isEmpty()) ? dao.findAll() : dao.search(keyword);
                return null;
            }
            protected void done() {
                try { get(); tableModel.setRowCount(0);
                    for (int i=0;i<result.size();i++) {
                        Customer c = (Customer) result.get(i);
                        tableModel.addRow(new Object[]{
                            c.getCustomerId(), c.getFullName(), c.getEmail(), c.getPhone(),
                            c.getCity(), c.getKycStatus(), c.getCustomerType(),
                            c.getCreatedAt()!=null?c.getCreatedAt().toString().substring(0,10):""
                        });
                    }
                } catch (Exception e) { showError(e); }
            }
        };
        worker.execute();
    }

    private void viewSelected() {
        int row = table.getSelectedRow();
        if (row<0) { JOptionPane.showMessageDialog(this,"Please select a customer."); return; }
        try {
            Customer c = dao.findById(tableModel.getValueAt(row,0).toString());
            if (c!=null) new CustDetailDialog((Frame)SwingUtilities.getWindowAncestor(this),c).setVisible(true);
        } catch (Exception e) { showError(e); }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row<0) { JOptionPane.showMessageDialog(this,"Please select a customer."); return; }
        try { openForm(dao.findById(tableModel.getValueAt(row,0).toString())); }
        catch (Exception e) { showError(e); }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row<0) { JOptionPane.showMessageDialog(this,"Please select a customer."); return; }
        String name = tableModel.getValueAt(row,1).toString();
        if (JOptionPane.showConfirmDialog(this,"Delete "+name+"?","Confirm",
                JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION) {
            try { dao.delete(tableModel.getValueAt(row,0).toString()); loadData(null); }
            catch (Exception e) { showError(e); }
        }
    }

    private void openForm(Customer existing) {
        CustFormDialog dlg = new CustFormDialog((Frame)SwingUtilities.getWindowAncestor(this),existing,dao);
        dlg.setVisible(true); if (dlg.isSaved()) loadData(null);
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(this,"Error: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
    }
}

class CustFormDialog extends JDialog {
    private boolean saved = false;
    private final CustomerDAO dao; private final Customer existing;
    private JTextField fnF,lnF,emF,phF,adF,ciF,stF,zpF,dbF,niF;
    private JComboBox kycC, typC;

    public CustFormDialog(Frame owner, Customer existing, CustomerDAO dao) {
        super(owner, existing==null?"New Customer":"Edit Customer", true);
        this.existing=existing; this.dao=dao;
        setSize(520,560); setLocationRelativeTo(owner); buildUI();
        if (existing!=null) populate();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout()); root.setBackground(BankTheme.BG_PAGE);

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(BankTheme.BG_CARD);
        hdr.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,BankTheme.BORDER),
            BorderFactory.createEmptyBorder(16,24,16,24)));
        JLabel t = new JLabel(existing==null?"Register New Customer":"Update Customer");
        t.setFont(new Font("Segoe UI",Font.BOLD,18)); t.setForeground(BankTheme.TEXT_PRIMARY); hdr.add(t);
        root.add(hdr, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BankTheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20,24,10,24));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill=GridBagConstraints.HORIZONTAL; gc.insets=new Insets(4,4,4,4);

        fnF=stField(); lnF=stField(); emF=stField(); phF=stField();
        adF=stField(); ciF=stField(); stF=stField(); zpF=stField();
        dbF=stField(); niF=stField();
        kycC=BankTheme.styledCombo(new String[]{"PENDING","VERIFIED","REJECTED"});
        typC=BankTheme.styledCombo(new String[]{"INDIVIDUAL","BUSINESS"});

        addRow(form,gc,0,"First Name *",fnF,"Last Name *",lnF);
        addRow(form,gc,1,"Email *",emF,"Phone *",phF);
        addRow(form,gc,2,"Address",adF,"City",ciF);
        addRow(form,gc,3,"State",stF,"ZIP Code",zpF);
        addRow(form,gc,4,"Date of Birth (YYYY-MM-DD)",dbF,"National ID",niF);
        addRow(form,gc,5,"KYC Status",kycC,"Customer Type",typC);

        JScrollPane sp = new JScrollPane(form); sp.setBorder(null);
        root.add(sp, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,14));
        footer.setBackground(BankTheme.BG_CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1,0,0,0,BankTheme.BORDER));
        JButton cancel = BankTheme.outlineButton("Cancel");
        JButton save   = BankTheme.primaryButton(existing==null?"Register Customer":"Save Changes");
        cancel.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){dispose();}});
        save.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){doSave();}});
        footer.add(cancel); footer.add(save);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JTextField stField() {
        JTextField f = new JTextField();
        f.setFont(BankTheme.FONT_BODY); f.setBackground(BankTheme.BG_INPUT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BankTheme.BORDER),
            BorderFactory.createEmptyBorder(8,10,8,10)));
        return f;
    }

    private void addRow(JPanel p, GridBagConstraints gc, int row, String l1, JComponent c1, String l2, JComponent c2) {
        gc.gridy=row*2; gc.gridx=0; gc.weightx=0; p.add(BankTheme.fieldLabel(l1),gc);
        gc.gridx=1; gc.weightx=1; p.add(c1,gc);
        gc.gridx=2; gc.weightx=0; p.add(BankTheme.fieldLabel(l2),gc);
        gc.gridx=3; gc.weightx=1; p.add(c2,gc);
    }

    private void populate() {
        fnF.setText(existing.getFirstName()); lnF.setText(existing.getLastName());
        emF.setText(existing.getEmail()); phF.setText(existing.getPhone());
        adF.setText(existing.getAddress()!=null?existing.getAddress():"");
        ciF.setText(existing.getCity()!=null?existing.getCity():"");
        stF.setText(existing.getState()!=null?existing.getState():"");
        zpF.setText(existing.getZipCode()!=null?existing.getZipCode():"");
        dbF.setText(existing.getDateOfBirth()!=null?existing.getDateOfBirth().toString():"");
        niF.setText(existing.getNationalId()!=null?existing.getNationalId():"");
        kycC.setSelectedItem(existing.getKycStatus()); typC.setSelectedItem(existing.getCustomerType());
    }

    private void doSave() {
        if (fnF.getText().trim().isEmpty()||lnF.getText().trim().isEmpty()||
            emF.getText().trim().isEmpty()||phF.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,"Please fill all required (*) fields.","Validation",JOptionPane.WARNING_MESSAGE); return;
        }
        try {
            Customer c = existing!=null?existing:new Customer();
            if (existing==null) c.setCustomerId(dao.generateId());
            c.setFirstName(fnF.getText().trim()); c.setLastName(lnF.getText().trim());
            c.setEmail(emF.getText().trim()); c.setPhone(phF.getText().trim());
            c.setAddress(adF.getText().trim()); c.setCity(ciF.getText().trim());
            c.setState(stF.getText().trim()); c.setZipCode(zpF.getText().trim());
            String dob=dbF.getText().trim(); c.setDateOfBirth(dob.isEmpty()?null:Date.valueOf(dob));
            c.setNationalId(niF.getText().trim());
            c.setKycStatus(kycC.getSelectedItem().toString()); c.setCustomerType(typC.getSelectedItem().toString());
            if (existing==null?dao.insert(c):dao.update(c)) {
                saved=true;
                JOptionPane.showMessageDialog(this,(existing==null?"Customer registered! ID: ":"Updated: ")+c.getCustomerId());
                dispose();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }
    public boolean isSaved() { return saved; }
}

class CustDetailDialog extends JDialog {
    public CustDetailDialog(Frame owner, Customer c) {
        super(owner,"Customer Profile",true);
        setSize(420,440); setLocationRelativeTo(owner);
        JPanel root = new JPanel(new BorderLayout()); root.setBackground(BankTheme.BG_PAGE);
        JPanel hdr  = new JPanel(new BorderLayout(12,0)); hdr.setBackground(BankTheme.BG_CARD);
        hdr.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,BankTheme.BORDER),
            BorderFactory.createEmptyBorder(20,24,20,24)));

        // Avatar
        JLabel av = new JLabel((c.getFirstName().isEmpty()?"?":String.valueOf(c.getFirstName().charAt(0)))+
                               (c.getLastName().isEmpty()?"":String.valueOf(c.getLastName().charAt(0))), SwingConstants.CENTER) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BankTheme.PRIMARY); g2.fillOval(0,0,getWidth(),getHeight()); g2.dispose(); super.paintComponent(g);
            }
        };
        av.setFont(new Font("Segoe UI",Font.BOLD,18)); av.setForeground(Color.WHITE);
        av.setPreferredSize(new Dimension(50,50));
        hdr.add(av, BorderLayout.WEST);
        JPanel info = new JPanel(new GridLayout(2,1,0,4)); info.setOpaque(false);
        JLabel name = new JLabel(c.getFullName()); name.setFont(new Font("Segoe UI",Font.BOLD,18)); name.setForeground(BankTheme.TEXT_PRIMARY);
        JLabel id   = new JLabel(c.getCustomerId()+" · "+c.getCustomerType()); id.setFont(BankTheme.FONT_SMALL); id.setForeground(BankTheme.TEXT_SECOND);
        info.add(name); info.add(id); hdr.add(info, BorderLayout.CENTER);
        root.add(hdr, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(0,2,0,12)); body.setBackground(BankTheme.BG_CARD);
        body.setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        addRow(body,"Email",c.getEmail()); addRow(body,"Phone",c.getPhone());
        addRow(body,"Address",c.getAddress()); addRow(body,"City / State",c.getCity()+", "+c.getState());
        addRow(body,"ZIP",c.getZipCode()); addRow(body,"DOB",c.getDateOfBirth()!=null?c.getDateOfBirth().toString():"—");
        addRow(body,"National ID",c.getNationalId()); addRow(body,"KYC Status",c.getKycStatus());
        addRow(body,"Joined",c.getCreatedAt()!=null?c.getCreatedAt().toString().substring(0,10):"—");
        root.add(body, BorderLayout.CENTER);

        JButton close = BankTheme.primaryButton("Close");
        close.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){dispose();}});
        JPanel fp = new JPanel(new FlowLayout(FlowLayout.RIGHT,20,14)); fp.setBackground(BankTheme.BG_CARD);
        fp.setBorder(BorderFactory.createMatteBorder(1,0,0,0,BankTheme.BORDER)); fp.add(close);
        root.add(fp, BorderLayout.SOUTH); setContentPane(root);
    }
    private void addRow(JPanel p, String k, String v) {
        JLabel kl=new JLabel(k); kl.setFont(new Font("Segoe UI",Font.BOLD,12)); kl.setForeground(BankTheme.TEXT_MUTED);
        JLabel vl=new JLabel(v!=null?v:"—"); vl.setFont(BankTheme.FONT_LABEL); vl.setForeground(BankTheme.TEXT_PRIMARY);
        p.add(kl); p.add(vl);
    }
}
