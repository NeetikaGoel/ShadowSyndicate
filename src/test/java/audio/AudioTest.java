package audio;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.Arrays;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import world.LevelDefinition;

/** Checks every sound and piece of music without playing it. Pass a folder to also write them as WAV files. */
public final class AudioTest {
    public static void main(String[] args) throws Exception {
        File folder = args.length > 0 ? new File(args[0]) : null;
        if (folder != null) folder.mkdirs();

        long start = System.nanoTime();
        Sound.prepareAll();
        for (Sound sound : Sound.values()) {
            float[] samples = sound.samples();
            check(sound.name(), samples, 0.1f, 0.75f);
            float last = samples[samples.length - 1];
            if (Math.abs(last) > 0.001) throw new AssertionError(sound + " ends with a click");
            if (folder != null) write(new File(folder, "fx-" + sound + ".wav"), samples, 1);
        }
        System.out.printf("  ok    %d effects are audible, unclipped and end cleanly (%d ms)%n", Sound.values().length, (System.nanoTime() - start) / 1_000_000);

        for (LevelDefinition.Theme theme : LevelDefinition.Theme.values()) Track.valueOf(theme.name());
        long slowest = 0;
        for (Track track : Track.values()) {
            start = System.nanoTime();
            Score score = new Score(track);
            slowest = Math.max(slowest, (System.nanoTime() - start) / 1_000_000);
            check(track + " calm", score.calm, 0.2f, 0.96f);
            check(track + " tension", score.tension, 0.2f, 0.96f);
            seam(track + " calm", score.calm);
            seam(track + " tension", score.tension);
            if (score.calm.length != score.tension.length) throw new AssertionError(track + " layers differ in length");
            if (folder != null) {
                write(new File(folder, "music-" + track + ".wav"), score.calm, 2);
                write(new File(folder, "chase-" + track + ".wav"), score.tension, 2);
            }
        }
        System.out.printf("  ok    %d pieces loop without a seam, slowest to write %d ms%n", Track.values().length, slowest);

        mixer();
        device();
        System.out.println("AUDIO TEST PASSED");
    }

    /** Runs the live mixer at full volume through a whole chase. */
    private static void mixer() throws Exception {
        Audio.offline(true);
        Audio.volume(100, 100);
        Audio.music(Track.VAULT);
        for (int i = 0; i < 400 && !Audio.isReady(Track.VAULT); i++) Thread.sleep(25);
        float[] block = new float[1024];
        double calm = 0;
        double chase = 0;
        float most = 0;
        float jump = 0;
        float before = 0;
        for (int i = 0; i < 800; i++) {
            if (i == 400) Audio.tension(1);
            if (i % 40 == 0) Audio.play(Sound.values()[i / 40 % Sound.values().length], 1.1, 1);
            Audio.mix(block);
            for (int k = 0; k < block.length; k += 2) {
                most = Math.max(most, Math.abs(block[k]));
                jump = Math.max(jump, Math.abs(block[k] - before));
                before = block[k];
                if (i >= 200 && i < 400) calm += block[k] * block[k];
                if (i >= 600) chase += block[k] * block[k];
            }
        }
        if (calm == 0) throw new AssertionError("The mixer is silent");
        if (chase < calm * 1.1) throw new AssertionError("A chase should sound more intense");
        if (most > 1) throw new AssertionError("The mixer clips at " + most);
        Audio.focused(false);
        for (int i = 0; i < 60; i++) Audio.mix(block);
        for (float v : block) if (Math.abs(v) > 0.001) throw new AssertionError("Losing focus should silence the game");
        Audio.focused(true);
        Audio.volume(0, 0);
        Audio.mix(block);
        for (float v : block) if (v != 0) throw new AssertionError("Zero volume should be silent");
        System.out.printf("  ok    mixer never clips (peak %.2f), chase layer rises, focus and zero volume go silent%n", most);
    }

    /** Opens the real sound device with the volume at zero. A computer without one must not break the game. */
    private static void device() throws Exception {
        Audio.offline(false);
        Audio.start();
        long start = System.nanoTime();
        while (Audio.isOn() && Audio.blocksPlayed() < 80 && System.nanoTime() - start < 8e9) Thread.sleep(20);
        if (!Audio.isOn()) {
            System.out.println("  note  no sound device here, the game stays silent");
        } else if (Audio.blocksPlayed() < 80) {
            throw new AssertionError("The sound device is stuck after " + Audio.blocksPlayed() + " blocks");
        } else {
            System.out.printf("  ok    the sound device is running, first second played within %.1f s%n", (System.nanoTime() - start) / 1e9);
        }
    }

    private static void check(String name, float[] samples, float least, float limit) {
        float most = 0;
        for (float v : samples) {
            if (Float.isNaN(v) || Float.isInfinite(v)) throw new AssertionError(name + " has a broken sample");
            most = Math.max(most, Math.abs(v));
        }
        if (most < least || most > limit) throw new AssertionError(name + " peaks at " + most);
    }

    /** The step from the last sample to the first must not stand out from the steps inside the loop. */
    private static void seam(String name, float[] loop) {
        int size = loop.length / 2;
        float[] steps = new float[size - 1];
        for (int i = 0; i < size - 1; i++) steps[i] = Math.abs(loop[i * 2 + 2] - loop[i * 2]);
        float seam = Math.abs(loop[0] - loop[loop.length - 2]);
        Arrays.sort(steps);
        if (seam > steps[(int) (size * 0.9995)]) throw new AssertionError(name + " clicks when it loops: " + seam);
    }

    private static void write(File file, float[] samples, int channels) throws Exception {
        byte[] bytes = new byte[samples.length * 2];
        for (int i = 0; i < samples.length; i++) {
            int v = (int) (samples[i] * 32767);
            bytes[i * 2] = (byte) v;
            bytes[i * 2 + 1] = (byte) (v >> 8);
        }
        AudioFormat format = new AudioFormat(Synth.RATE, 16, channels, true, false);
        try (AudioInputStream in = new AudioInputStream(new ByteArrayInputStream(bytes), format, samples.length / channels)) {
            AudioSystem.write(in, AudioFileFormat.Type.WAVE, file);
        }
    }
}
