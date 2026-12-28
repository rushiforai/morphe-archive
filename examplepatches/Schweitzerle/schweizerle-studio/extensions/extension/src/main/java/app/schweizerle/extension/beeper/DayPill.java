package app.schweizerle.extension.beeper;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.util.Log;
import android.view.HapticFeedbackConstants;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static app.schweizerle.extension.beeper.RowGlass.alpha;
import static app.schweizerle.extension.beeper.RowGlass.blend;

/**
 * The date of a chat. The capsule that appears while scrolling carries the light of the hour at
 * which the topmost message was sent: sun or moon travels along its rim while you scroll through
 * a day. Between two days a shine crosses it. The dates between the messages get a quiet version.
 */
@SuppressWarnings("unused")
public final class DayPill {
    public static final String SKY = "sky", GLASS = "glass", ORIGINAL = "original";

    private static final float BLEED_DP = 14f;
    private static final float PAD_X_DP = 15f, PAD_Y_DP = 6f;
    private static final int STEP_MINUTES = 10;
    private static final int NO_TIME = 0xFFF;
    private static final float SWEEP_MS = 680f;
    /** The light follows the finger with this time constant. */
    private static final float FOLLOW_MS = 150f;
    private static final long TICK_GAP_MS = 70L;
    /** A jump after a longer pause comes from opening another chat, not from scrolling. */
    private static final long SCROLL_PAUSE_MS = 4000L;
    private static final float RAIL_DP = 46f;

    private static final Paint BRUSH = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private static final RectF BOX = new RectF();
    private static final Path OUTLINE = new Path(), MOON = new Path(), BITE = new Path();
    private static final LiveNode FLOATING = LiveNode.create(DayPill::live, BLEED_DP * density());

    private static String style;
    private static boolean ticks;
    private static Field dateTime;
    private static Method messageTime;
    private static boolean unsupported;
    private static float target = 12 * 60, shown = 12 * 60;
    private static long day = Long.MIN_VALUE, sweepStart, lastFrame, lastTop, lastTick;
    private static int inlineMinutes = Sky.UNKNOWN;

    private DayPill() {
    }

    static void resetSettings() {
        style = null;
        day = Long.MIN_VALUE;
        lastTop = 0;
    }

    static void refresh() {
        if (FLOATING != null) FLOATING.refresh();
    }

    private static float density() {
        return Resources.getSystem().getDisplayMetrics().density;
    }

    private static String style() {
        if (style == null) {
            SharedPreferences preferences = PatchSettings.preferences();
            if (preferences == null || !LiveNode.SUPPORTED) return ORIGINAL;
            style = preferences.getString(PatchSettings.KEY_DAY_STYLE, SKY);
            ticks = preferences.getBoolean(PatchSettings.KEY_DAY_TICK, true);
        }
        return style;
    }

    static boolean styled() {
        return !ORIGINAL.equals(style());
    }

    // region Hooks

    /** The message at the top of the screen, whenever Beeper works out the date above the chat. */
    public static void top(Object item) {
        if (unsupported || item == null || ORIGINAL.equals(style())) return;
        long time;
        try {
            time = timeOf(item);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            unsupported = true;
            Log.w("SchweizerlePatches", "Message time unavailable");
            return;
        }
        if (time <= 0) return;
        long now = SystemClock.uptimeMillis();
        int minutes = Sky.minutes(time);
        long today = Math.floorDiv(time + java.util.TimeZone.getDefault().getOffset(time), 86400000L);
        boolean scrolling = now - lastTop < SCROLL_PAUSE_MS;
        lastTop = now;
        target = minutes;
        if (!scrolling) shown = minutes;
        if (today != day) {
            if (scrolling && day != Long.MIN_VALUE) {
                sweepStart = now;
                tick(now);
            }
            day = today;
        }
        FLOATING.refresh();
    }

    private static long timeOf(Object item) throws ReflectiveOperationException {
        if (messageTime == null) {
            // 4.64.0: yw2 is a date between messages, lx2 the parent of everything that was sent.
            ClassLoader loader = DayPill.class.getClassLoader();
            Field field = Class.forName("yw2", false, loader).getDeclaredField("a");
            field.setAccessible(true);
            dateTime = field;
            messageTime = Class.forName("lx2", false, loader).getMethod("j");
        }
        if (dateTime.getDeclaringClass().isInstance(item)) return dateTime.getLong(item);
        return messageTime.getDeclaringClass().isInstance(item) ? (Long) messageTime.invoke(item) : 0;
    }

    private static void tick(long now) {
        if (!ticks || now - lastTick < TICK_GAP_MS) return;
        lastTick = now;
        Activity activity = Host.resumedActivity();
        if (activity != null) {
            activity.getWindow().getDecorView().performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
    }

    /** Called with the colour behind the floating date. */
    public static long surface(long original) {
        return ORIGINAL.equals(style()) ? original
                : SchemeColors.fromArgb(ChatMoments.marker(ChatMoments.DAY_FLOATING, 0));
    }

    public static float horizontal(float original) {
        return ORIGINAL.equals(style()) ? original : PAD_X_DP;
    }

    public static float vertical(float original) {
        return ORIGINAL.equals(style()) ? original : PAD_Y_DP;
    }

    /** The time next to the date that is composed next. */
    public static void time(String formatted) {
        inlineMinutes = Sky.parse(formatted);
    }

    /** Called with the modifier of a date between two messages, which has no background of its own. */
    public static Object inline(Object modifier) {
        if (ORIGINAL.equals(style())) return modifier;
        int value = inlineMinutes < 0 ? NO_TIME : inlineMinutes / STEP_MINUTES;
        Object marked = ComposeBridge.background(modifier, ChatMoments.marker(ChatMoments.DAY_INLINE, value), 12f);
        return marked == modifier ? modifier : ComposeBridge.padding(marked, PAD_X_DP - 2, PAD_Y_DP - 1);
    }

    // endregion

    static void drawFloating(Canvas canvas, float left, float top, float right, float bottom) {
        FLOATING.draw(canvas, left, top, right, bottom);
    }

    private static boolean live(Canvas canvas, float width, float height, long now) {
        boolean motion = Landscape.motion(true);
        float step = lastFrame == 0 ? 0 : Math.min(64, now - lastFrame);
        float gap = Sky.distance(shown, target);
        if (!motion || Math.abs(gap) < 1.5f) shown = target;
        else shown = Sky.wrap(shown + gap * (1f - (float) Math.exp(-step / FOLLOW_MS)));
        float sweep = motion && sweepStart != 0 ? Math.min(1f, (now - sweepStart) / SWEEP_MS) : 1f;
        boolean moving = shown != target || sweep < 1f;
        lastFrame = moving ? now : 0;
        // The first step of a movement has no previous frame to measure from.
        if (moving && step == 0) lastFrame = now - 16;
        float dp = density();
        canvas.save();
        canvas.scale(dp, dp);
        capsule(canvas, width / dp, height / dp, SchemeColors.baseColor(), ChatTone.color(), style(), shown, sweep);
        canvas.restore();
        return moving;
    }

    static void drawInline(Canvas canvas, float left, float top, float right, float bottom, int value) {
        float dp = density();
        canvas.save();
        canvas.translate(left, top);
        canvas.scale(dp, dp);
        line(canvas, (right - left) / dp, (bottom - top) / dp, SchemeColors.baseColor(), SchemeColors.primaryColor(),
                style(), value == NO_TIME ? Sky.UNKNOWN : value * STEP_MINUTES);
        canvas.restore();
    }

    /** The floating capsule in logical dp. Also used by the studio preview. */
    public static void capsule(Canvas c, float w, float h, int base, int tone, String style, float minutes, float sweep) {
        boolean dark = SchemeColors.isDark(base);
        boolean sky = SKY.equals(style);
        int from = sky ? Sky.color(minutes - 100, dark) : tone;
        int to = sky ? Sky.color(minutes + 100, dark) : blend(tone, dark ? Color.WHITE : base, .3f);
        float r = h * .5f;
        BOX.set(0, 0, w, h);
        OUTLINE.rewind();
        OUTLINE.addRoundRect(BOX, r, r, Path.Direction.CW);
        Paint p = BRUSH;
        fill(p);
        p.setColor(alpha(blend(base, Color.WHITE, dark ? .07f : .62f), dark ? .90f : .94f));
        p.setShadowLayer(7f, 0, 2.6f, alpha(dark ? Color.BLACK : 0xFF1E2B45, dark ? .42f : .20f));
        c.drawPath(OUTLINE, p);
        p.clearShadowLayer();

        float ride = r * .55f + (w - r * 1.1f) * Sky.path(minutes);
        c.save();
        c.clipPath(OUTLINE);
        p.setColor(Color.BLACK);
        p.setShader(new LinearGradient(0, 0, w, h * .4f, alpha(from, dark ? .30f : .24f), alpha(to, dark ? .13f : .11f),
                Shader.TileMode.CLAMP));
        c.drawRect(BOX, p);
        if (sky) {
            int glow = Sky.color(minutes, dark);
            p.setShader(new RadialGradient(ride, 1f, h * 1.9f,
                    new int[]{alpha(glow, dark ? .58f : .42f), alpha(glow, .16f), alpha(glow, 0)},
                    new float[]{0, .42f, 1}, Shader.TileMode.CLAMP));
            c.drawRect(BOX, p);
        }
        if (sweep < 1f) {
            float eased = 1 - (1 - sweep) * (1 - sweep);
            float x = -h + (w + 2 * h) * eased;
            float power = (float) Math.sin(Math.PI * sweep);
            int light = dark ? Color.WHITE : from;
            p.setShader(new LinearGradient(x - h, 0, x + h, h * .7f,
                    new int[]{alpha(light, 0), alpha(light, .38f * power), alpha(light, 0)}, null, Shader.TileMode.CLAMP));
            c.drawRect(BOX, p);
        }
        c.restore();
        fill(p);
        Optics.illuminate(c, OUTLINE, BOX, r, 1f, sky ? Sky.color(minutes, dark) : tone, false);
        if (sky) body(c, ride, rim(ride, w, r), minutes, dark);
        fill(p);
    }

    /** Height of the capsule's upper edge at this position. */
    private static float rim(float x, float w, float r) {
        float into = x < r ? r - x : x > w - r ? x - (w - r) : 0;
        return r - (float) Math.sqrt(Math.max(0, r * r - into * into));
    }

    private static void body(Canvas c, float x, float y, float minutes, boolean dark) {
        float path = Sky.path(minutes);
        // Rising and setting: one fades out at the end where the other one fades in at the start.
        float near = Math.min(1f, Math.min(path, 1 - path) / .05f);
        float level = .25f + .75f * near;
        boolean sun = Sky.isSun(minutes);
        int color = Sky.glow(minutes, dark);
        Paint p = BRUSH;
        p.setColor(Color.BLACK);
        p.setShader(new RadialGradient(x, y, 9f, new int[]{alpha(color, .75f * level), alpha(color, .2f * level), alpha(color, 0)},
                new float[]{0, .45f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, 9f, p);
        p.setShader(null);
        if (sun) {
            p.setColor(alpha(dark ? 0xFFFFF6DF : 0xFFFFFFFF, level));
            c.drawCircle(x, y, 3.3f, p);
            p.setColor(alpha(color, level));
            c.drawCircle(x, y, 2.5f, p);
        } else {
            MOON.rewind();
            MOON.addCircle(x, y, 3.6f, Path.Direction.CW);
            BITE.rewind();
            BITE.addCircle(x + 2.1f, y - 1.2f, 3f, Path.Direction.CW);
            MOON.op(BITE, Path.Op.DIFFERENCE);
            p.setColor(alpha(dark ? 0xFFEDF0FF : 0xFF4B4F9E, level));
            c.drawPath(MOON, p);
        }
    }

    /** The date between two messages: a thin horizon that fades out on both sides. */
    public static void line(Canvas c, float w, float h, int base, int accent, String style, int minutes) {
        boolean dark = SchemeColors.isDark(base);
        boolean known = SKY.equals(style) && minutes >= 0;
        int start = known ? Sky.color(minutes - 60, dark) : accent;
        int end = known ? Sky.color(minutes + 60, dark) : accent;
        float r = h * .5f;
        BOX.set(0, 0, w, h);
        Paint p = BRUSH;
        fill(p);
        p.setColor(alpha(blend(base, Color.WHITE, dark ? .05f : .5f), dark ? .56f : .66f));
        c.drawRoundRect(BOX, r, r, p);
        p.setColor(Color.BLACK);
        p.setShader(new LinearGradient(0, 0, w, 0, alpha(start, dark ? .17f : .14f), alpha(end, dark ? .17f : .14f),
                Shader.TileMode.CLAMP));
        c.drawRoundRect(BOX, r, r, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(.7f);
        p.setShader(new LinearGradient(0, 0, w, 0, alpha(start, .52f), alpha(end, .52f), Shader.TileMode.CLAMP));
        BOX.inset(.35f, .35f);
        c.drawRoundRect(BOX, r, r, p);
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(-RAIL_DP, 0, 0, 0, alpha(start, 0), alpha(start, .52f), Shader.TileMode.CLAMP));
        c.drawRect(-RAIL_DP, r - .35f, 0, r + .35f, p);
        p.setShader(new LinearGradient(w, 0, w + RAIL_DP, 0, alpha(end, .52f), alpha(end, 0), Shader.TileMode.CLAMP));
        c.drawRect(w, r - .35f, w + RAIL_DP, r + .35f, p);
        fill(p);
    }

    private static void fill(Paint p) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.BLACK);
    }
}
