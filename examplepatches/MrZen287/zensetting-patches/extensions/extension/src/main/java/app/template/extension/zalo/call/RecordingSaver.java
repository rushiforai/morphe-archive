package app.template.extension.zalo.call;

import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.os.Environment;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/** Turns the recorder's temporary WAV into an m4a in private storage (WAV copy on failure). */
final class RecordingSaver {
    private RecordingSaver() { }

    static final String FOLDER = "ZaloRecordings";
    static final String RELATIVE_PATH = Environment.DIRECTORY_MUSIC + "/" + FOLDER;
    private static final String TAG = "RecordingSaver";

    private static final class Wav {
        int channels;
        int sampleRate;
        long dataOffset;
        long dataLength;
    }

    static void save(File wav, String peerName, String peerId, boolean outgoing, long when, long minDurationMs) {
        Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
        if (context == null || wav == null || !wav.isFile()) {
            ZenLog.w(Patch.CALL_RECORDING, TAG, "nothing to save");
            CallRecorder.toast("Không có dữ liệu ghi âm");
            return;
        }
        Wav info;
        try {
            info = parse(wav);
        } catch (Throwable failure) {
            ZenLog.e(Patch.CALL_RECORDING, TAG, "bad wav header", failure);
            info = null;
        }
        if (info != null) {
            long durationMs = info.dataLength * 1000L / ((long) info.sampleRate * info.channels * 2);
            if (durationMs < minDurationMs) {
                ZenLog.i(Patch.CALL_RECORDING, TAG, "too short (" + durationMs + " ms), dropped");
                //noinspection ResultOfMethodCallIgnored
                wav.delete();
                return;
            }
        } else if (wav.length() < 44 + 16000L * 2 * 2) { // unparsable and under ~2 s at 16 kHz
            //noinspection ResultOfMethodCallIgnored
            wav.delete();
            return;
        }
        String base = RecordingLibrary.prefix(peerId) + (outgoing ? "@out@" : "@in@") + fileBase(context, peerName, outgoing, when);
        if (info != null) {
            // [Antigravity 2026-12-06] Support Opus (.ogg on API 29+) and configurable AAC bitrate with graceful fallback
            String codec = CodecSupport.effectiveAudioCodec(context);
            if (RecordingCodecs.OPUS.equals(codec) && android.os.Build.VERSION.SDK_INT >= 29) {
                try {
                    String name = base + ".ogg";
                    saveEncoded(context, wav, info, name, opusPlan(info, CodecSupport.audioKbps(context, RecordingCodecs.OPUS)),
                        MediaMuxer.OutputFormat.MUXER_OUTPUT_OGG);
                    RecordingLibrary.rememberCaller(context, peerId, peerName);
                    //noinspection ResultOfMethodCallIgnored
                    wav.delete();
                    return;
                } catch (Throwable failure) {
                    ZenLog.w(Patch.CALL_RECORDING, TAG, "opus encode failed, falling back to aac", failure);
                }
            }
            try {
                String name = base + ".m4a";
                saveEncoded(context, wav, info, name, aacPlan(info, CodecSupport.audioKbps(context, RecordingCodecs.AAC)),
                    MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
                RecordingLibrary.rememberCaller(context, peerId, peerName);
                //noinspection ResultOfMethodCallIgnored
                wav.delete();
                return;
            } catch (Throwable failure) {
                ZenLog.e(Patch.CALL_RECORDING, TAG, "m4a encode failed, falling back to wav", failure);
            }
        }
        try {
            String name = base + ".wav";
            saveWavCopy(context, wav, name);
            RecordingLibrary.rememberCaller(context, peerId, peerName);
            //noinspection ResultOfMethodCallIgnored
            wav.delete();
        } catch (Throwable failure) {
            ZenLog.e(Patch.CALL_RECORDING, TAG, "wav copy failed", failure);
            CallRecorder.toast("Lưu bản ghi thất bại (giữ tại " + wav.getAbsolutePath() + ")");
        }
    }

    static String fileBase(Context context, String peerName, boolean outgoing, long when) {
        String template = app.template.extension.zalo.settings.ZenPrefs.of(context)
            .getString("recording_filename_template", "Cuoc_goi_{name}_{date}_{direction}");
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date(when));
        String value = template.replace("{name}", peerName == null || peerName.isEmpty() ? "Khong_ro" : peerName)
            .replace("{direction}", outgoing ? "OUT" : "IN").replace("{date}", stamp);
        value = value.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_").trim().replaceAll("^[. ]+|[. ]+$", "");
        value = cleanExportName(value);
        if (value.isEmpty()) value = "Cuoc_goi_" + stamp;
        if (value.length() > 110) value = value.substring(0, 110);
        return value;
    }
    static String cleanExportName(String value) {
        return java.text.Normalizer.normalize(value.replace('đ', 'd').replace('Đ', 'D'),
                java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "").replaceAll("[^a-zA-Z0-9._-]+", "_")
            .replaceAll("_+", "_").replaceAll("^[._]+|[._]+$", "");
    }

    // ---- WAV parsing ----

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

    static synchronized void publish(File temp, File dir, String name, long time) throws IOException {
        File target = new File(dir, name);
        if (target.exists()) {
            int dot = name.lastIndexOf('.');
            target = new File(dir, name.substring(0, dot) + "-" + java.util.UUID.randomUUID()
                + name.substring(dot));
        }
        if (!temp.renameTo(target)) throw new IOException("Cannot finish private recording");
        target.setLastModified(time);
    }

    static File privateDirectory(Context context) {
        return new File(context.getNoBackupFilesDir(), "ZenRecordings");
    }

    static File temporaryFile(Context context) throws IOException {
        File dir = privateDirectory(context);
        if (!dir.isDirectory() && !dir.mkdirs() && !dir.isDirectory()) {
            throw new IOException("Cannot create private recording folder");
        }
        return File.createTempFile("recording-", ".pending", dir);
    }

    private static void saveWavCopy(Context context, File wav, String name) throws IOException {
        File temp = temporaryFile(context);
        try {
            java.nio.file.Files.copy(wav.toPath(), temp.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            publish(temp, temp.getParentFile(), name, System.currentTimeMillis());
        } finally {
            java.nio.file.Files.deleteIfExists(temp.toPath());
        }
    }

    // [Antigravity 2026-12-06] Configurable AAC/Opus audio encoding plan with optional linear resampling
    private static final class AudioPlan {
        String mime;
        int sampleRate;
        int channels;
        int bitRate;
    }

    private static AudioPlan aacPlan(Wav info, int kbps) {
        AudioPlan plan = new AudioPlan();
        plan.mime = MediaFormat.MIMETYPE_AUDIO_AAC;
        plan.sampleRate = info.sampleRate;
        plan.channels = info.channels;
        plan.bitRate = RecordingCodecs.aacBitRate(kbps, info.channels);
        return plan;
    }

    private static AudioPlan opusPlan(Wav info, int kbps) {
        AudioPlan plan = new AudioPlan();
        plan.mime = MediaFormat.MIMETYPE_AUDIO_OPUS;
        plan.sampleRate = RecordingCodecs.opusSampleRate(info.sampleRate, kbps);
        plan.channels = info.channels;
        plan.bitRate = kbps * 1000;
        return plan;
    }

    private static void saveEncoded(Context context, File wav, Wav info, String name, AudioPlan plan, int muxerFormat) throws Exception {
        File temp = temporaryFile(context);
        try {
            encode(wav, info, new MediaMuxer(temp.getAbsolutePath(), muxerFormat), plan);
            publish(temp, temp.getParentFile(), name, System.currentTimeMillis());
        } finally {
            java.nio.file.Files.deleteIfExists(temp.toPath());
        }
    }

    private static void encode(File wav, Wav info, MediaMuxer muxer, AudioPlan plan) throws IOException {
        MediaFormat format = MediaFormat.createAudioFormat(plan.mime, plan.sampleRate, plan.channels);
        if (MediaFormat.MIMETYPE_AUDIO_AAC.equals(plan.mime)) {
            format.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
        }
        format.setInteger(MediaFormat.KEY_BIT_RATE, plan.bitRate);
        format.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384);
        RecordingCodecs.Resampler resampler = plan.sampleRate == info.sampleRate ? null
            : new RecordingCodecs.Resampler(info.channels, info.sampleRate, plan.sampleRate);
        ZenLog.i(Patch.CALL_RECORDING, TAG, "encode " + plan.mime + " " + plan.bitRate / 1000 + "kbps "
            + info.channels + "ch " + info.sampleRate + (resampler != null ? "->" + plan.sampleRate : "") + "Hz");
        MediaCodec codec = null;
        boolean muxerStarted = false;
        boolean codecStarted = false;
        try (RandomAccessFile in = new RandomAccessFile(wav, "r")) {
            codec = MediaCodec.createEncoderByType(plan.mime);
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            codec.start();
            codecStarted = true;
            in.seek(info.dataOffset);
            long remaining = info.dataLength;
            int frameBytes = info.channels * 2;
            long bytesPerSecond = (long) plan.sampleRate * frameBytes;
            long fed = 0;
            byte[] chunk = new byte[8192];
            byte[] pending = chunk;
            int pendingAt = 0;
            int pendingEnd = 0;
            MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
            int track = -1;
            boolean inputDone = false;
            boolean outputDone = false;
            long lastProgress = android.os.SystemClock.elapsedRealtime();
            while (!outputDone) {
                if (android.os.SystemClock.elapsedRealtime() - lastProgress > 5000L) {
                    throw new IOException("Audio encoder stopped making progress");
                }
                if (!inputDone) {
                    int index = codec.dequeueInputBuffer(10_000);
                    if (index >= 0) {
                        lastProgress = android.os.SystemClock.elapsedRealtime();
                        ByteBuffer buffer = codec.getInputBuffer(index);
                        buffer.clear();
                        if (pendingAt >= pendingEnd) {
                            int want = (int) Math.min(chunk.length, remaining);
                            int got = want > 0 ? readUpTo(in, chunk, want) : 0;
                            got -= got % frameBytes;
                            if (got > 0) {
                                remaining -= got;
                                if (resampler != null) {
                                    pending = resampler.process(chunk, 0, got);
                                } else {
                                    pending = chunk;
                                }
                                pendingAt = 0;
                                pendingEnd = resampler != null ? pending.length : got;
                            } else {
                                pendingAt = 0;
                                pendingEnd = 0;
                                codec.queueInputBuffer(index, 0, 0, fed * 1_000_000L / bytesPerSecond,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                                inputDone = true;
                            }
                        }
                        if (!inputDone) {
                            int size = Math.min(pendingEnd - pendingAt, buffer.capacity());
                            size -= size % frameBytes;
                            if (size <= 0 && pendingEnd > pendingAt) throw new IOException("encoder input buffer too small");
                            buffer.put(pending, pendingAt, size);
                            codec.queueInputBuffer(index, 0, size, fed * 1_000_000L / bytesPerSecond, 0);
                            pendingAt += size;
                            fed += size;
                        }
                    }
                }
                int out = codec.dequeueOutputBuffer(bufferInfo, 10_000);
                if (out == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    lastProgress = android.os.SystemClock.elapsedRealtime();
                    if (muxerStarted) throw new IllegalStateException("format changed twice");
                    track = muxer.addTrack(codec.getOutputFormat());
                    muxer.start();
                    muxerStarted = true;
                } else if (out >= 0) {
                    lastProgress = android.os.SystemClock.elapsedRealtime();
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
            try {
                if (codec != null) codec.release();
            } catch (RuntimeException failure) {
                ZenLog.swallowed(Patch.CALL_RECORDING, TAG, "releasing the audio encoder failed", failure);
            }
            try {
                if (muxerStarted) muxer.stop();
            } catch (RuntimeException failure) {
                ZenLog.swallowed(Patch.CALL_RECORDING, TAG, "stopping the muxer failed", failure);
            }
            muxer.release();
        }
    }

    private static int readUpTo(RandomAccessFile in, byte[] into, int want) throws IOException {
        int got = 0;
        while (got < want) {
            int read = in.read(into, got, want - got);
            if (read <= 0) break;
            got += read;
        }
        return got;
    }
}
