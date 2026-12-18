package world;

import enums.CellType;
import java.util.Random;

public class MazeGenerator {
    public static Grid generate(int size) {
        return generate(size, 42L);
    }

    public static Grid generate(int size, long seed) {
        if (size < 5) throw new IllegalArgumentException("Maze size must be at least 5.");
        Random random = new Random(seed);
        Grid grid = new Grid(size, size);

        for (int i = 0; i < size; i++) {
            grid.setCellType(0, i, CellType.WALL);
            grid.setCellType(size - 1, i, CellType.WALL);
            grid.setCellType(i, 0, CellType.WALL);
            grid.setCellType(i, size - 1, CellType.WALL);
        }

        for (int r = 2; r < size - 2; r++) {
            for (int c = 2; c < size - 2; c++) {
             
                if (random.nextInt(10) < 3) {
                    grid.setCellType(r, c, CellType.WALL);
                }
            }
        }

        grid.setCellType(1, 1, CellType.START);
        grid.setCellType(size - 2, size - 2, CellType.EXIT);

        return grid;
    }
}
