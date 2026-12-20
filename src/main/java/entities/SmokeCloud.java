package entities;

public class SmokeCloud {
    private final int row;
    private final int col;
    private int turnsLeft;

    public SmokeCloud(int row, int col, int turnsLeft) {
        this.row = row;
        this.col = col;
        this.turnsLeft = turnsLeft;
    }

    public SmokeCloud(SmokeCloud other) { this(other.row, other.col, other.turnsLeft); }

    /** A plus shape: the center tile and its four neighbors. */
    public boolean covers(int r, int c) { return Math.abs(r - row) + Math.abs(c - col) <= 1; }
    public int tick() { return --turnsLeft; }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getTurnsLeft() { return turnsLeft; }
}
