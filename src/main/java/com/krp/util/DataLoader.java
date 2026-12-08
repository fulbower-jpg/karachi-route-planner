package com.krp.util;

import com.krp.model.Area;
import com.krp.model.Graph;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

// Utility class to load area and road network data from text files
public class DataLoader {

    // Resolves file location, checking current directory or parent directory
    public static File resolveFile(String relativePath) {
        File file = new File(relativePath);
        if (file.exists()) {
            return file;
        }
        // Try looking in project directory if running from different working directory
        File parentDirFile = new File("karachi-route-planner", relativePath);
        if (parentDirFile.exists()) {
            return parentDirFile;
        }
        return file; // Will fail gracefully in caller if not found
    }

    // Loads the default Karachi graph from data/areas.txt and data/roads.txt
    public static Graph loadDefaultGraph() throws IOException {
        File areasFile = resolveFile("data/areas.txt");
        File roadsFile = resolveFile("data/roads.txt");
        return loadGraph(areasFile.getAbsolutePath(), roadsFile.getAbsolutePath());
    }

    // Loads graph from custom file paths
    public static Graph loadGraph(String areasFilePath, String roadsFilePath) throws IOException {
        Graph graph = new Graph();

        // 1. Load areas
        File areasFile = new File(areasFilePath);
        if (!areasFile.exists() || !areasFile.isFile()) {
            throw new IOException("Error: Areas file not found at path: " + areasFilePath);
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(areasFile))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length != 4) {
                    throw new IOException("Error in areas file at line " + lineNumber + ": expected 4 parts (id|name|x|y), but got: " + line);
                }
                try {
                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    double x = Double.parseDouble(parts[2].trim());
                    double y = Double.parseDouble(parts[3].trim());
                    graph.addArea(new Area(id, name, x, y));
                } catch (NumberFormatException e) {
                    throw new IOException("Error parsing number in areas file at line " + lineNumber + ": " + line, e);
                }
            }
        }

        // 2. Load roads
        File roadsFile = new File(roadsFilePath);
        if (!roadsFile.exists() || !roadsFile.isFile()) {
            throw new IOException("Error: Roads file not found at path: " + roadsFilePath);
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(roadsFile))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length != 3) {
                    throw new IOException("Error in roads file at line " + lineNumber + ": expected 3 parts (fromId|toId|distance), but got: " + line);
                }
                try {
                    int fromId = Integer.parseInt(parts[0].trim());
                    int toId = Integer.parseInt(parts[1].trim());
                    double distance = Double.parseDouble(parts[2].trim());
                    graph.addRoad(fromId, toId, distance);
                } catch (NumberFormatException e) {
                    throw new IOException("Error parsing number in roads file at line " + lineNumber + ": " + line, e);
                }
            }
        }

        return graph;
    }
}
