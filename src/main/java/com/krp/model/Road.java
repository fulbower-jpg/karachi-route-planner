package com.krp.model;

// Model class representing a road connecting two areas in Karachi
public class Road {
    private final Area from;
    private final Area to;
    private final double distance;
    private boolean blocked;

    public Road(Area from, Area to, double distance) {
        this.from = from;
        this.to = to;
        this.distance = distance;
        this.blocked = false;
    }

    public Area getFrom() {
        return from;
    }

    public Area getTo() {
        return to;
    }

    public double getDistance() {
        return distance;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    @Override
    public String toString() {
        return from.getName() + " -> " + to.getName() + " (" + distance + " km" + (blocked ? ", BLOCKED" : "") + ")";
    }
}
