package gui;

import static gui.Art.Align.CENTER;
import static gui.Art.Align.LEFT;
import static gui.Art.Align.RIGHT;

import audio.Audio;
import audio.Track;
import game.GameInitializer;
import game.LevelManager;
import game.PlayerProfile;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import world.LevelDefinition;

/** Level select: a route through the city, with a live preview of the chosen level. */
final class CampaignScreen extends Screen {
    private static final double[][] NODES = {
        {0.07, 0.80}, {0.25, 0.86}, {0.43, 0.76}, {0.30, 0.60}, {0.09, 0.52},
        {0.24, 0.36}, {0.46, 0.46}, {0.64, 0.60}, {0.76, 0.40}, {0.62, 0.21}
    };
    private static final int PREVIEW_W = 1040;
    private static final int PREVIEW_H = 600;
    private static final Map<Integer, BufferedImage> PREVIEWS = new ConcurrentHashMap<>();
    private static final ExecutorService PAINTER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "previews");
        thread.setDaemon(true);
        return thread;
    });

    private final int unlocked;
    private final Button play;
    private int selected;
    private double selectedAge;
    private double width = 1920;
    private double height = 1080;

    CampaignScreen(GameCanvas canvas, int select) {
        super(canvas);
        unlocked = canvas.profile.unlockedLevel();
        selected = Math.min(select, unlocked);
        play = new Button("START HEIST", this::start).style(Button.Style.PRIMARY);
        buttons.add(play);
        buttons.add(new Button("BLACK MARKET", () -> canvas.go(new MarketScreen(canvas))));
        buttons.add(new Button("BACK", this::back).style(Button.Style.QUIET));
        setFocus(0);
        preview(selected);
        if (selected < LevelManager.count()) preview(selected + 1);
    }

    private static void preview(int id) {
        if (!PREVIEWS.containsKey(id)) PAINTER.execute(() -> PREVIEWS.computeIfAbsent(id, k -> WorldView.thumbnail(k, PREVIEW_W, PREVIEW_H)));
    }

    private void start() {
        if (selected <= unlocked) canvas.play(GameInitializer.initializeGame(selected, canvas.profile));
    }

    private void select(int id) {
        if (id < 1 || id > LevelManager.count() || id == selected) return;
        selected = id;
        selectedAge = 0;
        play.enabled = id <= unlocked;
        preview(id);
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
    void clicked(double x, double y) {
        for (int i = 0; i < NODES.length; i++) {
            if (Math.hypot(x - nodeX(i), y - nodeY(i)) > 48) continue;
            if (selected == i + 1) start();
            else select(i + 1);
        }
    }

    @Override
    void update(double dt) { selectedAge += dt; }

    private double mapWidth() { return width - 690; }
    private double nodeX(int i) { return 60 + NODES[i][0] * (mapWidth() - 40); }
    private double nodeY(int i) { return 110 + NODES[i][1] * (height - 200); }

    @Override
    void paint(Graphics2D g, double w, double h) {
        width = w;
        height = h;
        Skyline.paint(g, w, h, time, 0.42, false);
        Art.goldText(g, "The City", 54, 92, 64, LEFT);
        Art.icon(g, Art.Icon.STAR, 382, 68, 34);
        Art.shadowText(g, canvas.profile.totalStars() + " / 30", 408, 78, Art.bold(26), Art.TEXT, LEFT);
        Art.icon(g, Art.Icon.PAGE, 530, 68, 34);
        Art.shadowText(g, canvas.profile.ledgerPages() + " / 10", 556, 78, Art.bold(26), Art.TEXT, LEFT);
        Art.icon(g, Art.Icon.COINS, 672, 68, 34);
        Art.shadowText(g, String.valueOf(canvas.profile.getBank()), 698, 78, Art.bold(26), Art.TEXT, LEFT);

        for (int i = 0; i + 1 < NODES.length; i++) {
            Path2D road = new Path2D.Double();
            road.moveTo(nodeX(i), nodeY(i));
            double bend = i % 2 == 0 ? 46 : -46;
            road.quadTo((nodeX(i) + nodeX(i + 1)) / 2 + bend, (nodeY(i) + nodeY(i + 1)) / 2 + bend, nodeX(i + 1), nodeY(i + 1));
            boolean open = i + 2 <= unlocked;
            Art.outline(g, new Color(0, 0, 0, 120), 13, road);
            g.setStroke(new BasicStroke(open ? 5 : 4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 4, new float[]{3, 15}, (float) (open ? 18 - time * 14 % 18 : 0)));
            g.setColor(open ? Art.GOLD : new Color(96, 100, 150));
            g.draw(road);
        }
        for (int i = 0; i < NODES.length; i++) node(g, i);
        details(g, w - 620, 34, 586, h - 68);
        buttons.get(1).at(54, h - 80, 250, 50).draw(g);
        buttons.get(2).at(320, h - 80, 150, 50).draw(g);
    }

    private void node(Graphics2D g, int i) {
        int id = i + 1;
        double x = nodeX(i);
        double y = nodeY(i);
        boolean open = id <= unlocked;
        boolean chosen = id == selected;
        PlayerProfile.Record record = canvas.profile.record(id);
        TileArt.Look look = TileArt.look(LevelManager.get(id).theme);
        if (chosen) {
            Art.glow(g, x, y, 110, look.light, 0.5);
            Art.outline(g, Art.TEXT, 3, Art.oval(x, y, 46 + 3 * Math.sin(time * 5), 46 + 3 * Math.sin(time * 5)));
        } else if (id == unlocked && !record.escaped) {
            double t = time % 1.6 / 1.6;
            Art.outline(g, Art.alpha(Art.GOLD, 1 - t), 3, Art.oval(x, y, 38 + 26 * t, 38 + 26 * t));
        }
        Art.fill(g, new Color(0, 0, 0, 150), Art.oval(x, y + 6, 38, 38));
        Art.vertical(g, open ? Art.mix(look.trim, Color.WHITE, 0.15) : new Color(58, 61, 96), open ? Art.shade(look.trim, 0.5) : new Color(34, 36, 62), y - 38, y + 38, Art.oval(x, y, 38, 38));
        Art.fill(g, open ? look.roof : new Color(26, 28, 50), Art.oval(x, y, 30, 30));
        if (open) Art.shadowText(g, String.valueOf(id), x, y + 13, Art.display(36), Art.TEXT, CENTER);
        else Art.icon(g, Art.Icon.LOCK, x, y, 30, new Color(110, 116, 160));
        if (record.escaped) {
            boolean[] stars = {record.escaped, record.ledger, record.ghost};
            for (int s = 0; s < 3; s++) Art.icon(g, Art.Icon.STAR, x + (s - 1) * 25, y + 52 - (s == 1 ? -5 : 0), 25, stars[s] ? null : new Color(50, 53, 86));
        }
    }

    private void details(Graphics2D g, double x, double y, double w, double h) {
        LevelDefinition level = LevelManager.get(selected);
        PlayerProfile.Record record = canvas.profile.record(selected);
        boolean open = selected <= unlocked;
        Art.panel(g, x, y, w, h, Art.alpha(Art.GOLD, 0.5));
        Art.text(g, "HEIST " + selected + " OF " + LevelManager.count(), x + 32, y + 48, Art.bold(19), Art.TEAL, LEFT);
        Art.goldText(g, level.name, x + 30, y + 98, 42, LEFT);

        double pw = w - 60;
        double ph = pw * PREVIEW_H / PREVIEW_W;
        double py = y + 122;
        Art.fill(g, new Color(6, 7, 18), Art.round(x + 30, py, pw, ph, 14));
        BufferedImage image = PREVIEWS.get(selected);
        if (image != null) {
            java.awt.Composite old = Art.fade(g, Math.min(1, selectedAge * 5) * (open ? 1 : 0.22));
            g.drawImage(image, (int) x + 30, (int) py, (int) pw, (int) ph, null);
            g.setComposite(old);
        }
        Art.outline(g, Art.alpha(Art.GOLD, 0.5), 1.6, Art.round(x + 30, py, pw, ph, 14));
        if (!open) {
            Art.icon(g, Art.Icon.LOCK, x + w / 2, py + ph / 2 - 14, 64, Art.GOLD);
            Art.shadowText(g, "Finish heist " + (selected - 1) + " to unlock", x + w / 2, py + ph / 2 + 56, Art.bold(21), Art.TEXT, CENTER);
        }

        double ty = py + ph + 42;
        ty = Art.paragraph(g, level.briefing, x + 32, ty, w - 64, Art.italic(21), Art.PAPER) + 14;
        String[][] facts = {
            {"GUARDS", String.valueOf(level.guards.size())},
            {"CAMERAS", String.valueOf(level.cameras.size())},
            {"LASERS", String.valueOf(level.lasers.size())},
            {"RIVALS", String.valueOf(level.rivals.size())}
        };
        for (int i = 0; i < 4; i++) {
            double fx = x + 30 + i * (w - 60 + 10) / 4;
            Art.fill(g, new Color(8, 9, 22, 170), Art.round(fx, ty, (w - 90) / 4, 62, 12));
            Art.text(g, facts[i][1], fx + (w - 90) / 8, ty + 31, Art.bold(26), Art.TEXT, CENTER);
            Art.text(g, facts[i][0], fx + (w - 90) / 8, ty + 52, Art.bold(13), Art.MUTED, CENTER);
        }
        ty += 102;
        String[] names = {"Escape with the gold", "Recover the ledger page", "Never be seen"};
        boolean[] done = {record.escaped, record.ledger, record.ghost};
        for (int i = 0; i < 3; i++) {
            Art.icon(g, Art.Icon.STAR, x + 46, ty - 7, 28, done[i] ? null : new Color(52, 55, 90));
            Art.text(g, names[i], x + 72, ty, Art.body(21), done[i] ? Art.TEXT : Art.MUTED, LEFT);
            ty += 35;
        }
        double ry = ty - 105;
        Art.text(g, "PAR", x + w - 130, ry, Art.bold(16), Art.MUTED, RIGHT);
        Art.text(g, level.par + " turns", x + w - 32, ry, Art.bold(19), Art.TEXT, RIGHT);
        Art.text(g, "BEST", x + w - 130, ry + 35, Art.bold(16), Art.MUTED, RIGHT);
        Art.text(g, record.escaped ? record.bestTurns + " turns" : "-", x + w - 32, ry + 35, Art.bold(19), Art.TEXT, RIGHT);
        Art.text(g, "RANK", x + w - 130, ry + 70, Art.bold(16), Art.MUTED, RIGHT);
        Art.text(g, record.escaped ? record.rank : "-", x + w - 32, ry + 70, Art.bold(22), Art.GOLD, RIGHT);
        play.at(x + 30, y + h - 88, w - 60, 60).draw(g);
    }
}
