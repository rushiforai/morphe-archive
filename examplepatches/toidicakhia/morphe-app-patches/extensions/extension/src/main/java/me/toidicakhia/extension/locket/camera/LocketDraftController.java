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
import android.media.MediaMetadataRetriever;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

/**
 * Runtime bridge between Locket 2.5.2's native capture/composer state ({@code Lqm2}, {@code Lfm2},
 * {@code Lwa9}, {@code Lzn4}, {@code Lgcb}) and {@link LocketDraftStore}.
 *
 * <p>Caption behavior on reload: Locket 2.5.2 stores post-capture caption text in transient
 * Compose UI state rather than on {@code Lqm2}/{@code Lfm2}. To avoid fragile Compose slot
 * reflection, non-empty saved captions are copied to the system clipboard upon draft load with a
 * {@code "Draft loaded (caption copied)"} confirmation toast.
 */
@SuppressWarnings("unused")
public final class LocketDraftController {

    private static final String TAG = "LocketDraftController";
    private static final long MAX_DRAFT_DURATION_MS = 60_000L;
    private static final int COPY_BUFFER_SIZE = 64 * 1024;

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketDraftBridge");
        t.setDaemon(true);
        return t;
    });

    private static volatile WeakReference<Object> captureVmRef = new WeakReference<>(null);
    private static volatile boolean composerHasDraft;
    private static volatile Runnable stateChangeListener;

    private LocketDraftController() {
    }

    /**
     * Called at the end of {@code Lqm2.<init>} (CaptureViewModel constructor).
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
     * Called at the end of {@code Lfm2.<init>} (CaptureState primary constructor).
     */
    public static void onCaptureStateUpdated(Object captureState) {
        if (captureState == null || !LocketSettings.MOMENT_DRAFTS.isActive()) {
            return;
        }
        try {
            Object draft = readField(captureState, "d");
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
                Object draft = readField(state, "d");
                composerHasDraft = draft != null;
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
            postToast(appCtx, "No active draft to save");
            return;
        }
        LocketDraftStore.init(appCtx);
        IO_EXECUTOR.execute(() -> {
            try {
                Object state = readCaptureState(captureVm);
                if (state == null) {
                    postToast(appCtx, "No active draft to save");
                    return;
                }
                Object draft = readField(state, "d");
                if (draft == null) {
                    postToast(appCtx, "No active draft to save");
                    return;
                }
                Object imageObj = readField(draft, "c");
                Object videoObj = readField(draft, "e");
                File imageFile = imageObj instanceof File ? (File) imageObj : null;
                File videoFile = videoObj instanceof File ? (File) videoObj : null;
                if (imageFile == null || !imageFile.isFile()) {
                    postToast(appCtx, "No active draft to save");
                    return;
                }

                long durationMs = 0L;
                if (videoFile != null && videoFile.isFile()) {
                    durationMs = probeDurationMs(videoFile);
                    if (durationMs <= 0L) {
                        durationMs = readStateDurationFallback(state);
                    }
                }

                LocketDraftStore.DraftRecord saved =
                        LocketDraftStore.saveFilesSync(imageFile, videoFile, durationMs, "");
                if (saved != null) {
                    postMain(() -> {
                        Toast.makeText(appCtx, "Saved to drafts", Toast.LENGTH_SHORT).show();
                        notifyStateChangeListener();
                        runQuietly(onDone);
                    });
                } else {
                    postToast(appCtx, "Could not save draft");
                }
            } catch (Throwable error) {
                logWarn("Failed saving active composer draft", error);
                postToast(appCtx, "Could not save draft");
            }
        });
    }

    /**
     * Reconstructs a fresh Locket 2.5.2 {@code Lwa9} ({@code LocalDraft}) from {@code record}
     * (supporting both photo-only and video drafts), installs it into {@code Lqm2.m}
     * ({@code MutableStateFlow<Lfm2>}), and notifies {@code onLoaded} on the main thread.
     */
    public static void loadDraftIntoComposer(
            final Context context,
            final LocketDraftStore.DraftRecord record,
            final Runnable onLoaded
    ) {
        final Context appCtx = resolveAppContext(context);
        if (appCtx == null || record == null || !LocketSettings.MOMENT_DRAFTS.isActive()) {
            return;
        }
        final Object captureVm = captureVmRef.get();
        if (captureVm == null) {
            postToast(appCtx, "Open camera to load draft");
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
                if (isVideo && (savedVideo == null || !savedVideo.isFile()
                        || savedVideo.length() <= 0L)) {
                    throw new IllegalStateException("Saved draft video missing");
                }

                Object draftStore = readField(captureVm, "b");
                Object root = invokeFunction0(readField(draftStore, "a"));
                if (!(root instanceof File)) {
                    throw new IllegalStateException("Draft root unavailable");
                }

                UUID draftId = UUID.randomUUID();
                UUID session = readUuidField(captureVm, "l");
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

                // Verified in Locket 2.5.2 base.apk (Lzn4.c): Lyn4.a (CAMERA) supports both
                // photo-only drafts (pendingVideo == null -> manifest v1, Lwa9.e == null) and
                // video drafts (pendingVideo != null -> manifest v2, Lwa9.e == video.mp4).
                Object draft = finalizeDraft(
                        draftStore, draftId, session, pendingImage, pendingVideo);
                if (draft == null) {
                    throw new IllegalStateException("Draft finalization returned null");
                }
                long durationMs = isVideo && record.durationMs > 0L
                        ? Math.min(record.durationMs, MAX_DRAFT_DURATION_MS)
                        : 0L;
                draft = ensureDraftMetadata(draft, durationMs);

                Object finalizedImageObj = readField(draft, "c");
                File finalizedImage = finalizedImageObj instanceof File
                        ? (File) finalizedImageObj
                        : null;
                Bitmap preview = finalizedImage != null
                        ? BitmapFactory.decodeFile(finalizedImage.getAbsolutePath())
                        : null;
                installDraft(captureVm, draft, preview, durationMs);
                logInfo("Loaded saved " + record.mediaType + " draft " + record.id
                        + " into composer");

                final String caption = record.caption != null ? record.caption : "";
                postMain(() -> {
                    if (!caption.isEmpty()) {
                        copyCaptionToClipboard(appCtx, caption);
                        Toast.makeText(
                                appCtx, "Draft loaded (caption copied)", Toast.LENGTH_SHORT
                        ).show();
                    } else {
                        Toast.makeText(appCtx, "Draft loaded", Toast.LENGTH_SHORT).show();
                    }
                    notifyStateChangeListener();
                    runQuietly(onLoaded);
                });
            } catch (Throwable error) {
                logWarn("Failed loading saved draft into composer", error);
                deleteTreeQuietly(draftDir);
                postToast(appCtx, "Couldn't load draft");
            }
        });
    }

    private static Object finalizeDraft(
            Object draftStore,
            UUID draftId,
            UUID session,
            File pendingImage,
            File pendingVideo
    ) throws Exception {
        Class<?> captureClass = Class.forName("gcb");
        Class<?> sourceClass = Class.forName("yn4");
        Object source = sourceClass.getField("a").get(null);
        Object capture = captureClass
                .getConstructor(UUID.class, UUID.class, File.class, File.class, sourceClass)
                .newInstance(draftId, session, pendingImage, pendingVideo, source);

        Class<?> functionClass = Class.forName("kotlin.jvm.functions.Function1");
        Class<?> unitClass = Class.forName("kotlin.Unit");
        Field unitField = null;
        for (String name : new String[]{"INSTANCE", "a"}) {
            try {
                unitField = unitClass.getField(name);
                break;
            } catch (NoSuchFieldException ignored) {
            }
        }
        Object unit = unitField != null ? unitField.get(null) : null;
        InvocationHandler ignoreProgress = (proxy, method, args) -> unit;
        Object callback = Proxy.newProxyInstance(
                LocketDraftController.class.getClassLoader(),
                new Class<?>[]{functionClass},
                ignoreProgress);
        Method finalize = draftStore.getClass().getMethod("c", captureClass, functionClass);
        return finalize.invoke(draftStore, capture, callback);
    }

    private static Object ensureDraftMetadata(Object draft, long durationMs) {
        long draftDurationMs = durationMs > 0L
                ? Math.min(durationMs, MAX_DRAFT_DURATION_MS)
                : 0L;
        try {
            Class<?> cropClass = Class.forName("dhb");
            Constructor<?> cropCtor =
                    cropClass.getConstructor(float.class, float.class, float.class);
            Object crop = cropCtor.newInstance(0.5f, 0.5f, 1.0f);

            Class<?> factsClass = Class.forName("og2");
            Constructor<?> factsCtor = null;
            for (Constructor<?> candidate : factsClass.getDeclaredConstructors()) {
                if (candidate.getParameterCount() == 5) {
                    factsCtor = candidate;
                    break;
                }
            }
            if (factsCtor == null) {
                return draft;
            }
            factsCtor.setAccessible(true);

            Object triggerMethod = null;
            Class<?> triggerClass = cropClass.getClassLoader().loadClass("gm2");
            try {
                // gm2.b is SOFTWARE_TAP in 2.5.2 (enum fields are obfuscated).
                triggerMethod = triggerClass.getField("b").get(null);
            } catch (Throwable ignored) {
                Object[] constants = triggerClass.getEnumConstants();
                if (constants != null && constants.length > 0) {
                    triggerMethod = constants[0];
                }
            }
            Object facts = factsCtor.newInstance(false, true, 1.0f, triggerMethod, null);
            for (Method method : factsClass.getDeclaredMethods()) {
                if ("a".equals(method.getName()) && method.getParameterCount() == 7) {
                    method.setAccessible(true);
                    facts = method.invoke(
                            null,
                            facts,
                            null,
                            null,
                            draftDurationMs > 0L ? Long.valueOf(draftDurationMs) : null,
                            "draft_reload",
                            Boolean.FALSE,
                            543
                    );
                    break;
                }
            }

            Class<?> draftClass = draft.getClass();
            for (Method method : draftClass.getDeclaredMethods()) {
                if ("a".equals(method.getName())
                        && method.getParameterCount() == 4
                        && method.getParameterTypes()[3] == int.class) {
                    method.setAccessible(true);
                    return method.invoke(null, draft, crop, facts, 0);
                }
            }
            return draft;
        } catch (Throwable error) {
            logWarn("Could not attach draft metadata", error);
            return draft;
        }
    }

    private static void installDraft(
            Object captureVm,
            Object draft,
            Bitmap preview,
            long durationMs
    ) throws Exception {
        Class<?> captureStateClass = Class.forName("fm2");
        Object[] flowAndState = findStateFlow(captureVm, captureStateClass);
        Object stateFlow = flowAndState[0];
        Object current = flowAndState[1];
        if (stateFlow == null || current == null) {
            throw new IllegalStateException("CaptureState MutableStateFlow unavailable");
        }

        Class<?> draftClass = Class.forName("wa9");
        Class<?> provisionalClass = Class.forName("q3c");
        Class<?> phaseClass = Class.forName("thg");
        Method copy = captureStateClass.getMethod(
                "a",
                captureStateClass,
                boolean.class,
                draftClass,
                Long.class,
                Bitmap.class,
                provisionalClass,
                phaseClass,
                boolean.class,
                int.class);

        int keepMask = 2 | 4 | 16 | 32 | 4096 | 32768 | 131072;
        Object next = copy.invoke(
                null,
                current,
                false,
                draft,
                durationMs > 0L ? Long.valueOf(durationMs) : null,
                preview,
                null,
                null,
                false,
                keepMask
        );
        Method set = stateFlow.getClass().getMethod("m", Object.class, Object.class);
        set.invoke(stateFlow, null, next);
    }

    private static Object readCaptureState(Object captureVm) throws Exception {
        Class<?> captureStateClass = null;
        try {
            captureStateClass = Class.forName("fm2");
        } catch (ClassNotFoundException ignored) {
        }
        return findStateFlow(captureVm, captureStateClass)[1];
    }

    private static Object[] findStateFlow(Object captureVm, Class<?> captureStateClass)
            throws Exception {
        Object stateFlow = null;
        Object current = null;
        for (String fieldName : new String[]{"m", "p"}) {
            Object candidate;
            try {
                candidate = readField(captureVm, fieldName);
            } catch (Throwable ignored) {
                continue;
            }
            if (candidate == null) {
                continue;
            }
            try {
                Object inner = readField(candidate, "a");
                if (inner != null && inner.getClass().getMethod("getValue") != null) {
                    candidate = inner;
                }
            } catch (Throwable ignored) {
            }
            Object value = invokeNoArg(candidate, "getValue");
            if (stateFlow == null) {
                stateFlow = candidate;
                current = value;
            }
            if (value != null && (captureStateClass == null || captureStateClass.isInstance(value))) {
                stateFlow = candidate;
                current = value;
                break;
            }
        }
        return new Object[]{stateFlow, current};
    }

    private static long readStateDurationFallback(Object state) {
        try {
            Object measurement = readField(state, "j");
            if (measurement instanceof Long && ((Long) measurement) > 0L) {
                return (Long) measurement;
            }
            Object duration = readField(state, "q");
            if (duration instanceof Long && ((Long) duration) > 0L) {
                return (Long) duration;
            }
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    private static long probeDurationMs(File video) {
        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        try {
            metadata.setDataSource(video.getAbsolutePath());
            String value = metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION);
            return value == null ? 0L : Math.max(0L, Long.parseLong(value));
        } catch (Throwable ignored) {
            return 0L;
        } finally {
            try {
                metadata.release();
            } catch (Throwable ignored) {
            }
        }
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
            ClipboardManager clipboard =
                    (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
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

    private static Object readField(Object target, String name) throws Exception {
        if (target == null) {
            return null;
        }
        Field field = target.getClass().getField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static UUID readUuidField(Object target, String name) {
        try {
            Object value = readField(target, name);
            return value instanceof UUID ? (UUID) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object invokeNoArg(Object target, String name) throws Exception {
        Method method = target.getClass().getMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }

    private static Object invokeFunction0(Object function) throws Exception {
        if (function == null) {
            return null;
        }
        Method method = function.getClass().getMethod("invoke");
        method.setAccessible(true);
        return method.invoke(function);
    }

    private static void deleteTreeQuietly(File file) {
        if (file == null) {
            return;
        }
        try {
            if (file.isDirectory()) {
                File[] children = file.listFiles();
                if (children != null) {
                    for (File child : children) {
                        deleteTreeQuietly(child);
                    }
                }
            }
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        } catch (Throwable ignored) {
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
