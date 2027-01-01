/*
 * Copyright (C) 2026 anddea
 * https://github.com/anddea/revanced-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-11-20
 * Modified by lavinhoque33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import android.app.Activity;
import android.graphics.Rect;
import android.os.Build;
import android.view.DisplayCutout;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import app.morphe.extension.shared.settings.preference.SeekBarPreference;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;
import kotlin.Unit;

/**
 * Maps the playing video onto the full display with a compositor transform.
 * <p>
 * YouTube's watch player ({@code PlayerView}) is a 16:9 {@code ViewGroup}. The native
 * renderer letterboxes inside the surface when that view is already fullscreen, so
 * resizing the surface cannot stretch. Scale/translate the content rectangle onto the
 * current window instead.
 * <p>
 * Stretch fills the screen for any source aspect ratio by distorting.
 * Zoom covers the screen uniformly (crops). Default leaves YouTube letterboxing.
 * Custom grows the letterboxed video toward the screen by its own share of the gap on each axis,
 * or fills a centered 16:10 or 3:2 area. It never crops, because the whole video is mapped onto
 * a rectangle that stays inside the window and its display cutout.
 */
@SuppressWarnings("unused")
public class FullscreenVideoScalePatch {

    public enum VideoScaleMode {
        DEFAULT("revanced_fullscreen_video_scale_fit"),
        STRETCH("revanced_fullscreen_video_scale_stretch"),
        ZOOM("revanced_fullscreen_video_scale_zoom"),
        CUSTOM("revanced_fullscreen_video_scale_custom");

        public final String iconBaseName;

        VideoScaleMode(String iconBaseName) {
            this.iconBaseName = iconBaseName;
        }
    }

    /**
     * What {@link VideoScaleMode#CUSTOM} fills. It is kept apart from the mode, so choosing another
     * mode with the player button does not forget it.
     */
    public enum CustomScaleTarget {
        /** The width and height percentages. */
        PERCENT(0f),
        RATIO_16_10(VideoScaleGeometry.RATIO_16_10),
        RATIO_3_2(VideoScaleGeometry.RATIO_3_2);

        /** Landscape width to height of the area a preset fills, or 0 for {@link #PERCENT}. */
        final float landscapeRatio;

        CustomScaleTarget(float landscapeRatio) {
            this.landscapeRatio = landscapeRatio;
        }
    }

    /**
     * Where the video sits in the free space above and below it. Center is where the app draws it, so it
     * changes nothing. Only Fit and Custom leave such space, Stretch and Zoom fill the window.
     */
    public enum VideoVerticalAlignment {
        TOP("revanced_fullscreen_video_alignment_top", -1),
        CENTER("revanced_fullscreen_video_alignment_center", 0),
        BOTTOM("revanced_fullscreen_video_alignment_bottom", 1);

        public final String iconBaseName;

        /** -1 moves the video up, 1 moves it down and 0 leaves it where it is. */
        final int direction;

        VideoVerticalAlignment(String iconBaseName, int direction) {
            this.iconBaseName = iconBaseName;
            this.direction = direction;
        }
    }

    /**
     * Matches YouTube's hardcoded PlayerView aspect ({@code 1.777f}).
     */
    private static final float DEFAULT_VIDEO_ASPECT = 16f / 9f;

    private static final int MAX_CLIP_DEPTH = 16;
    private static final float[] rootPoint = new float[2];

    // Reused for every drawn frame of Custom, only the main thread uses them.
    private static final VideoScaleGeometry.Region usableRegion = new VideoScaleGeometry.Region();
    private static final VideoScaleGeometry.Region pictureRegion = new VideoScaleGeometry.Region();

    // Reused for every drawn frame of the alignment, only the main thread uses them.
    private static final VideoScaleGeometry.Region nativeBounds = new VideoScaleGeometry.Region();
    private static final Rect surfaceBounds = new Rect();

    // Scale x, scale y, translation x and translation y that the app gave the player, without the ones of the owner.
    private static final float[] nativeTransform = new float[4];

    // Free space that the alignment must be able to use, or else it has nothing to show.
    private static final float MIN_ALIGNMENT_SPACE_DIP = 8f;

    private static final View.OnLayoutChangeListener overlayLayoutListener =
            (v, l, t, r, b, ol, ot, or, ob) -> applyScale();

    private static volatile WeakReference<View> overlayRef = new WeakReference<>(null);
    private static volatile WeakReference<View> playerViewRef = new WeakReference<>(null);
    private static volatile float videoAspectRatio = DEFAULT_VIDEO_ASPECT;

    // Only the main thread changes the owner or the views it owns.
    @Nullable
    private static volatile ScaleOwner activeScale;

    static {
        PlayerType.getOnChange().addObserver((PlayerType type) -> {
            applyScale();
            return Unit.INSTANCE;
        });
    }

    /**
     * Injection point. Called with {@code YouTubePlayerOverlaysLayout}.
     */
    public static void attachPlayerOverlay(View overlay) {
        try {
            if (overlay == null) {
                return;
            }
            View previous = overlayRef.get();
            if (previous != overlay) {
                overlayRef = new WeakReference<>(overlay);
                if (previous != null) {
                    previous.removeOnLayoutChangeListener(overlayLayoutListener);
                }
                overlay.addOnLayoutChangeListener(overlayLayoutListener);
            }
            applyScale();
        } catch (Exception ex) {
            Logger.printException(() -> "attachPlayerOverlay failure", ex);
        }
    }

    /**
     * Injection point. Called at the end of {@code YouTubePlayerViewNotForReflection}
     * / 16:9 {@code PlayerView} {@code onLayout}.
     */
    public static void onPlayerViewLayout(View playerView) {
        try {
            if (playerView == null) {
                return;
            }
            if (playerViewRef.get() != playerView) {
                playerViewRef = new WeakReference<>(playerView);
            }
            applyScale();
        } catch (Exception ex) {
            Logger.printException(() -> "onPlayerViewLayout failure", ex);
        }
    }

    /**
     * Records the encoded video size so Stretch/Zoom can map non-16:9 content.
     */
    public static void setVideoSize(int width, int height) {
        if (width > 0 && height > 0) {
            videoAspectRatio = width / (float) height;
        }
    }

    public static void applyScale() {
        if (activeScale == null && isUntouched(getActiveMode())) {
            return;
        }
        Utils.runOnMainThreadNowOrLater(FullscreenVideoScalePatch::applyScaleOnMainThread);
    }

    private static void applyScaleOnMainThread() {
        try {
            VideoScaleMode mode = getActiveMode();
            if (isUntouched(mode)) {
                releaseScale();
                return;
            }

            updateScale(resolvePlayerView(), mode);
        } catch (Exception ex) {
            releaseScale();
            Logger.printException(() -> "applyScale failure", ex);
        }
    }

    private static void updateScale(@Nullable View target, VideoScaleMode mode) {
        if (isUntouched(mode) || target == null || !target.isAttachedToWindow()) {
            releaseScale();
            return;
        }

        ScaleOwner owner = activeScale;
        ViewTreeObserver observer = target.getViewTreeObserver();
        if (owner != null && (owner.targetRef.get() != target || owner.observerRef.get() != observer)) {
            releaseScale();
        }

        View root = target.getRootView();
        int displayW = root.getWidth();
        int displayH = root.getHeight();
        int viewW = target.getWidth();
        int viewH = target.getHeight();
        if (!observer.isAlive() || displayW <= 0 || displayH <= 0 || viewW <= 0 || viewH <= 0) {
            releaseScale();
            return;
        }

        mapContentToDisplay(target, observer, root, displayW, displayH, viewW, viewH, mode);
    }

    /**
     * Scale {@code view} so the letterboxed video content fills the area the mode picks: the window for
     * Stretch and Zoom, or the picture of Custom, which stays inside the window and its display cutout.
     * Fit keeps the scale of the app and only moves the picture into the free space for the alignment.
     * Does not change layout bounds (that would make the native player letterbox again).
     */
    private static void mapContentToDisplay(View view, ViewTreeObserver observer, View root,
                                            int displayW, int displayH, int viewW, int viewH,
                                            VideoScaleMode mode) {
        final View surface = findDirectVideoSurface(view);
        final float videoAR = getVideoAspectRatio(view, surface, viewW, viewH);
        if (mode == VideoScaleMode.DEFAULT) {
            alignFitPicture(view, observer, root, displayW, displayH, viewW, viewH, surface, videoAR);
            return;
        }

        final float viewAR = viewW / (float) viewH;

        float contentW;
        float contentH;
        if (videoAR >= viewAR) {
            contentW = viewW;
            contentH = viewW / videoAR;
        } else {
            contentH = viewH;
            contentW = viewH * videoAR;
        }
        if (contentW < 1f || contentH < 1f) {
            releaseScale();
            return;
        }

        final float contentLeft = (viewW - contentW) / 2f;
        final float contentTop = (viewH - contentH) / 2f;

        getUnscaledRootLocation(view, root);

        final ScaleOwner owner = obtainOwner(view, observer);
        owner.disableClipping(view);

        final float scaleX = displayW / contentW;
        final float scaleY = displayH / contentH;
        if (mode == VideoScaleMode.ZOOM) {
            final float scale = Math.max(scaleX, scaleY);
            owner.applyTransform(view, scale, scale, contentLeft + contentW / 2f, contentTop + contentH / 2f,
                    displayW / 2f, displayH / 2f);
        } else if (mode == VideoScaleMode.CUSTOM) {
            final VideoScaleGeometry.Region picture = resolveCustomPicture(root, displayW, displayH, videoAR);
            picture.offsetVertically(VideoScaleGeometry.verticalShift(
                    usableRegion, displayH, picture, getActiveAlignmentDirection(mode)));
            owner.applyTransform(view, picture.width() / contentW, picture.height() / contentH,
                    contentLeft, contentTop, picture.left, picture.top);
        } else {
            owner.applyTransform(view, scaleX, scaleY, contentLeft, contentTop, 0f, 0f);
        }
    }

    /**
     * Scale the player itself: some devices ignore a transform on the SurfaceView alone.
     */
    private static ScaleOwner obtainOwner(View view, ViewTreeObserver observer) {
        ScaleOwner owner = activeScale;
        if (owner == null) {
            owner = new ScaleOwner(view, observer);
            activeScale = owner;
            view.addOnAttachStateChangeListener(owner);
            observer.addOnPreDrawListener(owner);
        }
        return owner;
    }

    /**
     * Fit keeps the picture the app laid out, pinch zoom included. The scale and the translation of the app
     * stay as they are and only the vertical shift is added, so no other owner of the transform is needed.
     * A picture that has nowhere to go is left to the app, which also keeps the clipping of its parents.
     */
    private static void alignFitPicture(View view, ViewTreeObserver observer, View root,
                                        int displayW, int displayH, int viewW, int viewH,
                                        @Nullable View surface, float videoAR) {
        resolveUnalignedPicture(view, root, displayW, displayH, viewW, viewH, surface, videoAR,
                VideoScaleMode.DEFAULT, activeScale);
        if (pictureRegion.width() < 1f || pictureRegion.height() < 1f) {
            releaseScale();
            return;
        }

        final float shift = VideoScaleGeometry.verticalShift(usableRegion, displayH, pictureRegion,
                getActiveAlignmentDirection(VideoScaleMode.DEFAULT));
        if (shift == 0f) {
            releaseScale();
            return;
        }

        final ScaleOwner owner = obtainOwner(view, observer);
        owner.disableClipping(view);
        owner.write(view, nativeTransform[0], nativeTransform[1], nativeTransform[2], nativeTransform[3] + shift);
    }

    /**
     * Fills {@link #pictureRegion} with the picture before the alignment, in the pixels of the root view,
     * and {@link #usableRegion} with the room the picture may use.
     */
    private static void resolveUnalignedPicture(View view, View root, int displayW, int displayH,
                                                int viewW, int viewH, @Nullable View surface, float videoAR,
                                                VideoScaleMode mode, @Nullable ScaleOwner owner) {
        if (mode == VideoScaleMode.CUSTOM) {
            resolveCustomPicture(root, displayW, displayH, videoAR);
            return;
        }

        resolveUsableRegion(root, displayW, displayH);
        getUnscaledRootLocation(view, root);
        readNativeTransform(view, owner);
        resolveNativePicture(view, surface, videoAR, viewW, viewH);
    }

    /**
     * Where the app shows the picture: the video fitted into the area it gave the video surface, which
     * pinch zoom resizes, moved by the transform it gave the player.
     */
    private static void resolveNativePicture(View view, @Nullable View surface, float videoAR,
                                             int viewW, int viewH) {
        nativeBounds.set(0f, 0f, viewW, viewH);
        if (surface != null && isDescendantOf(view, surface) && surface.getWidth() > 0 && surface.getHeight() > 0) {
            surfaceBounds.set(0, 0, surface.getWidth(), surface.getHeight());
            ((ViewGroup) view).offsetDescendantRectToMyCoords(surface, surfaceBounds);
            nativeBounds.set(surfaceBounds.left, surfaceBounds.top, surfaceBounds.right, surfaceBounds.bottom);
        }
        VideoScaleGeometry.fit(nativeBounds, videoAR, pictureRegion);

        final float pivotX = view.getPivotX();
        final float pivotY = view.getPivotY();
        pictureRegion.set(
                toRoot(rootPoint[0], pivotX, pictureRegion.left, nativeTransform[0], nativeTransform[2]),
                toRoot(rootPoint[1], pivotY, pictureRegion.top, nativeTransform[1], nativeTransform[3]),
                toRoot(rootPoint[0], pivotX, pictureRegion.right, nativeTransform[0], nativeTransform[2]),
                toRoot(rootPoint[1], pivotY, pictureRegion.bottom, nativeTransform[1], nativeTransform[3]));
    }

    private static float toRoot(float origin, float pivot, float coordinate, float scale, float translation) {
        return origin + pivot + (coordinate - pivot) * scale + translation;
    }

    private static void readNativeTransform(View view, @Nullable ScaleOwner owner) {
        if (owner != null) {
            owner.readNativeTransform(view, nativeTransform);
            return;
        }

        nativeTransform[0] = view.getScaleX();
        nativeTransform[1] = view.getScaleY();
        nativeTransform[2] = view.getTranslationX();
        nativeTransform[3] = view.getTranslationY();
    }

    private static boolean isDescendantOf(View ancestor, View view) {
        if (!(ancestor instanceof ViewGroup)) {
            return false;
        }

        for (ViewParent parent = view.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == ancestor) {
                return true;
            }
        }
        return false;
    }

    /**
     * Where the whole video goes for {@link VideoScaleMode#CUSTOM}. The rectangle is inside the window
     * and its display cutout, and the video is mapped onto all of it, so nothing is cropped.
     */
    private static VideoScaleGeometry.Region resolveCustomPicture(View root, int displayW, int displayH,
                                                                  float videoAspect) {
        resolveUsableRegion(root, displayW, displayH);

        final CustomScaleTarget target = Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.get();
        if (target == CustomScaleTarget.PERCENT) {
            VideoScaleGeometry.custom(usableRegion, videoAspect,
                    SeekBarPreference.clampToRange(Settings.FULLSCREEN_VIDEO_SCALE_WIDTH),
                    SeekBarPreference.clampToRange(Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT),
                    pictureRegion);
        } else {
            VideoScaleGeometry.ratio(usableRegion, videoAspect, target.landscapeRatio, pictureRegion);
        }
        return pictureRegion;
    }

    /**
     * The system bars are hidden in fullscreen, so only the display cutout takes room from the window.
     */
    private static void resolveUsableRegion(View root, int displayW, int displayH) {
        int left = 0;
        int top = 0;
        int right = 0;
        int bottom = 0;

        final DisplayCutout cutout = getDisplayCutout(root);
        if (cutout != null) {
            left = cutout.getSafeInsetLeft();
            top = cutout.getSafeInsetTop();
            right = cutout.getSafeInsetRight();
            bottom = cutout.getSafeInsetBottom();
        }

        VideoScaleGeometry.usableRegion(displayW, displayH, left, top, right, bottom, usableRegion);
    }

    @Nullable
    private static DisplayCutout getDisplayCutout(View root) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return null;
        }

        final WindowInsets insets = root.getRootWindowInsets();
        return insets == null ? null : insets.getDisplayCutout();
    }

    /**
     * @return If Custom shows something other than Fit, so it is worth a step of the player button.
     */
    public static boolean isCustomScaleConfigured() {
        return Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.get() != CustomScaleTarget.PERCENT
                || SeekBarPreference.clampToRange(Settings.FULLSCREEN_VIDEO_SCALE_WIDTH) > 0
                || SeekBarPreference.clampToRange(Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT) > 0;
    }

    /**
     * @return A number that changes with every setting that moves or resizes the picture of Custom.
     */
    static int customScaleKey() {
        final int percentRange = VideoScaleGeometry.MAX_PERCENT + 1;
        final int target = Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.get().ordinal();
        final int width = SeekBarPreference.clampToRange(Settings.FULLSCREEN_VIDEO_SCALE_WIDTH);
        final int height = SeekBarPreference.clampToRange(Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT);

        return (target * percentRange + width) * percentRange + height;
    }

    /**
     * Must be called on the main thread.
     *
     * @return If the video leaves free space above and below it that the alignment can move it in. It is
     * worked out from where the app draws the video, so the alignment that is set does not change it.
     */
    public static boolean hasVerticalAlignmentSpace() {
        try {
            final VideoScaleMode mode = Settings.FULLSCREEN_VIDEO_SCALE.get();
            final View view = supportsAlignment(mode) ? resolvePlayerView() : null;
            if (view == null || !view.isAttachedToWindow()) {
                return false;
            }

            final View root = view.getRootView();
            final int displayW = root.getWidth();
            final int displayH = root.getHeight();
            final int viewW = view.getWidth();
            final int viewH = view.getHeight();
            if (displayW <= 0 || displayH <= 0 || viewW <= 0 || viewH <= 0) {
                return false;
            }

            final View surface = findDirectVideoSurface(view);
            final float videoAR = getVideoAspectRatio(view, surface, viewW, viewH);
            final ScaleOwner owner = activeScale;
            resolveUnalignedPicture(view, root, displayW, displayH, viewW, viewH, surface, videoAR, mode,
                    owner != null && owner.targetRef.get() == view ? owner : null);

            final float up = -VideoScaleGeometry.verticalShift(usableRegion, displayH, pictureRegion,
                    VideoVerticalAlignment.TOP.direction);
            final float down = VideoScaleGeometry.verticalShift(usableRegion, displayH, pictureRegion,
                    VideoVerticalAlignment.BOTTOM.direction);
            return Math.max(up, down) > Utils.dipToPixels(MIN_ALIGNMENT_SPACE_DIP);
        } catch (Exception ex) {
            Logger.printException(() -> "hasVerticalAlignmentSpace failure", ex);
            return false;
        }
    }

    static float previewVideoAspect() {
        final View view = playerViewRef.get();
        if (view != null && view.isAttachedToWindow() && view.getWidth() > 0 && view.getHeight() > 0) {
            return getVideoAspectRatio(view, findDirectVideoSurface(view), view.getWidth(), view.getHeight());
        }
        return recordedAspect();
    }

    private static float getVideoAspectRatio(View view, @Nullable View surface, int viewW, int viewH) {
        if (surface != null && surface != view && surface.getWidth() > 8 && surface.getHeight() > 8) {
            float childAR = surface.getWidth() / (float) surface.getHeight();
            float parentAR = viewW / (float) viewH;
            if (Math.abs(childAR - parentAR) > 0.02f) {
                return childAR;
            }
        }
        return recordedAspect();
    }

    private static float recordedAspect() {
        float recorded = videoAspectRatio;
        if (recorded > 0.15f && recorded < 8f) {
            return recorded;
        }
        return DEFAULT_VIDEO_ASPECT;
    }

    /**
     * Maps the player's layout origin into the root viewport, excluding both views' own transforms.
     */
    private static void getUnscaledRootLocation(View view, View root) {
        if (view == root) {
            rootPoint[0] = 0f;
            rootPoint[1] = 0f;
            return;
        }

        rootPoint[0] = view.getLeft();
        rootPoint[1] = view.getTop();
        for (View current = view; current.getParent() instanceof View parent; current = parent) {
            rootPoint[0] -= parent.getScrollX();
            rootPoint[1] -= parent.getScrollY();
            if (parent == root) {
                return;
            }
            parent.getMatrix().mapPoints(rootPoint);
            rootPoint[0] += parent.getLeft();
            rootPoint[1] += parent.getTop();
        }
    }

    private static void releaseScale() {
        ScaleOwner owner = activeScale;
        if (owner != null) {
            activeScale = null;
            owner.release();
        }
    }

    /**
     * Stretch, Zoom and Custom map the player onto the window, which is only valid in
     * true fullscreen.
     * <p>
     * Landscape {@link PlayerType#WATCH_WHILE_MAXIMIZED} is the tablet / foldable
     * inner-screen watch page (player in a pane), not fullscreen. Phone landscape
     * already reports {@link PlayerType#WATCH_WHILE_FULLSCREEN}.
     * <p>
     * {@link PlayerType#WATCH_WHILE_SLIDING_MAXIMIZED_FULLSCREEN} is used for both
     * enter and exit. Scaling during it would keep the full-window transform while
     * the player is already shrinking back into the watch page.
     *
     * @see <a href="https://github.com/MorpheApp/morphe-patches/issues/2652">#2652</a>
     */
    private static VideoScaleMode getActiveMode() {
        return isFullscreen() ? Settings.FULLSCREEN_VIDEO_SCALE.get() : VideoScaleMode.DEFAULT;
    }

    private static boolean isFullscreen() {
        return PlayerType.getCurrent() == PlayerType.WATCH_WHILE_FULLSCREEN;
    }

    /**
     * Stretch and Zoom fill the window, so they leave no free space for the alignment. This is the same
     * choice as the availability of the alignment setting.
     */
    private static boolean supportsAlignment(VideoScaleMode mode) {
        return mode == VideoScaleMode.DEFAULT || mode == VideoScaleMode.CUSTOM;
    }

    private static int getActiveAlignmentDirection(VideoScaleMode activeMode) {
        if (!isFullscreen() || !supportsAlignment(activeMode)) {
            return 0;
        }
        return Settings.FULLSCREEN_VIDEO_ALIGNMENT.get().direction;
    }

    /**
     * @return If the app draws the video as it does without this patch, so it must not own the player.
     */
    private static boolean isUntouched(VideoScaleMode activeMode) {
        return activeMode == VideoScaleMode.DEFAULT && getActiveAlignmentDirection(activeMode) == 0;
    }

    @Nullable
    private static View resolvePlayerView() {
        View cached = playerViewRef.get();
        if (cached != null && cached.isAttachedToWindow()) {
            return cached;
        }

        Activity activity = Utils.getActivity();
        if (activity != null) {
            Window window = activity.getWindow();
            if (window != null) {
                View found = findPlayerView(window.getDecorView(), 0);
                if (found != null) {
                    playerViewRef = new WeakReference<>(found);
                    return found;
                }
            }
        }

        View overlay = overlayRef.get();
        if (overlay != null) {
            View found = findPlayerView(overlay.getRootView(), 0);
            if (found != null) {
                playerViewRef = new WeakReference<>(found);
                return found;
            }
        }
        return null;
    }

    @Nullable
    private static View findPlayerView(View view, int depth) {
        if (depth > 16 || view == null) {
            return null;
        }
        String name = view.getClass().getName();
        if (view.isAttachedToWindow()
                && (name.endsWith("YouTubePlayerViewNotForReflection") || name.endsWith("player.ui.PlayerView"))) {
            return view;
        }
        if (!(view instanceof ViewGroup group)) {
            return null;
        }

        for (int i = 0, getChildCount = group.getChildCount(); i < getChildCount; i++) {
            View found = findPlayerView(group.getChildAt(i), depth + 1);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    @Nullable
    private static View findDirectVideoSurface(@Nullable View container) {
        if (isUsableVideoView(container)) {
            return container;
        }

        if (container instanceof ViewGroup group) {
            for (int i = 0, childCount = group.getChildCount(); i < childCount; i++) {
                View child = group.getChildAt(i);
                if (isUsableVideoView(child)) {
                    return child;
                }
            }
        }
        return findVideoViewField(container);
    }

    @Nullable
    private static View findVideoViewField(@Nullable View playerView) {
        if (playerView == null) {
            return null;
        }

        Class<?> cls = playerView.getClass();
        for (int depth = 0; depth < 8 && cls != null && cls != ViewGroup.class && cls != View.class; depth++) {
            for (Field field : cls.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!View.class.isAssignableFrom(field.getType())) {
                    continue;
                }

                try {
                    field.setAccessible(true);
                    Object value = field.get(playerView);
                    if (value instanceof View candidate && candidate != playerView
                            && isUsableVideoView(candidate)) {
                        return candidate;
                    }
                } catch (Exception ex) {
                    Logger.printDebug(() -> "Ignoring exception", ex); // Ignore exception?
                    // Keep looking.
                }
            }
            cls = cls.getSuperclass();
        }

        return null;
    }

    private static boolean isUsableVideoView(@Nullable View view) {
        return view instanceof TextureView || view instanceof SurfaceView;
    }

    private static final class ScaleOwner implements ViewTreeObserver.OnPreDrawListener,
            View.OnAttachStateChangeListener {
        final WeakReference<View> targetRef;
        final WeakReference<ViewTreeObserver> observerRef;
        private final ClipState[] clipStates = new ClipState[MAX_CLIP_DEPTH];
        private int clipCount;

        private final TransformValue scaleX = new TransformValue();
        private final TransformValue scaleY = new TransformValue();
        private final TransformValue translationX = new TransformValue();
        private final TransformValue translationY = new TransformValue();

        ScaleOwner(View target, ViewTreeObserver observer) {
            targetRef = new WeakReference<>(target);
            observerRef = new WeakReference<>(observer);
        }

        @Override
        public boolean onPreDraw() {
            if (activeScale == this) {
                try {
                    updateScale(targetRef.get(), getActiveMode());
                } catch (Exception ex) {
                    releaseScale();
                    Logger.printException(() -> "fullscreen video scale pre-draw failure", ex);
                }
            }
            return true;
        }

        @Override
        public void onViewAttachedToWindow(View target) {
            // Ownership only starts on an attached target.
        }

        @Override
        public void onViewDetachedFromWindow(View target) {
            if (activeScale == this) {
                releaseScale();
            }
        }

        void applyTransform(View view, float xScale, float yScale,
                            float contentX, float contentY, float displayX, float displayY) {
            // Adjust location for the existing pivot rather than setting it. Even an automatic
            // pivot remains automatic when switching modes, resizing, or leaving fullscreen.
            float xTranslation = displayX - rootPoint[0] - contentX
                    - (contentX - view.getPivotX()) * (xScale - 1f);
            float yTranslation = displayY - rootPoint[1] - contentY
                    - (contentY - view.getPivotY()) * (yScale - 1f);

            write(view, xScale, yScale, xTranslation, yTranslation);
        }

        void write(View view, float xScale, float yScale, float xTranslation, float yTranslation) {
            if (scaleX.update(view.getScaleX(), xScale)) {
                view.setScaleX(xScale);
            }
            if (scaleY.update(view.getScaleY(), yScale)) {
                view.setScaleY(yScale);
            }
            if (translationX.update(view.getTranslationX(), xTranslation)) {
                view.setTranslationX(xTranslation);
            }
            if (translationY.update(view.getTranslationY(), yTranslation)) {
                view.setTranslationY(yTranslation);
            }
        }

        /**
         * Fills {@code out} with the scale and the translation of the app: what is on the view, unless the owner
         * wrote it, and then what the view had before.
         */
        void readNativeTransform(View view, float[] out) {
            out[0] = scaleX.nativeValue(view.getScaleX());
            out[1] = scaleY.nativeValue(view.getScaleY());
            out[2] = translationX.nativeValue(view.getTranslationX());
            out[3] = translationY.nativeValue(view.getTranslationY());
        }

        void disableClipping(View target) {
            View current = target;
            int depth = 0;
            while (current != null && depth < MAX_CLIP_DEPTH) {
                if (depth < clipCount && clipStates[depth].viewRef.get() != current) {
                    restoreClippingFrom(depth);
                }
                if (depth == clipCount) {
                    clipStates[clipCount++] = new ClipState(current);
                }
                clipStates[depth++].disable(current);
                current = current.getParent() instanceof View parent ? parent : null;
            }
            restoreClippingFrom(depth);
        }

        private void restoreClippingFrom(int depth) {
            while (clipCount > depth) {
                ClipState state = clipStates[--clipCount];
                clipStates[clipCount] = null;
                state.restore();
            }
        }

        void release() {
            // Remove from the exact observer used at registration, even after the host has detached.
            ViewTreeObserver observer = observerRef.get();
            if (observer != null && observer.isAlive()) {
                observer.removeOnPreDrawListener(this);
            }
            View target = targetRef.get();
            if (target != null) {
                target.removeOnAttachStateChangeListener(this);
                restoreTransform(target);
            }
            restoreClippingFrom(0);
        }

        private void restoreTransform(View view) {
            if (scaleX.canRestore(view.getScaleX())) {
                view.setScaleX(scaleX.original);
            }
            if (scaleY.canRestore(view.getScaleY())) {
                view.setScaleY(scaleY.original);
            }
            if (translationX.canRestore(view.getTranslationX())) {
                view.setTranslationX(translationX.original);
            }
            if (translationY.canRestore(view.getTranslationY())) {
                view.setTranslationY(translationY.original);
            }
        }
    }

    private static final class TransformValue {
        float original;
        float applied;

        boolean update(float current, float next) {
            if (current != applied) {
                // Any intervening native write becomes the value to restore.
                original = current;
            }
            applied = next;
            return current != next;
        }

        float nativeValue(float current) {
            return current != applied ? current : original;
        }

        boolean canRestore(float current) {
            return original != applied && current == applied;
        }
    }

    private static final class ClipState {
        final WeakReference<View> viewRef;
        private boolean outlineChanged;
        private boolean childrenChanged;
        private boolean paddingChanged;

        ClipState(View view) {
            viewRef = new WeakReference<>(view);
        }

        void disable(View view) {
            if (view.getClipToOutline()) {
                outlineChanged = true;
                view.setClipToOutline(false);
            }
            if (view instanceof ViewGroup group) {
                if (group.getClipChildren()) {
                    childrenChanged = true;
                    group.setClipChildren(false);
                }
                if (group.getClipToPadding()) {
                    paddingChanged = true;
                    group.setClipToPadding(false);
                }
            }
        }

        void restore() {
            View view = viewRef.get();
            if (view == null) {
                return;
            }

            if (outlineChanged && !view.getClipToOutline()) {
                view.setClipToOutline(true);
            }
            if (view instanceof ViewGroup group) {
                if (childrenChanged && !group.getClipChildren()) {
                    group.setClipChildren(true);
                }
                if (paddingChanged && !group.getClipToPadding()) {
                    group.setClipToPadding(true);
                }
            }
        }
    }
}
