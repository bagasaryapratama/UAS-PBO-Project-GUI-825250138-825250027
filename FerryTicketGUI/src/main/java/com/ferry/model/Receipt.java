package com.ferry.model;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Receipt implements Printable {
    private int id;
    private String receiptNo;
    private Booking booking;
    private String printedAt;

    public Receipt(int id, String receiptNo, Booking booking, String printedAt) {
        this.id = id;
        this.receiptNo = receiptNo;
        this.booking = booking;
        this.printedAt = printedAt;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getReceiptNo() { return receiptNo; }
    public void setReceiptNo(String receiptNo) { this.receiptNo = receiptNo; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public String getPrintedAt() { return printedAt; }

    @Override
    public String generateDocument() {
        NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        StringBuilder text = new StringBuilder();
        text.append("============================================================\n");
        text.append("                 FERRY TICKET - BOARDING PASS\n");
        text.append("============================================================\n");
        text.append("BOOKING CODE : ").append(booking.getBookingCode()).append("\n");
        text.append("RECEIPT NO   : ").append(receiptNo).append("\n");
        text.append("TANGGAL      : ").append(booking.getBookedAt().format(format)).append("\n");
        text.append("STATUS       : ").append(booking.getStatus()).append("\n");
        text.append("------------------------------------------------------------\n");
        text.append("RUTE         : ").append(booking.getSchedule().getRoute().getRouteName()).append("\n");
        text.append("KAPAL        : ").append(booking.getSchedule().getFerryName()).append("\n");
        text.append("LAYANAN      : ").append(booking.getSchedule().getServiceType().getDisplayName()).append("\n");
        text.append("CHECK-IN     : ").append(booking.getSchedule().getCheckInText()).append("\n");
        text.append("BERANGKAT    : ").append(booking.getSchedule().getDepartureText()).append("\n");
        text.append("DECK         : ").append(booking.getSchedule().getDeck()).append("\n");
        if (booking.getVehicle() == null) {
            text.append("KENDARAAN    : Tanpa kendaraan\n");
        } else {
            text.append("NO. POLISI   : ").append(booking.getVehicle().getPoliceNumber()).append("\n");
            text.append("GOLONGAN     : ").append(booking.getVehicle().getCategoryCode()).append(" - ")
                    .append(booking.getVehicle().getCategoryDescription()).append("\n");
        }
        text.append("------------------------------------------------------------\n");
        int number = 0;
        for (Passenger passenger : booking.getPassengers()) {
            Ticket ticket = booking.getTickets().size() > number ? booking.getTickets().get(number) : null;
            text.append("TIKET ").append(number + 1).append("\n");
            if (ticket != null) {
                Printable boardingPass = new BoardingPass(ticket.getId(), ticket.getBoardingNo(),
                        ticket, ticket.getGate(), ticket.getSeat());
                text.append(boardingPass.generateDocument()).append("\n");
            } else {
                text.append("NO. TIKET    : ").append(booking.getBookingCode()).append("-")
                        .append(String.format("%03d", number + 1)).append("\n");
            }
            text.append("NAMA         : ").append(passenger.getName()).append("\n");
            text.append("NO. HP       : ").append(passenger.getPhone()).append("\n");
            text.append("TARIF        : ").append(rupiah.format(booking.getTotalAmount() / booking.getPassengers().size())).append("\n");
            text.append("------------------------------------------------------------\n");
            number++;
        }
        text.append("JUMLAH TIKET : ").append(booking.getPassengers().size()).append("\n");
        text.append("TOTAL        : ").append(rupiah.format(booking.getTotalAmount())).append("\n");
        if (booking.getPayment() != null) {
            text.append("TRANSFER     : ").append(booking.getPayment().getBankName()).append(" / ")
                    .append(booking.getPayment().getAccountNumber()).append("\n");
            text.append("REFERENSI    : ").append(booking.getPayment().getTransferReference()).append("\n");
            text.append("PEMBAYARAN   : ").append(booking.getPayment().getStatus()).append("\n");
        }
        text.append("DICETAK      : ").append(printedAt).append("\n");
        text.append("\nTunjukkan boarding pass saat check-in di pelabuhan.\n");
        text.append("Pembayaran akan diproses setelah diverifikasi admin.\n");
        text.append("============================================================\n");
        return text.toString();
    }
}
