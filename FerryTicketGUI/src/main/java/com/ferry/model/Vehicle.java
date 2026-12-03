package com.ferry.model;

public abstract class Vehicle {
    private int id;
    private String policeNumber;
    private String categoryCode;
    private String categoryDescription;

    protected Vehicle(int id, String policeNumber, String categoryCode, String categoryDescription) {
        this.id = id;
        this.policeNumber = policeNumber;
        this.categoryCode = categoryCode;
        this.categoryDescription = categoryDescription;
    }
    public abstract long getBaseTariff();
    public abstract String getVehicleType();
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getPoliceNumber() { return policeNumber; }
    public void setPoliceNumber(String policeNumber) { this.policeNumber = policeNumber; }
    public String getCategoryCode() { return categoryCode; }
    public String getCategoryDescription() { return categoryDescription; }
}
