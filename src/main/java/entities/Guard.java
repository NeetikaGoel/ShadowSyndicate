package entities;

import enums.Direction;
import enums.GuardMode;
import enums.GuardType;

/** A guard's data plus its fixed patrol. Reactions to the player live in GameStateManager. */
public class Guard {
    private final GuardType type;
    private final int[][] patrolPath;
    private final boolean loop;
    private final Direction[] facings;
    private final int dwell;
    private final Direction startDirection;

    private int row;
    private int col;
    private int patrolIndex;
    private int dwellCounter;
    private boolean movingForward = true;
    private Direction direction;
    private GuardMode mode = GuardMode.PATROL;
    private int targetRow;
    private int targetCol;
    private int timer;
    private boolean stunned;
    private boolean alive = true;
    private boolean bodyFound;
    /** Where the player was heading when last seen, or null when there is no trail to follow. */
    private Direction trail;
    private boolean fooled;

    /** A guard who walks between waypoints, either back and forth or in a loop. */
    public Guard(GuardType type, boolean loop, int[][] patrolPath) {
        this.type = type;
        this.loop = loop;
        this.patrolPath = patrolPath;
        this.facings = null;
        this.dwell = 0;
        this.startDirection = Direction.toward(patrolPath[0][0], patrolPath[0][1],
                patrolPath[1][0], patrolPath[1][1], Direction.DOWN);
        resetToPost();
    }

    /** A sentry who holds one tile and cycles through facings. */
    public Guard(int row, int col, int dwell, Direction[] facings) {
        this.type = GuardType.SENTRY;
        this.loop = false;
        this.patrolPath = new int[][]{{row, col}};
        this.facings = facings;
        this.dwell = dwell;
        this.startDirection = facings[0];
        resetToPost();
    }

    /** Patrol data never changes, so copies share it. */
    public Guard(Guard other) {
        this.type = other.type;
        this.patrolPath = other.patrolPath;
        this.loop = other.loop;
        this.facings = other.facings;
        this.dwell = other.dwell;
        this.startDirection = other.startDirection;
        this.row = other.row;
        this.col = other.col;
        this.patrolIndex = other.patrolIndex;
        this.dwellCounter = other.dwellCounter;
        this.movingForward = other.movingForward;
        this.direction = other.direction;
        this.mode = other.mode;
        this.targetRow = other.targetRow;
        this.targetCol = other.targetCol;
        this.timer = other.timer;
        this.stunned = other.stunned;
        this.alive = other.alive;
        this.bodyFound = other.bodyFound;
        this.trail = other.trail;
        this.fooled = other.fooled;
    }

    public final void resetToPost() {
        row = patrolPath[0][0];
        col = patrolPath[0][1];
        patrolIndex = patrolPath.length > 1 ? 1 : 0;
        dwellCounter = 0;
        movingForward = true;
        direction = startDirection;
        mode = GuardMode.PATROL;
        timer = 0;
        stunned = false;
        trail = null;
    }

    /** One patrol turn. Changing direction takes the whole turn, so players can read it coming. */
    public void patrolStep() {
        if (facings != null) {
            dwellCounter++;
            direction = facings[(dwellCounter / dwell) % facings.length];
            return;
        }
        if (row == patrolPath[patrolIndex][0] && col == patrolPath[patrolIndex][1]) advanceWaypoint();
        Direction wanted = Direction.toward(row, col, patrolPath[patrolIndex][0], patrolPath[patrolIndex][1], direction);
        if (wanted != direction) {
            direction = wanted;
            return;
        }
        row += direction.dr;
        col += direction.dc;
    }

    private void advanceWaypoint() {
        if (loop) {
            patrolIndex = (patrolIndex + 1) % patrolPath.length;
            return;
        }
        if (movingForward && patrolIndex == patrolPath.length - 1) movingForward = false;
        else if (!movingForward && patrolIndex == 0) movingForward = true;
        patrolIndex += movingForward ? 1 : -1;
    }

    public void investigate(int row, int col) {
        mode = GuardMode.INVESTIGATE;
        setTarget(row, col);
    }

    public void chase(int row, int col) {
        mode = GuardMode.CHASE;
        setTarget(row, col);
    }

    public void search(int turns) {
        mode = GuardMode.SEARCH;
        timer = turns;
    }

    /** Heads back to the waypoint it was walking toward before being disturbed. */
    public void returnToPatrol() {
        mode = GuardMode.RETURN;
        setTarget(patrolPath[patrolIndex][0], patrolPath[patrolIndex][1]);
    }

    public void resumePatrol() { mode = GuardMode.PATROL; }

    public void setTarget(int row, int col) { targetRow = row; targetCol = col; }
    public void step(Direction d) { direction = d; row += d.dr; col += d.dc; }
    public int tickTimer() { return --timer; }

    public GuardType getType() { return type; }
    public int[][] getPatrolPath() { return patrolPath; }
    public boolean isLoop() { return loop; }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getStrength() { return type.strength; }
    public int getVisionRange() { return type.visionRange; }
    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }
    public GuardMode getMode() { return mode; }
    public int getTargetRow() { return targetRow; }
    public int getTargetCol() { return targetCol; }
    public boolean isStunned() { return stunned; }
    public void setStunned(boolean stunned) { this.stunned = stunned; }
    public boolean isAlive() { return alive; }
    public void setAlive(boolean alive) { this.alive = alive; }
    public boolean isBodyFound() { return bodyFound; }
    public void setBodyFound(boolean bodyFound) { this.bodyFound = bodyFound; }

    public Direction getTrail() { return trail; }
    public void setTrail(Direction trail) { this.trail = trail; }
    /** Captains remember being tricked by a lure coin. */
    public boolean isFooled() { return fooled; }
    public void setFooled(boolean fooled) { this.fooled = fooled; }

    /** Compact description of everything that affects future behavior. */
    public String signature() {
        return row + "," + col + "," + direction.ordinal() + "," + mode.ordinal() + "," + patrolIndex + ","
                + movingForward + "," + (dwell == 0 ? 0 : dwellCounter % (dwell * facings.length)) + "," + timer + "," + alive + "," + trail + fooled
                + (mode == GuardMode.PATROL ? "" : "," + targetRow + "," + targetCol);
    }
}
