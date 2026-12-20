package gui;

import static gui.Art.alpha;
import static gui.Art.fill;
import static gui.Art.line;
import static gui.Art.mix;
import static gui.Art.outline;
import static gui.Art.oval;
import static gui.Art.poly;
import static gui.Art.round;

import entities.Cell;
import entities.Guard;
import entities.Laser;
import entities.SecurityCamera;
import entities.SmokeCloud;
import entities.Thief;
import enums.CellType;
import enums.Direction;
import enums.GuardMode;
import enums.ItemType;
import game.GameState;
import game.GameStateManager;
import game.LevelManager;
import game.Vision;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import world.Grid;
import world.LevelDefinition;

/** Draws a heist in progress and smooths turn-by-turn changes into motion. World units: 64 per tile. */
final class WorldView {
    private static final double T = TileArt.T;
    private static final double FEET = 50;
    static final double MOVE_TIME = 0.135;
    private static final int LIGHT_CELL = 10;

    /** Animated position of one actor. */
    private static final class Mover {
        double fromX;
        double fromY;
        double toX;
        double toY;
        double t = 1;
        double angle;
        Direction dir;
        GuardMode mood = GuardMode.PATROL;
        double moodAge = 9;
        String line = "";
        Color lineColor = Color.WHITE;
        double lineAge = 9;

        Mover(int row, int col, Direction dir) {
            this.dir = dir;
            angle = angleOf(dir);
            place(row, col, true);
        }

        void place(int row, int col, boolean snap) {
            double nx = col * T + T / 2;
            double ny = row * T + FEET;
            if (nx == toX && ny == toY && !snap) return;
            fromX = snap ? nx : x();
            fromY = snap ? ny : y();
            toX = nx;
            toY = ny;
            t = snap ? 1 : 0;
        }

        double x() { return Art.lerp(fromX, toX, Art.easeInOut(t)); }
        double y() { return Art.lerp(fromY, toY, Art.easeInOut(t)); }
        double step() { return t >= 1 ? 0 : t * Math.PI * 2; }
        int frame() { return (int) Math.round(t * 8) % 8; }
        double centerY() { return y() - FEET + T / 2; }

        void update(double dt) {
            t = Math.min(1, t + dt / MOVE_TIME);
            moodAge += dt;
            lineAge += dt;
            double delta = Math.IEEEremainder(angleOf(dir) - angle, Math.PI * 2);
            angle += delta * Math.min(1, dt * 14);
        }
    }

    final Particles particles = new Particles();
    private final GameStateManager manager;
    private final LevelDefinition level;
    private final TileArt.Look look;
    private final Map<Integer, Double> doors = new HashMap<>();
    private final List<Mover> guards = new ArrayList<>();
    private final List<Mover> rivals = new ArrayList<>();
    private Mover player;
    private int[][] threat;
    private int[][] forecast;

    private BufferedImage staticLayer;
    private BufferedImage baseLight;
    private BufferedImage light;
    private List<TileArt.Light> lamps = new ArrayList<>();

    private final Sprites.Layer threatLayer = new Sprites.Layer();
    private final Sprites.Layer forecastLayer = new Sprites.Layer();
    private int revision;
    private double time;
    private double left;
    private double top;
    private double scale = 1;

    boolean foresight;
    boolean aimingLure;
    boolean aimingDash;
    /** Tile under the mouse, or -1. */
    int hoverRow = -1;
    int hoverCol = -1;
    List<Direction> route = new ArrayList<>();

    WorldView(GameStateManager manager) {
        this.manager = manager;
        level = LevelManager.get(manager.getState().getCurrentLevelId());
        look = TileArt.look(level.theme);
        sync(true);
    }

    static double angleOf(Direction d) { return Math.atan2(d.dr, d.dc); }
    static double centerX(int col) { return col * T + T / 2; }
    static double centerY(int row) { return row * T + T / 2; }

    /** Reads the current state after a turn. With snap set, actors jump instead of walking. */
    void sync(boolean snap) {
        GameState s = manager.getState();
        if (player == null) player = new Mover(s.getPlayer().getY(), s.getPlayer().getX(), s.getPlayer().getFacing());
        player.dir = s.getPlayer().getFacing();
        player.place(s.getPlayer().getY(), s.getPlayer().getX(), snap);
        for (int i = 0; i < s.getGuards().size(); i++) {
            Guard g = s.getGuards().get(i);
            if (guards.size() <= i) guards.add(new Mover(g.getRow(), g.getCol(), g.getDirection()));
            Mover m = guards.get(i);
            m.dir = g.getDirection();
            if (m.mood != g.getMode()) {
                m.mood = g.getMode();
                m.moodAge = 0;
            }
            m.place(g.getRow(), g.getCol(), snap);
            if (snap) m.angle = angleOf(m.dir);
        }
        for (int i = 0; i < s.getThieves().size(); i++) {
            Thief thief = s.getThieves().get(i);
            if (rivals.size() <= i) rivals.add(new Mover(thief.getRow(), thief.getCol(), thief.getDirection()));
            rivals.get(i).dir = thief.getDirection();
            rivals.get(i).place(thief.getRow(), thief.getCol(), snap);
        }
        revision++;
        threat = Vision.threatMap(s);
        forecast = GameStateManager.forecast(s);
    }

    /** Moves only the player, for the moment of being caught. */
    void walkPlayer(int row, int col) { player.place(row, col, false); }
    void facePlayer(Direction d) { player.dir = d; }
    double playerX() { return player.x(); }
    double playerY() { return player.y(); }
    double[] screenOfPlayer() { return new double[]{left + player.x() * scale, top + (player.y() - 28) * scale}; }
    boolean isMoving() { return player.t < 1; }

    /** Gives a guard, or with a negative index a rival, something to say. */
    void speak(int index, String text, Color color) {
        List<Mover> cast = index < 0 ? rivals : guards;
        int at = index < 0 ? -index - 1 : index;
        if (at >= cast.size()) return;
        Mover m = cast.get(at);
        m.line = text;
        m.lineColor = color;
        m.lineAge = 0;
    }

    private static boolean isSpeaking(Mover m) { return m.lineAge < 1.2 + m.line.length() * 0.05; }

    /** Threat to a tile this turn. */
    int threatAt(int row, int col) { return threat[row][col]; }

    void update(double dt) {
        time += dt;
        player.update(dt);
        for (Mover m : guards) m.update(dt);
        for (Mover m : rivals) m.update(dt);
        Grid grid = manager.getState().getGrid();
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.typeAt(r, c) == CellType.DOOR_OPEN) doors.merge(r * 100 + c, dt * 4, (a, b) -> Math.min(1, a + b));
                else if (grid.typeAt(r, c) == CellType.DOOR) doors.put(r * 100 + c, 0.0);
            }
        }
        particles.update(dt);
    }

    /** Converts screen coordinates to a tile, or null outside the board. */
    int[] tileAt(double x, double y) {
        int c = (int) Math.floor((x - left) / scale / T);
        int r = (int) Math.floor((y - top) / scale / T);
        return manager.getState().getGrid().isInside(r, c) ? new int[]{r, c} : null;
    }

    // ---- frame ----------------------------------------------------------

    void render(Graphics2D target, double x, double y, double w, double h) {
        GameState s = manager.getState();
        Grid grid = s.getGrid();
        double worldW = grid.getCols() * T;
        double worldH = grid.getRows() * T;
        scale = Math.min(w / worldW, h / worldH);
        left = x + (w - worldW * scale) / 2;
        top = y + (h - worldH * scale) / 2;

        Graphics2D g = (Graphics2D) target.create();
        drawStatic(g, worldW, worldH);
        g.translate(left, top);
        g.scale(scale, scale);
        Shape clip = g.getClip();
        g.clip(new Rectangle2D.Double(0, 0, worldW, worldH));

        drawDarkness(g, s, worldW, worldH);
        Composite solid = Art.fade(g, 0.88 + 0.12 * Math.sin(time * 4));
        threatLayer.draw(g, revision + "", 0, 0, worldW, worldH, p -> drawThreats(p, grid));
        g.setComposite(solid);
        if (foresight) forecastLayer.draw(g, revision + "", 0, 0, worldW, worldH, p -> drawForecast(p, grid));
        drawGuides(g, s);
        drawFixtures(g, s);
        for (Laser laser : s.getLasers()) drawLaser(g, laser, s.getTurn());
        g.setClip(clip);
        drawActors(g, s);
        for (SmokeCloud cloud : s.getSmoke()) drawSmoke(g, cloud);
        for (SecurityCamera camera : s.getCameras()) {
            ActorArt.camera(g, centerX(camera.getCol()), centerY(camera.getRow()) + 4,
                    angleOf(camera.directionAt(s.getTurn())), time, camera.isDisabled());
        }
        particles.draw(g);
        g.dispose();
    }

    /** Paints walls and floors once per size at full device resolution, then reuses the picture. */
    private void drawStatic(Graphics2D g, double worldW, double worldH) {
        AffineTransform screen = g.getTransform();
        double device = screen.getScaleX() * scale;
        int w = Math.max(1, (int) Math.round(worldW * device));
        int h = Math.max(1, (int) Math.round(worldH * device));
        if (staticLayer == null || staticLayer.getWidth() != w || staticLayer.getHeight() != h) {
            staticLayer = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D p = staticLayer.createGraphics();
            Art.quality(p);
            p.scale(w / worldW, h / worldH);
            lamps = new TileArt(manager.getState().getGrid(), level.theme).paint(p);
            for (TileArt.Light lamp : lamps) Art.glow(p, lamp.x, lamp.y, lamp.radius * 0.62, lamp.color, 0.3);
            p.dispose();
            buildBaseLight();
        }
        Point2D corner = screen.transform(new Point2D.Double(left, top), null);
        g.setTransform(AffineTransform.getTranslateInstance(Math.round(corner.getX()), Math.round(corner.getY())));
        g.drawImage(staticLayer, 0, 0, null);
        g.setTransform(screen);
    }

    // ---- lighting -------------------------------------------------------

    /** Darkness with the fixed lamps already cut out. Moving lights are cut from a copy each frame. */
    private void buildBaseLight() {
        Grid grid = manager.getState().getGrid();
        int w = grid.getCols() * LIGHT_CELL;
        int h = grid.getRows() * LIGHT_CELL;
        baseLight = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        light = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = baseLight.createGraphics();
        g.setColor(look.ambient);
        g.fillRect(0, 0, w, h);
        g.scale(LIGHT_CELL / T, LIGHT_CELL / T);
        g.setComposite(AlphaComposite.DstOut);
        for (TileArt.Light lamp : lamps) cut(g, lamp.x, lamp.y, lamp.radius, 0.9, null);
        g.dispose();
    }

    private static void cut(Graphics2D g, double x, double y, double radius, double strength, Shape shape) {
        g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), (float) radius, new float[]{0f, 0.5f, 1f},
                new Color[]{alpha(Color.BLACK, strength), alpha(Color.BLACK, strength * 0.6), alpha(Color.BLACK, 0)}));
        g.fill(shape == null ? oval(x, y, radius, radius) : shape);
    }

    private void drawDarkness(Graphics2D g, GameState s, double worldW, double worldH) {
        Graphics2D p = light.createGraphics();
        p.setComposite(AlphaComposite.Src);
        p.drawImage(baseLight, 0, 0, null);
        p.scale(LIGHT_CELL / T, LIGHT_CELL / T);
        p.setComposite(AlphaComposite.DstOut);
        cut(p, player.x(), player.centerY(), 210, 0.85, null);
        if (s.isExitUnlocked()) cut(p, centerX(s.getExitCol()), centerY(s.getExitRow()), 170, 0.9, null);

        List<Object[]> beams = new ArrayList<>();
        for (int i = 0; i < s.getGuards().size(); i++) {
            Guard guard = s.getGuards().get(i);
            if (!guard.isAlive()) continue;
            Mover m = guards.get(i);
            double reach = (guard.getVisionRange() + 0.5) * T;
            Shape beam = clipToSeen(beam(s, m.x(), m.centerY(), m.angle, reach, 0), Vision.of(s, guard), m.x(), m.centerY());
            cut(p, m.x(), m.centerY(), reach, 0.9, beam);
            cut(p, m.x(), m.centerY(), 80, 0.7, null);
            Color color = guard.getMode() == GuardMode.CHASE ? Art.RED : guard.getMode() == GuardMode.INVESTIGATE
                    || guard.getMode() == GuardMode.SEARCH ? Art.AMBER : new Color(255, 232, 170);
            beams.add(new Object[]{beam, m.x(), m.centerY(), reach, color});
        }
        for (SecurityCamera camera : s.getCameras()) {
            if (camera.isDisabled()) continue;
            double cx = centerX(camera.getCol());
            double cy = centerY(camera.getRow());
            double reach = (camera.getRange() + 0.5) * T;
            Shape sweep = beam(s, cx, cy, angleOf(camera.directionAt(s.getTurn())), reach, T * 0.6);
            beams.add(new Object[]{clipToSeen(sweep, Vision.of(s, camera), cx, cy), cx, cy, reach, Art.VIOLET});
        }
        p.dispose();

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(light, 0, 0, (int) worldW, (int) worldH, null);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        for (Object[] b : beams) {
            Color color = (Color) b[4];
            g.setPaint(new RadialGradientPaint(new Point2D.Double((double) b[1], (double) b[2]), (float) (double) b[3],
                    new float[]{0f, 0.6f, 1f}, new Color[]{alpha(color, 0.42), alpha(color, 0.16), alpha(color, 0)}));
            g.fill((Shape) b[0]);
        }
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }

    /** Keeps light off tiles the viewer cannot see, so the picture never disagrees with the rules. */
    private static Shape clipToSeen(Shape beam, List<Vision.Tile> seen, double x, double y) {
        Area area = new Area(new Rectangle2D.Double(x - T / 2, y - T / 2, T, T));
        for (Vision.Tile tile : seen) area.add(new Area(new Rectangle2D.Double(tile.col * T, tile.row * T, T, T)));
        area.intersect(new Area(beam));
        return area;
    }

    /** A light cone cut off by walls, crates, closed doors and smoke. */
    private static Shape beam(GameState s, double x, double y, double angle, double reach, double skip) {
        Path2D path = new Path2D.Double();
        path.moveTo(x, y);
        for (int i = 0; i <= 26; i++) {
            double a = angle + (i / 26.0 - 0.5) * 1.02;
            double dx = Math.cos(a) * 7;
            double dy = Math.sin(a) * 7;
            double px = x;
            double py = y;
            for (double d = 0; d < reach; d += 7) {
                px += dx;
                py += dy;
                int r = (int) Math.floor(py / T);
                int c = (int) Math.floor(px / T);
                if (d > skip && (s.getGrid().blocksSight(r, c) || s.isSmoke(r, c))) break;
            }
            path.lineTo(px, py);
        }
        path.closePath();
        return path;
    }

    // ---- threat tiles ---------------------------------------------------

    private static Color threatColor(int level) {
        return level == Vision.CATCH ? Art.RED : level == Vision.SPOT ? Art.AMBER : Art.VIOLET;
    }

    private void drawThreats(Graphics2D g, Grid grid) {
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                int level = threat[r][c];
                double x = c * T;
                double y = r * T;
                if (level > 0) {
                    Color color = threatColor(level);
                    fill(g, alpha(color, (level == Vision.CATCH ? 0.4 : 0.26)), new Rectangle2D.Double(x, y, T, T));
                    if (level == Vision.CATCH) {
                        for (int i = 0; i < 4; i++) line(g, alpha(color, 0.34), 3, x + i * 16 + 2, y + 14, x + i * 16 + 14, y + 2);
                        for (int i = 0; i < 4; i++) line(g, alpha(color, 0.34), 3, x + i * 16 + 2, y + 62, x + i * 16 + 14, y + 50);
                    } else if (level == Vision.CAMERA) {
                        for (int i = 0; i < 4; i++) line(g, alpha(color, 0.3), 2, x + 4, y + 8 + i * 16, x + 60, y + 8 + i * 16);
                    }
                    edge(g, color, level, r - 1, c, x, y, x + T, y);
                    edge(g, color, level, r + 1, c, x, y + T, x + T, y + T);
                    edge(g, color, level, r, c - 1, x, y, x, y + T);
                    edge(g, color, level, r, c + 1, x + T, y, x + T, y + T);
                }
            }
        }
    }

    private void drawForecast(Graphics2D g, Grid grid) {
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 4, new float[]{9, 7}, 0));
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (forecast[r][c] == 0) continue;
                g.setColor(alpha(mix(threatColor(forecast[r][c]), Color.WHITE, 0.45), 0.9));
                g.draw(round(c * T + 8, r * T + 8, 48, 48, 10));
            }
        }
    }

    private void edge(Graphics2D g, Color color, int level, int r, int c, double x1, double y1, double x2, double y2) {
        boolean inside = r >= 0 && c >= 0 && r < threat.length && c < threat[0].length;
        if (!inside || threat[r][c] < level) line(g, alpha(color, 0.85), 2.6, x1, y1, x2, y2);
    }

    /** Mouse route, gadget aiming and patrol intentions. */
    private void drawGuides(Graphics2D g, GameState s) {
        int pr = s.getPlayer().getY();
        int pc = s.getPlayer().getX();
        if (aimingLure || aimingDash) {
            for (Direction d : Direction.values()) {
                int[] spot = aimingLure ? manager.lureLanding(d) : manager.canDash(d) ? new int[]{pr + d.dr * 2, pc + d.dc * 2} : null;
                if (spot == null) continue;
                Color color = aimingLure ? Art.GOLD : Art.TEAL;
                double x = centerX(spot[1]);
                double y = centerY(spot[0]);
                double span = Math.hypot(x - centerX(pc), y - centerY(pr));
                for (double k = 26; k < span - 20; k += 15) {
                    double f = k / span;
                    double arc = aimingLure ? Math.sin(f * Math.PI) * 22 : 0;
                    fill(g, alpha(color, 0.8), oval(Art.lerp(centerX(pc), x, f), Art.lerp(centerY(pr), y, f) - arc, 3, 3));
                }
                outline(g, color, 3, oval(x, y, 17 + 3 * Math.sin(time * 6), 17 + 3 * Math.sin(time * 6)));
                fill(g, alpha(color, 0.25), oval(x, y, 15, 15));
                double cx = centerX(pc) + d.dc * 40;
                double cy = centerY(pr) + d.dr * 40;
                chevron(g, cx, cy, angleOf(d), color, true);
            }
        } else if (hoverRow >= 0 && s.getGrid().isWalkable(hoverRow, hoverCol)) {
            int r = pr;
            int c = pc;
            for (Direction d : route) {
                r += d.dr;
                c += d.dc;
                fill(g, alpha(threat[r][c] > 0 ? Art.RED : Art.TEAL, 0.85), oval(centerX(c), centerY(r), 4.5, 4.5));
            }
            outline(g, alpha(Color.WHITE, 0.7), 2.4, round(hoverCol * T + 4, hoverRow * T + 4, 56, 56, 12));
        }
        for (int i = 0; i < s.getGuards().size(); i++) {
            Guard guard = s.getGuards().get(i);
            if (!guard.isAlive() || guard.getMode() != GuardMode.PATROL) continue;
            Guard next = new Guard(guard);
            next.patrolStep();
            boolean moves = next.getRow() != guard.getRow() || next.getCol() != guard.getCol();
            if (!moves && next.getDirection() == guard.getDirection()) continue;
            Mover m = guards.get(i);
            Direction d = next.getDirection();
            chevron(g, m.x() + d.dc * 42, m.centerY() + d.dr * 42, angleOf(d), Color.WHITE, moves);
        }
    }

    private static void chevron(Graphics2D g, double x, double y, double angle, Color color, boolean solid) {
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        g.rotate(angle);
        Path2D arrow = poly(-6, -10, 8, 0, -6, 10, -2, 0);
        if (solid) {
            outline(g, new Color(0, 0, 0, 130), 3.5, arrow);
            fill(g, alpha(color, 0.9), arrow);
        } else {
            outline(g, alpha(color, 0.9), 2, arrow);
        }
        g.setTransform(old);
    }

    // ---- objects --------------------------------------------------------

    private void drawFixtures(Graphics2D g, GameState s) {
        Grid grid = s.getGrid();
        boolean linked = false;
        for (Laser laser : s.getLasers()) linked |= laser.getGroup() > 0 && !laser.isDisabled();
        for (SecurityCamera camera : s.getCameras()) linked |= camera.getGroup() > 0 && !camera.isDisabled();
        ActorArt.entrance(g, s.getStartCol() * T, s.getStartRow() * T);
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                Cell cell = grid.getCell(r, c);
                double x = c * T;
                double y = r * T;
                switch (cell.getType()) {
                    case DOOR:
                    case DOOR_OPEN:
                        ActorArt.door(g, x, y, doors.getOrDefault(r * 100 + c, cell.getType() == CellType.DOOR ? 0.0 : 1.0), look.trim, time);
                        break;
                    case TERMINAL: ActorArt.terminal(g, x, y, time, !linked); break;
                    case EXIT: ActorArt.exit(g, x, y, time, s.isExitUnlocked()); break;
                    default: break;
                }
                if (cell.getItem() != ItemType.NONE) ActorArt.item(g, cell.getItem(), x + 32, y + 32, time);
            }
        }
    }

    private void drawLaser(Graphics2D g, Laser laser, int turn) {
        double x1 = laser.getCol() * T + (laser.isHorizontal() ? 2 : 32);
        double y1 = laser.getRow() * T + (laser.isHorizontal() ? 32 : 2);
        double x2 = laser.isHorizontal() ? (laser.getCol() + laser.getLength()) * T - 2 : x1;
        double y2 = laser.isHorizontal() ? y1 : (laser.getRow() + laser.getLength()) * T - 2;
        boolean on = laser.isActiveAt(turn);
        boolean next = laser.isActiveAt(turn + 1);
        if (on) {
            double flicker = 0.85 + 0.15 * Math.sin(time * 31);
            for (int i = -1; i <= 1; i++) {
                double ox = laser.isHorizontal() ? 0 : i * 11;
                double oy = laser.isHorizontal() ? i * 11 : 0;
                line(g, alpha(Art.RED, 0.2 * flicker), 13, x1 + ox, y1 + oy, x2 + ox, y2 + oy);
                line(g, alpha(Art.RED, 0.9 * flicker), 3.6, x1 + ox, y1 + oy, x2 + ox, y2 + oy);
                line(g, new Color(255, 226, 226), 1.3, x1 + ox, y1 + oy, x2 + ox, y2 + oy);
            }
        } else if (!laser.isDisabled()) {
            g.setColor(alpha(Art.RED, next ? 0.4 + 0.4 * Art.wave(time, 14) : 0.3));
            g.setStroke(new BasicStroke(next ? 2.6f : 1.6f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 4, new float[]{5, 8}, 0));
            g.draw(new java.awt.geom.Line2D.Double(x1, y1, x2, y2));
        }
        for (int end = 0; end < 2; end++) {
            double ex = end == 0 ? x1 : x2;
            double ey = end == 0 ? y1 : y2;
            double w = laser.isHorizontal() ? 8 : 34;
            double h = laser.isHorizontal() ? 34 : 8;
            fill(g, new Color(14, 14, 28), round(ex - w / 2 - 1.5, ey - h / 2 - 1.5, w + 3, h + 3, 5));
            fill(g, new Color(134, 142, 176), round(ex - w / 2, ey - h / 2, w, h, 4));
            fill(g, laser.isDisabled() ? new Color(60, 64, 84) : on ? Art.RED : new Color(120, 50, 60), oval(ex, ey, 2.8, 2.8));
        }
    }

    private void drawActors(Graphics2D g, GameState s) {
        for (int i = 0; i < s.getGuards().size(); i++) {
            Guard guard = s.getGuards().get(i);
            if (!guard.isAlive()) ActorArt.body(g, guard.getType(), guards.get(i).toX, guards.get(i).toY - 6, time, guard.isBodyFound());
        }
        List<Runnable> draws = new ArrayList<>();
        List<Double> depths = new ArrayList<>();
        for (int i = 0; i < s.getGuards().size(); i++) {
            Guard guard = s.getGuards().get(i);
            Mover m = guards.get(i);
            if (guard.isAlive()) {
                boolean chasing = guard.getMode() == GuardMode.CHASE;
                int frame = m.frame();
                insert(draws, depths, m.y(), () -> figure(g, "guard" + guard.getType() + m.dir + frame + chasing, m, breath(frame),
                        p -> ActorArt.guard(p, guard.getType(), 50, 90, m.dir, frame * Math.PI / 4, 1, chasing)));
            }
        }
        for (int i = 0; i < s.getThieves().size(); i++) {
            Thief thief = s.getThieves().get(i);
            Mover m = rivals.get(i);
            int frame = m.frame();
            if (thief.isAlive()) {
                insert(draws, depths, m.y(), () -> figure(g, "rival" + thief.getGold() + m.dir + frame, m, breath(frame),
                        p -> ActorArt.rival(p, 50, 90, m.dir, frame * Math.PI / 4, 1, thief.getGold())));
            }
        }
        boolean hidden = s.getGrid().typeAt(s.getPlayer().getY(), s.getPlayer().getX()) == CellType.SHADOW && !isMoving();
        insert(draws, depths, player.y() + 0.1, () -> {
            outline(g, alpha(Art.TEAL, 0.5 + 0.25 * Math.sin(time * 4)), 2.4, oval(player.x(), player.y(), 23, 9));
            ActorArt.player(g, player.x(), player.y(), player.dir, player.step(), time, hidden);
        });
        for (Runnable draw : draws) draw.run();
        for (int i = 0; i < s.getGuards().size(); i++) {
            Guard guard = s.getGuards().get(i);
            if (guard.isAlive() && !isSpeaking(guards.get(i))) bubble(g, guards.get(i), guard.getMode());
        }
        for (int i = 0; i < s.getGuards().size(); i++) if (s.getGuards().get(i).isAlive()) speech(g, guards.get(i));
        for (int i = 0; i < s.getThieves().size(); i++) if (s.getThieves().get(i).isAlive()) speech(g, rivals.get(i));
    }

    /** Idle figures breathe a little; walking ones already bob. */
    private double breath(int frame) { return frame == 0 ? Math.sin(time * 2.2) * 0.8 : 0; }

    private static void figure(Graphics2D g, String key, Mover m, double lift, Sprites.Painter painter) {
        Sprites.draw(g, key, m.x() - 50, m.y() - 90 - lift, 100, 110, painter);
    }

    private static void insert(List<Runnable> draws, List<Double> depths, double depth, Runnable draw) {
        int at = 0;
        while (at < depths.size() && depths.get(at) <= depth) at++;
        depths.add(at, depth);
        draws.add(at, draw);
    }

    /** A speech bubble above a figure, kept inside the board. */
    private void speech(Graphics2D g, Mover m) {
        if (!isSpeaking(m)) return;
        g.setFont(Art.bold(19));
        double w = g.getFontMetrics().getStringBounds(m.line, g).getWidth() + 24;
        double x = m.x();
        double y = Math.max(22, m.y() - 92);
        double shift = Art.clamp(0, w / 2 + 4 - x, manager.getState().getGrid().getCols() * T - w / 2 - 4 - x);
        double pop = Art.easeBack(m.lineAge / 0.18);
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        g.scale(pop, pop);
        fill(g, new Color(10, 9, 22), round(shift - w / 2 - 2.5, -18.5, w + 5, 35, 17));
        fill(g, new Color(10, 9, 22), poly(-9, 14, 9, 14, 0, 28));
        fill(g, m.lineColor, round(shift - w / 2, -16, w, 30, 14));
        fill(g, m.lineColor, poly(-6, 13, 6, 13, 0, 23));
        Art.text(g, m.line, shift, 6, Art.bold(19), new Color(20, 12, 24), Art.Align.CENTER);
        g.setTransform(old);
    }

    private void bubble(Graphics2D g, Mover m, GuardMode mode) {
        if (mode == GuardMode.PATROL || mode == GuardMode.RETURN) return;
        boolean chase = mode == GuardMode.CHASE;
        double pop = Art.easeBack(m.moodAge / 0.25);
        double y = m.y() - 88 + Math.sin(time * 5) * 2;
        AffineTransform old = g.getTransform();
        g.translate(m.x(), y);
        g.scale(pop, pop);
        Color color = chase ? Art.RED : Art.AMBER;
        fill(g, new Color(10, 9, 22), oval(0, 0, 15.5, 15.5));
        fill(g, new Color(10, 9, 22), poly(-6, 12, 6, 12, 0, 23));
        fill(g, color, oval(0, 0, 13, 13));
        fill(g, color, poly(-4, 11, 4, 11, 0, 19));
        Art.text(g, chase ? "!" : "?", 0, 8, Art.bold(23), new Color(20, 12, 24), Art.Align.CENTER);
        g.setTransform(old);
    }

    private void drawSmoke(Graphics2D g, SmokeCloud cloud) {
        double strength = Math.min(1, cloud.getTurnsLeft() / 2.0);
        int[][] offsets = {{0, 0}, {-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] offset : offsets) {
            int r = cloud.getRow() + offset[0];
            int c = cloud.getCol() + offset[1];
            if (!manager.getState().getGrid().isWalkable(r, c)) continue;
            for (int i = 0; i < 5; i++) {
                double a = time * 0.5 + i * 1.3 + r + c;
                double tone = 0.74 + 0.2 * Art.hash(r, c, i);
                fill(g, new Color((int) (190 * tone), (int) (200 * tone), (int) (232 * tone), (int) (112 * strength)),
                        oval(centerX(c) + Math.cos(a) * 16, centerY(r) + Math.sin(a * 1.3) * 13 - 6, 23 + 3 * Math.sin(a * 2), 21));
            }
        }
    }
}
