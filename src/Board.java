
package mazeGame;

/**
 * Represents the maze board and stores the value of each cell.
 */
public class Board implements Cloneable {

    private final int COLUMNS = 10;
    private final int ROWS = 6;

    private Integer[][] grid;
    public StepCounter stepCounter;

    /**
     * Creates a board and initializes every cell as floor.
     */
    public Board() {
        grid = new Integer[ROWS][COLUMNS];

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLUMNS; c++) {
                grid[r][c] = 0;
            }
        }

        stepCounter = new StepCounter();
    }

    /**
     * Initializes the step counter.
     */
    public void setStepCounter() {
        stepCounter = new StepCounter();
    }

    /**
     * Sets the value of a board cell.
     *
     * @param row row position
     * @param col column position
     * @param value cell value
     */
    public void setCell(int row, int col, int value) {
        if (row >= 0 && row < ROWS && col >= 0 && col < COLUMNS) {
            grid[row][col] = value;
        }
    }

    /**
     * Gets the value of a board cell.
     *
     * @param row row position
     * @param col column position
     * @return cell value, or -1 if out of bounds
     */
    public int getCell(int row, int col) {
        if (row >= 0 && row < ROWS && col >= 0 && col < COLUMNS) {
            return grid[row][col];
        }

        return -1;
    }

    /**
     * Creates a copy of this board.
     *
     * @return a cloned board
     */
    @Override
    public Board clone() {
        Board copy = new Board();

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLUMNS; c++) {
                copy.setCell(r, c, this.grid[r][c]);
            }
        }

        return copy;
    }
}
