/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Records microphone audio and muxes it into Locket's video file.

package me.toidicakhia.extension.locket.camera;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.media.MediaMuxer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

@SuppressWarnings("unused")
public final class LocketAudioRecorder {

    private static final String TAG = "LocketAudioRecorder";
    private static final Object LOCK = new Object();
    private static final int SAMPLE_RATE = 44_100;
    private static final int AUDIO_BIT_RATE = 128_000;
    private static final int BUFFER_CAPACITY = 4 * 1024 * 1024;
    private static final long MIN_AUDIO_BYTES = 1_024L;
    private static final long MAX_OFFSET_US = 2_000_000L;
    private static final long RECORDER_TIMEOUT_MS = 5_000L;

    private static HandlerThread audioThread;
    private static Handler audioHandler;
    private static MediaRecorder activeRecorder;
    private static File activeAudioFile;
    private static long videoStartNs;
    private static long audioStartNs;

    private LocketAudioRecorder() {}

    static boolean resolveShouldCapture(boolean paused, boolean recordVideoEnabled,
            boolean microphoneEnabled, boolean permissionGranted) {
        return !paused && recordVideoEnabled && microphoneEnabled && permissionGranted;
    }

    static long resolveAudioOffsetUs(long videoStart, long audioStart) {
        if (videoStart <= 0L || audioStart <= 0L) {
            return 0L;
        }
        long offset = (audioStart - videoStart) / 1_000L;
        return Math.max(-MAX_OFFSET_US, Math.min(MAX_OFFSET_US, offset));
    }

    public static boolean shouldCaptureAudio() {
        try {
            boolean paused = LocketSettings.isPaused();
            boolean recordVideoEnabled = LocketSettings.RECORD_VIDEO.get();
            boolean microphoneEnabled = LocketSettings.MICROPHONE.get();
            Context context = LocketPreferences.getAppContext();
            boolean permissionGranted = context != null
                    && context.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
                            == android.content.pm.PackageManager.PERMISSION_GRANTED;
            return resolveShouldCapture(paused, recordVideoEnabled, microphoneEnabled, permissionGranted);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "shouldCaptureAudio failed", error);
            return false;
        }
    }

    public static void onRecordingStart() {
        try {
            synchronized (LOCK) {
                stopAndReleaseLocked(false);
                if (!shouldCaptureAudio()) {
                    LocketLogger.d(TAG, "audio capture skipped (toggle off or no permission)");
                    return;
                }
                Context context = LocketPreferences.getAppContext();
                if (context == null) {
                    LocketLogger.w(TAG, "audio capture skipped: context unavailable");
                    return;
                }
                File directory = new File(context.getCacheDir(), "locket-audio");
                if (!directory.exists() && !directory.mkdirs()) {
                    LocketLogger.w(TAG, "audio capture skipped: cannot create cache directory");
                    return;
                }
                File file = new File(directory, "mic-" + System.currentTimeMillis() + ".m4a");
                Handler handler = ensureAudioHandlerLocked();
                if (handler == null) {
                    LocketLogger.w(TAG, "audio capture skipped: no audio looper");
                    return;
                }
                final long startNs = System.nanoTime();
                final File output = file;
                final AtomicReference<MediaRecorder> recorderRef = new AtomicReference<>();
                final AtomicReference<Throwable> errorRef = new AtomicReference<>();
                final AtomicReference<Long> startedRef = new AtomicReference<>(startNs);
                boolean completed = runBlocking(handler, () -> {
                    MediaRecorder recorder = null;
                    try {
                        recorder = new MediaRecorder();
                        recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
                        recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
                        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
                        recorder.setAudioSamplingRate(SAMPLE_RATE);
                        recorder.setAudioEncodingBitRate(AUDIO_BIT_RATE);
                        recorder.setAudioChannels(1);
                        recorder.setOutputFile(output.getAbsolutePath());
                        recorder.prepare();
                        recorder.start();
                        startedRef.set(System.nanoTime());
                        recorderRef.set(recorder);
                    } catch (Throwable error) {
                        errorRef.set(error);
                        releaseQuietly(recorder);
                        deleteQuietly(output);
                    }
                });
                MediaRecorder recorder = recorderRef.get();
                long startedNs = startedRef.get();
                if (!completed || recorder == null) {
                    Throwable error = errorRef.get();
                    LocketLogger.w(TAG, "audio capture failed to start"
                            + (error == null ? "" : ": " + error), error);
                    return;
                }
                activeRecorder = recorder;
                activeAudioFile = file;
                videoStartNs = startNs;
                audioStartNs = startedNs;
                LocketLogger.i(TAG, "audio capture started file=" + file.getName()
                        + " offsetUs=" + resolveAudioOffsetUs(startNs, startedNs));
            }
        } catch (Throwable error) {
            LocketLogger.w(TAG, "onRecordingStart failed", error);
        }
    }

    public static void onRecordingFinalized(Uri uri) {
        File captured;
        long offsetUs;
        try {
            synchronized (LOCK) {
                MediaRecorder recorder = activeRecorder;
                File file = activeAudioFile;
                if (recorder == null && file == null) {
                    return;
                }
                offsetUs = resolveAudioOffsetUs(videoStartNs, audioStartNs);
                activeRecorder = null;
                activeAudioFile = null;
                videoStartNs = 0L;
                audioStartNs = 0L;
                boolean stopped = stopRecorder(recorder);
                if (stopped) {
                    captured = file;
                } else {
                    deleteQuietly(file);
                    captured = null;
                }
            }
        } catch (Throwable error) {
            LocketLogger.w(TAG, "onRecordingFinalized stop failed", error);
            return;
        }
        if (captured == null) {
            return;
        }
        try {
            if (uri == null || Uri.EMPTY.equals(uri)) {
                LocketLogger.d(TAG, "recording ended without output file; discarding audio");
                return;
            }
            if (!captured.exists() || captured.length() < MIN_AUDIO_BYTES) {
                LocketLogger.w(TAG, "captured audio is empty; leaving video unchanged");
                return;
            }
            boolean merged;
            File videoFile = resolveFile(uri);
            if (videoFile != null) {
                merged = mergeFile(videoFile, captured, offsetUs);
            } else {
                merged = mergeContentUri(uri, captured, offsetUs);
            }
            LocketLogger.i(TAG, "audio merge " + (merged ? "succeeded" : "skipped")
                    + " uri=" + uri + " audioBytes=" + captured.length() + " offsetUs=" + offsetUs);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "audio merge failed; leaving video unchanged", error);
        } finally {
            deleteQuietly(captured);
        }
    }

    private static Handler ensureAudioHandlerLocked() {
        Handler handler = audioHandler;
        if (handler != null) {
            return handler;
        }
        HandlerThread thread = new HandlerThread("locket-audio");
        thread.start();
        audioThread = thread;
        handler = new Handler(thread.getLooper());
        audioHandler = handler;
        return handler;
    }

    private static boolean runBlocking(Handler handler, Runnable task) {
        CountDownLatch latch = new CountDownLatch(1);
        boolean posted = handler.post(() -> {
            try {
                task.run();
            } finally {
                latch.countDown();
            }
        });
        if (!posted) {
            return false;
        }
        try {
            return latch.await(RECORDER_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static boolean stopRecorder(MediaRecorder recorder) {
        if (recorder == null) {
            return false;
        }
        Handler handler = audioHandler;
        if (handler == null) {
            releaseQuietly(recorder);
            return false;
        }
        final AtomicReference<Boolean> stoppedRef = new AtomicReference<>(false);
        boolean completed = runBlocking(handler, () -> {
            boolean stopped = false;
            try {
                recorder.stop();
                stopped = true;
            } catch (Throwable error) {
                LocketLogger.w(TAG, "MediaRecorder.stop failed", error);
            } finally {
                releaseQuietly(recorder);
            }
            stoppedRef.set(stopped);
        });
        return completed && Boolean.TRUE.equals(stoppedRef.get());
    }

    private static void releaseRecorder(MediaRecorder recorder) {
        if (recorder == null) {
            return;
        }
        Handler handler = audioHandler;
        if (handler == null) {
            releaseQuietly(recorder);
            return;
        }
        CountDownLatch latch = new CountDownLatch(1);
        boolean posted = handler.post(() -> {
            try {
                releaseQuietly(recorder);
            } finally {
                latch.countDown();
            }
        });
        if (!posted) {
            releaseQuietly(recorder);
            return;
        }
        try {
            latch.await(RECORDER_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        }
    }

    private static void stopAndReleaseLocked(boolean stop) {
        MediaRecorder recorder = activeRecorder;
        File file = activeAudioFile;
        activeRecorder = null;
        activeAudioFile = null;
        videoStartNs = 0L;
        audioStartNs = 0L;
        if (recorder != null) {
            if (stop) {
                if (!stopRecorder(recorder)) {
                    LocketLogger.w(TAG, "previous audio capture could not be stopped");
                }
            } else {
                releaseRecorder(recorder);
            }
        }
        if (file != null) {
            deleteQuietly(file);
        }
    }

    private static File resolveFile(Uri uri) {
        try {
            String scheme = uri.getScheme();
            if (scheme == null || scheme.isEmpty() || "file".equalsIgnoreCase(scheme)) {
                String path = uri.getPath();
                return path == null || path.isEmpty() ? null : new File(path);
            }
        } catch (Throwable ignored) {

        }
        return null;
    }

    private static boolean mergeFile(File videoFile, File audioFile, long offsetUs) {
        if (videoFile == null || !videoFile.exists() || videoFile.length() == 0L) {
            return false;
        }
        File parent = videoFile.getParentFile();
        if (parent == null) {
            return false;
        }
        File merged = new File(parent, videoFile.getName() + ".merged.tmp");
        boolean ok = false;
        try {
            deleteQuietly(merged);
            if (!muxAudio(videoFile, audioFile, merged, offsetUs)) {
                return false;
            }
            File backup = new File(parent, videoFile.getName() + ".orig.tmp");
            deleteQuietly(backup);
            if (!videoFile.renameTo(backup)) {
                LocketLogger.w(TAG, "could not stage original video for replacement");
                return false;
            }
            if (merged.renameTo(videoFile)) {
                deleteQuietly(backup);
                ok = true;
            } else {
                backup.renameTo(videoFile);
                LocketLogger.w(TAG, "could not replace original video with merged output");
            }
            return ok;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "file mux failed", error);
            return false;
        } finally {
            if (!ok) {
                deleteQuietly(merged);
            }
        }
    }

    interface OutputStreamOpener {
        OutputStream open() throws Exception;
    }

    static final int WRITE_OK = 0;
    static final int WRITE_FAILED_NOT_OPENED = 1;
    static final int WRITE_FAILED_RESTORED = 2;
    static final int WRITE_FAILED_RESTORE_FAILED = 3;

    static boolean isBackupVerified(File backup, long copiedBytes, long expectedBytes) {
        if (backup == null || copiedBytes <= 0L || !backup.isFile() || backup.length() != copiedBytes) {
            return false;
        }
        return expectedBytes <= 0L || copiedBytes == expectedBytes;
    }

    static int writeWithBackup(File backup, File replacement, OutputStreamOpener target,
            AtomicReference<Throwable> errorOut) {
        if (backup == null || !backup.isFile() || backup.length() <= 0L
                || replacement == null || !replacement.isFile() || replacement.length() <= 0L) {
            return WRITE_FAILED_NOT_OPENED;
        }
        boolean writeOpened = false;
        try {
            OutputStream out = target.open();
            if (out == null) {
                return WRITE_FAILED_NOT_OPENED;
            }
            writeOpened = true;
            long replacementLength = replacement.length();
            long written;
            try (OutputStream destination = out; InputStream source = new FileInputStream(replacement)) {
                written = copyStream(source, destination);
                destination.flush();
            }
            if (written != replacementLength) {
                throw new IOException("Short write: " + written + "/" + replacementLength);
            }
            return WRITE_OK;
        } catch (Throwable error) {
            if (errorOut != null) {
                errorOut.set(error);
            }
            if (!writeOpened) {
                return WRITE_FAILED_NOT_OPENED;
            }
            return restoreFromBackup(backup, target) ? WRITE_FAILED_RESTORED : WRITE_FAILED_RESTORE_FAILED;
        }
    }

    private static boolean restoreFromBackup(File backup, OutputStreamOpener target) {
        if (backup == null || !backup.isFile() || backup.length() <= 0L) {
            return false;
        }
        try {
            OutputStream out = target.open();
            if (out == null) {
                return false;
            }
            long backupLength = backup.length();
            long restored;
            try (OutputStream destination = out; InputStream source = new FileInputStream(backup)) {
                restored = copyStream(source, destination);
                destination.flush();
            }
            return restored == backupLength;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static OutputStream openWriteStream(Context context, Uri uri) throws Exception {
        OutputStream out = context.getContentResolver().openOutputStream(uri, "wt");
        if (out == null) {
            out = context.getContentResolver().openOutputStream(uri, "w");
        }
        return out;
    }

    private static boolean mergeContentUri(Uri uri, File audioFile, long offsetUs) {
        Context context = LocketPreferences.getAppContext();
        if (context == null) {
            return false;
        }
        File directory = new File(context.getCacheDir(), "locket-audio");
        if (!directory.exists() && !directory.mkdirs()) {
            return false;
        }
        long stamp = System.currentTimeMillis();
        File input = new File(directory, "content-" + stamp + ".mp4");
        File merged = new File(directory, "content-" + stamp + ".merged.mp4");
        boolean keepBackup = false;
        try {
            long expectedBytes = -1L;
            try (AssetFileDescriptor afd = context.getContentResolver().openAssetFileDescriptor(uri, "r")) {
                if (afd != null && afd.getLength() > 0L) {
                    expectedBytes = afd.getLength();
                }
            } catch (Throwable ignored) {
            }
            long backupBytes;
            try (InputStream source = context.getContentResolver().openInputStream(uri);
                    OutputStream destination = new FileOutputStream(input)) {
                if (source == null) {
                    return false;
                }
                backupBytes = copyStream(source, destination);
                destination.flush();
            }
            if (!isBackupVerified(input, backupBytes, expectedBytes)) {
                LocketLogger.w(TAG, "original video backup verification failed; leaving uri unchanged");
                return false;
            }
            if (!muxAudio(input, audioFile, merged, offsetUs)) {
                return false;
            }
            AtomicReference<Throwable> writeError = new AtomicReference<>();
            int result = writeWithBackup(input, merged, () -> openWriteStream(context, uri), writeError);
            if (result == WRITE_OK) {
                return true;
            }
            Throwable error = writeError.get();
            if (result == WRITE_FAILED_RESTORED) {
                LocketLogger.w(TAG, "content uri write failed; restored original video", error);
            } else if (result == WRITE_FAILED_RESTORE_FAILED) {
                keepBackup = true;
                LocketLogger.w(TAG,
                        "content uri write and restore failed; backup kept at " + input.getAbsolutePath(), error);
            } else if (error != null) {
                LocketLogger.w(TAG, "content uri write could not open output stream", error);
            }
            return false;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "content uri mux failed", error);
            return false;
        } finally {
            if (!keepBackup) {
                deleteQuietly(input);
            }
            deleteQuietly(merged);
        }
    }

    private static boolean muxAudio(File videoFile, File audioFile, File outputFile, long offsetUs) {
        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        MediaExtractor videoExtractor = null;
        MediaExtractor audioExtractor = null;
        MediaMuxer muxer = null;
        try {
            long videoDurationUs = 0L;
            int rotation = 0;
            try {
                metadata.setDataSource(videoFile.getAbsolutePath());
                videoDurationUs = parseLong(metadata.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_DURATION)) * 1_000L;
                rotation = (int) parseLong(metadata.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION));
            } catch (Throwable error) {
                LocketLogger.w(TAG, "metadata probe failed", error);
            } finally {
                releaseQuietly(metadata);
            }

            videoExtractor = new MediaExtractor();
            videoExtractor.setDataSource(videoFile.getAbsolutePath());
            int videoTrack = findTrack(videoExtractor, "video/");
            if (videoTrack < 0) {
                LocketLogger.w(TAG, "video track missing from recording");
                return false;
            }
            MediaFormat videoFormat = videoExtractor.getTrackFormat(videoTrack);
            if (videoDurationUs <= 0L && videoFormat.containsKey(MediaFormat.KEY_DURATION)) {
                videoDurationUs = videoFormat.getLong(MediaFormat.KEY_DURATION);
            }
            videoExtractor.selectTrack(videoTrack);

            audioExtractor = new MediaExtractor();
            audioExtractor.setDataSource(audioFile.getAbsolutePath());
            int audioTrack = findTrack(audioExtractor, "audio/");
            if (audioTrack < 0) {
                LocketLogger.w(TAG, "audio track missing from capture");
                return false;
            }
            MediaFormat audioFormat = audioExtractor.getTrackFormat(audioTrack);
            audioExtractor.selectTrack(audioTrack);

            SampleReader videoReader = new SampleReader(videoExtractor, videoFormat);
            SampleReader audioReader = new SampleReader(audioExtractor, audioFormat);
            Sample video = videoReader.read();
            Sample audio = audioReader.read();
            if (video == null) {
                return false;
            }
            long adjustedAudioUs = audio == null ? 0L : audio.timeUs + offsetUs;
            while (audio != null && adjustedAudioUs < 0L) {
                audio = audioReader.read();
                if (audio != null) {
                    adjustedAudioUs = audio.timeUs + offsetUs;
                }
            }
            if (audio == null || (videoDurationUs > 0L && adjustedAudioUs > videoDurationUs)) {
                LocketLogger.w(TAG, "captured audio has no samples inside video range");
                return false;
            }

            muxer = new MediaMuxer(outputFile.getAbsolutePath(),
                    MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            if (rotation != 0) {
                muxer.setOrientationHint(rotation);
            }
            int muxVideoTrack = muxer.addTrack(videoFormat);
            int muxAudioTrack = muxer.addTrack(audioFormat);
            muxer.start();

            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            int audioSamples = 0;
            while (video != null || audio != null) {
                if (audio != null) {
                    adjustedAudioUs = audio.timeUs + offsetUs;
                    if (adjustedAudioUs < 0L) {
                        audio = audioReader.read();
                        continue;
                    }
                    if (videoDurationUs > 0L && adjustedAudioUs > videoDurationUs) {
                        audio = null;
                        continue;
                    }
                }
                boolean writeVideo = video != null
                        && (audio == null || video.timeUs <= adjustedAudioUs);
                if (writeVideo) {
                    info.set(0, video.size, (int) video.timeUs, video.flags);
                    muxer.writeSampleData(muxVideoTrack, videoReader.buffer(), info);
                    video = videoReader.read();
                } else {
                    info.set(0, audio.size, (int) Math.max(0L, adjustedAudioUs), audio.flags);
                    muxer.writeSampleData(muxAudioTrack, audioReader.buffer(), info);
                    audioSamples++;
                    audio = audioReader.read();
                }
            }
            if (audioSamples <= 0) {
                LocketLogger.w(TAG, "no audio samples written");
                try {
                    muxer.stop();
                } catch (Throwable ignored) {

                }
                return false;
            }
            muxer.stop();
            return outputFile.exists() && outputFile.length() > 0L;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "muxAudio failed", error);
            return false;
        } finally {
            if (muxer != null) {
                try {
                    muxer.release();
                } catch (Throwable ignored) {

                }
            }
            releaseQuietly(videoExtractor);
            releaseQuietly(audioExtractor);
        }
    }

    private static int findTrack(MediaExtractor extractor, String prefix) {
        int trackCount = extractor.getTrackCount();
        for (int index = 0; index < trackCount; index++) {
            MediaFormat format = extractor.getTrackFormat(index);
            if (format == null || !format.containsKey(MediaFormat.KEY_MIME)) {
                continue;
            }
            String mime = format.getString(MediaFormat.KEY_MIME);
            if (mime != null && mime.startsWith(prefix)) {
                return index;
            }
        }
        return -1;
    }

    private static final class Sample {
        final long timeUs;
        final int size;
        final int flags;

        Sample(long timeUs, int size, int flags) {
            this.timeUs = timeUs;
            this.size = size;
            this.flags = flags;
        }
    }

    private static final class SampleReader {
        private final MediaExtractor extractor;
        private final ByteBuffer buffer;
        private boolean eof;

        SampleReader(MediaExtractor extractor, MediaFormat format) {
            this.extractor = extractor;
            int capacity = BUFFER_CAPACITY;
            if (format != null && format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                int hinted = format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE);
                if (hinted > capacity) {
                    capacity = hinted;
                }
            }
            this.buffer = ByteBuffer.allocateDirect(capacity);
        }

        Sample read() {
            if (eof) {
                return null;
            }
            buffer.clear();
            int size = extractor.readSampleData(buffer, 0);
            if (size < 0) {
                eof = true;
                return null;
            }
            long timeUs = extractor.getSampleTime();
            int flags = extractor.getSampleFlags();
            if (!extractor.advance()) {
                eof = true;
            }
            return new Sample(timeUs, size, flags);
        }

        ByteBuffer buffer() {
            return buffer;
        }
    }

    private static long parseLong(String value) {
        try {
            return value == null ? 0L : Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static long copyStream(InputStream input, OutputStream output) throws Exception {
        byte[] buffer = new byte[64 * 1024];
        long total = 0L;
        int length;
        while ((length = input.read(buffer)) != -1) {
            output.write(buffer, 0, length);
            total += length;
        }
        return total;
    }

    private static void releaseQuietly(MediaRecorder recorder) {
        if (recorder == null) {
            return;
        }
        try {
            recorder.reset();
        } catch (Throwable ignored) {

        }
        try {
            recorder.release();
        } catch (Throwable ignored) {

        }
    }

    private static void releaseQuietly(MediaExtractor extractor) {
        if (extractor == null) {
            return;
        }
        try {
            extractor.release();
        } catch (Throwable ignored) {

        }
    }

    private static void releaseQuietly(MediaMetadataRetriever metadata) {
        if (metadata == null) {
            return;
        }
        try {
            metadata.release();
        } catch (Throwable ignored) {

        }
    }

    private static void deleteQuietly(File file) {
        if (file == null) {
            return;
        }
        try {
            if (file.exists()) {
                file.delete();
            }
        } catch (Throwable ignored) {

        }
    }
}
