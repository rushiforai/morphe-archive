// extensions/youtubevr/src/main/java/app/zaxor/extension/youtubevr/YouTubeVrWaveVHelpers.java
// Java / Android API 26+ / 6 Wave V VR Comfort, Thermal Pacing, Anti-Halation A11y, Ear Safety & Local Bookmark Engines

package app.zaxor.extension.youtubevr;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class YouTubeVrWaveVHelpers {

    private static final String PREFS_NAME = "zaxor_youtubevr_wavev";
    private static final String KEY_VIGNETTE_MAX_ALPHA = "ytvr_vignette_max_pct";
    private static final String KEY_AUDIO_CEILING_PCT = "ytvr_audio_ceiling_pct";
    private static final String KEY_EYE_BREAK_MIN = "ytvr_eye_break_min";
    private static final String KEY_BOOKMARKS_JSON = "ytvr_bookmarks_json";

    private static final int DEFAULT_VIGNETTE_MAX_PCT = 55;
    private static final int DEFAULT_AUDIO_CEILING_PCT = 75;
    private static final int DEFAULT_EYE_BREAK_MIN = 30;
    private static final int MAX_BOOKMARKS = 80;
    private static final int MAX_JSON_BYTES = 32 * 1024;
    private static final float COMFORT_ANGULAR_THRESHOLD_DPS = 45.0f;
    private static final long THERMAL_TICK_MS = 15_000L;
    private static final String TAG_COMFORT_VIGNETTE = "zaxor_ytvr_comfort_vignette";
    private static final int TAG_VR_SUBTITLE_ORIG_STYLE = (0x5A << 24) | 0x0601;

    private static final class SavedVrSubtitleStyle {
        final ColorStateList textColors;
        final Drawable background;
        final float textSizePx;

        SavedVrSubtitleStyle(ColorStateList textColors, Drawable background, float textSizePx) {
            this.textColors = textColors;
            this.background = background;
            this.textSizePx = textSizePx;
        }
    }

    private static final Map<TextView, SavedVrSubtitleStyle> STYLED_SUBTITLES =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, Float> SAVED_THERMAL_REFRESH =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final AtomicBoolean THERMAL_TICKER_ACTIVE = new AtomicBoolean(false);

    private static volatile SharedPreferences prefs;
    private static volatile long vrSessionStartMs = 0L;
    private static volatile int lastThermalStatus = 0;
    private static volatile Handler thermalHandler;
    private static volatile Runnable thermalTickRunnable;

    private YouTubeVrWaveVHelpers() {
    }

    public static void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        Context target = app != null ? app : ctx;
        if (prefs == null) {
            synchronized (YouTubeVrWaveVHelpers.class) {
                if (prefs == null) prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            }
        }
    }

    static void initForTests(SharedPreferences p) {
        prefs = p;
    }

    static void clearForTests() {
        stopThermalTicker();
        prefs = null;
        vrSessionStartMs = 0L;
        lastThermalStatus = 0;
        STYLED_SUBTITLES.clear();
        SAVED_THERMAL_REFRESH.clear();
    }

    public static void onActivityResumed(Activity a) {
        if (a == null || a instanceof YouTubeVrSettingsActivity) return;
        init(a);
        enforceHeadsetVolumeCeiling(a);
        syncActivityState(a);
        if (YouTubeVrCore.isActive(YouTubeVrCore.Feature.THERMAL_FRAME_PACING_GUARD)) {
            startThermalTicker();
        }
        long now = System.currentTimeMillis();
        if (isEyeBreakDue(now)) {
            acknowledgeEyeBreak(now);
            try {
                Toast.makeText(a,
                        YouTubeVrCore.t("VR eye rest reminder: take a 2-minute break", "Nhắc nghỉ mắt VR: hãy thư giãn mắt 2 phút nhé"),
                        Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void onActivityPaused(Activity a) {
        if (a == null || a instanceof YouTubeVrSettingsActivity) return;
        stopThermalTicker();
    }

    public static void onActivityDestroyed(Activity a) {
        if (a == null) return;
        SAVED_THERMAL_REFRESH.remove(a);
    }

    public static void syncActivityState(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed() || a instanceof YouTubeVrSettingsActivity) return;
        applyComfortVignetteOverlay(a, 0.0f);
        applyThermalFramePacing(a);
        applyHighContrastVrSubtitles(a);
        if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.THERMAL_FRAME_PACING_GUARD)) {
            stopThermalTicker();
        }
    }

    // 1. COMFORT_VIGNETTE_MOTION_GUARD
    public static int getVignetteMaxPercent() {
        SharedPreferences p = prefs;
        return p == null ? DEFAULT_VIGNETTE_MAX_PCT : Math.max(20, Math.min(80, p.getInt(KEY_VIGNETTE_MAX_ALPHA, DEFAULT_VIGNETTE_MAX_PCT)));
    }

    public static void setVignetteMaxPercent(int pct) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_VIGNETTE_MAX_ALPHA, Math.max(20, Math.min(80, pct))).commit();
    }

    public static float computeVignetteOpacity(float angularVelocityDegPerSec) {
        if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.COMFORT_VIGNETTE_MOTION_GUARD)) {
            return 0.0f;
        }
        float absVel = Math.abs(angularVelocityDegPerSec);
        if (absVel <= COMFORT_ANGULAR_THRESHOLD_DPS) {
            return 0.0f;
        }
        float norm = Math.min(1.0f, (absVel - COMFORT_ANGULAR_THRESHOLD_DPS) / 135.0f);
        float maxOpacity = getVignetteMaxPercent() / 100.0f;
        YouTubeVrCore.hit(YouTubeVrCore.Feature.COMFORT_VIGNETTE_MOTION_GUARD.featureId);
        return norm * maxOpacity;
    }

    public static float computeComfortVignetteAlpha(float angularVelocityDegPerSec) {
        if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.COMFORT_VIGNETTE_MOTION_GUARD)) {
            return 0.0f;
        }
        float dynamicOpacity = computeVignetteOpacity(angularVelocityDegPerSec);
        if (dynamicOpacity > 0.0f) {
            return dynamicOpacity;
        }
        // Subtle baseline peripheral comfort ring when enabled
        float baseline = (getVignetteMaxPercent() / 100.0f) * 0.45f;
        YouTubeVrCore.hit(YouTubeVrCore.Feature.COMFORT_VIGNETTE_MOTION_GUARD.featureId);
        return Math.max(0.08f, Math.min(0.80f, baseline));
    }

    public static void applyComfortVignetteOverlay(Activity a, float angularVelocityDegPerSec) {
        if (a == null || a.isFinishing() || a.isDestroyed() || a instanceof YouTubeVrSettingsActivity) return;
        try {
            Window w = a.getWindow();
            if (w == null) return;
            View decor = w.getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) decor;
            View existing = root.findViewWithTag(TAG_COMFORT_VIGNETTE);
            if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.COMFORT_VIGNETTE_MOTION_GUARD)) {
                if (existing != null) root.removeView(existing);
                return;
            }
            float opacity = computeComfortVignetteAlpha(angularVelocityDegPerSec);
            int edgeAlpha = Math.max(0, Math.min(220, Math.round(opacity * 255f)));
            int width = root.getWidth() > 0 ? root.getWidth() : a.getResources().getDisplayMetrics().widthPixels;
            int height = root.getHeight() > 0 ? root.getHeight() : a.getResources().getDisplayMetrics().heightPixels;
            float radius = Math.max(240f, Math.max(width, height) * 0.65f);
            GradientDrawable vignette = new GradientDrawable();
            vignette.setGradientType(GradientDrawable.RADIAL_GRADIENT);
            vignette.setGradientRadius(radius);
            vignette.setColors(new int[]{Color.TRANSPARENT, Color.TRANSPARENT, Color.argb(edgeAlpha, 0, 0, 0)});
            if (existing == null) {
                View ov = new View(a);
                ov.setTag(TAG_COMFORT_VIGNETTE);
                ov.setClickable(false);
                ov.setFocusable(false);
                ov.setFocusableInTouchMode(false);
                ov.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                ov.setBackground(vignette);
                root.addView(ov, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } else {
                existing.setClickable(false);
                existing.setFocusable(false);
                existing.setBackground(vignette);
            }
        } catch (Throwable ignored) {
        }
    }

    // 2. THERMAL_FRAME_PACING_GUARD
    public static int getLastThermalStatus() {
        return lastThermalStatus;
    }

    static void setLastThermalStatusForTests(int status) {
        lastThermalStatus = status;
    }

    public static int readHeadsetThermalStatus(Context ctx) {
        if (ctx == null || Build.VERSION.SDK_INT < 29) return 0;
        try {
            PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
            return Api29.getCurrentThermalStatus(pm);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static void applyThermalFramePacing(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed() || a instanceof YouTubeVrSettingsActivity) return;
        Window w = a.getWindow();
        if (w == null) return;
        boolean active = YouTubeVrCore.isActive(YouTubeVrCore.Feature.THERMAL_FRAME_PACING_GUARD);
        try {
            if (!active) {
                lastThermalStatus = 0;
                restoreThermalRefreshRate(a, w);
                return;
            }
            int thermal = readHeadsetThermalStatus(a);
            lastThermalStatus = thermal;
            int targetHz = computeTargetVrRefreshHz(thermal);
            if (thermal >= 2) {
                WindowManager.LayoutParams lp = w.getAttributes();
                if (lp != null) {
                    synchronized (SAVED_THERMAL_REFRESH) {
                        if (!SAVED_THERMAL_REFRESH.containsKey(a)) {
                            SAVED_THERMAL_REFRESH.put(a, lp.preferredRefreshRate);
                        }
                    }
                    if (lp.preferredRefreshRate != (float) targetHz) {
                        lp.preferredRefreshRate = (float) targetHz;
                        w.setAttributes(lp);
                    }
                }
            } else {
                restoreThermalRefreshRate(a, w);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void restoreThermalRefreshRate(Activity a, Window w) {
        Float saved;
        synchronized (SAVED_THERMAL_REFRESH) {
            saved = SAVED_THERMAL_REFRESH.remove(a);
        }
        if (saved != null && w != null) {
            try {
                WindowManager.LayoutParams lp = w.getAttributes();
                if (lp != null) {
                    lp.preferredRefreshRate = saved;
                    w.setAttributes(lp);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void startThermalTicker() {
        try {
            Looper main = Looper.getMainLooper();
            if (main == null) return;
            if (!THERMAL_TICKER_ACTIVE.compareAndSet(false, true)) return;
            final Handler h = new Handler(main);
            thermalHandler = h;
            Runnable tick = new Runnable() {
                @Override
                public void run() {
                    if (!THERMAL_TICKER_ACTIVE.get()) return;
                    Activity act = YouTubeVrCore.getActiveActivity();
                    if (act != null && YouTubeVrCore.isActive(YouTubeVrCore.Feature.THERMAL_FRAME_PACING_GUARD)) {
                        applyThermalFramePacing(act);
                        h.postDelayed(this, THERMAL_TICK_MS);
                    } else {
                        THERMAL_TICKER_ACTIVE.set(false);
                    }
                }
            };
            thermalTickRunnable = tick;
            h.postDelayed(tick, THERMAL_TICK_MS);
        } catch (Throwable ignored) {
            THERMAL_TICKER_ACTIVE.set(false);
        }
    }

    public static void stopThermalTicker() {
        THERMAL_TICKER_ACTIVE.set(false);
        try {
            Handler h = thermalHandler;
            Runnable r = thermalTickRunnable;
            if (h != null && r != null) h.removeCallbacks(r);
        } catch (Throwable ignored) {
        }
        thermalTickRunnable = null;
    }

    private static final class Api29 {
        static int getCurrentThermalStatus(PowerManager pm) {
            return pm != null ? pm.getCurrentThermalStatus() : 0;
        }
    }

    public static int computeThermalQualityCapHeight(int preferredHeight, int thermalStatus) {
        if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.THERMAL_FRAME_PACING_GUARD)) {
            return preferredHeight;
        }
        int base = preferredHeight <= 0 ? 4320 : preferredHeight;
        if (thermalStatus >= 3) {
            YouTubeVrCore.hit(YouTubeVrCore.Feature.THERMAL_FRAME_PACING_GUARD.featureId);
            return Math.min(base, 1440);
        }
        if (thermalStatus >= 2) {
            YouTubeVrCore.hit(YouTubeVrCore.Feature.THERMAL_FRAME_PACING_GUARD.featureId);
            return Math.min(base, 2160);
        }
        return preferredHeight;
    }

    public static int computeTargetVrRefreshHz(int thermalStatus) {
        if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.THERMAL_FRAME_PACING_GUARD)) {
            return 90;
        }
        if (thermalStatus >= 3) {
            YouTubeVrCore.hit(YouTubeVrCore.Feature.THERMAL_FRAME_PACING_GUARD.featureId);
            return 60;
        }
        if (thermalStatus >= 2) {
            YouTubeVrCore.hit(YouTubeVrCore.Feature.THERMAL_FRAME_PACING_GUARD.featureId);
            return 72;
        }
        return 90;
    }

    // 3. HIGH_CONTRAST_VR_SUBTITLES (anti-halation warm-white on dark translucent backdrop)
    public static int resolveVrSubtitleTextColor(int stockColor) {
        if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.HIGH_CONTRAST_VR_SUBTITLES)) return stockColor;
        YouTubeVrCore.hit(YouTubeVrCore.Feature.HIGH_CONTRAST_VR_SUBTITLES.featureId);
        return 0xFFF5F3EA;
    }

    public static int resolveVrSubtitleBgColor(int stockBg) {
        if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.HIGH_CONTRAST_VR_SUBTITLES)) return stockBg;
        return 0xD9000000;
    }

    public static float resolveVrSubtitleScale(float stockScale) {
        if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.HIGH_CONTRAST_VR_SUBTITLES)) return stockScale;
        return Math.max(stockScale, 1.15f);
    }

    public static boolean isVrSubtitleViewCandidate(String className, String idName) {
        String c = className != null ? className.toLowerCase(Locale.ROOT) : "";
        String i = idName != null ? idName.toLowerCase(Locale.ROOT) : "";
        return c.contains("subtitle") || c.contains("caption")
                || i.contains("subtitle") || i.contains("caption");
    }

    public static float computeScaledVrSubtitleSizePx(float originalSizePx) {
        if (originalSizePx <= 0f) return originalSizePx;
        return originalSizePx * resolveVrSubtitleScale(1.0f);
    }

    public static void applyHighContrastVrSubtitles(final Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed() || a instanceof YouTubeVrSettingsActivity) return;
        try {
            Window w = a.getWindow();
            if (w == null) return;
            final View decor = w.getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            final boolean active = YouTubeVrCore.isActive(YouTubeVrCore.Feature.HIGH_CONTRAST_VR_SUBTITLES);
            applyOrRestoreVrSubtitles(a, (ViewGroup) decor, active);
            if (active) {
                decor.post(new Runnable() {
                    @Override
                    public void run() {
                        if (a.isFinishing() || a.isDestroyed()) return;
                        boolean stillActive = YouTubeVrCore.isActive(YouTubeVrCore.Feature.HIGH_CONTRAST_VR_SUBTITLES);
                        applyOrRestoreVrSubtitles(a, (ViewGroup) decor, stillActive);
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyOrRestoreVrSubtitles(Activity a, ViewGroup decor, boolean active) {
        if (!active) {
            restoreVrSubtitleViews(decor, 0);
            restoreTrackedVrSubtitles();
            return;
        }
        float density = 1.0f;
        try {
            density = a.getResources().getDisplayMetrics().density;
        } catch (Throwable ignored) {
        }
        styleVrSubtitleViews(a, decor, density, 0);
    }

    private static void styleVrSubtitleViews(Context ctx, ViewGroup root, float density, int depth) {
        if (root == null || depth > 16) return;
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                String idName = "";
                try {
                    if (tv.getId() != View.NO_ID) {
                        idName = ctx.getResources().getResourceEntryName(tv.getId());
                    }
                } catch (Throwable ignored) {
                }
                if (isVrSubtitleViewCandidate(tv.getClass().getName(), idName)) {
                    Object existingTag = tv.getTag(TAG_VR_SUBTITLE_ORIG_STYLE);
                    SavedVrSubtitleStyle snap;
                    if (existingTag instanceof SavedVrSubtitleStyle) {
                        snap = (SavedVrSubtitleStyle) existingTag;
                    } else {
                        snap = new SavedVrSubtitleStyle(tv.getTextColors(), tv.getBackground(), tv.getTextSize());
                        tv.setTag(TAG_VR_SUBTITLE_ORIG_STYLE, snap);
                    }
                    STYLED_SUBTITLES.put(tv, snap);
                    tv.setTextColor(resolveVrSubtitleTextColor(0xFFF5F3EA));
                    GradientDrawable bg = new GradientDrawable();
                    bg.setColor(resolveVrSubtitleBgColor(0x00000000));
                    bg.setCornerRadius(6f * density);
                    tv.setBackground(bg);
                    if (snap.textSizePx > 0f) {
                        tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, computeScaledVrSubtitleSizePx(snap.textSizePx));
                    }
                }
            } else if (child instanceof ViewGroup) {
                styleVrSubtitleViews(ctx, (ViewGroup) child, density, depth + 1);
            }
        }
    }

    private static void restoreVrSubtitleViews(ViewGroup root, int depth) {
        if (root == null || depth > 16) return;
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                Object tag = tv.getTag(TAG_VR_SUBTITLE_ORIG_STYLE);
                if (tag instanceof SavedVrSubtitleStyle) {
                    restoreSingleVrSubtitle(tv, (SavedVrSubtitleStyle) tag);
                    STYLED_SUBTITLES.remove(tv);
                }
            } else if (child instanceof ViewGroup) {
                restoreVrSubtitleViews((ViewGroup) child, depth + 1);
            }
        }
    }

    private static void restoreTrackedVrSubtitles() {
        synchronized (STYLED_SUBTITLES) {
            Iterator<Map.Entry<TextView, SavedVrSubtitleStyle>> it = STYLED_SUBTITLES.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<TextView, SavedVrSubtitleStyle> e = it.next();
                TextView tv = e.getKey();
                SavedVrSubtitleStyle snap = e.getValue();
                if (tv != null && snap != null) {
                    restoreSingleVrSubtitle(tv, snap);
                }
                it.remove();
            }
        }
    }

    private static void restoreSingleVrSubtitle(TextView tv, SavedVrSubtitleStyle snap) {
        try {
            if (snap.textColors != null) tv.setTextColor(snap.textColors);
            tv.setBackground(snap.background);
            if (snap.textSizePx > 0f) tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, snap.textSizePx);
            tv.setTag(TAG_VR_SUBTITLE_ORIG_STYLE, null);
        } catch (Throwable ignored) {
        }
    }

    // 4. SPATIAL_AUDIO_VOLUME_CEILING
    public static int getAudioCeilingPercent() {
        SharedPreferences p = prefs;
        return p == null ? DEFAULT_AUDIO_CEILING_PCT : Math.max(50, Math.min(90, p.getInt(KEY_AUDIO_CEILING_PCT, DEFAULT_AUDIO_CEILING_PCT)));
    }

    public static void setAudioCeilingPercent(int pct) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_AUDIO_CEILING_PCT, Math.max(50, Math.min(90, pct))).commit();
    }

    public static int computeSafeHeadsetVolumeIndex(int currentIndex, int maxIndex) {
        if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.SPATIAL_AUDIO_VOLUME_CEILING) || maxIndex <= 0) {
            return currentIndex;
        }
        int cap = Math.max(1, Math.round((getAudioCeilingPercent() / 100f) * maxIndex));
        if (currentIndex > cap) {
            YouTubeVrCore.hit(YouTubeVrCore.Feature.SPATIAL_AUDIO_VOLUME_CEILING.featureId);
            return cap;
        }
        return currentIndex;
    }

    public static void enforceHeadsetVolumeCeiling(Context ctx) {
        if (ctx == null || !YouTubeVrCore.isActive(YouTubeVrCore.Feature.SPATIAL_AUDIO_VOLUME_CEILING)) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            int safe = computeSafeHeadsetVolumeIndex(cur, max);
            if (safe < cur) am.setStreamVolume(AudioManager.STREAM_MUSIC, safe, 0);
        } catch (Throwable ignored) {
        }
    }

    // 5. SESSION_EYE_BREAK_REMINDER
    public static int getEyeBreakIntervalMinutes() {
        SharedPreferences p = prefs;
        return p == null ? DEFAULT_EYE_BREAK_MIN : Math.max(15, Math.min(90, p.getInt(KEY_EYE_BREAK_MIN, DEFAULT_EYE_BREAK_MIN)));
    }

    public static void setEyeBreakIntervalMinutes(int minutes) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_EYE_BREAK_MIN, Math.max(15, Math.min(90, minutes))).commit();
    }

    public static void startVrSessionAt(long startMs) {
        vrSessionStartMs = startMs;
    }

    public static boolean isEyeBreakDue(long nowMs) {
        if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.SESSION_EYE_BREAK_REMINDER)) {
            return false;
        }
        if (vrSessionStartMs <= 0L) {
            vrSessionStartMs = nowMs;
            return false;
        }
        boolean due = nowMs >= vrSessionStartMs + getEyeBreakIntervalMinutes() * 60_000L;
        if (due) YouTubeVrCore.hit(YouTubeVrCore.Feature.SESSION_EYE_BREAK_REMINDER.featureId);
        return due;
    }

    public static void acknowledgeEyeBreak(long nowMs) {
        vrSessionStartMs = nowMs;
    }

    // 6. LOCAL_VR_BOOKMARK_NOTES
    public static Map<String, String> getBookmarks() {
        Map<String, String> out = new LinkedHashMap<>();
        SharedPreferences p = prefs;
        if (p == null) return out;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_BOOKMARKS_JSON, "{}"));
            Iterator<String> it = obj.keys();
            while (it.hasNext() && out.size() < MAX_BOOKMARKS) {
                String k = it.next();
                String v = obj.optString(k, "").trim();
                if (k != null && !k.trim().isEmpty() && !v.isEmpty()) out.put(k.trim(), v);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static boolean addBookmark(String videoId, int timestampSec, String note) {
        if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.LOCAL_VR_BOOKMARK_NOTES)) return false;
        SharedPreferences p = prefs;
        if (p == null || videoId == null || note == null) return false;
        String key = videoId.trim() + "@" + Math.max(0, timestampSec) + "s";
        String val = note.trim();
        if (videoId.trim().isEmpty() || val.isEmpty() || val.length() > 300) return false;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_BOOKMARKS_JSON, "{}"));
            if (!obj.has(key) && obj.length() >= MAX_BOOKMARKS) return false;
            obj.put(key, val);
            YouTubeVrCore.hit(YouTubeVrCore.Feature.LOCAL_VR_BOOKMARK_NOTES.featureId);
            return p.edit().putString(KEY_BOOKMARKS_JSON, obj.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }

    public static boolean removeBookmark(String bookmarkKey) {
        SharedPreferences p = prefs;
        if (p == null || bookmarkKey == null) return false;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_BOOKMARKS_JSON, "{}"));
            if (!obj.has(bookmarkKey.trim())) return false;
            obj.remove(bookmarkKey.trim());
            return p.edit().putString(KEY_BOOKMARKS_JSON, obj.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }

    public static String exportBookmarksJson() {
        if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.LOCAL_VR_BOOKMARK_NOTES)) return "{}";
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-youtubevr-bookmarks-v1");
            JSONObject items = new JSONObject();
            for (Map.Entry<String, String> e : getBookmarks().entrySet()) items.put(e.getKey(), e.getValue());
            root.put("bookmarks", items);
            return root.toString(2);
        } catch (Throwable e) {
            return "{}";
        }
    }

    public static boolean importBookmarksJson(String json) {
        if (!YouTubeVrCore.isActive(YouTubeVrCore.Feature.LOCAL_VR_BOOKMARK_NOTES)) return false;
        if (json == null || json.length() > MAX_JSON_BYTES || json.trim().isEmpty()) return false;
        SharedPreferences p = prefs;
        if (p == null) return false;
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor-youtubevr-bookmarks-v1".equals(root.optString("schema"))) return false;
            JSONObject items = root.optJSONObject("bookmarks");
            if (items == null) return false;
            JSONObject clean = new JSONObject();
            Iterator<String> it = items.keys();
            int count = 0;
            while (it.hasNext() && count < MAX_BOOKMARKS) {
                String k = it.next();
                String v = items.optString(k, "").trim();
                if (k != null && !k.trim().isEmpty() && !v.isEmpty() && v.length() <= 300) {
                    clean.put(k.trim(), v);
                    count++;
                }
            }
            return p.edit().putString(KEY_BOOKMARKS_JSON, clean.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }
}
