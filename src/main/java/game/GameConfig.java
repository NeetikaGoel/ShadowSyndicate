package game;

public final class GameConfig {
    /** Share of a level's gold needed before the exit opens. */
    public static final int EXTRACTION_GOLD_PERCENT = 80;
    public static final int GOLD_PILE = 25;
    public static final int IDOL_VALUE = 100;

    /** A guard this close who sees the player catches them on the spot. */
    public static final int CATCH_RANGE = 2;
    public static final int SEARCH_TURNS = 4;
    /** How deep into an alcove a searching guard can see. Everyone else sees one tile. */
    public static final int SEARCH_SHADOW_DEPTH = 2;
    /** How far past the last sighting a guard follows the player's heading. */
    public static final int TRAIL_TILES = 3;
    public static final int SHOUT_RANGE = 6;
    public static final int ALARM_TURNS = 6;
    public static final int ALARM_RESPONDERS = 2;

    /** A rival carrying gold runs when the player is this close. */
    public static final int RIVAL_FLEE_RANGE = 2;

    public static final int LURE_THROW_RANGE = 5;
    public static final int LURE_HEARING_RANGE = 9;
    public static final int SMOKE_TURNS = 5;
    public static final int WHETSTONE_REPAIR = 50;
    public static final int BASE_LIVES = 3;
    public static final int BASE_REWINDS = 3;

    private GameConfig() { }
}
