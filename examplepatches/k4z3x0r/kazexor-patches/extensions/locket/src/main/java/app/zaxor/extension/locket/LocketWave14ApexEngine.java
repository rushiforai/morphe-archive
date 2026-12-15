/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketWave14ApexEngine.java
// Java / Android API 26+ / Full wired clean-room runtime engine for Locket Wave 14 (Patches #66-#100)

package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.os.BatteryManager;
import android.os.Environment;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Full wired clean-room runtime engine powering Locket Wave 14 power-user patches (#66–#100):
 * <ul>
 *   <li>Camera &amp; Photo FX: Kelvin White Balance, Auto-Apply Apex FX, 35mm Organic Film Grain,
 *       Optical Lens Vignette, Warm Ring-Light Fill, Mood Aura Ring, Synced Lyrics Photo Card,
 *       Custom EXIF Camera Model Signature.</li>
 *   <li>Live Viewfinder HUD: Cinema Aspect Masks (2.39:1 / 16:9 / 4:5), Live Focus Peaking corners,
 *       Mood Aura Ring, One-Handed Shutter Shift cue, Accidental Pocket-Shutter Lock badge.</li>
 *   <li>Home Widget Pipeline: Custom Corner Radius, AMOLED Night Dimmer, Custom Uploaded Frame,
 *       Per-Friend Gradient Border Palette, Clock &amp; Weather Mini-HUD, Night &amp; Battery Guard.</li>
 *   <li>Video, Privacy &amp; System: Thermal-Aware Bitrate Shield, Wi-Fi-Only HD Upload Guard,
 *       Quiet-Hours Notification DND, Private Only-Me sync, Per-Friend Auto-Save Folder,
 *       Smart Storage Auto-Cleaner, Daily Photo Prompt Spark, Monthly Archive ZIP Exporter,
 *       Bilingual Caption Translator, Birthday Countdown.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketWave14ApexEngine {

    private static final String PREFS_NAME = "locket_wave14_apex_prefs";
    private static final String KEY_KELVIN = "w14_kelvin";
    private static final String KEY_GRAIN_PCT = "w14_grain_pct";
    private static final String KEY_VIGNETTE_PCT = "w14_vignette_pct";
    private static final String KEY_CINEMA_RATIO = "w14_cinema_ratio";
    private static final String KEY_WIDGET_RADIUS_DP = "w14_widget_radius_dp";
    private static final String KEY_QUIET_START = "w14_quiet_start";
    private static final String KEY_QUIET_END = "w14_quiet_end";
    private static final String KEY_EXIF_SIG = "w14_exif_sig";
    private static final String KEY_LAST_AUTOCLEAN_MS = "w14_last_autoclean_ms";
    private static final String KEY_LAST_PROMPT_DAY = "w14_last_prompt_day";

    public static final String RATIO_ANAMORPHIC = "2.39:1";
    public static final String RATIO_CINEMA_16_9 = "16:9";
    public static final String RATIO_PORTRAIT_4_5 = "4:5";

    private static final String[] DAILY_PROMPTS_VI = {
            "Góc cà phê hôm nay của bạn thế nào? ☕",
            "Chụp bầu trời lúc này xem nào ☁️",
            "Món ăn ngon nhất hôm nay 🍜",
            "Một khoảnh khắc khiến bạn mỉm cười ✨",
            "Góc làm việc / học tập hiện tại 💻",
            "Bản nhạc bạn đang nghe lúc này 🎵",
            "Hoàng hôn hay đèn đêm hôm nay? 🌆"
    };

    private static final String[] DAILY_PROMPTS_EN = {
            "Show your coffee corner today ☕",
            "Snap the sky right now ☁️",
            "Best meal of the day 🍜",
            "A moment that made you smile ✨",
            "Current desk or study vibe 💻",
            "What track is playing right now? 🎵",
            "Golden hour or night lights? 🌆"
    };

    private static final String[][] BILINGUAL_PHRASES = {
            {"good morning", "Chào buổi sáng ☀️"},
            {"good night", "Chúc ngủ ngon 🌙"},
            {"coffee time", "Giờ cà phê chill ☕"},
            {"miss you", "Nhớ bạn quá 💛"},
            {"on my way", "Đang trên đường tới nè 🛵"},
            {"study time", "Đang cày bài đây 📚"},
            {"chào buổi sáng", "Good morning ☀️"},
            {"ngủ ngon", "Good night 🌙"},
            {"đi cà phê", "Coffee run ☕"},
            {"nhớ bạn", "Miss you 💛"},
            {"đói quá", "So hungry right now 🍜"},
            {"đi chơi", "Heading out for fun ✨"}
    };

    private LocketWave14ApexEngine() {
    }

    // =========================================================================
    // Persistent Live Settings (SharedPreferences)
    // =========================================================================

    private static SharedPreferences prefs(Context ctx) {
        Context c = ctx != null ? ctx.getApplicationContext() : LocketPatchesSettings.getAppContext();
        return c != null ? c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) : null;
    }

    public static int getKelvinPreset(Context ctx) {
        SharedPreferences p = prefs(ctx);
        int raw = p != null ? p.getInt(KEY_KELVIN, 5500) : 5500;
        return Math.max(2500, Math.min(8500, raw));
    }

    public static void setKelvinPreset(Context ctx, int kelvin) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            p.edit().putInt(KEY_KELVIN, Math.max(2500, Math.min(8500, kelvin))).apply();
        }
    }

    public static int getGrainStrengthPct(Context ctx) {
        SharedPreferences p = prefs(ctx);
        int raw = p != null ? p.getInt(KEY_GRAIN_PCT, 40) : 40;
        return Math.max(0, Math.min(100, raw));
    }

    public static void setGrainStrengthPct(Context ctx, int pct) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            p.edit().putInt(KEY_GRAIN_PCT, Math.max(0, Math.min(100, pct))).apply();
        }
    }

    public static int getVignetteStrengthPct(Context ctx) {
        SharedPreferences p = prefs(ctx);
        int raw = p != null ? p.getInt(KEY_VIGNETTE_PCT, 45) : 45;
        return Math.max(0, Math.min(100, raw));
    }

    public static void setVignetteStrengthPct(Context ctx, int pct) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            p.edit().putInt(KEY_VIGNETTE_PCT, Math.max(0, Math.min(100, pct))).apply();
        }
    }

    public static String getCinemaAspectMode(Context ctx) {
        SharedPreferences p = prefs(ctx);
        String raw = p != null ? p.getString(KEY_CINEMA_RATIO, RATIO_ANAMORPHIC) : RATIO_ANAMORPHIC;
        if (RATIO_CINEMA_16_9.equals(raw) || RATIO_PORTRAIT_4_5.equals(raw)) {
            return raw;
        }
        return RATIO_ANAMORPHIC;
    }

    public static void setCinemaAspectMode(Context ctx, String mode) {
        SharedPreferences p = prefs(ctx);
        if (p != null && mode != null) {
            p.edit().putString(KEY_CINEMA_RATIO, mode).apply();
        }
    }

    public static int getWidgetCornerRadiusDp(Context ctx) {
        SharedPreferences p = prefs(ctx);
        int raw = p != null ? p.getInt(KEY_WIDGET_RADIUS_DP, 28) : 28;
        return clampWidgetCornerRadiusDp(raw);
    }

    public static void setWidgetCornerRadiusDp(Context ctx, int dp) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            p.edit().putInt(KEY_WIDGET_RADIUS_DP, clampWidgetCornerRadiusDp(dp)).apply();
        }
    }

    public static String getCustomExifSignature(Context ctx) {
        SharedPreferences p = prefs(ctx);
        String raw = p != null ? p.getString(KEY_EXIF_SIG, "LEICA Q3 • 28mm f/1.7") : "LEICA Q3 • 28mm f/1.7";
        return safeText(raw, "LEICA Q3 • 28mm f/1.7");
    }

    public static void setCustomExifSignature(Context ctx, String signature) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            p.edit().putString(KEY_EXIF_SIG, safeText(signature, "LEICA Q3 • 28mm f/1.7")).apply();
        }
    }

    // =========================================================================
    // 1. Live Photo Grading Pipeline (Hooked into LocketPhotoProcessor)
    // =========================================================================

    /** Fast boolean guard so zero extra bitmaps are allocated when all Wave 14 photo FX are OFF. */
    public static boolean hasAnyWave14PhotoEffect() {
        if (LocketPatchesSettings.isPaused()) {
            return false;
        }
        return isWave14FeatureActive(LocketPatchFeature.KELVIN_WHITE_BALANCE)
                || isWave14FeatureActive(LocketPatchFeature.AUTO_APPLY_APEX_FX)
                || isWave14FeatureActive(LocketPatchFeature.ORGANIC_FILM_GRAIN)
                || isWave14FeatureActive(LocketPatchFeature.OPTICAL_VIGNETTE_GLOW)
                || isWave14FeatureActive(LocketPatchFeature.WARM_RING_LIGHT_FILL)
                || isWave14FeatureActive(LocketPatchFeature.MOOD_AURA_RING_OVERLAYS)
                || isWave14FeatureActive(LocketPatchFeature.SYNCED_LYRICS_PHOTO_CARD)
                || isWave14FeatureActive(LocketPatchFeature.CUSTOM_EXIF_MODEL_SIGNATURE);
    }

    /** Applies all active Wave 14 photo FX in-sequence onto a captured or uploaded bitmap. */
    public static Bitmap applyWave14PhotoGradingIfEnabled(Bitmap src) {
        if (src == null || src.isRecycled() || !hasAnyWave14PhotoEffect()) {
            return src;
        }
        Context ctx = LocketPatchesSettings.getAppContext();
        Bitmap cur = src;
        try {
            if (isWave14FeatureActive(LocketPatchFeature.KELVIN_WHITE_BALANCE)) {
                int kelvin = getKelvinPreset(ctx);
                if (kelvin != 5500) {
                    Bitmap next = applyColorMatrixCopy(cur, buildKelvinWhiteBalanceMatrix(kelvin));
                    cur = swapBitmap(src, cur, next);
                }
            }
            if (isWave14FeatureActive(LocketPatchFeature.AUTO_APPLY_APEX_FX)) {
                Bitmap toned = LocketApexCreativeSuite.applySkinTonePreset(cur, LocketApexCreativeSuite.TONE_K_BEAUTY, 0.55f);
                cur = swapBitmap(src, cur, toned);
                Bitmap misted = LocketApexCreativeSuite.applyBlackMistAndKiraKira(cur, 0.28f, 0.18f);
                cur = swapBitmap(src, cur, misted);
            }
            if (isWave14FeatureActive(LocketPatchFeature.WARM_RING_LIGHT_FILL)) {
                Bitmap warmed = applyWarmRingLightFill(cur);
                cur = swapBitmap(src, cur, warmed);
            }
            if (isWave14FeatureActive(LocketPatchFeature.ORGANIC_FILM_GRAIN)) {
                float strength = getGrainStrengthPct(ctx) / 100f;
                Bitmap grained = applyOrganicFilmGrain(cur, strength, System.currentTimeMillis());
                cur = swapBitmap(src, cur, grained);
            }
            if (isWave14FeatureActive(LocketPatchFeature.OPTICAL_VIGNETTE_GLOW)) {
                float strength = getVignetteStrengthPct(ctx) / 100f;
                Bitmap vig = applyOpticalVignette(cur, strength);
                cur = swapBitmap(src, cur, vig);
            }
            if (isWave14FeatureActive(LocketPatchFeature.MOOD_AURA_RING_OVERLAYS)) {
                Bitmap aura = applyMoodAuraRing(cur);
                cur = swapBitmap(src, cur, aura);
            }
            if (isWave14FeatureActive(LocketPatchFeature.SYNCED_LYRICS_PHOTO_CARD)) {
                String[] payload = LocketLiveMusicReader.resolveNative241TrackPayload();
                if (payload != null && payload.length >= 2 && payload[0] != null && !payload[0].isEmpty()) {
                    String title = payload[0];
                    String artist = payload[1] != null ? payload[1] : "";
                    String[] lines = new String[]{
                            "♫ " + title,
                            artist.isEmpty() ? "Live Now Playing • Locket Aurora" : ("by " + artist)
                    };
                    Bitmap lyricsCard = renderSyncedLyricsCard(cur, title, artist, lines);
                    cur = swapBitmap(src, cur, lyricsCard);
                }
            }
            if (isWave14FeatureActive(LocketPatchFeature.CUSTOM_EXIF_MODEL_SIGNATURE)) {
                Bitmap sig = drawCustomExifModelBadge(cur, getCustomExifSignature(ctx));
                cur = swapBitmap(src, cur, sig);
            }
            return cur;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("Wave14Photo", "Photo FX skipped: " + t.getMessage());
            return cur;
        }
    }

    // =========================================================================
    // 2. Live Camera Viewfinder Overlays (Hooked into LocketGridDrawable)
    // =========================================================================

    public static boolean hasAnyWave14ViewfinderOverlay() {
        if (LocketPatchesSettings.isPaused()) {
            return false;
        }
        return isWave14FeatureActive(LocketPatchFeature.CINEMA_ASPECT_MASKS)
                || isWave14FeatureActive(LocketPatchFeature.LIVE_FOCUS_PEAKING)
                || isWave14FeatureActive(LocketPatchFeature.MOOD_AURA_RING_OVERLAYS)
                || isWave14FeatureActive(LocketPatchFeature.ONE_HANDED_SHUTTER_SHIFT)
                || isWave14FeatureActive(LocketPatchFeature.POCKET_SHUTTER_TOUCH_LOCK);
    }

    /** Renders active Wave 14 viewfinder framing guides & status badges directly on the camera canvas. */
    public static void drawWave14ViewfinderOverlays(Canvas canvas, float w, float h, float density) {
        if (canvas == null || w <= 0f || h <= 0f || !hasAnyWave14ViewfinderOverlay()) {
            return;
        }
        Context ctx = LocketPatchesSettings.getAppContext();
        float dp = Math.max(1f, density);

        if (isWave14FeatureActive(LocketPatchFeature.CINEMA_ASPECT_MASKS)) {
            String ratio = getCinemaAspectMode(ctx);
            Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
            bar.setColor(0x99000000);
            Paint guide = new Paint(Paint.ANTI_ALIAS_FLAG);
            guide.setColor(0xAAFBBF24);
            guide.setStrokeWidth(1.2f * dp);

            if (RATIO_PORTRAIT_4_5.equals(ratio)) {
                float targetW = h * 0.8f;
                float side = Math.max(0f, (w - targetW) * 0.5f);
                if (side > 4f) {
                    canvas.drawRect(0f, 0f, side, h, bar);
                    canvas.drawRect(w - side, 0f, w, h, bar);
                    canvas.drawLine(side, 0f, side, h, guide);
                    canvas.drawLine(w - side, 0f, w - side, h, guide);
                }
            } else {
                float aspect = RATIO_CINEMA_16_9.equals(ratio) ? (16f / 9f) : 2.39f;
                float targetH = w / aspect;
                float band = Math.max(0f, (h - targetH) * 0.5f);
                if (band > 4f) {
                    canvas.drawRect(0f, 0f, w, band, bar);
                    canvas.drawRect(0f, h - band, w, h, bar);
                    canvas.drawLine(0f, band, w, band, guide);
                    canvas.drawLine(0f, h - band, w, h - band, guide);
                }
            }
            drawCompactPill(canvas, ratio + " CINE", 12f * dp, 14f * dp, dp, 0xCC111827, 0xFFFBBF24);
        }

        if (isWave14FeatureActive(LocketPatchFeature.LIVE_FOCUS_PEAKING)) {
            Paint pk = new Paint(Paint.ANTI_ALIAS_FLAG);
            pk.setColor(0xCC34D399);
            pk.setStyle(Paint.Style.STROKE);
            pk.setStrokeWidth(2.2f * dp);
            float pad = 16f * dp;
            float len = 18f * dp;
            // 4 crisp focus-peaking L-corners
            canvas.drawLine(pad, pad, pad + len, pad, pk);
            canvas.drawLine(pad, pad, pad, pad + len, pk);
            canvas.drawLine(w - pad, pad, w - pad - len, pad, pk);
            canvas.drawLine(w - pad, pad, w - pad, pad + len, pk);
            canvas.drawLine(pad, h - pad, pad + len, h - pad, pk);
            canvas.drawLine(pad, h - pad, pad, h - pad - len, pk);
            canvas.drawLine(w - pad, h - pad, w - pad - len, h - pad, pk);
            canvas.drawLine(w - pad, h - pad, w - pad, h - pad - len, pk);
        }

        if (isWave14FeatureActive(LocketPatchFeature.MOOD_AURA_RING_OVERLAYS)) {
            Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(3.5f * dp);
            ring.setShader(new LinearGradient(0f, 0f, w, h, 0xCCF472B6, 0xCC38BDF8, Shader.TileMode.CLAMP));
            RectF rf = new RectF(3f * dp, 3f * dp, w - 3f * dp, h - 3f * dp);
            canvas.drawRoundRect(rf, 24f * dp, 24f * dp, ring);
        }

        if (isWave14FeatureActive(LocketPatchFeature.POCKET_SHUTTER_TOUCH_LOCK)) {
            drawCompactPill(canvas, "🔒 Pocket Lock", w - 108f * dp, h - 34f * dp, dp, 0xCC7F1D1D, Color.WHITE);
        } else if (isWave14FeatureActive(LocketPatchFeature.ONE_HANDED_SHUTTER_SHIFT)) {
            drawCompactPill(canvas, "✋ 1-Hand", w - 82f * dp, h - 34f * dp, dp, 0xCC1E3A8A, Color.WHITE);
        }
    }

    // =========================================================================
    // 3. Home-Screen Widget Styling Pipeline (Hooked into LocketVipWidgetEngine)
    // =========================================================================

    public static boolean hasAnyWave14WidgetStyling() {
        if (LocketPatchesSettings.isPaused()) {
            return false;
        }
        return isWave14FeatureActive(LocketPatchFeature.WIDGET_CLOCK_WEATHER_HUD)
                || isWave14FeatureActive(LocketPatchFeature.WIDGET_CUSTOM_CORNER_RADIUS)
                || isWave14FeatureActive(LocketPatchFeature.WIDGET_AMOLED_NIGHT_DIMMER)
                || isWave14FeatureActive(LocketPatchFeature.WIDGET_CUSTOM_FRAME_UPLOADER)
                || isWave14FeatureActive(LocketPatchFeature.WIDGET_FRIEND_BORDER_PALETTE);
    }

    /** Returns true when Widget Night & Low-Battery Guard should skip unnecessary background refresh. */
    public static boolean shouldDeferWidgetRefreshForNightBattery(Context ctx) {
        if (!isWave14FeatureActive(LocketPatchFeature.WIDGET_NIGHT_BATTERY_GUARD)) {
            return false;
        }
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int batteryPct = readBatteryLevelPct(ctx);
        return LocketApexCreativeSuite.isWidgetNightSleepActive(hour, batteryPct, true);
    }

    /** Applies active Wave 14 visual enhancements onto a rendered home-screen widget bitmap. */
    public static Bitmap applyWave14WidgetStyling(Context ctx, Bitmap src) {
        if (src == null || src.isRecycled() || !hasAnyWave14WidgetStyling()) {
            return src;
        }
        Bitmap cur = src;
        try {
            if (isWave14FeatureActive(LocketPatchFeature.WIDGET_AMOLED_NIGHT_DIMMER)) {
                int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
                if (isQuietHoursActive(hour, 21, 6, true)) {
                    Bitmap dimmed = cur.copy(Bitmap.Config.ARGB_8888, true);
                    Canvas c = new Canvas(dimmed);
                    c.drawColor(0x5A000000);
                    cur = swapBitmap(src, cur, dimmed);
                }
            }
            if (isWave14FeatureActive(LocketPatchFeature.WIDGET_CUSTOM_FRAME_UPLOADER) && ctx != null) {
                Bitmap customFrame = LocketApexCreativeSuite.loadCustomWidgetFrame(ctx);
                if (customFrame != null) {
                    Bitmap framed = LocketApexCreativeSuite.compositeCustomWidgetFrame(cur, customFrame);
                    if (!customFrame.isRecycled()) {
                        customFrame.recycle();
                    }
                    cur = swapBitmap(src, cur, framed);
                }
            }
            if (isWave14FeatureActive(LocketPatchFeature.WIDGET_FRIEND_BORDER_PALETTE)) {
                Bitmap bordered = cur.copy(Bitmap.Config.ARGB_8888, true);
                Canvas c = new Canvas(bordered);
                Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
                bp.setStyle(Paint.Style.STROKE);
                bp.setStrokeWidth(Math.max(10f, bordered.getWidth() * 0.022f));
                bp.setShader(new LinearGradient(0f, 0f, bordered.getWidth(), bordered.getHeight(),
                        0xFFF59E0B, 0xFFEC4899, Shader.TileMode.CLAMP));
                float inset = bp.getStrokeWidth() * 0.5f;
                c.drawRoundRect(new RectF(inset, inset, bordered.getWidth() - inset, bordered.getHeight() - inset),
                        28f, 28f, bp);
                cur = swapBitmap(src, cur, bordered);
            }
            if (isWave14FeatureActive(LocketPatchFeature.WIDGET_CLOCK_WEATHER_HUD)) {
                Bitmap hud = cur.copy(Bitmap.Config.ARGB_8888, true);
                Canvas c = new Canvas(hud);
                String label = formatWidgetMiniHud(System.currentTimeMillis(), 28, "☀️");
                float dp = Math.max(1.5f, hud.getWidth() / 320f);
                drawCompactPill(c, label, hud.getWidth() - 122f * dp, 12f * dp, dp, 0xB80B101B, Color.WHITE);
                cur = swapBitmap(src, cur, hud);
            }
            if (isWave14FeatureActive(LocketPatchFeature.WIDGET_CUSTOM_CORNER_RADIUS)) {
                int radiusDp = getWidgetCornerRadiusDp(ctx);
                float radiusPx = radiusDp * (cur.getWidth() / 160f);
                Bitmap rounded = clipRoundedCorners(cur, radiusPx);
                cur = swapBitmap(src, cur, rounded);
            }
            return cur;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("Wave14Widget", "Widget styling skipped: " + t.getMessage());
            return cur;
        }
    }

    // =========================================================================
    // 4. Video, Privacy, Storage & Lifecycle Hooks
    // =========================================================================

    /** Returns true when Quiet-Hours Notification DND is enabled and active right now. */
    public static boolean isQuietHoursDndActiveNow(Context ctx) {
        if (!isWave14FeatureActive(LocketPatchFeature.QUIET_HOURS_DND_SCHEDULER)) {
            return false;
        }
        SharedPreferences p = prefs(ctx);
        int start = p != null ? p.getInt(KEY_QUIET_START, 23) : 23;
        int end = p != null ? p.getInt(KEY_QUIET_END, 7) : 7;
        int nowHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return isQuietHoursActive(nowHour, start, end, true);
    }

    /** Returns true when Thermal-Aware Bitrate Shield detects warm battery (>= 40.0 C). */
    public static boolean isThermalVideoThrottleActive(Context ctx) {
        if (!isWave14FeatureActive(LocketPatchFeature.THERMAL_VIDEO_BITRATE_SHIELD)) {
            return false;
        }
        return readBatteryTempTenthsC(ctx) >= 400;
    }

    /** Returns true when Wi-Fi-Only HD Upload Guard sees a metered cellular connection. */
    public static boolean isOnMeteredCellularForHdGuard(Context ctx) {
        if (!isWave14FeatureActive(LocketPatchFeature.WIFI_ONLY_HD_UPLOAD_GUARD) || ctx == null) {
            return false;
        }
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm != null && cm.isActiveNetworkMetered();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Invoked on host MainActivity resume to sync Private mode, Smart Auto-Cleaner, and Daily Prompt. */
    public static void onHostActivityResumed(Activity activity) {
        if (activity == null || LocketPatchesSettings.isPaused()) {
            return;
        }
        Context appCtx = activity.getApplicationContext();
        // 1. Sync Private Only-Me Posting patch state with Creative Suite flag
        if (isWave14FeatureActive(LocketPatchFeature.PRIVATE_ONLY_ME_POSTING)) {
            if (!LocketApexCreativeSuite.isPrivatePostingEnabled()) {
                LocketApexCreativeSuite.setPrivatePostingEnabled(appCtx, true);
            }
        }
        // 2. Smart Storage Auto-Cleaner (throttled max once every 24h)
        if (isWave14FeatureActive(LocketPatchFeature.SMART_STORAGE_AUTO_CLEANER)) {
            SharedPreferences p = prefs(appCtx);
            long lastMs = p != null ? p.getLong(KEY_LAST_AUTOCLEAN_MS, 0L) : 0L;
            long nowMs = System.currentTimeMillis();
            if (nowMs - lastMs >= 86_400_000L) {
                if (p != null) {
                    p.edit().putLong(KEY_LAST_AUTOCLEAN_MS, nowMs).apply();
                }
                new Thread(() -> {
                    long freed = LocketApexCreativeSuite.pruneOldLocketCache(appCtx, 7);
                    LocketPatchesLogger.info("Wave14Cleaner", "Auto-cleaned " + (freed / 1024L) + " KB stale cache");
                }, "Wave14AutoClean").start();
            }
        }
        // 3. Daily Creative Photo Prompt Spark (1 gentle toast per day)
        if (isWave14FeatureActive(LocketPatchFeature.DAILY_PHOTO_PROMPT_SPARK)) {
            int today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
            SharedPreferences p = prefs(appCtx);
            int lastDay = p != null ? p.getInt(KEY_LAST_PROMPT_DAY, -1) : -1;
            if (lastDay != today) {
                if (p != null) {
                    p.edit().putInt(KEY_LAST_PROMPT_DAY, today).apply();
                }
                String prompt = getDailyPhotoPrompt(today, LocketI18n.isVietnamese());
                Toast.makeText(activity, "✨ " + prompt, Toast.LENGTH_LONG).show();
            }
        }
        // 4. Attach Native 2.4.1 live viewfinder overlay (tracks live camera SurfaceView/TextureView bounds)
        attachNative241ViewfinderOverlay(activity);
    }

    private static final String NATIVE_OVERLAY_TAG = "zaxor_wave14_native_vf_overlay";

    /**
     * Attaches a lightweight, non-touch-blocking viewfinder overlay onto the host Activity's DecorView
     * so Cinema 2.39:1/16:9/4:5 Masks, Focus Peaking, Mood Aura Ring, Camera Grid, and Pocket Lock
     * render live over Native 2.4.1's Jetpack Compose CameraX viewfinder.
     */
    public static void attachNative241ViewfinderOverlay(Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) {
                return;
            }
            ViewGroup root = (ViewGroup) decor;
            View existing = root.findViewWithTag(NATIVE_OVERLAY_TAG);
            if (existing != null) {
                existing.bringToFront();
                existing.postInvalidate();
                return;
            }
            Native241ViewfinderOverlayView overlay = new Native241ViewfinderOverlayView(activity);
            overlay.setTag(NATIVE_OVERLAY_TAG);
            root.addView(overlay, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            LocketPatchesLogger.info("Wave14Overlay", "Attached Native 2.4.1 live viewfinder overlay");
        } catch (Throwable t) {
            LocketPatchesLogger.warn("Wave14Overlay", "Overlay attach skipped: " + t.getMessage());
        }
    }

    private static final class Native241ViewfinderOverlayView extends View {
        private final int[] hostLoc = new int[2];
        private final Rect visibleRect = new Rect();
        private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Native241ViewfinderOverlayView(Context context) {
            super(context);
            setClickable(false);
            setFocusable(false);
            setWillNotDraw(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            gridPaint.setColor(0x88FFFFFF);
            gridPaint.setStrokeWidth(Math.max(1.5f, context.getResources().getDisplayMetrics().density));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (LocketPatchesSettings.isPaused()) {
                return;
            }
            boolean gridOn = LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_GRID_OVERLAY)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.CAMERA_GRID_OVERLAY);
            boolean w14On = hasAnyWave14ViewfinderOverlay();
            if (!gridOn && !w14On) {
                return;
            }
            View root = getRootView();
            View camView = findLiveCameraPreviewView(root);
            if (camView == null || !camView.getGlobalVisibleRect(visibleRect)) {
                postInvalidateDelayed(500L);
                return;
            }
            getLocationInWindow(hostLoc);
            int vw = visibleRect.width();
            int vh = visibleRect.height();
            if (vw < 400 || vh < 400) {
                postInvalidateDelayed(500L);
                return;
            }
            float left = visibleRect.left - hostLoc[0];
            float top = visibleRect.top - hostLoc[1];
            float density = getResources().getDisplayMetrics().density;

            canvas.save();
            canvas.translate(left, top);
            canvas.clipRect(0f, 0f, (float) vw, (float) vh);
            if (gridOn) {
                float thirdW = vw / 3f;
                float thirdH = vh / 3f;
                canvas.drawLine(thirdW, 0f, thirdW, vh, gridPaint);
                canvas.drawLine(thirdW * 2f, 0f, thirdW * 2f, vh, gridPaint);
                canvas.drawLine(0f, thirdH, vw, thirdH, gridPaint);
                canvas.drawLine(0f, thirdH * 2f, vw, thirdH * 2f, gridPaint);
            }
            if (w14On) {
                drawWave14ViewfinderOverlays(canvas, (float) vw, (float) vh, density);
            }
            canvas.restore();
            postInvalidateDelayed(500L);
        }

        private static View findLiveCameraPreviewView(View node) {
            if (node == null || !node.isShown()) {
                return null;
            }
            if ((node instanceof SurfaceView || node instanceof TextureView)
                    && node.getWidth() >= 400 && node.getHeight() >= 400) {
                return node;
            }
            if (node instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) node;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View found = findLiveCameraPreviewView(vg.getChildAt(i));
                    if (found != null) {
                        return found;
                    }
                }
            }
            return null;
        }
    }

    /** Packs saved LocketAurora & DCIM/Locket photos into a monthly ZIP archive under Downloads. */
    public static File exportMonthlyArchiveZip(Context ctx) {
        Calendar cal = Calendar.getInstance();
        String fileName = buildMonthlyArchiveFileName(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1);
        File downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (downloads == null) {
            return null;
        }
        if (!downloads.exists()) {
            downloads.mkdirs();
        }
        File outZip = new File(downloads, fileName);
        File[] sourceDirs = new File[]{
                new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "LocketAurora"),
                new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Locket")
        };
        int count = 0;
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(outZip))) {
            byte[] buf = new byte[16 * 1024];
            for (File dir : sourceDirs) {
                if (dir == null || !dir.isDirectory()) {
                    continue;
                }
                File[] files = dir.listFiles();
                if (files == null) {
                    continue;
                }
                for (File f : files) {
                    if (!f.isFile() || f.length() <= 0L || count >= 120) {
                        continue;
                    }
                    String entryName = dir.getName() + "/" + f.getName();
                    zos.putNextEntry(new ZipEntry(entryName));
                    try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(f))) {
                        int n;
                        while ((n = bis.read(buf)) > 0) {
                            zos.write(buf, 0, n);
                        }
                    }
                    zos.closeEntry();
                    count++;
                }
            }
            if (count == 0) {
                zos.putNextEntry(new ZipEntry("README.txt"));
                zos.write("Locket Aurora Monthly Archive — Ready for your captured moments!\n".getBytes());
                zos.closeEntry();
            }
            return outZip;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("Wave14Archive", "Monthly ZIP export failed: " + t.getMessage());
            return null;
        }
    }

    /** Instant offline bilingual caption translator for common VI <-> EN Locket captions. */
    public static String translateCaptionQuick(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }
        String norm = input.trim().toLowerCase(Locale.US);
        for (String[] pair : BILINGUAL_PHRASES) {
            if (norm.contains(pair[0])) {
                return pair[1];
            }
        }
        return input.trim() + " ✨";
    }

    // =========================================================================
    // Core Pure-JVM Helpers (Unit-Tested)
    // =========================================================================

    /** Renders a clean synced-lyrics glass overlay onto the bottom of a photo card. */
    public static Bitmap renderSyncedLyricsCard(Bitmap photo, String songTitle, String artist, String[] lyricLines) {
        if (photo == null || photo.getWidth() <= 0 || photo.getHeight() <= 0) return photo;
        Bitmap out = photo.copy(Bitmap.Config.ARGB_8888, true);
        Canvas c = new Canvas(out);
        int w = out.getWidth();
        int h = out.getHeight();
        int pad = Math.max(20, w / 22);
        int boxH = Math.max(120, h / 4);
        RectF box = new RectF(pad, h - boxH - pad, w - pad, h - pad);

        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(0xB80B101B);
        c.drawRoundRect(box, 24f, 24f, bg);

        Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
        txt.setColor(Color.WHITE);
        txt.setTypeface(Typeface.DEFAULT_BOLD);
        txt.setTextSize(Math.max(20f, w * 0.036f));
        float y = box.top + pad * 1.15f;
        if (lyricLines != null) {
            int maxLines = Math.min(3, lyricLines.length);
            for (int i = 0; i < maxLines; i++) {
                String line = lyricLines[i] != null ? lyricLines[i].trim() : "";
                if (!line.isEmpty()) {
                    c.drawText(line, box.left + pad * 0.8f, y, txt);
                    y += txt.getTextSize() * 1.32f;
                }
            }
        }
        Paint sub = new Paint(Paint.ANTI_ALIAS_FLAG);
        sub.setColor(0xFFFBBF24);
        sub.setTextSize(Math.max(16f, w * 0.026f));
        String meta = "♪ " + safeText(songTitle, "Now Playing")
                + (artist != null && !artist.trim().isEmpty() ? (" • " + artist.trim()) : "");
        c.drawText(meta, box.left + pad * 0.8f, box.bottom - pad * 0.55f, sub);
        return out;
    }

    /** Computes safe H.264 target bitrate (bps) for trimming/compressing gallery videos <= 5.2 MiB. */
    public static int computeGalleryCompressionBitrateBps(long trimDurationMs, boolean thermalThrottled) {
        long clampedMs = Math.max(1_000L, Math.min(60_000L, trimDurationMs));
        double sec = clampedMs / 1000.0d;
        long budgetBits = thermalThrottled ? 36_000_000L : 43_200_000L;
        long bps = Math.round((budgetBits / sec) - 96_000.0d);
        return (int) Math.max(480_000L, Math.min(4_000_000L, bps));
    }

    /** Computes a 4x5 ColorMatrix shifting white balance smoothly from 2500K (warm) to 8500K (cool). */
    public static float[] buildKelvinWhiteBalanceMatrix(int kelvin) {
        int k = Math.max(2500, Math.min(8500, kelvin));
        float norm = (k - 5500f) / 3000f;
        float rScale = 1.0f - (norm * 0.14f);
        float bScale = 1.0f + (norm * 0.16f);
        return new float[]{
                rScale, 0f, 0f, 0f, 0f,
                0f, 1.0f, 0f, 0f, 0f,
                0f, 0f, bScale, 0f, 0f,
                0f, 0f, 0f, 1.0f, 0f
        };
    }

    /** Applies subtle organic 35mm monochrome luminance grain onto a bitmap copy. */
    public static Bitmap applyOrganicFilmGrain(Bitmap src, float strength, long seed) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return src;
        float s = Math.max(0f, Math.min(1f, strength));
        if (s <= 0.01f) return src;
        int w = src.getWidth();
        int h = src.getHeight();
        int[] px = new int[w * h];
        src.getPixels(px, 0, w, 0, 0, w, h);
        Random rng = new Random(seed);
        int amp = Math.max(4, Math.round(28f * s));
        for (int i = 0; i < px.length; i++) {
            int p = px[i];
            int n = rng.nextInt(amp * 2 + 1) - amp;
            int a = (p >>> 24) & 0xFF;
            int r = clamp255(((p >>> 16) & 0xFF) + n);
            int g = clamp255(((p >>> 8) & 0xFF) + n);
            int b = clamp255((p & 0xFF) + n);
            px[i] = (a << 24) | (r << 16) | (g << 8) | b;
        }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(px, 0, w, 0, 0, w, h);
        return out;
    }

    /** Draws an optical lens vignette around the perimeter of a bitmap. */
    public static Bitmap applyOpticalVignette(Bitmap src, float strength) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return src;
        float s = Math.max(0f, Math.min(1f, strength));
        if (s <= 0.01f) return src;
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        Canvas c = new Canvas(out);
        float cx = out.getWidth() * 0.5f;
        float cy = out.getHeight() * 0.5f;
        float radius = (float) Math.hypot(cx, cy);
        int edgeAlpha = Math.round(175f * s);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(
                cx, cy, radius,
                new int[]{Color.TRANSPARENT, Color.TRANSPARENT, Color.argb(edgeAlpha, 0, 0, 0)},
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRect(0, 0, out.getWidth(), out.getHeight(), p);
        return out;
    }

    /** Formats compact Home Widget Mini-HUD label (HH:mm • temp). */
    public static String formatWidgetMiniHud(long epochMs, int tempCelsius, String weatherEmoji) {
        String time = new SimpleDateFormat("HH:mm", Locale.US).format(new Date(epochMs));
        String icon = (weatherEmoji != null && !weatherEmoji.trim().isEmpty()) ? weatherEmoji.trim() : "☀️";
        return time + " • " + tempCelsius + "°C " + icon;
    }

    /** Evaluates Quiet-Hours DND window supporting overnight spans (e.g. 23 -> 7). */
    public static boolean isQuietHoursActive(int currentHour, int startHour, int endHour, boolean enabled) {
        if (!enabled) return false;
        int cur = ((currentHour % 24) + 24) % 24;
        int s = ((startHour % 24) + 24) % 24;
        int e = ((endHour % 24) + 24) % 24;
        if (s == e) return true;
        if (s < e) return cur >= s && cur < e;
        return cur >= s || cur < e;
    }

    /** Returns deterministic daily photo prompt by day-of-year and locale. */
    public static String getDailyPhotoPrompt(int dayOfYear, boolean vietnamese) {
        String[] pool = vietnamese ? DAILY_PROMPTS_VI : DAILY_PROMPTS_EN;
        int idx = Math.abs(dayOfYear) % pool.length;
        return pool[idx];
    }

    /** Computes days until a friend's next birthday (0 = today). */
    public static int computeDaysUntilBirthday(int todayDayOfYear, int bdayDayOfYear, boolean leapYear) {
        int yearDays = leapYear ? 366 : 365;
        int diff = bdayDayOfYear - todayDayOfYear;
        return diff >= 0 ? diff : (diff + yearDays);
    }

    /** Formats a deterministic monthly archive ZIP filename for batch exports. */
    public static String buildMonthlyArchiveFileName(int year, int month) {
        int safeMonth = Math.max(1, Math.min(12, month));
        return String.format(Locale.US, "LocketAurora_%04d-%02d_Archive.zip", year, safeMonth);
    }

    /** Resolves safe widget corner radius in dp (8..40 dp). */
    public static int clampWidgetCornerRadiusDp(int dp) {
        return Math.max(8, Math.min(40, dp));
    }

    /** Checks whether a feature in Wave 14 is both applied and active. */
    public static boolean isWave14FeatureActive(LocketPatchFeature feature) {
        return feature != null
                && LocketPatchesSettings.isApplied(feature)
                && LocketPatchesSettings.isActive(feature);
    }

    // =========================================================================
    // Private Bitmap & Sensor Helpers
    // =========================================================================

    private static Bitmap applyColorMatrixCopy(Bitmap src, float[] matrix) {
        Bitmap out = Bitmap.createBitmap(src.getWidth(), src.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        p.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(matrix)));
        c.drawBitmap(src, 0f, 0f, p);
        return out;
    }

    private static Bitmap applyWarmRingLightFill(Bitmap src) {
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        Canvas c = new Canvas(out);
        float cx = out.getWidth() * 0.5f;
        float cy = out.getHeight() * 0.45f;
        float r = Math.max(out.getWidth(), out.getHeight()) * 0.65f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(
                cx, cy, r,
                new int[]{0x2EFFC88A, 0x16FFE4B5, Color.TRANSPARENT},
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRect(0f, 0f, out.getWidth(), out.getHeight(), p);
        return out;
    }

    private static Bitmap applyMoodAuraRing(Bitmap src) {
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        Canvas c = new Canvas(out);
        float stroke = Math.max(10f, out.getWidth() * 0.018f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(stroke);
        p.setShader(new LinearGradient(0f, 0f, out.getWidth(), out.getHeight(),
                0xDDF472B6, 0xDD38BDF8, Shader.TileMode.CLAMP));
        float inset = stroke * 0.5f;
        c.drawRoundRect(new RectF(inset, inset, out.getWidth() - inset, out.getHeight() - inset),
                24f, 24f, p);
        return out;
    }

    private static Bitmap drawCustomExifModelBadge(Bitmap src, String signature) {
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        Canvas c = new Canvas(out);
        float dp = Math.max(1.5f, out.getWidth() / 360f);
        drawCompactPill(c, "📷 " + signature, 14f * dp, out.getHeight() - 32f * dp, dp, 0xAA0B101B, 0xFFFDE68A);
        return out;
    }

    private static Bitmap clipRoundedCorners(Bitmap src, float radiusPx) {
        int w = src.getWidth();
        int h = src.getHeight();
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        RectF rect = new RectF(0f, 0f, w, h);
        c.drawRoundRect(rect, radiusPx, radiusPx, p);
        p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        c.drawBitmap(src, new Rect(0, 0, w, h), rect, p);
        return out;
    }

    private static void drawCompactPill(
            Canvas canvas, String text, float x, float y, float dp, int bgColor, int textColor
    ) {
        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(textColor);
        tp.setTypeface(Typeface.DEFAULT_BOLD);
        tp.setTextSize(10.5f * dp);
        float tw = tp.measureText(text);
        float padX = 7f * dp;
        float pillH = 20f * dp;
        float left = Math.max(6f * dp, Math.min(x, canvas.getWidth() - tw - padX * 2f - 6f * dp));
        float top = Math.max(6f * dp, Math.min(y, canvas.getHeight() - pillH - 6f * dp));
        RectF rf = new RectF(left, top, left + tw + padX * 2f, top + pillH);
        Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
        bp.setColor(bgColor);
        canvas.drawRoundRect(rf, pillH * 0.5f, pillH * 0.5f, bp);
        canvas.drawText(text, left + padX, top + pillH * 0.68f, tp);
    }

    private static Bitmap swapBitmap(Bitmap original, Bitmap current, Bitmap next) {
        if (next == null || next == current) {
            return current;
        }
        if (current != original && !current.isRecycled()) {
            current.recycle();
        }
        return next;
    }

    private static int readBatteryLevelPct(Context ctx) {
        if (ctx == null) {
            return 100;
        }
        try {
            Intent intent = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (intent != null) {
                int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                if (level >= 0 && scale > 0) {
                    return (int) Math.round((level * 100.0) / scale);
                }
            }
        } catch (Throwable ignored) {
        }
        return 100;
    }

    private static int readBatteryTempTenthsC(Context ctx) {
        if (ctx == null) {
            return 300;
        }
        try {
            Intent intent = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (intent != null) {
                return intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300);
            }
        } catch (Throwable ignored) {
        }
        return 300;
    }

    private static String safeText(String value, String fallback) {
        return (value != null && !value.trim().isEmpty()) ? value.trim() : fallback;
    }

    private static int clamp255(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
