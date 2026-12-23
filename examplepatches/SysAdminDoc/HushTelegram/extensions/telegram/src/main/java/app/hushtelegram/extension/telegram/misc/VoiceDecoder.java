/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.media.AudioFormat;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Read as text (#124): the sound of a voice message (Opus in an OGG file) or a round video (AAC in
 * an MP4) decoded by the phone's own decoders and handed on, a piece at a time, as the 16 kHz mono
 * 16-bit sound the speech recognizer reads. Nothing is written to a file.
 */
final class VoiceDecoder {
    private VoiceDecoder() {}

    /** Takes the decoded sound. */
    interface Out {
        /** Takes the first {@code count} bytes of {@code data}, or answers false when no more is wanted. */
        boolean write(byte[] data, int count) throws IOException;
    }

    /** How long one wait for the decoder lasts, in microseconds. */
    private static final long WAIT = 10_000;

    /**
     * Hands the sound of {@code source} to {@code target}. Returns how many samples that was, or -1
     * when the file has no sound track. Stops early once {@code cancelled} is set or the target has
     * had enough.
     */
    static long decode(File source, Out target, AtomicBoolean cancelled) throws IOException {
        MediaExtractor extractor = new MediaExtractor();
        MediaCodec codec = null;
        try {
            extractor.setDataSource(source.getAbsolutePath());
            MediaFormat format = null;
            for (int track = 0; track < extractor.getTrackCount() && format == null; track++) {
                MediaFormat candidate = extractor.getTrackFormat(track);
                String mime = candidate.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("audio/")) {
                    extractor.selectTrack(track);
                    format = candidate;
                }
            }
            if (format == null) return -1;
            codec = MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME));
            codec.configure(format, null, null, 0);
            codec.start();
            return pump(extractor, codec, format, target, cancelled);
        } finally {
            if (codec != null) {
                try {
                    codec.stop();
                } catch (RuntimeException ignored) {
                    // A codec that failed to start has nothing to stop; it's released below either way.
                }
                codec.release();
            }
            extractor.release();
        }
    }

    private static long pump(MediaExtractor extractor, MediaCodec codec, MediaFormat format, Out target, AtomicBoolean cancelled) throws IOException {
        int rate = format.containsKey(MediaFormat.KEY_SAMPLE_RATE) ? format.getInteger(MediaFormat.KEY_SAMPLE_RATE) : 48000;
        int channels = format.containsKey(MediaFormat.KEY_CHANNEL_COUNT) ? format.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : 1;
        boolean floats = false;
        VoicePcm.Resampler resampler = new VoicePcm.Resampler(rate, channels, VoicePcm.RATE);
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        boolean inputDone = false;
        long written = 0;
        float[] samples = new float[0];
        short[] out = new short[0];
        while (!cancelled.get()) {
            if (!inputDone) {
                int index = codec.dequeueInputBuffer(WAIT);
                if (index >= 0) {
                    ByteBuffer input = codec.getInputBuffer(index);
                    int size = input == null ? -1 : extractor.readSampleData(input, 0);
                    if (size < 0) {
                        codec.queueInputBuffer(index, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                        inputDone = true;
                    } else {
                        codec.queueInputBuffer(index, 0, size, Math.max(0, extractor.getSampleTime()), 0);
                        extractor.advance();
                    }
                }
            }
            int index = codec.dequeueOutputBuffer(info, WAIT);
            if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                MediaFormat now = codec.getOutputFormat();
                int nowRate = now.containsKey(MediaFormat.KEY_SAMPLE_RATE) ? now.getInteger(MediaFormat.KEY_SAMPLE_RATE) : rate;
                int nowChannels = now.containsKey(MediaFormat.KEY_CHANNEL_COUNT) ? now.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : channels;
                floats = now.containsKey(MediaFormat.KEY_PCM_ENCODING)
                        && now.getInteger(MediaFormat.KEY_PCM_ENCODING) == AudioFormat.ENCODING_PCM_FLOAT;
                if (nowRate != resampler.from || nowChannels != resampler.channels) {
                    resampler = new VoicePcm.Resampler(nowRate, nowChannels, VoicePcm.RATE);
                }
                continue;
            }
            if (index < 0) continue;
            ByteBuffer output = codec.getOutputBuffer(index);
            if (output != null && info.size > 0) {
                output.position(info.offset);
                int count = info.size / (floats ? 4 : 2);
                if (samples.length < count) samples = new float[count];
                count = floats ? VoicePcm.fromFloat(output, info.size, samples) : VoicePcm.fromPcm16(output, info.size, samples);
                int frames = count / resampler.channels;
                if (out.length < resampler.room(frames)) out = new short[resampler.room(frames)];
                int made = resampler.push(samples, frames, out);
                written += made;
                if (made > 0 && !target.write(VoicePcm.littleEndian(out, made), made * 2)) return written;
            }
            codec.releaseOutputBuffer(index, false);
            if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break;
        }
        return written;
    }
}
