package com.ferry.dao;

import com.ferry.model.Receipt;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class ReceiptDAO {
    public void insert(Connection connection, Receipt receipt, int bookingId, String receiptText) throws Exception {
        String sql = "INSERT INTO receipt (booking_id, receipt_no, printed_at, receipt_text) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            statement.setString(2, receipt.getReceiptNo());
            statement.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            statement.setString(4, receiptText);
            statement.executeUpdate();
        }
    }

    public String getReceiptText(int bookingId) throws Exception {
        String sql = "SELECT receipt_text FROM receipt WHERE booking_id=?";
        try (Connection connection = com.ferry.util.DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            try (java.sql.ResultSet rs = statement.executeQuery()) {
                if (rs.next()) return rs.getString("receipt_text");
            }
        }
        return "Receipt tidak ditemukan.";
    }
}
