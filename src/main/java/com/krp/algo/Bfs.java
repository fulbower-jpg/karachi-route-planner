package com.krp.algo;

import com.krp.ds.MyHashTable;
import com.krp.ds.MyLinkedList;
import com.krp.ds.MyQueue;
import com.krp.model.Area;
import com.krp.model.Graph;
import com.krp.model.Road;
import com.krp.model.RouteResult;

// Algorithm: Breadth-First Search (BFS).
// Goal: Finds the route with the fewest stops (hops) between two areas.
// Time Complexity: O(V + E) using an adjacency list and queue.
public class Bfs {

    public static RouteResult findRoute(Graph graph, int startId, int endId) {
        Area startArea = graph.getArea(startId);
        Area endArea = graph.getArea(endId);

        if (startArea == null || endArea == null) {
            return RouteResult.notFound(new MyLinkedList<>());
        }

        // Special case: start and destination are identical
        if (startId == endId) {
            MyLinkedList<Area> singlePath = new MyLinkedList<>();
            singlePath.add(startArea);
            MyLinkedList<Area> visited = new MyLinkedList<>();
            visited.add(startArea);
            return RouteResult.success(singlePath, 0.0, visited);
        }

        MyQueue<Integer> queue = new MyQueue<>();
        MyHashTable<Integer, Boolean> visited = new MyHashTable<>();
        MyHashTable<Integer, Road> edgeTo = new MyHashTable<>();
        MyLinkedList<Area> visitedOrder = new MyLinkedList<>();

        queue.enqueue(startId);
        visited.put(startId, true);
        visitedOrder.add(startArea);

        boolean reachedEnd = false;

        while (!queue.isEmpty()) {
            int currentId = queue.dequeue();

            if (currentId == endId) {
                reachedEnd = true;
                break;
            }

            MyLinkedList<Road> neighbors = graph.getNeighbors(currentId);
            for (Road road : neighbors) {
                // Must skip blocked roads
                if (road.isBlocked()) {
                    continue;
                }

                int neighborId = road.getTo().getId();
                if (!visited.containsKey(neighborId)) {
                    visited.put(neighborId, true);
                    visitedOrder.add(road.getTo());
                    edgeTo.put(neighborId, road);
                    queue.enqueue(neighborId);

                    if (neighborId == endId) {
                        reachedEnd = true;
                        break;
                    }
                }
            }

            if (reachedEnd) {
                break;
            }
        }

        if (!reachedEnd) {
            return RouteResult.notFound(visitedOrder);
        }

        // Reconstruct path from destination back to start
        MyLinkedList<Area> path = new MyLinkedList<>();
        double totalDistance = 0.0;
        int curr = endId;

        while (curr != startId) {
            Road road = edgeTo.get(curr);
            path.addFirst(road.getTo());
            totalDistance += road.getDistance();
            curr = road.getFrom().getId();
        }
        path.addFirst(startArea);

        return RouteResult.success(path, totalDistance, visitedOrder);
    }
}
