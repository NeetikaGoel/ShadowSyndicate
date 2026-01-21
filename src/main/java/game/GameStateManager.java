package game;

import entities.*;
import enums.*;
import world.Grid;

public class GameStateManager {
    private GameState state;

    public GameStateManager(GameState state) {
        this.state = state;
        refreshGridEntities();
    }

    public GameState getState() { return state; }

    public ActionResult movePlayer(Direction direction) {
        if (state.isGameOver()) return new ActionResult(false, "SYSTEM OFFLINE: Game Over.");

        Player player = state.getPlayer();
        int dy = (direction == Direction.UP ? -1 : (direction == Direction.DOWN ? 1 : 0));
        int dx = (direction == Direction.LEFT ? -1 : (direction == Direction.RIGHT ? 1 : 0));
        
        int nextR = player.getY() + dy;
        int nextC = player.getX() + dx;

        Grid grid = state.getGrid();
        if (!grid.isInside(nextR, nextC)) return new ActionResult(false, "OUT OF BOUNDS.");
        if (!grid.isWalkable(nextR, nextC)) return new ActionResult(false, "PATH BLOCKED.");

        // 1. COMBAT CHECK
        Guard guard = getGuardAt(nextR, nextC);
        Thief thief = getThiefAt(nextR, nextC);
        
        if (guard != null || thief != null) {
            Object enemy = (guard != null) ? guard : thief;
            boolean detected = isPlayerDetectedBy(enemy);
            ActionResult combatRes = resolveCombat(enemy, detected);
            
            if (combatRes.isSuccess()) {
    // 1. Move player to the dead enemy's spot
    player.setY(nextR);
    player.setX(nextC);
    
    // 2. Clear the grid and redraw immediately 
   
    refreshGridEntities(); 
  
    return combatRes;
} else {
                refreshGridEntities();
                return combatRes;
            }
        }

        // 2. STANDARD MOVEMENT
        player.setY(nextR);
        player.setX(nextC);

        // 3. GOLD COLLECTION
        if (grid.getCell(nextR, nextC).getType() == CellType.GOLD) {
            player.setGold(player.getGold() + grid.getCell(nextR, nextC).getGold());
            grid.setCellType(nextR, nextC, CellType.EMPTY);
        }

        // 4. ENEMY TURN
        processEnemyTurn();

        // 5. EXIT CHECK
        return checkExit(nextR, nextC);
    }

    private ActionResult resolveCombat(Object enemy, boolean ambush) {
        Player p = state.getPlayer();
        Weapon w = p.getWeapon();
        int enemyStr = (enemy instanceof Guard) ? ((Guard)enemy).getStrength() : ((Thief)enemy).getStrength();

        if (ambush) {
            handlePlayerDefeat(enemy);
            return new ActionResult(false, "AMBUSHED! Enemy detected you first. Life lost.");
        }

        if (w == null || w.getEffectiveness() <= 0) {
            handlePlayerDefeat(enemy);
            return new ActionResult(false, "NO WEAPON! You cannot fight unarmed. Life lost.");
        }

        // Degradation logic
        int degradation = Math.max(15, enemyStr * 2); // Increased for visibility on bar
        w.setEffectiveness(Math.max(0, w.getEffectiveness() - degradation));

        if (enemy instanceof Guard) {
            ((Guard)enemy).setAlive(false);
        } else {
            Thief t = (Thief)enemy;
            p.setGold(p.getGold() + t.getGold()); 
            t.setAlive(false);
        }

        if (w.getEffectiveness() <= 0) {
            p.setWeapon(null);
            return new ActionResult(true, "COMBAT SUCCESS: Enemy neutralized, but WEAPON DESTROYED!");
        }

        return new ActionResult(true, "COMBAT SUCCESS: Enemy neutralized. Weapon Integrity: " + w.getEffectiveness() + "%");
    }

    private ActionResult checkExit(int r, int c) {
        if (r == state.getExitRow() && c == state.getExitCol()) {
            int playerGold = state.getPlayer().getGold();
            // Calculate 80% threshold
            int totalAvailable = state.getInitialLevelGold();
            int requiredGold = (int) (totalAvailable * 0.8);
            
            if (playerGold >= requiredGold) {
                state.setGameOver(true);
                return new ActionResult(true, "MISSION ACCOMPLISHED: Ledger Secured!");
            } else {
                return new ActionResult(false, "LOCKED: You need " + (requiredGold - playerGold) + " more gold (80% quota)!");
            }
        }
        return new ActionResult(true, "Proceeding...");
    }

    // ... (Keep handlePlayerDefeat, processEnemyTurn, isPlayerDetectedBy, refreshGridEntities as they were)
    private void handlePlayerDefeat(Object killer) {
        Player p = state.getPlayer();
        p.setLives(p.getLives() - 1);
        if (killer instanceof Thief) {
            Thief t = (Thief)killer;
            t.setGold(t.getGold() + p.getGold()); 
            p.setGold(0);
        } 
        p.setX(1); p.setY(1);
        checkGameOver();
    }

    private void processEnemyTurn() {
        for (Guard g : state.getGuards()) {
            if (g.isAlive()) {
                g.updatePatrol();
                if (isPlayerDetectedBy(g)) { handlePlayerDefeat(g); return; }
            }
        }
        for (Thief t : state.getThieves()) {
            if (t.isAlive()) {
                if (isPlayerDetectedBy(t)) { handlePlayerDefeat(t); return; }
            }
        }
        refreshGridEntities();
    }

    private boolean isPlayerDetectedBy(Object e) {
        int r, c, range; Direction d;
        if (e instanceof Guard) { 
            Guard g = (Guard)e; r = g.getRow(); c = g.getCol(); range = g.getVisionRange(); d = g.getDirection(); 
        } else { 
            Thief t = (Thief)e; r = t.getRow(); c = t.getCol(); range = t.getVisionRange(); d = t.getDirection(); 
        }
        int dy = (d == Direction.UP ? -1 : (d == Direction.DOWN ? 1 : 0));
        int dx = (d == Direction.LEFT ? -1 : (d == Direction.RIGHT ? 1 : 0));
        Grid grid = state.getGrid();
        for (int i = 1; i <= range; i++) {
            int checkR = r + (dy * i);
            int checkC = c + (dx * i);
            if (!grid.isInside(checkR, checkC)) break;
            if (grid.getCell(checkR, checkC).getType() == CellType.WALL) break;
            if (checkR == state.getPlayer().getY() && checkC == state.getPlayer().getX()) return true;
        }
        return false;
    }

    public void refreshGridEntities() {
    Grid grid = state.getGrid();
    for (int r = 0; r < grid.getRows(); r++) {
        for (int c = 0; c < grid.getCols(); c++) {
            CellType type = grid.getCell(r, c).getType();
            // Clear any cell that contains a dynamic entity
            if (type == CellType.PLAYER || type == CellType.GUARD || type == CellType.THIEF) {
                if (r == state.getExitRow() && c == state.getExitCol()) {
                    grid.setCellType(r, c, CellType.EXIT);
                } else {
                    grid.setCellType(r, c, CellType.EMPTY);
                }
            }
        }
    }
    // Re-draw current positions
    for (Guard g : state.getGuards()) if (g.isAlive()) grid.setCellType(g.getRow(), g.getCol(), CellType.GUARD);
    for (Thief t : state.getThieves()) if (t.isAlive()) grid.setCellType(t.getRow(), t.getCol(), CellType.THIEF);
    
    // Set player last so they always appear on top
    grid.setCellType(state.getPlayer().getY(), state.getPlayer().getX(), CellType.PLAYER);
}

    private void checkGameOver() {
        if (state.getPlayer().getLives() <= 0) state.setGameOver(true);
    }

    private Guard getGuardAt(int r, int c) {
        for (Guard g : state.getGuards()) if (g.isAlive() && g.getRow() == r && g.getCol() == c) return g;
        return null;
    }

    private Thief getThiefAt(int r, int c) {
        for (Thief t : state.getThieves()) if (t.isAlive() && t.getRow() == r && t.getCol() == c) return t;
        return null;
    }
}