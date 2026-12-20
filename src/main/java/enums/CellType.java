package enums;

/** Terrain only. Actors and pickups are stored separately so they never overwrite the map. */
public enum CellType {
    EMPTY,
    WALL,
    CRATE,
    DOOR,
    DOOR_OPEN,
    SHADOW,
    TERMINAL,
    START,
    EXIT
}
