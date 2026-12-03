package com.ferry.dao;

import com.ferry.model.Payment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;

public class PaymentDAO {
    public void insert(Connection connection, Payment payment) throws Exception {
        String sql = "INSERT INTO payment (booking_id, method, bank_name, account_number, account_holder, "
                + "transfer_reference, amount, status, paid_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, payment.getBookingId());
            statement.setString(2, payment.getMethod());
            statement.setString(3, payment.getBankName());
            statement.setString(4, payment.getAccountNumber());
            statement.setString(5, payment.getAccountHolder());
            statement.setString(6, payment.getTransferReference());
            statement.setLong(7, payment.getAmount());
            statement.setString(8, payment.getStatus());
            statement.setTimestamp(9, Timestamp.valueOf(payment.getPaidAt()));
            statement.executeUpdate();
        }
    }

    public boolean confirmPayment(int bookingId, int adminId) throws Exception {
        Connection connection = com.ferry.util.DatabaseConnection.getConnection();
        try {
            connection.setAutoCommit(false);
            int updated;
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE payment SET status='DIKONFIRMASI', confirmed_at=CURRENT_TIMESTAMP, confirmed_by=? "
                            + "WHERE booking_id=? AND status='MENUNGGU_KONFIRMASI'")) {
                statement.setInt(1, adminId);
                statement.setInt(2, bookingId);
                updated = statement.executeUpdate();
            }
            if (updated > 0) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE booking SET status='PAID' WHERE id=?")) {
                    statement.setInt(1, bookingId);
                    statement.executeUpdate();
                }
            }
            connection.commit();
            return updated > 0;
        } catch (Exception e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
            connection.close();
        }
    }
}
