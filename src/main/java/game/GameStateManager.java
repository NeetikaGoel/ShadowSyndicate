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
                player.setY(nextR);
                player.setX(nextC);
                if (processEnemyTurn()) {
                    return new ActionResult(false, "DETECTED! You lost a life and returned to the entrance.");
                }
                ActionResult exitResult = checkExit(nextR, nextC);
                if (!"Proceeding...".equals(exitResult.getMessage())) return exitResult;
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
            int pickup = grid.getCell(nextR, nextC).getGold();
            player.setGold(player.getGold() + pickup);
            state.setGoldRemaining(state.getGoldRemaining() - pickup);
            grid.getCell(nextR, nextC).setGold(0);
            grid.setCellType(nextR, nextC, CellType.EMPTY);
        }

        // 4. ENEMY TURN
        if (processEnemyTurn()) {
            return new ActionResult(false, "DETECTED! You lost a life and returned to the entrance.");
        }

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

        int degradation = Math.max(15, enemyStr * 2); 
        w.setEffectiveness(Math.max(0, w.getEffectiveness() - degradation));

        if (enemy instanceof Guard) {
            ((Guard)enemy).setAlive(false);
        } else {
            Thief t = (Thief)enemy;
            int recoveredGold = t.getGold();
            p.setGold(p.getGold() + recoveredGold);
            state.setGoldRemaining(state.getGoldRemaining() - recoveredGold);
            t.setGold(0);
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
            int missingGold = Math.max(0, state.getRequiredGoldToExtract() - state.getPlayer().getGold());
            if (missingGold == 0) {
                state.setGameOver(true);
                return new ActionResult(true, "MISSION ACCOMPLISHED: Ledger Secured!");
            } else {
                return new ActionResult(false, "EXTRACTION LOCKED: Recover " + missingGold + " more gold to reach quota.");
            }
        }
        return new ActionResult(true, "Proceeding...");
    }

    private void handlePlayerDefeat(Object killer) {
        Player p = state.getPlayer();
        p.setLives(p.getLives() - 1);
        if (killer instanceof Thief) {
            Thief t = (Thief)killer;
            int stolenGold = p.getGold();
            t.setGold(t.getGold() + stolenGold);
            state.setGoldRemaining(state.getGoldRemaining() + stolenGold);
            p.setGold(0);
        } 
        p.setX(1); p.setY(1);
        checkGameOver();
    }

    private boolean processEnemyTurn() {
        for (Guard g : state.getGuards()) {
            if (g.isAlive()) {
                g.updatePatrol();
                boolean collided = g.getRow() == state.getPlayer().getY() && g.getCol() == state.getPlayer().getX();
                if (collided || isPlayerDetectedBy(g)) {
                    handlePlayerDefeat(g);
                    refreshGridEntities();
                    return true;
                }
            }
        }
        for (Thief t : state.getThieves()) {
            if (t.isAlive()) {
                boolean collided = t.getRow() == state.getPlayer().getY() && t.getCol() == state.getPlayer().getX();
                if (collided || isPlayerDetectedBy(t)) {
                    handlePlayerDefeat(t);
                    refreshGridEntities();
                    return true;
                }
            }
        }
        refreshGridEntities();
        return false;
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
            if (type == CellType.PLAYER || type == CellType.GUARD || type == CellType.THIEF) {
                if (r == state.getExitRow() && c == state.getExitCol()) {
                    grid.setCellType(r, c, CellType.EXIT);
                } else {
                    grid.setCellType(r, c, CellType.EMPTY);
                }
            }
        }
    }

    for (Guard g : state.getGuards()) if (g.isAlive()) grid.setCellType(g.getRow(), g.getCol(), CellType.GUARD);
    for (Thief t : state.getThieves()) if (t.isAlive()) grid.setCellType(t.getRow(), t.getCol(), CellType.THIEF);
 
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
