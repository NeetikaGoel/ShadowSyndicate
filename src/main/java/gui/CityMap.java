package gui;

import static gui.Art.alpha;
import static gui.Art.fill;
import static gui.Art.glow;
import static gui.Art.line;
import static gui.Art.outline;
import static gui.Art.oval;
import static gui.Art.vertical;

import enums.Direction;
import game.LevelManager;
import game.PlayerProfile;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

/** The city seen from above: river, streets, landmarks, traffic, and fog over districts that are still closed. */
final class CityMap {
    /** Where each landmark stands, as a share of the map area. */
    private static final double[][] PLACES = {
        {0.09, 0.86}, {0.29, 0.90}, {0.40, 0.67}, {0.14, 0.58}, {0.09, 0.29},
        {0.33, 0.42}, {0.36, 0.13}, {0.70, 0.78}, {0.89, 0.50}, {0.68, 0.25}
    };
    private static final Color LAMP = new Color(255, 200, 110);

    private final PlayerProfile profile;
    private final int unlocked;
    private final Sprites.Layer ground = new Sprites.Layer();
    private final Reel life = new Reel();
    private double w = 1920;
    private double h = 1080;
    private double span = 1260;
    private Path2D river = new Path2D.Double();
    /** Where the little thief stands on the route; 2.5 is halfway from the third heist to the fourth. */
    private double walker;

    CityMap(PlayerProfile profile, int unlocked, int selected) {
        this.profile = profile;
        this.unlocked = unlocked;
        walker = selected - 1;
    }

    void resize(double width, double height, double mapWidth) {
        if (w == width && h == height && span == mapWidth) return;
        w = width;
        h = height;
        span = mapWidth;
        river = river();
    }

    double x(int i) { return 30 + PLACES[i][0] * (span - 60); }
    double y(int i) { return 150 + PLACES[i][1] * (h - 270); }
    double size() { return Art.clamp(span / 1260, 0.74, 1.1); }

    /** The heist whose landmark is under the mouse, or 0. */
    int at(double mx, double my) {
        for (int i = 0; i < PLACES.length; i++) {
            if (Math.hypot(mx - x(i), (my - y(i) + 22 * size()) * 1.1) < 84 * size()) return i + 1;
        }
        return 0;
    }

    void update(double dt, int selected) {
        double gap = selected - 1 - walker;
        double step = dt * Math.max(1.5, Math.abs(gap) * 2.4);
        walker = Math.abs(gap) <= step ? selected - 1 : walker + Math.signum(gap) * step;
    }

    void paint(Graphics2D g, double time, int selected, int hovered) {
        ground.draw(g, "ground", 0, 0, w, h, this::paintGround);
        double at = walker;
        life.draw(g, time, 0, 0, span + 30, h, p -> paintLife(p, time, selected, hovered, at));
    }

    // ---- geography ------------------------------------------------------

    private Path2D river() {
        double[][] centre = {{0.50, -0.1}, {0.49, 0.12}, {0.55, 0.34}, {0.54, 0.55}, {0.50, 0.75}, {0.56, 0.95}, {0.60, 1.2}};
        Path2D path = new Path2D.Double();
        for (int side = 0; side < 2; side++) {
            for (int k = 0; k <= 40; k++) {
                int i = side == 0 ? k : 40 - k;
                double t = i / 40.0 * (centre.length - 1);
                int n = Math.min(centre.length - 2, (int) t);
                double f = Art.easeInOut(t - n);
                double cx = Art.lerp(centre[n][0], centre[n + 1][0], f) * span;
                double cy = Art.lerp(centre[n][1], centre[n + 1][1], t - n) * h;
                double half = (40 + 34 * (cy / h) + 9 * Math.sin(i * 0.7 + side * 2)) * size();
                double x = side == 0 ? cx - half : cx + half;
                if (k == 0 && side == 0) path.moveTo(x, cy);
                else path.lineTo(x, cy);
            }
        }
        path.closePath();
        return path;
    }

    /** A point on the street between landmark i and the next one. */
    private Point2D road(int i, double t) {
        int next = Math.min(PLACES.length - 1, i + 1);
        double bend = (i % 2 == 0 ? 34 : -34) * size();
        double mx = (x(i) + x(next)) / 2 + bend;
        double my = (y(i) + y(next)) / 2 + bend * 0.6;
        double a = (1 - t) * (1 - t);
        double b = 2 * t * (1 - t);
        return new Point2D.Double(a * x(i) + b * mx + t * t * x(next), a * y(i) + b * my + t * t * y(next) + 26 * size());
    }

    private Path2D street(int i) {
        Path2D path = new Path2D.Double();
        for (int k = 0; k <= 24; k++) {
            Point2D p = road(i, k / 24.0);
            if (k == 0) path.moveTo(p.getX(), p.getY());
            else path.lineTo(p.getX(), p.getY());
        }
        return path;
    }

    private double streetDistance(double px, double py) {
        double best = 1e9;
        for (int i = 0; i + 1 < PLACES.length; i++) {
            for (int k = 0; k <= 16; k++) best = Math.min(best, road(i, k / 16.0).distance(px, py));
        }
        return best;
    }

    private void paintGround(Graphics2D g) {
        vertical(g, new Color(20, 23, 52), new Color(30, 32, 68), 0, h, new Rectangle2D.Double(0, 0, w, h));
        for (int i = 0; i < PLACES.length; i++) glow(g, x(i), y(i), 250 * size(), Art.mix(TileArt.look(LevelManager.get(i + 1).theme).trim, new Color(60, 60, 130), 0.4), 0.24);
        double s = size();

        // Blocks between side streets.
        for (int row = -2; row < 40; row++) {
            for (int col = -2; col < 40; col++) {
                double cx = col * 74 * s + (row % 2) * 37 * s;
                double cy = row * 37 * s;
                double tone = 0.5 + 0.5 * Art.hash(col, row, 3);
                fill(g, new Color(52, 56, 108, (int) (44 + 50 * tone)), Art.poly(cx - 32 * s, cy, cx, cy - 15 * s, cx + 32 * s, cy, cx, cy + 15 * s));
            }
        }

        // Water.
        outline(g, new Color(116, 110, 160), 13 * s, river);
        outline(g, new Color(44, 42, 84), 8 * s, river);
        vertical(g, new Color(16, 44, 92), new Color(22, 78, 116), 0, h, river);
        java.awt.Shape clip = g.getClip();
        g.clip(river);
        for (int i = 0; i < 130; i++) {
            double rx = span * (0.38 + 0.32 * Art.hash(i, 1, 8));
            double ry = h * Art.hash(i, 2, 8);
            line(g, new Color(150, 200, 240, 30), 2, rx, ry, rx + 16 + 26 * Art.hash(i, 3, 8), ry);
        }
        g.setClip(clip);

        // The route, wide and lamp-lit.
        for (int i = 0; i + 1 < PLACES.length; i++) {
            Path2D street = street(i);
            outline(g, new Color(10, 11, 30, 190), 25 * s, street);
            outline(g, new Color(84, 82, 128), 18 * s, street);
            outline(g, new Color(66, 64, 108), 13 * s, street);
        }
        bridge(g);

        // Everyday houses, back to front.
        for (double cy = 20; cy < h + 30; cy += 27 * s) {
            int row = (int) (cy / (27 * s));
            for (double cx = -10; cx < w + 40; cx += 49 * s) {
                int col = (int) Math.round(cx / (49 * s));
                int salt = row * 131 + col;
                double hx = cx + (row % 2) * 24 * s + (Art.hash(col, row, 5) - 0.5) * 16 * s;
                double hy = cy + (Art.hash(col, row, 6) - 0.5) * 8 * s;
                if (river.intersects(hx - 40 * s, hy - 24 * s, 80 * s, 48 * s) || streetDistance(hx, hy + 8 * s) < 34 * s) continue;
                int district = 0;
                double nearest = 1e9;
                boolean taken = false;
                for (int i = 0; i < PLACES.length; i++) {
                    double d = Math.hypot(hx - x(i), (hy - y(i)) * 1.35);
                    taken |= d < 122 * s;
                    if (d < nearest) {
                        nearest = d;
                        district = i;
                    }
                }
                if (taken) continue;
                if (Art.hash(col, row, 7) < 0.14) {
                    fill(g, new Color(20, 52, 62), oval(hx, hy - 10 * s, 11 * s, 13 * s));
                    fill(g, new Color(36, 84, 84), oval(hx + 3 * s, hy - 14 * s, 6 * s, 7 * s));
                    continue;
                }
                TileArt.Look look = TileArt.look(LevelManager.get(district + 1).theme);
                Color roof = Art.mix(Art.mix(look.trim, new Color(70, 60, 130), 0.5), new Color(34, 36, 80), 0.35 + 0.3 * Art.hash(col, row, 9));
                Color wall = Art.mix(new Color(92, 92, 150), look.face, 0.35);
                Landmarks.house(g, hx, hy - 12 * s, (15 + 6 * Art.hash(col, row, 8)) * s, Art.shade(wall, 0.8), roof, salt);
            }
        }
        // Night closes in at the edges and behind the header.
        vertical(g, new Color(8, 9, 24, 245), new Color(8, 9, 24, 0), 60, 230, new Rectangle2D.Double(0, 0, w, 230));
        vertical(g, new Color(8, 9, 24, 0), new Color(8, 9, 24, 225), h - 170, h, new Rectangle2D.Double(0, h - 170, w, 170));
        g.setPaint(new java.awt.GradientPaint((float) (span - 90), 0, new Color(8, 9, 24, 0), (float) (span + 60), 0, new Color(8, 9, 24, 225)));
        g.fill(new Rectangle2D.Double(span - 90, 0, w - span + 90, h));
    }

    /** Where the route crosses the river, between the seventh and eighth heists. */
    private void bridge(Graphics2D g) {
        double s = size();
        Path2D deck = new Path2D.Double();
        Point2D first = null;
        Point2D last = null;
        for (int k = 0; k <= 80; k++) {
            Point2D p = road(6, k / 80.0);
            if (!river.intersects(p.getX() - 14 * s, p.getY() - 14 * s, 28 * s, 28 * s)) continue;
            if (first == null) deck.moveTo(p.getX(), p.getY());
            else deck.lineTo(p.getX(), p.getY());
            if (first == null) first = p;
            last = p;
        }
        if (first == null) return;
        java.awt.geom.AffineTransform down = java.awt.geom.AffineTransform.getTranslateInstance(0, 13 * s);
        outline(g, new Color(8, 24, 54, 150), 30 * s, java.awt.geom.AffineTransform.getTranslateInstance(6 * s, 26 * s).createTransformedShape(deck));
        outline(g, new Color(74, 66, 108), 26 * s, down.createTransformedShape(deck));
        outline(g, new Color(196, 180, 200), 27 * s, deck);
        outline(g, new Color(96, 88, 132), 19 * s, deck);
        outline(g, new Color(122, 112, 156), 15 * s, deck);
        for (int end = 0; end < 2; end++) {
            Point2D p = end == 0 ? first : last;
            for (int side = -1; side <= 1; side += 2) {
                double px = p.getX() + side * 10 * s;
                double py = p.getY() - side * 11 * s;
                vertical(g, new Color(230, 214, 226), new Color(130, 116, 150), py - 26 * s, py + 5 * s, Art.round(px - 4.5 * s, py - 26 * s, 9 * s, 31 * s, 3));
                glow(g, px, py - 30 * s, 24 * s, LAMP, 0.9);
                fill(g, new Color(255, 240, 200), oval(px, py - 30 * s, 4 * s, 4 * s));
            }
        }
    }

    // ---- everything that moves ------------------------------------------

    private void paintLife(Graphics2D g, double time, int selected, int hovered, double at) {
        double s = size();
        water(g, time);
        for (int i = 0; i + 1 < PLACES.length; i++) {
            boolean open = i + 2 <= unlocked;
            if (open) {
                g.setStroke(new BasicStroke((float) (4.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 4, new float[]{2, 15}, (float) (17 - time * 16 % 17)));
                g.setColor(Art.GOLD);
                g.draw(street(i));
            }
            for (int k = 1; k < 5; k++) {
                Point2D p = road(i, k / 5.0);
                glow(g, p.getX() + 12 * s, p.getY() - 12 * s, 20 * s, LAMP, open ? 0.6 + 0.1 * Math.sin(time * 8 + k * 3 + i) : 0.14);
            }
        }
        traffic(g, time);

        Integer[] order = new Integer[PLACES.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        java.util.Arrays.sort(order, (a, b) -> Double.compare(y(a), y(b)));
        for (int i : order) landmark(g, i, time, selected, hovered);
        thief(g, time, at);
        for (int i : order) if (i + 1 > unlocked) fog(g, i, time);
        for (int i : order) plaque(g, i, time, selected, hovered);
    }

    private void water(Graphics2D g, double time) {
        for (int i = 0; i < 46; i++) {
            double shine = Math.sin(time * 1.4 + i * 2.1);
            if (shine < 0.2) continue;
            double rx = span * (0.40 + 0.28 * Art.hash(i, 4, 8)) + Math.sin(time * 0.6 + i) * 6;
            double ry = h * Art.hash(i, 5, 8);
            if (river.contains(rx - 14, ry) && river.contains(rx + 14, ry)) line(g, new Color(200, 230, 255, (int) (150 * shine)), 2, rx - 9 * shine, ry, rx + 9 * shine, ry);
        }
        for (int i = 0; i < 3; i++) {
            double along = (time * 0.012 + i * 0.37) % 1.1;
            double by = h * along;
            double left = 0;
            double right = 0;
            for (double bx = span * 0.36; bx < span * 0.72; bx += 6) {
                if (!river.contains(bx, by)) continue;
                if (left == 0) left = bx;
                right = bx;
            }
            if (left == 0) continue;
            double bx = Art.lerp(left, right, 0.36 + 0.14 * i);
            double bob = Math.sin(time * 1.6 + i) * 1.4;
            double s = size();
            fill(g, new Color(150, 200, 240, 46), Art.poly(bx - 5, by, bx + 5, by, bx + 17, by - 46, bx - 17, by - 46));
            fill(g, new Color(64, 38, 40), Art.poly(bx - 17 * s, by - 5 + bob, bx + 17 * s, by - 5 + bob, bx + 10 * s, by + 7 + bob, bx - 10 * s, by + 7 + bob));
            line(g, new Color(150, 110, 80), 2.4, bx, by - 4 + bob, bx, by - 42 * s + bob);
            Path2D sail = new Path2D.Double();
            sail.moveTo(bx + 1, by - 41 * s + bob);
            sail.quadTo(bx + 25 * s, by - 26 * s + bob, bx + 17 * s, by - 9 * s + bob);
            sail.lineTo(bx + 1, by - 9 * s + bob);
            sail.closePath();
            fill(g, new Color(232, 222, 214), sail);
            glow(g, bx - 12 * s, by - 10 + bob, 17, LAMP, 0.9);
        }
    }

    /** Patrols with lanterns and the odd carriage use the same streets. */
    private void traffic(Graphics2D g, double time) {
        for (int i = 0; i < 12; i++) {
            int leg = (int) (Art.hash(i, 1, 12) * (PLACES.length - 1));
            double t = (time * (0.022 + 0.018 * Art.hash(i, 2, 12)) + Art.hash(i, 3, 12)) % 2;
            Point2D p = road(leg, t < 1 ? t : 2 - t);
            double hop = Math.abs(Math.sin(time * 7 + i)) * 1.6;
            double px = p.getX() + (i % 3 - 1) * 5;
            double py = p.getY() - hop;
            glow(g, px, py - 4, 26, LAMP, 0.5);
            fill(g, new Color(10, 10, 26), oval(px, py - 5, 3.4, 5.6));
            fill(g, i % 4 == 0 ? new Color(190, 60, 80) : new Color(70, 100, 180), oval(px, py - 12, 3, 3));
            fill(g, new Color(255, 236, 180), oval(px + 5, py - 5, 1.8, 1.8));
        }
    }

    private void landmark(Graphics2D g, int i, double time, int selected, int hovered) {
        boolean open = i + 1 <= unlocked;
        boolean chosen = i + 1 == selected;
        double s = size();
        double x = x(i);
        double y = y(i);
        if (chosen) {
            for (int k = 0; k < 3; k++) {
                double t = (time * 0.5 + k / 3.0) % 1;
                outline(g, alpha(Art.GOLD, (1 - t) * 0.9), 3.4, oval(x, y + 12 * s, (92 + 46 * t) * s, (46 + 23 * t) * s));
            }
            glow(g, x, y, 190 * s, Art.GOLD, 0.36);
        } else if (i + 1 == hovered) {
            glow(g, x, y, 170 * s, Color.WHITE, 0.26);
        }
        Landmarks.draw(g, i + 1, x, y, s * (chosen ? 1.12 : i + 1 == hovered ? 1.04 : 0.94), time, open);
        if (open && !LevelManager.get(i + 1).rivals.isEmpty()) magpie(g, x + 66 * s, y - 74 * s, s, time + i);
        if (i + 1 == unlocked && !profile.record(i + 1).escaped) {
            double hop = Math.abs(Math.sin(time * 3)) * 12;
            double top = y - 128 * s - hop;
            fill(g, new Color(60, 30, 8), Art.poly(x - 16, top - 20, x + 16, top - 20, x, top + 6));
            fill(g, Art.GOLD, Art.poly(x - 12, top - 17, x + 12, top - 17, x, top + 1));
        }
    }

    /** A bird over every heist where the rival thief turns up. */
    private static void magpie(Graphics2D g, double x, double y, double s, double time) {
        double bx = x + Math.sin(time * 0.7) * 20 * s;
        double by = y + Math.cos(time * 1.1) * 8 * s;
        double flap = Math.sin(time * 9) * 7 * s;
        double face = Math.cos(time * 0.7) >= 0 ? 1 : -1;
        fill(g, new Color(52, 140, 206), Art.poly(bx - face * 6 * s, by, bx - face * 22 * s, by + 3 * s, bx - face * 21 * s, by - 2 * s));
        fill(g, new Color(16, 14, 34), oval(bx, by, 9 * s, 5.4 * s));
        fill(g, Color.WHITE, oval(bx + face * s, by + 2.4 * s, 5 * s, 2.6 * s));
        fill(g, new Color(16, 14, 34), oval(bx + face * 9 * s, by - 3 * s, 4.6 * s, 4.4 * s));
        fill(g, Art.AMBER, Art.poly(bx + face * 12 * s, by - 4.6 * s, bx + face * 19 * s, by - 2 * s, bx + face * 12 * s, by - 1 * s));
        fill(g, new Color(38, 70, 140), Art.poly(bx - 5 * s, by - 2 * s, bx + 5 * s, by - 2 * s, bx - face * 3 * s, by - 5 * s - flap));
    }

    /** The player's marker runs along the rooftops to the chosen heist. */
    private void thief(Graphics2D g, double time, double at) {
        int leg = (int) Math.min(PLACES.length - 1, Math.floor(at));
        double f = at - leg;
        Point2D p = road(leg, f);
        boolean moving = f > 0.001;
        Point2D ahead = road(leg, Math.min(1, f + 0.02));
        double s = size();
        double stand = moving ? Math.min(1, Math.min(f, 1 - f) * 8) : 0;
        double px = p.getX() - (1 - stand) * 62 * s;
        double py = p.getY() + (1 - stand) * 10 * s;
        Graphics2D t = (Graphics2D) g.create();
        t.translate(px, py - Math.abs(Math.sin(time * 9)) * (moving ? 9 : 0));
        t.scale(0.78 * s, 0.78 * s);
        glow(t, 0, -26, 46, Art.TEAL, 0.5);
        ActorArt.player(t, 0, 0, !moving ? Direction.RIGHT : ahead.getX() < p.getX() ? Direction.LEFT : Direction.RIGHT, moving ? time * 16 : 0, time, false);
        t.dispose();
    }

    private void fog(Graphics2D g, int i, double time) {
        double s = size();
        for (int k = 0; k < 6; k++) {
            double a = k * 1.05 + i;
            double x = x(i) + (Math.cos(a) * 66 + Math.sin(time * 0.32 + k + i) * 20) * s;
            double y = y(i) + (Math.sin(a) * 32 - 24 + Math.cos(time * 0.27 + k * 2) * 8) * s;
            glow(g, x, y, 96 * s, new Color(112, 120, 176), 0.5);
        }
    }

    private void plaque(Graphics2D g, int i, double time, int selected, int hovered) {
        double s = size();
        double x = x(i);
        double y = y(i) + 66 * s;
        boolean open = i + 1 <= unlocked;
        boolean chosen = i + 1 == selected;
        PlayerProfile.Record record = profile.record(i + 1);
        if (!open) {
            fill(g, new Color(16, 17, 40, 230), oval(x, y - 78 * s, 21, 21));
            outline(g, new Color(120, 126, 180), 2, oval(x, y - 78 * s, 21, 21));
            Art.icon(g, Art.Icon.LOCK, x, y - 78 * s, 23, new Color(170, 176, 220));
            return;
        }
        String name = LevelManager.get(i + 1).name;
        g.setFont(Art.bold(16));
        double width = g.getFontMetrics().getStringBounds(name, g).getWidth() + 52;
        double left = x - width / 2;
        fill(g, new Color(0, 0, 0, 120), Art.round(left + 1, y - 13, width, 30, 30));
        fill(g, chosen ? Art.GOLD : i + 1 == hovered ? new Color(70, 76, 130) : new Color(22, 24, 52, 235), Art.round(left, y - 16, width, 30, 30));
        outline(g, chosen ? Color.WHITE : new Color(150, 156, 210, 130), 1.5, Art.round(left, y - 16, width, 30, 30));
        fill(g, chosen ? new Color(96, 48, 10) : Art.GOLD, oval(left + 16, y - 1, 12, 12));
        Art.text(g, String.valueOf(i + 1), left + 16, y + 5, Art.bold(16), chosen ? Art.GOLD : Art.INK, Art.Align.CENTER);
        Art.text(g, name, left + 35, y + 5, Art.bold(16), chosen ? new Color(54, 28, 6) : Art.TEXT, Art.Align.LEFT);
        if (!record.escaped) return;
        boolean[] stars = {record.escaped, record.ledger, record.ghost};
        for (int k = 0; k < 3; k++) Art.icon(g, Art.Icon.STAR, x + (k - 1) * 23 - (record.dare ? 13 : 0), y + 28 + (k == 1 ? 3 : 0), 22, stars[k] ? null : new Color(54, 58, 100));
        if (record.dare) seal(g, x + 42, y + 29, 12);
    }

    /** The wax seal that marks a dare won. */
    static void seal(Graphics2D g, double x, double y, double r) {
        Path2D wax = new Path2D.Double();
        for (int i = 0; i <= 24; i++) {
            double a = i * Math.PI / 12;
            double q = r * (i % 2 == 0 ? 1.08 : 0.92);
            if (i == 0) wax.moveTo(x + Math.cos(a) * q, y + Math.sin(a) * q);
            else wax.lineTo(x + Math.cos(a) * q, y + Math.sin(a) * q);
        }
        wax.closePath();
        fill(g, new Color(20, 6, 14, 120), java.awt.geom.AffineTransform.getTranslateInstance(1, 2).createTransformedShape(wax));
        vertical(g, new Color(230, 60, 76), new Color(140, 20, 46), y - r, y + r, wax);
        outline(g, new Color(255, 170, 170, 150), r * 0.1, oval(x, y, r * 0.68, r * 0.68));
        Art.text(g, "D", x, y + r * 0.36, Art.display(r), new Color(255, 214, 200), Art.Align.CENTER);
    }
}
