package model;

import java.util.*;

/**
 * Tracks game statistics using PriorityQueue.
 * Maintains top 3 scores and top 3 wins.
 */
public class ScoreBoard {
    
    /**
     * Entry for score/win tracking.
     */
    public static class ScoreEntry implements Comparable<ScoreEntry> {
        public String playerName;
        public int value;
        public long timestamp;

        public ScoreEntry(String playerName, int value) {
            this.playerName = playerName;
            this.value = value;
            this.timestamp = System.currentTimeMillis();
        }

        @Override
        public int compareTo(ScoreEntry other) {
            // Higher value = higher priority
            return Integer.compare(other.value, this.value);
        }
    }

    private PriorityQueue<ScoreEntry> topScores;
    private PriorityQueue<ScoreEntry> topWins;
    private static final int MAX_ENTRIES = 3;

    public ScoreBoard() {
        this.topScores = new PriorityQueue<>();
        this.topWins = new PriorityQueue<>();
    }

    /**
     * Record a player's score.
     */
    public void recordScore(String playerName, int score) {
        topScores.offer(new ScoreEntry(playerName, score));
    }

    /**
     * Record a player's win count.
     */
    public void recordWin(String playerName, int totalWins) {
        // Remove existing entry for this player
        topWins.removeIf(e -> e.playerName.equals(playerName));
        topWins.offer(new ScoreEntry(playerName, totalWins));
    }

    /**
     * Get top 3 scores.
     */
    public List<ScoreEntry> getTopScores() {
        return getTopN(topScores, MAX_ENTRIES);
    }

    /**
     * Get top 3 wins.
     */
    public List<ScoreEntry> getTopWins() {
        return getTopN(topWins, MAX_ENTRIES);
    }

    private List<ScoreEntry> getTopN(PriorityQueue<ScoreEntry> pq, int n) {
        List<ScoreEntry> result = new ArrayList<>();
        PriorityQueue<ScoreEntry> copy = new PriorityQueue<>(pq);
        
        for (int i = 0; i < n && !copy.isEmpty(); i++) {
            result.add(copy.poll());
        }
        
        return result;
    }

    /**
     * Clear all records.
     */
    public void clear() {
        topScores.clear();
        topWins.clear();
    }

    /**
     * Load entries (for persistence).
     */
    public void loadScores(List<ScoreEntry> scores) {
        topScores.clear();
        topScores.addAll(scores);
    }

    public void loadWins(List<ScoreEntry> wins) {
        topWins.clear();
        topWins.addAll(wins);
    }

    /**
     * Get all scores (for persistence).
     */
    public List<ScoreEntry> getAllScores() {
        return new ArrayList<>(topScores);
    }

    public List<ScoreEntry> getAllWins() {
        return new ArrayList<>(topWins);
    }
}
