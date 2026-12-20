package gui;

import static gui.Art.Align.CENTER;
import static gui.Art.Align.LEFT;

import game.PlayerProfile;
import java.awt.Graphics2D;
import util.SaveFiles;

final class SettingsScreen extends Screen {
    private static final String[][] ROWS = {
        {"Screen shake", "Jolt the view on alarms and takedowns."},
        {"Always show next turn", "Keep the Tab preview on all the time."},
        {"Full screen", "Also F11."},
        {"Campaign progress", "Cannot be undone."}
    };
    private final Screen parent;

    SettingsScreen(GameCanvas canvas, Screen parent) {
        super(canvas);
        this.parent = parent;
        rebuild();
        setFocus(0);
    }

    private void rebuild() {
        PlayerProfile p = canvas.profile;
        buttons.clear();
        buttons.add(toggle(p.screenShake, () -> p.screenShake = !p.screenShake));
        buttons.add(toggle(p.foresight, () -> p.foresight = !p.foresight));
        buttons.add(toggle(p.fullscreen, () -> {
            if (canvas.window != null) canvas.window.toggleFullscreen();
        }));
        buttons.add(new Button("ERASE PROGRESS", this::askErase).style(Button.Style.DANGER));
        buttons.add(new Button("DONE", this::back).style(Button.Style.PRIMARY));
    }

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
        Art.panel(g, x, 190, 860, 40 + ROWS.length * 106);
        for (int i = 0; i < ROWS.length; i++) {
            double y = 222 + i * 106;
            Art.shadowText(g, ROWS[i][0], x + 44, y + 34, Art.bold(26), Art.TEXT, LEFT);
            Art.text(g, ROWS[i][1], x + 44, y + 64, Art.body(19), Art.MUTED, LEFT);
            double bw = i == ROWS.length - 1 ? 250 : 130;
            buttons.get(i).at(x + 816 - bw, y + 14, bw, 52).draw(g);
            if (i < ROWS.length - 1) Art.line(g, Art.LINE, 1.2, x + 44, y + 92, x + 816, y + 92);
        }
        buttons.get(ROWS.length).at(w / 2 - 150, 280 + ROWS.length * 106, 300, 58).draw(g);
    }
}
