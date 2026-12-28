package app.schweizerle.extension.beeper;

import static app.schweizerle.extension.beeper.RowGlass.alpha;
import static app.schweizerle.extension.beeper.RowGlass.blend;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.Shader;

/**
 * Somebody is typing. Three drops of liquid light jump one after the other and flow into each other
 * when they meet. The other style is a single line that swings like a voice.
 */
@SuppressWarnings("unused")
public final class TypingDrops {
    public static final String DROPS = "drops", WAVE = "wave";

    private static final float BLEED_DP = 14f, BIRTH_MS = 340f, CORNER_DP = 100f;
    /** Not drawn for this long, the bubble counts as new. */
    private static final long AWAY_MS = 700L;
    private static final float BEAT_SECONDS = 1.25f, DROP_DP = 4.5f, STEP_DP = 12f;

    /** Metaballs: the field of three drops, cut where it reaches 1. Units are dp, scale is the density. */
    static final String LIQUID = """
            uniform float3 a, b, c;
            uniform float3 warm, middle, cool;
            uniform float scale, dark;
            float4 pull(float2 p, float3 drop) {
                float2 d = p - drop.xy;
                float q = dot(d, d) + .0001;
                float f = drop.z * drop.z / q;
                return float4(f, -2. * f * d / q, 0.);
            }
            half4 main(float2 p) {
                float4 first = pull(p, a), second = pull(p, b), third = pull(p, c);
                float4 field = first + second + third;
                float steep = max(length(field.yz), .0001);
                float inside = (field.x - 1.) / steep;
                float cover = clamp(inside * scale + .5, 0., 1.);
                if (cover <= 0.) return half4(0.);
                float2 outward = -field.yz / steep;
                float dome = clamp(inside / 2.6, 0., 1.);
                float3 normal = normalize(float3(outward * (1. - dome), .35 + dome));
                // Where two drops flow together, their colours do too.
                float3 share = float3(first.x, second.x, third.x);
                share *= share;
                float3 tint = (warm * share.x + middle * share.y + cool * share.z) / (share.x + share.y + share.z);
                float lamp = clamp(dot(normal, normalize(float3(-.45, -.8, .55))), 0., 1.);
                float back = clamp(dot(normal, normalize(float3(.4, .8, .2))), 0., 1.);
                float3 rgb = tint * (.80 + .30 * lamp) + float3(1.) * (pow(lamp, 14.) * .80 + back * .14 * dark);
                return half4(clamp(rgb, 0., 1.) * cover, cover);
            }
            """;

    private static final Paint BRUSH = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private static final Paint LIGHT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF BOX = new RectF();
    private static final Path OUTLINE = new Path();
    private static final LiveNode NODE = LiveNode.create(TypingDrops::live, BLEED_DP * density());

    private static RuntimeShader liquid;
    private static Object place;
    private static int fill;
    private static long born, lastDrawn;

    private TypingDrops() {
    }

    private static float density() {
        return Resources.getSystem().getDisplayMetrics().density;
    }

    static void refresh() {
        if (NODE != null && place != null) NODE.refresh();
    }

    private static boolean styled() {
        return NODE != null && !ChatDetails.ORIGINAL.equals(ChatDetails.typing());
    }

    // region Hooks

    /** Beeper's bubble and dots stay, but invisible. */
    public static long surface(long color) {
        if (!styled()) return color;
        fill = (int) (color >>> 32);
        return 0L;
    }

    public static long dots(long color) {
        return styled() ? 0L : color;
    }

    /** Called with the modifier that gives the bubble its size. */
    public static Object bubble(Object modifier) {
        if (!styled()) return modifier;
        Object marked = ComposeBridge.background(modifier, ChatMoments.marker(ChatMoments.TYPING, 0), CORNER_DP);
        return ComposeBridge.follow(marked, coordinates -> {
            place = coordinates;
            NODE.refresh();
        }, scope -> { });
    }

    // endregion

    static void draw(Canvas canvas, float left, float top, float right, float bottom) {
        NODE.draw(canvas, left, top, right, bottom);
    }

    private static boolean live(Canvas canvas, float width, float height, long now) {
        if (now - lastDrawn > AWAY_MS) born = now;
        lastDrawn = now;
        boolean motion = Landscape.motion(true);
        float dp = density();
        canvas.save();
        canvas.scale(dp, dp);
        paint(canvas, width / dp, height / dp, SchemeColors.baseColor(), fill, ChatTone.warm(), ChatTone.cool(),
                ChatDetails.typing(), motion ? now / 1000f : .3f, motion ? Math.min(1f, (now - born) / BIRTH_MS) : 1f, dp);
        canvas.restore();
        if (!motion) return false;
        // Nobody says that the bubble is gone. Its coordinates stop answering then.
        if (place != null && !ComposeBridge.isAttached(place)) place = null;
        return place != null;
    }

    /** One moment in logical dp. Birth runs from 0 to 1. Also used by the studio preview. */
    public static void paint(Canvas c, float w, float h, int base, int fill, int warm, int cool, String style,
                             float seconds, float birth, float density) {
        boolean dark = SchemeColors.isDark(base);
        float open = 1 - (1 - birth) * (1 - birth) * (1 - birth);
        float size = birth < 1f ? .55f + .45f * open + .10f * (float) Math.sin(Math.PI * birth) : 1f;
        c.save();
        c.scale(size, size, 0, h);
        float r = h / 2;
        BOX.set(0, 0, w, h);
        OUTLINE.rewind();
        OUTLINE.addRoundRect(BOX, r, r, Path.Direction.CW);
        plain();
        // Like the other side's bubbles, but never so clear that the drops get lost in the picture.
        BRUSH.setColor(alpha(fill, Math.max(.55f, (fill >>> 24) / 255f) * open));
        c.drawPath(OUTLINE, BRUSH);
        if (birth > .4f) Optics.illuminate(c, OUTLINE, BOX, r, 1f, blend(warm, cool, .5f), dark);
        int first = dark ? warm : deepen(warm), second = dark ? cool : deepen(cool);
        if (WAVE.equals(style)) wave(c, w, h, first, second, seconds);
        else drops(c, w, h, first, second, seconds, density, dark);
        c.restore();
    }

    /** Strong enough for a light bubble without turning brown. */
    private static int deepen(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[1] = Math.min(.92f, hsv[1] * 1.35f);
        hsv[2] *= .84f;
        return Color.HSVToColor(hsv);
    }

    private static void drops(Canvas c, float w, float h, int warm, int cool, float seconds, float density, boolean dark) {
        if (liquid == null) liquid = new RuntimeShader(LIQUID);
        String[] names = {"a", "b", "c"};
        for (int i = 0; i < 3; i++) {
            double beat = 2 * Math.PI * (seconds / BEAT_SECONDS - .15 * i);
            float jump = (float) Math.pow(Math.max(0, Math.sin(beat)), 1.4);
            // A drop leans to its neighbour before it jumps and pulls it along.
            float lean = 1.9f * (float) Math.sin(beat + 1.1);
            liquid.setFloatUniform(names[i], w / 2 + (i - 1) * STEP_DP + lean, h / 2 + 2.6f - 7f * jump,
                    DROP_DP + .35f * jump);
        }
        color("warm", warm);
        color("middle", between(warm, cool));
        color("cool", cool);
        liquid.setFloatUniform("scale", density);
        liquid.setFloatUniform("dark", dark ? 1f : 0f);
        LIGHT.setShader(liquid);
        c.drawRect(5, 2, w - 5, h - 2, LIGHT);
    }

    private static void color(String uniform, int color) {
        liquid.setFloatUniform(uniform, Color.red(color) / 255f, Color.green(color) / 255f, Color.blue(color) / 255f);
    }

    /** Mixed directly, two opposite colours turn grey. Half way around the wheel lies a third, loud one. */
    private static int between(int first, int second) {
        float[] a = new float[3], b = new float[3];
        Color.colorToHSV(first, a);
        Color.colorToHSV(second, b);
        float way = (b[0] - a[0] + 540f) % 360f - 180f;
        int loud = Color.HSVToColor(new float[]{(a[0] + way / 2 + 360f) % 360f, (a[1] + b[1]) / 2, (a[2] + b[2]) / 2});
        return blend(loud, blend(first, second, .5f), .62f);
    }

    private static void wave(Canvas c, float w, float h, int warm, int cool, float seconds) {
        float from = 13f, to = w - 13f;
        float loud = .62f + .38f * (float) Math.sin(seconds * 2.7) * (float) Math.sin(seconds * 1.3 + 1);
        OUTLINE.rewind();
        for (float x = from; x <= to; x += 1f) {
            float at = (x - from) / (to - from);
            float y = h / 2 + 7f * loud * (float) (Math.sin(Math.PI * at) * Math.sin(at * 9.5 - seconds * 7.5));
            if (x == from) OUTLINE.moveTo(x, y);
            else OUTLINE.lineTo(x, y);
        }
        BRUSH.setStyle(Paint.Style.STROKE);
        BRUSH.setStrokeCap(Paint.Cap.ROUND);
        BRUSH.setStrokeJoin(Paint.Join.ROUND);
        BRUSH.setShader(new LinearGradient(from, 0, to, 0, warm, cool, Shader.TileMode.CLAMP));
        BRUSH.setStrokeWidth(6.5f);
        BRUSH.setAlpha(46);
        c.drawPath(OUTLINE, BRUSH);
        BRUSH.setStrokeWidth(2.4f);
        BRUSH.setAlpha(255);
        c.drawPath(OUTLINE, BRUSH);
        plain();
    }

    private static void plain() {
        BRUSH.setShader(null);
        BRUSH.setStyle(Paint.Style.FILL);
        BRUSH.setColor(Color.BLACK);
    }
}
