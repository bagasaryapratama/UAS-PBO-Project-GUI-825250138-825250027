package com.ferry.model;

public class BoardingPass implements Printable {
    private int id;
    private String boardingNo;
    private Ticket ticket;
    private String gate;
    private String seat;

    public BoardingPass(int id, String boardingNo, Ticket ticket, String gate, String seat) {
        this.id = id;
        this.boardingNo = boardingNo;
        this.ticket = ticket;
        this.gate = gate;
        this.seat = seat;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getBoardingNo() { return boardingNo; }
    public Ticket getTicket() { return ticket; }
    public String getGate() { return gate; }
    public String getSeat() { return seat; }
    @Override
    public String generateDocument() {
        return "BOARDING PASS\nNO. BOARDING : " + boardingNo + "\nNO. TIKET    : " + ticket.getTicketNo()
                + "\nGATE         : " + gate + "\nSEAT         : " + seat;
    }
}
