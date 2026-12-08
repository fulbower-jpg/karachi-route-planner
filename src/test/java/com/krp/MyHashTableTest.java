package com.krp;

import com.krp.ds.MyHashTable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyHashTableTest {

    private MyHashTable<String, Integer> table;

    @BeforeEach
    public void setUp() {
        table = new MyHashTable<>();
    }

    @Test
    public void testEmptyTable() {
        assertTrue(table.isEmpty());
        assertEquals(0, table.size());
        assertNull(table.get("key"));
        assertFalse(table.containsKey("key"));
    }

    @Test
    public void testPutAndGet() {
        table.put("Saddar", 7);
        table.put("Clifton", 3);
        table.put("DHA", 4);

        assertEquals(3, table.size());
        assertFalse(table.isEmpty());
        assertEquals(7, table.get("Saddar"));
        assertEquals(3, table.get("Clifton"));
        assertEquals(4, table.get("DHA"));
        assertTrue(table.containsKey("Saddar"));
        assertFalse(table.containsKey("Gulshan"));
    }

    @Test
    public void testUpdateExistingKey() {
        table.put("Saddar", 7);
        table.put("Saddar", 77);

        assertEquals(1, table.size());
        assertEquals(77, table.get("Saddar"));
    }

    @Test
    public void testResizeAndCollision() {
        // Insert enough items to trigger resizing and ensure collisions are resolved
        for (int i = 0; i < 50; i++) {
            table.put("Area" + i, i);
        }

        assertEquals(50, table.size());
        for (int i = 0; i < 50; i++) {
            assertEquals(i, table.get("Area" + i));
            assertTrue(table.containsKey("Area" + i));
        }
    }
}
