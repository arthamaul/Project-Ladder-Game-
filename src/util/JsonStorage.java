package util;

import model.ScoreBoard;
import model.ScoreBoard.ScoreEntry;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Handles JSON persistence for game statistics.
 * Simple manual JSON parsing (no external libraries).
 */
public class JsonStorage {
    private static final String DATA_DIR = "data";
    private static final String STATS_FILE = "stats.json";

    /**
     * Save scoreboard to JSON file.
     */
    public static void saveStats(ScoreBoard scoreboard) {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            
            // Scores
            json.append("  \"topScores\": [\n");
            List<ScoreEntry> scores = scoreboard.getAllScores();
            for (int i = 0; i < scores.size(); i++) {
                ScoreEntry e = scores.get(i);
                json.append("    {\"name\": \"").append(escapeJson(e.playerName))
                    .append("\", \"value\": ").append(e.value).append("}");
                if (i < scores.size() - 1) json.append(",");
                json.append("\n");
            }
            json.append("  ],\n");
            
            // Wins
            json.append("  \"topWins\": [\n");
            List<ScoreEntry> wins = scoreboard.getAllWins();
            for (int i = 0; i < wins.size(); i++) {
                ScoreEntry e = wins.get(i);
                json.append("    {\"name\": \"").append(escapeJson(e.playerName))
                    .append("\", \"value\": ").append(e.value).append("}");
                if (i < wins.size() - 1) json.append(",");
                json.append("\n");
            }
            json.append("  ]\n");
            
            json.append("}\n");
            
            Files.writeString(Paths.get(DATA_DIR, STATS_FILE), json.toString());
        } catch (IOException e) {
            System.err.println("Failed to save stats: " + e.getMessage());
        }
    }

    /**
     * Load scoreboard from JSON file.
     */
    public static void loadStats(ScoreBoard scoreboard) {
        Path path = Paths.get(DATA_DIR, STATS_FILE);
        if (!Files.exists(path)) {
            return;
        }

        try {
            String content = Files.readString(path);
            
            List<ScoreEntry> scores = parseEntries(content, "topScores");
            List<ScoreEntry> wins = parseEntries(content, "topWins");
            
            scoreboard.loadScores(scores);
            scoreboard.loadWins(wins);
        } catch (IOException e) {
            System.err.println("Failed to load stats: " + e.getMessage());
        }
    }

    /**
     * Parse entries from JSON array.
     */
    private static List<ScoreEntry> parseEntries(String json, String key) {
        List<ScoreEntry> entries = new ArrayList<>();
        
        int keyIndex = json.indexOf("\"" + key + "\"");
        if (keyIndex == -1) return entries;
        
        int arrayStart = json.indexOf("[", keyIndex);
        int arrayEnd = json.indexOf("]", arrayStart);
        if (arrayStart == -1 || arrayEnd == -1) return entries;
        
        String arrayContent = json.substring(arrayStart + 1, arrayEnd);
        
        // Parse each object
        int pos = 0;
        while (pos < arrayContent.length()) {
            int objStart = arrayContent.indexOf("{", pos);
            int objEnd = arrayContent.indexOf("}", objStart);
            if (objStart == -1 || objEnd == -1) break;
            
            String obj = arrayContent.substring(objStart, objEnd + 1);
            
            String name = extractString(obj, "name");
            int value = extractInt(obj, "value");
            
            if (name != null) {
                entries.add(new ScoreEntry(name, value));
            }
            
            pos = objEnd + 1;
        }
        
        return entries;
    }

    private static String extractString(String json, String key) {
        int keyIndex = json.indexOf("\"" + key + "\"");
        if (keyIndex == -1) return null;
        
        int colonIndex = json.indexOf(":", keyIndex);
        int valueStart = json.indexOf("\"", colonIndex) + 1;
        int valueEnd = json.indexOf("\"", valueStart);
        
        if (valueStart > 0 && valueEnd > valueStart) {
            return json.substring(valueStart, valueEnd);
        }
        return null;
    }

    private static int extractInt(String json, String key) {
        int keyIndex = json.indexOf("\"" + key + "\"");
        if (keyIndex == -1) return 0;
        
        int colonIndex = json.indexOf(":", keyIndex);
        int valueStart = colonIndex + 1;
        
        StringBuilder num = new StringBuilder();
        for (int i = valueStart; i < json.length(); i++) {
            char c = json.charAt(i);
            if (Character.isDigit(c) || c == '-') {
                num.append(c);
            } else if (num.length() > 0) {
                break;
            }
        }
        
        try {
            return Integer.parseInt(num.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
