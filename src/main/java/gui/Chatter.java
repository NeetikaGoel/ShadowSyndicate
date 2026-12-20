package gui;

import entities.Guard;
import enums.GuardMode;
import enums.GuardType;
import game.GameEvent;
import game.GameState;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import world.LevelDefinition;

/**
 * What the cast says out loud. Reactions tell the player what a guard is thinking; small talk only fills quiet
 * moments. Nothing here changes the rules.
 */
final class Chatter {
    private static final Color CALM = new Color(226, 230, 246);
    private static final String[] SPOTTED = {"Hey! You there!", "Thief!", "Stop right there!", "I see you!"};
    private static final String[] HEARD = {"Was that a coin?", "Who's there?", "Ooh, shiny.", "Hm?"};
    private static final String[] SAW_THROUGH = {"Not this again.", "Nice try.", "Do I look new?"};
    private static final String[] BODY = {"Wake up!", "Somebody did this!", "Man down!"};
    private static final String[] GOLD = {"There was gold here!", "We are being robbed!", "Count it again!"};
    private static final String[] FOLLOWING = {"They went this way!", "After them!", "I hear boots!"};
    private static final String[] EXIT = {"I'll take the exit!", "Nobody leaves!"};
    private static final String[] GAVE_UP = {"Must have been rats.", "Too much coffee.", "Nobody. Good.", "I need a holiday."};
    private static final String[] STOLE = {"Finders, keepers!", "Mine!", "Too slow!"};
    private static final String[] ROBBED = {"Rude!", "I stole that fairly!"};
    private static final String[] WATCHMAN = {"My feet hurt.", "Quiet night.", "Is it payday yet?", "I could murder a pie.", "Left, right, left..."};
    private static final String[] SENTRY = {"Still standing.", "Nothing. Again.", "I miss chairs.", "One, two, three..."};
    private static final String[] CAPTAIN = {"Eyes open, everyone.", "I count every coin.", "Not on my watch."};
    private static final Map<LevelDefinition.Theme, String[]> PLACES = Map.of(
            LevelDefinition.Theme.STREET, new String[]{"Cold out here.", "Smells like rain."},
            LevelDefinition.Theme.FOUNDRY, new String[]{"Hot in here.", "Mind the sparks."},
            LevelDefinition.Theme.MANSION, new String[]{"Nice curtains.", "Do not touch the vase."},
            LevelDefinition.Theme.MUSEUM, new String[]{"Did that statue move?", "I don't get modern art."},
            LevelDefinition.Theme.VAULT, new String[]{"So much gold.", "Nobody robs the Vault."});

    private final WorldView view;
    private final LevelDefinition level;
    private final Map<Integer, GuardMode> moods = new HashMap<>();
    private double quiet = 4;

    Chatter(WorldView view, LevelDefinition level) {
        this.view = view;
        this.level = level;
    }

    private static String pick(String[] lines) { return lines[(int) (Math.random() * lines.length)]; }

    private void say(int index, String[] lines, Color color) {
        view.speak(index, pick(lines), color);
        quiet = 9 + Math.random() * 6;
    }

    void react(GameEvent e) {
        switch (e.type) {
            case SPOTTED: say(e.value, SPOTTED, Art.RED); break;
            case HEARD: say(e.value, HEARD, Art.AMBER); break;
            case SAW_THROUGH: say(e.value, SAW_THROUGH, CALM); break;
            case BODY_FOUND: say(e.value, BODY, Art.AMBER); break;
            case GOLD_MISSED: say(e.value, GOLD, Art.AMBER); break;
            case FOLLOWING: say(e.value, FOLLOWING, Art.AMBER); break;
            case COVERING_EXIT: say(e.value, EXIT, Art.AMBER); break;
            case RIVAL_STOLE: say(-1, STOLE, Art.TEAL); break;
            case RIVAL_ROBBED: say(-1, ROBBED, Art.TEAL); break;
            default: break;
        }
    }

    /** Notices guards who give up, and lets somebody grumble now and then. */
    void update(double dt, GameState s, boolean hunted) {
        List<Integer> bored = new ArrayList<>();
        for (int i = 0; i < s.getGuards().size(); i++) {
            Guard guard = s.getGuards().get(i);
            if (!guard.isAlive()) continue;
            GuardMode before = moods.put(i, guard.getMode());
            boolean calm = guard.getMode() == GuardMode.PATROL || guard.getMode() == GuardMode.RETURN;
            if (calm && (before == GuardMode.SEARCH || before == GuardMode.CHASE)) say(i, GAVE_UP, CALM);
            if (calm) bored.add(i);
        }
        quiet -= dt;
        if (quiet > 0 || hunted || bored.isEmpty()) return;
        int speaker = bored.get((int) (Math.random() * bored.size()));
        GuardType type = s.getGuards().get(speaker).getType();
        say(speaker, Math.random() < 0.35 ? PLACES.get(level.theme)
                : type == GuardType.CAPTAIN ? CAPTAIN : type == GuardType.SENTRY ? SENTRY : WATCHMAN, CALM);
    }
}
