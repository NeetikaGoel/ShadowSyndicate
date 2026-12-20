package gui;

import static gui.Art.alpha;
import static gui.Art.fill;
import static gui.Art.hash;
import static gui.Art.line;
import static gui.Art.mix;
import static gui.Art.outline;
import static gui.Art.oval;
import static gui.Art.poly;
import static gui.Art.round;
import static gui.Art.shade;
import static gui.Art.vertical;

import enums.CellType;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import world.Grid;
import world.LevelDefinition.Theme;

/** Paints the parts of a level that never move. One tile is 64 units wide. */
final class TileArt {
    static final double T = 64;
    /** Height of the visible front of a wall, at the bottom of its tile. */
    static final double FACE = 30;

    /** A fixed light source found while painting, in world units. */
    static final class Light {
        final double x;
        final double y;
        final double radius;
        final Color color;

        Light(double x, double y, double radius, Color color) {
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.color = color;
        }
    }

    /** Color scheme of a district. */
    static final class Look {
        final Color floor;
        final Color floorAlt;
        final Color seam;
        final Color roof;
        final Color trim;
        final Color face;
        final Color faceDark;
        final Color light;
        final Color ambient;
        final Color sky;

        Look(int floor, int floorAlt, int seam, int roof, int trim, int face, int faceDark, int light, int ambient, double dark, int sky) {
            this.floor = new Color(floor);
            this.floorAlt = new Color(floorAlt);
            this.seam = new Color(seam);
            this.roof = new Color(roof);
            this.trim = new Color(trim);
            this.face = new Color(face);
            this.faceDark = new Color(faceDark);
            this.light = new Color(light);
            this.ambient = alpha(new Color(ambient), dark);
            this.sky = new Color(sky);
        }
    }

    private static final Look STREET = new Look(0x5A688C, 0x4C5878, 0x2A3250, 0x2B3358, 0x5C6CA4, 0x8A5A56, 0x55363E, 0xFFC36A, 0x060A20, 0.56, 0x141B3C);
    private static final Look MANSION = new Look(0x9A6A45, 0x83563A, 0x4A2E22, 0x4A2338, 0xC79A4E, 0x8E3446, 0x5A3626, 0xFFCB7C, 0x150716, 0.52, 0x2A1226);
    private static final Look MUSEUM = new Look(0xA9B2D4, 0x8089B2, 0x596189, 0x353A68, 0x98A4E0, 0x9BA3CC, 0x626A98, 0xCFE2FF, 0x080A26, 0.56, 0x181C46);
    private static final Look FOUNDRY = new Look(0x6E6E7A, 0x5F5F6B, 0x33333D, 0x38333A, 0x8A5A3A, 0x6C4A3E, 0x3C2B2A, 0xFF8A3C, 0x100808, 0.54, 0x27140F);
    private static final Look VAULT = new Look(0x5E5478, 0x4E4668, 0x2B2542, 0x5A431F, 0xFFD06A, 0xB88434, 0x6A4418, 0xFFD98A, 0x0B0618, 0.52, 0x21143A);

    private final Grid grid;
    private final Theme theme;
    private final Look look;
    private final List<Light> lights = new ArrayList<>();

    TileArt(Grid grid, Theme theme) {
        this.grid = grid;
        this.theme = theme;
        this.look = look(theme);
    }

    static Look look(Theme theme) {
        switch (theme) {
            case MANSION: return MANSION;
            case MUSEUM: return MUSEUM;
            case FOUNDRY: return FOUNDRY;
            case VAULT: return VAULT;
            default: return STREET;
        }
    }

    List<Light> paint(Graphics2D g) {
        lights.clear();
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.isWall(r, c)) continue;
                floor(g, r, c);
                if (grid.typeAt(r, c) == CellType.SHADOW) drapes(g, c * T, r * T);
                contactShadow(g, r, c);
            }
        }
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.isWall(r, c)) wall(g, r, c);
                else if (grid.typeAt(r, c) == CellType.CRATE) crate(g, r, c);
            }
        }
        return lights;
    }

    // ---- floors ---------------------------------------------------------

    private void floor(Graphics2D g, int r, int c) {
        double x = c * T;
        double y = r * T;
        fill(g, look.seam, new Rectangle2D.Double(x, y, T, T));
        Shape clip = g.getClip();
        g.clip(new Rectangle2D.Double(x, y, T, T));
        switch (theme) {
            case STREET: cobbles(g, r, c, x, y); break;
            case MANSION: planks(g, r, c, x, y); break;
            case FOUNDRY: plates(g, r, c, x, y); break;
            default: slabs(g, r, c, x, y); break;
        }
        g.setClip(clip);
        outline(g, new Color(0, 0, 0, 46), 1.2, new Rectangle2D.Double(x, y, T, T));
    }

    private void cobbles(Graphics2D g, int r, int c, double x, double y) {
        for (int row = 0; row < 4; row++) {
            double offset = row % 2 == 0 ? 0 : -10.7;
            for (int i = 0; i < 4; i++) {
                double n = hash(r * 4 + row, c * 4 + i, 1);
                Color stone = shade(mix(look.floor, look.floorAlt, n), 0.84 + 0.3 * hash(r * 4 + row, c * 4 + i, 2));
                double sx = x + offset + i * 21.3 + 1;
                double sy = y + row * 16 + 1;
                fill(g, shade(stone, 0.62), round(sx, sy + 1.4, 19.6, 13.6, 9));
                fill(g, stone, round(sx, sy, 19.4, 13, 9));
                line(g, new Color(255, 255, 255, 34), 1.4, sx + 5, sy + 2.2, sx + 13, sy + 2.2);
            }
        }
        double n = hash(r, c, 9);
        if (n < 0.07) {
            fill(g, new Color(24, 40, 78, 190), oval(x + 32, y + 36, 24, 14));
            fill(g, new Color(120, 160, 230, 70), oval(x + 27, y + 33, 14, 6));
            line(g, new Color(220, 236, 255, 120), 1.6, x + 18, y + 31, x + 28, y + 29);
        } else if (n < 0.13) {
            for (int i = 0; i < 4; i++) {
                double lx = x + 12 + hash(r, c, 20 + i) * 40;
                double ly = y + 12 + hash(r, c, 30 + i) * 40;
                fill(g, new Color(190, 120, 60, 170), poly(lx, ly, lx + 5, ly - 3, lx + 8, ly + 1, lx + 3, ly + 3));
            }
        }
    }

    private void planks(Graphics2D g, int r, int c, double x, double y) {
        for (int i = 0; i < 4; i++) {
            double n = hash(r * 4 + i, c, 1);
            Color wood = shade(mix(look.floor, look.floorAlt, n), 0.9 + 0.18 * hash(r * 4 + i, c, 2));
            double py = y + i * 16;
            vertical(g, shade(wood, 1.1), shade(wood, 0.86), py, py + 15, new Rectangle2D.Double(x, py + 0.6, T, 14.8));
            for (int k = 0; k < 3; k++) {
                double gy = py + 3 + k * 4 + hash(r * 4 + i, c, 5 + k) * 2;
                line(g, alpha(look.seam, 0.35), 0.8, x + hash(r + i, c, k) * 20, gy, x + 30 + hash(i, c + r, k) * 34, gy + 0.6);
            }
            double joint = x + 8 + hash(r * 4 + i, c, 3) * 48;
            line(g, look.seam, 1.4, joint, py + 1, joint, py + 15);
            fill(g, alpha(look.seam, 0.8), oval(joint - 3.4, py + 4, 1, 1));
            fill(g, alpha(look.seam, 0.8), oval(joint + 3.4, py + 12, 1, 1));
        }
    }

    private void plates(Graphics2D g, int r, int c, double x, double y) {
        double n = hash(r, c, 1);
        Color steel = shade(mix(look.floor, look.floorAlt, n), 0.9 + 0.2 * hash(r, c, 2));
        if (n < 0.07) {
            fill(g, new Color(18, 14, 16), new Rectangle2D.Double(x + 2, y + 2, 60, 60));
            Art.glow(g, x + 32, y + 32, 40, new Color(255, 110, 40), 0.5);
            for (int i = 0; i < 6; i++) vertical(g, shade(steel, 1.05), shade(steel, 0.6), y, y + T, round(x + 4 + i * 10, y + 2, 5, 60, 2));
            fill(g, shade(steel, 0.8), new Rectangle2D.Double(x + 2, y + 29, 60, 5));
            lights.add(new Light(x + 32, y + 32, 70, new Color(255, 110, 40)));
            return;
        }
        vertical(g, shade(steel, 1.1), shade(steel, 0.9), y, y + T, new Rectangle2D.Double(x + 1.2, y + 1.2, 61.6, 61.6));
        line(g, new Color(255, 255, 255, 40), 1.3, x + 2, y + 2, x + 62, y + 2);
        for (int i = 0; i < 5; i++) {
            for (int k = 0; k < 5; k++) {
                double tilt = (i + k) % 2 == 0 ? 2.6 : -2.6;
                line(g, new Color(255, 255, 255, 20), 2, x + 13 + i * 9.5 - 2.6, y + 13 + k * 9.5 - tilt, x + 13 + i * 9.5 + 2.6, y + 13 + k * 9.5 + tilt);
            }
        }
        for (int i = 0; i < 4; i++) {
            double bx = x + (i % 2 == 0 ? 6 : 58);
            double by = y + (i < 2 ? 6 : 58);
            fill(g, shade(steel, 0.55), oval(bx, by + 0.8, 2.6, 2.6));
            fill(g, shade(steel, 1.35), oval(bx, by, 2, 2));
        }
        if (n > 0.9) {
            for (int i = 0; i < 6; i++) fill(g, new Color(222, 168, 40, 120), poly(x + i * 12, y + 62, x + i * 12 + 6, y + 62, x + i * 12 + 12, y + 54, x + i * 12 + 6, y + 54));
        }
    }

    private void slabs(Graphics2D g, int r, int c, double x, double y) {
        boolean dark = (r + c) % 2 == 0;
        Color stone = shade(dark ? look.floorAlt : look.floor, 0.95 + 0.1 * hash(r, c, 2));
        g.setPaint(new GradientPaint((float) x, (float) y, shade(stone, 1.12), (float) (x + T), (float) (y + T), shade(stone, 0.88)));
        g.fill(new Rectangle2D.Double(x + 1, y + 1, 62, 62));
        Color vein = dark ? new Color(255, 255, 255, 30) : new Color(60, 64, 110, 46);
        double px = x + hash(r, c, 3) * 30;
        double py = y + 4;
        for (int i = 0; i < 5; i++) {
            double nx = px + 2 + hash(r, c, 10 + i) * 14;
            double ny = py + 6 + hash(r, c, 20 + i) * 8;
            line(g, vein, 1.1, px, py, nx, ny);
            px = nx;
            py = ny;
        }
        line(g, new Color(255, 255, 255, 44), 1.2, x + 2, y + 2, x + 62, y + 2);
        line(g, new Color(255, 255, 255, 26), 1.2, x + 2, y + 2, x + 2, y + 62);
        if (theme == Theme.VAULT) {
            outline(g, alpha(look.trim, 0.34), 1.3, poly(x + 32, y + 12, x + 52, y + 32, x + 32, y + 52, x + 12, y + 32));
            if (!dark) fill(g, alpha(look.trim, 0.3), poly(x + 32, y + 27, x + 37, y + 32, x + 32, y + 37, x + 27, y + 32));
        } else if (!dark && hash(r, c, 8) < 0.5) {
            fill(g, new Color(70, 78, 130, 60), poly(x + 32, y + 22, x + 42, y + 32, x + 32, y + 42, x + 22, y + 32));
        }
    }

    /** A hiding place: hanging cloth around a pool of darkness. */
    private void drapes(Graphics2D g, double x, double y) {
        fill(g, new Color(7, 6, 22, 190), round(x + 2, y + 2, 60, 60, 14));
        for (int i = 0; i < 4; i++) {
            double fx = x + 5 + i * 14;
            vertical(g, new Color(92, 58, 150), new Color(36, 22, 70), y + 2, y + 22 + (i % 2) * 5,
                    round(fx, y + 1, 12, 20 + (i % 2) * 5, 8));
            line(g, new Color(190, 150, 255, 90), 1.2, fx + 3.5, y + 4, fx + 3.5, y + 16);
        }
        outline(g, new Color(150, 110, 230, 120), 1.6, round(x + 3, y + 3, 58, 58, 14));
    }

    private void contactShadow(Graphics2D g, int r, int c) {
        double x = c * T;
        double y = r * T;
        if (solid(r - 1, c)) {
            vertical(g, new Color(0, 0, 10, 150), new Color(0, 0, 10, 0), y, y + 24, new Rectangle2D.Double(x, y, T, 24));
        }
        if (solid(r, c - 1)) {
            g.setPaint(new GradientPaint((float) x, 0, new Color(0, 0, 10, 110), (float) x + 16, 0, new Color(0, 0, 10, 0)));
            g.fill(new Rectangle2D.Double(x, y, 16, T));
        }
        if (solid(r, c + 1)) {
            g.setPaint(new GradientPaint((float) (x + T), 0, new Color(0, 0, 10, 70), (float) (x + T) - 10, 0, new Color(0, 0, 10, 0)));
            g.fill(new Rectangle2D.Double(x + T - 10, y, 10, T));
        }
    }

    private boolean solid(int r, int c) { return grid.isWall(r, c) || grid.typeAt(r, c) == CellType.CRATE; }

    // ---- walls ----------------------------------------------------------

    private void wall(Graphics2D g, int r, int c) {
        double x = c * T;
        double y = r * T;
        boolean front = r + 1 < grid.getRows() && !grid.isWall(r + 1, c);
        double capHeight = front ? T - FACE : T;
        roof(g, r, c, x, y, capHeight);
        if (front) face(g, r, c, x, y + T - FACE);

        Color edge = look.trim;
        Color dark = shade(look.roof, 0.5);
        if (front) {
            fill(g, shade(edge, 0.8), new Rectangle2D.Double(x, y + capHeight - 5, T, 5));
            line(g, mix(edge, Color.WHITE, 0.4), 1.2, x, y + capHeight - 4.4, x + T, y + capHeight - 4.4);
        }
        if (!grid.isWall(r - 1, c)) {
            fill(g, shade(edge, 0.62), new Rectangle2D.Double(x, y, T, 4));
            line(g, dark, 1, x, y + 4, x + T, y + 4);
        }
        if (!grid.isWall(r, c - 1)) fill(g, shade(edge, 0.72), new Rectangle2D.Double(x, y, 4, capHeight));
        if (!grid.isWall(r, c + 1)) fill(g, shade(edge, 0.5), new Rectangle2D.Double(x + T - 4, y, 4, capHeight));
    }

    private void roof(Graphics2D g, int r, int c, double x, double y, double height) {
        Color base = shade(look.roof, 0.92 + 0.14 * hash(r, c, 4));
        fill(g, base, new Rectangle2D.Double(x, y, T, height + 0.5));
        Shape clip = g.getClip();
        g.clip(new Rectangle2D.Double(x, y, T, height));
        switch (theme) {
            case STREET:
                for (int row = 0; row < 5; row++) {
                    for (int i = -1; i < 4; i++) {
                        double sx = x + i * 16 + (row % 2) * 8;
                        double sy = y + row * 13;
                        fill(g, shade(base, 0.86 + 0.34 * hash(r * 5 + row, c * 4 + i, 5)), round(sx + 0.6, sy, 14.8, 14.5, 7));
                        line(g, new Color(0, 0, 0, 70), 1, sx + 2, sy + 13, sx + 13, sy + 13);
                    }
                }
                if (hash(r, c, 6) < 0.06) chimney(g, x + 22, y + 10);
                break;
            case MANSION:
                for (int i = -2; i < 4; i++) line(g, new Color(255, 190, 150, 16), 5, x + i * 22, y + T, x + i * 22 + T, y);
                outline(g, alpha(look.trim, 0.2), 1.2, new Rectangle2D.Double(x + 9, y + 9, T - 18, T - 18));
                break;
            case FOUNDRY:
                for (int i = 0; i < 8; i++) line(g, new Color(0, 0, 0, 60), 2, x + i * 8 + 4, y, x + i * 8 + 4, y + T);
                for (int i = 0; i < 8; i++) line(g, new Color(255, 255, 255, 16), 1.4, x + i * 8 + 6, y, x + i * 8 + 6, y + T);
                if (hash(r, c, 6) < 0.12) {
                    fill(g, shade(base, 0.5), oval(x + 32, y + 26, 13, 13));
                    for (int i = 0; i < 3; i++) line(g, shade(base, 1.6), 3, x + 32 - Math.cos(i * 2.1) * 10, y + 26 - Math.sin(i * 2.1) * 10, x + 32, y + 26);
                }
                break;
            default:
                outline(g, new Color(255, 255, 255, 20), 1.4, new Rectangle2D.Double(x + 7, y + 7, T - 14, T - 14));
                outline(g, new Color(0, 0, 0, 60), 1.4, new Rectangle2D.Double(x + 8.5, y + 8.5, T - 14, T - 14));
                if (theme == Theme.VAULT) fill(g, alpha(look.trim, 0.22), poly(x + 32, y + 22, x + 42, y + 32, x + 32, y + 42, x + 22, y + 32));
                break;
        }
        g.setClip(clip);
    }

    private void chimney(Graphics2D g, double x, double y) {
        fill(g, new Color(0, 0, 0, 90), round(x + 5, y + 6, 20, 20, 4));
        fill(g, new Color(122, 74, 70), round(x, y, 20, 20, 4));
        fill(g, new Color(26, 20, 28), round(x + 5, y + 5, 10, 10, 3));
    }

    private void face(Graphics2D g, int r, int c, double x, double y) {
        vertical(g, look.face, look.faceDark, y, y + FACE, new Rectangle2D.Double(x, y, T, FACE));
        double n = hash(r, c, 12);
        switch (theme) {
            case STREET:
                for (int row = 0; row < 4; row++) {
                    double by = y + row * 7.5;
                    line(g, new Color(30, 18, 26, 130), 1, x, by, x + T, by);
                    for (int i = 0; i < 5; i++) line(g, new Color(30, 18, 26, 110), 1, x + i * 15 + (row % 2) * 7.5, by, x + i * 15 + (row % 2) * 7.5, by + 7.5);
                }
                if (lampHere(r, c)) lamp(g, x + 32, y + 12);
                else if (n < 0.3) window(g, x + 20, y + 4, n < 0.17);
                else if (n < 0.38) poster(g, x + 24, y + 5);
                break;
            case MANSION:
                for (int i = 0; i < 5; i++) line(g, new Color(255, 190, 120, 34), 3, x + 6 + i * 13, y, x + 6 + i * 13, y + 17);
                vertical(g, new Color(122, 74, 46), new Color(74, 42, 28), y + 17, y + FACE, new Rectangle2D.Double(x, y + 17, T, FACE - 17));
                line(g, look.trim, 1.4, x, y + 17.5, x + T, y + 17.5);
                for (int i = 0; i < 2; i++) outline(g, new Color(40, 20, 14, 160), 1.2, new Rectangle2D.Double(x + 5 + i * 29, y + 20.5, 24, 6.5));
                if (lampHere(r, c)) lamp(g, x + 32, y + 10);
                else if (n < 0.32) painting(g, x + 17, y + 1, r, c);
                break;
            case MUSEUM:
                for (int i = 0; i < 2; i++) {
                    double px = x + 2 + i * 49;
                    g.setPaint(new GradientPaint((float) px, 0, new Color(214, 220, 246), (float) px + 11, 0, new Color(120, 128, 176)));
                    g.fill(new Rectangle2D.Double(px, y, 11, FACE));
                    fill(g, new Color(226, 232, 255), new Rectangle2D.Double(px - 1.5, y, 14, 3.5));
                    fill(g, new Color(150, 158, 204), new Rectangle2D.Double(px - 1.5, y + FACE - 4, 14, 4));
                }
                if (lampHere(r, c)) lamp(g, x + 32, y + 12);
                else if (n < 0.4) painting(g, x + 17, y + 4, r, c);
                break;
            case FOUNDRY:
                for (int i = 0; i < 3; i++) outline(g, new Color(20, 12, 12, 130), 1.3, new Rectangle2D.Double(x + i * 21.3, y, 21.3, FACE));
                for (int i = 0; i < 6; i++) fill(g, new Color(180, 130, 100, 130), oval(x + 5 + i * 10.7, y + 4, 1.4, 1.4));
                if (n < 0.24) {
                    fill(g, new Color(30, 14, 10), round(x + 14, y + 7, 36, 18, 6));
                    vertical(g, new Color(255, 224, 120), new Color(255, 84, 20), y + 8, y + 24, round(x + 17, y + 10, 30, 13, 5));
                    for (int i = 0; i < 4; i++) line(g, new Color(40, 18, 12), 2.4, x + 22 + i * 7, y + 9, x + 22 + i * 7, y + 24);
                    lights.add(new Light(x + 32, y + 26, 150, look.light));
                } else if (lampHere(r, c)) {
                    lamp(g, x + 32, y + 12);
                } else if (n < 0.5) {
                    vertical(g, new Color(176, 120, 84), new Color(88, 52, 38), y + 12, y + 20, new Rectangle2D.Double(x, y + 12, T, 8));
                    fill(g, new Color(130, 84, 58), round(x + 26, y + 10, 9, 12, 3));
                }
                break;
            default:
                for (int i = 0; i < 4; i++) {
                    vertical(g, new Color(255, 216, 120), new Color(150, 92, 30), y + 4, y + FACE - 4, round(x + 3 + i * 15.4, y + 4, 12.4, FACE - 8, 4));
                    line(g, new Color(255, 250, 210, 150), 1.2, x + 6 + i * 15.4, y + 7, x + 6 + i * 15.4, y + FACE - 9);
                }
                if (lampHere(r, c)) lamp(g, x + 32, y + 12);
                break;
        }
        vertical(g, new Color(0, 0, 0, 0), new Color(0, 0, 0, 110), y + FACE - 9, y + FACE, new Rectangle2D.Double(x, y + FACE - 9, T, 9));
    }

    /** Spreads lamps out: every third front-facing tile on a diagonal pattern. */
    private boolean lampHere(int r, int c) { return (r * 2 + c) % 5 == 0; }

    private void lamp(Graphics2D g, double x, double y) {
        fill(g, new Color(40, 30, 34), round(x - 2, y - 8, 4, 6, 2));
        fill(g, new Color(54, 42, 44), poly(x - 8, y - 2, x + 8, y - 2, x + 5, y - 6, x - 5, y - 6));
        vertical(g, Color.WHITE, look.light, y - 2, y + 11, poly(x - 6, y - 2, x + 6, y - 2, x + 4.5, y + 10, x - 4.5, y + 10));
        line(g, new Color(54, 42, 44), 1.3, x, y - 2, x, y + 10);
        fill(g, new Color(54, 42, 44), round(x - 5.5, y + 9.5, 11, 3, 2));
        lights.add(new Light(x, y + 12, 170, look.light));
    }

    private void window(Graphics2D g, double x, double y, boolean lit) {
        fill(g, new Color(44, 28, 34), round(x - 2, y - 2, 28, 24, 4));
        vertical(g, lit ? new Color(255, 226, 140) : new Color(58, 74, 120), lit ? new Color(240, 150, 60) : new Color(26, 34, 66), y, y + 20, round(x, y, 24, 20, 3));
        line(g, new Color(44, 28, 34), 2, x + 12, y, x + 12, y + 20);
        line(g, new Color(44, 28, 34), 2, x, y + 10, x + 24, y + 10);
        fill(g, new Color(150, 110, 96), round(x - 3, y + 20, 30, 3.4, 2));
        if (lit) lights.add(new Light(x + 12, y + 18, 84, look.light));
    }

    private void poster(Graphics2D g, double x, double y) {
        fill(g, new Color(232, 214, 170), poly(x, y, x + 15, y - 1, x + 16, y + 20, x + 1, y + 19));
        fill(g, new Color(60, 44, 60), oval(x + 8, y + 7, 4, 4.4));
        fill(g, new Color(180, 60, 60), new Rectangle2D.Double(x + 3, y + 13, 10, 3));
    }

    private void painting(Graphics2D g, double x, double y, int r, int c) {
        fill(g, new Color(0, 0, 0, 90), new Rectangle2D.Double(x + 2, y + 2, 30, 20));
        fill(g, look.trim, new Rectangle2D.Double(x, y, 30, 19));
        Color sky = Color.getHSBColor((float) hash(r, c, 14), 0.5f, 0.62f);
        vertical(g, sky, shade(sky, 0.45), y + 2, y + 17, new Rectangle2D.Double(x + 2.5, y + 2.5, 25, 14));
        if (hash(r, c, 15) < 0.5) {
            fill(g, shade(sky, 0.3), poly(x + 2.5, y + 16.5, x + 10, y + 8, x + 16, y + 13, x + 21, y + 7, x + 27.5, y + 16.5));
            fill(g, new Color(255, 236, 170), oval(x + 20, y + 5.5, 1.8, 1.8));
        } else {
            fill(g, shade(sky, 0.25), oval(x + 15, y + 8, 3.6, 4));
            fill(g, shade(sky, 0.25), poly(x + 8, y + 16.5, x + 12, y + 11, x + 18, y + 11, x + 22, y + 16.5));
        }
    }

    private void crate(Graphics2D g, int r, int c) {
        double x = c * T + 5;
        double y = r * T + 1;
        double w = T - 10;
        boolean metal = theme == Theme.FOUNDRY && hash(r, c, 3) < 0.5;
        Color top = metal ? new Color(112, 122, 140) : new Color(190, 134, 78);
        Color front = metal ? new Color(76, 84, 102) : new Color(140, 90, 50);
        fill(g, new Color(0, 0, 0, 100), round(x + 3, y + 12, w + 3, T - 14, 8));
        fill(g, shade(front, 0.5), round(x - 1, y - 1, w + 2, T - 4, 6));
        vertical(g, shade(top, 1.1), top, y, y + 28, round(x, y, w, 30, 5));
        vertical(g, front, shade(front, 0.7), y + 27, y + T - 6, round(x, y + 27, w, T - 33, 4));
        for (int i = 1; i < 4; i++) line(g, shade(top, 0.75), 1.2, x + 3, y + i * 7, x + w - 3, y + i * 7);
        outline(g, shade(front, 1.4), 3.4, new Rectangle2D.Double(x + 3.4, y + 30, w - 6.8, T - 39));
        line(g, shade(front, 1.3), 3.4, x + 5, y + 31, x + w - 5, y + T - 10);
        line(g, shade(top, 1.35), 1.2, x + 2, y + 1.4, x + w - 2, y + 1.4);
        if (hash(r, c, 8) < 0.4) {
            fill(g, metal ? Art.AMBER : new Color(96, 40, 36), oval(x + w / 2, y + 14, 6.5, 5));
            fill(g, top, oval(x + w / 2, y + 14, 3.4, 2.4));
        }
    }
}
