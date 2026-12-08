package com.krp;

import com.krp.ds.MyQueue;
import com.krp.ds.MyStack;
import org.junit.jupiter.api.Test;

import java.util.EmptyStackException;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class MyStackAndQueueTest {

    @Test
    public void testStackLIFO() {
        MyStack<String> stack = new MyStack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());

        stack.push("First");
        stack.push("Second");
        stack.push("Third");

        assertEquals(3, stack.size());
        assertEquals("Third", stack.peek());
        assertEquals("Third", stack.pop());
        assertEquals("Second", stack.pop());
        assertEquals("First", stack.pop());
        assertTrue(stack.isEmpty());

        assertThrows(EmptyStackException.class, stack::pop);
    }

    @Test
    public void testQueueFIFO() {
        MyQueue<String> queue = new MyQueue<>();
        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());

        queue.enqueue("First");
        queue.enqueue("Second");
        queue.enqueue("Third");

        assertEquals(3, queue.size());
        assertEquals("First", queue.peek());
        assertEquals("First", queue.dequeue());
        assertEquals("Second", queue.dequeue());
        assertEquals("Third", queue.dequeue());
        assertTrue(queue.isEmpty());

        assertThrows(NoSuchElementException.class, queue::dequeue);
    }
}
