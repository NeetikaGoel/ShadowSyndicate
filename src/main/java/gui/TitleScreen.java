package gui;

import static gui.Art.Align.LEFT;

import audio.Audio;
import audio.Track;
import game.GameState;
import game.LevelManager;
import java.awt.Color;
import java.awt.Graphics2D;
import util.SaveFiles;

final class TitleScreen extends Screen {
    private double width = 1920;
    private double lean;
    private double wantedLean;

    TitleScreen(GameCanvas canvas) {
        super(canvas);
        GameState saved = SaveFiles.loadHeist();
        if (saved != null) {
            buttons.add(new Button("CONTINUE: " + LevelManager.get(saved.getCurrentLevelId()).name.toUpperCase(),
                    () -> canvas.play(saved)).style(Button.Style.PRIMARY));
        }
        int next = canvas.profile.unlockedLevel();
        buttons.add(new Button(canvas.profile.totalStars() == 0 ? "START THE CAMPAIGN" : "CITY MAP",
                () -> canvas.go(new CampaignScreen(canvas, next))).style(saved == null ? Button.Style.PRIMARY : Button.Style.NORMAL));
        buttons.add(new Button("BLACK MARKET", () -> canvas.go(new MarketScreen(canvas))));
        buttons.add(new Button("FIELD GUIDE", () -> canvas.go(new GuideScreen(canvas, this))));
        buttons.add(new Button("SETTINGS", () -> canvas.go(new SettingsScreen(canvas, this))));
        buttons.add(new Button("QUIT", canvas.window == null ? () -> { } : canvas.window::quit).style(Button.Style.QUIET));
        setFocus(0);
    }

    /** A gleam that runs across the lettering every few seconds. */
    private void shine(Graphics2D g, String text, double x, double y, double delay) {
        double t = (time % 5.5 - 1.2 - delay) / 0.9;
        if (t <= 0 || t >= 1) return;
        java.awt.Shape letters = java.awt.geom.AffineTransform.getTranslateInstance(x, y)
                .createTransformedShape(Art.display(132).createGlyphVector(g.getFontRenderContext(), text).getOutline());
        float at = (float) (x - 140 + t * 900);
        g.setPaint(new java.awt.LinearGradientPaint(at, (float) y, at + 130, (float) y + 40, new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(255, 255, 255, 0), new Color(255, 255, 255, 210), new Color(255, 255, 255, 0)}));
        g.fill(letters);
    }

    @Override
    void moved(double x, double y) { wantedLean = Art.clamp(x / width * 2 - 1, -1, 1); }

    @Override
    void update(double dt) { lean += (wantedLean - lean) * Math.min(1, dt * 4); }

    @Override
    void enter() { Audio.music(Track.MENU); }

    @Override
    void back() {
        if (overlay != null) show(null);
        else show(new Overlay("LEAVING SO SOON?", "Your progress is saved.", Art.GOLD,
                new Button("QUIT", canvas.window == null ? () -> { } : canvas.window::quit).style(Button.Style.DANGER),
                new Button("STAY", () -> show(null))));
    }

    @Override
    void paint(Graphics2D g, double w, double h) {
        width = w;
        Skyline.paint(g, w, h, time, 0, true);
        Skyline.hero(g, w, h, time, lean, canvas.profile.ledgerPages());
        double x = w * 0.07;
        double rise = (1 - Art.easeOut(time / 0.8)) * 40;
        Art.text(g, "TEN HEISTS. ONE LEDGER. NO WITNESSES.", x + 4, h * 0.17 - rise, Art.bold(20), Art.TEAL, LEFT);
        Art.goldText(g, "Shadow", x, h * 0.17 + 118 - rise, 132, LEFT);
        Art.goldText(g, "Syndicate", x, h * 0.17 + 236 - rise, 132, LEFT);
        shine(g, "Shadow", x, h * 0.17 + 118 - rise, 0);
        shine(g, "Syndicate", x, h * 0.17 + 236 - rise, 0.18);
        Art.shadowText(g, "LEDGER OF GOLD", x + 6, h * 0.17 + 304 - rise, Art.bold(34), Art.PAPER, LEFT);
        Art.line(g, Art.alpha(Art.GOLD, 0.7), 2, x + 316, h * 0.17 + 293 - rise, x + 590, h * 0.17 + 293 - rise);
        Art.fill(g, Art.GOLD, Art.poly(x + 600, h * 0.17 + 293 - rise, x + 608, h * 0.17 + 285 - rise, x + 616, h * 0.17 + 293 - rise, x + 608, h * 0.17 + 301 - rise));
        double y = h * 0.17 + 348;
        for (Button button : buttons) {
            button.at(x, y, 440, 54).draw(g);
            y += 68;
        }
        double sx = x + 490;
        double sy = h * 0.17 + 375;
        Art.icon(g, Art.Icon.STAR, sx, sy, 32);
        Art.shadowText(g, canvas.profile.totalStars() + " / " + LevelManager.count() * 3, sx + 26, sy + 9, Art.bold(25), Art.TEXT, LEFT);
        Art.icon(g, Art.Icon.PAGE, sx, sy + 48, 32);
        Art.shadowText(g, canvas.profile.ledgerPages() + " / " + LevelManager.count(), sx + 26, sy + 57, Art.bold(25), Art.TEXT, LEFT);
        Art.icon(g, Art.Icon.COINS, sx, sy + 96, 32);
        Art.shadowText(g, String.valueOf(canvas.profile.getBank()), sx + 26, sy + 105, Art.bold(25), Art.TEXT, LEFT);
        Art.text(g, "F11 full screen", w - 34, h - 26, Art.body(17), Art.MUTED, Art.Align.RIGHT);
    }
}
