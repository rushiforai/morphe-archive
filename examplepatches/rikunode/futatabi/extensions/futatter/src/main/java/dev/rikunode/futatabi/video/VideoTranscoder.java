package dev.rikunode.futatabi.video;

import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.os.Build;
import android.os.SystemClock;
import android.view.Surface;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;

/** Platform-only MP4 transcoder. No network or mutation of the input file. */
public final class VideoTranscoder {
    private static final int TIMEOUT_US = 10_000;
    private static final String AVC = "video/avc";
    private VideoTranscoder() {}

    private static int integer(MediaFormat f, String key, int fallback) {
        return f.containsKey(key) ? f.getInteger(key) : fallback;
    }

    private static final class Source implements AutoCloseable {
        final MediaExtractor video = new MediaExtractor();
        final MediaExtractor audio = new MediaExtractor();
        MediaFormat vf, af;
        long audioBytes, origin, duration;
        int rotation;
        Source(File file) throws IOException {
            boolean ready = false;
            try {
                video.setDataSource(file.getAbsolutePath());
                audio.setDataSource(file.getAbsolutePath());
                for (int i = 0; i < video.getTrackCount(); i++) {
                    MediaFormat f = video.getTrackFormat(i);
                    String mime = f.getString(MediaFormat.KEY_MIME);
                    if (mime != null && mime.startsWith("video/")) {
                        if (vf != null) throw new IOException("Multiple video tracks");
                        vf = f; video.selectTrack(i);
                    } else if (mime != null && mime.startsWith("audio/")) {
                        if (af != null || !"audio/mp4a-latm".equals(mime))
                            throw new IOException("Unsupported audio track");
                        af = f; audio.selectTrack(i);
                    }
                }
                if (vf == null || !vf.containsKey(MediaFormat.KEY_DURATION))
                    throw new IOException("Video duration unavailable");
                duration = vf.getLong(MediaFormat.KEY_DURATION);
                if (duration <= 0 || video.getSampleTime() < 0)
                    throw new IOException("Invalid video track");
                if (af != null && af.containsKey(MediaFormat.KEY_DURATION))
                    duration = Math.max(duration, af.getLong(MediaFormat.KEY_DURATION));
                origin = video.getSampleTime();
                if (af != null) {
                    if (audio.getSampleTime() < 0) throw new IOException("Empty audio track");
                    origin = Math.min(origin, audio.getSampleTime());
                    ByteBuffer buf = ByteBuffer.allocateDirect(1_048_576);
                    while (audio.getSampleTime() >= 0) {
                        long size = Build.VERSION.SDK_INT >= 28 ? audio.getSampleSize()
                                : audio.readSampleData(buf, 0);
                        if (size < 0 || size > buf.capacity())
                            throw new IOException("Invalid audio sample");
                        audioBytes += size;
                        if (audioBytes > VideoBudget.STOCK_LIMIT)
                            throw new IOException("Audio exceeds upload limit");
                        audio.advance();
                    }
                    audio.seekTo(0, MediaExtractor.SEEK_TO_CLOSEST_SYNC);
                }
                int transfer = integer(vf, MediaFormat.KEY_COLOR_TRANSFER, 0);
                if (transfer == 6 || transfer == 7)
                    throw new IOException("HDR conversion is not supported");
                rotation = integer(vf, MediaFormat.KEY_ROTATION, 0);
                if (rotation != 0 && rotation != 90 && rotation != 180 && rotation != 270)
                    throw new IOException("Invalid video rotation");
                vf.setInteger(MediaFormat.KEY_ROTATION, 0);
                ready = true;
            } finally { if (!ready) close(); }
        }
        @Override public void close() { video.release(); audio.release(); }
    }

    /** Destination must be a new, caller-owned private temporary path. */
    public static void compress(File input, File output, long boardLimit) throws IOException {
        if (!input.isFile() || output.exists() || input.getCanonicalFile().equals(output.getCanonicalFile()))
            throw new IOException("Invalid video paths");
        boolean success = false;
        long deadline = SystemClock.elapsedRealtime() + 120_000;
        try {
            for (int attempt = 0; attempt < 3; attempt++) {
                try (Source source = new Source(input)) {
                    VideoBudget.Plan plan = VideoBudget.plan(
                            source.vf.getInteger(MediaFormat.KEY_WIDTH),
                            source.vf.getInteger(MediaFormat.KEY_HEIGHT),
                            source.duration, source.audioBytes, boardLimit, attempt);
                    encode(source, plan, output, deadline);
                    long bytes = output.length();
                    if (VideoBudget.accepts(bytes, boardLimit)) {
                        validate(output, source);
                        success = true;
                        return;
                    }
                } catch (IllegalArgumentException | IllegalStateException e) {
                    throw new IOException("Device cannot compress this video", e);
                }
                if (!output.delete()) throw new IOException("Cannot clear temporary output");
                if (SystemClock.elapsedRealtime() >= deadline) break;
            }
            throw new IOException("Video cannot fit within upload limit");
        } finally { if (!success && output.exists()) output.delete(); }
    }

    private static void validate(File output, Source source) throws IOException {
        MediaExtractor ex = new MediaExtractor();
        try {
            ex.setDataSource(output.getAbsolutePath());
            int v = 0, a = 0;
            long duration = 0;
            for (int i = 0; i < ex.getTrackCount(); i++) {
                MediaFormat f = ex.getTrackFormat(i);
                String mime = f.getString(MediaFormat.KEY_MIME);
                if (AVC.equals(mime)) v++;
                if ("audio/mp4a-latm".equals(mime)) a++;
                if (f.containsKey(MediaFormat.KEY_DURATION))
                    duration = Math.max(duration, f.getLong(MediaFormat.KEY_DURATION));
            }
            if (v != 1 || a != (source.af == null ? 0 : 1)
                    || duration < source.duration - 250_000 || duration > source.duration + 500_000)
                throw new IOException("Compressed video did not preserve source tracks and duration");
        } finally { ex.release(); }
    }

    private static void release(MediaCodec codec, boolean started) {
        if (codec == null) return;
        try { if (started) codec.stop(); } catch (RuntimeException ignored) {}
        try { codec.release(); } catch (RuntimeException ignored) {}
    }

    private static void encode(Source s, VideoBudget.Plan p, File output, long deadline) throws IOException {
        MediaCodec enc = null, dec = null;
        VideoSurface gl = null;
        Surface inputSurface = null;
        MediaMuxer mux = null;
        boolean encStarted = false, decStarted = false, muxStarted = false;
        try {
            int fps = Math.max(1, Math.min(30, integer(s.vf, MediaFormat.KEY_FRAME_RATE, 30)));
            MediaFormat ef = MediaFormat.createVideoFormat(AVC, p.width, p.height);
            ef.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
            ef.setInteger(MediaFormat.KEY_BIT_RATE, p.bitrate);
            ef.setInteger(MediaFormat.KEY_FRAME_RATE, fps);
            ef.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2);
            if (Build.VERSION.SDK_INT >= 29) ef.setInteger(MediaFormat.KEY_MAX_B_FRAMES, 0);
            enc = MediaCodec.createEncoderByType(AVC);
            enc.configure(ef, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            inputSurface = enc.createInputSurface();
            gl = new VideoSurface(inputSurface, p.width, p.height);
            enc.start(); encStarted = true;
            dec = MediaCodec.createDecoderByType(s.vf.getString(MediaFormat.KEY_MIME));
            dec.configure(s.vf, gl.decoderSurface(), null, 0);
            dec.start(); decStarted = true;
            mux = new MediaMuxer(output.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            mux.setOrientationHint(s.rotation);
            int audioTrack = s.af == null ? -1 : mux.addTrack(s.af), videoTrack = -1;
            ByteBuffer audioBuffer = ByteBuffer.allocateDirect(1_048_576);
            MediaCodec.BufferInfo di = new MediaCodec.BufferInfo(), ei = new MediaCodec.BufferInfo();
            boolean inputDone = false, decoderDone = false, encoderDone = false;
            long lastFrame = Long.MIN_VALUE, lastWritten = -1;
            int written = 0;
            while (!encoderDone) {
                if (SystemClock.elapsedRealtime() >= deadline)
                    throw new IOException("Video compression timed out");
                // Drain the encoder before rendering the next frame, avoiding surface backpressure.
                while (true) {
                    int idx = enc.dequeueOutputBuffer(ei, TIMEOUT_US);
                    if (idx == MediaCodec.INFO_TRY_AGAIN_LATER) break;
                    if (idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (muxStarted) throw new IOException("Encoder format changed twice");
                        videoTrack = mux.addTrack(enc.getOutputFormat());
                        mux.start(); muxStarted = true;
                    } else if (idx >= 0) {
                        boolean eos = (ei.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                        try {
                            if (ei.size > 0 && (ei.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                                if (!muxStarted || ei.presentationTimeUs < lastWritten)
                                    throw new IOException("Invalid encoded frame order");
                                ByteBuffer buf = enc.getOutputBuffer(idx);
                                if (buf == null) throw new IOException("Missing encoded frame");
                                buf.position(ei.offset); buf.limit(ei.offset + ei.size);
                                writeAudio(s, mux, audioTrack, audioBuffer, ei.presentationTimeUs);
                                mux.writeSampleData(videoTrack, buf, ei);
                                lastWritten = ei.presentationTimeUs;
                                written++;
                            }
                        } finally { enc.releaseOutputBuffer(idx, false); }
                        if (eos) { encoderDone = true; break; }
                    }
                }
                if (encoderDone) break;
                if (!inputDone) {
                    int idx = dec.dequeueInputBuffer(TIMEOUT_US);
                    if (idx >= 0) {
                        ByteBuffer buf = dec.getInputBuffer(idx);
                        if (buf == null) throw new IOException("Missing decoder buffer");
                        buf.clear();
                        int size = s.video.readSampleData(buf, 0);
                        if (size < 0) {
                            dec.queueInputBuffer(idx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputDone = true;
                        } else {
                            dec.queueInputBuffer(idx, 0, size, s.video.getSampleTime() - s.origin, 0);
                            s.video.advance();
                        }
                    }
                }
                if (!decoderDone) {
                    int idx = dec.dequeueOutputBuffer(di, TIMEOUT_US);
                    if (idx >= 0) {
                        boolean eos = (di.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                        boolean render = di.size > 0 && (lastFrame == Long.MIN_VALUE
                                || di.presentationTimeUs - lastFrame >= 1_000_000L / fps - 1_000);
                        dec.releaseOutputBuffer(idx, render);
                        if (render) {
                            gl.draw(di.presentationTimeUs, deadline);
                            lastFrame = di.presentationTimeUs;
                        }
                        if (eos) { decoderDone = true; enc.signalEndOfInputStream(); }
                    }
                }
            }
            if (!muxStarted || written == 0) throw new IOException("No encoded video frames");
            writeAudio(s, mux, audioTrack, audioBuffer, Long.MAX_VALUE);
            mux.stop(); muxStarted = false;
        } finally {
            release(dec, decStarted);
            release(enc, encStarted);
            if (gl != null) gl.close();
            if (inputSurface != null) inputSurface.release();
            if (mux != null) {
                if (muxStarted) { try { mux.stop(); } catch (RuntimeException ignored) {} }
                mux.release();
            }
        }
    }

    private static void writeAudio(Source s, MediaMuxer mux, int track, ByteBuffer buf, long until)
            throws IOException {
        if (track < 0) return;
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        while (s.audio.getSampleTime() >= 0 && s.audio.getSampleTime() - s.origin <= until) {
            buf.clear();
            int size = s.audio.readSampleData(buf, 0);
            if (size <= 0 || size > buf.capacity()) throw new IOException("Invalid audio sample");
            if ((s.audio.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_ENCRYPTED) != 0)
                throw new IOException("Encrypted audio is unsupported");
            info.set(0, size, s.audio.getSampleTime() - s.origin, 0);
            buf.position(0); buf.limit(size);
            mux.writeSampleData(track, buf, info);
            s.audio.advance();
        }
    }
}
