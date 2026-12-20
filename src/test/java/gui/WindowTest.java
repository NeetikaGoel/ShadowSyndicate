package gui;

import game.GameState;
import game.LevelManager;
import java.awt.AWTEvent;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import javax.swing.SwingUtilities;
import util.SaveFiles;

/** Opens the real window and plays with real key and mouse events. Run with -Dshadow.home set to a scratch folder. */
public final class WindowTest {
    private static GameWindow window;
    private static GameCanvas canvas;
    private static final AtomicReference<Throwable> FAILURE = new AtomicReference<>();

    public static void main(String[] args) throws Exception {
        if (System.getProperty("shadow.home") == null) throw new IllegalStateException("Set -Dshadow.home to protect the real save.");
        System.setProperty("shadow.mute", "true");
        Thread.setDefaultUncaughtExceptionHandler((thread, problem) -> FAILURE.compareAndSet(null, problem));
        SwingUtilities.invokeAndWait(() -> {
            window = new GameWindow();
            canvas = (GameCanvas) window.getContentPane();
        });
        pause(900);
        expect(TitleScreen.class, "title");

        tap(KeyEvent.VK_ENTER);
        pause(900);
        expect(CampaignScreen.class, "map");
        tap(KeyEvent.VK_ENTER);
        pause(900);
        expect(PlayScreen.class, "heist");
        tap(KeyEvent.VK_ENTER);
        pause(300);
        tap(KeyEvent.VK_H);
        pause(700);
        expect(GuideScreen.class, "guide from a heist");
        tap(KeyEvent.VK_H);
        pause(700);
        expect(PlayScreen.class, "back to the heist");
        tap(KeyEvent.VK_ESCAPE);
        pause(200);
        check(canvas.current().overlay != null, "escape pauses");
        tap(KeyEvent.VK_ESCAPE);
        pause(200);
        check(canvas.current().overlay == null, "escape resumes");

        for (char move : "RRRDDDRDRRUURDRDDRRRDRULLUUDDLLUUUUURRRRRDDRDDDD".toCharArray()) {
            tap(new int[]{KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT}["UDLR".indexOf(move)]);
            pause(170);
        }
        pause(800);
        check(canvas.profile.record(1).stars() == 3, "level 1 should be won with three stars, got " + canvas.profile.record(1).stars());
        System.out.println("  ok    level 1 won with real key presses, rank " + canvas.profile.record(1).rank);

        tap(KeyEvent.VK_ENTER);
        pause(900);
        tap(KeyEvent.VK_ENTER);
        pause(300);
        press(KeyEvent.VK_RIGHT);
        pause(1200);
        release(KeyEvent.VK_RIGHT);
        pause(300);
        tap(KeyEvent.VK_ESCAPE);
        pause(200);
        for (int i = 0; i < 4; i++) tap(KeyEvent.VK_DOWN);
        tap(KeyEvent.VK_ENTER);
        pause(900);
        expect(CampaignScreen.class, "save and leave");
        GameState saved = SaveFiles.loadHeist();
        check(saved != null && saved.getCurrentLevelId() == 2, "the heist should be saved");
        check(saved.getPlayer().getX() == 4, "holding a key should walk to the wall, column " + saved.getPlayer().getX());
        System.out.println("  ok    held key walks, heist saved at turn " + saved.getTurn());

        SwingUtilities.invokeAndWait(() -> canvas.go(new PlayScreen(canvas, SaveFiles.loadHeist())));
        pause(700);
        tap(KeyEvent.VK_ENTER);
        pause(200);
        click(canvas.getWidth() / 2, canvas.getHeight() / 2);
        pause(1500);

        SwingUtilities.invokeAndWait(() -> canvas.go(new SettingsScreen(canvas, new TitleScreen(canvas))));
        pause(700);
        tap(KeyEvent.VK_ENTER);
        check(canvas.profile.musicVolume == 50, "the first button should turn music down, got " + canvas.profile.musicVolume);
        double scale = canvas.getWidth() / Math.max(1600.0, canvas.getWidth() * 1080.0 / canvas.getHeight());
        int barY = (int) ((222 + 98 + 40) * scale);
        int barEnd = (int) (canvas.getWidth() / 2 + (430 - 44 - 52 - 22) * scale);
        click(barEnd, barY);
        pause(100);
        check(canvas.profile.effectsVolume == 100, "clicking the end of the bar should give full volume, got " + canvas.profile.effectsVolume);
        check(SaveFiles.loadProfile().effectsVolume == 100, "volume should be saved");
        System.out.println("  ok    volume by keyboard and mouse");
        tap(KeyEvent.VK_ESCAPE);
        pause(600);
        expect(TitleScreen.class, "settings closes");

        System.setProperty("shadow.unlock", "true");
        timing("title", () -> new TitleScreen(canvas));
        timing("map", () -> new CampaignScreen(canvas, 7));
        timing("market", () -> new MarketScreen(canvas));
        timing("briefing", () -> new PlayScreen(canvas, game.GameInitializer.initializeGame(3)));
        for (int id = 1; id <= LevelManager.count(); id += 3) timing(id);
        SwingUtilities.invokeAndWait(window::toggleFullscreen);
        pause(800);
        check(window.isUndecorated() && window.isVisible(), "full screen");
        timing(10);
        SwingUtilities.invokeAndWait(window::toggleFullscreen);
        pause(600);
        check(!window.isUndecorated(), "windowed again");
        check(FAILURE.get() == null, "uncaught: " + FAILURE.get());
        System.out.println("WINDOW TEST PASSED");
        System.exit(0);
    }

    private static void timing(int id) throws Exception {
        timing("level " + id, () -> {
            PlayScreen play = new PlayScreen(canvas, game.GameInitializer.initializeGame(id));
            play.skipBriefing();
            return play;
        });
    }

    private static void timing(String name, Supplier<Screen> maker) throws Exception {
        Screen[] shown = new Screen[1];
        SwingUtilities.invokeAndWait(() -> {
            shown[0] = maker.get();
            canvas.go(shown[0]);
        });
        pause(1400);
        SwingUtilities.invokeAndWait(() -> {
            long start = System.nanoTime();
            long worst = 0;
            for (int i = 0; i < 120; i++) {
                long before = System.nanoTime();
                shown[0].tick(0.016);
                canvas.paintImmediately(0, 0, canvas.getWidth(), canvas.getHeight());
                Toolkit.getDefaultToolkit().sync();
                worst = Math.max(worst, System.nanoTime() - before);
            }
            System.out.printf("  %s at %dx%d: %.1f ms per frame, worst %.1f%n", name, canvas.getWidth(), canvas.getHeight(),
                    (System.nanoTime() - start) / 120e6, worst / 1e6);
        });
    }

    private static void expect(Class<?> type, String what) {
        check(type.isInstance(canvas.current()), what + ": on " + canvas.current().getClass().getSimpleName());
        System.out.println("  ok    " + what);
    }

    private static void check(boolean condition, String message) {
        if (FAILURE.get() != null) FAILURE.get().printStackTrace();
        if (condition) return;
        System.out.println("  FAIL  " + message);
        System.exit(1);
    }

    private static void post(AWTEvent event) { Toolkit.getDefaultToolkit().getSystemEventQueue().postEvent(event); }

    private static void press(int code) { post(new KeyEvent(canvas, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, code, KeyEvent.CHAR_UNDEFINED)); }
    private static void release(int code) { post(new KeyEvent(canvas, KeyEvent.KEY_RELEASED, System.currentTimeMillis(), 0, code, KeyEvent.CHAR_UNDEFINED)); }

    private static void tap(int code) throws Exception {
        press(code);
        pause(25);
        release(code);
        pause(25);
    }

    private static void click(int x, int y) {
        for (int id : new int[]{MouseEvent.MOUSE_MOVED, MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
            post(new MouseEvent(canvas, id, System.currentTimeMillis(), 0, x, y, 1, false, id == MouseEvent.MOUSE_MOVED ? MouseEvent.NOBUTTON : MouseEvent.BUTTON1));
        }
    }

    private static void pause(int ms) throws Exception {
        Thread.sleep(ms);
        SwingUtilities.invokeAndWait(() -> { });
    }
}
