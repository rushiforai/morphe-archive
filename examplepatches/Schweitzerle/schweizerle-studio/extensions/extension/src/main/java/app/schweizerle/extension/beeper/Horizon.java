package app.schweizerle.extension.beeper;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;

import static app.schweizerle.extension.beeper.RowGlass.alpha;
import static app.schweizerle.extension.beeper.RowGlass.blend;

/**
 * The line above new messages. When a chat opens, light spreads from its middle to both sides and
 * leaves a faint glow in the contact's colour. Beeper's own text and lines stay on top.
 */
@SuppressWarnings("unused")
public final class Horizon {
    private static final float BLEED_DP = 30f;
    private static final float DAWN_MS = 1100f;
    /** Not drawn anew for this long, the line counts as new the next time it is drawn. */
    private static final long AWAY_MS = 6000L;
    private static final float RADIUS_DP = 13f;
    /** Half the width kept free for the text in the middle. */
    private static final float TEXT_HALF_DP = 62f;

    private static final Paint BRUSH = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private static final LiveNode NODE = LiveNode.create(Horizon::live, BLEED_DP * density());
    private static long dawn, lastSeen;

    private Horizon() {
    }

    private static float density() {
        return Resources.getSystem().getDisplayMetrics().density;
    }

    static void refresh() {
        if (NODE != null) NODE.refresh();
    }

    /** Called with the modifier of the row that holds the text and both lines. */
    public static Object light(Object modifier) {
        return NODE == null || !DayPill.styled() ? modifier
                : ComposeBridge.background(modifier, ChatMoments.marker(ChatMoments.UNREAD, 0), RADIUS_DP);
    }

    static void draw(Canvas canvas, float left, float top, float right, float bottom) {
        long now = SystemClock.uptimeMillis();
        if (now - lastSeen > AWAY_MS) dawn = now;
        lastSeen = now;
        NODE.draw(canvas, left, top, right, bottom);
    }

    private static boolean live(Canvas canvas, float width, float height, long now) {
        float t = Landscape.motion(true) ? Math.min(1f, (now - dawn) / DAWN_MS) : 1f;
        float dp = density();
        canvas.save();
        canvas.scale(dp, dp);
        paint(canvas, width / dp, height / dp, SchemeColors.baseColor(), ChatTone.color(), t);
        canvas.restore();
        return t < 1f;
    }

    /** One moment of the sunrise in logical dp. */
    public static void paint(Canvas c, float w, float h, int base, int tone, float t) {
        boolean dark = SchemeColors.isDark(base);
        float open = 1 - (1 - t) * (1 - t) * (1 - t);
        float flash = (float) Math.sin(Math.PI * Math.min(1f, t * 1.15f));
        float cx = w * .5f, cy = h * .5f;
        float reach = w * (.12f + .40f * open);
        Paint p = BRUSH;
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.BLACK);
        // A circle squeezed to the height of the line.
        float level = (dark ? .26f : .20f) * open + .30f * flash;
        c.save();
        c.translate(cx, cy);
        c.scale(reach, h * .5f + 14f + 10f * flash);
        p.setShader(new RadialGradient(0, 0, 1f,
                new int[]{alpha(tone, level), alpha(tone, level * .42f), alpha(tone, 0)},
                new float[]{0, .46f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(-1, -1, 1, 1, p);
        c.restore();
        if (flash > .02f) {
            int light = dark ? blend(tone, Color.WHITE, .72f) : tone;
            int clear = alpha(light, 0), bright = alpha(light, .85f * flash);
            // Each ray starts beside the text, so the words never look struck through.
            float ray = .5f * (1 - Math.min(.94f, TEXT_HALF_DP / reach));
            p.setShader(new LinearGradient(cx - reach, 0, cx + reach, 0,
                    new int[]{clear, bright, clear, clear, bright, clear},
                    new float[]{0, ray * .55f, ray, 1 - ray, 1 - ray * .55f, 1}, Shader.TileMode.CLAMP));
            c.drawRoundRect(cx - reach, cy - .8f, cx + reach, cy + .8f, .8f, .8f, p);
        }
        p.setShader(null);
    }
}
