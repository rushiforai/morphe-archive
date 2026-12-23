/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Sound for Read as text (#124): a decoder's chunks, at whatever rate and channel count the file
 * has, turned into the 16 kHz mono 16-bit sound the phone's speech recognizer is handed. Pure
 * arithmetic, so the tests run it as is.
 */
final class VoicePcm {
    private VoicePcm() {}

    /** The rate the recognizer is told the sound has. */
    static final int RATE = 16000;

    /**
     * Turns interleaved frames at one rate into mono at another, carrying its place from one chunk
     * to the next so chunk edges never click or drift. Going down, two gentle low-pass stages run
     * first so what's above the new rate's range doesn't fold back in as noise.
     */
    static final class Resampler {
        final int from;
        final int channels;
        final int to;
        private final double step;
        private final float smooth;
        private float low1;
        private float low2;
        /** The last mono sample of the chunk before, at place 0; this chunk's first is at place 1. */
        private float previous;
        /** Where the next output sample sits, counted in input samples from {@link #previous}. */
        private double place = 1;

        Resampler(int from, int channels, int to) {
            if (from <= 0 || channels <= 0 || to <= 0) throw new IllegalArgumentException(from + " Hz, " + channels + " channels to " + to + " Hz");
            this.from = from;
            this.channels = channels;
            this.to = to;
            this.step = (double) from / to;
            // A one-pole stage with its corner a bit under the new rate's top.
            this.smooth = from > to ? (float) (1 - Math.exp(-2 * Math.PI * 0.45 * to / 2 / from)) : 1f;
        }

        /** How many output samples {@code frames} input frames can make at most. */
        int room(int frames) {
            return (int) Math.ceil(frames / step) + 2;
        }

        /**
         * Adds {@code frames} interleaved frames of {@code samples} (each in -1..1) and writes the
         * mono output into {@code out}, returning how many it wrote. {@code out} holds {@link #room}.
         */
        int push(float[] samples, int frames, short[] out) {
            float[] mono = new float[frames];
            for (int frame = 0; frame < frames; frame++) {
                float sum = 0;
                for (int channel = 0; channel < channels; channel++) sum += samples[frame * channels + channel];
                float value = sum / channels;
                if (smooth < 1f) {
                    low1 += smooth * (value - low1);
                    low2 += smooth * (low1 - low2);
                    value = low2;
                }
                mono[frame] = value;
            }
            int written = 0;
            // A place past the last frame waits for the next chunk, which has the sample after it.
            while (place < frames) {
                int whole = (int) place;
                double part = place - whole;
                float a = whole == 0 ? previous : mono[whole - 1];
                float b = mono[whole];
                out[written++] = toShort(a + (float) ((b - a) * part));
                place += step;
            }
            if (frames > 0) {
                place -= frames;
                previous = mono[frames - 1];
            }
            return written;
        }
    }

    /** Reads a decoder's 16-bit chunk (in the phone's byte order) as samples in -1..1. */
    static int fromPcm16(ByteBuffer chunk, int bytes, float[] into) {
        ByteBuffer pcm = chunk.duplicate().order(ByteOrder.nativeOrder());
        int count = bytes / 2;
        int start = pcm.position();
        for (int i = 0; i < count; i++) into[i] = pcm.getShort(start + i * 2) / 32768f;
        return count;
    }

    /** Reads a decoder's float chunk (in the phone's byte order) as samples. */
    static int fromFloat(ByteBuffer chunk, int bytes, float[] into) {
        ByteBuffer pcm = chunk.duplicate().order(ByteOrder.nativeOrder());
        int count = bytes / 4;
        int start = pcm.position();
        for (int i = 0; i < count; i++) into[i] = pcm.getFloat(start + i * 4);
        return count;
    }

    /** One sample as 16 bits, held inside the range rather than wrapped around. */
    static short toShort(float value) {
        float scaled = value * 32767f;
        if (scaled >= Short.MAX_VALUE) return Short.MAX_VALUE;
        if (scaled <= Short.MIN_VALUE) return Short.MIN_VALUE;
        return (short) Math.round(scaled);
    }

    /** Samples as little-endian bytes, the order the recognizer reads 16-bit sound in. */
    static byte[] littleEndian(short[] samples, int count) {
        byte[] bytes = new byte[count * 2];
        for (int i = 0; i < count; i++) {
            bytes[i * 2] = (byte) samples[i];
            bytes[i * 2 + 1] = (byte) (samples[i] >> 8);
        }
        return bytes;
    }
}
