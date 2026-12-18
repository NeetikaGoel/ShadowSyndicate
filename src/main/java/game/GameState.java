package game;

import entities.Player;
import entities.Guard;
import entities.Thief;
import world.Grid;
import java.util.List;
import java.util.ArrayList;
import world.Level;

public class GameState {

    private int currentLevelId;
    private Grid grid;
    private Player player;
    private List<Guard> guards;
    private List<Thief> thieves;
    private int goldRemaining;
    private int initialLevelGold; 
    private boolean gameOver;
    private Level level;

    private int exitRow;
    private int exitCol;

    public GameState() {
        this.currentLevelId = 1;
        this.player = new Player();
        this.guards = new ArrayList<Guard>();
        this.thieves = new ArrayList<Thief>();
        this.gameOver = false;
       
    }

    public GameState(GameState other) {
        this.currentLevelId = other.currentLevelId;
        this.grid = other.grid == null ? null : new Grid(other.grid);
        this.player = other.player == null ? null : new Player(other.player);
        this.guards = new ArrayList<Guard>();
        if (other.guards != null) for (Guard guard : other.guards) this.guards.add(new Guard(guard));
        this.thieves = new ArrayList<Thief>();
        if (other.thieves != null) for (Thief thief : other.thieves) this.thieves.add(new Thief(thief));
        this.goldRemaining = other.goldRemaining;
        this.initialLevelGold = other.initialLevelGold;
        this.gameOver = other.gameOver;
        this.exitRow = other.exitRow;
        this.exitCol = other.exitCol;
        this.level = other.level == null ? null : new Level(other.level.getLevelId(), this.grid, this.guards,
                this.thieves, other.level.getWeaponGoldThreshold());
    }

    public int getCurrentLevelId() { return currentLevelId; }
    public void setCurrentLevelId(int currentLevelId) { this.currentLevelId = currentLevelId; }
    public Grid getGrid() { return grid; }
    public void setGrid(Grid grid) { this.grid = grid; }
    public Level getLevel() { return level; }
    public void setLevel(Level level) { this.level = level; }
    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }

    public List<Guard> getGuards() { return guards; }
    public void setGuards(List<Guard> guards) { this.guards = guards; }

    public List<Thief> getThieves() { return thieves; }
    public void setThieves(List<Thief> thieves) { this.thieves = thieves; }

    public int getGoldRemaining() { return goldRemaining; }
    public void setGoldRemaining(int goldRemaining) {
        this.goldRemaining = Math.max(0, goldRemaining);
    }
    public int getInitialLevelGold() { return initialLevelGold; }
    public void setInitialLevelGold(int initialLevelGold) { this.initialLevelGold = Math.max(0, initialLevelGold); }

    public int getRequiredGoldToExtract() {
        return (int) (((long) initialLevelGold * GameConfig.EXTRACTION_GOLD_PERCENT + 99L) / 100L);
    }

    public boolean isGameOver() { return gameOver; }
    public void setGameOver(boolean gameOver) { this.gameOver = gameOver; }

    public int getExitRow() { return exitRow; }
    public void setExitRow(int exitRow) { this.exitRow = exitRow; }

    public int getExitCol() { return exitCol; }
    public void setExitCol(int exitCol) { this.exitCol = exitCol; }


    public boolean isExitUnlocked() {
        return player != null && player.getGold() >= getRequiredGoldToExtract();
    }

    @Override
    public String toString() {
        return "GameState{" +
                "level=" + currentLevelId +
                ", playerPos=(" + player.getX() + "," + player.getY() + ")" +
                ", health=" + player.getHealth() +
                ", lives=" + player.getLives() +
                ", playerGold=" + player.getGold() +
                ", worldGoldRemaining=" + goldRemaining +
                ", gameOver=" + gameOver +
                '}';
    }
}
