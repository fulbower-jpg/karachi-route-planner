package com.krp.ds;

// Data structure: Stack (LIFO). Used for: Depth-First Search (DFS) path traversal and search undo history.
public class MyStack<T> {

    // Internal linked list where head represents the top of the stack
    private final MyLinkedList<T> list;

    public MyStack() {
        this.list = new MyLinkedList<>();
    }

    // Push item onto the top of the stack (O(1))
    public void push(T item) {
        list.addFirst(item);
    }

    // Remove and return item from the top of the stack (O(1))
    public T pop() {
        if (isEmpty()) {
            throw new java.util.EmptyStackException();
        }
        return list.removeFirst();
    }

    // Peek at item on the top without removing it
    public T peek() {
        if (isEmpty()) {
            throw new java.util.EmptyStackException();
        }
        return list.peekFirst();
    }

    // Check if stack is empty
    public boolean isEmpty() {
        return list.isEmpty();
    }

    // Number of elements in the stack
    public int size() {
        return list.size();
    }

    // Clear all elements
    public void clear() {
        list.clear();
    }
}
