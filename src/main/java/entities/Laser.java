package entities;

/** A straight tripwire beam. With offTurns at 0 it never switches off by itself. */
public class Laser {
    private final int row;
    private final int col;
    private final int length;
    private final boolean horizontal;
    private final int onTurns;
    private final int offTurns;
    private final int phase;
    private final int group;
    private boolean disabled;

    public Laser(int row, int col, int length, boolean horizontal, int onTurns, int offTurns, int phase, int group) {
        this.row = row;
        this.col = col;
        this.length = length;
        this.horizontal = horizontal;
        this.onTurns = onTurns;
        this.offTurns = offTurns;
        this.phase = phase;
        this.group = group;
    }

    public Laser(Laser other) {
        this(other.row, other.col, other.length, other.horizontal, other.onTurns, other.offTurns, other.phase, other.group);
        this.disabled = other.disabled;
    }

    public boolean isActiveAt(int turn) {
        return !disabled && (turn + phase) % getPeriod() < onTurns;
    }

    public boolean covers(int r, int c) {
        return horizontal ? r == row && c >= col && c < col + length : c == col && r >= row && r < row + length;
    }

    public int getPeriod() { return onTurns + offTurns; }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getLength() { return length; }
    public boolean isHorizontal() { return horizontal; }
    public int getGroup() { return group; }
    public boolean isDisabled() { return disabled; }
    public void setDisabled(boolean disabled) { this.disabled = disabled; }
}
