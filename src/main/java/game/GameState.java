package game;

import entities.Guard;
import entities.Laser;
import entities.Player;
import entities.SecurityCamera;
import entities.SmokeCloud;
import entities.Thief;
import world.Grid;
import java.util.ArrayList;
import java.util.List;

/** Single source of truth for a heist in progress. Plain data, so it can be copied and saved as JSON. */
public class GameState {
    private int currentLevelId;
    private Grid grid;
    private Player player = new Player();
    private final List<Guard> guards = new ArrayList<>();
    private final List<Thief> thieves = new ArrayList<>();
    private final List<SecurityCamera> cameras = new ArrayList<>();
    private final List<Laser> lasers = new ArrayList<>();
    private final List<SmokeCloud> smoke = new ArrayList<>();

    private int startRow;
    private int startCol;
    private int exitRow;
    private int exitCol;
    private int initialLevelGold;
    private int turn;
    private int alarmTurns;
    private int timesSpotted;
    private int timesCaught;
    private int takedowns;
    private int rewindsLeft;
    private int rewindsUsed;
    private int gadgetsUsed;
    private int captainsDown;
    private int rivalLoot;
    private boolean ledgerFound;
    private boolean gameOver;
    private boolean won;

    public GameState() { }

    public GameState(GameState other) {
        currentLevelId = other.currentLevelId;
        grid = new Grid(other.grid);
        player = new Player(other.player);
        for (Guard guard : other.guards) guards.add(new Guard(guard));
        for (Thief thief : other.thieves) thieves.add(new Thief(thief));
        for (SecurityCamera camera : other.cameras) cameras.add(new SecurityCamera(camera));
        for (Laser laser : other.lasers) lasers.add(new Laser(laser));
        for (SmokeCloud cloud : other.smoke) smoke.add(new SmokeCloud(cloud));
        startRow = other.startRow;
        startCol = other.startCol;
        exitRow = other.exitRow;
        exitCol = other.exitCol;
        initialLevelGold = other.initialLevelGold;
        turn = other.turn;
        alarmTurns = other.alarmTurns;
        timesSpotted = other.timesSpotted;
        timesCaught = other.timesCaught;
        takedowns = other.takedowns;
        rewindsLeft = other.rewindsLeft;
        rewindsUsed = other.rewindsUsed;
        gadgetsUsed = other.gadgetsUsed;
        captainsDown = other.captainsDown;
        rivalLoot = other.rivalLoot;
        ledgerFound = other.ledgerFound;
        gameOver = other.gameOver;
        won = other.won;
    }

    public int getCurrentLevelId() { return currentLevelId; }
    public void setCurrentLevelId(int currentLevelId) { this.currentLevelId = currentLevelId; }
    public Grid getGrid() { return grid; }
    public void setGrid(Grid grid) { this.grid = grid; }
    public Player getPlayer() { return player; }
    public List<Guard> getGuards() { return guards; }
    public List<Thief> getThieves() { return thieves; }
    public List<SecurityCamera> getCameras() { return cameras; }
    public List<Laser> getLasers() { return lasers; }
    public List<SmokeCloud> getSmoke() { return smoke; }

    public int getStartRow() { return startRow; }
    public int getStartCol() { return startCol; }
    public void setStart(int row, int col) { startRow = row; startCol = col; }
    public int getExitRow() { return exitRow; }
    public int getExitCol() { return exitCol; }
    public void setExit(int row, int col) { exitRow = row; exitCol = col; }

    public int getInitialLevelGold() { return initialLevelGold; }
    public void setInitialLevelGold(int initialLevelGold) { this.initialLevelGold = Math.max(0, initialLevelGold); }
    public int getRequiredGoldToExtract() {
        return (initialLevelGold * GameConfig.EXTRACTION_GOLD_PERCENT + 99) / 100;
    }
    public boolean isExitUnlocked() { return player.getGold() >= getRequiredGoldToExtract(); }

    public int getTurn() { return turn; }
    public void setTurn(int turn) { this.turn = turn; }
    public int getAlarmTurns() { return alarmTurns; }
    public void setAlarmTurns(int alarmTurns) { this.alarmTurns = Math.max(0, alarmTurns); }
    public int getTimesSpotted() { return timesSpotted; }
    public void addSpotted() { timesSpotted++; }
    public int getTimesCaught() { return timesCaught; }
    public void addCaught() { timesCaught++; }
    public int getTakedowns() { return takedowns; }
    public void addTakedown() { takedowns++; }
    public int getRewindsLeft() { return rewindsLeft; }
    public void setRewindsLeft(int rewindsLeft) { this.rewindsLeft = Math.max(0, rewindsLeft); }
    public int getRewindsUsed() { return rewindsUsed; }
    public void setRewindsUsed(int rewindsUsed) { this.rewindsUsed = rewindsUsed; }
    public int getGadgetsUsed() { return gadgetsUsed; }
    public void addGadget() { gadgetsUsed++; }
    public int getCaptainsDown() { return captainsDown; }
    public void addCaptainDown() { captainsDown++; }
    /** Gold taken back from rivals in this heist. */
    public int getRivalLoot() { return rivalLoot; }
    public void addRivalLoot(int gold) { rivalLoot += gold; }
    public boolean isLedgerFound() { return ledgerFound; }
    public void setLedgerFound(boolean ledgerFound) { this.ledgerFound = ledgerFound; }
    public boolean isGameOver() { return gameOver; }
    public void setGameOver(boolean gameOver) { this.gameOver = gameOver; }
    public boolean isWon() { return won; }
    public void setWon(boolean won) { this.won = won; }

    public boolean isGhostRun() { return timesSpotted == 0 && timesCaught == 0; }

    public boolean isSmoke(int row, int col) {
        for (SmokeCloud cloud : smoke) if (cloud.covers(row, col)) return true;
        return false;
    }

    public boolean isLaserActive(int row, int col) {
        for (Laser laser : lasers) if (laser.covers(row, col) && laser.isActiveAt(turn)) return true;
        return false;
    }

    public Guard guardAt(int row, int col) {
        for (Guard g : guards) if (g.isAlive() && g.getRow() == row && g.getCol() == col) return g;
        return null;
    }

    public Thief thiefAt(int row, int col) {
        for (Thief t : thieves) if (t.isAlive() && t.getRow() == row && t.getCol() == col) return t;
        return null;
    }

    @Override
    public String toString() {
        return "GameState{level=" + currentLevelId + ", turn=" + turn + ", player=" + player + ", gameOver=" + gameOver + '}';
    }
}
