package game;

import world.LevelDefinition;

/** Scores a completed heist. Derived entirely from the final state. */
public final class HeistReport {
    public static final int LEDGER_BONUS = 150;
    public static final int GHOST_BONUS = 150;
    public static final int PAR_BONUS = 100;
    public static final int MERCY_BONUS = 50;
    public static final int DARE_BONUS = 100;

    public final int levelId;
    public final int gold;
    public final int turns;
    public final int par;
    public final boolean ledger;
    public final boolean ghost;
    public final boolean underPar;
    public final boolean mercy;
    public final boolean dare;

    public HeistReport(GameState state) {
        LevelDefinition level = LevelManager.get(state.getCurrentLevelId());
        levelId = level.id;
        gold = state.getPlayer().getGold();
        turns = state.getTurn();
        par = level.par;
        ledger = state.isLedgerFound();
        ghost = state.isGhostRun();
        underPar = turns <= par;
        mercy = state.getTakedowns() == 0;
        dare = level.dare.isMet(state);
    }

    /** One star for escaping, one for the ledger page, one for never being seen. */
    public int stars() { return 1 + (ledger ? 1 : 0) + (ghost ? 1 : 0); }

    public int payout() {
        return gold + (ledger ? LEDGER_BONUS : 0) + (ghost ? GHOST_BONUS : 0)
                + (underPar ? PAR_BONUS : 0) + (mercy ? MERCY_BONUS : 0) + (dare ? DARE_BONUS : 0);
    }

    public String rank() {
        if (stars() == 3 && underPar) return "S";
        return stars() == 3 ? "A" : stars() == 2 ? "B" : "C";
    }
}
