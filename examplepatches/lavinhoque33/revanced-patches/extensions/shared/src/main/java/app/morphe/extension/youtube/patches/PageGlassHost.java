/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7(b) and 7(c) terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Copyright (C) 2026 lavin33
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.BaseThemeUtils;

import app.morphe.extension.shared.ui.glass.GlassCapsuleDrawable;
import app.morphe.extension.youtube.patches.GlassPlayerControlsPatch.VideoCopy;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassBackdrop;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassEngine;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassLiveViews;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassSettings;
import app.morphe.extension.youtube.shared.VideoSurfaces;

/**
 * Draws the page behind a view as its glass, blurred. The page is any view that is drawn
 * before the view, with a copy of the video that plays in it.
 */
@RequiresApi(Build.VERSION_CODES.S)
class PageGlassHost implements GlassCapsuleDrawable.Host, View.OnAttachStateChangeListener,
        ViewTreeObserver.OnScrollChangedListener, ViewTreeObserver.OnPreDrawListener {
    private final View glass;
    private final VideoBehind video;
    private final boolean liquid;
    private final boolean refresh;
    private final int[] location = new int[2];
    private GlassCapsuleDrawable background;
    private int lastX;
    private int lastY;
    private final Rect area = new Rect();
    private LiquidGlassBackdrop backdrop;
    private LiquidGlassEngine.Surface surface;
    private LiquidGlassEngine.Params look;
    private Path clip;
    private Paint fill;
    private boolean failed;
    private boolean redrawOnShow;

    PageGlassHost(View glass, boolean refresh) {
        this.glass = glass;
        this.refresh = refresh;
        liquid = refresh ? LiquidGlassSettings.REFRESH_INDICATOR : LiquidGlassSettings.MINIPLAYER_TAB;
        video = new VideoBehind(glass);
        glass.forceHasOverlappingRendering(false);
    }

    void install() {
        background = new GlassCapsuleDrawable(glass, this, 1);
        glass.setBackground(background);
        glass.addOnAttachStateChangeListener(this);
        if (glass.isAttachedToWindow()) onViewAttachedToWindow(glass);
    }

    @Override
    public void onViewAttachedToWindow(View view) {
        if (view.getBackground() != background) {
            view.removeOnAttachStateChangeListener(this);
            return;
        }
        ViewTreeObserver observer = view.getViewTreeObserver();
        observer.addOnScrollChangedListener(this);
        observer.addOnPreDrawListener(this);
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        ViewTreeObserver observer = view.getViewTreeObserver();
        observer.removeOnScrollChangedListener(this);
        observer.removeOnPreDrawListener(this);
        release();
    }

    @Override
    public void onScrollChanged() {
        if (!failed && glass.isShown()) glass.invalidate();
    }

    @Override
    public boolean onPreDraw() {
        if (glass.getBackground() != background) {
            // A new stock tab background can be installed during layout, without detaching the tab.
            onViewDetachedFromWindow(glass);
            glass.removeOnAttachStateChangeListener(this);
            return true;
        }
        if (failed || !glass.isShown() || GlassPlayerControlsPatch.getShownAlpha(255, glass, null) == 0) {
            release();
            return true;
        }

        // A translated tab can move without its background being drawn again.
        glass.getLocationInWindow(location);
        boolean moved = lastX != location[0] || lastY != location[1];
        lastX = location[0];
        lastY = location[1];
        if (lastX >= glass.getRootView().getWidth() || lastX + glass.getWidth() <= 0) {
            release();
            return true;
        }
        video.update();
        try {
            if (moved || redrawOnShow || (backdrop != null && backdrop.isOutdated(glass))) {
                redrawOnShow = false;
                glass.invalidate();
            }
        } catch (RuntimeException ex) {
            disableBackdrop(ex);
            glass.invalidate();
        }
        return true;
    }

    private void release() {
        if (backdrop == null) return;
        redrawOnShow = true;
        backdrop.clear();
        backdrop = null;
        surface = null;
        look = null;
    }

    @Override
    public void getCapsule(Rect bounds, RectF capsule) {
        capsule.set(bounds);
        if (refresh) return;

        // Center the tab lens on the screen edge, so it cannot pull in black from beyond the window.
        glass.getLocationInWindow(location);
        final int hiddenLeft = Math.max(0, -location[0]);
        final int hiddenRight = Math.max(0, location[0] + glass.getWidth() - glass.getRootView().getWidth());
        final int shown = Math.max(0, glass.getWidth() - hiddenLeft - hiddenRight);
        capsule.left += Math.max(0, hiddenLeft - shown);
        capsule.right -= Math.max(0, hiddenRight - shown);
    }

    @Override
    public boolean hasShadow() {
        return false;
    }

    @Nullable
    @Override
    public View getSelectedTabView() {
        return null;
    }

    @Override
    public boolean drawCapsule(GlassCapsuleDrawable drawable, Canvas canvas, RectF capsule) {
        if (failed || !canvas.isHardwareAccelerated() || LiquidGlassLiveViews.isRecording()) return false;
        try {
            if (backdrop == null) backdrop = new LiquidGlassBackdrop(refresh, video);
            boolean refract = liquid && LiquidGlassEngine.SUPPORTED;
            backdrop.setBlurred(!refract);
            backdrop.update(glass);
            if (!liquid) return false;

            if (surface == null) {
                surface = new LiquidGlassEngine.Surface();
                look = new LiquidGlassEngine.Params();
            }
            float density = glass.getResources().getDisplayMetrics().density;
            look.setLook(LiquidGlassEngine.Style.BAR, capsule.height(), density);
            look.setRadius(Math.min(getCornerRadius(capsule), capsule.width() / 2));
            look.isDark = BaseThemeUtils.isDarkModeEnabled();
            look.tintColor = BaseThemeUtils.getAppBackgroundColor();
            look.tintAlpha = Math.min(0.78f, LiquidGlassSettings.TINT);
            look.contrastTint = 0.55f * LiquidGlassSettings.READABILITY_TINT;
            look.lensMode = true;
            look.getArea(capsule, density, area);
            if (refract && surface.render(canvas, capsule, area, density, look, backdrop)) return true;
            backdrop.setBlurred(true);
            drawSimpleLiquid(canvas, capsule, density);
            return true;
        } catch (RuntimeException ex) {
            disableBackdrop(ex);
        }
        return false;
    }

    private void disableBackdrop(RuntimeException ex) {
        failed = true;
        release();
        Logger.printException(() -> "Page glass backdrop failure", ex);
    }

    /** Android 12 and shader fallback: keep the blurred page, tint and rim, without refraction. */
    private void drawSimpleLiquid(Canvas canvas, RectF capsule, float density) {
        final float radius = look.topRadius;
        if (clip == null) {
            clip = new Path();
            fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        }
        clip.rewind();
        clip.addRoundRect(capsule, radius, radius, Path.Direction.CW);
        int save = canvas.save();
        try {
            canvas.clipPath(clip);
            backdrop.draw(canvas);
        } finally {
            canvas.restoreToCount(save);
        }
        fill.setColor(LiquidGlassEngine.withAlpha(look.tintColor, look.tintAlpha));
        canvas.drawRoundRect(capsule, radius, radius, fill);
        LiquidGlassEngine.drawFinish(canvas, capsule, radius, look.isDark, false, look.glossScale, 1, 1, density);
    }

    @Override
    public void drawBackdrop(Canvas canvas) {
        if (backdrop == null || !canvas.isHardwareAccelerated() || LiquidGlassLiveViews.isRecording()) {
            canvas.drawColor(BaseThemeUtils.getAppBackgroundColor());
        } else {
            backdrop.draw(canvas);
        }
    }

    /**
     * Draws a copy of the video behind the glass, such as a Short that plays above its comments. The video is on a
     * surface of its own, which the glass cannot draw, and would be black behind it.
     */
    @RequiresApi(Build.VERSION_CODES.S)
    private static final class VideoBehind implements LiquidGlassLiveViews.SurfaceDrawer, VideoCopy.User {
        private final View glass;
        private final Rect destination = new Rect();
        private final Matrix matrix = new Matrix();
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        /**
         * Where the video is, relative to the glass.
         */
        private final RectF bounds = new RectF();
        private final RectF newBounds = new RectF();
        /**
         * The part of the glass that is in the window, relative to the glass.
         */
        private final RectF shown = new RectF();
        private WeakReference<View> videoRef = new WeakReference<>(null);
        private int copies;

        VideoBehind(View glass) {
            this.glass = glass;
        }

        /**
         * Called before each frame. Draws the glass again if another video is behind the glass, or if it moved.
         */
        void update() {
            try {
                View video = updateShownPart()
                        ? VideoSurfaces.findLargestSurface(glass.getRootView(), this::getAreaBehind)
                        : null;
                if (video == null) {
                    newBounds.setEmpty();
                } else {
                    VideoCopy.getVideoRect(glass, video, matrix, newBounds);
                    // The video changes while the view is not drawn again.
                    VideoCopy.PAGE.keepCopying(this, video);
                }
                if (video != videoRef.get() || !newBounds.equals(bounds)) {
                    videoRef = new WeakReference<>(video);
                    bounds.set(newBounds);
                    glass.invalidate();
                }
            } catch (Exception ex) {
                Logger.printException(() -> "Page glass video failure", ex);
            }
        }

        /**
         * @return If any of the glass is in the window.
         */
        private boolean updateShownPart() {
            VideoCopy.getVideoRect(glass, glass.getRootView(), matrix, shown);
            return shown.intersect(0, 0, glass.getWidth(), glass.getHeight());
        }

        /**
         * A video beside the window is not seen through the glass, such as the video of a hidden miniplayer behind
         * its tab. Copying it would draw the glass again and again for nothing.
         *
         * @return How much of the glass that is in the window is over the video.
         */
        private long getAreaBehind(View video) {
            VideoCopy.getVideoRect(glass, video, matrix, newBounds);
            return newBounds.intersect(shown)
                    ? (long) Math.ceil(newBounds.width() * newBounds.height()) : 0;
        }

        @Override
        public void drawSurface(Canvas canvas, View surfaceView) {
            if (surfaceView != videoRef.get()) return;

            Bitmap copy = VideoCopy.PAGE.get(this, surfaceView);
            if (copy != null) {
                destination.set(0, 0, surfaceView.getWidth(), surfaceView.getHeight());
                canvas.drawBitmap(copy, null, destination, paint);
            }
        }

        @Override
        public int stateHash() {
            return 31 * bounds.hashCode() + copies;
        }

        @Override
        public void onVideoCopied() {
            copies++;
            glass.invalidate();
        }
    }
}
