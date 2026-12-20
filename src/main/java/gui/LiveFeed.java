package gui;

import game.GameInitializer;
import game.GameStateManager;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

/** A spyglass view of a level before it is played: the real rules run while nobody is there. */
final class LiveFeed {
    private static final double TURN = 0.62;

    private final GameStateManager manager;
    private final WorldView view;
    private final Reel reel = new Reel();
    private double clock;
    private double last = -1;

    LiveFeed(int levelId) {
        manager = new GameStateManager(GameInitializer.initializeGame(levelId));
        view = new WorldView(manager);
    }

    void draw(Graphics2D g, double time, double x, double y, double w, double h) {
        reel.draw(g, time, x, y, w, h, p -> paint(p, time, w, h));
    }

    /** Runs on the reel's thread, which is the only one that touches the level. */
    private void paint(Graphics2D g, double time, double w, double h) {
        double dt = last < 0 ? 0 : Math.min(0.2, Math.max(0, time - last));
        last = time;
        clock += dt;
        if (clock >= TURN) {
            clock = 0;
            manager.waitTurn();
            view.sync(false);
        }
        view.update(dt);
        Art.fill(g, new Color(8, 9, 22), new Rectangle2D.Double(0, 0, w, h));
        view.render(g, 5, 5, w - 10, h - 10);
        for (double line = 0; line < h; line += 4) Art.fill(g, new Color(0, 0, 0, 26), new Rectangle2D.Double(0, line, w, 1.4));
        Art.fill(g, new Color(160, 220, 255, 16), new Rectangle2D.Double(0, time * 70 % (h + 60) - 60, w, 60));
        Art.fill(g, new Color(6, 7, 18, 190), Art.round(10, 10, 96, 24, 8));
        if (time % 1.2 < 0.8) Art.fill(g, Art.RED, Art.oval(23, 22, 5, 5));
        Art.text(g, "LIVE  " + manager.getState().getTurn(), 35, 28, Art.bold(15), Art.TEXT, Art.Align.LEFT);
    }
}
