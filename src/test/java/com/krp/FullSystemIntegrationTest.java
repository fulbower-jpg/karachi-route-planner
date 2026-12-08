package com.krp;

import com.krp.algo.Bfs;
import com.krp.algo.Dfs;
import com.krp.algo.Dijkstra;
import com.krp.algo.RouteSorter;
import com.krp.ds.BST;
import com.krp.ds.Trie;
import com.krp.model.Area;
import com.krp.model.Graph;
import com.krp.model.RouteResult;
import com.krp.util.DataLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class FullSystemIntegrationTest {

    private Graph graph;
    private Trie trie;
    private BST bst;

    @BeforeEach
    public void setUp() throws IOException {
        graph = DataLoader.loadDefaultGraph();
        trie = new Trie();
        bst = new BST();

        for (Area a : graph.getAllAreas()) {
            trie.insert(a.getName());
            bst.insert(a.getName(), a);
        }
    }

    @Test
    public void testFullGraphAllPairsConnectivity() {
        var areas = graph.getAllAreas();
        assertEquals(25, areas.size(), "Graph must have exactly 25 areas");

        for (Area start : areas) {
            for (Area end : areas) {
                if (start.getId() == end.getId()) continue;

                // 1. Dijkstra Route
                RouteResult dijRes = Dijkstra.findRoute(graph, start.getId(), end.getId());
                assertTrue(dijRes.isFound(), "Dijkstra failed between " + start.getName() + " and " + end.getName());
                assertTrue(dijRes.getTotalDistance() > 0, "Distance must be positive");
                assertFalse(dijRes.getPath().isEmpty(), "Path must not be empty");
                assertEquals(start, dijRes.getPath().get(0), "First node must be start");
                assertEquals(end, dijRes.getPath().get(dijRes.getPath().size() - 1), "Last node must be end");

                // 2. BFS Route
                RouteResult bfsRes = Bfs.findRoute(graph, start.getId(), end.getId());
                assertTrue(bfsRes.isFound(), "BFS failed between " + start.getName() + " and " + end.getName());
                assertEquals(start, bfsRes.getPath().get(0));
                assertEquals(end, bfsRes.getPath().get(bfsRes.getPath().size() - 1));

                // 3. Mathematical optimality invariant:
                // Dijkstra distance <= BFS distance
                assertTrue(dijRes.getTotalDistance() <= bfsRes.getTotalDistance() + 0.0001,
                        "Dijkstra distance (" + dijRes.getTotalDistance() + ") should be <= BFS distance (" + bfsRes.getTotalDistance() + ")");

                // BFS stops <= Dijkstra stops
                assertTrue(bfsRes.getStops() <= dijRes.getStops(),
                        "BFS stops (" + bfsRes.getStops() + ") should be <= Dijkstra stops (" + dijRes.getStops() + ")");
            }
        }
    }

    @Test
    public void testDFSAlternativesForKeyRoutes() {
        Area saddar = graph.getAreaByName("Saddar");
        Area gulshan = graph.getAreaByName("Gulshan-e-Iqbal");
        assertNotNull(saddar);
        assertNotNull(gulshan);

        var dfsRoutes = Dfs.findAllRoutes(graph, saddar.getId(), gulshan.getId());
        assertFalse(dfsRoutes.isEmpty(), "DFS should discover alternative routes");

        var sortedByDist = RouteSorter.sortByDistance(dfsRoutes);
        for (int i = 0; i < sortedByDist.size() - 1; i++) {
            assertTrue(sortedByDist.get(i).getTotalDistance() <= sortedByDist.get(i + 1).getTotalDistance());
        }
    }
}
