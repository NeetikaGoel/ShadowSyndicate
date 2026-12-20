package gui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Colors, type and drawing helpers shared by every screen. */
final class Art {
    static final Color INK = new Color(8, 9, 18);
    static final Color PANEL = new Color(17, 19, 36, 238);
    static final Color LINE = new Color(120, 130, 180, 70);
    static final Color TEXT = new Color(238, 240, 250);
    static final Color MUTED = new Color(154, 160, 190);
    static final Color GOLD = new Color(255, 200, 87);
    static final Color GOLD_DEEP = new Color(196, 124, 32);
    static final Color TEAL = new Color(72, 226, 200);
    static final Color RED = new Color(255, 84, 92);
    static final Color AMBER = new Color(255, 176, 60);
    static final Color VIOLET = new Color(186, 120, 255);
    static final Color GREEN = new Color(104, 230, 140);
    static final Color PAPER = new Color(246, 230, 190);

    enum Align { LEFT, CENTER, RIGHT }

    enum Icon { GOLD, HEART, BLADE, HOURGLASS, SMOKE, LURE, DASH, STAR, KEY, PAGE, EYE, LOCK, TURN, COINS, FLAME }

    private static final String DISPLAY_FAMILY = pick("Georgia", Font.SERIF);
    private static final String HAND_FAMILY = pick("Segoe Print", "Bradley Hand", "Ink Free", DISPLAY_FAMILY);
    private static final String BODY_FAMILY = pick("Bahnschrift", "Segoe UI", Font.SANS_SERIF);
    private static final Map<Integer, BufferedImage> GLOWS = new ConcurrentHashMap<>();
    private static final Map<String, Font> FONTS = new ConcurrentHashMap<>();

    private Art() { }

    private static String pick(String... families) {
        Set<String> installed = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String family : families) if (installed.contains(family)) return family;
        return families[families.length - 1];
    }

    static Font body(double size) { return font(BODY_FAMILY, Font.PLAIN, size); }
    static Font bold(double size) { return font(BODY_FAMILY, Font.BOLD, size); }
    static Font display(double size) { return font(DISPLAY_FAMILY, Font.BOLD, size); }
    /** Handwriting, for notes on paper. */
    static Font hand(double size) { return font(HAND_FAMILY, HAND_FAMILY.equals(DISPLAY_FAMILY) ? Font.ITALIC : Font.BOLD, size); }
    static Font italic(double size) { return font(DISPLAY_FAMILY, Font.ITALIC, size); }

    private static Font font(String family, int style, double size) {
        return FONTS.computeIfAbsent(family + style + "/" + size, k -> new Font(family, style, 12).deriveFont((float) size));
    }

    static void quality(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    }

    // ---- numbers and colors ---------------------------------------------

    static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }
    static double lerp(double a, double b, double t) { return a + (b - a) * t; }
    static double easeOut(double t) { double u = 1 - clamp(t, 0, 1); return 1 - u * u * u; }
    static double easeInOut(double t) { t = clamp(t, 0, 1); return t * t * (3 - 2 * t); }
    static double easeBack(double t) { t = clamp(t, 0, 1) - 1; return 1 + t * t * (2.4 * t + 1.4); }
    static double wave(double time, double speed) { return 0.5 + 0.5 * Math.sin(time * speed); }

    static Color alpha(Color c, double alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) Math.round(clamp(alpha, 0, 1) * 255));
    }

    static Color mix(Color a, Color b, double t) {
        t = clamp(t, 0, 1);
        return new Color((int) lerp(a.getRed(), b.getRed(), t), (int) lerp(a.getGreen(), b.getGreen(), t),
                (int) lerp(a.getBlue(), b.getBlue(), t), (int) lerp(a.getAlpha(), b.getAlpha(), t));
    }

    static Color shade(Color c, double factor) {
        return new Color((int) clamp(c.getRed() * factor, 0, 255), (int) clamp(c.getGreen() * factor, 0, 255),
                (int) clamp(c.getBlue() * factor, 0, 255), c.getAlpha());
    }

    /** Stable pseudo-random value in 0..1 for a tile, so scenery never flickers. */
    static double hash(int a, int b, int salt) {
        int h = a * 374761393 + b * 668265263 + salt * 1274126177;
        h = (h ^ (h >>> 13)) * 1103515245;
        h ^= h >>> 16;
        return (h & 0xFFFF) / 65536.0;
    }

    // ---- shapes ---------------------------------------------------------

    static void fill(Graphics2D g, Color color, Shape shape) {
        g.setColor(color);
        g.fill(shape);
    }

    static Shape round(double x, double y, double w, double h, double r) { return new RoundRectangle2D.Double(x, y, w, h, r, r); }
    static Shape oval(double cx, double cy, double rx, double ry) { return new Ellipse2D.Double(cx - rx, cy - ry, rx * 2, ry * 2); }

    static Path2D poly(double... points) {
        Path2D path = new Path2D.Double();
        path.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) path.lineTo(points[i], points[i + 1]);
        path.closePath();
        return path;
    }

    static void line(Graphics2D g, Color color, double width, double x1, double y1, double x2, double y2) {
        g.setColor(color);
        g.setStroke(new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new java.awt.geom.Line2D.Double(x1, y1, x2, y2));
    }

    static void outline(Graphics2D g, Color color, double width, Shape shape) {
        g.setColor(color);
        g.setStroke(new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(shape);
    }

    static void vertical(Graphics2D g, Color top, Color bottom, double y1, double y2, Shape shape) {
        g.setPaint(new GradientPaint(0, (float) y1, top, 0, (float) y2, bottom));
        g.fill(shape);
    }

    static void glow(Graphics2D g, double x, double y, double radius, Color color, double strength) {
        if (radius < 1 || strength <= 0.003) return;
        BufferedImage halo = GLOWS.computeIfAbsent(color.getRGB() | 0xFF000000, Art::halo);
        Composite old = g.getComposite();
        float base = old instanceof AlphaComposite ? ((AlphaComposite) old).getAlpha() : 1f;
        fade(g, base * strength);
        AffineTransform place = AffineTransform.getTranslateInstance(x - radius, y - radius);
        place.scale(radius * 2 / halo.getWidth(), radius * 2 / halo.getHeight());
        g.drawImage(halo, place, null);
        g.setComposite(old);
    }

    private static BufferedImage halo(int rgb) {
        int size = 160;
        Color color = new Color(rgb);
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g = image.createGraphics();
        g.setPaint(new RadialGradientPaint(new Point2D.Double(size / 2.0, size / 2.0), size / 2f, new float[]{0f, 0.45f, 1f},
                new Color[]{color, alpha(color, 0.35), alpha(color, 0)}));
        g.fillRect(0, 0, size, size);
        g.dispose();
        return image;
    }

    /** A full-screen tint. Plain rectangles are much cheaper than rounded ones. */
    static void veil(Graphics2D g, double w, double h, Color color) {
        g.setColor(color);
        g.fill(new Rectangle2D.Double(0, 0, w, h));
    }

    static void panel(Graphics2D g, double x, double y, double w, double h) { panel(g, x, y, w, h, LINE); }

    static void panel(Graphics2D g, double x, double y, double w, double h, Color border) {
        fill(g, new Color(0, 0, 0, 90), round(x + 3, y + 7, w, h, 22));
        vertical(g, new Color(26, 29, 54, 240), PANEL, y, y + h, round(x, y, w, h, 22));
        outline(g, new Color(255, 255, 255, 14), 1, round(x + 3, y + 3, w - 6, h - 6, 17));
        outline(g, border, 1.6, round(x, y, w, h, 22));
    }

    static void bar(Graphics2D g, double x, double y, double w, double h, double fraction, Color color) {
        fill(g, new Color(5, 6, 14, 220), round(x, y, w, h, h));
        double filled = (w - 4) * clamp(fraction, 0, 1);
        if (filled > 1) {
            vertical(g, mix(color, Color.WHITE, 0.35), shade(color, 0.75), y, y + h, round(x + 2, y + 2, Math.max(h - 4, filled), h - 4, h - 4));
        }
        outline(g, LINE, 1.2, round(x, y, w, h, h));
    }

    static Composite fade(Graphics2D g, double alpha) {
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) clamp(alpha, 0, 1)));
        return old;
    }

    // ---- text -----------------------------------------------------------

    static double text(Graphics2D g, String text, double x, double y, Font font, Color color, Align align) {
        g.setFont(font);
        double width = g.getFontMetrics().getStringBounds(text, g).getWidth();
        double left = align == Align.LEFT ? x : align == Align.CENTER ? x - width / 2 : x - width;
        g.setColor(color);
        g.drawString(text, (float) left, (float) y);
        return width;
    }

    static void shadowText(Graphics2D g, String text, double x, double y, Font font, Color color, Align align) {
        text(g, text, x + 1, y + 2.5, font, new Color(0, 0, 0, Math.min(190, color.getAlpha())), align);
        text(g, text, x, y, font, color, align);
    }

    /** Beveled gold lettering for titles. */
    static void goldText(Graphics2D g, String text, double x, double y, double size, Align align) {
        Font font = display(size);
        g.setFont(font);
        double width = g.getFontMetrics().getStringBounds(text, g).getWidth();
        double left = align == Align.LEFT ? x : align == Align.CENTER ? x - width / 2 : x - width;
        Sprites.draw(g, "gold:" + text + size, left - size * 0.1, y - size, width + size * 0.2, size * 1.5,
                p -> goldLetters(p, text, size * 0.1, size, size, font));
    }

    private static void goldLetters(Graphics2D g, String text, double left, double y, double size, Font font) {
        Shape shape = AffineTransform.getTranslateInstance(left, y)
                .createTransformedShape(font.createGlyphVector(g.getFontRenderContext(), text).getOutline());
        fill(g, new Color(0, 0, 0, 170), AffineTransform.getTranslateInstance(0, size * 0.06).createTransformedShape(shape));
        outline(g, new Color(60, 30, 8), size * 0.05, shape);
        g.setPaint(new java.awt.LinearGradientPaint(0, (float) (y - size * 0.78), 0, (float) (y + size * 0.05),
                new float[]{0f, 0.45f, 0.52f, 1f},
                new Color[]{new Color(255, 246, 196), new Color(255, 206, 92), new Color(206, 132, 36), new Color(255, 214, 120)}));
        g.fill(shape);
        outline(g, new Color(255, 250, 220, 120), Math.max(0.8, size * 0.008), shape);
    }

    static List<String> wrap(Graphics2D g, String text, Font font, double width) {
        FontMetrics metrics = g.getFontMetrics(font);
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && metrics.getStringBounds(candidate, g).getWidth() > width) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        lines.add(line.toString());
        return lines;
    }

    /** Draws wrapped text and returns the baseline below the last line. */
    static double paragraph(Graphics2D g, String text, double x, double y, double width, Font font, Color color) {
        double leading = font.getSize2D() * 1.4;
        for (String line : wrap(g, text, font, width)) {
            text(g, line, x, y, font, color, Align.LEFT);
            y += leading;
        }
        return y;
    }

    static double keycap(Graphics2D g, String key, double x, double y, double size) {
        g.setFont(bold(size * 0.52));
        double width = Math.max(size, g.getFontMetrics().getStringBounds(key, g).getWidth() + size * 0.6);
        fill(g, new Color(6, 7, 16), round(x, y + 2.5, width, size, size * 0.34));
        vertical(g, new Color(74, 80, 120), new Color(44, 48, 80), y, y + size, round(x, y, width, size - 1, size * 0.34));
        outline(g, new Color(160, 170, 220, 110), 1, round(x, y, width, size - 1, size * 0.34));
        text(g, key, x + width / 2, y + size * 0.68, bold(size * 0.52), TEXT, Align.CENTER);
        return width;
    }

    // ---- icons, drawn around a center point -----------------------------

    static void icon(Graphics2D target, Icon icon, double x, double y, double size) { icon(target, icon, x, y, size, null); }

    static void icon(Graphics2D target, Icon icon, double x, double y, double size, Color override) {
        Graphics2D g = (Graphics2D) target.create();
        g.translate(x, y);
        g.scale(size / 32, size / 32);
        switch (icon) {
            case GOLD:
                ingot(g, 0, 2, 13);
                break;
            case COINS:
                for (int i = 0; i < 3; i++) {
                    fill(g, GOLD_DEEP, oval(0, 8 - i * 6, 12, 5.5));
                    fill(g, GOLD, oval(0, 6 - i * 6, 12, 5.5));
                    outline(g, new Color(255, 240, 180), 1, oval(0, 6 - i * 6, 8, 3.2));
                }
                break;
            case HEART: {
                Path2D heart = new Path2D.Double();
                heart.moveTo(0, 12);
                heart.curveTo(-20, -1, -11, -16, 0, -6);
                heart.curveTo(11, -16, 20, -1, 0, 12);
                fill(g, override == null ? RED : override, heart);
                if (override == null) fill(g, new Color(255, 255, 255, 120), oval(-6, -5, 3, 2.2));
                break;
            }
            case BLADE:
                g.rotate(Math.PI / 4);
                fill(g, new Color(210, 222, 240), poly(-3, 4, -3, -13, 0, -17, 3, -13, 3, 4));
                fill(g, new Color(140, 156, 190), poly(0, 4, 0, -17, 3, -13, 3, 4));
                fill(g, GOLD, round(-7, 4, 14, 3, 2));
                fill(g, new Color(90, 56, 40), round(-2, 7, 4, 8, 2));
                break;
            case HOURGLASS:
                fill(g, new Color(160, 200, 255, 120), poly(-8, -12, 8, -12, 1, 0, 8, 12, -8, 12, -1, 0));
                fill(g, GOLD, poly(-5, -7, 5, -7, 0, 0));
                fill(g, GOLD, poly(-7, 11, 7, 11, 0, 4));
                fill(g, new Color(196, 160, 110), round(-11, -15, 22, 4, 2));
                fill(g, new Color(196, 160, 110), round(-11, 11, 22, 4, 2));
                break;
            case SMOKE:
                fill(g, new Color(140, 150, 180), oval(-6, 3, 8, 7));
                fill(g, new Color(170, 180, 208), oval(6, 2, 8, 8));
                fill(g, new Color(200, 208, 230), oval(0, -5, 9, 8));
                fill(g, new Color(225, 230, 245), oval(-2, -7, 4, 3));
                break;
            case LURE:
                fill(g, GOLD_DEEP, oval(0, 1.5, 12, 12));
                fill(g, GOLD, oval(0, 0, 12, 12));
                outline(g, new Color(255, 244, 200), 1.6, oval(0, 0, 8.5, 8.5));
                text(g, "S", 0, 5, display(14), GOLD_DEEP, Align.CENTER);
                break;
            case DASH:
                for (int i = 0; i < 3; i++) fill(g, alpha(TEAL, 0.35 + i * 0.3), poly(-14 + i * 8, -10, -6 + i * 8, -10, 2 + i * 8, 0, -6 + i * 8, 10, -14 + i * 8, 10, -6 + i * 8, 0));
                break;
            case STAR: {
                Path2D star = new Path2D.Double();
                for (int i = 0; i < 10; i++) {
                    double radius = i % 2 == 0 ? 15 : 6.6;
                    double angle = -Math.PI / 2 + i * Math.PI / 5;
                    if (i == 0) star.moveTo(Math.cos(angle) * radius, Math.sin(angle) * radius);
                    else star.lineTo(Math.cos(angle) * radius, Math.sin(angle) * radius);
                }
                star.closePath();
                if (override != null) {
                    fill(g, override, star);
                } else {
                    vertical(g, new Color(255, 240, 160), new Color(255, 168, 40), -15, 13, star);
                    outline(g, new Color(255, 250, 220, 170), 1, star);
                }
                break;
            }
            case KEY: {
                Color color = override == null ? new Color(110, 190, 255) : override;
                fill(g, color, round(-13, -9, 26, 18, 5));
                fill(g, new Color(20, 40, 80, 170), round(-13, -5, 26, 4, 0));
                fill(g, GOLD, round(-9, 2, 7, 5, 2));
                fill(g, new Color(255, 255, 255, 170), round(2, 3, 8, 1.6, 1));
                break;
            }
            case PAGE:
                g.rotate(-0.12);
                fill(g, new Color(150, 110, 60), poly(-10, -13, 10, -14, 11, 13, 3, 11, -4, 14, -10, 12));
                fill(g, PAPER, poly(-10, -14, 9, -15, 10, 12, 3, 10, -4, 13, -10, 11));
                for (int i = 0; i < 4; i++) line(g, new Color(150, 110, 70), 1.3, -6, -8 + i * 5, i == 3 ? 1 : 6, -8.5 + i * 5);
                fill(g, RED, oval(4, 7, 3, 3));
                break;
            case EYE: {
                Path2D eye = new Path2D.Double();
                eye.moveTo(-15, 0);
                eye.quadTo(0, -15, 15, 0);
                eye.quadTo(0, 15, -15, 0);
                fill(g, override == null ? TEXT : override, eye);
                fill(g, INK, oval(0, 0, 5.5, 5.5));
                fill(g, Color.WHITE, oval(-2, -2, 1.6, 1.6));
                break;
            }
            case FLAME: {
                Path2D flame = new Path2D.Double();
                flame.moveTo(0, 14);
                flame.curveTo(-15, 13, -13, -2, -5, -8);
                flame.curveTo(-5, -3, -2, -3, -1, -6);
                flame.curveTo(0, -11, -1, -14, 3, -17);
                flame.curveTo(3, -9, 13, -5, 12, 4);
                flame.curveTo(11, 11, 7, 14, 0, 14);
                if (override != null) {
                    fill(g, override, flame);
                } else {
                    vertical(g, new Color(255, 150, 50), new Color(226, 50, 50), -16, 14, flame);
                    fill(g, new Color(255, 220, 110), oval(0.5, 8, 4.4, 5.4));
                }
                break;
            }
            case LOCK:
                outline(g, override == null ? MUTED : override, 3.4, new java.awt.geom.Arc2D.Double(-7, -14, 14, 18, 0, 180, java.awt.geom.Arc2D.OPEN));
                fill(g, override == null ? MUTED : override, round(-10, -4, 20, 16, 5));
                fill(g, INK, oval(0, 3, 2.4, 2.8));
                break;
            case TURN:
                outline(g, override == null ? MUTED : override, 2.6, oval(0, 0, 11, 11));
                line(g, override == null ? MUTED : override, 2.6, 0, 0, 0, -7);
                line(g, override == null ? MUTED : override, 2.6, 0, 0, 5, 3);
                break;
            default:
                break;
        }
        g.dispose();
    }

    static void ingot(Graphics2D g, double x, double y, double w) {
        double h = w * 0.62;
        fill(g, new Color(150, 84, 18), poly(x - w, y + h * 0.8, x - w * 0.66, y - h * 0.2, x + w * 0.66, y - h * 0.2, x + w, y + h * 0.8));
        g.setPaint(new GradientPaint((float) (x - w), 0, new Color(255, 214, 104), (float) (x + w), 0, new Color(226, 150, 44)));
        g.fill(poly(x - w * 0.92, y + h * 0.66, x - w * 0.62, y - h * 0.1, x + w * 0.62, y - h * 0.1, x + w * 0.92, y + h * 0.66));
        fill(g, new Color(255, 240, 176), poly(x - w * 0.62, y - h * 0.1, x - w * 0.46, y - h * 0.5, x + w * 0.46, y - h * 0.5, x + w * 0.62, y - h * 0.1));
    }
}
