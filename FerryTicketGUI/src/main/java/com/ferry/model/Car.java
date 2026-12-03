package com.ferry.model;

public class Car extends Vehicle {
    private String purpose;
    public Car(int id, String policeNumber, String categoryCode) {
        super(id, policeNumber, categoryCode, descriptionFor(categoryCode));
        this.purpose = categoryCode.equals("5B") ? "Barang" : "Penumpang";
    }
    private static String descriptionFor(String code) {
        if (code.equals("4A")) return "Kendaraan penumpang di bawah 5 meter";
        if (code.equals("5A")) return "Kendaraan penumpang 5 sampai 7 meter";
        return "Kendaraan barang di bawah 7 meter";
    }
    @Override public long getBaseTariff() {
        if (getCategoryCode().equals("4A")) return 60000L;
        if (getCategoryCode().equals("5A")) return 85000L;
        return 95000L;
    }
    @Override public String getVehicleType() { return "CAR"; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
}
