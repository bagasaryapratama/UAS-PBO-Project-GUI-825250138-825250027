package com.ferry.model;

public class Bus extends Vehicle {
    public Bus(int id, String policeNumber) {
        super(id, policeNumber, "6A", "Bus besar / kendaraan penumpang di bawah 10 meter");
    }
    @Override public long getBaseTariff() { return 120000L; }
    @Override public String getVehicleType() { return "BUS"; }
}
