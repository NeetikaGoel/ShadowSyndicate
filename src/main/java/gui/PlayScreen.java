package gui;

import static gui.Art.Align.CENTER;
import static gui.Art.Align.LEFT;
import static gui.Art.Align.RIGHT;

import audio.Audio;
import audio.Sound;
import audio.Track;
import entities.Guard;
import entities.Player;
import enums.Direction;
import enums.Feature;
import enums.GuardMode;
import enums.ItemType;
import game.ActionResult;
import game.GameEvent;
import game.GameInitializer;
import game.GameState;
import game.GameStateManager;
import game.HeistReport;
import game.LevelManager;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.event.KeyEvent;
import java.awt.geom.Area;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import util.SaveFiles;
import world.LevelDefinition;
import world.Pathfinder;

/** A heist: input, HUD, briefing, results and the reaction to every game event. */
final class PlayScreen extends Screen {
    private enum Phase { BRIEFING, PLAY, CAUGHT, WON }
    private enum Aim { NONE, LURE, DASH }

    private static final double CAUGHT_TIME = 1.5;
    private static final double HOLD_DELAY = 0.22;

    private final GameStateManager manager;
    private final LevelDefinition level;
    private final WorldView view;
    private final Deque<Runnable> queue = new ArrayDeque<>();
    private final Deque<Direction> autopilot = new ArrayDeque<>();
    private final Button begin;
    private final Briefing briefing;
    private final Chatter chatter;

    private static final Color BRIEFING_VEIL = new Color(5, 6, 16, 225);
    private final Sprites.Layer frozen = new Sprites.Layer();
    private final Sprites.Layer backdrop = new Sprites.Layer();
    private final Sprites.Layer bottomBar = new Sprites.Layer();
    private Phase phase = Phase.BRIEFING;
    private double phaseAge;
    private Aim aim = Aim.NONE;
    private Direction heldDirection;
    private double heldFor;
    private double shake;
    private double flash;
    private Color flashColor = Color.WHITE;
    private double goldPulse;
    private double shownGold;
    private String message = "";
    private Color messageColor = Art.TEXT;
    private double messageAge = 99;
    private HeistReport report;
    private int earned;
    private int starsShown;
    private boolean stamped;
    private double rewindFlash;
    private int cardsLanded;
    private boolean dareMet;
    private double darePulse;

    PlayScreen(GameCanvas canvas, GameState state) {
        super(canvas);
        manager = new GameStateManager(state);
        level = LevelManager.get(state.getCurrentLevelId());
        view = new WorldView(manager);
        view.foresight = canvas.profile.foresight;
        chatter = new Chatter(view, level);
        briefing = new Briefing(level, state, canvas.profile.record(level.id).dare);
        shownGold = state.getPlayer().getGold();
        dareMet = level.dare.isMet(state);
        begin = new Button(state.getTurn() == 0 ? "BEGIN HEIST" : "RESUME HEIST", this::startPlaying).style(Button.Style.PRIMARY);
        buttons.add(begin);
        setFocus(0);
    }

    private GameState state() { return manager.getState(); }

    private void startPlaying() {
        phase = Phase.PLAY;
        phaseAge = 0;
        buttons.clear();
        say("Steal " + state().getRequiredGoldToExtract() + " gold, then reach the exit.", Art.GOLD);
    }

    private void say(String text, Color color) {
        message = text;
        messageColor = color;
        messageAge = 0;
    }

    /** A remark that gives way to anything more important said in the same turn. */
    private void mention(String text, Color color) {
        if (messageAge > 0 || message.isEmpty()) say(text, color);
    }

    // ---- input ----------------------------------------------------------

    @Override
    void keyDown(int code) {
        if (overlay != null || phase == Phase.BRIEFING || phase == Phase.WON) {
            navigate(code);
            return;
        }
        Direction d = direction(code);
        if (d != null) {
            heldDirection = d;
            heldFor = 0;
            autopilot.clear();
            enqueue(() -> act(d));
            return;
        }
        switch (code) {
            case KeyEvent.VK_ESCAPE:
                if (aim != Aim.NONE) aim(Aim.NONE);
                else pause();
                break;
            case KeyEvent.VK_P: pause(); break;
            case KeyEvent.VK_SPACE: enqueue(() -> apply(manager.waitTurn())); break;
            case KeyEvent.VK_1: case KeyEvent.VK_NUMPAD1: enqueue(() -> apply(manager.dropSmoke())); break;
            case KeyEvent.VK_2: case KeyEvent.VK_NUMPAD2: toggleAim(Aim.LURE, state().getPlayer().getLures()); break;
            case KeyEvent.VK_3: case KeyEvent.VK_NUMPAD3: toggleAim(Aim.DASH, state().getPlayer().getDashes()); break;
            case KeyEvent.VK_Z: case KeyEvent.VK_BACK_SPACE: enqueue(() -> apply(manager.rewind())); break;
            case KeyEvent.VK_TAB: view.foresight = !canvas.profile.foresight; break;
            case KeyEvent.VK_H: case KeyEvent.VK_F1: canvas.go(new GuideScreen(canvas, this)); break;
            case KeyEvent.VK_R: askRestart(); break;
            default: break;
        }
    }

    @Override
    void keyUp(int code) {
        if (direction(code) == heldDirection) heldDirection = null;
        if (code == KeyEvent.VK_TAB) view.foresight = canvas.profile.foresight;
    }

    private static Direction direction(int code) {
        switch (code) {
            case KeyEvent.VK_UP: case KeyEvent.VK_W: return Direction.UP;
            case KeyEvent.VK_DOWN: case KeyEvent.VK_S: return Direction.DOWN;
            case KeyEvent.VK_LEFT: case KeyEvent.VK_A: return Direction.LEFT;
            case KeyEvent.VK_RIGHT: case KeyEvent.VK_D: return Direction.RIGHT;
            default: return null;
        }
    }

    private void enqueue(Runnable action) {
        if (queue.size() < 2) queue.add(action);
    }

    private void toggleAim(Aim wanted, int left) {
        if (left == 0) {
            say(wanted == Aim.LURE ? "No lure coins left." : "No dashes left.", Art.MUTED);
            return;
        }
        Audio.play(Sound.HOVER);
        aim(aim == wanted ? Aim.NONE : wanted);
        if (aim != Aim.NONE) say("Choose a direction. Esc cancels.", aim == Aim.LURE ? Art.GOLD : Art.TEAL);
    }

    private void aim(Aim next) {
        aim = next;
        view.aimingLure = next == Aim.LURE;
        view.aimingDash = next == Aim.DASH;
        autopilot.clear();
    }

    private void act(Direction d) {
        Aim aimed = aim;
        aim(Aim.NONE);
        if (aimed == Aim.LURE) apply(manager.throwLure(d));
        else if (aimed == Aim.DASH) apply(manager.dash(d));
        else apply(manager.movePlayer(d));
    }

    @Override
    void moved(double x, double y) {
        view.route = new ArrayList<>();
        view.hoverRow = -1;
        if (phase != Phase.PLAY || overlay != null) return;
        int[] tile = view.tileAt(x, y);
        if (tile == null) return;
        view.hoverRow = tile[0];
        view.hoverCol = tile[1];
        if (aim == Aim.NONE) view.route = routeTo(tile[0], tile[1]);
    }

    /** Prefers a route that avoids every watched tile. */
    private List<Direction> routeTo(int row, int col) {
        Player p = state().getPlayer();
        List<Direction> safe = Pathfinder.route(state().getGrid(), p.getY(), p.getX(), row, col,
                (r, c) -> view.threatAt(r, c) > 0 || state().isLaserActive(r, c));
        return safe.isEmpty() ? Pathfinder.route(state().getGrid(), p.getY(), p.getX(), row, col, null) : safe;
    }

    @Override
    void clicked(double x, double y) {
        if (phase != Phase.PLAY) return;
        int[] tile = view.tileAt(x, y);
        if (tile == null) return;
        Player p = state().getPlayer();
        if (aim != Aim.NONE) {
            if (tile[0] == p.getY() && tile[1] == p.getX()) return;
            Direction d = Direction.toward(p.getY(), p.getX(), tile[0], tile[1], p.getFacing());
            enqueue(() -> act(d));
            return;
        }
        autopilot.clear();
        autopilot.addAll(routeTo(tile[0], tile[1]));
        int dr = tile[0] - p.getY();
        int dc = tile[1] - p.getX();
        if (autopilot.isEmpty() && Math.abs(dr) + Math.abs(dc) == 1) {
            // Next to a door or a wall: try it, so doors can be opened by mouse.
            Direction d = Direction.toward(p.getY(), p.getX(), tile[0], tile[1], p.getFacing());
            enqueue(() -> act(d));
        }
    }

    // ---- flow -----------------------------------------------------------

    private void pause() {
        if (phase != Phase.PLAY) return;
        show(new Overlay("PAUSED", "The guards will wait. They are paid by the hour.", Art.GOLD,
                new Button("RESUME", () -> show(null)).style(Button.Style.PRIMARY),
                new Button("FIELD GUIDE", () -> canvas.go(new GuideScreen(canvas, this))),
                new Button("SETTINGS", () -> canvas.go(new SettingsScreen(canvas, this))),
                new Button("RESTART HEIST", this::restart),
                new Button("SAVE AND LEAVE", () -> canvas.go(new CampaignScreen(canvas, level.id)))));
    }

    private void askRestart() {
        if (phase != Phase.PLAY) return;
        show(new Overlay("START OVER?", "Everything stolen so far goes back where it was.", Art.AMBER,
                new Button("RESTART HEIST", this::restart).style(Button.Style.DANGER),
                new Button("KEEP PLAYING", () -> show(null))));
        setFocus(1);
    }

    private void restart() {
        SaveFiles.clearHeist();
        PlayScreen next = new PlayScreen(canvas, GameInitializer.initializeGame(level.id, canvas.profile));
        next.startPlaying();
        phase = Phase.BRIEFING;
        canvas.go(next);
    }

    @Override
    void back() {
        if (overlay != null && phase == Phase.PLAY && !state().isGameOver()) show(null);
        else if (phase == Phase.BRIEFING || phase == Phase.WON) canvas.go(new CampaignScreen(canvas, level.id));
    }

    @Override
    void enter() { Audio.music(Track.valueOf(level.theme.name())); }

    /** Keeps an unfinished heist so it can be resumed from the title screen. */
    @Override
    void leave() {
        if (phase == Phase.PLAY && state().getTurn() > 0 && !state().isGameOver()) SaveFiles.saveHeist(state());
    }

    @Override
    void update(double dt) {
        Audio.tension(phase == Phase.PLAY && overlay == null && isHunted() ? 1 : 0);
        phaseAge += dt;
        messageAge += dt;
        shake = Math.max(0, shake - dt * 2.6);
        flash = Math.max(0, flash - dt * 2.4);
        rewindFlash = Math.max(0, rewindFlash - dt * 1.8);
        goldPulse = Math.max(0, goldPulse - dt * 3);
        darePulse = Math.max(0, darePulse - dt * 1.4);
        shownGold += (state().getPlayer().getGold() - shownGold) * Math.min(1, dt * 9);
        if (overlay == null || phase == Phase.CAUGHT) view.update(dt);
        if (view.isMoving() && Math.random() < dt * 14) view.particles.dust(view.playerX(), view.playerY(), 1);
        if (phase == Phase.CAUGHT) updateCaught();
        else if (phase == Phase.PLAY && overlay == null) updatePlay(dt);
        else if (phase == Phase.WON) updateResults();
        else if (phase == Phase.BRIEFING && cardsLanded < briefing.cards() && phaseAge >= Briefing.landing(cardsLanded)) {
            cardsLanded++;
            Audio.play(Sound.STAMP, 1.1 + cardsLanded * 0.12, 0.6);
        }
        if (phase == Phase.PLAY && overlay == null) chatter.update(dt, state(), isHunted());
    }

    private void updatePlay(double dt) {
        if (heldDirection != null) heldFor += dt;
        if (view.isMoving()) return;
        if (!queue.isEmpty()) {
            queue.remove().run();
        } else if (!autopilot.isEmpty()) {
            Direction d = autopilot.peek();
            boolean last = autopilot.size() == 1;
            if (!last && isRisky(d)) {
                autopilot.clear();
                say("Stopped: the next step is being watched.", Art.AMBER);
            } else {
                autopilot.remove();
                act(d);
            }
        } else if (heldDirection != null && heldFor > HOLD_DELAY && aim == Aim.NONE && !isRisky(heldDirection)) {
            act(heldDirection);
        }
    }

    /** Held keys and mouse routes never walk into danger by themselves. A fresh key press still can. */
    private boolean isRisky(Direction d) {
        int r = state().getPlayer().getY() + d.dr;
        int c = state().getPlayer().getX() + d.dc;
        return !state().getGrid().isWalkable(r, c) || view.threatAt(r, c) > 0 || state().isLaserActive(r, c)
                || state().guardAt(r, c) != null;
    }

    private void updateCaught() {
        if (phaseAge - CAUGHT_TIME * 0.5 >= 0 && !view.isMoving() && flashColor == Art.RED) {
            flashColor = Color.BLACK;
            if (!state().isGameOver()) view.sync(true);
        }
        if (phaseAge < CAUGHT_TIME) return;
        phase = Phase.PLAY;
        if (!state().isGameOver()) return;
        Audio.play(Sound.LOSE);
        List<Button> choices = new ArrayList<>();
        if (manager.canRewind()) {
            choices.add(new Button("REWIND ONE TURN (" + state().getRewindsLeft() + ")", () -> {
                show(null);
                apply(manager.rewind());
            }).style(Button.Style.PRIMARY));
        }
        choices.add(new Button("TRY AGAIN", this::restart));
        choices.add(new Button("BACK TO THE MAP", () -> {
            SaveFiles.clearHeist();
            canvas.go(new CampaignScreen(canvas, level.id));
        }));
        show(new Overlay("BUSTED", "The Regent's men have you. The ledger stays torn. For now.", Art.RED, choices.toArray(new Button[0])));
    }

    // ---- reacting to events ---------------------------------------------

    private void apply(ActionResult result) {
        boolean caught = result.has(GameEvent.Type.CAUGHT);
        for (GameEvent event : result.getEvents()) {
            react(event);
            chatter.react(event);
        }
        boolean met = level.dare.isMet(state());
        if (met != dareMet) darePulse = 1;
        dareMet = met;
        if (caught) {
            queue.clear();
            autopilot.clear();
            heldDirection = null;
            phase = Phase.CAUGHT;
            phaseAge = 0;
            return;
        }
        view.sync(result.has(GameEvent.Type.REWIND));
        if (!state().isGhostRun() && state().getAlarmTurns() > 0) autopilot.clear();
        if (state().isWon()) win();
    }

    private void react(GameEvent e) {
        double x = WorldView.centerX(e.col);
        double y = WorldView.centerY(e.row);
        Particles fx = view.particles;
        switch (e.type) {
            case BLOCKED:
                Audio.play(Sound.BUMP);
                view.facePlayer(state().getPlayer().getFacing());
                autopilot.clear();
                break;
            case DASH:
                Audio.play(Sound.DASH);
                for (int i = 0; i < 14; i++) {
                    double t = i / 14.0;
                    fx.trail(Art.lerp(view.playerX(), x, t), Art.lerp(view.playerY(), y + 18, t) - 22, Art.TEAL);
                }
                say("Shadow dash!", Art.TEAL);
                break;
            case STEP: Audio.play(Sound.STEP, 0.92 + Math.random() * 0.16, 1); break;
            case WAIT: Audio.play(Sound.WAIT); break;
            case GOLD:
                Audio.play(Sound.GOLD, 0.96 + Math.random() * 0.08, 1);
                fx.coins(x, y, 8);
                fx.text(x, y - 34, "+" + e.value, Art.GOLD);
                goldPulse = 1;
                break;
            case IDOL:
                Audio.play(Sound.IDOL);
                fx.coins(x, y, 22);
                fx.ring(x, y, 70, Art.GOLD);
                fx.text(x, y - 34, "+" + e.value, Art.GOLD);
                say("A golden idol! Worth " + e.value + " gold.", Art.GOLD);
                goldPulse = 1;
                shake = 0.3;
                break;
            case LEDGER:
                Audio.play(Sound.LEDGER);
                fx.ring(x, y, 90, Art.PAPER);
                fx.burst(x, y, 26, Art.PAPER, 220);
                fx.text(x, y - 40, "LEDGER PAGE", Art.PAPER);
                say("Ledger page recovered. That is a star.", Art.PAPER);
                break;
            case KEYCARD:
                Audio.play(Sound.KEYCARD);
                fx.ring(x, y, 60, new Color(110, 190, 255));
                say("Keycard. It opens any one locked door.", new Color(140, 205, 255));
                break;
            case PICKUP: {
                Audio.play(Sound.PICKUP);
                ItemType item = ItemType.values()[e.value];
                fx.ring(x, y, 50, Art.TEAL);
                say(item == ItemType.SMOKE ? "Smoke bomb. Press 1 to drop it." : item == ItemType.LURE
                        ? "Lure coin. Press 2 to throw it." : "Whetstone. Your blade is sharp again.", Art.TEAL);
                break;
            }
            case DOOR_OPENED: Audio.play(Sound.DOOR); say("Unlocked.", new Color(140, 205, 255)); break;
            case DOOR_LOCKED:
                Audio.play(Sound.LOCKED);
                say("Locked. You need a keycard.", new Color(140, 205, 255));
                autopilot.clear();
                break;
            case TERMINAL:
                Audio.play(Sound.TERMINAL);
                fx.ring(x, y, 120, Art.TEAL);
                fx.burst(x, y, 20, Art.TEAL, 200);
                say("Security network offline. Linked lasers and cameras are dead.", Art.TEAL);
                break;
            case TAKEDOWN:
                Audio.play(Sound.TAKEDOWN);
                fx.burst(x, y, 18, Color.WHITE, 240);
                fx.puff(x, y, 6, new Color(200, 206, 235));
                fx.text(x, y - 44, "TAKEDOWN", Art.TEXT);
                say("Guard down. Blade wear " + e.value + "%. Other guards react to a body.", Art.TEXT);
                shake = 0.45;
                break;
            case NO_BLADE:
                Audio.play(Sound.DENIED);
                say("Your blade is broken. You cannot take guards down.", Art.AMBER);
                autopilot.clear();
                break;
            case RIVAL_ROBBED:
                Audio.play(Sound.IDOL);
                fx.coins(x, y, 8 + e.value / 10);
                if (e.value > 0) fx.text(x, y - 40, "+" + e.value, Art.GOLD);
                say(e.value > 0 ? "You took " + e.value + " gold back from the Magpie." : "The Magpie had nothing on them.", Art.GOLD);
                goldPulse = 1;
                shake = 0.3;
                break;
            case RIVAL_STOLE:
                Audio.play(Sound.SNATCH);
                fx.text(x, y - 44, "SNATCHED", Art.AMBER);
                say("The Magpie took a pile. Catch them to get it back.", Art.AMBER);
                break;
            case SPOTTED:
                Audio.play(Sound.SPOTTED);
                say("Spotted! Break their line of sight or drop smoke.", Art.AMBER);
                alarm(Art.AMBER);
                break;
            case CAMERA_ALARM:
                Audio.play(Sound.ALARM);
                say("A camera saw you. Guards are on their way.", Art.VIOLET);
                alarm(Art.VIOLET);
                break;
            case LASER_ALARM:
                Audio.play(Sound.ALARM);
                fx.burst(x, y, 16, Art.RED, 200);
                say("Tripwire! Guards are on their way.", Art.RED);
                alarm(Art.RED);
                break;
            case BODY_FOUND: Audio.play(Sound.SPOTTED, 0.8, 0.8); say("They found a body and are searching.", Art.AMBER); break;
            case SAW_THROUGH: mention("The captain has seen that trick. They will not fall for a coin again.", Art.AMBER); break;
            case GOLD_MISSED: Audio.play(Sound.SPOTTED, 0.9, 0.6); mention("A captain noticed the missing gold and is looking around.", Art.AMBER); break;
            case FOLLOWING: mention("They are following the way you ran. Turn a corner.", Art.AMBER); break;
            case COVERING_EXIT: mention("One of them is heading for the exit.", Art.AMBER); break;
            case LURE:
                Audio.play(Sound.LURE);
                fx.burst(x, y, 10, Art.GOLD, 120);
                fx.ring(x, y, 190, Art.GOLD);
                say("Clink.", Art.GOLD);
                break;
            case SMOKE:
                Audio.play(Sound.SMOKE);
                fx.puff(x, y, 26, new Color(196, 206, 236));
                say("Smoke out. Nobody can see through it.", Art.TEXT);
                break;
            case NOTHING_LEFT:
                Audio.play(Sound.DENIED);
                say("None left.", Art.MUTED);
                break;
            case QUOTA_MET:
                Audio.play(Sound.QUOTA);
                fx.ring(x, y, 150, Art.GREEN);
                say("Quota met. The exit is open!", Art.GREEN);
                break;
            case EXIT_LOCKED: Audio.play(Sound.LOCKED); say("The exit needs " + e.value + " more gold.", Art.AMBER); break;
            case REWIND:
                Audio.play(Sound.REWIND);
                rewindFlash = 1;
                say("Time runs backwards. Rewinds left: " + e.value + ".", new Color(160, 200, 255));
                break;
            case CAUGHT:
                Audio.play(Sound.CAUGHT);
                view.walkPlayer(e.row, e.col);
                flash = 1;
                flashColor = Art.RED;
                shake = 1;
                fx.burst(x, y, 24, Art.RED, 260);
                say(state().isGameOver() ? "Caught." : "Caught! Back to the entrance. Lives left: " + state().getPlayer().getLives() + ".", Art.RED);
                break;
            default:
                break;
        }
    }

    private void alarm(Color color) {
        flash = 0.7;
        flashColor = color;
        shake = 0.5;
        autopilot.clear();
        heldDirection = null;
    }

    private void win() {
        Audio.play(Sound.WIN);
        SaveFiles.clearHeist();
        report = new HeistReport(state());
        earned = canvas.profile.complete(report);
        canvas.saveProfile();
        phase = Phase.WON;
        phaseAge = 0;
        boolean finale = level.id == LevelManager.count();
        buttons.clear();
        buttons.add(new Button(finale ? "OPEN THE LEDGER" : "NEXT HEIST", () -> {
            if (finale) canvas.go(new EndingScreen(canvas));
            else canvas.play(GameInitializer.initializeGame(level.id + 1, canvas.profile));
        }).style(Button.Style.PRIMARY));
        buttons.add(new Button("PLAY AGAIN", this::restart));
        buttons.add(new Button("CITY MAP", () -> canvas.go(new CampaignScreen(canvas, Math.min(LevelManager.count(), level.id + 1)))));
        setFocus(0);
    }

    private void updateResults() {
        int due = (int) Math.min(3, Math.floor((phaseAge - 0.7) / 0.35) + 1);
        if (due > starsShown) {
            starsShown = due;
            if (due == 1 || (due == 2 ? report.ledger : report.ghost)) Audio.play(Sound.STAR, 0.8 + due * 0.2, 1);
        }
        if (!stamped && phaseAge > 2.3) {
            stamped = true;
            Audio.play(Sound.STAMP);
        }
    }

    // ---- painting -------------------------------------------------------

    @Override
    void paint(Graphics2D g, double w, double h) {
        if (phase == Phase.BRIEFING && phaseAge > 0.5) {
            // Nothing moves before the first turn, so the covered scene only needs painting once.
            frozen.draw(g, "", 0, 0, w, h, p -> {
                drawScene(p, w, h);
                Art.veil(p, w, h, BRIEFING_VEIL);
            });
        } else {
            drawScene(g, w, h);
            if (phase == Phase.BRIEFING) Art.veil(g, w, h, Art.alpha(BRIEFING_VEIL, 0.88 * Art.easeOut(phaseAge / 0.45)));
        }
        if (phase == Phase.CAUGHT) drawCaught(g, w, h);
        if (phase == Phase.BRIEFING) briefing.draw(g, w, h, phaseAge, time, begin);
        if (phase == Phase.WON) drawResults(g, w, h);
    }

    private void drawScene(Graphics2D g, double w, double h) {
        TileArt.Look look = TileArt.look(level.theme);
        backdrop.draw(g, "", 0, 0, w, h, p -> Art.vertical(p, look.sky, Art.INK, 0, h, new Rectangle2D.Double(0, 0, w, h)));
        double jolt = canvas.profile.screenShake ? shake * shake * 13 : 0;
        Graphics2D world = (Graphics2D) g.create();
        world.translate(Math.sin(time * 71) * jolt, Math.cos(time * 57) * jolt);
        view.render(world, 24, 98, w - 48, h - 98 - 158);
        world.dispose();

        vignette(g, w, h);
        drawTopBar(g, w);
        drawMessage(g, w, h);
        Player p = state().getPlayer();
        String status = p.getLives() + "/" + p.getWeapon().getEffectiveness() + "/" + p.getKeys() + "/" + p.getSmokes() + "/" + p.getLures() + "/"
                + p.getDashes() + "/" + state().getRewindsLeft() + "/" + aim + view.foresight
                + state().getRewindsUsed() + state().getGadgetsUsed();
        bottomBar.draw(g, status, 0, h - 115, w, 115, layer -> drawBottomBar(layer, w, 115));
    }

    private boolean isHunted() {
        if (state().getAlarmTurns() > 0) return true;
        for (Guard guard : state().getGuards()) if (guard.isAlive() && guard.getMode() == GuardMode.CHASE) return true;
        return false;
    }

    private void vignette(Graphics2D g, double w, double h) {
        double strength = isHunted() ? 0.2 + 0.16 * Math.sin(time * 6) : 0;
        Color color = Art.RED;
        if (flash > strength) {
            strength = flash * 0.6;
            color = flashColor;
        }
        if (rewindFlash > 0) {
            strength = rewindFlash * 0.7;
            color = new Color(120, 170, 255);
            for (int i = 0; i < 9; i++) {
                double y = (time * 900 + i * 137) % h;
                Art.fill(g, new Color(190, 215, 255, (int) (70 * rewindFlash)), new Rectangle2D.Double(0, h - y, w, 3));
            }
        }
        if (strength <= 0.01) return;
        g.setPaint(new RadialGradientPaint(new Point2D.Double(w / 2, h / 2), (float) (w * 0.62), new float[]{0.5f, 1f},
                new Color[]{Art.alpha(color, 0), Art.alpha(color, strength)}));
        g.fill(new Rectangle2D.Double(0, 0, w, h));
    }

    private void drawTopBar(Graphics2D g, double w) {
        GameState s = state();

        // Top left: where we are.
        Art.goldText(g, String.format("%02d", level.id), 34, 66, 50, LEFT);
        Art.shadowText(g, level.name.toUpperCase(), 108, 46, Art.bold(24), Art.TEXT, LEFT);
        dareStatus(g, 108, 70);

        // Top center: the score.
        int need = s.getRequiredGoldToExtract();
        double barX = w / 2 - 230;
        Art.icon(g, Art.Icon.COINS, barX - 32, 46, 40 + goldPulse * 12);
        boolean open = s.isExitUnlocked();
        Art.bar(g, barX, 46, 360, 22, shownGold / need, open ? Art.GREEN : Art.GOLD);
        Art.shadowText(g, Math.round(shownGold) + " / " + need, barX, 37, Art.bold(23), open ? Art.GREEN : Art.GOLD, LEFT);
        Art.text(g, open ? "EXIT OPEN" : "TO OPEN THE EXIT", barX + 360, 36, Art.bold(15), open ? Art.GREEN : Art.MUTED, RIGHT);
        badge(g, Art.Icon.PAGE, barX + 408, 48, s.isLedgerFound(), null);
        badge(g, Art.Icon.EYE, barX + 466, 48, s.isGhostRun(), s.isGhostRun() ? Art.TEAL : new Color(110, 60, 70));

        // Top right: the clock.
        Color turnColor = s.getTurn() > level.par ? Art.MUTED : Art.TEXT;
        Art.icon(g, Art.Icon.TURN, w - 208, 48, 34, turnColor);
        Art.shadowText(g, String.valueOf(s.getTurn()), w - 182, 58, Art.bold(32), turnColor, LEFT);
        Art.text(g, "TURNS", w - 34, 42, Art.bold(15), Art.MUTED, RIGHT);
        Art.text(g, "PAR " + level.par, w - 34, 64, Art.body(17), Art.MUTED, RIGHT);
    }

    /** The Magpie's dare: gold while it would count, struck out once it cannot be met. */
    private void dareStatus(Graphics2D g, double x, double y) {
        boolean broken = level.dare.isBroken(state());
        Color color = broken ? new Color(112, 116, 146) : dareMet ? Art.GOLD : Art.MUTED;
        Composite old = Art.fade(g, broken ? 0.35 : 1);
        CityMap.seal(g, x + 9, y - 6, 9 + darePulse * 6);
        g.setComposite(old);
        double tw = Art.text(g, level.dare.title, x + 26, y, Art.body(17), color, LEFT);
        if (broken) Art.line(g, color, 1.6, x + 25, y - 6, x + 27 + tw, y - 6);
    }

    /** Marks a gadget on the heist that introduces it, until it is used for the first time. */
    private boolean isNew(Feature feature) {
        boolean used = feature == Feature.REWIND ? state().getRewindsUsed() > 0 : state().getGadgetsUsed() > 0;
        return !used && Arrays.asList(level.debuts).contains(feature);
    }

    private void drawMessage(Graphics2D g, double w, double h) {
        if (messageAge < 4.5 && phase != Phase.BRIEFING) {
            double a = Math.min(1, Math.min(messageAge * 8, (4.5 - messageAge) * 2));
            g.setFont(Art.bold(21));
            double tw = g.getFontMetrics().getStringBounds(message, g).getWidth() + 44;
            double y = h - 148 - (1 - Math.min(1, messageAge * 8)) * -10;
            Art.fill(g, new Color(10, 11, 26, (int) (225 * a)), Art.round(w / 2 - tw / 2, y, tw, 36, 36));
            Art.outline(g, Art.alpha(messageColor, 0.5 * a), 1.4, Art.round(w / 2 - tw / 2, y, tw, 36, 36));
            Art.text(g, message, w / 2, y + 25, Art.bold(21), Art.alpha(messageColor, a), CENTER);
        }
    }

    private void drawBottomBar(Graphics2D g, double w, double h) {
        GameState s = state();
        Player p = s.getPlayer();

        // Left: the thief.
        double by = h - 98;
        Art.panel(g, 24, by, 326, 78);
        int lives = Math.max(p.getLives(), 3);
        for (int i = 0; i < lives; i++) {
            Art.icon(g, Art.Icon.HEART, 54 + i * 34, by + 25, 28, i < p.getLives() ? null : new Color(60, 62, 90));
        }
        Art.icon(g, Art.Icon.BLADE, 54, by + 56, 26);
        int blade = p.getWeapon().getEffectiveness();
        Art.bar(g, 76, by + 48, 190, 16, blade / 100.0, blade > 35 ? new Color(130, 200, 255) : Art.RED);
        Art.text(g, blade + "%", 334, by + 62, Art.bold(18), Art.TEXT, RIGHT);
        for (int i = 0; i < p.getKeys(); i++) Art.icon(g, Art.Icon.KEY, 318 - i * 34, by + 25, 28);

        // Center: gadgets.
        double sx = w / 2 - 303;
        slot(g, sx, by, Art.Icon.SMOKE, "1", "SMOKE", p.getSmokes(), false, isNew(Feature.SMOKE));
        slot(g, sx + 102, by, Art.Icon.LURE, "2", "LURE", p.getLures(), aim == Aim.LURE, isNew(Feature.LURE));
        slot(g, sx + 204, by, Art.Icon.DASH, "3", "DASH", p.getDashes(), aim == Aim.DASH, isNew(Feature.DASH));
        slot(g, sx + 306, by, Art.Icon.HOURGLASS, "Z", "REWIND", s.getRewindsLeft(), false, isNew(Feature.REWIND));
        slot(g, sx + 408, by, Art.Icon.TURN, "SPACE", "WAIT", -1, false, false);
        slot(g, sx + 510, by, Art.Icon.EYE, "TAB", "FORESEE", -1, view.foresight, false);

        // Right: legend and menu keys.
        Art.panel(g, w - 350, by, 326, 78);
        legend(g, w - 332, by + 16, Art.RED, "CAUGHT");
        legend(g, w - 230, by + 16, Art.AMBER, "SPOTTED");
        legend(g, w - 120, by + 16, Art.VIOLET, "CAMERA");
        double kx = w - 332;
        kx += Art.keycap(g, "H", kx, by + 42, 26) + 7;
        kx += Art.text(g, "Guide", kx, by + 61, Art.body(17), Art.MUTED, LEFT) + 16;
        kx += Art.keycap(g, "R", kx, by + 42, 26) + 7;
        kx += Art.text(g, "Restart", kx, by + 61, Art.body(17), Art.MUTED, LEFT) + 16;
        kx += Art.keycap(g, "ESC", kx, by + 42, 26) + 7;
        Art.text(g, "Menu", kx, by + 61, Art.body(17), Art.MUTED, LEFT);
    }

    private static void badge(Graphics2D g, Art.Icon icon, double x, double y, boolean on, Color color) {
        Art.fill(g, on ? new Color(70, 62, 40, 220) : new Color(22, 24, 44, 220), Art.oval(x, y, 25, 25));
        Art.outline(g, on ? Art.GOLD : Art.LINE, 2, Art.oval(x, y, 25, 25));
        Composite old = Art.fade(g, on || color != null ? 1 : 0.25);
        Art.icon(g, icon, x, y, 30, color);
        g.setComposite(old);
    }

    private static void legend(Graphics2D g, double x, double y, Color color, String text) {
        Art.fill(g, Art.alpha(color, 0.4), Art.round(x, y, 15, 15, 4));
        Art.outline(g, color, 1.6, Art.round(x, y, 15, 15, 4));
        Art.text(g, text, x + 21, y + 13, Art.bold(14), Art.TEXT, LEFT);
    }

    private static void slot(Graphics2D g, double x, double y, Art.Icon icon, String key, String name, int count, boolean active, boolean fresh) {
        boolean usable = count != 0;
        Art.panel(g, x, y, 94, 78, active ? Art.TEAL : Art.LINE);
        if (active) Art.fill(g, Art.alpha(Art.TEAL, 0.16), Art.round(x, y, 94, 78, 22));
        Composite old = Art.fade(g, usable ? 1 : 0.3);
        Art.icon(g, icon, x + 47, y + 31, 34, icon == Art.Icon.TURN || icon == Art.Icon.EYE ? Art.TEXT : null);
        Art.text(g, name, x + 47, y + 67, Art.bold(13), Art.MUTED, CENTER);
        g.setComposite(old);
        if (fresh) {
            Art.outline(g, Art.TEAL, 2.4, Art.round(x, y, 94, 78, 22));
            Art.fill(g, Art.TEAL, Art.round(x + 24, y - 10, 44, 20, 10));
            Art.text(g, "NEW", x + 46, y + 5, Art.bold(14), Art.INK, CENTER);
        }
        Art.keycap(g, key, x - 5, y - 7, 23);
        if (count >= 0) {
            Art.fill(g, usable ? Art.GOLD : new Color(60, 62, 90), Art.oval(x + 85, y + 8, 13, 13));
            Art.text(g, String.valueOf(count), x + 85, y + 14, Art.bold(17), Art.INK, CENTER);
        }
    }

    private void drawCaught(Graphics2D g, double w, double h) {
        double t = phaseAge / CAUGHT_TIME;
        boolean over = state().isGameOver();
        double close = t < 0.5 ? Art.easeInOut(t / 0.5) : over ? 1 : 1 - Art.easeInOut((t - 0.5) / 0.5);
        double radius = Art.lerp(Math.hypot(w, h) / 2, over ? 150 : 0, close);
        double[] at = view.screenOfPlayer();
        Area mask = new Area(new Rectangle2D.Double(0, 0, w, h));
        mask.subtract(new Area(Art.oval(at[0], at[1], radius, radius)));
        Art.fill(g, new Color(5, 4, 12), mask);
        if (t < 0.85) {
            double pop = Art.easeBack(t / 0.18);
            Graphics2D s = (Graphics2D) g.create();
            s.translate(w / 2, h * 0.3);
            s.rotate(-0.06);
            s.scale(pop, pop);
            Art.shadowText(s, "CAUGHT!", 0, 0, Art.display(110), Art.alpha(Art.RED, Math.min(1, (0.85 - t) * 5)), CENTER);
            s.dispose();
        }
    }

    private void drawResults(Graphics2D g, double w, double h) {
        double in = Art.easeOut((phaseAge - 0.25) / 0.4);
        Art.veil(g, w, h, new Color(5, 6, 16, (int) (205 * in)));
        if (in <= 0) return;
        double x = w / 2 - 400;
        double y = h / 2 - 367 + (1 - in) * 60;
        Art.panel(g, x, y, 800, 724, Art.alpha(Art.GOLD, 0.7));
        Art.text(g, level.name.toUpperCase(), w / 2, y + 52, Art.bold(20), Art.TEAL, CENTER);
        Art.goldText(g, "CLEAN GETAWAY", w / 2, y + 112, 58, CENTER);

        boolean[] won = {true, report.ledger, report.ghost};
        String[] names = {"ESCAPED", "LEDGER PAGE", "NEVER SEEN"};
        for (int i = 0; i < 3; i++) {
            double sx = w / 2 + (i - 1) * 190;
            double sy = y + 205 - (i == 1 ? 14 : 0);
            Art.icon(g, Art.Icon.STAR, sx, sy, 104, new Color(38, 41, 70));
            double pop = phaseAge - 0.7 - i * 0.35;
            if (won[i] && pop > 0) {
                Art.glow(g, sx, sy, 110, Art.GOLD, 0.4);
                Art.icon(g, Art.Icon.STAR, sx, sy, 104 * Art.easeBack(pop / 0.3));
            }
            Art.text(g, names[i], sx, y + 290, Art.bold(17), won[i] ? Art.GOLD : Art.MUTED, CENTER);
        }

        double count = Art.easeOut((phaseAge - 1.4) / 0.9);
        double ry = y + 342;
        ry = row(g, x, ry, "Gold stolen", report.gold, count, true);
        ry = row(g, x, ry, "Ledger page", HeistReport.LEDGER_BONUS, count, report.ledger);
        ry = row(g, x, ry, "Never seen", HeistReport.GHOST_BONUS, count, report.ghost);
        ry = row(g, x, ry, "Within par (" + report.turns + " of " + report.par + " turns)", HeistReport.PAR_BONUS, count, report.underPar);
        ry = row(g, x, ry, "No takedowns", HeistReport.MERCY_BONUS, count, report.mercy);
        ry = row(g, x, ry, "Dare: " + level.dare.title, HeistReport.DARE_BONUS, count, report.dare);
        if (report.dare && phaseAge > 1.9) CityMap.seal(g, x + 46, ry - 41, 14 * Art.easeBack((phaseAge - 1.9) / 0.25));
        Art.line(g, Art.LINE, 1.6, x + 70, ry - 20, x + 560, ry - 20);
        Art.text(g, "Added to your purse", x + 70, ry + 14, Art.bold(23), Art.TEXT, LEFT);
        Art.text(g, "+" + Math.round(earned * count), x + 560, ry + 14, Art.bold(27), Art.GOLD, RIGHT);
        if (earned < report.payout()) {
            Art.text(g, "Replays pay only for beating your best of " + canvas.profile.record(level.id).bestPayout + ".", x + 70, ry + 42, Art.body(17), Art.MUTED, LEFT);
        }

        double stamp = phaseAge - 2.2;
        if (stamp > 0) {
            Graphics2D s = (Graphics2D) g.create();
            s.translate(x + 675, y + 440);
            s.rotate(0.16);
            double size = Art.lerp(2.6, 1, Art.easeOut(stamp / 0.18));
            s.scale(size, size);
            Color color = report.rank().equals("S") ? Art.GOLD : report.rank().equals("A") ? Art.GREEN : report.rank().equals("B") ? Art.TEAL : Art.MUTED;
            Art.outline(s, color, 6, Art.oval(0, 0, 66, 66));
            Art.outline(s, color, 2, Art.oval(0, 0, 56, 56));
            Art.text(s, report.rank(), 0, 30, Art.display(86), color, CENTER);
            s.dispose();
        }
        for (int i = 0; i < buttons.size(); i++) buttons.get(i).at(x + 40 + i * 245, y + 640, 230, 56).draw(g);
    }

    private static double row(Graphics2D g, double x, double y, String label, int value, double count, boolean earnedIt) {
        Art.text(g, label, x + 70, y, Art.body(21), earnedIt ? Art.TEXT : new Color(96, 102, 136), LEFT);
        Art.text(g, earnedIt ? "+" + Math.round(value * count) : "-", x + 560, y, Art.bold(21), earnedIt ? Art.GOLD : new Color(96, 102, 136), RIGHT);
        return y + 34;
    }

    /** For automated screenshots and tests. */
    void skipBriefing() { startPlaying(); }
    boolean isCaught() { return phase == Phase.CAUGHT; }
    void perform(char move) {
        Direction d = move == 'W' ? null : Direction.values()["UDLR".indexOf(move)];
        apply(d == null ? manager.waitTurn() : manager.movePlayer(d));
    }
}
