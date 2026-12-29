package app.morphe.extension.swiftkey.mods.visual;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.os.Build;
import android.util.Log;

/**
 * AGSL RuntimeShader renderer for Liquid Glass v2 keycaps (Android 13+).
 * Renders a translucent rounded-rect glass capsule with directional SDF rim-light,
 * tilt-responsive specular glare, subtle chromatic dispersion, and optional colored
 * glass tint on key press so under-key Keys Cafe glows shine vividly through neighboring keys.
 */
final class LiquidGlassShader {
    private static final String TAG = "LiquidGlassShader";
    private static volatile boolean shaderBroken = false;
    private static RuntimeShader capShader;
    private static final Paint shaderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private static final String CAP_AGSL = ""
            + "uniform float2 origin;\n"
            + "uniform float2 size;\n"
            + "uniform float radius;\n"
            + "uniform float2 light;\n"
            + "uniform float dp;\n"
            + "uniform float tintK;\n"
            + "uniform float edgeK;\n"
            + "uniform float dispK;\n"
            + "uniform float thicknessK;\n"
            + "uniform float depthK;\n"
            + "uniform float backdropK;\n"
            + "uniform float press;\n"
            + "uniform float3 pressColor;\n"
            + "uniform float uDark;\n"
            + "float sdRound(float2 p, float2 b, float r) {\n"
            + "  float2 q = abs(p) - b + r;\n"
            + "  return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;\n"
            + "}\n"
            + "half4 main(float2 fragCoord) {\n"
            + "  float2 xy = fragCoord - origin;\n"
            + "  float2 c = size * 0.5;\n"
            + "  float d = sdRound(xy - c, c, radius);\n"
            + "  float aa = 1.0 - smoothstep(-0.75, 0.75, d);\n"
            + "  if (aa <= 0.0) return half4(0.0);\n"
            + "  float e = 0.5;\n"
            + "  float2 g = float2(\n"
            + "    sdRound(xy + float2(e, 0.0) - c, c, radius) - sdRound(xy - float2(e, 0.0) - c, c, radius),\n"
            + "    sdRound(xy + float2(0.0, e) - c, c, radius) - sdRound(xy - float2(0.0, e) - c, c, radius));\n"
            + "  float2 n = normalize(g + 1e-5);\n"
            + "  float v = clamp(xy.y / max(1.0, size.y), 0.0, 1.0);\n"
            + "  float depth = max(-d, 0.0);\n"
            + "  float tk = max(0.25, thicknessK);\n"
            + "  float2 ld = -normalize(light + 1e-5);\n"
            + "  float cs = dot(n, ld);\n"
            + "  float facing = max(cs, 0.0);\n"
            // Translucent frosted glass body: dark-blue on dark themes, crystal-white on light themes.
            + "  float baseA;\n"
            + "  float3 baseRgb;\n"
            + "  if (uDark > 0.5) {\n"
            + "    baseA = clamp(mix(0.26, 0.17, v) * max(0.55, tintK) + 0.10 * backdropK, 0.08, 0.42);\n"
            + "    baseRgb = mix(float3(0.10, 0.14, 0.22), float3(0.05, 0.07, 0.12), v);\n"
            + "  } else {\n"
            + "    baseA = clamp(mix(0.46, 0.36, v) * max(0.65, tintK) + 0.08 * backdropK, 0.28, 0.56);\n"
            + "    baseRgb = mix(float3(0.97, 0.985, 1.0), float3(0.92, 0.95, 0.99), v);\n"
            + "  }\n"
            + "  baseRgb = mix(baseRgb, pressColor, clamp(press * 0.62, 0.0, 0.62));\n"
            + "  baseA = clamp(baseA + press * 0.24, 0.08, 0.68);\n"
            // Crisp SDF Fresnel rim-light + directional specular glare along capsule edge.
            + "  float fres = pow(1.0 - clamp(depth / (1.35 * dp * tk), 0.0, 1.0), 3.0);\n"
            + "  float rimLit = fres * (0.28 + 0.54 * facing) * edgeK;\n"
            + "  float lobe = pow(cs * cs, 1.35);\n"
            + "  float side = mix(0.28, 1.0, smoothstep(-0.15, 0.15, cs));\n"
            + "  float glareGeo = pow(1.0 - clamp(depth / (3.0 * dp * tk), 0.0, 1.0), 2.2);\n"
            + "  float glare = lobe * side * glareGeo * 0.68 * edgeK;\n"
            + "  float bevel = smoothstep(0.0, 1.0, 1.0 - clamp(depth / (5.5 * dp * tk), 0.0, 1.0)) * facing * 0.12 * edgeK;\n"
            // Subtle bottom inner depth lip.
            + "  float bandIn = smoothstep(0.6 * dp, 1.4 * dp, depth);\n"
            + "  float bandOut = 1.0 - smoothstep(2.2 * dp, 4.2 * dp, depth);\n"
            + "  float band = bandIn * bandOut * 0.16 * (1.0 - 0.6 * facing) * max(0.0, depthK);\n"
            // Chromatic fringe when dispersion > 0.
            + "  float ang = atan(n.y, n.x);\n"
            + "  float3 spectrum = 0.5 + 0.5 * cos(ang * 2.0 + float3(0.0, 2.094, 4.188));\n"
            + "  float fringe = fres * facing * 0.18 * dispK;\n"
            // Compose translucent body with additive specular edge.
            + "  float spec = clamp(rimLit + glare + bevel, 0.0, 1.0);\n"
            + "  float3 baseSpecCol = (uDark > 0.5) ? float3(1.0) : mix(float3(0.76, 0.81, 0.88), float3(1.0), facing);\n"
            + "  float3 specCol = mix(baseSpecCol, pressColor * 1.25 + 0.25, clamp(press * 0.55, 0.0, 0.55));\n"
            + "  float specWeight = (uDark > 0.5) ? spec : (spec * 0.72);\n"
            + "  float3 rgb = baseRgb * baseA + specCol * specWeight + (spectrum - 0.5) * fringe;\n"
            + "  float a = clamp(baseA + specWeight * (1.0 - baseA) + fringe * 0.45 + band * (1.0 - baseA), 0.0, 1.0);\n"
            + "  rgb = clamp(rgb, float3(0.0), float3(a));\n"
            + "  return half4(half3(rgb) * half(aa), half(a * aa));\n"
            + "}\n";

    private LiquidGlassShader() {}

    static boolean drawCapsule(
            Canvas canvas,
            RectF key,
            float radius,
            float dp,
            float tiltX,
            float tiltY,
            float tint,
            float edge,
            float disp,
            float thick,
            float depth,
            float backdrop,
            float press,
            int pressColor
    ) {
        return drawCapsule(canvas, key, radius, dp, tiltX, tiltY,
                tint, edge, disp, thick, depth, backdrop, press, pressColor, true);
    }

    static boolean drawCapsule(
            Canvas canvas,
            RectF key,
            float radius,
            float dp,
            float tiltX,
            float tiltY,
            float tint,
            float edge,
            float disp,
            float thick,
            float depth,
            float backdrop,
            float press,
            int pressColor,
            boolean darkTheme
    ) {
        if (Build.VERSION.SDK_INT < 33 || shaderBroken || !canvas.isHardwareAccelerated()) return false;
        try {
            if (capShader == null) {
                capShader = new RuntimeShader(CAP_AGSL);
            }
            float w = key.width();
            float h = key.height();
            float clampedR = Math.min(radius, Math.min(w, h) * 0.48f);
            float lx = 0.35f + 0.45f * tiltX;
            float ly = 0.94f + 0.35f * tiltY;
            float pr = ((pressColor >>> 16) & 0xFF) / 255f;
            float pg = ((pressColor >>> 8) & 0xFF) / 255f;
            float pb = (pressColor & 0xFF) / 255f;

            capShader.setFloatUniform("origin", key.left, key.top);
            capShader.setFloatUniform("size", w, h);
            capShader.setFloatUniform("radius", clampedR);
            capShader.setFloatUniform("light", lx, ly);
            capShader.setFloatUniform("dp", Math.max(0.5f, dp));
            capShader.setFloatUniform("tintK", tint);
            capShader.setFloatUniform("edgeK", edge);
            capShader.setFloatUniform("dispK", disp);
            capShader.setFloatUniform("thicknessK", thick);
            capShader.setFloatUniform("depthK", depth);
            capShader.setFloatUniform("backdropK", backdrop);
            capShader.setFloatUniform("press", Math.max(0f, Math.min(1f, press)));
            capShader.setFloatUniform("pressColor", pr, pg, pb);
            capShader.setFloatUniform("uDark", darkTheme ? 1.0f : 0.0f);

            shaderPaint.setShader(capShader);
            canvas.drawRect(key, shaderPaint);
            shaderPaint.setShader(null);
            return true;
        } catch (Throwable t) {
            shaderBroken = true;
            shaderPaint.setShader(null);
            Log.e(TAG, "AGSL Liquid Glass shader failed; falling back to Canvas", t);
            return false;
        }
    }
}
