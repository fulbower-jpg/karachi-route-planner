package com.krp.ds;

import java.util.NoSuchElementException;

// Data structure: Min-Heap (Binary Priority Queue). Used for: Dijkstra's algorithm to extract the lowest-distance area in O(log V) time.
/*
 * Design Note on Duplicate Entries & Stale Check:
 * Instead of maintaining an inverted index table to support decreaseKey (which adds
 * significant code complexity and pointer maintenance), we allow inserting duplicate entries
 * whenever a shorter path to an area is discovered.
 * When extractMin() retrieves an entry during Dijkstra, we simply compare the extracted
 * priority against the current recorded shortest distance for that area. If the extracted
 * priority is larger, the entry is stale and safely ignored.
 * This approach is standard in competitive programming and graph theory, achieving the exact
 * same O((V + E) log V) complexity with much simpler and more reliable code.
 */
public class MinHeap {

    public static class HeapNode {
        private final int id;
        private final double priority;

        public HeapNode(int id, double priority) {
            this.id = id;
            this.priority = priority;
        }

        public int getId() {
            return id;
        }

        public double getPriority() {
            return priority;
        }
    }

    private static final int INITIAL_CAPACITY = 16;
    private HeapNode[] heap;
    private int size;

    public MinHeap() {
        this.heap = new HeapNode[INITIAL_CAPACITY];
        this.size = 0;
    }

    // Insert an item with a given priority into the min-heap
    public void insert(int id, double priority) {
        if (size == heap.length) {
            resize();
        }
        HeapNode node = new HeapNode(id, priority);
        heap[size] = node;
        bubbleUp(size);
        size++;
    }

    // Extract the element with the lowest priority value
    public HeapNode extractMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("MinHeap is empty.");
        }
        HeapNode min = heap[0];
        heap[0] = heap[size - 1];
        heap[size - 1] = null;
        size--;

        if (size > 0) {
            bubbleDown(0);
        }
        return min;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    // Move element up to restore min-heap invariant
    private void bubbleUp(int index) {
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            if (heap[index].priority < heap[parentIndex].priority) {
                swap(index, parentIndex);
                index = parentIndex;
            } else {
                break;
            }
        }
    }

    // Move element down to restore min-heap invariant
    private void bubbleDown(int index) {
        while (index < size) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;

            if (left < size && heap[left].priority < heap[smallest].priority) {
                smallest = left;
            }
            if (right < size && heap[right].priority < heap[smallest].priority) {
                smallest = right;
            }

            if (smallest != index) {
                swap(index, smallest);
                index = smallest;
            } else {
                break;
            }
        }
    }

    private void swap(int i, int j) {
        HeapNode temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    private void resize() {
        HeapNode[] newHeap = new HeapNode[heap.length * 2];
        for (int i = 0; i < heap.length; i++) {
            newHeap[i] = heap[i];
        }
        heap = newHeap;
    }
}
