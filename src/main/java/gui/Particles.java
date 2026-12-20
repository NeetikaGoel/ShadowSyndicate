package gui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/** Short-lived visual effects, in world units. */
final class Particles {
    private enum Kind { SPARK, DUST, PUFF, RING, TEXT, COIN }

    private static final class Particle {
        Kind kind;
        double x;
        double y;
        double vx;
        double vy;
        double gravity;
        double age;
        double life;
        double size;
        Color color;
        String text;
    }

    private static final int LIMIT = 420;
    private final List<Particle> live = new ArrayList<>();

    private Particle add(Kind kind, double x, double y, double vx, double vy, double life, double size, Color color) {
        Particle p = new Particle();
        p.kind = kind;
        p.x = x;
        p.y = y;
        p.vx = vx;
        p.vy = vy;
        p.life = life;
        p.size = size;
        p.color = color;
        if (live.size() < LIMIT) live.add(p);
        return p;
    }

    private static double random(double range) { return (Math.random() * 2 - 1) * range; }

    void burst(double x, double y, int count, Color color, double speed) {
        for (int i = 0; i < count; i++) {
            double a = Math.random() * Math.PI * 2;
            double v = speed * (0.3 + Math.random() * 0.7);
            add(Kind.SPARK, x, y, Math.cos(a) * v, Math.sin(a) * v, 0.35 + Math.random() * 0.4, 2 + Math.random() * 2.5, color);
        }
    }

    void coins(double x, double y, int count) {
        for (int i = 0; i < count; i++) {
            add(Kind.COIN, x, y, random(110), -150 - Math.random() * 130, 0.65 + Math.random() * 0.3, 4.5, Art.GOLD).gravity = 620;
        }
    }

    void dust(double x, double y, int count) {
        for (int i = 0; i < count; i++) {
            add(Kind.DUST, x + random(7), y + random(3), random(24), -8 - Math.random() * 16, 0.35 + Math.random() * 0.25, 4 + Math.random() * 3, new Color(190, 196, 224));
        }
    }

    void puff(double x, double y, int count, Color color) {
        for (int i = 0; i < count; i++) {
            double a = Math.random() * Math.PI * 2;
            double v = 30 + Math.random() * 90;
            add(Kind.PUFF, x, y, Math.cos(a) * v, Math.sin(a) * v, 0.6 + Math.random() * 0.7, 18 + Math.random() * 18, color);
        }
    }

    void ring(double x, double y, double size, Color color) { add(Kind.RING, x, y, 0, 0, 0.6, size, color); }

    void text(double x, double y, String text, Color color) { add(Kind.TEXT, x, y, 0, -46, 1.15, 19, color).text = text; }

    void trail(double x, double y, Color color) { add(Kind.DUST, x + random(5), y + random(9), 0, -6, 0.4, 8, color); }

    void clear() { live.clear(); }

    void update(double dt) {
        for (Particle p : live) {
            p.age += dt;
            p.vy += p.gravity * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            double drag = p.kind == Kind.COIN ? 1 : Math.max(0, 1 - dt * (p.kind == Kind.TEXT ? 1.4 : 3));
            p.vx *= drag;
            p.vy *= drag;
        }
        live.removeIf(p -> p.age >= p.life);
    }

    void draw(Graphics2D g) {
        for (Particle p : live) {
            double t = p.age / p.life;
            switch (p.kind) {
                case SPARK:
                    Art.line(g, Art.alpha(p.color, 1 - t), p.size * (1 - t * 0.6), p.x, p.y, p.x - p.vx * 0.04, p.y - p.vy * 0.04);
                    break;
                case DUST:
                    Art.fill(g, Art.alpha(p.color, 0.34 * (1 - t)), Art.oval(p.x, p.y, p.size * (0.6 + t), p.size * (0.6 + t)));
                    break;
                case PUFF:
                    Art.fill(g, Art.alpha(p.color, 0.3 * (1 - t)), Art.oval(p.x, p.y, p.size * (0.6 + t * 0.9), p.size * (0.6 + t * 0.9)));
                    break;
                case RING:
                    Art.outline(g, Art.alpha(p.color, 0.85 * (1 - t)), 1 + 4 * (1 - t), Art.oval(p.x, p.y, p.size * Art.easeOut(t), p.size * Art.easeOut(t)));
                    break;
                case COIN: {
                    double squash = Math.abs(Math.cos(p.age * 14));
                    Art.fill(g, Art.GOLD_DEEP, Art.oval(p.x, p.y + 0.8, p.size * squash + 0.8, p.size));
                    Art.fill(g, Art.GOLD, Art.oval(p.x, p.y, p.size * squash + 0.5, p.size));
                    break;
                }
                default:
                    Art.shadowText(g, p.text, p.x, p.y, Art.bold(p.size), Art.alpha(p.color, Math.min(1, (1 - t) * 2.4)), Art.Align.CENTER);
                    break;
            }
        }
    }
}
