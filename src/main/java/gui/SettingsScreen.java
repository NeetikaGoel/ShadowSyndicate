package gui;

import static gui.Art.Align.CENTER;
import static gui.Art.Align.LEFT;

import audio.Audio;
import audio.Sound;
import game.PlayerProfile;
import java.awt.Color;
import java.awt.Graphics2D;
import util.SaveFiles;

final class SettingsScreen extends Screen {
    private static final int VOLUMES = 2;
    private static final double ROW = 98;
    private static final String[][] ROWS = {
        {"Music", "It changes when the guards are after you."},
        {"Sound effects", "Steps, coins, alarms and buttons."},
        {"Screen shake", "Jolt the view on alarms and takedowns."},
        {"Always show next turn", "Keep the Tab preview on all the time."},
        {"Full screen", "Also F11."},
        {"Campaign progress", "Cannot be undone."}
    };
    private static final double BAR = 230;
    private final Screen parent;
    private double barX;

    SettingsScreen(GameCanvas canvas, Screen parent) {
        super(canvas);
        this.parent = parent;
        rebuild();
        setFocus(0);
    }

    private void rebuild() {
        PlayerProfile p = canvas.profile;
        buttons.clear();
        for (int i = 0; i < VOLUMES; i++) {
            int row = i;
            buttons.add(new Button("-", () -> setVolume(row, volume(row) - 10)));
            buttons.add(new Button("+", () -> setVolume(row, volume(row) + 10)));
        }
        buttons.add(toggle(p.screenShake, () -> p.screenShake = !p.screenShake));
        buttons.add(toggle(p.foresight, () -> p.foresight = !p.foresight));
        buttons.add(toggle(p.fullscreen, () -> {
            if (canvas.window != null) canvas.window.toggleFullscreen();
        }));
        buttons.add(new Button("ERASE PROGRESS", this::askErase).style(Button.Style.DANGER));
        buttons.add(new Button("DONE", this::back).style(Button.Style.PRIMARY));
    }

    private int volume(int row) { return row == 0 ? canvas.profile.musicVolume : canvas.profile.effectsVolume; }

    private void setVolume(int row, int value) {
        int next = Math.max(0, Math.min(100, value));
        if (next == volume(row)) return;
        if (row == 0) canvas.profile.musicVolume = next;
        else canvas.profile.effectsVolume = next;
        canvas.applyVolume();
        canvas.saveProfile();
    }

    /** Click or drag on a volume bar. */
    @Override
    void clicked(double x, double y) {
        for (int row = 0; row < VOLUMES; row++) {
            double top = 222 + row * ROW + 14;
            if (y < top || y > top + 52 || x < barX - 12 || x > barX + BAR + 12) continue;
            setVolume(row, (int) Math.round((x - barX) / BAR * 10) * 10);
            if (row == 1) Audio.play(Sound.GOLD);
        }
    }

    @Override
    void dragged(double x, double y) { clicked(x, y); }

    private Button toggle(boolean on, Runnable change) {
        return new Button(on ? "ON" : "OFF", () -> {
            change.run();
            canvas.saveProfile();
            rebuild();
        }).style(on ? Button.Style.PRIMARY : Button.Style.NORMAL);
    }

    private void askErase() {
        show(new Overlay("ERASE EVERYTHING?", "Stars, gold, upgrades and the heist in progress will be gone for good.", Art.RED,
                new Button("ERASE PROGRESS", () -> {
                    canvas.profile.resetCampaign();
                    canvas.saveProfile();
                    SaveFiles.clearHeist();
                    show(null);
                    canvas.go(new TitleScreen(canvas));
                }).style(Button.Style.DANGER),
                new Button("KEEP IT", () -> show(null))));
        setFocus(1);
    }

    @Override
    void back() {
        if (overlay != null) show(null);
        else canvas.go(parent);
    }

    @Override
    void paint(Graphics2D g, double w, double h) {
        Skyline.paint(g, w, h, time, 0.72, false);
        Art.goldText(g, "Settings", w / 2, 130, 68, CENTER);
        double x = w / 2 - 430;
        Art.panel(g, x, 190, 860, 30 + ROWS.length * ROW);
        barX = x + 816 - 52 - 22 - BAR;
        for (int i = 0; i < ROWS.length; i++) {
            double y = 222 + i * ROW;
            Art.shadowText(g, ROWS[i][0], x + 44, y + 34, Art.bold(26), Art.TEXT, LEFT);
            Art.text(g, ROWS[i][1], x + 44, y + 62, Art.body(19), Art.MUTED, LEFT);
            if (i < ROWS.length - 1) Art.line(g, Art.LINE, 1.2, x + 44, y + 84, x + 816, y + 84);
            if (i < VOLUMES) {
                drawVolume(g, barX, y + 14, volume(i));
                buttons.get(i * 2).at(barX - 74, y + 14, 52, 48).draw(g);
                buttons.get(i * 2 + 1).at(x + 816 - 52, y + 14, 52, 48).draw(g);
            } else {
                double bw = i == ROWS.length - 1 ? 250 : 130;
                buttons.get(VOLUMES + i).at(x + 816 - bw, y + 14, bw, 48).draw(g);
            }
        }
        buttons.get(buttons.size() - 1).at(w / 2 - 150, 262 + ROWS.length * ROW, 300, 58).draw(g);
    }

    private static void drawVolume(Graphics2D g, double x, double y, int volume) {
        for (int i = 0; i < 10; i++) {
            double height = 14 + i * 3;
            Art.fill(g, i * 10 < volume ? Art.GOLD : new Color(48, 52, 84), Art.round(x + i * BAR / 10 + 2, y + 45 - height, BAR / 10 - 5, height, 6));
        }
    }
}
