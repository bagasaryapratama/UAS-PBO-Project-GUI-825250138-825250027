package com.ferry.model;

import java.time.LocalDateTime;
import java.text.NumberFormat;
import java.util.Locale;

public class BookingSummary {
    private int id;
    private String bookingCode;
    private String customerName;
    private String routeName;
    private String serviceType;
    private String departureText;
    private int ticketCount;
    private long totalAmount;
    private String bookingStatus;
    private String paymentStatus;
    private String bankName;
    private String transferReference;
    private LocalDateTime departureAt;

    public BookingSummary(int id, String bookingCode, String customerName, String routeName,
                          String serviceType, LocalDateTime departureAt, int ticketCount,
                          long totalAmount, String bookingStatus, String paymentStatus,
                          String bankName, String transferReference) {
        this.id = id;
        this.bookingCode = bookingCode;
        this.customerName = customerName;
        this.routeName = routeName;
        this.serviceType = serviceType;
        this.departureAt = departureAt;
        this.departureText = departureAt.toString().replace('T', ' ');
        this.ticketCount = ticketCount;
        this.totalAmount = totalAmount;
        this.bookingStatus = bookingStatus;
        this.paymentStatus = paymentStatus;
        this.bankName = bankName;
        this.transferReference = transferReference;
    }
    public int getId() { return id; }
    public String getBookingCode() { return bookingCode; }
    public String getCustomerName() { return customerName; }
    public String getRouteName() { return routeName; }
    public String getServiceType() { return serviceType; }
    public String getDepartureText() { return departureText; }
    public int getTicketCount() { return ticketCount; }
    public long getTotalAmount() { return totalAmount; }
    public String getTotalFormatted() {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).format(totalAmount);
    }
    public String getBookingStatus() { return bookingStatus; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getBankName() { return bankName; }
    public String getTransferReference() { return transferReference; }
    public LocalDateTime getDepartureAt() { return departureAt; }
}
