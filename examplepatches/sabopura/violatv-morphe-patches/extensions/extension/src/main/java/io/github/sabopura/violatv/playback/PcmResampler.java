package io.github.sabopura.violatv.playback;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Downsamples PCM 16-bit little-endian audio from any sample rate and channel count (typically
 * 48 kHz or 44.1 kHz stereo from Amazon IVS) to 16 kHz mono PCM16 LE for ViolaSub.
 * Keeps fractional phase across calls so chunk boundaries stay smooth.
 */
final class PcmResampler {
    static final int TARGET_RATE = 16_000;
    private double phase;
    private int lastRate;
    private int lastChannels;

    void reset() {
        phase = 0.0;
        lastRate = 0;
        lastChannels = 0;
    }

    /**
     * Converts [byteCount] bytes starting at [source]'s current position without mutating
     * [source]'s position or limit. Returns null if the input is empty or malformed.
     */
    byte[] resample(ByteBuffer source, int byteCount, int sampleRate, int channels) {
        if (source == null || byteCount <= 0 || sampleRate <= 0 || channels <= 0) return null;
        int frameBytes = channels * 2;
        int avail = Math.min(byteCount, source.remaining());
        int inFrames = avail / frameBytes;
        if (inFrames <= 0) return null;

        if (sampleRate != lastRate || channels != lastChannels) {
            phase = 0.0;
            lastRate = sampleRate;
            lastChannels = channels;
        }

        ByteBuffer dup = source.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        int basePos = dup.position();

        // Fast path: already 16 kHz mono
        if (sampleRate == TARGET_RATE && channels == 1) {
            byte[] out = new byte[inFrames * 2];
            dup.get(out, 0, out.length);
            return out;
        }

        // Convert to mono float samples first
        float[] mono = new float[inFrames];
        for (int f = 0; f < inFrames; f++) {
            int offset = basePos + f * frameBytes;
            int sum = 0;
            for (int c = 0; c < channels; c++) {
                sum += dup.getShort(offset + c * 2);
            }
            mono[f] = sum / (float) channels;
        }

        double step = (double) sampleRate / TARGET_RATE;
        int estOut = (int) Math.floor((inFrames - phase) / step) + 1;
        if (estOut <= 0) return null;

        byte[] out = new byte[estOut * 2];
        int outCount = 0;
        double pos = phase;
        while (pos < inFrames && outCount < estOut) {
            int idx = (int) pos;
            double frac = pos - idx;
            float s0 = mono[idx];
            float s1 = (idx + 1 < inFrames) ? mono[idx + 1] : s0;
            int val = Math.round((float) (s0 + (s1 - s0) * frac));
            if (val > 32767) val = 32767;
            else if (val < -32768) val = -32768;
            out[outCount * 2] = (byte) (val & 0xFF);
            out[outCount * 2 + 1] = (byte) ((val >>> 8) & 0xFF);
            outCount++;
            pos += step;
        }
        phase = pos - inFrames;
        if (outCount == 0) return null;
        if (outCount * 2 == out.length) return out;
        byte[] trimmed = new byte[outCount * 2];
        System.arraycopy(out, 0, trimmed, 0, trimmed.length);
        return trimmed;
    }
}
