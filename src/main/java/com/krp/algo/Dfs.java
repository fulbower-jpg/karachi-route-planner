package com.krp.algo;

import com.krp.ds.MyHashTable;
import com.krp.ds.MyLinkedList;
import com.krp.ds.MyStack;
import com.krp.model.Area;
import com.krp.model.Graph;
import com.krp.model.Road;
import com.krp.model.RouteResult;

// Algorithm: Depth-First Search (DFS).
// Features:
// 1. Iterative DFS using MyStack to find a single path.
// 2. Recursive backtracking DFS to find all simple paths (up to a safe limit).
// Time Complexity: O(V + E) for iterative single search.
public class Dfs {

    public static final int DEFAULT_MAX_ROUTES = 20;
    public static final int DEFAULT_MAX_DEPTH = 12;

    // Iterative DFS to find a single route using MyStack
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

        MyStack<Integer> stack = new MyStack<>();
        MyHashTable<Integer, Boolean> visited = new MyHashTable<>();
        MyHashTable<Integer, Road> edgeTo = new MyHashTable<>();
        MyLinkedList<Area> visitedOrder = new MyLinkedList<>();

        stack.push(startId);
        visited.put(startId, true);
        visitedOrder.add(startArea);

        boolean reachedEnd = false;

        while (!stack.isEmpty()) {
            int currentId = stack.pop();

            if (currentId == endId) {
                reachedEnd = true;
                break;
            }

            MyLinkedList<Road> neighbors = graph.getNeighbors(currentId);
            for (Road road : neighbors) {
                if (road.isBlocked()) {
                    continue;
                }

                int neighborId = road.getTo().getId();
                if (!visited.containsKey(neighborId)) {
                    visited.put(neighborId, true);
                    visitedOrder.add(road.getTo());
                    edgeTo.put(neighborId, road);
                    stack.push(neighborId);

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

        // Reconstruct path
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

    // Recursive search to find multiple simple routes
    public static MyLinkedList<RouteResult> findAllRoutes(Graph graph, int startId, int endId) {
        return findAllRoutes(graph, startId, endId, DEFAULT_MAX_ROUTES, DEFAULT_MAX_DEPTH);
    }

    public static MyLinkedList<RouteResult> findAllRoutes(Graph graph, int startId, int endId, int maxRoutes, int maxDepth) {
        MyLinkedList<RouteResult> allRoutes = new MyLinkedList<>();
        Area startArea = graph.getArea(startId);
        Area endArea = graph.getArea(endId);

        if (startArea == null || endArea == null) {
            return allRoutes;
        }

        MyHashTable<Integer, Boolean> isVisitedOnPath = new MyHashTable<>();
        MyLinkedList<Area> currentPath = new MyLinkedList<>();
        MyLinkedList<Area> visitedOrder = new MyLinkedList<>();

        currentPath.add(startArea);
        isVisitedOnPath.put(startId, true);
        visitedOrder.add(startArea);

        dfsRecursiveHelper(graph, startId, endId, currentPath, 0.0, isVisitedOnPath, allRoutes, visitedOrder, maxRoutes, maxDepth);

        return allRoutes;
    }

    private static void dfsRecursiveHelper(Graph graph, int currentId, int targetId,
                                           MyLinkedList<Area> currentPath, double currentDistance,
                                           MyHashTable<Integer, Boolean> onPath,
                                           MyLinkedList<RouteResult> routesFound,
                                           MyLinkedList<Area> visitedOrder,
                                           int maxRoutes, int maxDepth) {
        if (routesFound.size() >= maxRoutes) {
            return;
        }

        if (currentId == targetId) {
            // Found a valid route! Make a copy of current path
            MyLinkedList<Area> pathCopy = new MyLinkedList<>();
            for (Area a : currentPath) {
                pathCopy.add(a);
            }
            routesFound.add(RouteResult.success(pathCopy, currentDistance, visitedOrder));
            return;
        }

        if (currentPath.size() >= maxDepth) {
            return; // Exceeded allowed depth
        }

        MyLinkedList<Road> neighbors = graph.getNeighbors(currentId);
        for (Road road : neighbors) {
            if (road.isBlocked()) {
                continue;
            }

            int nextId = road.getTo().getId();
            if (!onPath.containsKey(nextId)) {
                onPath.put(nextId, true);
                currentPath.add(road.getTo());
                visitedOrder.add(road.getTo());

                dfsRecursiveHelper(graph, nextId, targetId, currentPath, currentDistance + road.getDistance(),
                        onPath, routesFound, visitedOrder, maxRoutes, maxDepth);

                // Backtrack
                currentPath.remove(road.getTo());
                onPath.put(nextId, null); // remove from current path set
            }

            if (routesFound.size() >= maxRoutes) {
                break;
            }
        }
    }
}
