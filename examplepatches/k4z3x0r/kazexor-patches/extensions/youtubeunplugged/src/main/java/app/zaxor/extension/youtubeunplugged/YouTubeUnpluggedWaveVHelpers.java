// extensions/youtubeunplugged/src/main/java/app/zaxor/extension/youtubeunplugged/YouTubeUnpluggedWaveVHelpers.java
// Java / Android API 26+ / 6 Wave V Mobile Live TV Data Guard, A11y, Sleep Timer, Audio, Thermal & Notes Engines

package app.zaxor.extension.youtubeunplugged;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class YouTubeUnpluggedWaveVHelpers {

    private static final String PREFS_NAME = "zaxor_youtubeunplugged_wavev";
    private static final String KEY_CELLULAR_CAP_KBPS = "ytu_cellular_cap_kbps";
    private static final String KEY_VOLUME_STEP_PCT = "ytu_vol_step_pct";
    private static final String KEY_CHANNEL_NOTES_JSON = "ytu_channel_notes_json";

    private static final int DEFAULT_CELLULAR_CAP_KBPS = 2500;
    private static final int DEFAULT_VOLUME_STEP_PCT = 3;
    private static final int MAX_NOTES = 60;
    private static final int MAX_JSON_BYTES = 32 * 1024;
    private static final long SLEEP_TICK_MS = 1_000L;
    private static final long THERMAL_TICK_MS = 15_000L;
    private static final long NOTICE_COOLDOWN_MS = 10L * 60_000L;
    private static final int TAG_LIVE_CAPTION_ORIG_STYLE = (0x5A << 24) | 0x0501;
    private static final String TAG_METERED_GUARD_PILL = "zaxor_ytu_metered_guard_pill";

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
    private static final Map<Activity, WeakReference<Window.Callback>> WRAPPED_CALLBACKS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, Float> SAVED_THERMAL_REFRESH =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static final AtomicBoolean SLEEP_TICKER_ACTIVE = new AtomicBoolean(false);
    private static final AtomicBoolean THERMAL_TICKER_ACTIVE = new AtomicBoolean(false);

    private static volatile SharedPreferences prefs;
    private static volatile long sleepDeadlineMs = 0L;
    private static volatile Handler sleepHandler;
    private static volatile Runnable sleepTickRunnable;
    private static volatile Handler thermalHandler;
    private static volatile Runnable thermalTickRunnable;
    private static volatile int fineVolumePercentTarget = -1;
    private static volatile long lastMeteredNoticeMs = 0L;
    private static volatile long lastThermalNoticeMs = 0L;
    private static volatile int lastThermalMaxHeightPx = 1080;
    private static volatile int lastMeteredEffectiveCapKbps = 0;

    private YouTubeUnpluggedWaveVHelpers() {
    }

    public static void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        Context target = app != null ? app : ctx;
        if (prefs == null) {
            synchronized (YouTubeUnpluggedWaveVHelpers.class) {
                if (prefs == null) prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            }
        }
    }

    static void initForTests(SharedPreferences p) {
        prefs = p;
    }

    static void clearForTests() {
        stopSleepTimerTicker();
        stopThermalTicker();
        prefs = null;
        sleepDeadlineMs = 0L;
        fineVolumePercentTarget = -1;
        lastMeteredNoticeMs = 0L;
        lastThermalNoticeMs = 0L;
        lastThermalMaxHeightPx = 1080;
        lastMeteredEffectiveCapKbps = 0;
        STYLED_CAPTIONS.clear();
        WRAPPED_CALLBACKS.clear();
        SAVED_THERMAL_REFRESH.clear();
    }

    public static void onActivityResumed(Activity a) {
        if (a == null || a instanceof YouTubeUnpluggedSettingsActivity) return;
        init(a);
        syncActivityState(a);
        if (isSleepTimerArmed()) {
            if (!onSleepTimerTick(System.currentTimeMillis()) && isSleepTimerArmed()) {
                startSleepTimerTicker();
            }
        }
        if (YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.THERMAL_STREAM_GOVERNOR)) {
            startThermalTicker();
        }
    }

    public static void onActivityPaused(Activity a) {
        if (a == null || a instanceof YouTubeUnpluggedSettingsActivity) return;
        stopThermalTicker();
    }

    public static void onActivityDestroyed(Activity a) {
        if (a == null) return;
        uninstallVolumeKeyCallback(a);
        SAVED_THERMAL_REFRESH.remove(a);
    }

    public static void syncActivityState(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed() || a instanceof YouTubeUnpluggedSettingsActivity) return;
        applyMeteredCellularBitrateGuard(a);
        applyHighContrastLiveCaptions(a);
        syncVolumeKeyFineStepCallback(a);
        applyThermalStreamGovernor(a);
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.SLEEP_TIMER_LIVE_TV)) {
            stopSleepTimerTicker();
        }
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.THERMAL_STREAM_GOVERNOR)) {
            stopThermalTicker();
        }
    }

    // 1. METERED_CELLULAR_BITRATE_GUARD
    public static int getCellularBitrateCapKbps() {
        SharedPreferences p = prefs;
        return p == null ? DEFAULT_CELLULAR_CAP_KBPS : Math.max(800, Math.min(8000, p.getInt(KEY_CELLULAR_CAP_KBPS, DEFAULT_CELLULAR_CAP_KBPS)));
    }

    public static void setCellularBitrateCapKbps(int kbps) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_CELLULAR_CAP_KBPS, Math.max(800, Math.min(8000, kbps))).commit();
    }

    public static int resolveMaxBitrateKbps(int requestedKbps, boolean isMetered) {
        if (!isMetered || !YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.METERED_CELLULAR_BITRATE_GUARD)) {
            return requestedKbps;
        }
        int cap = getCellularBitrateCapKbps();
        if (requestedKbps > cap) {
            YouTubeUnpluggedCore.hit(YouTubeUnpluggedCore.Feature.METERED_CELLULAR_BITRATE_GUARD.featureId);
            return cap;
        }
        return requestedKbps;
    }

    public static boolean isActiveNetworkMetered(Context ctx) {
        if (ctx == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm != null && cm.isActiveNetworkMetered();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int getLiveEffectiveBitrateCapKbps(Context ctx, int requestedKbps) {
        return resolveMaxBitrateKbps(requestedKbps, isActiveNetworkMetered(ctx));
    }

    public static int getLastMeteredEffectiveCapKbps() {
        return lastMeteredEffectiveCapKbps;
    }

    public static String formatMeteredGuardBadgeText(int capKbps) {
        return YouTubeUnpluggedCore.t("4G/5G Cap " + capKbps + "k", "Giới hạn 4G/5G " + capKbps + "k");
    }

    public static void applyMeteredCellularBitrateGuard(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed() || a instanceof YouTubeUnpluggedSettingsActivity) return;
        try {
            Window w = a.getWindow();
            View decor = w != null ? w.getDecorView() : null;
            ViewGroup root = decor instanceof ViewGroup ? (ViewGroup) decor : null;
            boolean active = YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.METERED_CELLULAR_BITRATE_GUARD);
            boolean metered = active && isActiveNetworkMetered(a);
            if (!metered) {
                lastMeteredEffectiveCapKbps = 0;
                if (root != null) {
                    View existing = root.findViewWithTag(TAG_METERED_GUARD_PILL);
                    if (existing != null) root.removeView(existing);
                }
                return;
            }
            int cap = resolveMaxBitrateKbps(6000, true);
            lastMeteredEffectiveCapKbps = cap;
            if (root != null) {
                View existing = root.findViewWithTag(TAG_METERED_GUARD_PILL);
                if (existing instanceof TextView) {
                    ((TextView) existing).setText(formatMeteredGuardBadgeText(cap));
                } else {
                    TextView pill = new TextView(a);
                    pill.setTag(TAG_METERED_GUARD_PILL);
                    pill.setText(formatMeteredGuardBadgeText(cap));
                    pill.setTextColor(Color.WHITE);
                    pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
                    pill.setTypeface(Typeface.DEFAULT_BOLD);
                    pill.setClickable(false);
                    pill.setFocusable(false);
                    pill.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    float d = a.getResources().getDisplayMetrics().density;
                    int ph = Math.round(8f * d), pv = Math.round(3f * d);
                    pill.setPadding(ph, pv, ph, pv);
                    GradientDrawable bg = new GradientDrawable();
                    bg.setColor(0xCC1E293B);
                    bg.setCornerRadius(12f * d);
                    pill.setBackground(bg);
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.gravity = Gravity.TOP | Gravity.START;
                    lp.topMargin = Math.round(36f * d);
                    lp.leftMargin = Math.round(12f * d);
                    root.addView(pill, lp);
                }
            }
            long now = System.currentTimeMillis();
            if (now - lastMeteredNoticeMs >= NOTICE_COOLDOWN_MS) {
                lastMeteredNoticeMs = now;
                Toast.makeText(a,
                        YouTubeUnpluggedCore.t("Metered cellular guard active (max " + cap + " kbps)",
                                "Đang bật giới hạn dữ liệu 4G/5G (tối đa " + cap + " kbps)"),
                        Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {
        }
    }

    // 2. HIGH_CONTRAST_LIVE_CAPTIONS
    public static int resolveLiveCaptionTextColor(int stockColor) {
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.HIGH_CONTRAST_LIVE_CAPTIONS)) return stockColor;
        YouTubeUnpluggedCore.hit(YouTubeUnpluggedCore.Feature.HIGH_CONTRAST_LIVE_CAPTIONS.featureId);
        return 0xFFFFFFFF;
    }

    public static int resolveLiveCaptionBgColor(int stockBg) {
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.HIGH_CONTRAST_LIVE_CAPTIONS)) return stockBg;
        return 0xEB000000;
    }

    public static float resolveLiveCaptionScale(float stockScale) {
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.HIGH_CONTRAST_LIVE_CAPTIONS)) return stockScale;
        return Math.max(stockScale, 1.15f);
    }

    public static boolean isLiveCaptionViewCandidate(String className, String idName) {
        String c = className != null ? className.toLowerCase(Locale.ROOT) : "";
        String i = idName != null ? idName.toLowerCase(Locale.ROOT) : "";
        return c.contains("caption") || c.contains("subtitle")
                || i.contains("caption") || i.contains("subtitle");
    }

    public static float computeScaledLiveCaptionSizePx(float originalSizePx) {
        if (originalSizePx <= 0f) return originalSizePx;
        return originalSizePx * resolveLiveCaptionScale(1.0f);
    }

    public static void applyHighContrastLiveCaptions(final Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed() || a instanceof YouTubeUnpluggedSettingsActivity) return;
        try {
            Window w = a.getWindow();
            if (w == null) return;
            final View decor = w.getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            final boolean active = YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.HIGH_CONTRAST_LIVE_CAPTIONS);
            applyOrRestoreLiveCaptions(a, (ViewGroup) decor, active);
            if (active) {
                decor.post(new Runnable() {
                    @Override
                    public void run() {
                        if (a.isFinishing() || a.isDestroyed()) return;
                        boolean stillActive = YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.HIGH_CONTRAST_LIVE_CAPTIONS);
                        applyOrRestoreLiveCaptions(a, (ViewGroup) decor, stillActive);
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyOrRestoreLiveCaptions(Activity a, ViewGroup decor, boolean active) {
        if (!active) {
            restoreLiveCaptionViews(decor, 0);
            restoreTrackedLiveCaptions();
            return;
        }
        float density = 1.0f;
        try {
            density = a.getResources().getDisplayMetrics().density;
        } catch (Throwable ignored) {
        }
        styleLiveCaptionViews(a, decor, density, 0);
    }

    private static void styleLiveCaptionViews(Context ctx, ViewGroup root, float density, int depth) {
        if (root == null || depth > 16) return;
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                if (TAG_METERED_GUARD_PILL.equals(tv.getTag())) continue;
                String idName = "";
                try {
                    if (tv.getId() != View.NO_ID) {
                        idName = ctx.getResources().getResourceEntryName(tv.getId());
                    }
                } catch (Throwable ignored) {
                }
                if (isLiveCaptionViewCandidate(tv.getClass().getName(), idName)) {
                    Object existingTag = tv.getTag(TAG_LIVE_CAPTION_ORIG_STYLE);
                    SavedCaptionStyle snap;
                    if (existingTag instanceof SavedCaptionStyle) {
                        snap = (SavedCaptionStyle) existingTag;
                    } else {
                        snap = new SavedCaptionStyle(tv.getTextColors(), tv.getBackground(), tv.getTextSize());
                        tv.setTag(TAG_LIVE_CAPTION_ORIG_STYLE, snap);
                    }
                    STYLED_CAPTIONS.put(tv, snap);
                    tv.setTextColor(resolveLiveCaptionTextColor(0xFFFFFFFF));
                    GradientDrawable bg = new GradientDrawable();
                    bg.setColor(resolveLiveCaptionBgColor(0x00000000));
                    bg.setCornerRadius(6f * density);
                    tv.setBackground(bg);
                    if (snap.textSizePx > 0f) {
                        tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, computeScaledLiveCaptionSizePx(snap.textSizePx));
                    }
                }
            } else if (child instanceof ViewGroup) {
                styleLiveCaptionViews(ctx, (ViewGroup) child, density, depth + 1);
            }
        }
    }

    private static void restoreLiveCaptionViews(ViewGroup root, int depth) {
        if (root == null || depth > 16) return;
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                Object tag = tv.getTag(TAG_LIVE_CAPTION_ORIG_STYLE);
                if (tag instanceof SavedCaptionStyle) {
                    restoreSingleLiveCaption(tv, (SavedCaptionStyle) tag);
                    STYLED_CAPTIONS.remove(tv);
                }
            } else if (child instanceof ViewGroup) {
                restoreLiveCaptionViews((ViewGroup) child, depth + 1);
            }
        }
    }

    private static void restoreTrackedLiveCaptions() {
        synchronized (STYLED_CAPTIONS) {
            Iterator<Map.Entry<TextView, SavedCaptionStyle>> it = STYLED_CAPTIONS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<TextView, SavedCaptionStyle> e = it.next();
                TextView tv = e.getKey();
                SavedCaptionStyle snap = e.getValue();
                if (tv != null && snap != null) {
                    restoreSingleLiveCaption(tv, snap);
                }
                it.remove();
            }
        }
    }

    private static void restoreSingleLiveCaption(TextView tv, SavedCaptionStyle snap) {
        try {
            if (snap.textColors != null) tv.setTextColor(snap.textColors);
            tv.setBackground(snap.background);
            if (snap.textSizePx > 0f) tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, snap.textSizePx);
            tv.setTag(TAG_LIVE_CAPTION_ORIG_STYLE, null);
        } catch (Throwable ignored) {
        }
    }

    // 3. SLEEP_TIMER_LIVE_TV
    public static void armSleepTimerMinutes(int minutes, long nowMs) {
        if (minutes <= 0) {
            cancelSleepTimer();
            return;
        }
        int clamped = Math.max(15, Math.min(180, minutes));
        sleepDeadlineMs = nowMs + clamped * 60_000L;
        if (YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.SLEEP_TIMER_LIVE_TV)) {
            startSleepTimerTicker();
        }
    }

    public static void cancelSleepTimer() {
        sleepDeadlineMs = 0L;
        stopSleepTimerTicker();
    }

    public static boolean isSleepTimerArmed() {
        return YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.SLEEP_TIMER_LIVE_TV) && sleepDeadlineMs > 0L;
    }

    public static long getSleepRemainingSeconds(long nowMs) {
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.SLEEP_TIMER_LIVE_TV) || sleepDeadlineMs <= 0L) {
            return 0L;
        }
        return Math.max(0L, (sleepDeadlineMs - nowMs) / 1000L);
    }

    public static boolean isSleepTimerExpired(long nowMs) {
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.SLEEP_TIMER_LIVE_TV) || sleepDeadlineMs <= 0L) {
            return false;
        }
        boolean expired = nowMs >= sleepDeadlineMs;
        if (expired) YouTubeUnpluggedCore.hit(YouTubeUnpluggedCore.Feature.SLEEP_TIMER_LIVE_TV.featureId);
        return expired;
    }

    public static boolean onSleepTimerTick(long nowMs) {
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.SLEEP_TIMER_LIVE_TV) || sleepDeadlineMs <= 0L) {
            stopSleepTimerTicker();
            return false;
        }
        if (isSleepTimerExpired(nowMs)) {
            sleepDeadlineMs = 0L;
            stopSleepTimerTicker();
            Activity act = YouTubeUnpluggedCore.getActiveActivity();
            if (act != null) {
                dispatchGentleMediaPause(act);
                try {
                    Toast.makeText(act,
                            YouTubeUnpluggedCore.t("Live TV sleep timer finished — pausing playback",
                                    "Đã hết hẹn giờ ngủ Live TV — đang tạm dừng phát"),
                            Toast.LENGTH_LONG).show();
                } catch (Throwable ignored) {
                }
                try {
                    if (!act.isFinishing() && !act.isDestroyed()) {
                        act.finish();
                    }
                } catch (Throwable ignored) {
                }
            }
            return true;
        }
        return false;
    }

    private static void dispatchGentleMediaPause(Context ctx) {
        if (ctx == null) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE));
                am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void startSleepTimerTicker() {
        try {
            Looper main = Looper.getMainLooper();
            if (main == null) return;
            if (!SLEEP_TICKER_ACTIVE.compareAndSet(false, true)) return;
            final Handler h = new Handler(main);
            sleepHandler = h;
            Runnable tick = new Runnable() {
                @Override
                public void run() {
                    if (!SLEEP_TICKER_ACTIVE.get()) return;
                    boolean finished = onSleepTimerTick(System.currentTimeMillis());
                    if (!finished && SLEEP_TICKER_ACTIVE.get() && isSleepTimerArmed()) {
                        h.postDelayed(this, SLEEP_TICK_MS);
                    } else {
                        SLEEP_TICKER_ACTIVE.set(false);
                    }
                }
            };
            sleepTickRunnable = tick;
            h.postDelayed(tick, SLEEP_TICK_MS);
        } catch (Throwable ignored) {
            SLEEP_TICKER_ACTIVE.set(false);
        }
    }

    public static void stopSleepTimerTicker() {
        SLEEP_TICKER_ACTIVE.set(false);
        try {
            Handler h = sleepHandler;
            Runnable r = sleepTickRunnable;
            if (h != null && r != null) h.removeCallbacks(r);
        } catch (Throwable ignored) {
        }
        sleepTickRunnable = null;
    }

    // 4. VOLUME_KEY_FINE_STEP
    public static int getVolumeStepPercent() {
        SharedPreferences p = prefs;
        return p == null ? DEFAULT_VOLUME_STEP_PCT : Math.max(1, Math.min(10, p.getInt(KEY_VOLUME_STEP_PCT, DEFAULT_VOLUME_STEP_PCT)));
    }

    public static void setVolumeStepPercent(int pct) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_VOLUME_STEP_PCT, Math.max(1, Math.min(10, pct))).commit();
    }

    public static int computeNextVolumePercent(int currentPct, boolean increase) {
        int clamped = Math.max(0, Math.min(100, currentPct));
        int step = YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.VOLUME_KEY_FINE_STEP)
                ? getVolumeStepPercent()
                : 7;
        if (YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.VOLUME_KEY_FINE_STEP)) {
            YouTubeUnpluggedCore.hit(YouTubeUnpluggedCore.Feature.VOLUME_KEY_FINE_STEP.featureId);
        }
        return Math.max(0, Math.min(100, increase ? clamped + step : clamped - step));
    }

    public static int computeFineVolumeStreamIndex(int currentIndex, int maxIndex, boolean increase) {
        if (maxIndex <= 0) return currentIndex;
        int curPct = Math.round((currentIndex * 100f) / maxIndex);
        int basePct = (fineVolumePercentTarget >= 0 && Math.abs(fineVolumePercentTarget - curPct) <= 10)
                ? fineVolumePercentTarget
                : curPct;
        int nextPct = computeNextVolumePercent(basePct, increase);
        fineVolumePercentTarget = nextPct;
        int nextIdx = Math.round((nextPct / 100f) * maxIndex);
        return Math.max(0, Math.min(maxIndex, nextIdx));
    }

    public static boolean handleVolumeKeyEvent(Activity a, KeyEvent event) {
        if (a == null || event == null || !YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.VOLUME_KEY_FINE_STEP)) {
            return false;
        }
        int code = event.getKeyCode();
        if (code != KeyEvent.KEYCODE_VOLUME_UP && code != KeyEvent.KEYCODE_VOLUME_DOWN) {
            return false;
        }
        if (event.getAction() == KeyEvent.ACTION_UP) {
            return true;
        }
        if (event.getAction() != KeyEvent.ACTION_DOWN) {
            return false;
        }
        try {
            AudioManager am = (AudioManager) a.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return false;
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            if (max <= 0) return false;
            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            boolean up = (code == KeyEvent.KEYCODE_VOLUME_UP);
            int nextIdx = computeFineVolumeStreamIndex(cur, max, up);
            am.setStreamVolume(AudioManager.STREAM_MUSIC, nextIdx, AudioManager.FLAG_SHOW_UI);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void syncVolumeKeyFineStepCallback(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed() || a instanceof YouTubeUnpluggedSettingsActivity) return;
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.VOLUME_KEY_FINE_STEP)) {
            uninstallVolumeKeyCallback(a);
            return;
        }
        installVolumeKeyCallback(a);
    }

    private static final class WeakVolumeKeyCallbackHandler implements InvocationHandler {
        private final WeakReference<Activity> activityRef;
        private final Window.Callback delegate;

        WeakVolumeKeyCallbackHandler(Activity activity, Window.Callback delegate) {
            this.activityRef = new WeakReference<>(activity);
            this.delegate = delegate;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("dispatchKeyEvent".equals(method.getName()) && args != null && args.length == 1 && args[0] instanceof KeyEvent) {
                Activity act = activityRef.get();
                if (act != null && handleVolumeKeyEvent(act, (KeyEvent) args[0])) {
                    return Boolean.TRUE;
                }
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException ite) {
                throw ite.getCause() != null ? ite.getCause() : ite;
            }
        }
    }

    private static void installVolumeKeyCallback(Activity a) {
        Window w = a.getWindow();
        if (w == null) return;
        synchronized (WRAPPED_CALLBACKS) {
            if (WRAPPED_CALLBACKS.containsKey(a)) return;
            Window.Callback orig = w.getCallback();
            if (orig == null) return;
            try {
                Window.Callback proxy = (Window.Callback) Proxy.newProxyInstance(
                        Window.Callback.class.getClassLoader(),
                        new Class<?>[]{Window.Callback.class},
                        new WeakVolumeKeyCallbackHandler(a, orig));
                WRAPPED_CALLBACKS.put(a, new WeakReference<>(orig));
                w.setCallback(proxy);
            } catch (Throwable ignored) {
            }
        }
    }

    public static void uninstallVolumeKeyCallback(Activity a) {
        if (a == null) return;
        WeakReference<Window.Callback> origRef;
        synchronized (WRAPPED_CALLBACKS) {
            origRef = WRAPPED_CALLBACKS.remove(a);
        }
        Window.Callback orig = origRef != null ? origRef.get() : null;
        if (orig != null) {
            try {
                Window w = a.getWindow();
                if (w != null) w.setCallback(orig);
            } catch (Throwable ignored) {
            }
        }
    }

    // 5. THERMAL_STREAM_GOVERNOR
    public static int computeThermalMaxHeightPx(int thermalStatus, int batteryPct) {
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.THERMAL_STREAM_GOVERNOR)) {
            return 2160;
        }
        if (thermalStatus >= 3 || (batteryPct >= 0 && batteryPct <= 10)) {
            YouTubeUnpluggedCore.hit(YouTubeUnpluggedCore.Feature.THERMAL_STREAM_GOVERNOR.featureId);
            return 480;
        }
        if (thermalStatus >= 2 || (batteryPct >= 0 && batteryPct <= 20)) {
            YouTubeUnpluggedCore.hit(YouTubeUnpluggedCore.Feature.THERMAL_STREAM_GOVERNOR.featureId);
            return 720;
        }
        return 1080;
    }

    public static float computeThermalRefreshCapHz(int maxHeightPx) {
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.THERMAL_STREAM_GOVERNOR)) {
            return 0.0f;
        }
        return maxHeightPx < 1080 ? 60.0f : 0.0f;
    }

    public static int getLastThermalMaxHeightPx() {
        return lastThermalMaxHeightPx;
    }

    public static int readDeviceThermalStatus(Context ctx) {
        if (ctx == null || Build.VERSION.SDK_INT < 29) return 0;
        try {
            PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
            return Api29.getCurrentThermalStatus(pm);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static int readBatteryPercent(Context ctx) {
        if (ctx == null) return -1;
        try {
            BatteryManager bm = (BatteryManager) ctx.getSystemService(Context.BATTERY_SERVICE);
            if (bm != null) {
                int pct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                if (pct >= 0 && pct <= 100) return pct;
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }

    public static void applyThermalStreamGovernor(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed() || a instanceof YouTubeUnpluggedSettingsActivity) return;
        Window w = a.getWindow();
        if (w == null) return;
        boolean active = YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.THERMAL_STREAM_GOVERNOR);
        try {
            if (!active) {
                lastThermalMaxHeightPx = 2160;
                restoreThermalRefreshRate(a, w);
                return;
            }
            int thermal = readDeviceThermalStatus(a);
            int batteryPct = readBatteryPercent(a);
            int maxHeight = computeThermalMaxHeightPx(thermal, batteryPct);
            lastThermalMaxHeightPx = maxHeight;
            float targetHz = computeThermalRefreshCapHz(maxHeight);
            if (targetHz > 0.0f) {
                WindowManager.LayoutParams lp = w.getAttributes();
                if (lp != null) {
                    synchronized (SAVED_THERMAL_REFRESH) {
                        if (!SAVED_THERMAL_REFRESH.containsKey(a)) {
                            SAVED_THERMAL_REFRESH.put(a, lp.preferredRefreshRate);
                        }
                    }
                    if (lp.preferredRefreshRate != targetHz) {
                        lp.preferredRefreshRate = targetHz;
                        w.setAttributes(lp);
                    }
                }
                long now = System.currentTimeMillis();
                if (now - lastThermalNoticeMs >= NOTICE_COOLDOWN_MS) {
                    lastThermalNoticeMs = now;
                    Toast.makeText(a,
                            YouTubeUnpluggedCore.t("Thermal governor active: capping to " + maxHeight + "p @ 60Hz",
                                    "Điều tiết nhiệt đang bật: giới hạn " + maxHeight + "p @ 60Hz"),
                            Toast.LENGTH_SHORT).show();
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
                    Activity act = YouTubeUnpluggedCore.getActiveActivity();
                    if (act != null && YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.THERMAL_STREAM_GOVERNOR)) {
                        applyThermalStreamGovernor(act);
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

    // 6. LOCAL_CHANNEL_FAVORITES_NOTES
    public static Map<String, String> getChannelNotes() {
        Map<String, String> out = new LinkedHashMap<>();
        SharedPreferences p = prefs;
        if (p == null) return out;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_CHANNEL_NOTES_JSON, "{}"));
            Iterator<String> it = obj.keys();
            while (it.hasNext() && out.size() < MAX_NOTES) {
                String k = it.next();
                String v = obj.optString(k, "").trim();
                if (k != null && !k.trim().isEmpty() && !v.isEmpty()) out.put(k.trim(), v);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static boolean addChannelNote(String channel, String note) {
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.LOCAL_CHANNEL_FAVORITES_NOTES)) return false;
        SharedPreferences p = prefs;
        if (p == null || channel == null || note == null) return false;
        String ch = channel.trim();
        String n = note.trim();
        if (ch.isEmpty() || ch.length() > 40 || n.isEmpty() || n.length() > 300) return false;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_CHANNEL_NOTES_JSON, "{}"));
            if (!obj.has(ch) && obj.length() >= MAX_NOTES) return false;
            obj.put(ch, n);
            YouTubeUnpluggedCore.hit(YouTubeUnpluggedCore.Feature.LOCAL_CHANNEL_FAVORITES_NOTES.featureId);
            return p.edit().putString(KEY_CHANNEL_NOTES_JSON, obj.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }

    public static boolean removeChannelNote(String channel) {
        SharedPreferences p = prefs;
        if (p == null || channel == null) return false;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_CHANNEL_NOTES_JSON, "{}"));
            if (!obj.has(channel.trim())) return false;
            obj.remove(channel.trim());
            return p.edit().putString(KEY_CHANNEL_NOTES_JSON, obj.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }

    public static String exportNotesJson() {
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.LOCAL_CHANNEL_FAVORITES_NOTES)) return "{}";
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-youtubeunplugged-notes-v1");
            JSONObject items = new JSONObject();
            for (Map.Entry<String, String> e : getChannelNotes().entrySet()) items.put(e.getKey(), e.getValue());
            root.put("notes", items);
            return root.toString(2);
        } catch (Throwable e) {
            return "{}";
        }
    }

    public static boolean importNotesJson(String json) {
        if (!YouTubeUnpluggedCore.isActive(YouTubeUnpluggedCore.Feature.LOCAL_CHANNEL_FAVORITES_NOTES)) return false;
        if (json == null || json.length() > MAX_JSON_BYTES || json.trim().isEmpty()) return false;
        SharedPreferences p = prefs;
        if (p == null) return false;
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor-youtubeunplugged-notes-v1".equals(root.optString("schema"))) return false;
            JSONObject items = root.optJSONObject("notes");
            if (items == null) return false;
            JSONObject clean = new JSONObject();
            Iterator<String> it = items.keys();
            int count = 0;
            while (it.hasNext() && count < MAX_NOTES) {
                String k = it.next();
                String v = items.optString(k, "").trim();
                if (k != null && !k.trim().isEmpty() && k.trim().length() <= 40 && !v.isEmpty() && v.length() <= 300) {
                    clean.put(k.trim(), v);
                    count++;
                }
            }
            return p.edit().putString(KEY_CHANNEL_NOTES_JSON, clean.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }
}
