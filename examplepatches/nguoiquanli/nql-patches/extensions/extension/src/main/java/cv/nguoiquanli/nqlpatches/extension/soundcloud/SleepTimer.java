package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.session.MediaSession;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Locale;
import java.util.WeakHashMap;

/**
 * Sleep timer with smooth player fade-out and EN/VI localization.
 * All timer scheduling runs on the main looper.
 */
public final class SleepTimer {
    private static final String TAG = "SleepTimer";
    static final String PREFS = "morphe_sleep_timer";
    static final String KEY_FADE_SECONDS = "fade_seconds";
    static final int MIN_FADE_SECONDS = 1;
    static final int MAX_FADE_SECONDS = 60;
    static final int DEFAULT_FADE_SECONDS = 5;

    private static final long FADE_TICK_MS = 33L;
    private static final long POST_PAUSE_RESTORE_MS = 350L;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Object, Boolean> ACTIVE_PLAYERS = new WeakHashMap<>();
    private static WeakReference<Object> activeMediaService = new WeakReference<>(null);
    private static WeakReference<MediaSession> activeMediaSession = new WeakReference<>(null);

    private static Runnable pending;
    private static long endAtUptime;
    private static long totalDurationMs;
    private static int cachedFadeSeconds = -1;
    private static boolean fadingNow;
    private static float currentFadeVolume = 1.0f;

    private static final Runnable FADE_TICK = SleepTimer::stepFade;
    private static final Runnable RESTORE_VOLUME_TASK = () -> {
        fadingNow = false;
        applyVolume(1.0f);
    };

    static boolean isVietnamese(Context context) {
        if (context != null) {
            try {
                Locale loc = context.getResources().getConfiguration().getLocales().get(0);
                if (loc != null) {
                    return "vi".equalsIgnoreCase(loc.getLanguage());
                }
            } catch (Throwable ignored) {
            }
        }
        return "vi".equalsIgnoreCase(Locale.getDefault().getLanguage());
    }

    public static void showDialog(Context context) {
        boolean vi = isVietnamese(context);
        String[] labels = vi
                ? new String[]{"15 phút", "30 phút", "45 phút", "60 phút", "Hủy hẹn giờ"}
                : new String[]{"15 min", "30 min", "45 min", "60 min", "Turn off timer"};
        int[] minutes = {15, 30, 45, 60, 0};
        String title = vi ? "Hẹn giờ tắt" : "Sleep timer";
        long left = remainingMinutes();
        if (left > 0) {
            title += vi ? (" (còn " + left + " phút)") : (" (" + left + " min left)");
        }
        try {
            new AlertDialog.Builder(context)
                    .setTitle(title)
                    .setItems(labels, (d, i) -> set(context.getApplicationContext(), minutes[i]))
                    .show();
        } catch (RuntimeException e) {
            Log.w(TAG, "Could not show dialog", e);
        }
    }

    private static long remainingMinutes() {
        if (pending == null) return 0;
        long ms = endAtUptime - SystemClock.uptimeMillis();
        return ms <= 0 ? 0 : (ms + 59_999L) / 60_000L;
    }

    public static int getFadeSeconds(Context context) {
        if (cachedFadeSeconds >= MIN_FADE_SECONDS && cachedFadeSeconds <= MAX_FADE_SECONDS) {
            return cachedFadeSeconds;
        }
        if (context == null) return DEFAULT_FADE_SECONDS;
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int val = clampFadeSeconds(prefs.getInt(KEY_FADE_SECONDS, DEFAULT_FADE_SECONDS));
        cachedFadeSeconds = val;
        return val;
    }

    public static void setFadeSeconds(Context context, int seconds) {
        int clamped = clampFadeSeconds(seconds);
        cachedFadeSeconds = clamped;
        if (context != null) {
            context.getApplicationContext()
                    .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_FADE_SECONDS, clamped)
                    .apply();
        }
        if (pending != null) {
            scheduleFadeCheck(context);
        }
    }

    private static int clampFadeSeconds(int s) {
        return Math.max(MIN_FADE_SECONDS, Math.min(MAX_FADE_SECONDS, s));
    }

    private static void set(Context app, int minutes) {
        boolean vi = isVietnamese(app);
        boolean wasRunning = pending != null;
        if (wasRunning) HANDLER.removeCallbacks(pending);
        HANDLER.removeCallbacks(FADE_TICK);
        HANDLER.removeCallbacks(RESTORE_VOLUME_TASK);
        pending = null;
        fadingNow = false;

        if (minutes == 0) {
            applyVolume(1.0f);
            String msg = wasRunning
                    ? (vi ? "Đã hủy hẹn giờ" : "Sleep timer turned off")
                    : (vi ? "Chưa đặt hẹn giờ tắt" : "Sleep timer was not running");
            Toast.makeText(app, msg, Toast.LENGTH_SHORT).show();
            return;
        }

        applyVolume(1.0f);
        long delay = minutes * 60_000L;
        totalDurationMs = delay;
        endAtUptime = SystemClock.uptimeMillis() + delay;
        pending = () -> onTimerFinished(app);
        HANDLER.postDelayed(pending, delay);
        scheduleFadeCheck(app);

        String msg = vi
                ? ("Nhạc sẽ dừng sau " + minutes + " phút")
                : ("Music will stop in " + minutes + " min.");
        Toast.makeText(app, msg, Toast.LENGTH_SHORT).show();
    }

    private static void onTimerFinished(Context app) {
        HANDLER.removeCallbacks(FADE_TICK);
        pending = null;
        fadingNow = false;
        applyVolume(0.0f);
        pause(app);
        HANDLER.removeCallbacks(RESTORE_VOLUME_TASK);
        HANDLER.postDelayed(RESTORE_VOLUME_TASK, POST_PAUSE_RESTORE_MS);
    }

    private static void scheduleFadeCheck(Context context) {
        HANDLER.removeCallbacks(FADE_TICK);
        if (pending == null) return;
        int fadeSec = getFadeSeconds(context);
        long fadeWindowMs = Math.min(Math.max(1000L, totalDurationMs), fadeSec * 1000L);
        long left = Math.max(0L, endAtUptime - SystemClock.uptimeMillis());
        if (left > fadeWindowMs) {
            if (fadingNow || currentFadeVolume < 0.999f) {
                fadingNow = false;
                applyVolume(1.0f);
            }
            HANDLER.postDelayed(FADE_TICK, left - fadeWindowMs);
        } else {
            stepFade();
        }
    }

    private static void stepFade() {
        HANDLER.removeCallbacks(FADE_TICK);
        if (pending == null) {
            fadingNow = false;
            applyVolume(1.0f);
            return;
        }
        int fadeSec = cachedFadeSeconds >= MIN_FADE_SECONDS ? cachedFadeSeconds : DEFAULT_FADE_SECONDS;
        long fadeWindowMs = Math.min(Math.max(1000L, totalDurationMs), fadeSec * 1000L);
        long left = Math.max(0L, endAtUptime - SystemClock.uptimeMillis());

        if (left > fadeWindowMs) {
            if (fadingNow || currentFadeVolume < 0.999f) {
                fadingNow = false;
                applyVolume(1.0f);
            }
            HANDLER.postDelayed(FADE_TICK, left - fadeWindowMs);
            return;
        }

        fadingNow = true;
        float t = Math.max(0f, Math.min(1f, (float) left / Math.max(1L, fadeWindowMs)));
        // Squared gain curve feels smooth and natural to human hearing.
        applyVolume(t * t);
        if (left > 0L) {
            HANDLER.postDelayed(FADE_TICK, Math.min(FADE_TICK_MS, left));
        }
    }

    private static void applyVolume(float volume) {
        currentFadeVolume = Math.max(0f, Math.min(1f, volume));
        ArrayList<Object> snapshot;
        synchronized (ACTIVE_PLAYERS) {
            if (ACTIVE_PLAYERS.isEmpty()) return;
            snapshot = new ArrayList<>(ACTIVE_PLAYERS.keySet());
        }
        for (Object player : snapshot) {
            if (player == null) continue;
            try {
                setExoVolume(player, currentFadeVolume);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void pause(Context ctx) {
        MediaSession session = activeMediaSession.get();
        if (session != null) {
            try {
                session.getController().getTransportControls().pause();
                return;
            } catch (Throwable t) {
                Log.w(TAG, "MediaSession pause failed, falling back to media key", t);
            }
        }
        AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
        if (am == null) return;
        long now = SystemClock.uptimeMillis();
        am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
        am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
    }

    public static boolean isRunning() {
        return pending != null;
    }

    public static long remainingMillis() {
        if (pending == null) return 0;
        return Math.max(0, endAtUptime - SystemClock.uptimeMillis());
    }

    public static void start(Context context, int minutes) {
        if (context == null || minutes <= 0) return;
        set(context.getApplicationContext(), minutes);
    }

    public static void stop(Context context) {
        if (context == null) return;
        set(context.getApplicationContext(), 0);
    }

    /**
     * Adds minutes to a running timer and restores full volume if a fade-out was already running.
     */
    public static void extend(Context context, int minutes) {
        if (context == null || minutes <= 0 || pending == null) return;
        Context app = context.getApplicationContext();
        long left = Math.max(0, endAtUptime - SystemClock.uptimeMillis());
        long delay = left + minutes * 60_000L;
        HANDLER.removeCallbacks(pending);
        HANDLER.removeCallbacks(FADE_TICK);
        HANDLER.removeCallbacks(RESTORE_VOLUME_TASK);
        totalDurationMs = delay;
        endAtUptime = SystemClock.uptimeMillis() + delay;
        pending = () -> onTimerFinished(app);
        HANDLER.postDelayed(pending, delay);
        scheduleFadeCheck(app);
    }

    // ---- Bytecode hooks (BaseExoPlayer & MediaService) ------------------------------------

    public static void onPlayerActive(Object baseExoPlayer) {
        if (baseExoPlayer == null) return;
        synchronized (ACTIVE_PLAYERS) {
            ACTIVE_PLAYERS.put(baseExoPlayer, Boolean.TRUE);
        }
        HANDLER.post(() -> {
            if (!fadingNow) {
                HANDLER.removeCallbacks(RESTORE_VOLUME_TASK);
                currentFadeVolume = 1.0f;
            }
            try {
                setExoVolume(baseExoPlayer, currentFadeVolume);
            } catch (Throwable ignored) {
            }
        });
    }

    public static void onPlayerDestroyed(Object baseExoPlayer) {
        if (baseExoPlayer == null) return;
        synchronized (ACTIVE_PLAYERS) {
            ACTIVE_PLAYERS.remove(baseExoPlayer);
        }
    }

    public static void onMediaServiceCreated(Object service, Object mediaSessionCompat) {
        if (service != null) {
            activeMediaService = new WeakReference<>(service);
        }
        try {
            MediaSession session = frameworkSession(mediaSessionCompat, 0);
            if (session != null) {
                activeMediaSession = new WeakReference<>(session);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onMediaServiceDestroyed(Object service) {
        if (service != null && activeMediaService.get() == service) {
            activeMediaService.clear();
            activeMediaSession.clear();
        }
    }

    private static MediaSession frameworkSession(Object owner, int depth) throws IllegalAccessException {
        if (owner == null || depth > 2) return null;
        if (owner instanceof MediaSession) return (MediaSession) owner;
        for (Class<?> c = owner.getClass(); c != null; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                if (field.getType() != MediaSession.class && !field.getType().getName().contains("MediaSessionImpl")) {
                    continue;
                }
                field.setAccessible(true);
                MediaSession result = frameworkSession(field.get(owner), depth + 1);
                if (result != null) return result;
            }
        }
        return null;
    }

    /** Rewritten in bytecode by SleepTimerPatch to invoke Player.setVolume(float). */
    public static void setExoVolume(Object baseExoPlayer, float volume) {
        if (baseExoPlayer != null && volume < -1.0f) {
            baseExoPlayer.hashCode();
        }
    }

    private SleepTimer() {}
}
