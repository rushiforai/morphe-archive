package app.southstar21.extension.shared.settings;

import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Build;
import android.view.animation.OvershootInterpolator;

/**
 * The thumb of the glass switches and sliders, as on iOS 26: at rest a white capsule with a soft
 * shadow; held, it swells into a clear lens of glass that bends and magnifies the track under it,
 * with a bright edge, light along its top and a lifted shadow, and springs back to white when let go.
 * <p>
 * The lens is a small GPU shader over the thumb alone (Android 13+). It works out the track under
 * each of its pixels from the track's shape, so it needs no copy of the screen and no blur: a
 * control redraws only while it moves. Before Android 13 the lens is a light wash with a bright edge.
 */
final class GlassKnob {
    /** A slider's unfilled track: lighter than a switch's, as on iOS. */
    static int sliderGrey(boolean dark) {
        return dark ? 0xFF3A3A3F : 0xFFE3E3E8;
    }

    /** A switch's unfilled track: iOS's grey, on a light or a dark card. */
    static int trackGrey(boolean dark) {
        return dark ? 0xFF39393D : 0xFFC4C4C9;
    }

    /** How the lens swells and settles: a small spring, like iOS. */
    static final OvershootInterpolator SWELL = new OvershootInterpolator(1.2f);

    /** How long the lens takes to swell when pressed, and to settle back to white, in ms. */
    static final int SWELL_IN_MS = 120, SWELL_OUT_MS = 240;

    // region Sizes, and the room they need

    /** The thumb at rest and swelled into a lens, in dp, like iOS 26's. */
    static final float THUMB_W = 38, THUMB_H = 24, LENS_W = 50, LENS_H = 33;
    /** A slider's lens is larger next to its thin track, as on iOS. */
    static final float SLIDER_LENS_W = 56, SLIDER_LENS_H = 38;
    /** How far past the lens {@link #SWELL} carries it at most: an overshoot of 1.2 peaks near 1.06. */
    private static final float SWELL_PEAK = 1.1f;
    /** The shadow at its widest (under the lens), in dp. */
    private static final float BLUR_REST = 2.5f, BLUR_LIFT = 5f, DY_REST = 1f, DY_LIFT = 1.5f;
    static final float BLUR_MAX = BLUR_REST + BLUR_LIFT, DY_MAX = DY_REST + DY_LIFT;

    /**
     * Half the knob's widest width and tallest height, at the peak of its swell, in dp. The room a
     * view leaves around its knob is worked out from these and the shadow ({@link #reachX()},
     * {@link #reachDown()}), never typed in by hand, so a change here can't make the shadow clip.
     */
    static float maxHalfW(float lensW) {
        return (THUMB_W + (lensW - THUMB_W) * SWELL_PEAK) / 2f;
    }

    static float maxHalfH(float lensH) {
        return (THUMB_H + (lensH - THUMB_H) * SWELL_PEAK) / 2f;
    }

    /** How far left or right of its center a knob swelling to {@code lensW} and its shadow can reach, in dp. */
    static float reachX(float lensW) {
        return maxHalfW(lensW) + BLUR_MAX;
    }

    /** How far below its center (the shadow falls down), in dp. */
    static float reachDown(float lensH) {
        return maxHalfH(lensH) + BLUR_MAX + DY_MAX;
    }

    /** How far above its center, in dp. */
    static float reachUp(float lensH) {
        return maxHalfH(lensH) + BLUR_MAX;
    }

    /** The same for a switch's knob. */
    static float reachX() {
        return reachX(LENS_W);
    }

    static float reachDown() {
        return reachDown(LENS_H);
    }

    static float reachUp() {
        return reachUp(LENS_H);
    }

    // endregion

    /** What lies under the knob: a capsule track, filled with {@code fill} up to {@code fillX}. */
    static final class Track {
        float left, right, centerY, half, fillX;
        int track, fill, bg;
    }

    private static final String SHADER = ""
            + "uniform float2 uCenter;\n"
            + "uniform float2 uHalf;\n"
            + "uniform float4 uTrack;\n"
            + "uniform float uFillX;\n"
            + "uniform float uMag;\n"
            + "uniform float uRefr;\n"
            + "uniform float uGlass;\n"
            + "uniform float uPx;\n"
            + "uniform float uDark;\n"
            + "layout(color) uniform half4 uBg;\n"
            + "layout(color) uniform half4 uTrackCol;\n"
            + "layout(color) uniform half4 uFillCol;\n"
            // Distance to a capsule's edge (negative inside), and the outward normal there.
            + "float3 capsule(float2 p, float2 h) {\n"
            + "  float r = min(h.x, h.y);\n"
            + "  float2 seg = float2(max(h.x - r, 0.0), max(h.y - r, 0.0));\n"
            + "  float2 q = float2(clamp(p.x, -seg.x, seg.x), clamp(p.y, -seg.y, seg.y));\n"
            + "  float2 v = p - q;\n"
            + "  float l = length(v);\n"
            + "  float2 n = l > 0.0001 ? v / l : float2(0.0, -1.0);\n"
            + "  return float3(l - r, n);\n"
            + "}\n"
            // The card and the track at a point, as they'd be without the knob.
            + "half4 scene(float2 p) {\n"
            + "  float2 tc = float2((uTrack.x + uTrack.y) * 0.5, uTrack.z);\n"
            + "  float2 th = float2((uTrack.y - uTrack.x) * 0.5, uTrack.w);\n"
            + "  float d = capsule(p - tc, th).x;\n"
            + "  float a = clamp(0.5 - d, 0.0, 1.0);\n"
            + "  float f = clamp(uFillX - p.x + 0.5, 0.0, 1.0);\n"
            + "  half4 t = mix(uTrackCol, uFillCol, half(f));\n"
            + "  return mix(uBg, t, half(a));\n"
            + "}\n"
            // The scene seen through frosted glass: a small cheap blur of the scene (nine samples).
            + "half3 frosted(float2 p, float radius) {\n"
            + "  if (radius <= 0.01) return scene(p).rgb;\n"
            + "  half3 sum = half3(0.0);\n"
            + "  for (int i = -1; i <= 1; i++) {\n"
            + "    for (int j = -1; j <= 1; j++) {\n"
            + "      sum += scene(p + float2(float(i), float(j)) * radius).rgb;\n"
            + "    }\n"
            + "  }\n"
            + "  return sum / 9.0;\n"
            + "}\n"
            + "half4 main(float2 p) {\n"
            + "  float2 rel = p - uCenter;\n"
            + "  float3 c = capsule(rel, uHalf);\n"
            + "  float inside = clamp(0.5 - c.x, 0.0, 1.0);\n"
            + "  if (inside <= 0.0) return half4(0.0);\n"
            + "  float2 n = c.yz;\n"
            + "  float depth = -c.x;\n"
            + "  float r = min(uHalf.x, uHalf.y);\n"
            + "  float edge = clamp(depth / (0.55 * r), 0.0, 1.0);\n"
            // The track at about its own size; toward the rim the lens reaches out past its edge and
            // pulls what's beside it in, like a thick drop of glass.
            + "  float bend = (1.0 - edge) * (1.0 - edge) * (1.0 - edge);\n"
            + "  float2 sp = uCenter + rel / uMag + n * bend * uRefr;\n"
            // Settling back it frosts over before it turns white, as on iOS.
            + "  float settle = 1.0 - uGlass;\n"
            + "  half3 col = frosted(sp, settle * 5.0 * uPx);\n"
            // A milky body, so the lens reads as a thick piece of glass, not a hole.
            + "  col = mix(col, half3(1.0), half(0.07 + 0.08 * (1.0 - uDark)));\n"
            // A soft grey shade around the inside of its edge, fading toward the middle: its thickness.
            + "  float inner = clamp(1.0 - depth / (9.0 * uPx), 0.0, 1.0);\n"
            + "  inner = inner * inner;\n"
            + "  col = mix(col, uDark > 0.5 ? half3(0.0) : half3(0.5), half(inner * (uDark > 0.5 ? 0.35 : 0.22)));\n"
            // The thin outline around the lens: dark on a light card, light on a dark one.
            + "  float ring = clamp(1.0 - abs(depth - 0.6 * uPx) / (0.9 * uPx), 0.0, 1.0);\n"
            + "  col = mix(col, uDark > 0.5 ? half3(1.0) : half3(0.35), half(ring * (uDark > 0.5 ? 0.4 : 0.5)));\n"
            // Two thick white highlights inside the rim, along the top left and the bottom right.
            + "  float band = clamp(1.0 - abs(depth - 2.6 * uPx) / (1.6 * uPx), 0.0, 1.0);\n"
            + "  float tl = max(dot(n, normalize(float2(-0.35, -0.94))), 0.0);\n"
            + "  float br = max(dot(n, normalize(float2(0.35, 0.94))), 0.0);\n"
            + "  float hi = band * (pow(tl, 6.0) + pow(br, 6.0));\n"
            + "  col = mix(col, half3(1.0), half(clamp(hi * 1.3, 0.0, 1.0)));\n"
            // At rest it's the white thumb.
            + "  float white = smoothstep(0.35, 1.0, settle);\n"
            + "  col = mix(col, half3(1.0), half(white));\n"
            + "  return half4(clamp(col, 0.0, 1.0), 1.0) * half(inside);\n"
            + "}\n";

    private final float density;
    private final Paint shaderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint plainPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** android.graphics.RuntimeShader, kept untyped so the class loads before Android 13. */
    private Object shader;
    private final RectF box = new RectF();
    private final android.graphics.Rect clip = new android.graphics.Rect();
    private boolean warned;
    /** How much the lens magnifies what's under it: none for a switch, a little for a slider. */
    private float magnify = 1f;

    void setMagnify(float magnify) {
        this.magnify = magnify;
    }

    GlassKnob(float density) {
        this.density = density;
        shadowPaint.setColor(Color.WHITE);
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(1.2f * density);
    }

    /** Made the first time the knob turns to glass, so a page full of switches builds no shaders. */
    private boolean shaderTried;

    @SuppressLint("NewApi")
    private Object shader() {
        if (shaderTried) return shader;
        shaderTried = true;
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                shader = new android.graphics.RuntimeShader(SHADER);
                shaderPaint.setShader((android.graphics.Shader) shader);
            } catch (Throwable t) {
                android.util.Log.w("southstar21", "Glass knob shader failed, using the plain lens", t);
                shader = null;
            }
        }
        return shader;
    }

    /**
     * Logs once if the knob's shadow would pass the edge of what it's drawn in, where it would be
     * cut off in a straight line: the room around it was worked out wrong. Costs a clip lookup.
     */
    private void checkRoom(Canvas canvas, float blur, float dy) {
        if (warned || !canvas.getClipBounds(clip)) return;
        float slack = density;
        if (box.left - blur < clip.left - slack || box.right + blur > clip.right + slack
                || box.top - blur + dy < clip.top - slack || box.bottom + blur + dy > clip.bottom + slack) {
            warned = true;
            android.util.Log.w("southstar21", "Glass knob shadow clipped: knob " + box + ", blur " + blur
                    + ", room " + clip);
        }
    }

    /** Whether the views drawing it need a software layer for the shadow (before Android 9). */
    static boolean needsSoftwareLayer() {
        return Build.VERSION.SDK_INT < 28;
    }

    /**
     * Draws the knob centered at ({@code cx}, {@code cy}), {@code halfW} by {@code halfH} (already
     * swelled), {@code glass} from 0 (white thumb) to 1 (clear lens), over {@code t}.
     */
    @SuppressLint("NewApi")
    void draw(Canvas canvas, float cx, float cy, float halfW, float halfH, float glass, Track t, boolean dark) {
        float g = Math.max(0f, Math.min(1f, glass));
        box.set(cx - halfW, cy - halfH, cx + halfW, cy + halfH);
        float r = Math.min(halfW, halfH);
        // The shadow: tight under the white thumb, wider and softer once it lifts into a lens.
        float blur = (BLUR_REST + BLUR_LIFT * g) * density;
        float dy = (DY_REST + DY_LIFT * g) * density;
        checkRoom(canvas, blur, dy);
        // Lifted, the lens casts a slightly deeper shadow (same blur and offset, so the same room).
        int alpha = Math.round((dark ? 110 : 52) + (dark ? 0 : 14) * g);
        shadowPaint.setShadowLayer(blur, 0, dy, Color.argb(alpha, 0, 0, 0));
        canvas.drawRoundRect(box, r, r, shadowPaint);
        // At rest it's just the white thumb: the shadow pass above drew it.
        if (g <= 0f) return;

        if (canvas.isHardwareAccelerated() && shader() != null) {
            android.graphics.RuntimeShader s = (android.graphics.RuntimeShader) shader;
            s.setFloatUniform("uCenter", cx, cy);
            s.setFloatUniform("uHalf", halfW, halfH);
            s.setFloatUniform("uTrack", t.left, t.right, t.centerY, t.half);
            s.setFloatUniform("uFillX", t.fillX);
            s.setFloatUniform("uMag", magnify);
            s.setFloatUniform("uRefr", 6f * density);
            s.setFloatUniform("uGlass", g);
            s.setFloatUniform("uPx", density);
            s.setFloatUniform("uDark", dark ? 1f : 0f);
            s.setColorUniform("uBg", t.bg);
            s.setColorUniform("uTrackCol", t.track);
            s.setColorUniform("uFillCol", t.fill);
            canvas.drawRect(box.left - 1, box.top - 1, box.right + 1, box.bottom + 1, shaderPaint);
            return;
        }
        // Before Android 13: the white thumb fading to a light, see-through lens with a bright edge.
        plainPaint.setColor(Color.WHITE);
        plainPaint.setAlpha(Math.round(255 * (1f - g * 0.78f)));
        canvas.drawRoundRect(box, r, r, plainPaint);
        if (g > 0f) {
            rimPaint.setColor(Color.WHITE);
            rimPaint.setAlpha(Math.round(230 * g));
            float in = rimPaint.getStrokeWidth() / 2f;
            box.inset(in, in);
            canvas.drawRoundRect(box, r - in, r - in, rimPaint);
        }
    }
}
