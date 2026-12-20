package gui;

import static gui.Art.alpha;
import static gui.Art.fill;
import static gui.Art.glow;
import static gui.Art.line;
import static gui.Art.mix;
import static gui.Art.outline;
import static gui.Art.oval;
import static gui.Art.poly;
import static gui.Art.round;
import static gui.Art.shade;
import static gui.Art.vertical;

import enums.Direction;
import enums.GuardType;
import enums.ItemType;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

/**
 * Hand-drawn characters, pickups and devices. Characters stand with their feet at 0,0 and are about 60 units tall;
 * a tile is 64 units wide.
 */
final class ActorArt {
    private static final Color SKIN = new Color(232, 184, 148);
    private static final Color OUTLINE = new Color(10, 9, 22);

    private ActorArt() { }

    /** @param step walking phase in radians; 0 while standing */
    static void player(Graphics2D target, double x, double y, Direction dir, double step, double time, boolean hidden) {
        Graphics2D g = (Graphics2D) target.create();
        g.translate(x, y);
        shadow(g, 17);
        if (hidden) Art.fade(g, 0.62);
        double bob = Math.abs(Math.sin(step)) * 3 + Math.sin(time * 2.4) * 0.6;
        boolean side = dir == Direction.LEFT || dir == Direction.RIGHT;
        if (dir == Direction.LEFT) g.scale(-1, 1);
        boots(g, step, side, new Color(26, 24, 40));
        g.translate(0, -bob);

        if (dir != Direction.UP) scarfTail(g, dir, time, step);
        double sway = Math.sin(time * 3 + 1) * 1.4 + Math.sin(step) * 2.4;
        Path2D cloak = new Path2D.Double();
        cloak.moveTo(-10, -36);
        cloak.curveTo(-16, -28, -18 - sway * 0.3, -14, -17 + sway, -5);
        cloak.quadTo(-9 + sway, -8, -5 + sway, -3.5);
        cloak.quadTo(0, -7, 5 + sway, -3.5);
        cloak.quadTo(10 + sway, -8, 17 + sway, -5);
        cloak.curveTo(18 - sway * 0.3, -14, 16, -28, 10, -36);
        cloak.closePath();
        outline(g, OUTLINE, 3.2, cloak);
        vertical(g, new Color(78, 84, 140), new Color(34, 32, 68), -38, -4, cloak);
        if (dir == Direction.DOWN) {
            fill(g, new Color(22, 20, 44), poly(-4, -32, 4, -32, 6 + sway, -5, -6 + sway, -5));
            line(g, new Color(150, 110, 60), 2.6, -6, -17, 6, -17);
            fill(g, Art.GOLD, round(-2.4, -19, 4.8, 4.4, 1.5));
        } else if (side) {
            line(g, new Color(150, 110, 60), 2.4, -12, -17, 13, -17);
            fill(g, new Color(196, 210, 232), poly(8, -17, 11, -17, 13, -7, 11, -6));
        } else {
            line(g, new Color(255, 255, 255, 34), 1.6, 0, -34, sway, -6);
        }

        Path2D hood = new Path2D.Double();
        hood.moveTo(side ? -8 : 0, -63);
        hood.curveTo(side ? 8 : 12, -62, 17, -52, 14, -41);
        hood.quadTo(10, -33, 0, -33);
        hood.quadTo(-10, -33, -14, -41);
        hood.curveTo(side ? -18 : -17, -52, side ? -16 : -12, side ? -60 : -62, side ? -8 : 0, -63);
        hood.closePath();
        outline(g, OUTLINE, 3.2, hood);
        vertical(g, new Color(96, 104, 166), new Color(46, 46, 92), -63, -33, hood);
        if (dir != Direction.UP) {
            double shift = side ? 5 : 0;
            fill(g, new Color(8, 7, 20), oval(shift, -45.5, 9.6, 8.4));
            boolean blink = time % 3.7 < 0.12;
            double open = blink ? 0.4 : 2.1;
            if (side) {
                eye(g, shift + 4, -46, open);
            } else {
                eye(g, -4, -46, open);
                eye(g, 4, -46, open);
            }
        } else {
            line(g, new Color(255, 255, 255, 40), 1.6, 0, -60, 0, -38);
        }
        Path2D scarf = new Path2D.Double();
        scarf.moveTo(-12, -37);
        scarf.quadTo(0, -29, 12, -37);
        scarf.quadTo(12, -31, 8, -29.5);
        scarf.quadTo(0, -26, -8, -29.5);
        scarf.quadTo(-12, -31, -12, -37);
        outline(g, OUTLINE, 2, scarf);
        vertical(g, new Color(112, 250, 224), new Color(22, 158, 148), -38, -27, scarf);
        if (dir == Direction.UP) scarfTail(g, dir, time, step);
        g.dispose();
    }

    private static void eye(Graphics2D g, double x, double y, double open) {
        glow(g, x, y, 7, Art.TEAL, 0.5);
        fill(g, new Color(190, 255, 244), oval(x, y, 2.7, open));
    }

    private static void scarfTail(Graphics2D g, Direction dir, double time, double step) {
        double flow = step == 0 ? 1 : 1.5;
        double dx = dir == Direction.UP ? 3 : dir == Direction.DOWN ? -11 : -13;
        Path2D tail = new Path2D.Double();
        tail.moveTo(dx * 0.4, -33);
        for (int i = 1; i <= 8; i++) {
            double along = i / 8.0;
            double sx = dx * 0.4 + (dir == Direction.UP ? 4 : -25 * flow) * along;
            double sy = -33 + (dir == Direction.UP ? 24 : 8 - flow * 3) * along + Math.sin(time * 7 - i * 0.8) * 3.4 * along;
            tail.lineTo(sx, sy);
        }
        g.setStroke(new BasicStroke(8.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(OUTLINE);
        g.draw(tail);
        g.setStroke(new BasicStroke(5.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(44, 196, 178));
        g.draw(tail);
    }

    static void guard(Graphics2D target, GuardType type, double x, double y, Direction dir, double step, double time, boolean alert) {
        Graphics2D g = (Graphics2D) target.create();
        g.translate(x, y);
        shadow(g, 18);
        boolean side = dir == Direction.LEFT || dir == Direction.RIGHT;
        if (dir == Direction.LEFT) g.scale(-1, 1);
        double bob = Math.abs(Math.sin(step)) * 2.6 + Math.sin(time * 2 + x) * 0.5;
        Color coat = type == GuardType.CAPTAIN ? new Color(178, 44, 62) : type == GuardType.SENTRY ? new Color(58, 116, 96) : new Color(62, 92, 168);
        boots(g, step, side, new Color(24, 20, 28));
        g.translate(0, -bob);

        if (type == GuardType.SENTRY && dir != Direction.DOWN) halberd(g, side ? -13 : 16);
        if (dir == Direction.UP) lantern(g, 13, -16, time, alert);

        Path2D body = new Path2D.Double();
        body.moveTo(-12, -35);
        body.quadTo(-17, -24, -15, -7);
        body.quadTo(0, -3.5, 15, -7);
        body.quadTo(17, -24, 12, -35);
        body.closePath();
        outline(g, OUTLINE, 3.2, body);
        vertical(g, mix(coat, Color.WHITE, 0.14), shade(coat, 0.62), -36, -5, body);
        line(g, new Color(40, 26, 24), 3.6, -15, -15, 15, -15);
        if (dir == Direction.DOWN) {
            fill(g, Art.GOLD, round(-3, -17.4, 6, 5, 1.5));
            for (int i = 0; i < 2; i++) {
                fill(g, Art.GOLD, oval(-4.5, -29 + i * 6.5, 1.5, 1.5));
                fill(g, Art.GOLD, oval(4.5, -29 + i * 6.5, 1.5, 1.5));
            }
            fill(g, new Color(238, 238, 246), poly(-4, -36, 4, -36, 0, -30));
        } else if (dir == Direction.UP) {
            line(g, shade(coat, 0.5), 1.6, 0, -33, 0, -7);
        }
        if (type == GuardType.CAPTAIN) {
            fill(g, Art.GOLD, oval(-12.5, -33.5, 5.2, 3.2));
            fill(g, Art.GOLD, oval(12.5, -33.5, 5.2, 3.2));
            if (dir == Direction.DOWN) line(g, Art.GOLD, 3, -11, -31, 8, -17);
        }

        fill(g, OUTLINE, oval(0, -44, 12.6, 12.2));
        fill(g, dir == Direction.UP ? new Color(70, 46, 36) : SKIN, oval(0, -44, 11, 10.6));
        if (dir != Direction.UP) face(g, side, alert, type);
        hat(g, type, coat, side, dir);

        if (type == GuardType.SENTRY && dir == Direction.DOWN) halberd(g, 16);
        if (dir != Direction.UP) lantern(g, side ? 17 : type == GuardType.SENTRY ? -15 : 15, -17, time, alert);
        g.dispose();
    }

    private static void face(Graphics2D g, boolean side, boolean alert, GuardType type) {
        double shift = side ? 4.5 : 0;
        for (int i = side ? 1 : 0; i < 2; i++) {
            double ex = shift + (i == 0 ? -4 : 4);
            fill(g, Color.WHITE, oval(ex, -43.5, 2.6, alert ? 3.2 : 2.3));
            fill(g, new Color(26, 20, 34), oval(ex + (side ? 0.8 : 0), -43.3, 1.5, 1.8));
            line(g, new Color(74, 46, 36), 1.8, ex - 2.6, alert ? -48.2 : -47, ex + 2.6, alert ? (i == 0 ? -46.4 : -48.6) : -47);
        }
        if (type == GuardType.CAPTAIN || type == GuardType.WATCHMAN) {
            Color hair = type == GuardType.CAPTAIN ? new Color(226, 222, 226) : new Color(94, 58, 40);
            fill(g, hair, oval(shift - 3, -37.8, 4, 1.9));
            fill(g, hair, oval(shift + 3, -37.8, 4, 1.9));
        } else {
            line(g, new Color(140, 84, 70), 1.4, shift - 2, -37.6, shift + 2, -37.6);
        }
    }

    private static void hat(Graphics2D g, GuardType type, Color coat, boolean side, Direction dir) {
        if (type == GuardType.SENTRY) {
            Path2D helmet = new Path2D.Double();
            helmet.moveTo(-13.5, -45);
            helmet.curveTo(-14, -62, 14, -62, 13.5, -45);
            helmet.closePath();
            outline(g, OUTLINE, 3, helmet);
            vertical(g, new Color(226, 234, 246), new Color(112, 124, 152), -60, -45, helmet);
            fill(g, new Color(92, 104, 132), round(-15, -47.4, 30, 4, 3));
            fill(g, Art.RED, poly(-2, -58, 2, -58, side ? -8 : 1, -67, side ? -3 : -4, -65));
            return;
        }
        if (type == GuardType.CAPTAIN) {
            Path2D bicorne = new Path2D.Double();
            bicorne.moveTo(-20, -48);
            bicorne.quadTo(-12, -54, -9, -61);
            bicorne.quadTo(0, -69, 9, -61);
            bicorne.quadTo(12, -54, 20, -48);
            bicorne.quadTo(0, -53.5, -20, -48);
            outline(g, OUTLINE, 3, bicorne);
            vertical(g, new Color(54, 40, 66), new Color(24, 18, 36), -67, -48, bicorne);
            Path2D trim = new Path2D.Double();
            trim.moveTo(-19, -48.8);
            trim.quadTo(0, -54.5, 19, -48.8);
            outline(g, Art.GOLD, 2, trim);
            if (dir != Direction.UP) fill(g, Art.GOLD, oval(side ? 5 : 0, -57, 3, 3));
            Path2D plume = new Path2D.Double();
            plume.moveTo(-7, -60);
            plume.quadTo(-15, -74, -22, -64);
            plume.quadTo(-14, -66, -6, -56);
            fill(g, new Color(250, 246, 240), plume);
            return;
        }
        Path2D cap = new Path2D.Double();
        cap.moveTo(-12.5, -48);
        cap.quadTo(-17, -58, -11, -60);
        cap.quadTo(0, -64, 11, -60);
        cap.quadTo(17, -58, 12.5, -48);
        cap.closePath();
        outline(g, OUTLINE, 3, cap);
        vertical(g, mix(coat, Color.WHITE, 0.2), shade(coat, 0.7), -62, -48, cap);
        fill(g, new Color(22, 22, 36), round(-13, -51, 26, 4, 2));
        if (dir != Direction.UP) {
            double shift = side ? 5 : 0;
            fill(g, new Color(16, 16, 28), oval(shift, -47, side ? 10 : 11.5, 2.4));
            fill(g, Art.GOLD, poly(shift - 3, -58, shift + 3, -58, shift + 3, -54.5, shift, -52, shift - 3, -54.5));
        }
    }

    private static void halberd(Graphics2D g, double x) {
        line(g, OUTLINE, 4.6, x, -3, x, -64);
        line(g, new Color(146, 98, 60), 2.6, x, -3, x, -64);
        fill(g, new Color(206, 216, 234), poly(x - 2, -62, x + 2, -62, x, -76));
        fill(g, new Color(172, 184, 208), poly(x + 1, -62, x + 10, -66, x + 9, -54, x + 1, -56));
    }

    private static void lantern(Graphics2D g, double x, double y, double time, boolean alert) {
        Color light = alert ? new Color(255, 110, 90) : new Color(255, 214, 120);
        glow(g, x, y + 3, 24, light, 0.55 + 0.08 * Math.sin(time * 9));
        line(g, new Color(54, 44, 40), 1.5, x, y - 7, x, y - 3);
        fill(g, new Color(44, 36, 34), round(x - 5, y - 4, 10, 14, 4));
        fill(g, mix(light, Color.WHITE, 0.4), round(x - 3.2, y - 1, 6.4, 8, 3));
    }

    static void rival(Graphics2D target, double x, double y, Direction dir, double step, double time, int loot) {
        Graphics2D g = (Graphics2D) target.create();
        g.translate(x, y);
        shadow(g, 16);
        boolean side = dir == Direction.LEFT || dir == Direction.RIGHT;
        if (dir == Direction.LEFT) g.scale(-1, 1);
        boots(g, step, side, new Color(30, 26, 36));
        g.translate(0, -Math.abs(Math.sin(step)) * 4 - Math.sin(time * 3) * 0.6);
        double sack = 8 + Math.min(8, loot / 20.0);
        if (dir != Direction.UP) sack(g, side ? -13 : -12, -20, sack);

        Path2D coat = new Path2D.Double();
        coat.moveTo(-10, -34);
        coat.quadTo(-15, -20, -13, -7);
        coat.lineTo(-4, -9);
        coat.lineTo(0, -3);
        coat.lineTo(4, -9);
        coat.lineTo(13, -7);
        coat.quadTo(15, -20, 10, -34);
        coat.closePath();
        outline(g, OUTLINE, 3, coat);
        vertical(g, new Color(64, 60, 82), new Color(28, 26, 42), -36, -4, coat);
        if (dir != Direction.UP) fill(g, new Color(238, 240, 248), poly(-5 + (side ? 4 : 0), -33, 5 + (side ? 4 : 0), -33, (side ? 4 : 0), -15));

        fill(g, OUTLINE, oval(0, -43, 12.2, 11.8));
        fill(g, new Color(44, 42, 62), oval(0, -43, 10.8, 10.4));
        fill(g, new Color(96, 150, 220), poly(-7, -50, -12, -60, -2, -53));
        fill(g, new Color(44, 42, 62), poly(-2, -52, -3, -63, 5, -52));
        if (dir != Direction.UP) {
            double shift = side ? 4 : 0;
            fill(g, new Color(240, 242, 250), oval(shift, -42, 8.4, 6));
            fill(g, new Color(30, 26, 44), oval(shift - (side ? -2 : 3.8), -43, 2.4, 2.6));
            if (!side) fill(g, new Color(30, 26, 44), oval(3.8, -43, 2.4, 2.6));
            if (side) fill(g, Art.AMBER, poly(10, -44, 24, -40, 10, -37));
            else fill(g, Art.AMBER, poly(-3.4, -41, 3.4, -41, 0, -32));
        } else {
            sack(g, 0, -20, sack);
        }
        g.dispose();
    }

    private static void sack(Graphics2D g, double x, double y, double size) {
        fill(g, OUTLINE, oval(x, y, size + 1.7, size + 1.9));
        fill(g, new Color(176, 138, 88), oval(x, y, size, size + 0.4));
        fill(g, new Color(206, 170, 116), oval(x - size * 0.25, y - size * 0.25, size * 0.5, size * 0.45));
        fill(g, new Color(130, 94, 56), poly(x - 3, y - size, x + 3, y - size, x + 5, y - size - 5, x - 5, y - size - 5));
    }

    /** A knocked-out guard, sleeping it off. */
    static void body(Graphics2D target, GuardType type, double x, double y, double time, boolean found) {
        Graphics2D g = (Graphics2D) target.create();
        g.translate(x, y);
        Color coat = type == GuardType.CAPTAIN ? new Color(178, 44, 62) : type == GuardType.SENTRY ? new Color(58, 116, 96) : new Color(62, 92, 168);
        fill(g, new Color(0, 0, 0, 100), oval(0, 1, 25, 8));
        fill(g, OUTLINE, round(-12, -13, 34, 15, 13));
        vertical(g, coat, shade(coat, 0.6), -12, 1, round(-11, -12, 32, 13, 11));
        fill(g, new Color(24, 20, 28), round(17, -10, 8, 9, 5));
        fill(g, OUTLINE, oval(-16, -7, 9.6, 9.2));
        fill(g, SKIN, oval(-16, -7, 8.2, 7.8));
        line(g, new Color(60, 36, 30), 1.4, -20, -7, -17.5, -7);
        line(g, new Color(60, 36, 30), 1.4, -14, -7, -11.5, -7);
        fill(g, shade(coat, 1.1), poly(-26, -15, -20, -20, -12, -17, -22, -11));
        if (!found) {
            for (int i = 0; i < 3; i++) {
                double a = time * 2.6 + i * 2.1;
                Art.icon(g, Art.Icon.STAR, -16 + Math.cos(a) * 14, -22 + Math.sin(a) * 4, 8);
            }
        }
        g.dispose();
    }

    private static void shadow(Graphics2D g, double radius) { fill(g, new Color(0, 0, 8, 110), oval(0, 0, radius, radius * 0.36)); }

    private static void boots(Graphics2D g, double step, boolean side, Color color) {
        double swing = Math.sin(step) * 6;
        if (side) {
            fill(g, color, round(-7 + swing, -7, 12, 7.5, 5));
            fill(g, color, round(-3 - swing, -7, 12, 7.5, 5));
        } else {
            fill(g, color, round(-11, -7 - Math.max(0, swing) * 0.7, 9.5, 7.5, 5));
            fill(g, color, round(1.5, -7 - Math.max(0, -swing) * 0.7, 9.5, 7.5, 5));
        }
    }

    // ---- pickups --------------------------------------------------------

    static void item(Graphics2D g, ItemType item, double x, double y, double time) {
        boolean floats = item != ItemType.GOLD && item != ItemType.IDOL;
        double bob = floats ? Math.sin(time * 2.6 + x * 0.05) * 2.5 : 0;
        Sprites.draw(g, "item" + item, x - 60, y - 60 + bob, 120, 120, p -> {
            p.translate(60, 60);
            paintItem(p, item, 0);
        });
        if (item == ItemType.GOLD) {
            sparkle(g, x - 9 + (x % 7), y - 2, time + x);
        } else if (item == ItemType.IDOL) {
            sparkle(g, x + 8, y - 18, time + x);
            sparkle(g, x - 10, y + 2, time * 1.3 + y);
        }
    }

    private static void paintItem(Graphics2D g, ItemType item, double bob) {
        switch (item) {
            case GOLD:
                fill(g, new Color(0, 0, 0, 90), oval(0, 14, 19, 6));
                glow(g, 0, 4, 34, Art.GOLD, 0.26);
                Art.ingot(g, -9, 10, 10.5);
                Art.ingot(g, 10, 10, 10.5);
                Art.ingot(g, 0, 0, 10.5);
                break;
            case IDOL:
                fill(g, new Color(0, 0, 0, 100), oval(0, 20, 18, 6));
                glow(g, 0, -4, 52, Art.GOLD, 0.42);
                idol(g);
                break;
            case LEDGER:
                fill(g, new Color(0, 0, 0, 90), oval(0, 20, 13 - bob * 0.6, 4.6));
                glow(g, 0, bob - 4, 46, Art.PAPER, 0.46);
                rays(g, 0.3, Art.PAPER, bob - 4);
                Art.icon(g, Art.Icon.PAGE, 0, bob - 5, 40);
                break;
            case KEYCARD:
                fill(g, new Color(0, 0, 0, 90), oval(0, 17, 13, 4.6));
                glow(g, 0, bob, 38, new Color(110, 190, 255), 0.4);
                Art.icon(g, Art.Icon.KEY, 0, bob, 36);
                break;
            case SMOKE:
                pickup(g, Art.Icon.SMOKE, new Color(200, 210, 240), bob);
                break;
            case LURE:
                pickup(g, Art.Icon.LURE, Art.GOLD, bob);
                break;
            case WHETSTONE:
                pickup(g, Art.Icon.BLADE, new Color(160, 220, 255), bob);
                break;
            default:
                break;
        }
    }

    private static void pickup(Graphics2D g, Art.Icon icon, Color color, double bob) {
        fill(g, new Color(0, 0, 0, 90), oval(0, 17, 13, 4.6));
        glow(g, 0, bob, 36, color, 0.34);
        outline(g, alpha(color, 0.5), 1.6, oval(0, bob, 19, 19));
        Art.icon(g, icon, 0, bob, 28);
    }

    private static void rays(Graphics2D g, double time, Color color, double y) {
        for (int i = 0; i < 6; i++) {
            double a = time * 0.5 + i * Math.PI / 3;
            fill(g, alpha(color, 0.11), poly(0, y, Math.cos(a - 0.14) * 42, y + Math.sin(a - 0.14) * 42, Math.cos(a + 0.14) * 42, y + Math.sin(a + 0.14) * 42));
        }
    }

    private static void idol(Graphics2D g) {
        Path2D owl = new Path2D.Double();
        owl.moveTo(-11, -24);
        owl.lineTo(-5, -20);
        owl.quadTo(0, -22, 5, -20);
        owl.lineTo(11, -24);
        owl.curveTo(17, -6, 14, 8, 8, 13);
        owl.lineTo(-8, 13);
        owl.curveTo(-14, 8, -17, -6, -11, -24);
        outline(g, new Color(110, 60, 12), 3, owl);
        vertical(g, new Color(255, 238, 150), new Color(214, 134, 34), -24, 13, owl);
        fill(g, new Color(150, 84, 18), oval(-5, -11, 4.8, 4.8));
        fill(g, new Color(150, 84, 18), oval(5, -11, 4.8, 4.8));
        fill(g, Art.RED, oval(-5, -11, 2.5, 2.5));
        fill(g, Art.RED, oval(5, -11, 2.5, 2.5));
        fill(g, new Color(150, 84, 18), poly(-2.4, -7, 2.4, -7, 0, -2));
        for (int i = 0; i < 3; i++) outline(g, new Color(150, 84, 18, 170), 1.4, new java.awt.geom.Arc2D.Double(-7 + i % 2, -2 + i * 4, 13, 7, 200, 140, java.awt.geom.Arc2D.OPEN));
        vertical(g, new Color(90, 84, 120), new Color(44, 40, 66), 12, 21, round(-14, 12, 28, 9, 3));
    }

    static void sparkle(Graphics2D g, double x, double y, double time) {
        double t = time % 2.2;
        if (t > 0.5) return;
        double size = Math.sin(t / 0.5 * Math.PI) * 8;
        Color white = new Color(255, 252, 226);
        fill(g, white, poly(x - size, y, x, y - size * 0.18, x + size, y, x, y + size * 0.18));
        fill(g, white, poly(x, y - size, x + size * 0.18, y, x, y + size, x - size * 0.18, y));
    }

    // ---- devices --------------------------------------------------------

    /** Coordinates are the top-left corner of the tile. */
    static void door(Graphics2D g, double x, double y, double open, Color trim, double time) {
        fill(g, new Color(16, 14, 30), round(x + 1, y + 2, 62, 60, 8));
        double slide = open * 27;
        for (int i = 0; i < 2; i++) {
            double w = 28 - slide;
            double dx = i == 0 ? x + 4 : x + 60 - w;
            vertical(g, new Color(92, 108, 156), new Color(48, 56, 92), y, y + 60, round(dx, y + 5, w, 54, 5));
            if (w > 14) {
                outline(g, new Color(150, 170, 226, 130), 1.4, round(dx + 4, y + 10, w - 8, 18, 4));
                outline(g, new Color(150, 170, 226, 130), 1.4, round(dx + 4, y + 33, w - 8, 20, 4));
            }
        }
        outline(g, trim, 3, round(x + 2, y + 3, 60, 58, 8));
        if (open < 0.3) {
            Color light = Art.RED;
            glow(g, x + 32, y + 31, 26, light, 0.35 + 0.15 * Math.sin(time * 4));
            fill(g, new Color(22, 24, 44), round(x + 22, y + 20, 20, 23, 6));
            Art.icon(g, Art.Icon.LOCK, x + 32, y + 31, 19, mix(light, Color.WHITE, 0.3));
        }
    }

    static void terminal(Graphics2D g, double x, double y, double time, boolean used) {
        Color screen = used ? new Color(120, 130, 150) : Art.TEAL;
        fill(g, new Color(0, 0, 0, 110), round(x + 11, y + 15, 46, 44, 10));
        vertical(g, new Color(88, 96, 130), new Color(40, 44, 70), y + 8, y + 56, round(x + 10, y + 9, 44, 46, 9));
        fill(g, new Color(8, 16, 28), round(x + 15, y + 14, 34, 24, 5));
        glow(g, x + 32, y + 26, 34, screen, used ? 0.1 : 0.4);
        for (int i = 0; i < 4; i++) {
            double w = used ? 8 : 8 + 16 * Math.abs(Math.sin(time * 1.4 + i * 1.7));
            line(g, alpha(screen, 0.9), 2, x + 19, y + 19 + i * 5, x + 19 + w, y + 19 + i * 5);
        }
        for (int i = 0; i < 6; i++) fill(g, i == 2 && !used ? Art.RED : new Color(130, 140, 180), round(x + 16 + i * 5.5, y + 43, 4, 5, 1.5));
    }

    static void camera(Graphics2D target, double x, double y, double angle, double time, boolean disabled) {
        Graphics2D g = (Graphics2D) target.create();
        g.translate(x, y);
        fill(g, new Color(0, 0, 0, 110), oval(2, 5, 16, 14));
        fill(g, new Color(44, 46, 72), oval(0, 0, 15, 15));
        outline(g, new Color(140, 150, 200), 2, oval(0, 0, 15, 15));
        AffineTransform old = g.getTransform();
        g.rotate(angle);
        fill(g, OUTLINE, round(-12, -9, 31, 18, 6));
        vertical(g, new Color(232, 236, 250), new Color(140, 148, 186), -8, 8, round(-11, -8, 25, 16, 5));
        fill(g, new Color(26, 24, 44), round(13, -6, 7, 12, 3));
        fill(g, disabled ? new Color(80, 80, 100) : Art.VIOLET, oval(19, 0, 3, 4.6));
        g.setTransform(old);
        if (!disabled && time % 1 < 0.55) {
            glow(g, 0, 0, 13, Art.RED, 0.8);
            fill(g, Art.RED, oval(0, 0, 2.6, 2.6));
        }
        g.dispose();
    }

    static void exit(Graphics2D g, double x, double y, double time, boolean open) {
        Color color = open ? Art.GREEN : new Color(150, 156, 190);
        double cx = x + 32;
        double cy = y + 32;
        fill(g, new Color(10, 12, 24), round(x + 4, y + 4, 56, 56, 12));
        for (int i = 0; i < 4; i++) {
            double inset = 7 + i * 6;
            vertical(g, mix(new Color(70, 76, 110), color, open ? 0.3 : 0.05), new Color(26, 28, 50), y, y + TileArt.T, round(x + inset, y + 9 + i * 9, 64 - inset * 2, 8, 3));
        }
        outline(g, alpha(color, open ? 0.9 : 0.5), 3, round(x + 4, y + 4, 56, 56, 12));
        if (open) {
            glow(g, cx, cy, 62, color, 0.34 + 0.12 * Math.sin(time * 3));
            for (int i = 0; i < 3; i++) {
                double t = (time * 0.6 + i / 3.0) % 1;
                outline(g, alpha(color, (1 - t) * 0.8), 2.4, oval(cx, cy, 10 + t * 30, (10 + t * 30) * 0.8));
            }
            double hop = Math.abs(Math.sin(time * 4)) * 7;
            fill(g, new Color(8, 40, 26), poly(cx - 11, cy - 11 - hop, cx + 11, cy - 11 - hop, cx, cy + 7 - hop));
            fill(g, mix(color, Color.WHITE, 0.4), poly(cx - 8, cy - 10 - hop, cx + 8, cy - 10 - hop, cx, cy + 3.6 - hop));
        } else {
            for (int i = 0; i < 4; i++) {
                line(g, OUTLINE, 5, x + 14 + i * 12, y + 7, x + 14 + i * 12, y + 57);
                line(g, new Color(134, 142, 180), 2.6, x + 14 + i * 12, y + 7, x + 14 + i * 12, y + 57);
            }
            fill(g, new Color(30, 32, 56), oval(cx, cy, 13, 13));
            Art.icon(g, Art.Icon.LOCK, cx, cy, 18, Art.GOLD);
        }
    }

        static void entrance(Graphics2D g, double x, double y) {
        outline(g, new Color(72, 226, 200, 70), 2, oval(x + 32, y + 36, 22, 16));
        outline(g, new Color(72, 226, 200, 40), 2, oval(x + 32, y + 36, 27, 20));
    }
}
