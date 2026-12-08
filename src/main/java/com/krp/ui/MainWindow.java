package com.krp.ui;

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
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

// Main JavaFX Application Window for Karachi Route Planner
public class MainWindow extends Application {

    private Graph graph;
    private Trie trie;
    private BST bst;
    private SearchHistory searchHistory;

    private MapView mapView;
    private AutocompleteTextField startField;
    private AutocompleteTextField endField;
    private ComboBox<String> algoSelector;
    private Label statusLabel;
    private Label distanceLabel;
    private Label stopsLabel;
    private Label visitedCountLabel;
    private TextArea routePathArea;

    private ListView<String> dfsRoutesListView;
    private MyLinkedList<RouteResult> currentDfsRoutes;
    private ObservableList<String> historyObservableList;

    private ComboBox<String> blockArea1Combo;
    private ComboBox<String> blockArea2Combo;

    // Animation Controls
    private Timeline animationTimeline;
    private RouteResult lastResultForAnimation;
    private int currentVisitedAnimIndex = 0;
    private int currentEdgeAnimIndex = 0;
    private boolean isAnimatingPathEdges = false;

    private Slider speedSlider;
    private CheckBox skipAnimationCheck;
    private Button playBtn;
    private Button pauseBtn;
    private Button resetBtn;

    @Override
    public void init() throws Exception {
        super.init();
        try {
            graph = DataLoader.loadDefaultGraph();
        } catch (IOException e) {
            System.err.println("Failed to load graph data: " + e.getMessage());
            graph = new Graph();
        }

        trie = new Trie();
        bst = new BST();
        searchHistory = new SearchHistory();

        for (Area area : graph.getAllAreas()) {
            trie.insert(area.getName());
            bst.insert(area.getName(), area);
        }
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Karachi Route Planner");

        BorderPane root = new BorderPane();
        mapView = new MapView(graph);
        root.setCenter(mapView);

        // Right Control Panel inside ScrollPane
        VBox controlPanel = createControlPanel();
        controlPanel.getStyleClass().add("control-panel");
        ScrollPane scrollPane = new ScrollPane(controlPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefWidth(400);

        root.setRight(scrollPane);

        // Interaction: Clicking on map areas fills Start or End text fields
        mapView.setOnAreaClicked(area -> {
            if (startField.getText().trim().isEmpty()) {
                startField.setText(area.getName());
                statusLabel.setText("Selected " + area.getName() + " as Start.");
            } else if (endField.getText().trim().isEmpty()) {
                endField.setText(area.getName());
                statusLabel.setText("Selected " + area.getName() + " as Destination.");
            } else {
                startField.setText(area.getName());
                statusLabel.setText("Updated Start to " + area.getName() + ".");
            }
        });

        // Interaction: Clicking on a road toggles blocked/unblocked
        mapView.setOnRoadClicked(road -> {
            boolean newState = !road.isBlocked();
            graph.blockRoad(road.getFrom().getId(), road.getTo().getId());
            if (!newState) {
                graph.unblockRoad(road.getFrom().getId(), road.getTo().getId());
            }
            statusLabel.setText((newState ? "Blocked" : "Unblocked") + " road: "
                    + road.getFrom().getName() + " <-> " + road.getTo().getName());
            mapView.redraw();

            // Auto re-run route search if fields are populated
            if (!startField.getText().trim().isEmpty() && !endField.getText().trim().isEmpty()) {
                findRoute();
            }
        });

        Scene scene = new Scene(root, 1280, 760);
        var cssUrl = getClass().getResource("/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(680);
        primaryStage.show();

        Platform.runLater(mapView::redraw);
    }

    private VBox createControlPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(14));

        Label headerTitle = new Label("KARACHI ROUTE PLANNER");
        headerTitle.getStyleClass().add("header-title");

        // 1. Start and End Input
        Label startLabel = new Label("Start Area:");
        startLabel.getStyleClass().add("field-label");
        startField = new AutocompleteTextField(trie);
        startField.setPromptText("e.g. Saddar or click map");

        Label endLabel = new Label("Destination Area:");
        endLabel.getStyleClass().add("field-label");
        endField = new AutocompleteTextField(trie);
        endField.setPromptText("e.g. Gulshan-e-Iqbal or click map");

        // 2. Algorithm Selector
        Label algoLabel = new Label("Algorithm:");
        algoLabel.getStyleClass().add("field-label");
        algoSelector = new ComboBox<>();
        algoSelector.getItems().addAll(
                "Dijkstra (Shortest Distance)",
                "BFS (Fewest Stops)",
                "DFS (All Alternative Routes)"
        );
        algoSelector.setValue("Dijkstra (Shortest Distance)");
        algoSelector.setMaxWidth(Double.MAX_VALUE);

        // 3. Action Buttons: Find Route & Compare
        Button findRouteBtn = new Button("Find Route");
        findRouteBtn.getStyleClass().addAll("button", "primary-button");
        findRouteBtn.setMaxWidth(Double.MAX_VALUE);
        findRouteBtn.setOnAction(e -> findRoute());

        Button compareBtn = new Button("Compare Dijkstra vs BFS");
        compareBtn.getStyleClass().addAll("button", "compare-button");
        compareBtn.setMaxWidth(Double.MAX_VALUE);
        compareBtn.setOnAction(e -> compareAlgorithms());

        // Status message label
        statusLabel = new Label("Ready. Select areas and click Find Route.");
        statusLabel.setWrapText(true);
        statusLabel.setStyle("-fx-text-fill: #81c784; -fx-font-size: 11px;");

        // 4. Animation Playback Controls Pane
        TitledPane animationPane = createAnimationControlsPane();

        // 5. Results Section
        TitledPane resultsPane = createResultsPane();

        // 6. Road Closures Section
        TitledPane roadClosurePane = createRoadClosurePane();

        // 7. Search History Section
        TitledPane historyPane = createHistoryPane();

        // 8. Benchmark Button
        Button benchmarkBtn = new Button("Run Performance Benchmark");
        benchmarkBtn.getStyleClass().add("button");
        benchmarkBtn.setMaxWidth(Double.MAX_VALUE);
        benchmarkBtn.setOnAction(e -> showBenchmarkPopup());

        panel.getChildren().addAll(
                headerTitle,
                startLabel, startField,
                endLabel, endField,
                algoLabel, algoSelector,
                findRouteBtn,
                compareBtn,
                statusLabel,
                animationPane,
                resultsPane,
                roadClosurePane,
                historyPane,
                benchmarkBtn
        );

        return panel;
    }

    private TitledPane createAnimationControlsPane() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(8));

        HBox btnBox = new HBox(6);
        btnBox.setAlignment(Pos.CENTER);

        playBtn = new Button("Play");
        playBtn.getStyleClass().add("button");
        playBtn.setPrefWidth(70);
        playBtn.setOnAction(e -> playAnimation());

        pauseBtn = new Button("Pause");
        pauseBtn.getStyleClass().add("button");
        pauseBtn.setPrefWidth(70);
        pauseBtn.setOnAction(e -> pauseAnimation());

        resetBtn = new Button("Reset");
        resetBtn.getStyleClass().add("button");
        resetBtn.setPrefWidth(70);
        resetBtn.setOnAction(e -> resetAnimation());

        btnBox.getChildren().addAll(playBtn, pauseBtn, resetBtn);

        // Speed Slider
        HBox speedBox = new HBox(8);
        speedBox.setAlignment(Pos.CENTER_LEFT);
        Label speedLabel = new Label("Speed:");
        speedLabel.setStyle("-fx-text-fill: #90a4ae; -fx-font-size: 11px;");

        speedSlider = new Slider(30, 400, 150);
        speedSlider.setShowTickMarks(false);
        HBox.setHgrow(speedSlider, Priority.ALWAYS);

        Label speedValLabel = new Label("150 ms");
        speedValLabel.setStyle("-fx-text-fill: #00e5ff; -fx-font-size: 11px;");
        speedSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            speedValLabel.setText(String.format("%d ms", newVal.intValue()));
        });

        speedBox.getChildren().addAll(speedLabel, speedSlider, speedValLabel);

        // Skip Animation Toggle
        skipAnimationCheck = new CheckBox("Skip animation (Instant result)");
        skipAnimationCheck.setStyle("-fx-text-fill: #cfd8dc; -fx-font-size: 11px;");

        box.getChildren().addAll(btnBox, speedBox, skipAnimationCheck);

        TitledPane pane = new TitledPane("Animation & Playback", box);
        pane.setExpanded(true);
        return pane;
    }

    private TitledPane createResultsPane() {
        VBox box = new VBox(6);
        box.setPadding(new Insets(8));

        distanceLabel = new Label("Total Distance: -");
        distanceLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #ffd700; -fx-font-size: 13px;");

        stopsLabel = new Label("Stops: -");
        stopsLabel.setStyle("-fx-text-fill: #e0e6ed;");

        visitedCountLabel = new Label("Explored Areas: -");
        visitedCountLabel.setStyle("-fx-text-fill: #00e5ff;");

        Label pathHeading = new Label("Route Path:");
        pathHeading.setStyle("-fx-text-fill: #90a4ae; -fx-font-weight: bold; -fx-font-size: 11px;");

        routePathArea = new TextArea();
        routePathArea.setEditable(false);
        routePathArea.setWrapText(true);
        routePathArea.setPrefRowCount(3);

        Label dfsRoutesLabel = new Label("Alternative Routes (DFS):");
        dfsRoutesLabel.setStyle("-fx-text-fill: #90a4ae; -fx-font-weight: bold; -fx-font-size: 11px;");

        HBox dfsSortBox = new HBox(8);
        Button sortByDistBtn = new Button("Sort by Distance");
        sortByDistBtn.setStyle("-fx-font-size: 10px;");
        sortByDistBtn.setOnAction(e -> sortDfsRoutes(RouteSorter.SortCriteria.BY_DISTANCE));

        Button sortByStopsBtn = new Button("Sort by Stops");
        sortByStopsBtn.setStyle("-fx-font-size: 10px;");
        sortByStopsBtn.setOnAction(e -> sortDfsRoutes(RouteSorter.SortCriteria.BY_STOPS));

        dfsSortBox.getChildren().addAll(sortByDistBtn, sortByStopsBtn);

        dfsRoutesListView = new ListView<>();
        dfsRoutesListView.setPrefHeight(95);
        dfsRoutesListView.getSelectionModel().selectedIndexProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.intValue() >= 0 && currentDfsRoutes != null && newVal.intValue() < currentDfsRoutes.size()) {
                RouteResult selected = currentDfsRoutes.get(newVal.intValue());
                displayRouteDetails(selected);
                stopAnimation();
                mapView.setRoute(selected);
                mapView.setVisibleRouteEdgesCount(Integer.MAX_VALUE);
            }
        });

        box.getChildren().addAll(
                distanceLabel, stopsLabel, visitedCountLabel,
                pathHeading, routePathArea,
                dfsRoutesLabel, dfsSortBox, dfsRoutesListView
        );

        TitledPane pane = new TitledPane("Search Result", box);
        pane.setExpanded(true);
        return pane;
    }

    private TitledPane createRoadClosurePane() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(8));

        Label info = new Label("Click any road on map to block/unblock, or choose areas:");
        info.setWrapText(true);
        info.setStyle("-fx-text-fill: #90a4ae; -fx-font-size: 11px;");

        ObservableList<String> areaNames = FXCollections.observableArrayList();
        for (Area a : graph.getAllAreas()) {
            areaNames.add(a.getName());
        }

        blockArea1Combo = new ComboBox<>(areaNames);
        blockArea1Combo.setPromptText("Area 1");
        blockArea1Combo.setMaxWidth(Double.MAX_VALUE);

        blockArea2Combo = new ComboBox<>(areaNames);
        blockArea2Combo.setPromptText("Area 2");
        blockArea2Combo.setMaxWidth(Double.MAX_VALUE);

        HBox btnBox = new HBox(8);
        Button blockBtn = new Button("Block Road");
        blockBtn.setStyle("-fx-background-color: #d32f2f; -fx-text-fill: white;");
        blockBtn.setOnAction(e -> toggleRoadBlock(true));

        Button unblockBtn = new Button("Unblock Road");
        unblockBtn.setStyle("-fx-background-color: #388e3c; -fx-text-fill: white;");
        unblockBtn.setOnAction(e -> toggleRoadBlock(false));

        btnBox.getChildren().addAll(blockBtn, unblockBtn);

        box.getChildren().addAll(info, blockArea1Combo, blockArea2Combo, btnBox);

        TitledPane pane = new TitledPane("Road Closures", box);
        pane.setExpanded(false);
        return pane;
    }

    private TitledPane createHistoryPane() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(8));

        historyObservableList = FXCollections.observableArrayList();
        ListView<String> historyListView = new ListView<>(historyObservableList);
        historyListView.setPrefHeight(90);

        Button undoBtn = new Button("Undo Last Search");
        undoBtn.getStyleClass().add("button");
        undoBtn.setOnAction(e -> {
            SearchHistory.SearchRecord undone = searchHistory.undoLastSearch();
            if (undone != null) {
                statusLabel.setText("Undone: " + undone);
                refreshHistoryList();
            } else {
                statusLabel.setText("No search to undo.");
            }
        });

        box.getChildren().addAll(historyListView, undoBtn);

        TitledPane pane = new TitledPane("Recent Searches", box);
        pane.setExpanded(false);
        return pane;
    }

    private void findRoute() {
        stopAnimation();

        String startText = startField.getText().trim();
        String endText = endField.getText().trim();

        if (startText.isEmpty() || endText.isEmpty()) {
            statusLabel.setStyle("-fx-text-fill: #ffb74d; -fx-font-size: 11px;");
            statusLabel.setText("Please enter both Start and Destination areas.");
            return;
        }

        Area startArea = graph.getAreaByName(startText);
        Area endArea = graph.getAreaByName(endText);

        if (startArea == null) {
            statusLabel.setStyle("-fx-text-fill: #ef5350; -fx-font-size: 11px;");
            statusLabel.setText("Area '" + startText + "' not found. Try autocomplete.");
            return;
        }

        if (endArea == null) {
            statusLabel.setStyle("-fx-text-fill: #ef5350; -fx-font-size: 11px;");
            statusLabel.setText("Area '" + endText + "' not found. Try autocomplete.");
            return;
        }

        if (startArea.getId() == endArea.getId()) {
            statusLabel.setStyle("-fx-text-fill: #ffb74d; -fx-font-size: 11px;");
            statusLabel.setText("Start and destination are the exact same area!");
            return;
        }

        String algo = algoSelector.getValue();
        if (algo.startsWith("Dijkstra")) {
            RouteResult result = Dijkstra.findRoute(graph, startArea.getId(), endArea.getId());
            handleSearchResult(result, startArea.getName(), endArea.getName(), "Dijkstra");
        } else if (algo.startsWith("BFS")) {
            RouteResult result = Bfs.findRoute(graph, startArea.getId(), endArea.getId());
            handleSearchResult(result, startArea.getName(), endArea.getName(), "BFS");
        } else {
            // DFS All Routes
            currentDfsRoutes = Dfs.findAllRoutes(graph, startArea.getId(), endArea.getId());
            dfsRoutesListView.getItems().clear();

            if (currentDfsRoutes.isEmpty()) {
                statusLabel.setStyle("-fx-text-fill: #ef5350; -fx-font-size: 11px;");
                statusLabel.setText("No routes found between " + startArea.getName() + " and " + endArea.getName());
                mapView.setRoute(RouteResult.notFound(new MyLinkedList<>()));
                clearResultsDisplay();
                return;
            }

            for (RouteResult r : currentDfsRoutes) {
                dfsRoutesListView.getItems().add(String.format("%.1f km | %d stops | %s", r.getTotalDistance(), r.getStops(), r.formatRoute()));
            }

            RouteResult best = currentDfsRoutes.get(0);
            handleSearchResult(best, startArea.getName(), endArea.getName(), "DFS");
        }
    }

    private void handleSearchResult(RouteResult result, String startName, String endName, String algoName) {
        if (!result.isFound()) {
            statusLabel.setStyle("-fx-text-fill: #ef5350; -fx-font-size: 11px;");
            statusLabel.setText("No route found between " + startName + " and " + endName + " (roads may be blocked).");
            mapView.setRoute(result);
            clearResultsDisplay();
            return;
        }

        displayRouteDetails(result);
        searchHistory.recordSearch(startName, endName, algoName, result.getTotalDistance(), result.formatRoute());
        refreshHistoryList();

        statusLabel.setStyle("-fx-text-fill: #81c784; -fx-font-size: 11px;");
        statusLabel.setText("Route found with " + algoName + "! " + (skipAnimationCheck.isSelected() ? "Instant view." : "Animating exploration..."));

        lastResultForAnimation = result;

        if (skipAnimationCheck.isSelected()) {
            // Instant display
            mapView.setAnimatedVisitedAreas(result.getVisitedOrder());
            mapView.setRoute(result);
            mapView.setVisibleRouteEdgesCount(Integer.MAX_VALUE);
        } else {
            // Start step-by-step animation
            startAnimation(result);
        }
    }

    // --- Animation Logic ---

    private void startAnimation(RouteResult result) {
        stopAnimation();
        lastResultForAnimation = result;
        currentVisitedAnimIndex = 0;
        currentEdgeAnimIndex = 0;
        isAnimatingPathEdges = false;

        mapView.setRoute(result);
        mapView.setAnimatedVisitedAreas(new MyLinkedList<>());
        mapView.setVisibleRouteEdgesCount(0);

        playAnimation();
    }

    private void playAnimation() {
        if (lastResultForAnimation == null || !lastResultForAnimation.isFound()) return;

        if (animationTimeline != null) {
            animationTimeline.stop();
        }

        int delay = (int) speedSlider.getValue();
        animationTimeline = new Timeline(new KeyFrame(Duration.millis(delay), e -> advanceAnimationFrame()));
        animationTimeline.setCycleCount(Timeline.INDEFINITE);
        animationTimeline.play();
    }

    private void pauseAnimation() {
        if (animationTimeline != null) {
            animationTimeline.pause();
        }
    }

    private void resetAnimation() {
        if (lastResultForAnimation != null) {
            startAnimation(lastResultForAnimation);
        }
    }

    private void stopAnimation() {
        if (animationTimeline != null) {
            animationTimeline.stop();
            animationTimeline = null;
        }
    }

    private void advanceAnimationFrame() {
        if (lastResultForAnimation == null) return;

        var visited = lastResultForAnimation.getVisitedOrder();
        var path = lastResultForAnimation.getPath();

        if (!isAnimatingPathEdges) {
            // Step 1: Light up visited nodes one by one
            if (currentVisitedAnimIndex < visited.size()) {
                MyLinkedList<Area> currentVisitedList = new MyLinkedList<>();
                for (int i = 0; i <= currentVisitedAnimIndex; i++) {
                    currentVisitedList.add(visited.get(i));
                }
                mapView.setAnimatedVisitedAreas(currentVisitedList);
                currentVisitedAnimIndex++;
            } else {
                // Done visiting areas, transition to drawing gold path
                isAnimatingPathEdges = true;
                currentEdgeAnimIndex = 0;
            }
        } else {
            // Step 2: Draw gold path edges one by one
            int totalEdges = Math.max(0, path.size() - 1);
            if (currentEdgeAnimIndex <= totalEdges) {
                mapView.setVisibleRouteEdgesCount(currentEdgeAnimIndex);
                currentEdgeAnimIndex++;
            } else {
                // Animation finished completely!
                mapView.setVisibleRouteEdgesCount(Integer.MAX_VALUE);
                stopAnimation();
            }
        }
    }

    // --- Comparison Panel (Dijkstra vs BFS) ---

    private void compareAlgorithms() {
        String startText = startField.getText().trim();
        String endText = endField.getText().trim();

        if (startText.isEmpty() || endText.isEmpty()) {
            statusLabel.setStyle("-fx-text-fill: #ffb74d; -fx-font-size: 11px;");
            statusLabel.setText("Please enter both Start and Destination areas to compare.");
            return;
        }

        Area startArea = graph.getAreaByName(startText);
        Area endArea = graph.getAreaByName(endText);

        if (startArea == null || endArea == null) {
            statusLabel.setStyle("-fx-text-fill: #ef5350; -fx-font-size: 11px;");
            statusLabel.setText("Invalid start or destination area.");
            return;
        }

        RouteResult dijkstraRes = Dijkstra.findRoute(graph, startArea.getId(), endArea.getId());
        RouteResult bfsRes = Bfs.findRoute(graph, startArea.getId(), endArea.getId());

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Comparison: Dijkstra vs BFS");
        alert.setHeaderText("Performance Comparison for Route: " + startArea.getName() + " -> " + endArea.getName());

        VBox contentBox = new VBox(12);
        contentBox.setPadding(new Insets(10));

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.setStyle("-fx-background-color: #1a2230; -fx-padding: 12; -fx-background-radius: 6;");

        Label metricH = new Label("Metric");
        metricH.setStyle("-fx-font-weight: bold; -fx-text-fill: #00e5ff;");
        Label dijH = new Label("Dijkstra (Shortest Distance)");
        dijH.setStyle("-fx-font-weight: bold; -fx-text-fill: #ffd700;");
        Label bfsH = new Label("BFS (Fewest Stops)");
        bfsH.setStyle("-fx-font-weight: bold; -fx-text-fill: #00e676;");

        grid.addRow(0, metricH, dijH, bfsH);

        // Distance row
        Label distMetric = new Label("Total Distance (km):");
        distMetric.setStyle("-fx-text-fill: #cfd8dc;");
        Label dijDist = new Label(String.format("%.1f km", dijkstraRes.getTotalDistance()));
        Label bfsDist = new Label(String.format("%.1f km", bfsRes.getTotalDistance()));
        if (dijkstraRes.getTotalDistance() <= bfsRes.getTotalDistance()) {
            dijDist.setStyle("-fx-text-fill: #00e676; -fx-font-weight: bold;"); // Winner
        } else {
            bfsDist.setStyle("-fx-text-fill: #00e676; -fx-font-weight: bold;");
        }
        grid.addRow(1, distMetric, dijDist, bfsDist);

        // Stops row
        Label stopsMetric = new Label("Number of Stops:");
        stopsMetric.setStyle("-fx-text-fill: #cfd8dc;");
        Label dijStops = new Label(String.valueOf(dijkstraRes.getStops()));
        Label bfsStops = new Label(String.valueOf(bfsRes.getStops()));
        if (bfsRes.getStops() <= dijkstraRes.getStops()) {
            bfsStops.setStyle("-fx-text-fill: #00e676; -fx-font-weight: bold;"); // Winner
        } else {
            dijStops.setStyle("-fx-text-fill: #00e676; -fx-font-weight: bold;");
        }
        grid.addRow(2, stopsMetric, dijStops, bfsStops);

        // Explored Areas row
        Label expMetric = new Label("Areas Explored:");
        expMetric.setStyle("-fx-text-fill: #cfd8dc;");
        Label dijExp = new Label(String.valueOf(dijkstraRes.getVisitedOrder().size()));
        Label bfsExp = new Label(String.valueOf(bfsRes.getVisitedOrder().size()));
        if (dijkstraRes.getVisitedOrder().size() <= bfsRes.getVisitedOrder().size()) {
            dijExp.setStyle("-fx-text-fill: #00e676; -fx-font-weight: bold;");
        } else {
            bfsExp.setStyle("-fx-text-fill: #00e676; -fx-font-weight: bold;");
        }
        grid.addRow(3, expMetric, dijExp, bfsExp);

        Label notes = new Label(
                "Key Algorithm Differences:\n" +
                "• Dijkstra uses a Min-Heap to guarantee the lowest sum of road distances.\n" +
                "• BFS uses a FIFO Queue to guarantee the lowest number of intersection stops.\n" +
                "• Green values indicate the superior/optimal metric for each criterion."
        );
        notes.setWrapText(true);
        notes.setStyle("-fx-text-fill: #90a4ae; -fx-font-size: 11px;");

        contentBox.getChildren().addAll(grid, notes);

        alert.getDialogPane().setContent(contentBox);
        var cssUrl = getClass().getResource("/style.css");
        if (cssUrl != null) {
            alert.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
        }
        alert.showAndWait();
    }

    private void displayRouteDetails(RouteResult result) {
        distanceLabel.setText(String.format("Total Distance: %.1f km", result.getTotalDistance()));
        stopsLabel.setText("Stops: " + result.getStops());
        visitedCountLabel.setText("Explored Areas: " + result.getVisitedOrder().size());
        routePathArea.setText(result.formatRoute());
    }

    private void clearResultsDisplay() {
        distanceLabel.setText("Total Distance: -");
        stopsLabel.setText("Stops: -");
        visitedCountLabel.setText("Explored Areas: 0");
        routePathArea.setText("No route available.");
    }

    private void sortDfsRoutes(RouteSorter.SortCriteria criteria) {
        if (currentDfsRoutes == null || currentDfsRoutes.isEmpty()) return;
        currentDfsRoutes = RouteSorter.sort(currentDfsRoutes, criteria);
        dfsRoutesListView.getItems().clear();
        for (RouteResult r : currentDfsRoutes) {
            dfsRoutesListView.getItems().add(String.format("%.1f km | %d stops | %s", r.getTotalDistance(), r.getStops(), r.formatRoute()));
        }
        if (!currentDfsRoutes.isEmpty()) {
            dfsRoutesListView.getSelectionModel().select(0);
        }
    }

    private void toggleRoadBlock(boolean block) {
        String a1Name = blockArea1Combo.getValue();
        String a2Name = blockArea2Combo.getValue();
        if (a1Name == null || a2Name == null) {
            statusLabel.setText("Select two areas to toggle road closure.");
            return;
        }

        Area a1 = graph.getAreaByName(a1Name);
        Area a2 = graph.getAreaByName(a2Name);
        if (a1 == null || a2 == null) return;

        boolean changed;
        if (block) {
            changed = graph.blockRoad(a1.getId(), a2.getId());
        } else {
            changed = graph.unblockRoad(a1.getId(), a2.getId());
        }

        if (changed) {
            statusLabel.setText((block ? "Blocked" : "Unblocked") + " road between " + a1Name + " and " + a2Name);
            mapView.redraw();
            if (!startField.getText().trim().isEmpty() && !endField.getText().trim().isEmpty()) {
                findRoute();
            }
        } else {
            statusLabel.setText("No direct road connects " + a1Name + " and " + a2Name + ".");
        }
    }

    private void refreshHistoryList() {
        historyObservableList.clear();
        for (SearchHistory.SearchRecord r : searchHistory.getHistory()) {
            historyObservableList.add(r.toString());
        }
    }

    private void showBenchmarkPopup() {
        Benchmark.BenchmarkResult res = Benchmark.runBenchmark(graph, bst, 100_000);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Lookup Benchmark Results");
        alert.setHeaderText("Algorithm & Data Structure Performance (100,000 iterations)");

        TextArea area = new TextArea(res.formatTable());
        area.setEditable(false);
        area.setWrapText(false);
        area.setStyle("-fx-font-family: 'Courier New', monospace; -fx-font-size: 11px;");
        area.setPrefSize(560, 260);

        alert.getDialogPane().setContent(area);
        var cssUrl = getClass().getResource("/style.css");
        if (cssUrl != null) {
            alert.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
        }
        alert.showAndWait();
    }
}
