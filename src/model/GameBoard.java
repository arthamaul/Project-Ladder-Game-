package model;

import java.util.*;

/**
 * Represents the game board using a doubly-linked list.
 * Handles snakes, ladders, and score node placement.
 */
public class GameBoard {
    private static final int BOARD_SIZE = 8;
    private static final int TOTAL_CELLS = BOARD_SIZE * BOARD_SIZE; // 64
    
    private BoardNode head;
    private BoardNode tail;
    private Map<Integer, Integer> snakes;  // head -> tail
    private Map<Integer, Integer> ladders; // bottom -> top
    private Map<Integer, BoardNode> nodeMap; // Quick access by number

    public GameBoard() {
        this.snakes = new HashMap<>();
        this.ladders = new HashMap<>();
        this.nodeMap = new HashMap<>();
        
        createBoard();
        initializeSnakesAndLadders();
        initializeScoreNodes();
    }

    /**
     * Create linked list of board nodes.
     */
    private void createBoard() {
        head = new BoardNode(1);
        nodeMap.put(1, head);
        
        BoardNode current = head;
        for (int i = 2; i <= TOTAL_CELLS; i++) {
            BoardNode newNode = new BoardNode(i);
            current.setNext(newNode);
            newNode.setPrev(current);
            nodeMap.put(i, newNode);
            current = newNode;
        }
        tail = current;
    }

    /**
     * Setup snakes and ladders positions.
     */
    private void initializeSnakesAndLadders() {
        // Snakes (head -> tail, going down)
        snakes.put(62, 18);
        snakes.put(54, 31);
        snakes.put(48, 26);
        snakes.put(36, 6);
        snakes.put(32, 10);
        
        // Ladders (bottom -> top, going up)
        ladders.put(3, 22);
        ladders.put(8, 30);
        ladders.put(20, 41);
        ladders.put(28, 50);
        ladders.put(43, 57);
    }

    /**
     * Randomly assign scores to some nodes.
     */
    private void initializeScoreNodes() {
        Random random = new Random();
        int scoreNodesCount = 8; // Random number of score nodes
        
        Set<Integer> usedPositions = new HashSet<>();
        usedPositions.add(1);  // Don't put score on start
        usedPositions.add(TOTAL_CELLS); // Don't put score on end
        usedPositions.addAll(snakes.keySet());
        usedPositions.addAll(ladders.keySet());
        
        int placed = 0;
        while (placed < scoreNodesCount) {
            int pos = random.nextInt(TOTAL_CELLS - 2) + 2; // 2 to 63
            if (!usedPositions.contains(pos)) {
                BoardNode node = nodeMap.get(pos);
                int score = (random.nextInt(5) + 1) * 10; // 10, 20, 30, 40, or 50
                node.setScoreValue(score);
                usedPositions.add(pos);
                placed++;
            }
        }
    }

    // Getters
    public int getBoardSize() { return BOARD_SIZE; }
    public int getTotalCells() { return TOTAL_CELLS; }
    public BoardNode getHead() { return head; }
    public BoardNode getTail() { return tail; }
    
    public BoardNode getNode(int position) {
        return nodeMap.get(position);
    }
    
    public Map<Integer, Integer> getSnakes() { return snakes; }
    public Map<Integer, Integer> getLadders() { return ladders; }
    
    public boolean hasSnake(int position) {
        return snakes.containsKey(position);
    }
    
    public boolean hasLadder(int position) {
        return ladders.containsKey(position);
    }
    
    public int getSnakeDestination(int position) {
        return snakes.getOrDefault(position, position);
    }
    
    public int getLadderDestination(int position) {
        return ladders.getOrDefault(position, position);
    }

    /**
     * Calculate display position for zig-zag board layout.
     * Row 0 is bottom, numbering goes right then left alternating.
     */
    public int[] getDisplayPosition(int cellNumber) {
        int row = (cellNumber - 1) / BOARD_SIZE;
        int col;
        
        if (row % 2 == 0) {
            // Even rows: left to right
            col = (cellNumber - 1) % BOARD_SIZE;
        } else {
            // Odd rows: right to left
            col = BOARD_SIZE - 1 - ((cellNumber - 1) % BOARD_SIZE);
        }
        
        // Invert row for display (bottom to top)
        int displayRow = BOARD_SIZE - 1 - row;
        
        return new int[]{displayRow, col};
    }
}
