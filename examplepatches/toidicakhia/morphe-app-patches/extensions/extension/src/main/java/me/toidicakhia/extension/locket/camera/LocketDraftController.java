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
// Bridges Locket's CaptureViewModel/CaptureState with LocketDraftStore.

package me.toidicakhia.extension.locket.camera;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.captions.LocketCaptionTags;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;

/**
 * Runtime bridge between Locket 2.6.2's native capture/composer state ({@code CaptureViewModel},
 * {@code Lum2}, {@code Lsb9}, {@code Lmdb}, {@code Loo4}) and {@link LocketDraftStore}.
 *
 * <p>Caption behavior on reload: Locket 2.6.2 stores post-capture caption text in transient
 * Compose UI state rather than on {@code CaptureViewModel}/{@code Lum2}. To avoid fragile Compose
 * slot reflection, non-empty saved captions are copied to the system clipboard upon draft load with
 * a {@code "Draft loaded (caption copied)"} confirmation toast.
 */
@SuppressWarnings("unused")
public final class LocketDraftController {

    private static final String TAG = "LocketDraftController";
    private static final int COPY_BUFFER_SIZE = 64 * 1024;
    static final int MAX_PREVIEW_EDGE_PX = 1080;

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketDraftBridge");
        t.setDaemon(true);
        return t;
    });

    private static volatile WeakReference<Object> captureVmRef = new WeakReference<>(null);
    private static volatile boolean composerHasDraft;
    private static volatile Runnable stateChangeListener;

    private LocketDraftController() {}

    /**
     * Called at the end of {@code CaptureViewModel.<init>}.
     */
    public static void onCaptureViewModelCreated(Object captureVm) {
        if (captureVm == null) {
            return;
        }
        // Always retain the VM reference so unpausing mid-session can still access CaptureViewModel.
        captureVmRef = new WeakReference<>(captureVm);
        if (!LocketSettings.MOMENT_DRAFTS.isActive()) {
            return;
        }
        try {
            Object state = readCaptureState(captureVm);
            if (state != null) {
                onCaptureStateUpdated(state);
            }
        } catch (Throwable error) {
            logWarn("Could not read initial CaptureState from CaptureViewModel", error);
        }
    }

    /**
     * Called at the end of {@code Lum2.<init>} (CaptureState primary constructor).
     */
    public static void onCaptureStateUpdated(Object captureState) {
        if (captureState == null || !LocketSettings.MOMENT_DRAFTS.isActive()) {
            return;
        }
        try {
            Object draft = LocketDraftReflect.readField(captureState, "d");
            boolean hasDraft = draft != null;
            boolean changed = composerHasDraft != hasDraft;
            composerHasDraft = hasDraft;
            if (changed) {
                notifyStateChangeListener();
            }
        } catch (Throwable error) {
            logWarn("Could not inspect CaptureState draft field", error);
        }
    }

    /**
     * Returns {@code true} when Moment drafts is active and the composer holds a draft.
     */
    public static boolean hasActiveComposerDraft() {
        return LocketSettings.MOMENT_DRAFTS.isActive() && composerHasDraft;
    }

    /**
     * Re-reads the live {@code CaptureState} from the retained {@code CaptureViewModel} when
     * Moment drafts is active so toggling the feature off/on mid-session cannot leave
     * {@link #composerHasDraft} stale.
     */
    static void syncFromViewModel() {
        if (!LocketSettings.MOMENT_DRAFTS.isActive()) {
            return;
        }
        Object captureVm = captureVmRef.get();
        if (captureVm == null) {
            return;
        }
        try {
            Object state = readCaptureState(captureVm);
            if (state != null) {
                Object draft = LocketDraftReflect.readField(state, "d");
                boolean hasDraft = draft != null;
                boolean changed = composerHasDraft != hasDraft;
                composerHasDraft = hasDraft;
                if (changed) {
                    notifyStateChangeListener();
                }
            }
        } catch (Throwable error) {
            logWarn("Could not sync CaptureState from CaptureViewModel", error);
        }
    }

    /**
     * Package-private state reset helper for deterministic unit tests.
     */
    static void resetForTest() {
        captureVmRef = new WeakReference<>(null);
        composerHasDraft = false;
        stateChangeListener = null;
    }

    /**
     * Package-private accessor for verifying VM retention in unit tests.
     */
    static Object getCaptureViewModelForTest() {
        return captureVmRef.get();
    }

    /**
     * Registers a callback fired when composer draft state or stored draft count changes.
     */
    public static void setStateChangeListener(Runnable listener) {
        stateChangeListener = listener;
    }

    /**
     * Copies the active post-capture composer draft (photo or video + poster) into
     * {@link LocketDraftStore} on {@link #IO_EXECUTOR}, posts a confirmation toast, and invokes
     * {@code onDone} on the main thread.
     */
    public static void saveActiveDraft(final Context context, final Runnable onDone) {
        final Context appCtx = resolveAppContext(context);
        if (appCtx == null || !LocketSettings.MOMENT_DRAFTS.isActive()) {
            return;
        }
        final Object captureVm = captureVmRef.get();
        if (captureVm == null) {
            postToast(appCtx, LocketStrings.t("locket.no_active_draft_to_save"));
            return;
        }
        LocketDraftStore.init(appCtx);
        IO_EXECUTOR.execute(() -> {
            try {
                Object state = readCaptureState(captureVm);
                if (state == null) {
                    postToast(appCtx, LocketStrings.t("locket.no_active_draft_to_save"));
                    return;
                }
                Object draft = LocketDraftReflect.readField(state, "d");
                if (draft == null) {
                    postToast(appCtx, LocketStrings.t("locket.no_active_draft_to_save"));
                    return;
                }
                Object imageObj = LocketDraftReflect.readField(draft, "c");
                Object videoObj = LocketDraftReflect.readField(draft, "e");
                File imageFile = imageObj instanceof File ? (File) imageObj : null;
                File videoFile = videoObj instanceof File ? (File) videoObj : null;
                if (imageFile == null || !imageFile.isFile()) {
                    postToast(appCtx, LocketStrings.t("locket.no_active_draft_to_save"));
                    return;
                }

                long durationMs = 0L;
                if (videoFile != null && videoFile.isFile()) {
                    durationMs = LocketDraftReflect.probeDurationMs(videoFile);
                    if (durationMs <= 0L) {
                        durationMs = readStateDurationFallback(state);
                    }
                }

                LocketDraftStore.DraftRecord saved =
                        LocketDraftStore.saveFilesSync(imageFile, videoFile, durationMs, "");
                if (saved != null) {
                    LocketCaptionTags.onDraftSaved(saved.id);
                    postMain(() -> {
                        Toast.makeText(appCtx, LocketStrings.t("locket.saved_to_drafts"), Toast.LENGTH_SHORT)
                                .show();
                        notifyStateChangeListener();
                        runQuietly(onDone);
                    });
                } else {
                    postToast(appCtx, LocketStrings.t("locket.could_not_save_draft"));
                }
            } catch (Throwable error) {
                logWarn("Failed saving active composer draft", error);
                postToast(appCtx, LocketStrings.t("locket.could_not_save_draft"));
            }
        });
    }

    /**
     * Reconstructs a fresh Locket 2.6.2 {@code Lsb9} ({@code LocalDraft}) from {@code record}
     * (supporting both photo-only and video drafts), installs it into the VM's {@code um2}
     * {@code MutableStateFlow}, and notifies {@code onLoaded} on the main thread.
     */
    public static void loadDraftIntoComposer(final Context context,
            final LocketDraftStore.DraftRecord record, final Runnable onLoaded) {
        final Context appCtx = resolveAppContext(context);
        if (appCtx == null || record == null || !LocketSettings.MOMENT_DRAFTS.isActive()) {
            return;
        }
        final Object captureVm = captureVmRef.get();
        if (captureVm == null) {
            postToast(appCtx, LocketStrings.t("locket.open_camera_to_load_draft"));
            return;
        }
        LocketDraftStore.init(appCtx);
        IO_EXECUTOR.execute(() -> {
            File draftDir = null;
            try {
                File savedImage = LocketDraftStore.getImageFile(record);
                if (savedImage == null || !savedImage.isFile() || savedImage.length() <= 0L) {
                    throw new IllegalStateException("Saved draft image missing");
                }
                boolean isVideo = record.isVideo();
                File savedVideo = isVideo ? LocketDraftStore.getVideoFile(record) : null;
                if (isVideo && (savedVideo == null || !savedVideo.isFile() || savedVideo.length() <= 0L)) {
                    throw new IllegalStateException("Saved draft video missing");
                }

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
                if (!draftDir.mkdirs() && !draftDir.isDirectory()) {
                    throw new IllegalStateException("Could not create draft directory");
                }

                File pendingImage = new File(draftDir, "capture.pending.jpg");
                copyFileSynced(savedImage, pendingImage);

                File pendingVideo = null;
                if (isVideo) {
                    pendingVideo = new File(draftDir, "capture.pending.mp4");
                    copyFileSynced(savedVideo, pendingVideo);
                }

                // Verified in Locket 2.6.2 draft finalizer: Loo4.a (CAMERA) supports both
                // photo-only drafts (pendingVideo == null -> Lsb9.e == null) and
                // video drafts (pendingVideo != null -> Lsb9.e == video.mp4).
                Object draft =
                        LocketDraftReflect.finalizeDraft(draftStore, draftId, session, pendingImage, pendingVideo);
                if (draft == null) {
                    throw new IllegalStateException("Draft finalization returned null");
                }
                long durationMs = isVideo && record.durationMs > 0L
                        ? Math.min(record.durationMs, LocketDraftReflect.MAX_DRAFT_DURATION_MS)
                        : 0L;
                draft = LocketDraftReflect.ensureDraftMetadata(draft, durationMs, "draft_reload", TAG);

                Object finalizedImageObj = LocketDraftReflect.readField(draft, "c");
                File finalizedImage = finalizedImageObj instanceof File ? (File) finalizedImageObj : null;
                Bitmap preview = decodePreviewBitmap(finalizedImage, MAX_PREVIEW_EDGE_PX);
                LocketCaptionTags.onDraftReloaded(draftId.toString(), record.id);
                try {
                    LocketDraftReflect.installDraft(captureVm, draft, preview, durationMs);
                } catch (Throwable installError) {
                    if (preview != null && !preview.isRecycled()) {
                        preview.recycle();
                    }
                    throw installError;
                }
                logInfo("Loaded saved " + record.mediaType + " draft " + record.id + " into composer");

                final String caption = record.caption != null ? record.caption : "";
                postMain(() -> {
                    if (!caption.isEmpty()) {
                        copyCaptionToClipboard(appCtx, caption);
                        Toast.makeText(appCtx, LocketStrings.t("locket.draft_loaded_caption_copied"), Toast.LENGTH_SHORT)
                                .show();
                    } else {
                        Toast.makeText(appCtx, LocketStrings.t("locket.draft_loaded"), Toast.LENGTH_SHORT)
                                .show();
                    }
                    notifyStateChangeListener();
                    runQuietly(onLoaded);
                });
            } catch (Throwable error) {
                logWarn("Failed loading saved draft into composer", error);
                LocketDraftReflect.deleteTreeQuietly(draftDir);
                postToast(appCtx, LocketStrings.t("locket.couldn_t_load_draft"));
            }
        });
    }

    private static Object readCaptureState(Object captureVm) throws Exception {
        Class<?> captureStateClass = Reflect.findClass("um2");
        return LocketDraftReflect.findStateFlow(captureVm, captureStateClass)[1];
    }

    private static long readStateDurationFallback(Object state) {
        try {
            Object measurement = LocketDraftReflect.readField(state, "j");
            if (measurement instanceof Long && ((Long) measurement) > 0L) {
                return (Long) measurement;
            }
            Object duration = LocketDraftReflect.readField(state, "q");
            if (duration instanceof Long && ((Long) duration) > 0L) {
                return (Long) duration;
            }
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    static int computePreviewSampleSize(int width, int height, int maxEdgePx) {
        if (width <= 0 || height <= 0 || maxEdgePx <= 0) {
            return 1;
        }
        int sampleSize = 1;
        int maxDim = Math.max(width, height);
        while (maxDim / sampleSize > maxEdgePx) {
            sampleSize *= 2;
        }
        return sampleSize;
    }

    static Bitmap decodePreviewBitmap(File imageFile, int maxEdgePx) {
        if (imageFile == null || !imageFile.isFile() || maxEdgePx <= 0) {
            return null;
        }
        String path = imageFile.getAbsolutePath();
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = computePreviewSampleSize(bounds.outWidth, bounds.outHeight, maxEdgePx);
        return BitmapFactory.decodeFile(path, options);
    }

    private static void copyFileSynced(File source, File target) throws IOException {
        try (FileInputStream in = new FileInputStream(source);
                FileOutputStream out = new FileOutputStream(target, false)) {
            byte[] buffer = new byte[COPY_BUFFER_SIZE];
            int read;
            while ((read = in.read(buffer)) != -1) {
                if (read > 0) {
                    out.write(buffer, 0, read);
                }
            }
            out.flush();
            out.getFD().sync();
        }
    }

    private static void copyCaptionToClipboard(Context context, String caption) {
        try {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("Locket draft caption", caption));
            }
        } catch (Throwable error) {
            logWarn("Could not copy draft caption to clipboard", error);
        }
    }

    private static Context resolveAppContext(Context context) {
        if (context != null) {
            Context app = context.getApplicationContext();
            return app != null ? app : context;
        }
        return LocketPreferences.getAppContext();
    }

    private static void notifyStateChangeListener() {
        Runnable listener = stateChangeListener;
        if (listener == null) {
            return;
        }
        try {
            listener.run();
        } catch (Throwable error) {
            logWarn("Draft state change listener failed", error);
        }
    }

    private static void postToast(final Context context, final String message) {
        postMain(() -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show());
    }

    private static void postMain(Runnable action) {
        new Handler(Looper.getMainLooper()).post(action);
    }

    private static void runQuietly(Runnable action) {
        if (action == null) {
            return;
        }
        try {
            action.run();
        } catch (Throwable error) {
            logWarn("Draft callback failed", error);
        }
    }

    private static void logInfo(String message) {
        try {
            LocketLogger.i(TAG, message);
        } catch (Throwable ignored) {
        }
    }

    private static void logWarn(String message, Throwable error) {
        try {
            LocketLogger.w(TAG, message, error);
        } catch (Throwable ignored) {
        }
    }
}
