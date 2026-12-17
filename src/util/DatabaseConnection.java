package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DatabaseConnection {
    private static final Properties properties = new Properties();

    static {
        try (FileInputStream input = new FileInputStream("config/db.properties")) {
            properties.load(input);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(
                    "Gagal membaca config/db.properties: " + e.getMessage());
        }
    }
    private static final String URL = properties.getProperty("db.url");
    private static final String USER = properties.getProperty("db.username");
    private static final String PASSWORD = properties.getProperty("db.password", "");

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
