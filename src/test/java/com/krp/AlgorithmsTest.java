package com.krp;

import com.krp.algo.Bfs;
import com.krp.algo.Dfs;
import com.krp.algo.Dijkstra;
import com.krp.algo.RouteSorter;
import com.krp.ds.MyLinkedList;
import com.krp.model.Area;
import com.krp.model.Graph;
import com.krp.model.RouteResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AlgorithmsTest {

    private Graph testGraph;

    @BeforeEach
    public void setUp() {
        // Construct a small test graph:
        // A (1) -- 10 km -- B (2)
        // |                  |
        // 2 km              1 km
        // |                  |
        // C (3) -- 2 km --- D (4)
        // Path A -> B direct: 1 stop, 10 km
        // Path A -> C -> D -> B: 3 stops, 2 + 2 + 1 = 5 km
        // An isolated node E (5)
        testGraph = new Graph();
        testGraph.addArea(new Area(1, "A", 0, 0));
        testGraph.addArea(new Area(2, "B", 100, 0));
        testGraph.addArea(new Area(3, "C", 0, 100));
        testGraph.addArea(new Area(4, "D", 100, 100));
        testGraph.addArea(new Area(5, "E", 200, 200));

        testGraph.addRoad(1, 2, 10.0);
        testGraph.addRoad(1, 3, 2.0);
        testGraph.addRoad(3, 4, 2.0);
        testGraph.addRoad(4, 2, 1.0);
    }

    @Test
    public void testDijkstraShortestDistance() {
        RouteResult result = Dijkstra.findRoute(testGraph, 1, 2);
        assertTrue(result.isFound());
        assertEquals(5.0, result.getTotalDistance(), 0.001); // 2 + 2 + 1 = 5
        assertEquals(3, result.getStops()); // A -> C -> D -> B
    }

    @Test
    public void testBfsFewestStops() {
        RouteResult result = Bfs.findRoute(testGraph, 1, 2);
        assertTrue(result.isFound());
        assertEquals(1, result.getStops()); // Direct A -> B is 1 stop
        assertEquals(10.0, result.getTotalDistance(), 0.001);
    }

    @Test
    public void testBlockedRoadsAreAvoided() {
        // Block the direct road A -> B
        testGraph.blockRoad(1, 2);

        // BFS must now take the alternative path A -> C -> D -> B
        RouteResult bfsResult = Bfs.findRoute(testGraph, 1, 2);
        assertTrue(bfsResult.isFound());
        assertEquals(3, bfsResult.getStops());
        assertEquals(5.0, bfsResult.getTotalDistance(), 0.001);

        // Now block road C -> D as well
        testGraph.blockRoad(3, 4);

        // All paths between 1 and 2 are blocked
        RouteResult blockedResult = Dijkstra.findRoute(testGraph, 1, 2);
        assertFalse(blockedResult.isFound());
        assertEquals(0, blockedResult.getPath().size());

        // Unblock road and verify it works again
        testGraph.unblockRoad(1, 2);
        RouteResult unblockedResult = Dijkstra.findRoute(testGraph, 1, 2);
        assertTrue(unblockedResult.isFound());
    }

    @Test
    public void testUnreachableAreaGivesNoRoute() {
        // E (5) is not connected to any other node
        RouteResult resultDijkstra = Dijkstra.findRoute(testGraph, 1, 5);
        assertFalse(resultDijkstra.isFound(), "Dijkstra should report no route");

        RouteResult resultBfs = Bfs.findRoute(testGraph, 1, 5);
        assertFalse(resultBfs.isFound(), "BFS should report no route");

        RouteResult resultDfs = Dfs.findRoute(testGraph, 1, 5);
        assertFalse(resultDfs.isFound(), "DFS should report no route");
    }

    @Test
    public void testRouteSorter() {
        MyLinkedList<RouteResult> routes = new MyLinkedList<>();
        MyLinkedList<Area> p1 = new MyLinkedList<>();
        p1.add(new Area(1, "A", 0, 0));
        p1.add(new Area(2, "B", 0, 0));

        MyLinkedList<Area> p2 = new MyLinkedList<>();
        p2.add(new Area(1, "A", 0, 0));
        p2.add(new Area(3, "C", 0, 0));
        p2.add(new Area(2, "B", 0, 0));

        routes.add(RouteResult.success(p1, 15.0, new MyLinkedList<>()));
        routes.add(RouteResult.success(p2, 7.0, new MyLinkedList<>()));

        MyLinkedList<RouteResult> sortedByDist = RouteSorter.sortByDistance(routes);
        assertEquals(7.0, sortedByDist.get(0).getTotalDistance());
        assertEquals(15.0, sortedByDist.get(1).getTotalDistance());

        MyLinkedList<RouteResult> sortedByStops = RouteSorter.sortByStops(routes);
        assertEquals(1, sortedByStops.get(0).getStops());
        assertEquals(2, sortedByStops.get(1).getStops());
    }
}
