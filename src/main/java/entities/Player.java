package entities;

import enums.Direction;

public class Player {
    private int x;
    private int y;
    private int lives = 3;
    private int gold;
    private int keys;
    private int smokes;
    private int lures;
    private int dashes;
    private int bladeDiscount;
    private Direction facing = Direction.DOWN;
    private Weapon weapon = new Weapon("Shadow Blade", 100);

    public Player() { }

    public Player(Player other) {
        this.x = other.x;
        this.y = other.y;
        this.lives = other.lives;
        this.gold = other.gold;
        this.keys = other.keys;
        this.smokes = other.smokes;
        this.lures = other.lures;
        this.dashes = other.dashes;
        this.bladeDiscount = other.bladeDiscount;
        this.facing = other.facing;
        this.weapon = new Weapon(other.weapon);
    }

    /** Column on the grid. */
    public int getX() { return x; }
    /** Row on the grid. */
    public int getY() { return y; }
    public void moveTo(int row, int col) { this.y = row; this.x = col; }

    public int getLives() { return lives; }
    public void setLives(int lives) { this.lives = Math.max(0, lives); }

    public int getGold() { return gold; }
    public void setGold(int gold) { this.gold = Math.max(0, gold); }

    public int getKeys() { return keys; }
    public void setKeys(int keys) { this.keys = Math.max(0, keys); }

    public int getSmokes() { return smokes; }
    public void setSmokes(int smokes) { this.smokes = Math.max(0, smokes); }

    public int getLures() { return lures; }
    public void setLures(int lures) { this.lures = Math.max(0, lures); }

    public int getDashes() { return dashes; }
    public void setDashes(int dashes) { this.dashes = Math.max(0, dashes); }

    /** Integrity saved on every takedown, from the Tempered Blade upgrade. */
    public int getBladeDiscount() { return bladeDiscount; }
    public void setBladeDiscount(int bladeDiscount) { this.bladeDiscount = Math.max(0, bladeDiscount); }

    public Direction getFacing() { return facing; }
    public void setFacing(Direction facing) { this.facing = facing; }

    public Weapon getWeapon() { return weapon; }

    @Override
    public String toString() {
        return "Player{pos=(" + x + "," + y + "), lives=" + lives + ", gold=" + gold + ", weapon=" + weapon + '}';
    }
}
