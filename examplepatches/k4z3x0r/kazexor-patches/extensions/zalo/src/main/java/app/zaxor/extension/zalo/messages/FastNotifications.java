/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.messages;

import android.app.Activity;
import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Accelerates Zalo push and message notification delivery on Non-Root Android devices:
 * <ol>
 *   <li>Holds a rate-budgeted, non-reference-counted {@link PowerManager#PARTIAL_WAKE_LOCK} (8s max,
 *       capped at {@value #WAKE_BUDGET_MAX_PER_WINDOW} acquisitions per 60s sliding window) when
 *       {@code ZaloFirebaseMessagingService} receives an FCM push so Doze does not suspend the CPU
 *       before Zalo's async handler processes the payload and posts the notification.</li>
 *   <li>Clamps excessive main chat socket reconnect backoff delays to {@value #MAX_RECONNECT_DELAY_MS}ms
 *       while active internet connectivity exists (up to {@value #MAX_CONSECUTIVE_CLAMPS} consecutive
 *       clamps before yielding to native backoff during server outages).</li>
 *   <li>Optionally manages {@link FastPushKeepAliveService} (foreground {@code specialUse},
 *       {@code START_NOT_STICKY}) strictly from main-process foreground lifecycles and provides
 *       1-tap Doze / Messages notification channel helpers in Zaxor Settings.</li>
 * </ol>
 */
public final class FastNotifications {
    private FastNotifications() { }

    private static final String TAG = "FastNotifications";
    static final long FCM_WAKE_LOCK_TIMEOUT_MS = 8_000L;
    public static final int MAX_RECONNECT_DELAY_MS = 15_000;
    public static final int MAX_CONSECUTIVE_CLAMPS = 5;
    public static final int WAKE_BUDGET_MAX_PER_WINDOW = 6;
    public static final long WAKE_BUDGET_WINDOW_MS = 60_000L;
    private static final long RECONNECT_KICK_DEBOUNCE_MS = 3_000L;

    private static final Object WAKE_LOCK_MONITOR = new Object();
    private static volatile PowerManager.WakeLock fcmWakeLock;
    private static final long[] WAKE_TIMESTAMPS = new long[WAKE_BUDGET_MAX_PER_WINDOW];
    private static int wakeTimestampHead;
    private static int wakeTimestampCount;

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final AtomicBoolean LIFECYCLE_HOOKED = new AtomicBoolean(false);
    private static final AtomicBoolean RECONNECT_IN_FLIGHT = new AtomicBoolean(false);
    private static final AtomicInteger FCM_WAKE_COUNT = new AtomicInteger(0);
    private static final AtomicInteger CLAMPED_RECONNECT_COUNT = new AtomicInteger(0);
    private static final AtomicInteger CONSECUTIVE_CLAMPS = new AtomicInteger(0);
    private static final AtomicLong LAST_RECONNECT_KICK_MS = new AtomicLong(0L);

    private static volatile Boolean cachedEnabled;
    private static volatile Boolean cachedKeepAlivePref;

    private static volatile Field cachedSocketInstanceField;
    private static volatile Method cachedSocketReconnectMethod;
    private static volatile boolean socketReflectionResolved;

    private static final ExecutorService RECONNECT_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-fast-push");
        t.setDaemon(true);
        return t;
    });

    // Baked at patch time by FastNotificationsPatch.kt — never hardcoded obfuscated names.
    public static String bakedSocketClass() {
        return "";
    }

    public static String bakedSocketInstanceField() {
        return "";
    }

    public static String bakedSocketReconnectMethod() {
        return "";
    }

    public static boolean isEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        Boolean cached = cachedEnabled;
        if (cached != null) return cached;
        boolean value = ZaxorPrefs.rawBool(context, ZaxorPrefs.FAST_NOTIFICATIONS_ENABLED, false);
        cachedEnabled = value;
        return value;
    }

    /** Returns the raw persisted Keep-Alive child toggle preference (for Settings UI switch state). */
    public static boolean isKeepAlivePreferenceEnabled(Context context) {
        if (context == null) return false;
        Boolean cached = cachedKeepAlivePref;
        if (cached != null) return cached;
        boolean value = ZaxorPrefs.rawBool(context, ZaxorPrefs.FAST_NOTIFICATIONS_KEEP_ALIVE, false);
        cachedKeepAlivePref = value;
        return value;
    }

    /** Returns true only when BOTH master Fast Notifications and Keep-Alive child toggles are ON. */
    public static boolean isKeepAliveEnabled(Context context) {
        return isEnabled(context) && isKeepAlivePreferenceEnabled(context);
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        cachedEnabled = enabled;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.FAST_NOTIFICATIONS_ENABLED, enabled).apply();
        if (!enabled) {
            releaseWakeLockIfHeld();
            resetReconnectClampStreak();
        }
        syncKeepAliveService(context, isKeepAliveEnabled(context));
    }

    public static void setKeepAliveEnabled(Context context, boolean keepAlive) {
        if (context == null) return;
        cachedKeepAlivePref = keepAlive;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.FAST_NOTIFICATIONS_KEEP_ALIVE, keepAlive).apply();
        syncKeepAliveService(context, isEnabled(context) && keepAlive);
    }

    public static void invalidateCache() {
        cachedEnabled = null;
        cachedKeepAlivePref = null;
    }

    /**
     * Called by {@link ZaxorPrefs#setMasterPaused(Context, boolean)} so enabling Master Pause
     * immediately tears down any active Keep-Alive foreground service, releases any held FCM
     * wake lock, and resets reconnect clamping state instead of leaving background workers active.
     */
    public static void onMasterPauseChanged(Context context, boolean paused) {
        invalidateCache();
        if (paused) {
            releaseWakeLockIfHeld();
            resetReconnectClampStreak();
        }
        syncKeepAliveService(context, !paused && isKeepAliveEnabled(context));
    }

    /** Called by {@code SettingsReset} when restoring defaults. */
    public static void onSettingsReset(Context context) {
        invalidateCache();
        releaseWakeLockIfHeld();
        resetReconnectClampStreak();
        syncKeepAliveService(context, false);
    }

    /** Hooked in {@code MainApplication.attachBaseContext} — strictly restricted to main process. */
    public static void install(Context context) {
        if (context == null || !INSTALLED.compareAndSet(false, true)) return;
        try {
            if (!isMainProcess(context)) return;
            Context app = context.getApplicationContext();
            Application application = app instanceof Application
                ? (Application) app
                : (context instanceof Application ? (Application) context : null);
            if (application == null || !LIFECYCLE_HOOKED.compareAndSet(false, true)) return;
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) { }

                @Override
                public void onActivityStarted(Activity activity) { }

                @Override
                public void onActivityResumed(Activity activity) {
                    if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
                    // Strictly foreground-triggered in main process; never starts FGS from background.
                    syncKeepAliveService(activity.getApplicationContext(), isKeepAliveEnabled(activity));
                }

                @Override
                public void onActivityPaused(Activity activity) { }

                @Override
                public void onActivityStopped(Activity activity) { }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }

                @Override
                public void onActivityDestroyed(Activity activity) { }
            });
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.FAST_NOTIFICATIONS, TAG, "install failed", failure);
        }
    }

    /**
     * Hooked at entry of {@code ZaloFirebaseMessagingService.onMessageReceived(RemoteMessage)}.
     * Holds a short rate-budgeted partial wake lock so Android Doze does not suspend CPU threads
     * while Zalo's asynchronous FCM handler processes the push and dispatches the notification.
     */
    public static void onFcmMessageReceived(Context context) {
        try {
            Context app = context != null ? context.getApplicationContext() : ZaloEnv.appContext(Patch.FAST_NOTIFICATIONS);
            if (app == null || !isEnabled(app)) return;
            Hits.fastNotifications();
            resetReconnectClampStreak();
            if (tryConsumeWakeBudget(SystemClock.elapsedRealtime())) {
                acquireShortWakeLock(app);
                int count = FCM_WAKE_COUNT.incrementAndGet();
                if (count <= 5 || (count % 25) == 0) {
                    ZaxorLog.i(Patch.FAST_NOTIFICATIONS, TAG, "FCM wake lock acquired count=" + count);
                }
            }
            triggerImmediateSocketReconnect("fcm_push");
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.FAST_NOTIFICATIONS, TAG, "onFcmMessageReceived failed", failure);
        }
    }

    /**
     * Pure monotonic sliding-window WakeLock rate limiter (unit-tested directly).
     * Allows at most {@value #WAKE_BUDGET_MAX_PER_WINDOW} acquisitions per {@value #WAKE_BUDGET_WINDOW_MS}ms
     * so noisy groups or remote push floods cannot pin CPU awake at 100% duty cycle.
     */
    public static boolean tryConsumeWakeBudget(long nowMs) {
        synchronized (WAKE_LOCK_MONITOR) {
            while (wakeTimestampCount > 0) {
                long oldest = WAKE_TIMESTAMPS[wakeTimestampHead];
                if (nowMs < oldest || (nowMs - oldest) >= WAKE_BUDGET_WINDOW_MS) {
                    wakeTimestampHead = (wakeTimestampHead + 1) % WAKE_TIMESTAMPS.length;
                    wakeTimestampCount--;
                } else {
                    break;
                }
            }
            if (wakeTimestampCount >= WAKE_TIMESTAMPS.length) {
                return false;
            }
            int tail = (wakeTimestampHead + wakeTimestampCount) % WAKE_TIMESTAMPS.length;
            WAKE_TIMESTAMPS[tail] = nowMs;
            wakeTimestampCount++;
            return true;
        }
    }

    /** Resets sliding-window WakeLock budget state (for unit tests). */
    public static void resetWakeBudgetForTest() {
        synchronized (WAKE_LOCK_MONITOR) {
            wakeTimestampHead = 0;
            wakeTimestampCount = 0;
        }
    }

    private static void acquireShortWakeLock(Context app) {
        try {
            PowerManager.WakeLock lock = fcmWakeLock;
            if (lock == null) {
                synchronized (WAKE_LOCK_MONITOR) {
                    lock = fcmWakeLock;
                    if (lock == null) {
                        Object service = app.getSystemService(Context.POWER_SERVICE);
                        if (!(service instanceof PowerManager)) return;
                        PowerManager pm = (PowerManager) service;
                        String tag = app.getPackageName() + ":zaxor_fast_push";
                        lock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, tag);
                        lock.setReferenceCounted(false);
                        fcmWakeLock = lock;
                    }
                }
            }
            lock.acquire(FCM_WAKE_LOCK_TIMEOUT_MS);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.FAST_NOTIFICATIONS, TAG, "wake lock acquire failed", failure);
        }
    }

    private static void releaseWakeLockIfHeld() {
        try {
            PowerManager.WakeLock lock = fcmWakeLock;
            if (lock != null && lock.isHeld()) {
                lock.release();
            }
        } catch (Throwable ignored) { }
    }

    /**
     * Hooked at entry of Zalo's main chat {@code SocketConnection.scheduleReconnect(Context, int)}.
     * Uses passed {@code Context} directly (zero reflection on hot path), skips clamping when
     * offline or after {@value #MAX_CONSECUTIVE_CLAMPS} consecutive clamped attempts so outages
     * naturally yield to exponential backoff.
     */
    public static int clampReconnectDelayMs(Context context, int delayMs) {
        try {
            if (!isEnabled(context) || delayMs <= MAX_RECONNECT_DELAY_MS) {
                if (delayMs > 0 && delayMs <= MAX_RECONNECT_DELAY_MS) {
                    CONSECUTIVE_CLAMPS.set(0);
                }
                return delayMs;
            }
            if (!hasActiveInternet(context)) {
                return delayMs;
            }
            int streak = CONSECUTIVE_CLAMPS.get();
            int clamped = clampReconnectDelay(delayMs, true, MAX_RECONNECT_DELAY_MS, streak, MAX_CONSECUTIVE_CLAMPS);
            if (clamped != delayMs) {
                Hits.fastNotifications();
                CONSECUTIVE_CLAMPS.incrementAndGet();
                int count = CLAMPED_RECONNECT_COUNT.incrementAndGet();
                if (count <= 5 || (count % 20) == 0) {
                    ZaxorLog.i(Patch.FAST_NOTIFICATIONS, TAG,
                        "clamped socket reconnect " + delayMs + "ms -> " + clamped + "ms (count=" + count + ")");
                }
            }
            return clamped;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.FAST_NOTIFICATIONS, TAG, "clampReconnectDelayMs failed", failure);
            return delayMs;
        }
    }

    /** Pure deterministic clamp helper (unit-tested directly). */
    public static int clampReconnectDelay(int delayMs, boolean enabled, int maxDelayMs,
            int consecutiveClamps, int maxConsecutiveClamps) {
        if (!enabled || delayMs <= 0 || maxDelayMs <= 0) return delayMs;
        if (maxConsecutiveClamps > 0 && consecutiveClamps >= maxConsecutiveClamps) return delayMs;
        return Math.min(delayMs, maxDelayMs);
    }

    public static void resetReconnectClampStreak() {
        CONSECUTIVE_CLAMPS.set(0);
    }

    private static boolean hasActiveInternet(Context context) {
        if (context == null) return false;
        try {
            Object service = context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (!(service instanceof ConnectivityManager)) return true;
            ConnectivityManager cm = (ConnectivityManager) service;
            Network active = cm.getActiveNetwork();
            if (active == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(active);
            return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Throwable ignored) {
            return true;
        }
    }

    /**
     * Triggers Zalo's own idempotent main-socket reconnect check ONLY if the socket singleton has
     * ALREADY been constructed by Zalo's startup sequence and the user is logged in. Never forces
     * premature singleton construction during cold process boot, and coalesces in-flight runs.
     */
    public static void triggerImmediateSocketReconnect(String reason) {
        long now = SystemClock.elapsedRealtime();
        long prev = LAST_RECONNECT_KICK_MS.get();
        if (prev != 0L && now >= prev && (now - prev) < RECONNECT_KICK_DEBOUNCE_MS) {
            return;
        }
        if (!RECONNECT_IN_FLIGHT.compareAndSet(false, true)) {
            return;
        }
        LAST_RECONNECT_KICK_MS.set(now);
        try {
            RECONNECT_EXECUTOR.execute(() -> {
                try {
                    if (!isEnabled(ZaloEnv.appContext(Patch.FAST_NOTIFICATIONS))
                            || ZaloEnv.currentAccount(Patch.FAST_NOTIFICATIONS) == null) return;
                    resolveSocketReflection();
                    Field instanceField = cachedSocketInstanceField;
                    Method checkReconnect = cachedSocketReconnectMethod;
                    if (instanceField == null || checkReconnect == null) return;
                    Object socket = instanceField.get(null);
                    if (socket != null) {
                        checkReconnect.invoke(socket);
                    }
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.FAST_NOTIFICATIONS, TAG,
                        "socket kick failed (" + reason + ")", failure);
                } finally {
                    RECONNECT_IN_FLIGHT.set(false);
                }
            });
        } catch (Throwable rejected) {
            RECONNECT_IN_FLIGHT.set(false);
        }
    }

    private static void resolveSocketReflection() {
        if (socketReflectionResolved) return;
        synchronized (FastNotifications.class) {
            if (socketReflectionResolved) return;
            try {
                String clsName = bakedSocketClass();
                String fieldName = bakedSocketInstanceField();
                String reconnectName = bakedSocketReconnectMethod();
                if (clsName != null && !clsName.isEmpty()
                        && fieldName != null && !fieldName.isEmpty()
                        && reconnectName != null && !reconnectName.isEmpty()) {
                    Class<?> cls = Class.forName(clsName);
                    Field field = cls.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    Method reconnect = cls.getDeclaredMethod(reconnectName);
                    reconnect.setAccessible(true);
                    cachedSocketInstanceField = field;
                    cachedSocketReconnectMethod = reconnect;
                }
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.FAST_NOTIFICATIONS, TAG, "socket reflection init failed", failure);
            } finally {
                socketReflectionResolved = true;
            }
        }
    }

    /**
     * Synchronizes {@link FastPushKeepAliveService} using its explicit atomic state machine.
     * Must only be called with {@code shouldRun=true} from a foreground main-process context.
     */
    public static void syncKeepAliveService(Context context, boolean shouldRun) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        try {
            Intent intent = new Intent(app, FastPushKeepAliveService.class);
            if (shouldRun) {
                if (bakedSocketClass().isEmpty()) return;
                if (app.getPackageManager().resolveService(intent, 0) == null) return;
                if (!FastPushKeepAliveService.tryBeginStart()) return;
                Hits.fastNotifications();
                try {
                    if (Build.VERSION.SDK_INT >= 26) {
                        app.startForegroundService(intent);
                    } else {
                        app.startService(intent);
                    }
                } catch (Throwable startFailure) {
                    FastPushKeepAliveService.markStopped();
                    throw startFailure;
                }
            } else {
                int state = FastPushKeepAliveService.currentState();
                // If STATE_STARTING, let onStartCommand() call startForeground() first then self-stop
                // cleanly so Android never throws ForegroundServiceDidNotStartInTimeException.
                if (state == FastPushKeepAliveService.STATE_RUNNING) {
                    app.stopService(intent);
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.FAST_NOTIFICATIONS, TAG,
                "syncKeepAliveService(" + shouldRun + ") failed", failure);
        }
    }

    /** Returns true when Android Doze battery optimizations are already disabled for Zalo. */
    public static boolean isIgnoringBatteryOptimizations(Context context) {
        if (context == null) return false;
        try {
            Object service = context.getSystemService(Context.POWER_SERVICE);
            if (!(service instanceof PowerManager)) return false;
            return ((PowerManager) service).isIgnoringBatteryOptimizations(context.getPackageName());
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Opens Android's 1-tap Doze exemption dialog (preferring system Settings component). */
    public static boolean openBatteryOptimizationSettings(Context context) {
        if (context == null) return false;
        String pkg = context.getPackageName();
        boolean needsNewTask = !(context instanceof Activity);
        if (!isIgnoringBatteryOptimizations(context)) {
            Intent direct = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            direct.setData(Uri.parse("package:" + pkg));
            if (needsNewTask) direct.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (tryStartSystemActivity(context, direct)) return true;
        }
        Intent list = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
        if (needsNewTask) list.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (tryStartSystemActivity(context, list)) return true;

        Intent details = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        details.setData(Uri.parse("package:" + pkg));
        if (needsNewTask) details.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return tryStartSystemActivity(context, details);
    }

    /** Locates Zalo's live primary Messages notification channel ID on API 26+. */
    public static String findPrimaryMessageChannelId(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 26) return null;
        try {
            Object service = context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (!(service instanceof NotificationManager)) return null;
            List<NotificationChannel> channels = ((NotificationManager) service).getNotificationChannels();
            if (channels == null) return null;
            String fallback = null;
            for (NotificationChannel ch : channels) {
                if (ch == null || ch.getId() == null) continue;
                String id = ch.getId();
                if (id.startsWith("zalo_010_chat_channel")) return id;
                if (fallback == null && id.startsWith("zalo_01")) fallback = id;
            }
            return fallback;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Returns the current importance (0..4) of Zalo's primary Messages channel, or -1 if unknown. */
    public static int getPrimaryMessageChannelImportance(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 26) return -1;
        try {
            String channelId = findPrimaryMessageChannelId(context);
            if (channelId == null) return -1;
            Object service = context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (!(service instanceof NotificationManager)) return -1;
            NotificationChannel ch = ((NotificationManager) service).getNotificationChannel(channelId);
            return ch != null ? ch.getImportance() : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /** Opens Android's settings screen for Zalo's Messages notification channel (or app notification settings). */
    public static boolean openMessageChannelSettings(Context context) {
        if (context == null) return false;
        String pkg = context.getPackageName();
        boolean needsNewTask = !(context instanceof Activity);
        if (Build.VERSION.SDK_INT >= 26) {
            String channelId = findPrimaryMessageChannelId(context);
            if (channelId != null) {
                Intent chIntent = new Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS);
                chIntent.putExtra(Settings.EXTRA_APP_PACKAGE, pkg);
                chIntent.putExtra(Settings.EXTRA_CHANNEL_ID, channelId);
                if (needsNewTask) chIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                if (tryStartSystemActivity(context, chIntent)) return true;
            }
            Intent appNotif = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            appNotif.putExtra(Settings.EXTRA_APP_PACKAGE, pkg);
            if (needsNewTask) appNotif.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (tryStartSystemActivity(context, appNotif)) return true;
        }
        Intent details = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        details.setData(Uri.parse("package:" + pkg));
        if (needsNewTask) details.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return tryStartSystemActivity(context, details);
    }

    public static int fcmWakeCount() {
        return FCM_WAKE_COUNT.get();
    }

    public static int clampedReconnectCount() {
        return CLAMPED_RECONNECT_COUNT.get();
    }

    public static String describeChannelImportance(int importance, boolean vietnamese) {
        if (importance >= NotificationManager.IMPORTANCE_HIGH) {
            return vietnamese ? "Cao (Bung nổi Heads-Up)" : "High (Instant Heads-Up)";
        }
        if (importance == NotificationManager.IMPORTANCE_DEFAULT) {
            return vietnamese ? "Mặc định (Chưa bung nổi — chạm để bật Cao)" : "Default (No Heads-Up — tap to raise)";
        }
        if (importance == NotificationManager.IMPORTANCE_LOW || importance == NotificationManager.IMPORTANCE_MIN) {
            return vietnamese ? "Thấp/Im lặng (Dễ lỡ tin — chạm để sửa)" : "Low/Silent (May miss messages — tap to fix)";
        }
        if (importance == NotificationManager.IMPORTANCE_NONE) {
            return vietnamese ? "Đang tắt! Chạm để bật lại" : "Disabled! Tap to enable";
        }
        return vietnamese ? "Chạm để kiểm tra kênh Tin nhắn" : "Tap to inspect Messages channel";
    }

    private static boolean isMainProcess(Context context) {
        String pkg = context.getPackageName();
        String proc = currentProcessName();
        if (proc == null || proc.isEmpty()) return true;
        return pkg.equals(proc);
    }

    private static String currentProcessName() {
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                Method m = Application.class.getMethod("getProcessName");
                Object res = m.invoke(null);
                if (res instanceof String && !((String) res).isEmpty()) {
                    return (String) res;
                }
            } catch (Throwable ignored) { }
        }
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/self/cmdline"))) {
            String line = reader.readLine();
            if (line != null) {
                int nul = line.indexOf('\0');
                return (nul >= 0 ? line.substring(0, nul) : line).trim();
            }
        } catch (IOException ignored) { }
        return null;
    }

    private static boolean tryStartSystemActivity(Context context, Intent intent) {
        try {
            PackageManager pm = context.getPackageManager();
            if (pm != null && pm.resolveActivity(intent, PackageManager.MATCH_SYSTEM_ONLY) == null
                    && pm.resolveActivity(intent, 0) == null) {
                return false;
            }
            context.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException | SecurityException | IllegalStateException ignored) {
            return false;
        }
    }
}
