package io.github.sabopura.violatv.playback;

import java.nio.ByteBuffer;

/**
 * Downsamples PCM 16-bit little-endian audio from any sample rate and channel count (typically
 * 48 kHz or 44.1 kHz stereo from Amazon IVS) to 16 kHz mono without mutating the source ByteBuffer.
 * Reuses internal float[] buffers to eliminate per-20ms heap churn and applies a 3-sample boxcar
 * anti-aliasing low-pass filter ((s0 + s1 + s2) / 3f) on the standard 48 kHz -> 16 kHz (3:1) ratio.
 */
final class PcmResampler {
    static final int TARGET_RATE = 16_000;
    private static final float INV_32768 = 1.0f / 32768.0f;

    private double phase;
    private int lastRate;
    private int lastChannels;
    private float carry0;
    private float carry1;
    private int carryCount;
    private float[] monoScratch = new float[0];
    private float[] outScratch = new float[0];

    void reset() {
        phase = 0.0;
        lastRate = 0;
        lastChannels = 0;
        carry0 = 0f;
        carry1 = 0f;
        carryCount = 0;
    }

    static int maxOutputSamples(int byteCount, int sampleRate, int channels) {
        if (byteCount <= 0 || sampleRate <= 0 || channels <= 0) return 0;
        int inFrames = byteCount / (channels * 2);
        if (inFrames <= 0) return 0;
        if (sampleRate == TARGET_RATE) return inFrames;
        if (sampleRate == TARGET_RATE * 3) return (inFrames + 2) / 3 + 1;
        return (int) Math.ceil((inFrames * (double) TARGET_RATE) / sampleRate) + 2;
    }

    /**
     * Resamples [byteCount] bytes starting at [source]'s current position into caller-provided
     * [out] (normalized [-1.0, 1.0] mono 16 kHz floats) without mutating [source] or allocating
     * heap memory once internal scratch capacity is warm. Returns the number of samples written.
     */
    int resample(ByteBuffer source, int byteCount, int sampleRate, int channels, float[] out) {
        if (source == null || out == null || out.length == 0 || byteCount <= 0 || sampleRate <= 0 || channels <= 0) {
            return 0;
        }
        int frameBytes = channels * 2;
        int avail = Math.min(byteCount, source.remaining());
        int inFrames = avail / frameBytes;
        if (inFrames <= 0) return 0;

        if (sampleRate != lastRate || channels != lastChannels) {
            phase = 0.0;
            carry0 = 0f;
            carry1 = 0f;
            carryCount = 0;
            lastRate = sampleRate;
            lastChannels = channels;
        }

        int basePos = source.position();

        // Fast path: already 16 kHz
        if (sampleRate == TARGET_RATE) {
            int n = Math.min(inFrames, out.length);
            for (int f = 0; f < n; f++) {
                out[f] = readMonoFrame(source, basePos + f * frameBytes, channels);
            }
            return n;
        }

        // Standard 48 kHz -> 16 kHz (3:1) path: 3-sample boxcar anti-aliasing low-pass average
        if (sampleRate == TARGET_RATE * 3) {
            int total = carryCount + inFrames;
            ensureMonoCapacity(total);
            float[] mono = monoScratch;
            if (carryCount >= 1) mono[0] = carry0;
            if (carryCount == 2) mono[1] = carry1;
            for (int f = 0; f < inFrames; f++) {
                mono[carryCount + f] = readMonoFrame(source, basePos + f * frameBytes, channels);
            }
            int groups = Math.min(total / 3, out.length);
            int idx = 0;
            for (int g = 0; g < groups; g++, idx += 3) {
                out[g] = (mono[idx] + mono[idx + 1] + mono[idx + 2]) / 3.0f;
            }
            int rem = total - idx;
            if (rem == 1) {
                carry0 = mono[idx];
                carryCount = 1;
            } else if (rem >= 2) {
                carry0 = mono[total - 2];
                carry1 = mono[total - 1];
                carryCount = 2;
            } else {
                carryCount = 0;
            }
            return groups;
        }

        // Arbitrary sample rate (e.g. 44.1 kHz): fractional-phase linear interpolation on reusable scratch
        ensureMonoCapacity(inFrames);
        float[] mono = monoScratch;
        for (int f = 0; f < inFrames; f++) {
            mono[f] = readMonoFrame(source, basePos + f * frameBytes, channels);
        }
        double step = (double) sampleRate / TARGET_RATE;
        int outCount = 0;
        double pos = phase;
        while (pos < inFrames && outCount < out.length) {
            int idx = (int) pos;
            float frac = (float) (pos - idx);
            float s0 = mono[idx];
            float s1 = (idx + 1 < inFrames) ? mono[idx + 1] : s0;
            out[outCount++] = s0 + (s1 - s0) * frac;
            pos += step;
        }
        phase = Math.max(0.0, pos - inFrames);
        return outCount;
    }

    /**
     * Converts [byteCount] bytes starting at [source]'s current position into 16 kHz mono PCM16 LE
     * without mutating [source]'s position or limit. Returns null if the input produces no output samples.
     */
    byte[] resample(ByteBuffer source, int byteCount, int sampleRate, int channels) {
        if (source == null || byteCount <= 0 || sampleRate <= 0 || channels <= 0) return null;
        int avail = Math.min(byteCount, source.remaining());
        int needed = maxOutputSamples(avail, sampleRate, channels);
        if (needed <= 0) return null;
        if (outScratch.length < needed) {
            outScratch = new float[needed];
        }
        int count = resample(source, avail, sampleRate, channels, outScratch);
        if (count <= 0) return null;
        byte[] pcm = new byte[count * 2];
        for (int i = 0; i < count; i++) {
            int val = Math.max(-32768, Math.min(32767, Math.round(outScratch[i] * 32768.0f)));
            pcm[i * 2] = (byte) (val & 0xFF);
            pcm[i * 2 + 1] = (byte) ((val >>> 8) & 0xFF);
        }
        return pcm;
    }

    private void ensureMonoCapacity(int minLength) {
        if (monoScratch.length < minLength) {
            monoScratch = new float[minLength];
        }
    }

    private static float readMonoFrame(ByteBuffer buf, int byteOffset, int channels) {
        if (channels == 1) {
            return readShortLe(buf, byteOffset) * INV_32768;
        }
        if (channels == 2) {
            int l = readShortLe(buf, byteOffset);
            int r = readShortLe(buf, byteOffset + 2);
            return ((l + r) * 0.5f) * INV_32768;
        }
        int sum = 0;
        for (int c = 0; c < channels; c++) {
            sum += readShortLe(buf, byteOffset + c * 2);
        }
        return (sum / (float) channels) * INV_32768;
    }

    private static short readShortLe(ByteBuffer buf, int index) {
        return (short) ((buf.get(index) & 0xFF) | (buf.get(index + 1) << 8));
    }
}
