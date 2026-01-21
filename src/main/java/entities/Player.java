package entities;

public class Player {
    private int levelId;
    private int x;
    private int y;
    private int health;
    private int lives;
    private int gold;
    private Weapon weapon;
    private boolean alive;

    public Player() {
        this.levelId = 1;
        this.x = 0;
        this.y = 0;
        this.health = 100;
        this.lives = 3;
        this.gold = 0;
        this.weapon = null;
        this.alive = true;
    }

    // Copy constructor for state snapshots
    public Player(Player other) {
        if (other != null) {
            this.levelId = other.levelId;
            this.x = other.x;
            this.y = other.y;
            this.health = other.health;
            this.lives = other.lives;
            this.gold = other.gold;
            this.weapon = other.weapon != null ? new Weapon(other.weapon) : null;
            this.alive = other.alive;
        }
    }

    public int getLevelId() { return levelId; }
    public void setLevelId(int levelId) { this.levelId = levelId; }

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = health; }

    public int getLives() { return lives; }
    public void setLives(int lives) { this.lives = lives; }

    public int getGold() { return gold; }
    public void setGold(int gold) { this.gold = gold; }

    public Weapon getWeapon() { return weapon; }
    public void setWeapon(Weapon weapon) { this.weapon = weapon; }

    public boolean isAlive() { return alive; }
    public void setAlive(boolean alive) { this.alive = alive; }

    @Override
    public String toString() {
        return "Player{" +
                "pos=(" + x + "," + y + ")" +
                ", health=" + health +
                ", lives=" + lives +
                ", gold=" + gold +
                ", weapon=" + (weapon != null ? weapon.getName() : "None") +
                ", alive=" + alive +
                '}';
    }
}