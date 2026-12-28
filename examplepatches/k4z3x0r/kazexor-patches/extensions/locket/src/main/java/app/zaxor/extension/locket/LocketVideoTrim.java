/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import java.io.File;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.math.BigDecimal;
import java.nio.ByteBuffer;

/** Cuts compatible video and AAC tracks without transcoding. */
final class LocketVideoTrim {
    private static final long MAX_CLIP = 128L << 20;
    private static final int MAX_SAMPLE = 16 << 20;
    private static final int MAX_SAMPLES = 180_000;
    private static final long MAX_TIME = 1_800_000_000L;

    private LocketVideoTrim() {}

    static long micros(String seconds) {
        String text = seconds.trim().replace(',', '.');
        if (!text.matches("[0-9]{1,4}([.][0-9]{1,3})?")) return -1;
        long time = new BigDecimal(text).movePointRight(6).longValueExact();
        return time <= MAX_TIME ? time : -1;
    }

    static final class Window {
        private final long start;
        private final long end;
        private long lastVideo = -1;
        private long lastAudio = -1;
        private boolean firstVideo = true;

        Window(long requestedStart, long requestedEnd, long syncStart) throws IOException {
            if (requestedStart < 0 || requestedEnd > MAX_TIME || syncStart < requestedStart || syncStart >= requestedEnd) {
                throw new IOException("No video keyframe in the requested range");
            }
            start = syncStart;
            end = requestedEnd;
        }

        long timestamp(long sourceTime, boolean video, boolean sync) throws IOException {
            long previous = video ? lastVideo : lastAudio;
            if (sourceTime > previous) {
                if (video) lastVideo = sourceTime;
                else lastAudio = sourceTime;
            }
            if (sourceTime < start || sourceTime >= end) return -1;
            if (video && firstVideo) {
                if (!sync || sourceTime != start) throw new IOException("Video clip does not start on a keyframe");
                firstVideo = false;
            }
            return sourceTime - start;
        }
    }

    static File prepare(Context context, Uri source, long start, long end) throws IOException {
        MediaExtractor input = new MediaExtractor();
        File staged = null;
        boolean complete = false;
        try {
            input.setDataSource(context, source, null);
            int video = -1, audio = -1;
            MediaFormat videoFormat = null, audioFormat = null;
            for (int i = 0; i < input.getTrackCount(); i++) {
                MediaFormat format = input.getTrackFormat(i);
                String mime = format.getString(MediaFormat.KEY_MIME);
                if (mime == null) continue;
                if (mime.startsWith("video/")) {
                    if (video >= 0 || (!"video/avc".equals(mime) && !"video/hevc".equals(mime))) {
                        throw new IOException("Only a single H.264 or HEVC video track is supported");
                    }
                    video = i;
                    videoFormat = format;
                } else if (mime.startsWith("audio/")) {
                    if (audio >= 0 || !"audio/mp4a-latm".equals(mime)) {
                        throw new IOException("Only a single AAC audio track is supported");
                    }
                    audio = i;
                    audioFormat = format;
                }
            }
            if (video < 0 || videoFormat == null || start < 0 || end <= start || end > MAX_TIME) throw new IOException("Invalid video range");
            if (videoFormat.containsKey(MediaFormat.KEY_DURATION)) {
                long duration = videoFormat.getLong(MediaFormat.KEY_DURATION);
                if (duration > 0) end = Math.min(end, duration);
            }
            input.selectTrack(video);
            input.seekTo(start, MediaExtractor.SEEK_TO_NEXT_SYNC);
            if ((input.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_SYNC) == 0) throw new IOException("Missing keyframe");
            long sync = input.getSampleTime();
            Window window = new Window(start, end, sync);
            if (audio >= 0) input.selectTrack(audio);
            input.seekTo(sync, MediaExtractor.SEEK_TO_PREVIOUS_SYNC);
            File cache = context.getCacheDir();
            LocketMotionPhoto.clearExpiredStages(cache);
            staged = File.createTempFile("lk-trim-clip-", ".mp4", cache);
            write(input, staged, window, video, videoFormat, audioFormat);
            if (staged.length() <= 0 || staged.length() > MAX_CLIP) throw new IOException("Output exceeds clip size limit");
            complete = true;
            return staged;
        } finally {
            input.release();
            if (!complete && staged != null) staged.delete();
        }
    }

    private static void write(MediaExtractor input, File staged, Window window, int video, MediaFormat videoFormat,
                              MediaFormat audioFormat) throws IOException {
        MediaMuxer output = new MediaMuxer(staged.getPath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
        try {
            if (videoFormat.containsKey(MediaFormat.KEY_ROTATION)) {
                output.setOrientationHint(videoFormat.getInteger(MediaFormat.KEY_ROTATION));
            }
            int videoOut = output.addTrack(videoFormat);
            int audioOut = audioFormat == null ? -1 : output.addTrack(audioFormat);
            output.start();
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            ByteBuffer buffer = ByteBuffer.allocateDirect(256 << 10);
            long written = 0;
            int scanned = 0, videoSamples = 0, audioSamples = 0;
            int track;
            while ((track = input.getSampleTrackIndex()) >= 0) {
                if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
                if (++scanned > MAX_SAMPLES) throw new IOException("Too many source video samples");
                boolean isVideo = track == video;
                int flags = input.getSampleFlags();
                boolean sync = (flags & MediaExtractor.SAMPLE_FLAG_SYNC) != 0;
                long rawTime = input.getSampleTime();
                if (isVideo && rawTime >= window.end + 2_000_000L) break;
                long time = window.timestamp(rawTime, isVideo, sync);
                if (time >= 0) {
                    long bytes = input.getSampleSize();
                    if ((flags & (MediaExtractor.SAMPLE_FLAG_ENCRYPTED | MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME)) != 0
                            || bytes <= 0 || bytes > MAX_SAMPLE || written + bytes > MAX_CLIP) {
                        throw new IOException("Unsupported sample or clip size");
                    }
                    if (bytes > buffer.capacity()) buffer = ByteBuffer.allocateDirect(Math.min(MAX_SAMPLE, Integer.highestOneBit((int) bytes - 1) << 1));
                    buffer.clear();
                    int size = input.readSampleData(buffer, 0);
                    if (size != bytes) throw new IOException("Incomplete video sample");
                    info.set(0, size, time, sync ? MediaCodec.BUFFER_FLAG_KEY_FRAME : 0);
                    output.writeSampleData(isVideo ? videoOut : audioOut, buffer, info);
                    written += size;
                    if (isVideo) videoSamples++;
                    else audioSamples++;
                }
                if (!input.advance()) break;
            }
            if (videoSamples == 0 || (audioOut >= 0 && audioSamples == 0)) throw new IOException("No matching media samples");
            output.stop();
        } finally {
            output.release();
        }
    }
}
