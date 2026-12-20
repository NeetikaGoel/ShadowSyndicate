package world;

import entities.Cell;
import enums.CellType;

public class Grid {
    private final int rows;
    private final int cols;
    private final Cell[][] cells;

    public Grid(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.cells = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) cells[r][c] = new Cell(r, c, CellType.EMPTY);
        }
    }

    public Grid(Grid other) {
        this.rows = other.rows;
        this.cols = other.cols;
        this.cells = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) cells[r][c] = new Cell(other.cells[r][c]);
        }
    }

    public boolean isInside(int r, int c) { return r >= 0 && r < rows && c >= 0 && c < cols; }

    public boolean isWall(int r, int c) { return !isInside(r, c) || cells[r][c].getType() == CellType.WALL; }

    public boolean isWalkable(int r, int c) { return isInside(r, c) && cells[r][c].isWalkable(); }

    public boolean blocksSight(int r, int c) { return !isInside(r, c) || cells[r][c].blocksSight(); }

    public CellType typeAt(int r, int c) { return isInside(r, c) ? cells[r][c].getType() : CellType.WALL; }

    public Cell getCell(int r, int c) { return isInside(r, c) ? cells[r][c] : null; }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
}
