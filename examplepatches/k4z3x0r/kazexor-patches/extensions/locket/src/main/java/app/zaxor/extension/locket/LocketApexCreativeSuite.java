/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketApexCreativeSuite.java
// Java / Android API 26+ / Clean-room Pro Camera Color FX (Color Pop HSL, Black Mist 1/4 + KiraKira,
// Golden Hour/Window Blinds/Rainbow Prism, 4 Skin-Tone Presets, Polaroid All-in-One + 7 VIP Frames)
// and Utility Engines (Live Now-Playing Auto-Card, Safe Auto Cache Cleaner, Per-Friend EXIF Organizer,
// Smart Widget Night Battery Guard).

package app.zaxor.extension.locket;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@SuppressWarnings("unused")
public final class LocketApexCreativeSuite {

    // 4 Signature Skin-Tone Presets
    public static final String TONE_K_BEAUTY = "K_BEAUTY_PORCELAIN";
    public static final String TONE_JAPANESE_MILK = "JAPANESE_MILK";
    public static final String TONE_HONG_KONG_1997 = "HONG_KONG_1997";
    public static final String TONE_MOODY_COFFEE = "MOODY_COFFEE";

    // 3 Lighting FX Modes
    public static final String LIGHT_GOLDEN_HOUR = "GOLDEN_HOUR";
    public static final String LIGHT_WINDOW_BLINDS = "WINDOW_BLINDS";
    public static final String LIGHT_RAINBOW_PRISM = "RAINBOW_PRISM";

    // 7 VIP Polaroid / Widget Frames
    public static final String FRAME_CLASSIC = "CLASSIC";
    public static final String FRAME_20_10 = "VIETNAM_20_10";
    public static final String FRAME_ROYAL_GOLD = "ROYAL_GOLD_VIP";
    public static final String FRAME_HALLOWEEN = "HALLOWEEN_SPOOKY";
    public static final String FRAME_CHRISTMAS = "MERRY_CHRISTMAS";
    public static final String FRAME_VALENTINE = "SWEET_VALENTINE";
    public static final String FRAME_CYBERPUNK = "CYBERPUNK_NEON";
    public static final String FRAME_MIDAUTUMN = "MIDAUTUMN_FESTIVAL";
    public static final String FRAME_CUSTOM_UPLOAD = "CUSTOM_UPLOAD";

    private static final String CUSTOM_WIDGET_FRAME_FILE = "zaxor_custom_widget_frame.png";
    private static final String KEY_PRIVATE_POSTING = "lp_apex_private_posting";

    private LocketApexCreativeSuite() {
    }

    // ── 1. Color Pop / HSL Selective Color ───────────────────────────────────

    /**
     * Pure pixel helper: keeps pixels within {@code toleranceDeg} of {@code targetHueDeg} saturated
     * while desaturating all other pixels by {@code strength} (0..1).
     */
    public static int applyColorPopPixel(int argb, float targetHueDeg, float toleranceDeg, float strength) {
        float s = clamp01(strength);
        if (s <= 0.001f) return argb;
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;

        float[] hsv = rgbToHsv(r, g, b);
        float diff = Math.abs(hsv[0] - normalizeHue(targetHueDeg));
        if (diff > 180f) diff = 360f - diff;
        if (diff <= Math.max(5f, toleranceDeg) && hsv[1] >= 0.12f) {
            return argb;
        }
        int lum = Math.round(0.299f * r + 0.587f * g + 0.114f * b);
        int nr = Math.round(r + (lum - r) * s);
        int ng = Math.round(g + (lum - g) * s);
        int nb = Math.round(b + (lum - b) * s);
        return (a << 24) | (clamp255(nr) << 16) | (clamp255(ng) << 8) | clamp255(nb);
    }

    public static Bitmap applyColorPopSelective(Bitmap src, float targetHueDeg, float toleranceDeg, float strength) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return src;
        int w = src.getWidth();
        int h = src.getHeight();
        int[] pixels = new int[w * h];
        src.getPixels(pixels, 0, w, 0, 0, w, h);
        for (int i = 0; i < pixels.length; i++) {
            pixels[i] = applyColorPopPixel(pixels[i], targetHueDeg, toleranceDeg, strength);
        }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(pixels, 0, w, 0, 0, w, h);
        return out;
    }

    // ── 2. Black Mist 1/4 Cinematic Halation + KiraKira Star Sparkle ─────────

    public static Bitmap applyBlackMistAndKiraKira(Bitmap src, float mistStrength, float sparkleStrength) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return src;
        float mist = clamp01(mistStrength);
        float sparkle = clamp01(sparkleStrength);
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(out);
        int w = out.getWidth();
        int h = out.getHeight();

        // Black Mist 1/4: soft warm halation lift on shadows/highlights
        if (mist > 0.01f) {
            Paint mistPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            float lift = mist * 16f;
            float contrast = 1.0f - (mist * 0.08f);
            ColorMatrix cm = new ColorMatrix(new float[]{
                    contrast, 0, 0, 0, lift,
                    0, contrast, 0, 0, lift * 0.95f,
                    0, 0, contrast, 0, lift * 0.85f,
                    0, 0, 0, 1, 0
            });
            mistPaint.setColorFilter(new ColorMatrixColorFilter(cm));
            canvas.drawBitmap(src, 0, 0, mistPaint);
        }

        // KiraKira Star Sparkle: sample bright specular peaks and draw crisp 4-point diffraction stars
        if (sparkle > 0.01f) {
            int step = Math.max(12, Math.min(w, h) / 28);
            Paint starPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            starPaint.setStrokeCap(Paint.Cap.ROUND);
            int starsDrawn = 0;
            for (int y = step; y < h - step && starsDrawn < 18; y += step) {
                for (int x = step; x < w - step && starsDrawn < 18; x += step) {
                    int px = src.getPixel(x, y);
                    int r = (px >>> 16) & 0xFF;
                    int g = (px >>> 8) & 0xFF;
                    int b = px & 0xFF;
                    int lum = (r * 3 + g * 6 + b) / 10;
                    if (lum >= 242) {
                        float arm = Math.max(8f, Math.min(w, h) * 0.028f * sparkle);
                        int alpha = Math.round(190f * sparkle);
                        starPaint.setColor(Color.argb(alpha, 255, 250, 235));
                        starPaint.setStrokeWidth(Math.max(1.5f, arm * 0.14f));
                        canvas.drawLine(x - arm, y, x + arm, y, starPaint);
                        canvas.drawLine(x, y - arm, x, y + arm, starPaint);
                        float diag = arm * 0.55f;
                        starPaint.setColor(Color.argb(alpha / 2, 255, 240, 220));
                        canvas.drawLine(x - diag, y - diag, x + diag, y + diag, starPaint);
                        canvas.drawLine(x - diag, y + diag, x + diag, y - diag, starPaint);
                        starsDrawn++;
                    }
                }
            }
        }
        return out;
    }

    // ── 3. Golden Hour Sunlight, Window Blinds Shadow & Rainbow Prism ────────

    public static Bitmap applyGoldenHourAndPrism(Bitmap src, String mode, float strength) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return src;
        float s = clamp01(strength);
        if (s <= 0.01f || mode == null) return src;
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(out);
        int w = out.getWidth();
        int h = out.getHeight();
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        String m = mode.trim().toUpperCase(Locale.US);
        if (LIGHT_GOLDEN_HOUR.equals(m)) {
            int alpha = Math.round(125f * s);
            p.setShader(new LinearGradient(
                    0, 0, w, h,
                    new int[]{Color.argb(alpha, 255, 165, 65), Color.argb(alpha / 3, 255, 120, 80), Color.TRANSPARENT},
                    new float[]{0f, 0.55f, 1f},
                    Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, p);
        } else if (LIGHT_WINDOW_BLINDS.equals(m)) {
            int shadowAlpha = Math.round(115f * s);
            p.setColor(Color.argb(shadowAlpha, 16, 12, 22));
            canvas.save();
            canvas.rotate(-18f, w * 0.5f, h * 0.5f);
            float stripeH = Math.max(18f, h / 11f);
            for (float y = -h * 0.4f; y < h * 1.4f; y += stripeH * 2f) {
                canvas.drawRect(-w * 0.4f, y, w * 1.4f, y + stripeH * 0.85f, p);
            }
            canvas.restore();
        } else if (LIGHT_RAINBOW_PRISM.equals(m)) {
            int alpha = Math.round(110f * s);
            p.setShader(new LinearGradient(
                    w * 0.1f, 0, w * 0.9f, h * 0.8f,
                    new int[]{
                            Color.TRANSPARENT,
                            Color.argb(alpha, 255, 80, 120),
                            Color.argb(alpha, 255, 210, 70),
                            Color.argb(alpha, 80, 230, 190),
                            Color.argb(alpha, 120, 140, 255),
                            Color.TRANSPARENT
                    },
                    new float[]{0f, 0.25f, 0.42f, 0.58f, 0.75f, 1f},
                    Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, p);
        }
        return out;
    }

    // ── 4. 4 Signature Skin-Tone Presets (0..100% Intensity) ─────────────────

    public static float[] buildSkinToneMatrix(String presetId, float intensity) {
        float t = clamp01(intensity);
        float[] target;
        String p = presetId != null ? presetId.trim().toUpperCase(Locale.US) : "";
        if (TONE_K_BEAUTY.equals(p)) {
            target = new float[]{
                    1.06f, 0.02f, 0.01f, 0f, 10f,
                    0.01f, 1.04f, 0.02f, 0f, 8f,
                    0.00f, 0.02f, 1.07f, 0f, 12f,
                    0f, 0f, 0f, 1f, 0f
            };
        } else if (TONE_JAPANESE_MILK.equals(p)) {
            target = new float[]{
                    1.03f, 0.03f, 0.02f, 0f, 12f,
                    0.02f, 1.03f, 0.03f, 0f, 11f,
                    0.01f, 0.03f, 1.08f, 0f, 14f,
                    0f, 0f, 0f, 1f, 0f
            };
        } else if (TONE_HONG_KONG_1997.equals(p)) {
            target = new float[]{
                    1.08f, 0.00f, -0.04f, 0f, -4f,
                    -0.02f, 1.06f, 0.04f, 0f, 6f,
                    -0.04f, 0.05f, 0.94f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f
            };
        } else if (TONE_MOODY_COFFEE.equals(p)) {
            target = new float[]{
                    0.96f, 0.04f, 0.00f, 0f, -8f,
                    0.02f, 0.92f, 0.00f, 0f, -10f,
                    0.00f, 0.02f, 0.84f, 0f, -12f,
                    0f, 0f, 0f, 1f, 0f
            };
        } else {
            return identityMatrix();
        }
        float[] id = identityMatrix();
        float[] blended = new float[20];
        for (int i = 0; i < 20; i++) {
            blended[i] = id[i] + (target[i] - id[i]) * t;
        }
        return blended;
    }

    public static Bitmap applySkinTonePreset(Bitmap src, String presetId, float intensity) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return src;
        Bitmap out = Bitmap.createBitmap(src.getWidth(), src.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(buildSkinToneMatrix(presetId, intensity))));
        canvas.drawBitmap(src, 0, 0, paint);
        return out;
    }

    // ── 5. Polaroid All-in-One Aesthetic Card + 7 VIP Frames ─────────────────

    public static int resolveVipFrameAccentColor(String vipFrameId) {
        if (vipFrameId == null) return 0xFFFFFFFF;
        String f = vipFrameId.trim().toUpperCase(Locale.US);
        if (FRAME_20_10.equals(f)) return 0xFFFFB6C1;
        if (FRAME_ROYAL_GOLD.equals(f)) return 0xFFFFD700;
        if (FRAME_HALLOWEEN.equals(f)) return 0xFFFF7518;
        if (FRAME_CHRISTMAS.equals(f)) return 0xFF00C878;
        if (FRAME_VALENTINE.equals(f)) return 0xFFFF69B4;
        if (FRAME_CYBERPUNK.equals(f)) return 0xFF00E5FF;
        if (FRAME_MIDAUTUMN.equals(f)) return 0xFFFFA500;
        return 0xFFF8FAFC;
    }

    public static String resolveVipFrameBadgeText(String vipFrameId) {
        if (vipFrameId == null) return "";
        String f = vipFrameId.trim().toUpperCase(Locale.US);
        if (FRAME_20_10.equals(f)) return "🌸 20-10";
        if (FRAME_ROYAL_GOLD.equals(f)) return "👑 VIP GOLD";
        if (FRAME_HALLOWEEN.equals(f)) return "🎃 HALLOWEEN";
        if (FRAME_CHRISTMAS.equals(f)) return "🎄 NOEL";
        if (FRAME_VALENTINE.equals(f)) return "💖 VALENTINE";
        if (FRAME_CYBERPUNK.equals(f)) return "⚡ CYBERPUNK";
        if (FRAME_MIDAUTUMN.equals(f)) return "🥮 TRUNG THU";
        if (FRAME_CUSTOM_UPLOAD.equals(f)) return "🖼️ CUSTOM FRAME";
        return "";
    }

    public static Bitmap renderAllInOnePolaroidCard(
            Bitmap photo,
            String dateText,
            String weatherText,
            String cityText,
            String musicText,
            String vipFrameId
    ) {
        if (photo == null || photo.getWidth() <= 0 || photo.getHeight() <= 0) return photo;
        int pw = photo.getWidth();
        int ph = photo.getHeight();
        int pad = Math.max(20, Math.round(pw * 0.06f));
        int footerH = Math.max(90, Math.round(ph * 0.22f));
        int outW = pw + pad * 2;
        int outH = ph + pad + footerH;

        Bitmap out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        boolean darkFrame = FRAME_CYBERPUNK.equalsIgnoreCase(vipFrameId) || FRAME_HALLOWEEN.equalsIgnoreCase(vipFrameId);
        int bgColor = darkFrame ? 0xFF10131C : 0xFFFCFCFA;
        c.drawColor(bgColor);

        int accent = resolveVipFrameAccentColor(vipFrameId);
        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(Math.max(4f, pad * 0.18f));
        borderPaint.setColor(accent);
        c.drawRoundRect(new RectF(pad * 0.35f, pad * 0.35f, outW - pad * 0.35f, outH - pad * 0.35f),
                pad * 0.5f, pad * 0.5f, borderPaint);

        c.drawBitmap(photo, pad, pad, null);

        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(darkFrame ? 0xFFF1F5F9 : 0xFF1E293B);
        textPaint.setTextSize(Math.max(18f, footerH * 0.22f));
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);

        StringBuilder metaLine = new StringBuilder();
        if (dateText != null && !dateText.trim().isEmpty()) metaLine.append(dateText.trim());
        if (weatherText != null && !weatherText.trim().isEmpty()) {
            if (metaLine.length() > 0) metaLine.append(" • ");
            metaLine.append(weatherText.trim());
        }
        if (cityText != null && !cityText.trim().isEmpty()) {
            if (metaLine.length() > 0) metaLine.append(" • ");
            metaLine.append(cityText.trim());
        }
        float baseY = pad + ph + footerH * 0.42f;
        if (metaLine.length() > 0) {
            c.drawText(metaLine.toString(), pad, baseY, textPaint);
        }

        String badge = resolveVipFrameBadgeText(vipFrameId);
        String secondLine = (musicText != null && !musicText.trim().isEmpty())
                ? ("♪ " + musicText.trim() + (badge.isEmpty() ? "" : "   " + badge))
                : badge;
        if (!secondLine.isEmpty()) {
            Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            subPaint.setColor(darkFrame ? accent : 0xFF475569);
            subPaint.setTextSize(Math.max(16f, footerH * 0.19f));
            c.drawText(secondLine, pad, baseY + footerH * 0.34f, subPaint);
        }
        return out;
    }

    // ── 6. Live Now-Playing Auto-Card (Locket-Dio Gradient Style) ────────────

    public static int[] extractGradientPair(Bitmap albumArt) {
        if (albumArt == null || albumArt.getWidth() <= 0 || albumArt.getHeight() <= 0) {
            return new int[]{0xFF1E293B, 0xFF0F172A};
        }
        int w = albumArt.getWidth();
        int h = albumArt.getHeight();
        int topPx = albumArt.getPixel(w / 4, h / 4);
        int botPx = albumArt.getPixel((w * 3) / 4, (h * 3) / 4);
        return new int[]{0xFF000000 | (topPx & 0x00FFFFFF), 0xFF000000 | (botPx & 0x00FFFFFF)};
    }

    public static Bitmap buildLiveNowPlayingCard(Bitmap albumArt, String trackTitle, String artistName) {
        int cardW = 720;
        int cardH = 160;
        Bitmap out = Bitmap.createBitmap(cardW, cardH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        int[] grad = extractGradientPair(albumArt);
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setShader(new LinearGradient(0, 0, cardW, cardH, grad[0], grad[1], Shader.TileMode.CLAMP));
        c.drawRoundRect(new RectF(0, 0, cardW, cardH), 36f, 36f, bg);

        Paint titleP = new Paint(Paint.ANTI_ALIAS_FLAG);
        titleP.setColor(Color.WHITE);
        titleP.setTextSize(34f);
        titleP.setTypeface(Typeface.DEFAULT_BOLD);
        String title = (trackTitle != null && !trackTitle.trim().isEmpty()) ? trackTitle.trim() : "Now Playing";
        String artist = (artistName != null && !artistName.trim().isEmpty()) ? artistName.trim() : "Locket Aurora";
        c.drawText("♪ " + title, 36f, 74f, titleP);

        Paint artistP = new Paint(Paint.ANTI_ALIAS_FLAG);
        artistP.setColor(0xDDF1F5F9);
        artistP.setTextSize(26f);
        c.drawText(artist, 36f, 118f, artistP);
        return out;
    }

    // ── 7. Safe Auto Cache Cleaner (Preserves Login, Vaults & Logs) ──────────

    public static long pruneOldLocketCache(Context ctx, int maxAgeDays) {
        if (ctx == null || maxAgeDays < 1) return 0L;
        File cacheDir = ctx.getCacheDir();
        if (cacheDir == null || !cacheDir.isDirectory()) return 0L;
        long cutoffMs = System.currentTimeMillis() - (maxAgeDays * 86_400_000L);
        return pruneDirectoryRecursive(cacheDir, cutoffMs, 0);
    }

    static long pruneDirectoryRecursive(File dir, long cutoffMs, int depth) {
        if (dir == null || !dir.isDirectory() || depth > 8) return 0L;
        File[] children = dir.listFiles();
        if (children == null) return 0L;
        long freed = 0L;
        for (File f : children) {
            String name = f.getName().toLowerCase(Locale.ROOT);
            if (name.contains("vault") || name.contains("locket_patches") || name.contains("auth") || name.contains("token")) {
                continue;
            }
            if (f.isDirectory()) {
                freed += pruneDirectoryRecursive(f, cutoffMs, depth + 1);
            } else if (f.isFile() && f.lastModified() > 0L && f.lastModified() < cutoffMs) {
                long len = f.length();
                if (f.delete()) {
                    freed += len;
                }
            }
        }
        return freed;
    }

    // ── 8. Per-Friend Archive Subfolder & EXIF Metadata Builder ──────────────

    public static String resolveFriendArchiveSubdir(String friendName) {
        if (friendName == null || friendName.trim().isEmpty()) {
            return "Locket/Friends";
        }
        String sanitized = friendName.trim()
                .replaceAll("[\\\\/:*?\"<>|]+", "_")
                .replaceAll("\\s+", " ");
        if (sanitized.length() > 40) {
            sanitized = sanitized.substring(0, 40).trim();
        }
        return sanitized.isEmpty() ? "Locket/Friends" : ("Locket/" + sanitized);
    }

    public static String buildExifUserComment(String sender, String caption, long epochMs) {
        String who = (sender != null && !sender.trim().isEmpty()) ? sender.trim() : "Locket";
        String cap = (caption != null) ? caption.trim() : "";
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        String ts = fmt.format(new Date(epochMs > 0L ? epochMs : System.currentTimeMillis()));
        return cap.isEmpty()
                ? ("From: " + who + " | " + ts)
                : ("From: " + who + " | " + cap + " | " + ts);
    }

    // ── 9. Smart Widget Night Battery Guard (00:00-06:00 or Battery < 15%) ──

    public static boolean isWidgetNightSleepActive(int hourOfDay, int batteryPercent, boolean nightGuardEnabled) {
        if (!nightGuardEnabled) return false;
        boolean isNightWindow = hourOfDay >= 0 && hourOfDay < 6;
        boolean isLowBattery = batteryPercent >= 0 && batteryPercent < 15;
        return isNightWindow || isLowBattery;
    }

    // ── 10. Custom Widget Frame Upload (#18) & Private Posting Mode (#17) ───

    public static File getCustomWidgetFrameFile(Context context) {
        if (context == null) return null;
        return new File(context.getFilesDir(), CUSTOM_WIDGET_FRAME_FILE);
    }

    public static boolean hasCustomWidgetFrame(Context context) {
        File f = getCustomWidgetFrameFile(context);
        return f != null && f.isFile() && f.length() > 0L;
    }

    public static boolean saveCustomWidgetFrame(Context context, Uri uri) {
        if (context == null || uri == null) return false;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream is = context.getContentResolver().openInputStream(uri)) {
                if (is == null) return false;
                BitmapFactory.decodeStream(is, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false;
            int sample = 1;
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            while (maxDim / sample > 1024) {
                sample <<= 1;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            Bitmap decoded;
            try (InputStream is = context.getContentResolver().openInputStream(uri)) {
                if (is == null) return false;
                decoded = BitmapFactory.decodeStream(is, null, opts);
            }
            if (decoded == null) return false;
            File outFile = getCustomWidgetFrameFile(context);
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                return decoded.compress(Bitmap.CompressFormat.PNG, 95, fos);
            } finally {
                decoded.recycle();
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static Bitmap loadCustomWidgetFrame(Context context) {
        File f = getCustomWidgetFrameFile(context);
        if (f == null || !f.isFile() || f.length() <= 0L) return null;
        try {
            return BitmapFactory.decodeFile(f.getAbsolutePath());
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean clearCustomWidgetFrame(Context context) {
        File f = getCustomWidgetFrameFile(context);
        return f != null && f.exists() && f.delete();
    }

    public static Bitmap compositeCustomWidgetFrame(Bitmap photo, Bitmap customFrame) {
        if (photo == null || customFrame == null) return photo;
        int w = photo.getWidth();
        int h = photo.getHeight();
        if (w <= 0 || h <= 0) return photo;
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        // Draw custom frame as outer border backdrop, then center the photo cleanly inside a rounded matte.
        c.drawBitmap(customFrame, null, new Rect(0, 0, w, h), p);
        int border = Math.max(18, Math.round(Math.min(w, h) * 0.08f));
        Rect inner = new Rect(border, border, w - border, h - border);
        c.drawBitmap(photo, null, inner, p);
        return out;
    }

    public static boolean isPrivatePostingEnabled() {
        return "1".equals(LocketPatchesSettings.getExtraString(KEY_PRIVATE_POSTING, "0"));
    }

    public static void setPrivatePostingEnabled(Context context, boolean enabled) {
        LocketPatchesSettings.setExtraString(context, KEY_PRIVATE_POSTING, enabled ? "1" : "0");
    }

    // ── Internal Math Helpers ────────────────────────────────────────────────

    private static float clamp01(float v) {
        if (Float.isNaN(v) || v < 0f) return 0f;
        return Math.min(1f, v);
    }

    private static int clamp255(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private static float normalizeHue(float deg) {
        float m = deg % 360f;
        return m < 0f ? m + 360f : m;
    }

    private static float[] identityMatrix() {
        return new float[]{
                1, 0, 0, 0, 0,
                0, 1, 0, 0, 0,
                0, 0, 1, 0, 0,
                0, 0, 0, 1, 0
        };
    }

    private static float[] rgbToHsv(int r, int g, int b) {
        float rf = r / 255f;
        float gf = g / 255f;
        float bf = b / 255f;
        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float delta = max - min;
        float h = 0f;
        if (delta > 0.0001f) {
            if (max == rf) {
                h = 60f * (((gf - bf) / delta) % 6f);
            } else if (max == gf) {
                h = 60f * (((bf - rf) / delta) + 2f);
            } else {
                h = 60f * (((rf - gf) / delta) + 4f);
            }
            if (h < 0f) h += 360f;
        }
        float s = max <= 0.0001f ? 0f : (delta / max);
        return new float[]{h, s, max};
    }
}
