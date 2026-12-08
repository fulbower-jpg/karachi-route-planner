package com.krp;

import com.krp.model.Area;
import com.krp.model.Graph;
import com.krp.model.Road;
import com.krp.util.DataLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class GraphTest {

    private Graph graph;

    @BeforeEach
    public void setUp() {
        graph = new Graph();
    }

    @Test
    public void testAddAreaAndLookup() {
        Area saddar = new Area(1, "Saddar", 360, 480);
        Area clifton = new Area(2, "Clifton", 340, 590);

        graph.addArea(saddar);
        graph.addArea(clifton);

        assertEquals(2, graph.areaCount());
        assertEquals(saddar, graph.getArea(1));
        assertEquals(clifton, graph.getArea(2));

        // Fast case-insensitive name lookup via hash table
        assertEquals(saddar, graph.getAreaByName("Saddar"));
        assertEquals(saddar, graph.getAreaByName("saddar"));
        assertEquals(clifton, graph.getAreaByName("CLIFTON"));
        assertNull(graph.getAreaByName("NonExistent"));
    }

    @Test
    public void testRoadsWorkBothWays() {
        Area saddar = new Area(1, "Saddar", 360, 480);
        Area clifton = new Area(2, "Clifton", 340, 590);

        graph.addArea(saddar);
        graph.addArea(clifton);
        graph.addRoad(1, 2, 4.5);

        // Saddar should have neighbor Clifton
        var saddarNeighbors = graph.getNeighbors(1);
        assertEquals(1, saddarNeighbors.size());
        Road road1 = saddarNeighbors.get(0);
        assertEquals("Clifton", road1.getTo().getName());
        assertEquals(4.5, road1.getDistance());

        // Clifton should have neighbor Saddar
        var cliftonNeighbors = graph.getNeighbors(2);
        assertEquals(1, cliftonNeighbors.size());
        Road road2 = cliftonNeighbors.get(0);
        assertEquals("Saddar", road2.getTo().getName());
        assertEquals(4.5, road2.getDistance());
    }

    @Test
    public void testDefaultDataLoadingAndConnectivity() throws IOException {
        Graph karachiGraph = DataLoader.loadDefaultGraph();

        // Check we have 25 areas
        assertEquals(25, karachiGraph.areaCount(), "Should load 25 Karachi areas");

        // Every area must connect to at least 2 others
        for (Area area : karachiGraph.getAllAreas()) {
            int degree = karachiGraph.getNeighbors(area).size();
            assertTrue(degree >= 2, area.getName() + " has " + degree + " neighbors, expected >= 2");
        }
    }
}
