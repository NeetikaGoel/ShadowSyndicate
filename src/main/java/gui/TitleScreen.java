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
        Skyline.paint(g, w, h, time, 0, true);
        g.setPaint(new java.awt.GradientPaint(0, 0, new Color(6, 7, 20, 215), (float) (w * 0.6), 0, new Color(6, 7, 20, 0)));
        g.fill(Art.round(0, 0, w * 0.6, h, 0));
        double x = w * 0.07;
        double rise = (1 - Art.easeOut(time / 0.8)) * 40;
        Art.text(g, "TEN HEISTS. ONE LEDGER. NO WITNESSES.", x + 4, h * 0.17 - rise, Art.bold(20), Art.TEAL, LEFT);
        Art.goldText(g, "Shadow", x, h * 0.17 + 118 - rise, 132, LEFT);
        Art.goldText(g, "Syndicate", x, h * 0.17 + 236 - rise, 132, LEFT);
        Art.shadowText(g, "LEDGER OF GOLD", x + 6, h * 0.17 + 304 - rise, Art.bold(34), Art.PAPER, LEFT);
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
