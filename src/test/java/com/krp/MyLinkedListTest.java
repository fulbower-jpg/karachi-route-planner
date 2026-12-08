package com.krp;

import com.krp.ds.MyLinkedList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyLinkedListTest {

    private MyLinkedList<String> list;

    @BeforeEach
    public void setUp() {
        list = new MyLinkedList<>();
    }

    @Test
    public void testEmptyList() {
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testAddAndGet() {
        list.add("Saddar");
        list.add("Clifton");
        list.add("DHA");

        assertEquals(3, list.size());
        assertFalse(list.isEmpty());
        assertEquals("Saddar", list.get(0));
        assertEquals("Clifton", list.get(1));
        assertEquals("DHA", list.get(2));
    }

    @Test
    public void testAddFirst() {
        list.add("Clifton");
        list.addFirst("Saddar");

        assertEquals(2, list.size());
        assertEquals("Saddar", list.get(0));
        assertEquals("Clifton", list.get(1));
    }

    @Test
    public void testRemove() {
        list.add("Saddar");
        list.add("Clifton");
        list.add("DHA");

        assertTrue(list.remove("Clifton"));
        assertEquals(2, list.size());
        assertEquals("Saddar", list.get(0));
        assertEquals("DHA", list.get(1));

        // Remove head
        assertTrue(list.remove("Saddar"));
        assertEquals(1, list.size());
        assertEquals("DHA", list.get(0));

        // Remove non-existent
        assertFalse(list.remove("Gulshan"));
    }

    @Test
    public void testIteration() {
        list.add("Area1");
        list.add("Area2");
        list.add("Area3");

        int count = 0;
        for (String item : list) {
            count++;
            assertNotNull(item);
        }
        assertEquals(3, count);
    }

    @Test
    public void testOutOfBounds() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(0));
        list.add("OnlyItem");
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
    }
}
