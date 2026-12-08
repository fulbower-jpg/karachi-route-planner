package com.krp.algo;

import com.krp.ds.MinHeap;
import com.krp.ds.MyHashTable;
import com.krp.ds.MyLinkedList;
import com.krp.model.Area;
import com.krp.model.Graph;
import com.krp.model.Road;
import com.krp.model.RouteResult;

// Algorithm: Dijkstra's Shortest Path.
// Goal: Finds the route with the lowest total road distance (km) using a Min-Heap.
// Time Complexity: O((V + E) log V).
public class Dijkstra {

    public static RouteResult findRoute(Graph graph, int startId, int endId) {
        Area startArea = graph.getArea(startId);
        Area endArea = graph.getArea(endId);

        if (startArea == null || endArea == null) {
            return RouteResult.notFound(new MyLinkedList<>());
        }

        if (startId == endId) {
            MyLinkedList<Area> singlePath = new MyLinkedList<>();
            singlePath.add(startArea);
            MyLinkedList<Area> visited = new MyLinkedList<>();
            visited.add(startArea);
            return RouteResult.success(singlePath, 0.0, visited);
        }

        MinHeap pq = new MinHeap();
        MyHashTable<Integer, Double> distTo = new MyHashTable<>();
        MyHashTable<Integer, Road> edgeTo = new MyHashTable<>();
        MyHashTable<Integer, Boolean> settled = new MyHashTable<>();
        MyLinkedList<Area> visitedOrder = new MyLinkedList<>();

        // Initialize distances
        distTo.put(startId, 0.0);
        pq.insert(startId, 0.0);

        boolean reachedEnd = false;

        while (!pq.isEmpty()) {
            MinHeap.HeapNode minNode = pq.extractMin();
            int currentId = minNode.getId();
            double currentDist = minNode.getPriority();

            // Stale check: if already settled or found shorter path, discard
            if (settled.containsKey(currentId)) {
                continue;
            }

            Double bestDist = distTo.get(currentId);
            if (bestDist != null && currentDist > bestDist) {
                continue;
            }

            // Mark node as settled
            settled.put(currentId, true);
            Area currentArea = graph.getArea(currentId);
            visitedOrder.add(currentArea);

            if (currentId == endId) {
                reachedEnd = true;
                break;
            }

            // Explore neighbors
            MyLinkedList<Road> neighbors = graph.getNeighbors(currentId);
            for (Road road : neighbors) {
                if (road.isBlocked()) {
                    continue;
                }

                int neighborId = road.getTo().getId();
                if (settled.containsKey(neighborId)) {
                    continue;
                }

                double weight = road.getDistance();
                double newDist = currentDist + weight;

                Double oldDist = distTo.get(neighborId);
                if (oldDist == null || newDist < oldDist) {
                    distTo.put(neighborId, newDist);
                    edgeTo.put(neighborId, road);
                    pq.insert(neighborId, newDist);
                }
            }
        }

        if (!reachedEnd) {
            return RouteResult.notFound(visitedOrder);
        }

        // Reconstruct path
        MyLinkedList<Area> path = new MyLinkedList<>();
        double totalDistance = distTo.get(endId);
        int curr = endId;

        while (curr != startId) {
            Road road = edgeTo.get(curr);
            path.addFirst(road.getTo());
            curr = road.getFrom().getId();
        }
        path.addFirst(startArea);

        return RouteResult.success(path, totalDistance, visitedOrder);
    }
}
