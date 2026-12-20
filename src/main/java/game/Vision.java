package game;

import entities.Guard;
import entities.SecurityCamera;
import enums.CellType;
import enums.Direction;
import enums.GuardMode;
import world.Grid;
import java.util.ArrayList;
import java.util.List;

/**
 * The one definition of "can see". Both the rules and the on-screen threat tiles use it,
 * so a tile that looks safe is safe.
 */
public final class Vision {
    public static final int SAFE = 0;
    public static final int CAMERA = 1;
    public static final int SPOT = 2;
    public static final int CATCH = 3;

    /** A seen tile and how many rows or columns away it is. */
    public static final class Tile {
        public final int row;
        public final int col;
        public final int depth;

        Tile(int row, int col, int depth) {
            this.row = row;
            this.col = col;
            this.depth = depth;
        }
    }

    private Vision() { }

    /** Cone tiles: one wide next to the viewer, widening by one on each side every two tiles. */
    public static List<Tile> cone(GameState state, int row, int col, Direction facing, int range, int shadowDepth) {
        List<Tile> tiles = new ArrayList<>();
        if (state.isSmoke(row, col)) return tiles;
        Grid grid = state.getGrid();
        for (int depth = 1; depth <= range; depth++) {
            for (int side = -(depth / 2); side <= depth / 2; side++) {
                int r = row + facing.dr * depth + facing.dc * side;
                int c = col + facing.dc * depth + facing.dr * side;
                if (grid.blocksSight(r, c) || state.isSmoke(r, c)) continue;
                if (depth > shadowDepth && grid.typeAt(r, c) == CellType.SHADOW) continue;
                if (isClear(state, row, col, facing, depth, side)) tiles.add(new Tile(r, c, depth));
            }
        }
        return tiles;
    }

    /** When the sight line passes between two tiles, either one can block it. Cover favors the player. */
    private static boolean isClear(GameState state, int row, int col, Direction facing, int depth, int side) {
        for (int step = 1; step < depth; step++) {
            double lateral = (double) side * step / depth;
            if (blocks(state, row, col, facing, step, (int) Math.ceil(lateral - 0.5))
                    || blocks(state, row, col, facing, step, (int) Math.floor(lateral + 0.5))) return false;
        }
        return true;
    }

    private static boolean blocks(GameState state, int row, int col, Direction facing, int step, int side) {
        int r = row + facing.dr * step + facing.dc * side;
        int c = col + facing.dc * step + facing.dr * side;
        return state.getGrid().blocksSight(r, c) || state.isSmoke(r, c);
    }

    public static List<Tile> of(GameState state, Guard guard) {
        int shadowDepth = guard.getMode() == GuardMode.CHASE ? guard.getVisionRange()
                : guard.getMode() == GuardMode.SEARCH ? GameConfig.SEARCH_SHADOW_DEPTH : 1;
        return cone(state, guard.getRow(), guard.getCol(), guard.getDirection(), guard.getVisionRange(), shadowDepth);
    }

    public static List<Tile> of(GameState state, SecurityCamera camera) {
        return cone(state, camera.getRow(), camera.getCol(), camera.directionAt(state.getTurn()), camera.getRange(), 1);
    }

    /** How far away a guard sees a tile, or 0 when it does not. */
    public static int depthSeen(GameState state, Guard guard, int row, int col) {
        for (Tile tile : of(state, guard)) if (tile.row == row && tile.col == col) return tile.depth;
        return 0;
    }

    /** Highest threat on every tile right now. */
    public static int[][] threatMap(GameState state) {
        Grid grid = state.getGrid();
        int[][] threat = new int[grid.getRows()][grid.getCols()];
        for (SecurityCamera camera : state.getCameras()) {
            if (camera.isDisabled()) continue;
            for (Tile tile : of(state, camera)) threat[tile.row][tile.col] = CAMERA;
        }
        for (Guard guard : state.getGuards()) {
            if (!guard.isAlive()) continue;
            for (Tile tile : of(state, guard)) {
                int level = tile.depth <= GameConfig.CATCH_RANGE ? CATCH : SPOT;
                threat[tile.row][tile.col] = Math.max(threat[tile.row][tile.col], level);
            }
        }
        return threat;
    }
}
