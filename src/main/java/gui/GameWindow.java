package gui;

import audio.Audio;
import game.PlayerProfile;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import util.SaveFiles;

/** The desktop window. Everything inside it is drawn by GameCanvas. */
public final class GameWindow extends JFrame {
    private final GameCanvas canvas;
    private Rectangle windowed;

    public GameWindow() {
        super("Shadow Syndicate: Ledger of Gold");
        PlayerProfile profile = SaveFiles.loadProfile();
        canvas = new GameCanvas(this, profile);
        setContentPane(canvas);
        setIconImage(icon());
        setMinimumSize(new Dimension(960, 640));
        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1600, area.width * 94 / 100), Math.min(980, area.height * 96 / 100));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) { quit(); }
            @Override
            public void windowActivated(WindowEvent e) { Audio.focused(true); }
            @Override
            public void windowDeactivated(WindowEvent e) { Audio.focused(false); }
        });
        canvas.applyVolume();
        Audio.start();
        canvas.go(new TitleScreen(canvas));
        if (profile.fullscreen) setFullscreen(true);
        else setVisible(true);
        canvas.start();
    }

    void quit() {
        if (canvas.current() != null) canvas.current().leave();
        canvas.saveProfile();
        dispose();
        System.exit(0);
    }

    void toggleFullscreen() {
        setFullscreen(!canvas.profile.fullscreen);
        canvas.saveProfile();
    }

    /** Uses a borderless window, which keeps the desktop resolution and allows quick task switching. */
    private void setFullscreen(boolean on) {
        canvas.profile.fullscreen = on;
        if (on && windowed == null) windowed = getBounds();
        dispose();
        setUndecorated(on);
        if (on) {
            GraphicsDevice device = getGraphicsConfiguration() == null
                    ? GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice() : getGraphicsConfiguration().getDevice();
            setBounds(device.getDefaultConfiguration().getBounds());
        } else if (windowed != null) {
            setBounds(windowed);
            windowed = null;
        }
        setVisible(true);
        canvas.requestFocusInWindow();
    }

    private static BufferedImage icon() {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        Art.quality(g);
        Art.vertical(g, new java.awt.Color(52, 44, 104), Art.INK, 0, 64, Art.round(1, 1, 62, 62, 18));
        ActorArt.player(g, 32, 63, enums.Direction.DOWN, 0, 1, false);
        g.dispose();
        return image;
    }
}
