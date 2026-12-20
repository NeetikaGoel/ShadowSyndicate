package game;

/** Permanent improvements sold at the Black Market. */
public enum Upgrade {
    SMOKE_POUCH("Smoke Pouch", "One more smoke bomb at the start of every heist.", 300, 700),
    LURE_PURSE("Lure Purse", "One more lure coin at the start of every heist.", 250, 600),
    DASH_BOOTS("Dash Boots", "One more shadow dash at the start of every heist.", 400, 900),
    TEMPERED_BLADE("Tempered Blade", "Every takedown wears the blade 10% less.", 350, 800),
    SPARE_HEART("Second Wind", "One more life on every heist.", 600, 1200),
    HOURGLASS("Broken Hourglass", "One more rewind on every heist.", 300, 650);

    public final String title;
    public final String description;
    private final int[] costs;

    Upgrade(String title, String description, int... costs) {
        this.title = title;
        this.description = description;
        this.costs = costs;
    }

    public int maxLevel() { return costs.length; }
    /** Price of going from the given level to the next one. */
    public int cost(int currentLevel) { return costs[currentLevel]; }
}
