package app.schweizerle.extension.beeper;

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

import static app.schweizerle.extension.beeper.RowGlass.alpha;
import static app.schweizerle.extension.beeper.RowGlass.blend;

/**
 * The sign that appears when a message is pulled aside to answer it. A drop of glass grows with
 * the pull and a ring closes around it. Once the ring is closed, letting go starts the reply.
 */
@SuppressWarnings("unused")
public final class ReplyPuck {
    /** Beeper shows its icon, and accepts the reply, at 10/11 of the way. */
    private static final float ARMED = 10f / 11f;
    private static final float VISIBLE_FROM = .10f;
    private static final float BLEED_DP = 16f;
    private static final float POP_MS = 420f;
    private static final float CORNER_DP = 100f;

    private static final Paint BRUSH = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private static final RectF BOX = new RectF();
    private static final Path OUTLINE = new Path();
    private static final LiveNode NODE = LiveNode.create(ReplyPuck::live, BLEED_DP * density());

    private static Boolean enabled;
    private static float pull;
    private static boolean armed;
    private static long armedAt;

    private ReplyPuck() {
    }

    private static float density() {
        return Resources.getSystem().getDisplayMetrics().density;
    }

    static void refresh() {
        if (NODE != null) NODE.refresh();
    }

    static void resetSettings() {
        enabled = null;
        armed = false;
    }

    private static boolean enabled() {
        if (enabled == null) {
            SharedPreferences preferences = PatchSettings.preferences();
            if (preferences == null || NODE == null) return false;
            enabled = preferences.getBoolean(PatchSettings.KEY_REPLY, true);
        }
        return enabled;
    }

    /** Called with the progress of the pull before Beeper compares it with its threshold. */
    public static float progress(float value) {
        if (!enabled()) return value;
        pull = Math.max(0f, Math.min(1f, value / ARMED));
        boolean now = value > ARMED;
        if (now && !armed) armedAt = SystemClock.uptimeMillis();
        armed = now;
        NODE.refresh();
        return value > VISIBLE_FROM ? 1f : 0f;
    }

    /** Called with the modifier of the reply icon once its size is set. */
    public static Object glass(Object modifier) {
        return !enabled() ? modifier : ComposeBridge.background(modifier, ChatMoments.marker(ChatMoments.REPLY, 0), CORNER_DP);
    }

    static void draw(Canvas canvas, float left, float top, float right, float bottom) {
        NODE.draw(canvas, left, top, right, bottom);
    }

    private static boolean live(Canvas canvas, float width, float height, long now) {
        boolean motion = Landscape.motion(true);
        float pop = !armed ? 0f : motion ? Math.min(1f, (now - armedAt) / POP_MS) : 1f;
        float dp = density();
        canvas.save();
        canvas.scale(dp, dp);
        paint(canvas, width / dp, height / dp, SchemeColors.baseColor(), ChatTone.color(), pull, armed, pop);
        canvas.restore();
        return armed && pop < 1f;
    }

    /** One moment of the pull in logical dp. Also used by the studio preview. */
    public static void paint(Canvas c, float w, float h, int base, int tone, float pull, boolean armed, float pop) {
        boolean dark = SchemeColors.isDark(base);
        float cx = w * .5f, cy = h * .5f, full = Math.min(w, h) * .5f;
        // Overshoot once when the ring closes, then settle.
        float spring = armed ? (float) (Math.exp(-5.2 * pop) * Math.sin(9.4 * pop)) * .26f : 0f;
        float grow = 1 - (1 - pull) * (1 - pull);
        float r = full * (.62f + .32f * grow + spring);
        Paint p = BRUSH;
        plain(p);

        if (armed && pop < 1f) {
            float out = 1 - (1 - pop) * (1 - pop);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2.2f * (1 - out) + .3f);
            p.setColor(alpha(tone, .7f * (1 - out)));
            c.drawCircle(cx, cy, full + 13f * out, p);
            plain(p);
        }
        float glow = armed ? .42f : .20f * pull;
        p.setShader(new RadialGradient(cx, cy, full + 13f, new int[]{alpha(tone, glow), alpha(tone, 0)},
                new float[]{.45f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, full + 13f, p);
        plain(p);

        BOX.set(cx - r, cy - r, cx + r, cy + r);
        OUTLINE.rewind();
        OUTLINE.addOval(BOX, Path.Direction.CW);
        int body = blend(base, Color.WHITE, dark ? .09f : .55f);
        float ink = (armed ? .40f : .16f) * (dark ? 1f : .82f);
        p.setShader(new LinearGradient(cx - r, cy - r, cx + r, cy + r,
                alpha(blend(body, tone, ink), .96f), alpha(blend(body, tone, ink * .45f), .96f), Shader.TileMode.CLAMP));
        c.drawPath(OUTLINE, p);
        plain(p);
        Optics.illuminate(c, OUTLINE, BOX, r, 1f, tone, false);

        float ring = full * (.94f + .10f * grow) + 1.6f + spring * full;
        BOX.set(cx - ring, cy - ring, cx + ring, cy + ring);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(2f);
        p.setColor(alpha(tone, .20f));
        c.drawOval(BOX, p);
        p.setColor(alpha(blend(tone, dark ? Color.WHITE : tone, .15f), armed ? 1f : .55f + .45f * pull));
        c.drawArc(BOX, -90, 360 * (armed ? 1f : pull), false, p);
        plain(p);
    }

    private static void plain(Paint p) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.BLACK);
    }
}
