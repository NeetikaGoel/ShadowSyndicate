package world;

import entities.Guard;
import entities.Laser;
import entities.SecurityCamera;
import entities.Thief;
import enums.Direction;
import enums.Feature;
import enums.GuardType;
import game.Dare;
import java.util.ArrayList;
import java.util.List;

/**
 * An authored level. Map symbols:
 * # wall, X crate, D locked door, ~ shadow, T terminal, S start, E exit, . floor,
 * $ gold, G idol, L ledger page, K keycard, s smoke bomb, c lure coin, w whetstone.
 */
public final class LevelDefinition {
    public enum Theme { STREET, MANSION, MUSEUM, FOUNDRY, VAULT }

    public final int id;
    public final String name;
    public final Theme theme;
    public final String[] map;
    public final List<Guard> guards = new ArrayList<>();
    public final List<Thief> rivals = new ArrayList<>();
    public final List<SecurityCamera> cameras = new ArrayList<>();
    public final List<Laser> lasers = new ArrayList<>();
    public String briefing = "";
    public String[] tips = {};
    /** What this heist introduces, shown as animated cards in the briefing. */
    public Feature[] debuts = {};
    public Dare dare = Dare.EVERY_COIN;
    /** Difficulty from 1 to 5. */
    public int heat = 1;
    public int par;
    public int smokes;
    public int lures;
    public int dashes;

    public LevelDefinition(int id, String name, Theme theme, String... map) {
        this.id = id;
        this.name = name;
        this.theme = theme;
        this.map = map;
    }

    public int rows() { return map.length; }
    public int cols() { return map[0].length(); }

    public LevelDefinition story(String briefing, String... tips) {
        this.briefing = briefing;
        this.tips = tips;
        return this;
    }

    public LevelDefinition debut(Feature... debuts) {
        this.debuts = debuts;
        return this;
    }

    public LevelDefinition stakes(int heat, Dare dare) {
        this.heat = heat;
        this.dare = dare;
        return this;
    }

    public LevelDefinition par(int turns) {
        this.par = turns;
        return this;
    }

    public LevelDefinition loadout(int smokes, int lures, int dashes) {
        this.smokes = smokes;
        this.lures = lures;
        this.dashes = dashes;
        return this;
    }

    /** Waypoints are row, column pairs joined by straight walks. The guard turns around at the end. */
    public LevelDefinition patrol(int... waypoints) { return route(GuardType.WATCHMAN, false, waypoints); }
    public LevelDefinition circuit(int... waypoints) { return route(GuardType.WATCHMAN, true, waypoints); }
    public LevelDefinition captain(int... waypoints) { return route(GuardType.CAPTAIN, false, waypoints); }

    private LevelDefinition route(GuardType type, boolean loop, int... waypoints) {
        int[][] path = new int[waypoints.length / 2][];
        for (int i = 0; i < path.length; i++) path[i] = new int[]{waypoints[i * 2], waypoints[i * 2 + 1]};
        guards.add(new Guard(type, loop, path));
        return this;
    }

    public LevelDefinition sentry(int row, int col, int dwell, Direction... facings) {
        guards.add(new Guard(row, col, dwell, facings));
        return this;
    }

    public LevelDefinition rival(int row, int col) {
        rivals.add(new Thief(row, col));
        return this;
    }

    /** Group 1 devices shut down when any terminal is hacked; group 0 never does. */
    public LevelDefinition camera(int row, int col, int range, int dwell, int group, Direction... facings) {
        cameras.add(new SecurityCamera(row, col, range, dwell, group, facings));
        return this;
    }

    public LevelDefinition laser(int row, int col, int length, boolean horizontal, int group) {
        lasers.add(new Laser(row, col, length, horizontal, 1, 0, 0, group));
        return this;
    }

    public LevelDefinition pulse(int row, int col, int length, boolean horizontal, int on, int off, int phase, int group) {
        lasers.add(new Laser(row, col, length, horizontal, on, off, phase, group));
        return this;
    }
}
