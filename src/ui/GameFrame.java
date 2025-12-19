package ui;

import model.*;
import audio.SoundManager;
import audio.SoundManager.SoundType;
import util.JsonStorage;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Random;

/**
 * Main game window that orchestrates all game components.
 */
public class GameFrame extends JFrame {
    private GameBoard board;
    private List<Player> players;
    private PlayerQueue playerQueue;
    private Player currentPlayer;
    private ScoreBoard scoreBoard;
    private SoundManager soundManager;
    
    private BoardPanel boardPanel;
    private SidePanel sidePanel;
    
    private boolean isRolling = false;
    private boolean isMoving = false;
    
    private Random random = new Random();

    public GameFrame() {
        setTitle("🐍 Permainan Ular Tangga 🪜");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setResizable(false);
        
        soundManager = new SoundManager();
        scoreBoard = new ScoreBoard();
        JsonStorage.loadStats(scoreBoard);
        
        showSetupDialog();
    }

    private void showSetupDialog() {
        SetupDialog dialog = new SetupDialog(this);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            players = dialog.createPlayers();
            initializeGame();
        } else {
            System.exit(0);
        }
    }

    private void initializeGame() {
        board = new GameBoard();
        playerQueue = new PlayerQueue();
        
        for (Player p : players) {
            playerQueue.addLast(p);
        }
        
        currentPlayer = playerQueue.peek();
        
        setupUI();
        soundManager.startBackground();
    }

    private void setupUI() {
        getContentPane().removeAll();
        getContentPane().setBackground(new Color(139, 69, 19));
        setLayout(new BorderLayout(10, 10));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(255, 248, 220));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        JLabel titleLabel = new JLabel("🐍 ULAR TANGGA - Papan 8x8 🪜");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(139, 69, 19));

        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controlsPanel.setOpaque(false);

        JButton helpButton = new JButton("❓");
        helpButton.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        helpButton.setFocusPainted(false);
        helpButton.addActionListener(e -> showHelp());

        JButton soundButton = new JButton(soundManager.isEnabled() ? "🔊" : "🔇");
        soundButton.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        soundButton.setFocusPainted(false);
        soundButton.addActionListener(ev -> {
            soundManager.setEnabled(!soundManager.isEnabled());
            soundButton.setText(soundManager.isEnabled() ? "🔊" : "🔇");
        });

        JButton restartButton = new JButton("🔄 Ulang");
        restartButton.setFont(new Font("Arial", Font.BOLD, 12));
        restartButton.setFocusPainted(false);
        restartButton.addActionListener(ev -> restartGame());

        controlsPanel.add(helpButton);
        controlsPanel.add(soundButton);
        controlsPanel.add(restartButton);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(controlsPanel, BorderLayout.EAST);

        // Board - use FlowLayout to properly display the board
        boardPanel = new BoardPanel(board, players);
        JPanel boardContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        boardContainer.setBackground(new Color(139, 69, 19));
        boardContainer.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 5));
        boardContainer.add(boardPanel);

        // Side panel
        sidePanel = new SidePanel(players, scoreBoard);
        sidePanel.setCurrentPlayer(currentPlayer);
        sidePanel.setOnRollDice(this::rollDice);

        add(headerPanel, BorderLayout.NORTH);
        add(boardContainer, BorderLayout.CENTER);
        add(sidePanel, BorderLayout.EAST);

        // Keyboard shortcut: SPACE to roll
        setFocusable(true);
        requestFocusInWindow();
        addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_SPACE) {
                    rollDice();
                }
            }
        });

        pack(); // Auto-size to fit components
        setLocationRelativeTo(null);
        revalidate();
        repaint();
        setVisible(true);
    }

    private void rollDice() {
        if (isRolling || isMoving) return;

        isRolling = true;
        sidePanel.setRollEnabled(false);
        soundManager.playSound(SoundType.DICE_ROLL);

        // Dice animation
        Timer rollTimer = new Timer(80, null);
        final int[] count = {0};

        rollTimer.addActionListener(e -> {
            int tempValue = random.nextInt(6) + 1;
            sidePanel.showDice(tempValue, true);
            count[0]++;

            if (count[0] >= 10) {
                rollTimer.stop();
                finishRoll();
            }
        });

        rollTimer.start();
    }

    private void finishRoll() {
        // Final dice value
        int diceValue = random.nextInt(6) + 1;
        
        // 80% green (forward), 20% red (backward)
        double probability = random.nextDouble();
        boolean isGreen = probability < 0.80;
        
        sidePanel.showDice(diceValue, isGreen);
        isRolling = false;

        // Wait a moment then move
        Timer delayTimer = new Timer(600, e -> {
            movePlayer(diceValue, isGreen);
        });
        delayTimer.setRepeats(false);
        delayTimer.start();
    }

    private void movePlayer(int steps, boolean forward) {
        isMoving = true;
        
        // Get current player from queue
        currentPlayer = playerQueue.poll();
        
        int direction = forward ? 1 : -1;
        final int[] stepsTaken = {0};
        final int[] currentPos = {currentPlayer.getPosition()};

        Timer moveTimer = new Timer(300, null);
        moveTimer.addActionListener(e -> {
            if (stepsTaken[0] < steps) {
                int newPos = currentPos[0] + direction;

                // Boundary checks
                if (newPos < 1) {
                    newPos = 1;
                    moveTimer.stop();
                    currentPlayer.moveTo(newPos);
                    boardPanel.repaint();
                    sidePanel.updatePlayersList();
                    afterMovement(newPos);
                    return;
                }
                
                if (newPos > board.getTotalCells()) {
                    // Can't go past end - stay in place
                    moveTimer.stop();
                    afterMovement(currentPos[0]);
                    return;
                }

                currentPos[0] = newPos;
                currentPlayer.moveTo(newPos);
                
                // Sound
                soundManager.playSound(forward ? SoundType.MOVE : SoundType.BACKWARD);
                
                // Visual update
                boardPanel.highlightCell(newPos);
                boardPanel.repaint();
                sidePanel.updatePlayersList();

                stepsTaken[0]++;
            } else {
                moveTimer.stop();
                boardPanel.clearHighlight();
                checkLanding(currentPos[0]);
            }
        });

        moveTimer.start();
    }

    private void checkLanding(int position) {
        // Check for snake
        if (board.hasSnake(position)) {
            int destination = board.getSnakeDestination(position);
            soundManager.playSound(SoundType.SNAKE);
            
            // Show arrow for 1 second, then move
            boardPanel.showArrow(position, destination, true); // true = snake (red)
            
            Timer snakeTimer = new Timer(1000, e -> {
                currentPlayer.moveTo(destination);
                boardPanel.repaint();
                sidePanel.updatePlayersList();
                afterMovement(destination);
            });
            snakeTimer.setRepeats(false);
            snakeTimer.start();
            return;
        }

        // Check for ladder
        if (board.hasLadder(position)) {
            int destination = board.getLadderDestination(position);
            soundManager.playSound(SoundType.LADDER);
            
            // Show arrow for 1 second, then move
            boardPanel.showArrow(position, destination, false); // false = ladder (green)
            
            Timer ladderTimer = new Timer(1000, e -> {
                currentPlayer.moveTo(destination);
                boardPanel.repaint();
                sidePanel.updatePlayersList();
                afterMovement(destination);
            });
            ladderTimer.setRepeats(false);
            ladderTimer.start();
            return;
        }

        afterMovement(position);
    }

    private void afterMovement(int position) {
        // Check for score
        BoardNode node = board.getNode(position);
        if (node != null && node.hasScore()) {
            int score = node.getScoreValue();
            currentPlayer.addScore(score);
            node.setScoreValue(0); // Collected
            soundManager.playSound(SoundType.SCORE);
            sidePanel.updatePlayersList();
            
            // Show floating score popup (non-blocking)
            boardPanel.showFloatingScore(position, score);
        }

        // Check for win
        if (position == board.getTotalCells()) {
            handleWin();
            return;
        }

        // Check for star (bonus turn)
        if (node != null && node.isStar()) {
            soundManager.playSound(SoundType.STAR);
            
            JOptionPane.showMessageDialog(this,
                currentPlayer.getName() + " mendarat di ⭐ BINTANG!\nGiliran ekstra!",
                "⭐ Bonus Giliran!", JOptionPane.INFORMATION_MESSAGE);
            
            // Add to front of queue for extra turn
            playerQueue.addFirst(currentPlayer);
        } else {
            // Normal - add to back of queue
            playerQueue.addLast(currentPlayer);
        }

        nextTurn();
    }

    private void handleWin() {
        soundManager.playSound(SoundType.WIN);
        
        // Show confetti celebration!
        boardPanel.showWinConfetti();
        
        currentPlayer.incrementWins();
        
        // Record stats
        scoreBoard.recordScore(currentPlayer.getName(), currentPlayer.getTotalScore());
        scoreBoard.recordWin(currentPlayer.getName(), currentPlayer.getWins());
        JsonStorage.saveStats(scoreBoard);
        
        sidePanel.updateStats();

        // Delay dialog so confetti shows first
        Timer winDialogTimer = new Timer(1500, e -> {
            int choice = JOptionPane.showConfirmDialog(this,
                "🎉 " + currentPlayer.getName() + " MENANG! 🎉\n" +
                "Skor: " + currentPlayer.getTotalScore() + "\n\n" +
                "Main lagi?",
                "🏆 Pemenang!",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE);

            if (choice == JOptionPane.YES_OPTION) {
                restartGame();
            } else {
                System.exit(0);
            }
        });
        winDialogTimer.setRepeats(false);
        winDialogTimer.start();
    }

    private void nextTurn() {
        isMoving = false;
        currentPlayer = playerQueue.peek();
        sidePanel.setCurrentPlayer(currentPlayer);
        sidePanel.setRollEnabled(true);
    }

    private void restartGame() {
        soundManager.stopBackground();
        
        // Reset players
        for (Player p : players) {
            p.reset();
        }
        
        // Reinitialize
        board = new GameBoard();
        playerQueue = new PlayerQueue();
        for (Player p : players) {
            playerQueue.addLast(p);
        }
        currentPlayer = playerQueue.peek();
        
        isRolling = false;
        isMoving = false;
        
        setupUI();
        soundManager.startBackground();
    }

    private void showHelp() {
        String help = """
            🎮 CARA BERMAIN 🎮
            
            🎲 Lempar dadu dengan klik tombol atau tekan SPASI
            
            🟢 Dadu Hijau (80%): Maju
            🔴 Dadu Merah (20%): Mundur
            
            🪜 Tangga: Naik ke atas!
            🐍 Ular: Turun ke bawah!
            ⭐ Bintang: Giliran ekstra!
            💎 Skor: Kumpulkan poin!
            
            🏆 Pertama sampai kotak 64 = MENANG!
            
            Shortcut: SPASI = Lempar Dadu
            """;
        
        JOptionPane.showMessageDialog(this, help, "❓ Bantuan", JOptionPane.INFORMATION_MESSAGE);
    }
}
