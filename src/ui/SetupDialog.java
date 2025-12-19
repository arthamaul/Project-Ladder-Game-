package ui;

import model.Player;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Setup dialog for configuring players before game starts.
 */
public class SetupDialog extends JDialog {
    private int numPlayers = 2;
    private String[] playerNames;
    private boolean confirmed = false;

    private static final Color[] PLAYER_COLORS = {
        new Color(255, 105, 180), // Pink
        new Color(65, 105, 225),  // Royal Blue
        new Color(50, 205, 50),   // Lime Green
        new Color(255, 215, 0),   // Gold
        new Color(255, 99, 71),   // Tomato
        new Color(147, 112, 219)  // Purple
    };

    private JTextField[] nameFields;
    private JPanel namesPanel;

    public SetupDialog(Frame parent) {
        super(parent, "Setup Permainan", true);
        setSize(450, 450);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        setResizable(false);

        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        mainPanel.setBackground(new Color(240, 248, 255));

        // Title
        JLabel titleLabel = new JLabel("🐍 ULAR TANGGA 🪜");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setForeground(new Color(72, 61, 139));

        JLabel subtitle = new JLabel("Papan 8x8 dengan Bintang & Skor");
        subtitle.setFont(new Font("Arial", Font.ITALIC, 14));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setForeground(new Color(100, 100, 100));

        // Player count selector
        JPanel countPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        countPanel.setBackground(new Color(240, 248, 255));
        
        JLabel countLabel = new JLabel("How many players? ");
        countLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(2, 2, 6, 1);
        JSpinner countSpinner = new JSpinner(spinnerModel);
        countSpinner.setFont(new Font("Arial", Font.PLAIN, 16));
        ((JSpinner.DefaultEditor) countSpinner.getEditor()).getTextField().setColumns(3);
        
        countPanel.add(countLabel);
        countPanel.add(countSpinner);

        // Player names panel
        namesPanel = new JPanel();
        namesPanel.setLayout(new BoxLayout(namesPanel, BoxLayout.Y_AXIS));
        namesPanel.setBackground(new Color(240, 248, 255));

        nameFields = new JTextField[6];
        for (int i = 0; i < 6; i++) {
            nameFields[i] = new JTextField(15);
            nameFields[i].setFont(new Font("Arial", Font.PLAIN, 14));
        }

        countSpinner.addChangeListener(e -> {
            numPlayers = (Integer) countSpinner.getValue();
            updateNamesPanel();
        });

        // Initial display
        updateNamesPanel();

        // Start button
        JButton startButton = new JButton("🎮 MULAI PERMAINAN");
        startButton.setFont(new Font("Arial", Font.BOLD, 18));
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.setBackground(new Color(34, 139, 34));
        startButton.setForeground(Color.BLACK);
        startButton.setFocusPainted(false);
        startButton.setPreferredSize(new Dimension(250, 50));
        startButton.setMaximumSize(new Dimension(250, 50));

        startButton.addActionListener(e -> {
            playerNames = new String[numPlayers];
            for (int i = 0; i < numPlayers; i++) {
                String name = nameFields[i].getText().trim();
                playerNames[i] = name.isEmpty() ? "Player " + (i + 1) : name;
            }
            confirmed = true;
            dispose();
        });

        // Layout
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        mainPanel.add(subtitle);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(countPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JScrollPane scrollPane = new JScrollPane(namesPanel);
        scrollPane.setPreferredSize(new Dimension(380, 180));
        scrollPane.setBorder(BorderFactory.createTitledBorder("Nama Pemain"));
        scrollPane.setBackground(new Color(240, 248, 255));
        mainPanel.add(scrollPane);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(startButton);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void updateNamesPanel() {
        namesPanel.removeAll();

        for (int i = 0; i < numPlayers; i++) {
            JPanel playerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            playerPanel.setBackground(new Color(240, 248, 255));
            playerPanel.setMaximumSize(new Dimension(350, 40));

            // Color indicator
            JPanel colorBox = new JPanel();
            colorBox.setPreferredSize(new Dimension(20, 20));
            colorBox.setBackground(PLAYER_COLORS[i]);
            colorBox.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

            JLabel label = new JLabel("Player " + (i + 1) + ": ");
            label.setFont(new Font("Arial", Font.BOLD, 13));

            playerPanel.add(colorBox);
            playerPanel.add(label);
            playerPanel.add(nameFields[i]);

            namesPanel.add(playerPanel);
        }

        namesPanel.revalidate();
        namesPanel.repaint();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public List<Player> createPlayers() {
        List<Player> players = new ArrayList<>();
        if (playerNames != null) {
            for (int i = 0; i < playerNames.length; i++) {
                players.add(new Player(playerNames[i], PLAYER_COLORS[i]));
            }
        }
        return players;
    }

    public static Color[] getPlayerColors() {
        return PLAYER_COLORS;
    }
}
