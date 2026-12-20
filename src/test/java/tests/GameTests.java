package tests;

import entities.Guard;
import entities.Laser;
import entities.SecurityCamera;
import entities.Thief;
import enums.CellType;
import enums.Direction;
import enums.GuardMode;
import enums.ItemType;
import enums.GuardType;
import game.ActionResult;
import game.Dare;
import game.GameConfig;
import game.GameEvent.Type;
import game.GameInitializer;
import game.GameState;
import game.GameStateManager;
import game.HeistReport;
import game.LevelManager;
import game.PlayerProfile;
import game.Upgrade;
import game.Vision;
import util.JsonUtils;
import world.Grid;
import world.LevelDefinition;
import world.Pathfinder;
import java.io.File;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/** Dependency-free test runner: build.bat test */
public final class GameTests {
    private interface Test { void run() throws Exception; }

    private static int failures;

    public static void main(String[] args) {
        run("levels are well formed", GameTests::levelsAreWellFormed);
        run("every item is reachable", GameTests::everythingIsReachable);
        run("patrols stay on the floor", GameTests::patrolsStayOnTheFloor);
        run("the entrance is always safe", GameTests::entranceIsSafe);
        run("walls and crates cost no turn", GameTests::blockedMovesAreFree);
        run("cones respect walls, smoke and shadows", GameTests::conesRespectCover);
        run("shown threats match the rules", GameTests::shownThreatsMatchRules);
        run("takedowns wear the blade", GameTests::takedownsWearTheBlade);
        run("being caught costs a life and resets guards", GameTests::caughtCostsLife);
        run("rewind restores the previous turn", GameTests::rewindRestores);
        run("lures attract guards", GameTests::luresAttract);
        run("doors need a keycard", GameTests::doorsNeedKeys);
        run("terminals disable linked devices", GameTests::terminalsDisable);
        run("gold is never created or lost", GameTests::goldIsConserved);
        run("heists survive a save and load", GameTests::savesRoundTrip);
        run("profile rewards only improvement", GameTests::profileRewardsImprovement);
        run("captains notice missing gold", GameTests::captainsNoticeThefts);
        run("captains are fooled only once", GameTests::captainsLearnAboutLures);
        run("guards follow the trail", GameTests::guardsFollowTheTrail);
        run("the Magpie runs with the loot", GameTests::rivalsFlee);
        run("searching guards look into alcoves", GameTests::searchersCheckShadows);
        run("every dare can be won unseen", GameTests::everyDareCanBeWon);
        run("every level can be ghosted", GameTests::everyLevelCanBeGhosted);
        System.out.println(failures == 0 ? "ALL TESTS PASSED" : failures + " TEST(S) FAILED");
        System.exit(failures == 0 ? 0 : 1);
    }

    private static void run(String name, Test test) {
        try {
            test.run();
            System.out.println("  ok    " + name);
        } catch (Throwable problem) {
            failures++;
            System.out.println("  FAIL  " + name + ": " + problem);
            if (!(problem instanceof AssertionError)) problem.printStackTrace(System.out);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void levelsAreWellFormed() {
        check(LevelManager.count() == 10, "expected 10 levels");
        for (int id = 1; id <= LevelManager.count(); id++) {
            LevelDefinition level = LevelManager.get(id);
            String all = String.join("", level.map);
            for (int r = 0; r < level.rows(); r++) {
                check(level.map[r].length() == level.cols(), "level " + id + " row " + r + " width " + level.map[r].length());
                check(level.map[r].startsWith("#") && level.map[r].endsWith("#"), "level " + id + " row " + r + " is open");
            }
            check(level.map[0].matches("#+") && level.map[level.rows() - 1].matches("#+"), "level " + id + " border");
            check(count(all, 'S') == 1 && count(all, 'E') == 1 && count(all, 'L') == 1, "level " + id + " start, exit, ledger");
            check(count(all, 'K') >= count(all, 'D'), "level " + id + " has too few keycards");
            check(level.par > 0 && !level.briefing.isEmpty(), "level " + id + " story or par");
        }
    }

    private static int count(String text, char symbol) {
        int total = 0;
        for (char c : text.toCharArray()) if (c == symbol) total++;
        return total;
    }

    private static void everythingIsReachable() {
        for (int id = 1; id <= LevelManager.count(); id++) {
            GameState state = GameInitializer.initializeGame(id);
            Grid grid = state.getGrid();
            int[][] before = Pathfinder.distances(grid, state.getStartRow(), state.getStartCol(), null);
            for (int r = 0; r < grid.getRows(); r++) {
                for (int c = 0; c < grid.getCols(); c++) {
                    if (grid.getCell(r, c).getItem() == ItemType.KEYCARD) check(before[r][c] > 0, "level " + id + " keycard is locked away");
                    if (grid.typeAt(r, c) == CellType.DOOR) grid.getCell(r, c).setType(CellType.DOOR_OPEN);
                }
            }
            int[][] after = Pathfinder.distances(grid, state.getStartRow(), state.getStartCol(), null);
            for (int r = 0; r < grid.getRows(); r++) {
                for (int c = 0; c < grid.getCols(); c++) {
                    if (grid.isWalkable(r, c)) check(after[r][c] >= 0, "level " + id + " unreachable " + r + "," + c);
                }
            }
        }
    }

    private static void patrolsStayOnTheFloor() {
        for (int id = 1; id <= LevelManager.count(); id++) {
            GameState state = GameInitializer.initializeGame(id);
            for (int i = 0; i < state.getGuards().size(); i++) {
                Guard guard = state.getGuards().get(i);
                for (int turn = 0; turn < 300; turn++) {
                    int r = guard.getRow();
                    int c = guard.getCol();
                    check(state.getGrid().isWalkable(r, c), "level " + id + " guard " + i + " in a wall at " + r + "," + c);
                    guard.patrolStep();
                    check(Math.abs(guard.getRow() - r) + Math.abs(guard.getCol() - c) <= 1, "guard jumped");
                }
            }
            for (Thief thief : state.getThieves()) check(state.getGrid().isWalkable(thief.getRow(), thief.getCol()), "level " + id + " rival in a wall");
            for (SecurityCamera camera : state.getCameras()) check(state.getGrid().isWall(camera.getRow(), camera.getCol()), "level " + id + " camera is not on a wall");
            for (Laser laser : state.getLasers()) {
                int endR = laser.getRow() + (laser.isHorizontal() ? 0 : laser.getLength() - 1);
                int endC = laser.getCol() + (laser.isHorizontal() ? laser.getLength() - 1 : 0);
                check(state.getGrid().isWalkable(laser.getRow(), laser.getCol()) && state.getGrid().isWalkable(endR, endC),
                        "level " + id + " laser in a wall at " + laser.getRow() + "," + laser.getCol());
            }
        }
    }

    private static void entranceIsSafe() {
        for (int id = 1; id <= LevelManager.count(); id++) {
            GameStateManager manager = new GameStateManager(GameInitializer.initializeGame(id));
            for (int turn = 0; turn < 200; turn++) manager.waitTurn();
            check(manager.getState().isGhostRun(), "level " + id + " entrance is watched");
        }
    }

    private static void blockedMovesAreFree() {
        GameStateManager manager = new GameStateManager(GameInitializer.initializeGame(1));
        ActionResult result = manager.movePlayer(Direction.UP);
        check(!result.isSuccess() && result.has(Type.BLOCKED), "wall should refuse");
        check(manager.getState().getTurn() == 0 && !manager.canRewind(), "refused moves must not be recorded");
    }

    /** A bare room with one guard, for rule checks. */
    private static GameState room(Guard guard, String... map) {
        GameState state = new GameState();
        state.setCurrentLevelId(1);
        Grid grid = new Grid(map.length, map[0].length());
        for (int r = 0; r < map.length; r++) {
            for (int c = 0; c < map[0].length(); c++) {
                if (map[r].charAt(c) == '#') grid.getCell(r, c).setType(CellType.WALL);
                if (map[r].charAt(c) == '~') grid.getCell(r, c).setType(CellType.SHADOW);
                if (map[r].charAt(c) == 'P') {
                    state.setStart(r, c);
                    state.getPlayer().moveTo(r, c);
                }
            }
        }
        state.setGrid(grid);
        state.setExit(0, 0);
        state.setInitialLevelGold(100);
        state.setRewindsLeft(3);
        state.getGuards().add(guard);
        return state;
    }

    private static Guard sentry(int row, int col, Direction facing) { return new Guard(row, col, 1, new Direction[]{facing}); }

    private static void conesRespectCover() {
        GameState open = room(sentry(3, 1, Direction.RIGHT), "#######", "#.....#", "#.....#", "#.....#", "#.....#", "#P....#", "#######");
        Guard guard = open.getGuards().get(0);
        check(Vision.depthSeen(open, guard, 3, 5) == 4, "sees straight ahead");
        check(Vision.depthSeen(open, guard, 2, 2) == 0, "cannot see diagonally beside itself");
        check(Vision.depthSeen(open, guard, 2, 3) == 2, "cone widens");
        check(Vision.depthSeen(open, guard, 3, 1) == 0, "does not see own tile");
        open.getGrid().getCell(3, 4).setType(CellType.SHADOW);
        check(Vision.depthSeen(open, guard, 3, 4) == 0 && Vision.depthSeen(open, guard, 3, 5) == 4, "shadow hides only itself");
        open.getGrid().getCell(3, 3).setType(CellType.WALL);
        check(Vision.depthSeen(open, guard, 3, 5) == 0, "walls block");
    }

    /** Plays at random and checks that standing on a tile is judged exactly as the tile is drawn. */
    private static void shownThreatsMatchRules() {
        Random random = new Random(7);
        for (int id = 1; id <= LevelManager.count(); id++) {
            GameStateManager manager = new GameStateManager(GameInitializer.initializeGame(id));
            for (int turn = 0; turn < 400 && !manager.getState().isGameOver(); turn++) {
                Direction d = Direction.values()[random.nextInt(4)];
                GameState before = manager.getState();
                int r = before.getPlayer().getY() + d.dr;
                int c = before.getPlayer().getX() + d.dc;
                boolean enemy = before.guardAt(r, c) != null;
                int threat = before.getGrid().isWalkable(r, c) ? Vision.threatMap(before)[r][c] : 0;
                ActionResult result = manager.movePlayer(d);
                if (!result.isSuccess() || enemy || manager.getState().isWon()) continue;
                if (threat == Vision.CATCH) check(result.has(Type.CAUGHT), "level " + id + " red tile was safe");
                if (threat == Vision.SPOT) check(!manager.getState().isGhostRun(), "level " + id + " amber tile was safe");
            }
        }
    }

    private static void takedownsWearTheBlade() {
        GameState state = room(sentry(3, 3, Direction.UP), "#######", "#.....#", "#.....#", "#.....#", "#..P..#", "#.....#", "#######");
        GameStateManager manager = new GameStateManager(state);
        check(manager.movePlayer(Direction.UP).has(Type.TAKEDOWN), "takedown from behind");
        check(manager.getState().getPlayer().getWeapon().getEffectiveness() == 65, "blade wear");
        check(manager.getState().getPlayer().getY() == 3, "player steps in");
        GameState broken = room(sentry(3, 3, Direction.UP), "#######", "#.....#", "#.....#", "#.....#", "#..P..#", "#.....#", "#######");
        broken.getPlayer().getWeapon().setEffectiveness(0);
        ActionResult refused = new GameStateManager(broken).movePlayer(Direction.UP);
        check(!refused.isSuccess() && refused.has(Type.NO_BLADE), "a broken blade cannot take anyone down");
    }

    private static void caughtCostsLife() {
        GameState state = room(sentry(1, 3, Direction.DOWN), "#######", "#.....#", "#.....#", "#P....#", "#######");
        GameStateManager manager = new GameStateManager(state);
        manager.movePlayer(Direction.RIGHT);
        check(manager.getState().getTimesCaught() == 1, "cone should catch at two tiles");
        check(manager.getState().getPlayer().getLives() == 2 && manager.getState().getPlayer().getX() == 1, "back at the entrance");
        manager.movePlayer(Direction.RIGHT);
        ActionResult last = manager.movePlayer(Direction.RIGHT);
        check(last.has(Type.LOSE) && manager.getState().isGameOver(), "out of lives");
        check(manager.rewind().isSuccess() && !manager.getState().isGameOver(), "rewind undoes a defeat");
    }

    private static void rewindRestores() {
        GameStateManager manager = new GameStateManager(GameInitializer.initializeGame(1));
        String before = JsonUtils.toJson(manager.getState());
        manager.movePlayer(Direction.RIGHT);
        manager.rewind();
        check(manager.getState().getRewindsLeft() == GameConfig.BASE_REWINDS - 1, "rewind costs a charge");
        check(manager.getState().getRewindsUsed() == 1, "used rewinds are counted");
        manager.getState().setRewindsLeft(GameConfig.BASE_REWINDS);
        manager.getState().setRewindsUsed(0);
        check(before.equals(JsonUtils.toJson(manager.getState())), "state differs after rewind");
    }

    private static void luresAttract() {
        GameState state = room(sentry(1, 5, Direction.RIGHT), "#######", "#.....#", "#.....#", "#.....#", "#P....#", "#######");
        state.getPlayer().setLures(1);
        GameStateManager manager = new GameStateManager(state);
        ActionResult result = manager.throwLure(Direction.RIGHT);
        check(result.has(Type.HEARD), "guard hears the coin");
        check(manager.getState().getGuards().get(0).getMode() == GuardMode.INVESTIGATE, "guard investigates");
        check(!manager.throwLure(Direction.RIGHT).isSuccess(), "no coins left");
    }

    private static void doorsNeedKeys() {
        GameState state = room(sentry(1, 1, Direction.UP), "#######", "#.#####", "#######", "#P....#", "#######");
        state.getGrid().getCell(3, 2).setType(CellType.DOOR);
        GameStateManager manager = new GameStateManager(state);
        check(manager.movePlayer(Direction.RIGHT).has(Type.DOOR_LOCKED), "locked");
        state.getPlayer().setKeys(1);
        check(manager.movePlayer(Direction.RIGHT).has(Type.DOOR_OPENED), "opens");
        check(manager.getState().getPlayer().getKeys() == 0 && manager.getState().getGrid().isWalkable(3, 2), "key used");
    }

    private static void terminalsDisable() {
        GameState state = room(sentry(1, 1, Direction.UP), "#######", "#.#####", "#######", "#P....#", "#######");
        state.getGrid().getCell(3, 2).setType(CellType.TERMINAL);
        state.getLasers().add(new Laser(3, 4, 1, true, 1, 0, 0, 1));
        state.getLasers().add(new Laser(3, 5, 1, true, 1, 0, 0, 0));
        GameStateManager manager = new GameStateManager(state);
        check(manager.movePlayer(Direction.RIGHT).has(Type.TERMINAL), "hacked");
        check(!manager.getState().isLaserActive(3, 4) && manager.getState().isLaserActive(3, 5), "only linked devices");
    }

    private static int worldGold(GameState state) {
        int total = state.getPlayer().getGold();
        for (Thief thief : state.getThieves()) total += thief.getGold();
        for (int r = 0; r < state.getGrid().getRows(); r++) {
            for (int c = 0; c < state.getGrid().getCols(); c++) total += state.getGrid().getCell(r, c).getGold();
        }
        return total;
    }

    private static void goldIsConserved() {
        Random random = new Random(99);
        for (int id = 1; id <= LevelManager.count(); id++) {
            GameStateManager manager = new GameStateManager(GameInitializer.initializeGame(id));
            int expected = manager.getState().getInitialLevelGold();
            for (int turn = 0; turn < 1500 && !manager.getState().isGameOver(); turn++) {
                Direction d = Direction.values()[random.nextInt(4)];
                int action = random.nextInt(40);
                if (action == 0) manager.dash(d);
                else if (action == 1) manager.throwLure(d);
                else if (action == 2) manager.dropSmoke();
                else if (action == 3) manager.rewind();
                else manager.movePlayer(d);
                check(worldGold(manager.getState()) == expected, "level " + id + " gold changed");
            }
        }
    }

    private static void savesRoundTrip() throws Exception {
        File file = File.createTempFile("heist", ".json");
        try {
            for (int id = 1; id <= LevelManager.count(); id++) {
                GameStateManager manager = new GameStateManager(GameInitializer.initializeGame(id));
                for (int i = 0; i < 12; i++) manager.movePlayer(Direction.values()[i % 4]);
                JsonUtils.save(manager.getState(), file);
                GameState loaded = JsonUtils.load(file, GameState.class);
                check(loaded != null && JsonUtils.toJson(loaded).equals(JsonUtils.toJson(manager.getState())), "level " + id + " differs");
                GameStateManager resumed = new GameStateManager(loaded);
                for (int i = 0; i < 20; i++) {
                    resumed.waitTurn();
                    manager.waitTurn();
                }
                check(JsonUtils.toJson(resumed.getState()).equals(JsonUtils.toJson(manager.getState())), "level " + id + " diverges after loading");
            }
            java.nio.file.Files.write(file.toPath(), "{broken".getBytes("UTF-8"));
            check(JsonUtils.load(file, GameState.class) == null, "a corrupt save must load as null");
        } finally {
            file.delete();
        }
    }

    private static void profileRewardsImprovement() {
        GameState state = GameInitializer.initializeGame(1);
        state.getPlayer().setGold(200);
        HeistReport report = new HeistReport(state);
        PlayerProfile profile = new PlayerProfile();
        check(profile.unlockedLevel() == 1, "starts at one");
        check(profile.complete(report) == report.payout() && profile.unlockedLevel() == 2, "first win pays and unlocks");
        check(profile.complete(report) == 0, "a repeat pays nothing");
        check(profile.getBank() == report.payout(), "bank");
        check(profile.buy(Upgrade.LURE_PURSE) && profile.upgradeLevel(Upgrade.LURE_PURSE) == 1, "buy");
        check(GameInitializer.initializeGame(1, profile).getPlayer().getLures() == 1, "upgrade applies");
    }

    private static Guard captain(int... path) {
        return new Guard(GuardType.CAPTAIN, false, new int[][]{{path[0], path[1]}, {path[2], path[3]}});
    }

    private static void captainsNoticeThefts() {
        for (boolean isCaptain : new boolean[]{true, false}) {
            Guard guard = isCaptain ? captain(1, 1, 1, 7) : new Guard(GuardType.WATCHMAN, false, new int[][]{{1, 1}, {1, 7}});
            GameState state = room(guard, "#########", "#.......#", "#########", "#.......#", "#P......#", "#########");
            state.getGrid().getCell(1, 5).setRobbed(true);
            ActionResult result = new GameStateManager(state).waitTurn();
            check(result.has(Type.GOLD_MISSED) == isCaptain, "only captains count the gold");
            check((guard.getMode() == GuardMode.INVESTIGATE) == isCaptain, "captain goes to look");
        }
    }

    private static void captainsLearnAboutLures() {
        GameState state = room(captain(1, 5, 1, 3), "#######", "#.....#", "#.....#", "#.###.#", "#P....#", "#######");
        state.getPlayer().setLures(2);
        GameStateManager manager = new GameStateManager(state);
        check(manager.throwLure(Direction.RIGHT).has(Type.HEARD), "the first coin works");
        ActionResult second = manager.throwLure(Direction.RIGHT);
        check(second.has(Type.SAW_THROUGH) && !second.has(Type.HEARD), "the second does not");
    }

    private static void guardsFollowTheTrail() {
        GameState state = room(sentry(1, 2, Direction.RIGHT), "#########", "#.......#", "#.#####.#", "#.......#", "#.#####.#", "#P......#", "#########");
        Guard guard = state.getGuards().get(0);
        guard.chase(1, 3);
        guard.setTrail(Direction.RIGHT);
        GameStateManager manager = new GameStateManager(state);
        manager.waitTurn();
        check(manager.waitTurn().has(Type.FOLLOWING), "the guard carries on");
        check(guard.getTargetCol() == 6 && guard.getMode() == GuardMode.INVESTIGATE, "three tiles further");
    }

    private static void rivalsFlee() {
        GameState state = room(sentry(1, 1, Direction.UP), "#######", "#.#####", "#######", "#.P...#", "#######");
        Thief thief = new Thief(3, 3);
        state.getThieves().add(thief);
        state.getGrid().getCell(3, 1).setItem(ItemType.GOLD);
        GameStateManager manager = new GameStateManager(state);
        manager.waitTurn();
        manager.waitTurn();
        check(thief.getCol() == 3, "empty-handed, the player is only in the way");
        thief.setGold(50);
        manager.waitTurn();
        manager.waitTurn();
        check(thief.getCol() == 4, "with loot, the Magpie backs off");
    }

    private static void searchersCheckShadows() {
        GameState state = room(sentry(1, 1, Direction.RIGHT), "#######", "#.~~..#", "#######", "#P....#", "#######");
        Guard guard = state.getGuards().get(0);
        check(Vision.depthSeen(state, guard, 1, 3) == 0, "an alcove two tiles away is safe from a calm guard");
        guard.search(4);
        check(Vision.depthSeen(state, guard, 1, 3) == 2, "a searching guard checks it");
    }

    private static void everyDareCanBeWon() {
        Set<Integer> failed = new HashSet<>();
        for (int id = 1; id <= LevelManager.count(); id++) {
            Dare dare = LevelManager.get(id).dare;
            String moves = new HeistBot(dare == Dare.DEMOTION, false, dare).solve(id);
            System.out.println("    level " + id + ", " + dare.title + ": " + (moves == null ? "NO ROUTE" : moves.length() + " turns"));
            if (moves == null) failed.add(id);
        }
        check(failed.isEmpty(), "no unseen route wins the dare on levels " + failed);
    }

    private static void everyLevelCanBeGhosted() {
        Set<Integer> failed = new HashSet<>();
        for (int id = 1; id <= LevelManager.count(); id++) {
            String how = "no takedowns";
            String moves = new HeistBot(false, false).solve(id);
            if (moves == null) {
                how = "with dashes";
                moves = new HeistBot(false, true).solve(id);
            }
            if (moves == null) {
                how = "with dashes and takedowns";
                moves = new HeistBot(true, true).solve(id);
            }
            if (moves == null) {
                failed.add(id);
                continue;
            }
            int par = LevelManager.get(id).par;
            System.out.println("    level " + id + ": " + moves.length() + " turns, par " + par + ", " + how + "  " + moves);
            if (moves.length() > par) failed.add(id);
        }
        check(failed.isEmpty(), "no safe route within par on levels " + failed);
    }
}
