package entities;

import enums.CellType;
import enums.ItemType;

public class Cell {
    private final int row;
    private final int col;
    private CellType type;
    private ItemType item = ItemType.NONE;
    private int gold;

    public Cell(int row, int col, CellType type) {
        this.row = row;
        this.col = col;
        this.type = type;
    }

    public Cell(Cell other) {
        this(other.row, other.col, other.type);
        this.item = other.item;
        this.gold = other.gold;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }

    public CellType getType() { return type; }
    public void setType(CellType type) { this.type = type; }

    public ItemType getItem() { return item; }
    public void setItem(ItemType item) { this.item = item; }

    public int getGold() { return gold; }
    public void setGold(int gold) { this.gold = Math.max(0, gold); }

    /** Doors are solid until a keycard opens them. */
    public boolean isWalkable() {
        return type != CellType.WALL && type != CellType.CRATE && type != CellType.DOOR;
    }

    public boolean blocksSight() {
        return !isWalkable();
    }

    @Override
    public String toString() {
        return "Cell{row=" + row + ", col=" + col + ", type=" + type + ", item=" + item + ", gold=" + gold + "}";
    }
}
