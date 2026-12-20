package enums;

public enum Direction {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1);

    public final int dr;
    public final int dc;

    Direction(int dr, int dc) {
        this.dr = dr;
        this.dc = dc;
    }

    public Direction clockwise() {
        switch (this) {
            case UP: return RIGHT;
            case RIGHT: return DOWN;
            case DOWN: return LEFT;
            default: return UP;
        }
    }

    /** The facing that best points from one tile to another; rows win ties. */
    public static Direction toward(int fromR, int fromC, int toR, int toC, Direction fallback) {
        int dr = toR - fromR;
        int dc = toC - fromC;
        if (dr == 0 && dc == 0) return fallback;
        if (Math.abs(dr) >= Math.abs(dc)) return dr < 0 ? UP : DOWN;
        return dc < 0 ? LEFT : RIGHT;
    }
}
