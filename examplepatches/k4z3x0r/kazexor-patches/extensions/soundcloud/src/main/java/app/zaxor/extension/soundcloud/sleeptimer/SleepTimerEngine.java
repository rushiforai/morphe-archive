// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/sleeptimer/SleepTimerEngine.java
// Java / Android API 26+ / Countdown engine with 30s smooth audio fade-out, end-of-track mode & bilingual toasts
// Portions derived from 2kshoka/morphe-patches (GPL-3.0).

package app.zaxor.extension.soundcloud.sleeptimer;

import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.widget.Toast;

import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudSettings;
import app.zaxor.extension.soundcloud.SoundCloudWaveVController;
import app.zaxor.extension.soundcloud.audio.SoundCloudPlaybackSpeed;

public final class SleepTimerEngine {
    private static final long FADE_DURATION_MS = 30_000L;
    public static final long COSINE_FADE_DURATION_MS = 15_000L;
    private static final long FADE_STEP_MS = 500L;
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static Runnable pendingFinish;
    private static Runnable pendingFadeTick;
    private static long endAtUptime;
    private static volatile boolean endOfTrackArmed;
    private static volatile boolean fadingActive;

    private SleepTimerEngine() {
    }

    public static boolean isRunning() {
        return pendingFinish != null || endOfTrackArmed;
    }

    public static boolean isEndOfTrackArmed() {
        return endOfTrackArmed;
    }

    public static boolean isFading() {
        return fadingActive;
    }

    public static long remainingMillis() {
        if (pendingFinish == null) return 0;
        return Math.max(0, endAtUptime - SystemClock.uptimeMillis());
    }

    public static void start(Context context, int minutes) {
        if (context == null || minutes <= 0) return;
        Context app = context.getApplicationContext();
        cancelCallbacks();
        endOfTrackArmed = false;
        fadingActive = false;
        SoundCloudPlaybackSpeed.restoreVolumeIfFaded();

        long delay = minutes * 60_000L;
        endAtUptime = SystemClock.uptimeMillis() + delay;
        scheduleFinishAndFade(app, delay);

        String formatted = SleepTimerMath.formatMinutes(minutes, SoundCloudI18n.isVietnamese());
        Toast.makeText(
                app,
                SoundCloudI18n.t("Playback will pause in " + formatted, "Nhạc sẽ tạm dừng sau " + formatted),
                Toast.LENGTH_SHORT
        ).show();
    }

    /** Arms sleep timer to pause automatically when the current track finishes and transitions to the next. */
    public static void startEndOfTrack(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        cancelCallbacks();
        fadingActive = false;
        SoundCloudPlaybackSpeed.restoreVolumeIfFaded();
        endOfTrackArmed = true;
        Toast.makeText(
                app,
                SoundCloudI18n.t("Playback will pause after this track", "Nhạc sẽ tự dừng sau khi hết bài hiện tại"),
                Toast.LENGTH_SHORT
        ).show();
    }

    /** Called by SoundCloudPlaybackSpeed.onPlay whenever a new track begins. */
    public static void onTrackChanged(Context context, String newUrn) {
        if (!endOfTrackArmed || context == null) return;
        endOfTrackArmed = false;
        Context app = context.getApplicationContext();
        HANDLER.post(() -> {
            pausePlayback(app);
            Toast.makeText(
                    app,
                    SoundCloudI18n.t("Sleep timer: paused at end of track", "Hẹn giờ ngủ: đã dừng ở cuối bài"),
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    public static void stop(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        boolean wasRunning = pendingFinish != null || endOfTrackArmed;
        cancelCallbacks();
        endOfTrackArmed = false;
        fadingActive = false;
        SoundCloudPlaybackSpeed.restoreVolumeIfFaded();
        Toast.makeText(
                app,
                wasRunning
                        ? SoundCloudI18n.t("Sleep timer stopped", "Đã tắt hẹn giờ ngủ")
                        : SoundCloudI18n.t("Sleep timer is not running", "Hẹn giờ ngủ chưa bật"),
                Toast.LENGTH_SHORT
        ).show();
    }

    public static void extend(Context context, int minutes) {
        if (context == null || minutes <= 0) return;
        if (pendingFinish == null) {
            if (endOfTrackArmed) {
                start(context, minutes);
            }
            return;
        }
        Context app = context.getApplicationContext();
        long left = Math.max(0, endAtUptime - SystemClock.uptimeMillis());
        long delay = left + minutes * 60_000L;
        cancelCallbacks();
        fadingActive = false;
        SoundCloudPlaybackSpeed.restoreVolumeIfFaded();
        endAtUptime = SystemClock.uptimeMillis() + delay;
        scheduleFinishAndFade(app, delay);
    }

    /**
     * Pure-JVM fade gain resolver used by the sleep timer tick.
     * When Wave V cosine fade-out is active, applies a smooth raised-cosine curve across the final 15s.
     */
    public static float resolveFadeVolume(long remainingMs) {
        if (remainingMs <= 0L) return 0.0f;
        if (SoundCloudSettings.isActive("sc_sleep_timer_fadeout")) {
            if (remainingMs <= COSINE_FADE_DURATION_MS) {
                float gain = SoundCloudWaveVController.computeCosineFadeGain(remainingMs, COSINE_FADE_DURATION_MS);
                return Math.max(0.02f, Math.min(1.0f, gain));
            }
            return 1.0f;
        }
        if (SoundCloudSettings.isSleepFadeOutEnabled() && remainingMs <= FADE_DURATION_MS) {
            return Math.max(0.02f, Math.min(1.0f, remainingMs / (float) FADE_DURATION_MS));
        }
        return 1.0f;
    }

    private static void scheduleFinishAndFade(Context app, long delayMs) {
        pendingFinish = () -> {
            cancelCallbacks();
            fadingActive = false;
            pausePlayback(app);
            HANDLER.postDelayed(SoundCloudPlaybackSpeed::restoreVolumeIfFaded, 900L);
        };
        HANDLER.postDelayed(pendingFinish, delayMs);

        pendingFadeTick = new Runnable() {
            @Override
            public void run() {
                if (pendingFinish == null) return;
                long left = endAtUptime - SystemClock.uptimeMillis();
                if (left <= 0) return;
                boolean cosineActive = SoundCloudSettings.isActive("sc_sleep_timer_fadeout");
                long fadeWindowMs = cosineActive ? COSINE_FADE_DURATION_MS : FADE_DURATION_MS;
                boolean shouldFade = cosineActive || SoundCloudSettings.isSleepFadeOutEnabled();
                if (shouldFade && left <= fadeWindowMs) {
                    fadingActive = true;
                    float gain = resolveFadeVolume(left);
                    SoundCloudPlaybackSpeed.setPlayerVolume(gain);
                    HANDLER.postDelayed(this, FADE_STEP_MS);
                } else {
                    fadingActive = false;
                    long wait = Math.max(FADE_STEP_MS, left - fadeWindowMs);
                    HANDLER.postDelayed(this, Math.min(wait, 5_000L));
                }
            }
        };
        HANDLER.postDelayed(pendingFadeTick, Math.min(FADE_STEP_MS, delayMs));
    }

    private static void cancelCallbacks() {
        if (pendingFinish != null) {
            HANDLER.removeCallbacks(pendingFinish);
            pendingFinish = null;
        }
        if (pendingFadeTick != null) {
            HANDLER.removeCallbacks(pendingFadeTick);
            pendingFadeTick = null;
        }
    }

    private static void pausePlayback(Context ctx) {
        AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
        if (am == null) return;
        long now = SystemClock.uptimeMillis();
        am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
        am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
    }
}
