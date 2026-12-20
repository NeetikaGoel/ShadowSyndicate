package audio;

import java.util.Random;

/**
 * Plays a Track into two loops of equal length: the calm music, and a tension layer the mixer fades in when guards
 * are hunting. Notes and echoes wrap around the end of the buffer, so the loop has no seam.
 */
final class Score {
    private static final int RATE = Synth.RATE;
    private static final double TAU = Math.PI * 2;
    private static final int BARS = 16;

    /** Interleaved left and right samples. */
    final float[] calm;
    final float[] tension;

    private final Track track;
    private final double beat;
    private final int frames;
    private float[] out;

    Score(Track track) {
        this.track = track;
        beat = 60.0 / track.tempo;
        frames = (int) (BARS * 4 * beat * RATE);
        calm = new float[frames * 2];
        tension = new float[frames * 2];
        out = calm;
        bass();
        pad();
        lead();
        if (track != Track.MENU) drums();
        master(calm, 0.085);
        out = tension;
        chase();
        master(tension, 0.1);
    }

    private Track.Chord chord(int bar) { return track.chords[bar % track.chords.length]; }

    // ---- parts ----------------------------------------------------------

    private void bass() {
        for (int bar = 0; bar < BARS; bar++) {
            int[] now = chord(bar).notes;
            int root = low(track.home + now[0]);
            int next = low(track.home + chord(bar + 1).notes[0]);
            int third = root + now[1] - now[0];
            int fifth = root + now[2] - now[0];
            if (track.walking) {
                int[] line = {root, bar % 2 == 0 ? third : fifth, bar % 2 == 0 ? fifth : root + 12, next + (bar % 3 == 0 ? 1 : -1)};
                for (int q = 0; q < 4; q++) pluck(bar * 4 + q, line[q], 0.9, q == 0 ? 1 : 0.8);
            } else {
                pluck(bar * 4, root, 1.8, 1);
                pluck(bar * 4 + 2, fifth, 1.2, 0.75);
                if (bar % 2 == 1) pluck(bar * 4 + 3.5, next - 1, 0.5, 0.6);
            }
        }
    }

    private static int low(int midi) {
        while (midi > 47) midi -= 12;
        while (midi < 33) midi += 12;
        return midi;
    }

    private void pad() {
        double level = track == Track.MENU ? 0.075 : 0.045;
        for (int bar = 0; bar < BARS; bar++) {
            int[] notes = chord(bar).notes;
            for (int i = 0; i < notes.length; i++) {
                int midi = track.home + notes[i];
                while (midi > 67) midi -= 12;
                swell(bar * 4, 4.6, midi, level, (i - 1.5) * 0.4);
            }
        }
    }

    /** A two-bar rhythm, repeated and refitted to each chord, so the tune is easy to remember. */
    private void lead() {
        Random random = new Random(track.seed);
        double[][] rhythms = {{0, 1.5, 2, 3.5, 5, 5.5, 6}, {0.5, 1, 2.5, 4, 4.5, 6.5}, {0, 0.5, 1, 3, 4.5, 5, 7}};
        double[] rhythm = rhythms[random.nextInt(rhythms.length)];
        int[] shape = new int[rhythm.length];
        for (int i = 0; i < shape.length; i++) shape[i] = random.nextInt(5);
        for (int phrase = 0; phrase < BARS / 2; phrase++) {
            if (phrase % 4 == 3) continue;
            for (int i = 0; i < rhythm.length; i++) {
                double at = rhythm[i];
                if (phrase % 4 == 2 && i > rhythm.length / 2) break;
                int[] notes = chord(phrase * 2 + (int) (at / 4)).notes;
                int degree = shape[i] + (phrase >= 4 ? 1 : 0);
                int midi = track.home + 12 + notes[degree % 4] + (degree >= 4 ? 12 : 0);
                while (midi > 84) midi -= 12;
                double swing = track.walking && at % 1 != 0 ? 0.14 : 0;
                strike(phrase * 8 + at + swing, midi, 0.27 + 0.07 * ((i + 1) % 2), i % 2 == 0 ? -0.3 : 0.3);
            }
        }
        // A sparse answer in the bars the tune leaves open.
        for (int bar = 6; bar < BARS; bar += 8) {
            for (int i = 0; i < 8; i++) strike(bar * 4 + i, track.home + 12 + chord(bar + i / 4).notes[i % 4], 0.15, 0.5 - i * 0.14);
        }
    }

    private void drums() {
        for (int b = 0; b < BARS * 4; b++) {
            double swing = track.walking ? 0.64 : 0.5;
            boolean back = b % 2 == 1;
            hit(b, 6800, 0.06, back ? 0.05 : 0.03, 0.3, b);
            hit(b + swing, 7000, 0.04, 0.026, 0.3, b + 500);
            if (track == Track.FOUNDRY) {
                if (back) clang(b, 0.045);
                if (b % 4 == 0) drum(b, 55, 0.24);
                if (b % 8 == 6) drum(b + 0.5, 62, 0.16);
            } else {
                if (back) hit(b, 2100, 0.05, 0.22, -0.2, b + 900);
                if (b % 4 == 0) drum(b, 52, 0.14);
            }
        }
    }

    private void chase() {
        for (int bar = 0; bar < BARS; bar++) {
            int root = low(track.home + chord(bar).notes[0]) + 12;
            for (int i = 0; i < 8; i++) {
                int midi = root + (i == 3 || i == 6 ? 1 : i == 7 ? -1 : 0);
                saw(bar * 4 + i * 0.5, midi, 0.36, i % 4 == 0 ? 0.3 : 0.2);
                hit(bar * 4 + i * 0.5 + 0.25, 7000, 0.03, 0.05, i % 2 == 0 ? 0.5 : -0.5, bar * 8 + i);
            }
            for (double at : new double[]{0, 1.5, 2.5, 3}) drum(bar * 4 + at, at == 0 ? 50 : 72, at == 0 ? 0.5 : 0.3);
            int high = track.home + 24 + chord(bar).notes[0];
            while (high > 79) high -= 12;
            tremolo(bar * 4, 4, high, 0.06, -0.5);
            tremolo(bar * 4, 4, high + (bar % 2 == 0 ? 7 : 6), 0.05, 0.5);
        }
    }

    // ---- instruments ----------------------------------------------------

    private interface Wave { double at(double t); }

    private void add(double atBeat, double seconds, double pan, Wave wave) {
        int start = (int) (atBeat * beat * RATE);
        int count = (int) (seconds * RATE);
        double left = Math.cos((pan + 1) * Math.PI / 4);
        double right = Math.sin((pan + 1) * Math.PI / 4);
        for (int i = 0; i < count; i++) {
            double v = wave.at(i / (double) RATE) * Math.min(1, (count - i) / 300.0);
            int at = (int) (((long) start + i) % frames) * 2;
            out[at] += (float) (v * left);
            out[at + 1] += (float) (v * right);
        }
    }

    /** Plucked double bass. */
    private void pluck(double at, int midi, double beats, double volume) {
        double w = TAU * Synth.hertz(midi);
        add(at, Math.min(1.6, beats * beat + 0.25), 0, t -> 0.27 * volume * Math.min(1, t * 250)
                * (Math.sin(w * t) * Math.exp(-t * 2.6) + 0.5 * Math.sin(2 * w * t) * Math.exp(-t * 5)
                + 0.28 * Math.sin(3 * w * t) * Math.exp(-t * 9) + 0.12 * Math.sin(5 * w * t) * Math.exp(-t * 18)));
    }

    /** Soft, slightly detuned strings. */
    private void swell(double at, double beats, int midi, double volume, double pan) {
        double w = TAU * Synth.hertz(midi);
        double length = beats * beat;
        add(at, length, pan, t -> {
            double level = Math.min(1, t / 0.7) * Math.min(1, (length - t) / 0.7);
            double a = w * 1.0025 * t;
            double b = w * 0.9975 * t;
            return volume * level * (Math.sin(a) + Math.sin(b) + 0.3 * Math.sin(2 * a) + 0.14 * Math.sin(3 * b));
        });
    }

    /** One note on the lead instrument. */
    private void strike(double at, int midi, double volume, double pan) {
        double w = TAU * Synth.hertz(midi);
        switch (track.lead) {
            case VIBES:
                add(at, 2.2, pan, t -> volume * Math.min(1, t * 400) * (1 + 0.25 * Math.sin(TAU * 5.2 * t))
                        * (Math.sin(w * t) * Math.exp(-t * 2) + 0.25 * Math.sin(4 * w * t) * Math.exp(-t * 9)));
                break;
            case HARPSICHORD:
                add(at, 1.2, pan, t -> {
                    double sum = 0;
                    for (int h = 1; h <= 7; h++) sum += Math.sin(h * w * t) * Math.exp(-t * (2.6 + h * 1.1)) / Math.sqrt(h);
                    return volume * 0.42 * Math.min(1, t * 1200) * sum;
                });
                break;
            case CELESTA:
                add(at, 1.8, pan, t -> volume * Math.min(1, t * 700) * (Math.sin(w * t) * Math.exp(-t * 3)
                        + 0.4 * Math.sin(2 * w * t) * Math.exp(-t * 5) + 0.12 * Math.sin(6.2 * w * t) * Math.exp(-t * 16)));
                break;
            default:
                add(at, 0.7, pan, t -> volume * 1.3 * Math.min(1, t * 600)
                        * (Math.sin(w * t) * Math.exp(-t * 7) + 0.35 * Math.sin(3.93 * w * t) * Math.exp(-t * 22)));
                break;
        }
    }

    /** Filtered noise: brushes, finger snaps and ticks. */
    private void hit(double at, double hz, double seconds, double volume, double pan, int seed) {
        Random random = new Random(seed * 31L + 7);
        double f = 2 * Math.sin(Math.PI * hz / RATE);
        double[] state = new double[2];
        add(at, seconds * 4, pan, t -> {
            state[0] += f * state[1];
            state[1] += f * (random.nextDouble() * 2 - 1 - state[0] - 0.6 * state[1]);
            return state[1] * volume * 3.2 * Math.min(1, t * 2000) * Math.exp(-t / seconds * 2.2);
        });
    }

    private void drum(double at, double hz, double volume) {
        add(at, 0.5, 0, t -> volume * Math.min(1, t * 500) * Math.exp(-t * 11) * Math.sin(TAU * hz * (t + 0.02 * (1 - Math.exp(-t * 40)))));
    }

    /** Struck iron. */
    private void clang(double at, double volume) {
        add(at, 0.8, 0.4, t -> volume * Math.min(1, t * 1500) * Math.exp(-t * 8)
                * (Math.sin(TAU * 523 * t) + Math.sin(TAU * 811 * t) + Math.sin(TAU * 1370 * t) + 0.6 * Math.sin(TAU * 2213 * t)));
    }

    /** Short low strings. */
    private void saw(double at, int midi, double beats, double volume) {
        double w = TAU * Synth.hertz(midi);
        add(at, beats * beat, 0, t -> {
            double sum = 0;
            for (int h = 1; h <= 6; h++) sum += Math.sin(h * w * t) / h * Math.exp(-t * h * 3);
            return volume * Math.min(1, t * 300) * Math.exp(-t * 3) * sum;
        });
    }

    private void tremolo(double at, double beats, int midi, double volume, double pan) {
        double w = TAU * Synth.hertz(midi);
        double length = beats * beat;
        double rate = TAU * 4 / beat;
        add(at, length, pan, t -> volume * Math.min(1, t * 6) * Math.min(1, (length - t) * 6) * (0.55 + 0.45 * Math.sin(rate * t))
                * (Math.sin(w * t) + 0.4 * Math.sin(2.003 * w * t) + 0.2 * Math.sin(3 * w * t)));
    }

    // ---- mastering ------------------------------------------------------

    /** Adds a small room and sets the average loudness. */
    private void master(float[] mix, double loudness) {
        for (int side = 0; side < 2; side++) {
            float[] dry = new float[frames];
            for (int i = 0; i < frames; i++) dry[i] = mix[i * 2 + side];
            float[] wet = new float[frames];
            for (int delay : new int[]{1557, 1617, 1491, 1422}) comb(dry, wet, delay + side * 23);
            allpass(wet, 225 + side * 23);
            allpass(wet, 556 + side * 23);
            for (int i = 0; i < frames; i++) mix[i * 2 + side] = dry[i] + wet[i] * 0.07f;
        }
        double sum = 0;
        for (float v : mix) sum += v * v;
        double gain = loudness / Math.max(1e-6, Math.sqrt(sum / mix.length));
        for (int i = 0; i < mix.length; i++) {
            double v = mix[i] * gain;
            mix[i] = (float) (Math.abs(v) < 0.5 ? v : Math.signum(v) * (0.5 + 0.45 * Math.tanh((Math.abs(v) - 0.5) / 0.45)));
        }
    }

    /** Runs the loop twice and keeps the second pass, so the echo of the ending carries into the start. */
    private void comb(float[] in, float[] sum, int delay) {
        float[] line = new float[delay];
        float damp = 0;
        int at = 0;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < frames; i++) {
                float echo = line[at];
                damp = echo * 0.72f + damp * 0.28f;
                line[at] = in[i] + damp * 0.8f;
                if (++at == delay) at = 0;
                if (pass == 1) sum[i] += echo;
            }
        }
    }

    private void allpass(float[] signal, int delay) {
        float[] line = new float[delay];
        float[] in = signal.clone();
        int at = 0;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < frames; i++) {
                float echo = line[at];
                line[at] = in[i] + echo * 0.5f;
                if (++at == delay) at = 0;
                if (pass == 1) signal[i] = echo - in[i] * 0.5f;
            }
        }
    }
}
