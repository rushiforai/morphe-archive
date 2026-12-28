/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.liquidglass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.ui.WindowListeners;
import app.morphe.extension.shared.ui.glass.GlassCapsuleDrawable;
import app.morphe.extension.shared.ui.glass.GlassNavigationBarLayout;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassEngine.Params;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassEngine.Surface;

/**
 * A liquid navigation bar or miniplayer. It redraws when it changes or when the copy of the page
 * behind it is outdated, as the pages move in that copy by themselves.
 */
public final class LiquidGlassCapsule {
    public enum Kind { NAVIGATION, MINIPLAYER }

    static final int TINT_DARK = 0xFF1A1C22;
    static final int TINT_LIGHT = 0xFFFFFFFF;
    private static final int TINT_DARK_PLAYER = 0xFF12141A;
    /**
     * The least tint over a dark player, with the default opacity.
     */
    private static final float DARK_PLAYER_TINT = 0.31f;
    private static final float CONTRAST_TINT = 0.55f;
    private static final int ICON_COLOR_DARK = Color.WHITE;
    private static final int ICON_COLOR_LIGHT = 0xFF0F172A;

    /**
     * Room between the capsule and the search button, and between them and the edges of the screen.
     */
    private static final float SEARCH_GAP_DP = 9;
    private static final float SEARCH_MARGIN_DP = 12;
    /**
     * The search button is left out of a bar that has less room than this for the other buttons.
     */
    private static final float MIN_BUTTONS_WIDTH_DP = 120;
    /**
     * How small the other buttons get to make room for the search button.
     */
    private static final float MIN_BUTTONS_SCALE = 0.78f;
    private static final float MIN_BUTTONS_SCALE_Y = 0.88f;
    private static final float PRESSED_SCALE = 0.90f;

    private static final float BUBBLE_INSET_DP = 4;
    private static final float TOUCH_GLOW = 0.85f;
    private static final int FALLBACK_SHADOW_LAYERS = 4;

    private static final Params PARAMS = new Params();
    private static final Rect AREA = new Rect();
    private static final RectF SCRATCH = new RectF();
    private static final Path CLIP = new Path();
    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint ICON = new Paint(Paint.ANTI_ALIAS_FLAG);

    static {
        ICON.setStyle(Paint.Style.STROKE);
        ICON.setStrokeCap(Paint.Cap.ROUND);
    }

    private final Surface surface = new Surface();
    private final Surface searchSurface;
    private final LiquidGlassBubble bubble;
    private final RectF bubbleBounds;
    private final boolean navigation;
    private ViewTreeObserver observer;
    private ViewTreeObserver.OnPreDrawListener listener;
    /**
     * The page behind the glass, or null before Android 13.
     */
    @Nullable
    private final LiquidGlassBackdrop backdrop;
    /**
     * If the glass on the screen was last drawn with the page behind it.
     */
    private boolean showsBackdrop;

    /**
     * The touches of the navigation bar.
     */
    final LiquidGlassTabLens lens;

    /**
     * The glass and the search button in the view, as they were last drawn. The glass is empty if the navigation bar
     * is no longer drawn as a capsule, and the search button is empty if it is not shown.
     */
    final RectF capsule = new RectF();
    final RectF search = new RectF();
    boolean searchPressed;
    private float buttonsScale = 1;

    boolean isDark;
    float rimScale;
    private float cornerRadius;
    /**
     * If the glass is over a player that is always dark, with black around the glass.
     */
    private boolean overDarkPlayer;

    public LiquidGlassCapsule(View view, Kind kind) {
        this(view, kind, kind == Kind.NAVIGATION && LiquidGlassSettings.HOLD_DRAG_TABS);
    }

    LiquidGlassCapsule(View bar, Kind kind, boolean holdDragTabs) {
        navigation = kind == Kind.NAVIGATION;
        searchSurface = navigation ? new Surface() : null;
        bubble = navigation ? new LiquidGlassBubble() : null;
        bubbleBounds = navigation ? new RectF() : null;
        lens = navigation ? new LiquidGlassTabLens(this, holdDragTabs) : null;
        backdrop = LiquidGlassEngine.SUPPORTED ? new LiquidGlassBackdrop(kind) : null;

        // The transient shells own the listener only between first draw and deactivation or detach.
        if (!navigation) {
            if (backdrop != null) {
                observer = bar.getViewTreeObserver();
                listener = () -> {
                    onPreDraw(bar);
                    return true;
                };
                observer.addOnPreDrawListener(listener);
            }
            return;
        }

        ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
            onPreDraw(bar);
            return true;
        };
        WindowListeners.addWhileAttached(bar,
                observer -> observer.addOnPreDrawListener(preDrawListener),
                observer -> {
                    observer.removeOnPreDrawListener(preDrawListener);
                    lens.cancel();
                    clearBackdrop();
                });
    }

    /** Called by the transient shell when it stops displaying the glass. */
    public void release() {
        if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(listener);
        observer = null;
        listener = null;
        clearBackdrop();
    }

    /**
     * A view that is invalidated here is still drawn in the same frame.
     */
    private void onPreDraw(View bar) {
        try {
            if (navigation && !(bar.getBackground() instanceof GlassCapsuleDrawable)) {
                removeGlass(bar);
            } else if (LiquidGlassEngine.SUPPORTED && backdrop != null && showsBackdrop && bar.isShown()
                    && backdrop.isOutdated(bar)) {
                bar.invalidate();
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Liquid glass pre draw failure", ex);
        }
    }

    /**
     * Puts the buttons back, such as when the navigation bar changed to a rail along the side.
     */
    private void removeGlass(View bar) {
        if (capsule.isEmpty()) return;

        capsule.setEmpty();
        search.setEmpty();
        lens.cancel();
        clearBackdrop();
        placeButtons(bar, 0, 1);
    }

    private void clearBackdrop() {
        if (LiquidGlassEngine.SUPPORTED && backdrop != null && showsBackdrop) {
            showsBackdrop = false;
            backdrop.clear();
        }
    }

    /**
     * @param bounds The capsule, where the buttons were last placed.
     */
    public void draw(GlassCapsuleDrawable drawable, GlassCapsuleDrawable.Host host, Canvas canvas, RectF bounds) {
        View bar = drawable.getView();
        final float density = bar.getResources().getDisplayMetrics().density;
        overDarkPlayer = host.isOverDarkPlayer();
        isDark = overDarkPlayer || BaseThemeUtils.isDarkModeEnabled();
        rimScale = drawable.getRimScale();

        capsule.set(bounds);
        if (navigation) placeSearch(bar, density);
        cornerRadius = LiquidGlassEngine.clamp(host.getCornerRadius(capsule), 0,
                Math.min(capsule.width(), capsule.height()) / 2);

        if (host.isOverVideo()) {
            // Video is on another surface. Keep it visible instead of refracting the page underneath it.
            clearBackdrop();
            float tint = Math.max(LiquidGlassSettings.BAR_TINT, 0.30f * LiquidGlassSettings.BAR_READABILITY_TINT);
            FILL.setColor(LiquidGlassEngine.withAlpha(TINT_DARK_PLAYER, tint));
            canvas.drawRoundRect(capsule, cornerRadius, cornerRadius, FILL);
            LiquidGlassEngine.drawFinish(canvas, capsule, cornerRadius, true, false,
                    LiquidGlassSettings.GLOSS_PERCENT / 100f, rimScale, 1, density);
            return;
        }
        if (overDarkPlayer) {
            host.drawDarkPlayerBar(canvas, drawable.getBounds());
        }

        // The bar can also be drawn to a bitmap, such as for the blur behind a menu. That does not change what
        // the glass on the screen shows.
        if (canvas.isHardwareAccelerated()) {
            updateBackdrop(bar);
        }

        final boolean hasBubble = navigation && placeBubble(host, bar, density);
        setLook(PARAMS, capsule.height(), isDark, rimScale, density);
        if (!navigation) PARAMS.frostPx = 5 * density;
        if (overDarkPlayer) {
            PARAMS.tintColor = TINT_DARK_PLAYER;
            PARAMS.tintAlpha = Math.max(PARAMS.tintAlpha, DARK_PLAYER_TINT * LiquidGlassSettings.BAR_READABILITY_TINT);
        }
        PARAMS.setRadius(cornerRadius);
        if (hasBubble) {
            PARAMS.indicator = bubbleBounds;
            PARAMS.indRadius = GlassCapsuleDrawable.getIndicatorRadius(cornerRadius, bubbleBounds.height());
            PARAMS.stretchHint = bubble.getStretch();
        }
        if (navigation && lens.isPressed() && capsule.contains(lens.getTouchX(), lens.getTouchY())) {
            PARAMS.touchX = lens.getTouchX();
            PARAMS.touchY = lens.getTouchY();
            PARAMS.touchGlow = TOUCH_GLOW;
        }
        drawGlass(canvas, surface, capsule, drawable, host, density);

        if (!search.isEmpty()) {
            drawSearch(canvas, drawable, host, density);
        }
    }

    private void updateBackdrop(View bar) {
        if (LiquidGlassEngine.SUPPORTED && backdrop != null && !overDarkPlayer) {
            backdrop.update(bar);
            showsBackdrop = true;
        } else {
            clearBackdrop();
        }
    }

    /**
     * Sets the look of the glass of the navigation bar over a page.
     */
    static void setLook(Params params, float height, boolean isDark, float rimScale, float density) {
        params.setLook(LiquidGlassEngine.Style.BAR, height, density);
        params.lensMode = true;
        params.indZoom = true;
        params.isDark = isDark;
        params.rimScale = rimScale;
        params.tintColor = isDark ? TINT_DARK : TINT_LIGHT;
        params.tintAlpha = LiquidGlassSettings.BAR_TINT;
        params.contrastTint = CONTRAST_TINT * LiquidGlassSettings.BAR_READABILITY_TINT;
        // The shadow is small enough to not be drawn over the shadow of the search button in the gap between them.
        params.shadowAlpha = isDark ? 0.22f : 0.09f;
        params.shadowBlurPx = 10.5f * density;
        params.shadowOffsetY = 3 * density;
    }

    static void setPreviewLook(Params params, float height, boolean isDark, float rimScale, float density) {
        setLook(params, height, isDark, rimScale, density);
        params.tintAlpha = LiquidGlassSettings.previewTint();
        params.contrastTint = CONTRAST_TINT * LiquidGlassSettings.previewReadabilityTint();
    }

    private void drawGlass(Canvas canvas, Surface glass, RectF shape, GlassCapsuleDrawable drawable,
                           GlassCapsuleDrawable.Host host, float density) {
        PARAMS.getArea(shape, density, AREA);
        if (!glass.render(canvas, shape, AREA, density, PARAMS,
                LiquidGlassEngine.SUPPORTED && showsBackdrop && backdrop != null ? backdrop::draw : null)) {
            drawFallback(canvas, shape, PARAMS.topRadius, drawable, host, density);
        }
    }

    /**
     * Draws what is behind the glass, for the lens over it.
     *
     * @param canvas A canvas that starts where the view starts.
     */
    void drawBackdrop(Canvas canvas) {
        if (LiquidGlassEngine.SUPPORTED && showsBackdrop && backdrop != null) {
            backdrop.draw(canvas);
        } else {
            canvas.drawColor(Color.BLACK);
        }
    }

    /**
     * Makes room for the search button. The capsule and its buttons move to the side, and get smaller if there is
     * too little room.
     */
    private void placeSearch(View bar, float density) {
        search.setEmpty();
        View buttons = getButtons(bar);
        if (buttons == null) return;

        // The capsule as it is laid out, without the move of the buttons of the last frame.
        capsule.left = Math.max(bar.getPaddingLeft(), buttons.getLeft());
        capsule.right = Math.min(bar.getWidth() - bar.getPaddingRight(), buttons.getRight());

        if (!LiquidGlassSettings.DETACHED_SEARCH || overDarkPlayer
                || !makeRoomForSearch(bar.getWidth(), density, capsule, search)) {
            searchPressed = false;
            placeButtons(bar, 0, 1);
            return;
        }

        placeButtons(bar, capsule.centerX() - (buttons.getLeft() + buttons.getRight()) / 2f,
                LiquidGlassEngine.clamp(capsule.width() / buttons.getWidth(), MIN_BUTTONS_SCALE, 1));
    }

    /**
     * Places the capsule and the search button next to each other, in the middle of the navigation bar.
     *
     * @param capsule The capsule, which is moved and gets narrower if needed.
     * @param search  Set to the search button.
     * @return If there is room for the search button. If not, nothing is changed.
     */
    static boolean makeRoomForSearch(float barWidth, float density, RectF capsule, RectF search) {
        final float size = capsule.height();
        final float room = size + SEARCH_GAP_DP * density;
        final float maxWidth = barWidth - 2 * SEARCH_MARGIN_DP * density - room;
        if (maxWidth < MIN_BUTTONS_WIDTH_DP * density) return false;

        final float width = Math.min(capsule.width(), maxWidth);
        capsule.left = (barWidth - width - room) / 2;
        capsule.right = capsule.left + width;
        search.set(capsule.right + room - size, capsule.top, capsule.right + room, capsule.bottom);
        return true;
    }

    private void placeButtons(View bar, float translationX, float scale) {
        buttonsScale = scale;
        View buttons = getButtons(bar);
        if (buttons == null) return;

        // The bar has the room beside the capsule as padding, which moved buttons are drawn over.
        ((ViewGroup) bar).setClipToPadding(translationX == 0);
        buttons.setTranslationX(translationX);
        buttons.setScaleX(scale);
        buttons.setScaleY(Math.max(MIN_BUTTONS_SCALE_Y, scale));
    }

    /**
     * @return The view that holds the buttons of the navigation bar.
     */
    @Nullable
    static ViewGroup getButtons(View bar) {
        return bar instanceof ViewGroup group && group.getChildAt(0) instanceof ViewGroup buttons
                && buttons.getWidth() > 0 ? buttons : null;
    }

    /**
     * @return The left of a button in the navigation bar, or NaN if it is not shown.
     */
    private float getButtonLeft(View button, View bar) {
        final float center = capsule.centerX();
        return center + (GlassNavigationBarLayout.getLeftIn(button, bar) - center) * buttonsScale;
    }

    /**
     * @return The center of a button in the navigation bar, or NaN if it is not shown.
     */
    float getButtonCenter(View button, View bar) {
        return getButtonLeft(button, bar) + button.getWidth() * buttonsScale / 2;
    }

    /**
     * Sets {@link #bubbleBounds}, and draws the glass again while the bubble moves.
     *
     * @return If the bubble is shown.
     */
    private boolean placeBubble(GlassCapsuleDrawable.Host host, View bar, float density) {
        View button = host.getSelectedTabView();
        if (lens.isLifted() || button == null
                || button.getVisibility() != View.VISIBLE || button.getWidth() <= 0) {
            return false;
        }

        final float left = getButtonLeft(button, bar);
        if (Float.isNaN(left)) return false;

        GlassCapsuleDrawable.getIndicatorBounds(left, button.getWidth() * buttonsScale, capsule,
                Math.max(capsule.top, host.getIndicatorTop(capsule)), bubbleBounds);
        if (bubbleBounds.isEmpty()) return false;

        final float inset = BUBBLE_INSET_DP * density;
        if (bubble.move(bubbleBounds, capsule.left + inset / 2, capsule.right - inset / 2, density)) {
            bar.postInvalidateOnAnimation();
        }
        return !bubbleBounds.isEmpty();
    }

    private void drawSearch(Canvas canvas, GlassCapsuleDrawable drawable, GlassCapsuleDrawable.Host host,
                            float density) {
        final int saveCount = canvas.save();
        if (searchPressed) {
            canvas.scale(PRESSED_SCALE, PRESSED_SCALE, search.centerX(), search.centerY());
        }
        PARAMS.setRadius(search.height() / 2);
        PARAMS.indicator = null;
        PARAMS.stretchHint = 0;
        PARAMS.touchGlow = 0;
        drawGlass(canvas, searchSurface, search, drawable, host, density);
        drawSearchIcon(canvas, ICON, search.centerX(), search.centerY(), search.height() * 0.165f,
                2.25f * density, isDark);
        canvas.restoreToCount(saveCount);
    }

    static void drawSearchIcon(Canvas canvas, Paint paint, float centerX, float centerY, float radius,
                               float stroke, boolean isDark) {
        paint.setColor(isDark ? ICON_COLOR_DARK : ICON_COLOR_LIGHT);
        paint.setStrokeWidth(stroke);
        // The handle at the bottom right, with both together in the middle.
        final float circleX = centerX - radius * 0.22f;
        final float circleY = centerY - radius * 0.22f;
        canvas.drawCircle(circleX, circleY, radius, paint);
        canvas.drawLine(circleX + radius * 0.72f, circleY + radius * 0.72f,
                circleX + radius * 1.50f, circleY + radius * 1.50f, paint);
    }

    /**
     * Draws the glass without the shader, over the blurred background of the app, or over the one of the bar.
     */
    private void drawFallback(Canvas canvas, RectF shape, float radius, GlassCapsuleDrawable drawable,
                              GlassCapsuleDrawable.Host host, float density) {
        FILL.setColor(Color.BLACK);
        for (int i = FALLBACK_SHADOW_LAYERS; i >= 1; i--) {
            SCRATCH.set(shape);
            SCRATCH.inset(-0.5f * i * density, 0);
            SCRATCH.top += i * density;
            SCRATCH.bottom += 2 * i * density;
            FILL.setAlpha((isDark ? 36 : 18) / i);
            canvas.drawRoundRect(SCRATCH, radius, radius, FILL);
        }

        Drawable appBackground = overDarkPlayer ? null : drawable.getAppBackground();
        if (!overDarkPlayer) {
            final int saveCount = canvas.save();
            CLIP.rewind();
            CLIP.addRoundRect(shape, radius, radius, Path.Direction.CW);
            canvas.clipPath(CLIP);
            if (appBackground != null) {
                appBackground.draw(canvas);
            } else {
                host.drawBackdrop(canvas);
            }
            canvas.restoreToCount(saveCount);
        }

        // Without a blur behind it, the tint hides enough of the page for the buttons to be readable.
        final float alpha = appBackground != null
                ? PARAMS.tintAlpha * 0.65f
                : Math.max(PARAMS.tintAlpha, (isDark ? 0.52f : 0.68f) * LiquidGlassSettings.BAR_READABILITY_TINT);
        FILL.setColor(LiquidGlassEngine.withAlpha(PARAMS.tintColor, alpha));
        canvas.drawRoundRect(shape, radius, radius, FILL);

        RectF indicator = PARAMS.indicator;
        if (indicator != null) {
            FILL.setColor(LiquidGlassEngine.withAlpha(Color.WHITE, isDark ? 0.18f : 0.44f));
            canvas.drawRoundRect(indicator, PARAMS.indRadius, PARAMS.indRadius, FILL);
            LiquidGlassEngine.drawRim(canvas, indicator, PARAMS.indRadius, isDark, density,
                    PARAMS.glossScale * rimScale);
        }
        LiquidGlassEngine.drawFinish(canvas, shape, radius, isDark, false, PARAMS.glossScale, rimScale, 1, density);
    }
}
