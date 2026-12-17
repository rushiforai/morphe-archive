/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4891
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.patches.casting;

import android.media.AudioFormat;

import androidx.annotation.Nullable;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Converts accepted AudioTrack bytes to a continuous 48 kHz, stereo, little-endian PCM16 stream. */
final class PcmConverter {
    static final int OUTPUT_SAMPLE_RATE = 48000;
    static final int OUTPUT_CHANNELS = 2;
    static final int OUTPUT_BITS_PER_SAMPLE = 16;
    static final int OUTPUT_BYTES_PER_FRAME = OUTPUT_CHANNELS * OUTPUT_BITS_PER_SAMPLE / 8;
    static final int OUTPUT_BYTES_PER_SECOND = OUTPUT_SAMPLE_RATE * OUTPUT_BYTES_PER_FRAME;

    private static final byte[] EMPTY = new byte[0];
    private static final float PCM_16BIT_SCALE = 32768f;

    private final ByteBuffer partialFrame = ByteBuffer.allocate(2 * Float.BYTES).order(ByteOrder.LITTLE_ENDIAN);
    private int encoding;
    private int channels;
    private int sampleRate;
    // Next output position relative to the first input frame, in units of 1 / OUTPUT_SAMPLE_RATE.
    private long position;
    private float previousLeft;
    private float previousRight;
    private long ditherState;

    void reset() {
        sampleRate = 0;
        position = 0;
        partialFrame.clear();
        ditherState = 0x123456789ABCDEFL;
    }

    static boolean supports(int encoding, int channels, int sampleRate) {
        return bytesPerSample(encoding) != 0 && channels >= 1 && channels <= OUTPUT_CHANNELS && sampleRate > 0;
    }

    /** Returns an independently owned chunk of whole frames, or null for an unsupported format. */
    @Nullable
    byte[] convert(ByteBuffer input, int encoding, int channels, int sampleRate) {
        if (!supports(encoding, channels, sampleRate)) {
            reset();
            return null;
        }
        if (encoding != this.encoding || channels != this.channels || sampleRate != this.sampleRate) {
            reset();
            this.encoding = encoding;
            this.channels = channels;
            this.sampleRate = sampleRate;
        }

        input.order(ByteOrder.LITTLE_ENDIAN);
        final int frameSize = channels * bytesPerSample(encoding);
        final int frames = (partialFrame.position() + input.remaining()) / frameSize;
        if (frames == 0) {
            partialFrame.put(input);
            return EMPTY;
        }

        if (encoding == AudioFormat.ENCODING_PCM_16BIT && channels == OUTPUT_CHANNELS
                && sampleRate == OUTPUT_SAMPLE_RATE) {
            return copyPcm16(input, frames * frameSize);
        }

        final long distance = (long) (frames - 1) * OUTPUT_SAMPLE_RATE - position;
        final int outputFrames = distance < 0 ? 0 : (int) (distance / sampleRate) + 1;
        final byte[] samples = outputFrames == 0 ? EMPTY : new byte[outputFrames * OUTPUT_BYTES_PER_FRAME];
        int offset = 0;
        for (int index = 0; index < frames; index++) {
            ByteBuffer frame = input;
            if (partialFrame.position() != 0) {
                while (partialFrame.position() < frameSize) {
                    partialFrame.put(input.get());
                }
                partialFrame.flip();
                frame = partialFrame;
            }

            final float left = readSample(frame, encoding);
            final float right = channels == 2 ? readSample(frame, encoding) : left;
            if (frame == partialFrame) {
                partialFrame.clear();
            }

            long framePosition = (long) index * OUTPUT_SAMPLE_RATE;
            while (position <= framePosition) {
                float fraction = (framePosition - position) / (float) OUTPUT_SAMPLE_RATE;
                short leftSample = interpolate(left, previousLeft, fraction);
                writeSample(samples, offset, leftSample);
                writeSample(samples, offset + Short.BYTES,
                        channels == 2 ? interpolate(right, previousRight, fraction) : leftSample);
                offset += OUTPUT_BYTES_PER_FRAME;
                position += sampleRate;
            }
            previousLeft = left;
            previousRight = right;
        }

        position -= (long) frames * OUTPUT_SAMPLE_RATE;
        partialFrame.put(input);
        return samples;
    }

    private byte[] copyPcm16(ByteBuffer input, int size) {
        final byte[] output = new byte[size];
        final int prefix = partialFrame.position();
        if (prefix != 0) {
            partialFrame.flip();
            partialFrame.get(output, 0, prefix);
            partialFrame.clear();
        }
        input.get(output, prefix, size - prefix);
        partialFrame.put(input);
        return output;
    }

    private static void writeSample(byte[] output, int offset, short sample) {
        output[offset] = (byte) sample;
        output[offset + 1] = (byte) (sample >> 8);
    }

    private static int bytesPerSample(int encoding) {
        return switch (encoding) {
            case AudioFormat.ENCODING_PCM_8BIT -> 1;
            case AudioFormat.ENCODING_PCM_16BIT -> 2;
            case AudioFormat.ENCODING_PCM_24BIT_PACKED -> 3;
            case AudioFormat.ENCODING_PCM_32BIT, AudioFormat.ENCODING_PCM_FLOAT -> 4;
            default -> 0;
        };
    }

    private static float readSample(ByteBuffer input, int encoding) {
        return switch (encoding) {
            case AudioFormat.ENCODING_PCM_8BIT -> ((input.get() & 0xFF) - 128) / 128f;
            case AudioFormat.ENCODING_PCM_16BIT -> input.getShort() / PCM_16BIT_SCALE;
            case AudioFormat.ENCODING_PCM_24BIT_PACKED -> {
                final int low = input.get() & 0xFF;
                final int middle = input.get() & 0xFF;
                final int high = input.get(); // Sign extended.
                yield ((high << 16) | (middle << 8) | low) / 8388608f;
            }
            case AudioFormat.ENCODING_PCM_32BIT -> input.getInt() / 2147483648f;
            default -> {
                final float sample = input.getFloat();
                yield Float.isNaN(sample) ? 0 : Math.max(-1f, Math.min(1f, sample));
            }
        };
    }

    private short interpolate(float sample, float previous, float fraction) {
        if (fraction == 0 && (encoding == AudioFormat.ENCODING_PCM_16BIT
                || encoding == AudioFormat.ENCODING_PCM_8BIT)) {
            return (short) (sample * PCM_16BIT_SCALE);
        }

        final float interpolated = sample + fraction * (previous - sample);
        if (interpolated >= 1f) return Short.MAX_VALUE;
        if (interpolated <= -1f) return Short.MIN_VALUE;

        final float dither = nextDither() - nextDither();
        final int value = Math.round(interpolated * PCM_16BIT_SCALE + dither);
        return (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, value));
    }

    /** Returns uniform noise in [-0.5, 0.5) for triangular dither. */
    private float nextDither() {
        long state = ditherState;
        state ^= state << 13;
        state ^= state >>> 7;
        state ^= state << 17;
        ditherState = state;
        return (state & 0xFFFFFF) / 16777216f - 0.5f;
    }
}
