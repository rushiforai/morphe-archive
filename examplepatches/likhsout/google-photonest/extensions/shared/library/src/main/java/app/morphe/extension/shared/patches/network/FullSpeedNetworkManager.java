package app.morphe.extension.shared.patches.network;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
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
import app.morphe.extension.shared.patches.storage.LocalLibraryIndex;

/**
 * Coordinates the Full-Speed Background Network Engine for Google Photos.
 * Disabled by default ({@code false}); while OFF, zero locks or alarms are held.
 */
public final class FullSpeedNetworkManager {

    /** Rewritten to `true` at patch time when the matching patch is applied. */
    public static boolean isPatchIncluded() { return false; }

    public static final String PREF_KEY_ENABLED = "morphe_full_speed_enabled";
    public static final String PREF_KEY_SCHEDULE_ENABLED = "morphe_full_speed_schedule_enabled";
    public static final String PREF_KEY_START_MINUTES = "morphe_full_speed_start_minutes";
    public static final String PREF_KEY_END_MINUTES = "morphe_full_speed_end_minutes";
    public static final String PREF_KEY_WIFI_ONLY = "morphe_full_speed_wifi_only";
    public static final String PREF_KEY_CHARGING_ONLY = "morphe_full_speed_charging_only";
    public static final String PREF_KEY_KEEP_AWAKE = "morphe_full_speed_keep_awake";
    public static final String PREF_KEY_TIMED_UNTIL_MS = "morphe_full_speed_timed_until_ms";
    public static final String PREF_KEY_TIMED_DURATION_MINUTES = "morphe_full_speed_timed_duration_minutes";

    public static final String ACTION_SCHEDULE_TICK = "app.morphe.extension.FULL_SPEED_SCHEDULE_TICK";
    public static final String ACTION_TIMED_EXPIRE = "app.morphe.extension.FULL_SPEED_TIMED_EXPIRE";
    public static final String ACTION_STOP_NOW = "app.morphe.extension.FULL_SPEED_STOP_NOW";

    private static final int ALARM_REQUEST_CODE = 49103;
    private static final int TIMED_ALARM_REQUEST_CODE = 49104;
    private static final long COLD_START_DEFER_MS = 2_500L;

    private static final AtomicBoolean sInitScheduled = new AtomicBoolean(false);
    private static volatile boolean sServiceRunning, sThermalPaused;
    private static volatile long sSessionTxBytes, sSessionRxBytes, sCurrentTxBps, sCurrentRxBps, sPeakTxBps, sPeakRxBps, sSessionStartMs;

    private FullSpeedNetworkManager() {}

    private static Context app(Context c) {
        Context a = c != null ? c.getApplicationContext() : null;
        return a != null ? a : c;
    }

    public static boolean isEnabled(Context context) {
        if (context == null) return false;
        SharedPreferences p = LocalLibraryIndex.morphePrefs(context);
        if (!p.getBoolean(PREF_KEY_ENABLED, false)) return false;
        long timedUntilMs = p.getLong(PREF_KEY_TIMED_UNTIL_MS, 0L);
        return !(timedUntilMs > 0L && !FullSpeedSchedule.isTimedBoostActive(System.currentTimeMillis(), timedUntilMs));
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        SharedPreferences.Editor ed = LocalLibraryIndex.morphePrefs(context).edit().putBoolean(PREF_KEY_ENABLED, enabled);
        if (!enabled || (getTimedBoostUntilMs(context) > 0L
                && !FullSpeedSchedule.isTimedBoostActive(System.currentTimeMillis(), getTimedBoostUntilMs(context)))) {
            ed.putLong(PREF_KEY_TIMED_UNTIL_MS, 0L);
        }
        ed.apply();
        syncState(context);
    }

    public static boolean isScheduleEnabled(Context context) {
        return context != null && LocalLibraryIndex.morphePrefs(context).getBoolean(PREF_KEY_SCHEDULE_ENABLED, false);
    }

    public static void setScheduleEnabled(Context context, boolean enabled) {
        if (context == null) return;
        SharedPreferences.Editor ed = LocalLibraryIndex.morphePrefs(context).edit().putBoolean(PREF_KEY_SCHEDULE_ENABLED, enabled);
        if (enabled) ed.putLong(PREF_KEY_TIMED_UNTIL_MS, 0L);
        ed.apply();
        syncState(context);
    }

    public static long getTimedBoostUntilMs(Context context) {
        return context == null ? 0L : LocalLibraryIndex.morphePrefs(context).getLong(PREF_KEY_TIMED_UNTIL_MS, 0L);
    }

    /** Length in minutes of the timed boost that was last started (0 when none), so the UI can mark the chosen chip. */
    public static int getTimedBoostDurationMinutes(Context context) {
        return context == null ? 0 : LocalLibraryIndex.morphePrefs(context).getInt(PREF_KEY_TIMED_DURATION_MINUTES, 0);
    }

    public static void clearTimedBoost(Context context) {
        if (context == null) return;
        Context appCtx = app(context);
        LocalLibraryIndex.morphePrefs(appCtx).edit().putLong(PREF_KEY_TIMED_UNTIL_MS, 0L)
                .putInt(PREF_KEY_TIMED_DURATION_MINUTES, 0).apply();
        cancelAlarm(appCtx, ACTION_TIMED_EXPIRE, TIMED_ALARM_REQUEST_CODE);
    }

    public static void startTimedBoost(Context context, int durationMinutes) {
        if (context == null || durationMinutes <= 0) return;
        Context appCtx = app(context);
        LocalLibraryIndex.morphePrefs(appCtx).edit()
                .putBoolean(PREF_KEY_ENABLED, true)
                .putBoolean(PREF_KEY_SCHEDULE_ENABLED, false)
                .putLong(PREF_KEY_TIMED_UNTIL_MS, System.currentTimeMillis() + (durationMinutes * 60_000L))
                .putInt(PREF_KEY_TIMED_DURATION_MINUTES, durationMinutes)
                .apply();
        syncState(appCtx);
    }

    public static int getStartMinutes(Context context) {
        return context == null ? FullSpeedSchedule.DEFAULT_START_MINUTES : FullSpeedSchedule.normalizeMinutes(
                LocalLibraryIndex.morphePrefs(context).getInt(PREF_KEY_START_MINUTES, FullSpeedSchedule.DEFAULT_START_MINUTES));
    }

    public static int getEndMinutes(Context context) {
        return context == null ? FullSpeedSchedule.DEFAULT_END_MINUTES : FullSpeedSchedule.normalizeMinutes(
                LocalLibraryIndex.morphePrefs(context).getInt(PREF_KEY_END_MINUTES, FullSpeedSchedule.DEFAULT_END_MINUTES));
    }

    public static void setScheduleWindow(Context context, int startMinutes, int endMinutes) {
        if (context == null) return;
        LocalLibraryIndex.morphePrefs(context).edit()
                .putInt(PREF_KEY_START_MINUTES, FullSpeedSchedule.normalizeMinutes(startMinutes))
                .putInt(PREF_KEY_END_MINUTES, FullSpeedSchedule.normalizeMinutes(endMinutes))
                .apply();
        syncState(context);
    }

    public static boolean isWifiOnly(Context context) {
        return context == null || LocalLibraryIndex.morphePrefs(context).getBoolean(PREF_KEY_WIFI_ONLY, true);
    }

    public static void setWifiOnly(Context context, boolean wifiOnly) { putBoolAndSync(context, PREF_KEY_WIFI_ONLY, wifiOnly); }

    public static boolean isChargingOnly(Context context) {
        return context != null && LocalLibraryIndex.morphePrefs(context).getBoolean(PREF_KEY_CHARGING_ONLY, false);
    }

    public static void setChargingOnly(Context context, boolean chargingOnly) { putBoolAndSync(context, PREF_KEY_CHARGING_ONLY, chargingOnly); }

    public static boolean isKeepAwakeEnabled(Context context) {
        return context == null || LocalLibraryIndex.morphePrefs(context).getBoolean(PREF_KEY_KEEP_AWAKE, true);
    }

    public static void setKeepAwakeEnabled(Context context, boolean keepAwake) { putBoolAndSync(context, PREF_KEY_KEEP_AWAKE, keepAwake); }

    private static void putBoolAndSync(Context context, String key, boolean val) {
        if (context == null) return;
        LocalLibraryIndex.morphePrefs(context).edit().putBoolean(key, val).apply();
        syncState(context);
    }

    public static void applyConfig(Context context, boolean enabled, boolean scheduleEnabled,
                                   int startMinutes, int endMinutes, boolean wifiOnly,
                                   boolean chargingOnly, boolean keepAwake) {
        if (context == null) return;
        boolean keepTimed = enabled && !scheduleEnabled
                && FullSpeedSchedule.isTimedBoostActive(System.currentTimeMillis(), getTimedBoostUntilMs(context));
        SharedPreferences.Editor ed = LocalLibraryIndex.morphePrefs(context).edit()
                .putInt(PREF_KEY_START_MINUTES, FullSpeedSchedule.normalizeMinutes(startMinutes))
                .putInt(PREF_KEY_END_MINUTES, FullSpeedSchedule.normalizeMinutes(endMinutes))
                .putBoolean(PREF_KEY_SCHEDULE_ENABLED, scheduleEnabled)
                .putBoolean(PREF_KEY_WIFI_ONLY, wifiOnly)
                .putBoolean(PREF_KEY_CHARGING_ONLY, chargingOnly)
                .putBoolean(PREF_KEY_KEEP_AWAKE, keepAwake)
                .putBoolean(PREF_KEY_ENABLED, enabled);
        if (!keepTimed) ed.putLong(PREF_KEY_TIMED_UNTIL_MS, 0L);
        ed.apply();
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
                NetworkCapabilities caps = cm.getActiveNetwork() != null ? cm.getNetworkCapabilities(cm.getActiveNetwork()) : null;
                return caps != null && (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                        || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
            }
            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.isConnected()
                    && (info.getType() == ConnectivityManager.TYPE_WIFI || info.getType() == ConnectivityManager.TYPE_ETHERNET);
        } catch (Throwable t) {
            Logger.printDebug(() -> "FullSpeedNetworkManager.isOnWifi failed: " + t.getMessage());
            return false;
        }
    }

    public static boolean isCharging(Context context) {
        if (context == null) return false;
        try {
            Intent i = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (i == null) return false;
            int status = i.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            return status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                    || i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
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
                activity.startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
                return;
            }
        } catch (Throwable ignored) {}
        try {
            activity.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", activity.getPackageName(), null)));
        } catch (Throwable t) {
            Logger.printException(() -> "Unable to open battery optimization settings", t);
        }
    }

    public static boolean shouldBoostNow(Context context) {
        if (context == null) return false;
        long timedUntilMs = getTimedBoostUntilMs(context);
        if (timedUntilMs > 0L && !FullSpeedSchedule.isTimedBoostActive(System.currentTimeMillis(), timedUntilMs)) {
            return false;
        }
        return FullSpeedSchedule.shouldBoostNow(
                isEnabled(context), isScheduleEnabled(context), getCurrentMinutesOfDay(),
                getStartMinutes(context), getEndMinutes(context),
                isWifiOnly(context), isOnWifi(context), isChargingOnly(context), isCharging(context));
    }

    public static void init(Context context) {
        if (context == null || !isPatchIncluded()) return;
        try {
            long timedUntilMs = getTimedBoostUntilMs(context);
            if (timedUntilMs > 0L && !FullSpeedSchedule.isTimedBoostActive(System.currentTimeMillis(), timedUntilMs)) {
                Context appCtx = app(context);
                LocalLibraryIndex.morphePrefs(appCtx).edit().putLong(PREF_KEY_TIMED_UNTIL_MS, 0L)
                        .putBoolean(PREF_KEY_ENABLED, false).apply();
                cancelAlarm(appCtx, ACTION_TIMED_EXPIRE, TIMED_ALARM_REQUEST_CODE);
                cancelAlarm(appCtx, ACTION_SCHEDULE_TICK, ALARM_REQUEST_CODE);
                return;
            }
            if (!isEnabled(context) || !sInitScheduled.compareAndSet(false, true)) return;
            final Context appCtx = app(context);
            final Handler main = new Handler(Looper.getMainLooper());
            main.post(() -> main.postDelayed(() -> {
                try { syncState(appCtx); }
                catch (Throwable t) { Logger.printDebug(() -> "FullSpeedNetworkManager deferred init skipped: " + t.getMessage()); }
            }, COLD_START_DEFER_MS));
        } catch (Throwable t) {
            Logger.printDebug(() -> "FullSpeedNetworkManager.init skipped: " + t.getMessage());
        }
    }

    public static void syncState(Context context) {
        if (context == null) return;
        Context appCtx = app(context);
        try {
            long timedUntilMs = getTimedBoostUntilMs(appCtx);
            if (timedUntilMs > 0L && System.currentTimeMillis() >= timedUntilMs) {
                LocalLibraryIndex.morphePrefs(appCtx).edit().putLong(PREF_KEY_TIMED_UNTIL_MS, 0L)
                        .putBoolean(PREF_KEY_ENABLED, false).apply();
                cancelAllAlarms(appCtx);
                stopService(appCtx);
                Logger.printInfo(() -> "FullSpeedNetworkManager: timed boost expired, auto-disabled");
                return;
            }
            if (!isEnabled(appCtx)) {
                cancelAllAlarms(appCtx);
                stopService(appCtx);
                return;
            }
            if (timedUntilMs > 0L) {
                cancelAlarm(appCtx, ACTION_SCHEDULE_TICK, ALARM_REQUEST_CODE);
                scheduleExactTrigger(appCtx, ACTION_TIMED_EXPIRE, TIMED_ALARM_REQUEST_CODE, timedUntilMs);
            } else if (isScheduleEnabled(appCtx)) {
                cancelAlarm(appCtx, ACTION_TIMED_EXPIRE, TIMED_ALARM_REQUEST_CODE);
                scheduleNextTransitionAlarm(appCtx);
            } else {
                cancelAllAlarms(appCtx);
            }
            if (shouldBoostNow(appCtx)) startService(appCtx);
            else stopService(appCtx);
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
            appCtx.startService(intent);
            return;
        } catch (IllegalStateException bgRestricted) {
            // Fall through to startForegroundService() when backgrounded on Android 8+.
        } catch (Throwable t) {
            Logger.printInfo(() -> "FullSpeedNetworkService start skipped: " + t.getMessage());
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try { appCtx.startForegroundService(intent); }
            catch (Throwable t) { Logger.printInfo(() -> "FullSpeedNetworkService deferred until foreground: " + t.getMessage()); }
        }
    }

    private static void stopService(Context appCtx) {
        if (!sServiceRunning) return;
        try { appCtx.stopService(new Intent(appCtx, FullSpeedNetworkService.class)); } catch (Throwable ignored) {}
    }

    static void scheduleNextTransitionAlarm(Context appCtx) {
        int mins = FullSpeedSchedule.minutesUntilNextTransition(
                getCurrentMinutesOfDay(), getStartMinutes(appCtx), getEndMinutes(appCtx));
        if (mins <= 0) cancelAlarm(appCtx, ACTION_SCHEDULE_TICK, ALARM_REQUEST_CODE);
        else scheduleExactTrigger(appCtx, ACTION_SCHEDULE_TICK, ALARM_REQUEST_CODE, System.currentTimeMillis() + (mins * 60_000L));
    }

    private static void scheduleExactTrigger(Context appCtx, String action, int reqCode, long triggerAtMs) {
        try {
            if (triggerAtMs <= System.currentTimeMillis()) {
                cancelAlarm(appCtx, action, reqCode);
                return;
            }
            AlarmManager am = (AlarmManager) appCtx.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            PendingIntent pi = alarmPendingIntent(appCtx, action, reqCode);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
            else am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
        } catch (Throwable t) {
            Logger.printDebug(() -> "Could not schedule FullSpeed alarm: " + t.getMessage());
        }
    }

    private static void cancelAllAlarms(Context appCtx) {
        cancelAlarm(appCtx, ACTION_SCHEDULE_TICK, ALARM_REQUEST_CODE);
        cancelAlarm(appCtx, ACTION_TIMED_EXPIRE, TIMED_ALARM_REQUEST_CODE);
    }

    private static void cancelAlarm(Context appCtx, String action, int reqCode) {
        try {
            AlarmManager am = (AlarmManager) appCtx.getSystemService(Context.ALARM_SERVICE);
            if (am != null) am.cancel(alarmPendingIntent(appCtx, action, reqCode));
        } catch (Throwable ignored) {}
    }

    private static PendingIntent alarmPendingIntent(Context appCtx, String action, int reqCode) {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
        return PendingIntent.getBroadcast(appCtx, reqCode, new Intent(appCtx, FullSpeedScheduleReceiver.class).setAction(action), flags);
    }

    static void updateRuntimeMetrics(boolean running, boolean thermalPaused, long sessionTx, long sessionRx,
                                     long txBps, long rxBps, long peakTxBps, long peakRxBps, long sessionStartMs) {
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

    public static boolean isServiceRunning() { return sServiceRunning; }
    public static boolean isThermalPaused() { return sThermalPaused; }
    public static long getSessionTxBytes() { return sSessionTxBytes; }
    public static long getSessionRxBytes() { return sSessionRxBytes; }
    public static long getCurrentTxBps() { return sCurrentTxBps; }
    public static long getCurrentRxBps() { return sCurrentRxBps; }
    public static long getPeakTxBps() { return sPeakTxBps; }
    public static long getPeakRxBps() { return sPeakRxBps; }
    public static long getSessionStartMs() { return sSessionStartMs; }

    public static String getChipLabel(Context context) {
        if (!isEnabled(context)) return "Speed: Stock";
        long timedUntilMs = getTimedBoostUntilMs(context);
        int remMins = FullSpeedSchedule.remainingMinutes(System.currentTimeMillis(), timedUntilMs);
        if (timedUntilMs > 0L && remMins == 0) return "Speed: Stock";
        if (remMins > 0) return (sServiceRunning && sThermalPaused) ? "Speed: Thermal Pause"
                : "Speed: Boost " + FullSpeedSchedule.formatDuration(remMins * 60_000L);
        if (sServiceRunning) return sThermalPaused ? "Speed: Thermal Pause" : "Speed: Full Active";
        return isScheduleEnabled(context)
                ? "Speed: " + FullSpeedSchedule.formatWindow(getStartMinutes(context), getEndMinutes(context))
                : "Speed: Standby";
    }

    public static String getScheduleSummary(Context context) {
        if (!isEnabled(context)) return "Off — stock Android background throttling";
        long timedUntilMs = getTimedBoostUntilMs(context);
        int remMins = FullSpeedSchedule.remainingMinutes(System.currentTimeMillis(), timedUntilMs);
        if (timedUntilMs > 0L && remMins == 0) return "Off — timed boost completed";
        StringBuilder sb = new StringBuilder();
        if (remMins > 0) sb.append("Timed boost • ").append(FullSpeedSchedule.formatDuration(remMins * 60_000L)).append(" left");
        else if (isScheduleEnabled(context)) sb.append("Window ").append(FullSpeedSchedule.formatWindow(getStartMinutes(context), getEndMinutes(context)));
        else sb.append("Always active");
        if (isWifiOnly(context)) sb.append(" • Wi-Fi only");
        if (isChargingOnly(context)) sb.append(" • Charging only");
        return sb.append(sServiceRunning ? (sThermalPaused ? " • Thermal pause" : " • Boosting now") : " • Standby").toString();
    }

    public static String getStandbyReason(Context context) {
        if (!isEnabled(context)) return "Disabled (stock Google Photos behavior)";
        long timedUntilMs = getTimedBoostUntilMs(context);
        int remMins = FullSpeedSchedule.remainingMinutes(System.currentTimeMillis(), timedUntilMs);
        if (timedUntilMs > 0L && remMins == 0) return "Timed boost finished (auto-disabled)";
        if (sThermalPaused) return "Temporarily paused for thermal protection";
        if (sServiceRunning) {
            return remMins > 0 ? "Timed boost active (" + FullSpeedSchedule.formatDuration(remMins * 60_000L)
                    + " left) — foreground priority + high-perf locks held"
                    : "Active — foreground priority + high-perf network locks held";
        }
        if (isWifiOnly(context) && !isOnWifi(context)) return "Standby — waiting for Wi-Fi connection";
        if (isChargingOnly(context) && !isCharging(context)) return "Standby — waiting for device charger";
        if (isScheduleEnabled(context) && !FullSpeedSchedule.isWithinWindow(
                getCurrentMinutesOfDay(), getStartMinutes(context), getEndMinutes(context))) {
            int m = FullSpeedSchedule.minutesUntilNextTransition(getCurrentMinutesOfDay(), getStartMinutes(context), getEndMinutes(context));
            return "Standby — next window starts in " + (m / 60) + "h " + (m % 60) + "m";
        }
        return "Ready — activates automatically";
    }
}
