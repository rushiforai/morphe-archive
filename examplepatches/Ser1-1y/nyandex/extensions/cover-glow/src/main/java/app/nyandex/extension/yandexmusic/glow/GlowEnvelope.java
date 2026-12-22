/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.extension.yandexmusic.glow;

import java.nio.ByteBuffer;

/**
 * Turns the 16-bit PCM the player sends to the sound card into a beat pulse.
 *
 * <p>The playback thread calls {@link #write} (or {@link #skip} while nothing is shown): the sound
 * is cut into blocks of {@link #BLOCK_MS} ms and the level of each block is kept, by its position
 * in the stream. The sound card plays a block some hundred milliseconds after it was written, so
 * the UI thread calls {@link #advance} with the frame that is heard now: the blocks up to it go
 * through a follower with a fast attack and a slow release.
 *
 * <p>Plain Java without Android classes, so the unit tests run it on the build machine.
 */
final class GlowEnvelope {
    static final int BLOCK_MS = 10;
    /** Blocks kept: about 20 seconds, more than any sound card buffer. A power of two. */
    static final int BLOCKS = 2048;
    /** Pulses kept for the outer rings, which repeat the inner one later. A power of two. */
    static final int HISTORY = 64;

    private static final int MASK = BLOCKS - 1;
    private static final float UNKNOWN = -1f;
    private static final int NOWHERE = Integer.MIN_VALUE;

    /** Kick drums and bass sit below this; they get the larger share of a block's level. */
    private static final float BASS_HZ = 150f;
    private static final float BASS_SHARE = 1.5f;
    private static final float FULL_SHARE = 0.35f;

    /** The loudest recent block is the reference level; it is forgotten in about 6 seconds. */
    private static final float PEAK_DECAY = decay(6000);
    /** Blocks quieter than this (about -34 dB) are not amplified up to the reference. */
    private static final float FLOOR = 0.02f;
    /** The usual level of the last moments: it rises in 150 ms and falls in 400 ms. */
    private static final float USUAL_UP = 1f - decay(150);
    private static final float USUAL_DOWN = 1f - decay(400);
    /** A block this much above the usual level is a beat. */
    private static final float HIT_GAIN = 1.8f;
    private static final float HIT_THRESHOLD = 0.08f;
    /** Fast attack: 70 % of the way in one block. Slow release: 260 ms. */
    private static final float ATTACK = 0.7f;
    private static final float RELEASE = decay(260);
    private static final float BODY_UP = 1f - decay(80);
    private static final float BODY_DOWN = 1f - decay(700);

    /** The clock may step back by this many blocks without the follower starting over. */
    private static final int REWIND = 50;
    /** A step forward longer than this (a seek, a resume) starts the follower over. */
    private static final int JUMP = 100;
    /** Blocks replayed before the new position, so the reference level is known at once. */
    private static final int WARM_UP = 60;

    // Written by the playback thread.
    private final float[] levels = new float[BLOCKS];
    private final int[] ids = new int[BLOCKS];
    private int rate;
    private int channels;
    private int frameBytes;
    private int hop;
    private float bassStep;
    private float low1;
    private float low2;
    private float bassSum;
    private float fullSum;
    private int inBlock;
    private int block;
    private boolean tainted;
    private int generation;

    // Read by the UI thread.
    private final float[] history = new float[HISTORY];
    private int historyAt;
    private int followed = -1;
    private int cursor = NOWHERE;
    private boolean known;
    private float peak;
    private float usual;
    private float pulse;
    private float body;

    GlowEnvelope() {
        java.util.Arrays.fill(ids, NOWHERE);
    }

    private static float decay(float milliseconds) {
        return (float) Math.exp(-BLOCK_MS / milliseconds);
    }

    /** A new stream starts at frame 0 with this format. */
    synchronized void configure(int sampleRate, int channelCount) {
        rate = sampleRate;
        channels = channelCount;
        frameBytes = 2 * channelCount;
        hop = Math.max(1, sampleRate * BLOCK_MS / 1000);
        bassStep = 1f - (float) Math.exp(-2 * Math.PI * BASS_HZ / sampleRate);
        low1 = 0;
        low2 = 0;
        bassSum = 0;
        fullSum = 0;
        inBlock = 0;
        block = 0;
        tainted = false;
        java.util.Arrays.fill(ids, NOWHERE);
        generation++;
    }

    synchronized int rate() {
        return rate;
    }

    /** The sound card took {@code length} bytes of 16-bit PCM that start at {@code offset} of the buffer. */
    synchronized void write(ByteBuffer data, int offset, int length) {
        if (hop == 0) return;
        int count = length / frameBytes;
        boolean stereo = channels > 1;
        int index = offset;
        for (int i = 0; i < count; i++) {
            int sample = data.getShort(index);
            if (stereo) sample = (sample + data.getShort(index + 2)) >> 1;
            index += frameBytes;
            float value = sample * (1f / 32768f);
            low1 += bassStep * (value - low1);
            low2 += bassStep * (low1 - low2);
            bassSum += low2 * low2;
            fullSum += value * value;
            if (++inBlock == hop) finishBlock();
        }
    }

    /** The same as {@link #write} when nobody looks: the position moves on, the sound is not measured. */
    synchronized void skip(long length) {
        if (hop == 0) return;
        long frames = (long) block * hop + inBlock + length / frameBytes;
        block = (int) (frames / hop);
        inBlock = (int) (frames % hop);
        bassSum = 0;
        fullSum = 0;
        // The block that is under way has a hole in it.
        tainted = inBlock != 0;
    }

    private void finishBlock() {
        if (!tainted) {
            int slot = block & MASK;
            levels[slot] = BASS_SHARE * (float) Math.sqrt(bassSum / hop) + FULL_SHARE * (float) Math.sqrt(fullSum / hop);
            ids[slot] = block;
        }
        tainted = false;
        bassSum = 0;
        fullSum = 0;
        inBlock = 0;
        block++;
    }

    private float level(int index) {
        int slot = index & MASK;
        return index >= 0 && ids[slot] == index ? levels[slot] : UNKNOWN;
    }

    /**
     * Follow the sound up to {@code frame}, the frame that is heard now.
     *
     * @return whether the level at that frame is known; if not, the pulse just fades.
     */
    synchronized boolean advance(long frame) {
        if (hop == 0 || frame < 0) return false;
        if (followed != generation) {
            followed = generation;
            cursor = NOWHERE;
        }
        int target = (int) (frame / hop);
        if (cursor == NOWHERE || target < cursor - REWIND || target > cursor + JUMP) {
            peak = 0;
            usual = 0;
            pulse = 0;
            body = 0;
            java.util.Arrays.fill(history, 0);
            cursor = target - WARM_UP;
            settle(cursor, target);
        }
        while (cursor < target) {
            cursor++;
            known = step(level(cursor));
        }
        return known;
    }

    /**
     * Start the levels from the blocks that are about to be replayed: music that was already
     * playing is not one big beat, and its first beats are not lost to a reference level of zero.
     */
    private void settle(int from, int to) {
        float loudest = 0;
        float sum = 0;
        int count = 0;
        for (int index = from + 1; index <= to; index++) {
            float level = level(index);
            if (level < 0) continue;
            loudest = Math.max(loudest, level);
            sum += level;
            count++;
        }
        if (count == 0) return;
        peak = loudest;
        usual = Math.min(1f, sum / count / Math.max(peak, FLOOR));
        body = usual;
    }

    private boolean step(float level) {
        boolean measured = level >= 0;
        if (measured) {
            peak = Math.max(level, peak * PEAK_DECAY);
            float relative = Math.min(1f, level / Math.max(peak, FLOOR));
            float hit = Math.max(0f, Math.min(1f, (relative - usual) * HIT_GAIN - HIT_THRESHOLD));
            usual += (relative - usual) * (relative > usual ? USUAL_UP : USUAL_DOWN);
            pulse = hit > pulse ? pulse + (hit - pulse) * ATTACK : pulse * RELEASE;
            body += (relative - body) * (relative > body ? BODY_UP : BODY_DOWN);
        } else {
            pulse *= RELEASE;
            body *= 1f - BODY_DOWN;
        }
        history[historyAt++ & (HISTORY - 1)] = pulse;
        return measured;
    }

    /** The beat pulse, 0..1, as it was {@code blocksAgo} blocks before the frame of {@link #advance}. */
    synchronized float pulse(int blocksAgo) {
        return history[(historyAt - 1 - Math.min(blocksAgo, HISTORY - 1)) & (HISTORY - 1)];
    }

    /** How loud the music is against its recent maximum, 0..1; it changes slowly. */
    synchronized float body() {
        return body;
    }
}
