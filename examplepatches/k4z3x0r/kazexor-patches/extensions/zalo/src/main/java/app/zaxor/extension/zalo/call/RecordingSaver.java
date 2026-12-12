/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.DocumentsContract;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Turns the recorder's temporary WAV into an m4a (or an Opus ogg) in Music/ZaloRecordings, or a video
 * recording into an mp4 in Movies/ZaloRecordings, or either into the chosen folder (WAV copy on failure).
 */
final class RecordingSaver {
    private RecordingSaver() { }

    static final String FOLDER = "ZaloRecordings";
    static final String RELATIVE_PATH = Environment.DIRECTORY_MUSIC + "/" + FOLDER;
    static final String VIDEO_RELATIVE_PATH = Environment.DIRECTORY_MOVIES + "/" + FOLDER;
    private static final String TAG = "RecordingSaver";

    private static final class Wav {
        int channels;
        int sampleRate;
        long dataOffset;
        long dataLength;
    }

    /** Where a recording was saved, so auto-send can delete it after a confirmed send. */
    static final class Saved {
        final Uri uri;    // MediaStore row or SAF document
        final File file;  // direct file (older Android, default folder)
        final String name;

        Saved(Uri uri, File file, String name) {
            this.uri = uri;
            this.file = file;
            this.name = name;
        }

        /** Best-effort delete of the saved recording; true when it is gone. */
        boolean delete(Context context) {
            try {
                if (file != null) return file.delete() || !file.exists();
                if (uri == null) return false;
                if (DocumentsContract.isDocumentUri(context, uri)) {
                    return DocumentsContract.deleteDocument(context.getContentResolver(), uri);
                }
                return context.getContentResolver().delete(uri, null, null) > 0;
            } catch (Exception failure) {
                ZaxorLog.e(Patch.CALL_RECORDING, TAG, "deleting the sent recording failed", failure);
                return false;
            }
        }
    }

    /** One finished recording, handed over by {@link CallRecorder}. */
    static final class Job {
        File wav;              // native recorder output
        File video;            // video-only mp4 of a video recording, or null
        boolean videoFailed;   // a video recording whose video could not be made
        long[] cuts;           // paused {start, end} pairs in ns from the WAV start, or null
        long recordedMs = -1;  // time actually recorded (pauses excluded), -1 when unknown
        String peerName;       // the 1-1 peer's name, or the group's name for a group call
        boolean group;         // a group call recording (named as such, never auto-sent for now)
        boolean outgoing;
        long when;
        long minDurationMs;
        long peerUid;          // the call peer's Zalo uid, or 0 when unknown
        String groupConvId;    // authoritative "group_<id>" for group calls, or empty when unknown
        RecordingProgress.Job progress; // what the progress popup shows for this recording
    }

    /**
     * Encodes the WAV to m4a (ogg when Opus is chosen; AAC again if Opus fails) in the cache, leaving out
     * paused ranges (WAV kept as-is on failure). For a video recording the audio is always AAC and is then
     * muxed with the video into an mp4; if that fails the m4a is saved instead. The result is copied into the
     * chosen folder or Music/ZaloRecordings (Movies/ZaloRecordings for mp4), then the cache copy goes to
     * {@link RecordingSender} for auto-send.
     */
    static void save(Job job) {
        Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
        RecordingRetention.maybeSweepAsync(context);
        RecordingProgress.Job progress = job.progress;
        File wav = job.wav;
        boolean haveWav = wav != null && wav.isFile();
        if (context == null || (!haveWav && job.video == null)) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "nothing to save");
            deleteAll(wav, job.video);
            progress.noData();
            RecordingProgressUi.toastIfHidden(CallRecorder.text("Không có dữ liệu ghi âm", "No recorded audio data"));
            return;
        }
        Wav info = null;
        if (haveWav) {
            try {
                info = parse(wav);
            } catch (Throwable failure) {
                ZaxorLog.e(Patch.CALL_RECORDING, TAG, "bad wav header", failure);
            }
        }
        long[] segments = null;
        long recordedDurationMs = job.recordedMs >= 0 ? job.recordedMs : 0L;
        if (info != null) {
            long bytesPerSecond = (long) info.sampleRate * info.channels * 2;
            segments = keptSegments(info.dataLength, info.channels * 2, bytesPerSecond, job.cuts);
            long kept = 0;
            for (int index = 1; index < segments.length; index += 2) kept += segments[index];
            long durationMs = kept * 1000L / bytesPerSecond;
            recordedDurationMs = durationMs;
            if (durationMs < job.minDurationMs) {
                ZaxorLog.i(Patch.CALL_RECORDING, TAG, "too short (" + durationMs + " ms), dropped");
                deleteAll(wav, job.video);
                progress.dropped();
                return;
            }
        } else if (job.recordedMs >= 0 && job.recordedMs < job.minDurationMs) {
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "too short (" + job.recordedMs + " ms), dropped");
            deleteAll(wav, job.video);
            progress.dropped();
            return;
        } else if (job.video == null && wav.length() < 44 + 16000L * 2 * 2) { // unparsable and under ~2 s at 16 kHz
            deleteAll(wav);
            progress.dropped();
            return;
        }
        File audio = null;
        String audioExtension = "m4a";
        if (info != null) {
            progress.start(RecordingProgress.Step.ENCODE);
            // Opus (ogg) only for audio-only recordings; audio that goes into a video's mp4 stays AAC.
            boolean opusFailed = false;
            if (job.video == null && RecordingCodecs.OPUS.equals(CodecSupport.storedAudioCodec(context))) {
                int kbps = CodecSupport.audioKbps(context, RecordingCodecs.OPUS);
                try {
                    if (!CodecSupport.canEncodeOpus()) throw new IOException("no Opus encoder (API " + Build.VERSION.SDK_INT + ")");
                    audio = File.createTempFile("zaxor-recording-", ".ogg", context.getCacheDir());
                    encode(wav, info, segments, new MediaMuxer(audio.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_OGG),
                        opusPlan(info, kbps), progress);
                    audioExtension = "ogg";
                } catch (Throwable failure) {
                    ZaxorLog.e(Patch.CALL_RECORDING, TAG, "opus encode failed, falling back to aac", failure);
                    deleteAll(audio);
                    audio = null;
                    opusFailed = true;
                    progress.start(RecordingProgress.Step.ENCODE); // the AAC pass starts the percent over
                }
            }
            if (audio == null) {
                try {
                    audio = File.createTempFile("zaxor-recording-", ".m4a", context.getCacheDir());
                    encode(wav, info, segments, new MediaMuxer(audio.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4),
                        aacPlan(info, CodecSupport.audioKbps(context, RecordingCodecs.AAC)), progress);
                    audioExtension = "m4a";
                    if (opusFailed) progress.codecFallback(RecordingProgress.Step.ENCODE);
                } catch (Throwable failure) {
                    ZaxorLog.e(Patch.CALL_RECORDING, TAG, "m4a encode failed, falling back to wav", failure);
                    deleteAll(audio);
                    audio = null;
                    progress.warn(RecordingProgress.Step.ENCODE);
                }
            }
        }
        boolean videoLost = job.videoFailed;
        File source = null;
        String extension = null;
        if (job.video != null) {
            if (audio == null && !haveWav) {
                source = job.video; // no audio at all: the video-only file is the recording
                extension = "mp4";
            } else if (audio != null) {
                File muxed = null;
                progress.start(RecordingProgress.Step.MUX);
                try {
                    muxed = File.createTempFile("zaxor-recording-", ".mp4", context.getCacheDir());
                    remux(job.video, audio, muxed, progress);
                    source = muxed;
                    extension = "mp4";
                } catch (Throwable failure) {
                    ZaxorLog.e(Patch.CALL_RECORDING, TAG, "mp4 mux failed, saving the audio only", failure);
                    deleteAll(muxed);
                    videoLost = true;
                    progress.warn(RecordingProgress.Step.MUX);
                }
            } else {
                videoLost = true;
            }
        }
        if (source == null) {
            source = audio != null ? audio : wav;
            extension = audio != null ? audioExtension : "wav";
        }
        String mime = mimeOf(extension);
        String name = fileBase(job.peerName, job.group, job.outgoing, job.when) + "." + extension;
        Saved saved = null;
        String savedNote = null;
        String folder = relativePath(mime);
        Uri tree = RecordingFolder.tree(context);
        if (videoLost && !"mp4".equals(extension)) progress.markVideoLost();
        progress.folder(tree != null ? describeFolder(context, folder) : folder);
        progress.start(RecordingProgress.Step.SAVE);
        if (tree != null) {
            try {
                Uri document = RecordingFolder.write(context, tree, source, name, RecordingFolder.mimeFor(extension, mime));
                saved = new Saved(document, null, name);
                folder = describeFolder(context, folder);
            } catch (Throwable failure) {
                ZaxorLog.e(Patch.CALL_RECORDING, TAG, "writing to the chosen folder failed, using the default folder", failure);
                boolean vietnamese = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context);
                savedNote = (vietnamese ? "Không ghi được vào thư mục đã chọn, đã lưu vào "
                    : "Could not write to the chosen folder, saved to ") + relativePath(mime) + ": " + name;
            }
        }
        if (saved == null) {
            try {
                Target target = saveCopy(context, source, name, mime);
                saved = new Saved(target.uri, target.file, name);
            } catch (Throwable failure) {
                ZaxorLog.e(Patch.CALL_RECORDING, TAG, "default folder copy failed", failure);
                if (source != wav) deleteAll(source);
                if (source != audio) deleteAll(audio);
                if (source != job.video) deleteAll(job.video);
                String kept = (haveWav ? wav : source).getAbsolutePath();
                progress.saveFailed(kept);
                RecordingProgressUi.toastIfHidden(
                    CallRecorder.text("Lưu bản ghi thất bại (giữ tại ", "Saving recording failed (kept at ") + kept + ")");
                return;
            }
        }
        progress.saved(name, folder, saved, savedNote != null);
        try {
            String indexConvId;
            if (job.group) {
                indexConvId = (job.groupConvId != null && !job.groupConvId.trim().isEmpty())
                    ? job.groupConvId.trim() : "";
            } else {
                indexConvId = job.peerUid > 0 ? String.valueOf(job.peerUid) : "";
            }
            CallRecordingIndex.recordSaved(
                context,
                indexConvId,
                job.peerName,
                name,
                saved.uri,
                saved.file,
                job.outgoing,
                job.group,
                "mp4".equals(extension),
                job.when,
                recordedDurationMs,
                source.length()
            );
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "recording index update failed", failure);
        }
        if (videoLost && !"mp4".equals(extension)) {
            RecordingProgressUi.toastIfHidden(
                CallRecorder.text("Không ghi được hình, đã lưu âm thanh", "Could not record video, saved audio only"));
        } else {
            RecordingProgressUi.toastIfHidden(savedNote != null ? savedNote
                : !"wav".equals(extension) ? CallRecorder.text("Đã lưu: ", "Saved: ") + name
                    : CallRecorder.text("Không chuyển được sang M4A, đã lưu định dạng WAV: ",
                        "Could not convert to M4A, saved as WAV: ") + name);
        }
        if (source != wav) deleteAll(wav);
        if (source != audio) deleteAll(audio);
        if (source != job.video) deleteAll(job.video);
        // The sender takes over the cache copy (moves or deletes it).
        RecordingSender.sendIfEnabled(context, source, name, extension, job.peerUid, job.group, saved, progress);
    }

    /** MIME type of a saved recording by its extension (mp4, m4a, ogg, wav). */
    static String mimeOf(String extension) {
        if ("mp4".equals(extension)) return "video/mp4";
        if ("m4a".equals(extension)) return "audio/mp4";
        if ("ogg".equals(extension)) return "audio/ogg";
        return "audio/x-wav";
    }

    private static String relativePath(String mime) {
        return mime.startsWith("video/") ? VIDEO_RELATIVE_PATH : RELATIVE_PATH;
    }

    /** The chosen folder's display path, or {@code fallback} when it cannot be read. */
    private static String describeFolder(Context context, String fallback) {
        try {
            String described = RecordingFolder.describe(context);
            return described != null ? described : fallback;
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "chosen folder name unavailable", failure);
            return fallback;
        }
    }

    /**
     * Byte ranges of the WAV data chunk to keep, as flattened {offset, length} pairs: everything except
     * the paused {@code cuts} ({start, end} ns pairs from the WAV start, sorted; null keeps all).
     * Boundaries are aligned to whole sample frames.
     */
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

    private static void deleteAll(File... files) {
        for (File file : files) {
            if (file != null) //noinspection ResultOfMethodCallIgnored
                file.delete();
        }
    }

    /** {@code <name>_<in|out>_<time>}; group calls get a {@code group} marker: {@code <group>_group_<in|out>_<time>}. */
    static String fileBase(String peerName, boolean group, boolean outgoing, long when) {
        String name = peerName == null ? "" : peerName.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", " ")
            .replaceAll("\\s+", "_").replaceAll("^[._]+|[._]+$", "");
        if (name.length() > 40) name = name.substring(0, 40);
        if (name.isEmpty()) name = "call";
        return name + (group ? "_group" : "") + "_" + (outgoing ? "out" : "in") + "_"
            + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date(when));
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

    private static final class Target {
        Uri uri;          // MediaStore row (API 29+)
        File file;        // direct file (older Android)
        ParcelFileDescriptor descriptor;
    }

    private static Target open(Context context, String name, String mime) throws IOException {
        Target target = new Target();
        boolean video = mime.startsWith("video/");
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath(mime));
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);
            target.uri = context.getContentResolver().insert(video ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                : MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values);
            if (target.uri == null) throw new IOException("MediaStore insert failed");
            target.descriptor = context.getContentResolver().openFileDescriptor(target.uri, "rw");
            if (target.descriptor == null) throw new IOException("cannot open " + target.uri);
        } else {
            File dir = new File(context.getExternalFilesDir(video ? Environment.DIRECTORY_MOVIES
                : Environment.DIRECTORY_MUSIC), FOLDER);
            if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("cannot create " + dir);
            target.file = new File(dir, name);
        }
        return target;
    }

    private static void finish(Context context, Target target) {
        closeQuietly(target);
        if (target.uri != null) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            context.getContentResolver().update(target.uri, values, null, null);
        }
    }

    private static void discard(Context context, Target target) {
        closeQuietly(target);
        try {
            if (target.uri != null) context.getContentResolver().delete(target.uri, null, null);
            if (target.file != null) //noinspection ResultOfMethodCallIgnored
                target.file.delete();
        } catch (RuntimeException failure) {
            ZaxorLog.swallowed(Patch.CALL_RECORDING, TAG, "discarding the unfinished recording failed", failure);
        }
    }

    private static void closeQuietly(Target target) {
        try {
            if (target.descriptor != null) target.descriptor.close();
        } catch (IOException failure) {
            ZaxorLog.swallowed(Patch.CALL_RECORDING, TAG, "closing the recording file failed", failure);
        }
        target.descriptor = null;
    }

    private static Target saveCopy(Context context, File source, String name, String mime) throws IOException {
        Target target = open(context, name, mime);
        try {
            ContentResolver resolver = context.getContentResolver();
            try (InputStream in = new FileInputStream(source);
                 OutputStream out = target.uri != null ? resolver.openOutputStream(target.uri, "w")
                     : new java.io.FileOutputStream(target.file)) {
                byte[] buffer = new byte[64 * 1024];
                for (int read; (read = in.read(buffer)) > 0; ) out.write(buffer, 0, read);
            }
            finish(context, target);
            return target;
        } catch (IOException | RuntimeException failure) {
            discard(context, target);
            throw failure;
        }
    }

    // ---- PCM16 -> AAC/m4a or Opus/ogg ----

    /** Encoder settings of one audio pass. */
    private static final class AudioPlan {
        String mime;
        int sampleRate;  // encoder input rate; differs from the WAV's when resampling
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

    /**
     * Encodes the kept {@code segments} ({offset, length} pairs in the data chunk) back to back,
     * resampling linearly when the plan's rate differs from the WAV's.
     */
    private static void encode(File wav, Wav info, long[] segments, MediaMuxer muxer, AudioPlan plan,
            RecordingProgress.Job progress) throws IOException {
        MediaFormat format = MediaFormat.createAudioFormat(plan.mime, plan.sampleRate, plan.channels);
        if (MediaFormat.MIMETYPE_AUDIO_AAC.equals(plan.mime)) {
            format.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
        }
        format.setInteger(MediaFormat.KEY_BIT_RATE, plan.bitRate);
        format.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384);
        RecordingCodecs.Resampler resampler = plan.sampleRate == info.sampleRate ? null
            : new RecordingCodecs.Resampler(info.channels, info.sampleRate, plan.sampleRate);
        ZaxorLog.i(Patch.CALL_RECORDING, TAG, "encode " + plan.mime + " " + plan.bitRate / 1000 + "kbps "
            + info.channels + "ch " + info.sampleRate + (resampler != null ? "->" + plan.sampleRate : "") + "Hz");
        MediaCodec codec = MediaCodec.createEncoderByType(plan.mime);
        boolean muxerStarted = false;
        boolean codecStarted = false;
        try (RandomAccessFile in = new RandomAccessFile(wav, "r")) {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            codec.start();
            codecStarted = true;
            int segment = 0;
            long remaining = segments.length >= 2 ? segments[1] : 0;
            if (segments.length >= 2) in.seek(info.dataOffset + segments[0]);
            int frameBytes = info.channels * 2;
            long bytesPerSecond = (long) plan.sampleRate * frameBytes; // of the encoder input
            long fed = 0;   // encoder input bytes
            long read = 0;  // WAV bytes, for the percent
            long total = 0;
            for (int index = 1; index < segments.length; index += 2) total += segments[index];
            byte[] chunk = new byte[8192];
            byte[] pending = chunk; // encoder input not queued yet: pending[pendingAt, pendingEnd)
            int pendingAt = 0;
            int pendingEnd = 0;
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
                        if (pendingAt >= pendingEnd) {
                            while (remaining <= 0 && segment + 3 < segments.length) {
                                segment += 2;
                                in.seek(info.dataOffset + segments[segment]);
                                remaining = segments[segment + 1];
                            }
                            int want = (int) Math.min(chunk.length, remaining);
                            int got = want > 0 ? readUpTo(in, chunk, want) : 0;
                            got -= got % frameBytes; // only short at the end of the file
                            if (got > 0) {
                                remaining -= got;
                                read += got;
                                if (resampler != null) {
                                    pending = resampler.process(chunk, 0, got);
                                } else {
                                    pending = chunk;
                                }
                                pendingAt = 0;
                                pendingEnd = resampler != null ? pending.length : got;
                                if (total > 0) progress.progress(RecordingProgress.Step.ENCODE, (double) read / total);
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
                ZaxorLog.swallowed(Patch.CALL_RECORDING, TAG, "stopping the audio encoder failed", failure);
            }
            codec.release();
            try {
                if (muxerStarted) muxer.stop();
            } catch (RuntimeException failure) {
                ZaxorLog.swallowed(Patch.CALL_RECORDING, TAG, "stopping the muxer failed", failure);
            }
            muxer.release();
        }
    }

    /** Reads until {@code want} bytes are in {@code into} or the file ends; returns the count. */
    private static int readUpTo(RandomAccessFile in, byte[] into, int want) throws IOException {
        int got = 0;
        while (got < want) {
            int read = in.read(into, got, want - got);
            if (read <= 0) break;
            got += read;
        }
        return got;
    }

    // ---- video-only mp4 + m4a -> mp4 ----

    /** Copies the video track of {@code video} and the audio track of {@code audio} into {@code out}. */
    private static void remux(File video, File audio, File out, RecordingProgress.Job progress) throws IOException {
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
            long totalUs = Math.max(durationUs(videoFormat), durationUs(audioFormat));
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
                if (totalUs > 0) progress.progress(RecordingProgress.Step.MUX, (double) Math.min(videoTime, audioTime) / totalUs);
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

    private static long durationUs(MediaFormat format) {
        return format.containsKey(MediaFormat.KEY_DURATION) ? format.getLong(MediaFormat.KEY_DURATION) : 0;
    }

    private static int maxInput(MediaFormat format) {
        return format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE) ? format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE) : 0;
    }
}
