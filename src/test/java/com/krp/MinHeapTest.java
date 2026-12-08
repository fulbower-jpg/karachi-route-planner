package com.krp;

import com.krp.ds.MinHeap;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class MinHeapTest {

    @Test
    public void testMinHeapOrdering() {
        MinHeap heap = new MinHeap();
        assertTrue(heap.isEmpty());
        assertEquals(0, heap.size());

        heap.insert(10, 50.0);
        heap.insert(20, 10.0);
        heap.insert(30, 25.0);
        heap.insert(40, 5.0);
        heap.insert(50, 100.0);

        assertEquals(5, heap.size());
        assertFalse(heap.isEmpty());

        assertEquals(40, heap.extractMin().getId()); // priority 5.0
        assertEquals(20, heap.extractMin().getId()); // priority 10.0
        assertEquals(30, heap.extractMin().getId()); // priority 25.0
        assertEquals(10, heap.extractMin().getId()); // priority 50.0
        assertEquals(50, heap.extractMin().getId()); // priority 100.0

        assertTrue(heap.isEmpty());
        assertThrows(NoSuchElementException.class, heap::extractMin);
    }
}
