package gui;

import enums.Direction;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

/** The city at night, behind the menus. Buildings are painted once per window size. */
final class Skyline {
    private static BufferedImage cache;
    private static boolean cachedTitle;

    private Skyline() { }

    static void paint(Graphics2D g, double w, double h, double time, double dim, boolean title) {
        AffineTransform screen = g.getTransform();
        int pw = (int) Math.ceil(w * screen.getScaleX());
        int ph = (int) Math.ceil(h * screen.getScaleY());
        if (cache == null || cache.getWidth() != pw || cache.getHeight() != ph || cachedTitle != title) {
            cachedTitle = title;
            cache = new BufferedImage(pw, ph, BufferedImage.TYPE_INT_RGB);
            Graphics2D p = cache.createGraphics();
            Art.quality(p);
            p.scale(screen.getScaleX(), screen.getScaleY());
            city(p, w, h, title);
            p.dispose();
        }
        g.setTransform(AffineTransform.getTranslateInstance(screen.getTranslateX(), screen.getTranslateY()));
        g.drawImage(cache, 0, 0, null);
        g.setTransform(screen);

        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_OFF);
        for (int i = 0; i < 46; i++) {
            double twinkle = Math.pow(Art.wave(time + i * 2.3, 1.1 + i % 5 * 0.3), 3);
            g.setColor(new Color(255, 255, 255, (int) (200 * twinkle)));
            g.fillRect((int) (Art.hash(i, 3, 1) * w), (int) (Art.hash(i, 4, 2) * h * 0.44), 3, 3);
        }
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 0; i < 2; i++) {
            double baseX = w * (i == 0 ? 0.22 : 0.64);
            double a = -Math.PI / 2 + Math.sin(time * 0.32 + i * 2.4) * 0.55;
            double far = h * 0.95;
            g.setPaint(new java.awt.GradientPaint((float) baseX, (float) (h * 0.78), new Color(255, 240, 190, 62),
                    (float) (baseX + Math.cos(a) * far), (float) (h * 0.78 + Math.sin(a) * far), new Color(255, 240, 190, 0)));
            g.fill(Art.poly(baseX, h * 0.78, baseX + Math.cos(a - 0.07) * far, h * 0.78 + Math.sin(a - 0.07) * far,
                    baseX + Math.cos(a + 0.07) * far, h * 0.78 + Math.sin(a + 0.07) * far));
        }
        double drift = time * 14 % w;
        for (int i = 0; i < 2; i++) FOG[title ? 1 : 0].draw(g, "", drift - i * w, h * 0.6, w, h * 0.34, p -> fog(p, w, h * 0.34));
        if (dim > 0) Art.fill(g, new Color(8, 9, 22, (int) (255 * dim)), new Rectangle2D.Double(0, 0, w, h));
    }

    private static final Sprites.Layer[] FOG = {new Sprites.Layer(), new Sprites.Layer()};

    /** A strip of mist whose ends meet, so two copies can drift past for ever. */
    private static void fog(Graphics2D g, double w, double h) {
        for (int i = 0; i < 9; i++) {
            double x = Art.hash(i, 8, 3) * w;
            for (int wrap = -1; wrap <= 1; wrap++) Art.glow(g, x + wrap * w, h * (0.35 + 0.1 * (i % 4)), h * 0.6, new Color(120, 130, 200), 0.1);
        }
    }

    private static void city(Graphics2D g, double w, double h, boolean title) {
        Art.vertical(g, new Color(10, 12, 38), new Color(86, 56, 112), 0, h * 0.86, new Rectangle2D.Double(0, 0, w, h));
        double mx = w * (title ? 0.735 : 0.72);
        double my = h * (title ? 0.405 : 0.25);
        double r = title ? 318 : 108;
        Art.glow(g, mx, my, r * 2.7, new Color(255, 214, 160), 0.36);
        Art.vertical(g, new Color(255, 246, 220), new Color(255, 218, 168), my - r, my + r, Art.oval(mx, my, r, r));
        double[][] craters = {{-0.32, -0.24, 0.22, 0.18}, {0.28, 0.32, 0.3, 0.25}, {0.4, -0.38, 0.13, 0.11}, {-0.5, 0.3, 0.16, 0.14}, {0.02, -0.62, 0.17, 0.1}, {-0.1, 0.12, 0.1, 0.08}};
        for (double[] c : craters) {
            Art.fill(g, new Color(226, 190, 146, 90), Art.oval(mx + c[0] * r, my + c[1] * r, c[2] * r, c[3] * r));
            Art.fill(g, new Color(255, 240, 208, 110), Art.oval(mx + c[0] * r + r * 0.02, my + c[1] * r + r * 0.02, c[2] * r * 0.8, c[3] * r * 0.78));
        }
        if (title) {
            for (int i = 0; i < 4; i++) {
                double cy = my - r * 0.5 + i * r * 0.36;
                Art.fill(g, new Color(70, 48, 104, 70), Art.round(mx - r * (1.5 - i * 0.2), cy, r * (1.6 + i * 0.25), 16 + i * 5, 30));
                Art.fill(g, new Color(70, 48, 104, 55), Art.round(mx - r * (0.2 + i * 0.3), cy + 15, r * 1.5, 12 + i * 4, 30));
            }
        }
        double low = title ? h * 0.13 : 0;
        layer(g, w, h, 1, h * 0.46 + low * 1.5, 92, new Color(62, 48, 104), new Color(88, 60, 116), 0.10);
        layer(g, w, h, 2, h * 0.58 + low, 126, new Color(38, 32, 78), new Color(52, 40, 88), 0.26);
        layer(g, w, h, 3, h * 0.73 + low * 0.6, 168, new Color(20, 19, 50), new Color(24, 22, 54), 0.34);
        Art.vertical(g, new Color(8, 9, 22, 0), new Color(8, 9, 22, 235), h * 0.62, h, new Rectangle2D.Double(0, h * 0.62, w, h * 0.38));
        if (title) {
            g.setPaint(new java.awt.GradientPaint(0, 0, new Color(6, 7, 20, 215), (float) (w * 0.5), 0, new Color(6, 7, 20, 0)));
            g.fill(new Rectangle2D.Double(0, 0, w * 0.5, h));
        }
    }

    private static void layer(Graphics2D g, double w, double h, int depth, double horizon, double width, Color top, Color bottom, double lit) {
        double x = -40;
        for (int i = 0; x < w; i++) {
            double bw = width * (0.6 + Art.hash(i, depth, 1) * 0.9);
            double roof = horizon - Art.hash(i, depth, 2) * h * 0.17;
            Art.vertical(g, top, bottom, roof, h, new Rectangle2D.Double(x, roof, bw + 1, h - roof));
            double kind = Art.hash(i, depth, 3);
            g.setColor(top);
            if (kind < 0.35) g.fill(Art.poly(x - 5, roof + 1, x + bw / 2, roof - bw * 0.42, x + bw + 5, roof + 1));
            else if (kind < 0.5) {
                g.fill(Art.oval(x + bw / 2, roof + 2, bw * 0.4, bw * 0.36));
                g.fill(new Rectangle2D.Double(x + bw / 2 - 1.5, roof - bw * 0.64, 3, bw * 0.35));
            } else if (kind < 0.75) {
                g.fill(new Rectangle2D.Double(x + bw * 0.2, roof - 24, 15, 26));
                g.fill(new Rectangle2D.Double(x + bw * 0.62, roof - 15, 12, 17));
            }
            double step = 20 + depth * 5;
            for (double wy = roof + 20; wy < h * 0.95; wy += step * 1.35) {
                for (double wx = x + 12; wx < x + bw - 14; wx += step) {
                    double n = Art.hash((int) wx, (int) wy, depth);
                    if (n > lit) continue;
                    Color light = n < lit * 0.25 ? new Color(150, 200, 255) : new Color(255, 200, 110);
                    Art.fill(g, Art.alpha(light, 0.3 + depth * 0.17), new Rectangle2D.Double(wx, wy, 5 + depth * 1.7, 8 + depth * 2.2));
                }
            }
            x += bw;
        }
    }

    // ---- title scene ----------------------------------------------------

    /**
     * The Shadow on a rooftop in front of the full moon, with the torn ledger on the wind.
     *
     * @param lean how far the mouse is from the middle of the window, -1 to 1
     * @param pages ledger pages recovered so far; they glow gold
     */
    static void hero(Graphics2D g, double w, double h, double time, double lean, int pages) {
        double left = w * 0.34;
        HERO.draw(g, time, left, 0, w - left, h, p -> {
            p.translate(-left, 0);
            scene(p, w, h, time, lean, pages);
        });
    }

    private static final Reel HERO = new Reel();

    private static void scene(Graphics2D g, double w, double h, double time, double lean, int pages) {
        double roofY = h * 0.865;
        double x = w * 0.715 - lean * 16;
        for (int i = 0; i < 5; i++) bird(g, w, h, time, i);
        for (int i = 0; i < 10; i++) if (i % 3 == 0) page(g, w, h, time, lean, i, i < pages);

        Graphics2D roof = (Graphics2D) g.create();
        roof.translate(-lean * 16, 0);
        ROOF.draw(roof, "", w * 0.36, roofY - 190, w * 0.7, h - roofY + 190, p -> {
            p.translate(-w * 0.36, -(roofY - 190));
            roof(p, w, h, roofY);
        });
        double smokeX = w * 0.90;
        for (int i = 0; i < 7; i++) {
            double t = (time * 0.11 + i / 7.0) % 1;
            Art.glow(roof, smokeX - t * 120 + Math.sin(time * 0.7 + i) * 8, roofY - 150 - t * 230, 26 + t * 70, new Color(150, 150, 200), 0.3 * (1 - t) * Math.min(1, t * 6));
        }
        watcher(roof, w * 0.915, roofY - 149, time);
        // Stolen goods.
        Graphics2D idol = (Graphics2D) roof.create();
        idol.translate(w * 0.812, roofY - 34);
        idol.scale(1.7, 1.7);
        ActorArt.item(idol, enums.ItemType.IDOL, 0, 0, time);
        idol.translate(-34, 8);
        ActorArt.item(idol, enums.ItemType.GOLD, 0, 0, time + 1);
        idol.dispose();
        roof.dispose();

        Portraits.shadow(g, x, roofY + 4, 1.5, time);
        for (int i = 0; i < 10; i++) if (i % 3 != 0) page(g, w, h, time, lean, i, i < pages);
    }

    private static final Sprites.Layer ROOF = new Sprites.Layer();

    private static void roof(Graphics2D g, double w, double h, double roofY) {
        java.awt.Shape slope = Art.poly(w * 0.40, h + 10, w * 0.52, roofY, w * 0.955, roofY, w * 1.05, h + 10);
        Art.vertical(g, new Color(44, 38, 86), new Color(12, 11, 30), roofY, h, slope);
        java.awt.Shape clip = g.getClip();
        g.clip(slope);
        for (int row = 0; row < 8; row++) {
            double y = roofY + 8 + row * 22 + row * row * 1.2;
            double size = 30 + row * 3;
            for (int i = 0; i < 60; i++) {
                double tx = w * 0.36 + i * size + (row % 2) * size / 2;
                double tone = 0.75 + 0.5 * Art.hash(i, row, 9);
                Art.vertical(g, Art.shade(new Color(58, 50, 108), tone), Art.shade(new Color(26, 23, 58), tone), y, y + 26,
                        Art.round(tx, y - 14, size - 2, 40, 18));
                Art.outline(g, new Color(8, 7, 22, 150), 1.6, Art.round(tx, y - 14, size - 2, 40, 18));
            }
        }
        g.setClip(clip);
        Art.vertical(g, new Color(112, 100, 168), new Color(46, 40, 88), roofY - 4, roofY + 14, Art.round(w * 0.515, roofY - 4, w * 0.445, 17, 8));
        Art.line(g, new Color(255, 232, 190, 170), 2.4, w * 0.52, roofY - 3, w * 0.955, roofY - 3);
        // The block under the front foot: a gargoyle plinth.
        double bx = w * 0.715 + 62;
        double top = roofY + 4 - Portraits.LEDGE * 1.5;
        Art.vertical(g, new Color(92, 86, 146), new Color(38, 34, 74), top, roofY + 4, Art.round(bx - 4, top, 104, Portraits.LEDGE * 1.5, 6));
        Art.vertical(g, new Color(134, 126, 190), new Color(82, 74, 132), top - 2, top + 16, Art.round(bx - 14, top - 2, 124, 17, 7));
        Art.line(g, new Color(255, 232, 190, 190), 2.2, bx - 10, top - 1, bx + 106, top - 1);
        Art.outline(g, new Color(16, 14, 40, 170), 2.4, Art.round(bx + 12, top + 24, 70, 30, 6));
        // Chimney.
        double cx = w * 0.885;
        Art.vertical(g, new Color(70, 58, 112), new Color(30, 26, 62), roofY - 130, roofY + 10, Art.round(cx, roofY - 130, 70, 144, 4));
        for (int row = 0; row < 8; row++) {
            for (int i = 0; i < 3; i++) Art.outline(g, new Color(14, 12, 36, 150), 1.6, Art.round(cx + i * 24 - (row % 2) * 10, roofY - 116 + row * 16, 24, 16, 2));
        }
        Art.vertical(g, new Color(120, 106, 174), new Color(64, 56, 110), roofY - 148, roofY - 126, Art.round(cx - 9, roofY - 148, 88, 22, 6));
        Art.line(g, new Color(255, 232, 190, 170), 2, cx - 6, roofY - 147, cx + 76, roofY - 147);
    }

    /** A magpie on the chimney. It has noticed the idol. */
    private static void watcher(Graphics2D target, double x, double y, double time) {
        Graphics2D g = (Graphics2D) target.create();
        double t = time % 7;
        double hop = t > 5 && t < 5.6 ? Math.sin((t - 5) / 0.6 * Math.PI) * 12 : 0;
        g.translate(x, y - hop);
        Color ink = new Color(12, 11, 28);
        Art.line(g, ink, 3, -4, 0, -3, -9);
        Art.line(g, ink, 3, 6, 0, 5, -9);
        Art.fill(g, new Color(34, 104, 160), Art.poly(12, -20, 62, 6, 56, 13, 6, -8));
        Art.fill(g, ink, Art.oval(4, -21, 21, 14));
        Art.fill(g, new Color(240, 240, 250), Art.oval(0, -16, 13, 7.5));
        Art.fill(g, new Color(52, 130, 196), Art.oval(13, -23, 13, 7));
        double nod = t > 2 && t < 3.4 ? 3 : 0;
        Art.fill(g, ink, Art.oval(-15, -37 + nod, 11.5, 11));
        Art.fill(g, Art.AMBER, Art.poly(-24, -40 + nod, -41, -33 + nod, -24, -32 + nod));
        if (time % 2.9 > 0.12) {
            Art.fill(g, Color.WHITE, Art.oval(-18, -39 + nod, 3.4, 3.6));
            Art.fill(g, ink, Art.oval(-19, -38.6 + nod, 1.7, 1.9));
        }
        g.dispose();
    }

    private static void bird(Graphics2D g, double w, double h, double time, int i) {
        double span = w * 0.75;
        double x = w * 0.42 + (time * (26 + i * 3) + i * 170) % span;
        double y = h * (0.27 + 0.05 * (i % 3)) + Math.sin(time * 0.8 + i * 2) * 18;
        double flap = Math.sin(time * 7 + i * 1.7) * 8;
        double size = 0.7 + 0.3 * (i % 3);
        java.awt.geom.Path2D wings = new java.awt.geom.Path2D.Double();
        wings.moveTo(x - 20 * size, y - flap * size);
        wings.quadTo(x - 8 * size, y - 7 * size, x, y);
        wings.quadTo(x + 8 * size, y - 7 * size, x + 20 * size, y - flap * size);
        Art.outline(g, new Color(24, 20, 48, 220), 3.4 * size, wings);
    }

    /** A ledger page tumbling past. Recovered ones shine. */
    private static void page(Graphics2D target, double w, double h, double time, double lean, int i, boolean found) {
        double depth = 0.55 + 0.75 * Art.hash(i, 5, 7);
        double travel = w * 0.75;
        double along = (time * (46 + 44 * depth) + Art.hash(i, 1, 7) * travel) % travel;
        double x = w * 1.04 - along - lean * 60 * depth;
        double y = h * (0.12 + 0.72 * Art.hash(i, 2, 7)) + Math.sin(time * 1.1 + i * 1.9) * 46;
        double fade = Math.min(1, Math.min(along / 160, (travel - along) / 260));
        if (fade <= 0) return;
        Graphics2D g = (Graphics2D) target.create();
        g.translate(x, y);
        if (found) Art.glow(g, 0, 0, 58 * depth, Art.GOLD, 0.5 * fade);
        Art.fade(g, fade * (found ? 1 : 0.62));
        g.rotate(Math.sin(time * 1.3 + i) * 0.7);
        g.scale(depth, depth * (0.25 + 0.75 * Math.abs(Math.cos(time * 1.7 + i * 2.3))));
        Art.fill(g, found ? new Color(255, 226, 140) : new Color(214, 204, 190), Art.poly(-17, -22, 15, -24, 18, 20, 8, 18, 2, 24, -6, 19, -17, 22));
        for (int line = 0; line < 5; line++) Art.line(g, new Color(110, 78, 60, 180), 2, -11, -14 + line * 7, line == 4 ? 2 : 11, -14.5 + line * 7);
        g.dispose();
    }
}
