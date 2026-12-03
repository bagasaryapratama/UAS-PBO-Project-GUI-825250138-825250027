package com.ferry.model;

public enum ServiceType {
    REGULER("Reguler", 1.00, 150),
    EXPRESS("Express", 1.50, 90);

    private final String displayName;
    private final double tariffMultiplier;
    private final int durationMinutes;

    ServiceType(String displayName, double tariffMultiplier, int durationMinutes) {
        this.displayName = displayName;
        this.tariffMultiplier = tariffMultiplier;
        this.durationMinutes = durationMinutes;
    }
    public String getDisplayName() { return displayName; }
    public double getTariffMultiplier() { return tariffMultiplier; }
    public int getDurationMinutes() { return durationMinutes; }
    @Override
    public String toString() { return displayName; }
}
