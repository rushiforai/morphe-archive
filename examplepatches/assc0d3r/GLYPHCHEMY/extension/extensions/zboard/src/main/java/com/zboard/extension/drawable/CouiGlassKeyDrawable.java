package com.zboard.extension.drawable;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import com.zboard.extension.shader.CouiContourShaderEngine;
import com.zboard.extension.shader.CouiSpotlightShader;

/**
 * Frosted glass keycap and pill drawable with AGSL contour bevels, active press spotlight,
 * directional neighbor proximity glow, and optional centered 7-bar spacebar waveform.
 */
public final class CouiGlassKeyDrawable extends Drawable {
    public static final int ROLE_LETTER = 0;
    public static final int ROLE_MODIFIER = 1;
    public static final int ROLE_SPACE = 2;
    public static final int ROLE_CIRCLE_PILL = 3;
    public static final int ROLE_CHIP = 4;
    public static final int ROLE_POPUP = 5;

    private static final float[] WAVEFORM_RATIOS = {0.18f, 0.50f, 1.00f, 0.68f, 0.30f, 0.50f, 0.18f};

    private final Drawable original;
    private final int role;
    private final float density;
    private final Rect inset = new Rect();
    private final Rect padding = new Rect();
    private final boolean hasPadding;
    private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint pressWashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint neighborFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint neighborRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint waveformPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint popupShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF waveBarRect = new RectF();
    private final RectF shadowRectF = new RectF();

    private int fillArgb;
    private int activatedFillArgb;
    private float cornerRadiusPx;
    private float lineAlpha;
    private float innerGlowAlpha;
    private boolean dark;
    private int shadowColor;
    private int configVersion;
    private boolean showSpacebarWaveform;

    private boolean isActivated;
    private boolean isPressed;
    private float spotlightProgress;
    private float spotlightRadiusPx;
    private float hotspotX = -1f;
    private float hotspotY = -1f;

    // Neighbor proximity illumination state (light cast from an adjacent pressed key)
    private float neighborGlowProgress;
    private float neighborLightX;
    private float neighborLightY;
    private float neighborRadiusPx;
    private RadialGradient cachedNeighborFillShader;
    private RadialGradient cachedNeighborRimShader;
    private float cachedNeighborLx = Float.NaN;
    private float cachedNeighborLy = Float.NaN;
    private float cachedNeighborR = -1f;
    private float cachedNeighborRimLx = Float.NaN;
    private float cachedNeighborRimLy = Float.NaN;
    private float cachedNeighborRimR = -1f;
    private int cachedNeighborFillAlpha = -1;
    private int cachedNeighborRimAlpha = -1;

    private Path clipPath;
    private int clipW = -1;
    private int clipH = -1;
    private float clipR = -1f;

    public CouiGlassKeyDrawable(
            Drawable original,
            int role,
            float density,
            Rect visualInset,
            Rect originalPadding,
            boolean hasOriginalPadding) {
        this.original = original;
        this.role = role;
        this.density = density;
        if (visualInset != null) {
            this.inset.set(visualInset);
        }
        if (originalPadding != null) {
            this.padding.set(originalPadding);
        }
        this.hasPadding = hasOriginalPadding;
        neighborRimPaint.setStyle(Paint.Style.STROKE);
    }

    public Drawable getOriginal() {
        return original;
    }

    public int getRole() {
        return role;
    }

    public void updateStyle(
            int fillArgb,
            int activatedFillArgb,
            float cornerRadiusPx,
            float lineAlpha,
            float innerGlowAlpha,
            boolean dark,
            int shadowColor,
            int configVersion) {
        updateStyle(fillArgb, activatedFillArgb, cornerRadiusPx, lineAlpha, innerGlowAlpha,
                dark, shadowColor, false, configVersion);
    }

    public void updateStyle(
            int fillArgb,
            int activatedFillArgb,
            float cornerRadiusPx,
            float lineAlpha,
            float innerGlowAlpha,
            boolean dark,
            int shadowColor,
            boolean showSpacebarWaveform,
            int configVersion) {
        if (this.fillArgb == fillArgb
                && this.activatedFillArgb == activatedFillArgb
                && Math.abs(this.cornerRadiusPx - cornerRadiusPx) < 0.25f
                && Math.abs(this.lineAlpha - lineAlpha) < 0.005f
                && Math.abs(this.innerGlowAlpha - innerGlowAlpha) < 0.005f
                && this.dark == dark
                && this.shadowColor == shadowColor
                && this.showSpacebarWaveform == showSpacebarWaveform
                && this.configVersion == configVersion) {
            return;
        }
        this.fillArgb = fillArgb;
        this.activatedFillArgb = activatedFillArgb;
        this.cornerRadiusPx = cornerRadiusPx;
        this.lineAlpha = lineAlpha;
        this.innerGlowAlpha = innerGlowAlpha;
        this.dark = dark;
        this.shadowColor = shadowColor;
        this.showSpacebarWaveform = showSpacebarWaveform;
        this.configVersion = configVersion;
        clipW = -1;
        invalidateSelf();
    }

    public void setSpotlightState(float progress, float radiusPx) {
        if (Math.abs(this.spotlightProgress - progress) < 0.002f
                && Math.abs(this.spotlightRadiusPx - radiusPx) < 1f) {
            return;
        }
        this.spotlightProgress = progress;
        this.spotlightRadiusPx = radiusPx;
        invalidateSelf();
    }

    public void setNeighborGlowState(float progress, float localLightX, float localLightY, float radiusPx) {
        if (progress <= 0.002f && this.neighborGlowProgress <= 0.002f) {
            return;
        }
        if (Math.abs(this.neighborGlowProgress - progress) < 0.003f
                && Math.abs(this.neighborLightX - localLightX) < 1.5f
                && Math.abs(this.neighborLightY - localLightY) < 1.5f) {
            return;
        }
        this.neighborGlowProgress = Math.max(0f, Math.min(1f, progress));
        this.neighborLightX = localLightX;
        this.neighborLightY = localLightY;
        this.neighborRadiusPx = radiusPx;
        invalidateSelf();
    }

    public void clearDynamicEffects() {
        boolean dirty = spotlightProgress > 0f || neighborGlowProgress > 0f || isPressed;
        spotlightProgress = 0f;
        neighborGlowProgress = 0f;
        isPressed = false;
        if (dirty) {
            invalidateSelf();
        }
    }

    public void setHotspotCoords(float x, float y) {
        this.hotspotX = x;
        this.hotspotY = y;
    }

    @Override
    public void setHotspot(float x, float y) {
        super.setHotspot(x, y);
        this.hotspotX = x;
        this.hotspotY = y;
    }

    @Override
    public boolean isStateful() {
        return true;
    }

    public void setForceActivated(boolean forceActivated) {
        if (this.isActivated != forceActivated) {
            this.isActivated = forceActivated;
            invalidateSelf();
        }
    }

    @Override
    protected boolean onStateChange(int[] state) {
        boolean pressed = false;
        boolean activated = false;
        if (state != null) {
            for (int s : state) {
                if (s == android.R.attr.state_pressed) pressed = true;
                else if (s == android.R.attr.state_activated
                        || s == android.R.attr.state_selected
                        || s == android.R.attr.state_checked) {
                    activated = true;
                }
            }
        }
        boolean changed = (pressed != this.isPressed) || (activated != this.isActivated);
        this.isPressed = pressed;
        this.isActivated = activated;
        if (changed) {
            invalidateSelf();
        }
        return changed;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        int left = b.left + inset.left;
        int top = b.top + inset.top;
        int right = b.right - inset.right;
        int bottom = b.bottom - inset.bottom;
        int w = right - left;
        int h = bottom - top;
        if (w <= 1 || h <= 1) return;

        // Cap toolbar/side-bar circular pills to 43.5dp while keeping wide capsules full-width.
        // Never cap height on ROLE_CHIP so clipboard cards and multi-line chips keep full height.
        boolean isCirclePill = role == ROLE_CIRCLE_PILL && w <= Math.round(h * 2.25f);
        if (isCirclePill) {
            int size = Math.min(Math.min(w, h), Math.round(43.5f * density));
            if (size > 0) {
                left += (w - size) / 2;
                top += (h - size) / 2;
                w = size;
                h = size;
            }
        } else if (role == ROLE_CIRCLE_PILL) {
            int maxH = Math.round(44f * density);
            if (h > maxH) {
                top += (h - maxH) / 2;
                h = maxH;
            }
        }

        int style = isCirclePill
                ? CouiContourShaderEngine.STYLE_CIRCLE
                : (role == ROLE_POPUP ? CouiContourShaderEngine.STYLE_POPUP : CouiContourShaderEngine.STYLE_KEY);
        float effRadius = (isCirclePill || role == ROLE_CIRCLE_PILL)
                ? Math.min(w, h) * 0.5f
                : cornerRadiusPx;
        int baseFill = (isActivated && activatedFillArgb != 0) ? activatedFillArgb : fillArgb;
        if (baseFill == Color.TRANSPARENT && !isPressed && spotlightProgress <= 0.005f && neighborGlowProgress <= 0.005f) {
            return;
        }
        float drawLineAlpha = (isActivated && activatedFillArgb != 0)
                ? Math.min(1f, lineAlpha * 1.25f)
                : lineAlpha;
        float drawGlowAlpha = (isActivated && activatedFillArgb != 0)
                ? Math.min(1f, innerGlowAlpha * 1.20f)
                : innerGlowAlpha;

        int saved = canvas.save();
        canvas.translate(left, top);
        try {
            // Soft floating elevation haze behind Z-Board glass key popups so they lift crisply off keys
            if (role == ROLE_POPUP && w > 8 && h > 8) {
                float padOut = 2.5f * density;
                popupShadowPaint.setColor(dark ? 0x38000000 : 0x1E000000);
                shadowRectF.set(-padOut * 0.4f, padOut * 0.7f, w + padOut * 0.4f, h + padOut * 1.3f);
                canvas.drawRoundRect(shadowRectF, effRadius + padOut * 0.3f, effRadius + padOut * 0.3f, popupShadowPaint);
                popupShadowPaint.setColor(dark ? 0x22000000 : 0x10000000);
                shadowRectF.set(-padOut, padOut * 1.1f, w + padOut, h + padOut * 2.1f);
                canvas.drawRoundRect(shadowRectF, effRadius + padOut * 0.6f, effRadius + padOut * 0.6f, popupShadowPaint);
            }

            CouiContourShaderEngine.drawHardwareOrCached(
                    canvas, bitmapPaint, w, h, effRadius, effRadius, density, style, baseFill,
                    drawLineAlpha, drawGlowAlpha, dark, shadowColor);

            // Neighbor proximity glow illuminating the edge facing the pressed key.
            if (neighborGlowProgress > 0.004f && neighborRadiusPx > 1f) {
                ensureClipPath(w, h, effRadius);
                float lx = neighborLightX - left;
                float ly = neighborLightY - top;
                float r = neighborRadiusPx;
                int glowRgb = 0xFFFFFF;
                int fillAlpha = Math.round(neighborGlowProgress * (dark ? 86f : 79f));
                int rimAlpha = Math.round(neighborGlowProgress * (dark ? 237f : 209f));

                if (fillAlpha > 1) {
                    if (cachedNeighborFillShader == null
                            || cachedNeighborFillAlpha != fillAlpha
                            || Math.abs(cachedNeighborLx - lx) > 0.5f
                            || Math.abs(cachedNeighborLy - ly) > 0.5f
                            || Math.abs(cachedNeighborR - r) > 0.5f) {
                        cachedNeighborFillShader = new RadialGradient(
                                lx, ly, r,
                                new int[]{
                                        (fillAlpha << 24) | glowRgb,
                                        ((fillAlpha / 3) << 24) | glowRgb,
                                        Color.TRANSPARENT
                                },
                                new float[]{0f, 0.52f, 1f},
                                Shader.TileMode.CLAMP);
                        cachedNeighborFillAlpha = fillAlpha;
                        cachedNeighborLx = lx;
                        cachedNeighborLy = ly;
                        cachedNeighborR = r;
                    }
                    neighborFillPaint.setShader(cachedNeighborFillShader);
                    canvas.drawPath(clipPath, neighborFillPaint);
                }
                if (rimAlpha > 2) {
                    neighborRimPaint.setStrokeWidth(Math.max(1.5f, 1.35f * density));
                    if (cachedNeighborRimShader == null
                            || cachedNeighborRimAlpha != rimAlpha
                            || Math.abs(cachedNeighborRimLx - lx) > 0.5f
                            || Math.abs(cachedNeighborRimLy - ly) > 0.5f
                            || Math.abs(cachedNeighborRimR - r) > 0.5f) {
                        cachedNeighborRimShader = new RadialGradient(
                                lx, ly, r * 0.92f,
                                new int[]{
                                        (rimAlpha << 24) | glowRgb,
                                        ((rimAlpha / 3) << 24) | glowRgb,
                                        Color.TRANSPARENT
                                },
                                new float[]{0f, 0.55f, 1f},
                                Shader.TileMode.CLAMP);
                        cachedNeighborRimAlpha = rimAlpha;
                        cachedNeighborRimLx = lx;
                        cachedNeighborRimLy = ly;
                        cachedNeighborRimR = r;
                    }
                    neighborRimPaint.setShader(cachedNeighborRimShader);
                    int clipSaved = canvas.save();
                    canvas.clipPath(clipPath);
                    canvas.drawPath(clipPath, neighborRimPaint);
                    canvas.restoreToCount(clipSaved);
                }
            }

            // Active press wash + AGSL fingertip radial spotlight bloom
            float pressIntensity = Math.max(spotlightProgress, isPressed ? 0.48f : 0f);
            if (pressIntensity > 0.005f) {
                ensureClipPath(w, h, effRadius);
                int washAlpha = Math.round(pressIntensity * (dark ? 40f : 20f));
                pressWashPaint.setColor(dark
                        ? Color.argb(washAlpha, 255, 255, 255)
                        : Color.argb(washAlpha, 0, 0, 0));
                canvas.drawPath(clipPath, pressWashPaint);

                if (spotlightProgress > 0.005f && spotlightRadiusPx > 1f) {
                    float hx = (hotspotX >= 0f) ? (hotspotX - left) : (w * 0.5f);
                    float hy = (hotspotY >= 0f) ? (hotspotY - top) : (h * 0.5f);
                    hx = Math.max(0f, Math.min(w, hx));
                    hy = Math.max(0f, Math.min(h, hy));
                    CouiSpotlightShader.drawSpotlight(
                            canvas, clipPath, w, h, hx, hy,
                            spotlightProgress, spotlightRadiusPx,
                            dark, dark ? Color.WHITE : 0xFFE6EEFF);
                }
            }

            // ZT brand monogram emblem centered on spacebar (replaces Gemini sparkle icon visually only)
            if (role == ROLE_SPACE && showSpacebarWaveform && w > 40 && h > 20) {
                drawSpacebarZtLogo(canvas, w, h);
            }
        } catch (Throwable ignored) {
            // Never escape View draw traversal
        } finally {
            canvas.restoreToCount(saved);
        }
    }

    /**
     * Draws a crisp, scalable monochrome vector ZT brand emblem (open circular ring +
     * angular interlocked Z & T monogram) centered inside the spacebar.
     */
    private void drawSpacebarZtLogo(Canvas canvas, int w, int h) {
        float size = Math.min(h * 0.62f, 26f * density);
        if (size < 10f) return;

        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float half = size * 0.5f;
        int primary = dark ? 0xEBFFFFFF : 0xD9111827;
        int facet = dark ? 0xB8DDE6F5 : 0x991F2937;

        int saved = canvas.save();
        canvas.translate(cx - half, cy - half);
        float s = size / 100f;

        // 1. Open circular emblem ring (characteristic openings at top-right & bottom-left)
        waveformPaint.setStyle(Paint.Style.STROKE);
        waveformPaint.setStrokeCap(Paint.Cap.BUTT);
        waveformPaint.setStrokeWidth(7.2f * s);
        waveformPaint.setColor(primary);
        RectF ringRect = new RectF(8f * s, 8f * s, 92f * s, 92f * s);
        // Upper-left to top arc
        canvas.drawArc(ringRect, 158f, 152f, false, waveformPaint);
        // Lower-right to bottom arc
        canvas.drawArc(ringRect, -22f, 152f, false, waveformPaint);

        // 2. Angular bold Z monogram (left-center, interlocked toward center)
        waveformPaint.setStyle(Paint.Style.FILL);
        waveformPaint.setColor(primary);
        Path zPath = new Path();
        // Top bar of Z
        zPath.moveTo(22f * s, 30f * s);
        zPath.lineTo(54f * s, 30f * s);
        zPath.lineTo(50f * s, 39f * s);
        zPath.lineTo(22f * s, 39f * s);
        zPath.close();
        // Diagonal stem of Z
        zPath.moveTo(43f * s, 39f * s);
        zPath.lineTo(54f * s, 39f * s);
        zPath.lineTo(35f * s, 62f * s);
        zPath.lineTo(24f * s, 62f * s);
        zPath.close();
        // Bottom bar of Z
        zPath.moveTo(20f * s, 62f * s);
        zPath.lineTo(52f * s, 62f * s);
        zPath.lineTo(48f * s, 71f * s);
        zPath.lineTo(20f * s, 71f * s);
        zPath.close();
        canvas.drawPath(zPath, waveformPaint);

        // 3. Angular bold T monogram (right-center, subtly faceted & interlocked with Z)
        waveformPaint.setColor(facet);
        Path tPath = new Path();
        // Top crossbar of T
        tPath.moveTo(48f * s, 30f * s);
        tPath.lineTo(80f * s, 30f * s);
        tPath.lineTo(76f * s, 39f * s);
        tPath.lineTo(44f * s, 39f * s);
        tPath.close();
        canvas.drawPath(tPath, waveformPaint);

        waveformPaint.setColor(primary);
        Path tStem = new Path();
        // Slight geometric slanted vertical stem of T
        tStem.moveTo(58f * s, 39f * s);
        tStem.lineTo(68f * s, 39f * s);
        tStem.lineTo(60f * s, 71f * s);
        tStem.lineTo(50f * s, 71f * s);
        tStem.close();
        canvas.drawPath(tStem, waveformPaint);

        waveformPaint.setStyle(Paint.Style.FILL);
        canvas.restoreToCount(saved);
    }

    private void drawSpacebarWaveform(Canvas canvas, int w, int h) {
        waveformPaint.setColor(dark ? 0xDEFFFFFF : 0xB8000000);
        float barW = Math.max(2f, 2.15f * density);
        float step = 4.05f * density;
        float maxBarH = Math.min(h * 0.52f, 17.5f * density);
        float totalW = step * (WAVEFORM_RATIOS.length - 1);
        float startX = (w - totalW) * 0.5f;
        float cy = h * 0.5f;
        float capR = barW * 0.5f;

        for (int i = 0; i < WAVEFORM_RATIOS.length; i++) {
            float bh = Math.max(barW, maxBarH * WAVEFORM_RATIOS[i]);
            float cx = startX + i * step;
            waveBarRect.set(cx - capR, cy - bh * 0.5f, cx + capR, cy + bh * 0.5f);
            canvas.drawRoundRect(waveBarRect, capR, capR, waveformPaint);
        }
    }

    private void ensureClipPath(int w, int h, float r) {
        if (clipPath == null || clipW != w || clipH != h || Math.abs(clipR - r) > 0.25f) {
            clipPath = CouiContourShaderEngine.buildRoundedPath(w, h, r, r);
            clipW = w;
            clipH = h;
            clipR = r;
        }
    }

    @Override
    public boolean getPadding(Rect pad) {
        if (hasPadding) {
            pad.set(padding);
            return true;
        }
        return super.getPadding(pad);
    }

    @Override
    public void getOutline(Outline outline) {
        Rect b = getBounds();
        int left = b.left + inset.left;
        int top = b.top + inset.top;
        int right = b.right - inset.right;
        int bottom = b.bottom - inset.bottom;
        if (right > left && bottom > top) {
            int ow = right - left;
            int oh = bottom - top;
            if (role == ROLE_CIRCLE_PILL && ow <= Math.round(oh * 2.25f)) {
                int size = Math.min(Math.min(ow, oh), Math.round(43.5f * density));
                int cl = left + (ow - size) / 2;
                int ct = top + (oh - size) / 2;
                outline.setRoundRect(cl, ct, cl + size, ct + size, size * 0.5f);
            } else {
                float r = (role == ROLE_CIRCLE_PILL)
                        ? Math.min(ow, oh) * 0.5f
                        : Math.min(cornerRadiusPx, Math.min(ow, oh) * 0.5f);
                outline.setRoundRect(left, top, right, bottom, r);
            }
        } else {
            outline.setEmpty();
        }
    }

    @Override
    public void setAlpha(int alpha) {
        bitmapPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public int getAlpha() {
        return bitmapPaint.getAlpha();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        bitmapPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
