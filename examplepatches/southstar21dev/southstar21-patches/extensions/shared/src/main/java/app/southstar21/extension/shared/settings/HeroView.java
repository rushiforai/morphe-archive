package app.southstar21.extension.shared.settings;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * The top of a page: an object centered on a soft glow of its color, which moves with springs (stiffness
 * and damping, as iOS animates), so a change made while another is still moving carries on from where it is.
 * <p>
 * Subclasses draw in dp ({@link #w} by {@link #h}) and keep their moving values in {@link Spring}s; the
 * view draws frames only while something moves, plus a slow breath of the glow while it's on screen.
 */
@SuppressLint("ViewConstructor")
public abstract class HeroView extends View {
    /** How tall the object's area is, in dp. */
    public static final int HEIGHT_DP = 322;

    protected final float density;
    protected final boolean dark;
    protected float w, h;
    protected final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final List<Spring> springs = new ArrayList<>();
    private long lastFrame;
    private final long born = SystemClock.uptimeMillis();

    protected HeroView(Context context, boolean dark) {
        super(context);
        ALIVE.add(this);
        this.dark = dark;
        density = context.getResources().getDisplayMetrics().density;
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    // region Springs

    /** A value that springs to its target, as iOS animates: stiffness {@code k}, damping ratio {@code d}. */
    protected final class Spring {
        public float x, v, target;
        private final float k, d;

        Spring(float start, float k, float d) {
            x = target = start;
            this.k = k;
            this.d = d;
        }

        /** Springs to {@code t} from where it is now, keeping its speed. */
        public void to(float t) {
            if (t == target) return;
            target = t;
            if (!animating()) {
                x = t;
                v = 0;
            }
            lastFrame = 0;
            invalidate();
        }

        /** Jumps to {@code t}, no movement. */
        public void snap(float t) {
            x = target = t;
            v = 0;
        }

        boolean step(float dt) {
            float c = 2f * d * (float) Math.sqrt(k);
            float a = -k * (x - target) - c * v;
            v += a * dt;
            x += v * dt;
            float eps = 0.0006f * Math.max(1f, Math.abs(target));
            if (Math.abs(v) < eps && Math.abs(x - target) < eps) {
                x = target;
                v = 0;
                return false;
            }
            return true;
        }

        /** The value held between 0 and 1, for alphas and scales that mustn't overshoot. */
        public float clamped() {
            return Math.max(0f, Math.min(1f, x));
        }
    }

    /** A spring for a smooth move with a touch of overshoot. */
    protected Spring smooth(float start) {
        return spring(start, 150f, 0.82f);
    }

    /** A spring for something that pops: quick, with a visible bounce. */
    protected Spring bouncy(float start) {
        return spring(start, 320f, 0.55f);
    }

    protected Spring spring(float start, float k, float d) {
        Spring s = new Spring(start, k, d);
        springs.add(s);
        return s;
    }

    /**
     * Whether headers move: not with animations off, and not with Lighter menu on (for older
     * phones), where they are drawn once and stay still.
     */
    protected static boolean animating() {
        return lively();
    }

    private static BooleanSupplier lighterMenu = () -> false;

    /** Where the menu's Lighter menu switch is, for an app that has one. */
    public static void lighterMenu(BooleanSupplier on) {
        lighterMenu = on;
    }

    /** {@link #animating()}, for the live parts outside a header's own drawing (a live bar). */
    public static boolean lively() {
        return ValueAnimator.areAnimatorsEnabled() && !lighterMenu.getAsBoolean();
    }

    /** The headers on screen, so a change of Lighter menu reaches them at once. */
    private static final java.util.Set<HeroView> ALIVE =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /** Lighter menu changed: every header draws again, and moves again if it may. */
    public static void refreshAll() {
        for (HeroView h : new java.util.ArrayList<>(ALIVE)) {
            h.lastFrame = 0;
            h.invalidate();
        }
    }

    /** How many full screen editors are over this one: it holds still under them. */
    private int covers;

    /** A full screen window with root {@code top} covers what's under it. @return the headers it stopped, for {@link #uncover} */
    public static List<HeroView> cover(View top) {
        List<HeroView> under = new ArrayList<>();
        for (HeroView h : ALIVE) {
            if (!h.isAttachedToWindow() || h.getRootView() == top) continue;
            h.covers++;
            under.add(h);
        }
        return under;
    }

    public static void uncover(List<HeroView> covered) {
        for (HeroView h : covered) {
            if (h.covers > 0 && --h.covers > 0) continue;
            h.lastFrame = 0;
            h.invalidate();
        }
    }

    /** Milliseconds since the view was made, for slow idle movement. */
    protected long age() {
        return SystemClock.uptimeMillis() - born;
    }

    // endregion

    // region Drawing

    @Override
    protected final void onDraw(Canvas canvas) {
        w = getWidth() / density;
        h = getHeight() / density;
        if (w <= 0 || h <= 0) return;
        long now = SystemClock.uptimeMillis();
        float dt = lastFrame == 0 ? 1f / 60f : Math.min(1f / 30f, (now - lastFrame) / 1000f);
        lastFrame = now;
        boolean moving = false;
        for (Spring s : springs) moving |= s.step(dt);
        canvas.save();
        canvas.scale(density, density);
        paintHero(canvas);
        paintOver(canvas);
        canvas.restore();
        if (covers > 0 || !isShown() || !animating()) {
            lastFrame = 0;
            return;
        }
        if (!getGlobalVisibleRect(seen)) {
            // Scrolled away, covered, or its page still sliding in: no frames of its own. The
            // window's next frame with it in sight wakes it (see wake), so it starts at once.
            lastFrame = 0;
            parked = true;
            return;
        }
        if (moving || moves()) {
            postInvalidateOnAnimation();
        } else {
            // Only the glow breathing, over seconds: ten frames a second are plenty.
            lastFrame = 0;
            postInvalidateDelayed(100);
        }
    }

    /** Whether the object keeps moving on its own (a loop), so every frame is drawn. */
    protected boolean moves() {
        return false;
    }

    /** Draws the object in dp, {@link #w} by {@link #h}. */
    protected abstract void paintHero(Canvas c);

    /** Draws what goes over the object, in dp too. */
    protected void paintOver(Canvas c) {
    }

    private final android.graphics.Rect seen = new android.graphics.Rect();
    /** Whether it stopped drawing while out of sight. */
    private boolean parked;
    /** Before each frame the window draws: a parked header back in sight starts again. */
    private final android.view.ViewTreeObserver.OnPreDrawListener wake = () -> {
        if (parked && getGlobalVisibleRect(seen)) {
            parked = false;
            lastFrame = 0;
            invalidate();
        }
        return true;
    };

    /** The glow's gradients, made once per color (around 0, radius 1): breathing only scales and fades them. */
    private final java.util.Map<Integer, RadialGradient> glowShaders = new java.util.HashMap<>();

    /** The soft glow of {@code color} behind the object, breathing slowly, {@code alpha} strong. */
    protected void glow(Canvas c, float cx, float cy, float r, int color, float alpha) {
        if (alpha <= 0f) return;
        float breath = animating() ? (float) (0.5 + 0.5 * Math.sin(age() / 5000.0 * 2 * Math.PI)) : 0.5f;
        float rr = r * (1f + 0.05f * breath);
        float a = alpha * (dark ? 0.42f + 0.16f * breath : 0.3f + 0.1f * breath);
        RadialGradient glowShader = glowShaders.get(color);
        if (glowShader == null) {
            int rgb = color & 0x00FFFFFF;
            glowShader = new RadialGradient(0f, 0f, 1f, new int[]{rgb | 0xFF000000, rgb | 0x55000000, rgb},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
            glowShaders.put(color, glowShader);
        }
        c.save();
        c.translate(cx, cy);
        c.scale(rr, rr);
        paint.setShader(glowShader);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF000000);
        paint.setAlpha(Math.round(255 * Math.min(1f, a)));
        c.drawCircle(0f, 0f, 1f, paint);
        paint.setAlpha(255);
        paint.setShader(null);
        c.restore();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(wake);
        lastFrame = 0;
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(wake);
        super.onDetachedFromWindow();
    }

    // endregion
}
