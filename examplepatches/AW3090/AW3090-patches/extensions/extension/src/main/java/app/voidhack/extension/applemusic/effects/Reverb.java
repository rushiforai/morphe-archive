package app.voidhack.extension.applemusic.effects;

/**
 * Eight-line feedback delay network for interleaved stereo float PCM.
 * Java port of crates/am-audio/src/effect.rs from
 * cheditx/apple-music-rust by cheditx and contributors, Copyright (c) 2026
 * apple-music-rust contributors (MIT License), after J. Stautner and M. Puckette,, with its delay modulation,
 * input diffusion, pre-delay and bass cut. Not thread-safe.
 */
public final class Reverb {
    private static final float[] DELAYS = {
        0.0371f, 0.0413f, 0.0467f, 0.0539f, 0.0593f, 0.0679f, 0.0743f, 0.0831f};

    private final float[][] lines = new float[8][];
    private final int[] at = new int[8];
    private final float[] soft = new float[8];
    private final float[] echo = new float[8];
    private final float soften;
    private final float approach;
    private static final float[] SCATTER = {0.0047f, 0.0036f, 0.0127f, 0.0093f};
    private static final float BEFORE = 0.018f;
    private static final float DRIFT = 0.00025f;
    private static final int PACE = 32;

    private final int rate;
    private final float deepen;
    private final float[] before;
    private final float[][] scatter = new float[4][];
    private final int[] scatterAt = new int[4];
    private final float[] length = new float[8];
    private final float[] slope = new float[8];
    private final double[] phase = new double[8];
    private int beforeAt;
    private int pace;
    private float deep;
    private float amount;

    public Reverb(int sampleRate) {
        rate = sampleRate;
        for (int i = 0; i < 8; i++) {
            lines[i] = new float[(int) Math.ceil((DELAYS[i] + DRIFT * 2) * sampleRate) + 4];
            length[i] = DELAYS[i] * sampleRate;
            phase[i] = i * 0.79;
        }
        for (int i = 0; i < 4; i++) scatter[i] = new float[Math.max(1, (int) (SCATTER[i] * sampleRate))];
        before = new float[Math.max(1, (int) (BEFORE * sampleRate))];
        deepen = (float) (1 - Math.exp(-2 * Math.PI * 140 / sampleRate));
        soften = (float) (1 - Math.exp(-2 * Math.PI * 5200 / sampleRate));
        approach = (float) (1 - Math.exp(-1 / (0.06 * sampleRate)));
    }

    /** Processes {@code frames} stereo frames in place; {@code asked} is 0..1. */
    public void process(float[] sound, int frames, float asked) {
        asked = asked > 0 ? Math.min(asked, 1) : 0;
        float decay = 1.2f + 3.6f * Math.max(asked, amount);
        float[] gains = new float[8];
        for (int i = 0; i < 8; i++) gains[i] = (float) Math.pow(10, -3 * DELAYS[i] / decay);
        for (int frame = 0; frame < frames; frame++) {
            float left = sound[frame * 2];
            float right = sound[frame * 2 + 1];
            amount += (asked - amount) * approach;
            if (asked == 0 && amount < 1e-4f) amount = 0;
            if (pace == 0) {
                for (int i = 0; i < 8; i++) {
                    phase[i] = (phase[i] + 2 * Math.PI * (0.31 + 0.083 * i) * PACE / rate) % (2 * Math.PI);
                    float goal = (DELAYS[i] + DRIFT * (float) Math.sin(phase[i])) * rate;
                    slope[i] = (goal - length[i]) / PACE;
                }
            }
            pace = (pace + 1) % PACE;

            float middle = (left + right) * 0.5f * (float) Math.sqrt(amount);
            deep += (middle - deep) * deepen;
            // Ring buffers: read the oldest sample, then overwrite it.
            float inside = before[beforeAt];
            before[beforeAt] = middle - deep;
            beforeAt = (beforeAt + 1) % before.length;
            for (int i = 0; i < 4; i++) {
                float held = scatter[i][scatterAt[i]];
                float next = inside - held * 0.62f;
                scatter[i][scatterAt[i]] = next;
                scatterAt[i] = (scatterAt[i] + 1) % scatter[i].length;
                inside = held + next * 0.62f;
            }
            for (int i = 0; i < 8; i++) {
                length[i] += slope[i];
                // Fractional read, so the moving delay makes no clicks.
                float steps = length[i] - 1;
                int whole = (int) steps;
                int size = lines[i].length;
                float near = lines[i][(at[i] - 1 - whole + size * 2) % size];
                float far = lines[i][(at[i] - 2 - whole + size * 2) % size];
                float read = near + (far - near) * (steps - whole);
                soft[i] += (read * gains[i] - soft[i]) * soften;
                echo[i] = soft[i];
            }
            float wideLeft = echo[0] - echo[2] + echo[4] - echo[6];
            float wideRight = echo[1] - echo[3] + echo[5] - echo[7];
            // Hadamard mixing: every line hears all the others.
            for (int half = 4; half > 0; half >>= 1) {
                for (int i = 0; i < 8; i++) {
                    if ((i & half) != 0) continue;
                    float a = echo[i], b = echo[i + half];
                    echo[i] = a + b;
                    echo[i + half] = a - b;
                }
            }
            for (int i = 0; i < 8; i++) {
                lines[i][at[i]] = echo[i] * 0.35355339f + (i % 2 == 0 ? inside : -inside) * 0.35f + 1e-18f;
                at[i] = (at[i] + 1) % lines[i].length;
            }
            float near = 1 - 0.28f * amount;
            // Once switched off the dry signal passes unchanged.
            if (amount == 0) continue;
            sound[frame * 2] = left * near + wideLeft;
            sound[frame * 2 + 1] = right * near + wideRight;
        }
    }
}
