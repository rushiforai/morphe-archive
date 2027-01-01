/*
 * Derived from Liquid-Glass-Android (https://github.com/QWEA0/Liquid-Glass-Android): ported from
 * Kotlin to Java and reduced to the GPU path for the Zalo liquid glass navigation bar.
 *
 * MIT License
 *
 * Copyright (c) 2025-2026 pandadog
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package app.template.extension.zalo.navigation.liquidglass;

import android.annotation.TargetApi;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;

import java.util.Arrays;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * API 33+ single-pass lens renderer: one AGSL {@link RuntimeShader} computes a rounded-rectangle
 * SDF, a bevel thickness profile, screen-space normals, refraction along the normal, per-channel
 * dispersion, the rim highlight, tint and saturation. Pipeline: backdrop recording (with an
 * outset margin) then RenderEffect blur then this shader. Shape coverage comes from the SDF, so no
 * canvas clip is needed.
 *
 * <p>Dropped from the original: the outward-refraction compositing layer (inward refraction only) and
 * the per-corner flat-edge extension is fixed to its "off" value. Added to the shader: a taper of the
 * blend across x (the neck of the floating composer's reply card), a highlight band and a hairline along
 * the shapes. Without a second shape, band or hairline it draws as the original.
 */
@TargetApi(Build.VERSION_CODES.TIRAMISU)
final class GlassLensRenderer {
    private static final String LENS_AGSL = ""
        + "uniform shader content;\n"
        + "uniform float  margin;\n"
        + "uniform float2 viewSize;\n"
        + "uniform float4 shape1;\n"
        + "uniform float4 radii1;\n"
        + "uniform float4 shape1L;\n"
        + "uniform float  rimSoft;\n"
        + "uniform float4 shape2;\n"
        + "uniform float  radius2;\n"
        + "uniform float  blendK;\n"
        + "uniform float3 neck;\n"
        + "uniform float4 sweepLine;\n"
        + "uniform float2 sweepClip;\n"
        + "uniform float2 sweepAmp;\n"
        + "uniform float4 edgeColor;\n"
        + "uniform float  bevel;\n"
        + "uniform float  refractPx;\n"
        + "uniform float  falloff;\n"
        + "uniform float  refractDir;\n"
        + "uniform float2 sampleLo;\n"
        + "uniform float2 sampleHi;\n"
        + "uniform float  dispersion;\n"
        + "uniform float2 lightDir;\n"
        + "uniform float  specStrength;\n"
        + "uniform float  rimBandMax;\n"
        + "uniform float4 tintColor;\n"
        + "uniform float  adaptiveTint;\n"
        + "uniform float4 glassTint;\n"
        + "uniform float  dimAmount;\n"
        + "uniform float  satFactor;\n"
        + "uniform float  press;\n"
        + "uniform float2 touchPos;\n"
        + "uniform float  touchAmp;\n"
        + "float sdRoundedBox(float2 p, float2 b, float r) {\n"
        + "    float2 q = abs(p) - b + r;\n"
        + "    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;\n"
        + "}\n"
        + "float sdRoundedBox4(float2 p, float2 b, float4 r) {\n"
        + "    float rx = (p.x > 0.0) ? ((p.y > 0.0) ? r.z : r.y) : ((p.y > 0.0) ? r.w : r.x);\n"
        + "    float2 q = abs(p) - b + rx;\n"
        + "    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - rx;\n"
        + "}\n"
        + "float sminPoly(float a, float b, float k) {\n"
        + "    float h = clamp(0.5 + 0.5 * (b - a) / k, 0.0, 1.0);\n"
        + "    return mix(b, a, h) - k * h * (1.0 - h);\n"
        + "}\n"
        + "float lensSDF(float2 p) {\n"
        + "    float d = sdRoundedBox4(p - shape1L.xy, shape1L.zw, radii1);\n"
        + "    if (shape2.z > 0.5) {\n"
        + "        float d2 = sdRoundedBox(p - shape2.xy, shape2.zw, radius2);\n"
        + "        float u = (p.x - neck.x) / max(neck.y, 1.0);\n"
        + "        float k = blendK * (1.0 - neck.z * min(1.0, u * u));\n"
        + "        if (k > 0.5) {\n"
        + "            d = sminPoly(d, d2, k);\n"
        + "        } else {\n"
        + "            d = min(d, d2);\n"
        + "        }\n"
        + "    }\n"
        + "    return d;\n"
        + "}\n"
        + "half4 main(float2 coord) {\n"
        + "    float2 p = coord - float2(margin, margin);\n"
        + "    if (p.x < 0.0 || p.y < 0.0 || p.x > viewSize.x || p.y > viewSize.y) {\n"
        + "        return half4(0.0);\n"
        + "    }\n"
        + "    float d = lensSDF(p);\n"
        + "    float cov = clamp(0.5 - d / 1.5, 0.0, 1.0);\n"
        + "    if (cov <= 0.004) {\n"
        + "        return half4(0.0);\n"
        + "    }\n"
        + "    float2 n = float2(\n"
        + "        lensSDF(p + float2(1.0, 0.0)) - lensSDF(p - float2(1.0, 0.0)),\n"
        + "        lensSDF(p + float2(0.0, 1.0)) - lensSDF(p - float2(0.0, 1.0))\n"
        + "    );\n"
        + "    float nLen = length(n);\n"
        + "    if (nLen > 0.0001) {\n"
        + "        n = n / nLen;\n"
        + "    } else {\n"
        + "        n = float2(0.0, -1.0);\n"
        + "    }\n"
        + "    float t = clamp(-d / max(bevel, 1.0), 0.0, 1.0);\n"
        + "    float edge = 1.0 - t;\n"
        + "    float slope;\n"
        + "    if (falloff > 0.001) {\n"
        + "        float gB = pow(5.0, -falloff);\n"
        + "        slope = (pow(1.0 + 4.0 * t, -falloff) - gB) / (1.0 - gB);\n"
        + "    } else {\n"
        + "        slope = edge * edge;\n"
        + "    }\n"
        + "    float refr = refractPx * (1.0 + 0.6 * press);\n"
        + "    float2 offset = n * (refractDir * slope * refr);\n"
        + "    if (touchAmp > 0.001) {\n"
        + "        float2 tp = p - touchPos;\n"
        + "        float tr = length(tp);\n"
        + "        float sigma = max(max(shape1.z, shape1.w), 1.0);\n"
        + "        float bump = touchAmp * exp(-(tr * tr) / (sigma * sigma * 0.30));\n"
        + "        if (tr > 1.0) {\n"
        + "            offset -= (tp / tr) * (bump * refr * 0.5);\n"
        + "        }\n"
        + "    }\n"
        + "    float2 cR = coord + offset * (1.0 - dispersion * slope);\n"
        + "    float2 cG = coord + offset;\n"
        + "    float2 cB = coord + offset * (1.0 + dispersion * slope);\n"
        + "    float2 lo = sampleLo;\n"
        + "    float2 hi = sampleHi;\n"
        + "    cR = clamp(cR, lo, hi);\n"
        + "    cG = clamp(cG, lo, hi);\n"
        + "    cB = clamp(cB, lo, hi);\n"
        + "    float3 col;\n"
        + "    if (rimSoft > 0.01 && slope > 0.001) {\n"
        + "        float2 sm = n * (rimSoft * slope);\n"
        + "        float2 cR1 = clamp(cR - sm, lo, hi);\n"
        + "        float2 cR2 = clamp(cR + sm, lo, hi);\n"
        + "        float2 cG1 = clamp(cG - sm, lo, hi);\n"
        + "        float2 cG2 = clamp(cG + sm, lo, hi);\n"
        + "        float2 cB1 = clamp(cB - sm, lo, hi);\n"
        + "        float2 cB2 = clamp(cB + sm, lo, hi);\n"
        + "        col = float3(\n"
        + "            (content.eval(cR).r + content.eval(cR1).r + content.eval(cR2).r) / 3.0,\n"
        + "            (content.eval(cG).g + content.eval(cG1).g + content.eval(cG2).g) / 3.0,\n"
        + "            (content.eval(cB).b + content.eval(cB1).b + content.eval(cB2).b) / 3.0\n"
        + "        );\n"
        + "    } else {\n"
        + "        col = float3(\n"
        + "            content.eval(cR).r,\n"
        + "            content.eval(cG).g,\n"
        + "            content.eval(cB).b\n"
        + "        );\n"
        + "    }\n"
        + "    float lum = dot(col, float3(0.2126, 0.7152, 0.0722));\n"
        + "    if (satFactor <= 1.0) {\n"
        + "        col = mix(float3(lum), col, satFactor);\n"
        + "    } else {\n"
        + "        float satNow = max(col.r, max(col.g, col.b)) - min(col.r, min(col.g, col.b));\n"
        + "        float room = 1.0 - smoothstep(0.2, 0.85, satNow);\n"
        + "        float hl = 1.0 - smoothstep(0.75, 0.98, lum);\n"
        + "        float amount = 1.0 + (satFactor - 1.0) * mix(0.3, 1.0, room * hl);\n"
        + "        col = clamp(mix(float3(lum), col, amount), float3(0.0), float3(1.0));\n"
        + "    }\n"
        + "    if (adaptiveTint > 0.5) {\n"
        + "        float lumT = dot(col, float3(0.2126, 0.7152, 0.0722));\n"
        + "        float e = smoothstep(0.35, 0.75, lumT);\n"
        + "        col = mix(col, float3(1.0 - e), 0.14 + 0.08 * e);\n"
        + "    } else {\n"
        + "        col = mix(col, tintColor.rgb, tintColor.a);\n"
        + "    }\n"
        + "    col = col * (1.0 - dimAmount);\n"
        + "    if (glassTint.a > 0.002) {\n"
        + "        float lumTint = dot(col, float3(0.2126, 0.7152, 0.0722));\n"
        + "        float3 absorbed = col * mix(float3(1.0), glassTint.rgb, 0.85);\n"
        + "        float3 scattered = glassTint.rgb * (0.38 * (1.0 - lumTint));\n"
        + "        col = mix(col, clamp(absorbed + scattered, float3(0.0), float3(1.0)), glassTint.a);\n"
        + "    }\n"
        + "    float facing = dot(n, -lightDir);\n"
        + "    float lobeF = pow(max(facing, 0.0), 4.5);\n"
        + "    float lobeB = pow(max(-facing, 0.0), 4.5);\n"
        + "    float bandW = clamp(bevel * 0.3, 2.0, rimBandMax);\n"
        + "    float glowIn = clamp((-d - 1.0) / 2.0, 0.0, 1.0);\n"
        + "    float glow = glowIn * pow(clamp(1.0 - (-d - 3.0) / bandW, 0.0, 1.0), 1.5) * cov;\n"
        + "    float hair = clamp(1.0 - abs(d + 1.0) / 2.0, 0.0, 1.0) * cov;\n"
        + "    float spec = (hair * 0.70 * (lobeF + lobeB) + glow * 0.10 * lobeF)\n"
        + "                 * specStrength * (1.0 - 0.35 * press);\n"
        + "    col += float3(spec);\n"
        + "    if (sweepAmp.x + sweepAmp.y > 0.001 && p.y > sweepClip.x && p.y < sweepClip.y) {\n"
        + "        float2 ab = sweepLine.zw - sweepLine.xy;\n"
        + "        float along = dot(p - sweepLine.xy, ab) / max(dot(ab, ab), 1.0);\n"
        + "        float band = clamp(1.0 - abs(2.0 * along - 1.0), 0.0, 1.0);\n"
        + "        col = mix(col, float3(1.0), band * clamp(sweepAmp.x + sweepAmp.y * hair, 0.0, 1.0));\n"
        + "    }\n"
        + "    col = mix(col, edgeColor.rgb, edgeColor.a * clamp(1.0 - abs(d + 1.0), 0.0, 1.0));\n"
        + "    col = clamp(col, float3(0.0), float3(1.0));\n"
        + "    return half4(half3(col * cov), half(cov));\n"
        + "}\n";

    /** Lens parameters for one frame; the effect is only rebuilt when they change. */
    static final class LensParams {
        float blurRadius;
        float shapeCX, shapeCY, shapeHW, shapeHH;
        float radiusTL, radiusTR, radiusBR, radiusBL;
        float bevel, refract, falloff, rimBandMax, dispersion;
        float lightX, lightY, spec;
        /** Straight-alpha ARGB mixed over the refracted backdrop. */
        int tint;
        float saturation;
        float press, touchX, touchY, touchAmp;
        /** A second shape, melted into the first where they are closer than {@code blend}; none while its width is 0. */
        float secondCX, secondCY, secondHW, secondHH, secondRadius;
        float blend, neckX, neckHalfWidth, neckTaper;
        /** The highlight band: its two ends, the rows it may light, and how strongly it fills and edges. */
        float sweepAX, sweepAY, sweepBX, sweepBY, sweepTop, sweepBottom, sweepFill, sweepEdge;
        /** Straight-alpha ARGB hairline that follows the shapes; 0 for none. */
        int edge;

        private float[] values() {
            return new float[] {
                blurRadius, shapeCX, shapeCY, shapeHW, shapeHH, radiusTL, radiusTR, radiusBR, radiusBL,
                bevel, refract, falloff, rimBandMax, dispersion, lightX, lightY, spec,
                Float.intBitsToFloat(tint), saturation, press, touchX, touchY, touchAmp,
                secondCX, secondCY, secondHW, secondHH, secondRadius, blend, neckX, neckHalfWidth, neckTaper,
                sweepAX, sweepAY, sweepBX, sweepBY, sweepTop, sweepBottom, sweepFill, sweepEdge,
                Float.intBitsToFloat(edge),
            };
        }
    }

    private final RenderNode renderNode = new RenderNode("LiquidGlassLens");
    private final BackdropCapture backdropCapture = new BackdropCapture();
    private final int[] location = new int[2];
    private final int[] parentLocation = new int[2];

    private RuntimeShader shader;
    private boolean shaderBroken;
    private float[] lastValues;
    private int lastWidth;
    private int lastHeight;
    private int lastMargin = -1;

    /** False once the AGSL failed to compile or build (driver issue); the caller then falls back for good. */
    boolean isAvailable() {
        return !shaderBroken;
    }

    /**
     * Draws the lens glass. {@code margin} is the outset (px) recorded around the glass so the
     * blur samples real content at the edges. Returns false when the caller should fall back.
     */
    boolean draw(Canvas canvas, LiquidGlassView glass, LensParams params, int margin) {
        if (shaderBroken || !canvas.isHardwareAccelerated()) return false;
        View source = glass.backdropView();
        int width = glass.getWidth();
        int height = glass.getHeight();
        if (source == null || width <= 0 || height <= 0) return false;

        RuntimeShader runtimeShader = shader;
        if (runtimeShader == null) {
            try {
                runtimeShader = new RuntimeShader(LENS_AGSL);
                shader = runtimeShader;
            } catch (RuntimeException failure) {
                shaderBroken = true;
                NezumiLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, "GlassLensRenderer",
                    "lens shader compile failed, using blur only", failure);
                return false;
            }
        }

        glass.getLocationOnScreen(location);
        source.getLocationOnScreen(parentLocation);
        float offsetX = location[0] - parentLocation[0];
        float offsetY = location[1] - parentLocation[1];
        int recordWidth = width + 2 * margin;
        int recordHeight = height + 2 * margin;

        float[] values = params.values();
        if (!Arrays.equals(values, lastValues) || width != lastWidth || height != lastHeight || margin != lastMargin) {
            try {
                renderNode.setRenderEffect(buildEffect(runtimeShader, params, margin, width, height));
            } catch (RuntimeException failure) {
                shaderBroken = true;
                NezumiLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, "GlassLensRenderer",
                    "lens effect build failed, using blur only", failure);
                return false;
            }
            lastValues = values;
            lastWidth = width;
            lastHeight = height;
            lastMargin = margin;
        }

        // The recording is outset by margin on every side so the blur reads real content, not
        // transparent black, at the glass edges.
        renderNode.setPosition(-margin, -margin, width + margin, height + margin);
        Canvas recording = renderNode.beginRecording(recordWidth, recordHeight);
        try {
            if (glass.backdropBaseColor() != 0) recording.drawColor(glass.backdropBaseColor());
            recording.translate(margin - offsetX, margin - offsetY);
            glass.drawBackdropUnderlay(recording);
            glass.setCapturingBackdrop(true);
            try {
                backdropCapture.draw(recording, source, glass);
            } finally {
                glass.setCapturingBackdrop(false);
            }
        } finally {
            renderNode.endRecording();
        }
        canvas.drawRenderNode(renderNode);
        return true;
    }

    /** Blur (inner) then the lens shader (outer). */
    private static RenderEffect buildEffect(RuntimeShader sh, LensParams p, int margin, int width, int height) {
        sh.setFloatUniform("margin", margin);
        sh.setFloatUniform("viewSize", width, height);
        sh.setFloatUniform("shape1", p.shapeCX, p.shapeCY, p.shapeHW, p.shapeHH);
        sh.setFloatUniform("radii1", p.radiusTL, p.radiusTR, p.radiusBR, p.radiusBL);
        // No flat edges: the lens shape is the real shape.
        sh.setFloatUniform("shape1L", p.shapeCX, p.shapeCY, p.shapeHW, p.shapeHH);
        sh.setFloatUniform("rimSoft", 0f);
        // All zero without a second shape, sweep or edge.
        sh.setFloatUniform("shape2", p.secondCX, p.secondCY, p.secondHW, p.secondHH);
        sh.setFloatUniform("radius2", p.secondRadius);
        sh.setFloatUniform("blendK", p.blend);
        sh.setFloatUniform("neck", p.neckX, p.neckHalfWidth, p.neckTaper);
        sh.setFloatUniform("sweepLine", p.sweepAX, p.sweepAY, p.sweepBX, p.sweepBY);
        sh.setFloatUniform("sweepClip", p.sweepTop, p.sweepBottom);
        sh.setFloatUniform("sweepAmp", p.sweepFill, p.sweepEdge);
        sh.setFloatUniform("edgeColor", Color.red(p.edge) / 255f, Color.green(p.edge) / 255f,
            Color.blue(p.edge) / 255f, Color.alpha(p.edge) / 255f);
        sh.setFloatUniform("bevel", p.bevel);
        sh.setFloatUniform("refractPx", p.refract);
        sh.setFloatUniform("falloff", p.falloff);
        // Inward sampling (the original default); the sample bounds are the view rectangle.
        sh.setFloatUniform("refractDir", -1f);
        sh.setFloatUniform("sampleLo", margin + 1f, margin + 1f);
        sh.setFloatUniform("sampleHi", margin + width - 1f, margin + height - 1f);
        sh.setFloatUniform("dispersion", p.dispersion);
        sh.setFloatUniform("lightDir", p.lightX, p.lightY);
        sh.setFloatUniform("specStrength", p.spec);
        sh.setFloatUniform("rimBandMax", p.rimBandMax);
        sh.setFloatUniform("tintColor", Color.red(p.tint) / 255f, Color.green(p.tint) / 255f,
            Color.blue(p.tint) / 255f, Color.alpha(p.tint) / 255f);
        sh.setFloatUniform("adaptiveTint", 0f);
        sh.setFloatUniform("glassTint", 0f, 0f, 0f, 0f);
        sh.setFloatUniform("dimAmount", 0f);
        sh.setFloatUniform("satFactor", p.saturation / 100f);
        sh.setFloatUniform("press", p.press);
        sh.setFloatUniform("touchPos", p.touchX, p.touchY);
        sh.setFloatUniform("touchAmp", p.touchAmp);

        RenderEffect lens = RenderEffect.createRuntimeShaderEffect(sh, "content");
        if (p.blurRadius > 0.01f) {
            return RenderEffect.createChainEffect(lens,
                RenderEffect.createBlurEffect(p.blurRadius, p.blurRadius, Shader.TileMode.CLAMP));
        }
        return lens;
    }

    void release() {
        renderNode.discardDisplayList();
        shader = null;
        lastValues = null;
    }
}
