package gui;

import static gui.Art.Align.CENTER;

import audio.Audio;
import audio.Track;
import game.LevelManager;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;

/** Closes the campaign. The text depends on how much of the ledger was recovered. */
final class EndingScreen extends Screen {
    EndingScreen(GameCanvas canvas) {
        super(canvas);
        buttons.add(new Button("BACK TO THE CITY", this::back).style(Button.Style.PRIMARY));
        setFocus(0);
    }

    @Override
    void enter() { Audio.music(Track.MENU); }

    @Override
    void back() { canvas.go(new CampaignScreen(canvas, LevelManager.count())); }

    @Override
    void paint(Graphics2D g, double w, double h) {
        Skyline.paint(g, w, h, time, 0.5, false);
        int total = LevelManager.count();
        int pages = canvas.profile.ledgerPages();
        Art.goldText(g, "The Ledger", w / 2, 150, 88, CENTER);
        for (int i = 0; i < total; i++) {
            double age = time - 0.4 - i * 0.16;
            if (age < 0) continue;
            double x = w / 2 + (i % 5 - 2) * 180;
            double y = 300 + (i / 5) * 190;
            boolean have = canvas.profile.record(i + 1).ledger;
            if (have) Art.glow(g, x, y, 110, Art.PAPER, 0.3);
            Composite old = Art.fade(g, have ? 1 : 0.16);
            Art.icon(g, Art.Icon.PAGE, x, y, 130 * Art.easeBack(age / 0.35));
            g.setComposite(old);
            Art.text(g, String.valueOf(i + 1), x, y + 92, Art.bold(20), have ? Art.GOLD : Art.MUTED, CENTER);
        }
        String text = pages == total
                ? "Ten pages, every name, every stolen coin. By sunrise it is nailed to the cathedral door, and the Regent's own "
                    + "guards are the first to read it. Nobody ever learns who you were."
                : "The vault is empty and the Regent is ruined, but some pages are still missing, and some names got away. Pages left: "
                    + (total - pages) + ". The city will be here tomorrow night.";
        double y = 660;
        for (String line : Art.wrap(g, text, Art.italic(27), 980)) {
            Art.shadowText(g, line, w / 2, y, Art.italic(27), Art.PAPER, CENTER);
            y += 40;
        }
        Art.shadowText(g, canvas.profile.totalStars() + " of " + total * 3 + " stars", w / 2, y + 34, Art.bold(30), new Color(255, 214, 120), CENTER);
        buttons.get(0).at(w / 2 - 180, h - 130, 360, 60).draw(g);
    }
}
