package dev.materialtidal.extension.tidal.theme;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Choreographer;
import android.widget.ProgressBar;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

import dev.materialtidal.extension.tidal.navbar.ExpressiveCoverShapes;

/**
 * Material 3 Expressive shape-morphing loading indicator.
 *
 * <p>Cycles 4-Clover, Soft Burst, 8-Cookie, Puffy Diamond and Squircle using the zero-allocation
 * morph engine in {@link ExpressiveCoverShapes} while slowly rotating. Two flavours exist:
 * <ul>
 *   <li><b>Contained</b>: a tonal container circle with the morphing shape on top. Used for
 *       stand-alone spinners and lyrics loading.</li>
 *   <li><b>Inline</b>: only the morphing shape, drawn through
 *       {@link #drawInline(Canvas, float, float, float, int)} inside custom views such as the
 *       Play/Pause button.</li>
 * </ul>
 *
 * <p>Frame callbacks are posted only while the drawable is started and visible, and stop on
 * {@code setVisible(false, ...)} or when the drawable loses its host view. With reduced motion
 * (animator duration scale 0) the shape stays still and only breathes in opacity.
 */
public final class ExpressiveLoadingIndicatorDrawable extends Drawable implements Animatable {

    private static final int[] SEQUENCE = {
            ExpressiveCoverShapes.SHAPE_CLOVER_4,
            ExpressiveCoverShapes.SHAPE_SOFT_BURST,
            ExpressiveCoverShapes.SHAPE_COOKIE_8,
            ExpressiveCoverShapes.SHAPE_PUFFY_DIAMOND,
            ExpressiveCoverShapes.SHAPE_SQUIRCLE,
    };

    private static final float HOLD_SEC = 0.32f;
    private static final float MORPH_SEC = 0.58f;
    private static final float STEP_SEC = HOLD_SEC + MORPH_SEC;
    private static final float CYCLE_SEC = STEP_SEC * SEQUENCE.length;
    private static final float ROTATION_DEG_PER_SEC = 110f;
    private static final float BREATH_PERIOD_SEC = 1.8f;
    private static final float CONTAINED_SHAPE_FRACTION = 0.74f;
    private static final float COMPOSE_SHAPE_FRACTION = 0.8f;
    private static final float DEFAULT_SIZE_DP = 48f;

    /** Last known system reduced-motion state; refreshed whenever a Context is available. */
    private static volatile boolean reducedMotion;
    private static final Map<ProgressBar, Drawable> ORIGINAL_DRAWABLES = new WeakHashMap<>();
    private static ExpressiveLoadingIndicatorDrawable composeInstance;
    private static volatile Field swipeRingField;
    private static volatile Field swipeRotationField;
    private static volatile Method ringGetStartTrimMethod;
    private static volatile Method ringGetEndTrimMethod;
    private static volatile boolean swipeReflectionResolved;
    private static volatile Method srlSetBgColorMethod;
    private static volatile Method srlSetSchemeColorsMethod;
    private static volatile boolean srlReflectionResolved;

    private final boolean contained;
    private final float density;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final ExpressiveCoverShapes.Scratch scratch = new ExpressiveCoverShapes.Scratch();
    private final Choreographer.FrameCallback frameCallback = this::onFrame;

    private int shapeColor;
    private int containerColor;
    private boolean explicitContainer;
    private int alpha = 255;
    private boolean startRequested;
    private boolean scheduled;
    private long startUptimeMs;

    public ExpressiveLoadingIndicatorDrawable(Context context, boolean contained) {
        this(context, contained, 0xFF6750A4, 0);
    }

    public ExpressiveLoadingIndicatorDrawable(
            Context context, boolean contained, int shapeColor, int containerColor) {
        this.contained = contained;
        this.density = context != null ? context.getResources().getDisplayMetrics().density : 1f;
        this.shapeColor = shapeColor;
        this.explicitContainer = containerColor != 0;
        this.containerColor = explicitContainer ? containerColor : derivedContainer(shapeColor);
        if (context != null) {
            refreshReducedMotion(context);
        }
    }

    // region static helpers

    /** Re-reads the system animator scale. Call with any Context before creating indicators. */
    public static void refreshReducedMotion(Context context) {
        try {
            float scale = Settings.Global.getFloat(
                    context.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
            reducedMotion = scale == 0f;
        } catch (RuntimeException ignored) {
            // keep last known value
        }
    }

    public static boolean isReducedMotion() {
        return reducedMotion;
    }

    /**
     * Replaces the indeterminate drawable of a circular XML {@link ProgressBar} with the contained
     * morphing indicator, or restores the original drawable when the feature is switched off.
     * Safe to call repeatedly (e.g. on every restyle) so the setting toggles live.
     */
    public static void install(ProgressBar bar, int shapeColor, int containerColor) {
        if (bar == null) {
            return;
        }
        // Material's own indicators cast their drawable internally; leave them alone.
        if (bar.getClass().getName().startsWith("com.google.android.material.")) {
            return;
        }
        Drawable current = bar.getIndeterminateDrawable();
        boolean enabled = MaterialYouConfig.isExpressiveLoadingIndicatorsEnabled();
        if (enabled) {
            if (!bar.isIndeterminate()) {
                return;
            }
            if (current instanceof ExpressiveLoadingIndicatorDrawable) {
                ExpressiveLoadingIndicatorDrawable d = (ExpressiveLoadingIndicatorDrawable) current;
                d.setColors(shapeColor, containerColor);
                return;
            }
            synchronized (ORIGINAL_DRAWABLES) {
                if (!ORIGINAL_DRAWABLES.containsKey(bar)) {
                    ORIGINAL_DRAWABLES.put(bar, current);
                }
            }
            bar.setIndeterminateDrawable(new ExpressiveLoadingIndicatorDrawable(
                    bar.getContext(), true, shapeColor, containerColor));
        } else if (current instanceof ExpressiveLoadingIndicatorDrawable) {
            Drawable original;
            synchronized (ORIGINAL_DRAWABLES) {
                original = ORIGINAL_DRAWABLES.remove(bar);
            }
            if (original != null) {
                bar.setIndeterminateDrawable(original);
            }
        }
    }

    /** Convenience overload using the current Material You primary container. */
    public static void install(ProgressBar bar, int shapeColor) {
        install(bar, shapeColor, MaterialYouColorEngine.getPrimaryContainer());
    }

    /**
     * Compose hook entry point: draws the inline morphing shape inside a CircularProgressIndicator
     * draw scope. Returns {@code true} when drawing was handled and the original draw must be
     * skipped.
     */
    public static boolean drawCompose(Canvas canvas, long packedSize, int argbColor) {
        if (canvas == null || !MaterialYouConfig.isExpressiveLoadingIndicatorsEnabled()) {
            return false;
        }
        float w = Float.intBitsToFloat((int) (packedSize >> 32));
        float h = Float.intBitsToFloat((int) (packedSize & 0xFFFFFFFFL));
        float diameter = Math.min(w, h);
        if (!(diameter > 1f)) {
            return false;
        }
        ExpressiveLoadingIndicatorDrawable d = composeInstance;
        if (d == null) {
            // Density only affects intrinsic size, which is unused for inline drawing.
            d = new ExpressiveLoadingIndicatorDrawable(null, false);
            composeInstance = d;
        }
        d.drawInline(canvas, w * 0.5f, h * 0.5f, diameter * 0.5f * COMPOSE_SHAPE_FRACTION, argbColor);
        return true;
    }

    /**
     * Compose Pull-to-Refresh drag progress hook: draws an M3 Expressive shape that grows,
     * rotates, and morphs smoothly with the user's pull distance instead of the legacy arrow.
     *
     * @return {@code true} when handled (including at rest when hidden) so legacy arrow drawing is skipped.
     */
    public static boolean drawComposePullProgress(
            Canvas canvas, long packedSize, float progress, float alpha, int argbColor) {
        if (canvas == null || !MaterialYouConfig.isExpressiveLoadingIndicatorsEnabled()) {
            return false;
        }
        float w = Float.intBitsToFloat((int) (packedSize >> 32));
        float h = Float.intBitsToFloat((int) (packedSize & 0xFFFFFFFFL));
        float diameter = Math.min(w, h);
        if (!(diameter > 1f)) {
            return false;
        }
        float p = Math.max(0f, progress);
        float visAlpha = clamp01(alpha) * smoothstep(0.04f, 0.30f, p);
        if (visAlpha <= 0.01f) {
            return true;
        }
        ExpressiveLoadingIndicatorDrawable d = composeInstance;
        if (d == null) {
            d = new ExpressiveLoadingIndicatorDrawable(null, false);
            composeInstance = d;
        }
        float clampedP = Math.min(1f, p);
        float scale = 0.48f + 0.52f * clampedP;
        float radius = diameter * 0.5f * COMPOSE_SHAPE_FRACTION * scale;
        int color = MaterialYouColorEngine.getOnPrimaryContainer();
        if (color == 0) {
            color = argbColor;
        }
        d.drawPullProgressShape(canvas, w * 0.5f, h * 0.5f, radius, color, visAlpha, p);
        return true;
    }

    /** Returns M3 Expressive {@code primaryContainer} for PullToRefreshDefaults.containerColor. */
    public static long resolvePullRefreshContainerColorCompose(long original) {
        if (!MaterialYouConfig.isExpressiveLoadingIndicatorsEnabled()) {
            return original;
        }
        return (((long) MaterialYouColorEngine.getPrimaryContainer()) & 0xFFFFFFFFL) << 32;
    }

    /** Returns M3 Expressive {@code onPrimaryContainer} for PullToRefreshDefaults.indicatorColor. */
    public static long resolvePullRefreshIndicatorColorCompose(long original) {
        if (!MaterialYouConfig.isExpressiveLoadingIndicatorsEnabled()) {
            return original;
        }
        return (((long) MaterialYouColorEngine.getOnPrimaryContainer()) & 0xFFFFFFFFL) << 32;
    }

    /** Returns transparent border for M3 Expressive contained pull-to-refresh indicators. */
    public static long resolvePullRefreshBorderColorCompose(long original) {
        if (!MaterialYouConfig.isExpressiveLoadingIndicatorsEnabled()) {
            return original;
        }
        return 0L;
    }

    /**
     * Compose hook for Square Market indeterminate radial indicators (including refreshing Home PTR):
     * draws the M3 Expressive morphing shape in {@code onPrimaryContainer} for high contrast on both
     * {@code primaryContainer} badges and app surfaces in Light/Dark Mode.
     */
    public static boolean drawComposeOnContainer(Canvas canvas, long packedSize, int argbColor) {
        int color = MaterialYouColorEngine.getOnPrimaryContainer();
        if (color == 0) {
            color = argbColor;
        }
        return drawCompose(canvas, packedSize, color);
    }

    /**
     * Hook for {@code androidx.swiperefreshlayout.widget.CircularProgressDrawable.draw(Canvas)}:
     * renders either the pull-driven morphing shape (while dragging) or the continuous spinning
     * morphing shape (while refreshing).
     */
    public static boolean drawSwipeRefresh(Drawable drawable, Canvas canvas) {
        if (drawable == null || canvas == null || !MaterialYouConfig.isExpressiveLoadingIndicatorsEnabled()) {
            return false;
        }
        Rect b = drawable.getBounds();
        if (b.isEmpty()) {
            return true;
        }
        float cx = b.exactCenterX();
        float cy = b.exactCenterY();
        float baseRadius = Math.min(b.width(), b.height()) * 0.5f * 0.72f;
        if (!(baseRadius > 1f)) {
            return true;
        }

        ExpressiveLoadingIndicatorDrawable d = composeInstance;
        if (d == null) {
            d = new ExpressiveLoadingIndicatorDrawable(null, false);
            composeInstance = d;
        }
        float alphaScale = drawable.getAlpha() / 255f;
        int color = MaterialYouColorEngine.getOnPrimaryContainer();
        boolean running = (drawable instanceof Animatable) && ((Animatable) drawable).isRunning();
        if (running) {
            float t = (SystemClock.uptimeMillis() % 600_000L) / 1000f;
            d.drawShape(canvas, cx, cy, baseRadius, color, alphaScale, t);
            return true;
        }

        float pullProgress = 0.7f;
        float extraRotation = 0f;
        try {
            ensureSwipeReflection(drawable.getClass());
            if (swipeRingField != null && ringGetStartTrimMethod != null && ringGetEndTrimMethod != null) {
                Object ring = swipeRingField.get(drawable);
                if (ring != null) {
                    float startTrim = ((Float) ringGetStartTrimMethod.invoke(ring));
                    float endTrim = ((Float) ringGetEndTrimMethod.invoke(ring));
                    pullProgress = clamp01(Math.abs(endTrim - startTrim) / 0.8f);
                }
            }
            if (swipeRotationField != null) {
                extraRotation = swipeRotationField.getFloat(drawable);
            }
        } catch (Throwable ignored) {
        }
        float visAlpha = alphaScale * smoothstep(0.02f, 0.25f, pullProgress);
        if (visAlpha <= 0.01f) {
            return true;
        }
        float scale = 0.50f + 0.50f * pullProgress;
        d.drawPullProgressShape(canvas, cx, cy, baseRadius * scale, color, visAlpha, pullProgress + extraRotation / 360f);
        return true;
    }

    /** Styles {@code SwipeRefreshLayout}'s circle badge with Monet {@code primaryContainer} tokens. */
    public static void styleSwipeRefreshLayout(Object swipeRefreshLayout) {
        if (swipeRefreshLayout == null || !MaterialYouConfig.isExpressiveLoadingIndicatorsEnabled()) {
            return;
        }
        try {
            if (!srlReflectionResolved) {
                srlReflectionResolved = true;
                Class<?> cls = swipeRefreshLayout.getClass();
                try {
                    srlSetBgColorMethod = cls.getMethod("setProgressBackgroundColorSchemeColor", int.class);
                } catch (Throwable ignored) {
                }
                try {
                    srlSetSchemeColorsMethod = cls.getMethod("setColorSchemeColors", int[].class);
                } catch (Throwable ignored) {
                }
            }
            if (srlSetBgColorMethod != null) {
                srlSetBgColorMethod.invoke(swipeRefreshLayout, MaterialYouColorEngine.getPrimaryContainer());
            }
            if (srlSetSchemeColorsMethod != null) {
                srlSetSchemeColorsMethod.invoke(
                        swipeRefreshLayout, (Object) new int[]{MaterialYouColorEngine.getOnPrimaryContainer()});
            }
        } catch (Throwable ignored) {
        }
    }

    private static void ensureSwipeReflection(Class<?> cpdClass) {
        if (swipeReflectionResolved) {
            return;
        }
        swipeReflectionResolved = true;
        try {
            Field ringF = cpdClass.getDeclaredField("mRing");
            ringF.setAccessible(true);
            swipeRingField = ringF;
            Class<?> ringCls = ringF.getType();
            Method startM = ringCls.getDeclaredMethod("getStartTrim");
            startM.setAccessible(true);
            Method endM = ringCls.getDeclaredMethod("getEndTrim");
            endM.setAccessible(true);
            ringGetStartTrimMethod = startM;
            ringGetEndTrimMethod = endM;
        } catch (Throwable ignored) {
        }
        try {
            Field rotF = cpdClass.getDeclaredField("mRotation");
            rotF.setAccessible(true);
            swipeRotationField = rotF;
        } catch (Throwable ignored) {
        }
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    private static float smoothstep(float e0, float e1, float x) {
        float t = clamp01((x - e0) / Math.max(0.0001f, e1 - e0));
        return t * t * (3f - 2f * t);
    }

    private static int derivedContainer(int color) {
        return (color & 0x00FFFFFF) | (0x38 << 24);
    }

    // endregion

    public void setColors(int shapeColor, int containerColor) {
        this.shapeColor = shapeColor;
        this.explicitContainer = containerColor != 0;
        this.containerColor = explicitContainer ? containerColor : derivedContainer(shapeColor);
        invalidateSelf();
    }

    // region Animatable

    @Override
    public void start() {
        startRequested = true;
        startUptimeMs = SystemClock.uptimeMillis();
        schedule();
    }

    @Override
    public void stop() {
        startRequested = false;
        unschedule();
    }

    @Override
    public boolean isRunning() {
        return startRequested && scheduled;
    }

    @Override
    public boolean setVisible(boolean visible, boolean restart) {
        boolean changed = super.setVisible(visible, restart);
        if (!visible) {
            unschedule();
        } else if (startRequested) {
            if (restart || changed) {
                startUptimeMs = SystemClock.uptimeMillis();
            }
            schedule();
        }
        return changed;
    }

    private void schedule() {
        if (!startRequested || !isVisible() || scheduled) {
            return;
        }
        scheduled = true;
        Choreographer.getInstance().postFrameCallback(frameCallback);
    }

    private void unschedule() {
        if (scheduled) {
            scheduled = false;
            Choreographer.getInstance().removeFrameCallback(frameCallback);
        }
    }

    private void onFrame(long frameTimeNanos) {
        scheduled = false;
        if (!startRequested || !isVisible()) {
            return;
        }
        // Detached from its host view: stop instead of animating into the void.
        if (getCallback() == null) {
            startRequested = false;
            return;
        }
        invalidateSelf();
        schedule();
    }

    // endregion

    // region drawing

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) {
            return;
        }
        float cx = b.exactCenterX();
        float cy = b.exactCenterY();
        float radius = Math.min(b.width(), b.height()) * 0.5f;
        float t = (SystemClock.uptimeMillis() - startUptimeMs) / 1000f;
        if (contained) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(scaleAlpha(containerColor, alpha / 255f));
            canvas.drawCircle(cx, cy, radius, paint);
            drawShape(canvas, cx, cy, radius * CONTAINED_SHAPE_FRACTION, shapeColor, alpha / 255f, t);
        } else {
            drawShape(canvas, cx, cy, radius, shapeColor, alpha / 255f, t);
        }
    }

    /**
     * Draws only the morphing shape (no container) into custom views, for example the buffering
     * state of the Play/Pause button. Driven by wall-clock time; the host view only needs to keep
     * invalidating while it is buffering. No allocations per call.
     */
    public void drawInline(Canvas canvas, float cx, float cy, float radius, int color) {
        float t = (SystemClock.uptimeMillis() % 600_000L) / 1000f;
        drawShape(canvas, cx, cy, radius, color, 1f, t);
    }

    /** Contained variant for custom views (e.g. lyrics loading): tonal circle plus morphing shape. */
    public void drawContained(
            Canvas canvas, float cx, float cy, float radius, int shapeColor, int containerColor, float alpha) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(scaleAlpha(containerColor, alpha));
        canvas.drawCircle(cx, cy, radius, paint);
        float t = (SystemClock.uptimeMillis() % 600_000L) / 1000f;
        drawShape(canvas, cx, cy, radius * CONTAINED_SHAPE_FRACTION, shapeColor, alpha, t);
    }

    private void drawPullProgressShape(
            Canvas canvas, float cx, float cy, float radius, int color, float alphaScale, float progress) {
        float clamped = Math.max(0f, Math.min(1.4f, progress));
        float morphPos = clamped * 3f;
        int idx = Math.min(SEQUENCE.length - 2, (int) morphPos);
        float localT = morphPos - idx;
        int from = SEQUENCE[idx];
        int to = SEQUENCE[idx + 1];
        float morphT = ExpressiveCoverShapes.evaluateMorphCurve(clamp01(localT));
        float rotation = reducedMotion ? 0f : (clamped * 180f) % 360f;

        ExpressiveCoverShapes.buildMorphedPath(path, scratch, cx, cy, radius, 1f, from, to, morphT);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(scaleAlpha(color, alphaScale));
        canvas.save();
        if (rotation != 0f) {
            canvas.rotate(rotation, cx, cy);
        }
        canvas.drawPath(path, paint);
        canvas.restore();
    }

    private void drawShape(
            Canvas canvas, float cx, float cy, float radius, int color, float alphaScale, float t) {
        float rotation;
        int from;
        int to;
        float morphT;
        float opacity = alphaScale;
        if (reducedMotion) {
            from = ExpressiveCoverShapes.SHAPE_COOKIE_8;
            to = from;
            morphT = 0f;
            rotation = 0f;
            float breath = 0.5f - 0.5f * (float) Math.cos(2.0 * Math.PI * t / BREATH_PERIOD_SEC);
            opacity *= 0.45f + 0.55f * breath;
        } else {
            float cyc = t % CYCLE_SEC;
            int step = Math.min(SEQUENCE.length - 1, (int) (cyc / STEP_SEC));
            float local = cyc - step * STEP_SEC;
            from = SEQUENCE[step];
            to = SEQUENCE[(step + 1) % SEQUENCE.length];
            morphT = local <= HOLD_SEC
                    ? 0f
                    : ExpressiveCoverShapes.evaluateMorphCurve((local - HOLD_SEC) / MORPH_SEC);
            rotation = (t * ROTATION_DEG_PER_SEC) % 360f;
        }
        ExpressiveCoverShapes.buildMorphedPath(path, scratch, cx, cy, radius, 1f, from, to, morphT);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(scaleAlpha(color, opacity));
        canvas.save();
        if (rotation != 0f) {
            canvas.rotate(rotation, cx, cy);
        }
        canvas.drawPath(path, paint);
        canvas.restore();
    }

    private static int scaleAlpha(int color, float factor) {
        int a = Math.round(((color >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, factor)));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    // endregion

    @Override
    public int getIntrinsicWidth() {
        return Math.round(DEFAULT_SIZE_DP * density);
    }

    @Override
    public int getIntrinsicHeight() {
        return Math.round(DEFAULT_SIZE_DP * density);
    }

    @Override
    public void setAlpha(int alpha) {
        this.alpha = alpha;
        invalidateSelf();
    }

    @Override
    public int getAlpha() {
        return alpha;
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        // Colours are explicit; tint is handled through setTintList / setColors.
    }

    @Override
    public void setTintList(ColorStateList tint) {
        if (tint != null) {
            setColors(tint.getColorForState(getState(), tint.getDefaultColor()),
                    explicitContainer ? containerColor : 0);
        }
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
