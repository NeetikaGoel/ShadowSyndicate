package game;

import entities.*;
import world.*;
import enums.*;
import java.util.*;

public class GameInitializer {

    public static GameState initializeGame(int levelId) {
        Random deterministicRand = new Random(42042L + levelId * 971L);
        GameState state = new GameState();

        int size = GameConfig.GRID_SIZE_L1;
        if (levelId == 2) size = GameConfig.GRID_SIZE_L2;
        else if (levelId == 3) size = GameConfig.GRID_SIZE_L3;

        Level level = LevelManager.createLevel(levelId, size); 
        Grid grid = level.getGrid();
        state.setLevel(level);
        state.setGrid(grid);
        state.setCurrentLevelId(levelId);

        Player player = new Player();
        player.setX(GameConfig.PLAYER_START_X);
        player.setY(GameConfig.PLAYER_START_Y);
        player.setHealth(100);
        player.setLives(3);

        player.setWeapon(new Weapon("Shadow Blade", 100));
        state.setPlayer(player);

        state.setGuards(level.getGuards());
        state.setThieves(level.getThieves());

        setupExit(state, grid, deterministicRand);

        int totalGoldInLevel = setupGold(state, deterministicRand);
        state.setInitialLevelGold(totalGoldInLevel);
        state.setGoldRemaining(totalGoldInLevel);

        return state;
    }

    private static void setupExit(GameState state, Grid grid, Random rand) {
        boolean exitExists = false;
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.getCell(r, c).getType() == CellType.EXIT) {
                    state.setExitRow(r);
                    state.setExitCol(c);
                    exitExists = true;
                }
            }
        }

        if (!exitExists) {
            int exitRow, exitCol;
            do {
                exitRow = (int)(grid.getRows() * 0.7) + rand.nextInt((int)(grid.getRows() * 0.2));
                exitCol = (int)(grid.getCols() * 0.7) + rand.nextInt((int)(grid.getCols() * 0.2));
            } while (!grid.isInside(exitRow, exitCol) || grid.getCell(exitRow, exitCol).getType() == CellType.WALL);
            
            grid.setCellType(exitRow, exitCol, CellType.EXIT);
            state.setExitRow(exitRow);
            state.setExitCol(exitCol);
        }
    }

    private static int setupGold(GameState state, Random rand) {
        int total = 0;
        Grid grid = state.getGrid();

       
        for (Thief t : state.getThieves()) {
            total += t.getGold();
        }
        
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.getCell(r, c).getType() == CellType.GOLD) {
                    total += grid.getCell(r, c).getGold();
                }
            }
        }
        
        int goldNodes = Math.max(8, (grid.getRows() * grid.getCols()) / 12);
        List<Cell> candidates = new ArrayList<>();
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.getCell(r, c).getType() != CellType.EMPTY) continue;
                if (r == state.getPlayer().getY() && c == state.getPlayer().getX()) continue;
                if (r == state.getExitRow() && c == state.getExitCol()) continue;
                if (isOccupiedByEnemy(state, r, c)) continue;
                candidates.add(grid.getCell(r, c));
            }
        }
        Collections.shuffle(candidates, rand);
        int placed = Math.min(goldNodes, candidates.size());
        for (int i = 0; i < placed; i++) {
            Cell cell = candidates.get(i);
            grid.setCellType(cell.getRow(), cell.getCol(), CellType.GOLD);
            cell.setGold(25);
            total += 25;
        }
        return total;
    }

    private static boolean isOccupiedByEnemy(GameState state, int row, int col) {
        for (Guard guard : state.getGuards()) {
            if (guard.isAlive() && (guard.getRow() == row && guard.getCol() == col || guard.isOnPatrolLane(row, col))) return true;
        }
        for (Thief thief : state.getThieves()) {
            if (thief.isAlive() && thief.getRow() == row && thief.getCol() == col) return true;
        }
        return false;
    }
}
