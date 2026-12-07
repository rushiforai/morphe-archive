package app.fbglass.extension;

import android.graphics.Color;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.view.View;

/**
 * Real-time liquid glass (Android 13+), the same shader as in Lucent: a runtime shader put on
 * the target view blurs and bends the picture inside the "slots" (glass surfaces), draws the
 * colour-adapting edge light, and leaves everything else untouched.
 */
public final class LensEffect {
    public static final int SLOTS = 8;

    private final View target;
    private final android.graphics.RenderNode node;
    private final RuntimeShader shader;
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
    private boolean dirty = true;
    private boolean attached = false;

    public LensEffect(View target) {
        this.target = target;
        this.node = null;
        this.shader = new RuntimeShader(SRC);
    }

    /** The same glass on a RenderNode (a backdrop recorded by [BackdropGlass]). */
    public LensEffect(android.graphics.RenderNode node) {
        this.target = null;
        this.node = node;
        this.shader = new RuntimeShader(SRC);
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
        float r = Color.red(color) / 255f, g = Color.green(color) / 255f, b = Color.blue(color) / 255f, a = Color.alpha(color) / 255f;
        if (rim[0] != r || rim[1] != g || rim[2] != b || rim[3] != a || rimWidth != widthPx) {
            rim[0] = r; rim[1] = g; rim[2] = b; rim[3] = a;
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
        if (re[0] != l || re[1] != t || re[2] != r || re[3] != b || p[0] != radius || p[1] != blurPx || p[2] != st || p[3] != lens) {
            re[0] = l; re[1] = t; re[2] = r; re[3] = b;
            p[0] = radius; p[1] = blurPx; p[2] = st; p[3] = lens;
            dirty = true;
        }
    }

    /**
     * Lucent's status bar blur: the content under the status bar ([height]) flows into a soft blur
     * that fades out over [extent] below it. [height] 0 turns it off.
     */
    public void setTop(float height, float extent, float blurPx, int tint) {
        float r = Color.red(tint) / 255f, g = Color.green(tint) / 255f, b = Color.blue(tint) / 255f, a = Color.alpha(tint) / 255f;
        if (topH != height || topExt != extent || topBlur != blurPx || topTint[0] != r || topTint[1] != g || topTint[2] != b || topTint[3] != a) {
            topH = height;
            topExt = extent;
            topBlur = blurPx;
            topMode = height > 0f ? 1f : 0f;
            topTint[0] = r; topTint[1] = g; topTint[2] = b; topTint[3] = a;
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
        RenderEffect e = RenderEffect.createRuntimeShaderEffect(shader, "content");
        if (target != null) target.setRenderEffect(e);
        else node.setRenderEffect(e);
    }

    public void clear() {
        if (attached) {
            attached = false;
            if (target != null) target.setRenderEffect(null);
            else node.setRenderEffect(null);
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
        + "    // a térköz az oldal fejlécének színével töltődik ki (ikonok nélkül); ha az nem ismert,\n"
        + "    // az első sor nyúlik fel\n"
        + "    if (p.y < contentTop && padColor.a > 0.0) {\n"
        + "        // (partly transparent while the search panel fades in over it)\n"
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
        + "    // a negative lens value means: no magnifier, edge refraction scaled down (small buttons)\n"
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
        + "    // small buttons with an icon inside (back buttons): the refraction stays in a thin band at\n"
        + "    // the edge, so the icon in the middle is not bent along with the picture\n"
        + "    // icon buttons and the pressed tab capsules: the bending stays in a band at the rim, the\n"
        + "    // middle (where the icon is) is only gently magnified, not stretched\n"
        + "    if (lensIn != 0.0) {\n"
        + "        rh = max(radius * 0.36, 1.0);\n"
        + "    }\n"
        + "    float t = clamp(1.0 + d / rh, 0.0, 1.0);\n"
        + "    float ra = lensIn != 0.0 ? min(refrAmount, rh * 1.1) : refrAmount;\n"
        + "    float k = (1.0 - sqrt(1.0 - t * t)) * ra * rs * refrScale;\n"
        + "    vec2 off = n * k;\n"
        + "    // Domború üveg: a felület egy lekerekített \"párna\"; a pereme felé egyre meredekebb.\n"
        + "    // u = 0 a lapos közepén, 1 a peremen; tilt = a felület dőlése (a normális vízszintes része).\n"
        + "    float bev = max(min(radius, min(hs.x, hs.y)), 1.0);\n"
        + "    float u = clamp(1.0 + d / bev, 0.0, 1.0);\n"
        + "    float tilt = u * u;\n"
        + "    float cv = max(convex, lensAmt);\n"
        + "    float cr = max(convexRefr, lensAmt * 0.2);\n"
        + "    if (cr > 0.0) {\n"
        + "        // vastag lencse: a szélek felé erősebben húzza befelé a képet, középen enyhén nagyít\n"
        + "        off += (n * (tilt * u) * (bev * 0.32) + p * 0.045) * cr;\n"
        + "    }\n"
        + "    if (lensAmt > 0.0) {\n"
        + "        // magnifying drop: the middle is enlarged, the rim bends the picture strongly\n"
        + "        off += (p * 0.05 + n * (tilt * tilt * tilt) * (bev * 0.1)) * lensAmt * refrScale;\n"
        + "    }\n"
        + "    float disp = max(dispersion, 0.08 * lensAmt) * dispScale;\n"
        + "    vec4 col = blurAt(c - off, blur);\n"
        + "    if (disp > 0.0 && dot(off, off) > 0.0) {\n"
        + "        col.r = blurAt(c - off * (1.0 + disp), blur).r;\n"
        + "        col.b = blurAt(c - off * (1.0 - disp), blur).b;\n"
        + "    }\n"
        + "    if (rimColor.a > 0.0) {\n"
        + "        // edge light (like Kyant's highlight): light is ADDED to the picture under the rim, so the\n"
        + "        // rim takes on the colour of what is behind it instead of being a flat white line.\n"
        + "        // Light comes from 45 degrees; the lit and the opposite side shine, the others less.\n"
        + "        float e = clamp(1.0 + d / max(rimWidth, 0.5), 0.0, 1.0);\n"
        + "        e = e * e;\n"
        + "        float f = abs(dot(n, vec2(-0.7071, -0.7071)));\n"
        + "        float a = e * (0.35 + 0.65 * f) * rimColor.a;\n"
        + "        // a little more colour right at the rim, then the light on top\n"
        + "        float lum = dot(col.rgb, vec3(0.213, 0.715, 0.072));\n"
        + "        col.rgb = mix(vec3(lum), col.rgb, 1.0 + 0.6 * e * rimColor.a);\n"
        + "        col.rgb = clamp(col.rgb + rimColor.rgb * a, 0.0, 1.0);\n"
        + "    }\n"
        + "    if (cv > 0.0) {\n"
        + "        // fény balról fölülről: a bal felső belső peremen csillanás, a jobb alsón enyhe árnyék\n"
        + "        float facing = dot(n, vec2(-0.55, -0.835));\n"
        + "        float lit = max(facing, 0.0);\n"
        + "        float away = max(-facing, 0.0);\n"
        + "        float u2 = u * u;\n"
        + "        float edge6 = u2 * u2 * u2;\n"
        + "        // lágy fénycsík a megvilágított belső peremen\n"
        + "        float spec = edge6 * lit * lit * 0.42;\n"
        + "        // halvány fényfolt a felület felső részén (a \"kupola\" teteje veri vissza a fényt)\n"
        + "        float yN = clamp((c.y - rect.y) / max(rect.w - rect.y, 1.0), 0.0, 1.0);\n"
        + "        float sheen = (1.0 - smoothstep(0.0, 0.55, yN)) * (1.0 - u) * 0.07;\n"
        + "        // belső árnyék a jobb alsó perem felé (az üveg vastagsága)\n"
        + "        float shade = u2 * u * away * 0.16;\n"
        + "        col.rgb = col.rgb * (1.0 - shade * cv);\n"
        + "        col.rgb = col.rgb + (vec3(1.0) - col.rgb) * ((spec + sheen) * cv);\n"
        + "        // vékony, fényes perem (a szemközti, jobb alsó oldalon is átüt a fény)\n"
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
        + "// everything except the two press capsules (they fade in over this, not over the bare content)\n"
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
        + "            // átúszó: az állapotsor felső részén teljes erővel, onnan lefelé egyenletesen,\n"
        + "            // fokozatosan gyengül; a teljes szélességben\n"
        + "            // lefelé lágyan, folyamatosan halványul (az eddigi kiterjedésen belül marad)\n"
        + "            if (topMode > 1.5) {\n"
        + "                w = 1.0 - smoothstep(topH, topH + topExt, c.y);\n"
        + "            } else {\n"
        + "                float t = clamp(c.y / max(topH + topExt, 1.0), 0.0, 1.0);\n"
        + "                w = 1.0 - smoothstep(0.2, 1.0, t);\n"
        + "            }\n"
        + "        }\n"
        + "        vec4 col = blurAt(s, topBlur * w);\n"
        + "        if (topMode > 0.5) {\n"
        + "            // az elmosott és az éles kép között átúsztatunk, így nincs látható határ\n"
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
        + "    // the press capsules come first and hand over smoothly to the surface underneath\n"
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
        + "}\n"
        + "\n";
}
