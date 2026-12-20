package audio;

import static audio.Synth.bell;
import static audio.Synth.hertz;
import static audio.Synth.noise;
import static audio.Synth.sweep;
import static audio.Synth.thump;

import java.util.function.Consumer;

/** Every sound effect: length in seconds, peak loudness and recipe. */
public enum Sound {
    HOVER(0.05, 0.12, b -> bell(b, 0, 1250, 1, 90, 1, 1)),
    CLICK(0.14, 0.3, b -> {
        bell(b, 0, 620, 1, 45, 1, 1, 2, 0.4);
        noise(b, 0, 0.02, 3000, 2000, 0.8, 0.5, 4, 1);
    }),
    STEP(0.13, 0.22, b -> {
        thump(b, 0, 85, 0.8, 45);
        noise(b, 0, 0.09, 900, 500, 0.9, 0.5, 6, 2);
    }),
    BUMP(0.18, 0.34, b -> {
        thump(b, 0, 70, 1, 28);
        noise(b, 0, 0.05, 500, 300, 0.9, 0.5, 5, 3);
    }),
    WAIT(0.1, 0.16, b -> {
        bell(b, 0, 2100, 1, 80, 1, 1);
        bell(b, 0.045, 1500, 0.6, 90, 1, 1);
    }),
    DASH(0.42, 0.5, b -> {
        noise(b, 0, 0.4, 400, 3600, 0.5, 1, 3, 4);
        sweep(b, 0, 0.3, 180, 620, 0.3, 0);
    }),
    GOLD(0.55, 0.42, b -> {
        coin(b, 0, 1568, 0.8);
        coin(b, 0.07, 2093, 1);
    }),
    IDOL(1.4, 0.55, b -> {
        int[] notes = {74, 78, 81, 86, 90};
        for (int i = 0; i < notes.length; i++) coin(b, i * 0.075, hertz(notes[i]), 1);
    }),
    LEDGER(1.5, 0.5, b -> {
        noise(b, 0, 0.16, 5200, 2600, 0.7, 0.5, 2, 5);
        noise(b, 0.13, 0.2, 2400, 5600, 0.7, 0.4, 3, 6);
        chime(b, 0.22, 69, 73, 76, 81);
    }),
    KEYCARD(0.5, 0.4, b -> {
        bell(b, 0, 988, 1, 16, 1, 1, 2, 0.3);
        bell(b, 0.1, 1319, 1, 9, 1, 1, 2, 0.3);
    }),
    PICKUP(0.45, 0.4, b -> {
        sweep(b, 0, 0.12, 420, 840, 0.6, 0.2);
        bell(b, 0.1, 1175, 1, 12, 1, 1, 3, 0.2);
    }),
    DOOR(0.7, 0.5, b -> {
        bell(b, 0, 1900, 0.3, 50, 1, 1, 2.7, 0.6);
        thump(b, 0.08, 95, 1, 18);
        noise(b, 0.1, 0.5, 300, 700, 0.6, 0.6, 3, 7);
    }),
    LOCKED(0.3, 0.4, b -> {
        for (int i = 0; i < 3; i++) {
            bell(b, i * 0.07, 720, 0.8, 70, 1, 1, 2.6, 0.5);
            thump(b, i * 0.07, 120, 0.5, 50);
        }
    }),
    TERMINAL(1.1, 0.45, b -> {
        bell(b, 0, 1400, 0.5, 40, 1, 1);
        bell(b, 0.08, 1750, 0.5, 40, 1, 1);
        sweep(b, 0.2, 0.85, 520, 48, 0.9, 0.7);
    }),
    TAKEDOWN(0.55, 0.65, b -> {
        noise(b, 0, 0.14, 1200, 5200, 0.5, 0.7, 1, 8);
        thump(b, 0.12, 68, 1.4, 15);
        noise(b, 0.12, 0.12, 700, 300, 0.8, 0.8, 5, 9);
    }),
    SPOTTED(0.9, 0.55, b -> {
        for (int note : new int[]{65, 71, 74, 77}) sweep(b, 0, 0.5, hertz(note), hertz(note + 0.4), 0.4, 0.9);
        thump(b, 0, 60, 1.2, 8);
    }),
    ALARM(1.3, 0.42, b -> {
        for (int i = 0; i < 4; i++) sweep(b, i * 0.31, 0.3, i % 2 == 0 ? 880 : 660, i % 2 == 0 ? 860 : 645, 0.6, 0.8);
    }),
    CAUGHT(1.7, 0.7, b -> {
        // Two blasts of a police whistle, then the floor drops out.
        for (int i = 0; i < 2; i++) {
            sweep(b, i * 0.26, 0.22, 2350, 2500, 0.4, 0);
            sweep(b, i * 0.26, 0.22, 2480, 2620, 0.35, 0);
        }
        thump(b, 0.5, 52, 1.5, 4);
        for (int note : new int[]{50, 56, 62}) sweep(b, 0.5, 1.1, hertz(note), hertz(note - 4), 0.3, 0.8);
    }),
    LURE(0.8, 0.45, b -> {
        double at = 0;
        for (int i = 0; i < 6; i++) {
            coin(b, at, 2350 + i * 60, Math.pow(0.65, i));
            at += 0.17 * Math.pow(0.72, i);
        }
    }),
    SMOKE(0.95, 0.5, b -> {
        thump(b, 0, 75, 1, 20);
        noise(b, 0, 0.9, 2600, 700, 0.9, 0.9, 4, 10);
    }),
    SNATCH(0.5, 0.4, b -> {
        sweep(b, 0, 0.12, 900, 1500, 0.5, 0.3);
        sweep(b, 0.15, 0.18, 1300, 700, 0.5, 0.3);
    }),
    QUOTA(1.6, 0.5, b -> chime(b, 0, 62, 69, 74, 78, 81)),
    REWIND(0.8, 0.45, b -> {
        noise(b, 0, 0.75, 300, 4200, 0.35, 0.7, 0, 11);
        sweep(b, 0, 0.75, 160, 900, 0.4, 0.2);
    }),
    DENIED(0.25, 0.3, b -> {
        sweep(b, 0, 0.1, 210, 200, 0.6, 0.8);
        sweep(b, 0.12, 0.12, 165, 155, 0.6, 0.8);
    }),
    BUY(0.9, 0.5, b -> {
        noise(b, 0, 0.06, 2600, 1800, 0.6, 0.6, 3, 12);
        coin(b, 0.06, 1760, 1);
        coin(b, 0.14, 2217, 1);
        coin(b, 0.22, 2637, 0.9);
    }),
    STAR(0.9, 0.45, b -> {
        coin(b, 0, 1175, 1);
        coin(b, 0.05, 1760, 0.8);
    }),
    STAMP(0.4, 0.65, b -> {
        thump(b, 0, 62, 1.4, 16);
        noise(b, 0, 0.08, 900, 300, 0.8, 1, 4, 13);
    }),
    WIN(2.6, 0.55, b -> {
        chime(b, 0, 62, 66, 69);
        chime(b, 0.42, 67, 71, 74);
        chime(b, 0.84, 69, 74, 78, 81, 86);
        thump(b, 0.84, 73, 0.8, 6);
    }),
    LOSE(2.2, 0.5, b -> {
        int[] notes = {57, 56, 55, 52};
        for (int i = 0; i < notes.length; i++) bell(b, i * 0.34, hertz(notes[i]), 1, 3, 1, 1, 2, 0.5, 3, 0.3);
    });

    private final double length;
    private final double peak;
    private final Consumer<float[]> recipe;
    private volatile float[] samples;

    Sound(double length, double peak, Consumer<float[]> recipe) {
        this.length = length;
        this.peak = peak;
        this.recipe = recipe;
    }

    /** Null until prepare has run, so a click never waits for a sound to be made. */
    float[] samples() { return samples; }

    static void prepareAll() {
        for (Sound sound : values()) {
            if (sound.samples != null) continue;
            float[] buffer = Synth.seconds(sound.length);
            sound.recipe.accept(buffer);
            sound.samples = Synth.finish(buffer, sound.peak);
        }
    }

    private static void coin(float[] b, double at, double hz, double volume) {
        bell(b, at, hz, volume, 9, 1, 1, 2.76, 0.45, 5.4, 0.2);
    }

    private static void chime(float[] b, double at, int... notes) {
        for (int i = 0; i < notes.length; i++) bell(b, at + i * 0.07, hertz(notes[i]), 1, 3.2, 1, 1, 2, 0.35, 4, 0.12);
    }
}
