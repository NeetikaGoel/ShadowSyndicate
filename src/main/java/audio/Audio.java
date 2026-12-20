package audio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Mixes effects and music on its own thread. Every call is safe without an audio device: the game just stays silent.
 * Run with -Dshadow.mute=true to keep sound off.
 */
public final class Audio {
    private static final int BLOCK = 512;
    private static final int MAX_VOICES = 24;

    private static final class Voice {
        final float[] samples;
        final double speed;
        final float volume;
        double at;

        Voice(float[] samples, double speed, double volume) {
            this.samples = samples;
            this.speed = speed;
            this.volume = (float) volume;
        }
    }

    private static final List<Voice> VOICES = new ArrayList<>();
    private static final Map<Track, Score> SCORES = new EnumMap<>(Track.class);
    private static final Set<Track> COMPOSING = EnumSet.noneOf(Track.class);
    private static Track wanted;
    private static Track playing;
    private static int position;
    private static double musicFade;
    private static double tension;
    private static double tensionWanted;
    private static double focus = 1;
    private static double focusWanted = 1;
    private static double musicVolume = 0.36;
    private static double effectsVolume = 0.64;
    private static boolean started;
    private static volatile long blocksPlayed;

    private Audio() { }

    public static synchronized void start() {
        if (started || Boolean.getBoolean("shadow.mute")) return;
        started = true;
        Thread thread = new Thread(Audio::run, "audio");
        thread.setDaemon(true);
        thread.setPriority(Thread.MAX_PRIORITY);
        thread.start();
        if (wanted != null) compose(wanted);
    }

    public static void play(Sound sound) { play(sound, 1, 1); }

    /** Speed changes pitch: 1 is normal, 2 is an octave up. */
    public static synchronized void play(Sound sound, double speed, double volume) {
        float[] samples = sound.samples();
        if (!started || samples == null) return;
        if (VOICES.size() >= MAX_VOICES) VOICES.remove(0);
        VOICES.add(new Voice(samples, speed, volume));
    }

    /** Fades over to another piece. Asking for the one already playing only calms it down. */
    public static synchronized void music(Track track) {
        tensionWanted = 0;
        if (wanted == track) return;
        wanted = track;
        if (started) compose(track);
    }

    /** Writing out a piece takes a moment, so it happens in the background. */
    private static void compose(Track track) {
        if (SCORES.containsKey(track) || !COMPOSING.add(track)) return;
        Thread composer = new Thread(() -> {
            Score score = new Score(track);
            synchronized (Audio.class) {
                SCORES.keySet().removeIf(old -> old != playing && old != wanted && old != Track.MENU);
                SCORES.put(track, score);
                COMPOSING.remove(track);
            }
        }, "composer");
        composer.setDaemon(true);
        composer.setPriority(Thread.MIN_PRIORITY);
        composer.start();
    }

    /** 0 is calm, 1 is a full chase. */
    public static synchronized void tension(double amount) { tensionWanted = amount; }

    /** Goes quiet while the player is in another window. */
    public static synchronized void focused(boolean on) { focusWanted = on ? 1 : 0; }

    /** Volumes from 0 to 100. Squared, because that is closer to how loudness is heard. */
    public static synchronized void volume(int music, int effects) {
        musicVolume = music / 100.0 * music / 100.0;
        effectsVolume = effects / 100.0 * effects / 100.0;
    }

    private static void run() {
        AudioFormat format = new AudioFormat(Synth.RATE, 16, 2, true, false);
        try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
            line.open(format, BLOCK * 6 * 4);
            line.start();
            Sound.prepareAll();
            float[] mix = new float[BLOCK * 2];
            byte[] bytes = new byte[BLOCK * 4];
            while (true) {
                mix(mix);
                for (int i = 0; i < mix.length; i++) {
                    int v = (int) (mix[i] * 32767);
                    bytes[i * 2] = (byte) v;
                    bytes[i * 2 + 1] = (byte) (v >> 8);
                }
                line.write(bytes, 0, bytes.length);
                blocksPlayed++;
            }
        } catch (Exception | LinkageError e) {
            System.err.println("Sound is off: " + e.getMessage());
            synchronized (Audio.class) {
                started = false;
                VOICES.clear();
            }
        }
    }

    /** Fills one block of interleaved stereo between -1 and 1. */
    static synchronized void mix(float[] out) {
        int frames = out.length / 2;
        double dt = frames / (double) Synth.RATE;
        Arrays.fill(out, 0);

        // The old piece keeps playing until the new one has been written.
        if (playing != wanted && SCORES.containsKey(wanted)) {
            musicFade = Math.max(0, musicFade - dt / 0.5);
            if (musicFade == 0) {
                playing = wanted;
                position = 0;
                tension = 0;
            }
        } else {
            musicFade = Math.min(1, musicFade + dt / 1.2);
        }
        double focusBefore = focus;
        focus += Math.max(-dt * 4, Math.min(dt * 4, focusWanted - focus));
        tension += Math.max(-dt / 2.5, Math.min(dt / 0.4, tensionWanted - tension));

        Score score = playing == null ? null : SCORES.get(playing);
        if (score != null) {
            float calm = (float) (musicVolume * musicFade * (1 - 0.35 * tension) * 1.5);
            float tense = (float) (musicVolume * musicFade * tension * 1.5);
            for (int i = 0; i < out.length; i++) {
                out[i] = score.calm[position] * calm + score.tension[position] * tense;
                if (++position == score.calm.length) position = 0;
            }
        }
        for (Iterator<Voice> it = VOICES.iterator(); it.hasNext();) {
            Voice voice = it.next();
            float volume = (float) (voice.volume * effectsVolume);
            for (int i = 0; i < frames; i++) {
                int at = (int) voice.at;
                if (at >= voice.samples.length - 1) break;
                float part = (float) (voice.at - at);
                float v = (voice.samples[at] * (1 - part) + voice.samples[at + 1] * part) * volume;
                out[i * 2] += v;
                out[i * 2 + 1] += v;
                voice.at += voice.speed;
            }
            if (voice.at >= voice.samples.length - 1) it.remove();
        }
        for (int i = 0; i < out.length; i++) {
            double v = out[i] * (focusBefore + (focus - focusBefore) * i / out.length);
            out[i] = (float) (Math.abs(v) < 0.7 ? v : Math.signum(v) * (0.7 + 0.29 * Math.tanh((Math.abs(v) - 0.7) / 0.29)));
        }
    }

    /** For tests: runs the mixer without a device. */
    static synchronized void offline(boolean on) { started = on; }
    static synchronized boolean isOn() { return started; }
    static long blocksPlayed() { return blocksPlayed; }
    static synchronized boolean isReady(Track track) { return SCORES.containsKey(track); }
}
