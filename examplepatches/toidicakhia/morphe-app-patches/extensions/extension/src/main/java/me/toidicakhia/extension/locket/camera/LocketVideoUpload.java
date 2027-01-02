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
// Handles video upload for Locket.

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;
import me.toidicakhia.extension.shared.reflect.ReflectProxy;

@SuppressWarnings("unused")
public final class LocketVideoUpload {

    private static final String TAG = "LocketVideoUpload";
    private static final long MAX_BYTES = 512L * 1024L * 1024L;

    private static final long MAX_UPLOAD_BYTES = 5_600_000L;
    private static final long TRANSCODE_TIMEOUT_MS = 120_000L;

    private static final byte PICK_RESULT_MODE = 6;
    private static final ThreadLocal<TranscodeSession> GALLERY_TRIM = new ThreadLocal<>();

    private static final ExecutorService UPLOAD_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "locket-video-upload");
        t.setDaemon(true);
        return t;
    });

    private static final ExecutorService MOTION_PHOTO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "locket-motion-photo");
        t.setDaemon(true);
        return t;
    });

    /** The pick being handed back to Locket as an ordinary photo. Main thread only. */
    private static Object photoPick;
    private static final WeakHashMap<Object, Object> LATEST_PICKS = new WeakHashMap<>();

    private LocketVideoUpload() {}

    public static boolean onPickResult(Object dispatcher, Object uriObject) {
        try {
            if (LocketSettings.isPaused()) {
                return false;
            }
            if (dispatcher == null || !(uriObject instanceof Uri) || uriObject == photoPick) {
                return false;
            }
            Byte mode = readByteField(dispatcher, "a");
            if (mode == null || mode != PICK_RESULT_MODE) {
                return false;
            }
            Uri uri = (Uri) uriObject;
            Context context = LocketPreferences.getAppContext();
            if (context == null) {
                return false;
            }
            String type = null;
            try {
                type = context.getContentResolver().getType(uri);
            } catch (Throwable ignored) {

            }
            LocketLogger.d(TAG, "Gallery pick result type=" + type + " uri=" + uri);
            Object captureVm = findCaptureViewModel(dispatcher);
            if (captureVm == null) {
                LocketLogger.w(TAG, "No capture view-model reachable from picker result");
                return false;
            }
            Object pick = new Object();
            synchronized (LATEST_PICKS) {
                LATEST_PICKS.put(captureVm, pick);
            }
            if (LocketGif.isGif(context, uri, type)) {
                if (!LocketSettings.GIF_TO_VIDEO.isActive()) {
                    return false;
                }
                Object[] before = LocketDraftReflect.currentCapture(captureVm);
                MOTION_PHOTO_EXECUTOR.execute(() -> {
                    if (!LocketGif.convertAndSubmit(context, uri, captureVm, before, pick)) {
                        new Handler(Looper.getMainLooper()).post(
                                () -> openAsPhoto(dispatcher, uri, captureVm, before, pick));
                    }
                });
                return true;
            }
            if (type == null || !type.startsWith("video/")) {
                return handleMotionPhoto(context, uri, dispatcher, captureVm, pick);
            }
            Object[] before = LocketDraftReflect.currentCapture(captureVm);
            return new Handler(Looper.getMainLooper()).post(() -> openGalleryTrim(context, uri, captureVm, before, pick));
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Video pick handling failed", error);
            return false;
        }
    }

    private static void openGalleryTrim(Context context, Uri uri, Object captureVm, Object[] before, Object pick) {
        if (!isLatest(captureVm, pick)) {
            return;
        }
        Handler main = new Handler(Looper.getMainLooper());
        Activity activity = LocketComposeBridge.getTrackedActivity();
        LocketVideoTrim editor = LocketVideoTrim.show(activity, (file, range) ->
                UPLOAD_EXECUTOR.execute(() -> buildDraft(context, null, captureVm, before, pick, file, range)));
        if (editor == null) {
            showImportFailure(context);
            return;
        }
        editor.setLoadingTask(UPLOAD_EXECUTOR.submit(() -> {
            File file = null;
            try {
                file = File.createTempFile("locket-gallery-", ".mp4", context.getCacheDir());
                copyUri(context, uri, file);
                LocketVideoTrim.Frames frames = LocketVideoTrim.Frames.read(file);
                File staged = file;
                if (!main.post(() -> editor.setSource(staged, frames))) {
                    deleteQuietly(staged);
                }
            } catch (Exception error) {
                deleteQuietly(file);
                if (Thread.currentThread().isInterrupted()) {
                    return;
                }
                LocketLogger.w(TAG, "Could not open gallery video for trimming", error);
                main.post(() -> {
                    if (editor.dismissIfShowing()) {
                        showImportFailure(context);
                    }
                });
            }
        }));
    }

    // Called by the stock transformer before it constructs the edited media item.
    public static void applyGalleryTrim(Object clippingBuilder) throws ReflectiveOperationException {
        TranscodeSession active = GALLERY_TRIM.get();
        if (active != null) {
            // Media3's clipping builder stores both boundaries in microseconds.
            Class<?> type = clippingBuilder.getClass();
            Reflect.field(type, "a").setLong(clippingBuilder, active.trim.startUs);
            Reflect.field(type, "b").setLong(clippingBuilder, active.trim.endUs);
            active.trimApplied.set(true);
            GALLERY_TRIM.remove();
        }
    }

    static long galleryTrimDurationMs() {
        TranscodeSession active = GALLERY_TRIM.get();
        return active == null ? 0L : active.trim.durationMs;
    }

    private static boolean handleMotionPhoto(Context context, Uri uri, Object dispatcher, Object captureVm, Object pick) {
        try {
            if (!LocketSettings.sendsMotionPhotosAsVideo()) {
                return false;
            }
            String type = null;
            try {
                type = context.getContentResolver().getType(uri);
            } catch (Throwable ignored) {

            }
            // Some document providers report application/octet-stream for JPEGs; let the
            // JPEG header probe decide instead of rejecting them here.
            if (type != null && type.startsWith("video/")) {
                return false;
            }
            long declaredLength = LocketMotionPhoto.probeVideoLength(context, uri);
            LocketLogger.d(TAG,
                    "Motion photo probe type=" + type + " declaredLength=" + declaredLength + " uri=" + uri);
            if (declaredLength == -2) {
                return false;
            }
            Object[] before = LocketDraftReflect.currentCapture(captureVm);
            MOTION_PHOTO_EXECUTOR.execute(() -> {
                if (!LocketMotionPhoto.extractAndSubmit(context, uri, captureVm, declaredLength, before, pick)) {
                    new Handler(Looper.getMainLooper()).post(() -> openAsPhoto(dispatcher, uri, captureVm, before, pick));
                }
            });
            return true;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Motion photo pick handling failed", error);
            return false;
        }
    }

    /** Repeats the picker callback, this time letting Locket handle the photo itself. */
    private static void openAsPhoto(Object dispatcher, Uri uri, Object captureVm, Object[] before, Object pick) {
        try {
            if (!isLatest(captureVm, pick)
                    || LocketDraftReflect.hasNewerCapture(before, LocketDraftReflect.currentCapture(captureVm))) {
                return;
            }
            photoPick = uri;
            ReflectMethod callback = Reflect.method(dispatcher.getClass(), "e", Object.class);
            callback.invoke(dispatcher, uri);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Could not open the still photo", error);
        } finally {
            photoPick = null;
        }
    }

    private static boolean isLatest(Object captureVm, Object pick) {
        synchronized (LATEST_PICKS) {
            return LATEST_PICKS.get(captureVm) == pick;
        }
    }

    static boolean buildDraft(Context context, Uri uri, Object captureVm, Object[] before, Object pick,
            File staged, LocketVideoTrim.Range trim) {
        if (!isLatest(captureVm, pick)) {
            deleteQuietly(staged);
            return false;
        }
        File draftDir = null;
        File rawVideo = null;
        File pendingVideo = null;
        File pendingPoster = null;
        TranscodeSession transcodeSession = null;
        boolean transcodeStillRunning = false;
        try {
            Object draftStore = LocketDraftReflect.readField(captureVm, "b");
            Object root = LocketDraftReflect.invokeFunction0(LocketDraftReflect.readField(draftStore, "a"));
            if (!(root instanceof File)) {
                throw new IllegalStateException("Draft root unavailable");
            }
            UUID draftId = UUID.randomUUID();
            UUID session = LocketDraftReflect.readUuidField(captureVm, "l");
            if (session == null) {
                session = UUID.randomUUID();
            }
            draftDir = new File((File) root, draftId.toString());
            if (!draftDir.mkdirs()) {
                throw new IllegalStateException("Could not create draft directory");
            }
            rawVideo = new File(draftDir, "capture.pending.raw.mp4");
            File transcodeVideo = new File(draftDir, "capture.transcode.mp4");
            File transcodePoster = new File(draftDir, "capture.transcode.jpg");
            pendingVideo = new File(draftDir, "capture.pending.mp4");
            pendingPoster = new File(draftDir, "capture.pending.jpg");
            if (staged != null) {
                moveFile(staged, rawVideo);
            } else {
                copyUri(context, uri, rawVideo);
            }
            long durationMs = trim == null ? LocketDraftReflect.probeDurationMs(rawVideo) : trim.durationMs;

            int targetSize = LocketVideoCrop.targetSizeForDurationMs(durationMs);
            transcodeSession = new TranscodeSession(draftDir, rawVideo, transcodeVideo, transcodePoster, trim);
            TranscodeOutcome outcome = TranscodeOutcome.FAILED;
            try {
                outcome = transcodeForDraft(context, captureVm, transcodeSession, durationMs, targetSize);
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Stock video transcode failed", error);
            }
            transcodeStillRunning = outcome == TranscodeOutcome.STILL_RUNNING;
            if (outcome == TranscodeOutcome.SUCCEEDED) {
                moveFile(transcodeVideo, pendingVideo);
                moveFile(transcodePoster, pendingPoster);
                if (trim != null) {
                    long outputDurationMs = LocketDraftReflect.probeDurationMs(pendingVideo);
                    if (outputDurationMs > 0L) {
                        durationMs = outputDurationMs;
                    }
                }
            } else {
                if (trim != null) {
                    throw new IllegalStateException("Could not transcode the selected video range");
                }
                if (!transcodeStillRunning) {
                    deleteQuietly(transcodeVideo);
                    deleteQuietly(transcodePoster);
                }
                if (!rawVideo.isFile() || rawVideo.length() <= 0L || rawVideo.length() > MAX_UPLOAD_BYTES) {
                    throw new IllegalStateException(
                            "Video could not be prepared for upload (" + rawVideo.length() + " bytes)");
                }
                if (transcodeStillRunning) {
                    copyFile(rawVideo, pendingVideo);
                } else {
                    moveFile(rawVideo, pendingVideo);
                }
                if (!LocketVideoCrop.writePoster(pendingVideo, pendingPoster, 720, -1, durationMs)) {
                    throw new IllegalStateException("Could not extract a poster frame");
                }
            }
            if (!pendingVideo.isFile() || !pendingPoster.isFile()) {
                throw new IllegalStateException("Video transcode produced no output");
            }
            if (transcodeStillRunning) {
                transcodeSession.releaseSourceWhenFinished();
            } else {
                deleteQuietly(rawVideo);
            }
            Object draft = LocketDraftReflect.finalizeDraft(draftStore, draftId, session, pendingPoster, pendingVideo);
            if (draft == null) {
                throw new IllegalStateException("Draft finalization returned null");
            }
            draft = LocketDraftReflect.ensureDraftMetadata(draft, durationMs, "gallery_import", TAG);
            Object finalizedImageObj = LocketDraftReflect.readField(draft, "c");
            File finalizedImage = finalizedImageObj instanceof File ? (File) finalizedImageObj : null;
            Bitmap preview = LocketDraftController.decodePreviewBitmap(finalizedImage,
                    LocketDraftController.MAX_PREVIEW_EDGE_PX);
            try {
                synchronized (LATEST_PICKS) {
                    if (!isLatest(captureVm, pick)) {
                        throw new IllegalStateException("A newer gallery pick is pending");
                    }
                    LocketDraftReflect.installDraft(captureVm, draft, preview, durationMs, before);
                }
            } catch (Throwable installError) {
                if (preview != null && !preview.isRecycled()) {
                    preview.recycle();
                }
                throw installError;
            }
            LocketLogger.i(TAG, "Gallery video installed as draft");
            return true;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Gallery video draft failed", error);
            if (transcodeStillRunning && transcodeSession != null) {
                deleteQuietly(pendingVideo);
                deleteQuietly(pendingPoster);
                transcodeSession.deferDraftDeletion();
                LocketLogger.w(TAG, "Deferring draft directory cleanup until background transcode finishes");
            } else {
                LocketDraftReflect.deleteTreeQuietly(draftDir);
            }
            if (staged != null && isLatest(captureVm, pick)) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (isLatest(captureVm, pick)) {
                        showImportFailure(context);
                    }
                });
            }
            return false;
        } finally {
            deleteQuietly(staged);
        }
    }

    private static void showImportFailure(Context context) {
        Toast.makeText(context, LocketStrings.t("locket.couldn_t_use_that_video"), Toast.LENGTH_SHORT).show();
    }

    enum TranscodeOutcome {
        SUCCEEDED,
        FAILED,
        STILL_RUNNING
    }

    static final class TranscodeSession {
        final File draftDir;
        final File source;
        final File output;
        final File poster;
        final LocketVideoTrim.Range trim;
        final AtomicBoolean trimApplied;
        final AtomicBoolean cancelled = new AtomicBoolean(false);
        final AtomicBoolean abandoned = new AtomicBoolean(false);
        final AtomicBoolean finished = new AtomicBoolean(false);
        final AtomicBoolean releaseSource = new AtomicBoolean(false);
        final AtomicBoolean deleteDraftOnFinish = new AtomicBoolean(false);

        TranscodeSession(File draftDir, File source, File output, File poster, LocketVideoTrim.Range trim) {
            this.draftDir = draftDir;
            this.source = source;
            this.output = output;
            this.poster = poster;
            this.trim = trim;
            this.trimApplied = new AtomicBoolean(trim == null);
        }

        void finish() {
            if (!finished.compareAndSet(false, true)) {
                return;
            }
            if (abandoned.get()) {
                deleteQuietly(output);
                deleteQuietly(poster);
                if (releaseSource.get()) {
                    deleteQuietly(source);
                }
                if (deleteDraftOnFinish.get()) {
                    LocketDraftReflect.deleteTreeQuietly(draftDir);
                }
            }
        }

        void releaseSourceWhenFinished() {
            releaseSource.set(true);
            if (finished.get()) {
                deleteQuietly(source);
            }
        }

        void deferDraftDeletion() {
            deleteDraftOnFinish.set(true);
            if (finished.get()) {
                LocketDraftReflect.deleteTreeQuietly(draftDir);
            }
        }
    }

    private static Object[] createChildJobContext(Object baseContext) {
        try {
            Class<?> jobKtClass = Reflect.loadClass("kotlinx.coroutines.JobKt");
            Class<?> jobClass = Reflect.loadClass("kotlinx.coroutines.Job");
            ReflectMethod jobFactory = Reflect.method(jobKtClass, "Job", jobClass);
            Object job = jobFactory.invokeStatic((Object) null);
            if (job == null) {
                return new Object[] {baseContext, null};
            }
            Class<?> contextClass = Reflect.loadClass("kotlin.coroutines.CoroutineContext");
            ReflectMethod plus = Reflect.method(contextClass, "plus", contextClass);
            Object childContext = plus.invoke(baseContext, job);
            if (childContext != null) {
                return new Object[] {childContext, job};
            }
        } catch (Throwable ignored) {
            // Release APKs may obfuscate kotlinx.coroutines.JobKt/Job.
        }
        return new Object[] {baseContext, null};
    }

    private static void cancelTranscodeJob(Object job, Object adapter, String reason) {
        java.util.concurrent.CancellationException cancellation =
                new java.util.concurrent.CancellationException(reason);
        if (job != null) {
            try {
                Class<?> jobClass = Reflect.loadClass("kotlinx.coroutines.Job");
                ReflectMethod cancel =
                        Reflect.method(jobClass, "cancel", java.util.concurrent.CancellationException.class);
                cancel.invoke(job, cancellation);
            } catch (Throwable ignored) {
            }
        }
        if (adapter != null) {
            try {
                ReflectMethod cancel = Reflect.method(adapter.getClass(), "cancel", Throwable.class);
                cancel.invoke(adapter, cancellation);
            } catch (Throwable ignored) {
            }
        }
    }

    private static TranscodeOutcome transcodeForDraft(Context context, Object captureVm, TranscodeSession session,
            long durationMs, int targetSize)
            throws Exception {
        Object dispatchers = LocketDraftReflect.readField(captureVm, "c");

        Object baseContext = Reflect.field(Reflect.loadClass("io9"), "a").getStatic();
        Object[] contextAndJob = createChildJobContext(baseContext);
        Object coroutineContext = contextAndJob[0];
        Object job = contextAndJob[1];
        ClassLoader loader = LocketVideoUpload.class.getClassLoader();
        Class<?> continuationClass = Reflect.loadClass("em3");
        final CountDownLatch latch = new CountDownLatch(1);
        final Object[] resumed = new Object[1];
        Object completion = ReflectProxy.newProxy(loader, continuationClass, (proxy, method, args) -> {
            switch (method.getName()) {
                case "getContext":
                    return coroutineContext;
                case "resumeWith":
                    resumed[0] = args == null || args.length == 0 ? null : args[0];
                    session.finish();
                    latch.countDown();
                    return null;
                case "toString":
                    return "LocketVideoUploadTranscode";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    return null;
            }
        });
        Object adapter = Reflect.constructor(
                        Reflect.loadClass("nf8"),
                        continuationClass,
                        Reflect.loadClass("kotlin.coroutines.CoroutineContext"))
                .newInstance(completion, coroutineContext);
        Object suspended = Reflect.field(Reflect.loadClass("fp3"), "a").getStatic();
        final Throwable[] failure = new Throwable[1];
        LocketLogger.i(
                TAG,
                "Preparing gallery video: " + session.source.length() + " bytes, " + durationMs + " ms, target "
                        + targetSize + "x" + targetSize);

        boolean posted = new Handler(Looper.getMainLooper()).post(() -> {
            if (session.cancelled.get()) {
                session.finish();
                latch.countDown();
                return;
            }
            try {
                Object transformer = Reflect.constructor(
                                Reflect.loadClass("t9d"),
                                Context.class,
                                Reflect.loadClass("pp0"))
                        .newInstance(context, dispatchers);
                ReflectMethod transcode = Reflect.method(
                        Reflect.loadClass("t9d"),
                        "g",
                        File.class,
                        File.class,
                        File.class,
                        int.class,
                        boolean.class,
                        Reflect.loadClass("fm3"));
                if (session.trim != null) {
                    GALLERY_TRIM.set(session);
                }
                Object result;
                try {
                    result = transcode.invoke(transformer, session.source, session.output, session.poster,
                            targetSize, true, adapter);
                } finally {
                    GALLERY_TRIM.remove();
                }
                if (result != suspended) {
                    resumed[0] = result;
                    session.finish();
                    latch.countDown();
                }
            } catch (Throwable error) {
                failure[0] = error;
                session.finish();
                latch.countDown();
            }
        });
        if (!posted) {
            session.finish();
            cancelTranscodeJob(job, adapter, "Gallery video transcode could not be dispatched");
            LocketLogger.w(TAG, "Gallery video transcode could not be posted to main looper");
            return TranscodeOutcome.FAILED;
        }
        boolean completed;
        try {
            completed = latch.await(TRANSCODE_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            session.cancelled.set(true);
            cancelTranscodeJob(job, adapter, "Gallery video transcode interrupted");
            if (session.finished.get()) {
                return TranscodeOutcome.FAILED;
            }
            session.abandoned.set(true);
            return TranscodeOutcome.STILL_RUNNING;
        }
        if (!completed) {
            LocketLogger.w(TAG, "Gallery video transcode timed out");
            session.cancelled.set(true);
            cancelTranscodeJob(job, adapter, "Gallery video transcode timed out");
            if (session.finished.get()) {
                return session.trimApplied.get() && isUsableOutput(session.output, session.poster, durationMs, targetSize)
                        ? TranscodeOutcome.SUCCEEDED
                        : TranscodeOutcome.FAILED;
            }
            session.abandoned.set(true);
            return TranscodeOutcome.STILL_RUNNING;
        }
        if (failure[0] != null) {
            Throwable cause = failure[0];
            cancelTranscodeJob(job, adapter, "Gallery video transcode failed");
            LocketLogger.w(TAG, "Gallery video transcode failed", cause);
            return session.trimApplied.get() && isUsableOutput(session.output, session.poster, durationMs, targetSize)
                    ? TranscodeOutcome.SUCCEEDED
                    : TranscodeOutcome.FAILED;
        }
        Object value = resumed[0];
        if (value != null && !"kotlin.Unit".equals(value.getClass().getName())) {
            cancelTranscodeJob(job, adapter, "Gallery video transcode failed");
            Throwable transcodeError = transcodeFailureCause(value);
            if (transcodeError != null) {
                LocketLogger.w(TAG, "Gallery video transcode failed: " + value, transcodeError);
            } else {
                LocketLogger.w(TAG, "Gallery video transcode failed: " + value);
            }
            return session.trimApplied.get() && isUsableOutput(session.output, session.poster, durationMs, targetSize)
                    ? TranscodeOutcome.SUCCEEDED
                    : TranscodeOutcome.FAILED;
        }
        boolean ok = session.trimApplied.get() && session.output.isFile() && session.output.length() > 0L
                && session.poster.isFile() && session.poster.length() > 0L;
        if (ok) {
            LocketLogger.i(TAG, "Transcode finished: " + session.output.length() + " bytes");
        }
        return ok ? TranscodeOutcome.SUCCEEDED : TranscodeOutcome.FAILED;
    }

    /**
     * Kotlin wraps a suspend failure in {@code kotlin.Result$Failure(exception)};
     * Media3's ExportException cause chain (codec/GL/HDR errors) is only useful
     * in the log when the wrapped Throwable is logged instead of its wrapper
     * {@code toString()} (which just prints "Failure(<obfuscated>: ...)").
     */
    static Throwable transcodeFailureCause(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Throwable) {
            return (Throwable) value;
        }
        try {
            Class<?> type = value.getClass();
            while (type != null && type != Object.class) {
                for (ReflectField field : Reflect.declaredFields(type)) {
                    if (field.isStatic() || !Throwable.class.isAssignableFrom(field.getType())) {
                        continue;
                    }
                    Object fieldValue = field.get(value);
                    if (fieldValue instanceof Throwable) {
                        return (Throwable) fieldValue;
                    }
                }
                type = type.getSuperclass();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean isUsableOutput(File output, File poster, long durationMs, int targetSize) {
        if (!output.isFile() || output.length() <= 0L || !poster.isFile() || poster.length() <= 0L) {
            return false;
        }
        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        try {
            metadata.setDataSource(output.getAbsolutePath());
            int width = parseInt(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
            int height = parseInt(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
            long resultMs = parseLong(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
            boolean square = width == targetSize && height == targetSize;
            boolean durationMatches = durationMs <= 0L || Math.abs(resultMs - durationMs) <= 1_500L;
            LocketLogger.w(
                    TAG,
                    "Transcode output: " + output.length() + " bytes, "
                            + width + "x" + height + ", " + resultMs + " ms, poster=" + poster.length() + " bytes");
            if (square && durationMatches) {
                LocketLogger.w(TAG, "Using completed transcode despite teardown error");
                return true;
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        } finally {
            try {
                metadata.release();
            } catch (Throwable ignored) {

            }
        }
    }

    private static int parseInt(String value) {
        try {
            return value == null ? 0 : Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static long parseLong(String value) {
        try {
            return value == null ? 0L : Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static void copyFile(File source, File target) throws Exception {
        try (InputStream input = new FileInputStream(source);
                OutputStream output = new FileOutputStream(target)) {
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            output.flush();
        }
    }

    private static void moveFile(File source, File target) throws Exception {
        if (source.renameTo(target)) {
            return;
        }
        copyFile(source, target);
        if (!source.delete()) {
            LocketLogger.w(TAG, "Could not delete " + source.getName());
        }
    }

    private static void deleteQuietly(File file) {
        if (file == null) {
            return;
        }
        try {
            if (file.isFile() && !file.delete()) {
                LocketLogger.w(TAG, "Could not delete " + file.getName());
            }
        } catch (Throwable ignored) {

        }
    }

    private static void copyUri(Context context, Uri uri, File target) throws Exception {
        try (InputStream input = context.getContentResolver().openInputStream(uri);
                OutputStream output = new FileOutputStream(target)) {
            if (input == null) {
                throw new IllegalStateException("Video stream unavailable");
            }
            byte[] buffer = new byte[64 * 1024];
            long total = 0;
            int read;
            while ((read = input.read(buffer)) != -1) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedIOException("Video import cancelled");
                }
                total += read;
                if (total > MAX_BYTES) {
                    throw new IllegalStateException("Video exceeds the 512 MB limit");
                }
                output.write(buffer, 0, read);
            }
            output.flush();
        }
    }

    private static Object findCaptureViewModel(Object dispatcher) {
        try {
            Object state = LocketDraftReflect.readField(dispatcher, "b");
            Object callback = null;
            try {
                callback = state != null ? LocketDraftReflect.invokeNoArg(state, "getValue") : null;
            } catch (Throwable ignored) {

            }
            Object found = findTyped(callback, "fn2", 3);
            if (found != null) {
                return found;
            }
            // Version-drift fallback: locate the capture view-model
            // structurally — an object whose "b" field is a draft store
            // exposing `a` (draft root provider) and `c(mdb, Function1)`.
            return findCaptureViewModelStructural(state != null ? state : dispatcher);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object findCaptureViewModelStructural(Object root) {
        java.util.ArrayDeque<Object[]> queue = new java.util.ArrayDeque<>();
        java.util.Set<Object> visited = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        queue.add(new Object[] {root, 0});
        int budget = 600;
        while (!queue.isEmpty() && budget-- > 0) {
            Object[] entry = queue.poll();
            Object node = entry[0];
            int depth = (Integer) entry[1];
            if (node == null || depth > 5 || !visited.add(node)) {
                continue;
            }
            if (isCaptureViewModel(node)) {
                LocketLogger.d(
                        TAG,
                        "Capture view-model located structurally: " + node.getClass().getSimpleName());
                return node;
            }
            if (depth == 5) {
                continue;
            }
            Class<?> type = node.getClass();
            while (type != null && type != Object.class) {
                for (ReflectField field : Reflect.declaredFields(type)) {
                    if (field.isStatic()) {
                        continue;
                    }
                    Object value;
                    try {
                        value = field.get(node);
                    } catch (Throwable ignored) {
                        continue;
                    }
                    if (value == null
                            || value instanceof CharSequence
                            || value instanceof Number
                            || value instanceof Boolean
                            || value instanceof java.util.Collection
                            || value.getClass().isArray()) {
                        continue;
                    }
                    queue.add(new Object[] {value, depth + 1});
                }
                type = type.getSuperclass();
            }
        }
        return null;
    }

    private static boolean isCaptureViewModel(Object node) {
        try {
            Object store = LocketDraftReflect.readField(node, "b");
            if (store == null) {
                return false;
            }
            Object rootProvider = LocketDraftReflect.readField(store, "a");
            if (rootProvider == null) {
                return false;
            }
            boolean hasZeroArgInvoke = false;
            for (ReflectMethod method : Reflect.methods(rootProvider.getClass())) {
                if ("invoke".equals(method.getName()) && method.getParameterCount() == 0) {
                    hasZeroArgInvoke = true;
                    break;
                }
            }
            if (!hasZeroArgInvoke) {
                return false;
            }
            for (ReflectMethod method : Reflect.methods(store.getClass())) {
                if ("c".equals(method.getName()) && method.getParameterCount() == 2) {
                    Class<?>[] params = method.getParameterTypes();
                    if (!params[0].isPrimitive() && params[1].isInterface()) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final int FIND_TYPED_BUDGET = 600;

    private static Object findTyped(Object root, String simpleName, int depth) {
        java.util.Set<Object> visited = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        return findTyped(root, simpleName, depth, visited, new int[] {FIND_TYPED_BUDGET});
    }

    private static Object findTyped(Object root, String simpleName, int depth,
            java.util.Set<Object> visited, int[] budget) {
        if (root == null || depth < 0 || budget[0]-- <= 0 || !visited.add(root)) {
            return null;
        }
        if (simpleName.equals(root.getClass().getSimpleName())) {
            return root;
        }
        if (depth == 0) {
            return null;
        }
        Class<?> type = root.getClass();
        while (type != null && type != Object.class && budget[0] > 0) {
            for (ReflectField field : Reflect.declaredFields(type)) {
                if (budget[0] <= 0) {
                    return null;
                }
                if (field.isStatic()) {
                    continue;
                }
                Object value;
                try {
                    value = field.get(root);
                } catch (Throwable ignored) {
                    continue;
                }
                if (value == null
                        || value instanceof CharSequence
                        || value instanceof Number
                        || value instanceof Boolean
                        || value instanceof Enum
                        || value instanceof Class
                        || value instanceof java.util.Collection
                        || value instanceof java.util.Map
                        || value.getClass().isArray()) {
                    continue;
                }
                Object found = findTyped(value, simpleName, depth - 1, visited, budget);
                if (found != null) {
                    return found;
                }
            }
            type = type.getSuperclass();
        }
        return null;
    }

    private static Byte readByteField(Object target, String name) {
        try {
            ReflectField field = Reflect.findField(target.getClass(), name);
            if (field == null) {
                return null;
            }
            Object value = field.get(target);
            return value instanceof Byte ? (Byte) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
