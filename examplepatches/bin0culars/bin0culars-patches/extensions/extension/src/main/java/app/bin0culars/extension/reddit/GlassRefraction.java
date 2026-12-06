package app.bin0culars.extension.reddit;

import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.os.Build;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.util.WeakHashMap;

final class GlassRefraction {

    private static final float MAX_SHIFT_DP = 12f;
    private static final float BAND_DP = 20f;

    private static final String AGSL =
            "uniform shader content;\n"
            + "uniform float2 origin;\n"
            + "uniform float2 size;\n"
            + "uniform float radius;\n"
            + "uniform float shift;\n"
            + "uniform float band;\n"
            + "float sdRoundRect(float2 p, float2 halfSize, float r) {\n"
            + "    float2 q = abs(p) - halfSize + float2(r);\n"
            + "    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;\n"
            + "}\n"
            + "half4 main(float2 coord) {\n"
            + "    float2 halfSize = size * 0.5;\n"
            + "    float2 p = coord - origin - halfSize;\n"
            + "    float d = sdRoundRect(p, halfSize, radius);\n"
            + "    if (d > 0.0 || d < -band) {\n"
            + "        return content.eval(coord);\n"
            + "    }\n"
            + "    float dx = sdRoundRect(p + float2(1.0, 0.0), halfSize, radius)\n"
            + "             - sdRoundRect(p - float2(1.0, 0.0), halfSize, radius);\n"
            + "    float dy = sdRoundRect(p + float2(0.0, 1.0), halfSize, radius)\n"
            + "             - sdRoundRect(p - float2(0.0, 1.0), halfSize, radius);\n"
            + "    float2 grad = float2(dx, dy);\n"
            + "    float len = length(grad);\n"
            + "    float2 n = len > 1e-4 ? grad / len : float2(0.0);\n"
            + "    float t = 1.0 + d / band;\n"
            + "    float bump = sin(3.14159265 * t);\n"
            + "    return content.eval(coord + n * (shift * bump));\n"
            + "}\n";

    private static final WeakHashMap<RenderNode, State> CACHE = new WeakHashMap<>();
    private static boolean shaderFailed;

    private static final class State {
        final RuntimeShader shader;
        RenderEffect inner;
        int margin;
        float w;
        float h;
        float shapeRadius;
        int shiftPx;
        RenderEffect effect;

        State(RuntimeShader shader) {
            this.shader = shader;
        }
    }

    private GlassRefraction() {}

    static int refraction() {
        try {
            return Math.max(0, Math.min(100, BinocularsMods.getInt("glass_navigation_refraction")));
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static int shiftPx() {
        if (Build.VERSION.SDK_INT < GlassBlur.MIN_SDK) {
            return 0;
        }
        int r = refraction();
        if (r <= 0) {
            return 0;
        }
        return (int) Math.ceil(r / 100f * MAX_SHIFT_DP * GlassNavPatch.getDensity());
    }

    static RenderEffect effect(
            RenderNode node,
            RenderEffect inner,
            int margin,
            float w,
            float h,
            float shapeRadius) {
        try {
            if (Build.VERSION.SDK_INT < GlassBlur.MIN_SDK
                    || shaderFailed
                    || node == null
                    || inner == null
                    || shapeRadius < 0f
                    || w <= 0f
                    || h <= 0f) {
                return inner;
            }
            int shift = shiftPx();
            if (shift <= 0) {
                return inner;
            }
            State state = getOrCreateState(node);
            if (state == null) {
                return inner;
            }
            if (state.effect != null
                    && state.inner == inner
                    && state.margin == margin
                    && state.w == w
                    && state.h == h
                    && state.shapeRadius == shapeRadius
                    && state.shiftPx == shift) {
                return state.effect;
            }
            return rebuildEffect(state, inner, margin, w, h, shapeRadius, shift);
        } catch (Throwable ignored) {
            return inner;
        }
    }

    private static State getOrCreateState(RenderNode node) {
        State state = CACHE.get(node);
        if (state != null) {
            return state;
        }
        RuntimeShader shader;
        try {
            shader = new RuntimeShader(AGSL);
        } catch (Throwable ignored) {
            // Avoid retrying AGSL compilation every frame on unsupported devices.
            shaderFailed = true;
            return null;
        }
        state = new State(shader);
        CACHE.put(node, state);
        return state;
    }

    private static RenderEffect rebuildEffect(
            State state,
            RenderEffect inner,
            int margin,
            float w,
            float h,
            float shapeRadius,
            int shift) {
        float minHalf = Math.min(w, h) * 0.5f;
        float r = Math.min(shapeRadius, minHalf);
        float band = Math.min(minHalf, BAND_DP * GlassNavPatch.getDensity());
        RuntimeShader shader = state.shader;
        shader.setFloatUniform("origin", (float) margin, (float) margin);
        shader.setFloatUniform("size", w, h);
        shader.setFloatUniform("radius", r);
        shader.setFloatUniform("shift", (float) shift);
        shader.setFloatUniform("band", band);
        RenderEffect refractionEffect = RenderEffect.createRuntimeShaderEffect(shader, "content");
        RenderEffect chained = RenderEffect.createChainEffect(refractionEffect, inner);
        state.inner = inner;
        state.margin = margin;
        state.w = w;
        state.h = h;
        state.shapeRadius = shapeRadius;
        state.shiftPx = shift;
        state.effect = chained;
        return chained;
    }
}
