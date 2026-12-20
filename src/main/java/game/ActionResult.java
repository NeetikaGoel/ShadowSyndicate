package game;

import java.util.ArrayList;
import java.util.List;

/** Outcome of one player action: whether it used a turn, and everything it caused. */
public class ActionResult {
    private final boolean success;
    private final List<GameEvent> events;

    public ActionResult(boolean success, List<GameEvent> events) {
        this.success = success;
        this.events = new ArrayList<>(events);
    }

    /** True when the action was legal and advanced the world. */
    public boolean isSuccess() { return success; }
    public List<GameEvent> getEvents() { return events; }

    public boolean has(GameEvent.Type type) {
        for (GameEvent event : events) if (event.type == type) return true;
        return false;
    }

    @Override
    public String toString() { return "ActionResult{success=" + success + ", events=" + events + "}"; }
}
