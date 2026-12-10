/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketTextStatusRenderer.java
// Java / Android API 26+ / Text-Only Aesthetic Locket / Quote Status 1080x1080 renderer & next-capture stager

package app.zaxor.extension.locket;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Pure-Canvas square {@code 1080x1080} Text-Only Aesthetic Locket renderer ("Đăng Locket Chỉ Có Chữ")
 * with 8 curated themes, custom emoji header, optional live clock pill, custom font integration,
 * gallery export ({@code DCIM/Locket} with {@code Pictures/Locket} fallback), and optional
 * 1-shot camera review staging so snapping or picking delivers the text card straight to Locket.
 */
@SuppressWarnings("unused")
public final class LocketTextStatusRenderer {

    public static final String THEME_MIDNIGHT_GOLD = "midnight_gold";
    public static final String THEME_IOS_NOTE = "ios_note";
    public static final String THEME_AURORA = "aurora";
    public static final String THEME_FROSTED_OBSIDIAN = "frosted_obsidian";
    public static final String THEME_SUNSET_PEACH = "sunset_peach";
    public static final String THEME_MATCHA_CREAM = "matcha_cream";
    public static final String THEME_CYBER_NEON = "cyber_neon";
    public static final String THEME_MINIMAL_SNOW = "minimal_snow";

    public static final String[] THEME_IDS = {
            THEME_MIDNIGHT_GOLD,
            THEME_IOS_NOTE,
            THEME_AURORA,
            THEME_FROSTED_OBSIDIAN,
            THEME_SUNSET_PEACH,
            THEME_MATCHA_CREAM,
            THEME_CYBER_NEON,
            THEME_MINIMAL_SNOW,
    };

    static final String PREF_TEXT_BODY = "lp_text_status_body";
    static final String PREF_TEXT_EMOJI = "lp_text_status_emoji";
    static final String PREF_TEXT_SIZE = "lp_text_status_size";
    static final String PREF_TEXT_ALIGN = "lp_text_status_align";

    public static final String EXPORT_PREFIX = "Locket_Status_";
    private static final long STAGED_TTL_MS = 120_000L;
    private static final Object STAGE_LOCK = new Object();
    private static Bitmap stagedPhoto;
    private static long stagedExpiresAtMs;

    private LocketTextStatusRenderer() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.TEXT_STATUS_STUDIO)
                && LocketPatchesSettings.isActive(LocketPatchFeature.TEXT_STATUS_STUDIO);
    }

    /** Stages a rendered text status bitmap for the next camera shutter (120 s TTL, 1-shot). */
    public static void stageNextCameraReview(Bitmap bitmap) {
        synchronized (STAGE_LOCK) {
            if (stagedPhoto != null && !stagedPhoto.isRecycled()) {
                stagedPhoto.recycle();
            }
            stagedPhoto = bitmap != null && !bitmap.isRecycled()
                    ? bitmap.copy(Bitmap.Config.ARGB_8888, false)
                    : null;
            stagedExpiresAtMs = stagedPhoto != null ? (System.currentTimeMillis() + STAGED_TTL_MS) : 0L;
        }
    }

    /** Returns {@code true} if a live staged text card is waiting for the next capture. */
    public static boolean hasStagedNextReview() {
        synchronized (STAGE_LOCK) {
            if (stagedPhoto == null || stagedPhoto.isRecycled()) {
                return false;
            }
            if (System.currentTimeMillis() > stagedExpiresAtMs) {
                stagedPhoto.recycle();
                stagedPhoto = null;
                stagedExpiresAtMs = 0L;
                return false;
            }
            return true;
        }
    }

    /** Atomically consumes the staged text card (or returns {@code null} if expired/empty). */
    public static Bitmap consumeStagedNextReview() {
        synchronized (STAGE_LOCK) {
            if (stagedPhoto == null || stagedPhoto.isRecycled()) {
                return null;
            }
            if (System.currentTimeMillis() > stagedExpiresAtMs) {
                stagedPhoto.recycle();
                stagedPhoto = null;
                stagedExpiresAtMs = 0L;
                return null;
            }
            Bitmap out = stagedPhoto;
            stagedPhoto = null;
            stagedExpiresAtMs = 0L;
            return out;
        }
    }

    public static void clearStagedNextReview() {
        synchronized (STAGE_LOCK) {
            if (stagedPhoto != null && !stagedPhoto.isRecycled()) {
                stagedPhoto.recycle();
            }
            stagedPhoto = null;
            stagedExpiresAtMs = 0L;
        }
    }

    public static String normalizeTheme(String raw) {
        if (raw == null) {
            return THEME_MIDNIGHT_GOLD;
        }
        String k = raw.trim().toLowerCase(Locale.US);
        for (String id : THEME_IDS) {
            if (id.equals(k)) {
                return id;
            }
        }
        return THEME_MIDNIGHT_GOLD;
    }

    public static int[] resolveThemeColors(String themeId) {
        // [bgStart, bgEnd, cardFill, textColor, accentColor]
        switch (normalizeTheme(themeId)) {
            case THEME_IOS_NOTE:
                return new int[]{0xFFFAF6EB, 0xFFF2E9D2, 0xCCFFFFFF, 0xFF1E1B16, 0xFFD99A00};
            case THEME_AURORA:
                return new int[]{0xFF0F2027, 0xFF2C5364, 0x33FFFFFF, 0xFFF6FAFF, 0xFF64FFDA};
            case THEME_FROSTED_OBSIDIAN:
                return new int[]{0xFF0A0A0D, 0xFF1A1B24, 0x26FFFFFF, 0xFFFFFFFF, 0xFFFFB800};
            case THEME_SUNSET_PEACH:
                return new int[]{0xFFFF7E5F, 0xFFFEB47B, 0x33FFFFFF, 0xFF22120D, 0xFFFFFFFF};
            case THEME_MATCHA_CREAM:
                return new int[]{0xFFDDE8C6, 0xFFB8CE96, 0x99FFFFFF, 0xFF1E2D16, 0xFF4A773C};
            case THEME_CYBER_NEON:
                return new int[]{0xFF120428, 0xFF320B5B, 0x2B00F5D4, 0xFFF7F5FF, 0xFF00F5D4};
            case THEME_MINIMAL_SNOW:
                return new int[]{0xFFF7F8FA, 0xFFE8ECF2, 0xFFFFFFFF, 0xFF111318, 0xFF4B5563};
            case THEME_MIDNIGHT_GOLD:
            default:
                return new int[]{0xFF111116, 0xFF241B0A, 0x22FFB800, 0xFFFFF8E6, 0xFFFFB800};
        }
    }

    /** Renders a crisp square text status card at {@code sizePx x sizePx} (default export: 1080). */
    public static Bitmap renderStatusCard(
            String rawText,
            String rawEmoji,
            String themeId,
            String sizePreset,
            String alignPreset,
            boolean showClockPill,
            int sizePx
    ) {
        int dim = Math.max(240, Math.min(2048, sizePx));
        String normTheme = normalizeTheme(themeId);
        int[] palette = resolveThemeColors(normTheme);
        int bgStart = palette[0];
        int bgEnd = palette[1];
        int cardFill = palette[2];
        int textColor = palette[3];
        int accentColor = palette[4];

        Bitmap bmp = Bitmap.createBitmap(dim, dim, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        // 1. Background gradient
        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setShader(new LinearGradient(0f, 0f, dim, dim, bgStart, bgEnd, Shader.TileMode.CLAMP));
        canvas.drawRect(0f, 0f, dim, dim, bgPaint);

        // 2. Subtle ambient decorative glows + iOS Note ruled lines when applicable
        if (THEME_IOS_NOTE.equals(normTheme)) {
            Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            linePaint.setColor(0x1A6B5B35);
            linePaint.setStrokeWidth(Math.max(1f, dim * 0.002f));
            float step = dim * 0.075f;
            for (float y = dim * 0.16f; y < dim * 0.90f; y += step) {
                canvas.drawLine(dim * 0.08f, y, dim * 0.92f, y, linePaint);
            }
        } else {
            Paint orbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            orbPaint.setColor((accentColor & 0x00FFFFFF) | 0x1F000000);
            canvas.drawCircle(dim * 0.84f, dim * 0.18f, dim * 0.28f, orbPaint);
            orbPaint.setColor((accentColor & 0x00FFFFFF) | 0x12000000);
            canvas.drawCircle(dim * 0.15f, dim * 0.85f, dim * 0.24f, orbPaint);
        }

        // 3. Frosted inner card surface
        float pad = dim * 0.085f;
        RectF cardRect = new RectF(pad, pad, dim - pad, dim - pad);
        Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardPaint.setColor(cardFill);
        float radius = dim * 0.06f;
        canvas.drawRoundRect(cardRect, radius, radius, cardPaint);

        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(Math.max(1.5f, dim * 0.003f));
        strokePaint.setColor((accentColor & 0x00FFFFFF) | 0x55000000);
        canvas.drawRoundRect(cardRect, radius, radius, strokePaint);

        // 4. Optional live clock pill at top-right inside safe mask area
        if (showClockPill) {
            String timeStr = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            Paint pillText = new Paint(Paint.ANTI_ALIAS_FLAG);
            pillText.setColor(textColor);
            pillText.setTextSize(dim * 0.031f);
            pillText.setTypeface(resolveTypeface(true));
            float tw = pillText.measureText(timeStr);
            float ph = dim * 0.056f;
            float pw = tw + dim * 0.055f;
            float px = cardRect.right - dim * 0.045f - pw;
            float py = cardRect.top + dim * 0.045f;
            RectF pillRect = new RectF(px, py, px + pw, py + ph);
            Paint pillBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            pillBg.setColor((accentColor & 0x00FFFFFF) | 0x33000000);
            canvas.drawRoundRect(pillRect, ph * 0.5f, ph * 0.5f, pillBg);
            Paint.FontMetrics fm = pillText.getFontMetrics();
            float baseline = pillRect.centerY() - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(timeStr, pillRect.centerX() - tw * 0.5f, baseline, pillText);
        }

        // 5. Emoji header badge + main text layout
        String emoji = rawEmoji != null ? rawEmoji.trim() : "";
        String body = (rawText != null && !rawText.trim().isEmpty())
                ? rawText.trim()
                : LocketI18n.tr("Hôm nay bạn thấy thế nào? ✨", "How are you feeling today? ✨");
        if (body.length() > 260) {
            body = body.substring(0, 260);
        }

        float sizeScale = resolveSizeScale(sizePreset);
        TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(textColor);
        tp.setTextSize(dim * 0.064f * sizeScale);
        tp.setTypeface(resolveTypeface(true));

        int maxTextWidth = Math.max(100, Math.round(cardRect.width() - dim * 0.13f));
        Layout.Alignment alignment = "left".equalsIgnoreCase(alignPreset)
                ? Layout.Alignment.ALIGN_NORMAL
                : Layout.Alignment.ALIGN_CENTER;

        StaticLayout layout = buildStaticLayout(body, tp, maxTextWidth, alignment);
        // Shrink text cleanly if layout exceeds vertical safe budget
        int maxTextHeight = Math.round(cardRect.height() * 0.62f);
        while (layout.getHeight() > maxTextHeight && tp.getTextSize() > dim * 0.028f) {
            tp.setTextSize(tp.getTextSize() * 0.90f);
            layout = buildStaticLayout(body, tp, maxTextWidth, alignment);
        }

        float emojiHeight = emoji.isEmpty() ? 0f : (dim * 0.115f);
        float totalBlockH = emojiHeight + layout.getHeight();
        float startY = cardRect.centerY() - totalBlockH * 0.5f;

        if (!emoji.isEmpty()) {
            Paint ep = new Paint(Paint.ANTI_ALIAS_FLAG);
            ep.setTextSize(dim * 0.082f);
            ep.setTextAlign(alignment == Layout.Alignment.ALIGN_NORMAL ? Paint.Align.LEFT : Paint.Align.CENTER);
            float ex = alignment == Layout.Alignment.ALIGN_NORMAL
                    ? (cardRect.left + dim * 0.065f)
                    : cardRect.centerX();
            canvas.drawText(emoji, ex, startY + dim * 0.075f, ep);
            startY += emojiHeight;
        }

        canvas.save();
        float textLeft = cardRect.left + (cardRect.width() - maxTextWidth) * 0.5f;
        canvas.translate(textLeft, startY);
        layout.draw(canvas);
        canvas.restore();

        // 6. Subtle bottom accent bar (safe above Locket caption pill)
        Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        barPaint.setColor((accentColor & 0x00FFFFFF) | 0xAA000000);
        float barW = dim * 0.14f;
        float barH = Math.max(3f, dim * 0.006f);
        float barY = cardRect.bottom - dim * 0.055f;
        canvas.drawRoundRect(
                new RectF(cardRect.centerX() - barW * 0.5f, barY, cardRect.centerX() + barW * 0.5f, barY + barH),
                barH * 0.5f, barH * 0.5f, barPaint);

        return bmp;
    }

    static float resolveSizeScale(String sizePreset) {
        if ("s".equalsIgnoreCase(sizePreset)) return 0.78f;
        if ("l".equalsIgnoreCase(sizePreset)) return 1.18f;
        if ("xl".equalsIgnoreCase(sizePreset)) return 1.38f;
        return 1.0f;
    }

    private static Typeface resolveTypeface(boolean bold) {
        try {
            Typeface custom = LocketCustomFontManager.resolveOverride(bold ? Typeface.BOLD : Typeface.NORMAL);
            if (custom != null) {
                return custom;
            }
        } catch (Throwable ignored) {
        }
        return bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT;
    }

    private static StaticLayout buildStaticLayout(
            String text,
            TextPaint paint,
            int width,
            Layout.Alignment align
    ) {
        return StaticLayout.Builder.obtain(text, 0, text.length(), paint, width)
                .setAlignment(align)
                .setLineSpacing(0f, 1.22f)
                .setIncludePad(false)
                .build();
    }

    /** Exports rendered square text status JPEG to {@code DCIM/Locket} (with {@code Pictures/Locket} fallback). */
    public static String exportToGallery(Context context, Bitmap bitmap) throws IOException {
        if (context == null || bitmap == null || bitmap.isRecycled()) {
            throw new IOException("Invalid bitmap or context");
        }
        String fileName = EXPORT_PREFIX
                + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".jpg";
        if (Build.VERSION.SDK_INT >= 29) {
            String[] folders = {
                    Environment.DIRECTORY_DCIM + "/Locket",
                    Environment.DIRECTORY_PICTURES + "/Locket"
            };
            IOException lastErr = null;
            for (String relPath : folders) {
                Uri inserted = null;
                try {
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                    cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                    cv.put(MediaStore.Images.Media.RELATIVE_PATH, relPath);
                    cv.put(MediaStore.Images.Media.IS_PENDING, 1);
                    inserted = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                    if (inserted == null) {
                        continue;
                    }
                    try (OutputStream out = context.getContentResolver().openOutputStream(inserted)) {
                        if (out == null || !bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)) {
                            throw new IOException("JPEG compress failed");
                        }
                    }
                    ContentValues done = new ContentValues();
                    done.put(MediaStore.Images.Media.IS_PENDING, 0);
                    context.getContentResolver().update(inserted, done, null, null);
                    return relPath + "/" + fileName;
                } catch (Throwable t) {
                    if (inserted != null) {
                        try {
                            context.getContentResolver().delete(inserted, null, null);
                        } catch (Throwable ignored) {
                        }
                    }
                    lastErr = t instanceof IOException ? (IOException) t : new IOException(t.getMessage(), t);
                }
            }
            throw lastErr != null ? lastErr : new IOException("MediaStore insert failed");
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Locket");
        if (!dir.exists() && !dir.mkdirs()) {
            dir = new File(context.getFilesDir(), "zaxor_exports");
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        File dest = new File(dir, fileName);
        try (FileOutputStream fos = new FileOutputStream(dest)) {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, fos)) {
                throw new IOException("JPEG compress failed");
            }
        }
        return dest.getAbsolutePath();
    }
}
