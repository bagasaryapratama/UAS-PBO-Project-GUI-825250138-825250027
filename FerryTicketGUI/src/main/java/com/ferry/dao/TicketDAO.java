package com.ferry.dao;

import com.ferry.model.Ticket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class TicketDAO {
    public void insert(Connection connection, Ticket ticket) throws Exception {
        String sql = "INSERT INTO ticket (ticket_no, booking_id, passenger_id, fare, boarding_no, gate, seat) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, ticket.getTicketNo());
            statement.setInt(2, ticket.getBookingId());
            statement.setInt(3, ticket.getPassengerId());
            statement.setLong(4, ticket.getFare());
            statement.setString(5, ticket.getBoardingNo());
            statement.setString(6, ticket.getGate());
            statement.setString(7, ticket.getSeat());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) ticket.setId(keys.getInt(1));
                else throw new java.sql.SQLException("ID tiket tidak berhasil dibuat.");
            }
        }
    }
}
