package game;

import entities.Cell;
import entities.Guard;
import entities.Laser;
import entities.Player;
import entities.SecurityCamera;
import entities.SmokeCloud;
import entities.Thief;
import enums.CellType;
import enums.Direction;
import enums.GuardMode;
import enums.GuardType;
import enums.ItemType;
import game.GameEvent.Type;
import world.Grid;
import world.Pathfinder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** The only class that changes a GameState during play. Every action is one deterministic transaction. */
public class GameStateManager {
    private static final int HISTORY_LIMIT = 120;

    private final Deque<GameState> history = new ArrayDeque<>();
    private List<GameEvent> events = new ArrayList<>();
    private GameState state;
    private GameState before;

    public GameStateManager(GameState state) { this.state = state; }

    public GameState getState() { return state; }
    public boolean canRewind() { return state.getRewindsLeft() > 0 && !history.isEmpty() && !state.isWon(); }

    // ---- player actions -------------------------------------------------

    public ActionResult movePlayer(Direction direction) {
        if (!begin()) return refused();
        Player player = state.getPlayer();
        int r = player.getY() + direction.dr;
        int c = player.getX() + direction.dc;
        Grid grid = state.getGrid();
        player.setFacing(direction);

        if (grid.typeAt(r, c) == CellType.DOOR) {
            if (player.getKeys() == 0) return refuse(Type.DOOR_LOCKED, r, c);
            remember();
            player.setKeys(player.getKeys() - 1);
            grid.getCell(r, c).setType(CellType.DOOR_OPEN);
            emit(Type.DOOR_OPENED, r, c, 0);
            return endTurn();
        }
        if (!grid.isWalkable(r, c)) return refuse(Type.BLOCKED, r, c);

        Guard guard = state.guardAt(r, c);
        if (guard != null && !player.getWeapon().isUsable()) return refuse(Type.NO_BLADE, r, c);

        remember();
        if (guard != null) takeDown(guard);
        robRival(r, c);
        player.moveTo(r, c);
        emit(Type.STEP, r, c, 0);
        collect(r, c);
        return endTurn();
    }

    public ActionResult waitTurn() {
        if (!begin()) return refused();
        remember();
        emit(Type.WAIT, state.getPlayer().getY(), state.getPlayer().getX(), 0);
        return endTurn();
    }

    /** Crosses two tiles in one turn. Nothing can see or trip on the middle tile. */
    public ActionResult dash(Direction direction) {
        if (!begin()) return refused();
        Player player = state.getPlayer();
        int midR = player.getY() + direction.dr;
        int midC = player.getX() + direction.dc;
        int r = midR + direction.dr;
        int c = midC + direction.dc;
        player.setFacing(direction);
        if (player.getDashes() == 0) return refuse(Type.NOTHING_LEFT, player.getY(), player.getX());
        if (!canDash(direction)) return refuse(Type.BLOCKED, midR, midC);
        remember();
        player.setDashes(player.getDashes() - 1);
        state.addGadget();
        emit(Type.DASH, r, c, 0);
        robRival(midR, midC);
        collect(midR, midC);
        robRival(r, c);
        player.moveTo(r, c);
        collect(r, c);
        return endTurn();
    }

    public boolean canDash(Direction direction) {
        Player player = state.getPlayer();
        int midR = player.getY() + direction.dr;
        int midC = player.getX() + direction.dc;
        int r = midR + direction.dr;
        int c = midC + direction.dc;
        return state.getGrid().isWalkable(midR, midC) && state.getGrid().isWalkable(r, c)
                && state.guardAt(midR, midC) == null && state.guardAt(r, c) == null;
    }

    /** Where a lure thrown in a direction would land, or null when a wall is in the way. */
    public int[] lureLanding(Direction direction) {
        int r = state.getPlayer().getY();
        int c = state.getPlayer().getX();
        int flown = 0;
        while (flown < GameConfig.LURE_THROW_RANGE && state.getGrid().isWalkable(r + direction.dr, c + direction.dc)) {
            r += direction.dr;
            c += direction.dc;
            flown++;
        }
        return flown == 0 ? null : new int[]{r, c};
    }

    public ActionResult throwLure(Direction direction) {
        if (!begin()) return refused();
        Player player = state.getPlayer();
        player.setFacing(direction);
        if (player.getLures() == 0) return refuse(Type.NOTHING_LEFT, player.getY(), player.getX());
        int[] landing = lureLanding(direction);
        if (landing == null) return refuse(Type.BLOCKED, player.getY() + direction.dr, player.getX() + direction.dc);
        remember();
        player.setLures(player.getLures() - 1);
        state.addGadget();
        emit(Type.LURE, landing[0], landing[1], 0);
        int[][] heard = Pathfinder.distances(state.getGrid(), landing[0], landing[1], null);
        for (int i = 0; i < state.getGuards().size(); i++) {
            Guard guard = state.getGuards().get(i);
            int distance = heard[guard.getRow()][guard.getCol()];
            if (!guard.isAlive() || guard.getMode() == GuardMode.CHASE) continue;
            if (distance < 0 || distance > GameConfig.LURE_HEARING_RANGE) continue;
            if (guard.isFooled()) {
                emit(Type.SAW_THROUGH, guard.getRow(), guard.getCol(), i);
                continue;
            }
            guard.setFooled(guard.getType() == GuardType.CAPTAIN);
            guard.investigate(landing[0], landing[1]);
            emit(Type.HEARD, guard.getRow(), guard.getCol(), i);
        }
        return endTurn();
    }

    public ActionResult dropSmoke() {
        if (!begin()) return refused();
        Player player = state.getPlayer();
        if (player.getSmokes() == 0) return refuse(Type.NOTHING_LEFT, player.getY(), player.getX());
        remember();
        player.setSmokes(player.getSmokes() - 1);
        state.addGadget();
        state.getSmoke().add(new SmokeCloud(player.getY(), player.getX(), GameConfig.SMOKE_TURNS));
        emit(Type.SMOKE, player.getY(), player.getX(), 0);
        return endTurn();
    }

    /** Undoes the last turn, even a fatal one. */
    public ActionResult rewind() {
        events = new ArrayList<>();
        if (!canRewind()) return refuse(Type.NOTHING_LEFT, state.getPlayer().getY(), state.getPlayer().getX());
        int left = state.getRewindsLeft() - 1;
        int used = state.getRewindsUsed() + 1;
        state = history.pop();
        state.setRewindsLeft(left);
        state.setRewindsUsed(used);
        emit(Type.REWIND, state.getPlayer().getY(), state.getPlayer().getX(), left);
        return new ActionResult(true, events);
    }

    /** The threat map after the enemies' next move, assuming the player stays put. */
    public static int[][] forecast(GameState current) {
        GameStateManager future = new GameStateManager(new GameState(current));
        future.advanceWorld();
        return Vision.threatMap(future.state);
    }

    // ---- turn structure -------------------------------------------------

    private boolean begin() {
        events = new ArrayList<>();
        before = new GameState(state);
        return !state.isGameOver();
    }

    private ActionResult refused() { return new ActionResult(false, events); }

    private ActionResult refuse(Type type, int r, int c) {
        emit(type, r, c, 0);
        return new ActionResult(false, events);
    }

    private void remember() {
        history.push(before);
        if (history.size() > HISTORY_LIMIT) history.removeLast();
    }

    private ActionResult endTurn() {
        Player player = state.getPlayer();
        if (player.getY() == state.getExitRow() && player.getX() == state.getExitCol()) {
            if (state.isExitUnlocked()) {
                state.setTurn(state.getTurn() + 1);
                state.setGameOver(true);
                state.setWon(true);
                emit(Type.WIN, player.getY(), player.getX(), player.getGold());
                return new ActionResult(true, events);
            }
            emit(Type.EXIT_LOCKED, player.getY(), player.getX(), state.getRequiredGoldToExtract() - player.getGold());
        }
        // Stepping into a visible cone counts even if the guard is about to turn away.
        if (!detect(true)) {
            checkLasers();
            advanceWorld();
            if (!detect(false)) checkLasers();
        }
        return new ActionResult(true, events);
    }

    private void advanceWorld() {
        state.setTurn(state.getTurn() + 1);
        state.setAlarmTurns(state.getAlarmTurns() - 1);
        for (Guard guard : state.getGuards()) if (guard.isAlive()) moveGuard(guard);
        discoverBodies();
        noticeThefts();
        if (state.getTurn() % 2 == 0) {
            for (Thief thief : state.getThieves()) if (thief.isAlive()) moveRival(thief);
        }
        state.getSmoke().removeIf(cloud -> cloud.tick() <= 0);
    }

    // ---- pickups and combat ---------------------------------------------

    private void collect(int r, int c) {
        Player player = state.getPlayer();
        Cell cell = state.getGrid().getCell(r, c);
        boolean hadQuota = state.isExitUnlocked();
        switch (cell.getItem()) {
            case GOLD:
            case IDOL:
                player.setGold(player.getGold() + cell.getGold());
                emit(cell.getItem() == ItemType.GOLD ? Type.GOLD : Type.IDOL, r, c, cell.getGold());
                cell.setGold(0);
                cell.setRobbed(true);
                break;
            case LEDGER:
                state.setLedgerFound(true);
                emit(Type.LEDGER, r, c, 0);
                break;
            case KEYCARD:
                player.setKeys(player.getKeys() + 1);
                emit(Type.KEYCARD, r, c, 0);
                break;
            case SMOKE:
                player.setSmokes(player.getSmokes() + 1);
                emit(Type.PICKUP, r, c, ItemType.SMOKE.ordinal());
                break;
            case LURE:
                player.setLures(player.getLures() + 1);
                emit(Type.PICKUP, r, c, ItemType.LURE.ordinal());
                break;
            case WHETSTONE:
                player.getWeapon().setEffectiveness(player.getWeapon().getEffectiveness() + GameConfig.WHETSTONE_REPAIR);
                emit(Type.PICKUP, r, c, ItemType.WHETSTONE.ordinal());
                break;
            default:
                break;
        }
        cell.setItem(ItemType.NONE);
        announceQuota(hadQuota);
        if (cell.getType() == CellType.TERMINAL) hack(r, c);
    }

    private void announceQuota(boolean hadQuota) {
        if (!hadQuota && state.isExitUnlocked()) emit(Type.QUOTA_MET, state.getExitRow(), state.getExitCol(), 0);
    }

    /** Shuts down every laser and camera wired to the terminal network. Group 0 is on its own circuit. */
    private void hack(int r, int c) {
        boolean changed = false;
        for (Laser laser : state.getLasers()) {
            if (laser.getGroup() > 0 && !laser.isDisabled()) {
                laser.setDisabled(true);
                changed = true;
            }
        }
        for (SecurityCamera camera : state.getCameras()) {
            if (camera.getGroup() > 0 && !camera.isDisabled()) {
                camera.setDisabled(true);
                changed = true;
            }
        }
        if (changed) emit(Type.TERMINAL, r, c, 0);
    }

    private void takeDown(Guard guard) {
        Player player = state.getPlayer();
        int cost = takedownCost(guard);
        player.getWeapon().setEffectiveness(player.getWeapon().getEffectiveness() - cost);
        guard.setAlive(false);
        state.addTakedown();
        if (guard.getType() == GuardType.CAPTAIN) state.addCaptainDown();
        emit(Type.TAKEDOWN, guard.getRow(), guard.getCol(), cost);
    }

    public int takedownCost(Guard guard) {
        return Math.max(10, guard.getStrength() - state.getPlayer().getBladeDiscount());
    }

    private void robRival(int r, int c) {
        Thief thief = state.thiefAt(r, c);
        if (thief == null) return;
        Player player = state.getPlayer();
        boolean hadQuota = state.isExitUnlocked();
        player.setGold(player.getGold() + thief.getGold());
        emit(Type.RIVAL_ROBBED, r, c, thief.getGold());
        state.addRivalLoot(thief.getGold());
        thief.setGold(0);
        thief.setAlive(false);
        announceQuota(hadQuota);
    }

    // ---- enemy behavior -------------------------------------------------

    private void moveGuard(Guard guard) {
        if (guard.isStunned()) {
            guard.setStunned(false);
            return;
        }
        switch (guard.getMode()) {
            case PATROL:
                guard.patrolStep();
                break;
            case CHASE:
                if (walkToTarget(guard)) guard.setDirection(towardTarget(guard));
                else if (!followTrail(guard)) guard.search(GameConfig.SEARCH_TURNS);
                break;
            case INVESTIGATE:
                if (!walkToTarget(guard)) guard.search(GameConfig.SEARCH_TURNS);
                break;
            case SEARCH:
                guard.setDirection(guard.getDirection().clockwise());
                if (guard.tickTimer() <= 0) guard.returnToPatrol();
                break;
            case RETURN:
                if (!walkToTarget(guard)) guard.resumePatrol();
                break;
            default:
                break;
        }
    }

    /** At the last sighting with nobody there: carry on the way the player was heading. */
    private boolean followTrail(Guard guard) {
        if (guard.getTrail() == null) return false;
        int[] ahead = ahead(guard.getRow(), guard.getCol(), guard.getTrail());
        guard.setTrail(null);
        if (ahead == null) return false;
        guard.investigate(ahead[0], ahead[1]);
        emit(Type.FOLLOWING, guard.getRow(), guard.getCol(), state.getGuards().indexOf(guard));
        return walkToTarget(guard);
    }

    /** The furthest open tile in a direction, up to TRAIL_TILES away, or null when the way is blocked. */
    private int[] ahead(int r, int c, Direction d) {
        int steps = 0;
        while (steps < GameConfig.TRAIL_TILES && state.getGrid().isWalkable(r + d.dr, c + d.dc)) {
            r += d.dr;
            c += d.dc;
            steps++;
        }
        return steps == 0 ? null : new int[]{r, c};
    }

    private Direction towardTarget(Guard g) {
        return Direction.toward(g.getRow(), g.getCol(), g.getTargetRow(), g.getTargetCol(), g.getDirection());
    }

    /** Takes one step and returns true, or returns false on arrival or when there is no route. */
    private boolean walkToTarget(Guard g) {
        Direction step = Pathfinder.nextStep(state.getGrid(), g.getRow(), g.getCol(), g.getTargetRow(), g.getTargetCol(), null);
        if (step == null) return false;
        g.step(step);
        return true;
    }

    private void discoverBodies() {
        for (Guard body : state.getGuards()) {
            if (body.isAlive() || body.isBodyFound()) continue;
            for (Guard guard : state.getGuards()) {
                if (!guard.isAlive() || guard.getMode() == GuardMode.CHASE || body.isBodyFound()) continue;
                if (Vision.depthSeen(state, guard, body.getRow(), body.getCol()) == 0) continue;
                body.setBodyFound(true);
                guard.investigate(body.getRow(), body.getCol());
                emit(Type.BODY_FOUND, guard.getRow(), guard.getCol(), state.getGuards().indexOf(guard));
            }
        }
    }

    /** Captains know where the gold should be. Each empty spot is noticed once. */
    private void noticeThefts() {
        for (Guard guard : state.getGuards()) {
            if (!guard.isAlive() || guard.getType() != GuardType.CAPTAIN || guard.getMode() != GuardMode.PATROL) continue;
            for (Vision.Tile tile : Vision.of(state, guard)) {
                Cell cell = state.getGrid().getCell(tile.row, tile.col);
                if (!cell.isRobbed()) continue;
                cell.setRobbed(false);
                if (guard.getMode() != GuardMode.PATROL) continue;
                guard.investigate(tile.row, tile.col);
                emit(Type.GOLD_MISSED, guard.getRow(), guard.getCol(), state.getGuards().indexOf(guard));
            }
        }
    }

    /** The step that gets a rival furthest from the player, or null when cornered. */
    private Direction flee(Thief thief, int[][] fromPlayer) {
        Direction best = null;
        int furthest = fromPlayer[thief.getRow()][thief.getCol()];
        for (Direction d : Direction.values()) {
            int r = thief.getRow() + d.dr;
            int c = thief.getCol() + d.dc;
            if (!state.getGrid().isWalkable(r, c) || fromPlayer[r][c] <= furthest) continue;
            furthest = fromPlayer[r][c];
            best = d;
        }
        return best;
    }

    /**
     * Rivals move every other turn toward the nearest loose pile of gold. They ignore idols and doors, and run when
     * they carry loot and the player comes close.
     */
    private void moveRival(Thief thief) {
        Grid grid = state.getGrid();
        int[][] fromPlayer = Pathfinder.distances(grid, state.getPlayer().getY(), state.getPlayer().getX(), null);
        int gap = fromPlayer[thief.getRow()][thief.getCol()];
        if (thief.getGold() > 0 && gap >= 0 && gap <= GameConfig.RIVAL_FLEE_RANGE) {
            Direction away = flee(thief, fromPlayer);
            if (away != null && state.guardAt(thief.getRow() + away.dr, thief.getCol() + away.dc) == null) thief.step(away);
            return;
        }
        int[][] dist = Pathfinder.distances(grid, thief.getRow(), thief.getCol(), null);
        int bestR = -1;
        int bestC = -1;
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (dist[r][c] < 0 || grid.getCell(r, c).getItem() != ItemType.GOLD) continue;
                if (bestR < 0 || dist[r][c] < dist[bestR][bestC]) {
                    bestR = r;
                    bestC = c;
                }
            }
        }
        if (bestR < 0) return;
        Direction step = Pathfinder.nextStep(grid, thief.getRow(), thief.getCol(), bestR, bestC, null);
        if (step != null) {
            int r = thief.getRow() + step.dr;
            int c = thief.getCol() + step.dc;
            boolean blocked = r == state.getPlayer().getY() && c == state.getPlayer().getX()
                    || state.guardAt(r, c) != null || state.thiefAt(r, c) != null;
            if (blocked) return;
            thief.step(step);
        }
        Cell cell = grid.getCell(thief.getRow(), thief.getCol());
        if (cell.getItem() == ItemType.GOLD) {
            thief.setGold(thief.getGold() + cell.getGold());
            emit(Type.RIVAL_STOLE, thief.getRow(), thief.getCol(), cell.getGold());
            cell.setGold(0);
            cell.setItem(ItemType.NONE);
            cell.setRobbed(true);
        }
    }

    // ---- detection ------------------------------------------------------

    /** Returns true when the player was caught. */
    private boolean detect(boolean beforeEnemyMove) {
        int pr = state.getPlayer().getY();
        int pc = state.getPlayer().getX();
        for (Guard guard : state.getGuards()) {
            if (!guard.isAlive()) continue;
            boolean touching = guard.getRow() == pr && guard.getCol() == pc;
            int depth = touching ? 0 : Vision.depthSeen(state, guard, pr, pc);
            if (touching || depth > 0 && depth <= GameConfig.CATCH_RANGE) {
                catchPlayer(guard);
                return true;
            }
            if (depth > 0) spot(guard, pr, pc, beforeEnemyMove);
        }
        for (SecurityCamera camera : state.getCameras()) {
            if (camera.isDisabled()) continue;
            for (Vision.Tile tile : Vision.of(state, camera)) {
                if (tile.row == pr && tile.col == pc) {
                    raiseAlarm(Type.CAMERA_ALARM, camera.getRow(), camera.getCol());
                    break;
                }
            }
        }
        return false;
    }

    private void spot(Guard guard, int pr, int pc, boolean beforeEnemyMove) {
        if (guard.getMode() != GuardMode.CHASE) {
            state.addSpotted();
            emit(Type.SPOTTED, guard.getRow(), guard.getCol(), state.getGuards().indexOf(guard));
            // A moment of surprise: the guard loses the rest of this turn.
            guard.setStunned(beforeEnemyMove);
            List<Guard> called = new ArrayList<>();
            for (Guard other : state.getGuards()) {
                int distance = Math.abs(other.getRow() - guard.getRow()) + Math.abs(other.getCol() - guard.getCol());
                if (other != guard && other.isAlive() && other.getMode() != GuardMode.CHASE
                        && distance <= GameConfig.SHOUT_RANGE) called.add(other);
            }
            respond(called, pr, pc, true);
        }
        guard.chase(pr, pc);
        guard.setTrail(state.getPlayer().getFacing());
    }

    /**
     * Guards split up instead of following each other. One goes to the player's position. The next covers the exit
     * if it is open, or the tiles the player was heading for.
     */
    private void respond(List<Guard> guards, int pr, int pc, boolean announce) {
        for (int i = 0; i < guards.size(); i++) {
            Guard guard = guards.get(i);
            int[] cutOff = ahead(pr, pc, state.getPlayer().getFacing());
            if (i % 2 == 0) {
                guard.investigate(pr, pc);
            } else if (state.isExitUnlocked()) {
                guard.investigate(state.getExitRow(), state.getExitCol());
                if (announce) emit(Type.COVERING_EXIT, guard.getRow(), guard.getCol(), state.getGuards().indexOf(guard));
            } else {
                guard.investigate(cutOff == null ? pr : cutOff[0], cutOff == null ? pc : cutOff[1]);
            }
        }
    }

    private void checkLasers() {
        int pr = state.getPlayer().getY();
        int pc = state.getPlayer().getX();
        if (state.isLaserActive(pr, pc)) raiseAlarm(Type.LASER_ALARM, pr, pc);
    }

    /** Sends the nearest guards to the player's position. A running alarm only updates that position. */
    private void raiseAlarm(Type cause, int sourceR, int sourceC) {
        boolean fresh = state.getAlarmTurns() == 0;
        if (fresh) {
            state.addSpotted();
            emit(cause, sourceR, sourceC, 0);
        }
        state.setAlarmTurns(GameConfig.ALARM_TURNS);
        int pr = state.getPlayer().getY();
        int pc = state.getPlayer().getX();
        int[][] dist = Pathfinder.distances(state.getGrid(), pr, pc, null);
        List<Guard> responders = new ArrayList<>();
        for (Guard guard : state.getGuards()) {
            if (guard.isAlive() && guard.getMode() != GuardMode.CHASE && dist[guard.getRow()][guard.getCol()] >= 0) {
                responders.add(guard);
            }
        }
        responders.sort((a, b) -> Integer.compare(dist[a.getRow()][a.getCol()], dist[b.getRow()][b.getCol()]));
        int count = Math.min(GameConfig.ALARM_RESPONDERS, responders.size());
        respond(responders.subList(0, count), pr, pc, fresh);
    }

    private void catchPlayer(Guard guard) {
        Player player = state.getPlayer();
        player.setLives(player.getLives() - 1);
        state.addCaught();
        emit(Type.CAUGHT, player.getY(), player.getX(), state.getGuards().indexOf(guard));
        if (player.getLives() == 0) {
            state.setGameOver(true);
            emit(Type.LOSE, player.getY(), player.getX(), 0);
            return;
        }
        player.moveTo(state.getStartRow(), state.getStartCol());
        player.setFacing(Direction.DOWN);
        state.setAlarmTurns(0);
        state.getSmoke().clear();
        for (Guard g : state.getGuards()) if (g.isAlive()) g.resetToPost();
    }

    private void emit(Type type, int r, int c, int value) { events.add(new GameEvent(type, r, c, value)); }
}
