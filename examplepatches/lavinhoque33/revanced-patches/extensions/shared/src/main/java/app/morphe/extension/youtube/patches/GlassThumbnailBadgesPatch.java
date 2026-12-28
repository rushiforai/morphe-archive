/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6239
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;


import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.facebook.litho.ComponentHost;
import com.facebook.litho.TextContent;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Function;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.patches.glassmenus.LiveBlur;
import app.morphe.extension.youtube.patches.GlassPlayerControlsPatch.VideoCopy;
import app.morphe.extension.youtube.patches.feed.FeedViewCountPatch;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassEngine;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassSettings;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.patches.utils.NativeFeedCard;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Draws the badges on the thumbnails of feed videos as frosted glass, like the glass navigation bar and menus:
 * the duration of the app, and the view count, the like count and the Watch later button of the patches.
 * <p>
 * A badge is drawn on the overlay of its card, over the thumbnail. The part of the thumbnail behind the badge is
 * drawn again into a blurred render node, which only refers to the drawing of the thumbnail, and is clipped to
 * the shape of the badge, with a light tint and a rim. When the thumbnail is drawn again, such as when its
 * image is loaded, the card is drawn again too, see {@link RedrawWatcher}.
 * <p>
 * While the card plays its video in the feed, the video is a surface below the window, which shows through
 * the thumbnail. The window blur of Android then blurs the video behind the badge, as behind the glass menus.
 * <p>
 * The duration badge of the app is drawn by Litho below the overlay. It is covered with the glass, and its text
 * and icons are drawn again over the glass, without its dark background, see {@link DurationGlass}.
 */
@SuppressWarnings("unused")
public final class GlassThumbnailBadgesPatch {

    public static final boolean ENABLED = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            && isPatchIncluded() && Settings.FEED_GLASS_BADGES.get();

    /** Corner radius of the badges, relative to their height. */
    private static final float CORNER_RADIUS_OF_HEIGHT = 0.3f;
    private static final float BLUR_RADIUS_DP = 8;
    /** Darkens the blurred thumbnail, so the white texts can be read over a bright thumbnail. */
    private static final int TINT_COLOR = 0x4D000000;
    private static final int SHEEN_TOP_COLOR = 0x14FFFFFF;
    private static final int RIM_COLOR = 0x33FFFFFF;
    private static final float RIM_WIDTH_DP = 0.7f;
    /** Shown over the glass of a pressed button. */
    private static final int PRESSED_COLOR = 0x40000000;
    /** The thumbnail behind a badge is at least this many times as large. */
    private static final int MIN_IMAGE_SIZE_OF_BADGE = 2;
    /** Depth of the views of a card that are searched for the duration badge. */
    private static final int MAX_DURATION_SEARCH_DEPTH = 10;
    /** The parts of the duration badge are at most this many times as large as its estimated size. */
    private static final int MAX_BADGE_PART_OF_ESTIMATE = 2;
    /** Space around the estimated duration badge where its parts are looked for. */
    private static final int BADGE_PART_SLOP_DP = 4;
    /** Depth of the fields of a host that are searched for the drawables Litho mounts on it. */
    private static final int MAX_MOUNT_FIELD_DEPTH = 4;
    /** Times the fields of a host are searched, if no drawable is found. */
    private static final int MAX_MOUNT_FIELD_SEARCHES = 5;

    /**
     * The blurred thumbnail is slightly more vivid and darker, which looks like tinted glass.
     */
    private static final ColorMatrixColorFilter BLUR_COLORS;

    /**
     * Draws a white text or icon on a dark background as white, with the background clear,
     * so only the text and the icons of the duration badge are drawn over the glass.
     * The brightness of the color becomes its alpha.
     */
    private static final ColorMatrixColorFilter WHITE_CONTENT_COLORS = new ColorMatrixColorFilter(new float[]{
            0, 0, 0, 0, 255,
            0, 0, 0, 0, 255,
            0, 0, 0, 0, 255,
            0.299f, 0.587f, 0.114f, 0, 0
    });

    static {
        ColorMatrix colors = new ColorMatrix();
        colors.setSaturation(1.3f);
        colors.postConcat(new ColorMatrix(new float[]{
                0.9f, 0, 0, 0, 0,
                0, 0.9f, 0, 0, 0,
                0, 0, 0.9f, 0, 0,
                0, 0, 0, 1, 0
        }));
        BLUR_COLORS = new ColorMatrixColorFilter(colors);
    }

    /**
     * Android 12.0 can keep showing the old blurred content after a node is recorded again,
     * until the node is given a new render effect.
     */
    private static final boolean RENEW_BLUR_AFTER_RECORDING = Build.VERSION.SDK_INT == Build.VERSION_CODES.S;

    /** How many copies of views are being drawn for the glass. Used only on the main thread. */
    private static int drawingCopies;

    /** Views whose redraws draw the cards again. Used only on the main thread. */
    private static final Map<View, RedrawWatcher> watchers = new WeakHashMap<>();

    /**
     * Root hosts of the cards whose duration badge is glass. The glass is kept by the overlay of the host,
     * and refers to views inside the host, so it is not kept here. Used only on the main thread.
     */
    private static final Map<ComponentHost, WeakReference<DurationGlass>> durationGlasses = new WeakHashMap<>();

    /** The surface of the inline player, the last one found. */
    private static WeakReference<SurfaceView> inlineSurfaceRef = new WeakReference<>(null);
    /** Used only on the main thread, see {@link #isOverSurfaceView(View, RectF)}. */
    private static final int[] surfaceLocation = new int[2];

    /**
     * Fields from a host to the drawables Litho mounts on it, such as the background and the text of the duration
     * badge. Litho has no public method for them, and its fields are obfuscated, so they are found by their values.
     * Null until found.
     */
    @Nullable
    private static List<Field[]> mountedDrawablePaths;
    private static int mountFieldSearches;

    private static final InlineTimer inlineTimer = new InlineTimer();
    private static final Set<WindowBlur> activeWindowBlurs = Collections.newSetFromMap(new IdentityHashMap<>());
    private static final SystemBlur systemBlur = new SystemBlur();

    private static boolean liquidEnabled() {
        return ENABLED && LiquidGlassEngine.SUPPORTED && LiquidGlassSettings.BADGES;
    }

    private GlassThumbnailBadgesPatch() {
    }

    @SuppressWarnings("SameReturnValue")
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    /**
     * @return The corner radius of a badge of the given height: less round than a pill with the glass.
     */
    public static float getCornerRadius(float height) {
        return ENABLED ? height * CORNER_RADIUS_OF_HEIGHT : height / 2;
    }

    /**
     * @return If a copy of a view is being drawn for the glass. The badges then draw nothing,
     *         so a badge on the overlay of a thumbnail is not drawn into the glass behind it.
     */
    public static boolean isDrawingCopy() {
        return drawingCopies > 0;
    }

    private static void drawCopy(Canvas canvas, View view) {
        drawingCopies++;
        try {
            view.draw(canvas);
        } finally {
            drawingCopies--;
        }
    }

    private static boolean isInside(View view, View ancestor) {
        for (View current = view; current != null;
             current = current.getParent() instanceof View parent ? parent : null) {
            if (current == ancestor) {
                return true;
            }
        }
        return false;
    }

    /**
     * Sets the rect to the view, relative to an ancestor, or to itself.
     */
    private static void getRectIn(View ancestor, View view, Rect rect) {
        rect.set(0, 0, view.getWidth(), view.getHeight());
        if (view != ancestor && ancestor instanceof ViewGroup group) {
            group.offsetDescendantRectToMyCoords(view, rect);
        }
    }

    /**
     * Draws the card again when a view inside it is drawn again, such as the thumbnail when its image is loaded,
     * so the glass drawn on the card shows the view as it is now. The card itself does not draw the views inside it
     * again, so the card is drawn again only once.
     */
    private static void watch(View view, View owner, View card, Object subscriber) {
        if (view == owner) {
            // The glass is on the overlay of the view, which is drawn with it.
            return;
        }
        RedrawWatcher watcher = watchers.get(view);
        if (watcher == null) {
            watcher = new RedrawWatcher(view);
            watchers.put(view, watcher);
            view.getOverlay().add(watcher);
        }
        RedrawTarget target = watcher.owners.get(owner);
        if (target == null || target.card.get() != card) {
            target = new RedrawTarget(card);
            watcher.owners.put(owner, target);
        }
        target.subscribers.add(subscriber);
    }

    private static void unwatch(View view, View owner, Object subscriber) {
        RedrawWatcher watcher = watchers.get(view);
        if (watcher == null) return;

        RedrawTarget target = watcher.owners.get(owner);
        if (target == null) return;

        target.subscribers.remove(subscriber);
        if (target.subscribers.isEmpty()) {
            watcher.owners.remove(owner);
            if (watcher.owners.isEmpty()) {
                view.getOverlay().remove(watcher);
                watchers.remove(view);
            }
        }
    }

    private static final class RedrawTarget {
        final WeakReference<View> card;
        final Set<Object> subscribers = Collections.newSetFromMap(new WeakHashMap<>());

        RedrawTarget(View card) {
            this.card = new WeakReference<>(card);
        }
    }

    /**
     * Drawn with a view, on its overlay, and draws nothing.
     */
    private static final class RedrawWatcher extends Drawable {
        private final WeakReference<View> viewRef;
        /** The views drawn again with the view. */
        final Map<View, RedrawTarget> owners = new WeakHashMap<>();

        RedrawWatcher(View view) {
            viewRef = new WeakReference<>(view);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (isDrawingCopy()) {
                return;
            }
            View view = viewRef.get();
            if (view == null) {
                return;
            }
            owners.forEach((owner, target) -> {
                if (target.subscribers.isEmpty()) return;

                View card = target.card.get();
                // The image can be a sibling of the queue overlay owner, but both must still be in this card.
                if (card != null && owner.isAttachedToWindow() && isInside(owner, card) && isInside(view, card)) {
                    owner.postInvalidateOnAnimation();
                }
            });
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
        }

        @Deprecated
        @Override
        public int getOpacity() {
            return PixelFormat.TRANSPARENT;
        }
    }

    // region inline player

    @RequiresApi(Build.VERSION_CODES.S)
    private static boolean isWindowBlurEnabled(View view) {
        if (LiveBlur.isSamsungWindowBlurSupported()) {
            return true;
        }
        WindowManager manager = view.getContext().getSystemService(WindowManager.class);
        return manager != null && systemBlur.isEnabled(view, manager);
    }

    /** WindowManager delivers process-wide changes on the main thread, without retaining an activity. */
    @RequiresApi(Build.VERSION_CODES.S)
    static final class SystemBlur {
        private final Set<View> waitingOwners = Collections.newSetFromMap(new WeakHashMap<>());
        private boolean registered;

        boolean isEnabled(View owner, WindowManager manager) {
            if (!registered) {
                manager.addCrossWindowBlurEnabledListener(owner.getContext().getMainExecutor(), this::onChanged);
                registered = true;
            }
            if (manager.isCrossWindowBlurEnabled()) return true;

            waitingOwners.add(owner);
            return false;
        }

        private void onChanged(boolean enabled) {
            if (!enabled) {
                for (WeakReference<DurationGlass> ref : durationGlasses.values()) {
                    DurationGlass duration = ref.get();
                    if (duration == null || duration.timerMountObserver == null) continue;

                    duration.stopWaitingForTimerMount();
                    View owner = duration.rootRef.get();
                    if (owner != null) waitingOwners.add(owner);
                }
                releaseInlineEffects(null);
                return;
            }
            for (View owner : waitingOwners) {
                if (owner.isAttachedToWindow()) owner.invalidate();
            }
            waitingOwners.clear();
        }
    }

    /**
     * @param badge The badge, relative to the view.
     * @return If the badge is over the surface of a video, which is below the window, such as the inline player.
     *         A video drawn by the window itself is not blurred by the window blur.
     */
    private static boolean isOverSurfaceView(View view, RectF badge) {
        final int[] location = surfaceLocation;
        view.getLocationInWindow(location);
        final int x = location[0] + Math.round(badge.centerX());
        final int y = location[1] + Math.round(badge.centerY());
        View root = view.getRootView();
        SurfaceView surface = inlineSurfaceRef.get();
        if (surface != null && surface.getRootView() == root && covers(surface, x, y, location)) {
            return true;
        }
        surface = findSurfaceView(root, x, y, location);
        inlineSurfaceRef = new WeakReference<>(surface);
        return surface != null;
    }

    private static boolean covers(SurfaceView surface, int x, int y, int[] location) {
        if (!surface.isAttachedToWindow() || !surface.isShown()) {
            return false;
        }
        surface.getLocationInWindow(location);
        return x >= location[0] && x < location[0] + surface.getWidth()
                && y >= location[1] && y < location[1] + surface.getHeight();
    }

    @Nullable
    private static SurfaceView findSurfaceView(View view, int x, int y, int[] location) {
        if (view instanceof SurfaceView surface) {
            return covers(surface, x, y, location) ? surface : null;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE) {
                    continue;
                }
                SurfaceView surface = findSurfaceView(child, x, y, location);
                if (surface != null) {
                    return surface;
                }
            }
        }
        return null;
    }

    // endregion

    /** Retires regions that may not draw again when a card is rebound or inline playback moves. */
    public static void releaseInlineEffects(@Nullable View card) {
        if (!ENABLED) return;

        inlineTimer.release(card);
        if (liquidEnabled()) LiquidBadge.releaseInline(card);
        activeWindowBlurs.removeIf(region -> {
            View owner = region.owner.get();
            if (card != null && owner != null && !isInside(owner, card)) return false;

            region.deactivate();
            if (owner != null) owner.invalidate();
            return true;
        });
    }

    /** The compositor owns the active region independently of our drawable overlay. */
    static final class WindowBlur implements View.OnAttachStateChangeListener {
        private WeakReference<View> owner = new WeakReference<>(null);
        private WeakReference<ViewParent> windowRoot = new WeakReference<>(null);
        @Nullable private Drawable drawable;

        @Nullable
        Drawable acquire(View view, Function<View, Drawable> create) {
            ViewParent root = view.getRootView().getParent();
            if (!view.isAttachedToWindow() || root == null) {
                release();
                return null;
            }
            if (drawable != null && owner.get() == view && windowRoot.get() == root) return drawable;

            release();
            Drawable next = create.apply(view);
            if (next == null) return null;

            drawable = next;
            owner = new WeakReference<>(view);
            windowRoot = new WeakReference<>(root);
            view.addOnAttachStateChangeListener(this);
            activeWindowBlurs.add(this);
            return next;
        }

        void release() {
            if (drawable == null) return;

            activeWindowBlurs.remove(this);
            deactivate();
        }

        private void deactivate() {
            // BackgroundBlurDrawable unregisters its compositor region when made invisible.
            drawable.setVisible(false, false);
            drawable = null;
            View view = owner.get();
            if (view != null) view.removeOnAttachStateChangeListener(this);
            owner.clear();
            windowRoot.clear();
        }

        @Override
        public void onViewAttachedToWindow(View view) { }

        @Override
        public void onViewDetachedFromWindow(View view) {
            release();
        }
    }

    /** One-shot scroll invalidation for an overlay whose sibling image may mount without a layout. */
    private static final class ThumbnailScrollRetry implements ViewTreeObserver.OnScrollChangedListener,
            View.OnAttachStateChangeListener {
        @Nullable private WeakReference<View> ownerRef;
        @Nullable private ViewTreeObserver observer;

        void schedule(View owner) {
            if (observer != null || !owner.isAttachedToWindow()) return;

            observer = owner.getViewTreeObserver();
            ownerRef = new WeakReference<>(owner);
            observer.addOnScrollChangedListener(this);
            owner.addOnAttachStateChangeListener(this);
        }

        void cancel() {
            if (observer == null) return;

            if (observer.isAlive()) observer.removeOnScrollChangedListener(this);
            View owner = ownerRef.get();
            if (owner != null) owner.removeOnAttachStateChangeListener(this);
            observer = null;
            ownerRef = null;
        }

        @Override
        public void onScrollChanged() {
            View owner = ownerRef == null ? null : ownerRef.get();
            cancel();
            if (owner != null && owner.isAttachedToWindow()) owner.invalidate();
        }

        @Override
        public void onViewAttachedToWindow(View view) { }

        @Override
        public void onViewDetachedFromWindow(View view) {
            cancel();
        }
    }

    /** A lens continues past the joined edge of two count badges; that edge has no rim of its own. */
    static float extendJoinedBadge(RectF lens, RectF bounds, float left, float right) {
        lens.set(bounds);
        if (left > right) lens.right += left;
        else if (right > left) lens.left -= right;
        return Math.max(left, right);
    }

    private static final class LiquidBadge implements LiquidGlassEngine.Backdrop, VideoCopy.User,
            ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        private static final Set<LiquidBadge> playing = Collections.newSetFromMap(new IdentityHashMap<>());
        private final LiquidGlassEngine.Surface surface = new LiquidGlassEngine.Surface();
        private final LiquidGlassEngine.Params params = new LiquidGlassEngine.Params();
        private final RectF lens = new RectF();
        private final Rect area = new Rect();
        @Nullable private RectF videoRect;
        @Nullable private Matrix matrix;
        @Nullable private View owner;
        @Nullable private View video;
        @Nullable private Bitmap frame;
        @Nullable private ImageView image;
        @Nullable private NativeFeedCard card;
        private float x;
        private float y;

        static void releaseInline(@Nullable View root) {
            playing.removeIf(badge -> {
                View owner = badge.owner;
                if (root != null && !isInside(owner, root)) return false;
                badge.detach();
                owner.invalidate();
                return true;
            });
        }

        void stopVideo() {
            if (owner == null) return;
            playing.remove(this);
            detach();
        }

        private void detach() {
            owner.removeOnAttachStateChangeListener(this);
            ViewTreeObserver observer = owner.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnPreDrawListener(this);
            owner = null;
            video = null;
        }

        @Override
        public void onViewAttachedToWindow(View view) {
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            stopVideo();
        }

        @Override
        public boolean onPreDraw() {
            if (owner == null) return true;
            if (!video.isAttachedToWindow() || !video.isShown()) {
                owner.invalidate();
                stopVideo();
            } else if (owner.isShown() && owner.getWindowVisibility() == View.VISIBLE) {
                VideoCopy.FEED.keepCopying(this, video);
            }
            return true;
        }

        @Override
        public void onVideoCopied() {
            if (owner != null) owner.invalidate();
        }

        boolean drawVideo(View target, Canvas canvas, RectF bounds, float[] radii, float originX, float originY,
                          int alpha, float density, Rect source) {
            View player = inlineSurfaceRef.get();
            if (player == null || !target.isAttachedToWindow()) return false;
            if (owner != target) {
                stopVideo();
                owner = target;
                playing.add(this);
                owner.addOnAttachStateChangeListener(this);
                owner.getViewTreeObserver().addOnPreDrawListener(this);
            }
            video = player;
            frame = VideoCopy.FEED.get(this, player);
            if (frame == null) return false;

            try {
                if (matrix == null) {
                    matrix = new Matrix();
                    videoRect = new RectF();
                }
                VideoCopy.getVideoRect(target, player, matrix, videoRect);
                videoRect.roundOut(source);
                return render(canvas, bounds, radii, originX, originY, alpha, density, source, null, null);
            } finally {
                frame = null;
            }
        }

        boolean render(Canvas canvas, RectF bounds, float[] radii, float originX, float originY, int alpha,
                       float density, Rect source, @Nullable ImageView image, @Nullable NativeFeedCard card) {
            params.setLook(LiquidGlassEngine.Style.BADGE, bounds.height(), density);
            params.frostPx = 0;
            params.topRadius = params.bottomRadius = extendJoinedBadge(lens, bounds, radii[0], radii[2]);
            params.badgeMode = true;
            params.isDark = true;
            params.contrastTint = 0.52f * LiquidGlassSettings.READABILITY_TINT;
            params.tintColor = 0xFF0B0E14;
            params.tintAlpha = 0.18f * LiquidGlassSettings.READABILITY_TINT + 0.42f * LiquidGlassSettings.TINT;
            params.alphaMul = alpha / 255f;

            lens.offset(originX, originY);
            params.getArea(lens, density, area);
            if (!area.intersect(source)) return false;
            area.offset(-Math.round(originX), -Math.round(originY));
            lens.offset(-originX, -originY);

            this.image = image;
            this.card = card;
            x = (image == null ? 0 : source.left) - originX;
            y = (image == null ? 0 : source.top) - originY;
            int save = canvas.save();
            try {
                if (radii[0] != radii[2]) canvas.clipRect(bounds);
                return surface.render(canvas, lens, area, density, params, this);
            } finally {
                canvas.restoreToCount(save);
                this.image = null;
                this.card = null;
            }
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.translate(x, y);
            if (frame != null) VideoCopy.paint(canvas, frame, videoRect);
            else if (card != null) card.drawImage(canvas);
            else drawCopy(canvas, image);
        }
    }

    /** The glass of one badge. */
    public static final class Glass {
        private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint clearPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final Rect sourceRect = new Rect();
        private final Rect area = new Rect();
        private final Rect candidateRect = new Rect();
        private final RectF ownerBounds = new RectF();
        private final RectF buttonBounds = new RectF();
        private final float[] buttonRadii = new float[8];
        private WeakReference<ImageView> sourceRef = new WeakReference<>(null);
        private WeakReference<View> thumbnailOwnerRef = new WeakReference<>(null);
        private boolean waitingForSource;
        @Nullable private final ThumbnailScrollRetry scrollRetry;
        @Nullable
        private RenderNode node;
        /** If the last glass was drawn over the video of the inline player. */
        private boolean drewOverVideo;
        private final WindowBlur windowBlur = new WindowBlur();
        @Nullable private LiquidBadge liquid;
        /** The top and bottom of the badge the gradient was made for. */
        private float shaderTop = Float.NaN;
        private float shaderBottom = Float.NaN;

        public Glass() {
            this(false);
        }

        public Glass(boolean retryOnScroll) {
            scrollRetry = retryOnScroll ? new ThumbnailScrollRetry() : null;
            tintPaint.setColor(TINT_COLOR);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setColor(RIM_COLOR);
            clearPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        }

        /** The existing overlay can keep its display list when Litho mounts an image next to it. */
        public void onCardRechecked(View owner) {
            if (waitingForSource) owner.invalidate();
        }

        public void releaseWindowBlur() {
            windowBlur.release();
            if (liquid != null) liquid.stopVideo();
        }

        public void release() {
            releaseWindowBlur();
            stopWatchingThumbnail();
            liquid = null;
        }

        private void stopWatchingThumbnail() {
            clearThumbnailSubscription();
            waitingForSource = false;
            if (scrollRetry != null) scrollRetry.cancel();
        }

        private void clearThumbnailSubscription() {
            ImageView source = sourceRef.get();
            View owner = thumbnailOwnerRef.get();
            if (source != null && owner != null) unwatch(source, owner, this);
            sourceRef.clear();
            thumbnailOwnerRef.clear();
        }

        /** The native Watch later and queue buttons are circles, unlike count badges. */
        public boolean drawButton(Canvas canvas, View owner, View card, Rect bounds, boolean pressed,
                                  int offsetX, boolean inline) {
            buttonBounds.set(bounds);
            Arrays.fill(buttonRadii, bounds.height() / 2f);
            if (!draw(canvas, owner, card, buttonBounds, buttonRadii, offsetX, 0, 255, inline, false)) return false;

            if (pressed) {
                tintPaint.setColor(PRESSED_COLOR);
                canvas.drawPath(path, tintPaint);
                tintPaint.setColor(TINT_COLOR);
            }
            return true;
        }

        /**
         * Draws the glass, in place of the dark background of a badge. The content of the badge is drawn over it.
         *
         * @param owner   The view whose overlay the badge is drawn on.
         * @param bounds  The badge, relative to the canvas.
         * @param radii   Corner radii as in {@link Path#addRoundRect(RectF, float[], Path.Direction)}.
         * @param originX Where the canvas starts, relative to the owner, such as when it is moved to a group of badges.
         * @param alpha   How opaque the glass is, such as while the badge fades in.
         * @return If the glass was drawn. If not, the badge draws its dark background.
         */
        public boolean draw(Canvas canvas, View owner, RectF bounds, float[] radii,
                            float originX, float originY, int alpha, boolean inline) {
            return draw(canvas, owner, owner, bounds, radii, originX, originY, alpha, inline, false);
        }

        /**
         * @param cover If what the app drew within the bounds is hidden first, such as a badge of the app.
         */
        private boolean draw(Canvas canvas, View owner, View card, RectF bounds, float[] radii,
                             float originX, float originY, int alpha, boolean inline, boolean cover) {
            drewOverVideo = false;
            if (!canvas.isHardwareAccelerated() || alpha <= 0) {
                release();
                return false;
            }
            try {
                ownerBounds.set(bounds);
                ownerBounds.offset(originX, originY);
                path.reset();
                path.addRoundRect(bounds, radii, Path.Direction.CW);
                final float density = owner.getResources().getDisplayMetrics().density;

                // While the inline player starts, its video is not shown yet, and the thumbnail is.
                if (inline && isOverSurfaceView(owner, ownerBounds)) {
                    stopWatchingThumbnail();
                    if (liquidEnabled()) {
                        if (liquid == null) liquid = new LiquidBadge();
                        if (liquid.drawVideo(owner, canvas, bounds, radii, originX, originY, alpha,
                                density, sourceRect)) {
                            windowBlur.release();
                            drewOverVideo = true;
                            return true;
                        }
                        if (!isWindowBlurEnabled(owner)) {
                            windowBlur.release();
                            return false;
                        }
                    }
                    return drawOverVideo(canvas, owner, bounds, radii, alpha, cover, density);
                }

                releaseWindowBlur();
                NativeFeedCard nativeCard = NativeFeedCard.get(card);
                ImageView source = null;
                if (nativeCard != null) {
                    sourceRect.set(nativeCard.thumbnail);
                } else {
                    source = prepareThumbnail(owner, card, ownerBounds);
                    if (source == null) return false;
                    getRectIn(card, source, sourceRect);
                }
                if (owner != card) {
                    getRectIn(card, owner, candidateRect);
                    sourceRect.offset(-candidateRect.left, -candidateRect.top);
                }
                if (liquidEnabled()) {
                    if (liquid == null) liquid = new LiquidBadge();
                    if (cover) coverBadge(canvas, bounds, source, nativeCard, originX, originY);
                    if (liquid.render(canvas, bounds, radii, originX, originY, alpha,
                            density, sourceRect, source, nativeCard)) return true;
                    cover = false;
                }

                final float blurRadius = BLUR_RADIUS_DP * density;
                // The blur near the edges of the badge also uses the thumbnail around it.
                final int margin = Math.round(blurRadius * 2);
                area.set((int) Math.floor(ownerBounds.left) - margin, (int) Math.floor(ownerBounds.top) - margin,
                        (int) Math.ceil(ownerBounds.right) + margin, (int) Math.ceil(ownerBounds.bottom) + margin);
                if (!area.intersect(sourceRect)) {
                    return false;
                }

                RenderNode blurred = record(source, nativeCard, blurRadius);
                if (cover) coverBadge(canvas, bounds, source, nativeCard, originX, originY);
                final int saveCount = canvas.save();
                canvas.clipPath(path);
                canvas.translate(area.left - originX, area.top - originY);
                blurred.setAlpha(alpha / 255f);
                canvas.drawRenderNode(blurred);
                canvas.translate(originX - area.left, originY - area.top);
                drawFinish(canvas, bounds, alpha, density);
                canvas.restoreToCount(saveCount);

                return true;
            } catch (Exception ex) {
                releaseWindowBlur();
                Logger.printException(() -> "draw failure", ex);
                return false;
            }
        }

        /**
         * Draws the glass over the video of the inline player, with the window blur.
         *
         * @param clear If what the app drew within the badge is cleared first, so the video shows there.
         */
        @RequiresApi(Build.VERSION_CODES.S)
        private boolean drawOverVideo(Canvas canvas, View owner, RectF bounds, float[] radii, int alpha,
                                      boolean clear, float density) {
            if (!isWindowBlurEnabled(owner)) {
                releaseWindowBlur();
                return false;
            }
            Drawable previous = windowBlur.drawable;
            Drawable blur = windowBlur.acquire(owner, LiveBlur::create);
            if (blur == null) return false;

            if (blur != previous) LiveBlur.setBlurRadius(blur, Math.round(BLUR_RADIUS_DP * density));
            // Top left, top right, bottom left and bottom right.
            LiveBlur.setCornerRadii(blur, radii[0], radii[2], radii[6], radii[4]);
            if (clear) {
                canvas.drawPath(path, clearPaint);
            }
            blur.setBounds(Math.round(bounds.left), Math.round(bounds.top),
                    Math.round(bounds.right), Math.round(bounds.bottom));
            blur.setAlpha(alpha);
            blur.draw(canvas);

            final int saveCount = canvas.save();
            canvas.clipPath(path);
            drawFinish(canvas, bounds, alpha, density);
            canvas.restoreToCount(saveCount);
            drewOverVideo = true;
            return true;
        }

        /** Remove only the stock duration background before drawing its glass and replaying its text. */
        private void coverBadge(Canvas canvas, RectF bounds, @Nullable ImageView source, @Nullable NativeFeedCard card,
                                float originX, float originY) {
            int save = canvas.save();
            try {
                canvas.clipRect(bounds);
                if (card == null) {
                    canvas.translate(sourceRect.left - originX, sourceRect.top - originY);
                    drawCopy(canvas, source);
                } else {
                    canvas.translate(-originX, -originY);
                    card.drawImage(canvas);
                }
            } finally {
                canvas.restoreToCount(save);
            }
        }

        @RequiresApi(Build.VERSION_CODES.S)
        private RenderNode record(@Nullable ImageView source, @Nullable NativeFeedCard card, float blurRadius) {
            RenderNode blurred = node;
            if (blurred == null) {
                blurred = new RenderNode("GlassThumbnailBadge");
                node = blurred;
                setRenderEffect(blurred, blurRadius);
            }
            final int width = area.width();
            final int height = area.height();
            blurred.setPosition(0, 0, width, height);
            RecordingCanvas recording = blurred.beginRecording(width, height);
            try {
                recording.translate(sourceRect.left - area.left, sourceRect.top - area.top);
                if (card == null) drawCopy(recording, source);
                else {
                    recording.translate(-sourceRect.left, -sourceRect.top);
                    card.drawImage(recording);
                }
            } finally {
                blurred.endRecording();
            }
            if (RENEW_BLUR_AFTER_RECORDING) {
                setRenderEffect(blurred, blurRadius);
            }
            return blurred;
        }

        @RequiresApi(Build.VERSION_CODES.S)
        private static void setRenderEffect(RenderNode node, float blurRadius) {
            node.setRenderEffect(RenderEffect.createChainEffect(
                    RenderEffect.createColorFilterEffect(BLUR_COLORS),
                    RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP)));
        }

        /**
         * Draws the tint, the sheen at the top and the rim, inside the badge the canvas is clipped to.
         */
        private void drawFinish(Canvas canvas, RectF bounds, int alpha, float density) {
            if (bounds.top != shaderTop || bounds.bottom != shaderBottom) {
                shaderTop = bounds.top;
                shaderBottom = bounds.bottom;
                sheenPaint.setShader(new LinearGradient(0, bounds.top, 0, bounds.centerY(),
                        SHEEN_TOP_COLOR, Color.TRANSPARENT, Shader.TileMode.CLAMP));
            }
            tintPaint.setAlpha(Color.alpha(TINT_COLOR) * alpha / 255);
            sheenPaint.setAlpha(alpha);
            rimPaint.setAlpha(Color.alpha(RIM_COLOR) * alpha / 255);
            canvas.drawPath(path, tintPaint);
            canvas.drawRect(bounds, sheenPaint);
            // Half of the stroke is outside the badge, which the canvas is clipped to.
            rimPaint.setStrokeWidth(RIM_WIDTH_DP * density * 2);
            canvas.drawPath(path, rimPaint);
        }

        /** Returns a drawable thumbnail, or watches a mounted placeholder and waits for the next card recheck. */
        @Nullable
        private ImageView prepareThumbnail(View owner, View card, RectF badge) {
            ImageView source = findSource(owner, card, badge);
            if (source != sourceRef.get() || (source != null && owner != thumbnailOwnerRef.get())) {
                clearThumbnailSubscription();
                if (source != null) {
                    sourceRef = new WeakReference<>(source);
                    thumbnailOwnerRef = new WeakReference<>(owner);
                }
            }
            waitingForSource = source == null || !hasImage(source);
            if (source != null) watch(source, owner, card, this);
            if (scrollRetry != null) {
                if (waitingForSource) scrollRetry.schedule(owner);
                else scrollRetry.cancel();
            }
            return waitingForSource ? null : source;
        }

        @Nullable
        private ImageView findSource(View owner, View card, RectF badge) {
            // The queue's touch/accessibility host can be a sibling of the mounted image.
            if (owner != card) {
                if (!isInside(owner, card)) return null;
                getRectIn(card, owner, candidateRect);
                badge.offset(candidateRect.left, candidateRect.top);
            }
            // A placeholder never gets the cache fast path ahead of newly mounted, ready images.
            ImageView cached = sourceRef.get();
            ImageView found = cached != null && hasImage(cached) && isSource(card, cached, badge)
                    ? cached : findSource(card, badge);
            if (owner != card) {
                getRectIn(card, owner, candidateRect);
                badge.offset(-candidateRect.left, -candidateRect.top);
            }
            return found;
        }

        @Nullable
        private ImageView findSource(View owner, RectF badge) {
            ImageView ready = null;
            ImageView placeholder = null;
            int readyArea = Integer.MAX_VALUE;
            int placeholderArea = Integer.MAX_VALUE;
            ArrayDeque<View> views = new ArrayDeque<>();
            views.add(owner);
            View view;
            while ((view = views.poll()) != null) {
                if (view instanceof ImageView image && isSource(owner, image, badge)) {
                    final int imageArea = image.getWidth() * image.getHeight();
                    // Prefer the smallest image with content, not a smaller, unloaded overlay.
                    if (hasImage(image)) {
                        if (imageArea < readyArea) {
                            ready = image;
                            readyArea = imageArea;
                        }
                    } else if (imageArea < placeholderArea) {
                        placeholder = image;
                        placeholderArea = imageArea;
                    }
                }
                if (view instanceof ViewGroup group) {
                    for (int i = 0, count = group.getChildCount(); i < count; i++) {
                        View child = group.getChildAt(i);
                        if (child.getVisibility() == View.VISIBLE && !FeedVideoCardsPatch.isHorizontalList(child)) {
                            views.add(child);
                        }
                    }
                }
            }
            return ready != null ? ready : placeholder;
        }

        private static boolean hasImage(ImageView image) {
            return image.getDrawable() != null && image.getAlpha() > 0;
        }

        private boolean isSource(View owner, ImageView image, RectF badge) {
            if (!image.isShown() || !isInside(image, owner)) {
                return false;
            }
            getRectIn(owner, image, candidateRect);
            return candidateRect.contains(Math.round(badge.centerX()), Math.round(badge.centerY()))
                    && candidateRect.width() >= badge.width() * MIN_IMAGE_SIZE_OF_BADGE
                    && candidateRect.height() >= badge.height() * MIN_IMAGE_SIZE_OF_BADGE;
        }
    }

    // region duration

    /**
     * Injection point.
     * Called when the root host of a card is laid out, see {@link FeedVideoCardsPatch}.
     */
    public static void onRootLaidOut(ComponentHost root) {
        if (!ENABLED) return;

        try {
            DurationBadge badge = findDurationBadge(root, root, 0);
            Rect inlineTimerEstimate = null;
            if (root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL
                    && FeedVideoCardsPatch.getCardVideoId(root) != null) {
                FeedViewCountPatch.ThumbnailFrame frame = FeedViewCountPatch.findThumbnailFrame(root);
                Rect thumbnail = frame.mountedThumbnail != null ? frame.mountedThumbnail : frame.thumbnail;
                if (thumbnail == null) {
                    thumbnail = new Rect(0, 0, root.getWidth(), FeedVideoCardsPatch.getThumbnailBottom(root));
                }
                inlineTimerEstimate = mirroredTimerEstimate(root, thumbnail, frame.durationText);
            }
            WeakReference<DurationGlass> glassRef = durationGlasses.get(root);
            DurationGlass glass = glassRef != null ? glassRef.get() : null;
            if (badge == null && inlineTimerEstimate == null) {
                if (glass != null) {
                    root.getOverlay().remove(glass);
                    durationGlasses.remove(root);
                    root.removeOnAttachStateChangeListener(glass);
                    glass.release(root);
                }
                return;
            }
            if (glass == null) {
                glass = new DurationGlass();
                durationGlasses.put(root, new WeakReference<>(glass));
                root.getOverlay().add(glass);
                root.addOnAttachStateChangeListener(glass);
            }
            glass.setBadge(root, badge, inlineTimerEstimate);
        } catch (Exception ex) {
            Logger.printException(() -> "onRootLaidOut failure", ex);
        }
    }

    static Rect mirroredTimerEstimate(View root, Rect thumbnail, @Nullable String text) {
        Rect estimate = FeedViewCountPatch.estimateDurationBadge(root, thumbnail, text);
        estimate.offset(thumbnail.left + thumbnail.right - estimate.left - estimate.right, 0);
        return estimate;
    }


    private static final Map<View, WeakReference<NativeTimer>> nativeTimers = new WeakHashMap<>();

    public static void bindNative(ViewGroup root, @Nullable NativeFeedCard card) {
        WeakReference<NativeTimer> ref = nativeTimers.get(root);
        NativeTimer timer = ref == null ? null : ref.get();
        if (card == null || !card.hasTimer()) {
            if (timer != null) {
                timer.glass.release();
                root.getOverlay().remove(timer);
                nativeTimers.remove(root);
            }
            return;
        }
        if (timer == null) {
            timer = new NativeTimer(root);
            nativeTimers.put(root, new WeakReference<>(timer));
            root.getOverlay().add(timer);
        }
        timer.setBounds(card.duration);
        timer.rect.set(card.duration);
        Arrays.fill(timer.radii, getCornerRadius(timer.rect.height()));
        timer.invalidateSelf();
    }

    /** RenderNext draws the image and time in the same view. Copy just those units, never the entire card. */
    private static final class NativeTimer extends Drawable {
        final ViewGroup root;
        final Glass glass = new Glass();
        final float[] radii = new float[8];
        final RectF rect = new RectF();

        NativeTimer(ViewGroup root) {
            this.root = root;
        }

        @Override
        public void draw(Canvas canvas) {
            NativeFeedCard card = NativeFeedCard.get(root);
            if (card == null || !card.hasTimer() || FeedVideoCardsPatch.isCardPlayingInline(root)) return;
            if (glass.draw(canvas, root, root, rect, radii, 0, 0, 255, false, true)) card.drawTimer(canvas);
        }

        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(@Nullable ColorFilter colorFilter) { }
    }

    /**
     * The duration badge of a card.
     *
     * @param host      The host that draws the badge.
     * @param rect      The badge, relative to the host, when it was found. While the card plays its video,
     *                  the badge shows the time left, so its width changes, see {@link #getBadgeRect(Rect, Rect)}.
     * @param drawables The drawables of the badge, such as its background and its text, or null if the host draws
     *                  only the badge.
     * @param icons     The icons of the badge, such as the music note of a music video.
     */
    private record DurationBadge(ComponentHost host, Rect rect, @Nullable List<Drawable> drawables,
                                 List<View> icons) {

        /**
         * Sets the rect to where the badge is now, relative to the host.
         */
        void getBadgeRect(Rect out, Rect iconRect) {
            if (drawables == null) {
                out.set(0, 0, host.getWidth(), host.getHeight());
                return;
            }
            out.setEmpty();
            for (Drawable drawable : drawables) {
                out.union(drawable.getBounds());
            }
            for (View icon : icons) {
                getRectIn(host, icon, iconRect);
                out.union(iconRect);
            }
        }
    }

    @Nullable
    private static DurationBadge findDurationBadge(ComponentHost root, View view, int depth) {
        if (view instanceof ComponentHost host) {
            String text = findDurationText(host);
            if (text != null) {
                DurationBadge badge = createDurationBadge(root, host, text);
                if (badge != null) {
                    return badge;
                }
            }
        }
        if (depth < MAX_DURATION_SEARCH_DEPTH && view instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE || FeedVideoCardsPatch.isHorizontalList(child)) {
                    continue;
                }
                DurationBadge badge = findDurationBadge(root, child, depth + 1);
                if (badge != null) {
                    return badge;
                }
            }
        }
        return null;
    }

    @Nullable
    private static String findDurationText(ComponentHost host) {
        TextContent textContent = host.getTextContent();
        if (textContent == null) {
            return null;
        }
        for (CharSequence text : textContent.getTextItems()) {
            if (text == null) {
                continue;
            }
            String item = text.toString().trim();
            if (FeedVideoCardsPatch.isDurationText(item)) {
                return item;
            }
        }
        return null;
    }

    @Nullable
    private static DurationBadge createDurationBadge(ComponentHost root, ComponentHost host, String text) {
        Rect hostRect = new Rect();
        getRectIn(root, host, hostRect);
        FeedViewCountPatch.ThumbnailFrame frame = FeedViewCountPatch.findThumbnailFrame(root);
        Rect image = frame.mountedThumbnail;
        if (host != root && image != null && image.contains(hostRect.centerX(), hostRect.centerY())
                && hostRect.width() * MIN_IMAGE_SIZE_OF_BADGE <= image.width()
                && hostRect.height() * MIN_IMAGE_SIZE_OF_BADGE <= image.height()) {
            // A host only as large as the badge.
            return new DurationBadge(host, new Rect(0, 0, host.getWidth(), host.getHeight()), null,
                    Collections.emptyList());
        }

        // The host of the whole thumbnail draws the badge, with drawables of its own. They are found near where
        // the badge is estimated to be.
        Rect thumbnail = frame.thumbnail;
        if (thumbnail == null) {
            return null;
        }
        thumbnail = new Rect(thumbnail);
        thumbnail.offset(-hostRect.left, -hostRect.top);
        if (!thumbnail.intersect(0, 0, host.getWidth(), host.getHeight())) {
            return null;
        }
        Rect estimate = FeedViewCountPatch.estimateDurationBadge(host, thumbnail, text);
        final int maxWidth = estimate.width() * MAX_BADGE_PART_OF_ESTIMATE;
        final int maxHeight = estimate.height() * MAX_BADGE_PART_OF_ESTIMATE;
        Rect search = new Rect(estimate);
        final int slop = Math.round(BADGE_PART_SLOP_DP * host.getResources().getDisplayMetrics().density);
        search.inset(-slop, -slop);

        Rect badge = new Rect();
        List<Drawable> drawables = new ArrayList<>();
        for (Drawable drawable : findMountedDrawables(host)) {
            Rect bounds = drawable.getBounds();
            if (!bounds.isEmpty() && Rect.intersects(bounds, search)
                    && bounds.width() <= maxWidth && bounds.height() <= maxHeight) {
                drawables.add(drawable);
                badge.union(bounds);
            }
        }
        if (drawables.isEmpty()) {
            return null;
        }
        List<View> icons = new ArrayList<>();
        Rect iconRect = new Rect();
        for (int i = 0, count = host.getChildCount(); i < count; i++) {
            View child = host.getChildAt(i);
            if (!(child instanceof ImageView) || child.getVisibility() != View.VISIBLE) {
                continue;
            }
            getRectIn(host, child, iconRect);
            if (Rect.intersects(iconRect, search) && iconRect.width() <= maxWidth && iconRect.height() <= maxHeight) {
                icons.add(child);
                badge.union(iconRect);
            }
        }
        return new DurationBadge(host, badge, drawables, icons);
    }

    /**
     * @return The drawables Litho mounts on the host, see {@link #mountedDrawablePaths}.
     */
    static List<Drawable> findMountedDrawables(ComponentHost host) {
        List<Drawable> drawables = new ArrayList<>();
        try {
            if (mountedDrawablePaths == null) {
                if (mountFieldSearches >= MAX_MOUNT_FIELD_SEARCHES) {
                    return drawables;
                }
                mountFieldSearches++;
                List<Field[]> paths = new ArrayList<>();
                searchMountedDrawables(host, host, new ArrayList<>(), paths,
                        Collections.newSetFromMap(new IdentityHashMap<>()));
                if (paths.isEmpty()) {
                    return drawables;
                }
                mountedDrawablePaths = paths;
            }
            // In the order they are drawn, as a background is drawn below its text.
            for (Field[] path : mountedDrawablePaths) {
                followPath(host, host, path, 0, drawables);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "findMountedDrawables failure", ex);
        }
        return drawables;
    }

    /**
     * @return If the fields of a value of the class are searched: classes of the app, not of the platform.
     */
    private static boolean isSearchedClass(Class<?> type) {
        if (type.isPrimitive() || type.isArray() || type.isEnum()) {
            return false;
        }
        String name = type.getName();
        return !name.startsWith("java.") && !name.startsWith("javax.") && !name.startsWith("android.")
                && !name.startsWith("kotlin.") && !View.class.isAssignableFrom(type)
                && !Drawable.class.isAssignableFrom(type) && !CharSequence.class.isAssignableFrom(type);
    }

    /**
     * Calls the action for the value and, if it is an array or a collection, for each of its items.
     */
    private static void forEachItem(@Nullable Object value, Consumer<Object> action) {
        if (value == null) {
            return;
        }
        if (value instanceof Object[] array) {
            for (Object item : array) {
                if (item != null) {
                    action.accept(item);
                }
            }
        } else if (value instanceof Collection<?> collection) {
            for (Object item : collection.toArray()) {
                if (item != null) {
                    action.accept(item);
                }
            }
        } else if (value instanceof Map<?, ?> map) {
            for (Object item : map.values().toArray()) {
                if (item != null) {
                    action.accept(item);
                }
            }
        } else {
            action.accept(value);
        }
    }

    private static void searchMountedDrawables(ComponentHost host, Object value, List<Field> path,
                                               List<Field[]> paths, Set<Object> visited) {
        if (path.size() >= MAX_MOUNT_FIELD_DEPTH || !visited.add(value)) {
            return;
        }
        for (Class<?> type = value.getClass(); type != null
                && (value == host ? ComponentHost.class.isAssignableFrom(type) : isSearchedClass(type));
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) {
                    continue;
                }
                final Object fieldValue;
                try {
                    field.setAccessible(true);
                    fieldValue = field.get(value);
                } catch (Exception ex) {
                    // Some fields cannot be read, such as of a class of the platform. They are not searched.
                    Logger.printDebug(() -> "Field not searched: " + field, ex);
                    continue;
                }
                path.add(field);
                forEachItem(fieldValue, item -> {
                    if (item instanceof Drawable drawable) {
                        if (drawable.getCallback() == host && !containsPath(paths, path)) {
                            paths.add(path.toArray(new Field[0]));
                        }
                    } else if (item != host && isSearchedClass(item.getClass())) {
                        searchMountedDrawables(host, item, path, paths, visited);
                    }
                });
                path.remove(path.size() - 1);
            }
        }
    }

    private static boolean containsItem(List<?> list, Object item) {
        for (Object known : list) {
            if (known == item) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsPath(List<Field[]> paths, List<Field> path) {
        for (Field[] known : paths) {
            if (known.length == path.size()) {
                boolean same = true;
                for (int i = 0; i < known.length && same; i++) {
                    same = known[i].equals(path.get(i));
                }
                if (same) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void followPath(ComponentHost host, Object value, Field[] path, int index, List<Drawable> found) {
        if (index == path.length) {
            if (value instanceof Drawable drawable && drawable.getCallback() == host
                    && !containsItem(found, drawable)) {
                found.add(drawable);
            }
            return;
        }
        Field field = path[index];
        if (!field.getDeclaringClass().isInstance(value)) {
            return;
        }
        final Object fieldValue;
        try {
            fieldValue = field.get(value);
        } catch (Exception ex) {
            Logger.printException(() -> "followPath failure", ex);
            return;
        }
        forEachItem(fieldValue, item -> followPath(host, item, path, index + 1, found));
    }

    /** Owns only the native time badge currently replaced by glass. */
    static final class InlineTimer implements TextWatcher, ViewTreeObserver.OnPreDrawListener,
            View.OnAttachStateChangeListener {
        private WeakReference<View> hidden = new WeakReference<>(null);
        private WeakReference<View> card = new WeakReference<>(null);
        private WeakReference<View> label = new WeakReference<>(null);
        @Nullable private WeakReference<ViewTreeObserver> observer;
        @Nullable private String lithoText;
        private float savedAlpha;

        void hide(View owner, @Nullable View timer) {
            if (timer == null) {
                release(owner);
                return;
            }
            if (hidden.get() != timer) {
                release(null);
                savedAlpha = timer.getAlpha();
                hidden = new WeakReference<>(timer);
            }
            if (card.get() != owner) card = new WeakReference<>(owner);
            if (timer.getAlpha() != 0) timer.setAlpha(0);
        }

        void followCountdown(View text) {
            if (label.get() == text) return;

            stopFollowingCountdown();
            label = new WeakReference<>(text);
            text.addOnAttachStateChangeListener(this);
            if (text instanceof TextView textView) {
                textView.addTextChangedListener(this);
            } else if (text instanceof ComponentHost host) {
                lithoText = findDurationText(host);
                ViewTreeObserver tree = host.getViewTreeObserver();
                observer = new WeakReference<>(tree);
                tree.addOnPreDrawListener(this);
            }
        }

        private void stopFollowingCountdown() {
            View text = label.get();
            if (text != null) text.removeOnAttachStateChangeListener(this);
            if (text instanceof TextView textView) textView.removeTextChangedListener(this);
            if (observer != null) {
                ViewTreeObserver tree = observer.get();
                if (tree != null && tree.isAlive()) tree.removeOnPreDrawListener(this);
                observer = null;
            }
            label.clear();
            lithoText = null;
        }

        private void invalidateCard() {
            View owner = card.get();
            if (owner != null) owner.invalidate();
        }

        @Override
        public void beforeTextChanged(CharSequence text, int start, int count, int after) { }

        @Override
        public void onTextChanged(CharSequence text, int start, int before, int count) {
            invalidateCard();
        }

        @Override
        public void afterTextChanged(Editable text) { }

        @Override
        public boolean onPreDraw() {
            if (!(label.get() instanceof ComponentHost host) || !host.isAttachedToWindow()) {
                onCountdownLost();
                return true;
            }
            // Litho mounts text drawables, so there is no TextWatcher to subscribe to.
            String next = findDurationText(host);
            if (!Objects.equals(lithoText, next)) {
                lithoText = next;
                invalidateCard();
            }
            return true;
        }

        @Override
        public void onViewAttachedToWindow(View view) { }

        @Override
        public void onViewDetachedFromWindow(View view) {
            onCountdownLost();
        }

        private void onCountdownLost() {
            invalidateCard();
            release(null);
        }

        void release(@Nullable View owner) {
            if (owner != null && card.get() != owner) return;

            stopFollowingCountdown();
            restoreNativeTimer();
            card.clear();
        }

        /** The label still belongs to the preview, but its current text is not a countdown. */
        void showNative(View owner) {
            if (card.get() == owner) restoreNativeTimer();
        }

        private void restoreNativeTimer() {
            View timer = hidden.get();
            hidden.clear();
            if (timer != null) timer.setAlpha(savedAlpha);
        }
    }

    /**
     * Draws the duration badge of the app as glass, on the overlay of the root host of the card.
     */
    static final class DurationGlass extends Drawable implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnGlobalLayoutListener {
        private final Glass glass = new Glass();
        private final Paint contentPaint = new Paint();
        private final float[] radii = new float[8];
        private final Rect hostRect = new Rect();
        private final Rect iconRect = new Rect();
        private final Rect badgeRect = new Rect();
        private final RectF rectF = new RectF();
        private final Rect candidate = new Rect();
        private final int[] location = new int[2];
        private final int[] rootLocation = new int[2];
        private WeakReference<ComponentHost> rootRef = new WeakReference<>(null);
        private WeakReference<View> playerBadgeRef = new WeakReference<>(null);
        private WeakReference<View> playerLabelRef = new WeakReference<>(null);
        @Nullable
        private DurationBadge badge;
        @Nullable private Rect inlineTimerEstimate;
        @Nullable private ViewTreeObserver timerMountObserver;

        DurationGlass() {
            contentPaint.setColorFilter(WHITE_CONTENT_COLORS);
        }

        /**
         * Finds the badge of the inline player that shows the time left, at the place of the badge of the card.
         *
         * @param badge The badge of the card, relative to the root host.
         * @return The badge of the player, or null if not found.
         */
        @Nullable
        private View findPlayerBadge(ComponentHost root, RectF badge) {
            root.getLocationInWindow(rootLocation);
            View cached = playerBadgeRef.get();
            View label = playerLabelRef.get();
            boolean cachedInPlace = cached != null && label != null && label.isAttachedToWindow() && label.isShown()
                    && isInside(label, cached) && isPlayerBadge(root, cached, badge);
            if (cachedInPlace && showsDuration(label)) return cached;

            View found = findPlayerBadge(root, root.getRootView(), badge);
            if (found != null) {
                playerBadgeRef = new WeakReference<>(found);
            } else if (!cachedInPlace) {
                playerBadgeRef.clear();
                playerLabelRef.clear();
            }
            return found;
        }

        @Nullable
        private View findPlayerBadge(ComponentHost root, View view, RectF badge) {
            if (view == root || view.getVisibility() != View.VISIBLE) {
                return null;
            }
            if (showsDuration(view)) {
                // The badge is the text with the background of its parent, if the parent is not larger than a badge.
                View badgeView = view;
                while (badgeView.getParent() instanceof View parent && parent != root
                        && isBadgeSized(parent, badge)) {
                    badgeView = parent;
                }
                if (isPlayerBadge(root, badgeView, badge)) {
                    playerLabelRef = new WeakReference<>(view);
                    return badgeView;
                }
            }
            if (view instanceof ViewGroup group) {
                for (int i = 0, count = group.getChildCount(); i < count; i++) {
                    View found = findPlayerBadge(root, group.getChildAt(i), badge);
                    if (found != null) {
                        return found;
                    }
                }
            }
            return null;
        }

        private static boolean showsDuration(View view) {
            if (view instanceof TextView text) {
                CharSequence chars = text.getText();
                return chars != null && FeedVideoCardsPatch.isDurationText(chars.toString().trim());
            }
            return view instanceof ComponentHost host && findDurationText(host) != null;
        }

        private static boolean isBadgeSized(View view, RectF badge) {
            return view.getWidth() <= badge.width() * MAX_BADGE_PART_OF_ESTIMATE
                    && view.getHeight() <= badge.height() * MAX_BADGE_PART_OF_ESTIMATE;
        }

        /**
         * @param badge The card badge, relative to the host at {@link #rootLocation}.
         * @return If the view is a badge of the player over the badge of the card.
         */
        private boolean isPlayerBadge(ComponentHost root, View view, RectF badge) {
            if (!view.isAttachedToWindow() || !view.isShown() || isInside(view, root) || !isBadgeSized(view, badge)) {
                return false;
            }
            view.getLocationInWindow(location);
            candidate.set(location[0] - rootLocation[0], location[1] - rootLocation[1], 0, 0);
            candidate.right = candidate.left + view.getWidth();
            candidate.bottom = candidate.top + view.getHeight();
            final int slop = Math.round(BADGE_PART_SLOP_DP * view.getResources().getDisplayMetrics().density);
            return badge.intersects(candidate.left - slop, candidate.top - slop,
                    candidate.right + slop, candidate.bottom + slop);
        }

        @Override
        public void onViewAttachedToWindow(View view) { }

        @Override
        public void onViewDetachedFromWindow(View view) {
            release((ComponentHost) view);
        }

        void release(ComponentHost root) {
            stopWaitingForTimerMount();
            glass.release();
            inlineTimer.release(root);
        }

        private void waitForTimerMount(ComponentHost root) {
            if (timerMountObserver != null || !root.isAttachedToWindow()) return;

            timerMountObserver = root.getViewTreeObserver();
            timerMountObserver.addOnGlobalLayoutListener(this);
        }

        private void stopWaitingForTimerMount() {
            if (timerMountObserver == null) return;

            if (timerMountObserver.isAlive()) timerMountObserver.removeOnGlobalLayoutListener(this);
            timerMountObserver = null;
        }

        @Override
        public void onGlobalLayout() {
            ComponentHost root = rootRef.get();
            if (root == null || inlineTimerEstimate == null || !FeedVideoCardsPatch.isCardPlayingInline(root)) {
                stopWaitingForTimerMount();
                return;
            }
            rectF.set(inlineTimerEstimate);
            if (!isOverSurfaceView(root, rectF) || (!liquidEnabled() && !isWindowBlurEnabled(root))) {
                stopWaitingForTimerMount();
                inlineTimer.release(root);
                return;
            }
            if (findPlayerBadge(root, rectF) != null) {
                stopWaitingForTimerMount();
                root.invalidate();
            }
        }

        void setBadge(ComponentHost root, @Nullable DurationBadge newBadge, @Nullable Rect timerEstimate) {
            rootRef = new WeakReference<>(root);
            badge = newBadge;
            inlineTimerEstimate = timerEstimate;
            if (newBadge != null) {
                // The text of the badge can change, such as when the card shows another video.
                watch(newBadge.host, root, root, root);
                getRectIn(root, newBadge.host, hostRect);
                Rect bounds = new Rect(newBadge.rect);
                bounds.offset(hostRect.left, hostRect.top);
                if (timerEstimate != null) bounds.union(timerEstimate);
                setBounds(bounds);
            } else {
                setBounds(timerEstimate);
            }
            invalidateSelf();
        }

        /**
         * @return If the host still shows the badge, as when it was found.
         */
        private boolean isShown(ComponentHost root, DurationBadge shown) {
            ComponentHost host = shown.host;
            if (!host.isShown() || !isInside(host, root) || findDurationText(host) == null) {
                return false;
            }
            if (shown.drawables != null) {
                for (Drawable drawable : shown.drawables) {
                    if (drawable.getCallback() != host) {
                        return false;
                    }
                }
            }
            for (View icon : shown.icons) {
                if (!icon.isShown() || icon.getParent() != host) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (isDrawingCopy()) {
                return;
            }
            ComponentHost root = rootRef.get();
            DurationBadge shown = badge;
            final boolean inline = root != null && FeedVideoCardsPatch.isCardPlayingInline(root);
            if (inline && inlineTimerEstimate != null && canvas.isHardwareAccelerated()) {
                rectF.set(inlineTimerEstimate);
                if (isOverSurfaceView(root, rectF)) {
                    drawMirroredInlineTimer(canvas, root);
                    return;
                }
            }
            stopWaitingForTimerMount();
            if (root != null && inlineTimerEstimate != null) inlineTimer.release(root);

            if (root == null || shown == null || !isShown(root, shown)) {
                glass.releaseWindowBlur();
                if (root != null) inlineTimer.release(root);
                return;
            }
            ComponentHost host = shown.host;
            getRectIn(root, host, hostRect);
            shown.getBadgeRect(badgeRect, iconRect);
            if (badgeRect.isEmpty()) {
                glass.releaseWindowBlur();
                inlineTimer.release(root);
                return;
            }
            rectF.set(badgeRect);
            rectF.offset(hostRect.left, hostRect.top);
            final float radius = getCornerRadius(rectF.height());
            Arrays.fill(radii, radius);
            if (!glass.draw(canvas, root, root, rectF, radii, 0, 0, 255, inline, true)) {
                inlineTimer.release(root);
                return;
            }
            if (glass.drewOverVideo) {
                inlineTimer.hide(root, findPlayerBadge(root, rectF));
            } else {
                inlineTimer.release(root);
            }
            final int saveCount = canvas.saveLayer(rectF, contentPaint);
            canvas.translate(hostRect.left, hostRect.top);
            if (shown.drawables == null) {
                drawCopy(canvas, host);
            } else {
                for (Drawable drawable : shown.drawables) {
                    drawable.draw(canvas);
                }
                for (View icon : shown.icons) {
                    getRectIn(host, icon, iconRect);
                    final int iconSaveCount = canvas.save();
                    canvas.translate(iconRect.left, iconRect.top);
                    drawCopy(canvas, icon);
                    canvas.restoreToCount(iconSaveCount);
                }
            }
            canvas.restoreToCount(saveCount);
        }

        private void drawMirroredInlineTimer(Canvas canvas, ComponentHost root) {
            if (!liquidEnabled() && !isWindowBlurEnabled(root)) {
                release(root);
                return;
            }
            View timer = findPlayerBadge(root, rectF);
            if (timer == null) {
                // Keep listening to a mounted label through temporary non-duration text.
                if (playerLabelRef.get() != null) inlineTimer.showNative(root);
                else inlineTimer.release(root);
                glass.releaseWindowBlur();
                waitForTimerMount(root);
                return;
            }
            stopWaitingForTimerMount();
            timer.getLocationInWindow(location);
            final int left = location[0] - rootLocation[0];
            final int top = location[1] - rootLocation[1];
            rectF.set(left, top, left + timer.getWidth(), top + timer.getHeight());
            Arrays.fill(radii, getCornerRadius(rectF.height()));
            if (!isOverSurfaceView(root, rectF)) {
                release(root);
                return;
            }
            if (!glass.draw(canvas, root, root, rectF, radii, 0, 0, 255, true, false)) {
                // Keep the copy listener until the first video frame arrives, but show the native timer meanwhile.
                if (liquidEnabled()) inlineTimer.release(root);
                else release(root);
                return;
            }

            // View.draw replays content without the alpha applied by its parent. Copy the native countdown,
            // which can be on the opposite side from the Litho duration (or present without a Litho duration).
            inlineTimer.hide(root, timer);
            View label = playerLabelRef.get();
            if (label != null) inlineTimer.followCountdown(label);
            final int saveCount = canvas.saveLayer(rectF, contentPaint);
            try {
                canvas.translate(left, top);
                drawCopy(canvas, timer);
            } finally {
                canvas.restoreToCount(saveCount);
            }
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
        }

        @Deprecated
        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    // endregion
}
