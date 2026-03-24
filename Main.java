package banking;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        BankTheme.applyGlobalLAF();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try {
                    DatabaseConnection.getInstance().getConnection();
                    new MainFrame().setVisible(true);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null,
                        "Cannot connect to database!\n\n" + e.getMessage() +
                        "\n\nPlease make sure:\n" +
                        "1. XAMPP MySQL is running\n" +
                        "2. nexus_bank database exists\n" +
                        "3. MySQL JDBC driver is in the lib folder",
                        "Connection Error", JOptionPane.ERROR_MESSAGE);
                    System.exit(0);
                }
            }
        });
    }
}
