package app.schweizerle.extension.beeper;

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.util.Log;

/** Glass over Beeper's own bubble geometry. Never read or copy the content of a message. */
public final class Optics {
    public static final String CLEAR = "clear", SATIN = "satin", PRISM = "prism";
    /** For shapes that do not know their place. */
    public static final float MIDDLE = .5f;
    private static String finish;
    private static float depth;
    private static final int[] colors = new int[16];
    private static int count, logged;
    private static final RectF bounds = new RectF();
    private static final Path outline = new Path();
    private static Lens lens;
    private static boolean unavailable;

    private Optics() {}

    static void resetSettings() {
        count = logged = 0;
        finish = null;
    }

    /** A new theme registers its own bubble colours while it is composed. */
    static void themeChanged() {
        count = 0;
    }

    static boolean enabled() {
        if (Build.VERSION.SDK_INT < 33 || unavailable) return false;
        if (finish == null) {
            SharedPreferences p = PatchSettings.preferences();
            if (p == null) return false;
            finish = p.getString(PatchSettings.KEY_FINISH, PRISM);
            depth = p.getFloat(PatchSettings.KEY_DEPTH, PatchSettings.DEFAULT_DEPTH);
        }
        return !CLEAR.equals(finish) && depth > 0;
    }

    // Distinguish a default bubble from other surfaces sharing its theme role. The tag is
    // an ordinary drawable sRGB color, with at most three steps of difference per channel.
    static int register(int color, boolean own) {
        if (!enabled() || (color >>> 24) == 0) {
            Surfaces.rememberGlassColor(color);
            return color;
        }
        int tag = (color & 0xfffcfcfc) | (own ? 0x020103 : 0x010302);
        if (tag == color) tag ^= 0x000200;
        for (int i = 0; i < count; i++) if (colors[i] == tag) return tag;
        if (count == colors.length) return color;
        if (count == 0) Log.i("SchweizerlePatches", "Glass pass palette ready");
        colors[count++] = tag;
        return tag;
    }

    static boolean draw(Canvas c, Path shape, float l, float t, float r, float b, float radius, Paint paint) {
        if (count == 0) return false;
        BubbleGlass glass = BubbleGlass.take();
        int color = paint.getColor();
        int i = 0;
        while (i < count && colors[i] != color) i++;
        if (i == count || paint.getShader() != null || paint.getStyle() != Paint.Style.FILL
                || paint.getColorFilter() != null) return false;
        float dp = Resources.getSystem().getDisplayMetrics().density;
        int kind = shape != null ? 1 : radius > 0 ? 2 : 4;
        if (shape != null) {
            shape.computeBounds(bounds, true);
            radius = 16f * dp * Corners.factor();
        } else {
            bounds.set(l,t,r,b);
            outline.rewind();
            outline.addRoundRect(bounds, radius, radius, Path.Direction.CW);
            shape = outline;
        }
        if (bounds.height() < 18 * dp || bounds.width() < 20 * dp) return false;
        boolean own = (color & 1) != 0;
        if (glass != null && c.isHardwareAccelerated()) {
            glass.draw(c, shape, bounds, radius, color, own);
        } else {
            c.drawPath(shape, paint);
            light(c, shape, bounds, radius, dp, color, own, MIDDLE);
        }
        int flag = own ? kind << 3 : kind;
        if ((logged & flag) == 0) {
            logged |= flag;
            Log.i("SchweizerlePatches", "Glass pass " + (own ? "out " : "in ") + kind);
        }
        return true;
    }

    /** The light on a bubble. Rise tells how high it is in the window, from 0 to 1. */
    static void light(Canvas c, Path shape, RectF box, float radius, float dp, int color, boolean own, float rise) {
        illuminate(c, shape, box, radius, dp, own ? color : SchemeColors.primaryColor(),
                own ? Bubbles.usesLightInk(color) : SchemeColors.isDark(), finish, depth, rise);
    }

    static float depth() {
        return enabled() ? Math.min(1f, depth) : 0f;
    }

    static boolean isPrism() {
        return PRISM.equals(finish);
    }

    private static String sampleFinish;
    private static float sampleDepth;

    /** The studio draws with the values of its draft. Null returns to the active settings. */
    public static void sample(String finish, float depth) {
        sampleFinish = finish;
        sampleDepth = depth;
    }

    /** The user's own glass finish on a shape the patches draw themselves. */
    static void illuminate(Canvas c, Path shape, RectF box, float radius, float dp, int tint, boolean lightInk) {
        if (sampleFinish != null) {
            illuminate(c, shape, box, radius, dp, tint, lightInk, sampleFinish, sampleDepth, MIDDLE);
            return;
        }
        boolean on = enabled();
        illuminate(c, shape, box, radius, dp, tint, lightInk, on ? finish : CLEAR, on ? depth : 0, MIDDLE);
    }

    public static void illuminate(Canvas c, Path shape, RectF box, float radius, float dp,
                                  int tint, boolean lightInk, String finish, float depth, float rise) {
        if (Build.VERSION.SDK_INT < 33 || unavailable || depth <= 0 || CLEAR.equals(finish)) {
            Surfaces.drawShine(c, shape, box, dp);
            return;
        }
        try {
            if (lens == null) lens = new Lens();
            lens.draw(c, shape, box, radius, dp, tint, lightInk, PRISM.equals(finish), Math.min(1, depth), rise);
        } catch (RuntimeException e) {
            unavailable = true;
            Log.w("SchweizerlePatches", "Lens unavailable", e);
            Surfaces.drawShine(c, shape, box, dp);
        }
    }

    /**
     * The light of a softbox on a convex pane. The box stands still in the room: a bubble that
     * scrolls (rise 0 at the bottom of the window, 1 at the top) carries its reflection past it.
     */
    static final String LIGHT = """
            uniform float4 box;
            uniform float3 lens;
            uniform float3 tint;
            uniform float prism, lightInk, rise;
            half4 main(float2 p) {
                float2 size = box.zw;
                float2 uv = (p - box.xy) / size;
                float2 a = (uv - .5) * size;
                float r = min(lens.y, min(size.x, size.y) * .5);
                float2 q = abs(a) - size * .5 + r;
                float2 corner = max(q, 0.);
                float d = max(0., r - length(corner) - min(max(q.x, q.y), 0.)) / lens.x;
                float2 axis = q.x > q.y ? float2(1, 0) : float2(0, 1);
                float2 outward = sign(a) * (corner + .001 * axis) / (length(corner) + .001);
                float bevel = 1. - smoothstep(0., 3. + 4. * prism, d);
                float3 normal = normalize(float3(outward * bevel * (.45 + prism), 1.));
                float3 ray = refract(float3(0, 0, -1), normal, .68);
                float2 v = uv + ray.xy * (9. + 17. * prism) * lens.x / size;
                float beam = v.x + .26 * v.y - .30 - .62 * (rise - .5);
                float reflection = 1. - smoothstep(.01, .32, abs(beam));
                float glint = 1. - smoothstep(.005, .095, abs(beam - .04));
                float face = .04 + .12 * (1. - smoothstep(0., .66, v.y)) + .07 * reflection;
                float2 lamp = normalize(float2(-.52 + .9 * (rise - .5), -.85));
                float top = clamp(dot(normal.xy, lamp), 0., 1.);
                float bottom = clamp(dot(normal.xy, -lamp), 0., 1.);
                float focus = 1. - smoothstep(0., 1.85, abs(d - 2.2));
                float hair = exp(-1.9 * d) * (.30 + .95 * top + .42 * bottom);
                float light = face + (.24 * top + .18 * bottom * focus + .28 * glint * bevel + .30 * hair) * prism;
                float shadow = .10 * smoothstep(.35, 1., v.y) + .1 * bevel + .29 * lightInk * (1. - bevel);
                float3 ice = mix(tint, float3(.68, .91, 1.), .55);
                float3 pearl = mix(ice, float3(1., .79, .65), smoothstep(.38, .82, v.x));
                float3 spec = mix(mix(tint, float3(1.), .62), pearl, prism * bevel);
                float3 shade = mix(float3(.025, .035, .075), tint, .16);
                float frost = (fract(52.982 * fract(dot(p, float2(.06711, .00584)))) - .5) * .045 * (1. - prism);
                float opacity = clamp((light + shadow) * lens.z, 0., 1.);
                float3 rgb = mix(shade, spec, light / (light + shadow)) + frost;
                return half4(clamp(rgb, 0., 1.) * opacity, opacity);
            }
            """;

    private static final class Lens {
        final RuntimeShader shader = new RuntimeShader(LIGHT);
        final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        final LinearGradient edge = new LinearGradient(0,0,1,1,
                new int[]{0xcaffffff,0x68e4faff,0x18b6d5f2,0x14e3e3ff,0x85ffead8},
                new float[]{0,.25f,.51f,.7f,1}, Shader.TileMode.CLAMP);
        final android.graphics.Matrix matrix = new android.graphics.Matrix();

        void draw(Canvas c, Path shape, RectF box, float radius, float dp, int color, boolean lightInk, boolean prism, float depth, float rise) {
            shader.setFloatUniform("box",box.left,box.top,box.width(),box.height());
            shader.setFloatUniform("lens",dp,radius,depth);
            shader.setFloatUniform("tint",Color.red(color)/255f,Color.green(color)/255f,Color.blue(color)/255f);
            shader.setFloatUniform("lightInk",lightInk ? 1f : 0f);
            shader.setFloatUniform("prism",prism ? 1f : 0f);
            shader.setFloatUniform("rise",rise);
            fill.setShader(shader);
            c.drawPath(shape,fill);
            matrix.setScale(box.width(),box.height());
            matrix.postTranslate(box.left,box.top);
            edge.setLocalMatrix(matrix);
            rim.setShader(edge);
            rim.setStyle(Paint.Style.STROKE);
            rim.setStrokeWidth(dp * (prism ? .96f : .65f));
            if (!SchemeColors.isDark()) {
                // White light alone disappears on a light wallpaper. A thin shade keeps the outline.
                rim.setShader(null);
                rim.setColor(0xff1b2940);
                rim.setAlpha(Math.round(44*depth));
                c.drawPath(shape,rim);
                rim.setShader(edge);
                rim.setStrokeWidth(dp*.5f);
            }
            rim.setAlpha(Math.round(255*depth*(prism ? 1f : .64f)));
            c.drawPath(shape,rim);
        }
    }
}
