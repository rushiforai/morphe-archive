// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudEarHealthGuard.java
// Java / Android API 26+ / Safe Listening & Headphone High-Volume Exposure Guard for SoundCloud

package app.zaxor.extension.soundcloud.audio;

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

import app.zaxor.extension.soundcloud.SoundCloudAppLock;
import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

/**
 * Monitors continuous high-volume personal headphone/Bluetooth/USB playback (>= 80% STREAM_MUSIC)
 * and alerts or gently steps down volume (-15%) once the configured safe listening threshold
 * (15–120 min, default 45 min) is exceeded. Zero background services; ticks on playback updates.
 */
@SuppressWarnings("unused")
public final class SoundCloudEarHealthGuard {

    private static final float HIGH_VOLUME_RATIO = 0.80f;
    private static final float RECOVERY_VOLUME_RATIO = 0.75f;
    private static final long MAX_TICK_STEP_MS = 120_000L;
    private static final long QUIET_RESET_MS = 5 * 60_000L;
    private static final long ALERT_COOLDOWN_MS = 10 * 60_000L;
    private static final long PROGRESS_SAMPLE_INTERVAL_MS = 10_000L;
    private static final int ACCENT = 0xFFFF5500;
    private static volatile Handler mainHandler;

    private static final Object LOCK = new Object();
    private static boolean currentlyPlaying;
    private static long lastProgressSampleMonoMs;
    private static boolean hasProgressSample;
    private static long continuousHighVolMs;
    private static long lastTickMonoMs;
    private static boolean hasTick;
    private static boolean lastWasHighVol;
    private static long quietSinceMonoMs;
    private static boolean hasQuietSince;
    private static long lastAlertMonoMs;
    private static boolean hasLastAlert;
    private static int sessionWarnings;

    private SoundCloudEarHealthGuard() {
    }

    private static Handler mainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    /** Called from SoundCloudListeningStats.onPlayerStateAt on ExoPlayer play/pause/end transitions. */
    public static void onPlaybackStateChanged(boolean nowPlaying) {
        synchronized (LOCK) {
            currentlyPlaying = nowPlaying;
        }
        if (!SoundCloudSettings.isActive("ear_health_guard")) return;
        sampleNow(nowPlaying);
    }

    /** Called from SoundCloudPlaybackSpeed.onProgress (throttled to every 10s to keep Binder IPC near zero). */
    public static void onProgressTick() {
        if (!SoundCloudSettings.isActive("ear_health_guard")) return;
        long nowMonoMs = System.nanoTime() / 1_000_000L;
        synchronized (LOCK) {
            if (hasProgressSample && (nowMonoMs - lastProgressSampleMonoMs) < PROGRESS_SAMPLE_INTERVAL_MS) {
                return;
            }
            hasProgressSample = true;
            lastProgressSampleMonoMs = nowMonoMs;
            currentlyPlaying = true;
        }
        sampleNow(true);
    }

    private static void sampleNow(boolean playing) {
        Context app = SoundCloudSettings.getAppContext();
        if (app == null) return;
        boolean personalOutput = SoundCloudDeviceAudioProfile.isPersonalHeadphoneRoute(app);
        float volRatio = readMusicVolumeRatio(app);
        boolean exceeded = recordExposureTick(playing, personalOutput, volRatio, System.nanoTime() / 1_000_000L);
        if (exceeded) {
            triggerGuardAlert(app);
        }
    }

    /**
     * Pure deterministic exposure engine (exposed for JVM unit tests).
     * Uses explicit boolean presence flags, resets exposure after >= 5 min paused/quiet breaks
     * even when no intermediate ticks arrive during pause, and ignores rising-edge transitions.
     */
    public static boolean recordExposureTick(boolean playing, boolean personalOutput, float volumeRatio, long nowMonoMs) {
        if (!SoundCloudSettings.isActive("ear_health_guard")) return false;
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
                if (hasQuietSince && (nowMonoMs - quietSinceMonoMs) >= QUIET_RESET_MS) {
                    continuousHighVolMs = 0L;
                }
                hasQuietSince = false;
                if (lastWasHighVol) {
                    continuousHighVolMs += delta;
                }
                lastWasHighVol = true;
                long limitMs = SoundCloudSettings.getEarHealthLimitMinutes() * 60_000L;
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
                lastWasHighVol = false;
            }
            return false;
        }
    }

    private static void triggerGuardAlert(Context app) {
        final Context appCtx = app.getApplicationContext() != null ? app.getApplicationContext() : app;
        final int mins = getContinuousHighVolMinutes();
        final boolean autoLower = SoundCloudSettings.isEarHealthAutoLowerEnabled();
        mainHandler().post(() -> {
            if (!SoundCloudSettings.isActive("ear_health_guard")) return;
            boolean lowered = autoLower && stepDownVolume(appCtx);
            String msg = lowered
                    ? SoundCloudI18n.t("Ear Health: " + mins + "m at high volume — lowered gently (-15%)",
                            "Bảo vệ tai: đã nghe âm lượng cao " + mins + " phút — tự hạ nhẹ -15%")
                    : SoundCloudI18n.t("Ear Health: " + mins + "m at high headphone volume — consider lowering",
                            "Bảo vệ tai: đã đeo tai nghe âm lượng cao " + mins + " phút — hãy hạ nhỏ bớt");
            Toast.makeText(appCtx, msg, Toast.LENGTH_LONG).show();
            SoundCloudLogger.info("Ear Health Guard triggered at " + mins + " min (autoLower=" + autoLower + ", lowered=" + lowered + ")");
        });
    }

    private static boolean stepDownVolume(Context app) {
        try {
            if (!SoundCloudDeviceAudioProfile.isPersonalHeadphoneRoute(app)) return false;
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
            Context ctx = app.getApplicationContext() != null ? app.getApplicationContext() : app;
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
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

    public static String getSummary() {
        if (!SoundCloudSettings.isActive("ear_health_guard")) {
            return SoundCloudI18n.t("Off", "Tắt");
        }
        return getContinuousHighVolMinutes() + "/" + SoundCloudSettings.getEarHealthLimitMinutes() + "m"
                + (SoundCloudSettings.isEarHealthAutoLowerEnabled() ? " · -15%" : "");
    }

    public static void resetExposure() {
        synchronized (LOCK) {
            currentlyPlaying = false;
            lastProgressSampleMonoMs = 0L;
            hasProgressSample = false;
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

    public static void showDialog(Activity activity, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (SoundCloudAppLock.isLocked()) return;
        float d = activity.getResources().getDisplayMetrics().density;

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(d, 16), dp(d, 12), dp(d, 16), dp(d, 12));

        TextView status = new TextView(activity);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.6f);
        Runnable refreshStatus = () -> {
            boolean active = SoundCloudSettings.isActive("ear_health_guard");
            String route = SoundCloudDeviceAudioProfile.getActiveRouteLabel();
            int pct = Math.round(readMusicVolumeRatio(activity) * 100f);
            status.setText(SoundCloudI18n.t(
                    "Status: " + (active ? "ACTIVE" : "OFF (enable switch in Hub)")
                            + "\nOutput: " + route + " · Volume: " + pct + "%"
                            + "\nHigh-volume exposure (>=80%): " + getContinuousHighVolMinutes() + " / "
                            + SoundCloudSettings.getEarHealthLimitMinutes() + " min"
                            + "\nAlerts this session: " + getSessionWarnings(),
                    "Trạng thái: " + (active ? "ĐANG BẬT" : "ĐANG TẮT (bật công tắc trong Hub)")
                            + "\nNgõ ra: " + route + " · Âm lượng: " + pct + "%"
                            + "\nThời gian âm lượng cao (>=80%): " + getContinuousHighVolMinutes() + " / "
                            + SoundCloudSettings.getEarHealthLimitMinutes() + " phút"
                            + "\nSố lần nhắc phiên này: " + getSessionWarnings()
            ));
        };
        refreshStatus.run();
        body.addView(status);

        int[] limits = {15, 30, 45, 60, 90, 120};
        TextView limitBtn = makeChip(activity, d, limitLabel(), 0xFF28282E, Color.WHITE);
        limitBtn.setOnClickListener(v -> {
            int cur = SoundCloudSettings.getEarHealthLimitMinutes();
            int next = limits[0];
            for (int i = 0; i < limits.length; i++) {
                if (limits[i] == cur) {
                    next = limits[(i + 1) % limits.length];
                    break;
                }
            }
            SoundCloudSettings.setEarHealthLimitMinutes(next);
            limitBtn.setText(limitLabel());
            refreshStatus.run();
            if (onChanged != null) onChanged.run();
        });
        body.addView(limitBtn, chipLp(d));

        TextView autoBtn = makeChip(activity, d, autoLowerLabel(),
                SoundCloudSettings.isEarHealthAutoLowerEnabled() ? ACCENT : 0xFF28282E, Color.WHITE);
        autoBtn.setOnClickListener(v -> {
            boolean next = !SoundCloudSettings.isEarHealthAutoLowerEnabled();
            SoundCloudSettings.setEarHealthAutoLowerEnabled(next);
            autoBtn.setText(autoLowerLabel());
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(next ? ACCENT : 0xFF28282E);
            bg.setCornerRadius(dp(d, 10));
            autoBtn.setBackground(bg);
            refreshStatus.run();
            if (onChanged != null) onChanged.run();
        });
        body.addView(autoBtn, chipLp(d));

        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(SoundCloudI18n.t("Ear Health & Safe Listening", "Bảo vệ thính giác & Nghe an toàn"))
                .setView(body)
                .setNeutralButton(SoundCloudI18n.t("Reset Timer", "Đặt lại bộ đếm"), (dObj, w) -> {
                    if (SoundCloudAppLock.isLocked()) return;
                    resetExposure();
                    Toast.makeText(activity, SoundCloudI18n.t("Exposure timer reset", "Đã đặt lại bộ đếm"), Toast.LENGTH_SHORT).show();
                    if (onChanged != null) onChanged.run();
                })
                .setPositiveButton(SoundCloudI18n.t("Done", "Xong"), null)
                .create();
        SoundCloudAppLock.secureAndTrackDialog(dlg);
        dlg.show();
    }

    private static String limitLabel() {
        return SoundCloudI18n.t(
                "Alert Threshold: " + SoundCloudSettings.getEarHealthLimitMinutes() + " min (tap to cycle)",
                "Ngưỡng nhắc nhở: " + SoundCloudSettings.getEarHealthLimitMinutes() + " phút (chạm để đổi)");
    }

    private static String autoLowerLabel() {
        boolean on = SoundCloudSettings.isEarHealthAutoLowerEnabled();
        return SoundCloudI18n.t(
                "Gentle Auto-Lower (-15%): " + (on ? "ON" : "OFF"),
                "Tự giảm âm lượng nhẹ (-15%): " + (on ? "BẬT" : "TẮT"));
    }

    private static TextView makeChip(Context ctx, float d, String text, int bgColor, int fgColor) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(fgColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(d, 12), dp(d, 10), dp(d, 12), dp(d, 10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(d, 10));
        tv.setBackground(bg);
        tv.setClickable(true);
        return tv;
    }

    private static LinearLayout.LayoutParams chipLp(float d) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(d, 10);
        return lp;
    }

    private static int dp(float d, int v) {
        return Math.round(v * d);
    }
}
