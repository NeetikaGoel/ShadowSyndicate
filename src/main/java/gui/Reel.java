package gui;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * An animated picture painted on a background thread. The window thread only copies the newest finished frame, so
 * detailed scenes never hold up input. Use one reel per picture; its painter never runs twice at the same time.
 */
final class Reel {
    private static final double INTERVAL = 1 / 32.0;
    private static final ExecutorService PAINTERS = Executors.newFixedThreadPool(
            Math.max(1, Math.min(3, Runtime.getRuntime().availableProcessors() - 2)), task -> {
                Thread thread = new Thread(task, "reel");
                thread.setDaemon(true);
                thread.setPriority(Thread.NORM_PRIORITY - 1);
                return thread;
            });

    /** Off for screenshots, which need every picture to match the clock exactly. */
    static volatile boolean background = true;

    private BufferedImage front;
    private BufferedImage back;
    private volatile boolean busy;
    private volatile boolean ready;
    private double painted = Double.NEGATIVE_INFINITY;

    /** Draws a picture whose top-left corner is at x, y. The painter works in coordinates local to that corner. */
    void draw(Graphics2D g, double time, double x, double y, double w, double h, Sprites.Painter painter) {
        AffineTransform t = g.getTransform();
        double scale = t.getScaleX();
        int pw = Math.max(1, (int) Math.ceil(w * scale));
        int ph = Math.max(1, (int) Math.ceil(h * scale));
        // Read busy first: ready is always set before busy is cleared, so an idle reel never hides a finished frame.
        boolean idle = !busy;
        if (ready) {
            BufferedImage swap = front;
            front = back;
            back = swap;
            ready = false;
        }
        boolean fits = front != null && front.getWidth() == pw && front.getHeight() == ph;
        if (idle && !background) {
            if (!fits) front = new BufferedImage(pw, ph, BufferedImage.TYPE_INT_ARGB_PRE);
            paint(front, scale, painter);
        } else if (idle && (!fits || Math.abs(time - painted) >= INTERVAL)) {
            if (back == null || back.getWidth() != pw || back.getHeight() != ph) back = new BufferedImage(pw, ph, BufferedImage.TYPE_INT_ARGB_PRE);
            BufferedImage target = back;
            painted = time;
            busy = true;
            PAINTERS.execute(() -> {
                try {
                    paint(target, scale, painter);
                    ready = true;
                } finally {
                    busy = false;
                }
            });
        }
        if (front == null) return;
        Point2D corner = t.transform(new Point2D.Double(x, y), null);
        g.setTransform(AffineTransform.getTranslateInstance(Math.round(corner.getX()), Math.round(corner.getY())));
        g.drawImage(front, 0, 0, null);
        g.setTransform(t);
    }

    private static void paint(BufferedImage image, double scale, Sprites.Painter painter) {
        Graphics2D p = image.createGraphics();
        p.setComposite(AlphaComposite.Clear);
        p.fillRect(0, 0, image.getWidth(), image.getHeight());
        p.setComposite(AlphaComposite.SrcOver);
        Art.quality(p);
        p.scale(scale, scale);
        painter.paint(p);
        p.dispose();
    }
}
