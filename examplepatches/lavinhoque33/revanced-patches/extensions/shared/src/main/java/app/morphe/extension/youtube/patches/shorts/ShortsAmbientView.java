/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-01.
 *
 * The glow of the bars of the system follows the Shorts ambient mode of Morphe:
 * Copyright 2026 Morphe, https://github.com/MorpheApp/morphe-patches/pull/5946
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.shorts;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.view.PixelCopy;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Fills the empty areas around the picture of a Short, such as a wide video, and the bars of the system around the
 * page, with a soft glow in the colors of the video. There are three kinds of areas, and all are handled:
 * <ul>
 * <li>Bars of the page: the video surface is smaller than the page. This view is the first child of the Shorts page,
 * under the video, the controls and everything else. The video is a SurfaceView, which punches a hole in the window,
 * so the glow shows only around the video and can never cover it.
 * <li>Bars in the picture: a wide clip posted as a Short gets a surface that fills the page, with black bars drawn
 * into the frame. {@link ShortsBakedBars} finds them in the copy of the frame. The glow of these bars is drawn by
 * {@link BakedLayer}, the child of the page right above the player and below the controls, only over the bars. The
 * captions are drawn by the player, so the layer leaves the windows of the captions free.
 * <li>Bars of the window: the status bar above the page, and the navigation bar of the app and the area behind the
 * system navigation buttons below it. The page cannot draw there, so {@link ShortsAmbientEdges} does, with the same
 * glow: it is made for the whole window and this view hands it over. It is also drawn for a Short that fills the
 * page, which has no empty areas but still has these bars.
 * </ul>
 * Neither view takes touches.
 * <p>
 * Battery use is kept low:
 * <ul>
 * <li>Nothing runs while the page is hidden or the app is in the background, and nothing of the glow stays then.
 * <li>The video is copied as a small picture four times a second while the glow follows it, less often once the
 * picture stands still, as while a Short is paused, and once a second while there is nothing to fill.
 * <li>The glow is drawn again only when its colors visibly change, and nothing is allocated for it after the first
 * capture. Redraws invalidate the glow views and the window only, never the layout.
 * </ul>
 * Main thread only, apart from the blocking copy request, which is made on a worker thread.
 */
@SuppressLint("ViewConstructor")
final class ShortsAmbientView extends View {
    private static final int ROOT_ID = ResourceUtils.getIdIdentifier("reel_watch_fragment_root");

    private static final long ACTIVE_INTERVAL_MS = 250;
    /** Captures in a row that changed nothing visible, from which the interval is {@link #SETTLED_INTERVAL_MS}. */
    private static final int SETTLED_AFTER_CAPTURES = 3;
    private static final long SETTLED_INTERVAL_MS = 500;
    /** The same, from which the picture is taken to stand still and the interval is {@link #STILL_INTERVAL_MS}. */
    private static final int STILL_AFTER_CAPTURES = 8;
    private static final long STILL_INTERVAL_MS = 1_000;
    /** How long to wait before looking at a video without bars again, and before looking for a video again. */
    private static final long SCAN_INTERVAL_MS = 1_000;
    /** Failed copies in a row from which the interval is {@link #STILL_INTERVAL_MS}, as for protected video. */
    private static final int FAILURES_BEFORE_BACKOFF = 5;
    private static final long MIN_CAPTURE_GAP_MS = 200;
    private static final long CAPTURE_TIMEOUT_MS = 2_000;
    private static final long STATS_INTERVAL_MS = 5_000;
    /**
     * The glow of bars in the picture stops this many rows of the copy short of the picture. A row of the copy that is
     * black may still hold the first lines of the picture on its far half, so half a row is left free.
     */
    private static final float SAFETY_ROWS = 0.5f;
    /** The player draws captions in windows of this class, above the video, and under the glow of the bars. */
    private static final String CAPTION_WINDOW_CLASS =
            "com.google.android.libraries.youtube.player.subtitles.ui.SubtitleWindowView";

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    @Nullable
    private static Handler worker;

    /** The Shorts player, which holds the video. */
    private final View player;
    /** Draws the glow over the bars in the picture. It is above the video, so it is not part of this view. */
    private final BakedLayer bakedLayer;
    private final Runnable tick = this::onTick;
    private final Runnable copyRequest = this::requestSurfaceCopy;
    private final Runnable copyFailed = () -> onCopied(PixelCopy.ERROR_UNKNOWN);
    private final PixelCopy.OnPixelCopyFinishedListener copyListener = this::onCopied;
    private final ViewTreeObserver.OnGlobalLayoutListener layoutListener = this::onLayoutPass;
    private final Runnable animationFrame = this::onAnimationFrame;
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Rect glowBounds = new Rect();
    private final Rect captionBounds = new Rect();
    private final int[] location = new int[2];
    private final int[] windowLocation = new int[2];

    private final ShortsBakedBars bars = new ShortsBakedBars();
    private final float[] target = new float[ShortsAmbientLight.GRID_VALUES];
    /** The colors of the glow: the target, followed smoothly. */
    private final float[] colours = new float[ShortsAmbientLight.GRID_VALUES];
    @Nullable
    private Bitmap copy;
    private int[] copyPixels = new int[0];
    private int captureWidth;
    private int captureHeight;
    /** The glow of the whole window, which this view and the bars of the window draw. */
    final ShortsAmbientEdges.Glow glow = new ShortsAmbientEdges.Glow();
    /** The window the glow is handed to, while this view runs. */
    @Nullable
    private View window;

    @Nullable
    private ViewTreeObserver observer;
    private boolean running;
    private boolean hasColours;
    private boolean animationPosted;

    /** The video, and where its surface is on the page. The surface may reach over the edges of the page. */
    @Nullable
    private View video;
    private int surfaceLeft;
    private int surfaceTop;
    private int surfaceRight;
    private int surfaceBottom;
    /** The picture on the surface, without the bars in it, and whether it leaves empty areas on the page. */
    private int pictureLeft;
    private int pictureTop;
    private int pictureRight;
    private int pictureBottom;
    private boolean barsVisible;
    /** Whether the bars of the window have rows to fill around the picture. */
    private boolean edgesVisible;
    private boolean layoutChanged;
    /** Where the caption windows were when the glow of the bars was drawn last. */
    private int captionSignature;

    private boolean captureInFlight;
    @Nullable
    private SurfaceView copySource;
    private long lastCaptureStart;
    private int failures;
    private int quietCaptures;

    private long statsSince;
    private int statsCaptures;
    private int statsRedraws;
    private long statsCopyMs;

    ShortsAmbientView(Context context, View player) {
        super(context);
        this.player = player;
        this.bakedLayer = new BakedLayer(context);
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        setClickable(false);
        setFocusable(false);
    }

    /**
     * Injection point: adds the glow to the page of a Shorts player that was just created.
     *
     * @param player the Shorts player, {@code reel_watch_player}.
     */
    static void install(@Nullable View player) {
        if (player == null || ROOT_ID == 0 || !Settings.SHORTS_AMBIENT_MODE.get()) return;

        try {
            View branch = player;
            View page = player;
            while (page.getId() != ROOT_ID) {
                branch = page;
                if (!(page.getParent() instanceof View parent)) return;
                page = parent;
            }
            if (!(page instanceof ViewGroup group)) return;
            if (group.getChildCount() > 0 && group.getChildAt(0) instanceof ShortsAmbientView) return;

            ShortsAmbientView view = new ShortsAmbientView(group.getContext(), player);
            group.addView(view, 0, matchParent());
            group.addView(view.bakedLayer, group.indexOfChild(branch) + 1, matchParent());
        } catch (Exception ex) {
            Logger.printException(() -> "Could not add the Shorts ambient glow", ex);
        }
    }

    private static ViewGroup.LayoutParams matchParent() {
        return new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    // region Lifecycle

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        syncRunning();
    }

    @Override
    protected void onDetachedFromWindow() {
        stop();
        super.onDetachedFromWindow();
    }

    @Override
    public void onVisibilityAggregated(boolean isVisible) {
        super.onVisibilityAggregated(isVisible);
        syncRunning();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        syncRunning();
    }

    private boolean canRun() {
        return isAttachedToWindow() && getWindowVisibility() == View.VISIBLE && isShown()
                && Settings.SHORTS_AMBIENT_MODE.get();
    }

    private void syncRunning() {
        if (canRun()) {
            start();
        } else {
            stop();
        }
    }

    private void start() {
        if (running) return;

        running = true;
        failures = 0;
        quietCaptures = 0;
        window = getRootView();
        ShortsAmbientEdges.claim(window, glow);
        observer = getViewTreeObserver();
        observer.addOnGlobalLayoutListener(layoutListener);
        scheduleTick(0);
    }

    private void stop() {
        if (!running) return;

        running = false;
        mainHandler.removeCallbacks(tick);
        removeCallbacks(animationFrame);
        animationPosted = false;
        if (observer != null && observer.isAlive()) observer.removeOnGlobalLayoutListener(layoutListener);
        observer = null;
        forgetGlow();
    }

    /** The colors of a Short must not show when the page comes back, nor in the window the page is no longer in. */
    private void forgetGlow() {
        ShortsAmbientEdges.release(window, glow);
        window = null;
        glow.clear();
        hasColours = false;
        barsVisible = false;
        edgesVisible = false;
        invalidate();
        bakedLayer.invalidate();
    }

    private void scheduleTick(long delayMs) {
        mainHandler.removeCallbacks(tick);
        mainHandler.postDelayed(tick, delayMs);
    }

    // endregion

    // region Capture loop

    private void onLayoutPass() {
        if (!running) return;

        invalidateBakedLayerForCaptions();
        if (!refreshGeometry(false)) return;

        redrawGlow();
        if (!captureInFlight) scheduleTick(0);
    }

    private void onTick() {
        if (!running) return;

        if (!canRun()) {
            stop();
            return;
        }

        invalidateBakedLayerForCaptions();
        if (refreshGeometry(true)) redrawGlow();
        if (video == null) {
            updateFadeTarget();
            scheduleTick(SCAN_INTERVAL_MS);
            return;
        }

        long now = SystemClock.uptimeMillis();
        if (captureInFlight) {
            long waited = now - lastCaptureStart;
            if (waited < CAPTURE_TIMEOUT_MS) {
                scheduleTick(CAPTURE_TIMEOUT_MS - waited);
                return;
            }
            captureInFlight = false;
            failures++;
        }

        long gap = MIN_CAPTURE_GAP_MS - (now - lastCaptureStart);
        if (gap > 0) {
            scheduleTick(gap);
            return;
        }
        requestCapture(video, now);
    }

    private void requestCapture(View source, long now) {
        ensureCaptureSize(source);
        lastCaptureStart = now;
        captureInFlight = true;

        if (source instanceof TextureView texture) {
            if (!texture.isAvailable()) {
                onCopied(PixelCopy.ERROR_SOURCE_INVALID);
                return;
            }
            // A TextureView is copied on the main thread, which is cheap for a picture this small.
            texture.getBitmap(copy);
            onCopied(PixelCopy.SUCCESS);
            return;
        }

        copySource = (SurfaceView) source;
        worker().post(copyRequest);
    }

    /** The copy keeps the aspect ratio of the video, so that the rows of its bars map to the rows of the surface. */
    private void ensureCaptureSize(View source) {
        int longest = Math.max(source.getWidth(), source.getHeight());
        int width = ShortsAmbientLight.captureEdge(source.getWidth(), longest);
        int height = ShortsAmbientLight.captureEdge(source.getHeight(), longest);
        if (copy != null && width == captureWidth && height == captureHeight) return;

        captureWidth = width;
        captureHeight = height;
        copy = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        copyPixels = new int[width * height];
        bars.reset(width, height);
    }

    /** Worker thread. Before Android 14 the request blocks until the picture is copied. */
    private void requestSurfaceCopy() {
        SurfaceView source = copySource;
        Bitmap destination = copy;
        try {
            if (source == null || destination == null || !source.getHolder().getSurface().isValid()) {
                mainHandler.post(copyFailed);
                return;
            }
            PixelCopy.request(source, destination, copyListener, mainHandler);
        } catch (IllegalArgumentException ex) {
            // The video surface went away while the request was on its way.
            mainHandler.post(copyFailed);
        }
    }

    private void onCopied(int result) {
        captureInFlight = false;
        if (!running) return;

        boolean changed = false;
        if (result == PixelCopy.SUCCESS && copy != null) {
            failures = 0;
            changed = absorbCopy(copy);
        } else if (failures < FAILURES_BEFORE_BACKOFF) {
            failures++;
        }

        recordCapture(changed);
        scheduleTick(nextInterval(changed));
    }

    /** @return true if the glow changed visibly. */
    private boolean absorbCopy(Bitmap picture) {
        picture.getPixels(copyPixels, 0, captureWidth, 0, 0, captureWidth, captureHeight);

        boolean geometryChanged = updateBakedBars();
        ShortsAmbientLight.averageBlocks(copyPixels, captureWidth, bars.pictureLeft(), bars.pictureTop(),
                bars.pictureRight(), bars.pictureBottom(), target);

        float move = 0f;
        if (!ShortsAmbientLight.isBlackFrame(target)) {
            if (hasColours && !geometryChanged) {
                move = ShortsAmbientLight.glide(colours, target);
            } else {
                // The first colors, and the colors of a picture that has just lost or gained its bars, which the
                // colors so far were not taken from.
                System.arraycopy(target, 0, colours, 0, ShortsAmbientLight.GRID_VALUES);
                hasColours = true;
                move = Float.MAX_VALUE;
            }
        }

        boolean changed = geometryChanged || (showsGlow() && move >= ShortsAmbientLight.VISIBLE_CHANGE);
        if (changed) redrawGlow();
        return changed;
    }

    /** @return true if the bars in the picture, and with them the picture, changed. */
    private boolean updateBakedBars() {
        int event = bars.update(copyPixels, captureWidth, captureHeight);
        if (event == ShortsBakedBars.NO_EVENT) return false;

        if (event == ShortsBakedBars.RELEASED) {
            // The picture reaches into the bars that were covered: stop covering it now, not after a fade.
            glow.restartFade(SystemClock.uptimeMillis());
        }
        layoutPicture();
        Logger.printDebug(() -> "Shorts ambient: bars in the picture "
                + (bars.isLocked() ? "found: " + bars.run(ShortsBakedBars.TOP) + "+"
                + bars.run(ShortsBakedBars.BOTTOM) + " rows, " + bars.run(ShortsBakedBars.LEFT) + "+"
                + bars.run(ShortsBakedBars.RIGHT) + " columns" : "gone"));
        return true;
    }

    private long nextInterval(boolean changed) {
        if (failures >= FAILURES_BEFORE_BACKOFF) return STILL_INTERVAL_MS;
        if (!showsGlow() && !bars.isWatching()) return SCAN_INTERVAL_MS;
        if (bars.isWatching() && !bars.isLocked()) return ACTIVE_INTERVAL_MS;

        if (changed) {
            quietCaptures = 0;
            return ACTIVE_INTERVAL_MS;
        }

        quietCaptures++;
        // Bars in the picture are looked at more often, as the next Short may fill the screen.
        if (quietCaptures >= STILL_AFTER_CAPTURES) return bars.isLocked() ? SETTLED_INTERVAL_MS : STILL_INTERVAL_MS;
        return quietCaptures >= SETTLED_AFTER_CAPTURES ? SETTLED_INTERVAL_MS : ACTIVE_INTERVAL_MS;
    }

    private static Handler worker() {
        if (worker == null) {
            HandlerThread thread = new HandlerThread("ShortsAmbient", Process.THREAD_PRIORITY_BACKGROUND);
            thread.start();
            worker = new Handler(thread.getLooper());
        }
        return worker;
    }

    private void recordCapture(boolean changed) {
        long now = SystemClock.uptimeMillis();
        if (statsSince == 0) statsSince = now;
        statsCaptures++;
        statsCopyMs += now - lastCaptureStart;
        if (changed) statsRedraws++;

        if (now - statsSince < STATS_INTERVAL_MS) return;

        int captures = statsCaptures;
        int redraws = statsRedraws;
        long averageCopyMs = statsCopyMs / captures;
        Logger.printDebug(() -> "Shorts ambient: " + captures + " captures and " + redraws
                + " redraws in " + STATS_INTERVAL_MS + " ms, average copy " + averageCopyMs + " ms");
        statsSince = now;
        statsCaptures = 0;
        statsRedraws = 0;
        statsCopyMs = 0;
    }

    // endregion

    // region Video and glow

    /**
     * Finds the video, where its surface and its picture are on the page and in the window, and whether they leave
     * rows to fill.
     *
     * @param findAgain false to keep the video that was found before, if it is still there.
     * @return true if the glow has to be drawn again.
     */
    private boolean refreshGeometry(boolean findAgain) {
        boolean wasShowing = showsGlow();
        layoutChanged = false;

        if (findAgain || !isUsable(video)) video = findVideo(player, null);
        measureSurface();
        layoutPicture();

        return showsGlow() != wasShowing || (showsGlow() && layoutChanged);
    }

    /** True if there is anything to fill: empty areas of the page, or rows of the bars of the window. */
    private boolean showsGlow() {
        return barsVisible || edgesVisible;
    }

    private static boolean isUsable(@Nullable View view) {
        return view != null && view.isAttachedToWindow() && view.getVisibility() == View.VISIBLE
                && view.getWidth() > 0 && view.getHeight() > 0;
    }

    private void measureSurface() {
        if (video == null || getWidth() <= 0 || getHeight() <= 0) {
            video = null;
            surfaceLeft = 0;
            surfaceTop = 0;
            surfaceRight = 0;
            surfaceBottom = 0;
            return;
        }

        video.getLocationOnScreen(location);
        int videoX = location[0];
        int videoY = location[1];
        getLocationOnScreen(location);

        surfaceLeft = videoX - location[0];
        surfaceTop = videoY - location[1];
        surfaceRight = surfaceLeft + Math.round(video.getWidth() * scaleOf(video, true));
        surfaceBottom = surfaceTop + Math.round(video.getHeight() * scaleOf(video, false));
    }

    /** The scale that a view and its parents give it. The location on screen shows where it starts, not its size. */
    private static float scaleOf(View view, boolean horizontal) {
        float scale = 1f;
        View current = view;
        while (true) {
            scale *= horizontal ? current.getScaleX() : current.getScaleY();
            if (!(current.getParent() instanceof View parent)) return scale;
            current = parent;
        }
    }

    private void layoutPicture() {
        placePicture();
        layoutWindow();
    }

    /** The picture is the surface, less the bars in it, and the empty areas are what the picture leaves of the page. */
    private void placePicture() {
        pictureLeft = surfaceLeft;
        pictureTop = surfaceTop;
        pictureRight = surfaceRight;
        pictureBottom = surfaceBottom;

        if (video == null) {
            barsVisible = false;
            return;
        }

        if (bars.isLocked() && captureWidth > 0 && captureHeight > 0) {
            float stepX = (surfaceRight - surfaceLeft) / (float) captureWidth;
            float stepY = (surfaceBottom - surfaceTop) / (float) captureHeight;
            pictureLeft += barInset(bars.run(ShortsBakedBars.LEFT), stepX);
            pictureTop += barInset(bars.run(ShortsBakedBars.TOP), stepY);
            pictureRight -= barInset(bars.run(ShortsBakedBars.RIGHT), stepX);
            pictureBottom -= barInset(bars.run(ShortsBakedBars.BOTTOM), stepY);
        }

        barsVisible = ShortsAmbientLight.hasBars(getWidth(), getHeight(), pictureLeft, pictureTop, pictureRight,
                pictureBottom);
    }

    private static int barInset(int rows, float step) {
        return rows == 0 ? 0 : Math.round((rows - SAFETY_ROWS) * step);
    }

    /** Places the page, the picture and the bars of the system in the window, which the glow is made for. */
    private void layoutWindow() {
        View root = getRootView();
        int windowWidth = root.getWidth();
        int windowHeight = root.getHeight();
        getLocationInWindow(windowLocation);
        int pageLeft = windowLocation[0];
        int pageTop = windowLocation[1];

        int topBarEnd = ShortsAmbientLight.topBarEnd(pageTop, ShortsSystemBars.statusBarHeight(root));
        int navigationBarHeight = ShortsSystemBars.navigationBarHeight(root);
        int bottomBarStart = ShortsAmbientLight.bottomBarStart(pageTop + getHeight(), windowHeight,
                navigationBarHeight);
        int systemNavStart = ShortsAmbientLight.systemNavStart(windowHeight, navigationBarHeight);
        boolean hasPicture = video != null && pictureRight > pictureLeft && pictureBottom > pictureTop;
        edgesVisible = hasPicture && ShortsAmbientLight.hasBarRows(windowHeight, topBarEnd, bottomBarStart);

        layoutChanged |= glow.setLayout(windowWidth, windowHeight, pageLeft, pageTop, pageLeft + pictureLeft,
                pageTop + pictureTop, pageLeft + pictureRight, pageTop + pictureBottom, topBarEnd, bottomBarStart,
                systemNavStart);
    }

    /** The largest shown video view in the player. Plain SurfaceView subclasses draw something besides the video. */
    @Nullable
    private static View findVideo(View view, @Nullable View best) {
        if (view.getVisibility() != View.VISIBLE) return best;

        if (view.getClass() == SurfaceView.class || view instanceof TextureView) {
            boolean larger = best == null || (long) view.getWidth() * view.getHeight()
                    > (long) best.getWidth() * best.getHeight();
            return larger && view.getWidth() > 0 && view.getHeight() > 0 ? view : best;
        }

        if (view instanceof ViewGroup group) {
            for (int index = 0, count = group.getChildCount(); index < count; index++) {
                best = findVideo(group.getChildAt(index), best);
            }
        }
        return best;
    }

    /** Draws the glow again for the colors and the place of the picture that are known now. */
    private void redrawGlow() {
        if (hasColours && showsGlow() && glow.windowWidth > 0 && glow.windowHeight > 0) {
            renderGlow();
        }
        updateFadeTarget();
        invalidateLayers();
    }

    private void renderGlow() {
        int width = glow.windowWidth;
        int height = glow.windowHeight;
        int longest = Math.max(width, height);
        int glowWidth = ShortsAmbientLight.glowEdge(width, longest);
        int glowHeight = ShortsAmbientLight.glowEdge(height, longest);
        int[] pixels = glow.beginPicture(glowWidth, glowHeight);

        Rect picture = glow.picture;
        ShortsAmbientLight.renderGlow(colours, width, height, picture.left, picture.top, picture.right,
                picture.bottom, glow.topBarEnd, glow.bottomBarStart, pixels, glowWidth, glowHeight);
        glow.finishPicture();
    }

    private void updateFadeTarget() {
        float wanted = showsGlow() && hasColours && Settings.SHORTS_AMBIENT_MODE.get() ? 1f : 0f;
        if (glow.setFadeTarget(wanted, SystemClock.uptimeMillis())) invalidateLayers();
    }

    /** Only the glow views and the window are invalidated: the redraw does not reach the layout. */
    private void invalidateLayers() {
        invalidate();
        bakedLayer.invalidate();
        ShortsAmbientEdges.invalidate(window);
    }

    // endregion

    // region Drawing

    private void stepFade() {
        if (!glow.stepFade(SystemClock.uptimeMillis()) || animationPosted) return;

        animationPosted = true;
        postOnAnimation(animationFrame);
    }

    private void onAnimationFrame() {
        animationPosted = false;
        invalidateLayers();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        stepFade();
        if (!glow.isShowing()) return;

        // The glow is made for the whole window. Only the part of it that is over the page is drawn here.
        paint.setAlpha(glow.alpha());
        glow.windowBounds(glowBounds, glow.pageLeft, glow.pageTop);
        canvas.save();
        canvas.clipRect(0, 0, getWidth(), getHeight());
        canvas.drawBitmap(glow.bitmap, null, glowBounds, paint);
        canvas.restore();
    }

    /** Draws the glow over the bars in the picture, and over nothing else. */
    private void drawBakedBars(Canvas canvas) {
        stepFade();
        if (!bars.isLocked() || !glow.isShowing()) return;

        paint.setAlpha(glow.alpha());
        glow.windowBounds(glowBounds, glow.pageLeft, glow.pageTop);
        canvas.save();
        canvas.clipRect(surfaceLeft, surfaceTop, surfaceRight, surfaceBottom);
        canvas.clipOutRect(pictureLeft, pictureTop, pictureRight, pictureBottom);
        getLocationInWindow(windowLocation);
        captionSignature = scanCaptions(canvas, player);
        canvas.drawBitmap(glow.bitmap, null, glowBounds, paint);
        canvas.restore();
    }

    /** The layer is above the captions, so it has to be drawn again when a caption window appears or moves. */
    private void invalidateBakedLayerForCaptions() {
        if (!bars.isLocked()) return;

        getLocationInWindow(windowLocation);
        int signature = scanCaptions(null, player);
        if (signature != captionSignature) {
            captionSignature = signature;
            bakedLayer.invalidate();
        }
    }

    /**
     * Visits the shown caption windows of the player.
     *
     * @param canvas the canvas to cut the windows out of, or null to only look at them.
     * @return a number that changes when a window appears, goes or moves.
     */
    private int scanCaptions(@Nullable Canvas canvas, View view) {
        if (view.getVisibility() != View.VISIBLE) return 0;

        if (CAPTION_WINDOW_CLASS.equals(view.getClass().getName())) {
            if (!view.getGlobalVisibleRect(captionBounds)) return 0;

            captionBounds.offset(-windowLocation[0], -windowLocation[1]);
            if (canvas != null) canvas.clipOutRect(captionBounds);
            return ((captionBounds.left * 31 + captionBounds.top) * 31 + captionBounds.right) * 31
                    + captionBounds.bottom;
        }

        int signature = 0;
        if (view instanceof ViewGroup group) {
            for (int index = 0, count = group.getChildCount(); index < count; index++) {
                signature = signature * 17 + scanCaptions(canvas, group.getChildAt(index));
            }
        }
        return signature;
    }

    /** The view above the video, under the controls, that shows the glow over the bars in the picture. */
    @SuppressLint("ViewConstructor")
    private final class BakedLayer extends View {
        BakedLayer(Context context) {
            super(context);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            setClickable(false);
            setFocusable(false);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            drawBakedBars(canvas);
        }
    }

    // endregion
}
