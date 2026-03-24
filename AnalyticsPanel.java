package banking;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.sql.*;
import java.util.*;

public class AnalyticsPanel extends JPanel {
    public AnalyticsPanel() {
        setLayout(new BorderLayout()); setBackground(BankTheme.BG_PAGE);
        add(buildTopBar(), BorderLayout.NORTH);
        JPanel content = new JPanel(new GridLayout(2,2,20,20));
        content.setOpaque(false); content.setBorder(BorderFactory.createEmptyBorder(24,28,24,28));
        content.add(wrapChart("Accounts by Type",     new PieChart("account_type","accounts")));
        content.add(wrapChart("Transactions by Type", new BarChart()));
        content.add(wrapChart("Customer KYC Status",  new PieChart("kyc_status","customers")));
        content.add(wrapChart("Account Status",       new PieChart("status","accounts")));
        add(content, BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(BankTheme.BG_PAGE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,BankTheme.BORDER),BorderFactory.createEmptyBorder(18,28,18,28)));
        JPanel left = new JPanel(new GridLayout(2,1,0,2)); left.setOpaque(false);
        JLabel title = new JLabel("Analytics"); title.setFont(new Font("Segoe UI",Font.BOLD,22)); title.setForeground(BankTheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Real-time charts and statistics"); sub.setFont(BankTheme.FONT_LABEL); sub.setForeground(BankTheme.TEXT_SECOND);
        left.add(title); left.add(sub); p.add(left, BorderLayout.WEST);
        return p;
    }

    private JPanel wrapChart(String title, JComponent chart) {
        JPanel p = new JPanel(new BorderLayout(0,12)); p.setBackground(BankTheme.BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BankTheme.BORDER,1),BorderFactory.createEmptyBorder(20,20,20,20)));
        JLabel tl = new JLabel(title); tl.setFont(BankTheme.FONT_HEADING); tl.setForeground(BankTheme.TEXT_PRIMARY);
        tl.setBorder(BorderFactory.createMatteBorder(0,0,1,0,BankTheme.BORDER));
        p.add(tl, BorderLayout.NORTH); p.add(chart, BorderLayout.CENTER); return p;
    }
}

class PieChart extends JPanel {
    private final Map data = new LinkedHashMap();
    private static final Color[] COLORS = {
        new Color(0x16,0xA3,0x4A), new Color(0x38,0x82,0xF4),
        new Color(0x8B,0x5C,0xF6), new Color(0xF5,0x9E,0x0B),
        new Color(0xDC,0x26,0x26), new Color(0x06,0xB6,0xD4)
    };

    public PieChart(String col, String tbl) {
        setOpaque(false);
        try { Connection c=DatabaseConnection.getInstance().getConnection();
            ResultSet rs=c.createStatement().executeQuery("SELECT "+col+",COUNT(*) FROM "+tbl+" GROUP BY "+col);
            while(rs.next()) data.put(rs.getString(1), rs.getInt(2));
        } catch(Exception ignored) {}
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g); if(data.isEmpty()){
            g.setFont(BankTheme.FONT_LABEL); g.setColor(BankTheme.TEXT_MUTED); g.drawString("No data",10,40); return;
        }
        Graphics2D g2=(Graphics2D)g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        int total=0; for(Object v:data.values()) total+=(Integer)v;
        int size=Math.min(getWidth(),getHeight())-60; int x=(getWidth()-size)/2-30; int y=(getHeight()-size)/2;
        if(size<20) return;
        double start=0; int idx=0;
        for(Object key:data.keySet()){
            int val=(Integer)data.get(key); double angle=360.0*val/total;
            g2.setColor(COLORS[idx%COLORS.length]); g2.fill(new Arc2D.Double(x,y,size,size,start,angle,Arc2D.PIE));
            g2.setColor(Color.WHITE); g2.setStroke(new BasicStroke(1.5f)); g2.draw(new Arc2D.Double(x,y,size,size,start,angle,Arc2D.PIE));
            start+=angle; idx++;
        }
        int ly=16; idx=0;
        for(Object key:data.keySet()){
            int val=(Integer)data.get(key); int lx=x+size+12;
            g2.setColor(COLORS[idx%COLORS.length]); g2.fillRoundRect(lx,ly,10,10,3,3);
            g2.setColor(BankTheme.TEXT_PRIMARY); g2.setFont(BankTheme.FONT_SMALL);
            int pct=total>0?(int)(100.0*val/total):0;
            g2.drawString(key+" ("+pct+"%)",lx+14,ly+10); ly+=18; idx++;
        }
    }
}

class BarChart extends JPanel {
    private final Map data = new LinkedHashMap();
    private static final Color[] COLORS = {
        new Color(0x16,0xA3,0x4A), new Color(0x38,0x82,0xF4),
        new Color(0x8B,0x5C,0xF6), new Color(0xF5,0x9E,0x0B), new Color(0xDC,0x26,0x26)
    };

    public BarChart() {
        setOpaque(false);
        try { Connection c=DatabaseConnection.getInstance().getConnection();
            ResultSet rs=c.createStatement().executeQuery("SELECT transaction_type,COUNT(*) FROM transactions GROUP BY transaction_type");
            while(rs.next()) data.put(rs.getString(1), rs.getInt(2));
        } catch(Exception ignored) {}
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if(data.isEmpty()){g.setFont(BankTheme.FONT_LABEL);g.setColor(BankTheme.TEXT_MUTED);g.drawString("No transactions yet",10,40);return;}
        Graphics2D g2=(Graphics2D)g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        int max=0; for(Object v:data.values()) if((Integer)v>max) max=(Integer)v;
        int chartH=getHeight()-50; int barW=Math.max(30,(getWidth()-40)/data.size()-12); int startX=20; int idx=0;
        for(Object key:data.keySet()){
            int val=(Integer)data.get(key); int barH=(int)((double)val/max*chartH);
            int bx=startX+idx*(barW+12); int by=getHeight()-38-barH;
            // Shadow
            g2.setColor(new Color(COLORS[idx%COLORS.length].getRed(),COLORS[idx%COLORS.length].getGreen(),COLORS[idx%COLORS.length].getBlue(),30));
            g2.fillRoundRect(bx+2,by+2,barW,barH,6,6);
            g2.setColor(COLORS[idx%COLORS.length]); g2.fillRoundRect(bx,by,barW,barH,6,6);
            g2.setColor(BankTheme.TEXT_PRIMARY); g2.setFont(new Font("Segoe UI",Font.BOLD,11));
            String vs=String.valueOf(val); g2.drawString(vs,bx+(barW-g2.getFontMetrics().stringWidth(vs))/2,by-4);
            g2.setColor(BankTheme.TEXT_SECOND); g2.setFont(BankTheme.FONT_SMALL);
            String label=key.toString(); if(label.length()>6) label=label.substring(0,6);
            g2.drawString(label,bx+(barW-g2.getFontMetrics().stringWidth(label))/2,getHeight()-20);
            idx++;
        }
    }
}
