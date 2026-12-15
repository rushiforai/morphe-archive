/*
 * Adapted from Meta Patches' Instants gallery helper, derived from Wagg13Patch_Morphe.
 * https://github.com/hemk651/meta-patches
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.saveinstants.extension;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaMetadataRetriever;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;

import java.io.File;
import java.lang.ref.WeakReference;

/** Shows a picker in the Instants camera and hands one selection to Instagram's own capture flow. */
public final class CameraGallery {
    private static final String BUTTON_TAG = "save_instants_camera_gallery";
    private static WeakReference<Activity> host = new WeakReference<>(null);
    private static WeakReference<Object> camera = new WeakReference<>(null);
    private static GalleryPicker.Selection pending;
    private static int pickToken;

    private CameraGallery() {}

    /** Written by the patch only when all the camera hooks have been found. */
    static boolean available() {
        return false;
    }

    /** Written by the patch to return the model captured by Instagram's photo callback. */
    private static Object cameraFromCallback(Object callback) {
        return null;
    }

    public static void onCameraOpened(Context context, Object model) {
        Utils.runOnMainThread(() -> {
            Activity activity = SettingsEntry.activityOf(context);
            bind(activity != null ? activity : Viewer.foregroundActivity(), model);
        });
    }

    private static synchronized void bind(Activity activity, Object model) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (camera.get() != model || host.get() != activity) {
            removeButton(host.get());
            clearSelection();
            host = new WeakReference<>(activity);
            camera = new WeakReference<>(model);
        }
        refresh();
    }

    public static void onCameraClosed(Object model) {
        Utils.runOnMainThread(() -> close(model));
    }

    private static synchronized void close(Object model) {
        if (camera.get() != model) return;
        clearSelection();
        removeButton(host.get());
        host.clear();
        camera.clear();
    }

    static synchronized void settingChanged() {
        if (!enabled()) clearSelection();
        refresh();
    }

    static synchronized int beginPick(Activity activity) {
        if (host.get() != activity || camera.get() == null || !enabled()) return 0;
        return ++pickToken;
    }

    static synchronized boolean acceptPick(int token, GalleryPicker.Selection selection) {
        if (token == 0 || token != pickToken || camera.get() == null || host.get() == null || !enabled()) {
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
        if (pending != null) pending.discard();
        pending = null;
    }

    private static synchronized GalleryPicker.Selection take(Object model, boolean video) {
        if (model == null || model != camera.get() || pending == null || !enabled() ||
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
        if (stored != null) {
            if (first == stored[0] && second == stored[1]) return new VideoReplacement(video.file, video.width, video.height);
            if (first == stored[1] && second == stored[0]) return new VideoReplacement(video.file, video.height, video.width);
        }
        return new VideoReplacement(video.file, first, second);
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

    private static FrameLayout content(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        View view = activity.findViewById(android.R.id.content);
        return view instanceof FrameLayout ? (FrameLayout) view : null;
    }

    private static void removeButton(Activity activity) {
        FrameLayout root = content(activity);
        if (root != null) {
            View button = root.findViewWithTag(BUTTON_TAG);
            if (button != null && button.getParent() == root) root.removeView(button);
        }
    }

    private static synchronized void refresh() {
        Activity activity = host.get();
        FrameLayout root = content(activity);
        if (root == null) return;
        if (!available() || !enabled() || camera.get() == null) {
            removeButton(activity);
            return;
        }

        ImageButton button = root.findViewWithTag(BUTTON_TAG);
        if (button == null) {
            button = createButton(activity);
            int size = Dim.dp(48);
            FrameLayout.LayoutParams position = new FrameLayout.LayoutParams(size, size, Gravity.BOTTOM | Gravity.START);
            position.setMarginStart(Dim.dp(16));
            position.bottomMargin = bottomMargin(root.getRootWindowInsets());
            root.addView(button, position);
        }
        if (pending == null) {
            int pad = Dim.dp(12);
            button.setPadding(pad, pad, pad, pad);
            button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            button.setImageResource(android.R.drawable.ic_menu_gallery);
            button.setColorFilter(Color.WHITE);
            button.setContentDescription(L10n.t("Choose an Instant from the gallery"));
        } else {
            button.setPadding(0, 0, 0, 0);
            button.setScaleType(ImageView.ScaleType.CENTER_CROP);
            button.clearColorFilter();
            button.setImageBitmap(pending.preview);
            button.setContentDescription(L10n.t(pending.file == null
                    ? "Photo selected. Tap the shutter to post."
                    : "Video selected. Hold the shutter to post."));
        }
    }

    private static ImageButton createButton(Activity activity) {
        ImageButton button = new ImageButton(activity);
        button.setTag(BUTTON_TAG);
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.OVAL);
        background.setColor(0xCC202124);
        button.setBackground(background);
        button.setClipToOutline(true);
        button.setElevation(Dim.dp(6));
        button.setOnApplyWindowInsetsListener((view, insets) -> {
            FrameLayout.LayoutParams position = (FrameLayout.LayoutParams) view.getLayoutParams();
            int bottom = bottomMargin(insets);
            if (position.bottomMargin != bottom) {
                position.bottomMargin = bottom;
                view.setLayoutParams(position);
            }
            return insets;
        });
        button.setOnClickListener(view -> GalleryPicker.open(activity));
        button.setOnLongClickListener(view -> {
            if (!discardPick()) return false;
            Utils.showToastShort(L10n.t("Gallery selection cleared"));
            return true;
        });
        return button;
    }

    private static synchronized boolean discardPick() {
        if (pending == null) return false;
        clearSelection();
        refresh();
        return true;
    }

    @SuppressWarnings("deprecation")
    private static int bottomMargin(WindowInsets insets) {
        int systemBottom = insets == null ? 0 : insets.getSystemWindowInsetBottom();
        return Math.max(Dim.dp(32), systemBottom + Dim.dp(12));
    }
}
