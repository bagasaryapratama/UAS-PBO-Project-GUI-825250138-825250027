package com.ferry.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static Properties properties;

    private static void loadProperties() throws IOException {
        if (properties == null) {
            properties = new Properties();
            InputStream input = DatabaseConnection.class.getResourceAsStream("/db.properties");
            if (input == null) {
                throw new IOException("File db.properties tidak ditemukan di resources.");
            }
            try {
                properties.load(input);
            } finally {
                input.close();
            }
        }
    }

    public static Connection getConnection() throws SQLException, IOException {
        loadProperties();
        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");
        if (password == null || password.trim().isEmpty() || password.equals("CHANGE_ME")) {
            throw new SQLException("Atur db.password pada src/main/resources/db.properties terlebih dahulu.");
        }
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC Driver belum ditambahkan ke Referenced Libraries.", e);
        }
        return DriverManager.getConnection(url, username, password);
    }
}
