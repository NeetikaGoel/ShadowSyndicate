package gui;

import static gui.Art.Align.CENTER;
import static gui.Art.Align.LEFT;

import audio.Audio;
import audio.Sound;
import audio.Track;
import enums.Direction;
import game.Upgrade;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

/** Spends stolen gold on permanent upgrades. */
final class MarketScreen extends Screen {
    private static final Art.Icon[] ICONS = {Art.Icon.SMOKE, Art.Icon.LURE, Art.Icon.DASH, Art.Icon.BLADE, Art.Icon.HEART, Art.Icon.HOURGLASS};
    private static final String[] LINES = {
        "\"No receipts. No refunds. No questions.\"",
        "\"You steal it, I sell it. That is called an economy.\"",
        "\"Yes, I robbed the same museum. Professional courtesy.\""
    };
    private String line = LINES[(int) (Math.random() * LINES.length)];

    MarketScreen(GameCanvas canvas) {
        super(canvas);
        rebuild();
        setFocus(0);
    }

    private void rebuild() {
        buttons.clear();
        for (Upgrade upgrade : Upgrade.values()) {
            int level = canvas.profile.upgradeLevel(upgrade);
            boolean sold = level >= upgrade.maxLevel();
            buttons.add(new Button(sold ? "OWNED" : "BUY FOR " + upgrade.cost(level), () -> buy(upgrade))
                    .style(Button.Style.PRIMARY).enabled(canvas.profile.canBuy(upgrade)));
        }
        buttons.add(new Button("BACK TO THE MAP", this::back));
    }

    private void buy(Upgrade upgrade) {
        if (!canvas.profile.buy(upgrade)) return;
        Audio.play(Sound.BUY);
        canvas.saveProfile();
        line = "\"" + upgrade.title + ". Excellent choice. It suits you.\"";
        rebuild();
    }

    @Override
    void enter() { Audio.music(Track.MENU); }

    @Override
    void back() { canvas.go(new CampaignScreen(canvas, canvas.profile.unlockedLevel())); }

    @Override
    void paint(Graphics2D g, double w, double h) {
        Skyline.paint(g, w, h, time, 0.74, false);
        Art.goldText(g, "Black Market", 70, 104, 64, LEFT);
        Art.icon(g, Art.Icon.COINS, w - 260, 80, 52);
        Art.shadowText(g, String.valueOf(canvas.profile.getBank()), w - 220, 95, Art.bold(44), Art.GOLD, LEFT);

        double stall = 400;
        double counter = h * 0.66;
        Art.panel(g, 70, 150, stall, h - 250, Art.alpha(Art.AMBER, 0.5));
        Graphics2D s = (Graphics2D) g.create();
        s.clip(Art.round(72, 152, stall - 4, h - 254, 20));
        Art.glow(s, 270, h * 0.46, 320, new Color(255, 170, 80), 0.36);
        Graphics2D keeper = (Graphics2D) s.create();
        keeper.translate(270, counter + 16);
        keeper.scale(5.6, 5.6);
        ActorArt.rival(keeper, 0, 0, Direction.DOWN, 0, time, 160);
        keeper.dispose();
        for (int i = 0; i < 7; i++) {
            Art.fill(s, i % 2 == 0 ? new Color(150, 50, 60) : new Color(236, 214, 176), Art.round(72 + i * (stall - 4) / 7, 130, (stall - 4) / 7, 88, 26));
        }
        Art.vertical(s, new Color(122, 78, 50), new Color(62, 38, 30), counter, h - 100, new Rectangle2D.Double(72, counter, stall - 4, h - counter));
        Art.line(s, new Color(190, 130, 84), 5, 72, counter, 68 + stall, counter);
        s.dispose();
        Art.shadowText(g, "THE MAGPIE", 270, counter + 46, Art.bold(24), Art.GOLD, CENTER);
        double ly = counter + 84;
        for (String text : Art.wrap(g, line, Art.italic(21), stall - 60)) {
            Art.text(g, text, 270, ly, Art.italic(21), Art.PAPER, CENTER);
            ly += 29;
        }

        double gx = 510;
        double cw = (w - gx - 70 - 24) / 2;
        double ch = (h - 250 - 48) / 3;
        for (int i = 0; i < Upgrade.values().length; i++) {
            Upgrade upgrade = Upgrade.values()[i];
            int level = canvas.profile.upgradeLevel(upgrade);
            double x = gx + (i % 2) * (cw + 24);
            double y = 150 + (i / 2) * (ch + 24);
            Art.panel(g, x, y, cw, ch, level > 0 ? Art.alpha(Art.GOLD, 0.6) : Art.LINE);
            Art.fill(g, new Color(8, 9, 22, 170), Art.round(x + 22, y + 22, 96, 96, 18));
            Art.glow(g, x + 70, y + 70, 58, Art.GOLD, 0.22);
            Art.icon(g, ICONS[i], x + 70, y + 70, 62);
            Art.shadowText(g, upgrade.title, x + 140, y + 54, Art.bold(27), Art.TEXT, LEFT);
            for (int p = 0; p < upgrade.maxLevel(); p++) {
                Art.fill(g, p < level ? Art.GOLD : new Color(48, 52, 86), Art.round(x + 140 + p * 46, y + 68, 38, 9, 9));
            }
            Art.paragraph(g, upgrade.description, x + 140, y + 108, cw - 165, Art.body(20), Art.MUTED);
            buttons.get(i).at(x + 22, y + ch - 68, cw - 44, 46).draw(g);
        }
        buttons.get(buttons.size() - 1).at(70, h - 78, 300, 50).draw(g);
    }
}
