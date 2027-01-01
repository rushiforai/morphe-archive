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
package me.toidicakhia.extension.locket.camera;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

/**
 * Reads the photo waiting on Locket's review screen and puts a new one there, using the app's own
 * draft store so sending, retaking and saving keep working as usual.
 */
public final class LocketCaptureBridge {

    /** The photo on the review screen. */
    static final class Photo {
        final Object draft;
        final Object id;
        final File file;

        private Photo(Object draft, Object id, File file) {
            this.draft = draft;
            this.id = id;
            this.file = file;
        }
    }

    private static final String TAG = "LocketCaptureBridge";
    private static final long OLD_DRAFT_TTL_MS = 15_000L;
    /** Bit of {@code sb9.a}'s mask that keeps the new draft's own crop. */
    private static final int KEEP_CROP = 64;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(work -> {
        Thread thread = new Thread(work, "locket-capture-bridge");
        thread.setDaemon(true);
        return thread;
    });
    private static final List<Runnable> LISTENERS = new CopyOnWriteArrayList<>();

    private static volatile WeakReference<Object> viewModel = new WeakReference<>(null);
    private static volatile Object lastDraftId;

    private LocketCaptureBridge() {}

    /** Hook: end of the capture view model's constructor ({@code Lfn2;}). */
    public static void onViewModel(Object captureViewModel) {
        viewModel = new WeakReference<>(captureViewModel);
    }

    /** Hook: end of the capture state's constructor ({@code Lum2;}). */
    public static void onState(Object captureState) {
        try {
            Object draft = LocketDraftReflect.readField(captureState, "d");
            Object id = draft == null ? null : LocketDraftReflect.readField(draft, "a");
            if (id == null ? lastDraftId != null : !id.equals(lastDraftId)) {
                lastDraftId = id;
                for (Runnable listener : LISTENERS) {
                    MAIN.post(listener);
                }
            }
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Capture state unreadable", error);
        }
    }

    /** Runs on the main thread whenever a capture appears on, changes on, or leaves the review screen. */
    public static void addListener(Runnable listener) {
        if (!LISTENERS.contains(listener)) {
            LISTENERS.add(listener);
        }
    }

    public static Object draftId() {
        return lastDraftId;
    }

    /** The photo under review, or null on the camera screen and for videos. */
    static Photo currentPhoto() {
        try {
            Object draft = currentDraft();
            if (draft == null || LocketDraftReflect.readField(draft, "e") != null) {
                return null;
            }
            Object file = LocketDraftReflect.readField(draft, "c");
            return file instanceof File && ((File) file).isFile()
                    ? new Photo(draft, LocketDraftReflect.readField(draft, "a"), (File) file) : null;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Review photo unavailable", error);
            return null;
        }
    }

    static boolean isVideoUnderReview() {
        try {
            Object draft = currentDraft();
            return draft != null && LocketDraftReflect.readField(draft, "e") != null;
        } catch (Throwable error) {
            return false;
        }
    }

    private static Object currentDraft() throws Exception {
        Object model = viewModel.get();
        if (model == null) {
            return null;
        }
        Object state = LocketDraftReflect.findStateFlow(model, Reflect.loadClass("um2"))[1];
        return state == null ? null : LocketDraftReflect.readField(state, "d");
    }

    /**
     * Shows {@code bitmap} on the review screen.
     *
     * @param replaced the photo this is an edit of, or null for a new capture
     */
    static void install(Context context, Bitmap bitmap, Photo replaced, Runnable onSuccess) {
        Context app = context.getApplicationContext();
        IO.execute(() -> {
            File directory = null;
            try {
                Object model = viewModel.get();
                if (model == null) {
                    throw new IllegalStateException("Camera screen is not open");
                }
                Object store = LocketDraftReflect.readField(model, "b");
                File root = (File) LocketDraftReflect.invokeFunction0(LocketDraftReflect.readField(store, "a"));
                UUID session = LocketDraftReflect.readUuidField(model, "l");
                UUID id = UUID.randomUUID();
                directory = new File(root, id.toString());
                if (!directory.mkdirs()) {
                    throw new IllegalStateException("Could not create the draft");
                }
                File image = new File(directory, "capture.pending.jpg");
                try (FileOutputStream output = new FileOutputStream(image)) {
                    if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, output)) {
                        throw new IllegalStateException("Could not encode the photo");
                    }
                }
                Object draft = LocketDraftReflect.finalizeDraft(store, id,
                        session != null ? session : UUID.randomUUID(), image, null);
                Object facts = replaced == null ? null : LocketDraftReflect.readField(replaced.draft, "h");
                draft = facts != null ? withFacts(draft, facts)
                        : LocketDraftReflect.ensureDraftMetadata(draft, 0L, "camera", TAG);
                Object shown = currentDraft();
                Object shownId = shown == null ? null : LocketDraftReflect.readField(shown, "a");
                if (replaced == null ? shown != null : !replaced.id.equals(shownId)) {
                    throw new IllegalStateException("The review screen changed meanwhile");
                }
                File saved = (File) LocketDraftReflect.readField(draft, "c");
                Bitmap preview = LocketDraftController.decodePreviewBitmap(saved,
                        LocketDraftController.MAX_PREVIEW_EDGE_PX);
                LocketDraftReflect.installDraft(model, draft, preview, 0L);
                if (replaced != null) {
                    // Locket may still be drawing the old file for a moment.
                    File old = replaced.file.getParentFile();
                    MAIN.postDelayed(() -> IO.execute(() -> LocketDraftReflect.deleteTreeQuietly(old)),
                            OLD_DRAFT_TTL_MS);
                }
                if (onSuccess != null) {
                    MAIN.post(onSuccess);
                }
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Could not show the photo", error);
                LocketDraftReflect.deleteTreeQuietly(directory);
                MAIN.post(() -> LocketUiKit.toast(app, LocketStrings.t("locket.photo_edit_failed")));
            }
        });
    }

    private static Object withFacts(Object draft, Object facts) throws Exception {
        for (ReflectMethod method : Reflect.declaredMethods(draft.getClass())) {
            Class<?>[] types = method.getParameterTypes();
            if (method.getName().equals("a") && types.length == 4 && types[3] == int.class) {
                return method.invoke(null, draft, null, facts, KEEP_CROP);
            }
        }
        return draft;
    }
}
