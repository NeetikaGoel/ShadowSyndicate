package entities;

import enums.Direction;
import world.Grid;
import enums.CellType;

public class Guard {
    private int row, col, strength, visionRange, patrolIndex;
    private Direction direction;
    private boolean alive, movingForward;
    private int[][] patrolPath;

    public Guard(int row, int col, int strength, Direction direction, int[][] patrolPath, int visionRange) {
        this.row = row;
        this.col = col;
        this.strength = strength;
        this.direction = direction;
        this.patrolPath = patrolPath;
        this.patrolIndex = patrolPath != null && patrolPath.length > 1 ? 1 : 0;
        this.movingForward = true;
        this.alive = true;
        this.visionRange = visionRange;
    }

    public Guard(Guard other) {
        this.row = other.row;
        this.col = other.col;
        this.strength = other.strength;
        this.visionRange = other.visionRange;
        this.patrolIndex = other.patrolIndex;
        this.direction = other.direction;
        this.alive = other.alive;
        this.movingForward = other.movingForward;
        if (other.patrolPath != null) {
            this.patrolPath = new int[other.patrolPath.length][2];
            for (int i = 0; i < other.patrolPath.length; i++) {
                this.patrolPath[i][0] = other.patrolPath[i][0];
                this.patrolPath[i][1] = other.patrolPath[i][1];
            }
        }
    }

    public void updatePatrol() {
        if (!alive || patrolPath == null || patrolPath.length <= 1) return;

        if (row == patrolPath[patrolIndex][0] && col == patrolPath[patrolIndex][1]) {
            advancePatrolTarget();
        }

        int targetR = patrolPath[patrolIndex][0];
        int targetC = patrolPath[patrolIndex][1];
        int nextR = row;
        int nextC = col;
        if (row != targetR) nextR += Integer.compare(targetR, row);
        else if (col != targetC) nextC += Integer.compare(targetC, col);

        if (nextR < row) direction = Direction.UP;
        else if (nextR > row) direction = Direction.DOWN;
        else if (nextC < col) direction = Direction.LEFT;
        else if (nextC > col) direction = Direction.RIGHT;

        row = nextR;
        col = nextC;
    }

    private void advancePatrolTarget() {
        if (movingForward) {
            patrolIndex++;
            if (patrolIndex >= patrolPath.length) {
                patrolIndex = patrolPath.length - 2;
                movingForward = false;
            }
        } else {
            patrolIndex--;
            if (patrolIndex < 0) {
                patrolIndex = 1;
                movingForward = true;
            }
        }
    }

    /** Clears walls from each patrol lane so guards follow a readable, traversable route. */
    public void carvePatrolLane(Grid grid) {
        if (grid == null || patrolPath == null) return;
        for (int point = 0; point < patrolPath.length - 1; point++) {
            int r = patrolPath[point][0];
            int c = patrolPath[point][1];
            int targetR = patrolPath[point + 1][0];
            int targetC = patrolPath[point + 1][1];
            while (r != targetR) {
                r += Integer.compare(targetR, r);
                if (grid.isInside(r, c) && grid.getCell(r, c).getType() == CellType.WALL) {
                    grid.setCellType(r, c, CellType.EMPTY);
                }
            }
            while (c != targetC) {
                c += Integer.compare(targetC, c);
                if (grid.isInside(r, c) && grid.getCell(r, c).getType() == CellType.WALL) {
                    grid.setCellType(r, c, CellType.EMPTY);
                }
            }
        }
    }

    public boolean isOnPatrolLane(int row, int col) {
        if (patrolPath == null) return false;
        for (int point = 0; point < patrolPath.length - 1; point++) {
            int startR = patrolPath[point][0];
            int startC = patrolPath[point][1];
            int endR = patrolPath[point + 1][0];
            int endC = patrolPath[point + 1][1];
            if (startC == endC && col == startC && row >= Math.min(startR, endR) && row <= Math.max(startR, endR)) return true;
            if (startR == endR && row == startR && col >= Math.min(startC, endC) && col <= Math.max(startC, endC)) return true;
            if (row == startR && col == startC) return true;
        }
        int last = patrolPath.length - 1;
        return row == patrolPath[last][0] && col == patrolPath[last][1];
    }

    // Getters and Setters
    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getStrength() { return strength; }
    public Direction getDirection() { return direction; }
    public boolean isAlive() { return alive; }
    public void setAlive(boolean alive) { this.alive = alive; }
    public int getVisionRange() { return visionRange; }
}
