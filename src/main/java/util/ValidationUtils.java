package util;

import world.Grid;
import enums.CellType;

public class ValidationUtils {

    /**
     * Checks if coordinates are within the grid boundaries.
     * Normalized: row is Y, col is X.
     */
    public static boolean isInside(Grid grid, int row, int col) {
        if (grid == null) {
            return false;
        }
        return row >= 0 && row < grid.getRows() && col >= 0 && col < grid.getCols();
    }

    public static boolean isValidHealth(int health) {
        return health >= 0 && health <= 100;
    }

    public static boolean isValidLives(int lives) {
        return lives >= 0 && lives <= 3;
    }

    public static boolean isValidGold(int gold) {
        return gold >= 0;
    }

    /**
     * Determines if a cell can be entered by the player.
     * Strictly avoids switch cases.
     */
    public static boolean isWalkable(Grid grid, int row, int col) {
        if (!isInside(grid, row, col)) {
            return false;
        }
        
        CellType type = grid.getCell(row, col).getType();
        
        // Logical check: WALL is the only non-walkable static cell
        if (type == CellType.WALL) {
            return false;
        }
        
        return true;
    }
}