package io.github.slyakotdev.extension.tunein;

import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Lowers the volume during the last minute of the sleep timer.
 *
 * It scales the player's own volume, so the phone's volume never changes. The timer's alarm
 * still stops playback; if the app dies first, the fade dies with the sound.
 */
@SuppressWarnings("unused")
public final class SleepTimerFade {
    private static final String TAG = "SlyakotTuneInSleep";
    private static final String KEY_ENABLED = "slyakot_sleep_timer_fade";
    private static final long FADE_MS = 60_000;
    private static final long STEP_MS = 250;
    // Playback is stopped a moment after the alarm, so it stays silent until then.
    private static final long RESTORE_AFTER_ALARM_MS = 3_000;
    // In case the alarm never comes, for example when its permission is revoked.
    private static final long RESTORE_WITHOUT_ALARM_MS = 60_000;

    private static final class Player {
        final Looper looper;
        float volume = 1f; // What the app asked for.

        Player(Looper looper) {
            this.looper = looper;
        }
    }

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static final Map<Object, Player> PLAYERS = new WeakHashMap<>();
    private static final Runnable STEP = SleepTimerFade::step;
    private static final Runnable RESTORE = () -> setFactor(1f);

    private static volatile float factor = 1f;
    private static long endTime;
    private static long fadeLength;

    private SleepTimerFade() {
    }

    /** Called from the ExoPlayer constructor, before the player is usable. */
    public static void addPlayer(Object player) {
        Looper looper = Looper.myLooper();
        synchronized (PLAYERS) {
            PLAYERS.put(player, new Player(looper == null ? Looper.getMainLooper() : looper));
        }
    }

    /** Called at the start of ExoPlayer.setVolume(); returns the volume to use instead. */
    public static float scaleVolume(Object player, float volume) {
        synchronized (PLAYERS) {
            Player known = PLAYERS.get(player);
            if (known != null) {
                known.volume = volume;
            }
        }
        return volume * factor;
    }

    public static void onTimerSet(long millis) {
        HANDLER.post(() -> {
            clear();
            endTime = SystemClock.elapsedRealtime() + millis;
            // A very short timer still plays at full volume for its first half.
            fadeLength = Math.min(FADE_MS, millis / 2);
            HANDLER.postDelayed(STEP, Math.max(0, millis - fadeLength));
        });
    }

    public static void onTimerCancelled() {
        HANDLER.post(SleepTimerFade::clear);
    }

    public static void onAlarm(Intent intent) {
        String action = intent == null ? null : intent.getAction();
        if (action != null && action.endsWith(".sleep_timer")) {
            HANDLER.post(() -> {
                HANDLER.removeCallbacks(STEP);
                HANDLER.removeCallbacks(RESTORE);
                HANDLER.postDelayed(RESTORE, RESTORE_AFTER_ALARM_MS);
            });
        }
    }

    private static void clear() {
        HANDLER.removeCallbacks(STEP);
        HANDLER.removeCallbacks(RESTORE);
        setFactor(1f);
    }

    private static void step() {
        if (!TuneInSettings.prefs().getBoolean(KEY_ENABLED, false)) {
            setFactor(1f);
            return;
        }
        long remaining = endTime - SystemClock.elapsedRealtime();
        if (remaining <= 0) {
            setFactor(0f);
            HANDLER.postDelayed(RESTORE, RESTORE_WITHOUT_ALARM_MS);
            return;
        }
        float linear = Math.min(1f, (float) remaining / fadeLength);
        // Loudness is not linear: squaring makes the steps sound even.
        setFactor(linear * linear);
        HANDLER.postDelayed(STEP, STEP_MS);
    }

    private static void setFactor(float newFactor) {
        if (factor == newFactor) {
            return;
        }
        factor = newFactor;
        List<Object> players;
        synchronized (PLAYERS) {
            players = new ArrayList<>(PLAYERS.keySet());
        }
        for (Object player : players) {
            Player known;
            synchronized (PLAYERS) {
                known = PLAYERS.get(player);
            }
            if (known == null) {
                continue;
            }
            if (known.looper == Looper.myLooper()) {
                apply(player, known);
            } else {
                new Handler(known.looper).post(() -> apply(player, known));
            }
        }
    }

    private static void apply(Object player, Player known) {
        try {
            // Goes through scaleVolume(), which applies the current factor.
            volumeMethod(player.getClass()).invoke(player, known.volume);
        } catch (Throwable t) {
            Log.e(TAG, "Could not change the player volume", t);
        }
    }

    private static Method volumeMethod(Class<?> type) throws NoSuchMethodException {
        try {
            return type.getMethod("setVolume", float.class);
        } catch (NoSuchMethodException e) {
            return type.getMethod("e0", float.class); // 43.0.1
        }
    }
}
