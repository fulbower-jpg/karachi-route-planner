package com.krp.ui;

import com.krp.ds.MyLinkedList;
import com.krp.model.Area;
import com.krp.model.Graph;
import com.krp.model.Road;
import com.krp.model.RouteResult;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.Consumer;

// Map canvas rendering Karachi areas, roads, road closures, and route animations
public class MapView extends Pane {

    private final Canvas canvas;
    private Graph graph;
    private RouteResult activeRoute;
    private MyLinkedList<Area> animatedVisitedAreas;
    private int visibleRouteEdgesCount; // Number of path edges drawn during path animation
    private Area hoveredArea = null;

    private Consumer<Road> roadClickListener;
    private Consumer<Area> areaClickListener;

    private static final double BASE_WIDTH = 1000.0;
    private static final double BASE_HEIGHT = 700.0;
    private static final double NODE_RADIUS = 10.0;

    private final Tooltip areaTooltip;

    public MapView(Graph graph) {
        this.graph = graph;
        this.activeRoute = null;
        this.animatedVisitedAreas = new MyLinkedList<>();
        this.visibleRouteEdgesCount = Integer.MAX_VALUE;
        this.canvas = new Canvas(BASE_WIDTH, BASE_HEIGHT);
        this.areaTooltip = new Tooltip();
        Tooltip.install(this, areaTooltip);
        areaTooltip.setAutoHide(true);

        getChildren().add(canvas);

        // Bind canvas dimensions to parent pane size for responsive resizing
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());

        widthProperty().addListener(e -> redraw());
        heightProperty().addListener(e -> redraw());

        // Mouse click handler for areas and roads
        canvas.setOnMouseClicked(event -> {
            double clickX = event.getX();
            double clickY = event.getY();

            // 1. Check if an area was clicked
            Area clickedArea = findAreaAt(clickX, clickY);
            if (clickedArea != null) {
                if (areaClickListener != null) {
                    areaClickListener.accept(clickedArea);
                }
                return;
            }

            // 2. Check if a road was clicked
            Road clickedRoad = findRoadAt(clickX, clickY);
            if (clickedRoad != null && roadClickListener != null) {
                roadClickListener.accept(clickedRoad);
            }
        });

        // Mouse hover handler for tooltips
        canvas.setOnMouseMoved(event -> {
            Area area = findAreaAt(event.getX(), event.getY());
            if (area != null) {
                hoveredArea = area;
                int conn = graph.getNeighbors(area).size();
                areaTooltip.setText(area.getName() + "\nConnected roads: " + conn);
                if (!areaTooltip.isShowing()) {
                    areaTooltip.show(this, event.getScreenX() + 15, event.getScreenY() + 15);
                }
            } else {
                hoveredArea = null;
                areaTooltip.hide();
            }
            redraw();
        });

        canvas.setOnMouseExited(e -> {
            hoveredArea = null;
            areaTooltip.hide();
            redraw();
        });
    }

    public void setGraph(Graph graph) {
        this.graph = graph;
        redraw();
    }

    public void setRoute(RouteResult route) {
        this.activeRoute = route;
        this.visibleRouteEdgesCount = (route != null && route.isFound()) ? Integer.MAX_VALUE : 0;
        redraw();
    }

    public void setAnimatedVisitedAreas(MyLinkedList<Area> visited) {
        this.animatedVisitedAreas = visited != null ? visited : new MyLinkedList<>();
        redraw();
    }

    public void setVisibleRouteEdgesCount(int count) {
        this.visibleRouteEdgesCount = count;
        redraw();
    }

    public void setOnRoadClicked(Consumer<Road> listener) {
        this.roadClickListener = listener;
    }

    public void setOnAreaClicked(Consumer<Area> listener) {
        this.areaClickListener = listener;
    }

    public void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        if (w <= 0 || h <= 0 || graph == null) {
            return;
        }

        double scaleX = w / BASE_WIDTH;
        double scaleY = h / BASE_HEIGHT;

        // Clear canvas with dark slate background
        gc.setFill(Color.web("#0e131d"));
        gc.fillRect(0, 0, w, h);

        // Subtle map grid background
        gc.setStroke(Color.web("#172030"));
        gc.setLineWidth(0.5);
        for (double gx = 0; gx < w; gx += 50 * scaleX) {
            gc.strokeLine(gx, 0, gx, h);
        }
        for (double gy = 0; gy < h; gy += 50 * scaleY) {
            gc.strokeLine(0, gy, w, gy);
        }

        // 1. Draw all roads
        for (Road road : graph.getAllRoads()) {
            double x1 = road.getFrom().getX() * scaleX;
            double y1 = road.getFrom().getY() * scaleY;
            double x2 = road.getTo().getX() * scaleX;
            double y2 = road.getTo().getY() * scaleY;

            boolean isPartOfRoute = isRoadInActiveRoute(road);

            if (road.isBlocked()) {
                // Soft glow for blocked road
                gc.setStroke(Color.web("#ff3b30", 0.3));
                gc.setLineWidth(6.0);
                gc.strokeLine(x1, y1, x2, y2);

                // Blocked road: red dashed line
                gc.setStroke(Color.web("#ff3b30"));
                gc.setLineWidth(2.5);
                gc.setLineDashes(8, 6);
                gc.strokeLine(x1, y1, x2, y2);
                gc.setLineDashes(null); // Reset dashes
            } else if (isPartOfRoute) {
                // Gold glowing under-stroke for route
                gc.setStroke(Color.web("#ffd700", 0.35));
                gc.setLineWidth(8.0);
                gc.strokeLine(x1, y1, x2, y2);

                // Active route road: gold line
                gc.setStroke(Color.web("#ffd700"));
                gc.setLineWidth(4.0);
                gc.strokeLine(x1, y1, x2, y2);
            } else {
                // Normal road: thin muted blue-slate
                gc.setStroke(Color.web("#223246"));
                gc.setLineWidth(1.8);
                gc.strokeLine(x1, y1, x2, y2);
            }

            // Draw distance label in middle of road
            double midX = (x1 + x2) / 2.0;
            double midY = (y1 + y2) / 2.0;
            gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 10));

            // Small badge background for distance
            gc.setFill(Color.web("#0e131d", 0.8));
            gc.fillRoundRect(midX - 12, midY - 8, 24, 13, 4, 4);

            gc.setFill(road.isBlocked() ? Color.web("#ff8080") : (isPartOfRoute ? Color.web("#ffe082") : Color.web("#78909c")));
            gc.fillText(String.format("%.0f", road.getDistance()), midX - 6, midY + 2);
        }

        // 2. Draw all areas
        for (Area area : graph.getAllAreas()) {
            double cx = area.getX() * scaleX;
            double cy = area.getY() * scaleY;

            boolean isHovered = (hoveredArea != null && hoveredArea.getId() == area.getId());
            double radius = isHovered ? (NODE_RADIUS + 4.0) : NODE_RADIUS;

            boolean isRouteNode = isAreaInActiveRoute(area);
            boolean isStart = isStartArea(area);
            boolean isEnd = isEndArea(area);
            boolean isVisited = isAreaInVisitedAnimation(area);

            // Glowing halo for special nodes
            if (isStart) {
                gc.setFill(Color.web("#00e676", 0.35));
                gc.fillOval(cx - radius - 5, cy - radius - 5, (radius + 5) * 2, (radius + 5) * 2);
                gc.setFill(Color.web("#00e676")); // Bright Green for Start
            } else if (isEnd) {
                gc.setFill(Color.web("#ff9100", 0.35));
                gc.fillOval(cx - radius - 5, cy - radius - 5, (radius + 5) * 2, (radius + 5) * 2);
                gc.setFill(Color.web("#ff9100")); // Orange for End
            } else if (isRouteNode) {
                gc.setFill(Color.web("#ffd700", 0.35));
                gc.fillOval(cx - radius - 4, cy - radius - 4, (radius + 4) * 2, (radius + 4) * 2);
                gc.setFill(Color.web("#ffd700")); // Gold for Route
            } else if (isVisited) {
                gc.setFill(Color.web("#00e5ff", 0.35));
                gc.fillOval(cx - radius - 3, cy - radius - 3, (radius + 3) * 2, (radius + 3) * 2);
                gc.setFill(Color.web("#00b0ff")); // Electric Cyan for Visited exploration
            } else {
                gc.setFill(Color.web("#263238")); // Dark blue-grey normal node
            }

            gc.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

            // Node border stroke
            gc.setStroke(isHovered ? Color.WHITE : (isRouteNode ? Color.web("#fff9c4") : Color.web("#546e7a")));
            gc.setLineWidth(isHovered ? 2.5 : 1.5);
            gc.strokeOval(cx - radius, cy - radius, radius * 2, radius * 2);

            // Area name label with dark backing for high readability
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, isHovered ? 12 : 11));
            String name = area.getName();
            double textX = cx + radius + 4;
            double textY = cy + 4;

            gc.setFill(isHovered ? Color.WHITE : (isRouteNode ? Color.web("#ffd700") : (isVisited ? Color.web("#80d8ff") : Color.web("#cfd8dc"))));
            gc.fillText(name, textX, textY);
        }

        // 3. Draw Map Legend in bottom-left corner
        drawLegend(gc, 20, h - 130);
    }

    private void drawLegend(GraphicsContext gc, double x, double y) {
        gc.setFill(Color.web("#141923", 0.90));
        gc.fillRoundRect(x, y, 160, 115, 8, 8);
        gc.setStroke(Color.web("#2c3e50"));
        gc.strokeRoundRect(x, y, 160, 115, 8, 8);

        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        gc.setFill(Color.web("#00e5ff"));
        gc.fillText("MAP LEGEND", x + 10, y + 16);

        // Green: Start
        gc.setFill(Color.web("#00e676"));
        gc.fillOval(x + 10, y + 25, 8, 8);
        gc.setFill(Color.web("#cfd8dc"));
        gc.fillText("Start Area", x + 25, y + 33);

        // Orange: End
        gc.setFill(Color.web("#ff9100"));
        gc.fillOval(x + 10, y + 43, 8, 8);
        gc.setFill(Color.web("#cfd8dc"));
        gc.fillText("Destination", x + 25, y + 51);

        // Cyan: Visited
        gc.setFill(Color.web("#00b0ff"));
        gc.fillOval(x + 10, y + 61, 8, 8);
        gc.setFill(Color.web("#cfd8dc"));
        gc.fillText("Explored (Visited)", x + 25, y + 69);

        // Gold: Route
        gc.setFill(Color.web("#ffd700"));
        gc.fillRect(x + 10, y + 79, 10, 4);
        gc.setFill(Color.web("#cfd8dc"));
        gc.fillText("Final Route", x + 25, y + 85);

        // Red: Blocked
        gc.setStroke(Color.web("#ff3b30"));
        gc.setLineWidth(2.0);
        gc.setLineDashes(4, 3);
        gc.strokeLine(x + 10, y + 98, x + 20, y + 98);
        gc.setLineDashes(null);
        gc.fillText("Blocked Road", x + 25, y + 102);
    }

    private boolean isAreaInActiveRoute(Area area) {
        if (activeRoute == null || !activeRoute.isFound() || visibleRouteEdgesCount < 0) return false;
        int maxNodeIndex = Math.min(activeRoute.getPath().size(), visibleRouteEdgesCount + 1);
        for (int i = 0; i < maxNodeIndex; i++) {
            if (activeRoute.getPath().get(i).getId() == area.getId()) return true;
        }
        return false;
    }

    private boolean isStartArea(Area area) {
        if (activeRoute == null || !activeRoute.isFound() || activeRoute.getPath().isEmpty()) return false;
        return activeRoute.getPath().get(0).getId() == area.getId();
    }

    private boolean isEndArea(Area area) {
        if (activeRoute == null || !activeRoute.isFound() || activeRoute.getPath().isEmpty()) return false;
        int lastIdx = activeRoute.getPath().size() - 1;
        return activeRoute.getPath().get(lastIdx).getId() == area.getId();
    }

    private boolean isAreaInVisitedAnimation(Area area) {
        for (Area a : animatedVisitedAreas) {
            if (a.getId() == area.getId()) return true;
        }
        return false;
    }

    private boolean isRoadInActiveRoute(Road road) {
        if (activeRoute == null || !activeRoute.isFound() || activeRoute.getPath().size() < 2) return false;
        int fromId = road.getFrom().getId();
        int toId = road.getTo().getId();

        int maxEdges = Math.min(activeRoute.getPath().size() - 1, visibleRouteEdgesCount);
        for (int i = 0; i < maxEdges; i++) {
            int p1 = activeRoute.getPath().get(i).getId();
            int p2 = activeRoute.getPath().get(i + 1).getId();
            if ((p1 == fromId && p2 == toId) || (p1 == toId && p2 == fromId)) {
                return true;
            }
        }
        return false;
    }

    private Area findAreaAt(double screenX, double screenY) {
        double scaleX = getWidth() / BASE_WIDTH;
        double scaleY = getHeight() / BASE_HEIGHT;
        double hitRadiusSq = (NODE_RADIUS + 6.0) * (NODE_RADIUS + 6.0);

        for (Area area : graph.getAllAreas()) {
            double cx = area.getX() * scaleX;
            double cy = area.getY() * scaleY;
            double distSq = (screenX - cx) * (screenX - cx) + (screenY - cy) * (screenY - cy);
            if (distSq <= hitRadiusSq) {
                return area;
            }
        }
        return null;
    }

    private Road findRoadAt(double screenX, double screenY) {
        double scaleX = getWidth() / BASE_WIDTH;
        double scaleY = getHeight() / BASE_HEIGHT;
        double threshold = 8.0; // Distance tolerance in pixels

        for (Road road : graph.getAllRoads()) {
            double x1 = road.getFrom().getX() * scaleX;
            double y1 = road.getFrom().getY() * scaleY;
            double x2 = road.getTo().getX() * scaleX;
            double y2 = road.getTo().getY() * scaleY;

            double dist = pointToSegmentDistance(screenX, screenY, x1, y1, x2, y2);
            if (dist <= threshold) {
                return road;
            }
        }
        return null;
    }

    private double pointToSegmentDistance(double px, double py, double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        if (dx == 0 && dy == 0) {
            return Math.hypot(px - x1, py - y1);
        }
        double t = ((px - x1) * dx + (py - y1) * dy) / (dx * dx + dy * dy);
        t = Math.max(0, Math.min(1, t));
        double projX = x1 + t * dx;
        double projY = y1 + t * dy;
        return Math.hypot(px - projX, py - projY);
    }
}
