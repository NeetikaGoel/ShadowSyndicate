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
        initializeEmptyGrid();
    }

    public Grid(Grid other) {
        this.rows = other.rows;
        this.cols = other.cols;
        this.cells = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell source = other.cells[r][c];
                Cell copy = new Cell(r, c, source.getType());
                copy.setGold(source.getGold());
                cells[r][c] = copy;
            }
        }
    }

    private void initializeEmptyGrid() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c] = new Cell(r, c, CellType.EMPTY);
            }
        }
    }

    public boolean isInside(int r, int c) { 
        return r >= 0 && r < rows && c >= 0 && c < cols; 
    }

    public boolean isWall(int r, int c) {
        if (!isInside(r, c)) {
            return true;
        }
        return cells[r][c].getType() == CellType.WALL;
    }

    public boolean isWalkable(int r, int c) {
    if (!isInside(r, c)) return false;
    CellType type = cells[r][c].getType();
    return type != CellType.WALL; 
}

    public void setCellType(int r, int c, CellType type) { 
        if (isInside(r, c)) {
            cells[r][c].setType(type); 
        }
    }

    public void setCellGold(int r, int c, int gold) {
        if (isInside(r, c)) {
            cells[r][c].setGold(gold);
        }
    }

    public Cell getCell(int r, int c) { 
        if (isInside(r, c)) {
            return cells[r][c];
        }
        return null;
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                CellType type = cells[r][c].getType();
                if (type == CellType.EMPTY) {
                    sb.append(". ");
                } else if (type == CellType.WALL) {
                    sb.append("# ");
                } else if (type == CellType.PLAYER) {
                    sb.append("P ");
                } else if (type == CellType.GUARD) {
                    sb.append("G ");
                } else if (type == CellType.THIEF) {
                    sb.append("T ");
                } else if (type == CellType.GOLD) {
                    sb.append("$ ");
                } else if (type == CellType.EXIT) {
                    sb.append("E ");
                } else {
                    sb.append("? ");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
