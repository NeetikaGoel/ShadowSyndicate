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

    private Skyline() { }

    static void paint(Graphics2D g, double w, double h, double time, double dim, boolean hero) {
        AffineTransform screen = g.getTransform();
        int pw = (int) Math.ceil(w * screen.getScaleX());
        int ph = (int) Math.ceil(h * screen.getScaleY());
        if (cache == null || cache.getWidth() != pw || cache.getHeight() != ph) {
            cache = new BufferedImage(pw, ph, BufferedImage.TYPE_INT_RGB);
            Graphics2D p = cache.createGraphics();
            Art.quality(p);
            p.scale(screen.getScaleX(), screen.getScaleY());
            city(p, w, h);
            p.dispose();
        }
        g.setTransform(AffineTransform.getTranslateInstance(screen.getTranslateX(), screen.getTranslateY()));
        g.drawImage(cache, 0, 0, null);
        g.setTransform(screen);

        for (int i = 0; i < 46; i++) {
            double twinkle = Math.pow(Art.wave(time + i * 2.3, 1.1 + i % 5 * 0.3), 3);
            Art.fill(g, new Color(255, 255, 255, (int) (200 * twinkle)), Art.oval(Art.hash(i, 3, 1) * w, Art.hash(i, 4, 2) * h * 0.44, 1.7, 1.7));
        }
        for (int i = 0; i < 2; i++) {
            double baseX = w * (i == 0 ? 0.22 : 0.64);
            double a = -Math.PI / 2 + Math.sin(time * 0.32 + i * 2.4) * 0.55;
            double far = h * 0.95;
            g.setPaint(new java.awt.GradientPaint((float) baseX, (float) (h * 0.78), new Color(255, 240, 190, 62),
                    (float) (baseX + Math.cos(a) * far), (float) (h * 0.78 + Math.sin(a) * far), new Color(255, 240, 190, 0)));
            g.fill(Art.poly(baseX, h * 0.78, baseX + Math.cos(a - 0.07) * far, h * 0.78 + Math.sin(a - 0.07) * far,
                    baseX + Math.cos(a + 0.07) * far, h * 0.78 + Math.sin(a + 0.07) * far));
        }
        for (int i = 0; i < 7; i++) {
            double x = Art.hash(i, 8, 3) * (w + 900) + time * (9 + i * 2.5);
            x = x % (w + 900) - 450;
            Art.glow(g, x, h * (0.72 + 0.05 * (i % 4)), 330, new Color(120, 130, 200), 0.09);
        }
        if (hero) hero(g, w, h, time);
        if (dim > 0) Art.fill(g, new Color(8, 9, 22, (int) (255 * dim)), new Rectangle2D.Double(0, 0, w, h));
    }

    private static void city(Graphics2D g, double w, double h) {
        Art.vertical(g, new Color(10, 12, 38), new Color(86, 56, 112), 0, h * 0.86, new Rectangle2D.Double(0, 0, w, h));
        double mx = w * 0.72;
        double my = h * 0.25;
        Art.glow(g, mx, my, 460, new Color(255, 226, 170), 0.34);
        Art.fill(g, new Color(255, 238, 200), Art.oval(mx, my, 108, 108));
        Art.fill(g, new Color(232, 206, 164, 130), Art.oval(mx - 34, my - 26, 24, 20));
        Art.fill(g, new Color(232, 206, 164, 110), Art.oval(mx + 30, my + 34, 33, 27));
        Art.fill(g, new Color(232, 206, 164, 100), Art.oval(mx + 44, my - 42, 14, 12));
        layer(g, w, h, 1, h * 0.46, 92, new Color(62, 48, 104), new Color(88, 60, 116), 0.10);
        layer(g, w, h, 2, h * 0.58, 126, new Color(38, 32, 78), new Color(52, 40, 88), 0.26);
        layer(g, w, h, 3, h * 0.73, 168, new Color(20, 19, 50), new Color(24, 22, 54), 0.34);
        Art.vertical(g, new Color(8, 9, 22, 0), new Color(8, 9, 22, 235), h * 0.62, h, new Rectangle2D.Double(0, h * 0.62, w, h * 0.38));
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

    /** The player on a rooftop, scarf in the wind. */
    private static void hero(Graphics2D g, double w, double h, double time) {
        double roofY = h * 0.83;
        double x = w * 0.72;
        Art.vertical(g, new Color(30, 27, 62), new Color(10, 10, 24), roofY, h, Art.poly(w * 0.5, h, w * 0.55, roofY, w * 0.93, roofY, w, h * 0.9, w, h));
        Art.line(g, new Color(160, 140, 220, 150), 3, w * 0.55, roofY, w * 0.93, roofY);
        for (int i = 0; i < 12; i++) Art.line(g, new Color(0, 0, 0, 70), 2, w * 0.55 + i * w * 0.033, roofY + 3, w * 0.53 + i * w * 0.036, h);
        Art.fill(g, new Color(22, 19, 46), Art.round(w * 0.86, roofY - 90, 54, 92, 4));
        Art.fill(g, new Color(40, 34, 72), Art.round(w * 0.86 - 6, roofY - 98, 66, 14, 4));
        Graphics2D p = (Graphics2D) g.create();
        p.translate(x, roofY + 3);
        p.scale(5.4, 5.4);
        ActorArt.player(p, 0, 0, Direction.RIGHT, 0, time, false);
        p.dispose();
        Graphics2D idol = (Graphics2D) g.create();
        idol.translate(x + 150, roofY - 34);
        idol.scale(1.7, 1.7);
        ActorArt.item(idol, enums.ItemType.IDOL, 0, 0, time);
        idol.dispose();
    }
}
