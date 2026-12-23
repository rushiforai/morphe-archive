package app.aqua.extension.glass;

import android.annotation.TargetApi;
import android.graphics.Color;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.view.View;

/**
 * Real-time GPU Liquid Glass (Android 13+ / API 33+), ported from Prophet1218/Facebook-patches
 * (Lucent / Iris shader): attaches an AGSL {@link RuntimeShader} via {@link RenderEffect} onto the
 * app's content root to refract, blur, and apply color-adapting edge light inside the floating
 * glass bar and pressed magnifying droplet slots while leaving the rest of the screen untouched.
 */
@TargetApi(33)
public final class LensEffect {
    public static final int SLOTS = 8;

    private final View target;
    private final RenderNode node;
    private final RuntimeShader shader;
    private final boolean opticalMode;
    private final float[][] rects = new float[SLOTS][4];
    private final float[][] params = new float[SLOTS][4];
    private final float[] rim = new float[4];
    private float rimWidth = 1f;
    private float refrHeight = 1f;
    private float refrAmount = 0f;
    private float dispersion = 0f;
    private float lens0 = 0f;
    private float dispScale = 0f;
    private float refrScale = 1f;
    private float topH = 0f, topExt = 0f, topBlur = 0f, topMode = 0f;
    private final float[] topTint = new float[4];
    private boolean opticalDark = true;
    private float opticalDensity = 3f;
    private float opticalTint = 0.5f;
    private boolean dirty = true;
    private boolean attached = false;

    public LensEffect(View target) {
        this(target, false);
    }

    public LensEffect(View target, boolean opticalMode) {
        this.target = target;
        this.node = null;
        this.opticalMode = opticalMode;
        this.shader = new RuntimeShader(opticalMode ? OPTICAL_SRC : SRC);
    }

    public LensEffect(RenderNode node) {
        this(node, false);
    }

    public LensEffect(RenderNode node, boolean opticalMode) {
        this.target = null;
        this.node = node;
        this.opticalMode = opticalMode;
        this.shader = new RuntimeShader(opticalMode ? OPTICAL_SRC : SRC);
    }

    /** Configures light/dark appearance, screen density, and tint (0..1) for the optical shader. */
    public void setOpticalAppearance(boolean dark, float density, float tint) {
        float clampedTint = Math.max(0f, Math.min(1f, tint));
        float quantizedTint = Math.round(clampedTint * 50f) / 50f;
        if (opticalDark != dark || opticalDensity != density || opticalTint != quantizedTint) {
            opticalDark = dark;
            opticalDensity = density;
            opticalTint = quantizedTint;
            dirty = true;
        }
    }

    private static float regularFrostDp(float tint) {
        float amount = Math.max(0f, Math.min(1f, tint));
        double frost = 1.7 * Math.exp(0.85 * Math.min(amount, 0.5f) + 2.0 * Math.max(amount - 0.5f, 0f));
        return (float) Math.max(1.4, frost);
    }

    public void setParams(float refractionHeightPx, float refractionAmountPx, float dispersion) {
        refrHeight = refractionHeightPx;
        refrAmount = refractionAmountPx;
        this.dispersion = dispersion;
        dirty = true;
    }

    public void setGlobal(boolean dispersionOn, float refraction) {
        float d = dispersionOn ? 1f : 0f;
        if (d != dispScale || refraction != refrScale) {
            dispScale = d;
            refrScale = refraction;
            dirty = true;
        }
    }

    public void setRim(int color, float widthPx) {
        float r = Color.red(color) / 255f;
        float g = Color.green(color) / 255f;
        float b = Color.blue(color) / 255f;
        float a = Color.alpha(color) / 255f;
        if (rim[0] != r || rim[1] != g || rim[2] != b || rim[3] != a || rimWidth != widthPx) {
            rim[0] = r;
            rim[1] = g;
            rim[2] = b;
            rim[3] = a;
            rimWidth = widthPx;
            dirty = true;
        }
    }

    public void setSlot0Lens(float amount) {
        if (lens0 != amount) {
            lens0 = amount;
            dirty = true;
        }
    }

    public void setSlot(int i, float l, float t, float r, float b, float radius, float blurPx, float strength, float lens) {
        if (i < 0 || i >= SLOTS) return;
        float st = Math.max(0f, Math.min(1f, strength));
        float[] re = rects[i];
        float[] p = params[i];
        if (re[0] != l || re[1] != t || re[2] != r || re[3] != b
            || p[0] != radius || p[1] != blurPx || p[2] != st || p[3] != lens) {
            re[0] = l;
            re[1] = t;
            re[2] = r;
            re[3] = b;
            p[0] = radius;
            p[1] = blurPx;
            p[2] = st;
            p[3] = lens;
            dirty = true;
        }
    }

    public void clearSlot(int i) {
        setSlot(i, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f);
    }

    public void apply() {
        if (!dirty && attached) return;
        dirty = false;
        attached = true;
        if (opticalMode) {
            shader.setFloatUniform("g0", rects[0]);
            shader.setFloatUniform("p0", params[0]);
            shader.setFloatUniform("g2", rects[2]);
            shader.setFloatUniform("p2", params[2]);
            shader.setFloatUniform("uDensity", opticalDensity);
            shader.setFloatUniform("uIsDark", opticalDark ? 1f : 0f);
            shader.setFloatUniform("uTintAmount", opticalTint);
            shader.setFloatUniform("uRegularFrostPx", regularFrostDp(opticalTint) * opticalDensity);
            shader.setFloatUniform("uRefractionHeight", 20f);
            shader.setFloatUniform("uRefractionAmount", 20f);
            shader.setFloatUniform("uTabDispersion", -0.3f);
            shader.setFloatUniform("uTabBackdropShrink", 0.18f);
            shader.setFloatUniform("uRegularContourStrength", opticalDark ? 0.88f : 0.45f);
            shader.setFloatUniform("uRegularContourDir", opticalDark ? 1.0f : 0.65f);
        } else {
            for (int i = 0; i < SLOTS; i++) {
                shader.setFloatUniform("g" + i, rects[i]);
                shader.setFloatUniform("p" + i, params[i]);
            }
            shader.setFloatUniform("refrHeight", refrHeight);
            shader.setFloatUniform("refrAmount", refrAmount);
            shader.setFloatUniform("dispersion", dispersion);
            shader.setFloatUniform("topH", topH);
            shader.setFloatUniform("topExt", topExt);
            shader.setFloatUniform("topBlur", topBlur);
            shader.setFloatUniform("topMode", topMode);
            shader.setFloatUniform("topTint", topTint);
            shader.setFloatUniform("contentTop", 0f);
            shader.setFloatUniform("padColor", new float[4]);
            shader.setFloatUniform("rimColor", rim);
            shader.setFloatUniform("rimWidth", rimWidth);
            shader.setFloatUniform("convex", 0f);
            shader.setFloatUniform("convexRefr", 0f);
            shader.setFloatUniform("lens0", lens0);
            shader.setFloatUniform("dispScale", dispScale);
            shader.setFloatUniform("refrScale", refrScale);
        }
        RenderEffect e = RenderEffect.createRuntimeShaderEffect(shader, "content");
        if (target != null) target.setRenderEffect(e);
        else if (node != null) node.setRenderEffect(e);
    }

    public void clear() {
        if (attached) {
            attached = false;
            if (target != null) target.setRenderEffect(null);
            else if (node != null) node.setRenderEffect(null);
        }
    }

    private static final String SRC = ""
        + "uniform shader content;\n"
        + "uniform vec4 g0;\n"
        + "uniform vec4 p0;\n"
        + "uniform vec4 g1;\n"
        + "uniform vec4 p1;\n"
        + "uniform vec4 g2;\n"
        + "uniform vec4 p2;\n"
        + "uniform vec4 g3;\n"
        + "uniform vec4 p3;\n"
        + "uniform vec4 g4;\n"
        + "uniform vec4 p4;\n"
        + "uniform vec4 g5;\n"
        + "uniform vec4 p5;\n"
        + "uniform vec4 g6;\n"
        + "uniform vec4 p6;\n"
        + "uniform vec4 g7;\n"
        + "uniform vec4 p7;\n"
        + "uniform float refrHeight;\n"
        + "uniform float refrAmount;\n"
        + "uniform float dispersion;\n"
        + "uniform float topH;\n"
        + "uniform float topExt;\n"
        + "uniform float topBlur;\n"
        + "uniform float topMode;\n"
        + "uniform vec4 topTint;\n"
        + "uniform float contentTop;\n"
        + "uniform vec4 padColor;\n"
        + "uniform vec4 rimColor;\n"
        + "uniform float rimWidth;\n"
        + "uniform float convex;\n"
        + "uniform float convexRefr;\n"
        + "uniform float lens0;\n"
        + "uniform float dispScale;\n"
        + "uniform float refrScale;\n"
        + "\n"
        + "float sdRound(vec2 p, vec2 hs, float r) {\n"
        + "    vec2 q = abs(p) - hs + vec2(r);\n"
        + "    return length(max(q, vec2(0.0))) + min(max(q.x, q.y), 0.0) - r;\n"
        + "}\n"
        + "\n"
        + "float sdRect(vec2 c, vec4 rect, float r) {\n"
        + "    return sdRound(c - (rect.xy + rect.zw) * 0.5, (rect.zw - rect.xy) * 0.5, r);\n"
        + "}\n"
        + "\n"
        + "vec4 tap(vec2 p) {\n"
        + "    if (p.y < contentTop && padColor.a > 0.0) {\n"
        + "        if (padColor.a > 0.995) return vec4(padColor.rgb, 1.0);\n"
        + "        return mix(content.eval(p), vec4(padColor.rgb, 1.0), padColor.a);\n"
        + "    }\n"
        + "    return vec4(content.eval(vec2(p.x, max(p.y, contentTop + 0.5))));\n"
        + "}\n"
        + "\n"
        + "float hash(vec2 p) {\n"
        + "    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);\n"
        + "}\n"
        + "\n"
        + "vec4 blurAt(vec2 c, float r) {\n"
        + "    if (r < 0.75) {\n"
        + "        return tap(c);\n"
        + "    }\n"
        + "    float rot = hash(c) * 6.2832;\n"
        + "    vec4 s = vec4(0.0);\n"
        + "    float wsum = 0.0;\n"
        + "    for (int i = 0; i < 24; i++) {\n"
        + "        float fi = float(i);\n"
        + "        float u = (fi + 0.5) / 24.0;\n"
        + "        float ang = fi * 2.39996 + rot;\n"
        + "        float w = 1.0 - 0.75 * u;\n"
        + "        s += tap(c + vec2(cos(ang), sin(ang)) * (sqrt(u) * r)) * w;\n"
        + "        wsum += w;\n"
        + "    }\n"
        + "    return s / wsum;\n"
        + "}\n"
        + "\n"
        + "vec4 glass(vec2 c, vec4 rect, float radius, float d, float blur, float strength, float lensIn) {\n"
        + "    float lensAmt = max(lensIn, 0.0);\n"
        + "    float rs = lensIn < 0.0 ? -lensIn : 1.0;\n"
        + "    vec2 center = (rect.xy + rect.zw) * 0.5;\n"
        + "    vec2 hs = (rect.zw - rect.xy) * 0.5;\n"
        + "    vec2 p = c - center;\n"
        + "    vec2 q = abs(p) - hs + vec2(radius);\n"
        + "    vec2 n = vec2(0.0, 1.0);\n"
        + "    if (q.x > 0.0 && q.y > 0.0) {\n"
        + "        n = normalize(q);\n"
        + "    } else if (q.x > q.y) {\n"
        + "        n = vec2(1.0, 0.0);\n"
        + "    }\n"
        + "    n = n * sign(p);\n"
        + "    float rh = max(min(refrHeight, radius), 1.0);\n"
        + "    if (lensIn != 0.0) {\n"
        + "        rh = max(radius * 0.36, 1.0);\n"
        + "    }\n"
        + "    float t = clamp(1.0 + d / rh, 0.0, 1.0);\n"
        + "    float ra = lensIn != 0.0 ? min(refrAmount, rh * 1.1) : refrAmount;\n"
        + "    float k = (1.0 - sqrt(1.0 - t * t)) * ra * rs * refrScale;\n"
        + "    vec2 off = n * k;\n"
        + "    float bev = max(min(radius, min(hs.x, hs.y)), 1.0);\n"
        + "    float u = clamp(1.0 + d / bev, 0.0, 1.0);\n"
        + "    float tilt = u * u;\n"
        + "    float cv = max(convex, lensAmt);\n"
        + "    float cr = max(convexRefr, lensAmt * 0.2);\n"
        + "    if (cr > 0.0) {\n"
        + "        off += (n * (tilt * u) * (bev * 0.32) + p * 0.045) * cr;\n"
        + "    }\n"
        + "    if (lensAmt > 0.0) {\n"
        + "        off += (p * 0.05 + n * (tilt * tilt * tilt) * (bev * 0.1)) * lensAmt * refrScale;\n"
        + "    }\n"
        + "    float disp = max(dispersion, 0.08 * lensAmt) * dispScale;\n"
        + "    vec4 col = blurAt(c - off, blur);\n"
        + "    if (disp > 0.0 && dot(off, off) > 0.0) {\n"
        + "        col.r = blurAt(c - off * (1.0 + disp), blur).r;\n"
        + "        col.b = blurAt(c - off * (1.0 - disp), blur).b;\n"
        + "    }\n"
        + "    if (rimColor.a > 0.0) {\n"
        + "        float e = clamp(1.0 + d / max(rimWidth, 0.5), 0.0, 1.0);\n"
        + "        e = e * e;\n"
        + "        float f = abs(dot(n, vec2(-0.7071, -0.7071)));\n"
        + "        float a = e * (0.35 + 0.65 * f) * rimColor.a;\n"
        + "        float lum = dot(col.rgb, vec3(0.213, 0.715, 0.072));\n"
        + "        col.rgb = mix(vec3(lum), col.rgb, 1.0 + 0.6 * e * rimColor.a);\n"
        + "        col.rgb = clamp(col.rgb + rimColor.rgb * a, 0.0, 1.0);\n"
        + "    }\n"
        + "    if (cv > 0.0) {\n"
        + "        float facing = dot(n, vec2(-0.55, -0.835));\n"
        + "        float lit = max(facing, 0.0);\n"
        + "        float away = max(-facing, 0.0);\n"
        + "        float u2 = u * u;\n"
        + "        float edge6 = u2 * u2 * u2;\n"
        + "        float spec = edge6 * lit * lit * 0.42;\n"
        + "        float yN = clamp((c.y - rect.y) / max(rect.w - rect.y, 1.0), 0.0, 1.0);\n"
        + "        float sheen = (1.0 - smoothstep(0.0, 0.55, yN)) * (1.0 - u) * 0.07;\n"
        + "        float shade = u2 * u * away * 0.16;\n"
        + "        col.rgb = col.rgb * (1.0 - shade * cv);\n"
        + "        col.rgb = col.rgb + (vec3(1.0) - col.rgb) * ((spec + sheen) * cv);\n"
        + "        float rw = clamp(bev * 0.07, 1.0, 3.2);\n"
        + "        float rimE = 1.0 - smoothstep(0.0, rw, -d);\n"
        + "        float rimA = rimE * (0.16 + 0.42 * lit + 0.20 * away) * cv;\n"
        + "        col.rgb = col.rgb + (vec3(1.0) - col.rgb) * rimA;\n"
        + "        col.rgb = clamp(col.rgb, 0.0, 1.0);\n"
        + "    }\n"
        + "    col.a = 1.0;\n"
        + "    if (strength < 1.0) {\n"
        + "        col = mix(vec4(content.eval(c)), col, strength);\n"
        + "    }\n"
        + "    return col;\n"
        + "}\n"
        + "\n"
        + "half4 rest(vec2 c) {\n"
        + "    if (g2.z > g2.x) {\n"
        + "        float d2 = sdRect(c, g2, p2.x);\n"
        + "        if (d2 < 0.0) {\n"
        + "            return half4(glass(c, g2, p2.x, d2, p2.y, p2.z, p2.w));\n"
        + "        }\n"
        + "    }\n"
        + "    if (g3.z > g3.x) {\n"
        + "        float d3 = sdRect(c, g3, p3.x);\n"
        + "        if (d3 < 0.0) {\n"
        + "            return half4(glass(c, g3, p3.x, d3, p3.y, p3.z, p3.w));\n"
        + "        }\n"
        + "    }\n"
        + "    if (g4.z > g4.x) {\n"
        + "        float d4 = sdRect(c, g4, p4.x);\n"
        + "        if (d4 < 0.0) {\n"
        + "            return half4(glass(c, g4, p4.x, d4, p4.y, p4.z, p4.w));\n"
        + "        }\n"
        + "    }\n"
        + "    if (g5.z > g5.x) {\n"
        + "        float d5 = sdRect(c, g5, p5.x);\n"
        + "        if (d5 < 0.0) {\n"
        + "            return half4(glass(c, g5, p5.x, d5, p5.y, p5.z, p5.w));\n"
        + "        }\n"
        + "    }\n"
        + "    if (g6.z > g6.x) {\n"
        + "        float d6 = sdRect(c, g6, p6.x);\n"
        + "        if (d6 < 0.0) {\n"
        + "            return half4(glass(c, g6, p6.x, d6, p6.y, p6.z, p6.w));\n"
        + "        }\n"
        + "    }\n"
        + "    if (g7.z > g7.x) {\n"
        + "        float d7 = sdRect(c, g7, p7.x);\n"
        + "        if (d7 < 0.0) {\n"
        + "            return half4(glass(c, g7, p7.x, d7, p7.y, p7.z, p7.w));\n"
        + "        }\n"
        + "    }\n"
        + "    if (topH > 0.0 && c.y < topH + topExt) {\n"
        + "        float w = 1.0;\n"
        + "        vec2 s = c;\n"
        + "        if (topMode < 0.5) {\n"
        + "            if (c.y > topH) {\n"
        + "                w = 1.0 - (c.y - topH) / max(topExt, 1.0);\n"
        + "            }\n"
        + "            s = vec2(c.x, max(c.y, topH) + topBlur * w);\n"
        + "        } else {\n"
        + "            if (topMode > 1.5) {\n"
        + "                w = 1.0 - smoothstep(topH, topH + topExt, c.y);\n"
        + "            } else {\n"
        + "                float t = clamp(c.y / max(topH + topExt, 1.0), 0.0, 1.0);\n"
        + "                w = 1.0 - smoothstep(0.2, 1.0, t);\n"
        + "            }\n"
        + "        }\n"
        + "        vec4 col = blurAt(s, topBlur * w);\n"
        + "        if (topMode > 0.5) {\n"
        + "            col = mix(vec4(tap(c)), col, w);\n"
        + "        }\n"
        + "        float ta = topTint.a * w;\n"
        + "        col.rgb = col.rgb * (1.0 - ta) + topTint.rgb * ta;\n"
        + "        col.a = 1.0;\n"
        + "        return half4(col);\n"
        + "    }\n"
        + "    return content.eval(c);\n"
        + "}\n"
        + "\n"
        + "half4 main(vec2 c) {\n"
        + "    if (g0.z > g0.x) {\n"
        + "        float d0 = sdRect(c, g0, p0.x);\n"
        + "        if (d0 < 0.0) {\n"
        + "            half4 g = half4(glass(c, g0, p0.x, d0, p0.y, 1.0, max(p0.w, lens0)));\n"
        + "            if (p0.z < 0.999) {\n"
        + "                return mix(rest(c), g, half(p0.z));\n"
        + "            }\n"
        + "            return g;\n"
        + "        }\n"
        + "    }\n"
        + "    if (g1.z > g1.x) {\n"
        + "        float d1 = sdRect(c, g1, p1.x);\n"
        + "        if (d1 < 0.0) {\n"
        + "            half4 g = half4(glass(c, g1, p1.x, d1, p1.y, 1.0, p1.w));\n"
        + "            if (p1.z < 0.999) {\n"
        + "                return mix(rest(c), g, half(p1.z));\n"
        + "            }\n"
        + "            return g;\n"
        + "        }\n"
        + "    }\n"
        + "    return rest(c);\n"
        + "}\n";

    /**
     * Optical Liquid Glass AGSL shader (API 33+): squircle superellipse SDF (p = 2.6),
     * quarter-circle bevel refraction, adaptive neutral wash with vibrancy boost, -45 deg
     * specular rim glint, directional outer dark contour, and clear tab loupe with dispersion
     * and backdrop shrink.
     */
    private static final String OPTICAL_SRC = ""
        + "uniform shader content;\n"
        + "uniform float4 g0;\n"
        + "uniform float4 p0;\n"
        + "uniform float4 g2;\n"
        + "uniform float4 p2;\n"
        + "uniform float uDensity;\n"
        + "uniform float uIsDark;\n"
        + "uniform float uTintAmount;\n"
        + "uniform float uRegularFrostPx;\n"
        + "uniform float uRefractionHeight;\n"
        + "uniform float uRefractionAmount;\n"
        + "uniform float uTabDispersion;\n"
        + "uniform float uTabBackdropShrink;\n"
        + "uniform float uRegularContourStrength;\n"
        + "uniform float uRegularContourDir;\n"
        + "\n"
        + "float sdfSuperellipseRect(float2 p, float2 halfSize, float radius) {\n"
        + "    float r = min(radius, min(halfSize.x, halfSize.y));\n"
        + "    float2 q = abs(p) - (halfSize - float2(r));\n"
        + "    float2 mq = max(q, float2(0.0));\n"
        + "    float sum = (mq.x > 0.0 ? pow(mq.x, 2.6) : 0.0) + (mq.y > 0.0 ? pow(mq.y, 2.6) : 0.0);\n"
        + "    float outside = sum > 0.0 ? pow(sum, 1.0 / 2.6) : 0.0;\n"
        + "    float inside = min(max(q.x, q.y), 0.0);\n"
        + "    return outside + inside - r;\n"
        + "}\n"
        + "\n"
        + "float2 sdfNormal(float2 p, float2 halfSize, float radius) {\n"
        + "    float e = 0.75;\n"
        + "    float dx = sdfSuperellipseRect(p + float2(e, 0.0), halfSize, radius)\n"
        + "             - sdfSuperellipseRect(p - float2(e, 0.0), halfSize, radius);\n"
        + "    float dy = sdfSuperellipseRect(p + float2(0.0, e), halfSize, radius)\n"
        + "             - sdfSuperellipseRect(p - float2(0.0, e), halfSize, radius);\n"
        + "    float2 g = float2(dx, dy);\n"
        + "    float len = length(g);\n"
        + "    return len > 1e-4 ? g / len : float2(0.0, -1.0);\n"
        + "}\n"
        + "\n"
        + "float displacementMagnitude(float inward, float halfMinor, float fitsShape) {\n"
        + "    float height = uRefractionHeight * uDensity;\n"
        + "    float maxAmount = max(uRefractionAmount * uDensity, 0.001);\n"
        + "    float bevel;\n"
        + "    float amount;\n"
        + "    if (fitsShape > 0.5) {\n"
        + "        bevel = min(height, 0.5 * halfMinor);\n"
        + "        amount = min(maxAmount, halfMinor);\n"
        + "    } else {\n"
        + "        float lensScale = min(1.0, halfMinor / max(height, 0.001));\n"
        + "        bevel = height * lensScale;\n"
        + "        amount = maxAmount * lensScale;\n"
        + "    }\n"
        + "    float bevelX = 1.0 - clamp(max(inward, 0.0) / max(bevel, 0.001), 0.0, 1.0);\n"
        + "    float mag = bevel > 0.001 ? amount * (1.0 - sqrt(max(0.0, 1.0 - bevelX * bevelX))) : 0.0;\n"
        + "    return clamp(mag, 0.0, maxAmount);\n"
        + "}\n"
        + "\n"
        + "float hash2(float2 p) {\n"
        + "    return fract(sin(dot(p, float2(12.9898, 78.233))) * 43758.5453);\n"
        + "}\n"
        + "\n"
        + "float3 sampleBackdrop(float2 coord, float blurRadius) {\n"
        + "    if (blurRadius < 0.75) {\n"
        + "        return float3(content.eval(coord).rgb);\n"
        + "    }\n"
        + "    float rot = hash2(coord) * 6.2832;\n"
        + "    float3 s = float3(0.0);\n"
        + "    float wsum = 0.0;\n"
        + "    for (int i = 0; i < 24; i++) {\n"
        + "        float fi = float(i);\n"
        + "        float u = (fi + 0.5) / 24.0;\n"
        + "        float ang = fi * 2.39996 + rot;\n"
        + "        float w = 1.0 - 0.75 * u;\n"
        + "        s += float3(content.eval(coord + float2(cos(ang), sin(ang)) * (sqrt(u) * blurRadius)).rgb) * w;\n"
        + "        wsum += w;\n"
        + "    }\n"
        + "    return s / wsum;\n"
        + "}\n"
        + "\n"
        + "half4 renderSlot(float2 c, float4 rect, float cornerRadius, float frostPx, float isClear,\n"
        + "                 float fitsShape, float disp, float shrink, float contourStrength, float contourDirVal) {\n"
        + "    float2 center = (rect.xy + rect.zw) * 0.5;\n"
        + "    float2 halfSize = max((rect.zw - rect.xy) * 0.5, float2(1.0));\n"
        + "    float2 p = c - center;\n"
        + "    float halfMinor = min(halfSize.x, halfSize.y);\n"
        + "    float radius = clamp(cornerRadius, 0.0, halfMinor);\n"
        + "    float sd = sdfSuperellipseRect(p, halfSize, radius);\n"
        + "    float coverage = clamp(0.5 - sd, 0.0, 1.0);\n"
        + "    if (coverage <= 0.001) {\n"
        + "        return half4(0.0);\n"
        + "    }\n"
        + "    float inward = max(-sd, 0.0);\n"
        + "    float2 normal = sdfNormal(p, halfSize, radius);\n"
        + "    float mag = displacementMagnitude(inward, halfMinor, fitsShape);\n"
        + "    float2 baseCoord = center + p * (1.0 - clamp(shrink, 0.0, 0.75));\n"
        + "    float2 shift = -normal * mag;\n"
        + "    float3 refracted;\n"
        + "    if (abs(disp) * mag > 0.25) {\n"
        + "        float spread = disp * 0.16;\n"
        + "        refracted = float3(\n"
        + "            sampleBackdrop(baseCoord + shift * (1.0 + spread), frostPx).r,\n"
        + "            sampleBackdrop(baseCoord + shift, frostPx).g,\n"
        + "            sampleBackdrop(baseCoord + shift * (1.0 - spread), frostPx).b\n"
        + "        );\n"
        + "    } else {\n"
        + "        refracted = sampleBackdrop(baseCoord + shift, frostPx);\n"
        + "    }\n"
        + "    float3 color = refracted;\n"
        + "    if (isClear < 0.5) {\n"
        + "        float3 washColor = uIsDark > 0.5 ? float3(0.06, 0.06, 0.08) : float3(0.97, 0.97, 0.99);\n"
        + "        float washAlpha = uIsDark > 0.5\n"
        + "            ? clamp(0.60 + (uTintAmount - 0.5) * 0.44, 0.38, 0.82)\n"
        + "            : clamp(0.20 + (uTintAmount - 0.5) * 0.44, 0.02, 0.62);\n"
        + "        float luma = dot(color, float3(0.2126, 0.7152, 0.0722));\n"
        + "        color = clamp(mix(float3(luma), color, 1.15), 0.0, 1.0);\n"
        + "        color = mix(color, washColor, washAlpha);\n"
        + "    } else {\n"
        + "        color = mix(color, float3(1.0), 0.03);\n"
        + "    }\n"
        + "    float2 lightDir = normalize(float2(-0.7071, -0.7071));\n"
        + "    float tangency = abs(dot(normal, float2(-lightDir.y, lightDir.x)));\n"
        + "    float axisAlign = 1.0 - tangency;\n"
        + "    float glintWidth = 1.25 * uDensity;\n"
        + "    float glintProfile = clamp(1.0 - inward / glintWidth, 0.0, 1.0)\n"
        + "        + 0.21 * clamp(1.0 - inward / (glintWidth * 4.0), 0.0, 1.0);\n"
        + "    float glintStrength = (isClear > 0.5 ? 0.44 : (uIsDark > 0.5 ? 0.32 : 0.40))\n"
        + "        * axisAlign * glintProfile;\n"
        + "    color = clamp(color + float3(glintStrength), 0.0, 1.0);\n"
        + "    float contourWidth = 0.9 * uDensity;\n"
        + "    float contourRamp = clamp(1.0 - inward / contourWidth, 0.0, 1.0);\n"
        + "    float contourDir = mix(1.0, tangency, clamp(contourDirVal, 0.0, 1.0));\n"
        + "    float contourAlpha = clamp(contourStrength * 0.22 * contourDir * contourRamp, 0.0, 0.5);\n"
        + "    color = mix(color, float3(0.0), contourAlpha);\n"
        + "    return half4(half3(color), half(coverage));\n"
        + "}\n"
        + "\n"
        + "half4 main(float2 c) {\n"
        + "    half4 outCol = content.eval(c);\n"
        + "    if (g2.z > g2.x && p2.z > 0.001) {\n"
        + "        if (c.x >= g2.x - 1.5 && c.x <= g2.z + 1.5 && c.y >= g2.y - 1.5 && c.y <= g2.w + 1.5) {\n"
        + "            half4 bar = renderSlot(c, g2, p2.x, uRegularFrostPx, 0.0, 1.0, 0.0, 0.0,\n"
        + "                                   uRegularContourStrength, uRegularContourDir);\n"
        + "            if (bar.a > 0.001) {\n"
        + "                outCol = mix(outCol, half4(bar.rgb, 1.0), bar.a * half(p2.z));\n"
        + "            }\n"
        + "        }\n"
        + "    }\n"
        + "    if (g0.z > g0.x && p0.z > 0.001) {\n"
        + "        if (c.x >= g0.x - 1.5 && c.x <= g0.z + 1.5 && c.y >= g0.y - 1.5 && c.y <= g0.w + 1.5) {\n"
        + "            half4 loupe = renderSlot(c, g0, p0.x, 0.0, 1.0, 0.0, uTabDispersion, uTabBackdropShrink,\n"
        + "                                     0.3, 1.0);\n"
        + "            if (loupe.a > 0.001) {\n"
        + "                outCol = mix(outCol, half4(loupe.rgb, 1.0), loupe.a * half(p0.z));\n"
        + "            }\n"
        + "        }\n"
        + "    }\n"
        + "    return outCol;\n"
        + "}\n";
}
