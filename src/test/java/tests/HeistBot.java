package tests;

import entities.Cell;
import entities.Guard;
import entities.Laser;
import entities.SecurityCamera;
import entities.Thief;
import enums.Direction;
import enums.ItemType;
import game.Dare;
import game.GameInitializer;
import game.GameState;
import game.GameStateManager;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * Plays a heist through the real rules without ever being seen. It searches for the quickest safe way to the
 * next useful item, commits to it, and repeats. Finding a route proves the level can be ghosted.
 */
final class HeistBot {
    private static final int SEARCH_LIMIT = 60000;

    private final boolean takedowns;
    private final boolean dashes;
    private final Dare dare;

    HeistBot(boolean takedowns, boolean dashes) { this(takedowns, dashes, null); }

    /** With a dare, the bot only accepts a route that wins it. */
    HeistBot(boolean takedowns, boolean dashes, Dare dare) {
        this.dare = dare;
        this.takedowns = takedowns;
        this.dashes = dashes;
    }

    private static final class Node {
        final GameState state;
        final String moves;
        Node(GameState state, String moves) { this.state = state; this.moves = moves; }
    }

    /** Moves as U D L R, W to wait and u d l r to dash, or null when no safe route was found. */
    String solve(int levelId) {
        Node node = new Node(GameInitializer.initializeGame(levelId), "");
        while (!node.state.isWon()) {
            Node next = search(node);
            if (next == null) {
                System.out.println("    bot stuck on level " + levelId + " at " + node.state.getPlayer()
                        + " after " + node.moves.length() + " turns, ledger=" + node.state.isLedgerFound());
                return null;
            }
            node = next;
        }
        return node.moves;
    }

    private Node search(Node start) {
        boolean leave = start.state.isLedgerFound() && start.state.isExitUnlocked()
                && (dare == null || dare.isMet(start.state));
        ArrayDeque<Node> queue = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        queue.add(start);
        seen.add(key(start.state));
        while (!queue.isEmpty() && seen.size() < SEARCH_LIMIT) {
            Node node = queue.remove();
            for (char move : (dashes ? "UDLRWudlr" : "UDLRW").toCharArray()) {
                GameStateManager manager = new GameStateManager(new GameState(node.state));
                if (!play(manager, move)) continue;
                GameState state = manager.getState();
                if (!state.isGhostRun() || !takedowns && state.getTakedowns() > 0) continue;
                if (dare != null && dare.isBroken(state)) continue;
                Node next = new Node(state, node.moves + move);
                if (state.isWon()) {
                    if (leave || state.isLedgerFound() && (dare == null || dare.isMet(state))) return next;
                    continue;
                }
                if (!leave && progress(state) > progress(node.state)) return next;
                if (seen.add(key(state))) queue.add(next);
            }
        }
        return null;
    }

    static boolean play(GameStateManager manager, char move) {
        if (move == 'W') return manager.waitTurn().isSuccess();
        Direction d = Direction.values()["UDLR".indexOf(Character.toUpperCase(move))];
        return Character.isUpperCase(move) ? manager.movePlayer(d).isSuccess() : manager.dash(d).isSuccess();
    }

    private int progress(GameState state) {
        int disabled = 0;
        for (Laser laser : state.getLasers()) if (laser.isDisabled()) disabled = 1;
        for (SecurityCamera camera : state.getCameras()) if (camera.isDisabled()) disabled = 1;
        return state.getPlayer().getGold() + (state.isLedgerFound() ? 1 : 0) + disabled + (hasKeyLeft(state) ? 0 : 1)
                + (dare == Dare.DEMOTION ? state.getCaptainsDown() : 0);
    }

    private static boolean hasKeyLeft(GameState state) {
        for (int r = 0; r < state.getGrid().getRows(); r++) {
            for (int c = 0; c < state.getGrid().getCols(); c++) {
                Cell cell = state.getGrid().getCell(r, c);
                if (cell.getItem() == ItemType.KEYCARD) return true;
            }
        }
        return false;
    }

    private static String key(GameState state) {
        StringBuilder key = new StringBuilder();
        key.append(state.getPlayer().getY()).append(',').append(state.getPlayer().getX()).append(',')
                .append(state.getPlayer().getKeys()).append(',').append(state.getPlayer().getDashes());
        for (Guard guard : state.getGuards()) key.append(';').append(guard.signature());
        for (Thief thief : state.getThieves()) key.append(';').append(thief.getRow()).append(',').append(thief.getCol()).append(thief.isAlive());
        for (Laser laser : state.getLasers()) key.append(';').append(state.getTurn() % laser.getPeriod());
        for (SecurityCamera camera : state.getCameras()) key.append(';').append(state.getTurn() % camera.getPeriod());
        for (int r = 0; r < state.getGrid().getRows(); r++) {
            for (int c = 0; c < state.getGrid().getCols(); c++) if (state.getGrid().getCell(r, c).isRobbed()) key.append('r').append(r * 100 + c);
        }
        return key.append(state.getTurn() % 2).toString();
    }
}
