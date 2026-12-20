package game;

/** An optional challenge attached to a heist. Pays a bonus and earns a seal on the city map. */
public enum Dare {
    EVERY_COIN("Every Last Coin", "Leave with all the gold, not just the quota."),
    NO_REWIND("No Second Chances", "Finish without rewinding a single turn."),
    EMPTY_HANDS("Empty Hands", "Finish without using a gadget."),
    PICKPOCKET("Rob the Robber", "Take at least 50 gold back from the Magpie."),
    DEMOTION("Demotion", "Take down a captain, and still get away.");

    /** Loot the Magpie must be carrying for PICKPOCKET to count. */
    public static final int PICKPOCKET_GOLD = 50;

    public final String title;
    public final String description;

    Dare(String title, String description) {
        this.title = title;
        this.description = description;
    }

    /** True once the dare can no longer be met, short of rewinding. */
    public boolean isBroken(GameState s) {
        switch (this) {
            case NO_REWIND: return s.getRewindsUsed() > 0;
            case EMPTY_HANDS: return s.getGadgetsUsed() > 0;
            case PICKPOCKET: return s.getThieves().stream().noneMatch(t -> t.isAlive()) && s.getRivalLoot() < PICKPOCKET_GOLD;
            default: return false;
        }
    }

    /** True when leaving right now would win the dare. */
    public boolean isMet(GameState s) {
        switch (this) {
            case EVERY_COIN: return s.getPlayer().getGold() >= s.getInitialLevelGold();
            case PICKPOCKET: return s.getRivalLoot() >= PICKPOCKET_GOLD;
            case DEMOTION: return s.getCaptainsDown() > 0;
            default: return !isBroken(s);
        }
    }
}
