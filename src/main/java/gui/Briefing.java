package gui;

import static gui.Art.Align.CENTER;
import static gui.Art.Align.LEFT;

import entities.Player;
import enums.Feature;
import game.GameState;
import game.LevelManager;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import world.LevelDefinition;

/** The opening of a heist: the target by night, the story, and a short show for everything the player has not met yet. */
final class Briefing {
    private static final double HEIGHT = 930;
    private static final double BANNER = 290;
    private static final double CARDS = 372;
    private static final double SHOW = 6.4;
    /** Heist nine introduces nothing new, so it parades everything at once. */
    private static final Feature[] REUNION = {Feature.SENTRY, Feature.LASER, Feature.CAPTAIN, Feature.CAMERA, Feature.RIVAL, Feature.SMOKE, Feature.DASH};

    private static final Art.Icon[] KIT = {Art.Icon.HEART, Art.Icon.SMOKE, Art.Icon.LURE, Art.Icon.DASH, Art.Icon.HOURGLASS};
    private static final String[] KIT_NAMES = {"lives", "smoke", "lure", "dash", "rewinds"};

    private final LevelDefinition level;
    private final boolean dareWon;
    private final int[] kit;
    private final Reel banner = new Reel();
    private final Reel[] shows = {new Reel(), new Reel()};
    private final Sprites.Layer sheet = new Sprites.Layer();

    Briefing(LevelDefinition level, GameState state, boolean dareWon) {
        this.level = level;
        Player p = state.getPlayer();
        kit = new int[]{p.getLives(), p.getSmokes(), p.getLures(), p.getDashes(), state.getRewindsLeft()};
        this.dareWon = dareWon;
    }

    /** Seconds until card i lands, for its thump. */
    static double landing(int i) { return 0.55 + i * 0.28; }

    int cards() { return Math.max(1, level.debuts.length); }

    static Color color(Feature.Kind kind) {
        return kind == Feature.Kind.TOOL ? Art.TEAL : kind == Feature.Kind.DANGER ? Art.RED : Art.GOLD;
    }

    void draw(Graphics2D g, double w, double h, double age, double time, Button begin) {
        double in = Art.easeOut(age / 0.45);
        double pw = Math.min(1560, w - 100);
        double x = (w - pw) / 2;
        double y = (h - HEIGHT) / 2 + (1 - in) * 60;
        Composite old = Art.fade(g, in);
        sheet.draw(g, "", x - 10, y - 10, pw + 24, HEIGHT + 30, p -> {
            p.translate(10, 10);
            still(p, pw);
        });
        banner.draw(g, time, x + 3, y + 3, pw - 6, BANNER, p -> skyline(p, pw - 6, time));
        g.setComposite(old);

        Art.text(g, "HEIST " + level.id + " OF " + LevelManager.count(), x + 46, y + 56, Art.bold(20), Art.TEAL, LEFT);
        Art.goldText(g, level.name, x + 44, y + 112, 54, LEFT);
        String story = level.briefing.substring(0, (int) Art.clamp((age - 0.2) * 90, 0, level.briefing.length()));
        double ly = y + 160;
        for (String line : Art.wrap(g, level.briefing, Art.italic(24), pw * 0.57)) {
            Art.shadowText(g, story.length() > line.length() ? line : story, x + 46, ly, Art.italic(24), Art.PAPER, LEFT);
            story = story.length() > line.length() ? story.substring(Math.min(story.length(), line.length() + 1)) : "";
            ly += 35;
        }

        double top = y + BANNER + 28;
        if (level.debuts.length == 2) {
            double cw = (pw - 64 - 24) / 2;
            for (int i = 0; i < 2; i++) debut(g, i, x + 32 + i * (cw + 24), top, cw, age, time);
        } else {
            solo(g, x + 32, top, pw - 64, age, time);
        }
        begin.at(x + pw - 372, y + HEIGHT - 92, 340, 60).draw(g);
    }

    // ---- banner ---------------------------------------------------------

    /** The building itself, under its own weather. */
    private void skyline(Graphics2D g, double w, double time) {
        TileArt.Look look = TileArt.look(level.theme);
        g.clip(Art.round(0, 0, w, BANNER + 30, 20));
        Art.vertical(g, Art.mix(look.sky, new Color(30, 26, 74), 0.55), Art.mix(look.light, new Color(60, 30, 80), 0.72), 0, BANNER, new Rectangle2D.Double(0, 0, w, BANNER));
        for (int i = 0; i < 70; i++) {
            double twinkle = 0.25 + 0.5 * Art.wave(time + i, 1 + Art.hash(i, 4, 4) * 2);
            Art.fill(g, Art.alpha(Color.WHITE, twinkle), Art.oval(Art.hash(i, 1, 4) * w, Art.hash(i, 2, 4) * 190, 1.3, 1.3));
        }
        double cx = w - 285;
        Art.glow(g, cx + 60, 110, 330, new Color(255, 236, 190), 0.4);
        Art.fill(g, new Color(255, 242, 208), Art.oval(cx + 76, 96, 72, 72));
        Art.fill(g, new Color(236, 214, 170, 120), Art.oval(cx + 54, 78, 15, 12));
        Art.fill(g, new Color(236, 214, 170, 120), Art.oval(cx + 100, 120, 21, 15));
        for (int depth = 0; depth < 2; depth++) {
            Color tone = Art.mix(new Color(16, 14, 40), look.sky, depth == 0 ? 0.5 : 0.1);
            for (int i = 0; i < w / 60 + 1; i++) {
                double tall = 46 + 74 * Art.hash(i, depth, 31) - depth * 22;
                double bx = i * 64 - depth * 30;
                Art.fill(g, tone, new Rectangle2D.Double(bx, BANNER - tall, 58, tall));
                if (Art.hash(i, depth, 32) > 0.5) Art.fill(g, tone, Art.poly(bx - 4, BANNER - tall, bx + 29, BANNER - tall - 26, bx + 62, BANNER - tall));
                for (int k = 0; k < 4; k++) {
                    if (Art.hash(i * 7 + k, depth, 33) < 0.6) continue;
                    Art.fill(g, new Color(255, 206, 120, 130), new Rectangle2D.Double(bx + 10 + (k % 2) * 24, BANNER - tall + 14 + (k / 2) * 24, 8, 11));
                }
            }
        }
        Landmarks.draw(g, level.id, cx, 206, 1.28, time, true);
        Art.vertical(g, new Color(14, 15, 32, 0), new Color(22, 24, 46), BANNER - 70, BANNER, new Rectangle2D.Double(0, BANNER - 70, w, 71));
        g.setPaint(new java.awt.GradientPaint(0, 0, new Color(8, 8, 24, 190), (float) (w * 0.66), 0, new Color(8, 8, 24, 0)));
        g.fill(new Rectangle2D.Double(0, 0, w, BANNER - 1));
    }

    // ---- the sheet ------------------------------------------------------

    private void still(Graphics2D g, double pw) {
        Art.panel(g, 0, 0, pw, HEIGHT, Art.alpha(Art.GOLD, 0.6));
        double y = BANNER + 24 + CARDS + 48;
        Art.text(g, "FIELD NOTES", 46, y, Art.bold(18), Art.GOLD, LEFT);
        double wide = pw - 440;
        for (String tip : level.tips) {
            y += 42;
            Art.fill(g, Art.TEAL, Art.poly(48, y - 14, 60, y - 7, 48, y));
            for (String line : Art.wrap(g, tip, Art.body(21), wide - 60)) {
                Art.text(g, line, 78, y, Art.body(21), Art.TEXT, LEFT);
                y += 27;
            }
            y -= 27;
        }

        // What is in the bag tonight.
        double bx = 48;
        double by = HEIGHT - 62;
        Art.line(g, Art.LINE, 1.4, 46, by - 36, wide, by - 36);
        for (int i = 0; i < kit.length; i++) {
            Composite old = Art.fade(g, kit[i] > 0 ? 1 : 0.3);
            Art.icon(g, KIT[i], bx + 16, by, 34);
            double next = bx + 40 + Art.text(g, String.valueOf(kit[i]), bx + 40, by + 9, Art.bold(25), Art.TEXT, LEFT);
            next += 8 + Art.text(g, KIT_NAMES[i], next + 8, by + 8, Art.body(18), Art.MUTED, LEFT);
            g.setComposite(old);
            bx = next + 30;
        }

        // The Magpie's note, pinned above the button.
        Graphics2D n = (Graphics2D) g.create();
        n.translate(pw - 202, BANNER + 24 + CARDS + 78);
        n.rotate(0.022);
        Art.fill(n, new Color(0, 0, 0, 90), Art.round(-166, -56, 340, 116, 4));
        Art.vertical(n, new Color(255, 214, 104), new Color(248, 186, 78), -60, 56, Art.round(-170, -60, 340, 116, 4));
        Art.text(n, "THE MAGPIE DARES YOU", -100, -34, Art.bold(14), new Color(150, 60, 20), LEFT);
        Art.text(n, level.dare.title, -100, -8, Art.display(22), new Color(58, 34, 22), LEFT);
        double dy = 16;
        for (String line : Art.wrap(n, level.dare.description, Art.body(16), 250)) {
            Art.text(n, line, -100, dy, Art.body(16), new Color(80, 50, 30), LEFT);
            dy += 20;
        }
        CityMap.seal(n, -136, -4, 22);
        Art.text(n, dareWon ? "WON" : "+" + game.HeistReport.DARE_BONUS, -136, 40, Art.bold(16), new Color(150, 60, 20), CENTER);
        n.dispose();
    }

    // ---- cards ----------------------------------------------------------

    /** Throws the card onto the sheet: big and tilted first, then flat. */
    private static Graphics2D thrown(Graphics2D g, int i, double cx, double cy, double age) {
        double t = (age - landing(i) + 0.22) / 0.22;
        if (t <= 0) return null;
        Graphics2D p = (Graphics2D) g.create();
        double size = Art.lerp(1.5, 1, Art.easeOut(t));
        if (t < 1) {
            p.translate(cx, cy);
            p.rotate((1 - Art.easeOut(t)) * (i == 0 ? -0.12 : 0.12));
            p.scale(size, size);
            p.translate(-cx, -cy);
            Art.fade(p, t * 1.4);
        }
        return p;
    }

    private void debut(Graphics2D g, int i, double x, double y, double w, double age, double time) {
        Feature feature = level.debuts[i];
        Graphics2D p = thrown(g, i, x + w / 2, y + CARDS / 2, age);
        if (p == null) return;
        double stage = 238;
        frame(p, feature.kind, x, y, w, age - landing(i));
        shows[i].draw(p, time, x + 12, y + 12, w - 24, stage, q -> Demos.play(q, feature, 0, 0, w - 24, stage, time + i * 1.7));
        ribbon(p, "NEW " + feature.kind, color(feature.kind), x - 8, y - 15, age - landing(i));
        Art.shadowText(p, feature.title, x + 28, y + stage + 54, Art.display(33), Art.TEXT, LEFT);
        Art.paragraph(p, feature.tagline, x + 28, y + stage + 86, w - 56, Art.body(20), new Color(196, 202, 228));
        p.dispose();
    }

    private void solo(Graphics2D g, double x, double y, double w, double age, double time) {
        boolean reunion = level.debuts.length == 0;
        Feature feature = reunion ? REUNION[(int) (age / SHOW) % REUNION.length] : level.debuts[0];
        Graphics2D p = thrown(g, 0, x + w / 2, y + CARDS / 2, age);
        if (p == null) return;
        double sw = w * 0.6;
        frame(p, feature.kind, x, y, w, age - landing(0));
        shows[0].draw(p, time, x + 12, y + 12, sw, CARDS - 24, q -> Demos.play(q, feature, 0, 0, sw, CARDS - 24, reunion ? age % SHOW : time));
        ribbon(p, reunion ? "NO NEW TRICKS" : "NEW " + feature.kind, reunion ? Art.VIOLET : color(feature.kind), x - 8, y - 15, age - landing(0));
        double tx = x + sw + 48;
        double tw = w - sw - 84;
        double ty = y + 108;
        for (String line : Art.wrap(p, reunion ? "Just all of them" : feature.title, Art.display(42), tw)) {
            Art.goldText(p, line, tx, ty, 42, LEFT);
            ty += 50;
        }
        ty = Art.paragraph(p, reunion ? "Sentries, captains, cameras, tripwires and one very greedy bird. You have beaten every one of them. Never on the same night."
                : feature.tagline, tx, ty + 8, tw, Art.body(23), Art.TEXT);
        if (reunion) Art.text(p, "Now showing: " + feature.title, tx, y + CARDS - 34, Art.italic(20), color(feature.kind), LEFT);
        p.dispose();
    }

    private static void frame(Graphics2D g, Feature.Kind kind, double x, double y, double w, double since) {
        Color color = color(kind);
        double shock = 1 - Art.clamp(since / 0.5, 0, 1);
        if (since > 0 && shock > 0) Art.outline(g, Art.alpha(color, shock * 0.8), 5, Art.round(x - 26 * (1 - shock), y - 26 * (1 - shock), w + 52 * (1 - shock), CARDS + 52 * (1 - shock), 34));
        Art.panel(g, x, y, w, CARDS, Art.alpha(color, 0.8));
    }

    private static void ribbon(Graphics2D g, String text, Color color, double x, double y, double since) {
        g.setFont(Art.bold(21));
        double w = g.getFontMetrics().getStringBounds(text, g).getWidth() + 44;
        double gleam = since % 3.2 / 0.7;
        Art.fill(g, Art.shade(color, 0.4), Art.poly(x, y + 38, x + 10, y + 38, x + 10, y + 48));
        java.awt.Shape shape = Art.poly(x, y, x + w, y, x + w - 14, y + 19, x + w, y + 38, x, y + 38);
        Art.fill(g, new Color(0, 0, 0, 110), java.awt.geom.AffineTransform.getTranslateInstance(2, 4).createTransformedShape(shape));
        Art.vertical(g, Art.mix(color, Color.WHITE, 0.25), Art.shade(color, 0.85), y, y + 38, shape);
        if (gleam > 0 && gleam < 1) {
            double gx = x + gleam * (w - 40);
            Art.fill(g, new Color(255, 255, 255, 120), Art.poly(gx + 10, y, gx + 24, y, gx + 14, y + 38, gx, y + 38));
        }
        Art.text(g, text, x + 18, y + 27, Art.bold(21), new Color(24, 12, 20), LEFT);
    }
}
