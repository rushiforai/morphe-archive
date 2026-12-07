// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/glass/LiquidGlassControls.java
// Java / Android API 33+ AGSL / Lens refraction & chromatic dispersion shader for Liquid Glass tab bar
// Derived from 2kshoka/morphe-patches (GPL-3.0), upgraded with live Zaxor SoundCloud Settings tuning.

package app.zaxor.extension.soundcloud.glass;

import app.zaxor.extension.soundcloud.SoundCloudSettings;

final class LiquidGlassControls {
    private LiquidGlassControls() {
    }

    static boolean isEnabled() {
        return SoundCloudSettings.isActive("liquid_glass_tab_bar");
    }

    static float transparencyPct() {
        return SoundCloudSettings.getGlassTransparency();
    }

    static float blurDp() {
        return SoundCloudSettings.getGlassBlurDp();
    }

    static float refractionDp() {
        return SoundCloudSettings.getGlassRefractionDp();
    }

    static float dispersion() {
        return SoundCloudSettings.getGlassDispersion();
    }

    static final String PILL_REFRACTION_DISPERSION_SHADER =
            "uniform shader content;\n" +
            "uniform float2 size;\n" +
            "uniform float2 offset;\n" +
            "uniform float4 cornerRadii;\n" +
            "uniform float refractionHeight;\n" +
            "uniform float refractionAmount;\n" +
            "uniform float depthEffect;\n" +
            "uniform float chromaticAberration;\n" +
            "float radiusAt(float2 coord, float4 radii) {\n" +
            "    if (coord.x >= 0.0) { return coord.y <= 0.0 ? radii.y : radii.z; }\n" +
            "    else { return coord.y <= 0.0 ? radii.x : radii.w; }\n" +
            "}\n" +
            "float sdRoundedRect(float2 coord, float2 halfSize, float radius) {\n" +
            "    float2 q = abs(coord) - (halfSize - float2(radius));\n" +
            "    return length(max(q, 0.0)) - radius + min(max(q.x, q.y), 0.0);\n" +
            "}\n" +
            "float2 gradSdRoundedRect(float2 coord, float2 halfSize, float radius) {\n" +
            "    float2 q = abs(coord) - (halfSize - float2(radius));\n" +
            "    if (q.x >= 0.0 || q.y >= 0.0) return sign(coord) * normalize(max(q, 0.0));\n" +
            "    float gx = step(q.y, q.x);\n" +
            "    return sign(coord) * float2(gx, 1.0 - gx);\n" +
            "}\n" +
            "float circleMap(float x) { return 1.0 - sqrt(max(0.0, 1.0 - x * x)); }\n" +
            "half4 sampleClamped(float2 p, float2 minB, float2 maxB) {\n" +
            "    return content.eval(clamp(p, minB, maxB));\n" +
            "}\n" +
            "half4 main(float2 coord) {\n" +
            "    float2 halfSize = size * 0.5;\n" +
            "    float2 minB = -offset + float2(1.0);\n" +
            "    float2 maxB = -offset + size - float2(1.0);\n" +
            "    float2 c = (coord + offset) - halfSize;\n" +
            "    float r = radiusAt(c, cornerRadii);\n" +
            "    float sd = sdRoundedRect(c, halfSize, r);\n" +
            "    if (-sd >= refractionHeight || refractionHeight <= 0.5) return sampleClamped(coord, minB, maxB);\n" +
            "    sd = min(sd, 0.0);\n" +
            "    float d = circleMap(1.0 - -sd / max(refractionHeight, 0.001)) * refractionAmount;\n" +
            "    float gr = min(r * 1.5, min(halfSize.x, halfSize.y));\n" +
            "    float2 grad = normalize(gradSdRoundedRect(c, halfSize, gr) + depthEffect * normalize(c + float2(0.0001)));\n" +
            "    float2 rc = coord + d * grad;\n" +
            "    if (chromaticAberration > 0.01) {\n" +
            "        float di = chromaticAberration * ((c.x * c.y) / max(halfSize.x * halfSize.y, 1.0));\n" +
            "        float2 dc = d * grad * di;\n" +
            "        half4 col = half4(0.0);\n" +
            "        half4 red = sampleClamped(rc + dc, minB, maxB);          col.r += red.r / 3.5; col.a += red.a / 7.0;\n" +
            "        half4 org = sampleClamped(rc + dc * 0.6667, minB, maxB); col.r += org.r / 3.5; col.g += org.g / 7.0; col.a += org.a / 7.0;\n" +
            "        half4 yel = sampleClamped(rc + dc * 0.3333, minB, maxB); col.r += yel.r / 3.5; col.g += yel.g / 3.5; col.a += yel.a / 7.0;\n" +
            "        half4 grn = sampleClamped(rc, minB, maxB);               col.g += grn.g / 3.5; col.a += grn.a / 7.0;\n" +
            "        half4 cyn = sampleClamped(rc - dc * 0.3333, minB, maxB); col.g += cyn.g / 3.5; col.b += cyn.b / 3.0; col.a += cyn.a / 7.0;\n" +
            "        half4 blu = sampleClamped(rc - dc * 0.6667, minB, maxB); col.b += blu.b / 3.0; col.a += blu.a / 7.0;\n" +
            "        half4 pur = sampleClamped(rc - dc, minB, maxB);          col.r += pur.r / 7.0; col.b += pur.b / 3.0; col.a += pur.a / 7.0;\n" +
            "        return col;\n" +
            "    }\n" +
            "    return sampleClamped(rc, minB, maxB);\n" +
            "}\n";
}
