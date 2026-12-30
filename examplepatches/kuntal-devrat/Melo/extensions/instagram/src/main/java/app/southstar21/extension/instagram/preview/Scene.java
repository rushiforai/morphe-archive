package app.southstar21.extension.instagram.preview;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.StringSetting;
import app.southstar21.extension.instagram.settings.TimeSetting;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.shared.settings.Fluid;

/**
 * A small drawn piece of Instagram that acts out a patch's options. One scene serves both places
 * options are shown:
 * <ul>
 *   <li>On the patch's page, pinned under the top bar: it shows the stored values, and each time
 *       an option changes it plays that change once (the old value turning into the new one) with
 *       the option's name and value in a caption, then rests on the last frame.</li>
 *   <li>In an option's "?" sheet ({@code demo}): it loops what the option does. A switch is shown
 *       on or off as the sheet's Off and On pick it ({@link #force}); a number sweeps from its
 *       lowest to its highest value.</li>
 * </ul>
 * Scenes draw in dp: the canvas is scaled once, and {@link #w} and {@link #h} are the size in dp.
 * They only draw new frames while something moves: on a page for a few seconds after a change, in
 * a sheet while it's on screen.
 */
@SuppressLint("ViewConstructor")
public abstract class Scene extends View implements Demo {
    /** How long a page's scene plays a change before it rests on its last frame. */
    static final long PAGE_PLAY_MS = 5200;
    /** A demo's loop: before, the change, after, and back. */
    static final long LOOP_MS = 3600;

    protected final PatchSettings patch;
    protected final boolean demo;
    protected final float density;
    /** The menu's theme: the scene shows Instagram in the same one. */
    protected final boolean dark;
    /** Instagram's own colors for the theme: the page, its words, the grey under them, lines. */
    protected final int bg, ink, sub, line, chip;

    /** The option acted out; null for the patch as a whole. */
    protected Setting focus;
    private final Map<Setting, Object> forced = new HashMap<>();
    private Object before;
    private long start;
    private Consumer<Boolean> onToggled;

    protected float w, h;
    protected final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final Path path = new Path();
    protected final RectF rect = new RectF();
    private final Paint captionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Map<String, Drawable> icons = new HashMap<>();
    private final LinearGradient[] skies = new LinearGradient[SKIES.length];
    private static final int[][] SKIES = {{0xFF3F95DA, 0xFFC4E8F8}, {0xFF5B3E7A, 0xFFE98A6B},
            {0xFF2E3A6E, 0xFFF6BD60}, {0xFF2F7D6B, 0xFFCDEBB8}, {0xFFB0487A, 0xFFF7C6A3}};

    protected Scene(Context context, PatchSettings patch, Setting focus, boolean demo) {
        super(context);
        this.patch = patch;
        this.focus = focus;
        this.demo = demo;
        density = context.getResources().getDisplayMetrics().density;
        dark = Fluid.Palette.of(context).dark;
        bg = dark ? 0xFF000000 : 0xFFFFFFFF;
        ink = dark ? 0xFFF5F5F5 : 0xFF0C1014;
        sub = dark ? 0xFFA8A8A8 : 0xFF737373;
        line = dark ? 0xFF262626 : 0xFFEFEFEF;
        chip = dark ? 0xFF262626 : 0xFFEFEFEF;
        for (int i = 0; i < SKIES.length; i++) {
            skies[i] = new LinearGradient(0, 0, 0, 1, SKIES[i][0], SKIES[i][1], Shader.TileMode.CLAMP);
        }
        text.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        captionPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        if (demo && focus instanceof BooleanSetting) forced.put(focus, true);
        start = SystemClock.uptimeMillis();
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        // Described once attached: a subclass isn't set up yet while this runs.
    }

    // region Values

    /**
     * Whether the scene shows the patch at work: as a demo's Off and On pick it, and always on a
     * page, where a patch that's off still previews what it would do (the caption says it's off).
     */
    protected boolean patchOn() {
        Object f = forced.get(patch.enabled);
        if (f != null) return (Boolean) f;
        return true;
    }

    /** A switch as the scene shows it: forced in a demo, off while the patch is off. */
    protected boolean on(BooleanSetting s) {
        if (s == patch.enabled) return patchOn();
        Object f = forced.get(s);
        if (f != null) return (Boolean) f;
        return patchOn() && s.get();
    }

    /**
     * A switch as 0 (off) to 1 (on), moving while it's the option being acted out: from its old
     * value on a page, looping off to on in a demo that shows it on.
     */
    protected float onF(BooleanSetting s) {
        boolean now = on(s);
        // The patch's own demo: what it changes, turning on and off together.
        if (demo && focus == patch.enabled && s != patch.enabled) {
            return patchOn() && (s.get() || s == firstSwitch()) ? loop() : 0f;
        }
        // A page that just opened, or whose patch was switched: Instagram as it is turning into the
        // patch's, every switch that's on at once.
        if (!demo && focus == null) return now ? change() : 0f;
        if (s != focus) return now ? 1f : 0f;
        if (demo) return now ? loop() : 0f;
        boolean was = before instanceof Boolean ? (Boolean) before : now;
        if (!patchOn() && s != patch.enabled) was = false;
        return lerp(was ? 1f : 0f, now ? 1f : 0f, change());
    }

    /** A number as the scene shows it: sweeping in a demo of it, moving from its old value on a page. */
    protected float num(IntSetting s) {
        int now = s.get();
        if (s != focus) return now;
        if (demo) return lerp(s.min, s.max, sweep());
        int was = before instanceof Integer ? (Integer) before : now;
        return lerp(was, now, change());
    }

    /** A time in minutes after midnight, moving from its old value on a page. */
    protected float minutes(TimeSetting s) {
        int now = s.get();
        if (s != focus || demo) return now;
        int was = before instanceof Integer ? (Integer) before : now;
        return lerp(was, now, change());
    }

    /**
     * In the patch's own demo, the switch shown when none of them is on yet, so the demo still
     * shows something: the first one.
     */
    private BooleanSetting firstSwitch() {
        BooleanSetting first = null;
        for (Setting s : patch.settings) {
            if (!(s instanceof BooleanSetting)) continue;
            if (((BooleanSetting) s).get()) return null;
            if (first == null) first = (BooleanSetting) s;
        }
        return first;
    }

    protected int choice(ChoiceSetting s) {
        return s.get();
    }

    protected String words(StringSetting s) {
        return s.get();
    }

    private static Object value(Setting s) {
        if (s instanceof BooleanSetting) return ((BooleanSetting) s).get();
        if (s instanceof IntSetting) return ((IntSetting) s).get();
        if (s instanceof ChoiceSetting) return ((ChoiceSetting) s).get();
        if (s instanceof TimeSetting) return ((TimeSetting) s).get();
        if (s instanceof StringSetting) return ((StringSetting) s).get();
        return null;
    }

    // endregion

    // region Acting

    /** A demo: shows {@code setting} on or off, as the sheet's Off and On pick it. */
    @Override
    public void force(BooleanSetting setting, boolean on) {
        forced.put(setting, on);
        restart();
    }

    /** Runs when a touch on a demo turns its switch on or off, for the sheet's Off and On. */
    @Override
    public void setOnToggled(Consumer<Boolean> listener) {
        onToggled = listener;
    }

    private void restart() {
        start = SystemClock.uptimeMillis();
        describe();
        invalidate();
    }

    /** Milliseconds into the act. */
    protected long clock() {
        return SystemClock.uptimeMillis() - start;
    }

    /** A page's scene has played its change and stays on the last frame. */
    protected boolean resting() {
        return !demo && clock() >= PAGE_PLAY_MS || !animating();
    }

    private static boolean animating() {
        return ValueAnimator.areAnimatorsEnabled();
    }

    /** A page's change, 0 (old value) to 1 (new), after a short beat so the eye finds it. */
    protected float change() {
        if (!animating()) return 1f;
        return ease(clamp((clock() - 600) / 1000f));
    }

    /** A demo's loop: off for a beat, turning on, on for a while, turning back. */
    protected float loop() {
        if (!animating()) return 1f;
        long t = clock() % LOOP_MS;
        if (t < 700) return 0f;
        if (t < 1350) return ease((t - 700) / 650f);
        if (t < 3000) return 1f;
        return 1f - ease((t - 3000) / 600f);
    }

    /** A demo's sweep of a number: low to high and back, resting a little at each end. */
    protected float sweep() {
        if (!animating()) return 0.65f;
        long t = clock() % 5200;
        if (t < 500) return 0f;
        if (t < 2400) return ease((t - 500) / 1900f);
        if (t < 2900) return 1f;
        if (t < 4800) return 1f - ease((t - 2900) / 1900f);
        return 0f;
    }

    /** A repeating clock for things that keep moving (a reel, a countdown), {@code period} long. */
    protected long beat(long period) {
        if (!animating()) return period / 2;
        return clock() % period;
    }

    // endregion

    // region Drawing

    @Override
    protected final void onDraw(Canvas canvas) {
        w = getWidth() / density;
        h = getHeight() / density;
        if (w <= 0 || h <= 0) return;
        canvas.save();
        canvas.scale(density, density);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(bg);
        canvas.drawRect(0, 0, w, h, paint);
        paintScene(canvas);
        drawCaption(canvas);
        canvas.restore();
        if (isShown() && (demo || clock() < PAGE_PLAY_MS) && animating()) postInvalidateOnAnimation();
    }

    /** Draws the scene in dp, {@link #w} by {@link #h}. */
    protected abstract void paintScene(Canvas c);

    /** Where the caption goes: true for the bottom, out of the way of a scene's top. */
    protected boolean captionAtBottom() {
        return false;
    }

    /** Whether the caption sits at the end side rather than the start. */
    protected boolean captionAtEnd() {
        return false;
    }

    /** How far up from the bottom a bottom caption sits, in dp, e.g. above a tab bar. */
    protected float captionLift() {
        return 10f;
    }

    /** The word for a switch's state in the caption; hiding options say Hidden and Shown. */
    protected String word(BooleanSetting s, boolean on) {
        return on ? "On" : "Off";
    }

    /** The caption: the option's name and its value, or the patch and whether it's on. */
    protected String caption() {
        if (focus == patch.enabled) return patch.title + "  " + (patchOn() ? "On" : "Off");
        if (focus == null) {
            if (demo) return null;
            if (!patch.enabled.get()) return "Off: a preview of what it does";
            return before == null ? null : patch.title + "  On";
        }
        if (!demo && !patch.enabled.get()) return focus.title + "  " + valueText(focus) + ", while off";
        return focus.title + "  " + valueText(focus);
    }

    protected String valueText(Setting s) {
        if (s instanceof BooleanSetting) return word((BooleanSetting) s, on((BooleanSetting) s));
        if (s instanceof IntSetting) {
            IntSetting n = (IntSetting) s;
            return unit(n, demo && s == focus ? Math.round(num(n)) : n.get());
        }
        if (s instanceof TimeSetting) return TimeSetting.format(((TimeSetting) s).get());
        if (s instanceof ChoiceSetting) {
            ChoiceSetting c = (ChoiceSetting) s;
            String[] names = c.labels;
            int i = c.get();
            return names != null && i >= 0 && i < names.length ? names[i] : "";
        }
        if (s instanceof StringSetting) return "";
        return "";
    }

    static String unit(IntSetting s, int v) {
        String u = s.unit == null ? "" : s.unit;
        switch (u) {
            case ":00":
                return TimeSetting.format(v * 60);
            case "":
                return String.valueOf(v);
            case "%":
            case "×":
                return v + u;
            default:
                return v + " " + u;
        }
    }

    private void describe() {
        String c = caption();
        setContentDescription(c != null ? c : patch.title + " preview");
    }

    private void drawCaption(Canvas c) {
        String s = caption();
        if (s == null) return;
        captionPaint.setTextSize(12.5f);
        float tw = captionPaint.measureText(s);
        float pw = Math.min(tw + 24f, w - 20f);
        float top = captionAtBottom() ? h - captionLift() - 28f : 10f;
        float left = captionAtEnd() ? w - 10f - pw : 10f;
        rect.set(left, top, left + pw, top + 28f);
        // Dark on a light scene; on a black one a lighter grey, so the pill still shows.
        captionPaint.setColor(dark ? 0xF2323236 : 0xC7000000);
        c.drawRoundRect(rect, 14f, 14f, captionPaint);
        captionPaint.setColor(0xFFFFFFFF);
        c.save();
        c.clipRect(rect.left + 8f, rect.top, rect.right - 8f, rect.bottom);
        c.drawText(s, rect.left + 12f, rect.centerY() + 4.4f, captionPaint);
        c.restore();
    }

    /** A drawn photo: a sky, a sun and two hills, corners rounded by {@code radius}. */
    protected void photo(Canvas c, float l, float t, float pw, float ph, int variant, float radius) {
        c.save();
        path.reset();
        rect.set(l, t, l + pw, t + ph);
        if (radius > 0f) {
            path.addRoundRect(rect, radius, radius, Path.Direction.CW);
            c.clipPath(path);
        } else {
            c.clipRect(rect);
        }
        c.translate(l, t);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF000000);
        paint.setShader(skies[Math.floorMod(variant, skies.length)]);
        c.save();
        c.scale(1f, ph);
        c.drawRect(0, 0, pw, 1f, paint);
        c.restore();
        paint.setShader(null);
        paint.setColor(0xD9FFEBB8);
        c.drawCircle(pw * 0.68f, ph * 0.36f, Math.min(pw, ph) * 0.1f, paint);
        path.reset();
        path.moveTo(0, ph * 0.78f);
        path.lineTo(pw * 0.3f, ph * 0.55f);
        path.lineTo(pw * 0.6f, ph * 0.76f);
        path.lineTo(pw * 0.82f, ph * 0.6f);
        path.lineTo(pw, ph * 0.74f);
        path.lineTo(pw, ph);
        path.lineTo(0, ph);
        path.close();
        paint.setColor(0xFF3E2F4D);
        c.drawPath(path, paint);
        path.reset();
        path.moveTo(0, ph * 0.9f);
        path.lineTo(pw * 0.4f, ph * 0.7f);
        path.lineTo(pw * 0.8f, ph * 0.92f);
        path.lineTo(pw, ph * 0.84f);
        path.lineTo(pw, ph);
        path.lineTo(0, ph);
        path.close();
        paint.setColor(0xFF2A2440);
        c.drawPath(path, paint);
        c.restore();
    }

    private static final int[] FACES = {0xFFF8CBAD, 0xFFBFD8F2, 0xFFD5E8C4, 0xFFF2D0E4, 0xFFFBE3A8, 0xFFD9D2F5};

    /** A profile picture: a plain circle in one of a few soft colors, with a story ring if asked. */
    protected void avatar(Canvas c, float cx, float cy, float r, int variant, boolean ring) {
        paint.setStyle(Paint.Style.FILL);
        if (ring) {
            paint.setColor(0xFF000000);
            paint.setShader(new LinearGradient(cx - r, cy + r, cx + r, cy - r,
                    new int[]{0xFFF9B040, 0xFFE0457B, 0xFFB23ACB}, null, Shader.TileMode.CLAMP));
            c.drawCircle(cx, cy, r + 2.6f, paint);
            paint.setShader(null);
            paint.setColor(bg);
            c.drawCircle(cx, cy, r + 1.2f, paint);
        }
        paint.setColor(FACES[Math.floorMod(variant, FACES.length)]);
        c.drawCircle(cx, cy, r, paint);
    }

    /** A line of words as a soft bar. */
    protected void words(Canvas c, float l, float t, float bw, float bh, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        rect.set(l, t, l + bw, t + bh);
        c.drawRoundRect(rect, bh / 2f, bh / 2f, paint);
    }

    /** Real words, {@code sp} big, from {@code x} at baseline {@code y}. */
    protected void say(Canvas c, String s, float x, float y, float sp, int color, boolean bold) {
        text.setTextSize(sp);
        text.setColor(color);
        text.setFakeBoldText(bold);
        text.setTextAlign(Paint.Align.LEFT);
        c.drawText(s, x, y, text);
    }

    /** Real words centered on {@code cx}. */
    protected void sayCentered(Canvas c, String s, float cx, float y, float sp, int color, boolean bold) {
        text.setTextSize(sp);
        text.setColor(color);
        text.setFakeBoldText(bold);
        text.setTextAlign(Paint.Align.CENTER);
        c.drawText(s, cx, y, text);
        text.setTextAlign(Paint.Align.LEFT);
    }

    protected float measure(String s, float sp, boolean bold) {
        text.setTextSize(sp);
        text.setFakeBoldText(bold);
        return text.measureText(s);
    }

    /** One of the menu's line icons, {@code size} dp square, centered on ({@code cx}, {@code cy}). */
    protected void icon(Canvas c, String kind, float cx, float cy, float size, int color, float stroke, int alpha) {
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
        d.setAlpha(alpha);
        d.draw(c);
        c.restore();
    }

    protected void icon(Canvas c, String kind, float cx, float cy, float size, int color) {
        icon(c, kind, cx, cy, size, color, 2f, 255);
    }

    /** A finger's touch: a soft white disc with a ring, {@code a} its strength 0 to 1. */
    protected void finger(Canvas c, float cx, float cy, float a) {
        if (a <= 0f) return;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(withAlpha(0xFFFFFFFF, 0.6f * a));
        c.drawCircle(cx, cy, 17f, paint);
        paint.setColor(withAlpha(0xFF000000, 0.12f * a));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.5f);
        c.drawCircle(cx, cy, 17f, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    /** A rounded box. */
    protected void box(Canvas c, float l, float t, float r, float b, float radius, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(null);
        paint.setColor(color);
        rect.set(l, t, r, b);
        c.drawRoundRect(rect, radius, radius, paint);
    }

    /** A ring that marks the spot an option changes, pulsing while {@code a} is above 0. */
    protected void mark(Canvas c, float cx, float cy, float r, float a) {
        if (a <= 0f) return;
        float pulse = 1f + 0.08f * (float) Math.sin(clock() / 160.0);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.4f);
        paint.setColor(withAlpha(ACCENT, a));
        c.drawCircle(cx, cy, r * pulse, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    protected static final int ACCENT = 0xFF3E7BFA;

    protected static int withAlpha(int color, float a) {
        int alpha = Math.round(((color >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, a)));
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    protected static float lerp(float a, float b, float f) {
        return a + (b - a) * f;
    }

    protected static float clamp(float f) {
        return Math.max(0f, Math.min(1f, f));
    }

    /** A soft ease in and out. */
    protected static float ease(float f) {
        f = clamp(f);
        return f * f * (3f - 2f * f);
    }

    /** {@code f} mapped from [{@code from}, {@code to}] to 0..1, eased. */
    protected static float span(float f, float from, float to) {
        return ease((f - from) / (to - from));
    }

    // endregion

    // region Touch

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (!demo) return super.onTouchEvent(e);
        if (!(focus instanceof BooleanSetting)) return super.onTouchEvent(e);
        if (e.getActionMasked() == MotionEvent.ACTION_UP) {
            BooleanSetting s = (BooleanSetting) focus;
            boolean next = !on(s);
            force(s, next);
            if (onToggled != null) onToggled.accept(next);
            performClick();
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        describe();
        invalidate();
    }

    // endregion
}
