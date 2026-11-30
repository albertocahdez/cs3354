
package mazeGame;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * Main graphical interface for the maze game.
 * Displays the board, counters, conveyor belts, and game controls.
 */
public class MazeGUI extends JFrame {

    private Board originalBoard;
    private Board currentBoard;
    private GameEngine engine;
    private GamePanel gamePanel;
    private InfoPanel infoPanel;
    private JMenuItem resetItem;
    private int stepCounter;

    private static final int ROWS = 6;
    private static final int COLUMNS = 10;
    private static final int TILE_SIZE = 64;

    public MazeGUI() {
        setTitle("16-Bit Maze");
        setSize(660, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initMenu();

        infoPanel = new InfoPanel();
        gamePanel = new GamePanel();

        add(infoPanel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);

        installMovementKeys();
    }

    /**
     * Installs keyboard controls for moving the player.
     */
    private void installMovementKeys() {

        gamePanel.setFocusable(true);

        InputMap inputMap = gamePanel.getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        ActionMap actionMap = gamePanel.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke("UP"), "moveUp");
        inputMap.put(KeyStroke.getKeyStroke("DOWN"), "moveDown");
        inputMap.put(KeyStroke.getKeyStroke("LEFT"), "moveLeft");
        inputMap.put(KeyStroke.getKeyStroke("RIGHT"), "moveRight");

        actionMap.put("moveUp", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                movePlayer(-1, 0);
            }
        });

        actionMap.put("moveDown", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                movePlayer(1, 0);
            }
        });

        actionMap.put("moveLeft", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                movePlayer(0, -1);
            }
        });

        actionMap.put("moveRight", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                movePlayer(0, 1);
            }
        });
    }

    /**
     * Moves the player and updates the game information.
     */
    private void movePlayer(int dRow, int dCol) {

        if (engine == null) {
            return;
        }

        boolean moveSuccess = engine.movePlayer(dRow, dCol);

        if (moveSuccess) {
            stepCounter++;
        }

        updateInformation();
        gamePanel.repaint();

        if (engine != null && engine.playerWins()) {

            int score = (stepCounter * -1)
                    + (infoPanel.getInfoCoins() * 5);

            JOptionPane.showMessageDialog(
                    this,
                    "Congratulations! You found the exit!\n"
                            + "Steps: " + stepCounter
                            + "\nCoins: " + infoPanel.getInfoCoins()
                            + "\nScore: " + score,
                    "Level Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );

            engine = null;
            resetItem.setEnabled(false);
        }
    }

    /**
     * Creates the game menu.
     */
    private void initMenu() {

        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");

        JMenuItem openItem = new JMenuItem("Open");

        resetItem = new JMenuItem("Reset");
        resetItem.setEnabled(false);

        openItem.addActionListener(e -> openFile());
        resetItem.addActionListener(e -> resetGame());

        gameMenu.add(openItem);
        gameMenu.add(resetItem);

        menuBar.add(gameMenu);
        setJMenuBar(menuBar);
    }

    /**
     * Opens a CSV maze level.
     */
    private void openFile() {

        JFileChooser fileChooser =
                new JFileChooser(System.getProperty("user.dir"));

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            File selectedFile = fileChooser.getSelectedFile();

            try {
                CSVBoardLoader loader = new CSVBoardLoader();

                originalBoard =
                        loader.load(selectedFile.getAbsolutePath());

                currentBoard = originalBoard.clone();
                engine = new GameEngine(currentBoard);

                stepCounter = 0;

                infoPanel.setInfoSteps(0);
                infoPanel.setInfoCoins(0);

                gamePanel.setBoard(currentBoard);
                gamePanel.repaint();

                resetItem.setEnabled(true);

            } catch (IllegalArgumentException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to load level:\n" + ex.getMessage(),
                        "Level Loading Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    /**
     * Resets the current level.
     */
    private void resetGame() {

        if (originalBoard != null) {

            currentBoard = originalBoard.clone();
            engine = new GameEngine(currentBoard);

            stepCounter = 0;

            infoPanel.setInfoSteps(0);
            infoPanel.setInfoCoins(0);

            gamePanel.setBoard(currentBoard);
            gamePanel.repaint();
        }
    }

    /**
     * Updates the step and coin displays.
     */
    private void updateInformation() {

        infoPanel.setInfoSteps(stepCounter);

        if (engine != null) {
            infoPanel.setInfoCoins(engine.getCoins());
        }
    }

    /**
     * Displays the step and coin counters.
     */
    private class InfoPanel extends JPanel {

        private JLabel infoSteps;
        private JLabel infoCoins;

        public InfoPanel() {

            setLayout(new FlowLayout());

            add(new JLabel("Steps: "));

            infoSteps = new JLabel("0");
            add(infoSteps);

            add(new JLabel("Coins: "));

            infoCoins = new JLabel("0");
            add(infoCoins);
        }

        public void setInfoSteps(int steps) {
            infoSteps.setText(Integer.toString(steps));
        }

        public int getInfoSteps() {
            return Integer.parseInt(infoSteps.getText());
        }

        public void setInfoCoins(int coins) {
            infoCoins.setText(Integer.toString(coins));
        }

        public int getInfoCoins() {
            return Integer.parseInt(infoCoins.getText());
        }
    }

    /**
     * Draws the maze board.
     */
    private class GamePanel extends JPanel {

        private Board board;

        public void setBoard(Board board) {
            this.board = board;
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (board == null) {
                return;
            }

            for (int r = 0; r < ROWS; r++) {

                for (int c = 0; c < COLUMNS; c++) {

                    int cell = board.getCell(r, c);

                    drawTile(g, cell,
                            c * TILE_SIZE,
                            r * TILE_SIZE);
                }
            }
        }

        /**
         * Draws an individual maze tile.
         */
        private void drawTile(Graphics g, int type, int x, int y) {

            Graphics2D g2 = (Graphics2D) g.create();

            Color tileColor;

            switch (type) {

                case 0:
                    tileColor = Color.LIGHT_GRAY;
                    break;

                case 1:
                    tileColor = Color.DARK_GRAY;
                    break;

                case 2:
                    tileColor = Color.YELLOW;
                    break;

                case 3:
                case 4:
                case 7:
                case 8:
                    tileColor = new Color(180, 220, 240);
                    break;

                case 5:
                    tileColor = Color.MAGENTA;
                    break;

                case 6:
                    tileColor = Color.BLUE;
                    break;

                default:
                    tileColor = Color.BLACK;
                    break;
            }

            g2.setColor(tileColor);
            g2.fillRect(x, y, TILE_SIZE, TILE_SIZE);

            if (type == 3 || type == 4 || type == 7 || type == 8) {
                drawConveyorArrow(g2, type, x, y);
            }

            g2.setColor(Color.WHITE);
            g2.drawRect(x, y, TILE_SIZE, TILE_SIZE);

            g2.dispose();
        }

        /**
         * Draws the direction arrow on a conveyor belt.
         */
        private void drawConveyorArrow(
                Graphics2D g2, int type, int x, int y) {

            String arrow;

            switch (type) {

                case 3:
                    arrow = "→";
                    break;

                case 4:
                    arrow = "↓";
                    break;

                case 7:
                    arrow = "←";
                    break;

                case 8:
                    arrow = "↑";
                    break;

                default:
                    return;
            }

            g2.setColor(Color.BLACK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 38));

            FontMetrics metrics = g2.getFontMetrics();

            int arrowX = x
                    + (TILE_SIZE - metrics.stringWidth(arrow)) / 2;

            int arrowY = y
                    + (TILE_SIZE - metrics.getHeight()) / 2
                    + metrics.getAscent();

            g2.drawString(arrow, arrowX, arrowY);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            MazeGUI gui = new MazeGUI();

            gui.setVisible(true);
        });
    }
}
