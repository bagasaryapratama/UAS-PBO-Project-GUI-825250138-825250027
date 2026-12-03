package com.ferry.dao;

import com.ferry.model.Admin;
import com.ferry.model.Customer;
import com.ferry.util.DatabaseConnection;
import com.ferry.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AccountDAO {
    public boolean registerCustomer(Customer customer, String plainPassword) throws Exception {
        String insertUser = "INSERT INTO app_user (username, password_hash, full_name, phone, role) "
                + "VALUES (?, ?, ?, ?, 'CUSTOMER')";
        Connection connection = DatabaseConnection.getConnection();
        try {
            connection.setAutoCommit(false);
            int userId;
            try (PreparedStatement statement = connection.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, customer.getUsername());
                statement.setString(2, PasswordUtil.hashPassword(plainPassword));
                statement.setString(3, customer.getFullName());
                statement.setString(4, customer.getPhone());
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("ID akun tidak berhasil dibuat.");
                    userId = keys.getInt(1);
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO customer_profile (user_id, email, address) VALUES (?, ?, ?)")) {
                statement.setInt(1, userId);
                statement.setString(2, customer.getEmail());
                statement.setString(3, customer.getAddress());
                statement.executeUpdate();
            }
            connection.commit();
            customer.setId(userId);
            return true;
        } catch (Exception e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
            connection.close();
        }
    }

    public Customer loginCustomer(String username, String password) throws Exception {
        String sql = "SELECT u.id, u.username, u.password_hash, u.full_name, u.phone, "
                + "c.email, c.address FROM app_user u "
                + "JOIN customer_profile c ON c.user_id = u.id "
                + "WHERE u.username = ? AND u.role = 'CUSTOMER' AND u.active = TRUE";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next() && PasswordUtil.checkPassword(password, rs.getString("password_hash"))) {
                    return new Customer(rs.getInt("id"), rs.getString("username"),
                            rs.getString("password_hash"), rs.getString("full_name"),
                            rs.getString("phone"), rs.getString("email"), rs.getString("address"));
                }
            }
        }
        return null;
    }

    public Admin loginAdmin(String username, String password) throws Exception {
        String sql = "SELECT u.id, u.username, u.password_hash, u.full_name, u.phone, "
                + "a.staff_code FROM app_user u "
                + "JOIN admin_profile a ON a.user_id = u.id "
                + "WHERE u.username = ? AND u.role = 'ADMIN' AND u.active = TRUE";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next() && PasswordUtil.checkPassword(password, rs.getString("password_hash"))) {
                    return new Admin(rs.getInt("id"), rs.getString("username"),
                            rs.getString("password_hash"), rs.getString("full_name"),
                            rs.getString("phone"), rs.getString("staff_code"));
                }
            }
        }
        return null;
    }
}
