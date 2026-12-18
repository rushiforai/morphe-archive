package com.abadi718.morphe.extension.teams;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.content.Context;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.SystemClock;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;

import java.lang.ref.WeakReference;

@SuppressLint("MissingPermission")
@SuppressWarnings("unused")
public final class TeamsSilenceFix {

    private static final long SILENCE_TIMEOUT_MS = 90_000L;

    private static volatile boolean callSilenced = false;
    private static volatile long silencedAtMs = 0L;
    private static volatile WeakReference<Context> contextRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> soundHandlerRef = new WeakReference<>(null);

    private TeamsSilenceFix() {
    }

    public static void setContext(Context context) {
        clearSilenced();
        if (context != null) {
            contextRef = new WeakReference<>(context.getApplicationContext());
        }
    }

    public static void registerSoundHandler(Object handler) {
        if (handler != null) {
            soundHandlerRef = new WeakReference<>(handler);
        }
    }

    public static void onSilence() {
        callSilenced = true;
        silencedAtMs = SystemClock.elapsedRealtime();
        cancelActiveVibration();
        stopActiveRingtone();
    }

    public static void clearSilenced() {
        callSilenced = false;
        silencedAtMs = 0L;
    }

    public static boolean isCallSilenced() {
        if (!callSilenced) {
            return false;
        }
        if (SystemClock.elapsedRealtime() - silencedAtMs > SILENCE_TIMEOUT_MS) {
            clearSilenced();
            return false;
        }
        return true;
    }

    private static void cancelActiveVibration() {
        try {
            Context ctx = contextRef.get();
            if (ctx != null) {
                Vibrator v = ctx.getSystemService(Vibrator.class);
                if (v != null) {
                    v.cancel();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void stopActiveRingtone() {
        try {
            Object handler = soundHandlerRef.get();
            if (handler != null) {
                handler.getClass().getMethod("stopAll").invoke(handler);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onNotification(Notification notification) {
        if (!isCallSilenced() || notification == null) {
            return;
        }
        if (Notification.CATEGORY_CALL.equals(notification.category)
                || (notification.flags & Notification.FLAG_ONGOING_EVENT) != 0) {
            notification.flags |= Notification.FLAG_ONLY_ALERT_ONCE;
        }
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, long milliseconds) {
        if (!isCallSilenced() && vibrator != null) {
            vibrator.vibrate(milliseconds);
        }
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, long milliseconds, AudioAttributes attributes) {
        if (!isCallSilenced() && vibrator != null) {
            vibrator.vibrate(milliseconds, attributes);
        }
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, long[] pattern, int repeat) {
        if (!isCallSilenced() && vibrator != null) {
            vibrator.vibrate(pattern, repeat);
        }
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, long[] pattern, int repeat, AudioAttributes attributes) {
        if (!isCallSilenced() && vibrator != null) {
            vibrator.vibrate(pattern, repeat, attributes);
        }
    }

    public static void vibrate(Vibrator vibrator, VibrationEffect vibe) {
        if (!isCallSilenced() && vibrator != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(vibe);
        }
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, VibrationEffect vibe, AudioAttributes attributes) {
        if (!isCallSilenced() && vibrator != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(vibe, attributes);
        }
    }

    public static void vibrate(Vibrator vibrator, VibrationEffect vibe, VibrationAttributes attributes) {
        if (!isCallSilenced() && vibrator != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            vibrator.vibrate(vibe, attributes);
        }
    }
}
