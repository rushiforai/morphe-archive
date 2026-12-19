package app.template.extension.sofascore;

import android.annotation.TargetApi;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;

import app.template.extension.hevalcontrols.HevalSettings;
import kotlin.jvm.functions.Function1;

/**
 * "Frosted glass" option of "Glass navigation bar": the floating pill and the round first-tab button
 * show a blurred copy of the page behind them (Android 12L and newer).
 * <p>
 * The patch routes the shadow modifier of both composables through {@link #pillShadow} and
 * {@link #buttonShadow}. When the option is on they add two draw callbacks: one in front of the
 * shadow, which reads where the surface sits inside the bar (the canvas matrix), and one right after
 * the shadow's graphics layer, which draws the blur clipped to the capsule shape. The stock background
 * call comes next in the modifier chain, so it paints over the blur with the translucent colour from
 * {@link #tint}; nothing else opaque sits between them. The blur is a render node that records the
 * ViewPager2 page once per position; it shares the page's child render nodes, so it stays current
 * while the page scrolls without drawing the bar again.
 * <p>
 * The translucent colour is chosen at composition time, before any blur exists, and a composable is
 * not recomposed just because its first frame was drawn. So the second callback paints the opaque
 * stock surface colour instead whenever the blur cannot be drawn (not recorded yet, software canvas,
 * option switched off since, or a failure): the bar then looks stock until the blur is there. Below
 * Android 12L, with the option off, or after any failure (reported once), the next composition uses
 * the stock shadow and the tint-only look.
 */
@SuppressWarnings("unused")
public final class FrostedGlass {

    static final String FEATURE = "sofascore.glass_navigation_bar_blur";
    private static final String GLASS_FEATURE = "sofascore.glass_navigation_bar";

    /** Android 12L: Android 12's RenderEffect can reuse a stale blurred snapshot of an unchanged node. */
    private static final int MIN_SDK = 32;

    /** Small enough that shapes and colours of the page still read through (FotMob's bar uses 7 dp). */
    private static final float BLUR_RADIUS_DP = 10f;
    /** A blur alone makes the colours dull and grey (FotMob's vibrancy). */
    private static final float SATURATION = 1.5f;

    private static final Surface PILL = new Surface();
    private static final Surface BUTTON = new Surface();

    private static WeakReference<View> barRef = new WeakReference<>(null);
    private static WeakReference<View> pagerRef = new WeakReference<>(null);
    private static boolean failed;

    /** Opaque ARGB of the last grey bar colour, painted under the page (not every page has a background). */
    private static int surfaceColor = 0xFF000000;

    private static Paint coverPaint;

    private FrostedGlass() { }

    // ---------------------------------------------------------------------------------------
    // Hooks
    // ---------------------------------------------------------------------------------------

    /** Patched in at the start of DynamicBottomNavigation.setupWithViewPager: the bar and the page behind it. */
    public static void attach(View bar, View pager) {
        try {
            if (bar == null || pager == null) return;
            boolean sameBar = barRef.get() == bar;
            barRef = new WeakReference<>(bar);
            pagerRef = new WeakReference<>(pager);
            // A recreated activity brings a new bar and page: never reuse the old recording or position.
            PILL.reset();
            BUTTON.reset();
            if (Build.VERSION.SDK_INT < MIN_SDK) return;
            Blur.reset();
            if (sameBar) return; // its pre-draw listener is already there
            bar.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    follow();
                    return true;
                }
            });
        } catch (Throwable failure) {
            fail(failure);
        }
    }

    /** True while the bar should be frosted: both switches on, Android 12L+, no failure so far. */
    public static boolean isActive() {
        if (failed || Build.VERSION.SDK_INT < MIN_SDK) return false;
        try {
            return HevalSettings.isEnabled(GLASS_FEATURE) && HevalSettings.isEnabled(FEATURE);
        } catch (Throwable failure) {
            return false;
        }
    }

    /** The pill's shadow call: stock, or framed by the two draw callbacks. */
    public static Object pillShadow(Object modifier, float elevation, Object shape, boolean clip, int mask) {
        return frostedShadow(PILL, modifier, elevation, shape, clip, mask);
    }

    /** The first-tab button's shadow call: stock, or framed by the two draw callbacks. */
    public static Object buttonShadow(Object modifier, float elevation, Object shape, boolean clip, int mask) {
        return frostedShadow(BUTTON, modifier, elevation, shape, clip, mask);
    }

    private static Object frostedShadow(Surface surface, Object modifier, float elevation, Object shape,
                                        boolean clip, int mask) {
        if (!isActive()) return shadow(modifier, elevation, shape, clip, mask);
        Object located = modifier;
        try {
            located = drawBehind(modifier, surface.locate);
        } catch (Throwable failure) {
            fail(failure);
        }
        Object shadowed = shadow(located, elevation, shape, clip, mask);
        try {
            return isActive() ? drawBehind(shadowed, surface.frost) : shadowed;
        } catch (Throwable failure) {
            fail(failure);
            return shadowed;
        }
    }

    /**
     * The bar colour while frosted (called by {@link GlassNavigationBar#tint}): a grey surface colour
     * becomes translucent in both themes ({@link GlassNavigationBar#frosted}); a saturated colour (a
     * world-cup team colour) stays opaque.
     */
    static long tint(long color) {
        long frosted = GlassNavigationBar.frosted(color);
        if (frosted != color) surfaceColor = 0xFF000000 | (int) (color >>> 32);
        return frosted;
    }

    // ---------------------------------------------------------------------------------------
    // App methods. Bodies replaced at patch time with calls of Sofascore's obfuscated Compose code.
    // ---------------------------------------------------------------------------------------

    /** Modifier.shadow(elevation, shape, clip) with its $default mask. */
    static Object shadow(Object modifier, float elevation, Object shape, boolean clip, int mask) {
        return modifier;
    }

    /** Modifier.drawBehind(onDraw). */
    static Object drawBehind(Object modifier, Function1<Object, Object> onDraw) {
        return modifier;
    }

    /** DrawScope.drawContext.canvas.nativeCanvas. */
    static Canvas nativeCanvas(Object drawScope) {
        return null;
    }

    // ---------------------------------------------------------------------------------------
    // Drawing
    // ---------------------------------------------------------------------------------------

    private static void fail(Throwable failure) {
        if (failed) return;
        failed = true;
        HevalSettings.reportFailure(FEATURE, failure);
    }

    /** Before each frame: records the blur again if the bar or the page moved. */
    private static void follow() {
        try {
            if (!isActive()) return;
            PILL.record(false);
            BUTTON.record(false);
        } catch (Throwable failure) {
            fail(failure);
        }
    }

    /** The AndroidComposeView inside the bar (AbstractComposeView holds it as its only child). */
    private static View composeRoot(View bar) {
        View view = bar;
        while (view instanceof ViewGroup group && group.getChildCount() == 1) {
            view = group.getChildAt(0);
        }
        return view;
    }

    /** The opaque stock surface colour in the capsule: what the translucent background needs without a blur. */
    private static void cover(Canvas canvas) {
        try {
            int width = canvas.getWidth();
            int height = canvas.getHeight();
            if (width <= 0 || height <= 0) return;
            if (coverPaint == null) coverPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            coverPaint.setColor(surfaceColor);
            float radius = Math.min(width, height) / 2f;
            canvas.drawRoundRect(0f, 0f, width, height, radius, radius, coverPaint);
        } catch (Throwable failure) {
            fail(failure);
        }
    }

    /** One frosted surface: where it sits in the bar, its size and its blur render node. */
    static final class Surface {
        final Function1<Object, Object> locate = new Locate(this);
        final Function1<Object, Object> frost = new Frost(this);

        private final int[] rootPosition = new int[2];
        private final int[] pagerPosition = new int[2];

        float originX;
        float originY;
        boolean located;
        int width;
        int height;

        /** Offset of the page from the surface at the last recording; MIN_VALUE before the first one. */
        private int recordedX = Integer.MIN_VALUE;
        private int recordedY = Integer.MIN_VALUE;
        private int recordedWidth;
        private int recordedHeight;
        private int recordedColor;

        private Object blur;

        /** Forgets the position, size and recording (a new bar or page). */
        void reset() {
            this.located = false;
            this.width = 0;
            this.height = 0;
            this.recordedX = Integer.MIN_VALUE;
            this.recordedY = Integer.MIN_VALUE;
            this.recordedWidth = 0;
            this.recordedHeight = 0;
            this.recordedColor = 0;
            Object old = this.blur;
            this.blur = null;
            if (old != null && Build.VERSION.SDK_INT >= MIN_SDK) Blur.discard(old);
        }

        /** Records the page into the blur node when anything changed (or [force]); false if not ready. */
        boolean record(boolean force) {
            View bar = barRef.get();
            View pager = pagerRef.get();
            if (bar == null || pager == null || !located || width <= 0 || height <= 0) return false;
            composeRoot(bar).getLocationInWindow(this.rootPosition);
            pager.getLocationInWindow(this.pagerPosition);
            int offsetX = this.pagerPosition[0] - this.rootPosition[0] - Math.round(this.originX);
            int offsetY = this.pagerPosition[1] - this.rootPosition[1] - Math.round(this.originY);
            if (!force && this.blur != null && offsetX == this.recordedX && offsetY == this.recordedY
                    && this.width == this.recordedWidth && this.height == this.recordedHeight
                    && surfaceColor == this.recordedColor) {
                return true;
            }
            Blur.record(this, pager, offsetX, offsetY);
            this.recordedX = offsetX;
            this.recordedY = offsetY;
            this.recordedWidth = this.width;
            this.recordedHeight = this.height;
            this.recordedColor = surfaceColor;
            return true;
        }
    }

    /** In front of the shadow: the canvas matrix there is the surface's offset inside the bar. */
    static final class Locate implements Function1<Object, Object> {
        private final Surface surface;
        private final Matrix matrix = new Matrix();
        private final float[] values = new float[9];

        Locate(Surface surface) {
            this.surface = surface;
        }

        @Override
        @SuppressWarnings("deprecation")
        public Object invoke(Object drawScope) {
            try {
                if (!isActive()) return null;
                Canvas canvas = nativeCanvas(drawScope);
                if (canvas == null || !canvas.isHardwareAccelerated()) return null;
                canvas.getMatrix(this.matrix);
                this.matrix.getValues(this.values);
                this.surface.originX = this.values[Matrix.MTRANS_X];
                this.surface.originY = this.values[Matrix.MTRANS_Y];
                this.surface.located = true;
            } catch (Throwable failure) {
                fail(failure);
            }
            return null;
        }
    }

    /**
     * Inside the shadow's graphics layer, under the background: the blur clipped to the capsule, or the
     * opaque stock colour while there is no blur to draw.
     */
    static final class Frost implements Function1<Object, Object> {
        private final Surface surface;

        Frost(Surface surface) {
            this.surface = surface;
        }

        @Override
        public Object invoke(Object drawScope) {
            Canvas canvas = null;
            boolean frosted = false;
            try {
                canvas = nativeCanvas(drawScope);
                frosted = canvas != null && isActive() && frost(canvas);
            } catch (Throwable failure) {
                fail(failure);
            }
            if (!frosted && canvas != null) cover(canvas);
            return null;
        }

        private boolean frost(Canvas canvas) {
            if (!canvas.isHardwareAccelerated()) return false;
            View bar = barRef.get();
            int width = canvas.getWidth();
            int height = canvas.getHeight();
            if (bar == null || width <= 0 || height <= 0) return false;
            if (width > bar.getWidth() + 1 || height > bar.getHeight() + 1) {
                throw new IllegalStateException("Frost canvas is not the surface's layer");
            }
            this.surface.width = width;
            this.surface.height = height;
            if (!this.surface.record(false)) return false;
            return Blur.draw(this.surface, canvas);
        }
    }

    /** The RenderNode work, loaded only on Android 12L and newer. */
    @TargetApi(MIN_SDK)
    static final class Blur {
        private static final Path CAPSULE = new Path();
        private static RenderEffect effect;

        private Blur() { }

        /** A new bar may sit on a screen with another density: build the effect again. */
        static void reset() {
            effect = null;
        }

        static void discard(Object blur) {
            ((RenderNode) blur).discardDisplayList();
        }

        static void record(Surface surface, View pager, int offsetX, int offsetY) {
            RenderNode node = (RenderNode) surface.blur;
            if (node == null) {
                node = new RenderNode("heval_frosted_glass");
                node.setRenderEffect(effect(pager));
                surface.blur = node;
            }
            node.setPosition(0, 0, surface.width, surface.height);
            RecordingCanvas recording = node.beginRecording(surface.width, surface.height);
            try {
                recording.drawColor(surfaceColor);
                recording.translate(offsetX, offsetY);
                pager.draw(recording);
            } finally {
                node.endRecording();
            }
        }

        /** Draws the recorded blur clipped to the capsule; false when there is no recording to draw. */
        static boolean draw(Surface surface, Canvas canvas) {
            RenderNode node = (RenderNode) surface.blur;
            if (node == null || !node.hasDisplayList()) return false;
            float radius = Math.min(surface.width, surface.height) / 2f;
            CAPSULE.rewind();
            CAPSULE.addRoundRect(0f, 0f, surface.width, surface.height, radius, radius, Path.Direction.CW);
            int saved = canvas.save();
            try {
                canvas.clipPath(CAPSULE);
                canvas.drawRenderNode(node);
            } finally {
                canvas.restoreToCount(saved);
            }
            return true;
        }

        private static RenderEffect effect(View pager) {
            if (effect == null) {
                float radius = BLUR_RADIUS_DP * pager.getResources().getDisplayMetrics().density;
                ColorMatrix saturation = new ColorMatrix();
                saturation.setSaturation(SATURATION);
                effect = RenderEffect.createBlurEffect(radius, radius,
                        RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(saturation)),
                        Shader.TileMode.CLAMP);
            }
            return effect;
        }
    }
}
