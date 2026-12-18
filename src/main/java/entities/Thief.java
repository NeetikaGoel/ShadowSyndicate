package entities;

import enums.Direction;

public class Thief {
    private int row, col, strength, gold, visionRange;
    private Direction direction;
    private boolean alive;

    public Thief(int row, int col, int strength, int gold, Direction direction, int visionRange) {
        this.row = row;
        this.col = col;
        this.strength = strength;
        this.gold = gold;
        this.direction = direction;
        this.alive = true;
        this.visionRange = visionRange;
    }

    public Thief(Thief other) {
        this.row = other.row;
        this.col = other.col;
        this.strength = other.strength;
        this.gold = other.gold;
        this.visionRange = other.visionRange;
        this.direction = other.direction;
        this.alive = other.alive;
    }

    // Getters
    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getStrength() { return strength; }
    public int getGold() { return gold; }

    public void setGold(int gold) { 
    this.gold = gold; 
}
    public Direction getDirection() { return direction; }
    public boolean isAlive() { return alive; }
    public void setAlive(boolean alive) { this.alive = alive; }
    public int getVisionRange() { return visionRange; }
}
