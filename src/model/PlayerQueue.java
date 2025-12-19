package model;

import java.util.LinkedList;

/**
 * Manages player turns using a LinkedList as a queue.
 * Supports addFirst for star bonus (extra turn) and normal rotation.
 */
public class PlayerQueue {
    private LinkedList<Player> queue;

    public PlayerQueue() {
        this.queue = new LinkedList<>();
    }

    /**
     * Add player to end of queue (normal turn end).
     */
    public void addLast(Player player) {
        queue.addLast(player);
    }

    /**
     * Add player to front of queue (star bonus - extra turn).
     */
    public void addFirst(Player player) {
        queue.addFirst(player);
    }

    /**
     * Get and remove the current player from front.
     */
    public Player poll() {
        return queue.poll();
    }

    /**
     * Peek at current player without removing.
     */
    public Player peek() {
        return queue.peek();
    }

    /**
     * Check if queue is empty.
     */
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    /**
     * Get number of players in queue.
     */
    public int size() {
        return queue.size();
    }

    /**
     * Get all players (for display purposes).
     */
    public java.util.List<Player> getAllPlayers() {
        return new java.util.ArrayList<>(queue);
    }

    /**
     * Clear and reinitialize with players.
     */
    public void reset(java.util.List<Player> players) {
        queue.clear();
        for (Player p : players) {
            queue.addLast(p);
        }
    }
}
