/*
 * Copyright (C) 2026 Melo
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package app.morphe.extension.instagram.patches.instants;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import app.morphe.extension.instagram.utils.IgStr;

import java.io.File;
import java.lang.ref.WeakReference;

public final class InstantsGalleryHelper {
    public static final String TAG = "MeloInstants";

    private static final int BUTTON_ID = 0x4D454C47;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static ImageButton button;

    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static WeakReference<Activity> cameraActivityRef = new WeakReference<>(null);
    private static WeakReference<View> watchedContainer = new WeakReference<>(null);
    private static boolean sOverlayShown;
    private static volatile boolean cameraOpen;

    // Camera and pick identities reject stale async work and cleared selections.
    private static volatile int sCameraSession;
    private static volatile int sPickId;
    private static volatile int sAttemptId;
    private static int sArmedSession = -1;
    private static int sArmedPickId = -1;

    private static Bitmap sPendingBitmap;
    private static volatile boolean sPendingFromCamera;

    // Framing in cutout-relative units, shared by the preview and publish crop.
    private static float sFrameZoom = 1f;
    private static float sFramePanX;
    private static float sFramePanY;
    private static ImageView sPreviewView;
    private static int[] sCutoutRect;

    private static Bitmap sPendingVideoThumb;
    private static File sPendingVideoFile;
    private static File sPendingVideoSource;
    private static File sActivePreviewVideoSource;
    private static String sPendingVideoRotation;
    private static android.media.MediaPlayer sPreviewPlayer;
    private static android.view.Surface sPreviewSurface;
    private static android.view.TextureView sPreviewTexture;
    private static int sPendingVideoW;
    private static int sPendingVideoH;
    private static volatile boolean sVideoProcessing;

    private static boolean sVideoSizeApplied;
    private static int sVideoSizeA;
    private static int sVideoSizeB;

    private static final long MAX_VIDEO_DURATION_MS = 6_500L;
    private static final long MAX_VIDEO_DURATION_LONG_MS = 60_000L;

    private InstantsGalleryHelper() {}

    // In-settings "Upload instants from gallery" toggle.
    private static boolean galleryUploadEnabled() {
        try {
            return app.morphe.extension.crimera.sharedPreference.SharedPref.getBooleanPref(
                    app.morphe.extension.instagram.settings.Settings.INSTANTS_GALLERY_UPLOAD);
        } catch (Throwable ignored) {
            return false;
        }
    }

    // In-settings "Confirm before sending Instants" toggle.
    private static boolean confirmBeforeSendEnabled() {
        try {
            return app.morphe.extension.crimera.sharedPreference.SharedPref.getBooleanPref(
                    app.morphe.extension.instagram.settings.Settings.INSTANTS_CONFIRM_BEFORE_SEND);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasPendingVisual() {
        return sPendingBitmap != null || sPendingVideoThumb != null || sVideoProcessing;
    }

    private static String extStr(String name, String fallback) {
        try {
            String value = IgStr.str(name);
            return (value != null && !value.isEmpty() && !value.equals(name)) ? value : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static String extStrFmt(String name, String fallback, Object... args) {
        try {
            String value = IgStr.str(name, args);
            return (value != null && !value.isEmpty() && !value.equals(name)) ? value : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    public static void setActivity(Activity activity) {
        activityRef = new WeakReference<>(activity);
        try {
            final Activity owner = activity;
            View decor = activity.getWindow().getDecorView();
            decor.getViewTreeObserver().addOnWindowFocusChangeListener(hasFocus -> {
                if (owner.isFinishing() || owner.isDestroyed()) return;
                if (!hasFocus) {
                    return;
                }
                if (owner != cameraActivityRef.get()) {
                    log("focus on non-camera activity");
                    return;
                }
                log("camera activity focus true");
                if (cameraOpen && !sOverlayShown && hasPendingVisual()) {
                    showPreviewOverlay();
                }
            });
        } catch (Throwable t) {
            log("focus listener failed", t);
        }
    }

    private static Activity cameraActivity() {
        Activity a = cameraActivityRef.get();
        if (a != null && !a.isFinishing() && !a.isDestroyed()) return a;
        Activity b = activityRef.get();
        return (b != null && !b.isFinishing() && !b.isDestroyed()) ? b : null;
    }

    public static void onCameraOpened() {
        if (!galleryUploadEnabled() && !confirmBeforeSendEnabled()) {

            onCameraClosed();
            return;
        }
        synchronized (InstantsGalleryHelper.class) {
            sCameraSession++;
            sPickId++;
            sAttemptId++;
            cameraOpen = true;
            sPendingFromCamera = false;
            sArmedSession = -1;
            sArmedPickId = -1;
        }
        Activity activity = activityRef.get();
        if (activity != null) cameraActivityRef = new WeakReference<>(activity);
        log("camera opened");
        watchCameraContainer();
        if (galleryUploadEnabled()) {
            ensureGalleryButton(30);
        } else {
            refreshGalleryButtonState();
        }
        MAIN.removeCallbacks(VISIBILITY_TICK);
        MAIN.postDelayed(VISIBILITY_TICK, 400);
    }

    private static Boolean sLastTickVisible;

    private static final Runnable VISIBILITY_TICK = new Runnable() {
        @Override
        public void run() {
            if (!cameraOpen) return;
            Activity activity = cameraActivity();
            if (activity != null) {
                View content = activity.findViewById(android.R.id.content);
                boolean visible = false;
                if (content != null) {
                    View container = viewfinderContainer(content);
                    android.graphics.Rect rect = new android.graphics.Rect();
                    boolean attached = container != null && container.isAttachedToWindow();
                    boolean shown = attached && container.isShown();
                    boolean rectOk = shown && container.getGlobalVisibleRect(rect);

                    visible = attached && shown && rectOk;
                }
                if (sLastTickVisible == null || sLastTickVisible != visible) {
                    sLastTickVisible = visible;
                    log("camera preview visible=" + visible);
                }
                if (visible) {
                    if (!sOverlayShown && hasPendingVisual()) {
                        log("tick re-showing overlay");
                        showPreviewOverlay();
                    }
                    if (galleryUploadEnabled() && button == null) {
                        ensureGalleryButton(1);
                    } else if (button != null
                            && ((galleryUploadEnabled() && button.getVisibility() != View.VISIBLE)
                            || (!galleryUploadEnabled() && button.getVisibility() == View.VISIBLE))) {
                        refreshGalleryButtonState();
                    }
                } else {
                    if (sOverlayShown) log("tick hiding root chrome");
                    removeRootOverlays();
                }
            }
            if (cameraOpen) MAIN.postDelayed(this, 350);
        }
    };

    public static void onCameraClosed() {
        final File videoFile;
        final File videoSource;
        synchronized (InstantsGalleryHelper.class) {
            sCameraSession++;
            sPickId++;
            sAttemptId++;
            cameraOpen = false;

            sVideoProcessing = false;
            sPendingFromCamera = false;
            sPendingBitmap = null;
            videoFile = sPendingVideoFile;
            videoSource = sPendingVideoSource;
            sPendingVideoFile = null;
            sPendingVideoThumb = null;
            sPendingVideoSource = null;
            sActivePreviewVideoSource = null;
            sArmedSession = -1;
            sArmedPickId = -1;
        }
        MAIN.removeCallbacks(VISIBILITY_TICK);
        log("camera closed");
        sFrameZoom = 1f;
        sFramePanX = 0f;
        sFramePanY = 0f;
        removeGalleryButton();
        refreshGalleryButtonState();
        MAIN.post(() -> {
            removePreviewOverlay();
            deletePickedFile(videoFile);
            if (videoSource != null && !videoSource.equals(videoFile)) {
                deletePickedFile(videoSource);
            }
        });
    }

    private static void watchCameraContainer() {
        Activity activity = cameraActivity();
        if (activity == null) return;
        View content = activity.findViewById(android.R.id.content);
        if (content == null) return;
        final View container = viewfinderContainer(content);
        if (container == null) return;
        if (watchedContainer.get() == container) return;
        container.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                if (cameraOpen && !sOverlayShown && hasPendingVisual()) {
                    showPreviewOverlay();
                }
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                log("camera container detached");
                removeRootOverlays();
            }
        });
        watchedContainer = new WeakReference<>(container);
    }

    private static void ensureGalleryButton(final int attemptsLeft) {
        MAIN.post(() -> {
            Activity activity = cameraActivity();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) return;
            FrameLayout root = (FrameLayout) content;
            watchCameraContainer();

            View existing = root.findViewById(BUTTON_ID);
            if (existing instanceof ImageButton) {
                button = (ImageButton) existing;
                refreshGalleryButtonState();
                return;
            }

            View surface = findPreviewSurface(root, 0);
            if (surface == null) {
                if (cameraOpen && attemptsLeft > 0) {
                    MAIN.postDelayed(() -> ensureGalleryButton(attemptsLeft - 1), 100);
                }
                return;
            }

            if (!galleryUploadEnabled()) return;

            ImageButton gallery = new ImageButton(activity);
            gallery.setId(BUTTON_ID);
            gallery.setContentDescription(extStr("piko_instants_gallery_desc", "Open gallery"));
            int icon = resolveId("piko_instants_gallery_icon", "drawable");
            gallery.setImageResource(icon != 0 ? icon : android.R.drawable.ic_menu_gallery);
            gallery.setScaleType(ImageButton.ScaleType.CENTER_INSIDE);
            gallery.setPadding(dp(activity, 12), dp(activity, 12), dp(activity, 12), dp(activity, 12));

            android.graphics.drawable.ShapeDrawable disc = new android.graphics.drawable.ShapeDrawable(
                    new android.graphics.drawable.shapes.OvalShape());
            disc.getPaint().setColor(0x00000000);
            android.graphics.drawable.ShapeDrawable mask = new android.graphics.drawable.ShapeDrawable(
                    new android.graphics.drawable.shapes.OvalShape());
            mask.getPaint().setColor(0xFFFFFFFF);
            gallery.setBackground(new android.graphics.drawable.RippleDrawable(
                    android.content.res.ColorStateList.valueOf(0x4DFFFFFF), disc, mask));
            gallery.setOnClickListener(v -> onHeaderButtonClicked());

            int size = dp(activity, 48);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
            positionInHeader(activity, root, params);
            root.addView(gallery, params);
            button = gallery;
            layoutListener = new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int l, int t, int r, int b,
                                           int ol, int ot, int or, int ob) {
                    ImageButton current = button;
                    if (current == null) return;
                    ViewGroup.LayoutParams lp = current.getLayoutParams();
                    if (lp instanceof FrameLayout.LayoutParams) {
                        positionInHeader(current.getContext(), (View) v, (FrameLayout.LayoutParams) lp);
                        current.setLayoutParams(lp);
                    }
                }
            };
            root.addOnLayoutChangeListener(layoutListener);
            refreshGalleryButtonState();
            log("gallery button added in the header");
        });
    }

    private static View.OnLayoutChangeListener layoutListener;

    private static void refreshGalleryButtonState() {
        MAIN.post(() -> {
            ImageButton b = button;
            if (b == null) return;
            boolean galleryEnabled = galleryUploadEnabled();
            if (!galleryEnabled) {
                b.setVisibility(View.GONE);
                b.setEnabled(false);
                return;
            }
            b.setVisibility(View.VISIBLE);
            boolean enabled = !sVideoProcessing;
            b.setEnabled(enabled);
            b.setAlpha(enabled ? 1f : 0.4f);
        });
    }

    private static void positionInHeader(Context context, View root, FrameLayout.LayoutParams params) {
        View container = viewfinderContainer(root);
        if (container == null) return;
        android.graphics.Rect cont = new android.graphics.Rect();
        if (!container.getGlobalVisibleRect(cont) || cont.width() <= 0) return;
        int[] rootPos = new int[2];
        root.getLocationInWindow(rootPos);
        int size = params.width;
        params.gravity = Gravity.TOP | Gravity.LEFT;
        params.topMargin = cont.top - rootPos[1] - dp(context, 48) - dp(context, 4);
        params.leftMargin = cont.right - rootPos[0] - dp(context, 4) - size * 2 - dp(context, 8);
    }

    private static android.graphics.Rect viewfinderRect(View root) {
        try {
            int id = root.getContext().getResources().getIdentifier(
                    "camera_container_view", "id", root.getContext().getPackageName());
            if (id != 0) {
                View container = root.findViewById(id);
                if (container != null) {
                    android.graphics.Rect base = new android.graphics.Rect();
                    if (container.getGlobalVisibleRect(base) && base.width() > 0 && base.height() > 0) {

                        int side = Math.round(Math.min(base.width() * 0.9222f,
                                base.height() * 0.6917f));
                        int left = base.left + Math.round(base.width() * 0.0389f);
                        int top = base.top + Math.round(base.height() * 0.2125f);
                        if (side <= 0) return null;
                        return new android.graphics.Rect(left, top, left + side, top + side);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        View surface = findPreviewSurface(root, 0);
        if (surface == null) return null;
        android.graphics.Rect rect = new android.graphics.Rect();
        return surface.getGlobalVisibleRect(rect) ? rect : null;
    }

    private static void removeGalleryButton() {
        MAIN.post(() -> {
            ImageButton b = button;
            button = null;
            if (layoutListener != null) {
                Activity activity = cameraActivity();
                View content = activity != null ? activity.findViewById(android.R.id.content) : null;
                if (content != null) content.removeOnLayoutChangeListener(layoutListener);
                layoutListener = null;
            }
            if (b == null) return;
            View parent = (View) b.getParent();
            if (parent instanceof ViewGroup) {
                ((ViewGroup) parent).removeView(b);
                log("gallery button removed");
            }
        });
    }

    private static final String PREVIEW_TAG = "melo_instants_preview";
    private static final String CONTAINER_PREVIEW_TAG = "melo_instants_container_preview";

    private static void clearPendingPick() {
        synchronized (InstantsGalleryHelper.class) {
            sPickId++;
            sAttemptId++;
            sVideoProcessing = false;
            sPendingFromCamera = false;
            sPendingBitmap = null;
            sActivePreviewVideoSource = null;
            sArmedSession = -1;
            sArmedPickId = -1;
        }
        removePreviewOverlay();
        discardPendingVideoFiles();
        refreshGalleryButtonState();
        log("pick cleared from a camera button");
    }

    // Temporary picker files only; only picked_ names are ever deleted.
    private static void deletePickedFile(File file) {
        if (file == null) return;
        if (!file.getName().startsWith("picked_")) return;

        file.delete();
    }

    private static void discardPendingVideoFiles() {
        final File file;
        final File source;
        synchronized (InstantsGalleryHelper.class) {
            file = sPendingVideoFile;
            source = sPendingVideoSource;
            sPendingVideoFile = null;
            sPendingVideoSource = null;
            sPendingVideoThumb = null;
        }
        deletePickedFile(file);
        if (source != null && !source.equals(file)) deletePickedFile(source);
    }

    private static void addCaptureRowClosers(Activity activity, FrameLayout root,
                                             ViewGroup container, int[] rootPos) {

        int size = dp(activity, 56);
        int centerX = root.getWidth() / 2;
        int centerY = root.getHeight() - dp(activity, 166);
        int[] centers = {centerX - dp(activity, 106), centerX + dp(activity, 106)};
        for (int x : centers) {
            View tap = new View(activity);
            tap.setTag(PREVIEW_TAG);
            tap.setClickable(true);
            tap.setOnClickListener(v -> clearPendingPick());
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
            lp.leftMargin = x - size / 2;
            lp.topMargin = centerY - size / 2;
            root.addView(tap, lp);
        }
        log("capture-row close taps added");
    }

    private static View viewfinderContainer(View root) {
        try {
            int id = root.getContext().getResources().getIdentifier(
                    "camera_container_view", "id", root.getContext().getPackageName());
            if (id != 0) return root.findViewById(id);
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void showPreviewOverlay() {
        Activity activity = cameraActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Bitmap pending = sPendingBitmap != null ? sPendingBitmap : sPendingVideoThumb;
        boolean processing = sVideoProcessing;
        if (pending == null && !processing) return;
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) return;
        FrameLayout root = (FrameLayout) content;

        View containerView = viewfinderContainer(root);
        if (!(containerView instanceof ViewGroup)) {
            log("no camera container for the preview overlay");
            return;
        }
        ViewGroup container = (ViewGroup) containerView;

        // Clear root/container chrome first; keep CONTAINER_PREVIEW_TAG intact so returning from Archive doesn't flash camera.
        removeTagged(root, PREVIEW_TAG);
        removeTagged(container, PREVIEW_TAG);

        int[] cut = cutoutInContainer(container);
        ImageView preview = null;
        if (pending == null) {
            releaseVideoPreview();
            removeTagged(container, CONTAINER_PREVIEW_TAG);
            sActivePreviewVideoSource = null;
            sPreviewView = null;
            sCutoutRect = cut;
        } else {
            ImageView existingPreview = findContainerPreviewImage(container);
            boolean sameBitmap = existingPreview != null
                    && existingPreview.getDrawable() instanceof BitmapDrawable
                    && ((BitmapDrawable) existingPreview.getDrawable()).getBitmap() == pending;
            boolean sameVideo = sPendingBitmap == null
                    && sameBitmap
                    && sPendingVideoSource != null
                    && sPendingVideoSource.equals(sActivePreviewVideoSource)
                    && sPreviewPlayer != null;

            if (sPendingBitmap != null && sameBitmap) {
                releaseVideoPreview();
                removeNonImageContainerTagged(container);
                sActivePreviewVideoSource = null;
                preview = existingPreview;
                if (cut != null) {
                    preview.setScaleType(ImageView.ScaleType.MATRIX);
                    applyFramingMatrix(preview, pending.getWidth(), pending.getHeight(), cut);
                } else {
                    preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }
            } else if (sameVideo) {
                preview = existingPreview;
                try {
                    if (!sPreviewPlayer.isPlaying()) sPreviewPlayer.start();
                } catch (Throwable ignored) {
                }
            } else {
                releaseVideoPreview();
                removeTagged(container, CONTAINER_PREVIEW_TAG);
                sActivePreviewVideoSource = null;

                preview = new ImageView(activity);
                preview.setTag(CONTAINER_PREVIEW_TAG);
                preview.setImageBitmap(pending);
                preview.setBackgroundColor(0xFF000000);
                if (cut != null) {
                    preview.setScaleType(ImageView.ScaleType.MATRIX);
                    applyFramingMatrix(preview, pending.getWidth(), pending.getHeight(), cut);
                } else {
                    preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }

                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                int insertAt = container.getChildCount();
                for (int i = 0; i < container.getChildCount(); i++) {
                    String name = container.getResources().getResourceEntryName(container.getChildAt(i).getId());
                    if ("camera_view".equals(name) || "focus_view".equals(name)) insertAt = i + 1;
                }
                int idx = Math.min(insertAt, container.getChildCount());
                container.addView(preview, idx, params);
                log("preview overlay added to the camera container (behind the cutout)");

                if (sPendingBitmap == null && cut != null && sPendingVideoSource != null) {
                    addLiveVideoPreview(activity, container, idx + 1, cut, sPendingVideoSource);
                    sActivePreviewVideoSource = sPendingVideoSource;
                }
            }
        }
        sOverlayShown = true;

        int[] rootPos = new int[2];
        root.getLocationInWindow(rootPos);
        addCaptureRowClosers(activity, root, container, rootPos);
        addCancelPill(activity, root, container, cut, rootPos);

        // Block the shutter and show preparing indicator while a picked video is preparing/converting.
        if (processing) {
            int blockSize = dp(activity, 92);
            View shutterBlock = new View(activity);
            shutterBlock.setTag(PREVIEW_TAG);
            shutterBlock.setClickable(true);
            shutterBlock.setOnClickListener(v -> { });
            FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(blockSize, blockSize);
            blp.leftMargin = root.getWidth() / 2 - blockSize / 2;
            blp.topMargin = root.getHeight() - dp(activity, 166) - blockSize / 2;
            root.addView(shutterBlock, blp);

            addVideoLoadingPill(activity, root, container, cut, rootPos);
        }

        if (cut != null && sPendingBitmap != null && preview != null) {
            sPreviewView = preview;
            sCutoutRect = cut;
            android.graphics.Rect cont = new android.graphics.Rect();
            if (container.getGlobalVisibleRect(cont)) {
                FrameLayout.LayoutParams touchParams = new FrameLayout.LayoutParams(cut[2], cut[2]);
                touchParams.leftMargin = cont.left - rootPos[0] + cut[0];
                touchParams.topMargin = cont.top - rootPos[1] + cut[1];
                View touch = new View(activity);
                touch.setTag(PREVIEW_TAG);
                attachFramingGestures(touch, preview, cut);
                root.addView(touch, touchParams);
            }
        }
        if (cut == null && (pending != null || processing)) {
            container.post(() -> {
                if (cameraOpen && hasPendingVisual() && cutoutInContainer(container) != null) {
                    showPreviewOverlay();
                }
            });
        }
    }

    private static ImageView findContainerPreviewImage(ViewGroup container) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (CONTAINER_PREVIEW_TAG.equals(child.getTag()) && child instanceof ImageView) {
                return (ImageView) child;
            }
        }
        return null;
    }

    private static void removeNonImageContainerTagged(ViewGroup container) {
        for (int i = container.getChildCount() - 1; i >= 0; i--) {
            View child = container.getChildAt(i);
            if (CONTAINER_PREVIEW_TAG.equals(child.getTag()) && !(child instanceof ImageView)) {
                container.removeViewAt(i);
            }
        }
    }

    private static void addCancelPill(Activity activity, FrameLayout root, ViewGroup container,
                                      int[] cut, int[] rootPos) {
        int size = dp(activity, 42);
        int shutterTop = root.getHeight() - dp(activity, 166) - dp(activity, 46);
        int topMargin = shutterTop - size - dp(activity, 12);
        android.graphics.Rect cont = new android.graphics.Rect();
        if (cut != null && container.getGlobalVisibleRect(cont)) {
            int viewfinderBottom = (cont.top - rootPos[1]) + cut[1] + cut[2];
            int gap = shutterTop - viewfinderBottom;
            int centered = viewfinderBottom + Math.max(dp(activity, 6), (gap - size) / 2);
            topMargin = Math.max(dp(activity, 64), Math.min(shutterTop - size - dp(activity, 6), centered));
        }

        ImageButton cancel = new ImageButton(activity);
        cancel.setTag(PREVIEW_TAG);
        cancel.setContentDescription(extStr("piko_instants_cancel", "Cancel"));
        int cancelIcon = resolveId("piko_instants_cancel_icon", "drawable");
        cancel.setImageResource(cancelIcon != 0 ? cancelIcon : android.R.drawable.ic_menu_close_clear_cancel);
        cancel.setColorFilter(Color.WHITE);
        cancel.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        cancel.setPadding(dp(activity, 11), dp(activity, 11), dp(activity, 11), dp(activity, 11));

        android.graphics.drawable.ShapeDrawable bg = new android.graphics.drawable.ShapeDrawable(
                new android.graphics.drawable.shapes.OvalShape());
        bg.getPaint().setColor(0xFF1E1F22);
        android.graphics.drawable.ShapeDrawable mask = new android.graphics.drawable.ShapeDrawable(
                new android.graphics.drawable.shapes.OvalShape());
        mask.getPaint().setColor(Color.WHITE);
        cancel.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x33FFFFFF), bg, mask));
        cancel.setOnClickListener(v -> clearPendingPick());

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
        lp.gravity = Gravity.CENTER_HORIZONTAL | Gravity.TOP;
        lp.topMargin = topMargin;
        root.addView(cancel, lp);
    }

    private static void addVideoLoadingPill(Activity activity, FrameLayout root, ViewGroup container,
                                            int[] cut, int[] rootPos) {
        // Darken the viewfinder behind IG's squircle cutout while keeping it transparent above.
        View scrim = new View(activity);
        scrim.setTag(PREVIEW_TAG);
        scrim.setBackgroundColor(0x66000000);
        int insertAt = 0;
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (CONTAINER_PREVIEW_TAG.equals(child.getTag())) {
                insertAt = i + 1;
                continue;
            }
            if (child.getId() != View.NO_ID) {
                try {
                    String name = container.getResources().getResourceEntryName(child.getId());
                    if ("camera_view".equals(name) || "focus_view".equals(name)) {
                        insertAt = Math.max(insertAt, i + 1);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        container.addView(scrim, Math.min(insertAt, container.getChildCount()),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout overlay = new LinearLayout(activity);
        overlay.setTag(PREVIEW_TAG);
        overlay.setOrientation(LinearLayout.VERTICAL);
        overlay.setGravity(Gravity.CENTER_HORIZONTAL);

        ProgressBar spinner = new ProgressBar(activity, null, android.R.attr.progressBarStyle);
        spinner.setIndeterminate(true);
        spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        LinearLayout.LayoutParams spinLp = new LinearLayout.LayoutParams(dp(activity, 36), dp(activity, 36));
        overlay.addView(spinner, spinLp);

        TextView label = new TextView(activity);
        label.setText(extStr("piko_instants_video_preparing", "Preparing video…"));
        label.setTextColor(0xE6FFFFFF);
        label.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 12);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        label.setShadowLayer(dp(activity, 3), 0f, dp(activity, 1), 0xAA000000);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        textLp.topMargin = dp(activity, 8);
        overlay.addView(label, textLp);

        overlay.measure(
                View.MeasureSpec.makeMeasureSpec(root.getWidth(), View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(root.getHeight(), View.MeasureSpec.AT_MOST));
        int pw = overlay.getMeasuredWidth();
        int ph = overlay.getMeasuredHeight();

        int centerX = root.getWidth() / 2;
        int centerY = root.getHeight() / 2;
        android.graphics.Rect cont = new android.graphics.Rect();
        if (cut != null && container.getGlobalVisibleRect(cont)) {
            centerX = (cont.left - rootPos[0]) + cut[0] + cut[2] / 2;
            centerY = (cont.top - rootPos[1]) + cut[1] + cut[2] / 2;
        }

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = centerX - pw / 2;
        lp.topMargin = centerY - ph / 2;
        root.addView(overlay, lp);
    }

    private static void addLiveVideoPreview(Activity activity, ViewGroup container, int insertAt,
                                            int[] cut, final File source) {
        try {
            int rotation = (int) parseLong(sPendingVideoRotation);
            boolean rotated = rotation == 90 || rotation == 270;
            int dw = rotated ? sPendingVideoH : sPendingVideoW;
            int dh = rotated ? sPendingVideoW : sPendingVideoH;
            if (dw <= 0 || dh <= 0) return;
            int side = cut[2];

            float min = Math.min(dw, dh);
            float fx = dw / min;
            float fy = dh / min;
            android.graphics.Matrix matrix = new android.graphics.Matrix();
            matrix.setScale(fx, fy);
            matrix.postTranslate(side * (1f - fx) / 2f, side * (1f - fy) / 2f);

            android.view.TextureView texture = new android.view.TextureView(activity);
            texture.setTag(CONTAINER_PREVIEW_TAG);
            texture.setTransform(matrix);
            texture.setSurfaceTextureListener(new android.view.TextureView.SurfaceTextureListener() {
                @Override
                public void onSurfaceTextureAvailable(android.graphics.SurfaceTexture surface, int w, int h) {
                    android.media.MediaPlayer player = null;
                    android.view.Surface playerSurface = null;
                    try {
                        player = new android.media.MediaPlayer();
                        player.setDataSource(source.getAbsolutePath());
                        playerSurface = new android.view.Surface(surface);
                        player.setSurface(playerSurface);
                        player.setLooping(true);
                        player.setVolume(0f, 0f);
                        player.prepare();
                        player.start();
                        sPreviewPlayer = player;
                        sPreviewSurface = playerSurface;
                        player = null;
                        playerSurface = null;
                        log("live video preview started");
                    } catch (Throwable t) {
                        if (player != null) {
                            try {
                                player.release();
                            } catch (Throwable ignored) {
                            }
                        }
                        if (playerSurface != null) playerSurface.release();
                        log("live video preview failed", t);
                    }
                }

                @Override
                public void onSurfaceTextureSizeChanged(android.graphics.SurfaceTexture surface, int w, int h) {
                }

                @Override
                public boolean onSurfaceTextureDestroyed(android.graphics.SurfaceTexture surface) {
                    sActivePreviewVideoSource = null;
                    releaseVideoPreview();
                    return true;
                }

                @Override
                public void onSurfaceTextureUpdated(android.graphics.SurfaceTexture surface) {
                }
            });
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(side, side);
            lp.leftMargin = cut[0];
            lp.topMargin = cut[1];
            container.addView(texture, Math.min(insertAt, container.getChildCount()), lp);
            sPreviewTexture = texture;
        } catch (Throwable t) {
            log("live video preview add failed", t);
        }
    }

    // Pauses the preview player without releasing its surface.
    private static void pauseVideoPreview() {
        android.media.MediaPlayer player = sPreviewPlayer;
        if (player != null) {
            try {
                if (player.isPlaying()) player.pause();
            } catch (Throwable ignored) {
            }
        }
    }

    // Releases the preview player and its surface.
    private static void releaseVideoPreview() {
        android.media.MediaPlayer player = sPreviewPlayer;
        sPreviewPlayer = null;
        if (player != null) {
            try {
                player.stop();
            } catch (Throwable ignored) {
            }
            try {
                player.release();
            } catch (Throwable ignored) {
            }
        }
        android.view.Surface surface = sPreviewSurface;
        sPreviewSurface = null;
        if (surface != null) {
            try {
                surface.release();
            } catch (Throwable ignored) {
            }
        }
        sPreviewTexture = null;
    }

    private static int[] cutoutInContainer(View container) {
        android.graphics.Rect cont = new android.graphics.Rect();
        if (!container.getGlobalVisibleRect(cont) || cont.width() <= 0 || cont.height() <= 0) return null;
        android.graphics.Rect cut = viewfinderRect(container);
        if (cut == null || cut.width() <= 0) return null;
        return new int[]{cut.left - cont.left, cut.top - cont.top, cut.width()};
    }

    private static void applyFramingMatrix(ImageView preview, int bw, int bh, int[] cut) {
        float side = cut[2];
        float k = Math.max(side / bw, side / bh) * sFrameZoom;
        float ox = side * (0.5f + sFramePanX) - k * bw / 2f;
        float oy = side * (0.5f + sFramePanY) - k * bh / 2f;
        ox = Math.max(side - k * bw, Math.min(0f, ox));
        oy = Math.max(side - k * bh, Math.min(0f, oy));
        sFramePanX = (ox + k * bw / 2f) / side - 0.5f;
        sFramePanY = (oy + k * bh / 2f) / side - 0.5f;
        android.graphics.Matrix matrix = new android.graphics.Matrix();
        matrix.setScale(k, k);
        matrix.postTranslate(cut[0] + ox, cut[1] + oy);
        preview.setImageMatrix(matrix);
    }

    private static void resetFraming() {
        sFrameZoom = 1f;
        sFramePanX = 0f;
        sFramePanY = 0f;
        ImageView preview = sPreviewView;
        if (preview != null && preview.getDrawable() != null) {
            android.graphics.drawable.Drawable d = preview.getDrawable();
            int bw = d.getIntrinsicWidth();
            int bh = d.getIntrinsicHeight();
            if (bw > 0 && bh > 0 && sCutoutRect != null) {
                applyFramingMatrix(preview, bw, bh, sCutoutRect);
                log("framing reset");
            }
        }
    }

    private static final float MAX_FRAME_ZOOM = 4f;

    private static void attachFramingGestures(final View touch, final ImageView preview, final int[] cut) {
        final android.view.GestureDetector taps = new android.view.GestureDetector(touch.getContext(),
                new android.view.GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent e) {
                        return true;
                    }

                    @Override
                    public boolean onSingleTapConfirmed(MotionEvent e) {
                        resetFraming();
                        return true;
                    }

                    @Override
                    public boolean onDoubleTap(MotionEvent e) {
                        resetFraming();
                        return true;
                    }
                });
        final android.view.ScaleGestureDetector pinch =
                new android.view.ScaleGestureDetector(touch.getContext(),
                        new android.view.ScaleGestureDetector.SimpleOnScaleGestureListener() {
                            private float lastFocusX = Float.NaN;
                            private float lastFocusY = Float.NaN;

                            @Override
                            public boolean onScaleBegin(android.view.ScaleGestureDetector detector) {
                                lastFocusX = detector.getFocusX();
                                lastFocusY = detector.getFocusY();
                                return true;
                            }

                            @Override
                            public boolean onScale(android.view.ScaleGestureDetector detector) {
                                float side = cut[2];
                                float oldZoom = sFrameZoom;
                                float newZoom = Math.max(1f, Math.min(MAX_FRAME_ZOOM,
                                        oldZoom * detector.getScaleFactor()));

                                float u = detector.getFocusX() / side - 0.5f;
                                float v = detector.getFocusY() / side - 0.5f;
                                if (newZoom != oldZoom) {
                                    float factor = newZoom / oldZoom;
                                    sFramePanX = u * (1f - factor) + factor * sFramePanX;
                                    sFramePanY = v * (1f - factor) + factor * sFramePanY;
                                    sFrameZoom = newZoom;
                                }

                                if (!Float.isNaN(lastFocusX) && !Float.isNaN(lastFocusY)) {
                                    sFramePanX += (detector.getFocusX() - lastFocusX) / side;
                                    sFramePanY += (detector.getFocusY() - lastFocusY) / side;
                                }
                                lastFocusX = detector.getFocusX();
                                lastFocusY = detector.getFocusY();
                                applyFramingToPreview(preview, cut);
                                return true;
                            }
                        });
        touch.setOnTouchListener(new View.OnTouchListener() {
            private float lastX, lastY;
            private boolean dragging;
            private boolean multiTouchUsed;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                pinch.onTouchEvent(event);
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        lastX = event.getX();
                        lastY = event.getY();
                        dragging = true;
                        multiTouchUsed = false;
                        break;
                    case MotionEvent.ACTION_POINTER_DOWN:
                        dragging = false;
                        multiTouchUsed = true;
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (dragging && event.getPointerCount() == 1 && !pinch.isInProgress()) {
                            float x = event.getX();
                            float y = event.getY();
                            sFramePanX += (x - lastX) / cut[2];
                            sFramePanY += (y - lastY) / cut[2];
                            lastX = x;
                            lastY = y;
                            applyFramingToPreview(preview, cut);
                        }
                        break;
                    case MotionEvent.ACTION_POINTER_UP:

                        int keep = event.getActionIndex() == 0 ? 1 : 0;
                        if (event.getPointerCount() > keep) {
                            lastX = event.getX(keep);
                            lastY = event.getY(keep);
                            dragging = true;
                        }
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        dragging = false;
                        break;
                    default:
                        break;
                }
                if (!multiTouchUsed && !pinch.isInProgress()) {
                    taps.onTouchEvent(event);
                }
                return true;
            }
        });
    }

    private static void applyFramingToPreview(ImageView preview, int[] cut) {
        android.graphics.drawable.Drawable d = preview.getDrawable();
        if (d != null) {
            applyFramingMatrix(preview, d.getIntrinsicWidth(), d.getIntrinsicHeight(), cut);
        }
    }

    // Removes root chrome while preserving the container surface across page transitions (e.g. Archive).
    private static void removeRootOverlays() {
        sOverlayShown = false;
        pauseVideoPreview();
        Activity activity = cameraActivity();
        if (activity == null) return;
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) content;
        removeTagged(root, PREVIEW_TAG);
        View container = viewfinderContainer(root);
        if (container instanceof ViewGroup) removeTagged((ViewGroup) container, PREVIEW_TAG);
    }

    private static void removePreviewOverlay() {
        sOverlayShown = false;
        sActivePreviewVideoSource = null;
        releaseVideoPreview();
        Activity activity = cameraActivity();
        if (activity == null) return;
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) content;
        removeTagged(root, PREVIEW_TAG);
        View container = viewfinderContainer(root);
        if (container instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) container;
            removeTagged(vg, PREVIEW_TAG);
            removeTagged(vg, CONTAINER_PREVIEW_TAG);
        }
        sPreviewView = null;
    }

    private static void removeTagged(ViewGroup parent, String tag) {
        for (int i = parent.getChildCount() - 1; i >= 0; i--) {
            View child = parent.getChildAt(i);
            if (tag.equals(child.getTag())) parent.removeViewAt(i);
        }
    }

    private static View findPreviewSurface(View view, int depth) {
        if (depth > 24) return null;
        if (view instanceof android.view.TextureView || view instanceof android.view.SurfaceView) {
            if (view.getWidth() > 0 && view.getHeight() > 0) return view;
        }
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = findPreviewSurface(group.getChildAt(i), depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static Activity getActivity() {
        return activityRef.get();
    }

    public static void onHeaderButtonClicked() {
        log("header button clicked");
        if (!galleryUploadEnabled()) return;
        if (sVideoProcessing) {
            log("picker not opened: video conversion in progress");
            return;
        }
        Activity activity = activityRef.get();
        if (activity == null) {
            log("no activity; picker not opened");
            return;
        }
        try {
            activity.getFragmentManager()
                    .beginTransaction()
                    .add(new InstantsGalleryPicker(), "melo_instants_picker")
                    .commitAllowingStateLoss();
        } catch (Throwable t) {
            log("unable to attach picker fragment", t);
        }
    }

    public static void handlePickedUri(final Context context, final Uri uri) {
        final int session;
        final int attemptId;
        synchronized (InstantsGalleryHelper.class) {
            if (sVideoProcessing) {
                log("pick ignored: video conversion in progress");
                return;
            }
            session = sCameraSession;
            attemptId = ++sAttemptId;
        }
        new Thread(() -> {
            try {
                if (!isCurrentAttempt(session, attemptId)) return;
                String type = context.getContentResolver().getType(uri);
                if (type != null && type.startsWith("video/")) {
                    loadVideo(context, uri, session, attemptId);
                    return;
                }
                Bitmap bitmap = decodeImage(context, uri);
                if (bitmap == null) {
                    log("picked image could not be decoded");
                    return;
                }
                final File[] replacedVideos = new File[2];
                final int acceptedPickId;
                synchronized (InstantsGalleryHelper.class) {
                    if (!isCurrentAttempt(session, attemptId)) {
                        log("stale picked image ignored");
                        return;
                    }
                    replacedVideos[0] = sPendingVideoFile;
                    replacedVideos[1] = sPendingVideoSource;
                    sPendingVideoFile = null;
                    sPendingVideoSource = null;
                    sPendingVideoThumb = null;
                    sPendingFromCamera = false;
                    sPendingBitmap = bitmap;

                    sPickId++;
                    acceptedPickId = sPickId;
                    sArmedSession = session;
                    sArmedPickId = acceptedPickId;
                }
                deletePickedFile(replacedVideos[0]);
                if (replacedVideos[1] != null && !replacedVideos[1].equals(replacedVideos[0])) {
                    deletePickedFile(replacedVideos[1]);
                }
                log("picked image " + bitmap.getWidth() + "x" + bitmap.getHeight());

                MAIN.post(() -> {
                    if (!isAcceptedSelectionActive(session, acceptedPickId)) return;
                    resetFraming();
                    showPreviewOverlay();
                });
            } catch (Throwable t) {
                log("handling picked uri failed", t);
            }
        }, "MeloInstantsPick").start();
    }

    private static boolean isCurrentAttempt(int session, int attemptId) {
        return cameraOpen && sCameraSession == session && sAttemptId == attemptId;
    }

    private static boolean isAcceptedSelectionActive(int session, int pickId) {
        return cameraOpen && sCameraSession == session
                && sPickId == pickId && sArmedSession == session && sArmedPickId == pickId;
    }

    private static final int MAX_IMAGE_SIDE = 1440;

    private static final long MAX_PICK_VIDEO_BYTES = 256L * 1024 * 1024;

    private static long readUriDuration(Context context, Uri uri) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(context, uri);
            return parseLong(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
        } catch (Throwable t) {
            return 0L;
        } finally {
            try {
                retriever.release();
            } catch (Throwable ignored) {
            }
        }
    }

    // Copies, validates and prepares a picked video (transcoding if needed).
    private static void loadVideo(Context context, Uri uri, int session, int attemptId) {
        File out = null;
        boolean committed = false;
        boolean processingStarted = false;
        try {
            if (!isCurrentAttempt(session, attemptId)) {
                log("stale picked video ignored");
                return;
            }
            long maxDuration = maxVideoDurationMs();
            long earlyDuration = readUriDuration(context, uri);
            if (earlyDuration > maxDuration) {
                log("picked video too long: " + earlyDuration + "ms (max " + maxDuration + ")");
                showTooLongToast(context, maxDuration, session, attemptId);
                return;
            }

            synchronized (InstantsGalleryHelper.class) {
                if (!isCurrentAttempt(session, attemptId)) {
                    log("stale picked video ignored");
                    return;
                }
                // Keep any previous accepted selection intact while loading/converting this video.
                sVideoProcessing = true;
                processingStarted = true;
            }
            refreshGalleryButtonState();
            MAIN.post(() -> {
                if (isCurrentAttempt(session, attemptId)) showPreviewOverlay();
            });

            File base = context.getExternalCacheDir() != null
                    ? context.getExternalCacheDir()
                    : context.getCacheDir();
            File dir = new File(base, "instants_gallery");
            if (!dir.exists() && !dir.mkdirs()) {
                log("video cache dir unavailable");
                return;
            }
            out = new File(dir, "picked_" + System.currentTimeMillis() + ".mp4");
            try (java.io.InputStream in = context.getContentResolver().openInputStream(uri);
                 java.io.OutputStream os = new java.io.FileOutputStream(out)) {
                if (in == null) throw new IllegalStateException("no stream for " + uri);
                byte[] buffer = new byte[64 * 1024];
                int read;
                long copied = 0;

                while ((read = in.read(buffer)) != -1) {
                    if (!isCurrentAttempt(session, attemptId)) {
                        log("copy aborted: pick no longer current");
                        return;
                    }
                    copied += read;
                    if (copied > MAX_PICK_VIDEO_BYTES) {
                        log("picked video too large: " + copied + " bytes");
                        showVideoTooLargeToast(context);
                        return;
                    }
                    os.write(buffer, 0, read);
                }
            }
            if (!isCurrentAttempt(session, attemptId)) {
                log("copy aborted: pick no longer current");
                return;
            }

            long durationMs = 0;
            int width = 0;
            int height = 0;
            Bitmap thumb = null;
            MediaMetadataRetriever retriever = new MediaMetadataRetriever();
            try {
                retriever.setDataSource(out.getAbsolutePath());
                durationMs = parseLong(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));

                width = (int) parseLong(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
                height = (int) parseLong(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
                thumb = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                if (thumb == null) {
                    thumb = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST);
                }
            } finally {
                try {
                    retriever.release();
                } catch (Throwable ignored) {
                }
            }

            if (!isCurrentAttempt(session, attemptId)) {
                log("stale picked video ignored");
                return;
            }
            if (durationMs > maxDuration) {
                log("picked video too long: " + durationMs + "ms (max " + maxDuration + ")");
                showTooLongToast(context, maxDuration, session, attemptId);
                return;
            }
            if (thumb == null) {
                log("video frame unavailable; pick rejected");
                showVideoUnusableToast(context);
                return;
            }

            String codec = probeCodec(out);
            boolean needsTranscode = !MediaFormat.MIMETYPE_VIDEO_AVC.equals(codec);
            if (needsTranscode) {
                File converted = new File(dir, "picked_" + System.currentTimeMillis() + "_h264.mp4");
                long rotated = parseLong(readRotation(out));
                boolean ok = InstantsVideoTranscoder.transcode(out, converted, (int) rotated);
                log("transcode " + codec + " -> h264: " + ok);
                if (ok && converted.length() > 0) {
                    deletePickedFile(out);
                    out = converted;

                    String[] transcoded = readSize(out);
                    int newWidth = (int) parseLong(transcoded[0]);
                    int newHeight = (int) parseLong(transcoded[1]);
                    if (newWidth > 0 && newHeight > 0) {
                        width = newWidth;
                        height = newHeight;
                    }
                    codec = "h264-transcoded";
                } else {
                    deletePickedFile(converted);
                    log("video conversion failed; pick ignored");
                    showConvertFailedToast(context, session, attemptId);
                    return;
                }
            }

            final String finalRotation = readRotation(out);
            final File[] staleVideos = new File[2];
            final int acceptedPickId;
            synchronized (InstantsGalleryHelper.class) {
                if (!isCurrentAttempt(session, attemptId)) {
                    log("stale picked video ignored before commit");
                    return;
                }
                staleVideos[0] = sPendingVideoFile;
                staleVideos[1] = sPendingVideoSource;
                sPendingFromCamera = false;
                sPendingBitmap = null;
                sPendingVideoThumb = thumb;
                sPendingVideoRotation = finalRotation;
                sPendingVideoW = width;
                sPendingVideoH = height;
                sPendingVideoFile = out;
                sPendingVideoSource = out;
                sVideoProcessing = false;
                sPickId++;
                acceptedPickId = sPickId;
                sArmedSession = session;
                sArmedPickId = acceptedPickId;
                committed = true;
            }
            refreshGalleryButtonState();
            if (staleVideos[0] != null && !staleVideos[0].equals(out)) deletePickedFile(staleVideos[0]);
            if (staleVideos[1] != null && !staleVideos[1].equals(out)
                    && !staleVideos[1].equals(staleVideos[0])) {
                deletePickedFile(staleVideos[1]);
            }
            MAIN.post(() -> {
                if (!isAcceptedSelectionActive(session, acceptedPickId)) return;
                sActivePreviewVideoSource = null;
                showPreviewOverlay();
            });
            log("picked video " + width + "x" + height + " " + durationMs + "ms"
                    + " " + out.length() + " bytes"
                    + " codec=" + codec);
        } catch (Throwable t) {
            log("video load failed", t);
        } finally {
            if (!committed) {
                deletePickedFile(out);
                boolean cleared = false;
                synchronized (InstantsGalleryHelper.class) {
                    if (processingStarted && isCurrentAttempt(session, attemptId)) {
                        sVideoProcessing = false;
                        cleared = true;
                    }
                }
                if (cleared) {
                    refreshGalleryButtonState();
                    MAIN.post(() -> {
                        if (!isCurrentAttempt(session, attemptId)) return;
                        if (hasPendingVisual()) {
                            showPreviewOverlay();
                        } else {
                            removePreviewOverlay();
                        }
                    });
                }
            }
        }
    }

    private static void showVideoTooLargeToast(final Context context) {
        showToastFor(context, "piko_instants_video_too_large",
                "This video is too large to upload as an Instant. Pick another video.");
    }

    private static void showVideoUnusableToast(final Context context) {
        showToastFor(context, "piko_instants_video_unusable",
                "Couldn't read this video. Pick another video.");
    }

    private static void showToastFor(final Context context, final String stringName,
                                     final String fallback) {
        MAIN.post(() -> {
            try {
                String message = extStr(stringName, fallback);
                android.widget.Toast.makeText(context.getApplicationContext(), message,
                        android.widget.Toast.LENGTH_LONG).show();
            } catch (Throwable t) {
                log("toast failed", t);
            }
        });
    }

    private static void showConvertFailedToast(final Context context, final int session,
                                               final int attemptId) {
        MAIN.post(() -> {
            if (!isCurrentAttempt(session, attemptId)) return;
            try {
                String message = extStr("piko_instants_video_convert_failed",
                        "Couldn't convert this video to a supported format. Pick another video.");
                android.widget.Toast.makeText(context.getApplicationContext(), message,
                        android.widget.Toast.LENGTH_LONG).show();
            } catch (Throwable t) {
                log("convert-failed toast failed", t);
            }
        });
    }

    private static void showTooLongToast(final Context context, final long limitMs,
                                         final int session, final int attemptId) {
        final String limit = limitMs % 1000 == 0
                ? String.valueOf(limitMs / 1000)
                : String.format(java.util.Locale.US, "%.1f", limitMs / 1000.0);
        MAIN.post(() -> {
            if (!isCurrentAttempt(session, attemptId)) return;
            try {
                String message = extStrFmt("piko_instants_video_too_long",
                        "Video is longer than the " + limit
                                + " second Instants limit. Your previous selection was kept.",
                        limit);
                android.widget.Toast.makeText(context.getApplicationContext(), message,
                        android.widget.Toast.LENGTH_LONG).show();
            } catch (Throwable t) {
                log("too-long toast failed", t);
            }
        });
    }

    private static long maxVideoDurationMs() {
        try {
            Context context = appContext();
            if (context != null
                    && app.morphe.extension.crimera.sharedPreference.SharedPref.getBooleanPref(
                            app.morphe.extension.instagram.settings.Settings.INSTANTS_ALLOW_LONG_VIDEOS)
                    && app.morphe.extension.instagram.settings.preference.Helper
                            .isInstantsLongAcknowledged(context)) {
                return MAX_VIDEO_DURATION_LONG_MS;
            }
        } catch (Throwable ignored) {
        }
        return MAX_VIDEO_DURATION_MS;
    }

    private static String readRotation(File file) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(file.getAbsolutePath());
            return retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
        } catch (Throwable t) {
            return null;
        } finally {
            try {
                retriever.release();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String[] readSize(File file) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(file.getAbsolutePath());
            return new String[]{
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH),
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT),
            };
        } catch (Throwable t) {
            return new String[]{null, null};
        } finally {
            try {
                retriever.release();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String probeCodec(File file) {
        MediaExtractor extractor = new MediaExtractor();
        try {
            extractor.setDataSource(file.getAbsolutePath());
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat format = extractor.getTrackFormat(i);
                String mime = format.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("video/")) return mime;
            }
        } catch (Throwable ignored) {
        } finally {
            try {
                extractor.release();
            } catch (Throwable ignored) {
            }
        }
        return "unknown";
    }

    private static long parseLong(String value) {
        try {
            return value != null ? Long.parseLong(value) : 0L;
        } catch (Throwable t) {
            return 0L;
        }
    }

    public static synchronized File substituteVideo(File recording, int reportedA, int reportedB) {
        sVideoSizeApplied = false;
        if (!galleryUploadEnabled() || sVideoProcessing) return recording;
        if (sArmedSession != sCameraSession || sArmedPickId != sPickId || !cameraOpen) {
            log("ignoring cleared or stale video pick");
            return recording;
        }
        File replacement = sPendingVideoFile;
        if (replacement == null || !replacement.exists()) return recording;

        int[] recorded = storedSize(recording);
        if (recorded != null && recorded[0] > 0 && recorded[1] > 0) {
            if (reportedA == recorded[0] && reportedB == recorded[1]) {
                sVideoSizeA = sPendingVideoW;
                sVideoSizeB = sPendingVideoH;
                sVideoSizeApplied = true;
            } else if (reportedA == recorded[1] && reportedB == recorded[0]) {
                sVideoSizeA = sPendingVideoH;
                sVideoSizeB = sPendingVideoW;
                sVideoSizeApplied = true;
            }
        }
        log("video replaced; recording=" + (recorded != null ? recorded[0] + "x" + recorded[1] : "?")
                + " reported=" + reportedA + "x" + reportedB
                + (sVideoSizeApplied ? " -> " + sVideoSizeA + "x" + sVideoSizeB : " kept"));

        sPickId++;
        sAttemptId++;
        sPendingVideoFile = null;
        sPendingVideoThumb = null;
        sPendingVideoSource = null;
        sArmedSession = -1;
        sArmedPickId = -1;
        MAIN.post(InstantsGalleryHelper::removePreviewOverlay);
        return replacement;
    }

    private static int[] storedSize(File video) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(video.getAbsolutePath());
            int w = (int) parseLong(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
            int h = (int) parseLong(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
            return new int[]{w, h};
        } catch (Throwable t) {
            return null;
        } finally {
            try {
                retriever.release();
            } catch (Throwable ignored) {
            }
        }
    }

    public static synchronized int videoSizeA(int original) {
        return sVideoSizeApplied ? sVideoSizeA : original;
    }

    public static synchronized int videoSizeB(int original) {
        return sVideoSizeApplied ? sVideoSizeB : original;
    }

    private static Bitmap decodeImage(Context context, Uri uri) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (java.io.InputStream in = context.getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }
            int sample = 1;
            int largest = Math.max(bounds.outWidth, bounds.outHeight);
            while (largest / sample > MAX_IMAGE_SIDE) sample *= 2;

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            Bitmap bitmap;
            try (java.io.InputStream in = context.getContentResolver().openInputStream(uri)) {
                bitmap = BitmapFactory.decodeStream(in, null, options);
            }
            return bitmap != null ? applyExifOrientation(context, uri, bitmap) : null;
        } catch (Throwable t) {
            log("decodeImage failed", t);
            return null;
        }
    }

    private static Bitmap applyExifOrientation(Context context, Uri uri, Bitmap bitmap) {
        try {
            android.media.ExifInterface exif;
            try (java.io.InputStream in = context.getContentResolver().openInputStream(uri)) {
                exif = new android.media.ExifInterface(in);
            }
            int orientation = exif.getAttributeInt(
                    android.media.ExifInterface.TAG_ORIENTATION,
                    android.media.ExifInterface.ORIENTATION_NORMAL);
            android.graphics.Matrix matrix = new android.graphics.Matrix();
            switch (orientation) {
                case android.media.ExifInterface.ORIENTATION_ROTATE_90: matrix.postRotate(90); break;
                case android.media.ExifInterface.ORIENTATION_ROTATE_180: matrix.postRotate(180); break;
                case android.media.ExifInterface.ORIENTATION_ROTATE_270: matrix.postRotate(270); break;
                case android.media.ExifInterface.ORIENTATION_FLIP_HORIZONTAL: matrix.postScale(-1, 1); break;
                case android.media.ExifInterface.ORIENTATION_FLIP_VERTICAL: matrix.postScale(1, -1); break;
                case android.media.ExifInterface.ORIENTATION_TRANSPOSE:
                    matrix.postRotate(90);
                    matrix.postScale(-1, 1);
                    break;
                case android.media.ExifInterface.ORIENTATION_TRANSVERSE:
                    matrix.postRotate(-90);
                    matrix.postScale(-1, 1);
                    break;
                default: return bitmap;
            }
            Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            if (rotated != bitmap) bitmap.recycle();
            return rotated;
        } catch (Throwable t) {
            return bitmap;
        }
    }

    public static void logPublic(String message) {
        log(message);
    }

    public static synchronized Bitmap processCaptured(Bitmap original) {
        if ((sPendingVideoFile != null && galleryUploadEnabled()
                && sArmedSession == sCameraSession && sArmedPickId == sPickId && cameraOpen)
                || sVideoProcessing) {
            log("ignoring camera photo while video is pending/processing");
            return null;
        }
        if (sPendingBitmap != null
                && sArmedSession == sCameraSession && sArmedPickId == sPickId && cameraOpen
                && (galleryUploadEnabled() || sPendingFromCamera)) {
            return substituteCaptured(original);
        }
        if (confirmBeforeSendEnabled() && cameraOpen && original != null && !original.isRecycled()) {
            sPendingFromCamera = true;
            sPendingBitmap = original;
            sPendingVideoThumb = null;
            sPendingVideoFile = null;
            sPendingVideoSource = null;
            sActivePreviewVideoSource = null;
            sFrameZoom = 1f;
            sFramePanX = 0f;
            sFramePanY = 0f;
            sPickId++;
            sArmedSession = sCameraSession;
            sArmedPickId = sPickId;
            log("camera photo held for confirmation");
            MAIN.post(InstantsGalleryHelper::showPreviewOverlay);
            return null;
        }
        return substituteCaptured(original);
    }

    public static synchronized Bitmap substituteCaptured(Bitmap original) {
        if ((!galleryUploadEnabled() && !sPendingFromCamera) || sVideoProcessing) return original;
        if (sArmedSession != sCameraSession || sArmedPickId != sPickId || !cameraOpen) {
            log("ignoring cleared or stale photo pick");
            return original;
        }
        Bitmap source = sPendingBitmap;
        if (source == null || source.isRecycled()) return original;
        // Never publish an uncropped gallery/held image.
        Bitmap result = cropToFraming(source);
        sPickId++;
        sAttemptId++;
        sPendingFromCamera = false;
        sPendingBitmap = null;
        sPendingVideoThumb = null;
        sPendingVideoFile = null;
        sPendingVideoSource = null;
        sActivePreviewVideoSource = null;
        sArmedSession = -1;
        sArmedPickId = -1;
        MAIN.post(InstantsGalleryHelper::removePreviewOverlay);
        if (result == null) {

            log("framing crop failed; using the camera image");
            return original;
        }
        log("photo substituted " + result.getWidth() + "x" + result.getHeight()
                + " zoom=" + sFrameZoom);
        return result;
    }

    private static Bitmap cropToFraming(Bitmap source) {
        try {
            int bw = source.getWidth();
            int bh = source.getHeight();
            float k = Math.max(1f / bw, 1f / bh) * sFrameZoom;
            float ox = (0.5f + sFramePanX) - k * bw / 2f;
            float oy = (0.5f + sFramePanY) - k * bh / 2f;
            ox = Math.max(1f - k * bw, Math.min(0f, ox));
            oy = Math.max(1f - k * bh, Math.min(0f, oy));
            int x0 = Math.max(0, Math.round(-ox / k));
            int y0 = Math.max(0, Math.round(-oy / k));
            int x1 = Math.min(bw, Math.round((1f - ox) / k));
            int y1 = Math.min(bh, Math.round((1f - oy) / k));
            int side = Math.min(x1 - x0, y1 - y0);
            if (side <= 0) return null;
            int cx = x0 + (x1 - x0 - side) / 2;
            int cy = y0 + (y1 - y0 - side) / 2;
            Bitmap cropped = Bitmap.createBitmap(source, cx, cy, side, side);
            if (cropped == source) {
                cropped = source.copy(Bitmap.Config.ARGB_8888, true);
            } else {
                Bitmap mutable = cropped.copy(Bitmap.Config.ARGB_8888, true);
                cropped.recycle();
                cropped = mutable;
            }
            return cropped;
        } catch (Throwable t) {
            log("crop failed", t);
            return null;
        }
    }

    public static int animId(String name) {
        return resolveId(name, "anim");
    }

    private static int resolveId(String name, String type) {
        try {
            Context context = appContext();
            if (context == null) return 0;
            int id = context.getResources().getIdentifier(name, type, context.getPackageName());
            if (id == 0) log("resource not found: " + type + "/" + name);
            return id;
        } catch (Throwable t) {
            log("resolveId failed for " + name, t);
            return 0;
        }
    }

    private static Context appContext() {
        Activity activity = activityRef.get();
        return activity != null ? activity.getApplicationContext() : null;
    }

    private static void log(String message) {
        Log.i(TAG, message);
    }

    private static void log(String message, Throwable t) {
        Log.w(TAG, message, t);
    }
}
