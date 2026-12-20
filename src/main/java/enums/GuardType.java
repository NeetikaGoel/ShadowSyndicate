package enums;

public enum GuardType {
    /** Walks a route. */
    WATCHMAN(35, 4),
    /** Holds a post and turns on a fixed rhythm. */
    SENTRY(35, 4),
    /** Walks a route, sees further, and is costly to take down. */
    CAPTAIN(70, 5);

    public final int strength;
    public final int visionRange;

    GuardType(int strength, int visionRange) {
        this.strength = strength;
        this.visionRange = visionRange;
    }
}
