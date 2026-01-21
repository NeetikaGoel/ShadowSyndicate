package game;

import entities.*;
import world.*;
import enums.*;
import java.util.*;

public class GameInitializer {

    public static GameState initializeGame(int levelId) {
        // Seeded random for deterministic level generation
        Random deterministicRand = new Random(42);
        GameState state = new GameState();

        // 1. Determine Grid Size based on Level
        int size = GameConfig.GRID_SIZE_L1;
        if (levelId == 2) size = GameConfig.GRID_SIZE_L2;
        else if (levelId == 3) size = GameConfig.GRID_SIZE_L3;

        // 2. Load Level Template
        Level level = LevelManager.createLevel(levelId, size); 
        Grid grid = level.getGrid();
        state.setGrid(grid);
        state.setCurrentLevelId(levelId);

        // 3. Setup Player State
        Player player = new Player();
        player.setX(GameConfig.PLAYER_START_X);
        player.setY(GameConfig.PLAYER_START_Y);
        player.setHealth(100);
        player.setLives(3);
        
        // Weapon durability scales slightly with level
        player.setWeapon(new Weapon("Shadow Blade", 100));
        state.setPlayer(player);

        state.setGuards(level.getGuards());
        state.setThieves(level.getThieves());

        // 4. Determine Exit Point
        setupExit(state, grid, deterministicRand);

        // 5. Populate Economy (Gold)
        // We call setupGold to scatter bars and sum up everything (including Thief gold)
        int totalGoldInLevel = setupGold(state, deterministicRand);
        state.setInitialLevelGold(totalGoldInLevel);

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

        // Count gold held by Thieves (they must be defeated to get this)
        for (Thief t : state.getThieves()) {
            total += t.getGold();
        }
        
        // Scan for gold already placed by LevelManager templates
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.getCell(r, c).getType() == CellType.GOLD) {
                    total += grid.getCell(r, c).getGold();
                }
            }
        }

        // Procedural Gold Scattering: Ensure more gold appears in larger levels
        // We place gold on approximately 8% of the floor space
        int goldNodes = (grid.getRows() * grid.getCols()) / 12; 
        for (int i = 0; i < goldNodes; i++) {
            int r = rand.nextInt(grid.getRows());
            int c = rand.nextInt(grid.getCols());
            
            // Only place on empty floors, not on the player or the exit
            if (grid.isInside(r, c) && grid.getCell(r, c).getType() == CellType.EMPTY) {
                if (!(r == state.getPlayer().getY() && c == state.getPlayer().getX()) &&
                    !(r == state.getExitRow() && c == state.getExitCol())) {
                    
                    grid.setCellType(r, c, CellType.GOLD);
                    grid.getCell(r, c).setGold(25); // Set individual bar value
                    total += 25;
                }
            }
        }
        return total;
    }
}