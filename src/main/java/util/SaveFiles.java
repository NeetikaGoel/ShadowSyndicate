package util;

import game.GameState;
import game.LevelManager;
import game.PlayerProfile;
import java.io.File;

/** Where progress lives: a folder in the user's home, or the one named by -Dshadow.home. */
public final class SaveFiles {
    private static final File FOLDER = new File(System.getProperty("shadow.home",
            System.getProperty("user.home") + File.separator + ".shadow-syndicate"));
    private static final File PROFILE = new File(FOLDER, "profile.json");
    private static final File HEIST = new File(FOLDER, "heist.json");

    private SaveFiles() { }

    public static PlayerProfile loadProfile() {
        PlayerProfile profile = JsonUtils.load(PROFILE, PlayerProfile.class);
        return profile == null ? new PlayerProfile() : profile.sanitize();
    }

    public static void saveProfile(PlayerProfile profile) { JsonUtils.save(profile, PROFILE); }

    public static void saveHeist(GameState state) { JsonUtils.save(state, HEIST); }

    /** The heist left in progress, or null when there is none or it no longer matches the level. */
    public static GameState loadHeist() {
        GameState state = JsonUtils.load(HEIST, GameState.class);
        if (state == null || state.isGameOver() || state.getGrid() == null || state.getPlayer() == null) return null;
        int id = state.getCurrentLevelId();
        boolean matches = id >= 1 && id <= LevelManager.count() && state.getGrid().getRows() == LevelManager.get(id).rows()
                && state.getGrid().getCols() == LevelManager.get(id).cols();
        return matches ? state : null;
    }

    public static void clearHeist() {
        if (HEIST.exists() && !HEIST.delete()) System.err.println("Could not remove " + HEIST);
    }
}
