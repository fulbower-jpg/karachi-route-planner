package com.krp.ds;

// Data structure: Hash Table (Chaining). Used for: Fast O(1) average lookup of areas by name and ID.
public class MyHashTable<K, V> {

    // Entry node for separate chaining collision resolution
    private static class Entry<K, V> {
        K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
    }

    private static final int INITIAL_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    @SuppressWarnings("unchecked")
    private Entry<K, V>[] buckets = new Entry[INITIAL_CAPACITY];
    private int size = 0;

    public MyHashTable() {
    }

    // Compute array index for a key
    private int getBucketIndex(K key) {
        if (key == null) {
            return 0;
        }
        int hashCode = key.hashCode();
        // Math.abs to handle negative hashCodes, then modulo array length
        return Math.abs(hashCode % buckets.length);
    }

    // Insert or update a key-value pair
    public void put(K key, V value) {
        int index = getBucketIndex(key);
        Entry<K, V> current = buckets[index];

        // Check if key already exists in the chain
        while (current != null) {
            if ((key == null && current.key == null) || (key != null && key.equals(current.key))) {
                current.value = value;
                return;
            }
            current = current.next;
        }

        // Key not found, insert new entry at head of the bucket chain
        Entry<K, V> newEntry = new Entry<>(key, value);
        newEntry.next = buckets[index];
        buckets[index] = newEntry;
        size++;

        // Resize if load factor exceeded
        if ((double) size / buckets.length >= LOAD_FACTOR) {
            resize();
        }
    }

    // Retrieve value by key; returns null if not found
    public V get(K key) {
        int index = getBucketIndex(key);
        Entry<K, V> current = buckets[index];
        while (current != null) {
            if ((key == null && current.key == null) || (key != null && key.equals(current.key))) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    // Check if key exists in the table
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    // Number of key-value pairs stored
    public int size() {
        return size;
    }

    // Check if table is empty
    public boolean isEmpty() {
        return size == 0;
    }

    // Resize array when load factor exceeds 0.75
    @SuppressWarnings("unchecked")
    private void resize() {
        Entry<K, V>[] oldBuckets = buckets;
        buckets = new Entry[oldBuckets.length * 2];
        size = 0;

        for (int i = 0; i < oldBuckets.length; i++) {
            Entry<K, V> current = oldBuckets[i];
            while (current != null) {
                put(current.key, current.value);
                current = current.next;
            }
        }
    }
}
