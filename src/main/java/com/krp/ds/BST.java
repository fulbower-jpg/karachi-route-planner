package com.krp.ds;

import com.krp.model.Area;

// Data structure: Binary Search Tree (BST). Used for: Storing area names in sorted order and supporting O(log N) average-time alphabetical lookup.
public class BST {

    private static class BSTNode {
        String key;
        Area area;
        BSTNode left;
        BSTNode right;

        BSTNode(String key, Area area) {
            this.key = key;
            this.area = area;
            this.left = null;
            this.right = null;
        }
    }

    private BSTNode root;
    private int size;

    public BST() {
        this.root = null;
        this.size = 0;
    }

    // Insert an area using its name as the sorting key
    public void insert(String name, Area area) {
        if (name == null || area == null) {
            return;
        }
        root = insertRec(root, name.trim(), area);
    }

    private BSTNode insertRec(BSTNode current, String name, Area area) {
        if (current == null) {
            size++;
            return new BSTNode(name, area);
        }

        int cmp = name.compareToIgnoreCase(current.key);
        if (cmp < 0) {
            current.left = insertRec(current.left, name, area);
        } else if (cmp > 0) {
            current.right = insertRec(current.right, name, area);
        } else {
            // Key already exists, update area reference
            current.area = area;
        }
        return current;
    }

    // Search for an area by name (case-insensitive)
    public Area search(String name) {
        if (name == null) {
            return null;
        }
        return searchRec(root, name.trim());
    }

    private Area searchRec(BSTNode current, String name) {
        if (current == null) {
            return null;
        }

        int cmp = name.compareToIgnoreCase(current.key);
        if (cmp == 0) {
            return current.area;
        } else if (cmp < 0) {
            return searchRec(current.left, name);
        } else {
            return searchRec(current.right, name);
        }
    }

    // Inorder traversal produces areas in alphabetical order
    public MyLinkedList<Area> inorderTraversal() {
        MyLinkedList<Area> result = new MyLinkedList<>();
        inorderRec(root, result);
        return result;
    }

    private void inorderRec(BSTNode node, MyLinkedList<Area> result) {
        if (node != null) {
            inorderRec(node.left, result);
            result.add(node.area);
            inorderRec(node.right, result);
        }
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}
