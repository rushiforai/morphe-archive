/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.media;

import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.os.SystemClock;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.function.BooleanSupplier;

/** Mono PCM16 at 16 kHz. The caller owns both the input and the private output file. */
final class VoiceCopyCodec {
    private VoiceCopyCodec() {}

    static byte[] trim(byte[] pcm, int startMs, int endMs, int gain, int gate) {
        if (pcm == null || (pcm.length & 1) != 0 || startMs < 0 || endMs > 90_000
                || endMs <= startMs || endMs > pcm.length / 32 || endMs - startMs < 100
                || (gain != 0 && (gain < 100 || gain > 300)) || (gate != 0 && (gate < -60 || gate > -20)))
            throw new IllegalArgumentException("Invalid voice selection");
        byte[] copy = Arrays.copyOfRange(pcm, startMs * 32, endMs * 32);
        ByteBuffer samples = ByteBuffer.wrap(copy).order(ByteOrder.LITTLE_ENDIAN);
        int peak = 0;
        for (int i = 0; i < copy.length; i += 2) peak = Math.max(peak, Math.abs((int) samples.getShort(i)));
        double scale = gain == 0 ? Math.min(3.0, 29204.0 / Math.max(1, peak)) : gain / 100.0;
        int threshold = gate == 0 ? 0 : (int) Math.round(32768 * Math.pow(10, gate / 20.0));
        for (int i = 0; i < copy.length; i += 2) {
            int sample = samples.getShort(i);
            long boosted = Math.abs(sample) < threshold ? 0 : Math.round(sample * scale);
            samples.putShort(i, (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, boosted)));
        }
        return copy;
    }

    static void encode(byte[] pcm, File target, BooleanSupplier cancelled) throws IOException {
        MediaFormat format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, 16000, 1);
        format.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
        format.setInteger(MediaFormat.KEY_BIT_RATE, 64000);
        MediaCodec codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC);
        MediaMuxer muxer = null;
        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            codec.start();
            muxer = new MediaMuxer(target.getPath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int track = -1, offset = 0;
            boolean sentEnd = false, wrote = false;
            long until = SystemClock.elapsedRealtime() + 20_000L;
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            while (!cancelled.getAsBoolean() && SystemClock.elapsedRealtime() < until) {
                int in = sentEnd ? -1 : codec.dequeueInputBuffer(5000);
                if (in >= 0) {
                    ByteBuffer buf = codec.getInputBuffer(in);
                    if (buf == null || buf.capacity() < 2) throw new IOException();
                    buf.clear();
                    int n = Math.min(buf.remaining() & ~1, pcm.length - offset);
                    buf.put(pcm, offset, n);
                    sentEnd = n == 0;
                    codec.queueInputBuffer(in, 0, n, offset * 1000000L / 32000,
                        sentEnd ? MediaCodec.BUFFER_FLAG_END_OF_STREAM : 0);
                    offset += n;
                }
                int out = codec.dequeueOutputBuffer(info, 5000);
                if (out == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    if (track >= 0) throw new IOException();
                    track = muxer.addTrack(codec.getOutputFormat());
                    muxer.start();
                } else if (out >= 0) {
                    if (info.size > 0 && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                        ByteBuffer data = codec.getOutputBuffer(out);
                        if (track < 0 || data == null) throw new IOException();
                        muxer.writeSampleData(track, data, info);
                        wrote = true;
                    }
                    codec.releaseOutputBuffer(out, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        if (!wrote || !sentEnd) throw new IOException();
                        muxer.stop();
                        return;
                    }
                }
            }
            throw new IOException("Voice preview cancelled or timed out");
        } finally {
            try { codec.release(); } finally { if (muxer != null) muxer.release(); }
        }
    }
}
