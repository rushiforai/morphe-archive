package app.morphe.extension.shared.ui.glass;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.NonNull;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.ui.Dim;

/**
 * V12.52: draws the capsule of the navigation bar as Liquid Glass, in place of the official
 * {@link GlassCapsuleDrawable}, which asks its host first ({@link GlassCapsuleDrawable.Host#drawCapsule}).
 * The official drawable still is the background of the bar: it knows the place of the capsule and of the buttons,
 * the theme and the background of the app. Until V12.51 all of this was written into the official class.
 */
public final class LiquidGlassBar {
    private static final String TAG = "LiquidGlassNavigation";
    /** As in the official capsule. */
    private static final int SHADOW_LAYERS = 3, INDICATOR_INSET = Dim.dp4;
    private static final float SHADOW_STEP = Dim.dp1;
    private static final long INDICATOR_ANIMATION_MILLISECONDS = 200;

    private final View view;
    private final GlassCapsuleDrawable.Host host;
    private final GlassCapsuleDrawable glass;

    private float blur = 2.8f, refraction = 1f, opacity = 0.25f, highlight = 1f;
    private boolean autoPower = true, touch = true;
    private int quality = 1;

    private final RectF capsule = new RectF(), scratch = new RectF(), labelBounds = new RectF();
    private final RectF pathBounds = new RectF();
    private final Path capsulePath = new Path();
    private float pathRadius = Float.NaN;
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint opticsPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF opticsBounds = new RectF(), selectedBounds = new RectF();
    /** If the bar is over the dark Shorts player, and if the capsule is dark. Set for each frame. */
    private boolean overPlayer, dark;

    public LiquidGlassBar(View view, GlassCapsuleDrawable.Host host, GlassCapsuleDrawable glass) {
        this.view = view;
        this.host = host;
        this.glass = glass;
        shadowPaint.setStyle(Paint.Style.FILL);
        shadowPaint.setColor(Color.BLACK);
        indicatorAnimator.setDuration(INDICATOR_ANIMATION_MILLISECONDS);
        indicatorAnimator.setInterpolator(new DecelerateInterpolator());
        indicatorAnimator.addUpdateListener(animation -> glass.invalidateSelf());
    }

    public GlassCapsuleDrawable getGlass() {
        return glass;
    }

    public View getSelectedTab() {
        return host.getSelectedTabView();
    }

    /** @param p Blur, refraction, opacity and reflection in percent, for the bar and for its preview. */
    public void configure(int[] p, boolean autoPower, boolean touch, int quality) {
        blur = Math.max(0f, Math.min(10f, p[0] / 10f));
        refraction = Math.max(0f, Math.min(1.54f, p[1] / 65f));
        opacity = Math.max(0f, Math.min(1f, p[2] / 100f));
        highlight = Math.max(0f, Math.min(2.5f, p[3] / 40f));
        this.autoPower = autoPower;
        this.touch = touch;
        this.quality = Math.max(0, Math.min(2, quality));
        if (renderer != null) renderer.configure(blur, refraction, highlight, opacity, this.quality);
    }

    // The renderer. Only made with Android 13 and later.

    private LiquidGlassRenderer renderer;
    private boolean rendererFailed;
    private float visualScale = 1f, visualPivotX, visualPivotY;
    private long powerCheck = -10000L;
    private boolean powerSave;

    private boolean isPowerSaving() {
        if (!autoPower) return false;
        final long now = SystemClock.uptimeMillis();
        if (now - powerCheck >= 1000L) {
            powerCheck = now;
            PowerManager pm = (PowerManager) view.getContext().getSystemService(Context.POWER_SERVICE);
            powerSave = pm != null && (pm.isPowerSaveMode()
                    || (Build.VERSION.SDK_INT >= 29
                    && pm.getCurrentThermalStatus() >= PowerManager.THERMAL_STATUS_SEVERE));
        }
        return powerSave;
    }

    /** V12.25: the bar is shown at this scale by a draw-only matrix. V12.25.1: without drawing the bar again. */
    public void setVisualScale(float scale, float pivotX, float pivotY) {
        visualScale = scale;
        visualPivotX = pivotX;
        visualPivotY = pivotY;
        if (renderer != null) renderer.setVisualScale(scale, pivotX, pivotY);
    }

    /** Draws the bar once with the page that is behind it now. */
    public void refresh() {
        if (renderer != null) renderer.refreshBackdrop();
        glass.invalidateSelf();
    }

    /** V10.5: one redraw after a frame drawn while the bar was off-screen. Called from pre-draw. */
    public void redrawIfStale() {
        if (!rendererFailed && renderer != null && renderer.needsVisibleRedraw(view)) glass.invalidateSelf();
    }

    private boolean drawBackdrop(Canvas canvas, Drawable background, float radius) {
        if (rendererFailed || Build.VERSION.SDK_INT < 33
                || !canvas.isHardwareAccelerated() || glass.getBounds().isEmpty() || isPowerSaving()) return false;
        try {
            if (renderer == null) renderer = new LiquidGlassRenderer(blur, refraction, highlight, opacity, quality);
            renderer.setVisualScale(visualScale, visualPivotX, visualPivotY);
            return renderer.draw(canvas, background, view, glass.getBounds(), capsule, radius, dark,
                    touch && (tracking || motionFast), touch && SystemClock.uptimeMillis() < rapidUntil);
        } catch (RuntimeException | LinkageError error) {
            rendererFailed = true;
            renderer = null;
            Log.w(TAG, "Backdrop lens fallback", error);
            return false;
        }
    }

    private boolean drawSelectionLens(Canvas canvas, RectF rect, float radius, float progress) {
        if (rendererFailed || renderer == null || isPowerSaving()) return false;
        try {
            return renderer.drawSelection(canvas, glass.getBounds(), rect, radius, progress);
        } catch (RuntimeException | LinkageError error) {
            rendererFailed = true;
            renderer = null;
            Log.w(TAG, "Selection lens fallback", error);
            return false;
        }
    }

    // The background of the app.

    /** If drawing the background of the app failed, so it is no longer drawn. */
    private static boolean appBackgroundFailed;
    private Drawable.Callback officialCallback;
    /** A drawable only keeps a weak reference to its callback, so it is held here. */
    private final Drawable.Callback backgroundCallback = new Drawable.Callback() {
        @Override public void invalidateDrawable(@NonNull Drawable who) {
            if (renderer != null) renderer.invalidateNative();
            if (officialCallback != null) officialCallback.invalidateDrawable(who);
        }
        @Override public void scheduleDrawable(@NonNull Drawable who, @NonNull Runnable what, long when) {
            if (officialCallback != null) officialCallback.scheduleDrawable(who, what, when);
        }
        @Override public void unscheduleDrawable(@NonNull Drawable who, @NonNull Runnable what) {
            if (officialCallback != null) officialCallback.unscheduleDrawable(who, what);
        }
    };

    /** The app gave the bar a background, or the glass is not the background of the bar anymore. */
    public void onAppBackgroundChanged() {
        if (renderer != null) renderer.onAppBackgroundChanged();
        Drawable background = glass.getAppBackground();
        if (background == null || background.getCallback() == backgroundCallback) return;
        // To know when the copy of it is old. The official callback draws the bar again.
        officialCallback = background.getCallback();
        background.setCallback(backgroundCallback);
    }

    // Touch and movement.

    private final LiquidGlassMotion motion = new LiquidGlassMotion();
    private boolean tracking;
    private float dragCenter, press;
    private boolean motionFast, restorePosted, wasMoving;
    private long lastTabChange = -10000L, rapidUntil, quietUntil;
    private final Runnable restore = this::restoreFrame;

    private void restoreFrame() {
        restorePosted = false;
        if (view.isAttachedToWindow() && view.isShown()) glass.invalidateSelf();
    }

    private void cancelRestore() {
        if (restorePosted) {
            view.removeCallbacks(restore);
            restorePosted = false;
        }
    }

    private void beginMotion(long now) {
        cancelRestore();
        motionFast = true;
        quietUntil = now + 100L;
    }

    private void updateMotionMode(long now, boolean animate) {
        final boolean moving = animate && (tracking || motion.isMoving());
        if (!animate) {
            cancelRestore();
            motionFast = false;
            wasMoving = false;
            quietUntil = 0L;
            return;
        }
        if (moving) {
            cancelRestore();
            motionFast = true;
            wasMoving = true;
            if (motion.isMoving()) view.postInvalidateOnAnimation();
            return;
        }
        if (wasMoving) {
            wasMoving = false;
            if (now < rapidUntil) quietUntil = Math.max(quietUntil, now + 90L);
        }
        motionFast = now < quietUntil;
        if (motionFast) {
            if (!restorePosted) {
                restorePosted = true;
                view.postDelayed(restore, Math.max(1L, quietUntil - now));
            }
        } else cancelRestore();
    }

    // V12.24: a press on another tab moves the one pill there, instead of lighting up both tabs.
    // It stays there after the finger is up until the app selects the tab, or goes back.
    private static final long HOLD_AFTER_UP = 600L;
    private float holdCenter = Float.NaN;
    private final Runnable holdEnd = () -> hold(Float.NaN);

    /** @param center The center of the pressed tab in the bar, or NaN for the selected tab. */
    public void hold(float center) {
        view.removeCallbacks(holdEnd);
        if (!touch || Float.compare(center, holdCenter) == 0) return;
        holdCenter = center;
        beginMotion(SystemClock.uptimeMillis());
        glass.invalidateSelf();
    }

    public void onTouch(int action, float x) {
        if (!touch) return;
        final boolean ended = action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_POINTER_DOWN;
        if (action == MotionEvent.ACTION_UP) {
            if (!Float.isNaN(holdCenter)) {
                view.removeCallbacks(holdEnd);
                view.postDelayed(holdEnd, HOLD_AFTER_UP);
            }
        } else if (ended) {
            hold(Float.NaN);
        }
        if (action == MotionEvent.ACTION_DOWN) {
            tracking = false;
            glowX = x;
            beginMotion(SystemClock.uptimeMillis());
            motion.press(true);
        } else if (action == MotionEvent.ACTION_MOVE) {
            tracking = true;
            dragCenter = x;
            glowX = x;
        } else if (action == MotionEvent.ACTION_UP || ended) {
            tracking = false;
            motion.press(false);
        }
        glass.invalidateSelf();
    }

    /** The bar left the window. */
    public void resetMotion() {
        tracking = false;
        view.removeCallbacks(holdEnd);
        holdCenter = Float.NaN;
        press = 0f;
        motion.reset();
        cancelRestore();
        motionFast = false;
        wasMoving = false;
        quietUntil = 0L;
        rapidUntil = 0L;
        lastTabChange = -10000L;
    }

    /** V12.24: the liquid pill is the touch feedback of the tabs. Other buttons keep the ripple. */
    private boolean ownsPress(View button, boolean tab) {
        if (!touch) return false;
        View selected = host.getSelectedTabView();
        return selected != null && (tab || button == selected);
    }

    /**
     * V12.23.1: the pressed selected tab already has the swelling pill; the ripple in the resting
     * indicator shape showed as a second, smaller pill on top of it.
     */
    public static final class Ripple extends GlassCapsuleDrawable.ButtonRipple {
        private final LiquidGlassBar bar;
        private final View button;
        private final boolean tab;

        /** @param tab If a press on the button moves the pill to it. */
        public Ripple(View button, LiquidGlassBar bar, boolean dark, boolean tab) {
            super(button, bar.glass::getButtonIndicator, dark);
            this.bar = bar;
            this.button = button;
            this.tab = tab;
        }

        @Override public void draw(@NonNull Canvas canvas) {
            if (!bar.ownsPress(button, tab)) super.draw(canvas);
        }
    }

    // Without touch motion, the pill slides to the next tab as the official one does.
    private final ValueAnimator indicatorAnimator = ValueAnimator.ofFloat(0, 1);
    private float fromLeft, fromRight, lastLeft, lastRight;
    private boolean fromValid, lastValid;

    /** Another tab is selected. */
    public void onSelectedTabChanged() {
        indicatorAnimator.cancel();
        if (touch) {
            final long now = SystemClock.uptimeMillis();
            if (now - lastTabChange < 220L) rapidUntil = now + 350L;
            lastTabChange = now;
            view.removeCallbacks(holdEnd);
            holdCenter = Float.NaN;
            beginMotion(now);
            glass.invalidateSelf();
            return;
        }
        fromValid = lastValid;
        fromLeft = lastLeft;
        fromRight = lastRight;
        if (fromValid) indicatorAnimator.start();
        else glass.invalidateSelf();
    }

    // Drawing.

    /** @param where The capsule, in the coordinates of the bar. Not empty. */
    public void draw(Canvas canvas, RectF where) {
        if (renderer != null) renderer.reset();
        capsule.set(where);
        overPlayer = host.isOverDarkPlayer() || host.isOverVideo();
        dark = Utils.isDarkModeEnabled() || overPlayer;
        final float radius = host.getCornerRadius(capsule);
        if (radius != pathRadius || !pathBounds.equals(capsule)) {
            pathRadius = radius;
            pathBounds.set(capsule);
            capsulePath.reset();
            capsulePath.addRoundRect(capsule, radius, radius, Path.Direction.CW);
        }

        // The bar around the capsule keeps the color that the app gives it over the player.
        if (overPlayer && !host.isOverVideo()) {
            host.drawDarkPlayerBar(canvas, glass.getBounds(), glass.getDarkPlayerBarColor());
        }
        // A bar that is clipped to the capsule has no shadow.
        if (!view.getClipToOutline()) drawShadow(canvas);

        if (!overPlayer) {
            Drawable background = appBackgroundFailed ? null : glass.getAppBackground();
            final int save = canvas.save();
            try {
                canvas.clipPath(capsulePath);
                if (!drawBackdrop(canvas, background, radius)) {
                    if (background != null) background.draw(canvas);
                    else host.drawBackdrop(canvas);
                }
            } catch (Exception ex) {
                if (background == null) throw ex;
                // The background of the app may expect to be drawn by the bar itself.
                Logger.printException(() -> "Liquid Glass app background failure", ex);
                appBackgroundFailed = true;
                glass.setAppBackground(null);
                if (renderer != null) renderer.onAppBackgroundChanged();
            } finally {
                canvas.restoreToCount(save);
            }
        }

        if (overPlayer) drawPlayerGlass(canvas, radius);
        else drawTint(canvas, radius);
        drawPressGlow(canvas);
        drawOptics(canvas, capsule, radius, false);
        drawIndicator(canvas);
    }

    private void drawShadow(Canvas canvas) {
        final int alpha = Math.round((dark ? 0.10f : 0.05f) * 255);
        for (int i = SHADOW_LAYERS; i >= 1; i--) {
            scratch.set(capsule);
            scratch.inset(-i * 0.5f * SHADOW_STEP, -i * 0.5f * SHADOW_STEP);
            scratch.offset(0, i * SHADOW_STEP);
            shadowPaint.setAlpha(alpha / i);
            final float radius = host.getCornerRadius(scratch);
            canvas.drawRoundRect(scratch, radius, radius, shadowPaint);
        }
    }

    private void drawTint(Canvas canvas, float radius) {
        opticsPaint.setShader(null);
        opticsPaint.setStyle(Paint.Style.FILL);
        // The GPU path already tone maps bright/dark images. Keep an opacity floor
        // for native, software and battery-saver fallbacks, even at zero opacity setting.
        final boolean rendered = renderer != null && renderer.isReady();
        opticsPaint.setColor(dark ? 0xFF101010 : 0xFFFAFAFA);
        final float tint = rendered ? (dark ? 0.05f : 0.06f) + (opacity - 0.25f) * 0.36f
                : (dark ? 0.58f : 0.62f) + Math.max(0f, opacity - 0.25f) * 0.3f;
        final float floor = rendered ? 0.04f : (dark ? 0.55f : 0.60f);
        opticsPaint.setAlpha(Math.round(255 * Math.max(floor,
                GlassCapsuleDrawable.scaledAlpha(tint, glass.getOpacityScale()))));
        canvas.drawRoundRect(capsule, radius, radius, opticsPaint);
    }

    // V10.7: static glass over the dark Shorts player. The Shorts player ends above the bar, so there is
    // nothing to refract and the renderer is intentionally not used. A smoky lifted surface with a top specular
    // band and a faint bottom catch light reads as glass over the dark/ambient-glow bar. Unit vertical gradient
    // mapped by matrix; no capture, no RuntimeShader, no allocation per frame.
    private static final int[] PLAYER_COLORS = {0x2EFFFFFF, 0x12FFFFFF, 0x08FFFFFF, 0x0AFFFFFF, 0x1CFFFFFF};
    private static final float[] PLAYER_STOPS = {0f, 0.38f, 0.62f, 0.86f, 1f};
    private LinearGradient playerGradient;
    private final RectF playerBounds = new RectF();
    private final Matrix playerMatrix = new Matrix();

    private void drawPlayerGlass(Canvas canvas, float radius) {
        if (playerGradient == null) {
            playerGradient = new LinearGradient(0f, 0f, 0f, 1f, PLAYER_COLORS, PLAYER_STOPS, Shader.TileMode.CLAMP);
            playerBounds.setEmpty();
        }
        if (!playerBounds.equals(capsule)) {
            playerBounds.set(capsule);
            playerMatrix.setScale(1f, Math.max(1f, capsule.height()));
            playerMatrix.postTranslate(0f, capsule.top);
            playerGradient.setLocalMatrix(playerMatrix);
        }
        opticsPaint.setStyle(Paint.Style.FILL);
        opticsPaint.setColor(Color.WHITE);
        opticsPaint.setShader(playerGradient);
        // Default opacity 0.25 -> full gradient; a lower setting makes it clearer.
        opticsPaint.setAlpha(Math.round(255 * Math.max(0.45f, Math.min(1f, 0.6f + opacity * 1.6f))));
        canvas.drawRoundRect(capsule, radius, radius, opticsPaint);
        opticsPaint.setShader(null);
    }

    // V12.15: YTXTube-style press glow. A soft additive white spot (radius 1.5x bar height,
    // smoothstep falloff) at the touch point plus a faint flat lift, faded by the press spring.
    // Unit radial gradient mapped by matrix; no RuntimeShader, capture or per-frame allocation.
    private static final int[] GLOW_COLORS =
            {0xFFFFFFFF, 0xFFFFFFFF, 0xD7FFFFFF, 0x80FFFFFF, 0x28FFFFFF, 0x00FFFFFF};
    private static final float[] GLOW_STOPS = {0f, 0.5f, 0.625f, 0.75f, 0.875f, 1f};
    private RadialGradient glowGradient;
    private final Matrix glowMatrix = new Matrix();
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float glowX = -1f, glowMatrixX = Float.NaN, glowMatrixY, glowMatrixR;

    private void drawPressGlow(Canvas canvas) {
        if (!touch || Build.VERSION.SDK_INT < 29 || highlight <= 0f) return;
        // Read the spring directly: the pill updates the press later in the same frame.
        final float progress = motion.pressValue();
        if (progress <= 0.01f) return;
        // V12.23.1: softer in the dark theme, so the white icon stays readable over bright content.
        final float strength = progress * Math.min(1.25f, highlight) * (dark && !overPlayer ? 0.6f : 1f);
        final float r = capsule.height() * 1.5f;
        final float x = Math.max(capsule.left, Math.min(capsule.right, glowX >= 0f ? glowX : capsule.centerX()));
        final float y = capsule.centerY();
        if (glowGradient == null) {
            glowGradient = new RadialGradient(0f, 0f, 1f, GLOW_COLORS, GLOW_STOPS, Shader.TileMode.CLAMP);
            glowMatrixX = Float.NaN;
        }
        if (x != glowMatrixX || y != glowMatrixY || r != glowMatrixR) {
            glowMatrixX = x;
            glowMatrixY = y;
            glowMatrixR = r;
            glowMatrix.setScale(r, r);
            glowMatrix.postTranslate(x, y);
            glowGradient.setLocalMatrix(glowMatrix);
        }
        final int save = canvas.save();
        try {
            canvas.clipPath(capsulePath);
            glowPaint.setBlendMode(BlendMode.PLUS);
            glowPaint.setStyle(Paint.Style.FILL);
            glowPaint.setShader(null);
            glowPaint.setColor(Color.WHITE);
            glowPaint.setAlpha(Math.round(255 * Math.min(1f, 0.08f * strength)));
            canvas.drawRect(capsule, glowPaint);
            glowPaint.setShader(glowGradient);
            glowPaint.setAlpha(Math.round(255 * Math.min(1f, 0.15f * strength)));
            canvas.drawRect(capsule, glowPaint);
            glowPaint.setShader(null);
        } finally {
            canvas.restoreToCount(save);
        }
    }

    private static final int[] RIM_COLORS = {0xB0FFFFFF, 0x35FFFFFF, 0x08FFFFFF, 0x25FFFFFF, 0x90FFFFFF};
    private static final float[] RIM_STOPS = {0f, 0.22f, 0.5f, 0.78f, 1f};
    private final Matrix rimMatrix = new Matrix();
    private final float[] rimValues = new float[9];
    private LinearGradient rimGradient, selectedRimGradient;
    private final RectF rimBounds = new RectF(), selectedRimBounds = new RectF();

    // LiquidBottomTabs uses one thin (0.5dp) directional highlight, not multiple rims.
    private void drawOptics(Canvas canvas, RectF rect, float radius, boolean selected) {
        if (highlight <= 0f || rect.width() <= 0 || rect.height() <= 0) return;
        // V12.13: the selected pill's rim stays soft at rest and brightens while held.
        // V12.23: dark theme follows the reference photos: no rim on the resting pill, a faint one on the bar.
        final boolean flat = dark && !overPlayer;
        final float held = touch ? press : 0f;
        final float progress = selected ? (flat ? 0.5f * held : 0.55f + 0.45f * held) : (flat ? 0.5f : 1f);
        if (progress <= 0.005f) return;
        final float density = view.getResources().getDisplayMetrics().density;
        final float edge = Math.max(0.6f, (selected ? 0.85f : 0.5f) * density);
        RectF cachedBounds = selected ? selectedRimBounds : rimBounds;
        LinearGradient gradient = selected ? selectedRimGradient : rimGradient;
        if (gradient == null) {
            gradient = new LinearGradient(0f, 0f, 1f, 0f, RIM_COLORS, RIM_STOPS, Shader.TileMode.CLAMP);
            if (selected) selectedRimGradient = gradient;
            else rimGradient = gradient;
            cachedBounds.setEmpty();
        }
        if (!cachedBounds.equals(rect)) {
            cachedBounds.set(rect);
            // Uniform scale + rotation maps the unit gradient to the same diagonal.
            // Update the matrix rather than allocating a new gradient/arrays each frame.
            final float w = rect.width(), h = rect.height();
            rimValues[0] = w; rimValues[1] = -h; rimValues[2] = rect.left;
            rimValues[3] = h; rimValues[4] = w; rimValues[5] = rect.top;
            rimValues[6] = 0f; rimValues[7] = 0f; rimValues[8] = 1f;
            rimMatrix.setValues(rimValues);
            gradient.setLocalMatrix(rimMatrix);
        }
        opticsPaint.setStyle(Paint.Style.STROKE);
        opticsPaint.setColor(Color.WHITE);
        opticsPaint.setShader(gradient);
        opticsPaint.setAlpha(Math.round(255 * Math.min(1f, progress * highlight)));
        opticsPaint.setStrokeWidth(edge);
        opticsBounds.set(rect);
        opticsBounds.inset(edge / 2, edge / 2);
        canvas.drawRoundRect(opticsBounds, Math.max(0, radius - edge / 2), Math.max(0, radius - edge / 2), opticsPaint);
        opticsPaint.setShader(null);
    }

    /** The place of the pill of the selected tab, as the official capsule finds it. */
    private void drawIndicator(Canvas canvas) {
        lastValid = false;
        View tab = host.getSelectedTabView();
        if (tab == null || tab.getVisibility() != View.VISIBLE || tab.getWidth() <= 0) return;
        final float tabLeft = GlassNavigationBarLayout.getLeftIn(tab, view);
        if (Float.isNaN(tabLeft)) return;

        GlassCapsuleDrawable.getIndicatorBounds(tabLeft, tab.getWidth(), capsule,
                Math.max(capsule.top, host.getIndicatorTop(capsule)), scratch);
        if (host.getTabLabelBounds(tab, labelBounds)) {
            labelBounds.offset(tabLeft, GlassNavigationBarLayout.getTopIn(tab, view));
            GlassCapsuleDrawable.fitIndicatorToLabel(scratch,
                    GlassCapsuleDrawable.getIndicatorRadius(host.getCornerRadius(capsule), scratch.height()),
                    labelBounds, INDICATOR_INSET, capsule.left, capsule.right);
        }
        float left = scratch.left, right = scratch.right;
        if (fromValid && indicatorAnimator.isRunning()) {
            final float fraction = (float) indicatorAnimator.getAnimatedValue();
            left = fromLeft + (left - fromLeft) * fraction;
            right = fromRight + (right - fromRight) * fraction;
        }
        if (right - left <= 0) return;
        scratch.set(left, scratch.top, right, scratch.bottom);
        if (scratch.height() <= 0) return;
        if (!drawPill(canvas)) return;
        lastLeft = left;
        lastRight = right;
        lastValid = true;
    }

    /** Draws the pill, which rests at {@link #scratch}. */
    private boolean drawPill(Canvas canvas) {
        selectedBounds.set(scratch);
        if (touch) {
            final float density = view.getResources().getDisplayMetrics().density;
            final float half = scratch.width() / 2f;
            final float target = tracking ? dragCenter : Float.isNaN(holdCenter) ? scratch.centerX() : holdCenter;
            final float desired = Math.max(capsule.left + INDICATOR_INSET + half,
                    Math.min(capsule.right - INDICATOR_INSET - half, target));
            final boolean animate = view.isAttachedToWindow() && view.isShown() && !isPowerSaving()
                    && (Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled());
            final long now = SystemClock.uptimeMillis();
            motion.step(now, desired, scratch.width(), density, animate);
            press = motion.pressValue();
            final float stretch = motion.stretch();
            // V12.13: YTXTube/LiquidBottomTabs-style press: the held pill swells more.
            final float width = motion.width() * (1f + 0.28f * press + 0.18f * stretch);
            final float height = scratch.height() * (1f + 0.14f * press - 0.05f * stretch);
            final float center = Math.max(capsule.left + width / 2f,
                    Math.min(capsule.right - width / 2f, motion.center()));
            selectedBounds.set(center - width / 2f, scratch.centerY() - height / 2f,
                    center + width / 2f, scratch.centerY() + height / 2f);
            updateMotionMode(now, animate);
        } else {
            motionFast = false;
            cancelRestore();
        }
        final float progress = Math.max(touch ? press : 0f, motion.stretch() * 0.65f);
        if (!selectedBounds.intersect(capsule.left + INDICATOR_INSET * 0.5f,
                capsule.top + INDICATOR_INSET * 0.5f,
                capsule.right - INDICATOR_INSET * 0.5f,
                capsule.bottom - INDICATOR_INSET * 0.5f)) return false;
        final float radius = Math.min(selectedBounds.width(), selectedBounds.height()) / 2f;
        final int save = canvas.save();
        try {
            canvas.clipPath(capsulePath);
            final boolean refracted = !motionFast && drawSelectionLens(canvas, selectedBounds, radius, progress);
            opticsPaint.setShader(null);
            opticsPaint.setStyle(Paint.Style.FILL);
            opticsPaint.setColor(dark ? Color.WHITE : Color.BLACK);
            // V12.23: dark theme: one flat 19% white film, at rest and in motion (measured from the reference).
            final float alpha;
            if (dark && !overPlayer) alpha = 48f + 10f * progress;
            else if (motionFast) alpha = (dark ? 27f : 19f) + 8f * progress;
            else alpha = (refracted ? 20 : 35) * (1f - progress) + (refracted ? 6 : 12) * progress;
            opticsPaint.setAlpha(Math.round(alpha));
            canvas.drawRoundRect(selectedBounds, radius, radius, opticsPaint);
            drawOptics(canvas, selectedBounds, radius, true);
        } finally {
            canvas.restoreToCount(save);
        }
        return true;
    }
}
