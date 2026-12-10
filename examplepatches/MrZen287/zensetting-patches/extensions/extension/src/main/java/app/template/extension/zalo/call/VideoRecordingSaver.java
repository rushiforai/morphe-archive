package app.template.extension.zalo.call;

import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.buglog.Patch;

/** Private video save path using Zen's AAC encoder and MP4 muxer. */
final class VideoRecordingSaver {
    private static final String TAG = "VideoRecordingSaver";

    static boolean save(Context context, File wav, File video, String name, long[] cuts, long minimumMs)
            throws IOException {
        Wav info = parse(wav);
        long bytesPerSecond = (long) info.sampleRate * info.channels * 2;
        long[] segments = keptSegments(info.dataLength, info.channels * 2, bytesPerSecond, cuts);
        long length = 0;
        for (int index = 1; index < segments.length; index += 2) length += segments[index];
        if (length * 1000L / bytesPerSecond < minimumMs) return false;
        File audio = null;
        File temporary = null;
        try {
            File directory = RecordingSaver.privateDirectory(context);
            if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Cannot create recording directory");
            temporary = File.createTempFile("zen-video-", ".tmp", directory);
            if (video != null) audio = File.createTempFile("zen-video-audio-", ".m4a", context.getCacheDir());
            File audioTarget = audio == null ? temporary : audio;
            // [Antigravity 2026-12-06] Use configured AAC bitrate for MP4 video audio track
            int aacBitRate = RecordingCodecs.aacBitRate(CodecSupport.audioKbps(context, RecordingCodecs.AAC), info.channels);
            encode(wav, info, segments, new MediaMuxer(audioTarget.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4), aacBitRate);
            if (video != null) remux(video, audio, temporary);
            Files.move(temporary.toPath(), new File(directory, name).toPath(), StandardCopyOption.ATOMIC_MOVE);
            return true;
        } finally {
            if (audio != null) audio.delete();
            if (temporary != null) temporary.delete();
        }
    }

    private static final class Wav {
        int channels;
        int sampleRate;
        long dataOffset;
        long dataLength;
    }

    static long[] keptSegments(long dataLength, int frameBytes, long bytesPerSecond, long[] cuts) {
        java.util.ArrayList<Long> kept = new java.util.ArrayList<>();
        long position = 0;
        if (cuts != null) {
            for (int index = 0; index + 1 < cuts.length; index += 2) {
                long start = toBytes(cuts[index], frameBytes, bytesPerSecond, dataLength);
                long end = toBytes(cuts[index + 1], frameBytes, bytesPerSecond, dataLength);
                if (start > position) {
                    kept.add(position);
                    kept.add(start - position);
                }
                position = Math.max(position, end);
            }
        }
        if (position < dataLength) {
            kept.add(position);
            kept.add(dataLength - position);
        }
        long[] flat = new long[kept.size()];
        for (int index = 0; index < flat.length; index++) flat[index] = kept.get(index);
        return flat;
    }

    private static long toBytes(long ns, int frameBytes, long bytesPerSecond, long dataLength) {
        if (ns <= 0) return 0;
        long micros = ns / 1000L;
        if (micros >= dataLength / Math.max(1, bytesPerSecond) * 1_000_000L + 1_000_000L) return dataLength;
        long bytes = micros * bytesPerSecond / 1_000_000L;
        bytes -= bytes % frameBytes;
        return Math.min(bytes, dataLength);
    }

    private static Wav parse(File file) throws IOException {
        try (RandomAccessFile in = new RandomAccessFile(file, "r")) {
            long length = in.length();
            byte[] head = new byte[12];
            in.readFully(head);
            if (!"RIFF".equals(new String(head, 0, 4, "US-ASCII")) || !"WAVE".equals(new String(head, 8, 4, "US-ASCII"))) {
                throw new IOException("not a RIFF/WAVE file");
            }
            Wav wav = new Wav();
            int bits = 0;
            int format = 0;
            long position = 12;
            while (position + 8 <= length) {
                in.seek(position);
                byte[] chunk = new byte[8];
                in.readFully(chunk);
                String id = new String(chunk, 0, 4, "US-ASCII");
                long size = le32(chunk, 4) & 0xFFFFFFFFL;
                if ("fmt ".equals(id)) {
                    byte[] fmt = new byte[16];
                    in.readFully(fmt);
                    format = le16(fmt, 0);
                    wav.channels = le16(fmt, 2);
                    wav.sampleRate = le32(fmt, 4);
                    bits = le16(fmt, 14);
                } else if ("data".equals(id)) {
                    wav.dataOffset = position + 8;
                    long available = length - wav.dataOffset;
                    // A recording cut off by call teardown can leave size 0 / 0xFFFFFFFF in the header.
                    wav.dataLength = (size == 0 || size > available) ? available : size;
                    break;
                }
                position += 8 + size + (size & 1);
            }
            if (wav.dataOffset == 0) throw new IOException("no data chunk");
            if (format != 1 && format != 0xFFFE) throw new IOException("unsupported format " + format);
            if (bits != 16) throw new IOException("unsupported bit depth " + bits);
            if (wav.channels < 1 || wav.channels > 2 || wav.sampleRate < 8000) {
                throw new IOException("unsupported layout " + wav.channels + "ch " + wav.sampleRate + "Hz");
            }
            wav.dataLength -= wav.dataLength % (2L * wav.channels);
            return wav;
        }
    }

    private static int le16(byte[] b, int o) {
        return (b[o] & 0xFF) | ((b[o + 1] & 0xFF) << 8);
    }

    private static int le32(byte[] b, int o) {
        return le16(b, o) | (le16(b, o + 2) << 16);
    }

    // ---- Output targets ----

    private static void encode(File wav, Wav info, long[] segments, MediaMuxer muxer, int bitRate) throws IOException {
        MediaFormat format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, info.sampleRate, info.channels);
        format.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
        format.setInteger(MediaFormat.KEY_BIT_RATE, bitRate);
        format.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384);
        MediaCodec codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC);
        boolean muxerStarted = false;
        boolean codecStarted = false;
        try (RandomAccessFile in = new RandomAccessFile(wav, "r")) {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            codec.start();
            codecStarted = true;
            int segment = 0;
            long remaining = segments.length >= 2 ? segments[1] : 0;
            if (segments.length >= 2) in.seek(info.dataOffset + segments[0]);
            long bytesPerSecond = (long) info.sampleRate * info.channels * 2;
            long fed = 0;
            byte[] chunk = new byte[8192];
            MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
            int track = -1;
            boolean inputDone = false;
            boolean outputDone = false;
            while (!outputDone) {
                if (!inputDone) {
                    int index = codec.dequeueInputBuffer(10_000);
                    if (index >= 0) {
                        ByteBuffer buffer = codec.getInputBuffer(index);
                        buffer.clear();
                        while (remaining <= 0 && segment + 3 < segments.length) {
                            segment += 2;
                            in.seek(info.dataOffset + segments[segment]);
                            remaining = segments[segment + 1];
                        }
                        int want = (int) Math.min(Math.min(chunk.length, buffer.capacity()), remaining);
                        int read = want > 0 ? in.read(chunk, 0, want) : -1;
                        if (read <= 0) {
                            codec.queueInputBuffer(index, 0, 0, fed * 1_000_000L / bytesPerSecond,
                                MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputDone = true;
                        } else {
                            buffer.put(chunk, 0, read);
                            codec.queueInputBuffer(index, 0, read, fed * 1_000_000L / bytesPerSecond, 0);
                            fed += read;
                            remaining -= read;
                        }
                    }
                }
                int out = codec.dequeueOutputBuffer(bufferInfo, 10_000);
                if (out == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    if (muxerStarted) throw new IllegalStateException("format changed twice");
                    track = muxer.addTrack(codec.getOutputFormat());
                    muxer.start();
                    muxerStarted = true;
                } else if (out >= 0) {
                    ByteBuffer encoded = codec.getOutputBuffer(out);
                    if ((bufferInfo.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) bufferInfo.size = 0;
                    if (bufferInfo.size > 0) {
                        if (!muxerStarted) throw new IllegalStateException("muxer not started");
                        encoded.position(bufferInfo.offset);
                        encoded.limit(bufferInfo.offset + bufferInfo.size);
                        muxer.writeSampleData(track, encoded, bufferInfo);
                    }
                    codec.releaseOutputBuffer(out, false);
                    if ((bufferInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outputDone = true;
                }
            }
        } finally {
            try {
                if (codecStarted) codec.stop();
            } catch (RuntimeException failure) {
                ZenLog.swallowed(Patch.CALL_RECORDING, TAG, "stopping the audio encoder failed", failure);
            }
            codec.release();
            try {
                if (muxerStarted) muxer.stop();
            } catch (RuntimeException failure) {
                ZenLog.swallowed(Patch.CALL_RECORDING, TAG, "stopping the muxer failed", failure);
            }
            muxer.release();
        }
    }

    // ---- video-only mp4 + m4a -> mp4 ----

    /** Copies the video track of {@code video} and the audio track of {@code audio} into {@code out}. */
    private static void remux(File video, File audio, File out) throws IOException {
        MediaExtractor videoIn = new MediaExtractor();
        MediaExtractor audioIn = new MediaExtractor();
        MediaMuxer muxer = null;
        boolean started = false;
        try {
            videoIn.setDataSource(video.getAbsolutePath());
            audioIn.setDataSource(audio.getAbsolutePath());
            int videoTrack = selectTrack(videoIn, "video/");
            int audioTrack = selectTrack(audioIn, "audio/");
            MediaFormat videoFormat = videoIn.getTrackFormat(videoTrack);
            MediaFormat audioFormat = audioIn.getTrackFormat(audioTrack);
            muxer = new MediaMuxer(out.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int videoOut = muxer.addTrack(videoFormat);
            int audioOut = muxer.addTrack(audioFormat);
            muxer.start();
            started = true;
            int capacity = Math.max(1024 * 1024, Math.max(maxInput(videoFormat), maxInput(audioFormat)));
            ByteBuffer buffer = ByteBuffer.allocateDirect(capacity);
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            boolean videoDone = false;
            boolean audioDone = false;
            while (!videoDone || !audioDone) {
                long videoTime = videoDone ? Long.MAX_VALUE : videoIn.getSampleTime();
                long audioTime = audioDone ? Long.MAX_VALUE : audioIn.getSampleTime();
                if (videoTime < 0) {
                    videoDone = true;
                    continue;
                }
                if (audioTime < 0) {
                    audioDone = true;
                    continue;
                }
                boolean takeVideo = videoTime <= audioTime;
                MediaExtractor in = takeVideo ? videoIn : audioIn;
                buffer.clear();
                int size = in.readSampleData(buffer, 0);
                if (size < 0) {
                    if (takeVideo) videoDone = true;
                    else audioDone = true;
                    continue;
                }
                int flags = (in.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_SYNC) != 0
                    ? MediaCodec.BUFFER_FLAG_KEY_FRAME : 0;
                info.set(0, size, in.getSampleTime(), flags);
                muxer.writeSampleData(takeVideo ? videoOut : audioOut, buffer, info);
                in.advance();
            }
        } finally {
            videoIn.release();
            audioIn.release();
            if (muxer != null) {
                try {
                    if (started) muxer.stop();
                } finally {
                    muxer.release();
                }
            }
        }
    }

    private static int selectTrack(MediaExtractor extractor, String mimePrefix) throws IOException {
        for (int index = 0; index < extractor.getTrackCount(); index++) {
            String mime = extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME);
            if (mime != null && mime.startsWith(mimePrefix)) {
                extractor.selectTrack(index);
                return index;
            }
        }
        throw new IOException("no " + mimePrefix + " track");
    }

    private static int maxInput(MediaFormat format) {
        return format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE) ? format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE) : 0;
    }
}
