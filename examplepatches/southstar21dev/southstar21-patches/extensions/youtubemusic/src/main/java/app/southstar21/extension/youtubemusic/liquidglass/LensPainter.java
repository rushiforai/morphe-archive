/*
 * Portions of this file are adapted from Kyant0/AndroidLiquidGlass
 * (https://github.com/Kyant0/AndroidLiquidGlass), Copyright 2025 Kyant, licensed under the
 * Apache License, Version 2.0 (see LICENSES/AndroidLiquidGlass-Apache-2.0.txt): the lens shader
 * (Lens.kt) and the drop's look (LiquidBottomTabs.kt). Changed for this project: ported from
 * Kotlin and Compose to Java, Android Views and AGSL, and adjusted as noted in the comments below.
 */
package app.southstar21.extension.youtubemusic.liquidglass;

import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;

import app.southstar21.extension.shared.liquidglass.GlassShaders;
import app.southstar21.extension.shared.liquidglass.GlassyCapsule;
import app.southstar21.extension.shared.liquidglass.SurfaceSnapshots;
import app.southstar21.extension.shared.settings.ColorMath;

/**
 * Draws a {@link LiquidGlassLens}: the drop in each style, through its shaders where the phone
 * has them.
 */
@SuppressLint("NewApi")
final class LensPainter {
    private final LiquidGlassLens owner;
    private final float density;

    private static final String LENS_SHADER =
            "uniform shader content;\n" +
            "uniform float2 center;\n" +
            "uniform float2 halfSize;\n" +
            "uniform float radius;\n" +
            "uniform float mag;\n" +
            "uniform float bezel;\n" +
            "uniform float strength;\n" +
            "uniform float dark;\n" +
            "uniform float dispersion;\n" +
            "uniform half4 wash;\n" +   // rgb the glass is washed towards, by alpha

            GlassShaders.SD_ROUND_RECT +

            "half4 main(float2 coord) {\n" +
            "  float2 p = coord - center;\n" +
            "  float d = sdRoundRect(p, halfSize, radius);\n" +
            "  float coverage = clamp(0.5 - d, 0.0, 1.0);\n" +
            "  if (coverage <= 0.0) return half4(0.0);\n" +

            "  float e = 0.75;\n" +
            "  float2 n = float2(\n" +
            "    sdRoundRect(p + float2(e, 0.0), halfSize, radius) - sdRoundRect(p - float2(e, 0.0), halfSize, radius),\n" +
            "    sdRoundRect(p + float2(0.0, e), halfSize, radius) - sdRoundRect(p - float2(0.0, e), halfSize, radius));\n" +
            "  n = n / max(length(n), 1e-4);\n" +

            "  float t = clamp(1.0 + d / bezel, 0.0, 1.0);\n" +
            "  float bend = 1.0 - sqrt(max(1.0 - t * t, 0.0));\n" +
            // Bend the rim outwards like a thick convex droplet (mag scales the middle, 1 = none).
            "  float2 src = center + p / mag + n * bend * strength;\n" +
            // Red and blue split apart towards the rim, like the dispersion of thick glass.
            "  float2 fringe = n * bend * dispersion;\n" +

            "  half4 col;\n" +
            // Two taps per channel so a wide split reads as a smooth fringe, not a double image.
            "  col.r = 0.5 * (content.eval(src + fringe).r + content.eval(src + fringe * 0.5).r);\n" +
            "  col.g = content.eval(src).g;\n" +
            "  col.b = 0.5 * (content.eval(src - fringe).b + content.eval(src - fringe * 0.5).b);\n" +
            "  col.a = 1.0;\n" +

            "  col.rgb = mix(col.rgb, wash.rgb, wash.a);\n" +

            "  float2 light = normalize(float2(-0.45, -0.9));\n" +
            "  float spec = pow(max(dot(n, light), 0.0), 2.0) + 0.5 * pow(max(dot(n, -light), 0.0), 2.0);\n" +
            "  float rim = smoothstep(0.5, 1.0, t);\n" +
            "  col.rgb += half3(rim * spec * mix(0.65, 0.4, dark));\n" +
            // Darker lower inner edge gives the droplet some volume.
            "  float lower = smoothstep(0.0, halfSize.y, p.y) * rim;\n" +
            "  col.rgb -= half3(lower * 0.08);\n" +

            "  return clamp(col, 0.0, 1.0) * coverage;\n" +
            "}\n";
    /**
     * The southstar21 style drop: Kyant0/AndroidLiquidGlass's lens (Apache-2.0), refraction with
     * seven-tap dispersion as in its RoundedRectRefractionWithDispersion shader, then its
     * surface darkening, inner shadow and 45 degree highlight.
     */
    private static final String DROP_SHADER =
            "uniform shader content;\n" +
            "uniform float2 center;\n" +
            "uniform float2 halfSize;\n" +
            "uniform float radius;\n" +
            "uniform float mag;\n" +
            "uniform float band;\n" +                // refractionHeight
            "uniform float amount;\n" +              // refractionAmount: positive samples outside the edge, negative inside
            "uniform float chromaticAberration;\n" +
            "uniform float darken;\n" +
            "uniform float innerRadius;\n" +
            "uniform float innerAlpha;\n" +
            "uniform float highlightWidth;\n" +
            "uniform float highlight;\n" +

            GlassShaders.KYANT_ROUNDED_RECT +

            "half4 main(float2 coord) {\n" +
            "  float2 c = coord - center;\n" +
            "  float sd = sdRoundedRect(c, halfSize, radius);\n" +
            "  float coverage = clamp(0.5 - sd, 0.0, 1.0);\n" +
            "  if (coverage <= 0.0) return half4(0.0);\n" +
            "  float2 base = center + c / mag;\n" +
            "  float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));\n" +
            "  float2 grad = normalize(gradSdRoundedRect(c, halfSize, gradRadius));\n" +

            GlassShaders.KYANT_REFRACTION +

            // Surface: a touch of black over the glass.
            "  color.rgb = mix(color.rgb, half3(0.0), darken);\n" +
            // Inner shadow, darkest at the edge.
            "  float inner = 1.0 - smoothstep(0.0, max(innerRadius, 1.0), -sd);\n" +
            "  color.rgb *= 1.0 - innerAlpha * inner;\n" +
            // Highlight: white, brightest where the edge faces 45 degrees (top left, bottom right).
            "  float lit = abs(dot(gradSdRoundedRect(c, halfSize, gradRadius), float2(0.70710678)));\n" +
            "  float rim = 1.0 - smoothstep(0.0, max(highlightWidth, 1.0), -sd);\n" +
            "  color.rgb += half3(highlight * lit * rim);\n" +

            "  return clamp(color, 0.0, 1.0) * coverage;\n" +
            "}\n";
    private RenderNode scene;
    private RenderNode clip;
    private RuntimeShader dropShader;
    private boolean dropShaderFailed;

    LensPainter(LiquidGlassLens owner) {
        this.owner = owner;
        this.density = owner.density;
    }

    private float rimLeft = Float.NaN, rimTop, rimWidth, rimBottom, rimFade;

    /** Points the rim paint at the lens rim gradient for {@code fade}, rebuilt only when an input changed. */
    void updateLensRim(float fade) {
        if (owner.lens.left == rimLeft && owner.lens.top == rimTop && owner.lens.width() == rimWidth && owner.lens.bottom == rimBottom
                && fade == rimFade) {
            return;
        }
        rimLeft = owner.lens.left;
        rimTop = owner.lens.top;
        rimWidth = owner.lens.width();
        rimBottom = owner.lens.bottom;
        rimFade = fade;
        owner.rim.setShader(new LinearGradient(owner.lens.left, owner.lens.top, owner.lens.left + owner.lens.width() * 0.4f, owner.lens.bottom,
                new int[]{Color.argb(Math.round(0xE0 * fade), 0xFF, 0xFF, 0xFF),
                        Color.argb(Math.round(0x10 * fade), 0xFF, 0xFF, 0xFF),
                        Color.argb(Math.round(0x50 * fade), 0xFF, 0xFF, 0xFF)},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
    }

    private final Paint dropShadow = new Paint(Paint.ANTI_ALIAS_FLAG);

    /**
     * The southstar21 style selection: a flat grey pill at rest that, pressed, becomes a drop
     * of clear glass about 1.3 times its size, poking out of the bar, bending what's around its
     * rim with colored fringes (no magnification), and squashing as it's dragged.
     */
    void drawDrop(Canvas canvas) {
        float p = Math.max(0f, Math.min(1f, owner.press.value));
        float inset = owner.style().selectionInsetDp * density * owner.glass.currentScale();
        float restW = owner.layout.currentRestWidth();
        float restH = owner.pill.height() - 2 * inset;
        // As in Kyant's LiquidBottomTabs: wider and flatter one way, narrower and taller
        // the other, from the drag velocity.
        float v = owner.squash.value;
        float sx = owner.dropScaleX.value / (1f - ColorMath.clamp(v * 0.75f, -0.2f, 0.2f));
        float sy = owner.dropScaleY.value * (1f - ColorMath.clamp(v * 0.25f, -0.2f, 0.2f));
        float w = restW * sx;
        float h = restH * sy;
        float cx = owner.x.value;
        // Swollen over the first or last tab it reaches past the bar's end: kept on screen.
        float edge = 2f * density;
        if (w < owner.getWidth() - 2f * edge) cx = ColorMath.clamp(cx, edge + w / 2f, owner.getWidth() - edge - w / 2f);
        float cy = owner.pill.centerY();
        owner.lens.set(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f);
        float r = Math.min(w, h) / 2f * owner.style().roundness;
        boolean dark = owner.glass.isDark();

        if (p > 0.02f) {
            // A soft shadow under the lifted drop.
            dropShadow.setColor(Color.argb(Math.round(0x08 * p), 0, 0, 0));
            dropShadow.setShadowLayer(8f * density, 0f, 4f * density, Color.argb(Math.round(0x30 * p), 0, 0, 0));
            canvas.drawRoundRect(owner.lens, r, r, dropShadow);
        }

        // At rest the selection is flat; nothing below runs until it opens.
        boolean open = p > 0.02f;
        // Fades in within a few frames of opening, then the sides stay fully 3D while it's open.
        float openAlpha = Math.min(1f, p * 3f);
        // Lightweight glass: a plain drop with a lit rim, no shader.
        boolean shaded = canvas.isHardwareAccelerated() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && !dropShaderFailed && !owner.style().lightweight();
        if (open && shaded) {
            // Full-strength 3D sides the whole time it's open, at the drop's current size.
            drawKyantDrop(canvas, r, p, dark, (owner.dropScaleX.value + owner.dropScaleY.value) / 2f, openAlpha);
        } else if (open) {
            owner.fill.setColor(dark ? Color.argb(Math.round(0x40 * p), 0xFF, 0xFF, 0xFF)
                    : Color.argb(Math.round(0xB0 * p), 0xFF, 0xFF, 0xFF));
            canvas.drawRoundRect(owner.lens, r, r, owner.fill);
        }

        // At rest: iOS Instagram's grey selection (white 21% on dark, black 16% on light),
        // fading out over the glass as it opens.
        float rest = 1f - p;
        if (rest > 0.001f) {
            if (owner.style().glassyPill) {
                glassyCapsule.draw(canvas, owner.lens, r, dark, rest, density);
            } else {
                int a = owner.shadeAlpha(dark, rest);
                owner.fill.setColor(dark ? Color.argb(a, 0xFF, 0xFF, 0xFF) : Color.argb(a, 0, 0, 0));
                canvas.drawRoundRect(owner.lens, r, r, owner.fill);
            }
        }

        // With the shader, Kyant's highlight is drawn inside it; otherwise a lit rim stroke.
        if (!open || shaded && !dropShaderFailed) return;
        updateLensRim(openAlpha);
        canvas.drawRoundRect(owner.lens, r, r, owner.rim);
    }



    final GlassyCapsule glassyCapsule = new GlassyCapsule();
    private final Outline clipOutline = new Outline();

    /** Records everything up to and including the tab bar under the lens, then draws it as glass. */
    void drawLens(Canvas canvas, float r, float p, boolean dark) {
        // iOS style: no magnification (iOS Instagram's indicator doesn't zoom like the App
        // Store's), a thin outward bend, the glass washed towards white and a red/blue split
        // of up to 5dp along the rim.
        boolean bends = owner.style().refraction > 0f;
        float strength = bends ? 6f * density * p : 0f;
        float dispersion = bends ? 5f * density * p * owner.style().edgeColors : 0f;
        if (owner.shader == null) owner.shader = new RuntimeShader(LENS_SHADER);
        owner.shader.setFloatUniform("mag", 1f);
        owner.shader.setFloatUniform("bezel", Math.max(1f, Math.min(r, 16f * density)));
        owner.shader.setFloatUniform("strength", strength);
        owner.shader.setFloatUniform("wash", dark ? 0.85f : 1f, dark ? 0.85f : 1f, dark ? 0.85f : 1f, dark ? 0.16f : 0.32f);
        owner.shader.setFloatUniform("dispersion", dispersion);
        owner.shader.setFloatUniform("dark", dark ? 1f : 0f);
        drawThroughShader(canvas, r, dark, owner.shader, Math.round(strength + dispersion + 4 * density),
                Math.min(1f, p * 1.4f));
    }

    /**
     * The southstar21 style drop, with Kyant0/AndroidLiquidGlass's lens, inner shadow and
     * highlight. Kyant computes them at the drop's resting size and then scales the drop up, so
     * the rim and its pull grow with the drop: {@code scale}.
     */
    private void drawKyantDrop(Canvas canvas, float r, float p, boolean dark, float scale, float alpha) {
        // The Refraction option at Off: the drop doesn't bend what's around it either, nor split
        // it into colors.
        boolean bends = owner.style().refraction > 0f;
        float ca = bends ? owner.style().edgeColors * 2f : 0f;
        float amount = bends ? 14f * density * scale : 0f;
        if (dropShader == null) {
            try {
                dropShader = new RuntimeShader(DROP_SHADER);
            } catch (RuntimeException e) {
                // A shader the GPU driver rejects must not take YouTube Music down: plain fill instead.
                dropShaderFailed = true;
                android.util.Log.e(LiquidGlassNavBarPatch.TAG, "Drop shader failed", e);
                return;
            }
        }
        // As on iOS: no magnification. The drop is clear glass over what's really beneath it,
        // the page and the bar itself (see drawThroughShader).
        dropShader.setFloatUniform("mag", 1f);
        dropShader.setFloatUniform("band", 10f * density * scale);
        // Positive: the rim bends in what's just outside the drop, so where the drop sticks out
        // past the bar, the bar's edge curves into its rim with the page beyond it, in rainbow
        // fringes; over the bar, the bar itself shows through unchanged.
        dropShader.setFloatUniform("amount", amount);
        dropShader.setFloatUniform("chromaticAberration", ca);
        dropShader.setFloatUniform("darken", 0f);
        dropShader.setFloatUniform("innerRadius", (3f + 5f * p) * density * scale);
        dropShader.setFloatUniform("innerAlpha", 0.15f * alpha);
        dropShader.setFloatUniform("highlightWidth", 1.5f * density * scale);
        dropShader.setFloatUniform("highlight", 0.5f * alpha);
        drawThroughShader(canvas, r, dark, dropShader, Math.round(amount * (1f + ca) + 4 * density), alpha);
    }

    /**
     * Records everything up to and including the tab bar around {@link #lens}, with {@code pad}
     * px to spare for samples outside it, and draws it through {@code effect} clipped to the lens.
     * Sets the {@code center}, {@code halfSize} and {@code radius} uniforms.
     */
    private void drawThroughShader(Canvas canvas, float r, boolean dark, RuntimeShader effect, int pad, float alpha) {
        if (!(owner.bar.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) owner.bar.getParent();
        int barIndex = parent.indexOfChild(owner.bar);
        if (barIndex < 0) return;

        int w = Math.round(owner.lens.width()) + 2 * pad;
        int h = Math.round(owner.lens.height()) + 2 * pad;
        if (w <= 0 || h <= 0) return;

        if (scene == null) {
            scene = new RenderNode("LiquidGlassLensScene");
            scene.setUseCompositingLayer(true, null);
            clip = new RenderNode("LiquidGlassLensClip");
        }

        float originX = owner.getLeft() + owner.lens.left - pad;
        float originY = owner.getTop() + owner.getTranslationY() + owner.lens.top - pad;

        scene.setPosition(0, 0, w, h);
        RecordingCanvas rc = scene.beginRecording(w, h);
        try {
            rc.translate(-originX, -originY);
            for (int i = 0; i <= barIndex; i++) {
                View child = parent.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE || child.getAlpha() == 0f || owner.glass.isExcluded(child)) continue;
                Siblings.draw(rc, child);
            }
            // Videos under the bar are holes in the recording: fill them, then the base.
            SurfaceSnapshots snapshots = owner.glass.snapshots();
            if (snapshots != null) snapshots.draw(rc);
            rc.drawColor(dark ? Color.BLACK : Color.WHITE, android.graphics.PorterDuff.Mode.DST_OVER);
        } finally {
            scene.endRecording();
        }

        effect.setFloatUniform("center", w / 2f, h / 2f);
        effect.setFloatUniform("halfSize", owner.lens.width() / 2f, owner.lens.height() / 2f);
        effect.setFloatUniform("radius", r);
        scene.setRenderEffect(RenderEffect.createRuntimeShaderEffect(effect, "content"));

        int lw = Math.round(owner.lens.width());
        int lh = Math.round(owner.lens.height());
        clip.setPosition(0, 0, lw, lh);
        Outline outline = clipOutline;
        outline.setRoundRect(0, 0, lw, lh, r);
        clip.setOutline(outline);
        clip.setClipToOutline(true);
        clip.setAlpha(alpha);
        RecordingCanvas cc = clip.beginRecording();
        try {
            cc.translate(-pad, -pad);
            cc.drawRenderNode(scene);
        } finally {
            clip.endRecording();
        }

        int save = canvas.save();
        canvas.translate(owner.lens.left, owner.lens.top);
        canvas.drawRenderNode(clip);
        canvas.restoreToCount(save);
    }
}
