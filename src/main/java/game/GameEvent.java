package game;

/**
 * Something that happened during a turn. Events about one guard carry that guard's index as their value. The interface turns these into animation, sound and messages.
 */
public final class GameEvent {
    public enum Type {
        STEP, BLOCKED, WAIT, DASH, GOLD, IDOL, LEDGER, KEYCARD, PICKUP, DOOR_OPENED, DOOR_LOCKED, TERMINAL,
        TAKEDOWN, NO_BLADE, RIVAL_ROBBED, RIVAL_STOLE, SPOTTED, CAUGHT, CAMERA_ALARM, LASER_ALARM, BODY_FOUND,
        HEARD, SAW_THROUGH, GOLD_MISSED, FOLLOWING, COVERING_EXIT, LURE, SMOKE, NOTHING_LEFT, QUOTA_MET, EXIT_LOCKED, WIN, LOSE, REWIND
    }

    public final Type type;
    public final int row;
    public final int col;
    public final int value;

    public GameEvent(Type type, int row, int col, int value) {
        this.type = type;
        this.row = row;
        this.col = col;
        this.value = value;
    }

    @Override
    public String toString() { return type + "@" + row + "," + col + "(" + value + ")"; }
}
