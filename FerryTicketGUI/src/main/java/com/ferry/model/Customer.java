package com.ferry.model;

public class Customer extends Account {
    private String email;
    private String address;

    public Customer(int id, String username, String passwordHash, String fullName,
                    String phone, String email, String address) {
        super(id, username, passwordHash, fullName, phone);
        this.email = email;
        this.address = address;
    }

    @Override
    public String getRole() { return "CUSTOMER"; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
