/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketStoryCardRenderer.java
// Java / Android API 26+ / 9:16 Instagram & TikTok Aesthetic Story Card renderer & exporter

package app.zaxor.extension.locket;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Renders crisp 9:16 vertical ({@code 1080x1920} export or fast preview scale) Instagram/TikTok
 * Story cards from any Locket Moment photo with zero stock watermarks and 5 curated themes.
 */
@SuppressWarnings("unused")
public final class LocketStoryCardRenderer {

    public static final String THEME_FROSTED_GLASS = "frosted_glass";
    public static final String THEME_AMOLED_MIDNIGHT = "amoled_midnight";
    public static final String THEME_POLAROID_STORY = "polaroid_story";
    public static final String THEME_LEICA_EDITORIAL = "leica_editorial";
    public static final String THEME_NEON_ACCENT = "neon_accent";

    public static final String[] ALL_THEMES = {
            THEME_FROSTED_GLASS,
            THEME_AMOLED_MIDNIGHT,
            THEME_POLAROID_STORY,
            THEME_LEICA_EDITORIAL,
            THEME_NEON_ACCENT,
    };

    public static final String PREF_STORY_HANDLE = "lp_story_handle";
    public static final int EXPORT_WIDTH = 1080;
    public static final int EXPORT_HEIGHT = 1920;

    private LocketStoryCardRenderer() {
    }

    public static boolean isFeatureActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.STORY_CARD_STUDIO)
                && LocketPatchesSettings.isActive(LocketPatchFeature.STORY_CARD_STUDIO);
    }

    public static String normalizeTheme(String raw) {
        if (raw != null) {
            for (String t : ALL_THEMES) {
                if (t.equals(raw)) {
                    return t;
                }
            }
        }
        return THEME_FROSTED_GLASS;
    }

    public static String themeDisplayName(String themeId, boolean vi) {
        String id = normalizeTheme(themeId);
        if (THEME_AMOLED_MIDNIGHT.equals(id)) return vi ? "AMOLED Đêm" : "AMOLED Midnight";
        if (THEME_POLAROID_STORY.equals(id)) return "Polaroid Story";
        if (THEME_LEICA_EDITORIAL.equals(id)) return "Leica Editorial";
        if (THEME_NEON_ACCENT.equals(id)) return vi ? "Neon Điểm Nhấn" : "Neon Accent";
        return vi ? "Kính Mờ Frosted" : "Frosted Glass";
    }

    /** Computes centered square card rect {@code [left, top, right, bottom]} on a 9:16 story canvas. */
    public static float[] computeCardRect(int canvasW, int canvasH) {
        float side = canvasW * 0.84f;
        float left = (canvasW - side) * 0.5f;
        float top = canvasH * 0.245f;
        return new float[]{left, top, left + side, top + side};
    }

    /** Renders a complete 9:16 Story card at the requested dimensions (e.g. 540x960 preview or 1080x1920 export). */
    public static Bitmap renderStoryCard(
            Bitmap photo,
            String themeId,
            String caption,
            String handle,
            String dateLabel,
            int outW,
            int outH
    ) {
        if (photo == null || photo.isRecycled() || outW <= 0 || outH <= 0) {
            return null;
        }
        Bitmap swPhoto = photo;
        if (Build.VERSION.SDK_INT >= 26 && photo.getConfig() == Bitmap.Config.HARDWARE) {
            swPhoto = photo.copy(Bitmap.Config.ARGB_8888, false);
            if (swPhoto == null) {
                return null;
            }
        }
        try {
            return renderStoryCardInternal(swPhoto, themeId, caption, handle, dateLabel, outW, outH);
        } finally {
            if (swPhoto != photo && !swPhoto.isRecycled()) {
                swPhoto.recycle();
            }
        }
    }

    private static Bitmap renderStoryCardInternal(
            Bitmap photo,
            String themeId,
            String caption,
            String handle,
            String dateLabel,
            int outW,
            int outH
    ) {
        String theme = normalizeTheme(themeId);
        int accent = LocketAccentColorEngine.getActiveAccentArgb();
        Bitmap out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

        boolean lightPaper = THEME_POLAROID_STORY.equals(theme);

        // 1. Background layer
        if (THEME_FROSTED_GLASS.equals(theme)) {
            Bitmap blur = buildBlurredBackdrop(photo, 72, 128, 7);
            if (blur != null) {
                try {
                    c.drawBitmap(blur, null, new Rect(0, 0, outW, outH), imgPaint);
                } finally {
                    if (!blur.isRecycled()) blur.recycle();
                }
            } else {
                c.drawColor(0xFF121318);
            }
            Paint scrim = new Paint();
            scrim.setShader(new LinearGradient(
                    0f, 0f, 0f, outH,
                    new int[]{0x8808080C, 0x5508080C, 0xAA08080C},
                    new float[]{0f, 0.5f, 1f},
                    Shader.TileMode.CLAMP
            ));
            c.drawRect(0f, 0f, outW, outH, scrim);
        } else if (THEME_AMOLED_MIDNIGHT.equals(theme)) {
            c.drawColor(0xFF000000);
            Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
            glow.setShader(new RadialGradient(
                    outW * 0.5f, outH * 0.44f, outW * 0.78f,
                    new int[]{(accent & 0x00FFFFFF) | 0x2E000000, 0x00000000},
                    new float[]{0f, 1f},
                    Shader.TileMode.CLAMP
            ));
            c.drawRect(0f, 0f, outW, outH, glow);
        } else if (lightPaper) {
            c.drawColor(0xFFF5F1E9);
        } else if (THEME_LEICA_EDITORIAL.equals(theme)) {
            c.drawColor(0xFF0D0E12);
        } else {
            // Neon Accent
            Paint bg = new Paint();
            int darkTint = (accent & 0x00FFFFFF) | 0x26000000;
            bg.setShader(new LinearGradient(
                    0f, 0f, outW, outH,
                    new int[]{0xFF090814, 0xFF141128, 0xFF07070D},
                    null, Shader.TileMode.CLAMP
            ));
            c.drawRect(0f, 0f, outW, outH, bg);
            Paint halo = new Paint(Paint.ANTI_ALIAS_FLAG);
            halo.setShader(new RadialGradient(
                    outW * 0.5f, outH * 0.45f, outW * 0.72f,
                    new int[]{darkTint, 0x00000000},
                    null, Shader.TileMode.CLAMP
            ));
            c.drawRect(0f, 0f, outW, outH, halo);
        }

        // 2. Top header brand / date strip
        Paint headerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        headerPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        headerPaint.setTextSize(outW * 0.028f);
        headerPaint.setLetterSpacing(0.14f);
        headerPaint.setTextAlign(Paint.Align.CENTER);
        headerPaint.setColor(lightPaper ? 0x9926221E : 0xB8FFFFFF);
        String resolvedDate = (dateLabel != null && !dateLabel.trim().isEmpty())
                ? dateLabel.trim()
                : new SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.US).format(new Date()).toUpperCase(Locale.US);
        c.drawText(resolvedDate, outW * 0.5f, outH * 0.175f, headerPaint);

        // 3. Main rounded square card
        float[] card = computeCardRect(outW, outH);
        RectF cardRect = new RectF(card[0], card[1], card[2], card[3]);
        float cornerR = lightPaper ? outW * 0.028f : outW * 0.088f;

        if (lightPaper) {
            RectF polaroidFrame = new RectF(
                    cardRect.left - outW * 0.036f,
                    cardRect.top - outW * 0.036f,
                    cardRect.right + outW * 0.036f,
                    cardRect.bottom + outW * 0.175f
            );
            Paint sh = new Paint(Paint.ANTI_ALIAS_FLAG);
            sh.setColor(0x24000000);
            c.drawRoundRect(
                    new RectF(polaroidFrame.left, polaroidFrame.top + outW * 0.014f,
                            polaroidFrame.right, polaroidFrame.bottom + outW * 0.014f),
                    outW * 0.032f, outW * 0.032f, sh
            );
            Paint frameBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            frameBg.setColor(0xFFFFFFFF);
            c.drawRoundRect(polaroidFrame, outW * 0.032f, outW * 0.032f, frameBg);
        } else {
            Paint cardShadow = new Paint(Paint.ANTI_ALIAS_FLAG);
            cardShadow.setColor(0x66000000);
            c.drawRoundRect(
                    new RectF(cardRect.left, cardRect.top + outW * 0.016f,
                            cardRect.right, cardRect.bottom + outW * 0.016f),
                    cornerR, cornerR, cardShadow
            );
        }

        // Photo inside clipped card
        c.save();
        Path clip = new Path();
        clip.addRoundRect(cardRect, cornerR, cornerR, Path.Direction.CW);
        c.clipPath(clip);
        drawCenterCropSquare(c, photo, cardRect, imgPaint);
        c.restore();

        // Card border accent
        if (THEME_NEON_ACCENT.equals(theme) || THEME_AMOLED_MIDNIGHT.equals(theme)) {
            Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
            border.setStyle(Paint.Style.STROKE);
            border.setStrokeWidth(Math.max(3f, outW * (THEME_NEON_ACCENT.equals(theme) ? 0.0065f : 0.003f)));
            border.setColor(THEME_NEON_ACCENT.equals(theme) ? accent : 0x38FFFFFF);
            c.drawRoundRect(cardRect, cornerR, cornerR, border);
        } else if (THEME_LEICA_EDITORIAL.equals(theme)) {
            Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
            dot.setColor(0xFFE31D2B);
            c.drawCircle(cardRect.left + outW * 0.028f, cardRect.top - outW * 0.038f, outW * 0.014f, dot);
            Paint leicaTxt = new Paint(Paint.ANTI_ALIAS_FLAG);
            leicaTxt.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            leicaTxt.setColor(0xE6FFFFFF);
            leicaTxt.setTextSize(outW * 0.026f);
            leicaTxt.setLetterSpacing(0.08f);
            c.drawText("LOCKET ARCHIVE • 35MM", cardRect.left + outW * 0.058f, cardRect.top - outW * 0.029f, leicaTxt);
        }

        // 4. Clean multi-line wrapped caption pill (below card or on Polaroid chin)
        String cleanCaption = caption == null ? "" : caption.trim();
        if (!cleanCaption.isEmpty()) {
            TextPaint capPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            capPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            capPaint.setTextSize(outW * 0.036f);
            int maxTextW = Math.max(120, Math.round(outW - Math.max(outW * 0.13f, 140f * (outW / 1080f))));
            StaticLayout capLayout = StaticLayout.Builder.obtain(cleanCaption, 0, cleanCaption.length(), capPaint, maxTextW)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setMaxLines(2)
                    .setEllipsize(TextUtils.TruncateAt.END)
                    .build();
            float measuredMaxLine = 0f;
            for (int li = 0; li < capLayout.getLineCount(); li++) {
                measuredMaxLine = Math.max(measuredMaxLine, capLayout.getLineWidth(li));
            }
            if (lightPaper) {
                capPaint.setColor(0xE6221F1C);
                float chinCenterY = cardRect.bottom + outW * 0.088f;
                c.save();
                c.translate((outW - maxTextW) * 0.5f, chinCenterY - capLayout.getHeight() * 0.5f);
                capLayout.draw(c);
                c.restore();
            } else {
                float pillPadX = outW * 0.055f;
                float pillPadY = outW * 0.024f;
                float pillH = Math.max(outW * 0.095f, capLayout.getHeight() + pillPadY * 2f);
                float pillTop = cardRect.bottom + outW * 0.044f;
                float pillW = Math.min(outW * 0.88f, measuredMaxLine + pillPadX * 2f);
                RectF pill = new RectF(
                        (outW - pillW) * 0.5f, pillTop,
                        (outW + pillW) * 0.5f, pillTop + pillH
                );
                float cornerRadius = Math.min(pillH * 0.5f, outW * 0.052f);
                Paint pillBg = new Paint(Paint.ANTI_ALIAS_FLAG);
                pillBg.setColor(0x52FFFFFF);
                c.drawRoundRect(pill, cornerRadius, cornerRadius, pillBg);
                Paint pillBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
                pillBorder.setStyle(Paint.Style.STROKE);
                pillBorder.setStrokeWidth(Math.max(1.5f, outW * 0.002f));
                pillBorder.setColor(0x44FFFFFF);
                c.drawRoundRect(pill, cornerRadius, cornerRadius, pillBorder);

                capPaint.setColor(0xFFFFFFFF);
                c.save();
                c.translate((outW - maxTextW) * 0.5f, pill.centerY() - capLayout.getHeight() * 0.5f);
                capLayout.draw(c);
                c.restore();
            }
        }

        // 5. Subtle sender / branding footer pill
        String cleanHandle = handle == null ? "" : handle.trim();
        String footerText = cleanHandle.isEmpty() ? "LOCKET MOMENT" : cleanHandle;
        Paint footerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        footerPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        footerPaint.setTextSize(outW * 0.030f);
        footerPaint.setTextAlign(Paint.Align.CENTER);
        footerPaint.setColor(lightPaper ? 0x8026221E : 0xB0FFFFFF);
        c.drawText(footerText, outW * 0.5f, outH * 0.875f, footerPaint);

        return out;
    }

    private static void drawCenterCropSquare(Canvas c, Bitmap src, RectF dst, Paint paint) {
        int sw = src.getWidth();
        int sh = src.getHeight();
        int side = Math.min(sw, sh);
        int ox = (sw - side) / 2;
        int oy = (sh - side) / 2;
        c.drawBitmap(src, new Rect(ox, oy, ox + side, oy + side), dst, paint);
    }

    private static Bitmap buildBlurredBackdrop(Bitmap src, int w, int h, int radius) {
        Bitmap small = Bitmap.createScaledBitmap(src, w, h, true);
        try {
            int[] px = new int[w * h];
            int[] tmp = new int[w * h];
            small.getPixels(px, 0, w, 0, 0, w, h);
            for (int pass = 0; pass < 2; pass++) {
                blurH(px, tmp, w, h, radius);
                blurV(tmp, px, w, h, radius);
            }
            small.setPixels(px, 0, w, 0, 0, w, h);
            return small;
        } catch (Throwable t) {
            if (!small.isRecycled()) small.recycle();
            return null;
        }
    }

    private static void blurH(int[] src, int[] dst, int w, int h, int r) {
        int div = r * 2 + 1;
        for (int y = 0; y < h; y++) {
            int row = y * w;
            int sr = 0, sg = 0, sb = 0;
            for (int i = -r; i <= r; i++) {
                int c = src[row + Math.max(0, Math.min(w - 1, i))];
                sr += (c >> 16) & 0xFF;
                sg += (c >> 8) & 0xFF;
                sb += c & 0xFF;
            }
            for (int x = 0; x < w; x++) {
                dst[row + x] = 0xFF000000 | ((sr / div) << 16) | ((sg / div) << 8) | (sb / div);
                int rm = src[row + Math.max(0, Math.min(w - 1, x - r))];
                int ad = src[row + Math.max(0, Math.min(w - 1, x + r + 1))];
                sr += ((ad >> 16) & 0xFF) - ((rm >> 16) & 0xFF);
                sg += ((ad >> 8) & 0xFF) - ((rm >> 8) & 0xFF);
                sb += (ad & 0xFF) - (rm & 0xFF);
            }
        }
    }

    private static void blurV(int[] src, int[] dst, int w, int h, int r) {
        int div = r * 2 + 1;
        for (int x = 0; x < w; x++) {
            int sr = 0, sg = 0, sb = 0;
            for (int i = -r; i <= r; i++) {
                int c = src[Math.max(0, Math.min(h - 1, i)) * w + x];
                sr += (c >> 16) & 0xFF;
                sg += (c >> 8) & 0xFF;
                sb += c & 0xFF;
            }
            for (int y = 0; y < h; y++) {
                dst[y * w + x] = 0xFF000000 | ((sr / div) << 16) | ((sg / div) << 8) | (sb / div);
                int rm = src[Math.max(0, Math.min(h - 1, y - r)) * w + x];
                int ad = src[Math.max(0, Math.min(h - 1, y + r + 1)) * w + x];
                sr += ((ad >> 16) & 0xFF) - ((rm >> 16) & 0xFF);
                sg += ((ad >> 8) & 0xFF) - ((rm >> 8) & 0xFF);
                sb += (ad & 0xFF) - (rm & 0xFF);
            }
        }
    }

    /** Exports the rendered 1080x1920 Story card JPEG into {@code DCIM/Locket/} and returns its Uri. */
    public static Uri exportStoryCard(Context context, Bitmap card) {
        if (context == null || card == null || card.isRecycled()) {
            return null;
        }
        String fileName = "Locket_Story_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".jpg";
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Uri uri = insertAndWriteStoryCard(context, fileName, Environment.DIRECTORY_DCIM + "/Locket", card);
                if (uri == null) {
                    uri = insertAndWriteStoryCard(context, fileName, Environment.DIRECTORY_PICTURES + "/Locket", card);
                }
                return uri;
            }
            // API 26-28: insert via MediaStore so returned URI is content:// (avoids FileUriExposedException on ACTION_SEND).
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            Uri uri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri != null) {
                try (OutputStream os = context.getContentResolver().openOutputStream(uri)) {
                    if (os != null && card.compress(Bitmap.CompressFormat.JPEG, 95, os)) {
                        return uri;
                    }
                }
                context.getContentResolver().delete(uri, null, null);
            }
            return null;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("StoryCard", "Export failed: " + t.getMessage());
            return null;
        }
    }

    private static Uri insertAndWriteStoryCard(Context context, String fileName, String relPath, Bitmap card) {
        Uri uri = null;
        try {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            cv.put(MediaStore.Images.Media.RELATIVE_PATH, relPath);
            cv.put(MediaStore.Images.Media.IS_PENDING, 1);
            uri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) return null;
            try (OutputStream os = context.getContentResolver().openOutputStream(uri)) {
                if (os == null || !card.compress(Bitmap.CompressFormat.JPEG, 95, os)) {
                    context.getContentResolver().delete(uri, null, null);
                    return null;
                }
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Images.Media.IS_PENDING, 0);
            context.getContentResolver().update(uri, done, null, null);
            return uri;
        } catch (Throwable t) {
            if (uri != null) {
                try {
                    context.getContentResolver().delete(uri, null, null);
                } catch (Throwable ignored) {
                }
            }
            return null;
        }
    }
}
