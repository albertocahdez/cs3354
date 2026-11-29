
package mazeGame;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Loads maze boards from CSV files.
 */
public class CSVBoardLoader implements BoardLoader {

    private static final int ROWS = 6;
    private static final int COLUMNS = 10;

    /**
     * Loads and validates a maze CSV file.
     *
     * Valid cell values:
     * 0 = Floor
     * 1 = Wall
     * 2 = Coin
     * 3 = Conveyor right
     * 4 = Conveyor down
     * 5 = Exit
     * 6 = Player
     * 7 = Conveyor left
     * 8 = Conveyor up
     *
     * @param filename path to the CSV file
     * @return loaded maze board
     * @throws IllegalArgumentException if the CSV is invalid or unreadable
     */
    @Override
    public Board load(String filename) {

        Board board = new Board();
        int row = 0;
        int playerCount = 0;
        int exitCount = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {

            String line;

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                if (row >= ROWS) {
                    throw new IllegalArgumentException(
                            "CSV must contain exactly 6 rows.");
                }

                String[] values = line.split(",", -1);

                if (values.length != COLUMNS) {
                    throw new IllegalArgumentException(
                            "Row " + (row + 1) + " must contain exactly 10 columns.");
                }

                for (int col = 0; col < COLUMNS; col++) {

                    int cellType;

                    try {
                        cellType = Integer.parseInt(values[col].trim());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException(
                                "Invalid value at row " + (row + 1)
                                        + ", column " + (col + 1) + ".");
                    }

                    if (cellType < 0 || cellType > 8) {
                        throw new IllegalArgumentException(
                                "Unsupported tile value: " + cellType);
                    }

                    if (cellType == 6) {
                        playerCount++;
                    }

                    if (cellType == 5) {
                        exitCount++;
                    }

                    board.setCell(row, col, cellType);
                }

                row++;
            }

            if (row != ROWS) {
                throw new IllegalArgumentException(
                        "CSV must contain exactly 6 rows.");
            }

            if (playerCount != 1) {
                throw new IllegalArgumentException(
                        "Each level must contain exactly one player.");
            }

            if (exitCount != 1) {
                throw new IllegalArgumentException(
                        "Each level must contain exactly one exit.");
            }

        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "Unable to load level: " + e.getMessage(), e);
        }

        board.setStepCounter();
        return board;
    }
}
