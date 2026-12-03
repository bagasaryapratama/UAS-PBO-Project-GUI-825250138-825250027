package com.ferry.model;

public class Admin extends Account {
    private String staffCode;

    public Admin(int id, String username, String passwordHash, String fullName,
                 String phone, String staffCode) {
        super(id, username, passwordHash, fullName, phone);
        this.staffCode = staffCode;
    }

    @Override
    public String getRole() { return "ADMIN"; }
    public String getStaffCode() { return staffCode; }
    public void setStaffCode(String staffCode) { this.staffCode = staffCode; }
}
