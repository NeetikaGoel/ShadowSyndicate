package enums;

/** Something worth introducing properly. Each one has a short animated scene in gui.Demos. */
public enum Feature {
    WATCHMAN(Kind.DANGER, "The Watchman", "Same route, same lantern, every night. Read the light and you own the street."),
    TAKEDOWN(Kind.TRICK, "Lights Out", "Walk into a guard from behind. One tap, sweet dreams, a slightly blunter blade."),
    SHADOW(Kind.TRICK, "Become the Dark", "Curtained alcoves swallow you whole. They can walk right past."),
    REWIND(Kind.TRICK, "Unspill the Milk", "One bad step? Take it back. Even if it got you caught."),
    LURE(Kind.TOOL, "The Lure Coin", "Clink. Every guard in earshot just has to look. You take the other door."),
    KEYCARD(Kind.TRICK, "Borrowed Keys", "One card, one door, no questions. Somebody always drops one."),
    SMOKE(Kind.TOOL, "The Smoke Bomb", "Five turns of nobody seeing anything. Walk through the middle of the room."),
    SENTRY(Kind.DANGER, "The Sentry", "Never leaves the post, but turns like clockwork. Count the beats."),
    RIVAL(Kind.DANGER, "The Magpie", "A rival thief with quick fingers and slow feet. Let them carry it, then take it."),
    LASER(Kind.DANGER, "Tripwires", "Cross a live beam and the whole house wakes up. Some of them blink."),
    DASH(Kind.TOOL, "The Shadow Dash", "Two tiles in a heartbeat. Beams and eyes never see the one in between."),
    CAMERA(Kind.DANGER, "The Glass Eye", "It cannot grab you. It can tell the two nearest guards exactly where you are."),
    TERMINAL(Kind.TRICK, "Pull the Plug", "Step on the terminal. Every wired beam and camera goes blind."),
    CAPTAIN(Kind.DANGER, "The Captain", "Sees further, wears armor, and never falls for the same coin twice."),
    MEMORY(Kind.DANGER, "Captains Count the Gold", "Leave an empty spot in their path and they come looking. Or use that."),
    IDOL(Kind.TRICK, "The Golden Idols", "Each one is worth four piles. The Regent polishes them personally."),
    KEEN_BLADE(Kind.TRICK, "Tempered Blade", "Sharper for longer. Guards hate it."),
    SECOND_WIND(Kind.TRICK, "Second Wind", "Caught? You were never really here.");

    public enum Kind { TOOL, DANGER, TRICK }

    public final Kind kind;
    public final String title;
    public final String tagline;

    Feature(Kind kind, String title, String tagline) {
        this.kind = kind;
        this.title = title;
        this.tagline = tagline;
    }
}
