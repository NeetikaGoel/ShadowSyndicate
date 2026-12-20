package gui;

import java.awt.Color;
import java.awt.Graphics2D;

/** A canvas-drawn button with hover and keyboard focus. */
final class Button {
    enum Style { PRIMARY, NORMAL, DANGER, QUIET }

    final String label;
    final Runnable action;
    Style style = Style.NORMAL;
    boolean enabled = true;
    double x;
    double y;
    double w;
    double h;
    private double heat;

    Button(String label, Runnable action) {
        this.label = label;
        this.action = action;
    }

    Button style(Style style) {
        this.style = style;
        return this;
    }

    Button enabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }

    Button at(double x, double y, double w, double h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        return this;
    }

    boolean contains(double px, double py) { return px >= x && px <= x + w && py >= y && py <= y + h; }

    void update(double dt, boolean focused) {
        heat += ((focused && enabled ? 1 : 0) - heat) * Math.min(1, dt * 16);
    }

    void draw(Graphics2D g) {
        double lift = heat * 2.5;
        double radius = Math.min(20, h * 0.36);
        Color base = style == Style.PRIMARY ? Art.GOLD : style == Style.DANGER ? new Color(190, 56, 70) : new Color(56, 62, 104);
        Color ink = style == Style.PRIMARY ? new Color(44, 24, 6) : Art.TEXT;
        if (!enabled) {
            base = new Color(40, 43, 66);
            ink = new Color(110, 116, 150);
        }
        if (style == Style.QUIET) {
            Art.fill(g, Art.alpha(new Color(120, 130, 190), 0.1 + heat * 0.2), Art.round(x, y, w, h, radius));
        } else {
            Art.fill(g, new Color(0, 0, 0, 120), Art.round(x, y + 5, w, h, radius));
            Art.fill(g, Art.shade(base, 0.55), Art.round(x, y + 3, w, h, radius));
            Art.vertical(g, Art.mix(base, Color.WHITE, 0.16 + heat * 0.2), Art.shade(base, 0.86), y - lift, y + h - lift, Art.round(x, y - lift, w, h, radius));
            Art.outline(g, Art.alpha(Color.WHITE, 0.2 + heat * 0.5), 1.4, Art.round(x + 1.5, y + 1.5 - lift, w - 3, h - 3, radius - 2));
        }
        double size = Math.min(22, h * 0.38);
        Art.text(g, label, x + w / 2, y + h / 2 + size * 0.34 - (style == Style.QUIET ? 0 : lift), Art.bold(size), ink, Art.Align.CENTER);
    }
}
