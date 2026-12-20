package gui;

import audio.Audio;
import audio.Sound;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

/** One full-window view. Coordinates are virtual units: at least 1600 by 1080, whatever the window size. */
abstract class Screen {
    /** A modal panel with a title, text and stacked buttons. */
    static final class Overlay {
        final String title;
        final String text;
        final Color color;
        final List<Button> buttons = new ArrayList<>();
        double age;

        Overlay(String title, String text, Color color, Button... buttons) {
            this.title = title;
            this.text = text;
            this.color = color;
            for (Button button : buttons) this.buttons.add(button);
        }
    }

    final GameCanvas canvas;
    final List<Button> buttons = new ArrayList<>();
    Overlay overlay;
    double time;
    private int focus = -1;

    Screen(GameCanvas canvas) { this.canvas = canvas; }

    abstract void paint(Graphics2D g, double w, double h);

    /** Escape, or closing a child screen. */
    void back() { }
    void update(double dt) { }
    void keyDown(int code) { navigate(code); }
    void keyUp(int code) { }
    void moved(double x, double y) { }
    void clicked(double x, double y) { }
    void dragged(double x, double y) { }
    /** This screen has just become the current one. */
    void enter() { }
    /** The window is closing or losing this screen. */
    void leave() { }

    final List<Button> activeButtons() { return overlay == null ? buttons : overlay.buttons; }

    final void show(Overlay next) {
        overlay = next;
        focus = next == null ? -1 : 0;
    }

    final void setFocus(int index) { focus = index; }

    final void tick(double dt) {
        time += dt;
        if (overlay != null) overlay.age += dt;
        update(dt);
        List<Button> active = activeButtons();
        for (int i = 0; i < active.size(); i++) active.get(i).update(dt, i == focus);
    }

    final void draw(Graphics2D g, double w, double h) {
        paint(g, w, h);
        if (overlay != null) drawOverlay(g, w, h);
    }

    final boolean hover(double x, double y) {
        List<Button> active = activeButtons();
        for (int i = 0; i < active.size(); i++) {
            if (active.get(i).contains(x, y)) {
                if (focus != i && active.get(i).enabled) Audio.play(Sound.HOVER);
                focus = i;
                return active.get(i).enabled;
            }
        }
        return false;
    }

    final boolean press(double x, double y) {
        for (Button button : new ArrayList<>(activeButtons())) {
            if (!button.contains(x, y)) continue;
            activate(button);
            return true;
        }
        return overlay != null;
    }

    final void navigate(int code) {
        List<Button> active = activeButtons();
        if (code == KeyEvent.VK_ESCAPE) {
            back();
            return;
        }
        if (active.isEmpty()) return;
        boolean next = code == KeyEvent.VK_DOWN || code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_S || code == KeyEvent.VK_D || code == KeyEvent.VK_TAB;
        boolean previous = code == KeyEvent.VK_UP || code == KeyEvent.VK_LEFT || code == KeyEvent.VK_W || code == KeyEvent.VK_A;
        if (next || previous) {
            int size = active.size();
            int at = focus < 0 ? (next ? -1 : size) : focus;
            for (int i = 0; i < size; i++) {
                at = Math.floorMod(at + (next ? 1 : -1), size);
                if (active.get(at).enabled) break;
            }
            if (focus != at) Audio.play(Sound.HOVER);
            focus = at;
        } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
            if (focus >= 0 && focus < active.size()) activate(active.get(focus));
        }
    }

    private static void activate(Button button) {
        Audio.play(button.enabled ? Sound.CLICK : Sound.DENIED);
        if (button.enabled) button.action.run();
    }

    private void drawOverlay(Graphics2D g, double w, double h) {
        double in = Art.easeOut(overlay.age / 0.22);
        Art.veil(g, w, h, new Color(4, 5, 14, (int) (190 * in)));
        List<String> lines = overlay.text.isEmpty() ? new ArrayList<>() : Art.wrap(g, overlay.text, Art.body(21), 440);
        double height = 150 + lines.size() * 30 + overlay.buttons.size() * 68;
        double x = w / 2 - 270;
        double y = h / 2 - height / 2 + (1 - in) * 30;
        Art.panel(g, x, y, 540, height, Art.alpha(overlay.color, 0.7));
        Art.shadowText(g, overlay.title, w / 2, y + 68, Art.display(36), overlay.color, Art.Align.CENTER);
        double ty = y + 110;
        for (String line : lines) {
            Art.text(g, line, w / 2, ty, Art.body(21), Art.MUTED, Art.Align.CENTER);
            ty += 30;
        }
        ty += 4;
        for (Button button : overlay.buttons) {
            button.at(w / 2 - 190, ty, 380, 52).draw(g);
            ty += 68;
        }
    }
}
