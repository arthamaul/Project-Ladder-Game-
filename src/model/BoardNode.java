package model;

/**
 * Represents a node on the game board using a doubly-linked list structure.
 * Each node has a number, optional score, and star status (for bonus turns).
 */
public class BoardNode {
    private int number;
    private BoardNode next;
    private BoardNode prev;
    private boolean hasScore;
    private int scoreValue;
    private boolean isStar;

    public BoardNode(int number) {
        this.number = number;
        this.next = null;
        this.prev = null;
        this.hasScore = false;
        this.scoreValue = 0;
        this.isStar = (number % 5 == 0 && number > 0); // Every 5th node is a star
    }

    // Getters and setters
    public int getNumber() { return number; }
    
    public BoardNode getNext() { return next; }
    public void setNext(BoardNode next) { this.next = next; }
    
    public BoardNode getPrev() { return prev; }
    public void setPrev(BoardNode prev) { this.prev = prev; }
    
    public boolean hasScore() { return hasScore; }
    public void setHasScore(boolean hasScore) { this.hasScore = hasScore; }
    
    public int getScoreValue() { return scoreValue; }
    public void setScoreValue(int scoreValue) { 
        this.scoreValue = scoreValue;
        this.hasScore = (scoreValue > 0);
    }
    
    public boolean isStar() { return isStar; }
}
