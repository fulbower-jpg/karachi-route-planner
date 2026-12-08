package com.krp.util;

import com.krp.ds.BST;
import com.krp.model.Area;
import com.krp.model.Graph;

// Benchmarking tool comparing Linear Search, Binary Search Tree (BST), and Hash Table lookups
public class Benchmark {

    public static class BenchmarkResult {
        public final int iterations;
        public final double linearMs;
        public final double bstMs;
        public final double hashTableMs;

        public BenchmarkResult(int iterations, double linearMs, double bstMs, double hashTableMs) {
            this.iterations = iterations;
            this.linearMs = linearMs;
            this.bstMs = bstMs;
            this.hashTableMs = hashTableMs;
        }

        public String formatTable() {
            StringBuilder sb = new StringBuilder();
            sb.append("==============================================================\n");
            sb.append(String.format(" LOOKUP BENCHMARK RESULTS (%d iterations)\n", iterations));
            sb.append("==============================================================\n");
            sb.append(String.format("| %-22s | %-15s | %-14s |\n", "Data Structure", "Time (ms)", "Time Complexity"));
            sb.append("|------------------------|-----------------|----------------|\n");
            sb.append(String.format("| %-22s | %12.2f ms | %-14s |\n", "Array Linear Scan", linearMs, "O(N)"));
            sb.append(String.format("| %-22s | %12.2f ms | %-14s |\n", "Binary Search Tree", bstMs, "O(log N)"));
            sb.append(String.format("| %-22s | %12.2f ms | %-14s |\n", "Hash Table (Chaining)", hashTableMs, "O(1) average"));
            sb.append("==============================================================\n");
            sb.append("Analysis:\n");
            sb.append("- Hash Table is fastest because hashing maps the key directly to an array\n");
            sb.append("  index in O(1) average time, bypassing element-by-element comparisons.\n");
            sb.append("- BST achieves O(log N) average time by halving search space at each branch.\n");
            sb.append("- Array Linear Scan must inspect items sequentially until found, taking O(N).\n");
            return sb.toString();
        }
    }

    public static BenchmarkResult runBenchmark(Graph graph, BST bst, int iterations) {
        // Collect areas into an array for linear scan
        int areaCount = graph.areaCount();
        Area[] areas = new Area[areaCount];
        int idx = 0;
        for (Area a : graph.getAllAreas()) {
            areas[idx++] = a;
        }

        // Test sample keys across the map
        String[] targets = {
                "Saddar", "Clifton", "Gulshan-e-Iqbal", "Surjani Town",
                "Landhi", "Kemari", "Model Colony", "FB Area"
        };

        // Warm up the JVM JIT compiler
        for (int i = 0; i < 10_000; i++) {
            String t = targets[i % targets.length];
            graph.getAreaByName(t);
            bst.search(t);
        }

        // 1. Array Linear Scan (O(N))
        long startLinear = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            String target = targets[i % targets.length];
            for (int j = 0; j < areaCount; j++) {
                if (areas[j].getName().equalsIgnoreCase(target)) {
                    break;
                }
            }
        }
        long endLinear = System.nanoTime();
        double linearMs = (endLinear - startLinear) / 1_000_000.0;

        // 2. BST Search (O(log N))
        long startBst = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            String target = targets[i % targets.length];
            bst.search(target);
        }
        long endBst = System.nanoTime();
        double bstMs = (endBst - startBst) / 1_000_000.0;

        // 3. Hash Table Lookup (O(1))
        long startHash = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            String target = targets[i % targets.length];
            graph.getAreaByName(target);
        }
        long endHash = System.nanoTime();
        double hashMs = (endHash - startHash) / 1_000_000.0;

        return new BenchmarkResult(iterations, linearMs, bstMs, hashMs);
    }
}
