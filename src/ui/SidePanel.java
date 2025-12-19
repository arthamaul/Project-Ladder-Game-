package ui;

import model.*;
import model.ScoreBoard.ScoreEntry;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Side panel showing current player, dice, controls, and statistics.
 */
public class SidePanel extends JPanel {
    private Player currentPlayer;
    private List<Player> allPlayers;
    private ScoreBoard scoreBoard;
    
    private JLabel currentPlayerLabel;
    private JLabel diceValueLabel;
    private JPanel dicePanel;
    private JButton rollButton;
    private JPanel playersListPanel;
    private JPanel statsPanel;
    
    private int diceValue = 0;
    private boolean isGreen = true;
    
    private Runnable onRollDice;

    public SidePanel(List<Player> players, ScoreBoard scoreBoard) {
        this.allPlayers = players;
        this.scoreBoard = scoreBoard;
        this.currentPlayer = players.isEmpty() ? null : players.get(0);
        
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(139, 69, 19));
        setPreferredSize(new Dimension(280, 0));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initUI();
    }

    private void initUI() {
        // Current player panel
        JPanel currentPlayerPanel = createPanel("⭐ Giliran Sekarang ⭐");
        currentPlayerLabel = new JLabel(currentPlayer != null ? currentPlayer.getName() : "");
        currentPlayerLabel.setFont(new Font("Arial", Font.BOLD, 20));
        currentPlayerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        currentPlayerLabel.setOpaque(true);
        currentPlayerLabel.setForeground(Color.WHITE);
        currentPlayerLabel.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        updateCurrentPlayerDisplay();
        currentPlayerPanel.add(currentPlayerLabel);
        add(currentPlayerPanel);
        add(Box.createRigidArea(new Dimension(0, 10)));

        // Dice panel
        dicePanel = createPanel("🎲 Dadu 🎲");
        diceValueLabel = new JLabel("?");
        diceValueLabel.setFont(new Font("Arial", Font.BOLD, 48));
        diceValueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        diceValueLabel.setOpaque(true);
        diceValueLabel.setBackground(new Color(34, 139, 34));
        diceValueLabel.setForeground(Color.WHITE);
        diceValueLabel.setPreferredSize(new Dimension(80, 80));
        diceValueLabel.setMaximumSize(new Dimension(80, 80));
        diceValueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        diceValueLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        dicePanel.add(diceValueLabel);
        
        // Probability indicator
        JLabel probLabel = new JLabel("🟢 80% Maju | 🔴 20% Mundur");
        probLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        probLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        dicePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        dicePanel.add(probLabel);
        
        dicePanel.setVisible(false);
        add(dicePanel);
        add(Box.createRigidArea(new Dimension(0, 10)));

        // Roll button
        rollButton = new JButton("🎲 LEMPAR DADU");
        rollButton.setFont(new Font("Arial", Font.BOLD, 16));
        rollButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        rollButton.setBackground(new Color(255, 140, 0));
        rollButton.setForeground(Color.BLACK);
        rollButton.setFocusPainted(false);
        rollButton.setMaximumSize(new Dimension(250, 50));
        rollButton.addActionListener(e -> {
            if (onRollDice != null) {
                onRollDice.run();
            }
        });
        add(rollButton);
        add(Box.createRigidArea(new Dimension(0, 15)));

        // Players list
        JPanel playersPanel = createPanel("👥 Daftar Pemain");
        playersListPanel = new JPanel();
        playersListPanel.setLayout(new BoxLayout(playersListPanel, BoxLayout.Y_AXIS));
        playersListPanel.setBackground(Color.WHITE);
        updatePlayersList();
        playersPanel.add(playersListPanel);
        add(playersPanel);
        add(Box.createRigidArea(new Dimension(0, 10)));

        // Statistics panel
        statsPanel = createPanel("🏆 Statistik");
        add(statsPanel);
        updateStats();
    }

    private JPanel createPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setMaximumSize(new Dimension(260, 200));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));

        return panel;
    }

    public void setCurrentPlayer(Player player) {
        this.currentPlayer = player;
        updateCurrentPlayerDisplay();
        updatePlayersList();
    }

    private void updateCurrentPlayerDisplay() {
        if (currentPlayer != null) {
            currentPlayerLabel.setText(currentPlayer.getName());
            currentPlayerLabel.setBackground(currentPlayer.getColor());
        }
    }

    public void showDice(int value, boolean green) {
        this.diceValue = value;
        this.isGreen = green;
        diceValueLabel.setText(String.valueOf(value));
        diceValueLabel.setBackground(green ? new Color(34, 139, 34) : new Color(220, 20, 60));
        dicePanel.setVisible(true);
    }

    public void setRollEnabled(boolean enabled) {
        rollButton.setEnabled(enabled);
    }

    public void setOnRollDice(Runnable callback) {
        this.onRollDice = callback;
    }

    public void updatePlayersList() {
        playersListPanel.removeAll();

        for (Player p : allPlayers) {
            JPanel pPanel = new JPanel(new BorderLayout(5, 0));
            pPanel.setMaximumSize(new Dimension(230, 30));
            pPanel.setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));

            if (p == currentPlayer) {
                pPanel.setBackground(new Color(255, 255, 200));
            } else {
                pPanel.setBackground(new Color(245, 245, 245));
            }

            JPanel colorBox = new JPanel();
            colorBox.setPreferredSize(new Dimension(15, 15));
            colorBox.setBackground(p.getColor());
            colorBox.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));

            JLabel nameLabel = new JLabel(p.getName());
            nameLabel.setFont(new Font("Arial", Font.PLAIN, 12));

            JLabel infoLabel = new JLabel("Pos:" + p.getPosition() + " Skor:" + p.getTotalScore());
            infoLabel.setFont(new Font("Arial", Font.BOLD, 10));
            infoLabel.setForeground(new Color(0, 100, 0));

            pPanel.add(colorBox, BorderLayout.WEST);
            pPanel.add(nameLabel, BorderLayout.CENTER);
            pPanel.add(infoLabel, BorderLayout.EAST);

            playersListPanel.add(pPanel);
            playersListPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        }

        playersListPanel.revalidate();
        playersListPanel.repaint();
    }

    public void updateStats() {
        // Remove old stats
        while (statsPanel.getComponentCount() > 2) {
            statsPanel.remove(2);
        }

        // Top 3 Scores
        JLabel scoresTitle = new JLabel("Top 3 Skor:");
        scoresTitle.setFont(new Font("Arial", Font.BOLD, 11));
        scoresTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsPanel.add(scoresTitle);

        List<ScoreEntry> topScores = scoreBoard.getTopScores();
        for (int i = 0; i < topScores.size(); i++) {
            ScoreEntry e = topScores.get(i);
            JLabel label = new JLabel((i + 1) + ". " + e.playerName + " - " + e.value);
            label.setFont(new Font("Arial", Font.PLAIN, 10));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            statsPanel.add(label);
        }
        if (topScores.isEmpty()) {
            JLabel empty = new JLabel("   (belum ada)");
            empty.setFont(new Font("Arial", Font.ITALIC, 10));
            statsPanel.add(empty);
        }

        statsPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        // Top 3 Wins
        JLabel winsTitle = new JLabel("Top 3 Menang:");
        winsTitle.setFont(new Font("Arial", Font.BOLD, 11));
        winsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsPanel.add(winsTitle);

        List<ScoreEntry> topWins = scoreBoard.getTopWins();
        for (int i = 0; i < topWins.size(); i++) {
            ScoreEntry e = topWins.get(i);
            JLabel label = new JLabel((i + 1) + ". " + e.playerName + " - " + e.value + "x");
            label.setFont(new Font("Arial", Font.PLAIN, 10));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            statsPanel.add(label);
        }
        if (topWins.isEmpty()) {
            JLabel empty = new JLabel("   (belum ada)");
            empty.setFont(new Font("Arial", Font.ITALIC, 10));
            statsPanel.add(empty);
        }

        statsPanel.revalidate();
        statsPanel.repaint();
    }

    public void setAllPlayers(List<Player> players) {
        this.allPlayers = players;
        updatePlayersList();
    }
}
