package id.ikuradachi.onmitsu.extension.crunchyroll;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Coordinates a bounded PARTIAL_WAKE_LOCK and a short grace-delayed stop for
 * Crunchyroll's download notification foreground service.
 */
public final class DownloadKeepAliveHelper {

    private static final long WAKE_LOCK_TIMEOUT_MS = 6L * 60L * 60L * 1000L;
    private static final long STOP_GRACE_DELAY_MS = 15_000L;

    private static final Object LOCK = new Object();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ThreadLocal<Boolean> IMMEDIATE_STOP = new ThreadLocal<>();

    private static PowerManager.WakeLock wakeLock;
    private static Runnable pendingStop;

    private static Class<?> cachedWrapperClass;
    private static String cachedFieldSpec;
    private static Field cachedMapField;
    private static Field cachedRunningField;
    private static Field cachedPendingField;

    private DownloadKeepAliveHelper() {
    }

    @SuppressLint("WakelockTimeout")
    public static void acquireWakeLock(Context context) {
        synchronized (LOCK) {
            cancelPendingStopLocked();
            if (context == null) {
                return;
            }
            try {
                if (wakeLock == null) {
                    Context appCtx = context.getApplicationContext();
                    PowerManager pm = (PowerManager) appCtx.getSystemService(Context.POWER_SERVICE);
                    if (pm == null) {
                        return;
                    }
                    wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Onmitsu:DownloadWakeLock");
                    wakeLock.setReferenceCounted(false);
                }
                wakeLock.acquire(WAKE_LOCK_TIMEOUT_MS);
            } catch (Throwable ignored) {
            }
        }
    }

    public static void releaseWakeLock() {
        synchronized (LOCK) {
            releaseWakeLockLocked();
        }
    }

    private static void releaseWakeLockLocked() {
        cancelPendingStopLocked();
        if (wakeLock != null) {
            try {
                if (wakeLock.isHeld()) {
                    wakeLock.release();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void cancelPendingStop() {
        synchronized (LOCK) {
            cancelPendingStopLocked();
        }
    }

    public static void setImmediateStop(boolean immediate) {
        if (immediate) {
            IMMEDIATE_STOP.set(Boolean.TRUE);
        } else {
            IMMEDIATE_STOP.remove();
        }
    }

    /**
     * Called from NotificationsDismissServiceWrapper.e() while caller holds synchronized (notificationsMap).
     * Returns true if the caller should proceed with immediate isRunning=false update (stop executed),
     * or false if a grace-delayed stop was scheduled.
     */
    public static boolean scheduleOrStopService(
            Context context,
            Intent intent,
            Object wrapper,
            String fieldSpec
    ) {
        boolean immediate = Boolean.TRUE.equals(IMMEDIATE_STOP.get());
        IMMEDIATE_STOP.remove();

        if (immediate || context == null || intent == null || wrapper == null) {
            releaseWakeLock();
            if (context != null && intent != null) {
                try {
                    context.stopService(intent);
                } catch (Throwable ignored) {
                }
            }
            return true;
        }

        final Field[] fields = resolveFields(wrapper.getClass(), fieldSpec);
        if (fields == null) {
            releaseWakeLock();
            try {
                context.stopService(intent);
            } catch (Throwable ignored) {
            }
            return true;
        }

        final Field mapField = fields[0];
        final Field runningField = fields[1];
        final Field pendingField = fields[2];
        final Context appCtx = context.getApplicationContext();

        Runnable stopTask = new Runnable() {
            @Override
            public void run() {
                try {
                    Object mapObj = mapField.get(wrapper);
                    if (!(mapObj instanceof Map)) {
                        synchronized (LOCK) {
                            if (pendingStop != this) {
                                return;
                            }
                            pendingStop = null;
                            releaseWakeLockLocked();
                        }
                        appCtx.stopService(intent);
                        return;
                    }
                    // Lock order: notificationsMap -> LOCK
                    synchronized (mapObj) {
                        synchronized (LOCK) {
                            if (pendingStop != this) {
                                return;
                            }
                            pendingStop = null;
                        }
                        if (!((Map<?, ?>) mapObj).isEmpty()
                                || pendingField.getInt(wrapper) != 0) {
                            return;
                        }
                        if (!runningField.getBoolean(wrapper)) {
                            releaseWakeLock();
                            return;
                        }
                        try {
                            appCtx.stopService(intent);
                        } finally {
                            runningField.setBoolean(wrapper, false);
                            releaseWakeLock();
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        };

        synchronized (LOCK) {
            cancelPendingStopLocked();
            pendingStop = stopTask;
            MAIN_HANDLER.postDelayed(stopTask, STOP_GRACE_DELAY_MS);
        }
        return false;
    }

    private static void cancelPendingStopLocked() {
        if (pendingStop != null) {
            MAIN_HANDLER.removeCallbacks(pendingStop);
            pendingStop = null;
        }
    }

    private static Field[] resolveFields(Class<?> wrapperClass, String fieldSpec) {
        if (fieldSpec == null) {
            return null;
        }
        synchronized (LOCK) {
            if (cachedWrapperClass == wrapperClass
                    && fieldSpec.equals(cachedFieldSpec)
                    && cachedMapField != null
                    && cachedRunningField != null
                    && cachedPendingField != null) {
                return new Field[]{cachedMapField, cachedRunningField, cachedPendingField};
            }
        }
        String[] parts = fieldSpec.split(":");
        if (parts.length != 3) {
            return null;
        }
        try {
            Field mapF = wrapperClass.getDeclaredField(parts[0]);
            Field runF = wrapperClass.getDeclaredField(parts[1]);
            Field pendF = wrapperClass.getDeclaredField(parts[2]);
            mapF.setAccessible(true);
            runF.setAccessible(true);
            pendF.setAccessible(true);
            synchronized (LOCK) {
                cachedWrapperClass = wrapperClass;
                cachedFieldSpec = fieldSpec;
                cachedMapField = mapF;
                cachedRunningField = runF;
                cachedPendingField = pendF;
            }
            return new Field[]{mapF, runF, pendF};
        } catch (Throwable ignored) {
            return null;
        }
    }
}
