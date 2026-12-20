package game;

public final class GameConfig {
    /** Share of a level's gold needed before the exit opens. */
    public static final int EXTRACTION_GOLD_PERCENT = 80;
    public static final int GOLD_PILE = 25;
    public static final int IDOL_VALUE = 100;

    /** A guard this close who sees the player catches them on the spot. */
    public static final int CATCH_RANGE = 2;
    public static final int SEARCH_TURNS = 4;
    public static final int SHOUT_RANGE = 6;
    public static final int ALARM_TURNS = 6;
    public static final int ALARM_RESPONDERS = 2;

    public static final int LURE_THROW_RANGE = 5;
    public static final int LURE_HEARING_RANGE = 9;
    public static final int SMOKE_TURNS = 5;
    public static final int WHETSTONE_REPAIR = 50;
    public static final int BASE_LIVES = 3;
    public static final int BASE_REWINDS = 3;

    private GameConfig() { }
}
