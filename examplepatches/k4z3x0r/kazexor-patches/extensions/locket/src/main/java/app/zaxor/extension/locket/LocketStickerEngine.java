/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketStickerEngine.java
// Java / Android API 26+ / Procedural VN & Film Sticker Pack + SAF Transparent PNG Cutout Transform Engine

package app.zaxor.extension.locket;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;

import java.io.InputStream;

/**
 * Interactive sticker & transparent PNG cutout engine integrated into {@link LocketPhotoEditorDialog}.
 * Provides 12 built-in procedural Film/VN badge stickers plus SAF transparent PNG import with
 * interactive 2D drag, scale ({@code 0.35x..2.8x}), and rotation ({@code -180..+180 deg}) transforms.
 */
@SuppressWarnings("unused")
public final class LocketStickerEngine {

    public static final String[][] BUILTIN_STICKERS = {
            {"rec_dot", "● REC", "#E53935", "#FFFFFF"},
            {"washi_gold", "✦ MEMORY ✦", "#FFD54F", "#1B1606"},
            {"barcode_35", "║▌║█║ 35MM", "#FFFFFF", "#121212"},
            {"kodak_400", "KODAK 400", "#FFB300", "#1A1200"},
            {"love_heart", "♥ LOVE YOU", "#FF4081", "#FFFFFF"},
            {"tra_sua", "🧋 TRÀ SỮA", "#D7A86E", "#1E1208"},
            {"di_ngu", "🌙 ĐI NGỦ", "#3F51B5", "#FFFFFF"},
            {"chill_vibe", "✨ CHILL", "#26A69A", "#FFFFFF"},
            {"no_filter", "NO FILTER", "#212121", "#FFB800"},
            {"vip_star", "★ VIP ONLY", "#FFB800", "#111111"},
            {"saigon", "📍 SÀI GÒN", "#FF7043", "#FFFFFF"},
            {"hanoi", "📍 HÀ NỘI", "#5C6BC0", "#FFFFFF"},
    };

    public static final class StickerItem {
        public final String id;
        public final String label;
        public final int bgColor;
        public final int fgColor;
        public final Bitmap customPng; // nullable for procedural badge stickers
        public float normX;            // [0..1]
        public float normY;            // [0..1]
        public float scale;            // [0.35..2.8]
        public float rotationDeg;      // [-180..+180]

        public StickerItem(String id, String label, int bgColor, int fgColor, Bitmap customPng,
                           float normX, float normY, float scale, float rotationDeg) {
            this.id = id;
            this.label = label;
            this.bgColor = bgColor;
            this.fgColor = fgColor;
            this.customPng = customPng;
            this.normX = clamp(normX, 0.05f, 0.95f);
            this.normY = clamp(normY, 0.05f, 0.95f);
            this.scale = clamp(scale, 0.35f, 2.8f);
            this.rotationDeg = normalizeAngle(rotationDeg);
        }

        public void applyTransformDelta(float dxNorm, float dyNorm, float scaleFactor, float dRotDeg) {
            this.normX = clamp(this.normX + dxNorm, 0.04f, 0.96f);
            this.normY = clamp(this.normY + dyNorm, 0.04f, 0.96f);
            this.scale = clamp(this.scale * scaleFactor, 0.35f, 2.8f);
            this.rotationDeg = normalizeAngle(this.rotationDeg + dRotDeg);
        }
    }

    private LocketStickerEngine() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.STICKER_OVERLAY_EDITOR)
                && LocketPatchesSettings.isActive(LocketPatchFeature.STICKER_OVERLAY_EDITOR);
    }

    public static StickerItem createBuiltinSticker(int index) {
        int safe = Math.max(0, Math.min(BUILTIN_STICKERS.length - 1, index));
        String[] spec = BUILTIN_STICKERS[safe];
        return new StickerItem(
                spec[0],
                spec[1],
                Color.parseColor(spec[2]),
                Color.parseColor(spec[3]),
                null,
                0.5f,
                0.35f,
                1.0f,
                safe % 2 == 0 ? -4f : 4f
        );
    }

    /** Safely decodes a transparent PNG / WebP sticker from an open InputStream with pixel-bomb & 16 MB guards. */
    public static Bitmap decodeStickerStream(InputStream in, int maxDimPx) {
        if (in == null) {
            return null;
        }
        int cap = Math.max(128, Math.min(768, maxDimPx));
        try {
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream(8192);
            byte[] buf = new byte[16384];
            int total = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > 16 * 1024 * 1024) {
                    throw new java.io.IOException("Sticker exceeds 16 MB limit");
                }
                baos.write(buf, 0, n);
            }
            byte[] bytes = baos.toByteArray();
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0
                    || bounds.outWidth > 16384 || bounds.outHeight > 16384
                    || (long) bounds.outWidth * (long) bounds.outHeight > 64_000_000L) {
                return null;
            }
            int sample = 1;
            while ((bounds.outWidth / sample) > cap || (bounds.outHeight / sample) > cap) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
            if (raw == null) return null;
            int maxSide = Math.max(raw.getWidth(), raw.getHeight());
            if (maxSide > cap) {
                float ratio = (float) cap / maxSide;
                Bitmap scaled = Bitmap.createScaledBitmap(
                        raw,
                        Math.max(1, Math.round(raw.getWidth() * ratio)),
                        Math.max(1, Math.round(raw.getHeight() * ratio)),
                        true
                );
                if (scaled != raw) {
                    raw.recycle();
                }
                return scaled;
            }
            return raw;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("StickerEngine", "Failed decoding sticker stream: " + t.getMessage());
            return null;
        }
    }

    /** Safely decodes a transparent PNG / WebP sticker from a SAF URI capped to {@code maxDimPx}. */
    public static Bitmap decodeStickerUri(Context context, Uri uri, int maxDimPx) {
        if (context == null || uri == null) {
            return null;
        }
        try (InputStream is = context.getContentResolver().openInputStream(uri)) {
            return decodeStickerStream(is, maxDimPx);
        } catch (Throwable t) {
            LocketPatchesLogger.warn("StickerEngine", "Failed decoding sticker URI: " + t.getMessage());
            return null;
        }
    }

    /** Renders a single sticker onto {@code canvas} with its position, scale, and rotation matrix. */
    public static void drawSticker(Canvas canvas, StickerItem item, int canvasW, int canvasH, boolean selected) {
        if (canvas == null || item == null || canvasW <= 0 || canvasH <= 0) {
            return;
        }
        float cx = item.normX * canvasW;
        float cy = item.normY * canvasH;
        canvas.save();
        canvas.translate(cx, cy);
        canvas.rotate(item.rotationDeg);

        float halfW;
        float halfH;
        if (item.customPng != null && !item.customPng.isRecycled()) {
            float targetMax = Math.min(canvasW, canvasH) * 0.28f * item.scale;
            int bw = item.customPng.getWidth();
            int bh = item.customPng.getHeight();
            float ratio = targetMax / Math.max(1, Math.max(bw, bh));
            halfW = bw * ratio * 0.5f;
            halfH = bh * ratio * 0.5f;
            Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            canvas.drawBitmap(item.customPng, null, new RectF(-halfW, -halfH, halfW, halfH), bmpPaint);
        } else {
            Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
            tp.setColor(item.fgColor);
            tp.setTextSize(Math.min(canvasW, canvasH) * 0.044f * item.scale);
            tp.setTypeface(Typeface.DEFAULT_BOLD);
            tp.setTextAlign(Paint.Align.CENTER);
            float tw = tp.measureText(item.label);
            float padX = tp.getTextSize() * 0.58f;
            float padY = tp.getTextSize() * 0.34f;
            halfW = tw * 0.5f + padX;
            halfH = tp.getTextSize() * 0.55f + padY;

            RectF bgRect = new RectF(-halfW, -halfH, halfW, halfH);
            Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            bgPaint.setColor(item.bgColor);
            if ("washi_gold".equals(item.id)) {
                bgPaint.setAlpha(222);
                canvas.drawRect(bgRect, bgPaint);
            } else {
                float corner = "barcode_35".equals(item.id) ? (halfH * 0.28f) : (halfH * 0.72f);
                canvas.drawRoundRect(bgRect, corner, corner, bgPaint);
                Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
                border.setStyle(Paint.Style.STROKE);
                border.setStrokeWidth(Math.max(1.5f, Math.min(canvasW, canvasH) * 0.003f));
                border.setColor(0x55FFFFFF);
                canvas.drawRoundRect(bgRect, corner, corner, border);
            }
            Paint.FontMetrics fm = tp.getFontMetrics();
            float baseline = -(fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(item.label, 0f, baseline, tp);
        }

        if (selected) {
            Paint sel = new Paint(Paint.ANTI_ALIAS_FLAG);
            sel.setStyle(Paint.Style.STROKE);
            sel.setStrokeWidth(Math.max(2f, Math.min(canvasW, canvasH) * 0.004f));
            sel.setColor(0xFFFFB800);
            float pad = Math.min(canvasW, canvasH) * 0.012f;
            canvas.drawRoundRect(
                    new RectF(-halfW - pad, -halfH - pad, halfW + pad, halfH + pad),
                    pad, pad, sel);
        }
        canvas.restore();
    }

    /** Returns normalized hit-test distance score ({@code true} if tap hits sticker bounds). */
    public static boolean hitTest(StickerItem item, float tapNormX, float tapNormY) {
        if (item == null) return false;
        float dx = tapNormX - item.normX;
        float dy = tapNormY - item.normY;
        float hitRadius = 0.14f * Math.max(0.75f, item.scale);
        return (dx * dx + dy * dy) <= (hitRadius * hitRadius);
    }

    private static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private static float normalizeAngle(float deg) {
        float a = deg % 360f;
        if (a > 180f) a -= 360f;
        if (a < -180f) a += 360f;
        return a;
    }
}
