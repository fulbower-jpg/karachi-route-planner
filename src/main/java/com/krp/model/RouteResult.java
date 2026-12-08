package com.krp.model;

import com.krp.ds.MyLinkedList;

// Represents the output of a route-finding algorithm
public class RouteResult {
    private final boolean found;
    private final MyLinkedList<Area> path;
    private final double totalDistance;
    private final int stops;
    private final MyLinkedList<Area> visitedOrder;

    public RouteResult(boolean found, MyLinkedList<Area> path, double totalDistance, int stops, MyLinkedList<Area> visitedOrder) {
        this.found = found;
        this.path = path != null ? path : new MyLinkedList<>();
        this.totalDistance = totalDistance;
        this.stops = stops;
        this.visitedOrder = visitedOrder != null ? visitedOrder : new MyLinkedList<>();
    }

    // Factory method for successful route
    public static RouteResult success(MyLinkedList<Area> path, double totalDistance, MyLinkedList<Area> visitedOrder) {
        int stops = path.isEmpty() ? 0 : Math.max(0, path.size() - 1);
        return new RouteResult(true, path, totalDistance, stops, visitedOrder);
    }

    // Factory method for no route found
    public static RouteResult notFound(MyLinkedList<Area> visitedOrder) {
        return new RouteResult(false, new MyLinkedList<>(), 0.0, 0, visitedOrder);
    }

    public boolean isFound() {
        return found;
    }

    public MyLinkedList<Area> getPath() {
        return path;
    }

    public double getTotalDistance() {
        return totalDistance;
    }

    public int getStops() {
        return stops;
    }

    public MyLinkedList<Area> getVisitedOrder() {
        return visitedOrder;
    }

    // Formats path as "Saddar > Tariq Road > Gulshan..."
    public String formatRoute() {
        if (!found || path.isEmpty()) {
            return "No route found";
        }
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Area area : path) {
            if (!first) {
                sb.append(" > ");
            }
            sb.append(area.getName());
            first = false;
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        if (!found) {
            return "RouteResult[No Route Found, Visited: " + visitedOrder.size() + " areas]";
        }
        return "RouteResult[" + formatRoute() + ", Distance: " + totalDistance + " km, Stops: " + stops + ", Visited: " + visitedOrder.size() + "]";
    }
}
