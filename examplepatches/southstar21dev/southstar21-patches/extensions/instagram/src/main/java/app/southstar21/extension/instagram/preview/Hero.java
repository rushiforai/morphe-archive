package app.southstar21.extension.instagram.preview;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.TimeSetting;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.shared.settings.Fluid;

/**
 * The top of a patch's page: one object that stands for the patch, centered on a soft glow of its
 * color, which moves when an option changes. Every movement is a spring (stiffness and damping, as
 * iOS animates), so a change made while another is still moving carries on from where it is.
 * A small black capsule springs open at the top with what changed, then closes.
 * <p>
 * Subclasses draw in dp ({@link #w} by {@link #h}) and keep their moving values in
 * {@link Spring}s; the view draws frames only while something moves, plus a slow breath of the
 * glow while it's on screen.
 */
@SuppressLint("ViewConstructor")
public abstract class Hero extends View implements Changes {
    /** How tall the object's area is, in dp. */
    public static final int HEIGHT_DP = 322;

    protected final PatchSettings patch;
    protected final float density;
    protected final boolean dark;
    /** The page's background, its words and the grey under them. */
    protected final int page, ink, sub;
    protected float w, h;
    protected final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final RectF rect = new RectF();

    private final List<Spring> springs = new ArrayList<>();
    private final Map<String, Drawable> icons = new HashMap<>();
    private long lastFrame;
    private final long born = SystemClock.uptimeMillis();

    protected Hero(Context context, PatchSettings patch) {
        super(context);
        ALIVE.add(this);
        this.patch = patch;
        density = context.getResources().getDisplayMetrics().density;
        Fluid.Palette p = Fluid.Palette.of(context);
        dark = p.dark;
        page = p.bg;
        ink = p.text;
        sub = p.sub;
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        text.setTextAlign(Paint.Align.CENTER);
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

    /** {@link #animating()}, for the live parts outside a header's own drawing (a live bar). */
    public static boolean lively() {
        return ValueAnimator.areAnimatorsEnabled()
                && !app.southstar21.extension.instagram.menu.Performance.LIGHTER_MENU.get();
    }

    /** The headers on screen, so a change of Lighter menu reaches them at once. */
    private static final java.util.Set<Hero> ALIVE =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /** Lighter menu changed: every header draws again, and moves again if it may. */
    public static void refreshAll() {
        for (Hero h : new java.util.ArrayList<>(ALIVE)) {
            h.lastFrame = 0;
            h.invalidate();
        }
    }

    /** Milliseconds since the view was made, for slow idle movement. */
    protected long age() {
        return SystemClock.uptimeMillis() - born;
    }

    // endregion

    // region Changes

    /** An option of the patch changed: the object moves to it, and the capsule says what changed. */
    @Override
    public void changed(Setting setting) {
        if (patch == null) return;
        boolean own = setting == patch.enabled || patch.settings.contains(setting);
        if (!own) return;
        update(setting);
        say(setting == patch.enabled ? patch.title + "  " + (patch.enabled.get() ? "On" : "Off")
                : setting.title + "  " + valueText(setting));
    }

    /** Moves the springs to the stored values; {@code setting} is what changed, or null at the start. */
    protected abstract void update(Setting setting);

    /** The word for a switch in the capsule. */
    protected String word(BooleanSetting s, boolean on) {
        return on ? "On" : "Off";
    }

    protected String valueText(Setting s) {
        if (s instanceof BooleanSetting) return word((BooleanSetting) s, ((BooleanSetting) s).get());
        if (s instanceof IntSetting) {
            IntSetting n = (IntSetting) s;
            String u = n.unit == null ? "" : n.unit;
            if (":00".equals(u)) return TimeSetting.format(n.get() * 60);
            return u.isEmpty() || "%".equals(u) || "×".equals(u) ? n.get() + u : n.get() + " " + u;
        }
        if (s instanceof TimeSetting) return TimeSetting.format(((TimeSetting) s).get());
        if (s instanceof ChoiceSetting) {
            ChoiceSetting c = (ChoiceSetting) s;
            int i = c.get();
            return c.labels != null && i >= 0 && i < c.labels.length ? c.labels[i] : "";
        }
        return "";
    }

    private final Spring capsule = spring(0f, 260f, 0.72f);
    private String capsuleText = "";
    private final Runnable closeCapsule = () -> capsule.to(0f);

    private void say(String s) {
        capsuleText = s;
        capsule.to(1f);
        removeCallbacks(closeCapsule);
        postDelayed(closeCapsule, 1900);
        setContentDescription(s);
        announceForAccessibility(s);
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
        drawCapsule(canvas);
        canvas.restore();
        if (!isShown() || !animating()) {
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

    /** One of the menu's line icons, {@code size} dp, centered on ({@code cx}, {@code cy}). */
    protected void icon(Canvas c, String kind, float cx, float cy, float size, int color, float stroke, float alpha) {
        String key = kind + "/" + color + "/" + stroke;
        Drawable d = icons.get(key);
        if (d == null) {
            d = PatchIcons.line(kind, color, 1f, 24f, stroke);
            if (d == null) return;
            icons.put(key, d);
        }
        c.save();
        c.translate(cx - size / 2f, cy - size / 2f);
        c.scale(size / 24f, size / 24f);
        d.setBounds(0, 0, 24, 24);
        d.setAlpha(Math.round(255 * Math.max(0f, Math.min(1f, alpha))));
        d.draw(c);
        c.restore();
    }

    /** Words centered on {@code cx}. */
    protected void say(Canvas c, String s, float cx, float y, float sp, int color, boolean bold) {
        text.setTextSize(sp);
        text.setColor(color);
        text.setTypeface(bold ? MEDIUM : Typeface.DEFAULT);
        c.drawText(s, cx, y, text);
    }

    protected static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    protected static int withAlpha(int color, float a) {
        int alpha = Math.round(((color >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, a)));
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    protected static float lerp(float a, float b, float f) {
        return a + (b - a) * f;
    }

    protected static int mix(int a, int b, float f) {
        return app.southstar21.extension.shared.settings.ColorMath.mix(a, b, Math.max(0f, Math.min(1f, f)));
    }

    /** The capsule: a black pill that grows from a dot at the top, with a teal light and what changed. */
    private void drawCapsule(Canvas c) {
        float f = capsule.x;
        if (f <= 0.01f || capsuleText.isEmpty()) return;
        text.setTextSize(13.5f);
        text.setTypeface(MEDIUM);
        float full = text.measureText(capsuleText) + 46f;
        float cw = lerp(12f, full, f), ch = lerp(12f, 34f, Math.min(1f, f));
        // Low enough that its whole shadow (12 blur, 4 down) stays inside the header.
        float cx = w / 2f, top = 22f;
        rect.set(cx - cw / 2f, top, cx + cw / 2f, top + ch);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(withAlpha(0xFF000000, Math.min(1f, f * 3f)));
        paint.setShadowLayer(12f, 0f, 4f, withAlpha(0x66000000, Math.min(1f, f)));
        c.drawRoundRect(rect, ch / 2f, ch / 2f, paint);
        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(0.6f);
        paint.setColor(withAlpha(0x33FFFFFF, Math.min(1f, f)));
        c.drawRoundRect(rect, ch / 2f, ch / 2f, paint);
        paint.setStyle(Paint.Style.FILL);
        float words = Math.max(0f, Math.min(1f, f * 2f - 1f));
        if (words <= 0f) return;
        c.save();
        c.clipRect(rect);
        paint.setColor(withAlpha(0xFF30D1C4, words));
        c.drawCircle(rect.left + 18f, rect.centerY(), 4f, paint);
        text.setColor(withAlpha(0xFFFFFFFF, words));
        text.setTextAlign(Paint.Align.LEFT);
        c.drawText(capsuleText, rect.left + 30f, rect.centerY() + 4.8f, text);
        text.setTextAlign(Paint.Align.CENTER);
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
        removeCallbacks(closeCapsule);
        super.onDetachedFromWindow();
    }

    // endregion
}
