package app.southstar21.extension.youtubemusic.settings;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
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

import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;

/**
 * A moving picture of a patch, at the top of its page (a header) or in an option's "?" sheet (a
 * demo). It draws a small piece of YouTube Music as the patch changes it, on a soft glow of the
 * patch's color, and every movement is a spring, as iOS animates, so a change made while another
 * still moves carries on from where it is.
 * <p>
 * As a header it follows the stored settings and plays each change as it's made, with a small
 * black capsule at the top saying what changed. As a demo it shows one option: that option goes
 * back and forth between its values on its own (the rest as they're set), with its value in a
 * caption at the foot.
 * <p>
 * Subclasses draw in dp in a 300 dp tall space ({@link #w} wide), reading options through
 * {@link #on}, {@link #pick} and {@link #num}, and keep their moving values in {@link Spring}s.
 * The view draws only while something moves, or while it loops, and not while it's out of sight.
 */
@SuppressLint("ViewConstructor")
abstract class Art extends View implements Changes {
    /** How tall a header is, and the space every picture is drawn in, in dp. */
    static final int HEIGHT_DP = 300;
    /** How tall a demo is, in dp: the picture drawn smaller. */
    static final int DEMO_DP = 260;

    protected final PatchSettings patch;
    /** The option a demo shows, or null for a header. */
    protected final Setting demo;
    protected final float density;
    protected final boolean dark;
    protected final int page, ink, sub;
    protected float w, h;
    protected final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final RectF rect = new RectF();

    private final List<Spring> springs = new ArrayList<>();
    private final Map<String, Drawable> icons = new HashMap<>();
    private long lastFrame;
    private final long born = SystemClock.uptimeMillis();

    /** The demo's value for its option, standing in for the stored one. */
    private Object demoValue;
    private int demoStep;
    private static final long DEMO_EVERY_MS = 2000;

    protected Art(Context context, PatchSettings patch, Setting demo) {
        super(context);
        ALIVE.add(this);
        this.patch = patch;
        this.demo = demo;
        density = context.getResources().getDisplayMetrics().density;
        // The menu is always dark, whatever the phone's theme.
        Fluid.Palette p = new Fluid.Palette(true);
        dark = p.dark;
        page = p.bg;
        ink = p.text;
        sub = p.sub;
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        text.setTextAlign(Paint.Align.CENTER);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        if (demo != null) demoValue = demoValue(0);
    }

    // region Values

    /** A switch's value: the demo's while it shows that switch, else the stored one. */
    protected boolean on(BooleanSetting s) {
        if (s == null) return false;
        if (s == demo && demoValue instanceof Boolean) return (Boolean) demoValue;
        return s.get();
    }

    /** A choice's index: the demo's while it shows that choice, else the stored one. */
    protected int pick(ChoiceSetting s) {
        if (s == null) return 0;
        if (s == demo && demoValue instanceof Integer) return (Integer) demoValue;
        return s.get();
    }

    /** A number: the demo's while it shows that number, else the stored one. */
    protected int num(IntSetting s) {
        if (s == null) return 0;
        if (s == demo && demoValue instanceof Integer) return (Integer) demoValue;
        return s.get();
    }

    /** Whether the patch is on: its own switch, if it has one. */
    protected boolean patchOn() {
        return patch == null || patch.master == null || on(patch.master);
    }

    /** The demo's {@code step}th value: a switch off then on, a choice through its values, a number low then high. */
    private Object demoValue(int step) {
        if (demo instanceof BooleanSetting) return step % 2 == 1;
        if (demo instanceof ChoiceSetting) {
            String[] labels = ((ChoiceSetting) demo).labels;
            return labels == null || labels.length == 0 ? 0 : step % labels.length;
        }
        if (demo instanceof IntSetting) {
            IntSetting n = (IntSetting) demo;
            int[] stops = {n.min, n.min + (n.max - n.min) / 2, n.max};
            return stops[step % stops.length];
        }
        return null;
    }

    /** The demo's caption: the value it shows now. */
    private String demoCaption() {
        if (demoValue instanceof Boolean) return (Boolean) demoValue ? "On" : "Off";
        if (demo instanceof ChoiceSetting && demoValue instanceof Integer) {
            String[] labels = ((ChoiceSetting) demo).labels;
            int i = (Integer) demoValue;
            return labels != null && i >= 0 && i < labels.length ? labels[i] : "";
        }
        if (demo instanceof IntSetting && demoValue instanceof Integer) {
            IntSetting n = (IntSetting) demo;
            return demoValue + (n.unit == null ? "" : n.unit);
        }
        return "";
    }

    private final Runnable nextDemo = new Runnable() {
        @Override
        public void run() {
            demoStep++;
            demoValue = demoValue(demoStep);
            update(demo);
            captionPop.snap(0.9f);
            captionPop.to(1f);
            invalidate();
            postDelayed(this, DEMO_EVERY_MS);
        }
    };

    // endregion

    // region Springs

    /** A value that springs to its target: stiffness {@code k}, damping ratio {@code d}. */
    protected final class Spring {
        public float x, v, target;
        private final float k, d;

        Spring(float start, float k, float d) {
            x = target = start;
            this.k = k;
            this.d = d;
        }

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

        public float clamped() {
            return Math.max(0f, Math.min(1f, x));
        }
    }

    /** A smooth move with a touch of overshoot. */
    protected Spring smooth(float start) {
        return spring(start, 150f, 0.82f);
    }

    /** Something that pops: quick, with a visible bounce. */
    protected Spring bouncy(float start) {
        return spring(start, 320f, 0.6f);
    }

    /**
     * Puts every spring where the values are now, without moving: the end of a subclass's
     * constructor, so a picture opens as things are instead of moving there.
     */
    protected final void settle() {
        update(null);
        for (Spring s : springs) s.snap(s.target);
    }

    protected Spring spring(float start, float k, float d) {
        Spring s = new Spring(start, k, d);
        springs.add(s);
        return s;
    }

    /** Whether pictures move: not with animations off, and not with Lighter settings menu on. */
    protected static boolean animating() {
        return ValueAnimator.areAnimatorsEnabled() && !Performance.LIGHTER_MENU.get();
    }

    private static final java.util.Set<Art> ALIVE =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /** Lighter settings menu changed: every picture draws again, and moves again if it may. */
    static void refreshAll() {
        app.southstar21.extension.shared.settings.HeroView.refreshAll();
        for (Art a : new ArrayList<>(ALIVE)) {
            a.lastFrame = 0;
            a.invalidate();
        }
    }

    /** Seconds since the picture was made, for slow loops. */
    protected float time() {
        return animating() ? (SystemClock.uptimeMillis() - born) / 1000f : 0f;
    }

    // endregion

    // region Changes

    /** A setting changed: the picture moves to it, and the capsule says what changed (headers only). */
    @Override
    public void changed(Setting setting) {
        if (patch == null || demo != null) return;
        boolean own = setting == patch.master || patch.settings().contains(setting);
        if (!own) return;
        update(setting);
        String value = setting == patch.master ? (patch.master.get() ? "On" : "Off") : setting.valueText();
        say(Tr.t(setting == patch.master ? patch.title : setting.title)
                + (value == null || value.isEmpty() ? "" : "  " + Tr.t(value)));
    }

    /** Moves the springs to the values now; {@code setting} is what changed, or null at the start. */
    protected abstract void update(Setting setting);

    private final Spring capsule = spring(0f, 260f, 0.72f);
    private final Spring captionPop = spring(1f, 260f, 0.6f);
    private String capsuleText = "";
    private final Runnable closeCapsule = () -> capsule.to(0f);

    /** {@code s} is translated already, part by part: glued together it's in no table. */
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
        float rw = getWidth() / density, rh = getHeight() / density;
        if (rw <= 0 || rh <= 0) return;
        long now = SystemClock.uptimeMillis();
        float dt = lastFrame == 0 ? 1f / 60f : Math.min(1f / 30f, (now - lastFrame) / 1000f);
        lastFrame = now;
        boolean moving = false;
        for (Spring s : springs) moving |= s.step(dt);
        canvas.save();
        canvas.scale(density, density);
        // Every picture is drawn in its own height (300 dp for a page's); a demo shows it smaller.
        // A demo keeps a strip at its foot for the caption, under the picture.
        float design = designHeight();
        float strip = demo != null ? CAPTION_DP : 0f;
        float k = Math.min(1f, (rh - strip) / design);
        canvas.scale(k, k);
        w = rw / k;
        h = design;
        paintArt(canvas);
        if (demo == null) drawCapsule(canvas);
        else drawCaption(canvas, rh / k - strip / k / 2f);
        canvas.restore();
        // Not under a dialog over the page either (the garage, a sheet): it goes on once that's gone.
        if (!isShown() || !animating() || !hasWindowFocus()) {
            lastFrame = 0;
            return;
        }
        if (!getGlobalVisibleRect(seen)) {
            lastFrame = 0;
            parked = true;
            return;
        }
        if (moving || moves()) {
            postInvalidateOnAnimation();
        } else {
            lastFrame = 0;
            postInvalidateDelayed(100);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) invalidate();
    }

    /** The height the picture is drawn in, in dp. */
    protected float designHeight() {
        return HEIGHT_DP;
    }

    /** Whether the picture loops on its own, so every frame is drawn. */
    protected boolean moves() {
        return false;
    }

    /** Draws the picture in dp, {@link #w} wide and 300 tall. */
    protected abstract void paintArt(Canvas c);

    private final android.graphics.Rect seen = new android.graphics.Rect();
    private boolean parked;
    private final android.view.ViewTreeObserver.OnPreDrawListener wake = () -> {
        if (parked && getGlobalVisibleRect(seen)) {
            parked = false;
            lastFrame = 0;
            invalidate();
        }
        return true;
    };

    private final Map<Integer, RadialGradient> glowShaders = new HashMap<>();

    /** The soft glow of {@code color}, breathing slowly. */
    protected void glow(Canvas c, float cx, float cy, float r, int color, float alpha) {
        if (alpha <= 0f) return;
        float breath = animating() ? (float) (0.5 + 0.5 * Math.sin(time() / 5.0 * 2 * Math.PI)) : 0.5f;
        float rr = r * (1f + 0.05f * breath);
        float a = alpha * (0.42f + 0.16f * breath);
        RadialGradient g = glowShaders.get(color);
        if (g == null) {
            int rgb = color & 0x00FFFFFF;
            g = new RadialGradient(0f, 0f, 1f, new int[]{rgb | 0xFF000000, rgb | 0x55000000, rgb},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
            glowShaders.put(color, g);
        }
        c.save();
        c.translate(cx, cy);
        c.scale(rr, rr);
        paint.setShader(g);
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
        if (alpha <= 0.01f) return;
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

    /** A filled rounded box. */
    protected void box(Canvas c, float l, float t, float r, float b, float radius, int color) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        rect.set(l, t, r, b);
        c.drawRoundRect(rect, radius, radius, paint);
    }

    /** A grey bar standing in for a line of words. */
    protected void words(Canvas c, float l, float cy, float width, float height, int color) {
        box(c, l, cy - height / 2f, l + width, cy + height / 2f, height / 2f, color);
    }

    /** Album art: a gradient square with a soft sun, {@code variant} picks its colors. */
    protected void cover(Canvas c, float l, float t, float size, float radius, int variant, float alpha) {
        if (alpha <= 0.01f || size <= 0.5f) return;
        int[][] skies = {{0xFFFF7E5F, 0xFF6A3093}, {0xFF2193B0, 0xFF6DD5ED}, {0xFFDA4453, 0xFF89216B},
                {0xFF11998E, 0xFF38EF7D}, {0xFFF7971E, 0xFFFFD200}, {0xFF8E2DE2, 0xFF4A00E0}};
        int[] sky = skies[Math.floorMod(variant, skies.length)];
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(l, t, l + size, t + size, sky[0], sky[1], Shader.TileMode.CLAMP));
        paint.setColor(0xFF000000);
        paint.setAlpha(Math.round(255 * alpha));
        rect.set(l, t, l + size, t + size);
        c.drawRoundRect(rect, radius, radius, paint);
        paint.setShader(null);
        paint.setColor(withAlpha(0x66FFFFFF, alpha));
        c.drawCircle(l + size * 0.68f, t + size * 0.36f, size * 0.14f, paint);
        paint.setAlpha(255);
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

    /** {@code a} to {@code b} by {@code f}, see-through included. */
    protected static int mix(int a, int b, float f) {
        f = Math.max(0f, Math.min(1f, f));
        int ca = (a >>> 24) + Math.round(((b >>> 24) - (a >>> 24)) * f);
        int cr = ((a >> 16) & 0xFF) + Math.round((((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * f);
        int cg = ((a >> 8) & 0xFF) + Math.round((((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * f);
        int cb = (a & 0xFF) + Math.round(((b & 0xFF) - (a & 0xFF)) * f);
        return (ca << 24) | (cr << 16) | (cg << 8) | cb;
    }

    /** The capsule: a black pill that grows from a dot at the top, with a light and what changed. */
    private void drawCapsule(Canvas c) {
        float f = capsule.x;
        if (f <= 0.01f || capsuleText.isEmpty()) return;
        text.setTextSize(13.5f);
        text.setTypeface(MEDIUM);
        float full = text.measureText(capsuleText) + 46f;
        float cw = lerp(12f, full, f), ch = lerp(12f, 34f, Math.min(1f, f));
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
        float wordsIn = Math.max(0f, Math.min(1f, f * 2f - 1f));
        if (wordsIn <= 0f) return;
        c.save();
        c.clipRect(rect);
        paint.setColor(withAlpha(0xFFFF4E45, wordsIn));
        c.drawCircle(rect.left + 18f, rect.centerY(), 4f, paint);
        text.setColor(withAlpha(0xFFFFFFFF, wordsIn));
        text.setTextAlign(Paint.Align.LEFT);
        c.drawText(capsuleText, rect.left + 30f, rect.centerY() + 4.8f, text);
        text.setTextAlign(Paint.Align.CENTER);
        c.restore();
    }

    /** Room for a demo's caption, under its picture, in dp. */
    private static final float CAPTION_DP = 40f;

    /** A demo's caption: the value it shows, on a dark pill centered on {@code cy}. */
    private void drawCaption(Canvas c, float cy) {
        String s = Tr.t(demoCaption());
        if (s.isEmpty()) return;
        text.setTextSize(15f);
        text.setTypeface(MEDIUM);
        float cw = text.measureText(s) + 32f, ch = 32f;
        float cx = w / 2f;
        float k = captionPop.x;
        c.save();
        c.scale(k, k, cx, cy);
        rect.set(cx - cw / 2f, cy - ch / 2f, cx + cw / 2f, cy + ch / 2f);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xE6000000);
        paint.setShadowLayer(10f, 0f, 3f, 0x66000000);
        c.drawRoundRect(rect, ch / 2f, ch / 2f, paint);
        paint.clearShadowLayer();
        say(c, s, cx, cy + 5.2f, 15f, 0xFFFFFFFF, true);
        c.restore();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(wake);
        lastFrame = 0;
        if (demo != null) postDelayed(nextDemo, DEMO_EVERY_MS);
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(wake);
        removeCallbacks(closeCapsule);
        removeCallbacks(nextDemo);
        super.onDetachedFromWindow();
    }

    // endregion
}
