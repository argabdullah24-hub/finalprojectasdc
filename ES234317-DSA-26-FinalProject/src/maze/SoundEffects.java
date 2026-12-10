/* 
ES234317-Algorithm and Data Structures
Semester Ganjil, 2024/2025
Group Capstone Project
Group #1
1 - 5026251172 - Irwan Maulana 1
2 - 5026251147 - Aryansyah Achmad Fathi Robbani 2
3 - 5026251189 - Arga Abdullah Firdhany 3
*/

package maze;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Pure-Java synthesized sound effects using javax.sound.sampled (no external assets).
 */
final class SoundEffects {
    private static final float SAMPLE_RATE = 44100f;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);

    private volatile boolean enabled = true;
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "maze-audio");
        t.setDaemon(true);
        return t;
    });

    boolean isEnabled() {
        return enabled;
    }

    void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    void playStep() {
        if (!enabled) return;
        playAsync(() -> {
            double totalSeconds = 0.17;
            double[] mix = new double[(int) (SAMPLE_RATE * totalSeconds)];
            addTone(mix, 587.33, 0.0, 0.10, 0.14, Wave.TRIANGLE);
            addTone(mix, 880.0, 0.045, 0.12, 0.09, Wave.SINE);
            writePcm(mix);
        });
    }

    void playBlocked() {
        if (!enabled) return;
        playAsync(() -> {
            double duration = 0.18;
            int samples = (int) (SAMPLE_RATE * duration);
            double[] mix = new double[samples];
            double phase = 0;
            for (int i = 0; i < samples; i++) {
                double t = i / SAMPLE_RATE;
                double progress = t / duration;
                double freq = 196.0 * Math.pow(130.0 / 196.0, Math.min(1.0, t / 0.16));
                phase += 2.0 * Math.PI * freq / SAMPLE_RATE;
                double env = envelope(t, duration, 0.015);
                mix[i] = Math.sin(phase) * env * 0.18 * (1.0 - 0.15 * progress);
            }
            writePcm(mix);
        });
    }

    void playVictory() {
        if (!enabled) return;
        playAsync(() -> {
            double[] notes = {523.25, 659.25, 783.99, 1046.5};
            double totalSeconds = (notes.length - 1) * 0.075 + 0.30;
            double[] mix = new double[(int) (SAMPLE_RATE * totalSeconds)];
            for (int i = 0; i < notes.length; i++) {
                addTone(mix, notes[i], i * 0.075, 0.28, 0.11, Wave.SINE);
            }
            writePcm(mix);
        });
    }

    void playRestart() {
        if (!enabled) return;
        playAsync(() -> {
            double totalSeconds = 0.24;
            double[] mix = new double[(int) (SAMPLE_RATE * totalSeconds)];
            addTone(mix, 783.99, 0.0, 0.13, 0.10, Wave.SINE);
            addTone(mix, 523.25, 0.08, 0.15, 0.10, Wave.SINE);
            writePcm(mix);
        });
    }

    private enum Wave {
        SINE,
        TRIANGLE
    }

    @FunctionalInterface
    private interface AudioTask {
        void run() throws Exception;
    }

    private void playAsync(AudioTask task) {
        if (!enabled) return;
        executor.execute(() -> {
            try {
                task.run();
            } catch (Exception ignored) {
                // Gracefully ignore audio errors on headless or muted systems.
            }
        });
    }

    private static void addTone(
            double[] mix,
            double freq,
            double startSeconds,
            double durationSeconds,
            double volume,
            Wave wave) {
        int startSample = (int) (startSeconds * SAMPLE_RATE);
        int count = (int) (durationSeconds * SAMPLE_RATE);
        for (int i = 0; i < count && startSample + i < mix.length; i++) {
            double t = i / SAMPLE_RATE;
            double phase = (t * freq) % 1.0;
            double sample = switch (wave) {
                case SINE -> Math.sin(2.0 * Math.PI * phase);
                case TRIANGLE -> 4.0 * Math.abs(phase - 0.5) - 1.0;
            };
            mix[startSample + i] += sample * envelope(t, durationSeconds, 0.012) * volume;
        }
    }

    private static double envelope(double t, double duration, double attack) {
        if (t < attack) {
            return t / attack;
        }
        double decay = (t - attack) / Math.max(0.001, duration - attack);
        return Math.max(0.0, Math.exp(-decay * 4.5));
    }

    private static void writePcm(double[] mix) throws Exception {
        byte[] buffer = new byte[mix.length * 2];
        for (int i = 0; i < mix.length; i++) {
            double clamped = Math.max(-0.95, Math.min(0.95, mix[i]));
            short pcm = (short) (clamped * Short.MAX_VALUE);
            buffer[i * 2] = (byte) (pcm & 0xFF);
            buffer[i * 2 + 1] = (byte) ((pcm >> 8) & 0xFF);
        }
        try (SourceDataLine line = AudioSystem.getSourceDataLine(FORMAT)) {
            line.open(FORMAT, buffer.length);
            line.start();
            line.write(buffer, 0, buffer.length);
            line.drain();
        }
    }
}
