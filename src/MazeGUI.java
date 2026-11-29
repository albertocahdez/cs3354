
package mazeGame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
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

    /**
     * Creates and initializes the maze game window.
     */
    public MazeGUI() {
        setTitle("16-Bit Maze");
        setSize(660, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initMenu();

        infoPanel = new InfoPanel();
        gamePanel = new GamePanel();

        add(infoPanel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);

        // Keyboard controls for player movement.
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (engine == null) {
                    return;
                }

                boolean moved = false;

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                        moved = engine.movePlayer(-1, 0);
                        break;

                    case KeyEvent.VK_DOWN:
                        moved = engine.movePlayer(1, 0);
                        break;

                    case KeyEvent.VK_LEFT:
                        moved = engine.movePlayer(0, -1);
                        break;

                    case KeyEvent.VK_RIGHT:
                        moved = engine.movePlayer(0, 1);
                        break;

                    default:
                        return;
                }

                if (!moved) {
                    return;
                }

                // Includes additional conveyor movements.
                infoPanel.setInfoSteps(engine.getSteps());
                infoPanel.setInfoCoins(engine.getCoins());

                gamePanel.repaint();

                if (engine.playerWins()) {
                    int score = (engine.getSteps() * -1)
                            + (engine.getCoins() * 5);

                    JOptionPane.showMessageDialog(
                            MazeGUI.this,
                            "Congratulations! You found the exit!"
                                    + "\nSteps: " + engine.getSteps()
                                    + "\nCoins: " + engine.getCoins()
                                    + "\nFinal Score: " + score,
                            "Level Complete",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    engine = null;
                    resetItem.setEnabled(true);
                }
            }
        });

        setFocusable(true);
    }

    /**
     * Creates the Game menu with Open and Reset options.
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
     * Opens a CSV level selected by the user.
     */
    private void openFile() {
        JFileChooser fileChooser = new JFileChooser(
                new File(System.getProperty("user.dir"), "levels")
        );

        int result = fileChooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            requestFocusInWindow();
            return;
        }

        try {
            File selectedFile = fileChooser.getSelectedFile();
            CSVBoardLoader loader = new CSVBoardLoader();

            Board loadedBoard = loader.load(selectedFile.getAbsolutePath());

            originalBoard = loadedBoard;
            currentBoard = originalBoard.clone();
            engine = new GameEngine(currentBoard);

            resetItem.setEnabled(true);
            gamePanel.setBoard(currentBoard);

            infoPanel.setInfoSteps(0);
            infoPanel.setInfoCoins(0);

            gamePanel.repaint();

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to open level:\n" + ex.getMessage(),
                    "Level Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        requestFocusInWindow();
    }

    /**
     * Restores the original maze and resets game counters.
     */
    private void resetGame() {
        if (originalBoard == null) {
            return;
        }

        currentBoard = originalBoard.clone();
        engine = new GameEngine(currentBoard);

        gamePanel.setBoard(currentBoard);

        infoPanel.setInfoSteps(0);
        infoPanel.setInfoCoins(0);

        resetItem.setEnabled(true);
        gamePanel.repaint();

        requestFocusInWindow();
    }

    /**
     * Displays the current step and coin counters.
     */
    private class InfoPanel extends JPanel {

        private final JLabel infoSteps;
        private final JLabel infoCoins;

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

        public void setInfoCoins(int coins) {
            infoCoins.setText(Integer.toString(coins));
        }
    }

    /**
     * Renders the maze grid and its tile types.
     */
    private class GamePanel extends JPanel {

        private Board board;
        private static final int TILE_SIZE = 60;

        public void setBoard(Board board) {
            this.board = board;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (board == null) {
                return;
            }

            for (int r = 0; r < 6; r++) {
                for (int c = 0; c < 10; c++) {
                    int cell = board.getCell(r, c);

                    drawTile(
                            g,
                            cell,
                            c * TILE_SIZE,
                            r * TILE_SIZE
                    );
                }
            }
        }

        /**
         * Draws a maze tile, including conveyor arrows.
         */
        private void drawTile(Graphics g, int type, int x, int y) {

            switch (type) {
                case 0:
                    g.setColor(Color.LIGHT_GRAY);
                    break;
                case 1:
                    g.setColor(Color.DARK_GRAY);
                    break;
                case 2:
                    g.setColor(Color.YELLOW);
                    break;
                case 3:
                case 4:
                case 7:
                case 8:
                    g.setColor(new Color(255, 165, 0));
                    break;
                case 5:
                    g.setColor(Color.MAGENTA);
                    break;
                case 6:
                    g.setColor(Color.BLUE);
                    break;
                default:
                    g.setColor(Color.BLACK);
            }

            g.fillRect(x, y, TILE_SIZE, TILE_SIZE);

            g.setColor(Color.WHITE);
            g.drawRect(x, y, TILE_SIZE, TILE_SIZE);

            String symbol = "";

            switch (type) {
                case 2:
                    symbol = "$";
                    break;
                case 3:
                    symbol = "\u2192";
                    break;
                case 4:
                    symbol = "\u2193";
                    break;
                case 7:
                    symbol = "\u2190";
                    break;
                case 8:
                    symbol = "\u2191";
                    break;
                case 5:
                    symbol = "E";
                    break;
                case 6:
                    symbol = "P";
                    break;
                default:
                    break;
            }

            if (!symbol.isEmpty()) {
                g.setColor(Color.BLACK);
                g.setFont(new Font("SansSerif", Font.BOLD, 28));

                FontMetrics metrics = g.getFontMetrics();

                int textX = x + (TILE_SIZE
                        - metrics.stringWidth(symbol)) / 2;

                int textY = y + (TILE_SIZE
                        - metrics.getHeight()) / 2
                        + metrics.getAscent();

                g.drawString(symbol, textX, textY);
            }
        }
    }

    /**
     * Starts the Swing application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new MazeGUI().setVisible(true)
        );
    }
}
