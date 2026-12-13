/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.navigation.liquidglass;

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

import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraPerformanceGovernor;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;

/**
 * Clean-room API 33+ KazeXor Prismatic Glass optical renderer with Cauchy chromatic dispersion,
 * Schlick-Fresnel specular rim sheen, and {@link AuroraPerformanceGovernor} thermal tiering.
 */
@TargetApi(Build.VERSION_CODES.TIRAMISU)
final class PrismOpticsRenderer {

    private static final String TAG = "PrismOpticsRenderer";

    static final String KAZEXOR_PRISM_AGSL = ""
        + "uniform shader uBackdrop;\n"
        + "uniform float2 uViewDim;\n"
        + "uniform float  uPadPx;\n"
        + "uniform float  uCornerR;\n"
        + "uniform float  uBevelPx;\n"
        + "uniform float  uRefractPx;\n"
        + "uniform float  uFalloffPow;\n"
        + "uniform float  uCauchySplit;\n"
        + "uniform float  uRimStrength;\n"
        + "uniform float  uRimWidthMax;\n"
        + "uniform float2 uKeyLight;\n"
        + "uniform float4 uTintRgba;\n"
        + "uniform float  uVibrancy;\n"
        + "uniform float  uPressLevel;\n"
        + "uniform float2 uFingerPos;\n"
        + "uniform float  uQualityTier;\n"
        + "\n"
        + "float capsuleDistance(float2 localPt, float2 halfExtent, float r) {\n"
        + "    float2 d = abs(localPt) - (halfExtent - float2(r));\n"
        + "    return length(max(d, float2(0.0))) + min(max(d.x, d.y), 0.0) - r;\n"
        + "}\n"
        + "\n"
        + "half4 main(float2 fragCoord) {\n"
        + "    float2 pos = fragCoord - float2(uPadPx);\n"
        + "    if (pos.x < 0.0 || pos.y < 0.0 || pos.x > uViewDim.x || pos.y > uViewDim.y) {\n"
        + "        return half4(0.0);\n"
        + "    }\n"
        + "    float2 halfDim = uViewDim * 0.5;\n"
        + "    float2 centered = pos - halfDim;\n"
        + "    float r = clamp(uCornerR, 0.0, min(halfDim.x, halfDim.y));\n"
        + "    float sdf = capsuleDistance(centered, halfDim, r);\n"
        + "    float alpha = 1.0 - smoothstep(-0.75, 1.0, sdf);\n"
        + "    if (alpha <= 0.003) {\n"
        + "        return half4(0.0);\n"
        + "    }\n"
        + "\n"
        + "    float eps = 0.85;\n"
        + "    float2 grad = float2(\n"
        + "        capsuleDistance(centered + float2(eps, 0.0), halfDim, r)\n"
        + "            - capsuleDistance(centered - float2(eps, 0.0), halfDim, r),\n"
        + "        capsuleDistance(centered + float2(0.0, eps), halfDim, r)\n"
        + "            - capsuleDistance(centered - float2(0.0, eps), halfDim, r)\n"
        + "    );\n"
        + "    float gradMag = max(length(grad), 0.0001);\n"
        + "    float2 normal2d = grad / gradMag;\n"
        + "\n"
        + "    float depthNorm = clamp(-sdf / max(uBevelPx, 1.0), 0.0, 1.0);\n"
        + "    float rimWeight = 1.0 - depthNorm;\n"
        + "    float bendCurve = (rimWeight <= 0.0001)\n"
        + "        ? 0.0\n"
        + "        : ((uFalloffPow > 0.05)\n"
        + "            ? pow(rimWeight, 1.0 + uFalloffPow * 0.85)\n"
        + "            : (rimWeight * rimWeight));\n"
        + "\n"
        + "    float activeRefract = uRefractPx * (1.0 + 0.55 * uPressLevel);\n"
        + "    float2 sampleShift = -normal2d * (bendCurve * activeRefract);\n"
        + "\n"
        + "    if (uPressLevel > 0.005) {\n"
        + "        float2 toFinger = pos - uFingerPos;\n"
        + "        float dist = length(toFinger);\n"
        + "        float spread = max(min(uViewDim.x, uViewDim.y) * 0.65, 16.0);\n"
        + "        float impulse = uPressLevel * exp(-(dist * dist) / (spread * spread));\n"
        + "        if (dist > 0.75) {\n"
        + "            sampleShift -= (toFinger / dist) * (impulse * activeRefract * 0.42);\n"
        + "        }\n"
        + "    }\n"
        + "\n"
        + "    float2 minPt = float2(uPadPx + 1.0);\n"
        + "    float2 maxPt = float2(uPadPx) + uViewDim - float2(1.0);\n"
        + "    float3 rgb;\n"
        + "    if (uQualityTier >= 1.0 && uCauchySplit > 0.002 && bendCurve > 0.01) {\n"
        + "        float split = uCauchySplit * bendCurve;\n"
        + "        float2 uvR = clamp(fragCoord + sampleShift * (1.0 - split), minPt, maxPt);\n"
        + "        float2 uvG = clamp(fragCoord + sampleShift, minPt, maxPt);\n"
        + "        float2 uvB = clamp(fragCoord + sampleShift * (1.0 + split), minPt, maxPt);\n"
        + "        rgb = float3(uBackdrop.eval(uvR).r, uBackdrop.eval(uvG).g, uBackdrop.eval(uvB).b);\n"
        + "    } else {\n"
        + "        float2 uv = clamp(fragCoord + sampleShift, minPt, maxPt);\n"
        + "        rgb = uBackdrop.eval(uv).rgb;\n"
        + "    }\n"
        + "\n"
        + "    float luma = dot(rgb, float3(0.2126, 0.7152, 0.0722));\n"
        + "    if (uVibrancy <= 1.0) {\n"
        + "        rgb = mix(float3(luma), rgb, uVibrancy);\n"
        + "    } else {\n"
        + "        float chroma = max(rgb.r, max(rgb.g, rgb.b)) - min(rgb.r, min(rgb.g, rgb.b));\n"
        + "        float headroom = (1.0 - smoothstep(0.18, 0.88, chroma)) * (1.0 - smoothstep(0.76, 0.98, luma));\n"
        + "        float boost = 1.0 + (uVibrancy - 1.0) * mix(0.25, 1.0, headroom);\n"
        + "        rgb = clamp(mix(float3(luma), rgb, boost), float3(0.0), float3(1.0));\n"
        + "    }\n"
        + "\n"
        + "    float tintLuma = dot(uTintRgba.rgb, float3(0.2126, 0.7152, 0.0722));\n"
        + "    float adaptiveBoost = (tintLuma < 0.5)\n"
        + "        ? (smoothstep(0.55, 0.96, luma) * 0.24)\n"
        + "        : ((1.0 - smoothstep(0.06, 0.45, luma)) * 0.22);\n"
        + "    float adaptiveAlpha = clamp(uTintRgba.a + adaptiveBoost, 0.0, (tintLuma < 0.5) ? 0.72 : 0.76);\n"
        + "    rgb = mix(rgb, uTintRgba.rgb, adaptiveAlpha);\n"
        + "\n"
        + "    float rw2 = rimWeight * rimWeight;\n"
        + "    float fresnel = 0.04 + 0.96 * (rw2 * rw2);\n"
        + "    float lightDot = dot(normal2d, -uKeyLight);\n"
        + "    float keyAlign = abs(lightDot);\n"
        + "    float topKey = max(0.0, lightDot);\n"
        + "    float botBounce = max(0.0, -lightDot);\n"
        + "    float edgeLine = clamp(1.0 - abs(sdf + 0.85) / 1.45, 0.0, 1.0);\n"
        + "    float innerBand = clamp(1.0 - (-sdf) / max(uRimWidthMax, 2.0), 0.0, 1.0);\n"
        + "    float keySpec = (keyAlign > 0.0001) ? pow(keyAlign, 3.2) : 0.0;\n"
        + "    float topSpec = (topKey > 0.0001) ? pow(topKey, 2.4) : 0.0;\n"
        + "    float botSpec = (botBounce > 0.0001) ? pow(botBounce, 2.8) : 0.0;\n"
        + "    float topDome = clamp(1.0 - (pos.y / max(uViewDim.y * 0.26, 1.0)), 0.0, 1.0);\n"
        + "    float domeSheen = (topDome * topDome) * 0.032 * (1.0 - 0.65 * depthNorm);\n"
        + "    float softRim = edgeLine * (0.16 + 0.44 * topSpec + 0.24 * botSpec + 0.12 * keySpec)\n"
        + "        + innerBand * fresnel * (0.06 + 0.13 * topKey + 0.06 * botBounce)\n"
        + "        + domeSheen;\n"
        + "    float sheen = softRim * uRimStrength * (1.0 - 0.25 * uPressLevel);\n"
        + "    float3 sheenTint = mix(float3(0.94, 0.98, 1.04), float3(1.0, 0.995, 1.01), topKey);\n"
        + "    rgb = clamp(rgb + sheenTint * sheen, float3(0.0), float3(1.0));\n"
        + "\n"
        + "    return half4(half3(rgb * alpha), half(alpha));\n"
        + "}\n";

    static final class OpticalFrame {
        float blurPx;
        float cornerRadiusPx;
        float bevelPx;
        float refractPx;
        float falloffPow;
        float cauchySplit;
        float rimWidthMaxPx;
        float keyLightX;
        float keyLightY;
        float rimStrength;
        int tintArgb;
        float vibrancy;
        float pressLevel;
        float fingerX;
        float fingerY;
        float qualityTier;

        float[] fingerprint() {
            return new float[] {
                blurPx, cornerRadiusPx, bevelPx, refractPx, falloffPow, cauchySplit,
                rimWidthMaxPx, keyLightX, keyLightY, rimStrength,
                Float.intBitsToFloat(tintArgb), vibrancy, pressLevel, fingerX, fingerY, qualityTier
            };
        }
    }

    private final RenderNode prismNode = new RenderNode("KazeXorPrismLens");
    private final PrismBackdropSampler sampler = new PrismBackdropSampler();
    private final int[] glassScreen = new int[2];
    private final int[] sourceScreen = new int[2];

    private RuntimeShader compiledShader;
    private boolean shaderFaulted;
    private float[] cachedFingerprint;
    private int cachedW;
    private int cachedH;
    private int cachedPad = -1;

    boolean isOperational() {
        return !shaderFaulted;
    }

    static float resolveQualityTier(boolean lowPowerOrThermal) {
        return lowPowerOrThermal ? 0f : 1f;
    }

    /**
     * Pure JVM mirror of the shader's per-pixel adaptive luminance tint alpha:
     * keeps dark crystal glass ultra-clear over AMOLED/dark backdrops while gently veiling
     * glaring white photos, and vice versa in Light mode.
     */
    static float computeAdaptiveTintAlpha(float baseAlpha, float backdropLuma, boolean darkGlass) {
        float luma = Math.max(0f, Math.min(1f, backdropLuma));
        float boost;
        float ceiling;
        if (darkGlass) {
            float t = Math.max(0f, Math.min(1f, (luma - 0.55f) / (0.96f - 0.55f)));
            boost = (t * t * (3f - 2f * t)) * 0.24f;
            ceiling = 0.72f;
        } else {
            float t = Math.max(0f, Math.min(1f, (luma - 0.06f) / (0.45f - 0.06f)));
            boost = (1f - (t * t * (3f - 2f * t))) * 0.22f;
            ceiling = 0.76f;
        }
        return Math.max(0f, Math.min(ceiling, Math.max(0f, baseAlpha) + boost));
    }

    boolean renderPrism(Canvas canvas, LiquidGlassView host, OpticalFrame frame, int padPx) {
        if (shaderFaulted || canvas == null || !canvas.isHardwareAccelerated()) {
            return false;
        }
        View source = host.resolveBackdropView();
        int width = host.getWidth();
        int height = host.getHeight();
        if (source == null || width <= 0 || height <= 0) {
            return false;
        }

        RuntimeShader shader = compiledShader;
        if (shader == null) {
            try {
                shader = new RuntimeShader(KAZEXOR_PRISM_AGSL);
                compiledShader = shader;
            } catch (RuntimeException err) {
                shaderFaulted = true;
                ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG,
                    "KazeXor prism shader unavailable on driver, degrading to frosted blur", err);
                return false;
            }
        }

        boolean thermalThrottle = false;
        try {
            thermalThrottle = AuroraPerformanceGovernor.getLastResolvedTier() >= AuroraPerformanceGovernor.TIER_CONSERVE;
        } catch (Throwable ignored) {
            thermalThrottle = false;
        }
        frame.qualityTier = resolveQualityTier(thermalThrottle);

        float[] fp = frame.fingerprint();
        if (!Arrays.equals(fp, cachedFingerprint) || width != cachedW || height != cachedH || padPx != cachedPad) {
            try {
                prismNode.setRenderEffect(composeOpticalEffect(shader, frame, padPx, width, height));
            } catch (RuntimeException err) {
                shaderFaulted = true;
                ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG,
                    "KazeXor prism RenderEffect build failed, degrading to frosted blur", err);
                return false;
            }
            cachedFingerprint = fp;
            cachedW = width;
            cachedH = height;
            cachedPad = padPx;
        }

        host.getLocationOnScreen(glassScreen);
        source.getLocationOnScreen(sourceScreen);
        float dx = glassScreen[0] - sourceScreen[0];
        int rawOffsetY = glassScreen[1] - sourceScreen[1];
        boolean shouldSample = host.shouldCaptureBackdrop(rawOffsetY);
        float dy = host.computeClampedBackdropY(rawOffsetY);

        int recW = width + 2 * padPx;
        int recH = height + 2 * padPx;
        prismNode.setPosition(-padPx, -padPx, width + padPx, height + padPx);
        Canvas rec = prismNode.beginRecording(recW, recH);
        try {
            int baseColor = host.getBackdropFillColor();
            if (baseColor != 0) {
                rec.drawColor(baseColor);
            }
            if (shouldSample) {
                rec.translate(padPx - dx, padPx - dy);
                host.setSamplingInProgress(true);
                try {
                    sampler.captureScene(rec, source, host);
                } finally {
                    host.setSamplingInProgress(false);
                }
            }
        } finally {
            prismNode.endRecording();
        }
        canvas.drawRenderNode(prismNode);
        return true;
    }

    private static RenderEffect composeOpticalEffect(
            RuntimeShader sh, OpticalFrame f, int padPx, int width, int height) {
        sh.setFloatUniform("uViewDim", width, height);
        sh.setFloatUniform("uPadPx", padPx);
        sh.setFloatUniform("uCornerR", f.cornerRadiusPx);
        sh.setFloatUniform("uBevelPx", f.bevelPx);
        sh.setFloatUniform("uRefractPx", f.refractPx);
        sh.setFloatUniform("uFalloffPow", f.falloffPow);
        sh.setFloatUniform("uCauchySplit", f.cauchySplit);
        sh.setFloatUniform("uRimStrength", f.rimStrength);
        sh.setFloatUniform("uRimWidthMax", f.rimWidthMaxPx);
        sh.setFloatUniform("uKeyLight", f.keyLightX, f.keyLightY);
        sh.setFloatUniform(
            "uTintRgba",
            Color.red(f.tintArgb) / 255f,
            Color.green(f.tintArgb) / 255f,
            Color.blue(f.tintArgb) / 255f,
            Color.alpha(f.tintArgb) / 255f);
        sh.setFloatUniform("uVibrancy", f.vibrancy);
        sh.setFloatUniform("uPressLevel", f.pressLevel);
        sh.setFloatUniform("uFingerPos", f.fingerX, f.fingerY);
        sh.setFloatUniform("uQualityTier", f.qualityTier);

        RenderEffect prismEffect = RenderEffect.createRuntimeShaderEffect(sh, "uBackdrop");
        if (f.blurPx > 0.05f && AuroraGraphics.isGpuBlurOperational()) {
            RenderEffect blurEffect = RenderEffect.createBlurEffect(f.blurPx, f.blurPx, Shader.TileMode.CLAMP);
            return RenderEffect.createChainEffect(prismEffect, blurEffect);
        }
        return prismEffect;
    }

    void dispose() {
        prismNode.discardDisplayList();
        compiledShader = null;
        cachedFingerprint = null;
    }
}
