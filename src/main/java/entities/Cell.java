package entities;

import enums.CellType;

public class Cell {
    private final int row;
    private final int col;
    private CellType type;
    private int gold;

    public Cell(int row, int col, CellType type) {
        this.row = row;
        this.col = col;
        this.type = type;
        this.gold = 0;
    }

    //Getter and setter for controlling access of objects
    public int getRow() { return row; }
    public int getCol() { return col; }
    
    public CellType getType() { return type; }
    public void setType(CellType type) { this.type = type; }

    public int getGold() { return gold; }
    public void setGold(int gold) { this.gold = gold; }

    public boolean isWalkable() {
        return type != CellType.WALL;
    }

    @Override
    public String toString() {
        return "Cell{" + "row=" + row + ", col=" + col + ", type=" + type + ", gold=" + gold + "}";
    }
}