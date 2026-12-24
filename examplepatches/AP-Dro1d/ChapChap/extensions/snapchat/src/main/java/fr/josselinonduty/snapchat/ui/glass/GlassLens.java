package fr.josselinonduty.snapchat.ui.glass;

import android.annotation.TargetApi;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.os.Build;

/** Surface-edge refraction lens, ported from hxreborn/morphe-patches (GPL-3.0). */
@TargetApi(Build.VERSION_CODES.TIRAMISU)
final class GlassLens {
    private static final String CONTENT = "content";
    private static final float MAX_REFRACTION_FRACTION = 0.75f;
    private static final float SURFACE_GRAIN = 0.012f;

    private static final String PROGRAM = GlassShaders.ROUNDED_RECT_FUNCTIONS +
            "uniform shader content;\n" +
            "uniform float2 size;\n" +
            "uniform float radius;\n" +
            "uniform float refractionHeight;\n" +
            "uniform float refractionAmount;\n" +
            "uniform float depth;\n" +
            "uniform float grain;\n" +
            "uniform float mask;\n" +
            "half4 main(float2 coord) {\n" +
            "    float2 halfSize = size * 0.5;\n" +
            "    float2 point = coord - halfSize;\n" +
            "    float signedDistance = sdRoundedRect(point, halfSize, radius);\n" +
            "    float inset = -min(signedDistance, 0.0);\n" +
            "    half4 color;\n" +
            "    if (refractionHeight <= 0.0 || inset >= refractionHeight) {\n" +
            "        color = content.eval(coord);\n" +
            "    } else {\n" +
            "        float rim = 1.0 - inset / refractionHeight;\n" +
            "        float bend = (1.0 - sqrt(1.0 - rim * rim)) * refractionAmount;\n" +
            "        float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));\n" +
            "        float2 outward = gradRoundedRect(point, halfSize, gradRadius);\n" +
            "        float2 leaning = outward + depth * point / max(length(point), 0.001);\n" +
            "        float2 normal = leaning / max(length(leaning), 0.001);\n" +
            "        color = content.eval(coord - bend * normal);\n" +
            "    }\n" +
            "    float noise = fract(sin(dot(coord, float2(12.9898, 78.233))) * 43758.5453) - 0.5;\n" +
            "    color.rgb += half3(noise * grain) * color.a;\n" +
            "    float coverage = mix(1.0, clamp(0.5 - signedDistance, 0.0, 1.0), mask);\n" +
            "    return color * half(coverage);\n" +
            "}\n";

    private final RuntimeShader shader;

    private GlassLens(RuntimeShader shader, float depth, float grain, float mask) {
        this.shader = shader;
        this.shader.setFloatUniform("depth", depth);
        this.shader.setFloatUniform("grain", grain);
        this.shader.setFloatUniform("mask", mask);
    }

    static GlassLens surfaceEdge() {
        return create(0f, SURFACE_GRAIN, 0f);
    }

    static GlassLens magnifier() {
        return create(1f, 0f, 1f);
    }

    private static GlassLens create(float depth, float grain, float mask) {
        RuntimeShader shader = GlassShaders.compile(PROGRAM);
        return shader != null ? new GlassLens(shader, depth, grain, mask) : null;
    }

    RenderEffect effect(float width, float height, float radius, float refractionHeight, float refractionAmount) {
        if (shader == null) return null;
        shader.setFloatUniform("size", width, height);
        shader.setFloatUniform("radius", radius);
        shader.setFloatUniform("refractionHeight",
                Math.min(refractionHeight, Math.min(width, height) / 2f * MAX_REFRACTION_FRACTION));
        shader.setFloatUniform("refractionAmount", refractionAmount);
        return RenderEffect.createRuntimeShaderEffect(shader, CONTENT);
    }
}
