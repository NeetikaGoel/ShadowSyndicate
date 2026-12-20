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
import static gui.Art.vertical;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

/** Large character drawings for the title screen and the Black Market. */
final class Portraits {
    private static final Color RIM = new Color(255, 226, 172);

    /** Height of the block under the Shadow's front foot. */
    static final double LEDGE = 46;

    private Portraits() { }

    // ---- the Shadow -----------------------------------------------------

    /** The thief against the moon, about 385 units tall, feet at 0,0. Wind blows from the right. */
    static void shadow(Graphics2D target, double x, double y, double size, double time) {
        Graphics2D g = (Graphics2D) target.create();
        g.translate(x, y);
        g.scale(size, size);
        ribbon(g, -18, -296, 250, 17, time, 0, new Color(40, 178, 164), new Color(14, 92, 100));
        cloak(g, time);

        Color night = new Color(13, 13, 32);
        // Back leg planted, front foot up on the ledge.
        limb(g, night, 27, -4, -150, -22, -88, -42, -24);
        boot(g, night, -44, 0);
        Path2D leg = new Path2D.Double();
        leg.moveTo(12, -146);
        leg.quadTo(70, -142, 66, -104);
        leg.quadTo(66, -84, 58, -64);
        outline(g, alpha(RIM, 0.75), 30, leg);
        outline(g, new Color(20, 20, 46), 26.6, leg);
        boot(g, new Color(20, 20, 46), 56, -LEDGE);

        double flap = Math.sin(time * 2.3) * 4;
        Path2D body = new Path2D.Double();
        body.moveTo(-34, -288);
        body.curveTo(-36, -250, -20, -215, -19, -188);
        body.curveTo(-28, -160, -42, -130, -52 + flap, -104);
        body.quadTo(-30, -112, -22, -92 + flap);
        body.quadTo(-4, -112, 6, -90);
        body.quadTo(18, -114, 40, -112);
        body.curveTo(38, -146, 28, -166, 24, -188);
        body.curveTo(28, -220, 42, -250, 36, -286);
        body.closePath();
        shape(g, body, new Color(48, 48, 100), night, -290, -100);
        line(g, new Color(150, 146, 226, 60), 2.4, 2, -176, -4, -104);
        // Belt, buckle, strap and pouch.
        line(g, new Color(120, 84, 48), 8, -18, -186, 24, -187);
        fill(g, Art.GOLD, round(0, -194, 14, 14, 4));
        fill(g, night, round(4, -190, 6, 6, 2));
        line(g, new Color(96, 70, 46), 5, -26, -258, 20, -196);
        fill(g, new Color(74, 52, 38), round(-22, -184, 18, 22, 7));
        fill(g, new Color(104, 76, 52), round(-23, -185, 20, 9, 6));

        // The front arm, flicking a coin.
        double flick = time * 0.62 % 1;
        double lift = flick < 0.12 ? Math.sin(flick / 0.12 * Math.PI) * 9 : 0;
        limb(g, new Color(26, 26, 60), 19, 20, -268, 50, -214, 92, -236 - lift);
        fill(g, RIM, oval(97, -239 - lift, 11.6, 9.6));
        fill(g, new Color(70, 64, 124), oval(97, -238.4 - lift, 10.2, 8.4));
        line(g, new Color(96, 70, 46), 7, 80, -231 - lift, 87, -235 - lift);

        mantle(g);
        Graphics2D face = (Graphics2D) g.create();
        face.translate(0, -290);
        face.scale(0.88, 0.88);
        face.translate(0, 290);
        hood(face, time);
        face.dispose();
        collar(g);
        ribbon(g, -10, -290, 186, 13, time + 0.9, 18, new Color(104, 244, 218), new Color(22, 140, 138));

        double up = flick < 0.12 ? 0 : (flick - 0.12) / 0.88;
        double height = 4 * up * (1 - up) * 118;
        coin(g, 100, -252 - lift - height, 12, time * 11);
        g.dispose();
    }

    private static void shape(Graphics2D g, Path2D path, Color top, Color bottom, double y1, double y2) {
        outline(g, alpha(RIM, 0.75), 3.4, path);
        vertical(g, top, bottom, y1, y2, path);
    }

    private static void limb(Graphics2D g, Color color, double width, double... points) {
        Path2D path = new Path2D.Double();
        path.moveTo(points[0], points[1]);
        path.quadTo(points[2], points[3], points[4], points[5]);
        outline(g, alpha(RIM, 0.75), width + 3.4, path);
        outline(g, color, width, path);
    }

    /** Draped over both shoulders and pinned with a gold clasp. */
    private static void mantle(Graphics2D g) {
        Path2D cape = new Path2D.Double();
        cape.moveTo(-30, -298);
        cape.curveTo(-52, -284, -60, -258, -58, -232);
        cape.quadTo(-34, -250, -12, -240);
        cape.quadTo(8, -250, 22, -240);
        cape.quadTo(36, -252, 54, -244);
        cape.curveTo(56, -268, 48, -288, 30, -298);
        cape.closePath();
        shape(g, cape, new Color(84, 82, 156), new Color(34, 32, 72), -298, -236);
        line(g, new Color(150, 146, 226, 70), 2, -34, -282, -42, -250);
        line(g, new Color(150, 146, 226, 70), 2, 34, -282, 40, -256);
        fill(g, Art.GOLD_DEEP, oval(10, -264, 8.4, 8.4));
        fill(g, Art.GOLD, oval(9.4, -265, 7, 7));
        fill(g, Art.TEAL, oval(9.4, -265, 3, 3));
    }

    private static void boot(Graphics2D g, Color color, double x, double y) {
        g.translate(0, y);
        Path2D boot = new Path2D.Double();
        boot.moveTo(x - 12, -44);
        boot.lineTo(x + 15, -42);
        boot.quadTo(x + 14, -18, x + 38, -9);
        boot.quadTo(x + 44, 0, x + 36, 0);
        boot.lineTo(x - 12, 0);
        boot.closePath();
        outline(g, alpha(RIM, 0.75), 3.4, boot);
        fill(g, color, boot);
        line(g, new Color(62, 58, 100), 4, x - 10, -42, x + 13, -40);
        g.translate(0, -y);
    }

    private static void cloak(Graphics2D g, double time) {
        double a = Math.sin(time * 1.9) * 10;
        double b = Math.sin(time * 1.9 - 1.1) * 14;
        double c = Math.sin(time * 1.9 - 2.1) * 18;
        Path2D cloak = new Path2D.Double();
        cloak.moveTo(34, -292);
        cloak.curveTo(10, -304, -20, -304, -38, -288);
        cloak.curveTo(-66, -236, -74 + a, -186, -118 + b, -146);
        cloak.curveTo(-158 + b, -112, -206, -110 + b, -262, -124 + c);
        cloak.quadTo(-226, -86 + b, -186, -82 + b);
        cloak.quadTo(-206, -54 + c, -240, -38 + c);
        cloak.quadTo(-176, -26 + b, -136, -52 + b);
        cloak.quadTo(-142, -20 + b, -166, 2 + b);
        cloak.quadTo(-96, -6 + a, -70, -44 + a);
        cloak.quadTo(-58, -24, -60, -8 + a * 0.4);
        cloak.quadTo(-26, -34, -14, -88);
        cloak.curveTo(2, -150, 26, -210, 34, -292);
        cloak.closePath();
        outline(g, alpha(RIM, 0.8), 3.6, cloak);
        g.setPaint(new GradientPaint(20, -290, new Color(58, 54, 116), -190, -30, new Color(16, 14, 38)));
        g.fill(cloak);
        // Folds follow the wind.
        for (int i = 0; i < 4; i++) {
            Path2D fold = new Path2D.Double();
            fold.moveTo(-20 - i * 5, -276);
            fold.curveTo(-40 - i * 8, -210, -56 - i * 12 + a, -150 + i * 6, -78 - i * 34 + b, -62 - i * 15 + b);
            outline(g, new Color(130, 124, 214, 60 - i * 9), 3, fold);
        }
        Path2D lining = new Path2D.Double();
        lining.moveTo(-60, -8 + a * 0.4);
        lining.quadTo(-26, -34, -14, -88);
        lining.quadTo(-30, -60, -62, -50 + a);
        lining.closePath();
        fill(g, new Color(120, 34, 60), lining);
    }

    private static void hood(Graphics2D g, double time) {
        Path2D hood = new Path2D.Double();
        hood.moveTo(18, -290);
        hood.curveTo(36, -300, 46, -322, 46, -342);
        hood.curveTo(46, -362, 30, -380, 4, -384);
        hood.curveTo(-18, -387, -42, -384, -60, -370 + Math.sin(time * 1.9) * 3);
        hood.curveTo(-46, -366, -40, -350, -40, -330);
        hood.curveTo(-40, -312, -36, -300, -28, -288);
        hood.closePath();
        shape(g, hood, new Color(80, 78, 148), new Color(24, 22, 52), -384, -288);
        Path2D opening = new Path2D.Double();
        opening.moveTo(20, -296);
        opening.curveTo(38, -306, 45, -324, 44, -342);
        opening.curveTo(42, -356, 32, -364, 22, -364);
        opening.curveTo(8, -352, 6, -318, 20, -296);
        fill(g, new Color(5, 4, 16), opening);
        line(g, new Color(150, 146, 226, 90), 2.2, 21, -363, 8, -336);
        line(g, new Color(150, 146, 226, 70), 2, -10, -380, -20, -340);
        double open = time % 4.3 < 0.13 ? 0.15 : 1;
        glow(g, 31, -336, 26, Art.TEAL, 0.7 * open);
        fill(g, new Color(206, 255, 246), poly(22, -337 - 2.4 * open, 41, -341 - 2 * open, 40, -334 + open, 25, -333 + open));
    }

    private static void collar(Graphics2D g) {
        Path2D scarf = new Path2D.Double();
        scarf.moveTo(-36, -304);
        scarf.curveTo(-16, -290, 14, -288, 36, -304);
        scarf.curveTo(42, -292, 38, -280, 28, -276);
        scarf.curveTo(6, -266, -20, -268, -34, -278);
        scarf.closePath();
        outline(g, new Color(6, 20, 34), 4, scarf);
        vertical(g, new Color(126, 252, 228), new Color(20, 136, 134), -304, -270, scarf);
        line(g, new Color(8, 80, 88, 150), 2.4, -26, -290, 24, -286);
        line(g, new Color(8, 80, 88, 130), 2.2, -20, -280, 26, -280);
    }

    private static void ribbon(Graphics2D g, double x, double y, double length, double width, double time, double drop, Color near, Color far) {
        int steps = 26;
        double[] px = new double[steps + 1];
        double[] py = new double[steps + 1];
        for (int i = 0; i <= steps; i++) {
            double k = i / (double) steps;
            px[i] = x - k * length;
            py[i] = y + drop * k + Math.sin(time * 4.6 - k * 7) * 24 * k + Math.sin(time * 2.1 - k * 3) * 14 * k - 22 * k;
        }
        Path2D band = new Path2D.Double();
        band.moveTo(px[0], py[0] - width * 0.6);
        for (int i = 1; i <= steps; i++) band.lineTo(px[i], py[i] - width * (0.6 + 0.35 * Math.sin(time * 3 - i * 0.4)));
        band.lineTo(px[steps] + 16, py[steps]);
        for (int i = steps; i >= 0; i--) band.lineTo(px[i], py[i] + width * (0.6 + 0.3 * Math.sin(time * 3.4 - i * 0.5)));
        band.closePath();
        outline(g, new Color(6, 20, 34, 200), 4, band);
        g.setPaint(new GradientPaint((float) x, 0, near, (float) (x - length), 0, far));
        g.fill(band);
    }

    /** A spinning gold coin. */
    static void coin(Graphics2D g, double x, double y, double radius, double spin) {
        double face = Math.max(0.12, Math.abs(Math.cos(spin)));
        glow(g, x, y, radius * 3.4, Art.GOLD, 0.6);
        fill(g, Art.GOLD_DEEP, oval(x + 1.4, y + 1, radius * face + 1.4, radius));
        fill(g, mix(Art.GOLD, Color.WHITE, face * 0.35), oval(x, y, radius * face, radius));
        outline(g, new Color(150, 90, 20, 180), 1.4, oval(x, y, radius * face * 0.68, radius * 0.68));
        if (face > 0.9) ActorArt.sparkle(g, x - radius * 0.4, y - radius * 0.5, 0.25);
    }

    // ---- the Magpie -----------------------------------------------------

    /**
     * The shopkeeper, from the counter up. The middle of the counter is 0,0 and the hat ends near -400.
     *
     * @param talking opens and closes the beak
     * @param joy 1 just after a sale, fading to 0
     */
    static void magpie(Graphics2D target, double x, double y, double size, double time, boolean talking, double joy) {
        Graphics2D g = (Graphics2D) target.create();
        g.translate(x, y - Math.abs(Math.sin(time * 9)) * 16 * joy);
        g.scale(size, size);
        Color ink = new Color(9, 8, 22);
        double breath = Math.sin(time * 1.7) * 2;

        // Tail feathers fan out behind the coat.
        for (int i = 0; i < 4; i++) {
            AffineTransform old = g.getTransform();
            g.translate(-64, -60);
            g.rotate(-0.95 - i * 0.16 + Math.sin(time * 1.3) * 0.03);
            Path2D feather = new Path2D.Double();
            feather.moveTo(0, -12);
            feather.quadTo(70, -22, 118 - i * 9, 0);
            feather.quadTo(70, 18, 0, 12);
            feather.closePath();
            outline(g, ink, 5, feather);
            g.setPaint(new GradientPaint(0, 0, new Color(24, 26, 52), 110, 0, i % 2 == 0 ? new Color(46, 120, 190) : new Color(34, 150, 150)));
            g.fill(feather);
            g.setTransform(old);
        }

        Path2D coat = new Path2D.Double();
        coat.moveTo(-58, -186 + breath);
        coat.curveTo(-118, -160, -132, -70, -126, 10);
        coat.lineTo(126, 10);
        coat.curveTo(132, -70, 118, -160, 58, -186 + breath);
        coat.closePath();
        outline(g, ink, 8, coat);
        g.setPaint(new GradientPaint(-120, -180, new Color(44, 56, 112), 110, 10, new Color(20, 18, 40)));
        g.fill(coat);

        Path2D shirt = new Path2D.Double();
        shirt.moveTo(-40, -190 + breath);
        shirt.quadTo(-44, -90, -18, 10);
        shirt.lineTo(22, 10);
        shirt.quadTo(50, -90, 46, -190 + breath);
        shirt.closePath();
        vertical(g, new Color(252, 250, 244), new Color(196, 200, 222), -190, 10, shirt);
        Path2D vest = new Path2D.Double();
        vest.moveTo(-42, -126);
        vest.lineTo(3, -70);
        vest.lineTo(48, -126);
        vest.lineTo(52, 10);
        vest.lineTo(-46, 10);
        vest.closePath();
        outline(g, ink, 4, vest);
        vertical(g, new Color(150, 44, 74), new Color(84, 22, 50), -126, 10, vest);
        for (int i = 0; i < 3; i++) {
            fill(g, Art.GOLD_DEEP, oval(4, -48 + i * 24, 5.4, 5.4));
            fill(g, Art.GOLD, oval(3.4, -49 + i * 24, 4.2, 4.2));
        }
        Path2D chain = new Path2D.Double();
        chain.moveTo(4, -24);
        chain.quadTo(28, 4 + Math.sin(time * 2) * 2, 50, -34);
        outline(g, Art.GOLD, 3, chain);
        // Lapels.
        for (int side = -1; side <= 1; side += 2) {
            Path2D lapel = poly(side * 44 + 3, -192 + breath, side * 86 + 3, -160, side * 62 + 3, -126, side * 76 + 3, -112, side * 34 + 3, -56);
            outline(g, ink, 4, lapel);
            vertical(g, new Color(62, 80, 150), new Color(30, 34, 72), -190, -60, lapel);
            line(g, alpha(Art.GOLD, 0.9), 2.4, side * 84 + 3, -158, side * 61 + 3, -127);
        }
        // Bow tie.
        fill(g, ink, poly(-32, -186, 4, -170, 38, -186, 38, -150, 4, -164, -32, -150));
        fill(g, new Color(72, 226, 200), poly(-28, -181, 4, -168, 34, -181, 34, -154, 4, -166, -28, -154));
        fill(g, new Color(34, 160, 150), round(-5, -177, 18, 18, 7));

        wing(g, ink, time);
        head(g, ink, time, talking, joy);
        g.dispose();
    }

    private static void wing(Graphics2D g, Color ink, double time) {
        // One wing on the counter, one tossing a coin.
        for (int i = 2; i >= 0; i--) {
            Path2D feather = new Path2D.Double();
            feather.moveTo(-112, -118);
            feather.curveTo(-158 + i * 8, -70, -150 + i * 16, -16, -112 + i * 26, 4);
            feather.curveTo(-96 + i * 18, -30, -94, -70, -84, -104);
            feather.closePath();
            outline(g, ink, 5, feather);
            vertical(g, new Color(54, 70, 138), i == 1 ? new Color(34, 132, 158) : new Color(40, 96, 170), -118, 4, feather);
        }
        double flick = time * 0.8 % 1;
        double lift = flick < 0.14 ? Math.sin(flick / 0.14 * Math.PI) * 12 : 0;
        for (int i = 2; i >= 0; i--) {
            Path2D feather = new Path2D.Double();
            feather.moveTo(78, -146);
            feather.curveTo(150, -104, 168 - i * 4, -100 - i * 12, 182 - i * 5, -136 - i * 17 - lift);
            feather.curveTo(170 - i * 6, -80, 128, -52, 78, -78);
            feather.closePath();
            outline(g, ink, 5, feather);
            vertical(g, i == 1 ? new Color(34, 132, 158) : new Color(40, 96, 170), new Color(34, 42, 92), -170, -60, feather);
        }
        double up = flick < 0.14 ? 0 : (flick - 0.14) / 0.86;
        coin(g, 168, -166 - lift - 4 * up * (1 - up) * 92, 13, time * 10);
    }

    private static void head(Graphics2D g, Color ink, double time, boolean talking, double joy) {
        g.translate(2, -196);
        g.rotate(Math.sin(time * 0.9) * 0.045 + Math.sin(time * 0.37) * 0.03 + (talking ? Math.sin(time * 7) * 0.02 : 0));
        Path2D head = new Path2D.Double();
        head.moveTo(-50, 14);
        head.curveTo(-84, -20, -84, -92, -40, -116);
        head.curveTo(0, -136, 56, -126, 72, -84);
        head.curveTo(84, -50, 72, -8, 50, 14);
        head.quadTo(0, 34, -50, 14);
        head.closePath();
        outline(g, ink, 8, head);
        g.setPaint(new GradientPaint(-60, -120, new Color(66, 78, 144), 50, 20, new Color(20, 18, 42)));
        g.fill(head);
        Path2D mask = new Path2D.Double();
        mask.moveTo(-44, -54);
        mask.curveTo(-42, -92, 0, -98, 20, -78);
        mask.curveTo(38, -98, 70, -88, 70, -56);
        mask.curveTo(70, -22, 40, -8, 14, -10);
        mask.curveTo(-18, -8, -44, -22, -44, -54);
        fill(g, new Color(246, 246, 250), mask);

        boolean blink = time % 3.9 < 0.14 || joy > 0.4;
        double look = Math.sin(time * 0.6) * 3;
        eye(g, -12, -56, 19, look, blink, ink);
        eye(g, 46, -58, 15, look, blink, ink);
        double brow = joy > 0 ? -6 : Math.max(0, Math.sin(time * 0.8)) * -5;
        line(g, ink, 6, -32, -86 + brow, 4, -82);
        line(g, ink, 6, 34, -82, 62, -88 + brow);

        double gape = talking ? 5 + 5 * Math.sin(time * 17) : joy * 9;
        Path2D lower = new Path2D.Double();
        lower.moveTo(6, -28);
        lower.quadTo(42, -14 + gape, 74, -18 + gape);
        lower.quadTo(44, 10 + gape, 8, -6);
        lower.closePath();
        outline(g, ink, 5, lower);
        fill(g, new Color(206, 110, 26), lower);
        Path2D upper = new Path2D.Double();
        upper.moveTo(0, -40);
        upper.curveTo(34, -56, 84, -46, 108, -8);
        upper.curveTo(78, -22, 40, -20, 2, -18);
        upper.closePath();
        outline(g, ink, 5, upper);
        vertical(g, new Color(255, 212, 96), new Color(238, 142, 34), -50, -10, upper);
        line(g, new Color(255, 246, 200, 190), 2.6, 18, -42, 62, -40);

        // Monocle and chain.
        Path2D chain = new Path2D.Double();
        chain.moveTo(-31, -50);
        chain.quadTo(-72, -10, -48, 26);
        outline(g, alpha(Art.GOLD, 0.9), 2, chain);
        outline(g, new Color(120, 70, 14), 6.4, oval(-12, -56, 23, 23));
        outline(g, Art.GOLD, 4, oval(-12, -56, 23, 23));
        double glint = time % 4.6;
        if (glint < 0.6) ActorArt.sparkle(g, -26, -70, glint * 0.8);

        hat(g, ink, time);
    }

    private static void eye(Graphics2D g, double x, double y, double r, double look, boolean shut, Color ink) {
        if (shut) {
            g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(ink);
            g.draw(new java.awt.geom.Arc2D.Double(x - r * 0.7, y - r * 0.4, r * 1.4, r, 20, 140, java.awt.geom.Arc2D.OPEN));
            return;
        }
        fill(g, new Color(255, 214, 90), oval(x, y, r * 0.78, r * 0.84));
        outline(g, ink, 2.6, oval(x, y, r * 0.78, r * 0.84));
        fill(g, ink, oval(x + look * 0.8 + 1.5, y + 1, r * 0.46, r * 0.54));
        fill(g, Color.WHITE, oval(x + look * 0.8 - r * 0.12, y - r * 0.24, r * 0.17, r * 0.17));
    }

    private static void hat(Graphics2D g, Color ink, double time) {
        g.translate(-8, -108);
        g.rotate(-0.16);
        Path2D crown = new Path2D.Double();
        crown.moveTo(-46, 2);
        crown.curveTo(-40, -40, -50, -74, -54, -96);
        crown.quadTo(0, -112, 54, -98);
        crown.curveTo(48, -70, 42, -40, 48, 2);
        crown.closePath();
        outline(g, ink, 8, crown);
        g.setPaint(new GradientPaint(-50, 0, new Color(74, 58, 106), 50, 0, new Color(28, 22, 48)));
        g.fill(crown);
        fill(g, new Color(150, 44, 74), poly(-45, -6, 46, -6, 43, -28, -43, -28));
        line(g, alpha(Art.GOLD, 0.9), 2.4, -43, -28, 43, -28);
        fill(g, ink, oval(0, 4, 82, 15));
        g.setPaint(new GradientPaint(-76, 0, new Color(84, 68, 120), 76, 0, new Color(34, 28, 58)));
        g.fill(oval(0, 2, 77, 11));
        Path2D plume = new Path2D.Double();
        double sway = Math.sin(time * 2.2) * 5;
        plume.moveTo(30, -18);
        plume.curveTo(56, -50, 74 + sway, -92, 58 + sway, -132);
        plume.curveTo(92 + sway, -104, 84, -48, 40, -10);
        plume.closePath();
        outline(g, ink, 4.5, plume);
        g.setPaint(new GradientPaint(34, -14, new Color(34, 120, 190), 66, -130, new Color(110, 240, 226)));
        g.fill(plume);
        AffineTransform old = g.getTransform();
        g.translate(-30, -16);
        g.rotate(0.24 + Math.sin(time * 1.8) * 0.08);
        fill(g, ink, round(-16, -2, 32, 40, 5));
        fill(g, Art.PAPER, round(-14, 0, 28, 36, 4));
        Art.text(g, "10/6", 0, 22, Art.bold(12), new Color(120, 60, 30), Art.Align.CENTER);
        g.setTransform(old);
    }
}
