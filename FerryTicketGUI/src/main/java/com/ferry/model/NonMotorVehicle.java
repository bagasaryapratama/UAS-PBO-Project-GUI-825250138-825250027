package com.ferry.model;

public class NonMotorVehicle extends Vehicle {
    public NonMotorVehicle(int id, String policeNumber) {
        super(id, policeNumber, "1", "Sepeda kayuh / gerobak tanpa motor");
    }
    @Override public long getBaseTariff() { return 20000L; }
    @Override public String getVehicleType() { return "NON_MOTOR"; }
}
