package com.krp.model;

import com.krp.ds.MyHashTable;
import com.krp.ds.MyLinkedList;

// Data structure: Adjacency List Graph. Used for: Modeling Karachi's road network with areas as vertices and roads as weighted edges.
public class Graph {

    private final MyLinkedList<Area> allAreas;
    private final MyLinkedList<Road> allRoads; // Stores unique undirected roads for map rendering
    private final MyHashTable<String, Area> nameTable;
    private final MyHashTable<Integer, Area> idTable;
    private final MyHashTable<Integer, MyLinkedList<Road>> adjacencyMap;

    public Graph() {
        this.allAreas = new MyLinkedList<>();
        this.allRoads = new MyLinkedList<>();
        this.nameTable = new MyHashTable<>();
        this.idTable = new MyHashTable<>();
        this.adjacencyMap = new MyHashTable<>();
    }

    // Add an area to the graph
    public void addArea(Area area) {
        if (area == null) return;
        allAreas.add(area);
        idTable.put(area.getId(), area);
        nameTable.put(area.getName().toLowerCase(), area);
        adjacencyMap.put(area.getId(), new MyLinkedList<>());
    }

    // Add a bidirectional road between two areas
    public void addRoad(int fromId, int toId, double distance) {
        Area from = getArea(fromId);
        Area to = getArea(toId);
        if (from == null || to == null) {
            throw new IllegalArgumentException("Invalid area ID when adding road: " + fromId + " -> " + toId);
        }

        // Forward road
        Road roadForward = new Road(from, to, distance);
        // Backward road
        Road roadBackward = new Road(to, from, distance);

        MyLinkedList<Road> fromNeighbors = adjacencyMap.get(fromId);
        if (fromNeighbors == null) {
            fromNeighbors = new MyLinkedList<>();
            adjacencyMap.put(fromId, fromNeighbors);
        }
        fromNeighbors.add(roadForward);

        MyLinkedList<Road> toNeighbors = adjacencyMap.get(toId);
        if (toNeighbors == null) {
            toNeighbors = new MyLinkedList<>();
            adjacencyMap.put(toId, toNeighbors);
        }
        toNeighbors.add(roadBackward);

        // Keep track of unique undirected road
        allRoads.add(roadForward);
    }

    // Get outgoing roads (neighbors) for an area
    public MyLinkedList<Road> getNeighbors(Area area) {
        if (area == null) return new MyLinkedList<>();
        return getNeighbors(area.getId());
    }

    // Get outgoing roads (neighbors) for an area ID
    public MyLinkedList<Road> getNeighbors(int areaId) {
        MyLinkedList<Road> neighbors = adjacencyMap.get(areaId);
        if (neighbors == null) {
            return new MyLinkedList<>();
        }
        return neighbors;
    }

    // Get area by its numeric ID
    public Area getArea(int id) {
        return idTable.get(id);
    }

    // Get area by name (case-insensitive) using fast hash table lookup
    public Area getAreaByName(String name) {
        if (name == null) return null;
        return nameTable.get(name.trim().toLowerCase());
    }

    // Total number of areas
    public int areaCount() {
        return allAreas.size();
    }

    // Total number of unique roads
    public int roadCount() {
        return allRoads.size();
    }

    // Get all areas in the graph
    public MyLinkedList<Area> getAllAreas() {
        return allAreas;
    }

    // Get all unique roads in the graph
    public MyLinkedList<Road> getAllRoads() {
        return allRoads;
    }

    // Block a road between two areas in both directions
    public boolean blockRoad(int id1, int id2) {
        return setRoadBlockedState(id1, id2, true);
    }

    // Unblock a road between two areas in both directions
    public boolean unblockRoad(int id1, int id2) {
        return setRoadBlockedState(id1, id2, false);
    }

    // Helper to change blocked state for both directions of a road
    private boolean setRoadBlockedState(int id1, int id2, boolean blocked) {
        boolean found = false;
        MyLinkedList<Road> n1 = getNeighbors(id1);
        for (Road r : n1) {
            if (r.getTo().getId() == id2) {
                r.setBlocked(blocked);
                found = true;
            }
        }
        MyLinkedList<Road> n2 = getNeighbors(id2);
        for (Road r : n2) {
            if (r.getTo().getId() == id1) {
                r.setBlocked(blocked);
                found = true;
            }
        }
        for (Road r : allRoads) {
            if ((r.getFrom().getId() == id1 && r.getTo().getId() == id2) ||
                (r.getFrom().getId() == id2 && r.getTo().getId() == id1)) {
                r.setBlocked(blocked);
            }
        }
        return found;
    }

    // Check if road between id1 and id2 is blocked
    public boolean isRoadBlocked(int id1, int id2) {
        MyLinkedList<Road> n1 = getNeighbors(id1);
        for (Road r : n1) {
            if (r.getTo().getId() == id2) {
                return r.isBlocked();
            }
        }
        return false;
    }
}
