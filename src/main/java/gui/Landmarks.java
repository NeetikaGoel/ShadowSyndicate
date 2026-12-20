package gui;

import static gui.Art.alpha;
import static gui.Art.fill;
import static gui.Art.glow;
import static gui.Art.line;
import static gui.Art.mix;
import static gui.Art.outline;
import static gui.Art.oval;
import static gui.Art.poly;
import static gui.Art.shade;
import static gui.Art.vertical;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

/**
 * One building per heist for the city map, drawn from above at an angle. Ground coordinates u (down to the right)
 * and v (down to the left) are turned into the picture by {@link #px} and {@link #py}; z is height.
 */
final class Landmarks {
    private static final Color STONE = new Color(150, 150, 190);
    private static final Color WARM = new Color(255, 206, 116);
    private static final Color INK = new Color(12, 11, 28);

    private Landmarks() { }

    private static double px(double u, double v) { return (u - v) * 0.9; }
    private static double py(double u, double v, double z) { return (u + v) * 0.45 - z; }

    private static Path2D quad(double... uvz) {
        double[] points = new double[uvz.length / 3 * 2];
        for (int i = 0; i < uvz.length / 3; i++) {
            points[i * 2] = px(uvz[i * 3], uvz[i * 3 + 1]);
            points[i * 2 + 1] = py(uvz[i * 3], uvz[i * 3 + 1], uvz[i * 3 + 2]);
        }
        return poly(points);
    }

    /** The whole landmark: a still picture plus whatever moves. Its middle stands at x, y. */
    static void draw(Graphics2D target, int id, double x, double y, double size, double time, boolean open) {
        Graphics2D g = (Graphics2D) target.create();
        g.translate(x, y);
        g.scale(size, size);
        if (open) glow(g, 0, 0, 150, TileArt.look(game.LevelManager.get(id).theme).light, 0.3);
        Sprites.draw(g, "landmark" + id + open, -150, -190, 300, 280, p -> {
            p.translate(150, 190);
            still(p, id);
            if (!open) {
                p.setComposite(java.awt.AlphaComposite.SrcAtop);
                p.setColor(new Color(20, 22, 50, 205));
                p.fillRect(-150, -190, 300, 280);
            }
        });
        if (open) moving(g, id, time);
        g.dispose();
    }

    // ---- building blocks ------------------------------------------------

    private static void box(Graphics2D g, double u, double v, double du, double dv, double z, double dz, Color color) {
        Path2D left = quad(u, v + dv, z, u + du, v + dv, z, u + du, v + dv, z + dz, u, v + dv, z + dz);
        Path2D right = quad(u + du, v + dv, z, u + du, v, z, u + du, v, z + dz, u + du, v + dv, z + dz);
        Path2D top = quad(u, v, z + dz, u + du, v, z + dz, u + du, v + dv, z + dz, u, v + dv, z + dz);
        double low = py(u + du, v + dv, z);
        vertical(g, shade(color, 0.62), shade(color, 0.42), low - dz - 20, low, left);
        vertical(g, shade(color, 0.92), shade(color, 0.66), low - dz - 20, low, right);
        fill(g, mix(color, Color.WHITE, 0.12), top);
        outline(g, alpha(INK, 0.55), 1.2, left);
        outline(g, alpha(INK, 0.55), 1.2, right);
        outline(g, alpha(INK, 0.4), 1, top);
    }

    /** A roof with its ridge along u. */
    private static void gable(Graphics2D g, double u, double v, double du, double dv, double z, double rise, Color color) {
        double o = 3;
        Path2D back = quad(u - o, v - o, z, u + du + o, v - o, z, u + du + o, v + dv / 2, z + rise, u - o, v + dv / 2, z + rise);
        Path2D front = quad(u - o, v + dv + o, z, u + du + o, v + dv + o, z, u + du + o, v + dv / 2, z + rise, u - o, v + dv / 2, z + rise);
        Path2D end = quad(u + du, v, z, u + du, v + dv, z, u + du, v + dv / 2, z + rise);
        fill(g, shade(color, 0.6), back);
        fill(g, shade(color, 0.9), end);
        vertical(g, mix(color, Color.WHITE, 0.16), shade(color, 0.7), py(u, v + dv / 2, z + rise), py(u + du, v + dv, z), front);
        outline(g, alpha(INK, 0.6), 1.2, front);
        outline(g, alpha(INK, 0.5), 1.1, end);
    }

    private static void spire(Graphics2D g, double u, double v, double side, double z, double rise, Color color) {
        double o = 3;
        double m = side / 2;
        Path2D left = quad(u - o, v + side + o, z, u + side + o, v + side + o, z, u + m, v + m, z + rise);
        Path2D right = quad(u + side + o, v + side + o, z, u + side + o, v - o, z, u + m, v + m, z + rise);
        fill(g, shade(color, 0.7), left);
        fill(g, mix(color, Color.WHITE, 0.14), right);
        outline(g, alpha(INK, 0.6), 1.2, left);
        outline(g, alpha(INK, 0.6), 1.2, right);
    }

    /** Lit windows on the two visible walls of a box. */
    private static void windows(Graphics2D g, double u, double v, double du, double dv, double z, double dz, int across, int rows, int salt) {
        for (int r = 0; r < rows; r++) {
            double z0 = z + dz * (r + 0.35) / rows;
            double tall = Math.min(9, dz / rows * 0.48);
            for (int i = 0; i < across; i++) {
                Color light = Art.hash(i, r, salt) < 0.68 ? WARM : new Color(50, 52, 90);
                double a = u + du * (i + 0.32) / across;
                double b = a + du * 0.36 / across;
                fill(g, light, quad(a, v + dv, z0, b, v + dv, z0, b, v + dv, z0 + tall, a, v + dv, z0 + tall));
                light = Art.hash(i, r, salt + 7) < 0.68 ? mix(WARM, Color.WHITE, 0.2) : new Color(60, 62, 104);
                a = v + dv * (i + 0.32) / across;
                b = a + dv * 0.36 / across;
                fill(g, light, quad(u + du, a, z0, u + du, b, z0, u + du, b, z0 + tall, u + du, a, z0 + tall));
            }
        }
    }

    private static void drum(Graphics2D g, double u, double v, double radius, double z, double dz, Color color) {
        double x = px(u, v);
        double y = py(u, v, z);
        Path2D side = new Path2D.Double();
        side.moveTo(x - radius, y - dz);
        side.lineTo(x - radius, y);
        side.curveTo(x - radius, y + radius * 0.66, x + radius, y + radius * 0.66, x + radius, y);
        side.lineTo(x + radius, y - dz);
        side.closePath();
        g.setPaint(new java.awt.GradientPaint((float) (x - radius), 0, shade(color, 0.5), (float) (x + radius), 0, shade(color, 1.05)));
        g.fill(side);
        outline(g, alpha(INK, 0.5), 1.2, side);
        fill(g, mix(color, Color.WHITE, 0.14), oval(x, y - dz, radius, radius * 0.5));
    }

    private static void plot(Graphics2D g, double half, Color color) {
        fill(g, new Color(4, 5, 16, 120), quad(-half - 8, -half - 2, 0, half + 8, -half - 2, 0, half + 8, half + 12, 0, -half - 8, half + 12, 0));
        box(g, -half, -half, half * 2, half * 2, 0, 5, color);
    }

    private static void tree(Graphics2D g, double u, double v, double size) {
        double x = px(u, v);
        double y = py(u, v, 5);
        fill(g, new Color(0, 0, 0, 80), oval(x, y, size * 0.7, size * 0.3));
        fill(g, new Color(22, 62, 64), oval(x, y - size * 0.8, size * 0.66, size * 0.8));
        fill(g, new Color(44, 104, 92), oval(x + size * 0.16, y - size, size * 0.4, size * 0.46));
    }

    /** A small filler house for the streets in between. */
    static void house(Graphics2D g, double x, double y, double size, Color wall, Color roof, int salt) {
        Graphics2D p = (Graphics2D) g.create();
        p.translate(x, y);
        double tall = size * (0.55 + Art.hash(salt, 1, 2) * 0.8);
        double du = size * (0.8 + Art.hash(salt, 2, 2) * 0.5);
        fill(p, new Color(3, 4, 14, 100), quad(0, 0, 0, du + 5, 0, 0, du + 5, size + 7, 0, 0, size + 7, 0));
        box(p, 0, 0, du, size, 0, tall, wall);
        windows(p, 0, 0, du, size, 0, tall, 2, tall > size ? 2 : 1, salt);
        double kind = Art.hash(salt, 3, 2);
        if (kind < 0.6) gable(p, 0, 0, du, size, tall, size * 0.55, roof);
        else if (kind < 0.85) spire(p, 0, 0, size, tall, size * 0.6, roof);
        else box(p, du * 0.2, size * 0.2, du * 0.3, size * 0.3, tall, 6, roof);
        p.dispose();
    }

    // ---- the ten --------------------------------------------------------

    private static void still(Graphics2D g, int id) {
        Color gold = new Color(226, 168, 70);
        switch (id) {
            case 1:
                plot(g, 56, new Color(62, 66, 110));
                townhouse(g, -50, -50, 40, 34, 58, new Color(150, 110, 120), new Color(160, 70, 70), 1);
                townhouse(g, 4, -50, 40, 34, 42, new Color(120, 120, 160), new Color(80, 92, 160), 2);
                townhouse(g, -50, 8, 36, 36, 36, new Color(168, 136, 110), new Color(96, 72, 120), 3);
                townhouse(g, 6, 6, 42, 38, 52, new Color(140, 120, 150), new Color(190, 98, 70), 4);
                break;
            case 2:
                plot(g, 58, new Color(56, 60, 104));
                for (int i = 0; i < 3; i++) townhouse(g, -54 + i * 36, -52, 30, 32, 40 + i % 2 * 12, new Color(132, 112, 150), i == 1 ? new Color(60, 120, 140) : new Color(150, 64, 88), 5 + i);
                for (int i = 0; i < 3; i++) townhouse(g, -54 + i * 36, 24, 30, 26, 22 + i % 2 * 6, new Color(150, 124, 130), i == 1 ? new Color(170, 80, 70) : new Color(70, 90, 160), 9 + i);
                break;
            case 3:
                plot(g, 58, new Color(88, 72, 70));
                box(g, -52, -50, 92, 46, 5, 44, new Color(150, 110, 90));
                windows(g, -52, -50, 92, 46, 5, 44, 4, 1, 12);
                gable(g, -52, -50, 92, 46, 49, 26, new Color(86, 96, 130));
                for (int i = 0; i < 6; i++) box(g, -44 + i * 15 % 70, 18 + i / 3 * 16, 12, 12, 5, 10 + i % 2 * 8, new Color(186, 130, 76));
                box(g, 30, 20, 12, 12, 5, 74, new Color(196, 150, 70));
                break;
            case 4:
                plot(g, 60, new Color(54, 92, 92));
                tower(g, -56, -54, 20, 62, gold);
                tower(g, 32, -54, 20, 62, gold);
                box(g, -46, -42, 88, 54, 5, 46, new Color(206, 180, 176));
                windows(g, -46, -42, 88, 54, 5, 46, 4, 2, 20);
                gable(g, -46, -42, 88, 54, 51, 30, new Color(146, 48, 72));
                box(g, -14, 12, 26, 12, 5, 34, new Color(226, 204, 190));
                gable(g, -14, 12, 26, 12, 39, 10, gold);
                for (int i = 0; i < 5; i++) tree(g, -48 + i * 24, 44, 14);
                break;
            case 5:
                plot(g, 60, new Color(92, 70, 84));
                Color[] cloth = {new Color(230, 90, 84), new Color(70, 190, 180), new Color(240, 180, 80), new Color(160, 110, 220), new Color(90, 150, 230)};
                for (int i = 0; i < 6; i++) tent(g, -54 + i % 3 * 38, -50 + i / 3 * 52, 30, cloth[i % 5]);
                break;
            case 6:
                plot(g, 64, new Color(120, 124, 164));
                box(g, -54, -48, 100, 74, 5, 8, STONE);
                box(g, -46, -42, 84, 52, 13, 48, new Color(190, 190, 220));
                for (int i = 0; i < 7; i++) {
                    double x = px(-46 + i * 14 + 3, 18);
                    double y = py(-46 + i * 14 + 3, 18, 13);
                    vertical(g, new Color(248, 246, 255), new Color(160, 162, 204), y - 44, y, Art.round(x - 3.4, y - 46, 6.8, 46, 3));
                }
                box(g, -50, -46, 94, 66, 60, 6, new Color(206, 206, 234));
                gable(g, -50, -46, 94, 66, 66, 28, new Color(90, 110, 176));
                for (int i = 0; i < 2; i++) fill(g, Art.RED, quad(42.5, -30 + i * 30, 26, 42.5, -18 + i * 30, 26, 42.5, -18 + i * 30, 56, 42.5, -30 + i * 30, 56));
                break;
            case 7:
                plot(g, 58, new Color(70, 80, 130));
                box(g, -50, 4, 92, 40, 5, 24, new Color(140, 146, 190));
                windows(g, -50, 4, 92, 40, 5, 24, 5, 1, 31);
                drum(g, -8, -14, 46, 5, 66, new Color(170, 176, 220));
                for (int i = 0; i < 4; i++) fill(g, WARM, Art.round(px(-8, -14) - 33 + i * 19, py(-8, -14, 48) + (i == 0 || i == 3 ? 6 : 14), 8, 14, 4));
                break;
            case 8:
                plot(g, 62, new Color(70, 62, 66));
                drum(g, -36, -40, 12, 5, 108, new Color(150, 92, 80));
                drum(g, 4, -46, 12, 5, 92, new Color(150, 92, 80));
                box(g, -54, -20, 100, 64, 5, 36, new Color(128, 88, 78));
                for (int i = 0; i < 3; i++) gable(g, -54, -20 + i * 21.4, 100, 21, 41, 15, new Color(96, 78, 92));
                for (int i = 0; i < 3; i++) fill(g, new Color(255, 140, 50), quad(46.5, -14 + i * 21, 12, 46.5, -3 + i * 21, 12, 46.5, -3 + i * 21, 32, 46.5, -14 + i * 21, 32));
                break;
            case 9:
                plot(g, 68, new Color(86, 78, 122));
                tower(g, -60, -60, 24, 74, gold);
                tower(g, 34, -60, 24, 66, gold);
                tower(g, -60, 34, 24, 66, gold);
                box(g, -38, -40, 76, 74, 5, 50, new Color(200, 170, 190));
                windows(g, -38, -40, 76, 74, 5, 50, 4, 2, 44);
                box(g, -20, -22, 42, 40, 55, 36, new Color(214, 184, 200));
                windows(g, -20, -22, 42, 40, 55, 36, 3, 1, 45);
                spire(g, -20, -22, 41, 91, 52, new Color(150, 46, 84));
                tower(g, 34, 34, 24, 60, gold);
                break;
            default:
                plot(g, 70, new Color(60, 52, 92));
                box(g, -62, -62, 124, 124, 5, 26, new Color(96, 84, 140));
                box(g, -50, -50, 98, 98, 31, 28, new Color(112, 98, 160));
                box(g, -36, -36, 70, 70, 59, 30, new Color(128, 112, 180));
                for (int i = 0; i < 4; i++) {
                    double inset = i == 0 ? 62 : i == 1 ? 48 : 34;
                    if (i < 3) line(g, gold, 2.4, px(-inset, inset), py(-inset, inset, 31 + i * 29), px(inset, inset), py(inset, inset, 31 + i * 29));
                    if (i < 3) line(g, gold, 2.4, px(inset, inset), py(inset, inset, 31 + i * 29), px(inset, -inset), py(inset, -inset, 31 + i * 29));
                }
                spire(g, -22, -22, 42, 89, 34, gold);
                break;
        }
    }

    private static void townhouse(Graphics2D g, double u, double v, double du, double dv, double tall, Color wall, Color roof, int salt) {
        box(g, u, v, du, dv, 5, tall, wall);
        windows(g, u, v, du, dv, 5, tall, 2, tall > 44 ? 3 : 2, salt);
        gable(g, u, v, du, dv, 5 + tall, dv * 0.62, roof);
        box(g, u + du * 0.2, v + dv * 0.2, 6, 6, 5 + tall + dv * 0.2, dv * 0.5, new Color(120, 90, 90));
    }

    private static void tower(Graphics2D g, double u, double v, double side, double tall, Color roof) {
        box(g, u, v, side, side, 5, tall, new Color(180, 156, 184));
        windows(g, u, v, side, side, 5, tall, 1, 3, (int) (u + v * 3));
        box(g, u - 3, v - 3, side + 6, side + 6, 5 + tall, 6, new Color(206, 184, 206));
        spire(g, u, v, side, 11 + tall, 36, roof);
    }

    private static void tent(Graphics2D g, double u, double v, double side, Color cloth) {
        box(g, u, v, side, side, 5, 16, new Color(250, 226, 180));
        double z = 21;
        double m = side / 2;
        for (int i = 0; i < 4; i++) {
            Color c = i % 2 == 0 ? cloth : new Color(250, 240, 220);
            double a = side * i / 4;
            double b = side * (i + 1) / 4;
            fill(g, shade(c, 0.78), quad(u + a, v + side + 4, z - 4, u + b, v + side + 4, z - 4, u + m, v + m, z + 26));
            fill(g, c, quad(u + side + 4, v + a, z - 4, u + side + 4, v + b, z - 4, u + m, v + m, z + 26));
        }
        fill(g, Art.GOLD, oval(px(u + m, v + m), py(u + m, v + m, z + 28), 3, 3));
    }

    // ---- what moves -----------------------------------------------------

    private static void moving(Graphics2D g, int id, double time) {
        switch (id) {
            case 1: {
                // Laundry between two roofs.
                for (int i = 0; i < 5; i++) {
                    double sway = Math.sin(time * 2 + i) * 2;
                    double x = -34 + i * 15;
                    fill(g, i % 2 == 0 ? new Color(240, 236, 226) : new Color(220, 120, 110), poly(x, -46 + i % 3, x + 9, -46 + i % 3, x + 9 + sway, -34 + i % 2 * 3, x + sway, -34 + i % 2 * 3));
                }
                line(g, new Color(30, 26, 50), 1.2, -42, -48, 42, -45);
                smoke(g, -62, -86, time, new Color(170, 170, 210), 26);
                break;
            }
            case 2:
                for (int row = 0; row < 2; row++) {
                    for (int i = 0; i < 7; i++) {
                        double k = i / 6.0;
                        double x = Art.lerp(-56 + row * 22, 40 + row * 22, k);
                        double y = Art.lerp(-28 + row * 22, 20 + row * 22, k) - 22 + Math.sin(k * Math.PI) * 11 + Math.sin(time * 1.8 + i) * 1.6;
                        Color c = (i + row) % 3 == 0 ? new Color(255, 110, 90) : (i + row) % 3 == 1 ? new Color(255, 190, 80) : new Color(120, 230, 200);
                        glow(g, x, y, 17, c, 0.75 + 0.2 * Math.sin(time * 3 + i * 2));
                        fill(g, mix(c, Color.WHITE, 0.35), oval(x, y, 3.8, 4.8));
                    }
                }
                break;
            case 3: {
                // The crane swings a crate over the dock.
                double swing = Math.sin(time * 0.7);
                double tx = px(36, 26);
                double ty = py(36, 26, 79);
                double ex = tx + 58 * swing;
                double ey = ty - 14 + 8 * Math.abs(swing);
                line(g, new Color(90, 66, 30), 6, tx - 22 * swing, ty + 5, ex, ey);
                line(g, new Color(230, 180, 84), 3.6, tx - 22 * swing, ty + 5, ex, ey);
                double drop = 40 + 12 * Math.sin(time * 0.9);
                line(g, new Color(220, 220, 236), 1.4, ex, ey, ex, ey + drop);
                fill(g, new Color(186, 130, 76), Art.round(ex - 8, ey + drop, 16, 13, 2));
                outline(g, new Color(90, 56, 30), 1.4, Art.round(ex - 8, ey + drop, 16, 13, 2));
                glow(g, tx, ty, 16, Art.RED, 0.5 + 0.5 * Math.sin(time * 4));
                break;
            }
            case 4:
                for (int i = 0; i < 4; i++) {
                    double t = (time * 0.35 + i * 0.25) % 1;
                    ActorArt.sparkle(g, -50 + i * 34, -78 + i % 2 * 26, t * 2.2);
                }
                break;
            case 5:
                for (int i = 0; i < 9; i++) {
                    double k = i / 8.0;
                    double x = Art.lerp(-66, 60, k);
                    double y = -44 + Math.sin(k * Math.PI * 2) * 6 + Math.sin(k * Math.PI) * 14;
                    Color c = new Color[]{Art.GOLD, Art.TEAL, Art.RED, Art.VIOLET}[(i + (int) (time * 2)) % 4];
                    glow(g, x, y, 13, c, 0.9);
                    fill(g, mix(c, Color.WHITE, 0.5), oval(x, y, 2.6, 2.6));
                }
                for (int i = 0; i < 5; i++) {
                    double walk = (time * 7 + i * 25) % 110;
                    fill(g, INK, oval(-52 + walk * 0.95, 4 + i * 6 + walk * 0.1 - Math.abs(Math.sin(time * 6 + i)) * 2, 2.6, 4));
                }
                break;
            case 6:
                for (int i = 0; i < 2; i++) {
                    double a = -Math.PI / 2 + Math.sin(time * 0.6 + i * 2.6) * 0.5;
                    double x = i == 0 ? -62 : 64;
                    g.setPaint(new java.awt.GradientPaint((float) x, 4, new Color(160, 200, 255, 120), (float) (x + Math.cos(a) * 130), (float) (4 + Math.sin(a) * 130), new Color(160, 200, 255, 0)));
                    g.fill(poly(x - 3, 4, x + 3, 4, x + Math.cos(a + 0.12) * 130, 4 + Math.sin(a + 0.12) * 130, x + Math.cos(a - 0.12) * 130, 4 + Math.sin(a - 0.12) * 130));
                }
                break;
            case 7: {
                double x = px(-8, -14);
                double y = py(-8, -14, 71);
                double turn = Math.sin(time * 0.45);
                Path2D dome = new Path2D.Double();
                dome.moveTo(x - 46, y);
                dome.curveTo(x - 46, y - 62, x + 46, y - 62, x + 46, y);
                dome.curveTo(x + 44, y + 28, x - 44, y + 28, x - 46, y);
                g.setPaint(new java.awt.GradientPaint((float) (x - 46), 0, new Color(60, 78, 140), (float) (x + 46), 0, new Color(150, 176, 236)));
                g.fill(dome);
                outline(g, alpha(INK, 0.6), 1.4, dome);
                double sx = x + turn * 26;
                fill(g, new Color(14, 16, 40), poly(sx - 8, y + 10, sx + 8, y + 10, sx + 6 - turn * 5, y - 42, sx - 6 - turn * 5, y - 42));
                double ex = sx + turn * 36;
                double ey = y - 60;
                line(g, INK, 13, sx, y - 12, ex, ey);
                line(g, new Color(230, 184, 96), 9, sx, y - 12, ex, ey);
                line(g, new Color(250, 236, 200), 11, sx + (ex - sx) * 0.86, y - 12 + (ey - y + 12) * 0.86, ex, ey);
                glow(g, ex, ey, 22, new Color(160, 210, 255), 0.7 + 0.2 * Math.sin(time * 2));
                break;
            }
            case 8:
                smoke(g, px(-36, -40), py(-36, -40, 116), time, new Color(150, 130, 150), 52);
                smoke(g, px(4, -46), py(4, -46, 100), time + 1.3, new Color(150, 130, 150), 44);
                glow(g, px(46, 12), py(46, 12, 20), 62, new Color(255, 130, 40), 0.55 + 0.2 * Math.sin(time * 5) * Math.sin(time * 3.1));
                for (int i = 0; i < 6; i++) {
                    double t = (time * 0.7 + i / 6.0) % 1;
                    fill(g, alpha(new Color(255, 190, 80), 1 - t), oval(px(46, 12) + Math.sin(i * 4 + time) * 22 * t, py(46, 12, 24) - t * 62, 1.8, 1.8));
                }
                break;
            case 9: {
                double[][] poles = {{-48, -48, 116}, {46, -48, 108}, {-48, 46, 108}, {46, 46, 102}, {0.5, -1.5, 143}};
                for (int i = 0; i < poles.length; i++) {
                    double x = px(poles[i][0], poles[i][1]);
                    double y = py(poles[i][0], poles[i][1], poles[i][2]);
                    line(g, new Color(230, 220, 240), 1.6, x, y, x, y - 18);
                    double flap = Math.sin(time * 5 + i) * 3;
                    Path2D flag = new Path2D.Double();
                    flag.moveTo(x, y - 18);
                    flag.quadTo(x + 9, y - 20 + flap, x + 20, y - 14 + flap);
                    flag.quadTo(x + 9, y - 12 - flap * 0.4, x, y - 8);
                    flag.closePath();
                    fill(g, new Color(226, 60, 84), flag);
                }
                break;
            }
            default: {
                for (int i = 0; i < 3; i++) {
                    double a = -Math.PI / 2 + (i - 1) * 0.34 + Math.sin(time * 0.5 + i) * 0.12;
                    g.setPaint(new java.awt.GradientPaint(0, -70, new Color(255, 214, 110, 120), (float) (Math.cos(a) * 170), (float) (-70 + Math.sin(a) * 170), new Color(255, 214, 110, 0)));
                    g.fill(poly(0, -70, Math.cos(a - 0.07) * 180, -70 + Math.sin(a - 0.07) * 180, Math.cos(a + 0.07) * 180, -70 + Math.sin(a + 0.07) * 180));
                }
                // The round door, on the wall facing down to the right.
                double x = px(62, 4);
                double y = py(62, 4, 22);
                Graphics2D door = (Graphics2D) g.create();
                door.translate(x, y);
                door.shear(0, -0.5);
                glow(door, 0, 0, 62, Art.GOLD, 0.5 + 0.15 * Math.sin(time * 2));
                fill(door, new Color(70, 44, 20), oval(0, 0, 25, 27));
                fill(door, new Color(226, 168, 70), oval(0, 0, 22, 24));
                fill(door, new Color(120, 112, 160), oval(0, 0, 16, 18));
                for (int i = 0; i < 4; i++) {
                    double a = time * 0.8 + i * Math.PI / 2;
                    line(door, new Color(250, 230, 170), 3, 0, 0, Math.cos(a) * 12, Math.sin(a) * 13);
                }
                fill(door, Art.GOLD, oval(0, 0, 4, 4.4));
                door.dispose();
                break;
            }
        }
    }

    private static void smoke(Graphics2D g, double x, double y, double time, Color color, double size) {
        for (int i = 0; i < 6; i++) {
            double t = (time * 0.17 + i / 6.0) % 1;
            glow(g, x - t * size * 1.1 + Math.sin(time + i * 2) * 4, y - t * size * 1.7, 9 + t * size * 0.62, color, 0.6 * (1 - t) * Math.min(1, t * 7));
        }
    }
}
