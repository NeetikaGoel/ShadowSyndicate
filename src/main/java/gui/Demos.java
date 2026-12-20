package gui;

import static gui.Art.Align.CENTER;
import static gui.Art.alpha;
import static gui.Art.fill;
import static gui.Art.glow;
import static gui.Art.line;
import static gui.Art.outline;
import static gui.Art.oval;
import static gui.Art.poly;
import static gui.Art.round;
import static gui.Art.vertical;

import enums.Direction;
import enums.Feature;
import enums.GuardType;
import enums.ItemType;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

/**
 * Little looping plays that show what a tool or a danger does, acted by the same characters as the game. They are
 * used by the Black Market, the briefings and the field guide, and need no input.
 */
final class Demos {
    private static final double FLOOR = 70;
    private static final double FEET = 116;
    private static final double TOP = FLOOR + 2;
    private static final Color WARM = new Color(255, 232, 170);

    private Demos() { }

    /** Plays a scene inside a box. The stage is 160 units high and as wide as the box allows; x = 0 is the middle. */
    static void play(Graphics2D target, Feature feature, double x, double y, double w, double h, double time) {
        Graphics2D g = (Graphics2D) target.create();
        g.clip(round(x, y, w, h, 16));
        double scale = Math.max(h / 160, Math.min(w / 400, h / 140));
        g.translate(x + w / 2, y + h - 160 * scale);
        g.scale(scale, scale);
        double half = w / 2 / scale;
        set(g, feature, half, time);
        act(g, feature, half, time);
        g.dispose();
    }

    // ---- timeline helpers -----------------------------------------------

    /** Position along time, position pairs, easing between them. */
    private static double path(double t, double... keys) {
        if (t <= keys[0]) return keys[1];
        for (int i = 2; i < keys.length; i += 2) {
            if (t < keys[i]) return Art.lerp(keys[i - 1], keys[i + 1], (t - keys[i - 2]) / (keys[i] - keys[i - 2]));
        }
        return keys[keys.length - 1];
    }

    private static boolean between(double t, double from, double to) { return t >= from && t < to; }
    private static double since(double t, double from, double length) { return Art.clamp((t - from) / length, 0, 1); }

    /** The thief walks whenever its path is moving, and faces that way. */
    private static void hero(Graphics2D g, double t, double time, boolean hidden, double... keys) {
        double x = path(t, keys);
        double d = path(t + 0.05, keys) - path(t - 0.05, keys);
        Direction dir = d < -0.2 ? Direction.LEFT : d > 0.2 ? Direction.RIGHT : lastHeading(t, keys);
        ActorArt.player(g, x, FEET, dir, Math.abs(d) > 0.2 ? time * 13 : 0, time, hidden);
    }

    private static Direction lastHeading(double t, double... keys) {
        Direction dir = Direction.RIGHT;
        for (int i = 2; i < keys.length && keys[i - 2] < t; i += 2) {
            if (keys[i + 1] < keys[i - 1]) dir = Direction.LEFT;
            else if (keys[i + 1] > keys[i - 1]) dir = Direction.RIGHT;
        }
        return dir;
    }

    private static void guard(Graphics2D g, GuardType type, double x, Direction dir, boolean walking, double time, boolean alert) {
        int frame = walking ? (int) (time * 11) % 8 : 0;
        Sprites.draw(g, "demo" + type + dir + frame + alert, x - 50, FEET - 90, 100, 110,
                p -> ActorArt.guard(p, type, 50, 90, dir, frame * Math.PI / 4, 1, alert));
    }

    /** Light and danger tiles in front of a guard. Length is in tiles and may be cut short by smoke. */
    private static void cone(Graphics2D g, double x, int side, double tiles, int range, Color color) {
        double reach = tiles * 64;
        for (int i = 0; i < Math.min(range, Math.ceil(tiles)); i++) {
            double width = Math.min(64, reach - i * 64);
            double left = side > 0 ? x + 32 + i * 64 : x - 32 - i * 64 - width;
            Color tile = color != null ? color : i < 2 ? Art.RED : Art.AMBER;
            fill(g, alpha(tile, 0.3), new Rectangle2D.Double(left, TOP + 8, width, 48));
            outline(g, alpha(tile, 0.75), 1.8, new Rectangle2D.Double(left + 1, TOP + 9, width - 2, 46));
        }
        g.setPaint(new java.awt.GradientPaint((float) x, 0, alpha(color == null ? WARM : color, 0.5), (float) (x + side * (reach + 32)), 0, alpha(WARM, 0)));
        g.fill(poly(x + side * 14, FEET - 22, x + side * (reach + 32), FEET - 58, x + side * (reach + 32), FEET + 12));
    }

    private static void say(Graphics2D g, double x, String text, Color color, double pop) {
        if (pop <= 0) return;
        double size = Art.easeBack(pop / 0.2);
        Graphics2D p = (Graphics2D) g.create();
        p.translate(x, FEET - 86);
        p.scale(size, size);
        p.setFont(Art.bold(16));
        double w = p.getFontMetrics().getStringBounds(text, p).getWidth() + 18;
        java.awt.Rectangle stage = g.getClipBounds();
        double shift = Art.clamp(0, stage.x + w / 2 + 6 - x, stage.x + stage.width - w / 2 - 6 - x);
        fill(p, new Color(10, 9, 22), round(shift - w / 2 - 2, -14, w + 4, 28, 14));
        fill(p, new Color(10, 9, 22), poly(-7, 12, 7, 12, 0, 22));
        fill(p, color, round(shift - w / 2, -12, w, 24, 12));
        fill(p, color, poly(-5, 11, 5, 11, 0, 18));
        Art.text(p, text, shift, 6, Art.bold(16), new Color(20, 12, 24), CENTER);
        p.dispose();
    }

    /** Text that jumps out and floats away. */
    private static void shout(Graphics2D g, double t, double at, double x, double y, String text, Color color, double size) {
        double age = t - at;
        if (age < 0 || age > 1.1) return;
        Graphics2D p = (Graphics2D) g.create();
        p.translate(x, y - age * 20);
        double pop = Art.easeBack(age / 0.18);
        p.scale(pop, pop);
        Art.shadowText(p, text, 0, 0, Art.bold(size), alpha(color, Math.min(1, (1.1 - age) * 3)), CENTER);
        p.dispose();
    }

    private static void ring(Graphics2D g, double t, double at, double x, double y, double size, Color color) {
        double k = (t - at) / 0.7;
        if (k <= 0 || k >= 1) return;
        outline(g, alpha(color, 1 - k), 4 * (1 - k) + 1, oval(x, y, size * Art.easeOut(k), size * 0.6 * Art.easeOut(k)));
    }

    private static void sparks(Graphics2D g, double t, double at, double x, double y, Color color) {
        double k = (t - at) / 0.6;
        if (k <= 0 || k >= 1) return;
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6 + at;
            double r = 12 + 44 * Art.easeOut(k) * (0.6 + 0.4 * Art.hash(i, 1, 4));
            line(g, alpha(color, 1 - k), 3 * (1 - k) + 0.6, x + Math.cos(a) * r, y + Math.sin(a) * r * 0.8, x + Math.cos(a) * (r + 9), y + Math.sin(a) * (r + 9) * 0.8);
        }
    }

    /** Gold on the floor that flies up when it is taken. */
    private static void gold(Graphics2D g, double t, double taken, double x, ItemType item, int value, double time) {
        if (t < taken) ActorArt.item(g, item, x, FEET - 18, time);
        sparks(g, t, taken, x, FEET - 24, Art.GOLD);
        shout(g, t, taken, x, FEET - 70, "+" + value, Art.GOLD, 24);
    }

    private static void smoke(Graphics2D g, double x, double strength, double time) {
        if (strength <= 0) return;
        for (int i = 0; i < 16; i++) {
            double a = time * 0.5 + i * 1.7;
            int tone = (int) (150 + 60 * Art.hash(i, 3, 5));
            fill(g, new Color(tone, tone + 8, Math.min(255, tone + 34), (int) (105 * strength)),
                    oval(x + (i % 8 - 3.5) * 22 + Math.cos(a) * 12, FEET - 26 + (i / 8) * 18 + Math.sin(a * 1.3) * 12, 30, 25));
        }
    }

    private static void beam(Graphics2D g, double x, double power, boolean warn, double time) {
        for (int i = 0; i < 2; i++) {
            double y = i == 0 ? TOP : 148;
            fill(g, new Color(14, 14, 28), round(x - 16, y - 6, 32, 12, 5));
            fill(g, new Color(134, 142, 176), round(x - 14, y - 4, 28, 8, 4));
            fill(g, power > 0 ? Art.RED : new Color(100, 50, 60), oval(x, y, 3, 3));
        }
        if (power > 0) {
            for (int i = -1; i <= 1; i++) {
                line(g, alpha(Art.RED, 0.22 * power), 11, x + i * 8, TOP + 4, x + i * 8, 144);
                line(g, alpha(Art.RED, (0.8 + 0.2 * Math.sin(time * 31)) * power), 3, x + i * 8, TOP + 4, x + i * 8, 144);
                line(g, alpha(new Color(255, 226, 226), power), 1.1, x + i * 8, TOP + 4, x + i * 8, 144);
            }
        } else if (warn && time % 0.2 < 0.1) {
            line(g, alpha(Art.RED, 0.6), 1.6, x, TOP + 4, x, 144);
        }
    }

    private static void meter(Graphics2D g, double value, Color color, String label) {
        Art.icon(g, Art.Icon.BLADE, -86, 22, 24);
        Art.bar(g, -68, 15, 120, 14, value, color);
        Art.text(g, label, 62, 27, Art.bold(15), Art.TEXT, Art.Align.LEFT);
    }

    // ---- scenery --------------------------------------------------------

    private static void set(Graphics2D g, Feature feature, double half, double time) {
        TileArt.Look look = TileArt.look(theme(feature));
        vertical(g, Art.mix(look.sky, Color.BLACK, 0.25), Art.shade(look.face, 0.62), -20, FLOOR, new Rectangle2D.Double(-half, -20, half * 2, FLOOR + 20));
        int first = (int) Math.floor(-half / 64) - 1;
        int last = (int) Math.ceil(half / 64);
        for (int i = first; i <= last; i++) {
            double x = i * 64;
            fill(g, alpha(Color.BLACK, 0.18), new Rectangle2D.Double(x, 0, 3, FLOOR));
            if (Math.floorMod(i, 3) == 1) {
                glow(g, x + 32, 30, 74, look.light, 0.4 + 0.04 * Math.sin(time * 7 + i));
                fill(g, Art.mix(look.light, Color.WHITE, 0.4), oval(x + 32, 30, 5, 7));
                line(g, new Color(20, 16, 30), 2, x + 32, 12, x + 32, 22);
            }
            for (int row = 0; row < 2; row++) {
                fill(g, Math.floorMod(i + row, 2) == 0 ? look.floor : look.floorAlt, new Rectangle2D.Double(x, FLOOR + row * 64 - 8, 64, 64));
                outline(g, look.seam, 1.3, new Rectangle2D.Double(x, FLOOR + row * 64 - 8, 64, 64));
            }
        }
        fill(g, look.trim, new Rectangle2D.Double(-half, FLOOR - 12, half * 2, 4));
        fill(g, look.faceDark, new Rectangle2D.Double(-half, FLOOR - 8, half * 2, 7));
        fill(g, new Color(6, 6, 20, 120), new Rectangle2D.Double(-half, -20, half * 2, 200));
    }

    private static world.LevelDefinition.Theme theme(Feature feature) {
        switch (feature) {
            case SMOKE: case SENTRY: case SECOND_WIND: return world.LevelDefinition.Theme.MANSION;
            case LASER: case DASH: case CAMERA: case TERMINAL: return world.LevelDefinition.Theme.MUSEUM;
            case KEYCARD: case CAPTAIN: case MEMORY: case TAKEDOWN: case KEEN_BLADE: return world.LevelDefinition.Theme.FOUNDRY;
            case IDOL: return world.LevelDefinition.Theme.VAULT;
            default: return world.LevelDefinition.Theme.STREET;
        }
    }

    // ---- scenes ---------------------------------------------------------

    private static void act(Graphics2D g, Feature feature, double half, double time) {
        double off = half + 50;
        switch (feature) {
            case WATCHMAN: watchman(g, time % 6, time, off); break;
            case TAKEDOWN: takedown(g, time % 5, time, off, false); break;
            case KEEN_BLADE: takedown(g, time % 5, time, off, true); break;
            case SHADOW: shadow(g, time % 5.4, time, off); break;
            case REWIND: rewind(g, time % 6.4, time, half); break;
            case LURE: lure(g, time % 6, time, off); break;
            case KEYCARD: keycard(g, time % 5, time, off); break;
            case SMOKE: smokeBomb(g, time % 6, time, off); break;
            case SENTRY: sentry(g, time % 6, time, off); break;
            case RIVAL: rival(g, time % 6.4, time, off); break;
            case LASER: laser(g, time % 5, time, off); break;
            case DASH: dash(g, time % 4.6, time, off); break;
            case CAMERA: camera(g, time % 6, time, off); break;
            case TERMINAL: terminal(g, time % 5, time, off); break;
            case CAPTAIN: captain(g, time % 6.6, time); break;
            case MEMORY: memory(g, time % 6.4, time, off); break;
            case IDOL: idol(g, time % 5, time, off); break;
            case SECOND_WIND: secondWind(g, time % 5.6, time); break;
            default: break;
        }
    }

    private static void watchman(Graphics2D g, double t, double time, double off) {
        double x = path(t, 0, -100, 2.2, 30, 2.9, 30, 5.1, -100);
        int side = t < 2.55 || t > 5.6 ? 1 : -1;
        cone(g, x, side, 2.6, 3, null);
        guard(g, GuardType.WATCHMAN, x, side > 0 ? Direction.RIGHT : Direction.LEFT, between(t, 0, 2.2) || between(t, 2.9, 5.1), time, false);
        hero(g, t, time, false, 2.7, off, 4.4, 150, 5.4, 150, 5.9, off);
        if (between(t, 2.2, 2.9)) say(g, x, "Hm.", Color.WHITE, t - 2.2);
    }

    private static void takedown(Graphics2D g, double t, double time, double off, boolean keen) {
        boolean down = t > 1.9;
        if (!down) {
            cone(g, 50, 1, 2.6, 3, null);
            guard(g, GuardType.WATCHMAN, 50, Direction.RIGHT, false, time, false);
        } else {
            ActorArt.body(g, GuardType.WATCHMAN, 84, FEET, time, false);
        }
        hero(g, t, time, false, 0.2, -off, 1.5, -30, 1.9, 30, 3.2, 30, 4.6, off);
        sparks(g, t, 1.9, 56, FEET - 34, Color.WHITE);
        shout(g, t, 1.9, 124, FEET - 40, "GOOD NIGHT", Color.WHITE, 20);
        double left = Art.lerp(1, keen ? 0.75 : 0.65, Art.easeOut(since(t, 1.9, 0.5)));
        meter(g, left, new Color(130, 200, 255), !down ? "BLADE" : keen ? "-25%, not -35%" : "-35%");
    }

    private static void shadow(Graphics2D g, double t, double time, double off) {
        fill(g, new Color(7, 6, 22, 225), round(-36, FLOOR - 4, 72, 62, 16));
        outline(g, Art.VIOLET, 2, round(-36, FLOOR - 4, 72, 62, 16));
        boolean hidden = between(t, 0.9, 4);
        hero(g, t, time, hidden, 0, -off, 0.9, 0, 4, 0, 5.2, off);
        double x = path(t, 0.6, off + 90, 4.4, -off - 60);
        cone(g, x, -1, 2.6, 3, null);
        guard(g, GuardType.WATCHMAN, x, Direction.LEFT, true, time, false);
        if (between(t, 1.7, 2.9)) say(g, x, "Just curtains.", Color.WHITE, t - 1.7);
    }

    private static void rewind(Graphics2D g, double t, double time, double half) {
        // 0 to 2.2 forwards, 2.2 to 3.6 backwards, then the better choice.
        boolean back = between(t, 2.2, 3.6);
        double clock = back ? 2.0 - (t - 2.2) / 1.4 * 2 : t;
        boolean retry = t >= 3.6;
        boolean looking = retry ? t < 4.5 : clock > 1.2;
        if (!retry && clock > 1.2 || between(t, 3.6, 4.5)) cone(g, 110, -1, 2.4, 3, null);
        else cone(g, 110, 1, 2.4, 3, null);
        guard(g, GuardType.WATCHMAN, 110, looking ? Direction.LEFT : Direction.RIGHT, false, time, !retry && clock > 1.6);
        if (retry) {
            hero(g, t, time, false, 3.6, -140, 4.6, -140, 5.4, 30);
            gold(g, t, 5.4, 34, ItemType.GOLD, 25, time);
        } else {
            ActorArt.item(g, ItemType.GOLD, 34, FEET - 18, time);
            hero(g, clock, time, false, 0.1, -140, 1.5, 0);
            if (!back) shout(g, t, 1.55, 0, FEET - 74, "CAUGHT!", Art.RED, 27);
        }
        if (back) {
            fill(g, new Color(90, 150, 255, 46), new Rectangle2D.Double(-half, -20, half * 2, 200));
            for (int i = 0; i < 7; i++) line(g, new Color(200, 224, 255, 120), 1.6, -half, (time * 260 + i * 29) % 180 - 10, half, (time * 260 + i * 29) % 180 - 10);
            Graphics2D p = (Graphics2D) g.create();
            p.translate(0, 34);
            p.rotate(-(t - 2.2) * 5);
            Art.icon(p, Art.Icon.HOURGLASS, 0, 0, 44);
            p.dispose();
            Art.shadowText(g, "« TAKE IT BACK", 34, 42, Art.bold(20), new Color(200, 224, 255), Art.Align.LEFT);
        }
        if (t > 5.5) shout(g, t, 5.5, -60, 36, "NEVER HAPPENED", Art.TEAL, 18);
    }

    private static void lure(Graphics2D g, double t, double time, double off) {
        double land = Math.min(210, off - 70);
        boolean heard = t > 1.15;
        double x = path(t, 1.9, 60, 3.1, land - 34, 5.4, land - 34, 6, 60);
        int side = heard && t < 5.6 ? 1 : -1;
        cone(g, x, side, side < 0 ? 2.3 : 1.6, 3, null);
        double fly = since(t, 0.5, 0.65);
        if (t < 4.6) {
            double cx = Art.lerp(-110, land, fly);
            double cy = FEET - 20 - Math.sin(fly * Math.PI) * 92 - (fly >= 1 ? Math.abs(Math.sin((t - 1.15) * 16)) * 12 * Math.max(0, 1 - (t - 1.15) * 2.4) : 0);
            if (fly > 0) {
                for (int i = 1; i < 7 && fly < 1; i++) {
                    double f = Math.max(0, fly - i * 0.04);
                    fill(g, alpha(Art.GOLD, 0.5 - i * 0.07), oval(Art.lerp(-110, land, f), FEET - 20 - Math.sin(f * Math.PI) * 92, 5 - i * 0.5, 5 - i * 0.5));
                }
                glow(g, cx, cy, 30, Art.GOLD, 0.5);
                Art.icon(g, Art.Icon.LURE, cx, cy, 24);
            }
        }
        for (int i = 0; i < 3; i++) ring(g, t, 1.15 + i * 0.18, land, FEET - 14, 130, Art.GOLD);
        shout(g, t, 1.15, land - 10, FEET - 54, "CLINK", Art.GOLD, 24);
        guard(g, GuardType.WATCHMAN, x, side > 0 ? Direction.RIGHT : Direction.LEFT, between(t, 1.9, 3.1) || t > 5.5, time, false);
        if (between(t, 1.3, 3.2)) say(g, x, "?", Art.AMBER, t - 1.3);
        if (between(t, 3.6, 5.2)) say(g, x, "Ooh, a coin.", Color.WHITE, t - 3.6);
        hero(g, t, time, false, 0, -120, 2.3, -120, 3.2, -10, 3.5, -10, 5, -off);
        gold(g, t, 3.2, -6, ItemType.GOLD, 25, time);
    }

    private static void keycard(Graphics2D g, double t, double time, double off) {
        if (t < 1.1) ActorArt.item(g, ItemType.KEYCARD, -80, FEET - 20, time);
        sparks(g, t, 1.1, -80, FEET - 24, new Color(110, 190, 255));
        ActorArt.door(g, 34, FLOOR - 6, t > 4.6 ? 0 : Art.easeOut(since(t, 2.1, 0.4)), Art.GOLD, time);
        hero(g, t, time, false, 0, -off, 1.1, -80, 1.9, 6, 2.5, 6, 4.2, off);
        shout(g, t, 2.1, 66, 44, "BEEP", Art.GREEN, 22);
        if (between(t, 1.1, 2.1)) Art.icon(g, Art.Icon.KEY, path(t, 0, -off, 1.1, -80, 1.9, 6), FEET - 80, 24);
    }

    private static void smokeBomb(Graphics2D g, double t, double time, double off) {
        double cloud = since(t, 1.1, 0.35) * (1 - since(t, 4.7, 0.7));
        cone(g, 140, -1, Art.lerp(3.1, 0.75, cloud), 4, null);
        guard(g, GuardType.SENTRY, 140, Direction.LEFT, false, time, false);
        gold(g, t, 2.6, 8, ItemType.GOLD, 25, time);
        hero(g, t, time, between(t, 1.2, 3.4), 0, -off, 1, -50, 1.5, -50, 2.5, 4, 2.9, 4, 4.4, -off);
        smoke(g, -26, cloud, time);
        ring(g, t, 1.1, -50, FEET - 20, 120, Color.WHITE);
        shout(g, t, 1.1, -50, FEET - 64, "POOF", Color.WHITE, 24);
        if (between(t, 1.9, 4.5)) say(g, 140, t < 3 ? "?" : "Who ordered fog?", t < 3 ? Art.AMBER : Color.WHITE, t < 3 ? t - 1.9 : t - 3);
    }

    private static void sentry(Graphics2D g, double t, double time, double off) {
        boolean left = t < 1.5 || t >= 4;
        cone(g, 70, left ? -1 : 1, 2.3, 3, null);
        guard(g, GuardType.SENTRY, 70, left ? Direction.LEFT : Direction.RIGHT, false, time, false);
        gold(g, t, 2.6, -40, ItemType.GOLD, 25, time);
        hero(g, t, time, false, 0, -off, 1, -130, 1.6, -130, 2.5, -44, 2.8, -44, 3.8, -off);
        int beat = (int) (t / 0.5) % 5;
        for (int i = 0; i < 5; i++) {
            fill(g, i == beat ? Art.GOLD : new Color(255, 255, 255, 60), oval(70 + (i - 2) * 16, 14, i == beat ? 6 : 4, i == beat ? 6 : 4));
        }
    }

    private static void rival(Graphics2D g, double t, double time, double off) {
        boolean robbed = t > 4.1;
        double[] keys = {0, off, 1.5, 60, 1.9, 60, 3.2, -60, 4.1, -60};
        for (int i = 0; i < 2; i++) {
            double taken = i == 0 ? 1.5 : 3.2;
            double x = i == 0 ? 56 : -64;
            if (t < taken) ActorArt.item(g, ItemType.GOLD, x, FEET - 18, time);
            shout(g, t, taken, x, FEET - 72, "YOINK", Art.AMBER, 21);
        }
        if (!robbed) {
            double x = path(t, keys);
            boolean walking = Math.abs(path(t + 0.05, keys) - path(t - 0.05, keys)) > 0.2;
            ActorArt.rival(g, x, FEET, Direction.LEFT, walking ? time * 12 : 0, time, t < 1.5 ? 0 : t < 3.2 ? 50 : 140);
        }
        hero(g, t, time, false, 2.6, -off, 4.1, -76, 5, -76, 6.2, -off);
        sparks(g, t, 4.1, -64, FEET - 30, Art.GOLD);
        for (int i = 0; i < 9 && robbed && t < 5; i++) {
            double k = t - 4.1;
            fill(g, Art.GOLD, oval(-64 + (i - 4) * 16 * k * 1.6, FEET - 34 - 130 * k + 260 * k * k * (0.8 + i % 3 * 0.15), 5 * Math.abs(Math.cos(time * 14 + i)) + 1, 5));
        }
        shout(g, t, 4.15, -64, FEET - 72, "+50  THANKS", Art.GOLD, 24);
        if (robbed) {
            double x = path(t, 4.1, -50, 5.2, off);
            ActorArt.rival(g, x, FEET, Direction.RIGHT, time * 16, time, 0);
            if (t < 5.1) say(g, x, "Rude!", Art.AMBER, t - 4.3);
        }
    }

    private static void laser(Graphics2D g, double t, double time, double off) {
        boolean on = t < 1.5 || between(t, 2.7, 4.2);
        beam(g, 20, on ? 1 : 0, t > 2.2 && t < 2.7 || t > 4.6, time);
        hero(g, t, time, false, 0, -off, 1.1, -50, 1.6, -50, 2.4, 80, 3.6, off);
        if (between(t, 0.9, 1.5)) say(g, -50, "Wait for it...", Color.WHITE, t - 0.9);
        shout(g, t, 1.6, -40, FEET - 70, "NOW", Art.GREEN, 24);
    }

    private static void dash(Graphics2D g, double t, double time, double off) {
        double k = since(t, 1.5, 0.16);
        beam(g, -10, 1, false, time);
        beam(g, 34, 1, false, time + 1);
        if (t > 1.5 && t < 2.2) {
            double fade = 1 - since(t, 1.6, 0.6);
            for (int i = 0; i < 6; i++) {
                Composite old = Art.fade(g, 0.12 * (i + 1) * fade);
                ActorArt.player(g, Art.lerp(-64, 92, Math.min(k, i / 6.0)), FEET, Direction.RIGHT, 1, time, false);
                g.setComposite(old);
            }
            for (int i = 0; i < 5; i++) line(g, alpha(Art.TEAL, 0.8 * fade), 2.4, -74, FEET - 12 - i * 11, Art.lerp(-64, 84, k), FEET - 12 - i * 11);
        }
        double x = t < 1.5 ? path(t, 0, -off, 1.1, -64) : t < 1.7 ? Art.lerp(-64, 92, k) : path(t, 2.2, 92, 3.5, off);
        ActorArt.player(g, x, FEET, Direction.RIGHT, t < 1.1 || t > 2.2 ? time * 13 : 0, time, false);
        ring(g, t, 1.62, 92, FEET - 24, 80, Art.TEAL);
        shout(g, t, 1.62, 92, FEET - 76, "WHOOSH", Art.TEAL, 25);
    }

    private static void camera(Graphics2D g, double t, double time, double off) {
        boolean left = t < 1.6 || t > 4.6;
        double turn = left ? Math.PI * 0.8 : Math.PI * 0.2;
        double side = left ? -1 : 1;
        for (int i = 0; i < 2; i++) {
            double x = side > 0 ? 24 + i * 64 : -88 - i * 64;
            fill(g, alpha(Art.VIOLET, 0.3), new Rectangle2D.Double(x, TOP + 8, 64, 48));
            outline(g, alpha(Art.VIOLET, 0.8), 1.8, new Rectangle2D.Double(x + 1, TOP + 9, 62, 46));
        }
        g.setPaint(new java.awt.GradientPaint(0, 40, alpha(Art.VIOLET, 0.6), (float) (side * 150), 130, alpha(Art.VIOLET, 0.05)));
        g.fill(poly(side * 12, 44, side * 30, TOP + 56, side * 152, TOP + 56, side * 152, TOP + 8));
        ActorArt.camera(g, 0, 42, turn, time, false);
        hero(g, t, time, false, 0.4, -off, 1.5, -170, 1.9, -170, 3.2, -20, 4.7, -20, 6, off);
        if (between(t, 3.3, 4.6)) say(g, -20, "Blind spot.", Art.TEAL, t - 3.3);
    }

    private static void terminal(Graphics2D g, double t, double time, double off) {
        boolean off1 = t > 1.5;
        ActorArt.terminal(g, -122, FLOOR - 4, time, off1);
        double power = off1 ? (t < 1.9 && time % 0.12 < 0.06 ? 0.5 : 0) : 1;
        beam(g, 10, power, false, time);
        beam(g, 70, power, false, time + 2);
        hero(g, t, time, false, 0, -off, 1.2, -90, 2.2, -90, 4.4, off);
        ring(g, t, 1.5, -90, FEET - 20, 190, Art.TEAL);
        shout(g, t, 1.5, 40, 48, "OFFLINE", Art.TEAL, 25);
    }

    private static void captain(Graphics2D g, double t, double time) {
        double land = -130;
        for (int round = 0; round < 2; round++) {
            double at = round == 0 ? 0.4 : 3.5;
            double fly = since(t, at, 0.5);
            if (fly > 0 && t < at + 2.4) {
                Art.icon(g, Art.Icon.LURE, Art.lerp(190, land, fly), FEET - 18 - Math.sin(fly * Math.PI) * 88, 22);
                ring(g, t, at + 0.5, land, FEET - 14, 100, Art.GOLD);
                shout(g, t, at + 0.5, land, FEET - 50, "CLINK", Art.GOLD, 20);
            }
        }
        double x = path(t, 1.3, 70, 2.2, -50, 2.9, -50, 3.4, 70);
        boolean left = between(t, 1, 2.9);
        cone(g, x, left ? -1 : 1, 3.2, 4, null);
        guard(g, GuardType.CAPTAIN, x, left ? Direction.LEFT : t > 4.3 && t < 5.6 ? Direction.DOWN : Direction.RIGHT, between(t, 1.3, 2.2) || between(t, 2.9, 3.4), time, false);
        if (between(t, 0.95, 2.2)) say(g, x, "?", Art.AMBER, t - 0.95);
        if (between(t, 4.3, 6.2)) say(g, x, "Nice try.", Art.RED, t - 4.3);
    }

    private static void memory(Graphics2D g, double t, double time, double off) {
        gold(g, t, 0.9, -20, ItemType.GOLD, 25, time);
        hero(g, t, time, false, 0, -off, 0.9, -24, 1.2, -24, 2.2, -off);
        if (t > 0.9) {
            g.setColor(alpha(Art.GOLD, 0.5 + 0.3 * Math.sin(time * 6)));
            g.setStroke(new java.awt.BasicStroke(2.4f, java.awt.BasicStroke.CAP_BUTT, java.awt.BasicStroke.JOIN_ROUND, 4, new float[]{7, 6}, 0));
            g.draw(oval(-20, FEET - 12, 24, 12));
        }
        double x = path(t, 1.4, off, 2.8, 120, 3.7, 120, 4.6, 20);
        cone(g, x, -1, 2.6, 3, t > 2.9 ? Art.AMBER : null);
        guard(g, GuardType.CAPTAIN, x, Direction.LEFT, between(t, 1.4, 2.8) || between(t, 3.7, 4.6), time, t > 2.9);
        if (between(t, 2.9, 4.5)) say(g, x, "There was gold here!", Art.AMBER, t - 2.9);
        if (t > 4.8) say(g, x, "Search everything!", Art.RED, t - 4.8);
    }

    private static void idol(Graphics2D g, double t, double time, double off) {
        for (int i = 0; i < 10 && t < 2; i++) {
            double a = time * 0.4 + i * Math.PI / 5;
            fill(g, alpha(Art.GOLD, 0.13), poly(20, FEET - 30, 20 + Math.cos(a - 0.1) * 130, FEET - 30 + Math.sin(a - 0.1) * 130, 20 + Math.cos(a + 0.1) * 130, FEET - 30 + Math.sin(a + 0.1) * 130));
        }
        gold(g, t, 2, 20, ItemType.IDOL, 100, time);
        hero(g, t, time, false, 0, -off, 1.2, -60, 1.6, -60, 2, 10, 2.9, 10, 4.5, off);
        for (int i = 0; i < 4; i++) {
            double pop = Art.easeBack((t - 2.3 - i * 0.12) / 0.25);
            if (t > 2.3 + i * 0.12) Art.icon(g, Art.Icon.GOLD, -51 + i * 34, 30, 30 * pop);
        }
    }

    private static void secondWind(Graphics2D g, double t, double time) {
        boolean caught = t > 1.3;
        cone(g, 130, -1, 2.5, 3, null);
        guard(g, GuardType.WATCHMAN, 130, Direction.LEFT, false, time, caught && t < 3.2);
        Composite old = Art.fade(g, between(t, 1.9, 2.8) ? 0.15 : 1);
        double x = t < 2.4 ? path(t, 0, -180, 1.2, -6) : path(t, 3.2, -170, 4, -120);
        ActorArt.player(g, x, FEET, Direction.RIGHT, t < 1.2 || between(t, 3.2, 4) ? time * 13 : 0, time, false);
        g.setComposite(old);
        shout(g, t, 1.3, -70, FEET - 72, "CAUGHT!", Art.RED, 26);
        ring(g, t, 2.7, -170, FEET - 24, 80, Art.RED);
        for (int i = 0; i < 4; i++) {
            boolean extra = i == 3;
            boolean lost = extra && t > 1.7;
            double beat = 25 + 2 * Math.sin(time * 5 + i);
            double hx = 20 + i * 34;
            if (extra) glow(g, hx, 24, 34, Art.GOLD, lost ? 0.1 : 0.5);
            double drop = lost ? Math.min(60, 90 * (t - 1.7) * (t - 1.7)) : 0;
            Composite solid = Art.fade(g, lost ? Math.max(0, 1 - (t - 1.7)) : 1);
            Art.icon(g, Art.Icon.HEART, hx, 24 + drop, beat, extra ? Art.GOLD : null);
            g.setComposite(solid);
        }
        if (between(t, 2.9, 5.2)) say(g, x, "Still three left.", Art.TEAL, t - 2.9);
    }
}
