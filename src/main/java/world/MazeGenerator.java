package world;

import enums.CellType;
import java.util.Random;

public class MazeGenerator {
    private static final Random random = new Random(42); 

    // Accept 'size' as a parameter
    public static Grid generate(int size) {
        Grid grid = new Grid(size, size);

        // Place outer walls
        for (int i = 0; i < size; i++) {
            grid.setCellType(0, i, CellType.WALL);
            grid.setCellType(size - 1, i, CellType.WALL);
            grid.setCellType(i, 0, CellType.WALL);
            grid.setCellType(i, size - 1, CellType.WALL);
        }

        // Internal walls: Fill more of the grid for larger sizes
        for (int r = 2; r < size - 2; r++) {
            for (int c = 2; c < size - 2; c++) {
                // Creates a scattered pillar effect
                if (random.nextInt(10) < 3) { // 30% chance for a wall
                    grid.setCellType(r, c, CellType.WALL);
                }
            }
        }

        // Guaranteed Start and Exit points at opposite corners
        grid.setCellType(1, 1, CellType.START);
        grid.setCellType(size - 2, size - 2, CellType.EXIT);

        return grid;
    }
}