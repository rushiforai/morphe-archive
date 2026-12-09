// extensions/youtubekids/src/main/java/app/zaxor/extension/youtubekids/YouTubeKidsWaveVHelpers.java
// Java / Android API 26+ / 6 Wave V Child Safety, Wellness & Accessibility Engines for YouTube Kids X0R

package app.zaxor.extension.youtubekids;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class YouTubeKidsWaveVHelpers {

    private static final String PREFS_NAME = "zaxor_ytkids_wavev";
    private static final String KEY_BEDTIME_START_HOUR = "yk_bedtime_start_hour";
    private static final String KEY_BEDTIME_END_HOUR = "yk_bedtime_end_hour";
    private static final String KEY_BREAK_INTERVAL_MIN = "yk_break_interval_min";
    private static final String KEY_SAFE_VOL_PCT = "yk_safe_vol_pct";
    private static final String KEY_WATCH_LOG_JSON = "yk_watch_log_json";

    private static final int DEFAULT_BEDTIME_START = 20;
    private static final int DEFAULT_BEDTIME_END = 6;
    private static final int DEFAULT_BREAK_INTERVAL_MIN = 25;
    private static final int DEFAULT_SAFE_VOL_PCT = 65;
    private static final long BACK_LOCK_WINDOW_MS = 2000L;
    private static final int TAG_CAPTION_ORIG_STYLE = (0x5A << 24) | 0x0401;

    private static final class SavedCaptionStyle {
        final ColorStateList textColors;
        final Drawable background;
        final float textSizePx;

        SavedCaptionStyle(ColorStateList textColors, Drawable background, float textSizePx) {
            this.textColors = textColors;
            this.background = background;
            this.textSizePx = textSizePx;
        }
    }

    private static final Map<TextView, SavedCaptionStyle> STYLED_CAPTIONS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static volatile SharedPreferences prefs;
    private static volatile long sessionStartMs = 0L;
    private static volatile long lastResumeMs = 0L;
    private static volatile long lastBackPressMs = 0L;

    private YouTubeKidsWaveVHelpers() {
    }

    public static void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        Context target = app != null ? app : ctx;
        if (prefs == null) {
            synchronized (YouTubeKidsWaveVHelpers.class) {
                if (prefs == null) prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            }
        }
    }

    static void initForTests(SharedPreferences p) {
        prefs = p;
    }

    static void clearForTests() {
        prefs = null;
        sessionStartMs = 0L;
        lastResumeMs = 0L;
        lastBackPressMs = 0L;
        STYLED_CAPTIONS.clear();
    }

    public static void onActivityResumed(Activity a) {
        if (a == null || a instanceof YouTubeKidsSettingsActivity) return;
        long now = System.currentTimeMillis();
        if (sessionStartMs == 0L) sessionStartMs = now;
        lastResumeMs = now;
        enforceSafeVolumeCeiling(a);
        applyHighContrastCaptionsToDecor(a);
        if (isBreakReminderDue(now)) {
            acknowledgeBreak(now);
            try {
                Toast.makeText(a,
                        YouTubeKidsCore.t("Time for a short eye break!", "Đến giờ cho bé nghỉ mắt một chút rồi!"),
                        Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void onActivityPaused() {
        long start = lastResumeMs;
        lastResumeMs = 0L;
        if (start > 0L) {
            long elapsedSec = (System.currentTimeMillis() - start) / 1000L;
            if (elapsedSec > 0L && elapsedSec < 86400L) {
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
                recordWatchSessionSeconds(today, (int) elapsedSec);
            }
        }
    }

    // 1. BEDTIME_GENTLE_DIMMER
    public static int getBedtimeStartHour() {
        SharedPreferences p = prefs;
        return p == null ? DEFAULT_BEDTIME_START : Math.max(17, Math.min(23, p.getInt(KEY_BEDTIME_START_HOUR, DEFAULT_BEDTIME_START)));
    }

    public static void setBedtimeSchedule(int startHour, int endHour) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit()
                    .putInt(KEY_BEDTIME_START_HOUR, Math.max(17, Math.min(23, startHour)))
                    .putInt(KEY_BEDTIME_END_HOUR, Math.max(4, Math.min(9, endHour)))
                    .commit();
        }
    }

    public static int getBedtimeEndHour() {
        SharedPreferences p = prefs;
        return p == null ? DEFAULT_BEDTIME_END : Math.max(4, Math.min(9, p.getInt(KEY_BEDTIME_END_HOUR, DEFAULT_BEDTIME_END)));
    }

    public static int computeBedtimeDimmerLevel(int hourOfDay, int manualLevel) {
        int clampedManual = Math.max(0, Math.min(65, manualLevel));
        if (!YouTubeKidsCore.isActive(YouTubeKidsCore.Feature.BEDTIME_GENTLE_DIMMER)) {
            return clampedManual;
        }
        int start = getBedtimeStartHour();
        int end = getBedtimeEndHour();
        boolean inBedtime = (hourOfDay >= start) || (hourOfDay < end);
        if (!inBedtime) {
            return clampedManual;
        }
        int bedtimeLevel;
        if (hourOfDay == start) {
            bedtimeLevel = 25;
        } else if (hourOfDay == start + 1) {
            bedtimeLevel = 40;
        } else {
            bedtimeLevel = 52;
        }
        YouTubeKidsCore.hit(YouTubeKidsCore.Feature.BEDTIME_GENTLE_DIMMER.featureId);
        return Math.max(clampedManual, bedtimeLevel);
    }

    public static int resolveEffectiveDimmerLevel(int manualLevel) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return computeBedtimeDimmerLevel(hour, manualLevel);
    }

    // 2. SESSION_BREAK_REMINDER
    public static int getBreakIntervalMinutes() {
        SharedPreferences p = prefs;
        return p == null ? DEFAULT_BREAK_INTERVAL_MIN : Math.max(10, Math.min(90, p.getInt(KEY_BREAK_INTERVAL_MIN, DEFAULT_BREAK_INTERVAL_MIN)));
    }

    public static void setBreakIntervalMinutes(int minutes) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_BREAK_INTERVAL_MIN, Math.max(10, Math.min(90, minutes))).commit();
    }

    public static void startSessionAt(long startMs) {
        sessionStartMs = startMs;
    }

    public static boolean isBreakReminderDue(long nowMs) {
        if (!YouTubeKidsCore.isActive(YouTubeKidsCore.Feature.SESSION_BREAK_REMINDER)) {
            return false;
        }
        if (sessionStartMs <= 0L) {
            sessionStartMs = nowMs;
            return false;
        }
        long intervalMs = getBreakIntervalMinutes() * 60_000L;
        boolean due = nowMs >= sessionStartMs + intervalMs;
        if (due) YouTubeKidsCore.hit(YouTubeKidsCore.Feature.SESSION_BREAK_REMINDER.featureId);
        return due;
    }

    public static void acknowledgeBreak(long nowMs) {
        sessionStartMs = nowMs;
    }

    // 3. SAFE_VOLUME_CEILING
    public static int getSafeVolumePercent() {
        SharedPreferences p = prefs;
        return p == null ? DEFAULT_SAFE_VOL_PCT : Math.max(40, Math.min(85, p.getInt(KEY_SAFE_VOL_PCT, DEFAULT_SAFE_VOL_PCT)));
    }

    public static void setSafeVolumePercent(int pct) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_SAFE_VOL_PCT, Math.max(40, Math.min(85, pct))).commit();
    }

    public static int computeSafeVolumeIndex(int currentIndex, int maxIndex) {
        if (!YouTubeKidsCore.isActive(YouTubeKidsCore.Feature.SAFE_VOLUME_CEILING) || maxIndex <= 0) {
            return currentIndex;
        }
        int cap = Math.max(1, Math.round((getSafeVolumePercent() / 100f) * maxIndex));
        if (currentIndex > cap) {
            YouTubeKidsCore.hit(YouTubeKidsCore.Feature.SAFE_VOLUME_CEILING.featureId);
            return cap;
        }
        return currentIndex;
    }

    public static void enforceSafeVolumeCeiling(Context ctx) {
        if (ctx == null || !YouTubeKidsCore.isActive(YouTubeKidsCore.Feature.SAFE_VOLUME_CEILING)) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            int safe = computeSafeVolumeIndex(cur, max);
            if (safe < cur) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, safe, 0);
            }
        } catch (Throwable ignored) {
        }
    }

    // 4. HIGH_CONTRAST_CAPTIONS
    public static int resolveCaptionForegroundColor(int stockColor) {
        if (!YouTubeKidsCore.isActive(YouTubeKidsCore.Feature.HIGH_CONTRAST_CAPTIONS)) return stockColor;
        YouTubeKidsCore.hit(YouTubeKidsCore.Feature.HIGH_CONTRAST_CAPTIONS.featureId);
        return 0xFFFFFFFF;
    }

    public static int resolveCaptionBackgroundColor(int stockBg) {
        if (!YouTubeKidsCore.isActive(YouTubeKidsCore.Feature.HIGH_CONTRAST_CAPTIONS)) return stockBg;
        return 0xE6000000;
    }

    public static float resolveCaptionFontScale(float stockScale) {
        if (!YouTubeKidsCore.isActive(YouTubeKidsCore.Feature.HIGH_CONTRAST_CAPTIONS)) return stockScale;
        return Math.max(stockScale, 1.15f);
    }

    public static boolean isCaptionViewCandidate(String className, String idName) {
        String c = className != null ? className.toLowerCase(Locale.ROOT) : "";
        String i = idName != null ? idName.toLowerCase(Locale.ROOT) : "";
        return c.contains("caption") || c.contains("subtitle")
                || i.contains("caption") || i.contains("subtitle");
    }

    public static float computeScaledCaptionSizePx(float originalSizePx) {
        if (originalSizePx <= 0f) return originalSizePx;
        return originalSizePx * resolveCaptionFontScale(1.0f);
    }

    public static void applyHighContrastCaptionsToDecor(final Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed() || a instanceof YouTubeKidsSettingsActivity) return;
        try {
            Window w = a.getWindow();
            if (w == null) return;
            final View decor = w.getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            final boolean active = YouTubeKidsCore.isActive(YouTubeKidsCore.Feature.HIGH_CONTRAST_CAPTIONS);
            applyOrRestoreCaptionsOnRoot(a, (ViewGroup) decor, active);
            if (active) {
                decor.post(new Runnable() {
                    @Override
                    public void run() {
                        if (a.isFinishing() || a.isDestroyed()) return;
                        boolean stillActive = YouTubeKidsCore.isActive(YouTubeKidsCore.Feature.HIGH_CONTRAST_CAPTIONS);
                        applyOrRestoreCaptionsOnRoot(a, (ViewGroup) decor, stillActive);
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyOrRestoreCaptionsOnRoot(Activity a, ViewGroup decor, boolean active) {
        if (!active) {
            restoreCaptionViews(decor, 0);
            restoreTrackedCaptionViews();
            return;
        }
        float density = 1.0f;
        try {
            density = a.getResources().getDisplayMetrics().density;
        } catch (Throwable ignored) {
        }
        styleCaptionViews(a, decor, density, 0);
    }

    private static void styleCaptionViews(Context ctx, ViewGroup root, float density, int depth) {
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
                if (isCaptionViewCandidate(tv.getClass().getName(), idName)) {
                    Object existingTag = tv.getTag(TAG_CAPTION_ORIG_STYLE);
                    SavedCaptionStyle snap;
                    if (existingTag instanceof SavedCaptionStyle) {
                        snap = (SavedCaptionStyle) existingTag;
                    } else {
                        snap = new SavedCaptionStyle(tv.getTextColors(), tv.getBackground(), tv.getTextSize());
                        tv.setTag(TAG_CAPTION_ORIG_STYLE, snap);
                    }
                    STYLED_CAPTIONS.put(tv, snap);
                    tv.setTextColor(resolveCaptionForegroundColor(0xFFFFFFFF));
                    GradientDrawable bg = new GradientDrawable();
                    bg.setColor(resolveCaptionBackgroundColor(0x00000000));
                    bg.setCornerRadius(6f * density);
                    tv.setBackground(bg);
                    if (snap.textSizePx > 0f) {
                        tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, computeScaledCaptionSizePx(snap.textSizePx));
                    }
                }
            } else if (child instanceof ViewGroup) {
                styleCaptionViews(ctx, (ViewGroup) child, density, depth + 1);
            }
        }
    }

    private static void restoreCaptionViews(ViewGroup root, int depth) {
        if (root == null || depth > 16) return;
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                Object tag = tv.getTag(TAG_CAPTION_ORIG_STYLE);
                if (tag instanceof SavedCaptionStyle) {
                    restoreSingleCaptionView(tv, (SavedCaptionStyle) tag);
                    STYLED_CAPTIONS.remove(tv);
                }
            } else if (child instanceof ViewGroup) {
                restoreCaptionViews((ViewGroup) child, depth + 1);
            }
        }
    }

    private static void restoreTrackedCaptionViews() {
        synchronized (STYLED_CAPTIONS) {
            Iterator<Map.Entry<TextView, SavedCaptionStyle>> it = STYLED_CAPTIONS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<TextView, SavedCaptionStyle> e = it.next();
                TextView tv = e.getKey();
                SavedCaptionStyle snap = e.getValue();
                if (tv != null && snap != null) {
                    restoreSingleCaptionView(tv, snap);
                }
                it.remove();
            }
        }
    }

    private static void restoreSingleCaptionView(TextView tv, SavedCaptionStyle snap) {
        try {
            if (snap.textColors != null) tv.setTextColor(snap.textColors);
            tv.setBackground(snap.background);
            if (snap.textSizePx > 0f) tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, snap.textSizePx);
            tv.setTag(TAG_CAPTION_ORIG_STYLE, null);
        } catch (Throwable ignored) {
        }
    }

    // 5. ACCIDENTAL_BACK_LOCK
    public static boolean shouldInterceptBackPress(long nowMs) {
        if (!YouTubeKidsCore.isActive(YouTubeKidsCore.Feature.ACCIDENTAL_BACK_LOCK)) {
            return false;
        }
        if (lastBackPressMs > 0L && nowMs >= lastBackPressMs && (nowMs - lastBackPressMs) <= BACK_LOCK_WINDOW_MS) {
            lastBackPressMs = 0L;
            return false;
        }
        lastBackPressMs = nowMs;
        YouTubeKidsCore.hit(YouTubeKidsCore.Feature.ACCIDENTAL_BACK_LOCK.featureId);
        return true;
    }

    public static boolean shouldInterceptActivityBack(Activity activity) {
        if (activity == null) return false;
        boolean block = shouldInterceptBackPress(System.currentTimeMillis());
        if (block) {
            try {
                Toast.makeText(activity,
                        YouTubeKidsCore.t("Press Back again to exit", "Bấm Back lần nữa để thoát"),
                        Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
            }
        }
        return block;
    }

    // 6. LOCAL_WATCH_TIME_SUMMARY
    public static boolean recordWatchSessionSeconds(String dateKey, int seconds) {
        if (!YouTubeKidsCore.isActive(YouTubeKidsCore.Feature.LOCAL_WATCH_TIME_SUMMARY)) return false;
        SharedPreferences p = prefs;
        if (p == null || dateKey == null || dateKey.trim().isEmpty() || seconds <= 0) return false;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_WATCH_LOG_JSON, "{}"));
            int cur = obj.optInt(dateKey.trim(), 0);
            obj.put(dateKey.trim(), cur + seconds);
            YouTubeKidsCore.hit(YouTubeKidsCore.Feature.LOCAL_WATCH_TIME_SUMMARY.featureId);
            return p.edit().putString(KEY_WATCH_LOG_JSON, obj.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }

    public static int getDailyWatchMinutes(String dateKey) {
        SharedPreferences p = prefs;
        if (p == null || dateKey == null || dateKey.trim().isEmpty()) return 0;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_WATCH_LOG_JSON, "{}"));
            return obj.optInt(dateKey.trim(), 0) / 60;
        } catch (Throwable e) {
            return 0;
        }
    }

    public static String getTodayDateKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String formatWatchSummaryReport(String todayKey) {
        String key = (todayKey != null && !todayKey.trim().isEmpty()) ? todayKey.trim() : getTodayDateKey();
        int todayMin = getDailyWatchMinutes(key);
        StringBuilder sb = new StringBuilder();
        sb.append(YouTubeKidsCore.t("Today (" + key + "): " + todayMin + " min",
                "Hôm nay (" + key + "): " + todayMin + " phút"));
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                JSONObject obj = new JSONObject(p.getString(KEY_WATCH_LOG_JSON, "{}"));
                Map<String, Integer> sorted = new TreeMap<>(Collections.reverseOrder());
                Iterator<String> it = obj.keys();
                int totalSec = 0;
                while (it.hasNext()) {
                    String k = it.next();
                    int sec = obj.optInt(k, 0);
                    if (sec > 0) {
                        sorted.put(k, sec);
                        totalSec += sec;
                    }
                }
                if (!sorted.isEmpty()) {
                    sb.append("\n\n").append(YouTubeKidsCore.t(
                            "Total logged: " + (totalSec / 60) + " min (" + sorted.size() + " day(s))",
                            "Tổng đã ghi: " + (totalSec / 60) + " phút (" + sorted.size() + " ngày)"));
                    int shown = 0;
                    for (Map.Entry<String, Integer> e : sorted.entrySet()) {
                        if (shown >= 7) break;
                        sb.append("\n• ").append(e.getKey()).append(": ").append(e.getValue() / 60)
                                .append(YouTubeKidsCore.t(" min", " phút"));
                        shown++;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return sb.toString();
    }

    public static String exportWatchSummaryJson() {
        if (!YouTubeKidsCore.isActive(YouTubeKidsCore.Feature.LOCAL_WATCH_TIME_SUMMARY)) return "{}";
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-ytkids-watchtime-v1");
            SharedPreferences p = prefs;
            JSONObject days = p != null ? new JSONObject(p.getString(KEY_WATCH_LOG_JSON, "{}")) : new JSONObject();
            JSONObject clean = new JSONObject();
            Iterator<String> it = days.keys();
            while (it.hasNext()) {
                String k = it.next();
                clean.put(k, days.optInt(k, 0));
            }
            root.put("dailySeconds", clean);
            return root.toString(2);
        } catch (Throwable e) {
            return "{}";
        }
    }
}
