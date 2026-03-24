package banking;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class BankTheme {

    // ── Clean Light Palette (like SlotWise) ───────────────────────────────────
    public static final Color BG_PAGE      = new Color(0xF5, 0xF6, 0xFA);
    public static final Color BG_CARD      = Color.WHITE;
    public static final Color BG_SIDEBAR   = new Color(0x1A, 0x1A, 0x2E);
    public static final Color BG_INPUT     = new Color(0xF8, 0xF9, 0xFC);
    public static final Color BG_ROW_ALT   = new Color(0xF8, 0xF9, 0xFC);
    public static final Color BG_HOVER     = new Color(0xF0, 0xFD, 0xF7);

    public static final Color PRIMARY      = new Color(0x16, 0xA3, 0x4A);  // Green
    public static final Color PRIMARY_DARK = new Color(0x0F, 0x76, 0x34);
    public static final Color PRIMARY_LIGHT= new Color(0xDC, 0xFC, 0xE7);
    public static final Color ACCENT       = new Color(0x16, 0xA3, 0x4A);
    public static final Color ACCENT_BLUE  = new Color(0x38, 0x82, 0xF4);
    public static final Color ACCENT_AMBER = new Color(0xF5, 0x9E, 0x0B);
    public static final Color ACCENT_PURPLE= new Color(0x8B, 0x5C, 0xF6);

    public static final Color SUCCESS      = new Color(0x16, 0xA3, 0x4A);
    public static final Color DANGER       = new Color(0xDC, 0x26, 0x26);
    public static final Color WARNING      = new Color(0xD9, 0x77, 0x06);
    public static final Color INFO         = new Color(0x25, 0x63, 0xEB);

    public static final Color TEXT_PRIMARY = new Color(0x11, 0x18, 0x27);
    public static final Color TEXT_SECOND  = new Color(0x6B, 0x72, 0x80);
    public static final Color TEXT_MUTED   = new Color(0x9C, 0xA3, 0xAF);
    public static final Color BORDER       = new Color(0xE5, 0xE7, 0xEB);
    public static final Color BORDER_FOCUS = new Color(0x16, 0xA3, 0x4A);

    // Legacy aliases so DAOs compile
    public static final Color ACCENT_CYAN  = ACCENT_BLUE;
    public static final Color ACCENT_GOLD  = ACCENT_AMBER;
    public static final Color ACCENT_GREEN = SUCCESS;
    public static final Color ACCENT_PINK  = DANGER;
    public static final Color BG_DARK      = BG_SIDEBAR;
    public static final Color BG_CARD2     = BG_PAGE;
    public static final Color BG_ROW_ALT2  = BG_ROW_ALT;
    public static final Color BORDER_DIM   = BORDER;
    public static final Color BORDER_COLOR = BORDER;
    public static final Color TEXT_SECONDARY = TEXT_SECOND;
    public static final Color PRIMARY_DARK2= BG_SIDEBAR;

    // Fonts
    public static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_HEADING  = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font FONT_LABEL    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL    = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO     = new Font("Consolas",  Font.PLAIN, 12);
    public static final Font FONT_STAT_NUM = new Font("Segoe UI", Font.BOLD,  30);
    public static final Font FONT_NAV      = new Font("Segoe UI", Font.PLAIN, 13);

    // ── Buttons ───────────────────────────────────────────────────────────────
    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(PRIMARY); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setOpaque(true); b.setBorder(BorderFactory.createEmptyBorder(9,18,9,18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton outlineButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(Color.WHITE); b.setForeground(TEXT_PRIMARY);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(8,16,8,16)));
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = primaryButton(text);
        b.setBackground(DANGER); return b;
    }

    public static JButton accentButton(String text) {
        JButton b = primaryButton(text);
        b.setBackground(ACCENT_BLUE); return b;
    }

    public static JButton successButton(String text) {
        JButton b = primaryButton(text);
        b.setBackground(SUCCESS); return b;
    }

    // ── Inputs ────────────────────────────────────────────────────────────────
    public static JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(FONT_BODY); f.setBackground(BG_INPUT);
        f.setForeground(TEXT_PRIMARY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return f;
    }

    public static JComboBox styledCombo(String[] items) {
        JComboBox c = new JComboBox(items);
        c.setFont(FONT_BODY); c.setBackground(Color.WHITE);
        c.setForeground(TEXT_PRIMARY);
        c.setBorder(BorderFactory.createLineBorder(BORDER));
        return c;
    }

    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(TEXT_PRIMARY); return l;
    }

    // ── Cards ─────────────────────────────────────────────────────────────────
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        return p;
    }

    public static JPanel sectionCard(String title) {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        JLabel tl = new JLabel(title);
        tl.setFont(FONT_HEADING); tl.setForeground(TEXT_PRIMARY);
        tl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        tl.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        p.add(tl, BorderLayout.NORTH);
        return p;
    }

    // ── Stat Card (SlotWise style) ────────────────────────────────────────────
    public static JPanel statCard(String emoji, String value, String label, String link, Color numColor) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 16, 20)));

        JLabel emojiL = new JLabel(emoji);
        emojiL.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        p.add(emojiL, BorderLayout.NORTH);

        JLabel valL = new JLabel(value);
        valL.setFont(FONT_STAT_NUM); valL.setForeground(numColor);
        p.add(valL, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(2,1,0,2)); bottom.setOpaque(false);
        JLabel lbl = new JLabel(label); lbl.setFont(FONT_LABEL); lbl.setForeground(TEXT_SECOND);
        JLabel lnk = new JLabel("→ " + link); lnk.setFont(FONT_SMALL); lnk.setForeground(PRIMARY);
        bottom.add(lbl); bottom.add(lnk);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // ── Table ─────────────────────────────────────────────────────────────────
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY); table.setRowHeight(44);
        table.setBackground(BG_CARD); table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(0xDC, 0xFC, 0xE7));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        JTableHeader h = table.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 12));
        h.setBackground(BG_PAGE); h.setForeground(TEXT_SECOND);
        h.setPreferredSize(new Dimension(0, 40));
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setFont(FONT_BODY);
                setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
                if (sel) { setBackground(new Color(0xDC, 0xFC, 0xE7)); setForeground(TEXT_PRIMARY); }
                else     { setBackground(row%2==0?BG_CARD:BG_ROW_ALT); setForeground(TEXT_PRIMARY); }
                return this;
            }
        });
    }

    public static JScrollPane scrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(BG_CARD);
        return sp;
    }

    // ── Status badge ─────────────────────────────────────────────────────────
    public static Color statusColor(String s) {
        if (s == null) return TEXT_MUTED;
        if (s.equals("ACTIVE")||s.equals("COMPLETED")||s.equals("VERIFIED")) return SUCCESS;
        if (s.equals("FROZEN")||s.equals("PENDING"))  return WARNING;
        if (s.equals("CLOSED")||s.equals("FAILED")||s.equals("REJECTED"))    return DANGER;
        return TEXT_MUTED;
    }

    public static Color statusBg(String s) {
        if (s == null) return new Color(0xF3, 0xF4, 0xF6);
        if (s.equals("ACTIVE")||s.equals("COMPLETED")||s.equals("VERIFIED")) return new Color(0xDC,0xFC,0xE7);
        if (s.equals("FROZEN")||s.equals("PENDING"))  return new Color(0xFE,0xF3,0xC7);
        if (s.equals("CLOSED")||s.equals("FAILED")||s.equals("REJECTED"))    return new Color(0xFE,0xE2,0xE2);
        return new Color(0xF3,0xF4,0xF6);
    }

    public static void applyGlobalLAF() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("Panel.background",             BG_PAGE);
            UIManager.put("OptionPane.background",        BG_CARD);
            UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
            UIManager.put("TextField.background",         BG_INPUT);
            UIManager.put("TextField.foreground",         TEXT_PRIMARY);
            UIManager.put("ComboBox.background",          Color.WHITE);
            UIManager.put("ComboBox.foreground",          TEXT_PRIMARY);
            UIManager.put("Label.foreground",             TEXT_PRIMARY);
            UIManager.put("CheckBox.background",          BG_CARD);
            UIManager.put("CheckBox.foreground",          TEXT_PRIMARY);
            UIManager.put("ScrollPane.background",        BG_CARD);
            UIManager.put("Viewport.background",          BG_CARD);
            UIManager.put("PopupMenu.background",         BG_CARD);
            UIManager.put("MenuItem.background",          BG_CARD);
            UIManager.put("MenuItem.foreground",          TEXT_PRIMARY);
            UIManager.put("SplitPane.background",         BG_PAGE);
        } catch (Exception ignored) {}
    }
}
