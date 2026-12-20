package gui;

import audio.Audio;
import game.GameState;
import game.PlayerProfile;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import util.SaveFiles;

/** Runs the frame loop, scales virtual units to the window, and routes input to the current screen. */
final class GameCanvas extends JComponent {
    private static final double FADE = 0.2;

    final PlayerProfile profile;
    final GameWindow window;
    private final Set<Integer> held = new HashSet<>();
    private Screen screen;
    private Screen pending;
    private double fade;
    private double scale = 1;
    private long lastFrame;

    GameCanvas(GameWindow window, PlayerProfile profile) {
        this.window = window;
        this.profile = profile;
        Reel.background = window != null;
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        setOpaque(true);
        listen();
    }

    void start() {
        lastFrame = System.nanoTime();
        new Timer(8, e -> frame()).start();
        requestFocusInWindow();
    }

    private void frame() {
        long now = System.nanoTime();
        double dt = (now - lastFrame) / 1e9;
        // Swing timers can fire in bursts; hold to about 60 frames a second.
        if (dt < 0.0145) return;
        lastFrame = now;
        step(Math.min(dt, 0.05));
        repaint();
        Toolkit.getDefaultToolkit().sync();
    }

    void step(double dt) {
        if (pending != null) {
            fade += dt / FADE;
            if (fade >= 1) {
                if (screen != null) screen.leave();
                screen = pending;
                pending = null;
                held.clear();
                screen.enter();
            }
        } else {
            fade = Math.max(0, fade - dt / FADE);
        }
        if (screen != null) screen.tick(dt);
    }

    /** Fades to another screen. */
    void go(Screen next) {
        if (pending != null) return;
        if (screen == null) {
            screen = next;
            screen.enter();
        } else {
            pending = next;
        }
    }

    Screen current() { return screen; }
    boolean isHeld(int code) { return held.contains(code); }
    void saveProfile() { SaveFiles.saveProfile(profile); }
    void applyVolume() { Audio.volume(profile.musicVolume, profile.effectsVolume); }

    /** Opens the campaign at a heist in progress or a fresh one. */
    void play(GameState state) { go(new PlayScreen(this, state)); }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        render(g, getWidth(), getHeight());
        g.dispose();
    }

    void render(Graphics2D g, int width, int height) {
        Art.quality(g);
        g.setColor(Art.INK);
        g.fillRect(0, 0, width, height);
        if (screen == null || width < 10 || height < 10) return;
        scale = Math.min(width / 1600.0, height / 1080.0);
        double w = width / scale;
        double h = height / scale;
        g.scale(scale, scale);
        screen.draw(g, w, h);
        if (fade > 0) Art.veil(g, w, h, new Color(5, 5, 14, (int) (255 * Math.min(1, fade))));
    }

    private void listen() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_F11) {
                    window.toggleFullscreen();
                    return;
                }
                if (held.add(e.getKeyCode()) && screen != null && pending == null) screen.keyDown(e.getKeyCode());
            }

            @Override
            public void keyReleased(KeyEvent e) {
                held.remove(e.getKeyCode());
                if (screen != null) screen.keyUp(e.getKeyCode());
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                for (int code : new HashSet<>(held)) if (screen != null) screen.keyUp(code);
                held.clear();
            }
        });
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (screen == null) return;
                boolean hand = screen.hover(e.getX() / scale, e.getY() / scale);
                setCursor(Cursor.getPredefinedCursor(hand ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                screen.moved(e.getX() / scale, e.getY() / scale);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (screen != null && screen.overlay == null) screen.dragged(e.getX() / scale, e.getY() / scale);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (screen == null || pending != null || !SwingUtilities.isLeftMouseButton(e)) return;
                double x = e.getX() / scale;
                double y = e.getY() / scale;
                if (!screen.press(x, y)) screen.clicked(x, y);
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }
}
