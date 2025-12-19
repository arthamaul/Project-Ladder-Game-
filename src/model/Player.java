package model;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a player in the game.
 */
public class Player {
    private String name;
    private int position;
    private Color color;
    private int totalScore;
    private int wins;
    private List<Integer> steps; // History of all positions

    public Player(String name, Color color) {
        this.name = name;
        this.color = color;
        this.position = 1;
        this.totalScore = 0;
        this.wins = 0;
        this.steps = new ArrayList<>();
        this.steps.add(1); // Starting position
    }

    public void moveTo(int newPosition) {
        this.position = newPosition;
        this.steps.add(newPosition);
    }

    public void addScore(int points) {
        this.totalScore += points;
    }

    public void incrementWins() {
        this.wins++;
    }

    public void reset() {
        this.position = 1;
        this.totalScore = 0;
        this.steps.clear();
        this.steps.add(1);
    }

    // Getters
    public String getName() { return name; }
    public int getPosition() { return position; }
    public Color getColor() { return color; }
    public int getTotalScore() { return totalScore; }
    public int getWins() { return wins; }
    public List<Integer> getSteps() { return new ArrayList<>(steps); }
    
    // For persistence
    public void setWins(int wins) { this.wins = wins; }
    public void setTotalScore(int score) { this.totalScore = score; }

    @Override
    public String toString() {
        return name + " (Pos: " + position + ", Score: " + totalScore + ")";
    }
}
