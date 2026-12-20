package audio;

/** The soundtrack. Each piece has its own tempo, key, chords and lead instrument. Names match the level themes. */
public enum Track {
    MENU(78, 50, Lead.VIBES, false, 3, Chord.I, Chord.VI, Chord.IV, Chord.V, Chord.I, Chord.III, Chord.II, Chord.V),
    STREET(104, 50, Lead.VIBES, true, 11, Chord.I, Chord.I, Chord.IV, Chord.I, Chord.VI, Chord.V, Chord.I, Chord.V),
    MANSION(96, 48, Lead.HARPSICHORD, false, 23, Chord.I, Chord.V, Chord.I, Chord.III, Chord.IV, Chord.I, Chord.II, Chord.V),
    MUSEUM(90, 52, Lead.CELESTA, false, 31, Chord.I, Chord.VI, Chord.III, Chord.VII, Chord.IV, Chord.I, Chord.FLAT_II, Chord.V),
    FOUNDRY(100, 47, Lead.MARIMBA, true, 47, Chord.I, Chord.I, Chord.FLAT_II, Chord.I, Chord.IV, Chord.IV, Chord.FLAT_II, Chord.V),
    VAULT(86, 45, Lead.CELESTA, true, 59, Chord.I, Chord.FLAT_II, Chord.I, Chord.V, Chord.VI, Chord.IV, Chord.FLAT_II, Chord.V);

    enum Lead { VIBES, HARPSICHORD, CELESTA, MARIMBA }

    /** Chords as semitones above the home note. */
    enum Chord {
        I(0, 3, 7, 10), II(2, 5, 8, 12), FLAT_II(1, 5, 8, 12), III(3, 7, 10, 14), IV(5, 8, 12, 15),
        V(7, 11, 14, 17), VI(8, 12, 15, 19), VII(10, 14, 17, 20);

        final int[] notes;
        Chord(int... notes) { this.notes = notes; }
    }

    final int tempo;
    final int home;
    final Lead lead;
    final boolean walking;
    final int seed;
    final Chord[] chords;

    Track(int tempo, int home, Lead lead, boolean walking, int seed, Chord... chords) {
        this.tempo = tempo;
        this.home = home;
        this.lead = lead;
        this.walking = walking;
        this.seed = seed;
        this.chords = chords;
    }
}
