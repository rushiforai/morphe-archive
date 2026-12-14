/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixPlayerToolbox.java
package app.zaxor.extension.netflix;

import app.zaxor.aurora.AuroraReflectCache;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Locale;

/**
 * In-player overlay engine for Wave 5:
 * 1. Cinema Night Filter & OLED Extra-Dim non-touchable tint layer.
 * 2. OLED Pure-Black Screen Blackout curtain (double-tap to wake).
 * 3. Precision A-B Loop hooked into PlayerFragmentV2's 1-second heartbeat & seekTo(long).
 * 4. Compact draggable floating "X0R" Quick Toolbox pill + Quick Control Sheet.
 * 5. 100% local watch-time tracking.
 */
@SuppressWarnings("unused")
public final class NetflixPlayerToolbox {

    public static final String TINT_OFF = "off";
    public static final String TINT_WARM = "warm";
    public static final String TINT_CANDLE = "candle";
    public static final String TINT_AMBER = "amber";

    private static final String TAG_NIGHT_OVERLAY = "zaxor_cinema_night_overlay";
    private static final String TAG_BLACKOUT_CURTAIN = "zaxor_oled_blackout_curtain";
    private static final String TAG_TOUCH_LOCK = "zaxor_player_touch_lock";
    private static final String TAG_TOOLBOX_PILL = "zaxor_player_toolbox_pill";

    private static volatile WeakReference<Activity> playerActivityRef;
    private static volatile WeakReference<Object> playerFragmentRef;
    private static volatile String seekMethodName = "";
    private static volatile Method cachedSeekMethod;

    private static volatile Handler mainHandler;
    // A-B Loop runtime state (milliseconds, -1 = unset)
    private static volatile long currentPosMs = -1L;
    private static volatile long lastPlayedPosMs = -1L;
    private static volatile long loopStartMs = -1L;
    private static volatile long loopEndMs = -1L;
    private static volatile long lastLoopSeekAtMs;
    private static volatile boolean blackoutActive;
    private static volatile boolean touchLockActive;
    private static volatile boolean pillDragging;
    private static volatile float savedBrightnessBeforeBlackout = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
    private static volatile float savedBrightnessBeforeDarkLift = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
    private static volatile boolean darkLiftBrightnessApplied;

    // Local watch-time accumulator (flushed every 15s to SharedPreferences) + Binge Guard session seconds
    private static volatile long lastHeartbeatUptimeMs;
    private static volatile int pendingWatchSeconds;
    private static volatile int sessionWatchSeconds;
    private static volatile int lastGuardMilestoneMinutes;

    private NetflixPlayerToolbox() {
    }

    private static Handler getMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    public static void configureSeekMethodName(String name) {
        if (name != null && !name.isEmpty()) {
            seekMethodName = name;
            cachedSeekMethod = null;
        }
    }

    public static void onPlayerResumed(final Activity activity) {
        if (activity == null) {
            return;
        }
        playerActivityRef = new WeakReference<>(activity);
        final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) {
            return;
        }
        decor.post(new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                refreshNightFilter(activity);
                refreshToolboxPill(activity);
                NetflixCinemaClock.refreshClock(activity);
                if (blackoutActive) {
                    applyBlackoutOverlay(activity, true);
                }
            }
        });
    }

    private static volatile long currentDurationMs = -1L;
    private static volatile String currentMediaTitle = "";

    public static void updateCurrentMediaMetadata(String title, long durationMs) {
        if (title != null && !title.trim().isEmpty()) {
            String clean = title.trim();
            currentMediaTitle = clean;
            NetflixSettings.putString("nf_last_title", clean);
        }
        if (durationMs > 0L) {
            currentDurationMs = durationMs;
            NetflixSettings.putString("nf_last_duration_ms", String.valueOf(durationMs));
        }
    }

    static double computeScrobbleProgressPercent(long posMs, long durationMs) {
        if (posMs < 0L || durationMs <= 0L) {
            return -1.0;
        }
        return Math.min(100.0, Math.max(0.0, (posMs * 100.0) / durationMs));
    }

    private static String resolveActiveTitle(Activity activity) {
        if (currentMediaTitle != null && !currentMediaTitle.isEmpty()) {
            return currentMediaTitle;
        }
        if (activity != null) {
            try {
                CharSequence t = activity.getTitle();
                if (t != null) {
                    String s = t.toString().trim();
                    if (!s.isEmpty() && !"Netflix".equalsIgnoreCase(s)) {
                        currentMediaTitle = s;
                        NetflixSettings.putString("nf_last_title", s);
                        return s;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return NetflixSettings.getString("nf_last_title", "");
    }

    private static long resolveActiveDurationMs(Object playerFragment) {
        if (currentDurationMs > 0L) {
            return currentDurationMs;
        }
        if (playerFragment != null) {
            String[] methodNames = {"getDuration", "getDurationMs", "getVideoDuration", "getRuntimeMs"};
            for (String mName : methodNames) {
                try {
                    java.lang.reflect.Method m = playerFragment.getClass().getMethod(mName);
                    Object v = m.invoke(playerFragment);
                    if (v instanceof Number) {
                        long d = ((Number) v).longValue();
                        if (d > 10_000L) {
                            currentDurationMs = d;
                            NetflixSettings.putString("nf_last_duration_ms", String.valueOf(d));
                            return d;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        try {
            long saved = Long.parseLong(NetflixSettings.getString("nf_last_duration_ms", "0"));
            if (saved > 10_000L) {
                currentDurationMs = saved;
                return saved;
            }
        } catch (Throwable ignored) {
        }
        return -1L;
    }

    public static void onPlayerPaused(Activity activity) {
        flushWatchSeconds();
        lastHeartbeatUptimeMs = 0L;
        NetflixEarHealthGuard.onPlaybackPaused();
        Object frag = playerFragmentRef != null ? playerFragmentRef.get() : null;
        double progress = computeScrobbleProgressPercent(currentPosMs, resolveActiveDurationMs(frag));
        String title = resolveActiveTitle(activity);
        if (!title.isEmpty() && progress >= 0.0) {
            NetflixTraktScrobbler.scrobbleProgress(title, progress, "pause");
        }
    }

    public static void onPlayerDestroyed(Activity activity) {
        flushWatchSeconds();
        Object frag = playerFragmentRef != null ? playerFragmentRef.get() : null;
        double progress = computeScrobbleProgressPercent(currentPosMs, resolveActiveDurationMs(frag));
        String title = resolveActiveTitle(activity);
        if (!title.isEmpty() && progress >= 0.0) {
            NetflixTraktScrobbler.scrobbleProgress(title, progress, "stop");
        }
        lastHeartbeatUptimeMs = 0L;
        currentPosMs = -1L;
        lastPlayedPosMs = -1L;
        currentDurationMs = -1L;
        currentMediaTitle = "";
        NetflixEarHealthGuard.onPlaybackPaused();
        restoreDarkLiftBrightness(activity);
        blackoutActive = false;
        touchLockActive = false;
        pillDragging = false;
        sessionWatchSeconds = 0;
        lastGuardMilestoneMinutes = 0;
        clearAbLoop();
        Activity cur = playerActivityRef != null ? playerActivityRef.get() : null;
        if (cur == activity) {
            playerActivityRef = null;
        }
        playerFragmentRef = null;
    }

    public static void registerActivePlayerFragment(Object playerFragment) {
        if (playerFragment != null) {
            playerFragmentRef = new WeakReference<>(playerFragment);
        }
    }

    public static void onPlaybackPositionMs(long posMs) {
        onPlaybackPositionTick(null, posMs);
    }

    /**
     * Called on every PlayerFragmentV2 playback heartbeat tick with the current playback timestamp (ms).
     */
    public static void onPlaybackPositionTick(Object playerFragment, long posMs) {
        if (playerFragment != null) {
            playerFragmentRef = new WeakReference<>(playerFragment);
        }
        if (posMs < 0) {
            return;
        }
        long prevPos = lastPlayedPosMs;
        currentPosMs = posMs;
        lastPlayedPosMs = posMs;

        // Track local watch-time accurately (only counts realistic 0.4s..5s intervals while position advances)
        long now = SystemClock.elapsedRealtime();
        long prev = lastHeartbeatUptimeMs;
        lastHeartbeatUptimeMs = now;
        if (prev > 0 && prevPos >= 0L && posMs != prevPos) {
            long deltaMs = now - prev;
            if (deltaMs >= 400 && deltaMs <= 5000) {
                int sec = (int) Math.max(1L, Math.round(deltaMs / 1000.0));
                pendingWatchSeconds += sec;
                sessionWatchSeconds += sec;
                if (pendingWatchSeconds >= 15) {
                    flushWatchSeconds();
                }
                checkWatchTimeGuard();
                NetflixEarHealthGuard.onPlaybackTick(sec);
            }
        }

        // Drive live External SRT/VTT subtitles, Read-Only Cinema Telemetry HUD & OLED Clock
        NetflixExternalSubtitles.updateForPlaybackPosition(posMs);
        NetflixCinemaHud.onPlaybackHeartbeat();
        NetflixCinemaClock.onPlaybackHeartbeat();
        if (posMs > 10_000L) {
            Activity act = playerActivityRef != null ? playerActivityRef.get() : null;
            double progress = computeScrobbleProgressPercent(posMs, resolveActiveDurationMs(playerFragment));
            String title = resolveActiveTitle(act);
            if (!title.isEmpty() && progress >= 0.0) {
                NetflixTraktScrobbler.scrobbleProgress(title, progress, "start");
            }
        }

        // Execute A-B loop seek if active
        if (!NetflixSettings.isActive(NetflixPatchFeature.PLAYER_AB_LOOP)) {
            return;
        }
        long a = loopStartMs;
        long b = loopEndMs;
        if (a >= 0 && b > a + 800 && posMs >= b) {
            if (now - lastLoopSeekAtMs >= 900) {
                lastLoopSeekAtMs = now;
                seekActivePlayerTo(a);
            }
        }
    }

    public static boolean hasRecentPlaybackHeartbeat() {
        long prev = lastHeartbeatUptimeMs;
        if (prev <= 0L) {
            return false;
        }
        long now = SystemClock.elapsedRealtime();
        return now >= prev && (now - prev) <= 3_500L;
    }

    /** Seeks active player forward/backward by deltaSeconds with a brief localized toast. */
    public static boolean seekRelativeSeconds(final Activity activity, final int deltaSeconds) {
        if (deltaSeconds == 0 || currentPosMs < 0L || NetflixAppLock.isLocked()) {
            return false;
        }
        long target = NetflixVolumeKeySeek.computeRelativeSeekTargetMs(currentPosMs, deltaSeconds);
        if (target < 0L) {
            return false;
        }
        boolean ok = seekActivePlayerTo(target);
        if (ok) {
            currentPosMs = target;
            lastPlayedPosMs = target;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed() && !NetflixAppLock.isLocked()) {
                final Context appCtx = activity.getApplicationContext() != null
                        ? activity.getApplicationContext() : activity;
                final String sign = deltaSeconds > 0 ? "+" : "";
                final String msg = sign + deltaSeconds + "s  →  " + formatMs(target);
                getMainHandler().post(new Runnable() {
                    @Override
                    public void run() {
                        if (NetflixAppLock.isLocked()) {
                            return;
                        }
                        try {
                            Toast.makeText(appCtx, msg, Toast.LENGTH_SHORT).show();
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        }
        return ok;
    }

    public static boolean seekActivePlayerTo(long targetMs) {
        Object frag = playerFragmentRef != null ? playerFragmentRef.get() : null;
        if (frag == null || targetMs < 0) {
            return false;
        }
        try {
            Method m = resolveSeekMethod(frag.getClass());
            if (m != null) {
                m.invoke(frag, Long.valueOf(targetMs));
                NetflixLogger.info("A-B Loop seek -> " + formatMs(targetMs));
                return true;
            }
        } catch (Throwable t) {
            NetflixLogger.error("seekActivePlayerTo failed", t);
        }
        return false;
    }

    private static Method resolveSeekMethod(Class<?> cls) {
        Method cached = cachedSeekMethod;
        if (cached != null && cached.getDeclaringClass().isAssignableFrom(cls)) {
            return cached;
        }
        String name = seekMethodName;
        if (name != null && !name.isEmpty()) {
            Method m = AuroraReflectCache.findMethod(cls, name, long.class);
            if (m != null) {
                cachedSeekMethod = m;
                return m;
            }
        }
        return null;
    }

    public static void setLoopPointA() {
        long pos = currentPosMs;
        if (pos < 0) {
            pos = 0;
        }
        loopStartMs = pos;
        if (loopEndMs >= 0 && loopEndMs <= loopStartMs + 800) {
            loopEndMs = -1L;
        }
        updatePillLabel();
        NetflixLogger.info("A-B Loop point A set: " + formatMs(loopStartMs));
    }

    public static void setLoopPointB() {
        long pos = currentPosMs;
        if (loopStartMs < 0) {
            loopStartMs = Math.max(0L, pos - 5000L);
        }
        if (pos <= loopStartMs + 800) {
            pos = loopStartMs + 2000L;
        }
        loopEndMs = pos;
        updatePillLabel();
        NetflixLogger.info("A-B Loop point B set: " + formatMs(loopEndMs));
        seekActivePlayerTo(loopStartMs);
    }

    /** Arms A-B Loop directly to an explicit [startMs, endMs] range (e.g. active subtitle cue shadowing). */
    public static void setLoopRangeMs(long startMs, long endMs) {
        long s = Math.max(0L, startMs);
        long e = Math.max(s + 900L, endMs);
        loopStartMs = s;
        loopEndMs = e;
        lastLoopSeekAtMs = 0L;
        updatePillLabel();
        NetflixLogger.info("A-B Loop range set: " + formatMs(s) + " -> " + formatMs(e));
        seekActivePlayerTo(s);
    }

    public static void clearAbLoop() {
        loopStartMs = -1L;
        loopEndMs = -1L;
        lastLoopSeekAtMs = 0L;
        updatePillLabel();
    }

    public static long getLoopStartMs() {
        return loopStartMs;
    }

    public static long getLoopEndMs() {
        return loopEndMs;
    }

    public static long getCurrentPosMs() {
        return currentPosMs;
    }

    public static boolean isAbLoopActive() {
        return loopStartMs >= 0 && loopEndMs > loopStartMs + 800;
    }

    public static String getAbLoopBadgeText() {
        if (isAbLoopActive()) {
            return "A-B " + formatMs(loopStartMs) + "↔" + formatMs(loopEndMs);
        }
        if (loopStartMs >= 0) {
            return "A " + formatMs(loopStartMs) + "…";
        }
        if (NetflixRuntime.isSleepAtEndOfEpisode()) {
            int epRem = NetflixRuntime.getSleepRemainingEpisodes();
            return epRem > 1 ? ("Hub · " + epRem + " Ep") : "Hub · EndEp";
        }
        int sleepRem = NetflixRuntime.getSleepTimerRemainingMinutes();
        if (sleepRem > 0) {
            return "Hub · " + sleepRem + "m";
        }
        return "Hub";
    }

    public static int computeNightOverlayColor() {
        if (!NetflixSettings.isActive(NetflixPatchFeature.CINEMA_NIGHT_FILTER)) {
            return Color.TRANSPARENT;
        }
        int dimPct = NetflixSettings.getNightDimPercent();
        String tint = NetflixSettings.getNightTintMode();
        if (dimPct <= 0 && TINT_OFF.equals(tint)) {
            return Color.TRANSPARENT;
        }
        int r = 0, g = 0, b = 0;
        int tintAlpha = 0;
        if (TINT_WARM.equals(tint)) {
            r = 255; g = 140; b = 20; tintAlpha = 38;
        } else if (TINT_CANDLE.equals(tint)) {
            r = 255; g = 100; b = 0; tintAlpha = 64;
        } else if (TINT_AMBER.equals(tint)) {
            r = 220; g = 75; b = 0; tintAlpha = 90;
        }
        int dimAlpha = Math.round(Math.max(0, Math.min(80, dimPct)) * 2.55f);
        int totalAlpha = Math.min(220, Math.max(dimAlpha, tintAlpha + dimAlpha / 2));
        if (totalAlpha <= 0) {
            return Color.TRANSPARENT;
        }
        // Blend dark dim with warm tint proportionally
        float tintWeight = tintAlpha > 0 ? Math.min(1f, (float) tintAlpha / (float) totalAlpha) : 0f;
        int outR = Math.round(r * tintWeight);
        int outG = Math.round(g * tintWeight);
        int outB = Math.round(b * tintWeight);
        return ((totalAlpha & 0xFF) << 24) | ((outR & 0xFF) << 16) | ((outG & 0xFF) << 8) | (outB & 0xFF);
    }

    public static void refreshActivePlayerUi() {
        final Activity act = playerActivityRef != null ? playerActivityRef.get() : null;
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                if (act.isFinishing() || act.isDestroyed()) {
                    return;
                }
                refreshNightFilter(act);
                refreshToolboxPill(act);
                NetflixExternalSubtitles.refreshOverlay(act);
                NetflixCinemaHud.refreshHud(act);
                NetflixCinemaClock.refreshClock(act);
            }
        });
    }

    /** Computes safe display brightness floor for Dark-Scene Visibility Lift (0 = disabled). */
    public static float computeDarkLiftBrightness(int liftPct) {
        int clamped = Math.max(0, Math.min(45, liftPct));
        if (clamped <= 0) {
            return WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        }
        return Math.min(1.0f, 0.55f + (clamped / 100.0f));
    }

    private static void applyDarkLiftBrightness(Activity activity) {
        if (activity == null || activity.getWindow() == null || blackoutActive) {
            return;
        }
        try {
            boolean wantLift = NetflixSettings.isActive(NetflixPatchFeature.CINEMA_NIGHT_FILTER)
                    && NetflixSettings.getDarkSceneLiftPercent() > 0;
            Window w = activity.getWindow();
            WindowManager.LayoutParams lp = w.getAttributes();
            if (wantLift) {
                float target = computeDarkLiftBrightness(NetflixSettings.getDarkSceneLiftPercent());
                if (!darkLiftBrightnessApplied) {
                    savedBrightnessBeforeDarkLift = lp.screenBrightness;
                    darkLiftBrightnessApplied = true;
                }
                if (lp.screenBrightness < target) {
                    lp.screenBrightness = target;
                    w.setAttributes(lp);
                }
            } else if (darkLiftBrightnessApplied) {
                restoreDarkLiftBrightness(activity);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void restoreDarkLiftBrightness(Activity activity) {
        if (!darkLiftBrightnessApplied) {
            return;
        }
        darkLiftBrightnessApplied = false;
        float restore = savedBrightnessBeforeDarkLift;
        savedBrightnessBeforeDarkLift = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        if (activity == null || activity.getWindow() == null || blackoutActive) {
            return;
        }
        try {
            Window w = activity.getWindow();
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.screenBrightness = restore;
            w.setAttributes(lp);
        } catch (Throwable ignored) {
        }
    }

    public static void refreshNightFilter(Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        applyDarkLiftBrightness(activity);
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) {
                return;
            }
            ViewGroup root = (ViewGroup) decor;
            int color = computeNightOverlayColor();
            View existing = root.findViewWithTag(TAG_NIGHT_OVERLAY);
            if (color == Color.TRANSPARENT) {
                if (existing != null) {
                    root.removeView(existing);
                }
                return;
            }
            if (existing == null) {
                View overlay = new View(activity);
                overlay.setTag(TAG_NIGHT_OVERLAY);
                overlay.setClickable(false);
                overlay.setFocusable(false);
                overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                overlay.setBackgroundColor(color);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                root.addView(overlay, lp);
                NetflixLogger.info("Applied Cinema Night Filter overlay (dim=" + NetflixSettings.getNightDimPercent()
                        + "%, tint=" + NetflixSettings.getNightTintMode() + ")");
            } else {
                existing.setBackgroundColor(color);
            }
        } catch (Throwable t) {
            NetflixLogger.error("refreshNightFilter failed", t);
        }
    }

    public static boolean isBlackoutActive() {
        return blackoutActive;
    }

    public static boolean isTouchLockActive() {
        return touchLockActive;
    }

    public static boolean isPillDragging() {
        return pillDragging;
    }

    private static void checkWatchTimeGuard() {
        if (!NetflixSettings.isActive(NetflixPatchFeature.WATCH_TIME_GUARD)) {
            return;
        }
        int intervalMin = NetflixSettings.getWatchGuardMinutes();
        int elapsedMin = sessionWatchSeconds / 60;
        if (elapsedMin >= intervalMin && elapsedMin >= lastGuardMilestoneMinutes + intervalMin) {
            lastGuardMilestoneMinutes = elapsedMin;
            final Activity act = playerActivityRef != null ? playerActivityRef.get() : null;
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                final int mins = elapsedMin;
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Toast.makeText(
                                    act,
                                    NetflixI18n.t(
                                            "Bạn đã xem liên tục " + mins + " phút — nghỉ mắt 1 chút nhé!",
                                            "You've watched " + mins + " minutes continuously — consider a quick break!"),
                                    Toast.LENGTH_LONG
                            ).show();
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        }
    }

    public static void toggleBlackout(Activity activity) {
        applyBlackoutOverlay(activity, !blackoutActive);
    }

    public static void applyTouchLockOverlay(final Activity activity, boolean enable) {
        touchLockActive = enable;
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) {
                return;
            }
            final ViewGroup root = (ViewGroup) decor;
            View existing = root.findViewWithTag(TAG_TOUCH_LOCK);
            if (!enable) {
                if (existing != null) {
                    root.removeView(existing);
                }
                return;
            }
            if (existing != null) {
                return;
            }
            float d = activity.getResources().getDisplayMetrics().density;
            FrameLayout shield = new FrameLayout(activity);
            shield.setTag(TAG_TOUCH_LOCK);
            shield.setBackgroundColor(Color.TRANSPARENT);
            shield.setClickable(true);
            shield.setFocusable(true);
            shield.setElevation(998f);

            final TextView badge = new TextView(activity);
            badge.setText(NetflixI18n.t("🔒 Đã khóa cảm ứng • Chạm đúp để mở", "🔒 Screen Locked • Double-tap to unlock"));
            badge.setTextColor(0xEEFFFFFF);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setPadding(Math.round(14 * d), Math.round(7 * d), Math.round(14 * d), Math.round(7 * d));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xBB141414);
            bg.setCornerRadius(16 * d);
            bg.setStroke(Math.round(1 * d), 0xAAE50914);
            badge.setBackground(bg);
            FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            blp.topMargin = Math.round(36 * d);
            shield.addView(badge, blp);

            badge.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (touchLockActive) {
                        badge.animate().alpha(0.18f).setDuration(500).start();
                    }
                }
            }, 2200L);

            final long[] lastTap = {0L};
            shield.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    long now = SystemClock.uptimeMillis();
                    if (now - lastTap[0] <= 420L) {
                        applyTouchLockOverlay(activity, false);
                    } else {
                        lastTap[0] = now;
                        badge.setAlpha(0.95f);
                        badge.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (touchLockActive) {
                                    badge.animate().alpha(0.18f).setDuration(500).start();
                                }
                            }
                        }, 1500L);
                    }
                }
            });

            root.addView(shield, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            NetflixLogger.info("Activated Player Touch Lock shield");
        } catch (Throwable t) {
            NetflixLogger.error("applyTouchLockOverlay failed", t);
        }
    }

    public static void applyBlackoutOverlay(final Activity activity, boolean enable) {
        blackoutActive = enable;
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        try {
            Window w = activity.getWindow();
            View decor = w.getDecorView();
            if (!(decor instanceof ViewGroup)) {
                return;
            }
            final ViewGroup root = (ViewGroup) decor;
            View existing = root.findViewWithTag(TAG_BLACKOUT_CURTAIN);
            if (!enable) {
                if (existing != null) {
                    root.removeView(existing);
                }
                WindowManager.LayoutParams lp = w.getAttributes();
                lp.screenBrightness = savedBrightnessBeforeBlackout;
                w.setAttributes(lp);
                NetflixCinemaHud.refreshHud(activity);
                NetflixCinemaClock.refreshClock(activity);
                return;
            }
            if (existing != null) {
                return;
            }
            WindowManager.LayoutParams lp = w.getAttributes();
            savedBrightnessBeforeBlackout = lp.screenBrightness;
            lp.screenBrightness = 0.01f;
            w.setAttributes(lp);

            FrameLayout curtain = new FrameLayout(activity);
            curtain.setTag(TAG_BLACKOUT_CURTAIN);
            curtain.setBackgroundColor(Color.BLACK);
            curtain.setClickable(true);
            curtain.setFocusable(true);
            curtain.setElevation(999f);

            final TextView hint = new TextView(activity);
            hint.setText(NetflixI18n.t(
                    "OLED Blackout đang bật\nChạm đúp để mở lại màn hình",
                    "OLED Blackout Active\nDouble-tap to wake screen"));
            hint.setTextColor(0x66FFFFFF);
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            hint.setGravity(Gravity.CENTER);
            FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            curtain.addView(hint, hlp);

            // Fade hint completely to 0f after 2.5s for true #000000 burn-in-safe OLED savings
            hint.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (blackoutActive) {
                        hint.animate().alpha(0f).setDuration(600).start();
                    }
                }
            }, 2500L);

            final long[] lastTap = {0L};
            curtain.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    long now = SystemClock.uptimeMillis();
                    if (now - lastTap[0] <= 420L) {
                        applyBlackoutOverlay(activity, false);
                    } else {
                        lastTap[0] = now;
                        hint.setAlpha(0.45f);
                        hint.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (blackoutActive) {
                                    hint.animate().alpha(0f).setDuration(500).start();
                                }
                            }
                        }, 1500L);
                    }
                }
            });

            root.addView(curtain, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            NetflixCinemaHud.refreshHud(activity);
            NetflixCinemaClock.refreshClock(activity);
            NetflixLogger.info("Activated OLED Blackout curtain");
        } catch (Throwable t) {
            NetflixLogger.error("applyBlackoutOverlay failed", t);
        }
    }

    public static void refreshToolboxPill(final Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) {
                return;
            }
            ViewGroup root = (ViewGroup) content;
            View existing = root.findViewWithTag(TAG_TOOLBOX_PILL);
            boolean anyToolboxFeature = NetflixSettings.isActive(NetflixPatchFeature.PLAYER_AB_LOOP)
                    || NetflixSettings.isActive(NetflixPatchFeature.SCENE_BOOKMARKS)
                    || NetflixSettings.isActive(NetflixPatchFeature.CINEMA_NIGHT_FILTER)
                    || NetflixSettings.isActive(NetflixPatchFeature.AUDIO_VOLUME_BOOST)
                    || NetflixSettings.isActive(NetflixPatchFeature.PLAYER_TOUCH_LOCK)
                    || NetflixSettings.isActive(NetflixPatchFeature.PLAYER_ORIENTATION)
                    || NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)
                    || NetflixSettings.isActive(NetflixPatchFeature.DEFAULT_VIDEO_ZOOM)
                    || NetflixSettings.isActive(NetflixPatchFeature.REMOVE_BITRATE_CAP)
                    || NetflixSettings.isShowCinemaStatsHud()
                    || NetflixSettings.isShowCinemaClock()
                    || NetflixRuntime.isSleepAtEndOfEpisode()
                    || NetflixRuntime.getSleepTimerRemainingMinutes() > 0;
            boolean show = anyToolboxFeature && NetflixSettings.isShowPlayerToolboxPill();
            if (!show) {
                if (existing != null) {
                    root.removeView(existing);
                }
                return;
            }
            if (existing instanceof TextView) {
                ((TextView) existing).setText(getAbLoopBadgeText());
                return;
            }
            float d = activity.getResources().getDisplayMetrics().density;
            final TextView pill = new TextView(activity);
            pill.setTag(TAG_TOOLBOX_PILL);
            pill.setText(getAbLoopBadgeText());
            pill.setTextColor(0xEEFFFFFF);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setGravity(Gravity.CENTER);
            pill.setPadding(Math.round(10 * d), Math.round(5 * d), Math.round(10 * d), Math.round(5 * d));
            pill.setAlpha(0.55f);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xAA181818);
            bg.setCornerRadius(14 * d);
            bg.setStroke(Math.round(1 * d), 0xAAE50914);
            pill.setBackground(bg);
            pill.setElevation(14 * d);

            // Draggable + Tap to open Quick Toolbox Sheet
            final int touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
            pill.setOnTouchListener(new View.OnTouchListener() {
                float downRawX, downRawY, startTx, startTy;
                boolean dragging;

                @Override
                public boolean onTouch(View v, MotionEvent ev) {
                    switch (ev.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            downRawX = ev.getRawX();
                            downRawY = ev.getRawY();
                            startTx = v.getTranslationX();
                            startTy = v.getTranslationY();
                            dragging = false;
                            pillDragging = true;
                            v.setAlpha(0.95f);
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            float dx = ev.getRawX() - downRawX;
                            float dy = ev.getRawY() - downRawY;
                            if (!dragging && (Math.abs(dx) > touchSlop || Math.abs(dy) > touchSlop)) {
                                dragging = true;
                            }
                            if (dragging) {
                                v.setTranslationX(startTx + dx);
                                v.setTranslationY(startTy + dy);
                            }
                            return true;
                        case MotionEvent.ACTION_UP:
                            pillDragging = false;
                            v.setAlpha(0.55f);
                            if (!dragging) {
                                showQuickToolboxDialog(activity);
                            }
                            return true;
                        case MotionEvent.ACTION_CANCEL:
                            pillDragging = false;
                            v.setAlpha(0.55f);
                            return true;
                        default:
                            return false;
                    }
                }
            });

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.setMargins(0, Math.round(54 * d), Math.round(16 * d), 0);
            root.addView(pill, lp);
            NetflixLogger.info("Attached in-player Aurora Quick Toolbox pill");
        } catch (Throwable t) {
            NetflixLogger.error("refreshToolboxPill failed", t);
        }
    }

    private static void updatePillLabel() {
        final Activity act = playerActivityRef != null ? playerActivityRef.get() : null;
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                View content = act.findViewById(android.R.id.content);
                if (content != null) {
                    View pill = content.findViewWithTag(TAG_TOOLBOX_PILL);
                    if (pill instanceof TextView) {
                        ((TextView) pill).setText(getAbLoopBadgeText());
                    }
                }
            }
        });
    }

    public static void showQuickToolboxDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || NetflixAppLock.isLocked()) {
            return;
        }
        final android.app.Dialog[] holder = new android.app.Dialog[1];
        final ScrollView scroll = new ScrollView(activity);
        scroll.setBackgroundColor(0x00000000);
        final LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 14);
        container.setPadding(pad, pad, pad, pad);
        scroll.addView(container);

        final Runnable[] rebuildRef = new Runnable[1];
        rebuildRef[0] = new Runnable() {
            @Override
            public void run() {
                container.removeAllViews();

                TextView hdr = new TextView(activity);
                hdr.setText("Netflix Aurora  •  " + NetflixI18n.t("Hộp Công Cụ Nhanh", "Quick Toolbox"));
                hdr.setTextColor(Color.WHITE);
                hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                hdr.setTypeface(Typeface.DEFAULT_BOLD);
                container.addView(hdr);

                // 1. A-B Loop section (gated strictly on active PLAYER_AB_LOOP)
                if (NetflixSettings.isActive(NetflixPatchFeature.PLAYER_AB_LOOP)) {
                    addSectionTitle(activity, container, NetflixI18n.t("Lặp đoạn A-B (Học ngoại ngữ)", "A-B Loop (Language Practice)")
                            + (currentPosMs >= 0 ? "  [" + formatMs(currentPosMs) + "]" : ""));
                    addChipRow(activity, container, new String[]{
                            (loopStartMs >= 0 ? "● A: " + formatMs(loopStartMs) : NetflixI18n.t("Đặt điểm A", "Set A")),
                            (loopEndMs >= 0 ? "● B: " + formatMs(loopEndMs) : NetflixI18n.t("Đặt điểm B", "Set B")),
                            NetflixI18n.t("Xóa A-B", "Clear A-B"),
                    }, new Runnable[]{
                            new Runnable() { @Override public void run() { setLoopPointA(); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { setLoopPointB(); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { clearAbLoop(); rebuildRef[0].run(); } },
                    });
                }

                // 1b. Scene Bookmarks (gated strictly on active SCENE_BOOKMARKS)
                if (NetflixSettings.isActive(NetflixPatchFeature.SCENE_BOOKMARKS)) {
                    final java.util.List<NetflixSceneBookmarks.Bookmark> bms = NetflixSceneBookmarks.list();
                    addSectionTitle(activity, container,
                            NetflixI18n.t("Đánh dấu cảnh phim", "Scene Bookmarks") + " (" + bms.size() + ")");
                    java.util.List<String> bmLabels = new java.util.ArrayList<>();
                    java.util.List<Runnable> bmActions = new java.util.ArrayList<>();
                    final long savePos = Math.max(0L, currentPosMs);
                    bmLabels.add("+ " + NetflixI18n.t("Lưu @ ", "Save @ ") + formatMs(savePos));
                    bmActions.add(new Runnable() {
                        @Override
                        public void run() {
                            NetflixSceneBookmarks.add(savePos, null);
                            rebuildRef[0].run();
                        }
                    });
                    int shown = Math.min(bms.size(), 6);
                    for (int i = 0; i < shown; i++) {
                        final NetflixSceneBookmarks.Bookmark bm = bms.get(i);
                        bmLabels.add("▶ " + formatMs(bm.positionMs));
                        bmActions.add(new Runnable() {
                            @Override
                            public void run() {
                                seekActivePlayerTo(bm.positionMs);
                                if (holder[0] != null) holder[0].dismiss();
                            }
                        });
                    }
                    if (!bms.isEmpty()) {
                        bmLabels.add(NetflixI18n.t("Xóa hết", "Clear"));
                        bmActions.add(new Runnable() {
                            @Override
                            public void run() {
                                NetflixSceneBookmarks.clearAll();
                                rebuildRef[0].run();
                            }
                        });
                    }
                    addChipRow(activity, container,
                            bmLabels.toArray(new String[0]),
                            bmActions.toArray(new Runnable[0]));
                }

                // 1c. Live Playback Speed Chips (gated on applied PERSISTENT_PLAYBACK_SPEED)
                if (NetflixSettings.isApplied(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED)) {
                    final int curSpdX100 = NetflixSettings.getPersistentSpeedX100();
                    addSectionTitle(activity, container,
                            NetflixI18n.t("Tốc độ phát nhanh", "Quick Playback Speed")
                                    + String.format(Locale.US, " (%.2fx)", curSpdX100 / 100.0f));
                    final float[] speeds = new float[]{0.75f, 1.0f, 1.25f, 1.5f, 2.0f};
                    String[] spLabels = new String[speeds.length];
                    Runnable[] spActions = new Runnable[speeds.length];
                    for (int i = 0; i < speeds.length; i++) {
                        final float spd = speeds[i];
                        final int x100 = Math.round(spd * 100f);
                        spLabels[i] = (curSpdX100 == x100 ? "● " : "") + spd + "x";
                        spActions[i] = new Runnable() {
                            @Override
                            public void run() {
                                NetflixRuntime.applyLivePlaybackSpeed(spd);
                                rebuildRef[0].run();
                            }
                        };
                    }
                    addChipRow(activity, container, spLabels, spActions);
                }

                // 1d. Language Learning Slow Replay (-3s @ 0.75x), Quote Study Lab & Per-Title Memory
                if (NetflixSettings.isApplied(NetflixPatchFeature.PLAYER_AB_LOOP)) {
                    addSectionTitle(activity, container,
                            NetflixI18n.t("Học ngoại ngữ & Nhớ cấu hình phim", "Study Lab & Per-Title Memory"));
                    boolean slowOn = NetflixQuoteStudyLab.isSlowReplayActive();
                    addChipRow(activity, container,
                            new String[]{
                                    slowOn ? NetflixI18n.t("▶ Trả tốc độ gốc", "▶ Normal Speed")
                                            : NetflixI18n.t("🐢 Nghe chậm -3s (0.75x)", "🐢 Slow -3s (0.75x)"),
                                    NetflixI18n.t("📚 Câu thoại (" + NetflixQuoteStudyLab.loadAll(activity).size() + ")",
                                            "📚 Quotes (" + NetflixQuoteStudyLab.loadAll(activity).size() + ")"),
                                    NetflixI18n.t("🎬 Cấu hình phim", "🎬 Show Profile")
                            },
                            new Runnable[]{
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            NetflixQuoteStudyLab.toggleSlowReplay(activity);
                                            rebuildRef[0].run();
                                        }
                                    },
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            dismissActiveDialog();
                                            NetflixQuoteStudyLab.openStudyDeck(activity, currentPosMs, true);
                                        }
                                    },
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            dismissActiveDialog();
                                            NetflixPerTitleMemory.openProfilesSheet(activity, null);
                                        }
                                    }
                            });
                }

                // 1e. External .srt/.vtt & Dual Subtitles + Cue Jump (gated on CUSTOM_SUBTITLE_STYLE)
                if (NetflixSettings.isApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)) {
                    boolean hasExt = NetflixExternalSubtitles.hasLoadedSubtitles();
                    String subHdr = NetflixI18n.t("Phụ đề ngoài (.srt/.vtt) & Song ngữ", "External SRT/VTT & Dual Subtitles")
                            + (hasExt ? " (" + NetflixExternalSubtitles.getLoadedCueCount() + " · "
                            + NetflixExternalSubtitles.formatOffsetLabel(NetflixExternalSubtitles.getSyncOffsetMs()) + ")" : "");
                    addSectionTitle(activity, container, subHdr);
                    if (hasExt) {
                        java.util.List<String> sLabels = new java.util.ArrayList<>();
                        java.util.List<Runnable> sActions = new java.util.ArrayList<>();
                        sLabels.add(NetflixI18n.t("📂 Cấu hình SRT", "📂 SRT Studio"));
                        sActions.add(new Runnable() { @Override public void run() { dismissActiveDialog(); NetflixExternalSubtitles.openSubtitleStudioDialog(activity, null); } });
                        sLabels.add(NetflixI18n.t("📜 Lời thoại & Từ điển", "📜 Transcript & Dict"));
                        sActions.add(new Runnable() { @Override public void run() { dismissActiveDialog(); NetflixExternalSubtitles.openTranscriptDialog(activity); } });
                        if (NetflixSettings.isApplied(NetflixPatchFeature.PLAYER_AB_LOOP)) {
                            sLabels.add(NetflixI18n.t("🔁 Lặp câu này", "🔁 Loop Cue"));
                            sActions.add(new Runnable() {
                                @Override public void run() {
                                    if (NetflixExternalSubtitles.loopCurrentCue(activity)) {
                                        rebuildRef[0].run();
                                    } else {
                                        Toast.makeText(activity,
                                                NetflixI18n.t("Không có câu phụ đề tại mốc hiện tại.", "No subtitle cue at current position."),
                                                Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                            sLabels.add(NetflixI18n.t("💾 Lưu Anki", "💾 Save Anki"));
                            sActions.add(new Runnable() {
                                @Override public void run() {
                                    boolean saved = NetflixExternalSubtitles.captureCurrentCueToStudyLab(activity);
                                    Toast.makeText(activity,
                                            saved ? NetflixI18n.t("Đã lưu câu thoại hiện tại vào Anki!", "Captured active cue to Anki!")
                                                    : NetflixI18n.t("Không có câu phụ đề tại mốc hiện tại.", "No active cue at current position."),
                                            Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                        sLabels.add(NetflixI18n.t("◀ Câu trước", "◀ Prev Cue"));
                        sActions.add(new Runnable() { @Override public void run() { NetflixExternalSubtitles.jumpToPreviousCue(); } });
                        sLabels.add(NetflixI18n.t("Câu sau ▶", "Next Cue ▶"));
                        sActions.add(new Runnable() { @Override public void run() { NetflixExternalSubtitles.jumpToNextCue(); } });
                        sLabels.add("-0.5s");
                        sActions.add(new Runnable() { @Override public void run() { NetflixExternalSubtitles.adjustSyncOffsetMs(-500); rebuildRef[0].run(); } });
                        sLabels.add("+0.5s");
                        sActions.add(new Runnable() { @Override public void run() { NetflixExternalSubtitles.adjustSyncOffsetMs(500); rebuildRef[0].run(); } });
                        sLabels.add((NetflixSettings.isStripSdhSubtitles() ? "● " : "") + NetflixI18n.t("🔇 Lọc [CC/SDH]", "🔇 Strip [CC/SDH]"));
                        sActions.add(new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true); NetflixSettings.setStripSdhSubtitles(!NetflixSettings.isStripSdhSubtitles()); rebuildRef[0].run(); } });
                        if (NetflixSettings.isApplied(NetflixPatchFeature.AI_SUB_TRANSLATOR)) {
                            sLabels.add((NetflixSettings.isActive(NetflixPatchFeature.AI_SUB_TRANSLATOR) ? "● " : "") + NetflixI18n.t("🤖 AI Dịch", "🤖 AI Sub"));
                            sActions.add(new Runnable() { @Override public void run() { dismissActiveDialog(); NetflixAiSubTranslator.openTranslatorConfigDialog(activity); } });
                        }
                        if (NetflixSettings.isApplied(NetflixPatchFeature.STUDY_AUTO_PAUSE)) {
                            sLabels.add((NetflixSettings.isActive(NetflixPatchFeature.STUDY_AUTO_PAUSE) ? "● " : "") + NetflixI18n.t("⏸ Dừng từng câu", "⏸ Study Pause"));
                            sActions.add(new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.STUDY_AUTO_PAUSE, !NetflixSettings.isActive(NetflixPatchFeature.STUDY_AUTO_PAUSE)); rebuildRef[0].run(); } });
                        }
                        if (NetflixSettings.isApplied(NetflixPatchFeature.INLINE_WORD_LOOKUP)) {
                            sLabels.add(NetflixI18n.t("📖 Tra từ", "📖 Word Lookup"));
                            sActions.add(new Runnable() { @Override public void run() { dismissActiveDialog(); NetflixAiSubTranslator.openWordLookupDialog(activity); } });
                        }
                        int capCount = NetflixSubtitleTranscript.getCapturedCount();
                        sLabels.add((NetflixSettings.isCaptureSubtitleTranscript() ? "● " : "")
                                + NetflixI18n.t("📝 Ghi & Xuất Sub", "📝 Export Subs")
                                + (capCount > 0 ? " (" + capCount + ")" : ""));
                        sActions.add(new Runnable() { @Override public void run() { dismissActiveDialog(); NetflixSubtitleTranscript.openExporterDialog(activity, null); } });
                        addChipRow(activity, container, sLabels.toArray(new String[0]), sActions.toArray(new Runnable[0]));
                    } else {
                        int capCount = NetflixSubtitleTranscript.getCapturedCount();
                        addChipRow(activity, container, new String[]{
                                NetflixI18n.t("📂 Nạp file .srt / .vtt", "📂 Load .srt / .vtt"),
                                NetflixI18n.t("📋 Dán SRT từ Clipboard", "📋 Paste SRT"),
                                (NetflixSettings.isCaptureSubtitleTranscript() ? "● " : "")
                                        + NetflixI18n.t("📝 Ghi & Xuất Sub", "📝 Export Subs")
                                        + (capCount > 0 ? " (" + capCount + ")" : ""),
                                (NetflixSettings.isStripSdhSubtitles() ? "● " : "") + NetflixI18n.t("🔇 Lọc [CC/SDH]", "🔇 Strip [CC/SDH]"),
                                NetflixI18n.t("🔎 Tìm SubDL", "🔎 Find SubDL"),
                        }, new Runnable[]{
                                new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true); dismissActiveDialog(); NetflixExternalSubtitles.launchFilePicker(activity); } },
                                new Runnable() {
                                    @Override public void run() {
                                        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true);
                                        int c = NetflixExternalSubtitles.loadFromClipboard(activity);
                                        Toast.makeText(activity,
                                                c > 0 ? NetflixI18n.t("Đã nạp " + c + " dòng phụ đề!", "Loaded " + c + " cues!")
                                                        : NetflixI18n.t("Clipboard không có SRT/VTT hợp lệ.", "No valid SRT/VTT in clipboard."),
                                                Toast.LENGTH_SHORT).show();
                                        rebuildRef[0].run();
                                    }
                                },
                                new Runnable() { @Override public void run() { dismissActiveDialog(); NetflixSubtitleTranscript.openExporterDialog(activity, null); } },
                                new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true); NetflixSettings.setStripSdhSubtitles(!NetflixSettings.isStripSdhSubtitles()); rebuildRef[0].run(); } },
                                new Runnable() { @Override public void run() { dismissActiveDialog(); NetflixMediaLookup.openLookupDialog(activity, ""); } },
                        });
                    }
                }

                // 1f. Live Cinema Stats HUD & Voluntary Manual Bitrate Ceiling
                if (NetflixSettings.isApplied(NetflixPatchFeature.PLAYER_AB_LOOP)
                        || NetflixSettings.isApplied(NetflixPatchFeature.UNLOCK_CODECS_HDR)
                        || NetflixSettings.isApplied(NetflixPatchFeature.REMOVE_BITRATE_CAP)) {
                    boolean hudOn = NetflixSettings.isShowCinemaStatsHud();
                    addSectionTitle(activity, container,
                            NetflixI18n.t("Bảng thông số (Stats HUD) & Trần Bitrate", "Stats for Nerds HUD & Bitrate Cap"));
                    java.util.List<String> hLabels = new java.util.ArrayList<>();
                    java.util.List<Runnable> hActions = new java.util.ArrayList<>();
                    hLabels.add((hudOn ? "● " : "") + NetflixI18n.t("📊 Stats HUD", "📊 Stats HUD"));
                    hActions.add(new Runnable() {
                        @Override public void run() {
                            NetflixSettings.setShowCinemaStatsHud(!NetflixSettings.isShowCinemaStatsHud());
                            NetflixCinemaHud.refreshHud(activity);
                            rebuildRef[0].run();
                        }
                    });
                    boolean clkOn = NetflixSettings.isShowCinemaClock();
                    hLabels.add((clkOn ? "● " : "") + NetflixI18n.t("🕒 Đồng hồ & Pin", "🕒 Clock & Bat"));
                    hActions.add(new Runnable() {
                        @Override public void run() {
                            NetflixSettings.setShowCinemaClock(!NetflixSettings.isShowCinemaClock());
                            NetflixCinemaClock.refreshClock(activity);
                            rebuildRef[0].run();
                        }
                    });
                    if (NetflixSettings.isApplied(NetflixPatchFeature.CUSTOM_ASPECT_ZOOM)) {
                        hLabels.add("📐 " + NetflixAiSubTranslator.getAspectMode());
                        hActions.add(new Runnable() {
                            @Override public void run() {
                                NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_ASPECT_ZOOM, true);
                                String next = NetflixAiSubTranslator.cycleAspectMode();
                                float scale = NetflixAiSubTranslator.resolveAspectScale(next);
                                android.view.View root = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
                                if (root != null) {
                                    applyScaleToVideoSurfaces(root, scale);
                                }
                                rebuildRef[0].run();
                            }
                        });
                    }
                    if (NetflixSettings.isApplied(NetflixPatchFeature.RANDOM_EPISODE_PICKER)) {
                        hLabels.add(NetflixI18n.t("🎲 Ngẫu nhiên", "🎲 Random"));
                        hActions.add(new Runnable() {
                            @Override public void run() {
                                dismissActiveDialog();
                                activity.startActivity(new android.content.Intent(activity, SurpriseMeActivity.class));
                            }
                        });
                    }
                    if (NetflixSettings.isApplied(NetflixPatchFeature.UNLOCK_CODECS_HDR)) {
                        boolean sdrOn = NetflixSettings.isForceSdr();
                        hLabels.add((sdrOn ? "● " : "") + NetflixI18n.t("☀ Ép SDR (Tắt HDR)", "☀ Force SDR"));
                        hActions.add(new Runnable() {
                            @Override public void run() {
                                NetflixSettings.setFeatureEnabled(NetflixPatchFeature.UNLOCK_CODECS_HDR, true);
                                NetflixSettings.setForceSdr(!NetflixSettings.isForceSdr());
                                Toast.makeText(activity,
                                        NetflixSettings.isForceSdr()
                                                ? NetflixI18n.t("Đã bật Ép SDR (mở lại phim để áp dụng).", "Force SDR ON (reopen title to apply).")
                                                : NetflixI18n.t("Đã tắt Ép SDR (HDR bình thường).", "Force SDR OFF (HDR enabled)."),
                                        Toast.LENGTH_SHORT).show();
                                rebuildRef[0].run();
                            }
                        });
                    }
                    if (NetflixSettings.isApplied(NetflixPatchFeature.REMOVE_BITRATE_CAP)) {
                        final int curCap = NetflixSettings.getManualBitrateCeilingKbps();
                        final int[] caps = new int[]{0, 1500, 3000, 6000, 10000};
                        final String[] capNames = new String[]{
                                NetflixI18n.t("Không giới hạn", "Unlimited"), "1.5M", "3M", "6M", "10M"
                        };
                        for (int i = 0; i < caps.length; i++) {
                            final int cVal = caps[i];
                            hLabels.add((curCap == cVal ? "● " : "") + capNames[i]);
                            hActions.add(new Runnable() {
                                @Override public void run() {
                                    NetflixSettings.setFeatureEnabled(NetflixPatchFeature.REMOVE_BITRATE_CAP, true);
                                    NetflixSettings.setManualBitrateCeilingKbps(cVal);
                                    NetflixCinemaHud.refreshHud(activity);
                                    rebuildRef[0].run();
                                }
                            });
                        }
                    }
                    addChipRow(activity, container, hLabels.toArray(new String[0]), hActions.toArray(new Runnable[0]));
                }

                // 1g. Granular Video Zoom (100% Fit .. 135% .. Fill)
                if (NetflixSettings.isApplied(NetflixPatchFeature.DEFAULT_VIDEO_ZOOM)) {
                    final int curZ = NetflixSettings.getVideoZoomPercent();
                    addSectionTitle(activity, container,
                            NetflixI18n.t("Thu phóng khung hình", "Granular Video Zoom")
                                    + " (" + NetflixCinemaHud.formatZoomLabel(curZ) + ")");
                    final int[] zVals = new int[]{100, 105, 110, 115, 125, 135, 0};
                    final String[] zNames = new String[]{"Fit", "105%", "110%", "115%", "125%", "135%", "Fill"};
                    String[] zLabels = new String[zVals.length];
                    Runnable[] zActions = new Runnable[zVals.length];
                    for (int i = 0; i < zVals.length; i++) {
                        final int zv = zVals[i];
                        zLabels[i] = (curZ == zv ? "● " : "") + zNames[i];
                        zActions[i] = new Runnable() {
                            @Override public void run() {
                                NetflixSettings.setFeatureEnabled(NetflixPatchFeature.DEFAULT_VIDEO_ZOOM, true);
                                NetflixSettings.setVideoZoomPercent(zv);
                                NetflixRuntime.applyActiveVideoZoom();
                                NetflixCinemaHud.refreshHud(activity);
                                rebuildRef[0].run();
                            }
                        };
                    }
                    addChipRow(activity, container, zLabels, zActions);
                }

                // 2. Audio Boost & Night DRC
                if (NetflixSettings.isApplied(NetflixPatchFeature.AUDIO_VOLUME_BOOST)) {
                    final String curDsp = NetflixSettings.getAudioDspPreset();
                    final int curDb = NetflixSettings.getAudioBoostDb();
                    final boolean boostOn = NetflixSettings.isActive(NetflixPatchFeature.AUDIO_VOLUME_BOOST);
                    addSectionTitle(activity, container, NetflixI18n.t("Âm thanh & Chế độ Đêm (DRC)", "Audio Boost & Night Mode DRC"));
                    addChipRow(activity, container, new String[]{
                            (!boostOn ? "● " : "") + NetflixI18n.t("Tắt", "Off"),
                            (boostOn && curDb == 6 ? "● " : "") + "+6 dB",
                            (boostOn && curDb == 12 ? "● " : "") + "+12 dB",
                            (boostOn && NetflixAudioDsp.PRESET_OFF.equals(curDsp) ? "● " : "") + "DSP Off",
                            (boostOn && NetflixAudioDsp.PRESET_NIGHT_DRC.equals(curDsp) ? "● " : "") + NetflixI18n.t("Đêm DRC", "Night DRC"),
                            (boostOn && NetflixAudioDsp.PRESET_DIALOGUE.equals(curDsp) ? "● " : "") + NetflixI18n.t("Thoại rõ", "Dialogue"),
                            (boostOn && NetflixAudioDsp.PRESET_CINEMA_BASS.equals(curDsp) ? "● " : "") + "Bass",
                            (boostOn && NetflixAudioDsp.PRESET_CUSTOM.equals(curDsp) ? "● " : "") + "🎛 5-Band EQ",
                    }, new Runnable[]{
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_VOLUME_BOOST, false); NetflixAudioDsp.refresh(); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_VOLUME_BOOST, true); NetflixSettings.setAudioBoostDb(6); NetflixAudioDsp.refresh(); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_VOLUME_BOOST, true); NetflixSettings.setAudioBoostDb(12); NetflixAudioDsp.refresh(); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_VOLUME_BOOST, true); NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_OFF); NetflixAudioDsp.refresh(); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_VOLUME_BOOST, true); NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_NIGHT_DRC); NetflixAudioDsp.refresh(); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_VOLUME_BOOST, true); NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_DIALOGUE); NetflixAudioDsp.refresh(); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_VOLUME_BOOST, true); NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_CINEMA_BASS); NetflixAudioDsp.refresh(); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixAudioEqStudio.openEqStudioDialog(activity, rebuildRef[0]); } },
                    });
                }

                // 2b. Stereo Channel Balance (gated on applied AUDIO_CHANNEL_BALANCE)
                if (NetflixSettings.isApplied(NetflixPatchFeature.AUDIO_CHANNEL_BALANCE)) {
                    final int curBal = NetflixSettings.getAudioBalancePct();
                    final boolean balOn = NetflixSettings.isActive(NetflixPatchFeature.AUDIO_CHANNEL_BALANCE);
                    addSectionTitle(activity, container, NetflixI18n.t("Cân bằng kênh Trái/Phải", "Stereo Balance")
                            + " (" + (balOn ? NetflixAudioDsp.formatBalanceLabel(curBal) : NetflixI18n.t("Tắt", "Off")) + ")");
                    addChipRow(activity, container, new String[]{
                            (balOn && curBal == -100 ? "● " : "") + "100% L",
                            (balOn && curBal == -50 ? "● " : "") + "50% L",
                            (!balOn || curBal == 0 ? "● " : "") + NetflixI18n.t("Giữa", "Center"),
                            (balOn && curBal == 50 ? "● " : "") + "50% R",
                            (balOn && curBal == 100 ? "● " : "") + "100% R",
                    }, new Runnable[]{
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_CHANNEL_BALANCE, true); NetflixSettings.setAudioBalancePct(-100); NetflixAudioDsp.refresh(); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_CHANNEL_BALANCE, true); NetflixSettings.setAudioBalancePct(-50); NetflixAudioDsp.refresh(); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_CHANNEL_BALANCE, false); NetflixSettings.setAudioBalancePct(0); NetflixAudioDsp.refresh(); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_CHANNEL_BALANCE, true); NetflixSettings.setAudioBalancePct(50); NetflixAudioDsp.refresh(); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_CHANNEL_BALANCE, true); NetflixSettings.setAudioBalancePct(100); NetflixAudioDsp.refresh(); rebuildRef[0].run(); } },
                    });
                }

                // 3. Cinema Night Filter, Dark-Scene Lift, Extra-Dim & OLED Blackout (gated strictly on CINEMA_NIGHT_FILTER)
                if (NetflixSettings.isApplied(NetflixPatchFeature.CINEMA_NIGHT_FILTER)) {
                    final int dim = NetflixSettings.getNightDimPercent();
                    final int lift = NetflixSettings.getDarkSceneLiftPercent();
                    final String tint = NetflixSettings.getNightTintMode();
                    final boolean nfOn = NetflixSettings.isActive(NetflixPatchFeature.CINEMA_NIGHT_FILTER);
                    addSectionTitle(activity, container, NetflixI18n.t("Lọc đêm, Nâng sáng cảnh tối & OLED Blackout", "Night Filter, Dark Lift & OLED Blackout"));
                    addChipRow(activity, container, new String[]{
                            (!nfOn ? "● " : "") + NetflixI18n.t("Tắt lọc", "Filter Off"),
                            (nfOn && dim == 0 ? "● " : "") + "Dim 0%",
                            (nfOn && dim == 30 ? "● " : "") + "Dim 30%",
                            (nfOn && dim == 60 ? "● " : "") + "Dim 60%",
                            (nfOn && lift == 15 ? "● " : "") + "☀ Lift +15%",
                            (nfOn && lift == 30 ? "● " : "") + "☀ Lift +30%",
                            (nfOn && lift == 45 ? "● " : "") + "☀ Lift +45%",
                            (nfOn && TINT_OFF.equals(tint) ? "● " : "") + NetflixI18n.t("Không màu", "Tint Off"),
                            (nfOn && TINT_WARM.equals(tint) ? "● " : "") + NetflixI18n.t("Ấm", "Warm"),
                            (nfOn && TINT_CANDLE.equals(tint) ? "● " : "") + NetflixI18n.t("Nến", "Candle"),
                            NetflixI18n.t("Tắt màn OLED", "OLED Blackout"),
                    }, new Runnable[]{
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CINEMA_NIGHT_FILTER, false); NetflixSettings.setDarkSceneLiftPercent(0); refreshNightFilter(activity); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CINEMA_NIGHT_FILTER, true); NetflixSettings.setNightDimPercent(0); NetflixSettings.setDarkSceneLiftPercent(0); refreshNightFilter(activity); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CINEMA_NIGHT_FILTER, true); NetflixSettings.setNightDimPercent(30); NetflixSettings.setDarkSceneLiftPercent(0); refreshNightFilter(activity); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CINEMA_NIGHT_FILTER, true); NetflixSettings.setNightDimPercent(60); NetflixSettings.setDarkSceneLiftPercent(0); refreshNightFilter(activity); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CINEMA_NIGHT_FILTER, true); NetflixSettings.setNightDimPercent(0); NetflixSettings.setDarkSceneLiftPercent(15); refreshNightFilter(activity); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CINEMA_NIGHT_FILTER, true); NetflixSettings.setNightDimPercent(0); NetflixSettings.setDarkSceneLiftPercent(30); refreshNightFilter(activity); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CINEMA_NIGHT_FILTER, true); NetflixSettings.setNightDimPercent(0); NetflixSettings.setDarkSceneLiftPercent(45); refreshNightFilter(activity); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CINEMA_NIGHT_FILTER, true); NetflixSettings.setNightTintMode(TINT_OFF); refreshNightFilter(activity); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CINEMA_NIGHT_FILTER, true); NetflixSettings.setNightTintMode(TINT_WARM); refreshNightFilter(activity); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CINEMA_NIGHT_FILTER, true); NetflixSettings.setNightTintMode(TINT_CANDLE); refreshNightFilter(activity); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { if (holder[0] != null) holder[0].dismiss(); applyBlackoutOverlay(activity, true); } },
                    });
                }

                // 3a. Player Touch Lock (strictly gated on active PLAYER_TOUCH_LOCK)
                if (NetflixSettings.isActive(NetflixPatchFeature.PLAYER_TOUCH_LOCK)) {
                    addSectionTitle(activity, container, NetflixI18n.t("Khóa cảm ứng trình phát", "Player Touch Lock"));
                    addChipRow(activity, container, new String[]{
                            NetflixI18n.t("🔒 Khóa cảm ứng", "🔒 Touch Lock"),
                    }, new Runnable[]{
                            new Runnable() { @Override public void run() { if (holder[0] != null) holder[0].dismiss(); applyTouchLockOverlay(activity, true); } },
                    });
                }

                // 3b. Quick Orientation Lock
                if (NetflixSettings.isApplied(NetflixPatchFeature.PLAYER_ORIENTATION)) {
                    final String curO = NetflixSettings.getPlayerOrientationMode();
                    addSectionTitle(activity, container, NetflixI18n.t("Khóa hướng màn hình", "Player Orientation"));
                    addChipRow(activity, container, new String[]{
                            (NetflixRotationLock.ORIENT_DEFAULT.equals(curO) ? "● " : "") + NetflixI18n.t("Mặc định", "Default"),
                            (NetflixRotationLock.ORIENT_LANDSCAPE.equals(curO) ? "● " : "") + NetflixI18n.t("Ngang", "Land"),
                            (NetflixRotationLock.ORIENT_REVERSE_LANDSCAPE.equals(curO) ? "● " : "") + NetflixI18n.t("Ngang ngược", "Rev Land"),
                            (NetflixRotationLock.ORIENT_PORTRAIT.equals(curO) ? "● " : "") + NetflixI18n.t("Dọc", "Portrait"),
                    }, new Runnable[]{
                            new Runnable() { @Override public void run() { NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_DEFAULT); NetflixRotationLock.applyPreferredOrientationIfNeeded(activity); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.PLAYER_ORIENTATION, true); NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_LANDSCAPE); NetflixRotationLock.applyPreferredOrientationIfNeeded(activity); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.PLAYER_ORIENTATION, true); NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_REVERSE_LANDSCAPE); NetflixRotationLock.applyPreferredOrientationIfNeeded(activity); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { NetflixSettings.setFeatureEnabled(NetflixPatchFeature.PLAYER_ORIENTATION, true); NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_PORTRAIT); NetflixRotationLock.applyPreferredOrientationIfNeeded(activity); rebuildRef[0].run(); } },
                    });
                }

                // 4. Sleep Timer (Minutes + Multi-Episode Countdown + Extend)
                int rem = NetflixRuntime.getSleepTimerRemainingMinutes();
                int epRem = NetflixRuntime.getSleepRemainingEpisodes();
                boolean endEp = epRem > 0;
                String sleepSuffix = endEp
                        ? " (" + (epRem == 1 ? NetflixI18n.t("Hết tập", "1 Ep") : epRem + " Ep") + ")"
                        : (rem > 0 ? " (" + rem + "m)" : "");
                addSectionTitle(activity, container, NetflixI18n.t("Hẹn giờ ngủ (Fade-out êm)", "Sleep Timer (Smooth Fade-Out)") + sleepSuffix);
                addChipRow(activity, container, new String[]{
                        (!endEp && rem <= 0 ? "● " : "") + NetflixI18n.t("Tắt", "Off"),
                        "15m",
                        "30m",
                        "60m",
                        "+10m",
                        (epRem == 1 ? "● " : "") + NetflixI18n.t("1 tập", "1 Ep"),
                        (epRem == 2 ? "● " : "") + NetflixI18n.t("2 tập", "2 Ep"),
                        (epRem == 3 ? "● " : "") + NetflixI18n.t("3 tập", "3 Ep"),
                }, new Runnable[]{
                        new Runnable() { @Override public void run() { NetflixRuntime.cancelSleepTimer(); updatePillLabel(); NetflixCinemaClock.refreshClock(activity); rebuildRef[0].run(); } },
                        new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(15); updatePillLabel(); NetflixCinemaClock.refreshClock(activity); rebuildRef[0].run(); } },
                        new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(30); updatePillLabel(); NetflixCinemaClock.refreshClock(activity); rebuildRef[0].run(); } },
                        new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(60); updatePillLabel(); NetflixCinemaClock.refreshClock(activity); rebuildRef[0].run(); } },
                        new Runnable() { @Override public void run() { NetflixRuntime.extendSleepTimer(10); updatePillLabel(); NetflixCinemaClock.refreshClock(activity); rebuildRef[0].run(); } },
                        new Runnable() { @Override public void run() { NetflixRuntime.startSleepAfterEpisodes(1); updatePillLabel(); NetflixCinemaClock.refreshClock(activity); rebuildRef[0].run(); } },
                        new Runnable() { @Override public void run() { NetflixRuntime.startSleepAfterEpisodes(2); updatePillLabel(); NetflixCinemaClock.refreshClock(activity); rebuildRef[0].run(); } },
                        new Runnable() { @Override public void run() { NetflixRuntime.startSleepAfterEpisodes(3); updatePillLabel(); NetflixCinemaClock.refreshClock(activity); rebuildRef[0].run(); } },
                });

                // 4b. Wave B Studios (Per-Device Audio & Ear Health Guard)
                if (NetflixSettings.isApplied(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)
                        || NetflixSettings.isApplied(NetflixPatchFeature.EAR_HEALTH_GUARD)) {
                    java.util.List<String> wLabels = new java.util.ArrayList<>();
                    java.util.List<Runnable> wActions = new java.util.ArrayList<>();
                    if (NetflixSettings.isApplied(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)) {
                        wLabels.add(NetflixI18n.t("🎧 Hồ sơ Âm thanh", "🎧 Device Audio"));
                        wActions.add(new Runnable() {
                            @Override
                            public void run() {
                                if (holder[0] != null) holder[0].dismiss();
                                NetflixDeviceAudioProfile.showDialog(activity, null);
                            }
                        });
                    }
                    if (NetflixSettings.isApplied(NetflixPatchFeature.EAR_HEALTH_GUARD)) {
                        wLabels.add(NetflixI18n.t("🛡 Bảo vệ thính giác", "🛡 Ear Health"));
                        wActions.add(new Runnable() {
                            @Override
                            public void run() {
                                if (holder[0] != null) holder[0].dismiss();
                                NetflixEarHealthGuard.showDialog(activity, null);
                            }
                        });
                    }
                    addSectionTitle(activity, container, NetflixI18n.t("Âm thanh & An toàn tai nghe", "Audio & Ear Safety"));
                    addChipRow(activity, container,
                            wLabels.toArray(new String[0]),
                            wActions.toArray(new Runnable[0]));
                }

                // 5. IMDb / TMDB / SubDL Lookup & Full Settings shortcut
                addChipRow(activity, container, new String[]{
                        NetflixI18n.t("🔎 IMDb / TMDB / SubDL", "🔎 IMDb / TMDB / SubDL"),
                        NetflixI18n.t("⚙ Mở toàn bộ Cài đặt Netflix Aurora", "⚙ Open Full Netflix Aurora Settings"),
                }, new Runnable[]{
                        new Runnable() {
                            @Override
                            public void run() {
                                if (holder[0] != null) {
                                    holder[0].dismiss();
                                }
                                NetflixMediaLookup.openLookupDialog(activity, "");
                            }
                        },
                        new Runnable() {
                            @Override
                            public void run() {
                                if (holder[0] != null) {
                                    holder[0].dismiss();
                                }
                                NetflixRuntime.openSettings(activity);
                            }
                        }
                });
            }
        };

        rebuildRef[0].run();
        app.zaxor.aurora.AuroraConfig acfg = app.zaxor.aurora.AuroraConfig.load(activity);
        app.zaxor.aurora.AuroraTokens.BrandSpec nBrand = new app.zaxor.aurora.AuroraTokens.BrandSpec(
                "Netflix Aurora", "Aurora v5.0", BuildConfig.BUNDLE_VERSION, "",
                0xFFE50914, 0xFFF43F5E, 0xFFF59E0B, "https://github.com/K4Z3X0R/kazexor-patches", new String[0]);
        app.zaxor.aurora.AuroraTokens.AuroraPalette apal = app.zaxor.aurora.AuroraTokens.resolve(activity, true, acfg, nBrand);
        android.app.Dialog dialog = app.zaxor.aurora.AuroraComponents.createGlassBottomSheet(activity, apal, acfg,
                NetflixI18n.t("Hộp Công Cụ Aurora", "Aurora Quick Toolbox"),
                NetflixI18n.t("A-B Loop • Bookmark • Âm thanh • Màn hình", "A-B Loop • Bookmarks • Audio • Screen"),
                scroll, null);
        holder[0] = dialog;
        activeToolboxDialog = new java.lang.ref.WeakReference<>(dialog);
        NetflixAppLock.secureAndTrackDialog(dialog);
        dialog.show();
    }

    private static volatile java.lang.ref.WeakReference<android.app.Dialog> activeToolboxDialog;

    /** Dismisses any open player toolbox dialog (invoked when App Lock engages). */
    public static void dismissActiveDialog() {
        java.lang.ref.WeakReference<android.app.Dialog> ref = activeToolboxDialog;
        activeToolboxDialog = null;
        android.app.Dialog d = ref != null ? ref.get() : null;
        if (d != null && d.isShowing()) {
            try {
                d.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void flushWatchSeconds() {
        int sec = pendingWatchSeconds;
        if (sec > 0) {
            pendingWatchSeconds = 0;
            NetflixSettings.addWatchSeconds(sec);
            NetflixBingeAnalytics.recordWatchSeconds(NetflixSettings.getAppContext(), sec);
        }
    }

    public static String formatMs(long ms) {
        if (ms < 0) {
            return "00:00";
        }
        long totalSec = ms / 1000L;
        long h = totalSec / 3600L;
        long m = (totalSec % 3600L) / 60L;
        long s = totalSec % 60L;
        if (h > 0) {
            return String.format(Locale.US, "%d:%02d:%02d", h, m, s);
        }
        return String.format(Locale.US, "%02d:%02d", m, s);
    }

    private static void addSectionTitle(Context ctx, LinearLayout parent, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(0xFFAAAAAA);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(0, dp(ctx, 10), 0, dp(ctx, 4));
        parent.addView(tv);
    }

    private static void addChipRow(Context ctx, LinearLayout parent, String[] labels, final Runnable[] actions) {
        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button b = new Button(ctx);
            b.setText(labels[i]);
            b.setAllCaps(false);
            b.setTextColor(Color.WHITE);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF282828);
            bg.setCornerRadius(dp(ctx, 8));
            b.setBackground(bg);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) {
                lp.leftMargin = dp(ctx, 6);
            }
            b.setLayoutParams(lp);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    actions[idx].run();
                }
            });
            row.addView(b);
        }
        hsv.addView(row);
        parent.addView(hsv);
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    private static boolean applyScaleToVideoSurfaces(android.view.View view, float scale) {
        if (view == null) {
            return false;
        }
        if (view instanceof android.view.SurfaceView || view instanceof android.view.TextureView) {
            view.setScaleX(scale);
            view.setScaleY(scale);
            return true;
        }
        boolean scaled = false;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (applyScaleToVideoSurfaces(vg.getChildAt(i), scale)) {
                    scaled = true;
                }
            }
        }
        return scaled;
    }

    static void resetForTest() {
        currentPosMs = -1L;
        lastPlayedPosMs = -1L;
        loopStartMs = -1L;
        loopEndMs = -1L;
        lastLoopSeekAtMs = 0L;
        blackoutActive = false;
        touchLockActive = false;
        pillDragging = false;
        darkLiftBrightnessApplied = false;
        savedBrightnessBeforeDarkLift = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        sessionWatchSeconds = 0;
        lastGuardMilestoneMinutes = 0;
        lastHeartbeatUptimeMs = 0L;
        pendingWatchSeconds = 0;
        playerActivityRef = null;
        playerFragmentRef = null;
    }
}
