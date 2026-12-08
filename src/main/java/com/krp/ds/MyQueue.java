package com.krp.ds;

import java.util.NoSuchElementException;

// Data structure: Queue (FIFO). Used for: Breadth-First Search (BFS) level-order exploration.
public class MyQueue<T> {

    // Internal linked list where items are added at tail and removed from head
    private final MyLinkedList<T> list;

    public MyQueue() {
        this.list = new MyLinkedList<>();
    }

    // Add item to the back of the queue (O(1))
    public void enqueue(T item) {
        list.add(item);
    }

    // Remove and return item from the front of the queue (O(1))
    public T dequeue() {
        if (isEmpty()) {
            throw new NoSuchElementException("Queue is empty.");
        }
        return list.removeFirst();
    }

    // Peek at the front item without removing it
    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return list.peekFirst();
    }

    // Check if queue is empty
    public boolean isEmpty() {
        return list.isEmpty();
    }

    // Number of elements in the queue
    public int size() {
        return list.size();
    }

    // Clear all elements
    public void clear() {
        list.clear();
    }
}
