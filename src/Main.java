import ui.GameFrame;
import javax.swing.SwingUtilities;

/**
 * Snake and Ladder Game - Entry Point
 * 
 * Features:
 * - 8x8 board with linked list data structure
 * - Multi-player support (2-6 players)
 * - Probability dice (80% forward / 20% backward)
 * - Star bonus (every 5th node) for extra turn
 * - Random score nodes
 * - Statistics with PriorityQueue (top 3 scores, top 3 wins)
 * - JSON persistence for win history
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new GameFrame();
        });
    }
}
