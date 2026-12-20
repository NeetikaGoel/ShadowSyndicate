package gui;

import static gui.Art.Align.CENTER;
import static gui.Art.Align.LEFT;

import audio.Audio;
import audio.Sound;
import audio.Track;
import enums.Feature;
import game.Upgrade;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

/** Spends stolen gold on permanent upgrades. Every item demonstrates itself on its own little stage. */
final class MarketScreen extends Screen {
    private static final Art.Icon[] ICONS = {Art.Icon.SMOKE, Art.Icon.LURE, Art.Icon.DASH, Art.Icon.BLADE, Art.Icon.HEART, Art.Icon.HOURGLASS};
    private static final Feature[] DEMOS = {Feature.SMOKE, Feature.LURE, Feature.DASH, Feature.KEEN_BLADE, Feature.SECOND_WIND, Feature.REWIND};
    private static final String[] PITCHES = {
        "Vanish in plain sight.", "Guards cannot resist it.", "Blink and you are past.",
        "Cuts the cost of a takedown.", "Get caught. Keep going.", "Mistakes are optional."
    };
    private static final String[] LINES = {
        "No receipts. No refunds. No questions.",
        "You steal it, I sell it. That is called an economy.",
        "Yes, I robbed the same museum. Professional courtesy.",
        "Watch the little show. Then tell me you do not want one.",
        "I tested the smoke myself. Lovely stuff. Lost a hat.",
        "The Regent wants my head. I offered him a discount."
    };

    private final Reel[] stages = new Reel[ICONS.length];
    private final Sprites.Layer[] bodies = new Sprites.Layer[ICONS.length];
    private final Reel keeper = new Reel();
    private final Sprites.Layer shop = new Sprites.Layer();
    private final Sprites.Layer front = new Sprites.Layer();
    private final Particles coins = new Particles();
    private String line;
    private double lineAge;
    private int nextLine = (int) (Math.random() * LINES.length);
    private double shownBank;
    private int sold = -1;
    private double soldAge = 99;

    MarketScreen(GameCanvas canvas) {
        super(canvas);
        for (int i = 0; i < stages.length; i++) {
            stages[i] = new Reel();
            bodies[i] = new Sprites.Layer();
        }
        shownBank = canvas.profile.getBank();
        speak(LINES[nextLine]);
        rebuild();
        setFocus(0);
    }

    private void speak(String text) {
        line = text;
        lineAge = 0;
    }

    private void rebuild() {
        buttons.clear();
        for (Upgrade upgrade : Upgrade.values()) {
            int level = canvas.profile.upgradeLevel(upgrade);
            boolean full = level >= upgrade.maxLevel();
            buttons.add(new Button(full ? "SOLD OUT" : "BUY  " + upgrade.cost(level), () -> buy(upgrade))
                    .style(Button.Style.PRIMARY).enabled(canvas.profile.canBuy(upgrade)));
        }
        buttons.add(new Button("BACK TO THE MAP", this::back));
    }

    private void buy(Upgrade upgrade) {
        if (!canvas.profile.buy(upgrade)) return;
        Audio.play(Sound.BUY);
        canvas.saveProfile();
        sold = upgrade.ordinal();
        soldAge = 0;
        speak(upgrade.title + "! Excellent choice. It suits you.");
        Button bought = buttons.get(sold);
        coins.coins(bought.x + bought.w / 2, bought.y, 26);
        coins.ring(bought.x + bought.w / 2, bought.y + 20, 150, Art.GOLD);
        rebuild();
    }

    @Override
    void enter() { Audio.music(Track.MENU); }

    @Override
    void back() { canvas.go(new CampaignScreen(canvas, canvas.profile.unlockedLevel())); }

    @Override
    void update(double dt) {
        lineAge += dt;
        soldAge += dt;
        coins.update(dt);
        shownBank += (canvas.profile.getBank() - shownBank) * Math.min(1, dt * 7);
        if (lineAge > 9) speak(LINES[nextLine = (nextLine + 1) % LINES.length]);
    }

    @Override
    void paint(Graphics2D g, double w, double h) {
        double stall = Math.min(440, w * 0.235);
        double counter = h - 330;
        shop.draw(g, "", 0, 0, w, h, p -> {
            paintShop(p, w, h, stall, counter);
            Art.goldText(p, "Black Market", 70, 104, 64, LEFT);
            Art.icon(p, Art.Icon.COINS, w - 250, 78, 52);
        });

        boolean talking = lineAge < Math.min(3, line.length() * 0.045);
        double joy = Math.max(0, 1 - soldAge / 1.6);
        keeper.draw(g, time, 50, 150, stall + 50, counter - 150, p -> {
            Art.glow(p, stall / 2 + 20, (counter - 150) * 0.5, 300, new Color(255, 170, 80), 0.36 + 0.05 * Math.sin(time * 6));
            Portraits.magpie(p, stall / 2 + 4, counter - 146, Math.min(1.24, (counter - 200) / 425), time, talking, joy);
        });
        front.draw(g, "", 0, 0, stall + 110, h, p -> {
            awning(p, stall);
            counterTop(p, stall, counter, h);
        });

        // Speech, typed out.
        String said = line.substring(0, (int) Math.min(line.length(), lineAge * 42));
        double ly = counter + 104;
        for (String text : Art.wrap(g, line, Art.italic(22), stall - 60)) {
            String part = said.length() > text.length() ? text : said;
            said = said.length() > text.length() ? said.substring(Math.min(said.length(), text.length() + 1)) : "";
            Art.text(g, part, 70 + stall / 2, ly, Art.italic(22), new Color(70, 40, 22), CENTER);
            ly += 31;
        }

        Art.shadowText(g, String.valueOf(Math.round(shownBank)), w - 210, 94, Art.bold(44), Art.GOLD, LEFT);
        double gx = 70 + stall + 40;
        double cw = (w - gx - 60 - 26) / 2;
        double ch = (h - 150 - 34 - 2 * 22) / 3;
        for (int i = 0; i < ICONS.length; i++) card(g, i, gx + (i % 2) * (cw + 26), 140 + (i / 2) * (ch + 22), cw, ch);
        buttons.get(buttons.size() - 1).at(70, h - 80, 300, 50).draw(g);
        coins.draw(g);
    }

    private static void paintShop(Graphics2D g, double w, double h, double stall, double counter) {
        Art.vertical(g, new Color(26, 16, 40), new Color(12, 9, 24), 0, h, new Rectangle2D.Double(0, 0, w, h));
        // Brick vault with warm light from the stall.
        for (int row = 0; row < 40; row++) {
            for (int col = -1; col < 34; col++) {
                double tone = Art.hash(col, row, 21);
                Art.fill(g, new Color(90, 56, 92, (int) (16 + 26 * tone)), Art.round(col * 66 + (row % 2) * 33, row * 30, 62, 26, 5));
            }
        }
        Art.glow(g, 70 + stall / 2, h * 0.42, 720, new Color(255, 150, 60), 0.32);
        Art.glow(g, w * 0.7, 0, 800, new Color(150, 90, 220), 0.18);
        // Shelves of dubious goods behind the keeper.
        Art.vertical(g, new Color(58, 32, 34), new Color(28, 16, 26), 150, counter, Art.round(60, 150, stall + 20, counter - 140, 14));
        for (int shelf = 0; shelf < 3; shelf++) {
            double y = 290 + shelf * (counter - 330) / 2.6;
            Art.fill(g, new Color(16, 8, 16, 150), new Rectangle2D.Double(70, y + 9, stall, 9));
            Art.fill(g, new Color(126, 78, 48), new Rectangle2D.Double(70, y, stall, 10));
            for (int i = 0; i < 6; i++) {
                double x = 92 + i * (stall - 44) / 5;
                Color glass = new Color[]{Art.TEAL, Art.VIOLET, Art.AMBER, Art.RED, new Color(110, 180, 255)}[(i + shelf * 2) % 5];
                int kind = (i * 2 + shelf) % 4;
                if (kind == 0) {
                    Art.glow(g, x, y - 18, 30, glass, 0.5);
                    Art.fill(g, Art.alpha(glass, 0.75), Art.oval(x, y - 15, 13, 15));
                    Art.fill(g, Art.alpha(glass, 0.6), Art.round(x - 4, y - 42, 8, 16, 2));
                    Art.fill(g, new Color(150, 100, 60), Art.round(x - 5, y - 47, 10, 7, 2));
                } else if (kind == 1) {
                    Art.icon(g, Art.Icon.COINS, x, y - 15, 36);
                } else if (kind == 2) {
                    for (int b = 0; b < 3; b++) Art.fill(g, Art.shade(glass, 0.5 + b * 0.12), Art.round(x - 14 + b * 10, y - 38 + b * 4, 9, 38 - b * 4, 2));
                } else {
                    Art.fill(g, new Color(128, 88, 52), Art.round(x - 16, y - 26, 32, 26, 4));
                    Art.fill(g, Art.GOLD, Art.round(x - 4, y - 17, 8, 8, 2));
                }
            }
        }
    }

    private static void awning(Graphics2D g, double stall) {
        double each = (stall + 40) / 7;
        for (int i = 0; i < 7; i++) {
            double x = 50 + i * each;
            boolean red = i % 2 == 0;
            Art.fill(g, new Color(0, 0, 0, 80), Art.round(x, 150, each, 70, 30));
            Art.vertical(g, red ? new Color(206, 60, 70) : new Color(255, 240, 210), red ? new Color(130, 28, 48) : new Color(216, 186, 146), 130, 214, Art.round(x, 120, each, 92, 30));
        }
        Art.vertical(g, new Color(150, 98, 60), new Color(86, 50, 34), 118, 138, Art.round(44, 120, stall + 52, 16, 6));
    }

    private static void counterTop(Graphics2D g, double stall, double y, double h) {
        Art.vertical(g, new Color(112, 68, 44), new Color(56, 32, 26), y, h - 100, Art.round(52, y, stall + 36, h - 100 - y, 10));
        for (int i = 1; i < 6; i++) Art.line(g, new Color(40, 20, 16, 120), 2, 52 + i * (stall + 36) / 6, y + 24, 52 + i * (stall + 36) / 6, h - 104);
        Art.vertical(g, new Color(206, 146, 92), new Color(140, 88, 54), y - 6, y + 18, Art.round(42, y - 6, stall + 56, 24, 8));
        // A paper sign for the speech.
        Art.fill(g, new Color(0, 0, 0, 80), Art.round(78, y + 44, stall - 12, 168, 8));
        Art.vertical(g, new Color(250, 236, 204), new Color(228, 204, 160), y + 38, y + 208, Art.round(74, y + 38, stall - 8, 168, 8));
        Art.fill(g, new Color(250, 236, 204), Art.poly(70 + stall / 2 - 14, y + 40, 70 + stall / 2 + 14, y + 40, 70 + stall / 2, y + 22));
        Art.text(g, "THE MAGPIE", 70 + stall / 2, y + 68, Art.bold(17), new Color(170, 60, 40), CENTER);
    }

    private void card(Graphics2D g, int i, double x, double y, double w, double h) {
        Upgrade upgrade = Upgrade.values()[i];
        int level = canvas.profile.upgradeLevel(upgrade);
        boolean full = level >= upgrade.maxLevel();
        boolean affordable = canvas.profile.canBuy(upgrade);
        double strip = 98;
        double stage = h - strip - 12;
        stages[i].draw(g, time, x + 10, y + 10, w - 20, stage, p -> Demos.play(p, DEMOS[i], 0, 0, w - 20, stage, time + i * 0.9));
        bodies[i].draw(g, level + "/" + affordable, x - 5, y - 5, w + 12, h + 16, p -> {
            p.translate(5, 5);
            body(p, i, level, full, affordable, w, h, stage);
        });
        double by = y + h - strip;
        Button buy = buttons.get(i);
        buy.at(x + w - 172, by + 24, 154, 50).draw(g);
        if (!full && !affordable) {
            int missing = upgrade.cost(level) - canvas.profile.getBank();
            Art.text(g, missing + " more gold", x + w - 95, by + 90, Art.body(14), Art.AMBER, CENTER);
        }
        if (i == sold && soldAge < 1.8) {
            Graphics2D s = (Graphics2D) g.create();
            s.translate(x + w / 2, y + stage / 2);
            s.rotate(-0.16);
            double size = Art.lerp(2.6, 1, Art.easeOut(soldAge / 0.16));
            s.scale(size, size);
            Composite old = Art.fade(s, Math.min(1, (1.8 - soldAge) * 3));
            Art.fill(s, new Color(250, 236, 206, 240), Art.round(-110, -42, 220, 84, 12));
            Art.outline(s, new Color(186, 36, 46), 6, Art.round(-110, -42, 220, 84, 12));
            Art.text(s, "SOLD!", 0, 20, Art.display(58), new Color(186, 36, 46), CENTER);
            s.setComposite(old);
            s.dispose();
        }
    }

    /** The still parts of a card, with a hole where the stage shows through. */
    private static void body(Graphics2D g, int i, int level, boolean full, boolean affordable, double w, double h, double stage) {
        Upgrade upgrade = Upgrade.values()[i];
        double by = h - 98;
        Art.panel(g, 0, 0, w, h, affordable ? Art.alpha(Art.GOLD, 0.75) : level > 0 ? Art.alpha(Art.TEAL, 0.5) : Art.LINE);
        Composite solid = g.getComposite();
        g.setComposite(java.awt.AlphaComposite.Clear);
        g.fill(Art.round(11, 11, w - 22, stage - 2, 15));
        g.setComposite(solid);
        Art.outline(g, new Color(255, 255, 255, 40), 1.4, Art.round(10, 10, w - 20, stage, 16));
        g.setFont(Art.italic(18));
        double tag = g.getFontMetrics().getStringBounds(PITCHES[i], g).getWidth() + 26;
        Art.fill(g, new Color(10, 10, 26, 205), Art.round(18, stage - 26, tag, 28, 14));
        Art.text(g, PITCHES[i], 31, stage - 6, Art.italic(18), Art.PAPER, LEFT);
        Art.icon(g, ICONS[i], 44, by + 49, 50);
        Art.shadowText(g, upgrade.title, 82, by + 34, Art.bold(25), Art.TEXT, LEFT);
        Art.text(g, upgrade.description, 82, by + 59, Art.body(16), Art.MUTED, LEFT);
        for (int p = 0; p < upgrade.maxLevel(); p++) {
            Art.fill(g, p < level ? Art.GOLD : new Color(52, 56, 92), Art.round(82 + p * 44, by + 72, 37, 9, 9));
        }
        Art.text(g, full ? "FULLY UPGRADED" : level == 0 ? "NOT OWNED YET" : "LEVEL " + level + " OF " + upgrade.maxLevel(), 182, by + 82, Art.bold(13), level > 0 ? Art.GOLD : Art.MUTED, LEFT);
    }
}
