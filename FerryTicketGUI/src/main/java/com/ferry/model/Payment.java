package com.ferry.model;

import java.time.LocalDateTime;

public class Payment {
    private int id;
    private int bookingId;
    private String method;
    private String bankName;
    private String accountNumber;
    private String accountHolder;
    private String transferReference;
    private long amount;
    private String status;
    private LocalDateTime paidAt;

    public Payment(int id, int bookingId, String method, String bankName, String accountNumber,
                   String accountHolder, String transferReference, long amount,
                   String status, LocalDateTime paidAt) {
        this.id = id;
        this.bookingId = bookingId;
        this.method = method;
        this.bankName = bankName;
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.transferReference = transferReference;
        this.amount = amount;
        this.status = status;
        this.paidAt = paidAt;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public String getMethod() { return method; }
    public String getBankName() { return bankName; }
    public String getAccountNumber() { return accountNumber; }
    public String getAccountHolder() { return accountHolder; }
    public String getTransferReference() { return transferReference; }
    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getPaidAt() { return paidAt; }
}
