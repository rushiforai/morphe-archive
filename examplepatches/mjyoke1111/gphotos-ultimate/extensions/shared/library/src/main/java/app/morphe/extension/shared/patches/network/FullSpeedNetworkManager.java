package app.morphe.extension.shared.patches.network;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;

import java.util.Calendar;
import java.util.concurrent.atomic.AtomicBoolean;

import app.morphe.extension.shared.Logger;

/**
 * Coordinates the Full-Speed Background Network Engine for Google Photos.
 *
 * <p>When enabled, keeps Google Photos at foreground-service priority with optional
 * high-performance Wi-Fi and partial wake locks so uploads and downloads maintain full
 * network throughput even when Photos is unfocused or the screen is off. Optionally
 * constrained to a user-configured time window (including overnight wrap-around windows)
 * and Wi-Fi / charging safety guards.
 *
 * <p>Stock-first contract: disabled by default ({@code false}). While disabled, {@link #init}
 * performs no background work, holds zero locks, and starts no service or alarm.
 */
public final class FullSpeedNetworkManager {

    /** Rewritten to `true` at patch time when the matching patch is applied. */
    public static boolean isPatchIncluded() { return false; }

    private static final String PREFS_NAME = "morphe_settings";
    public static final String PREF_KEY_ENABLED = "morphe_full_speed_enabled";
    public static final String PREF_KEY_SCHEDULE_ENABLED = "morphe_full_speed_schedule_enabled";
    public static final String PREF_KEY_START_MINUTES = "morphe_full_speed_start_minutes";
    public static final String PREF_KEY_END_MINUTES = "morphe_full_speed_end_minutes";
    public static final String PREF_KEY_WIFI_ONLY = "morphe_full_speed_wifi_only";
    public static final String PREF_KEY_CHARGING_ONLY = "morphe_full_speed_charging_only";
    public static final String PREF_KEY_KEEP_AWAKE = "morphe_full_speed_keep_awake";
    public static final String PREF_KEY_TIMED_UNTIL_MS = "morphe_full_speed_timed_until_ms";

    private static final int ALARM_REQUEST_CODE = 49103;
    private static final int TIMED_ALARM_REQUEST_CODE = 49104;
    public static final String ACTION_SCHEDULE_TICK = "app.morphe.extension.FULL_SPEED_SCHEDULE_TICK";
    public static final String ACTION_TIMED_EXPIRE = "app.morphe.extension.FULL_SPEED_TIMED_EXPIRE";
    public static final String ACTION_STOP_NOW = "app.morphe.extension.FULL_SPEED_STOP_NOW";
    private static final long COLD_START_DEFER_MS = 2_500L;

    private static final AtomicBoolean sInitScheduled = new AtomicBoolean(false);
    private static volatile boolean sServiceRunning = false;
    private static volatile boolean sThermalPaused = false;
    private static volatile long sSessionTxBytes = 0L;
    private static volatile long sSessionRxBytes = 0L;
    private static volatile long sCurrentTxBps = 0L;
    private static volatile long sCurrentRxBps = 0L;
    private static volatile long sPeakTxBps = 0L;
    private static volatile long sPeakRxBps = 0L;
    private static volatile long sSessionStartMs = 0L;

    private FullSpeedNetworkManager() {
    }

    private static SharedPreferences prefs(Context context) {
        Context appCtx = context.getApplicationContext();
        return (appCtx != null ? appCtx : context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context context) {
        if (context == null) return false;
        SharedPreferences p = prefs(context);
        if (!p.getBoolean(PREF_KEY_ENABLED, false)) return false;
        long timedUntilMs = p.getLong(PREF_KEY_TIMED_UNTIL_MS, 0L);
        if (timedUntilMs > 0L && !FullSpeedSchedule.isTimedBoostActive(System.currentTimeMillis(), timedUntilMs)) {
            return false;
        }
        return true;
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        SharedPreferences.Editor editor = prefs(context).edit().putBoolean(PREF_KEY_ENABLED, enabled);
        if (!enabled) {
            editor.putLong(PREF_KEY_TIMED_UNTIL_MS, 0L);
        } else {
            long existingTimed = getTimedBoostUntilMs(context);
            if (existingTimed > 0L
                    && !FullSpeedSchedule.isTimedBoostActive(System.currentTimeMillis(), existingTimed)) {
                editor.putLong(PREF_KEY_TIMED_UNTIL_MS, 0L);
            }
        }
        editor.apply();
        syncState(context);
    }

    public static boolean isScheduleEnabled(Context context) {
        if (context == null) return false;
        return prefs(context).getBoolean(PREF_KEY_SCHEDULE_ENABLED, false);
    }

    public static void setScheduleEnabled(Context context, boolean enabled) {
        if (context == null) return;
        SharedPreferences.Editor editor = prefs(context).edit().putBoolean(PREF_KEY_SCHEDULE_ENABLED, enabled);
        if (enabled) {
            editor.putLong(PREF_KEY_TIMED_UNTIL_MS, 0L);
        }
        editor.apply();
        syncState(context);
    }

    public static long getTimedBoostUntilMs(Context context) {
        if (context == null) return 0L;
        return prefs(context).getLong(PREF_KEY_TIMED_UNTIL_MS, 0L);
    }

    public static void clearTimedBoost(Context context) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        prefs(appCtx).edit().putLong(PREF_KEY_TIMED_UNTIL_MS, 0L).apply();
        cancelTimedBoostAlarm(appCtx);
    }

    /**
     * Starts an immediate timed Full-Speed boost session for {@code durationMinutes}, disabling
     * any schedule window restriction and arming an {@link AlarmManager} auto-shutoff wake-up.
     */
    public static void startTimedBoost(Context context, int durationMinutes) {
        if (context == null || durationMinutes <= 0) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        long now = System.currentTimeMillis();
        long timedUntilMs = now + (durationMinutes * 60_000L);
        prefs(appCtx).edit()
                .putBoolean(PREF_KEY_ENABLED, true)
                .putBoolean(PREF_KEY_SCHEDULE_ENABLED, false)
                .putLong(PREF_KEY_TIMED_UNTIL_MS, timedUntilMs)
                .apply();
        syncState(appCtx);
    }

    public static int getStartMinutes(Context context) {
        if (context == null) return FullSpeedSchedule.DEFAULT_START_MINUTES;
        return FullSpeedSchedule.normalizeMinutes(
                prefs(context).getInt(PREF_KEY_START_MINUTES, FullSpeedSchedule.DEFAULT_START_MINUTES));
    }

    public static int getEndMinutes(Context context) {
        if (context == null) return FullSpeedSchedule.DEFAULT_END_MINUTES;
        return FullSpeedSchedule.normalizeMinutes(
                prefs(context).getInt(PREF_KEY_END_MINUTES, FullSpeedSchedule.DEFAULT_END_MINUTES));
    }

    public static void setScheduleWindow(Context context, int startMinutes, int endMinutes) {
        if (context == null) return;
        prefs(context).edit()
                .putInt(PREF_KEY_START_MINUTES, FullSpeedSchedule.normalizeMinutes(startMinutes))
                .putInt(PREF_KEY_END_MINUTES, FullSpeedSchedule.normalizeMinutes(endMinutes))
                .apply();
        syncState(context);
    }

    public static boolean isWifiOnly(Context context) {
        if (context == null) return true;
        return prefs(context).getBoolean(PREF_KEY_WIFI_ONLY, true);
    }

    public static void setWifiOnly(Context context, boolean wifiOnly) {
        if (context == null) return;
        prefs(context).edit().putBoolean(PREF_KEY_WIFI_ONLY, wifiOnly).apply();
        syncState(context);
    }

    public static boolean isChargingOnly(Context context) {
        if (context == null) return false;
        return prefs(context).getBoolean(PREF_KEY_CHARGING_ONLY, false);
    }

    public static void setChargingOnly(Context context, boolean chargingOnly) {
        if (context == null) return;
        prefs(context).edit().putBoolean(PREF_KEY_CHARGING_ONLY, chargingOnly).apply();
        syncState(context);
    }

    public static boolean isKeepAwakeEnabled(Context context) {
        if (context == null) return true;
        return prefs(context).getBoolean(PREF_KEY_KEEP_AWAKE, true);
    }

    public static void setKeepAwakeEnabled(Context context, boolean keepAwake) {
        if (context == null) return;
        prefs(context).edit().putBoolean(PREF_KEY_KEEP_AWAKE, keepAwake).apply();
        syncState(context);
    }

    /**
     * Atomically persists all Full-Speed settings in a single edit and reconciles service state once.
     */
    public static void applyConfig(Context context,
                                   boolean enabled,
                                   boolean scheduleEnabled,
                                   int startMinutes,
                                   int endMinutes,
                                   boolean wifiOnly,
                                   boolean chargingOnly,
                                   boolean keepAwake) {
        if (context == null) return;
        long existingTimed = getTimedBoostUntilMs(context);
        boolean keepTimed = enabled
                && !scheduleEnabled
                && FullSpeedSchedule.isTimedBoostActive(System.currentTimeMillis(), existingTimed);
        SharedPreferences.Editor editor = prefs(context).edit()
                .putInt(PREF_KEY_START_MINUTES, FullSpeedSchedule.normalizeMinutes(startMinutes))
                .putInt(PREF_KEY_END_MINUTES, FullSpeedSchedule.normalizeMinutes(endMinutes))
                .putBoolean(PREF_KEY_SCHEDULE_ENABLED, scheduleEnabled)
                .putBoolean(PREF_KEY_WIFI_ONLY, wifiOnly)
                .putBoolean(PREF_KEY_CHARGING_ONLY, chargingOnly)
                .putBoolean(PREF_KEY_KEEP_AWAKE, keepAwake)
                .putBoolean(PREF_KEY_ENABLED, enabled);
        if (!keepTimed) {
            editor.putLong(PREF_KEY_TIMED_UNTIL_MS, 0L);
        }
        editor.apply();
        syncState(context);
    }

    public static int getCurrentMinutesOfDay() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
    }

    @SuppressWarnings("deprecation")
    public static boolean isOnWifi(Context context) {
        if (context == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network active = cm.getActiveNetwork();
                if (active == null) return false;
                NetworkCapabilities caps = cm.getNetworkCapabilities(active);
                if (caps == null) return false;
                return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                        || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
            } else {
                NetworkInfo info = cm.getActiveNetworkInfo();
                return info != null && info.isConnected()
                        && (info.getType() == ConnectivityManager.TYPE_WIFI
                        || info.getType() == ConnectivityManager.TYPE_ETHERNET);
            }
        } catch (Throwable t) {
            Logger.printDebug(() -> "FullSpeedNetworkManager.isOnWifi failed: " + t.getMessage());
            return false;
        }
    }

    public static boolean isCharging(Context context) {
        if (context == null) return false;
        try {
            Intent intent = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (intent == null) return false;
            int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            int plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
            return status == BatteryManager.BATTERY_STATUS_CHARGING
                    || status == BatteryManager.BATTERY_STATUS_FULL
                    || plugged != 0;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isIgnoringBatteryOptimizations(Context context) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true;
        try {
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            return pm != null && pm.isIgnoringBatteryOptimizations(context.getPackageName());
        } catch (Throwable t) {
            return false;
        }
    }

    public static void openBatteryOptimizationSettings(Activity activity) {
        if (activity == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Intent intent = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                activity.startActivity(intent);
                return;
            }
        } catch (Throwable ignored) {}
        try {
            Intent fallback = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", activity.getPackageName(), null));
            activity.startActivity(fallback);
        } catch (Throwable t) {
            Logger.printException(() -> "Unable to open battery optimization settings", t);
        }
    }

    public static boolean shouldBoostNow(Context context) {
        if (context == null) return false;
        long timedUntilMs = getTimedBoostUntilMs(context);
        if (timedUntilMs > 0L
                && !FullSpeedSchedule.isTimedBoostActive(System.currentTimeMillis(), timedUntilMs)) {
            return false;
        }
        return FullSpeedSchedule.shouldBoostNow(
                isEnabled(context),
                isScheduleEnabled(context),
                getCurrentMinutesOfDay(),
                getStartMinutes(context),
                getEndMinutes(context),
                isWifiOnly(context),
                isOnWifi(context),
                isChargingOnly(context),
                isCharging(context)
        );
    }

    /**
     * Startup entry hook called from {@code Utils.setContext}. Zero overhead when OFF.
     *
     * <p>Defers reconciliation onto the main looper after {@code Application.onCreate()} settles
     * so Android's strict 5-second {@code startForegroundService()} timeout cannot expire while
     * cold-start initialization is still occupying the main thread.
     */
    public static void init(Context context) {
        if (context == null || !isPatchIncluded()) return;
        try {
            long timedUntilMs = getTimedBoostUntilMs(context);
            if (timedUntilMs > 0L
                    && !FullSpeedSchedule.isTimedBoostActive(System.currentTimeMillis(), timedUntilMs)) {
                Context appCtx = context.getApplicationContext() != null
                        ? context.getApplicationContext()
                        : context;
                prefs(appCtx).edit()
                        .putLong(PREF_KEY_TIMED_UNTIL_MS, 0L)
                        .putBoolean(PREF_KEY_ENABLED, false)
                        .apply();
                cancelTimedBoostAlarm(appCtx);
                cancelScheduleAlarm(appCtx);
                return;
            }
            if (!isEnabled(context)) {
                return;
            }
            if (!sInitScheduled.compareAndSet(false, true)) {
                return;
            }
            final Context appCtx = context.getApplicationContext() != null
                    ? context.getApplicationContext()
                    : context;
            final Handler main = new Handler(Looper.getMainLooper());
            main.post(() -> main.postDelayed(() -> {
                try {
                    syncState(appCtx);
                } catch (Throwable t) {
                    Logger.printDebug(() -> "FullSpeedNetworkManager deferred init skipped: " + t.getMessage());
                }
            }, COLD_START_DEFER_MS));
        } catch (Throwable t) {
            Logger.printDebug(() -> "FullSpeedNetworkManager.init skipped: " + t.getMessage());
        }
    }

    /**
     * Reconciles service and schedule alarm state against current settings and device guards.
     */
    public static void syncState(Context context) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        try {
            long timedUntilMs = getTimedBoostUntilMs(appCtx);
            if (timedUntilMs > 0L && System.currentTimeMillis() >= timedUntilMs) {
                prefs(appCtx).edit()
                        .putLong(PREF_KEY_TIMED_UNTIL_MS, 0L)
                        .putBoolean(PREF_KEY_ENABLED, false)
                        .apply();
                cancelScheduleAlarm(appCtx);
                cancelTimedBoostAlarm(appCtx);
                stopService(appCtx);
                Logger.printInfo(() -> "FullSpeedNetworkManager: timed boost expired, auto-disabled");
                return;
            }

            boolean enabled = isEnabled(appCtx);
            if (!enabled) {
                cancelScheduleAlarm(appCtx);
                cancelTimedBoostAlarm(appCtx);
                stopService(appCtx);
                return;
            }

            if (timedUntilMs > 0L) {
                cancelScheduleAlarm(appCtx);
                scheduleTimedBoostExpiryAlarm(appCtx, timedUntilMs);
            } else if (isScheduleEnabled(appCtx)) {
                cancelTimedBoostAlarm(appCtx);
                scheduleNextTransitionAlarm(appCtx);
            } else {
                cancelScheduleAlarm(appCtx);
                cancelTimedBoostAlarm(appCtx);
            }

            if (shouldBoostNow(appCtx)) {
                startService(appCtx);
            } else {
                stopService(appCtx);
            }
        } catch (Throwable t) {
            Logger.printException(() -> "FullSpeedNetworkManager.syncState error", t);
        }
    }

    private static void startService(Context appCtx) {
        if (sServiceRunning) {
            FullSpeedNetworkService.refreshIfRunning();
            return;
        }
        Intent intent = new Intent(appCtx, FullSpeedNetworkService.class);
        try {
            // Prefer startService() when process is in foreground (cold start / Settings toggle):
            // avoids arming Android's strict 5s startForegroundService() RemoteServiceException
            // timer during slow UI cold-start frames. The service immediately promotes itself
            // to FOREGROUND_SERVICE_TYPE_DATA_SYNC in onCreate() / onStartCommand().
            appCtx.startService(intent);
            return;
        } catch (IllegalStateException bgRestricted) {
            // Process is in background on Android 8+: fall through to startForegroundService().
        } catch (Throwable t) {
            Logger.printInfo(() -> "FullSpeedNetworkService start skipped: " + t.getMessage());
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                appCtx.startForegroundService(intent);
            } catch (Throwable t) {
                // Android 12+ may throw ForegroundServiceStartNotAllowedException if started from deep background.
                Logger.printInfo(() -> "FullSpeedNetworkService deferred until foreground: " + t.getMessage());
            }
        }
    }

    private static void stopService(Context appCtx) {
        if (!sServiceRunning) {
            return;
        }
        try {
            appCtx.stopService(new Intent(appCtx, FullSpeedNetworkService.class));
        } catch (Throwable ignored) {}
    }

    static void scheduleNextTransitionAlarm(Context appCtx) {
        try {
            int mins = FullSpeedSchedule.minutesUntilNextTransition(
                    getCurrentMinutesOfDay(),
                    getStartMinutes(appCtx),
                    getEndMinutes(appCtx)
            );
            if (mins <= 0) {
                cancelScheduleAlarm(appCtx);
                return;
            }
            AlarmManager am = (AlarmManager) appCtx.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            PendingIntent pi = buildAlarmPendingIntent(appCtx);
            long triggerAtMs = System.currentTimeMillis() + (mins * 60_000L);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
            } else {
                am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
            }
            Logger.printDebug(() -> "FullSpeedNetworkManager: next schedule transition in " + mins + "m");
        } catch (Throwable t) {
            Logger.printDebug(() -> "Could not schedule FullSpeed alarm: " + t.getMessage());
        }
    }

    private static void cancelScheduleAlarm(Context appCtx) {
        try {
            AlarmManager am = (AlarmManager) appCtx.getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                am.cancel(buildAlarmPendingIntent(appCtx));
            }
        } catch (Throwable ignored) {}
    }

    private static PendingIntent buildAlarmPendingIntent(Context appCtx) {
        Intent intent = new Intent(appCtx, FullSpeedScheduleReceiver.class);
        intent.setAction(ACTION_SCHEDULE_TICK);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getBroadcast(appCtx, ALARM_REQUEST_CODE, intent, flags);
    }

    private static void scheduleTimedBoostExpiryAlarm(Context appCtx, long triggerAtMs) {
        try {
            if (triggerAtMs <= System.currentTimeMillis()) {
                cancelTimedBoostAlarm(appCtx);
                return;
            }
            AlarmManager am = (AlarmManager) appCtx.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            PendingIntent pi = buildTimedAlarmPendingIntent(appCtx);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
            } else {
                am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
            }
            Logger.printDebug(() -> "FullSpeedNetworkManager: timed boost expiry alarm armed ("
                    + FullSpeedSchedule.remainingMinutes(System.currentTimeMillis(), triggerAtMs) + "m)");
        } catch (Throwable t) {
            Logger.printDebug(() -> "Could not schedule timed boost expiry alarm: " + t.getMessage());
        }
    }

    private static void cancelTimedBoostAlarm(Context appCtx) {
        try {
            AlarmManager am = (AlarmManager) appCtx.getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                am.cancel(buildTimedAlarmPendingIntent(appCtx));
            }
        } catch (Throwable ignored) {}
    }

    private static PendingIntent buildTimedAlarmPendingIntent(Context appCtx) {
        Intent intent = new Intent(appCtx, FullSpeedScheduleReceiver.class);
        intent.setAction(ACTION_TIMED_EXPIRE);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getBroadcast(appCtx, TIMED_ALARM_REQUEST_CODE, intent, flags);
    }

    static void updateRuntimeMetrics(boolean running, boolean thermalPaused,
                                     long sessionTx, long sessionRx,
                                     long txBps, long rxBps,
                                     long peakTxBps, long peakRxBps,
                                     long sessionStartMs) {
        sServiceRunning = running;
        sThermalPaused = thermalPaused;
        sSessionTxBytes = Math.max(0L, sessionTx);
        sSessionRxBytes = Math.max(0L, sessionRx);
        sCurrentTxBps = Math.max(0L, txBps);
        sCurrentRxBps = Math.max(0L, rxBps);
        sPeakTxBps = Math.max(0L, peakTxBps);
        sPeakRxBps = Math.max(0L, peakRxBps);
        sSessionStartMs = Math.max(0L, sessionStartMs);
    }

    public static boolean isServiceRunning() {
        return sServiceRunning;
    }

    public static boolean isThermalPaused() {
        return sThermalPaused;
    }

    public static long getSessionTxBytes() {
        return sSessionTxBytes;
    }

    public static long getSessionRxBytes() {
        return sSessionRxBytes;
    }

    public static long getCurrentTxBps() {
        return sCurrentTxBps;
    }

    public static long getCurrentRxBps() {
        return sCurrentRxBps;
    }

    public static long getPeakTxBps() {
        return sPeakTxBps;
    }

    public static long getPeakRxBps() {
        return sPeakRxBps;
    }

    public static long getSessionStartMs() {
        return sSessionStartMs;
    }

    public static String getChipLabel(Context context) {
        if (!isEnabled(context)) {
            return "Speed: Stock";
        }
        long timedUntilMs = getTimedBoostUntilMs(context);
        int remMins = FullSpeedSchedule.remainingMinutes(System.currentTimeMillis(), timedUntilMs);
        if (timedUntilMs > 0L && remMins == 0) {
            return "Speed: Stock";
        }
        if (remMins > 0) {
            if (sServiceRunning && sThermalPaused) {
                return "Speed: Thermal Pause";
            }
            return "Speed: Boost " + FullSpeedSchedule.formatDuration(remMins * 60_000L);
        }
        if (sServiceRunning) {
            return sThermalPaused ? "Speed: Thermal Pause" : "Speed: Full Active";
        }
        if (isScheduleEnabled(context)) {
            return "Speed: " + FullSpeedSchedule.formatWindow(getStartMinutes(context), getEndMinutes(context));
        }
        return "Speed: Standby";
    }

    public static String getScheduleSummary(Context context) {
        if (!isEnabled(context)) {
            return "Off — stock Android background throttling";
        }
        long timedUntilMs = getTimedBoostUntilMs(context);
        int remMins = FullSpeedSchedule.remainingMinutes(System.currentTimeMillis(), timedUntilMs);
        if (timedUntilMs > 0L && remMins == 0) {
            return "Off — timed boost completed";
        }
        StringBuilder sb = new StringBuilder();
        if (remMins > 0) {
            sb.append("Timed boost • ")
                    .append(FullSpeedSchedule.formatDuration(remMins * 60_000L))
                    .append(" left");
        } else if (isScheduleEnabled(context)) {
            sb.append("Window ").append(FullSpeedSchedule.formatWindow(getStartMinutes(context), getEndMinutes(context)));
        } else {
            sb.append("Always active");
        }
        if (isWifiOnly(context)) {
            sb.append(" • Wi-Fi only");
        }
        if (isChargingOnly(context)) {
            sb.append(" • Charging only");
        }
        if (sServiceRunning) {
            sb.append(sThermalPaused ? " • Thermal pause" : " • Boosting now");
        } else {
            sb.append(" • Standby");
        }
        return sb.toString();
    }

    public static String getStandbyReason(Context context) {
        if (!isEnabled(context)) {
            return "Disabled (stock Google Photos behavior)";
        }
        long timedUntilMs = getTimedBoostUntilMs(context);
        int remMins = FullSpeedSchedule.remainingMinutes(System.currentTimeMillis(), timedUntilMs);
        if (timedUntilMs > 0L && remMins == 0) {
            return "Timed boost finished (auto-disabled)";
        }
        if (sThermalPaused) {
            return "Temporarily paused for thermal protection";
        }
        if (sServiceRunning) {
            if (remMins > 0) {
                return "Timed boost active (" + FullSpeedSchedule.formatDuration(remMins * 60_000L)
                        + " left) — foreground priority + high-perf locks held";
            }
            return "Active — foreground priority + high-perf network locks held";
        }
        if (isWifiOnly(context) && !isOnWifi(context)) {
            return "Standby — waiting for Wi-Fi connection";
        }
        if (isChargingOnly(context) && !isCharging(context)) {
            return "Standby — waiting for device charger";
        }
        if (isScheduleEnabled(context)
                && !FullSpeedSchedule.isWithinWindow(getCurrentMinutesOfDay(), getStartMinutes(context), getEndMinutes(context))) {
            int mins = FullSpeedSchedule.minutesUntilNextTransition(
                    getCurrentMinutesOfDay(), getStartMinutes(context), getEndMinutes(context));
            return "Standby — next window starts in " + (mins / 60) + "h " + (mins % 60) + "m";
        }
        return "Ready — activates automatically";
    }
}
