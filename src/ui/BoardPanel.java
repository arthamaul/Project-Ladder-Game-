package ui;

import model.*;
import audio.SoundManager;
import audio.SoundManager.SoundType;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Visual representation of the 8x8 game board.
 */
public class BoardPanel extends JPanel {
    private static final int CELL_SIZE = 70;
    
    private GameBoard board;
    private List<Player> players;
    private int highlightedCell = -1;
    
    // Temporary arrow for snake/ladder animation
    private int arrowFrom = -1;
    private int arrowTo = -1;
    private boolean isSnakeArrow = false; // true = red (snake), false = green (ladder)
    private Timer arrowTimer;

    public BoardPanel(GameBoard board, List<Player> players) {
        this.board = board;
        this.players = players;
        
        int size = board.getBoardSize() * CELL_SIZE;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
        setBackground(Color.BLACK);
        setBorder(BorderFactory.createLineBorder(new Color(101, 67, 33), 5));
        setOpaque(true);
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
        repaint();
    }

    public void highlightCell(int cellNumber) {
        this.highlightedCell = cellNumber;
        repaint();
    }

    public void clearHighlight() {
        this.highlightedCell = -1;
        repaint();
    }

    /**
     * Show a temporary arrow from one cell to another.
     * Arrow disappears after 1 second.
     */
    public void showArrow(int from, int to, boolean isSnake) {
        this.arrowFrom = from;
        this.arrowTo = to;
        this.isSnakeArrow = isSnake;
        repaint();
        
        // Auto-hide after 1 second
        if (arrowTimer != null) {
            arrowTimer.stop();
        }
        arrowTimer = new Timer(1000, e -> {
            hideArrow();
        });
        arrowTimer.setRepeats(false);
        arrowTimer.start();
    }

    public void hideArrow() {
        this.arrowFrom = -1;
        this.arrowTo = -1;
        if (arrowTimer != null) {
            arrowTimer.stop();
        }
        repaint();
    }

    // Floating score popup
    private String floatingText = null;
    private int floatingX = 0, floatingY = 0;
    private float floatingAlpha = 0f;
    private Timer floatingTimer;

    /**
     * Show floating score popup that fades upward.
     */
    public void showFloatingScore(int cellNum, int score) {
        int[] pos = board.getDisplayPosition(cellNum);
        floatingX = pos[1] * CELL_SIZE + CELL_SIZE / 2;
        floatingY = pos[0] * CELL_SIZE + CELL_SIZE / 2;
        floatingText = "+" + score;
        floatingAlpha = 1.0f;
        
        if (floatingTimer != null) floatingTimer.stop();
        floatingTimer = new Timer(50, e -> {
            floatingY -= 3;
            floatingAlpha -= 0.05f;
            if (floatingAlpha <= 0) {
                floatingText = null;
                floatingTimer.stop();
            }
            repaint();
        });
        floatingTimer.start();
    }

    // Confetti for win celebration
    private boolean showConfetti = false;
    private java.util.List<int[]> confettiParticles = new java.util.ArrayList<>();
    private Timer confettiTimer;

    /**
     * Show confetti celebration animation.
     */
    public void showWinConfetti() {
        confettiParticles.clear();
        java.util.Random rand = new java.util.Random();
        for (int i = 0; i < 100; i++) {
            confettiParticles.add(new int[]{
                rand.nextInt(getWidth()),  // x
                -rand.nextInt(100),         // y (start above)
                rand.nextInt(10) - 5,       // dx
                rand.nextInt(5) + 3,        // dy
                rand.nextInt(0xFFFFFF)      // color
            });
        }
        showConfetti = true;
        
        if (confettiTimer != null) confettiTimer.stop();
        confettiTimer = new Timer(30, e -> {
            for (int[] p : confettiParticles) {
                p[0] += p[2]; // x += dx
                p[1] += p[3]; // y += dy
            }
            confettiParticles.removeIf(p -> p[1] > getHeight());
            if (confettiParticles.isEmpty()) {
                showConfetti = false;
                confettiTimer.stop();
            }
            repaint();
        });
        confettiTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int boardSize = board.getBoardSize();
        Map<Integer, Integer> snakes = board.getSnakes();
        Map<Integer, Integer> ladders = board.getLadders();

        // Draw cells
        for (int cellNum = 1; cellNum <= board.getTotalCells(); cellNum++) {
            int[] pos = board.getDisplayPosition(cellNum);
            int row = pos[0];
            int col = pos[1];
            
            int x = col * CELL_SIZE;
            int y = row * CELL_SIZE;

            // Cell background color
            Color cellColor;
            if (cellNum == 1) {
                cellColor = new Color(255, 215, 0); // Start - Gold
            } else if (cellNum == board.getTotalCells()) {
                cellColor = new Color(255, 69, 0); // End - Orange Red
            } else if (cellNum == highlightedCell) {
                cellColor = new Color(255, 255, 150); // Highlight
            } else if (cellNum % 2 == 0) {
                cellColor = new Color(144, 238, 144); // Light green
            } else {
                cellColor = new Color(60, 179, 113); // Medium sea green
            }

            g2d.setColor(cellColor);
            g2d.fillRect(x + 1, y + 1, CELL_SIZE - 2, CELL_SIZE - 2);

            // Cell border
            g2d.setColor(new Color(34, 139, 34));
            g2d.drawRect(x, y, CELL_SIZE, CELL_SIZE);

            // Cell number
            g2d.setColor(new Color(0, 0, 139));
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            g2d.drawString(String.valueOf(cellNum), x + 4, y + 14);

            // Icons for snakes, ladders, stars, scores
            BoardNode node = board.getNode(cellNum);
            String icon = "";
            
            if (snakes.containsKey(cellNum)) {
                icon = "🐍";
            } else if (ladders.containsKey(cellNum)) {
                icon = "🪜";
            } else if (node.isStar()) {
                icon = "⭐";
            } else if (node.hasScore()) {
                icon = "💎";
            }

            if (!icon.isEmpty()) {
                g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
                g2d.drawString(icon, x + CELL_SIZE/2 - 12, y + CELL_SIZE/2 + 8);
            }

            // Score value display
            if (node.hasScore()) {
                g2d.setColor(new Color(139, 0, 139));
                g2d.setFont(new Font("Arial", Font.BOLD, 10));
                g2d.drawString("+" + node.getScoreValue(), x + CELL_SIZE - 25, y + CELL_SIZE - 5);
            }
        }

        // Draw snake and ladder lines
        drawSnakesAndLadders(g2d);

        // Draw temporary arrow (for snake/ladder transition)
        drawTemporaryArrow(g2d);

        // Draw players
        drawPlayers(g2d);

        // Draw floating score popup
        if (floatingText != null && floatingAlpha > 0) {
            g2d.setFont(new Font("Arial", Font.BOLD, 24));
            g2d.setColor(new Color(255, 215, 0, (int)(floatingAlpha * 255)));
            g2d.drawString(floatingText, floatingX - 20, floatingY);
        }

        // Draw confetti
        if (showConfetti) {
            for (int[] p : confettiParticles) {
                g2d.setColor(new Color(p[4]));
                g2d.fillRect(p[0], p[1], 8, 8);
            }
        }
    }

    private void drawTemporaryArrow(Graphics2D g2d) {
        if (arrowFrom < 0 || arrowTo < 0) return;
        
        int[] fromPos = board.getDisplayPosition(arrowFrom);
        int[] toPos = board.getDisplayPosition(arrowTo);
        
        int x1 = fromPos[1] * CELL_SIZE + CELL_SIZE / 2;
        int y1 = fromPos[0] * CELL_SIZE + CELL_SIZE / 2;
        int x2 = toPos[1] * CELL_SIZE + CELL_SIZE / 2;
        int y2 = toPos[0] * CELL_SIZE + CELL_SIZE / 2;
        
        // Simple flat color: red for snake, green for ladder
        Color arrowColor = isSnakeArrow ? new Color(220, 50, 50) : new Color(50, 180, 50);
        g2d.setColor(arrowColor);
        
        // Plain thick line
        g2d.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.drawLine(x1, y1, x2, y2);
        
        // Simple arrowhead triangle
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int size = 18;
        int ax1 = (int) (x2 - size * Math.cos(angle - Math.PI / 5));
        int ay1 = (int) (y2 - size * Math.sin(angle - Math.PI / 5));
        int ax2 = (int) (x2 - size * Math.cos(angle + Math.PI / 5));
        int ay2 = (int) (y2 - size * Math.sin(angle + Math.PI / 5));
        
        g2d.fillPolygon(new int[]{x2, ax1, ax2}, new int[]{y2, ay1, ay2}, 3);
    }

    private void drawSnakesAndLadders(Graphics2D g2d) {
        Map<Integer, Integer> snakes = board.getSnakes();
        Map<Integer, Integer> ladders = board.getLadders();

        // Instead of spanning lines, just show destination on each cell
        // This is cleaner and less cluttered
        
        g2d.setFont(new Font("Arial", Font.BOLD, 9));
        
        // Draw ladder destinations (green text showing where you go UP to)
        for (Map.Entry<Integer, Integer> entry : ladders.entrySet()) {
            int from = entry.getKey();
            int to = entry.getValue();
            
            int[] pos = board.getDisplayPosition(from);
            int x = pos[1] * CELL_SIZE;
            int y = pos[0] * CELL_SIZE;
            
            // Draw destination indicator
            g2d.setColor(new Color(0, 100, 0)); // Dark green
            g2d.drawString("↑" + to, x + 3, y + CELL_SIZE - 3);
        }

        // Draw snake destinations (red text showing where you go DOWN to)
        for (Map.Entry<Integer, Integer> entry : snakes.entrySet()) {
            int from = entry.getKey();
            int to = entry.getValue();
            
            int[] pos = board.getDisplayPosition(from);
            int x = pos[1] * CELL_SIZE;
            int y = pos[0] * CELL_SIZE;
            
            // Draw destination indicator
            g2d.setColor(new Color(180, 0, 0)); // Dark red
            g2d.drawString("↓" + to, x + 3, y + CELL_SIZE - 3);
        }
    }

    private void drawPlayers(Graphics2D g2d) {
        if (players == null) return;

        // Group players by position
        java.util.Map<Integer, java.util.List<Player>> positionMap = new java.util.HashMap<>();
        for (Player p : players) {
            positionMap.computeIfAbsent(p.getPosition(), k -> new java.util.ArrayList<>()).add(p);
        }

        for (Map.Entry<Integer, java.util.List<Player>> entry : positionMap.entrySet()) {
            int cellNum = entry.getKey();
            List<Player> playersAtCell = entry.getValue();
            
            int[] pos = board.getDisplayPosition(cellNum);
            int baseX = pos[1] * CELL_SIZE + CELL_SIZE/2;
            int baseY = pos[0] * CELL_SIZE + CELL_SIZE - 15;

            int offsetX = -(playersAtCell.size() - 1) * 10;
            
            for (Player p : playersAtCell) {
                int cx = baseX + offsetX;
                int cy = baseY;
                int size = 20;
                
                // Drop shadow
                g2d.setColor(new Color(0, 0, 0, 80));
                g2d.fillOval(cx - size/2 + 2, cy - size/2 + 2, size, size);
                
                // Main token with gradient-like effect
                g2d.setColor(p.getColor().darker());
                g2d.fillOval(cx - size/2, cy - size/2, size, size);
                g2d.setColor(p.getColor());
                g2d.fillOval(cx - size/2 + 2, cy - size/2 + 1, size - 4, size - 4);
                
                // Highlight (shine effect)
                g2d.setColor(new Color(255, 255, 255, 120));
                g2d.fillOval(cx - size/2 + 4, cy - size/2 + 3, 6, 5);
                
                // Border
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval(cx - size/2, cy - size/2, size, size);
                
                offsetX += 22;
            }
        }
    }

    /**
     * Get cell rectangle for animation purposes.
     */
    public Rectangle getCellBounds(int cellNumber) {
        int[] pos = board.getDisplayPosition(cellNumber);
        return new Rectangle(pos[1] * CELL_SIZE, pos[0] * CELL_SIZE, CELL_SIZE, CELL_SIZE);
    }
}
