package world;

import entities.Guard;
import entities.Thief;
import java.util.List;

public class Level {
    private final int levelId;
    private final Grid grid;
    private final List<Guard> guards;
    private final List<Thief> thieves;
    private final int weaponGoldThreshold; 

    public Level(int levelId, Grid grid, List<Guard> guards, List<Thief> thieves, int weaponGoldThreshold) {
        this.levelId = levelId;
        this.grid = grid;
        this.guards = guards;
        this.thieves = thieves;
        this.weaponGoldThreshold = weaponGoldThreshold;
    }

    public int getLevelId() { return levelId; }
    public Grid getGrid() { return grid; }
    public List<Guard> getGuards() { return guards; }
    public List<Thief> getThieves() { return thieves; }
    public int getWeaponGoldThreshold() { return weaponGoldThreshold; }
}