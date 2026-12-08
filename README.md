# Karachi Route Planner

A desktop route-planning and algorithm visualization application built in **Java 21** and **JavaFX** as a third-semester **Data Structures and Algorithms (DSA)** university project — complete with an interactive **browser-based live simulator** so you can try it online with zero setup.

## 🌐 Live Web Demo

**[Launch Karachi Route Planner Simulator](https://fulbower-jpg.github.io/karachi-route-planner/)**

No JDK or Maven installation required — the web simulator runs directly in your browser and lets you test Dijkstra, BFS, DFS, Trie autocomplete, road closures, step-by-step map animations, and the 100,000-lookup benchmark.

## 👤 Author

**Aman Mushtaq**

## 📖 About

This project simulates a route planner for Karachi's road network using a custom adjacency-list graph loaded from text data files (`data/areas.txt` and `data/roads.txt`). Users can pick start and destination areas via Trie-powered autocomplete or by clicking directly on the interactive map, toggle road closures in real time, and watch step-by-step algorithm exploration animations.

It is designed to demonstrate core **Data Structures and Algorithms** concepts in a practical desktop application — including linked lists, stacks, queues, min-heaps, hash tables, tries, binary search trees, graph traversals, shortest-path search, and merge sort.

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 (Eclipse Temurin JDK 21) |
| UI Framework | JavaFX 21 (Canvas + Controls) |
| Styling | Plain CSS (`style.css` dark theme) |
| Data Storage | Flat text files (`areas.txt`, `roads.txt`) |
| Build Tool | Apache Maven (with Maven Wrapper) |
| Testing | JUnit 5 (27 unit & integration tests) |

## 📚 DSA Course Concept Mapping

| Course Concept | Class / Interface | File Path | Usage & Purpose |
|---|---|---|---|
| **Array** | `MinHeap`, `MyHashTable`, `Benchmark` | `ds/MinHeap.java`, `ds/MyHashTable.java` | Backing store for min-heap binary tree, hash table buckets, and linear scan benchmark. |
| **Singly Linked List** | `MyLinkedList<T>` | `ds/MyLinkedList.java` | Dynamic list for graph adjacency lists, route paths, and backing `MyStack` & `MyQueue`. |
| **Stack (LIFO)** | `MyStack<T>` | `ds/MyStack.java` | Iterative DFS traversal and search undo mechanism in `SearchHistory`. |
| **Queue (FIFO)** | `MyQueue<T>` | `ds/MyQueue.java` | Level-order exploration in Breadth-First Search (`Bfs`) for fewest stops. |
| **Min-Heap (Priority Queue)** | `MinHeap` | `ds/MinHeap.java` | Extracts the minimum-distance area in $\mathcal{O}(\log V)$ time during Dijkstra's algorithm. |
| **Hash Table (Chaining)** | `MyHashTable<K, V>` | `ds/MyHashTable.java` | $\mathcal{O}(1)$ average lookup of areas by name/ID and adjacency list mapping. |
| **Trie (Prefix Tree)** | `Trie` | `ds/Trie.java` | Fast case-insensitive prefix matching for real-time area name autocomplete. |
| **Binary Search Tree** | `BST` | `ds/BST.java` | Stores area names in sorted order for alphabetical listing via inorder traversal. |
| **Graph (Adjacency List)** | `Graph`, `Area`, `Road` | `model/Graph.java`, `model/Road.java` | Models Karachi areas as vertices and bidirectional roads as weighted edges. |
| **Sorting (Merge Sort)** | `RouteSorter` | `algo/RouteSorter.java` | $\mathcal{O}(N \log N)$ merge sort to rank DFS alternative routes by distance or stops. |
| **Searching** | `Benchmark`, `Trie`, `BST`, `MyHashTable` | `util/Benchmark.java` | Compares Array Linear Scan ($\mathcal{O}(N)$), BST ($\mathcal{O}(\log N)$), and Hash Table ($\mathcal{O}(1)$). |
| **Recursion** | `Dfs`, `BST`, `RouteSorter`, `Trie` | `algo/Dfs.java`, `ds/BST.java` | Backtracking all-routes DFS, BST traversal, Trie word collection, and merge sort. |

## ✨ Features

- 🗺️ **Interactive Karachi Map Canvas**: 25 areas positioned geographically on a resizable 1000×700 canvas with hover tooltips and a map legend
- 🧭 **Three Pathfinding Algorithms**:
  - **Dijkstra's Algorithm**: Shortest distance route (km) using a custom `MinHeap`
  - **Breadth-First Search (BFS)**: Fewest stops route using a custom `MyQueue`
  - **Depth-First Search (DFS)**: Alternative simple routes using `MyStack` and recursive backtracking, sortable via `RouteSorter`
- 🎬 **Step-by-Step Exploration Animation**: Highlights visited areas in cyan before drawing the final gold route, with Play, Pause, Reset, speed slider, and instant skip toggle
- ⚖️ **Algorithm Comparison**: Side-by-side "Compare Dijkstra vs BFS" scorecard comparing distance, stops, and explored areas
- 🚧 **Live Road Closures**: Click any road on the map (or select via dropdown) to block/unblock it and automatically reroute
- 🔍 **Trie Autocomplete**: Real-time area name suggestions as you type
- 🕘 **Search History & Undo**: Tracks the 10 most recent searches with stack-based Undo
- ⚡ **Performance Benchmark**: Measures 100,000 lookups across Linear Scan, BST, and Hash Table
- 💻 **Console Mode**: Full terminal menu interface also available via `ConsoleMain` or `--console`

## 🚀 How to Run

### Option 1: Interactive Web Simulator (Zero Setup)
Open the **[Live Web Demo](https://fulbower-jpg.github.io/karachi-route-planner/)** directly in your browser.

### Option 2: JavaFX Desktop App (Local)
#### Prerequisites
- **Java JDK 21**
- No separate Maven installation required — the repository includes the Maven Wrapper (`mvnw` / `mvnw.cmd`).

#### Launch the JavaFX Desktop App
```bash
# Windows (PowerShell / CMD)
.\mvnw.cmd javafx:run

# Linux / macOS
./mvnw javafx:run
```

### Launch the Console Version
```bash
# Windows
.\mvnw.cmd compile
java -cp target\classes com.krp.ConsoleMain

# Linux / macOS
./mvnw compile
java -cp target/classes com.krp.ConsoleMain
```

### Run Automated Tests
```bash
# Windows
.\mvnw.cmd test

# Linux / macOS
./mvnw test
```

## 📂 Project Structure

```
karachi-route-planner/
├── pom.xml                          # Maven configuration (Java 21, JavaFX 21, JUnit 5)
├── mvnw, mvnw.cmd, .mvn/            # Maven Wrapper
├── data/
│   ├── areas.txt                    # 25 Karachi areas with (x, y) coordinates
│   └── roads.txt                    # 48 bidirectional roads with approximate distances (km)
├── web/
│   ├── index.html                   # Browser-based live simulator (GitHub Pages)
│   ├── style.css                    # Dark theme UI stylesheet
│   └── app.js                       # Canvas renderer & DSA algorithm simulator
└── src/
    ├── main/
    │   ├── java/com/krp/
    │   │   ├── Main.java            # GUI entry point
    │   │   ├── ConsoleMain.java     # Console menu entry point
    │   │   ├── ds/                  # MyLinkedList, MyStack, MyQueue, MinHeap, MyHashTable, Trie, BST
    │   │   ├── model/               # Area, Road, Graph, RouteResult
    │   │   ├── algo/                # Dijkstra, Bfs, Dfs, RouteSorter
    │   │   ├── ui/                  # MainWindow, MapView, AutocompleteTextField
    │   │   └── util/                # DataLoader, SearchHistory, Benchmark
    │   └── resources/
    │       └── style.css            # Dark theme stylesheet
    └── test/java/com/krp/           # JUnit 5 unit & integration tests
```

## 🎓 Course Info

- **Course:** Data Structures and Algorithms (DSA)
- **Semester:** 3rd Semester
- **Institution:** Iqra University
