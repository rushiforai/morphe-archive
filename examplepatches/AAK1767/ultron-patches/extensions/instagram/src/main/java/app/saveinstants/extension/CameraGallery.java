/*
 * Adapted from Meta Patches' Instants gallery helper, derived from Wagg13Patch_Morphe.
 * https://github.com/hemk651/meta-patches
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.saveinstants.extension;

import android.app.Activity;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;

import java.io.File;
import java.lang.ref.WeakReference;

/** Shows a picker in the Instants camera and hands one selection to Instagram's own capture flow. */
public final class CameraGallery {
    private static WeakReference<InstantsControls.Control> control = new WeakReference<>(null);
    private static WeakReference<Object> camera = new WeakReference<>(null);
    private static GalleryPicker.Selection pending;
    private static int pickToken;
    private static boolean picking;

    private CameraGallery() {}

    /** Written by the patch only when all the camera hooks have been found. */
    static boolean available() {
        return false;
    }

    /** Written by the patch to return the model captured by Instagram's photo callback. */
    private static Object cameraFromCallback(Object callback) {
        return null;
    }

    static synchronized void open(InstantsControls.Control owner, Object model) {
        Activity activity = SettingsEntry.activityOf(owner.getContext());
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || model == null || !enabled()) return;
        attach(owner, model);
        if (!picking) GalleryPicker.open(activity);
    }

    static synchronized void attach(InstantsControls.Control owner, Object model) {
        if (model == null || !enabled()) {
            detach(owner);
            owner.showSelection(null, false);
            return;
        }
        if (camera.get() != model) {
            clearSelection();
            camera = new WeakReference<>(model);
        }
        if (control.get() != owner) control = new WeakReference<>(owner);
        refresh();
    }

    static synchronized void detach(InstantsControls.Control owner) {
        if (control.get() == owner) control.clear();
    }

    public static synchronized void onCameraClosed(Object model) {
        if (model == null || camera.get() != model) return;
        InstantsControls.Control owner = control.get();
        clearSelection();
        control.clear();
        camera.clear();
        if (owner != null) Utils.runOnMainThread(() -> refresh(owner));
    }

    static synchronized void settingChanged() {
        if (!enabled()) clearSelection();
        refresh();
    }

    static synchronized int beginPick() {
        if (picking || camera.get() == null || !enabled()) return 0;
        picking = true;
        int token = ++pickToken;
        refresh();
        return token;
    }

    static synchronized boolean isPickCurrent(int token) {
        return picking && token == pickToken && camera.get() != null && enabled();
    }

    static synchronized boolean finishPick(int token) {
        if (!isPickCurrent(token)) return false;
        picking = false;
        refresh();
        return true;
    }

    static synchronized boolean acceptPick(int token, GalleryPicker.Selection selection) {
        if (!isPickCurrent(token)) {
            selection.discard();
            return false;
        }
        clearSelection();
        pending = selection;
        refresh();
        return true;
    }

    private static boolean enabled() {
        return Utils.settingsReady() && Settings.CAMERA_GALLERY.get();
    }

    private static void clearSelection() {
        pickToken++;
        picking = false;
        if (pending != null) pending.discard();
        pending = null;
    }

    private static synchronized GalleryPicker.Selection take(Object model, boolean video) {
        if (model == null || model != camera.get() || pending == null || picking || !enabled() ||
                (pending.file != null) != video) return null;
        GalleryPicker.Selection selection = pending;
        pending = null;
        pickToken++;
        return selection;
    }

    public static Object substitutePhoto(Object callback, Object original) {
        if (!enabled() || !(original instanceof Bitmap)) return original;
        GalleryPicker.Selection photo = take(cameraFromCallback(callback), false);
        if (photo == null) return original;
        Utils.runOnMainThread(CameraGallery::refresh);
        Bitmap copy = photo.preview.copy(Bitmap.Config.ARGB_8888, true);
        return copy == null ? original : copy;
    }

    public static final class VideoReplacement {
        private final File file;
        private final int firstDimension;
        private final int secondDimension;

        VideoReplacement(File file, int firstDimension, int secondDimension) {
            this.file = file;
            this.firstDimension = firstDimension;
            this.secondDimension = secondDimension;
        }

        public File file() { return file; }
        public int firstDimension() { return firstDimension; }
        public int secondDimension() { return secondDimension; }
    }

    public static VideoReplacement substituteVideo(Object model, File recording, int first, int second) {
        GalleryPicker.Selection video = take(model, true);
        if (video == null) return null;
        Utils.runOnMainThread(CameraGallery::refresh);
        if (!video.file.isFile()) {
            Utils.showToastShort(L10n.t("The selected video is unavailable"));
            return null;
        }

        // Keep the dimension order the camera uses for the original file.
        int[] stored = readDimensions(recording);
        if (stored != null && Integer.compare(first, second) * Integer.compare(stored[0], stored[1]) < 0) {
            return new VideoReplacement(video.file, video.height, video.width);
        }
        return new VideoReplacement(video.file, video.width, video.height);
    }

    private static int[] readDimensions(File recording) {
        if (recording == null) return null;
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(recording.getPath());
            return new int[]{
                    Integer.parseInt(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)),
                    Integer.parseInt(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT))
            };
        } catch (RuntimeException failure) {
            return null;
        } finally {
            GalleryPicker.release(retriever);
        }
    }

    private static synchronized void refresh() {
        InstantsControls.Control owner = control.get();
        if (owner != null) owner.showSelection(pending, picking);
    }

    private static synchronized void refresh(InstantsControls.Control owner) {
        if (control.get() == owner) owner.showSelection(pending, picking);
        else owner.showSelection(null, false);
    }

    static synchronized boolean discardPick(InstantsControls.Control owner) {
        if (control.get() != owner || pending == null) return false;
        clearSelection();
        refresh();
        Utils.showToastShort(L10n.t("Gallery selection cleared"));
        return true;
    }
}
