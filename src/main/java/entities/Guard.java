package entities;

import enums.Direction;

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
        this.patrolIndex = 0;
        this.movingForward = true;
        this.alive = true;
        this.visionRange = visionRange;
    }

    public void updatePatrol() {
        if (!alive || patrolPath == null || patrolPath.length <= 1) return;

        // Determine next index in the 1->2->3->2->1 sequence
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

        int nextR = patrolPath[patrolIndex][0];
        int nextC = patrolPath[patrolIndex][1];

        // Update Direction based on movement for sprite flipping
        if (nextR < row) direction = Direction.UP;
        else if (nextR > row) direction = Direction.DOWN;
        else if (nextC < col) direction = Direction.LEFT;
        else if (nextC > col) direction = Direction.RIGHT;

        this.row = nextR;
        this.col = nextC;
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