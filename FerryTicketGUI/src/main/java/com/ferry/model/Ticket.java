package com.ferry.model;

public class Ticket {
    private int id;
    private String ticketNo;
    private int bookingId;
    private int passengerId;
    private long fare;
    private String boardingNo;
    private String gate;
    private String seat;

    public Ticket(int id, String ticketNo, int bookingId, int passengerId,
                  long fare, String boardingNo, String gate, String seat) {
        this.id = id;
        this.ticketNo = ticketNo;
        this.bookingId = bookingId;
        this.passengerId = passengerId;
        this.fare = fare;
        this.boardingNo = boardingNo;
        this.gate = gate;
        this.seat = seat;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTicketNo() { return ticketNo; }
    public void setTicketNo(String ticketNo) { this.ticketNo = ticketNo; }
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public int getPassengerId() { return passengerId; }
    public void setPassengerId(int passengerId) { this.passengerId = passengerId; }
    public long getFare() { return fare; }
    public void setFare(long fare) { this.fare = fare; }
    public String getBoardingNo() { return boardingNo; }
    public void setBoardingNo(String boardingNo) { this.boardingNo = boardingNo; }
    public String getGate() { return gate; }
    public void setGate(String gate) { this.gate = gate; }
    public String getSeat() { return seat; }
    public void setSeat(String seat) { this.seat = seat; }
}
