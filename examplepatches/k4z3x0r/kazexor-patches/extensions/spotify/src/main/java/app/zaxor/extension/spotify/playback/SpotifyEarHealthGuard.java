// extensions/spotify/src/main/java/app/zaxor/extension/spotify/playback/SpotifyEarHealthGuard.java
// Java / Android API 26+ / Safe Listening & Headphone High-Volume Exposure Guard

package app.zaxor.extension.spotify.playback;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.extension.spotify.SpotifyI18n;
import app.zaxor.extension.spotify.SpotifyLogger;
import app.zaxor.extension.spotify.SpotifySettings;
import app.zaxor.extension.spotify.ui.SpotifyAppLock;

/**
 * Monitors continuous high-volume personal headphone/Bluetooth/USB playback (>= 80% STREAM_MUSIC)
 * and alerts or gently steps down volume (-15%) once the user's configured safe listening threshold
 * (15–120 min, default 45 min) is exceeded. Zero background services; ticks cleanly on playback updates.
 */
@SuppressWarnings("unused")
public final class SpotifyEarHealthGuard {

    private static final float HIGH_VOLUME_RATIO = 0.80f;
    private static final float RECOVERY_VOLUME_RATIO = 0.75f;
    private static final long MAX_TICK_STEP_MS = 120_000L;
    private static final long QUIET_RESET_MS = 5 * 60_000L;
    private static final long ALERT_COOLDOWN_MS = 10 * 60_000L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final Object LOCK = new Object();
    private static long continuousHighVolMs;
    private static long lastTickMonoMs;
    private static boolean hasTick;
    private static boolean lastWasHighVol;
    private static long quietSinceMonoMs;
    private static boolean hasQuietSince;
    private static long lastAlertMonoMs;
    private static boolean hasLastAlert;
    private static int sessionWarnings;

    private SpotifyEarHealthGuard() {
    }

    /** Called on Esperanto PlayerState updates from SpotifyPlayerBridge. */
    static void onPlayerState(SpotifyEsperanto.PlayerState state) {
        if (!SpotifySettings.isActive("ear_health_guard")) return;
        Context app = SpotifySettings.getAppContext();
        if (app == null) return;
        boolean playing = state != null && !state.paused && !state.advertisement;
        boolean personalOutput = SpotifyAudioStudio.isPersonalHeadphoneRoute(app);
        float volRatio = readMusicVolumeRatio(app);
        boolean exceeded = recordExposureTick(playing, personalOutput, volRatio, System.nanoTime() / 1_000_000L);
        if (exceeded) {
            triggerGuardAlert(app);
        }
    }

    /**
     * Pure deterministic exposure engine (exposed for JVM unit tests).
     * Uses explicit boolean presence flags (no 0L sentinel collision), resets exposure after
     * >=5 min paused/quiet breaks even if no intermediate ticks arrive during pause, and never
     * credits rising-edge transitions from paused/speaker/low-volume as high-volume duration.
     */
    public static boolean recordExposureTick(boolean playing, boolean personalOutput, float volumeRatio, long nowMonoMs) {
        if (!SpotifySettings.isActive("ear_health_guard")) return false;
        synchronized (LOCK) {
            boolean isLoud = playing && personalOutput && volumeRatio >= HIGH_VOLUME_RATIO;
            boolean isQuiet = !playing || !personalOutput || volumeRatio < RECOVERY_VOLUME_RATIO;

            if (!hasTick) {
                hasTick = true;
                lastTickMonoMs = nowMonoMs;
                lastWasHighVol = isLoud;
                if (isQuiet) {
                    hasQuietSince = true;
                    quietSinceMonoMs = nowMonoMs;
                }
                return false;
            }

            long rawDelta = nowMonoMs - lastTickMonoMs;
            long delta = Math.max(0L, Math.min(MAX_TICK_STEP_MS, rawDelta));
            lastTickMonoMs = nowMonoMs;

            if (isLoud) {
                // Honor long pause/quiet breaks even when no PlayerState ticks fired while paused
                if (hasQuietSince && (nowMonoMs - quietSinceMonoMs) >= QUIET_RESET_MS) {
                    continuousHighVolMs = 0L;
                }
                hasQuietSince = false;
                if (lastWasHighVol) {
                    continuousHighVolMs += delta;
                }
                lastWasHighVol = true;
                long limitMs = SpotifySettings.getEarHealthLimitMinutes() * 60_000L;
                if (continuousHighVolMs >= limitMs
                        && (!hasLastAlert || (nowMonoMs - lastAlertMonoMs) >= ALERT_COOLDOWN_MS)) {
                    hasLastAlert = true;
                    lastAlertMonoMs = nowMonoMs;
                    sessionWarnings++;
                    return true;
                }
            } else if (isQuiet) {
                lastWasHighVol = false;
                if (!hasQuietSince) {
                    hasQuietSince = true;
                    quietSinceMonoMs = nowMonoMs;
                } else if ((nowMonoMs - quietSinceMonoMs) >= QUIET_RESET_MS) {
                    continuousHighVolMs = 0L;
                }
            } else {
                // Hysteresis band [75%, 80%): neither accumulates loud exposure nor triggers quiet reset
                lastWasHighVol = false;
            }
            return false;
        }
    }

    private static void triggerGuardAlert(Context app) {
        final Context appCtx = app.getApplicationContext() != null ? app.getApplicationContext() : app;
        final int mins = getContinuousHighVolMinutes();
        final boolean autoLower = SpotifySettings.isEarHealthAutoLowerEnabled();
        MAIN.post(() -> {
            if (!SpotifySettings.isActive("ear_health_guard")) return;
            boolean lowered = autoLower && stepDownVolume(appCtx);
            String msg = lowered
                    ? SpotifyI18n.t("Ear Health: " + mins + "m at high volume — lowered volume gently (-15%)",
                            "Bảo vệ tai: đã nghe âm lượng cao " + mins + " phút — tự giảm nhẹ -15%")
                    : SpotifyI18n.t("Ear Health: " + mins + "m at high headphone volume — consider lowering",
                            "Bảo vệ tai: đã đeo tai nghe âm lượng cao " + mins + " phút — hãy hạ nhỏ bớt");
            Toast.makeText(appCtx, msg, Toast.LENGTH_LONG).show();
            SpotifyLogger.info("Ear Health Guard triggered at " + mins + " min (autoLower=" + autoLower + ", lowered=" + lowered + ")");
        });
    }

    private static boolean stepDownVolume(Context app) {
        try {
            if (!SpotifyAudioStudio.isPersonalHeadphoneRoute(app)) return false;
            AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
            if (am == null || am.isVolumeFixed()) return false;
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            if (max <= 0 || cur <= 1) return false;
            if ((cur / (float) max) < HIGH_VOLUME_RATIO) return false;
            int step = Math.max(1, Math.round(max * 0.15f));
            int target = Math.max(1, cur - step);
            if (target >= cur) return false;
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static float readMusicVolumeRatio(Context app) {
        try {
            AudioManager am = (AudioManager) app.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return 0f;
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            if (max <= 0) return 0f;
            return am.getStreamVolume(AudioManager.STREAM_MUSIC) / (float) max;
        } catch (Throwable ignored) {
            return 0f;
        }
    }

    public static int getContinuousHighVolMinutes() {
        synchronized (LOCK) {
            return (int) (continuousHighVolMs / 60_000L);
        }
    }

    public static int getSessionWarnings() {
        synchronized (LOCK) {
            return sessionWarnings;
        }
    }

    public static void resetExposure() {
        synchronized (LOCK) {
            continuousHighVolMs = 0L;
            lastTickMonoMs = 0L;
            hasTick = false;
            lastWasHighVol = false;
            quietSinceMonoMs = 0L;
            hasQuietSince = false;
            lastAlertMonoMs = 0L;
            hasLastAlert = false;
            sessionWarnings = 0;
        }
    }

    /** Displays the interactive bilingual Ear Health & Safe Listening modal. */
    public static void showDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        float d = activity.getResources().getDisplayMetrics().density;

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(d, 16), dp(d, 12), dp(d, 16), dp(d, 12));

        TextView status = new TextView(activity);
        status.setTextColor(0xFFF2F7F4);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.6f);
        Runnable refreshStatus = () -> {
            boolean active = SpotifySettings.isActive("ear_health_guard");
            String route = SpotifyAudioStudio.getCurrentDeviceLabel(activity, SpotifyI18n.isVietnamese());
            int pct = Math.round(readMusicVolumeRatio(activity) * 100f);
            status.setText(SpotifyI18n.t(
                    "Status: " + (active ? "ACTIVE" : "OFF (enable switch in Hub)")
                            + "\nOutput: " + route + " · Volume: " + pct + "%"
                            + "\nHigh-volume exposure: " + getContinuousHighVolMinutes() + " / "
                            + SpotifySettings.getEarHealthLimitMinutes() + " min"
                            + "\nAlerts this session: " + getSessionWarnings(),
                    "Trạng thái: " + (active ? "ĐANG BẬT" : "ĐANG TẮT (bật công tắc trong Hub)")
                            + "\nNgõ ra: " + route + " · Âm lượng: " + pct + "%"
                            + "\nThời gian âm lượng cao (>=80%): " + getContinuousHighVolMinutes() + " / "
                            + SpotifySettings.getEarHealthLimitMinutes() + " phút"
                            + "\nSố lần nhắc phiên này: " + getSessionWarnings()
            ));
        };
        refreshStatus.run();
        body.addView(status);

        int[] limits = {15, 30, 45, 60, 90, 120};
        TextView limitBtn = makeChip(activity, d, limitLabel(), 0xFF1E2823, Color.WHITE);
        limitBtn.setOnClickListener(v -> {
            int cur = SpotifySettings.getEarHealthLimitMinutes();
            int next = limits[0];
            for (int i = 0; i < limits.length; i++) {
                if (limits[i] == cur) {
                    next = limits[(i + 1) % limits.length];
                    break;
                }
            }
            SpotifySettings.setEarHealthLimitMinutes(next);
            limitBtn.setText(limitLabel());
            refreshStatus.run();
        });
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = dp(d, 12);
        body.addView(limitBtn, llp);

        TextView autoBtn = makeChip(activity, d, autoLowerLabel(), 0xFF143122, 0xFF1ED760);
        autoBtn.setOnClickListener(v -> {
            SpotifySettings.setEarHealthAutoLowerEnabled(!SpotifySettings.isEarHealthAutoLowerEnabled());
            autoBtn.setText(autoLowerLabel());
        });
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = dp(d, 8);
        body.addView(autoBtn, alp);

        TextView resetBtn = makeChip(activity, d,
                SpotifyI18n.t("Reset exposure timer", "Đặt lại bộ đếm phiên"),
                0xFF331C1C, 0xFFFF9E9E);
        resetBtn.setGravity(Gravity.CENTER);
        resetBtn.setOnClickListener(v -> {
            resetExposure();
            refreshStatus.run();
            Toast.makeText(activity, SpotifyI18n.t("Exposure timer cleared", "Đã đặt lại bộ đếm"), Toast.LENGTH_SHORT).show();
        });
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(d, 8);
        body.addView(resetBtn, rlp);

        AlertDialog dlg = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(SpotifyI18n.t("Ear Health & Safe Listening", "Bảo vệ Thính giác"))
                .setView(body)
                .setPositiveButton(SpotifyI18n.t("Close", "Đóng"), null)
                .create();
        SpotifyAppLock.secureDialog(dlg);
        dlg.show();
    }

    private static String limitLabel() {
        int m = SpotifySettings.getEarHealthLimitMinutes();
        return SpotifyI18n.t("High-volume limit (>=80%): " + m + " min",
                "Giới hạn âm lượng cao (>=80%): " + m + " phút");
    }

    private static String autoLowerLabel() {
        boolean on = SpotifySettings.isEarHealthAutoLowerEnabled();
        return SpotifyI18n.t("Auto step-down volume (-15%): " + (on ? "ON" : "OFF"),
                "Tự động giảm nhẹ âm lượng (-15%): " + (on ? "BẬT" : "TẮT"));
    }

    private static TextView makeChip(Context ctx, float d, String text, int fill, int fg) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(fg);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(d, 12), dp(d, 10), dp(d, 12), dp(d, 10));
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(d, 12));
        tv.setBackground(g);
        return tv;
    }

    private static int dp(float d, float v) {
        return Math.round(v * d);
    }
}
