package com.ferry.model;

public class Route {
    private int id;
    private Port origin;
    private Port destination;

    public Route(int id, Port origin, Port destination) {
        this.id = id;
        this.origin = origin;
        this.destination = destination;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Port getOrigin() { return origin; }
    public void setOrigin(Port origin) { this.origin = origin; }
    public Port getDestination() { return destination; }
    public void setDestination(Port destination) { this.destination = destination; }
    public String getRouteName() { return origin.getName() + "  →  " + destination.getName(); }
    @Override
    public String toString() { return getRouteName(); }
}
