package com.ferry.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FerrySchedule {
    private int id;
    private Route route;
    private String ferryName;
    private ServiceType serviceType;
    private LocalDateTime departureAt;
    private LocalDateTime checkInAt;
    private int durationMinutes;
    private int deck;
    private boolean active;

    public FerrySchedule(int id, Route route, String ferryName, ServiceType serviceType,
                         LocalDateTime departureAt, LocalDateTime checkInAt,
                         int durationMinutes, int deck, boolean active) {
        this.id = id;
        this.route = route;
        this.ferryName = ferryName;
        this.serviceType = serviceType;
        this.departureAt = departureAt;
        this.checkInAt = checkInAt;
        this.durationMinutes = durationMinutes;
        this.deck = deck;
        this.active = active;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Route getRoute() { return route; }
    public void setRoute(Route route) { this.route = route; }
    public String getFerryName() { return ferryName; }
    public void setFerryName(String ferryName) { this.ferryName = ferryName; }
    public ServiceType getServiceType() { return serviceType; }
    public void setServiceType(ServiceType serviceType) { this.serviceType = serviceType; }
    public LocalDateTime getDepartureAt() { return departureAt; }
    public void setDepartureAt(LocalDateTime departureAt) { this.departureAt = departureAt; }
    public LocalDateTime getCheckInAt() { return checkInAt; }
    public void setCheckInAt(LocalDateTime checkInAt) { this.checkInAt = checkInAt; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public int getDeck() { return deck; }
    public void setDeck(int deck) { this.deck = deck; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getDepartureText() {
        return departureAt.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }
    public String getCheckInText() {
        return checkInAt.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }
    @Override
    public String toString() {
        return route.getRouteName() + " | " + serviceType.getDisplayName() + " | " + getDepartureText()
                + " | " + ferryName;
    }
}
