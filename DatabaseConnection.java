package banking;

import java.sql.*;
import java.util.Properties;
import java.io.*;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    private String host = "localhost";
    private String port = "3306";
    private String database = "nexus_bank";
    private String username = "root";
    private String password = "";

    private DatabaseConnection() { loadConfig(); }

    private void loadConfig() {
        try {
            InputStream in = new FileInputStream("config.properties");
            Properties p = new Properties(); p.load(in); in.close();
            host     = p.getProperty("db.host",     host);
            port     = p.getProperty("db.port",     port);
            database = p.getProperty("db.name",     database);
            username = p.getProperty("db.username", username);
            password = p.getProperty("db.password", password);
        } catch (IOException ignored) {}
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }

    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                    + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
            connection = DriverManager.getConnection(url, username, password);
        }
        return connection;
    }
}
