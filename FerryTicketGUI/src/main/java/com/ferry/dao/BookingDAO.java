package com.ferry.dao;

import com.ferry.model.Booking;
import com.ferry.model.BookingSummary;
import com.ferry.model.Passenger;
import com.ferry.model.Payment;
import com.ferry.model.Receipt;
import com.ferry.model.Ticket;
import com.ferry.service.FareService;
import com.ferry.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class BookingDAO {
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final PassengerDAO passengerDAO = new PassengerDAO();
    private final TicketDAO ticketDAO = new TicketDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final ReceiptDAO receiptDAO = new ReceiptDAO();

    public String createBooking(Booking booking) throws Exception {
        Connection connection = DatabaseConnection.getConnection();
        try {
            connection.setAutoCommit(false);
            long farePerPassenger = FareService.calculateFare(booking.getSchedule(), booking.getVehicle());
            long total = farePerPassenger * booking.getPassengers().size();
            String bookingCode = "FZ" + System.currentTimeMillis();
            String sql = "INSERT INTO booking (booking_code, customer_id, schedule_id, booked_at, ticket_count, "
                    + "total_amount, status, vehicle_included) VALUES (?, ?, ?, ?, ?, ?, 'MENUNGGU_KONFIRMASI', ?)";
            int bookingId;
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, bookingCode);
                statement.setInt(2, booking.getCustomerId());
                statement.setInt(3, booking.getSchedule().getId());
                statement.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                statement.setInt(5, booking.getPassengers().size());
                statement.setLong(6, total);
                statement.setBoolean(7, booking.getVehicle() != null);
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) throw new java.sql.SQLException("Booking gagal dibuat.");
                    bookingId = keys.getInt(1);
                }
            }

            if (booking.getVehicle() != null) vehicleDAO.insert(connection, booking.getVehicle(), bookingId);

            int number = 1;
            for (Passenger passenger : booking.getPassengers()) {
                int passengerId = passengerDAO.insert(connection, passenger, bookingId);
                String ticketNo = bookingCode + "-" + String.format("%03d", number);
                String boardingNo = "BP-" + bookingCode + "-" + number;
                Ticket ticket = new Ticket(0, ticketNo, bookingId, passengerId,
                        farePerPassenger, boardingNo, "A", "A" + (10 + number));
                ticketDAO.insert(connection, ticket);
                booking.addTicket(ticket);
                number++;
            }

            Payment payment = booking.getPayment();
            payment.setBookingId(bookingId);
            payment.setAmount(total);
            paymentDAO.insert(connection, payment);

            booking.setId(bookingId);
            booking.setBookingCode(bookingCode);
            booking.setTotalAmount(total);
            booking.setStatus("MENUNGGU_KONFIRMASI");
            booking.setBookedAt(LocalDateTime.now());
            Receipt receipt = new Receipt(0, "RC-" + bookingCode, booking,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
            String receiptText = receipt.generateDocument();
            receiptDAO.insert(connection, receipt, bookingId, receiptText);
            connection.commit();
            return receiptText;
        } catch (Exception e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
            connection.close();
        }
    }

    public ArrayList<BookingSummary> getCustomerBookings(int customerId) throws Exception {
        String sql = summarySql() + " WHERE b.customer_id=? ORDER BY b.booked_at DESC";
        return getBookings(sql, customerId, false);
    }

    public ArrayList<BookingSummary> getAllBookings() throws Exception {
        String sql = summarySql() + " ORDER BY b.booked_at DESC";
        return getBookings(sql, 0, true);
    }

    private String summarySql() {
        return "SELECT b.id, b.booking_code, u.full_name AS customer_name, "
                + "p1.name || ' → ' || p2.name AS route_name, s.service_type, s.departure_at, "
                + "b.ticket_count, b.total_amount, b.status AS booking_status, "
                + "COALESCE(pay.status, 'BELUM ADA') AS payment_status, "
                + "pay.bank_name, pay.transfer_reference "
                + "FROM booking b JOIN app_user u ON u.id=b.customer_id "
                + "JOIN ferry_schedule s ON s.id=b.schedule_id JOIN route r ON r.id=s.route_id "
                + "JOIN port p1 ON p1.id=r.origin_port_id JOIN port p2 ON p2.id=r.destination_port_id "
                + "LEFT JOIN payment pay ON pay.booking_id=b.id";
    }

    private ArrayList<BookingSummary> getBookings(String sql, int customerId, boolean all) throws Exception {
        ArrayList<BookingSummary> bookings = new ArrayList<BookingSummary>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (!all) statement.setInt(1, customerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    bookings.add(new BookingSummary(rs.getInt("id"), rs.getString("booking_code"),
                            rs.getString("customer_name"), rs.getString("route_name"),
                            rs.getString("service_type"), rs.getTimestamp("departure_at").toLocalDateTime(),
                            rs.getInt("ticket_count"), rs.getLong("total_amount"),
                            rs.getString("booking_status"), rs.getString("payment_status"),
                            rs.getString("bank_name"), rs.getString("transfer_reference")));
                }
            }
        }
        return bookings;
    }

    public String getReceiptText(int bookingId) throws Exception {
        return receiptDAO.getReceiptText(bookingId);
    }
}
