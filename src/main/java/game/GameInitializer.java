package game;

import entities.Cell;
import entities.Guard;
import entities.Laser;
import entities.Player;
import entities.SecurityCamera;
import entities.Thief;
import enums.CellType;
import enums.ItemType;
import world.Grid;
import world.LevelDefinition;

/** Builds a fresh GameState from a level definition and the player's purchased upgrades. */
public final class GameInitializer {
    private GameInitializer() { }

    public static GameState initializeGame(int levelId) { return initializeGame(levelId, new PlayerProfile()); }

    public static GameState initializeGame(int levelId, PlayerProfile profile) {
        LevelDefinition level = LevelManager.get(levelId);
        GameState state = new GameState();
        state.setCurrentLevelId(levelId);
        Grid grid = new Grid(level.rows(), level.cols());
        state.setGrid(grid);
        int gold = 0;
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                read(level.map[r].charAt(c), grid.getCell(r, c), state);
                gold += grid.getCell(r, c).getGold();
            }
        }
        state.setInitialLevelGold(gold);

        for (Guard guard : level.guards) state.getGuards().add(new Guard(guard));
        for (Thief rival : level.rivals) state.getThieves().add(new Thief(rival));
        for (SecurityCamera camera : level.cameras) state.getCameras().add(new SecurityCamera(camera));
        for (Laser laser : level.lasers) state.getLasers().add(new Laser(laser));

        Player player = state.getPlayer();
        player.moveTo(state.getStartRow(), state.getStartCol());
        player.setLives(GameConfig.BASE_LIVES + profile.upgradeLevel(Upgrade.SPARE_HEART));
        player.setSmokes(level.smokes + profile.upgradeLevel(Upgrade.SMOKE_POUCH));
        player.setLures(level.lures + profile.upgradeLevel(Upgrade.LURE_PURSE));
        player.setDashes(level.dashes + profile.upgradeLevel(Upgrade.DASH_BOOTS));
        player.setBladeDiscount(10 * profile.upgradeLevel(Upgrade.TEMPERED_BLADE));
        state.setRewindsLeft(GameConfig.BASE_REWINDS + profile.upgradeLevel(Upgrade.HOURGLASS));
        return state;
    }

    private static void read(char symbol, Cell cell, GameState state) {
        switch (symbol) {
            case '#': cell.setType(CellType.WALL); break;
            case 'X': cell.setType(CellType.CRATE); break;
            case 'D': cell.setType(CellType.DOOR); break;
            case '~': cell.setType(CellType.SHADOW); break;
            case 'T': cell.setType(CellType.TERMINAL); break;
            case 'S':
                cell.setType(CellType.START);
                state.setStart(cell.getRow(), cell.getCol());
                break;
            case 'E':
                cell.setType(CellType.EXIT);
                state.setExit(cell.getRow(), cell.getCol());
                break;
            case '$':
                cell.setItem(ItemType.GOLD);
                cell.setGold(GameConfig.GOLD_PILE);
                break;
            case 'G':
                cell.setItem(ItemType.IDOL);
                cell.setGold(GameConfig.IDOL_VALUE);
                break;
            case 'L': cell.setItem(ItemType.LEDGER); break;
            case 'K': cell.setItem(ItemType.KEYCARD); break;
            case 's': cell.setItem(ItemType.SMOKE); break;
            case 'c': cell.setItem(ItemType.LURE); break;
            case 'w': cell.setItem(ItemType.WHETSTONE); break;
            case '.': break;
            default: throw new IllegalArgumentException("Unknown map symbol '" + symbol + "'");
        }
    }
}
