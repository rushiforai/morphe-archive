/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7239
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Copyright (C) 2026 lavin33
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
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
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.annotation.ChecksSdkIntAtLeast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.settings.preference.SeekBarPreference;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.ui.TranslucentDrawable;
import app.morphe.extension.shared.ui.WindowListeners;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassEngine;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassLiveViews;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassSettings;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Turns on the frosted top bar YouTube has for the Home feed: the feed scrolls behind the top bar and the
 * status bar, and is shown blurred through them. The other pages keep their top bar.
 */
@SuppressWarnings("unused")
public final class GlassTopBarPatch {

    /**
     * The feed behind the top bar, blurred, below the tint of the glass. It is drawn in place of the blur of the app,
     * so it is recorded in the same frame as the feed and leaves out the videos that play in it
     * ({@link LiquidGlassLiveViews}).
     */
    @RequiresApi(Build.VERSION_CODES.S)
    public static final class GlassTopBarDrawable extends TranslucentDrawable {
        /**
         * About the radius of the app.
         */
        private static final float BLUR_RADIUS = Dim.dp20;

        /**
         * More of the feed is blurred than is shown, so what scrolls below the top bar does not appear in the blur
         * all at once.
         */
        private static final int BLUR_MARGIN = Dim.dp40;

        /**
         * Falls off slowly at the start and faster at the end, so the glass has no visible edge and leaves no thin
         * haze below it.
         */
        private static final int[] FADE_COLORS = {
                Color.BLACK, 0xF5000000, 0xD6000000, 0xA6000000, 0x6A000000, 0x2B000000, Color.TRANSPARENT
        };

        private final WeakReference<View> backdropRef;
        /**
         * The view behind the backdrop, which holds the feed.
         */
        private WeakReference<View> sourceRef = new WeakReference<>(null);
        private final RenderNode blur = new RenderNode("GlassTopBar");
        private final LiquidGlassLiveViews liveViews = new LiquidGlassLiveViews();
        private final Rect blurBounds = new Rect();
        private final Paint fadePaint = new Paint();
        private final int[] backdropLocation = new int[2];
        private final int[] sourceLocation = new int[2];

        private final LiquidGlassEngine.Surface surface = LIQUID ? new LiquidGlassEngine.Surface() : null;
        private final LiquidGlassEngine.Params look = LIQUID ? new LiquidGlassEngine.Params() : null;
        private final RectF shape = LIQUID ? new RectF() : null;
        private final Rect area = LIQUID ? new Rect() : null;
        private final LiquidGlassEngine.Backdrop feed = LIQUID ? canvas -> canvas.drawRenderNode(blur) : null;
        private boolean blurred;
        private int fadeBottom = -1;
        private int sourceStateHash;

        GlassTopBarDrawable(View backdrop) {
            backdropRef = new WeakReference<>(backdrop);
            fadePaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
            if (!LIQUID) setBlurEffect();

            ViewTreeObserver.OnScrollChangedListener scrollListener = () -> {
                if (backdrop.getBackground() != null && backdrop.isShown()) backdrop.invalidate();
            };
            ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
                invalidateIfSourceChanged();
                return true;
            };
            WindowListeners.addWhileAttached(backdrop,
                    observer -> {
                        observer.addOnScrollChangedListener(scrollListener);
                        observer.addOnPreDrawListener(preDrawListener);
                    },
                    observer -> {
                        observer.removeOnScrollChangedListener(scrollListener);
                        observer.removeOnPreDrawListener(preDrawListener);
                        // Lets go of the views of the feed.
                        discardBlur();
                    });
        }

        void setSource(View source) {
            if (sourceRef.get() == source) return;
            sourceRef = new WeakReference<>(source);
            // The page-light wrapper can outlive a feed at the very same position.
            discardBlur();
            View backdrop = backdropRef.get();
            if (backdrop != null) backdrop.invalidate();
        }

        private void discardBlur() {
            blur.discardDisplayList();
            liveViews.clear();
            blurBounds.setEmpty();
        }

        @Override
        protected void onBoundsChange(@NonNull Rect bounds) {
            if (!blurBounds.isEmpty() && !matchesSize(bounds)) {
                discardBlur();
                invalidateSelf();
            }
        }

        private boolean matchesSize(Rect bounds) {
            return blur.getWidth() == bounds.right && blur.getHeight() == bounds.bottom + BLUR_MARGIN;
        }

        private void setBlurEffect() {
            blurred = true;
            // The edge of the feed at the top of the screen is mirrored, or a single line of it would color the blur.
            blur.setRenderEffect(RenderEffect.createBlurEffect(BLUR_RADIUS, BLUR_RADIUS, Shader.TileMode.MIRROR));
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            draw(canvas, null);
        }

        /**
         * @param pageGlow Draws the glow of the page in the bounds. Null if the page does not glow.
         */
        public void draw(Canvas canvas, @Nullable BiConsumer<Canvas, Rect> pageGlow) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) return;

            boolean recorded = false;
            if (canvas.isHardwareAccelerated()) {
                try {
                    recorded = LiquidGlassLiveViews.isRecording() ? hasLastBlur(bounds) : recordBlur(bounds, pageGlow);
                    if (recorded && LIQUID && drawLiquid(canvas, bounds)) return;
                } catch (RuntimeException ex) {
                    Logger.printException(() -> "Glass top bar draw failure", ex);
                }
            }

            final int saveCount = FADE
                    ? canvas.saveLayer(bounds.left, bounds.top, bounds.right, bounds.bottom, null)
                    : canvas.save();
            canvas.clipRect(bounds);

            if (recorded) {
                if (!blurred) setBlurEffect();
                canvas.drawRenderNode(blur);
            } else {
                drawPage(canvas, bounds, pageGlow);
            }

            if (recorded && TINT_ALPHA > 0) {
                final int tintLayer = canvas.saveLayerAlpha(
                        bounds.left, bounds.top, bounds.right, bounds.bottom, TINT_ALPHA);
                drawPage(canvas, bounds, pageGlow);
                canvas.restoreToCount(tintLayer);
            }

            if (FADE) {
                if (fadeBottom != bounds.bottom) {
                    fadeBottom = bounds.bottom;
                    fadePaint.setShader(new LinearGradient(0, fadeBottom - FADE_HEIGHT, 0, fadeBottom,
                            FADE_COLORS, null, Shader.TileMode.CLAMP));
                }
                canvas.drawRect(bounds, fadePaint);
            }
            canvas.restoreToCount(saveCount);
        }

        private boolean drawLiquid(Canvas canvas, Rect bounds) {
            View backdrop = backdropRef.get();
            if (backdrop == null) return false;
            if (blurred) {
                blur.setRenderEffect(null);
                blurred = false;
            }

            final float density = backdrop.getResources().getDisplayMetrics().density;
            look.setLook(LiquidGlassEngine.Style.BAR, bounds.bottom, density);
            look.setRadius(0);
            look.frostPx = 5 * density;
            look.isDark = BaseThemeUtils.isDarkModeEnabled();
            look.tintColor = BaseThemeUtils.getAppBackgroundColor();
            look.contrastTint = 0.55f * LiquidGlassSettings.READABILITY_TINT;
            look.tintAlpha = Math.min(0.78f, LiquidGlassSettings.TINT);

            // Extend the other three edges off screen so only the bottom edge refracts the feed.
            shape.set(-look.bandPx, -bounds.bottom, bounds.right + look.bandPx, bounds.bottom);
            look.getArea(shape, density, area);
            return area.intersect(blurBounds) && surface.render(canvas, shape, area, density, look, feed);
        }

        private static void drawPage(Canvas canvas, Rect bounds, @Nullable BiConsumer<Canvas, Rect> pageGlow) {
            canvas.drawColor(BaseThemeUtils.getAppBackgroundColor());
            if (pageGlow != null) pageGlow.accept(canvas, bounds);
        }

        /**
         * Another blurred backdrop that draws this view keeps the last blur. If that is missing or has another size,
         * this view is drawn again by itself, as it would otherwise stay as it is drawn now.
         *
         * @return If the last blur can be drawn.
         */
        boolean hasLastBlur(Rect bounds) {
            if (blur.hasDisplayList() && matchesSize(bounds)) return true;
            View backdrop = backdropRef.get();
            if (backdrop != null) backdrop.postInvalidateOnAnimation();
            return false;
        }

        /**
         * @return If the blur can be drawn.
         */
        private boolean recordBlur(Rect bounds, @Nullable BiConsumer<Canvas, Rect> pageGlow) {
            View backdrop = backdropRef.get();
            View source = sourceRef.get();
            if (backdrop == null || source == null || !(source.getParent() instanceof View sourceParent)) return false;

            backdrop.getLocationInWindow(backdropLocation);
            sourceParent.getLocationInWindow(sourceLocation);

            blurBounds.set(0, 0, bounds.right, bounds.bottom + BLUR_MARGIN);
            blur.setPosition(blurBounds);
            RecordingCanvas recording = blur.beginRecording(blurBounds.right, blurBounds.bottom);
            try {
                // The feed is transparent around its videos, where the feed itself would show through.
                drawPage(recording, blurBounds, pageGlow);
                recording.translate(
                        sourceLocation[0] - backdropLocation[0] - sourceParent.getScrollX(),
                        sourceLocation[1] - backdropLocation[1] - sourceParent.getScrollY());
                liveViews.draw(recording, source);
            } finally {
                blur.endRecording();
            }
            if (blurred && Build.VERSION.SDK_INT == Build.VERSION_CODES.S) setBlurEffect();
            return true;
        }

        /**
         * The blur shows the views of the feed as they are, but not those copied into it because a video plays in them.
         */
        private void invalidateIfSourceChanged() {
            try {
                View backdrop = backdropRef.get();
                View source = sourceRef.get();
                // The background is null while the top bar is not glass. The glow of the page can wrap this drawable.
                if (backdrop == null || source == null || backdrop.getBackground() == null
                        || !backdrop.isShown()) return;

                source.getLocationInWindow(sourceLocation);
                backdrop.getLocationInWindow(backdropLocation);
                int stateHash = LiquidGlassLiveViews.liveStateHash(source);
                stateHash = 31 * stateHash + source.getWidth();
                stateHash = 31 * stateHash + source.getHeight();
                stateHash = 31 * stateHash + sourceLocation[0] - backdropLocation[0];
                stateHash = 31 * stateHash + sourceLocation[1] - backdropLocation[1];
                if (sourceStateHash != stateHash) {
                    sourceStateHash = stateHash;
                    discardBlur();
                    backdrop.invalidate();
                } else {
                    liveViews.refreshBackgrounds();
                }
            } catch (Exception ex) {
                Logger.printException(() -> "Glass top bar source failure", ex);
            }
        }
    }

    @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
    private static final boolean ENABLED = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            && isPatchIncluded() && Settings.TOP_BAR_GLASS.get();

    private static final boolean LIQUID = ENABLED && LiquidGlassSettings.TOP_BAR;
    private static final boolean FADE = ENABLED && !LIQUID && Settings.TOP_BAR_GLASS_FADE.get();

    /**
     * The end of the glass that fades out. Starts a little above the end of the top bar, below the chips.
     */
    private static final int FADE_HEIGHT = Dim.dp28;

    /**
     * How far the glass goes on below the top bar to fade out, at most.
     */
    private static final int FADE_BELOW_TOP_BAR = Dim.dp16;

    private static final int TINT_ALPHA = Math.round(
            SeekBarPreference.clampToRange(Settings.TOP_BAR_GLASS_OPACITY) * 255 / 100f);

    /**
     * If the page shown has the glass top bar.
     */
    private static volatile boolean topBarGlass;

    /**
     * The glass of the view each frosted backdrop is drawn in.
     */
    private static final Map<View, GlassTopBarDrawable> glassOfBackdrops = new WeakHashMap<>();

    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    /**
     * Injection point.
     */
    public static boolean isEnabled() {
        return ENABLED;
    }

    /**
     * @return If the page shown has the glass top bar, so nothing opaque can be drawn over it.
     */
    public static boolean isTopBarGlass() {
        return topBarGlass;
    }

    /**
     * Injection point.
     * <p>
     * Called before the app gives the top bar another background.
     * If it is a frosted one, {@link #onFrostedTopBarShown()} is called next.
     */
    public static void onTopBarChanged() {
        topBarGlass = false;
    }

    /**
     * Injection point.
     */
    public static void onFrostedTopBarShown() {
        topBarGlass = ENABLED;
    }

    /**
     * Injection point.
     */
    public static boolean useTranslucentTopBar(boolean original) {
        return ENABLED || original;
    }

    /**
     * Injection point.
     * <p>
     * The same flag makes the top bar of a channel transparent, so it is turned on only for a glass top bar.
     */
    public static boolean useFrostedTopBar(boolean original) {
        return topBarGlass || original;
    }

    /**
     * Injection point.
     * <p>
     * The other ways of the app to draw the frosted top bar, which are replaced by {@link GlassTopBarDrawable}.
     */
    public static boolean useTopBarStyle(boolean original) {
        return !ENABLED && original;
    }

    /**
     * Injection point.
     *
     * @param original Where the top bar ends.
     */
    public static int getGlassBottom(int original) {
        // Without a status bar above it, the top bar is scrolled away completely, and no glass can stay behind.
        return FADE ? original + Math.min(original, FADE_BELOW_TOP_BAR) : original;
    }

    /**
     * Injection point.
     *
     * @param backdrop The view the glass is the background of.
     * @param source   The view behind it.
     */
    public static void setGlassSource(View backdrop, View source) {
        if (ENABLED) {
            glassOfBackdrops.computeIfAbsent(backdrop, GlassTopBarDrawable::new).setSource(source);
        }
    }

    /**
     * Injection point.
     *
     * @param background The blur of the app, set each time the feed is scrolled, or null at the top of the feed.
     */
    public static void setGlassBackground(View backdrop, @Nullable Drawable background) {
        if (ENABLED) {
            GlassTopBarDrawable glass = glassOfBackdrops.get(backdrop);
            if (glass != null && background == null) {
                glass.discardBlur();
            } else if (glass != null) {
                // Keep an active page-light wrapper around the same drawable.
                if (glass.getCallback() != null && glass.getCallback() == backdrop.getBackground()) return;
                background = glass;
            }
        }
        backdrop.setBackground(background);
    }
}
