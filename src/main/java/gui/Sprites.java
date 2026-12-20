package gui;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Keeps detailed vector art as pictures at the exact screen resolution. Drawing a picture is far cheaper than
 * rebuilding dozens of smooth shapes every frame.
 */
final class Sprites {
    interface Painter { void paint(Graphics2D g); }

    private static final int MAX_SPRITES = 600;
    private static final Map<String, BufferedImage> CACHE = new LinkedHashMap<String, BufferedImage>(128, 0.75f, true) {
        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, BufferedImage> eldest) { return size() > MAX_SPRITES; }
    };

    private Sprites() { }

    /** Draws a picture whose top-left corner is at x, y. The painter works in coordinates local to that corner. */
    static void draw(Graphics2D g, String key, double x, double y, double w, double h, Painter painter) {
        AffineTransform t = g.getTransform();
        String full = key + "@" + Math.round(t.getScaleX() * 1000);
        BufferedImage image;
        synchronized (CACHE) { image = CACHE.get(full); }
        if (image == null) {
            image = render(t.getScaleX(), w, h, painter);
            synchronized (CACHE) { CACHE.put(full, image); }
        }
        blit(g, image, x, y);
    }

    private static BufferedImage render(double scale, double w, double h, Painter painter) {
        BufferedImage image = new BufferedImage(Math.max(1, (int) Math.ceil(w * scale)), Math.max(1, (int) Math.ceil(h * scale)),
                BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D p = image.createGraphics();
        Art.quality(p);
        p.scale(scale, scale);
        painter.paint(p);
        p.dispose();
        return image;
    }

    /** Lands exactly on device pixels, so pictures stay sharp. */
    private static void blit(Graphics2D g, BufferedImage image, double x, double y) {
        AffineTransform t = g.getTransform();
        Point2D corner = t.transform(new Point2D.Double(x, y), null);
        g.setTransform(AffineTransform.getTranslateInstance(Math.round(corner.getX()), Math.round(corner.getY())));
        g.drawImage(image, 0, 0, null);
        g.setTransform(t);
    }

    /** A picture that is repainted only when its description changes. */
    static final class Layer {
        private String key = "";
        private BufferedImage image;

        void draw(Graphics2D g, String description, double x, double y, double w, double h, Painter painter) {
            double scale = g.getTransform().getScaleX();
            String wanted = description + "@" + scale + "/" + w + "/" + h;
            if (image == null || !wanted.equals(key)) {
                image = render(scale, w, h, painter);
                key = wanted;
            }
            blit(g, image, x, y);
        }
    }
}
