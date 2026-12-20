package entities;

import enums.Direction;

/** Wall-mounted camera. It cannot catch the player, only call guards. */
public class SecurityCamera {
    private final int row;
    private final int col;
    private final int range;
    private final int dwell;
    private final int group;
    private final Direction[] facings;
    private boolean disabled;

    public SecurityCamera(int row, int col, int range, int dwell, int group, Direction... facings) {
        this.row = row;
        this.col = col;
        this.range = range;
        this.dwell = dwell;
        this.group = group;
        this.facings = facings;
    }

    public SecurityCamera(SecurityCamera other) {
        this(other.row, other.col, other.range, other.dwell, other.group, other.facings);
        this.disabled = other.disabled;
    }

    public Direction directionAt(int turn) { return facings[(turn / dwell) % facings.length]; }
    public int getPeriod() { return dwell * facings.length; }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getRange() { return range; }
    public int getGroup() { return group; }
    public boolean isDisabled() { return disabled; }
    public void setDisabled(boolean disabled) { this.disabled = disabled; }
}
