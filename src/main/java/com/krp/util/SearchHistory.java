package com.krp.util;

import com.krp.ds.MyLinkedList;
import com.krp.ds.MyStack;

// Utility class to record recent searches (up to 10) and support undo operations
public class SearchHistory {

    public static class SearchRecord {
        private final String startName;
        private final String endName;
        private final String algorithm;
        private final double distanceKm;
        private final String routeSummary;

        public SearchRecord(String startName, String endName, String algorithm, double distanceKm, String routeSummary) {
            this.startName = startName;
            this.endName = endName;
            this.algorithm = algorithm;
            this.distanceKm = distanceKm;
            this.routeSummary = routeSummary;
        }

        public String getStartName() {
            return startName;
        }

        public String getEndName() {
            return endName;
        }

        public String getAlgorithm() {
            return algorithm;
        }

        public double getDistanceKm() {
            return distanceKm;
        }

        public String getRouteSummary() {
            return routeSummary;
        }

        @Override
        public String toString() {
            return "[" + algorithm + "] " + startName + " -> " + endName + " (" + distanceKm + " km)";
        }
    }

    private static final int MAX_HISTORY = 10;
    private final MyLinkedList<SearchRecord> historyList;
    private final MyStack<SearchRecord> undoStack;

    public SearchHistory() {
        this.historyList = new MyLinkedList<>();
        this.undoStack = new MyStack<>();
    }

    // Add a new search to history (newest first, max 10 entries)
    public void recordSearch(String start, String end, String algorithm, double distance, String routeSummary) {
        SearchRecord record = new SearchRecord(start, end, algorithm, distance, routeSummary);
        undoStack.push(record);
        historyList.addFirst(record);

        // Enforce maximum capacity of 10
        if (historyList.size() > MAX_HISTORY) {
            // Remove oldest item from end of list
            SearchRecord oldest = historyList.get(historyList.size() - 1);
            historyList.remove(oldest);
        }
    }

    // Undo the most recent search
    public SearchRecord undoLastSearch() {
        if (undoStack.isEmpty() || historyList.isEmpty()) {
            return null;
        }
        SearchRecord record = undoStack.pop();
        historyList.remove(record);
        return record;
    }

    // Get all stored searches (newest first)
    public MyLinkedList<SearchRecord> getHistory() {
        return historyList;
    }

    public int size() {
        return historyList.size();
    }

    public boolean isEmpty() {
        return historyList.isEmpty();
    }
}
