package entities;

import enums.Direction;

/** A rival burglar who races the player to loose gold. */
public class Thief {
    private int row;
    private int col;
    private int gold;
    private Direction direction = Direction.DOWN;
    private boolean alive = true;

    public Thief(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public Thief(Thief other) {
        this.row = other.row;
        this.col = other.col;
        this.gold = other.gold;
        this.direction = other.direction;
        this.alive = other.alive;
    }

    public void step(Direction d) { direction = d; row += d.dr; col += d.dc; }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getGold() { return gold; }
    public void setGold(int gold) { this.gold = Math.max(0, gold); }
    public Direction getDirection() { return direction; }
    public boolean isAlive() { return alive; }
    public void setAlive(boolean alive) { this.alive = alive; }
}
