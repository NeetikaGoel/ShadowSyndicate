package gui;

import game.GameInitializer;
import game.GameState;
import game.HeistReport;
import game.LevelManager;
import game.PlayerProfile;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Renders every screen to PNG without opening a window: gui.Screenshots folder [width height] */
public final class Screenshots {
    private static File folder;
    private static int width = 1600;
    private static int height = 900;

    public static void main(String[] args) throws Exception {
        folder = new File(args[0]);
        folder.mkdirs();
        if (args.length > 2) {
            width = Integer.parseInt(args[1]);
            height = Integer.parseInt(args[2]);
        }
        PlayerProfile profile = new PlayerProfile();
        for (int id = 1; id <= 6; id++) {
            GameState won = GameInitializer.initializeGame(id);
            won.getPlayer().setGold(won.getInitialLevelGold());
            won.setLedgerFound(id != 4);
            if (id == 3) won.addSpotted();
            won.setTurn(LevelManager.get(id).par - 4);
            profile.complete(new HeistReport(won));
        }
        GameCanvas canvas = new GameCanvas(null, profile);
        shoot(canvas, new TitleScreen(canvas), "title", 2);
        CampaignScreen map = new CampaignScreen(canvas, 7);
        Thread.sleep(2500);
        shoot(canvas, map, "map", 1);
        shoot(canvas, new MarketScreen(canvas), "market", 1);
        for (int i = 0; i < 6; i++) {
            GuideScreen guide = new GuideScreen(canvas, map);
            guide.open(i);
            shoot(canvas, guide, "guide" + (i + 1), 1.3);
        }
        shoot(canvas, new SettingsScreen(canvas, map), "settings", 1);
        shoot(canvas, new EndingScreen(canvas), "ending", 4);
        for (int id : new int[]{3, 5, 9}) {
            shoot(canvas, new PlayScreen(canvas, GameInitializer.initializeGame(id, profile)), "briefing" + id, 4);
        }
        for (int id = 1; id <= LevelManager.count(); id++) {
            PlayScreen play = new PlayScreen(canvas, GameInitializer.initializeGame(id, profile));
            play.skipBriefing();
            shoot(canvas, play, "play" + id, 1);
        }
        // A perfect run on a fresh save.
        GameCanvas fresh = new GameCanvas(null, new PlayerProfile());
        replay(fresh, 7, "DDDDDDRRDDDDLLUURWWWRRRDDRRRRRRUWULUULUUDDRRUURRUURRUURRRDDDDDLDDLLDRRDDRRUURRUDDD", "win", 4);
        replay(canvas, 2, "DDRDLDDDDUURRRDDRRR", "mid", 0.3);
        PlayScreen risky = replay(canvas, 1, "RRRDDDRDRRUURDRUUUWW", "spotted", 0.1);
        for (int i = 0; i < 20 && !risky.isCaught(); i++) {
            risky.perform('W');
            for (int k = 0; k < 12 && !risky.isCaught(); k++) canvas.step(0.016);
        }
        if (!risky.isCaught()) throw new IllegalStateException("The guard never caught the player");
        for (int i = 0; i < 22; i++) canvas.step(0.016);
        save(canvas, "caught");
        System.exit(0);
    }

    private static PlayScreen replay(GameCanvas canvas, int level, String moves, String name, double seconds) throws Exception {
        PlayScreen play = new PlayScreen(canvas, GameInitializer.initializeGame(level));
        play.skipBriefing();
        canvas.go(play);
        while (canvas.current() != play) canvas.step(0.1);
        for (char move : moves.toCharArray()) {
            play.perform(move);
            for (int i = 0; i < 12; i++) canvas.step(0.016);
        }
        for (double t = 0; t < seconds; t += 0.016) canvas.step(0.016);
        save(canvas, name);
        return play;
    }

    private static void shoot(GameCanvas canvas, Screen screen, String name, double seconds) throws Exception {
        canvas.go(screen);
        for (double t = 0; t < seconds + 0.5; t += 0.016) canvas.step(0.016);
        save(canvas, name);
    }

    private static void save(GameCanvas canvas, String name) throws Exception {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        canvas.render(g, width, height);
        g.dispose();
        ImageIO.write(image, "png", new File(folder, name + ".png"));
    }
}
