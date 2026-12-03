package com.ferry.model;

public class Motorcycle extends Vehicle {
    private int engineCc;
    public Motorcycle(int id, String policeNumber, int engineCc) {
        super(id, policeNumber, engineCc > 500 ? "3" : "2",
                engineCc > 500 ? "Sepeda motor di atas 500cc / roda tiga" : "Sepeda motor sampai dengan 500cc");
        this.engineCc = engineCc;
    }
    @Override public long getBaseTariff() { return engineCc > 500 ? 45000L : 30000L; }
    @Override public String getVehicleType() { return "MOTORCYCLE"; }
    public int getEngineCc() { return engineCc; }
    public void setEngineCc(int engineCc) { this.engineCc = engineCc; }
}
