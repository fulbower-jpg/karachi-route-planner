package com.krp.algo;

import com.krp.ds.MyLinkedList;
import com.krp.model.RouteResult;

// Algorithm: Merge Sort for routes.
// Goal: Sorts alternative routes by distance (km) or by number of stops.
// Time Complexity: O(N log N) in all cases (worst, average, and best).
// Space Complexity: O(N) auxiliary space for merging subarrays.
public class RouteSorter {

    public enum SortCriteria {
        BY_DISTANCE,
        BY_STOPS
    }

    // Sorts a list of routes by total distance (km) in ascending order
    public static MyLinkedList<RouteResult> sortByDistance(MyLinkedList<RouteResult> routes) {
        return sort(routes, SortCriteria.BY_DISTANCE);
    }

    // Sorts a list of routes by number of stops in ascending order
    public static MyLinkedList<RouteResult> sortByStops(MyLinkedList<RouteResult> routes) {
        return sort(routes, SortCriteria.BY_STOPS);
    }

    // Main sort entry method using Merge Sort
    public static MyLinkedList<RouteResult> sort(MyLinkedList<RouteResult> routes, SortCriteria criteria) {
        if (routes == null || routes.size() <= 1) {
            return routes;
        }

        int n = routes.size();
        RouteResult[] array = new RouteResult[n];
        int i = 0;
        for (RouteResult r : routes) {
            array[i++] = r;
        }

        mergeSort(array, 0, n - 1, criteria);

        MyLinkedList<RouteResult> sortedList = new MyLinkedList<>();
        for (RouteResult r : array) {
            sortedList.add(r);
        }
        return sortedList;
    }

    private static void mergeSort(RouteResult[] array, int left, int right, SortCriteria criteria) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSort(array, left, mid, criteria);
            mergeSort(array, mid + 1, right, criteria);
            merge(array, left, mid, right, criteria);
        }
    }

    private static void merge(RouteResult[] array, int left, int mid, int right, SortCriteria criteria) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        RouteResult[] leftArr = new RouteResult[n1];
        RouteResult[] rightArr = new RouteResult[n2];

        for (int i = 0; i < n1; i++) {
            leftArr[i] = array[left + i];
        }
        for (int j = 0; j < n2; j++) {
            rightArr[j] = array[mid + 1 + j];
        }

        int i = 0, j = 0, k = left;
        while (i < n1 && j < n2) {
            boolean takeLeft;
            if (criteria == SortCriteria.BY_DISTANCE) {
                takeLeft = leftArr[i].getTotalDistance() <= rightArr[j].getTotalDistance();
            } else {
                takeLeft = leftArr[i].getStops() <= rightArr[j].getStops();
            }

            if (takeLeft) {
                array[k++] = leftArr[i++];
            } else {
                array[k++] = rightArr[j++];
            }
        }

        while (i < n1) {
            array[k++] = leftArr[i++];
        }
        while (j < n2) {
            array[k++] = rightArr[j++];
        }
    }
}
