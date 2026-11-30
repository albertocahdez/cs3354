

package mazeGame;

/**
 * Controls player movement, coin collection, conveyor belts, and win detection.
 */
/**
 * Controls player movement, coin collection, conveyor belts, and winning.
 */
public class GameEngine {

    private Board board;

    private int playerRow;
    private int playerCol;

    private int exitRow;
    private int exitCol;

    private int playerCoins;

    // Tile constants
    private static final int FLOOR = 0;
    private static final int WALL = 1;
    private static final int COIN = 2;

    private static final int CONVEYOR_RIGHT = 3;
    private static final int CONVEYOR_DOWN = 4;

    private static final int EXIT = 5;
    private static final int PLAYER = 6;

    private static final int CONVEYOR_LEFT = 7;
    private static final int CONVEYOR_UP = 8;

    // Tile underneath the player
    private int currentTile = FLOOR;

    // Number of movements made during the latest movePlayer call
    private int lastMoveSteps;

    public GameEngine(Board board) {
        this.board = board;
        findPlayer();
        findExit();
    }

    public int getCoins() {
        return playerCoins;
    }

    /**
     * Returns the number of movements from the latest move.
     * A successful conveyor movement can make this value 2.
     */
    public int getLastMoveSteps() {
        return lastMoveSteps;
    }

    /**
     * Checks whether the player has reached the exit.
     */
    public boolean playerWins() {
        return playerRow == exitRow && playerCol == exitCol
                && exitRow >= 0 && exitCol >= 0;
    }

    private void findPlayer() {
        for (int r = 0; r < 6; r++) {
            for (int c = 0; c < 10; c++) {
                if (board.getCell(r, c) == PLAYER) {
                    playerRow = r;
                    playerCol = c;
                    currentTile = FLOOR;
                    return;
                }
            }
        }

        throw new IllegalArgumentException("Player not found in maze.");
    }

    private void findExit() {
        exitRow = -1;
        exitCol = -1;

        for (int r = 0; r < 6; r++) {
            for (int c = 0; c < 10; c++) {
                if (board.getCell(r, c) == EXIT) {
                    exitRow = r;
                    exitCol = c;
                    return;
                }
            }
        }
    }

    /**
     * Attempts to move the player.
     *
     * Conveyor belts automatically move the player one additional
     * tile in the direction of the belt if that tile is not blocked.
     *
     * @param dRow row direction
     * @param dCol column direction
     * @return true if the player moved successfully
     */
    public boolean movePlayer(int dRow, int dCol) {

        lastMoveSteps = 0;

        int targetRow = playerRow + dRow;
        int targetCol = playerCol + dCol;

        int targetCell = board.getCell(targetRow, targetCol);

        if (isBlocked(targetCell)) {
            return false;
        }

        // Move onto the requested tile
        moveTo(targetRow, targetCol, targetCell);
        lastMoveSteps = 1;

        // Check whether the player landed on a conveyor
        int conveyorRow = 0;
        int conveyorCol = 0;

        switch (targetCell) {
            case CONVEYOR_RIGHT:
                conveyorCol = 1;
                break;

            case CONVEYOR_DOWN:
                conveyorRow = 1;
                break;

            case CONVEYOR_LEFT:
                conveyorCol = -1;
                break;

            case CONVEYOR_UP:
                conveyorRow = -1;
                break;

            default:
                return true;
        }

        // Calculate the conveyor's destination
        int beltTargetRow = playerRow + conveyorRow;
        int beltTargetCol = playerCol + conveyorCol;

        int beltTargetCell = board.getCell(beltTargetRow, beltTargetCol);

        // Conveyor moves only when its destination is clear
        if (!isBlocked(beltTargetCell)) {
            moveTo(beltTargetRow, beltTargetCol, beltTargetCell);
            lastMoveSteps++;
        }

        return true;
    }

    /**
     * Checks whether a tile blocks movement.
     */
    private boolean isBlocked(int tile) {
        return tile == WALL || tile == -1;
    }

    /**
     * Moves the player and preserves the tile underneath them.
     */
    private void moveTo(int newRow, int newCol, int destinationTile) {

        // Restore the tile underneath the old player position
        board.setCell(playerRow, playerCol, currentTile);

        // Collect a coin if the destination contains one
        if (destinationTile == COIN) {
            playerCoins++;
        }

        // Update player position and underlying tile
        playerRow = newRow;
        playerCol = newCol;
        currentTile = destinationTile;

        // Display the player at the new position
        board.setCell(playerRow, playerCol, PLAYER);
    }
}
