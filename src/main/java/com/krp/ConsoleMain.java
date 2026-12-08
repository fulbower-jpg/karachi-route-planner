package com.krp;

import com.krp.algo.Bfs;
import com.krp.algo.Dfs;
import com.krp.algo.Dijkstra;
import com.krp.algo.RouteSorter;
import com.krp.ds.BST;
import com.krp.ds.MyLinkedList;
import com.krp.ds.Trie;
import com.krp.model.Area;
import com.krp.model.Graph;
import com.krp.model.RouteResult;
import com.krp.util.Benchmark;
import com.krp.util.DataLoader;
import com.krp.util.SearchHistory;

import java.util.Scanner;

// Console interface for Karachi Route Planner
public class ConsoleMain {

    public static void main(String[] args) {
        try {
            Graph graph = DataLoader.loadDefaultGraph();
            runMenu(graph, new Scanner(System.in));
        } catch (Exception e) {
            System.err.println("Fatal error starting console menu: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void runMenu(Graph graph, Scanner scanner) {
        Trie trie = new Trie();
        BST bst = new BST();
        SearchHistory history = new SearchHistory();

        // Populate Trie and BST from graph areas
        for (Area area : graph.getAllAreas()) {
            trie.insert(area.getName());
            bst.insert(area.getName(), area);
        }

        runMenu(graph, trie, bst, history, scanner);
    }

    public static void runMenu(Graph graph, Trie trie, BST bst, SearchHistory history, Scanner scanner) {
        System.out.println("==================================================");
        System.out.println("          KARACHI ROUTE PLANNER (Console)");
        System.out.println("==================================================");

        boolean running = true;
        while (running) {
            System.out.println("\nPlease choose an option:");
            System.out.println("1. Find Route (Dijkstra - Shortest Distance)");
            System.out.println("2. Find Route (BFS - Fewest Stops)");
            System.out.println("3. Find Route (DFS - Alternative Routes)");
            System.out.println("4. Autocomplete Area Name (Trie Prefix Search)");
            System.out.println("5. List All Areas Alphabetically (BST Inorder)");
            System.out.println("6. View Search History");
            System.out.println("7. Undo Last Search");
            System.out.println("8. Block a Road");
            System.out.println("9. Unblock a Road");
            System.out.println("10. Run Lookup Benchmark (Array vs BST vs Hash Table)");
            System.out.println("11. Exit");
            System.out.print("> ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleRouteSearch(graph, history, scanner, "DIJKSTRA");
                    break;
                case "2":
                    handleRouteSearch(graph, history, scanner, "BFS");
                    break;
                case "3":
                    handleDfsSearch(graph, history, scanner);
                    break;
                case "4":
                    handleAutocomplete(trie, scanner);
                    break;
                case "5":
                    handleListAlphabetical(bst);
                    break;
                case "6":
                    handleViewHistory(history);
                    break;
                case "7":
                    handleUndo(history);
                    break;
                case "8":
                    handleRoadClosure(graph, scanner, true);
                    break;
                case "9":
                    handleRoadClosure(graph, scanner, false);
                    break;
                case "10":
                    handleBenchmark(graph, bst);
                    break;
                case "11":
                    System.out.println("Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 11.");
            }
        }
    }

    private static void handleRouteSearch(Graph graph, SearchHistory history, Scanner scanner, String algo) {
        System.out.print("Enter START area name: ");
        if (!scanner.hasNextLine()) return;
        String startName = scanner.nextLine().trim();
        Area start = graph.getAreaByName(startName);
        if (start == null) {
            System.out.println("Error: Unknown area '" + startName + "'. Please check spelling.");
            return;
        }

        System.out.print("Enter END area name: ");
        if (!scanner.hasNextLine()) return;
        String endName = scanner.nextLine().trim();
        Area end = graph.getAreaByName(endName);
        if (end == null) {
            System.out.println("Error: Unknown area '" + endName + "'. Please check spelling.");
            return;
        }

        RouteResult result;
        if ("DIJKSTRA".equalsIgnoreCase(algo)) {
            result = Dijkstra.findRoute(graph, start.getId(), end.getId());
        } else {
            result = Bfs.findRoute(graph, start.getId(), end.getId());
        }

        if (result.isFound()) {
            history.recordSearch(start.getName(), end.getName(), algo, result.getTotalDistance(), result.formatRoute());
        }

        printResult(algo, start.getName(), end.getName(), result);
    }

    private static void handleDfsSearch(Graph graph, SearchHistory history, Scanner scanner) {
        System.out.print("Enter START area name: ");
        if (!scanner.hasNextLine()) return;
        String startName = scanner.nextLine().trim();
        Area start = graph.getAreaByName(startName);
        if (start == null) {
            System.out.println("Error: Unknown area '" + startName + "'.");
            return;
        }

        System.out.print("Enter END area name: ");
        if (!scanner.hasNextLine()) return;
        String endName = scanner.nextLine().trim();
        Area end = graph.getAreaByName(endName);
        if (end == null) {
            System.out.println("Error: Unknown area '" + endName + "'.");
            return;
        }

        System.out.println("\nFinding routes using DFS...");
        var allRoutes = Dfs.findAllRoutes(graph, start.getId(), end.getId());
        if (allRoutes.isEmpty()) {
            System.out.println("No route found between " + start.getName() + " and " + end.getName());
            return;
        }

        System.out.println("Found " + allRoutes.size() + " route(s):");
        var sorted = RouteSorter.sortByDistance(allRoutes);
        int idx = 1;
        for (RouteResult r : sorted) {
            System.out.println(idx + ". Distance: " + r.getTotalDistance() + " km | Stops: " + r.getStops() + " | Path: " + r.formatRoute());
            idx++;
        }

        RouteResult best = sorted.get(0);
        history.recordSearch(start.getName(), end.getName(), "DFS", best.getTotalDistance(), best.formatRoute());
    }

    private static void handleAutocomplete(Trie trie, Scanner scanner) {
        System.out.print("Type prefix to search (e.g. 'Kar' or 'Gul'): ");
        if (!scanner.hasNextLine()) return;
        String prefix = scanner.nextLine().trim();
        MyLinkedList<String> matches = trie.getWordsWithPrefix(prefix);
        if (matches.isEmpty()) {
            System.out.println("No areas match prefix '" + prefix + "'.");
        } else {
            System.out.println("Autocomplete suggestions (" + matches.size() + " matches):");
            for (String name : matches) {
                System.out.println("  -> " + name);
            }
        }
    }

    private static void handleListAlphabetical(BST bst) {
        System.out.println("\nAlphabetical List of Areas (from BST Inorder Traversal):");
        MyLinkedList<Area> sortedAreas = bst.inorderTraversal();
        int idx = 1;
        for (Area area : sortedAreas) {
            System.out.println(String.format(" %2d. %s (ID: %d)", idx++, area.getName(), area.getId()));
        }
    }

    private static void handleViewHistory(SearchHistory history) {
        System.out.println("\nRecent Search History (Newest first, max 10):");
        if (history.isEmpty()) {
            System.out.println("  (No searches recorded yet)");
            return;
        }
        int idx = 1;
        for (SearchHistory.SearchRecord r : history.getHistory()) {
            System.out.println(" " + (idx++) + ". " + r);
        }
    }

    private static void handleUndo(SearchHistory history) {
        SearchHistory.SearchRecord undone = history.undoLastSearch();
        if (undone == null) {
            System.out.println("No search history to undo.");
        } else {
            System.out.println("Undone previous search: " + undone);
        }
    }

    private static void handleRoadClosure(Graph graph, Scanner scanner, boolean block) {
        String action = block ? "BLOCK" : "UNBLOCK";
        System.out.print("Enter first area of road to " + action + ": ");
        if (!scanner.hasNextLine()) return;
        String name1 = scanner.nextLine().trim();
        Area a1 = graph.getAreaByName(name1);
        if (a1 == null) {
            System.out.println("Area '" + name1 + "' not found.");
            return;
        }

        System.out.print("Enter second area of road to " + action + ": ");
        if (!scanner.hasNextLine()) return;
        String name2 = scanner.nextLine().trim();
        Area a2 = graph.getAreaByName(name2);
        if (a2 == null) {
            System.out.println("Area '" + name2 + "' not found.");
            return;
        }

        boolean updated;
        if (block) {
            updated = graph.blockRoad(a1.getId(), a2.getId());
        } else {
            updated = graph.unblockRoad(a1.getId(), a2.getId());
        }

        if (updated) {
            System.out.println("Successfully " + (block ? "BLOCKED" : "UNBLOCKED") + " road between " + a1.getName() + " and " + a2.getName() + "!");
        } else {
            System.out.println("No direct road connects " + a1.getName() + " and " + a2.getName() + ".");
        }
    }

    private static void handleBenchmark(Graph graph, BST bst) {
        System.out.println("\nRunning benchmark across 100,000 lookups. Please wait...");
        Benchmark.BenchmarkResult result = Benchmark.runBenchmark(graph, bst, 100_000);
        System.out.println(result.formatTable());
    }

    private static void printResult(String algo, String start, String end, RouteResult result) {
        System.out.println("\n--------------------------------------------------");
        System.out.println("Result (" + algo + ") from " + start + " to " + end + ":");
        if (!result.isFound()) {
            System.out.println("Status: NO ROUTE FOUND (Roads may be blocked)");
            System.out.println("Areas explored: " + result.getVisitedOrder().size());
        } else {
            System.out.println("Path: " + result.formatRoute());
            System.out.println("Total Distance: " + result.getTotalDistance() + " km");
            System.out.println("Number of Stops: " + result.getStops());
            System.out.println("Total Areas Explored: " + result.getVisitedOrder().size());
        }
        System.out.println("--------------------------------------------------");
    }
}
