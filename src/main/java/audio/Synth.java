package audio;

import java.util.Random;

/** Small building blocks for making sounds from arithmetic. Buffers are mono, one float per sample. */
final class Synth {
    static final int RATE = 44100;
    private static final double TAU = Math.PI * 2;

    private Synth() { }

    static float[] seconds(double length) { return new float[(int) (length * RATE)]; }
    static double hertz(double midi) { return 440 * Math.pow(2, (midi - 69) / 12); }

    /** A bell-like tone: sine partials (ratio, level pairs) that die away, the high ones fastest. */
    static void bell(float[] out, double at, double hz, double volume, double decay, double... partials) {
        int start = (int) (at * RATE);
        for (int p = 0; p < partials.length; p += 2) {
            double step = TAU * hz * partials[p] / RATE;
            double fall = decay * (1 + p * 0.8);
            for (int i = start; i < out.length; i++) {
                double t = (i - start) / (double) RATE;
                double level = Math.exp(-t * fall);
                if (level < 0.0005) break;
                out[i] += (float) (Math.sin(step * (i - start)) * level * Math.min(1, t * 900) * volume * partials[p + 1]);
            }
        }
    }

    /** A tone that slides between two pitches. Shape 0 is a sine; 1 adds odd harmonics for an edgier sound. */
    static void sweep(float[] out, double at, double length, double fromHz, double toHz, double volume, double shape) {
        int start = (int) (at * RATE);
        int count = (int) (length * RATE);
        double phase = 0;
        for (int i = 0; i < count && start + i < out.length; i++) {
            double t = i / (double) count;
            phase += TAU * fromHz * Math.pow(toHz / fromHz, t) / RATE;
            double wave = Math.sin(phase) + shape * (Math.sin(phase * 3) / 3 + Math.sin(phase * 5) / 5);
            out[start + i] += (float) (wave * volume * edge(t, length));
        }
    }

    /** Filtered noise. The band slides from one center frequency to another. */
    static void noise(float[] out, double at, double length, double fromHz, double toHz, double width, double volume, double decay, int seed) {
        Random random = new Random(seed);
        int start = (int) (at * RATE);
        int count = (int) (length * RATE);
        double low = 0;
        double band = 0;
        for (int i = 0; i < count && start + i < out.length; i++) {
            double t = i / (double) count;
            double f = 2 * Math.sin(Math.PI * Math.min(7000, fromHz * Math.pow(toHz / fromHz, t)) / RATE);
            low += f * band;
            double high = random.nextDouble() * 2 - 1 - low - width * band;
            band += f * high;
            out[start + i] += (float) (band * volume * Math.exp(-t * decay) * edge(t, length));
        }
    }

    /** A soft drum or thud. */
    static void thump(float[] out, double at, double hz, double volume, double decay) {
        int start = (int) (at * RATE);
        double phase = 0;
        for (int i = start; i < out.length; i++) {
            double t = (i - start) / (double) RATE;
            double level = Math.exp(-t * decay);
            if (level < 0.0005) break;
            phase += TAU * hz * (1 + 1.6 * Math.exp(-t * 45)) / RATE;
            out[i] += (float) (Math.sin(phase) * level * Math.min(1, t * 700) * volume);
        }
    }

    /** Short fades at both ends stop clicks. */
    private static double edge(double t, double length) {
        double fade = Math.min(0.5, 0.006 / length);
        return Math.min(1, Math.min(t / fade, (1 - t) / fade));
    }

    /** Scales to a peak level and fades the last 10 ms to silence. */
    static float[] finish(float[] out, double peak) {
        float most = 1e-6f;
        for (float v : out) most = Math.max(most, Math.abs(v));
        int tail = Math.min(out.length, RATE / 100);
        for (int i = 0; i < out.length; i++) {
            out[i] *= (float) (peak / most * Math.min(1.0, (out.length - 1 - i) / (double) tail));
        }
        return out;
    }
}
