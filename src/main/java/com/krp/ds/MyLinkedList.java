package com.krp.ds;

import java.util.Iterator;
import java.util.NoSuchElementException;

// Data structure: Singly Linked List. Used for: Storing adjacency lists, routes, and dynamic lists of elements.
public class MyLinkedList<T> implements Iterable<T> {

    // Node class representing an element and a pointer to the next element
    private static class Node<T> {
        T data;
        Node<T> next;

        Node(T data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public MyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    // Add an item to the end of the list
    public void add(T item) {
        Node<T> newNode = new Node<>(item);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    // Add an item to the beginning of the list
    public void addFirst(T item) {
        Node<T> newNode = new Node<>(item);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            newNode.next = head;
            head = newNode;
        }
        size++;
    }

    // Remove the first item from the list and return its data (O(1))
    public T removeFirst() {
        if (head == null) {
            throw new NoSuchElementException("Cannot remove from an empty list.");
        }
        T data = head.data;
        head = head.next;
        if (head == null) {
            tail = null;
        }
        size--;
        return data;
    }

    // Peek at the first item without removing it
    public T peekFirst() {
        if (head == null) {
            return null;
        }
        return head.data;
    }

    // Remove the first occurrence of an item
    public boolean remove(T item) {
        if (head == null) {
            return false;
        }

        // If the head needs to be removed
        if ((item == null && head.data == null) || (item != null && item.equals(head.data))) {
            head = head.next;
            if (head == null) {
                tail = null;
            }
            size--;
            return true;
        }

        // Search for the item in the rest of the list
        Node<T> current = head;
        while (current.next != null) {
            T nextData = current.next.data;
            if ((item == null && nextData == null) || (item != null && item.equals(nextData))) {
                if (current.next == tail) {
                    tail = current;
                }
                current.next = current.next.next;
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // Get item at a specific 0-based index
    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.data;
    }

    // Returns the number of items in the list
    public int size() {
        return size;
    }

    // Check if list has no items
    public boolean isEmpty() {
        return size == 0;
    }

    // Remove all items from list
    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    // Support for enhanced for-loop (for T item : list)
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Node<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                if (current == null) {
                    throw new NoSuchElementException();
                }
                T data = current.data;
                current = current.next;
                return data;
            }
        };
    }
}
