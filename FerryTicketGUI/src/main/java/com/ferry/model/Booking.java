package com.ferry.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class Booking {
    private int id;
    private String bookingCode;
    private int customerId;
    private FerrySchedule schedule;
    private ArrayList<Passenger> passengers;
    private ArrayList<Ticket> tickets;
    private Vehicle vehicle;
    private Payment payment;
    private long totalAmount;
    private String status;
    private LocalDateTime bookedAt;

    public Booking(int id, String bookingCode, int customerId, FerrySchedule schedule,
                   ArrayList<Passenger> passengers, Vehicle vehicle, Payment payment,
                   long totalAmount, String status, LocalDateTime bookedAt) {
        this.id = id;
        this.bookingCode = bookingCode;
        this.customerId = customerId;
        this.schedule = schedule;
        this.passengers = passengers;
        this.tickets = new ArrayList<Ticket>();
        this.vehicle = vehicle;
        this.payment = payment;
        this.totalAmount = totalAmount;
        this.status = status;
        this.bookedAt = bookedAt;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public FerrySchedule getSchedule() { return schedule; }
    public void setSchedule(FerrySchedule schedule) { this.schedule = schedule; }
    public ArrayList<Passenger> getPassengers() { return passengers; }
    public void setPassengers(ArrayList<Passenger> passengers) { this.passengers = passengers; }
    public ArrayList<Ticket> getTickets() { return tickets; }
    public void setTickets(ArrayList<Ticket> tickets) { this.tickets = tickets; }
    public void addTicket(Ticket ticket) { this.tickets.add(ticket); }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment = payment; }
    public long getTotalAmount() { return totalAmount; }
    public void setTotalAmount(long totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getBookedAt() { return bookedAt; }
    public void setBookedAt(LocalDateTime bookedAt) { this.bookedAt = bookedAt; }
}
