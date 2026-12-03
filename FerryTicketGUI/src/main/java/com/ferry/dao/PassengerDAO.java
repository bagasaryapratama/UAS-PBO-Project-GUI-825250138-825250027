package com.ferry.dao;

import com.ferry.model.Passenger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class PassengerDAO {
    public int insert(Connection connection, Passenger passenger, int bookingId) throws Exception {
        String sql = "INSERT INTO passenger (booking_id, full_name, phone, address, email) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, bookingId);
            statement.setString(2, passenger.getName());
            statement.setString(3, passenger.getPhone());
            statement.setString(4, passenger.getAddress());
            statement.setString(5, passenger.getEmail());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    passenger.setId(keys.getInt(1));
                    return passenger.getId();
                }
            }
        }
        throw new java.sql.SQLException("Data penumpang gagal disimpan.");
    }
}
