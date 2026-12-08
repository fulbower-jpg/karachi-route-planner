package com.krp.ds;

// Data structure: Trie (Prefix Tree). Used for: Fast case-insensitive autocomplete and prefix searching of area names.
public class Trie {

    private static class TrieNode {
        // Support standard ASCII characters (0 to 127) covering letters, spaces, hyphens, and digits
        TrieNode[] children = new TrieNode[128];
        boolean isEndOfWord = false;
        String originalName = null;
    }

    private final TrieNode root;

    public Trie() {
        this.root = new TrieNode();
    }

    // Insert an area name into the trie
    public void insert(String name) {
        if (name == null || name.trim().isEmpty()) {
            return;
        }

        TrieNode current = root;
        String lower = name.trim().toLowerCase();

        for (int i = 0; i < lower.length(); i++) {
            char ch = lower.charAt(i);
            if (ch >= 128) {
                continue; // Skip any non-standard ASCII
            }
            if (current.children[ch] == null) {
                current.children[ch] = new TrieNode();
            }
            current = current.children[ch];
        }

        current.isEndOfWord = true;
        current.originalName = name.trim();
    }

    // Search if an area name exists in the trie
    public boolean search(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }

        TrieNode node = findNode(name.trim().toLowerCase());
        return node != null && node.isEndOfWord;
    }

    // Retrieve all area names that start with the given prefix (case-insensitive)
    public MyLinkedList<String> getWordsWithPrefix(String prefix) {
        MyLinkedList<String> results = new MyLinkedList<>();
        if (prefix == null) {
            return results;
        }

        String lowerPrefix = prefix.trim().toLowerCase();
        TrieNode prefixNode = findNode(lowerPrefix);

        if (prefixNode != null) {
            collectAllWords(prefixNode, results);
        }
        return results;
    }

    // Helper method to navigate to the node representing the prefix
    private TrieNode findNode(String str) {
        TrieNode current = root;
        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);
            if (ch >= 128 || current.children[ch] == null) {
                return null;
            }
            current = current.children[ch];
        }
        return current;
    }

    // Recursive helper to collect all words in the subtree
    private void collectAllWords(TrieNode node, MyLinkedList<String> results) {
        if (node == null) {
            return;
        }
        if (node.isEndOfWord && node.originalName != null) {
            results.add(node.originalName);
        }
        for (int i = 0; i < 128; i++) {
            if (node.children[i] != null) {
                collectAllWords(node.children[i], results);
            }
        }
    }
}
