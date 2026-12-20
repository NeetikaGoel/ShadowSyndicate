package gui;

import static gui.Art.Align.CENTER;
import static gui.Art.Align.LEFT;
import static gui.Art.Align.RIGHT;

import audio.Audio;
import audio.Sound;
import audio.Track;
import entities.Guard;
import enums.Direction;
import enums.GuardType;
import game.GameInitializer;
import game.LevelManager;
import game.PlayerProfile;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import world.LevelDefinition;

/** Level select: the living city on the left, the chosen heist's case file on the right. */
final class CampaignScreen extends Screen {
    private static final Color INK = new Color(58, 34, 22);
    private static final Color FADED = new Color(128, 96, 68);
    private static final Color STAMP = new Color(186, 36, 46);
    private static final double FILE_W = 600;
    private static final double FILE_H = 1000;
    private static final double PHOTO_H = 268;

    private final int unlocked;
    private final CityMap city;
    private final Button play;
    private final Map<Integer, LiveFeed> feeds = new HashMap<>();
    private final Sprites.Layer file = new Sprites.Layer();
    private final Reel cast = new Reel();
    private int selected;
    private int hovered;
    private double selectedAge = 9;
    private double width = 1920;

    CampaignScreen(GameCanvas canvas, int select) {
        super(canvas);
        unlocked = canvas.profile.unlockedLevel();
        selected = Math.min(select, unlocked);
        city = new CityMap(canvas.profile, unlocked, selected);
        play = new Button("START HEIST", this::start).style(Button.Style.PRIMARY);
        buttons.add(play);
        buttons.add(new Button("BLACK MARKET", () -> canvas.go(new MarketScreen(canvas))));
        buttons.add(new Button("BACK", this::back).style(Button.Style.QUIET));
        setFocus(0);
    }

    private void start() {
        if (selected <= unlocked) canvas.play(GameInitializer.initializeGame(selected, canvas.profile));
    }

    private void select(int id) {
        if (id < 1 || id > LevelManager.count() || id == selected) return;
        Audio.play(Sound.HOVER);
        selected = id;
        selectedAge = 0;
        play.enabled = id <= unlocked;
    }

    @Override
    void enter() { Audio.music(Track.MENU); }

    @Override
    void back() { canvas.go(new TitleScreen(canvas)); }

    @Override
    void keyDown(int code) {
        if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D || code == KeyEvent.VK_UP || code == KeyEvent.VK_W) select(selected + 1);
        else if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A || code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) select(selected - 1);
        else navigate(code);
    }

    @Override
    void moved(double x, double y) { hovered = x < width - FILE_W - 40 ? city.at(x, y) : 0; }

    @Override
    void clicked(double x, double y) {
        int id = x < width - FILE_W - 40 ? city.at(x, y) : 0;
        if (id == 0) return;
        if (id == selected) start();
        else select(id);
    }

    @Override
    void update(double dt) {
        selectedAge += dt;
        city.update(dt, selected);
    }

    @Override
    void paint(Graphics2D g, double w, double h) {
        width = w;
        city.resize(w, h, w - FILE_W - 50);
        city.paint(g, time, selected, hovered);
        Art.goldText(g, "The City", 54, 92, 64, LEFT);
        PlayerProfile p = canvas.profile;
        double x = 390;
        x = stat(g, Art.Icon.STAR, p.totalStars() + " / " + LevelManager.count() * 3, x);
        x = stat(g, Art.Icon.PAGE, p.ledgerPages() + " / " + LevelManager.count(), x);
        CityMap.seal(g, x, 68, 15);
        Art.shadowText(g, p.daresWon() + " / " + LevelManager.count(), x + 26, 78, Art.bold(26), Art.TEXT, LEFT);
        x += 152;
        stat(g, Art.Icon.COINS, String.valueOf(p.getBank()), x);
        caseFile(g, w - FILE_W - 26, (h - FILE_H) / 2);
        buttons.get(1).at(54, h - 80, 250, 50).draw(g);
        buttons.get(2).at(320, h - 80, 150, 50).draw(g);
        Art.text(g, "Arrow keys or click a landmark. Enter starts.", 496, h - 48, Art.body(18), Art.MUTED, LEFT);
    }

    private static double stat(Graphics2D g, Art.Icon icon, String text, double x) {
        Art.icon(g, icon, x, 68, 34);
        Art.shadowText(g, text, x + 26, 78, Art.bold(26), Art.TEXT, LEFT);
        return x + 152;
    }

    // ---- case file ------------------------------------------------------

    private void caseFile(Graphics2D g, double x, double y) {
        LevelDefinition level = LevelManager.get(selected);
        PlayerProfile.Record record = canvas.profile.record(selected);
        boolean open = selected <= unlocked;
        double in = Art.easeOut(selectedAge / 0.32);
        double slide = (1 - in) * 90;
        Composite old = Art.fade(g, in);
        file.draw(g, selected + "/" + open + record.stars() + record.dare + record.bestTurns, x - 20 + slide, y - 10, FILE_W + 40, FILE_H + 20, p -> {
            p.translate(20, 10);
            paper(p, level, record, open);
        });
        if (open) {
            LiveFeed feed = feeds.computeIfAbsent(selected, LiveFeed::new);
            feed.draw(g, time, x + 34 + slide, y + 138, FILE_W - 68, PHOTO_H);
            tapes(g, x + slide, y);
            cast.draw(g, time, x + 30 + slide, y + 590, FILE_W - 60, 124, p -> parade(p, level, time, FILE_W - 60));
        }
        g.setComposite(old);
        if (record.escaped) robbedStamp(g, x + FILE_W - 120 + slide, y + 378, record.rank);
        play.at(x + 34, y + FILE_H - 82, FILE_W - 68, 58).draw(g);
    }

    private static void tapes(Graphics2D g, double x, double y) {
        Art.fill(g, new Color(236, 220, 160, 190), Art.poly(x + 20, y + 152, x + 74, y + 122, x + 84, y + 138, x + 30, y + 168));
        Art.fill(g, new Color(236, 220, 160, 190), Art.poly(x + FILE_W - 20, y + 152, x + FILE_W - 74, y + 122, x + FILE_W - 84, y + 138, x + FILE_W - 30, y + 168));
    }

    /** Lands on the file with a thump after it slides in. */
    private void robbedStamp(Graphics2D g, double x, double y, String rank) {
        double t = (selectedAge - 0.35) / 0.16;
        if (t <= 0) return;
        double size = Art.lerp(2.4, 1, Art.easeOut(t));
        Graphics2D s = (Graphics2D) g.create();
        s.translate(x, y);
        s.rotate(-0.2);
        s.scale(size, size);
        Art.fade(s, Math.min(0.94, t));
        Art.fill(s, new Color(250, 236, 206, 235), Art.round(-92, -34, 184, 68, 12));
        Art.outline(s, STAMP, 4.5, Art.round(-92, -34, 184, 68, 12));
        Art.outline(s, STAMP, 1.6, Art.round(-85, -27, 170, 54, 8));
        Art.text(s, "ROBBED", -25, 9, Art.display(24), STAMP, CENTER);
        Art.fill(s, STAMP, Art.oval(60, 0, 21, 21));
        Art.text(s, rank, 60, 11, Art.display(30), new Color(255, 240, 214), CENTER);
        s.dispose();
    }

    /** Everything on the file that stays still. */
    private static void paper(Graphics2D g, LevelDefinition level, PlayerProfile.Record record, boolean open) {
        // Folder behind, sheet in front.
        Art.fill(g, new Color(0, 0, 0, 120), Art.round(6, 12, FILE_W, FILE_H, 18));
        Art.vertical(g, new Color(196, 148, 88), new Color(150, 104, 60), 0, FILE_H, Art.round(0, 0, FILE_W, FILE_H, 16));
        Art.fill(g, new Color(214, 168, 104), Art.poly(26, 0, 44, -8, 236, -8, 254, 0, 254, 40, 26, 40));
        Art.vertical(g, new Color(252, 240, 212), new Color(234, 214, 176), 18, FILE_H - 100, Art.round(16, 20, FILE_W - 32, FILE_H - 36, 8));
        for (int i = 0; i < 260; i++) {
            Art.fill(g, new Color(140, 96, 52, 26), Art.oval(20 + Art.hash(i, 1, 2) * (FILE_W - 40), 24 + Art.hash(i, 2, 2) * (FILE_H - 44), 1 + Art.hash(i, 3, 2) * 2, 1.2));
        }
        Art.outline(g, new Color(160, 110, 60, 46), 7, Art.oval(FILE_W - 92, 870, 52, 50));
        Art.outline(g, new Color(160, 110, 60, 26), 2, Art.oval(FILE_W - 90, 872, 45, 43));

        Art.text(g, String.format("CASE FILE No. %02d", level.id), 44, 52, Art.bold(17), STAMP, LEFT);
        Art.text(g, "HEAT", FILE_W - 190, 52, Art.bold(15), FADED, RIGHT);
        for (int i = 0; i < 5; i++) Art.icon(g, Art.Icon.FLAME, FILE_W - 168 + i * 30, 44, 26, i < level.heat ? null : new Color(206, 184, 146));
        Art.text(g, level.name, 42, 100, Art.display(43), INK, LEFT);
        Art.line(g, new Color(160, 110, 60, 120), 1.6, 44, 114, FILE_W - 44, 114);

        // Photo frame.
        Art.fill(g, new Color(70, 40, 20, 70), Art.round(30, 136, FILE_W - 54, PHOTO_H + 16, 4));
        Art.fill(g, new Color(255, 252, 244), Art.round(26, 130, FILE_W - 52, PHOTO_H + 16, 4));
        Art.fill(g, new Color(14, 15, 32), Art.round(34, 138, FILE_W - 68, PHOTO_H, 0));
        if (!open) {
            for (int i = 0; i < 9; i++) Art.fill(g, new Color(255, 255, 255, 8), Art.poly(34 + i * 64, 138, 60 + i * 64, 138, 34 + i * 64, 138 + PHOTO_H));
            Art.icon(g, Art.Icon.LOCK, FILE_W / 2, 250, 84, new Color(120, 126, 180));
            Art.text(g, "NOBODY HAS SEEN INSIDE. YET.", FILE_W / 2, 342, Art.bold(19), new Color(170, 176, 220), CENTER);
            redacted(g);
            Graphics2D s = (Graphics2D) g.create();
            s.translate(FILE_W / 2, 650);
            s.rotate(-0.1);
            Art.outline(s, STAMP, 5, Art.round(-200, -50, 400, 100, 12));
            Art.text(s, "CLASSIFIED", 0, 8, Art.display(50), STAMP, CENTER);
            Art.text(s, "Finish heist " + (level.id - 1) + " to open this file", 0, 35, Art.bold(17), STAMP, CENTER);
            s.dispose();
            return;
        }

        double size = level.briefing.length() > 135 ? 17 : 19;
        double ty = 458;
        for (String line : Art.wrap(g, level.briefing, Art.hand(size), FILE_W - 96)) {
            Art.text(g, line, 48, ty, Art.hand(size), new Color(44, 46, 96), LEFT);
            ty += size * 1.56;
        }
        Art.text(g, "ON DUTY TONIGHT", 46, 580, Art.bold(16), FADED, LEFT);
        Art.line(g, new Color(160, 110, 60, 110), 1.4, 190, 575, FILE_W - 44, 575);

        // Objectives.
        String[] names = {"Escape with the gold", "Recover the ledger page", "Never be seen"};
        boolean[] done = {record.escaped, record.ledger, record.ghost};
        for (int i = 0; i < 3; i++) {
            double oy = 752 + i * 34;
            Art.icon(g, Art.Icon.STAR, 58, oy - 7, 28, done[i] ? null : new Color(200, 174, 132));
            Art.text(g, names[i], 82, oy, Art.bold(19), done[i] ? INK : FADED, LEFT);
            if (done[i]) Art.line(g, new Color(60, 130, 80), 3, 80, oy - 6, 84 + g.getFontMetrics().getStringBounds(names[i], g).getWidth(), oy - 8);
        }
        String[][] facts = {{"PAR", String.valueOf(level.par)}, {"BEST", record.escaped ? String.valueOf(record.bestTurns) : "-"}, {"RANK", record.escaped ? record.rank : "-"}};
        for (int i = 0; i < 3; i++) {
            double fx = 46 + i * 92;
            Art.outline(g, new Color(160, 110, 60, 150), 1.6, Art.round(fx, 840, 82, 58, 6));
            Art.text(g, facts[i][0], fx + 41, 857, Art.bold(13), FADED, CENTER);
            Art.text(g, facts[i][1], fx + 41, 886, Art.display(26), INK, CENTER);
        }

        // The dare, on a pinned note.
        Graphics2D n = (Graphics2D) g.create();
        n.translate(FILE_W - 148, 812);
        n.rotate(0.045);
        Art.fill(n, new Color(70, 30, 20, 70), Art.round(-110, -78, 226, 170, 3));
        Art.vertical(n, new Color(255, 214, 104), new Color(248, 186, 78), -84, 86, Art.round(-114, -84, 226, 170, 3));
        Art.fill(n, new Color(120, 16, 30), Art.oval(1, -79, 9, 9));
        Art.fill(n, new Color(226, 50, 66), Art.oval(0, -81, 8, 8));
        Art.fill(n, new Color(255, 190, 190), Art.oval(-2.6, -84, 2.4, 2.4));
        Art.text(n, "THE MAGPIE DARES YOU", 0, -50, Art.bold(14), new Color(150, 60, 20), CENTER);
        Art.text(n, level.dare.title, 0, -22, Art.display(21), INK, CENTER);
        double dy = 4;
        for (String line : Art.wrap(n, level.dare.description, Art.hand(14), 200)) {
            Art.text(n, line, 0, dy, Art.hand(14), new Color(70, 44, 26), CENTER);
            dy += 22;
        }
        if (record.dare) CityMap.seal(n, 84, 60, 24);
        else Art.text(n, "+" + game.HeistReport.DARE_BONUS + " gold", 0, 72, Art.bold(19), new Color(150, 60, 20), CENTER);
        n.dispose();
    }

    private static void redacted(Graphics2D g) {
        double[] lengths = {480, 430, 500, 300};
        for (int i = 0; i < lengths.length; i++) {
            Art.fill(g, new Color(28, 22, 26), Art.round(46, 442 + i * 30, lengths[i], 18, 3));
        }
    }

    // ---- who is on duty -------------------------------------------------

    private static final class Extra {
        final String name;
        final int count;
        final Performer performer;

        Extra(String name, int count, Performer performer) {
            this.name = name;
            this.count = count;
            this.performer = performer;
        }
    }

    private interface Performer { void draw(Graphics2D g, double time); }

    /** Every kind of enemy in the level, acting out what it does. */
    private static void parade(Graphics2D g, LevelDefinition level, double time, double w) {
        List<Extra> extras = new ArrayList<>();
        for (GuardType type : GuardType.values()) {
            int count = 0;
            for (Guard guard : level.guards) if (guard.getType() == type) count++;
            if (count == 0) continue;
            extras.add(new Extra(type.name(), count, (p, t) -> {
                double beat = t % 6;
                boolean walks = type != GuardType.SENTRY && beat < 3.6;
                Direction d = type == GuardType.SENTRY ? (beat < 2 ? Direction.LEFT : beat < 4 ? Direction.DOWN : Direction.RIGHT)
                        : beat < 1.8 ? Direction.RIGHT : beat < 3.6 ? Direction.LEFT : Direction.DOWN;
                double x = type == GuardType.SENTRY ? 0 : beat < 1.8 ? -14 + beat * 15 : beat < 3.6 ? 13 - (beat - 1.8) * 15 : -14;
                ActorArt.guard(p, type, x, 0, d, walks ? t * 9 : 0, t, false);
            }));
        }
        if (!level.cameras.isEmpty()) {
            extras.add(new Extra("CAMERA", level.cameras.size(), (p, t) -> {
                double a = Math.PI / 2 + Math.sin(t * 0.9) * 0.7;
                Art.fill(p, Art.alpha(Art.VIOLET, 0.3), Art.poly(0, -48, Math.cos(a - 0.35) * 62, -48 + Math.sin(a - 0.35) * 62, Math.cos(a + 0.35) * 62, -48 + Math.sin(a + 0.35) * 62));
                ActorArt.camera(p, 0, -48, a, t, false);
            }));
        }
        if (!level.lasers.isEmpty()) {
            extras.add(new Extra("TRIPWIRE", level.lasers.size(), (p, t) -> {
                boolean on = t % 2.4 < 1.5;
                for (int i = 0; i < 3; i++) {
                    Art.line(p, Art.alpha(Art.RED, on ? 0.3 : 0.06), 9, -26, -54 + i * 18, 26, -54 + i * 18);
                    Art.line(p, Art.alpha(Art.RED, on ? 1 : 0.2), 2.6, -26, -54 + i * 18, 26, -54 + i * 18);
                }
                for (int side = -1; side <= 1; side += 2) Art.vertical(p, new Color(190, 196, 224), new Color(90, 96, 130), -62, -8, Art.round(side * 30 - 4, -62, 8, 56, 4));
            }));
        }
        if (!level.rivals.isEmpty()) {
            extras.add(new Extra("THE MAGPIE", level.rivals.size(), (p, t) -> {
                double beat = t % 5;
                ActorArt.rival(p, beat < 2.5 ? -16 + beat * 12 : 14 - (beat - 2.5) * 12, 0, beat < 2.5 ? Direction.RIGHT : Direction.LEFT, t * 8, t, 80);
            }));
        }
        Art.vertical(g, new Color(34, 34, 70), new Color(16, 16, 38), 0, 124, Art.round(0, 0, w, 124, 12));
        Art.fill(g, new Color(52, 50, 92), Art.round(0, 86, w, 38, 12));
        double each = w / extras.size();
        for (int i = 0; i < extras.size(); i++) {
            Extra extra = extras.get(i);
            double x = each * (i + 0.5);
            Art.fill(g, new Color(255, 236, 180, 26), Art.poly(x - 12, 0, x + 12, 0, x + 48, 92, x - 48, 92));
            Graphics2D p = (Graphics2D) g.create();
            p.translate(x, 92);
            extra.performer.draw(p, time + i * 1.3);
            p.dispose();
            String label = extra.count == 1 ? extra.name : extra.count + " " + (extra.name.equals("WATCHMAN") ? "WATCHMEN"
                    : extra.name.equals("SENTRY") ? "SENTRIES" : extra.name + "S");
            Art.text(g, label, x, 114, Art.bold(14), new Color(236, 226, 206), CENTER);
        }
    }
}
