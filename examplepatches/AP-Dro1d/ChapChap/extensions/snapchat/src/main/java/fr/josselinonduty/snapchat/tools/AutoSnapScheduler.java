package fr.josselinonduty.snapchat.tools;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Schedules the background auto-snap / auto-streak / auto-message / Snapscore alarm.
 * Two cadences:
 *  - interval: every N hours (6 / 12 / 24, default 12 h), anchored to AUTO_NEXT_TRIGGER so a run
 *    that takes a while doesn't drift the next slot;
 *  - daily: every day at a fixed HH:MM.
 * Uses setExactAndAllowWhileIdle when the user granted Alarms & reminders, otherwise
 * setAndAllowWhileIdle (Doze batches it).
 */
public final class AutoSnapScheduler {
    public static final String ACTION_RUN = "fr.josselinonduty.snapchat.action.AUTO_SNAP_RUN";
    public static final String MODE_INTERVAL = "interval";
    public static final String MODE_DAILY = "daily";
    private static final long HOUR_MS = 3600_000L;

    private AutoSnapScheduler() {}

    public static int getMinutes() {
        return Math.max(0, Math.min(1439, Prefs.getInt(Prefs.AUTO_SCHEDULE_MINUTES, 8 * 60)));
    }

    public static void setMinutes(int minutes) {
        Prefs.setInt(Prefs.AUTO_SCHEDULE_MINUTES, Math.max(0, Math.min(1439, minutes)));
    }

    public static String getMode() {
        String mode = Prefs.getString(Prefs.AUTO_SCHEDULE_MODE, MODE_INTERVAL);
        return MODE_DAILY.equals(mode) ? MODE_DAILY : MODE_INTERVAL;
    }

    public static void setMode(String mode) {
        Prefs.setString(Prefs.AUTO_SCHEDULE_MODE, MODE_DAILY.equals(mode) ? MODE_DAILY : MODE_INTERVAL);
    }

    public static int getIntervalHours() {
        int h = Prefs.getInt(Prefs.AUTO_INTERVAL_HOURS, 12);
        if (h < 1) h = 1;
        if (h > 24) h = 24;
        return h;
    }

    public static void setIntervalHours(int hours) {
        if (hours < 1) hours = 1;
        if (hours > 24) hours = 24;
        Prefs.setInt(Prefs.AUTO_INTERVAL_HOURS, hours);
    }

    /** Cycles 6 h -> 12 h -> 24 h -> 6 h. */
    public static int nextIntervalChoice() {
        int h = getIntervalHours();
        if (h < 9) return 12;
        if (h < 18) return 24;
        return 6;
    }

    public static String timeLabel(int minutes) {
        return String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60);
    }

    public static String cadenceLabel() {
        if (MODE_DAILY.equals(getMode())) return "Daily " + timeLabel(getMinutes());
        return "Every " + getIntervalHours() + " h";
    }

    public static boolean isEnabled() {
        return Prefs.getBool(Prefs.AUTO_SCHEDULE_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        Prefs.setBool(Prefs.AUTO_SCHEDULE_ENABLED, enabled);
        if (enabled) {
            Prefs.remove(Prefs.AUTO_NEXT_TRIGGER);
            schedule(context);
        } else {
            Prefs.remove(Prefs.AUTO_NEXT_TRIGGER);
            cancel(context);
        }
    }

    private static PendingIntent pendingIntent(Context context) {
        Intent intent = new Intent(context, AutoSnapReceiver.class);
        intent.setAction(ACTION_RUN);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context.getApplicationContext(), 4201, intent, flags);
    }

    public static boolean canScheduleExact(Context context) {
        if (Build.VERSION.SDK_INT < 31) return true;
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            return am != null && am.canScheduleExactAlarms();
        } catch (Throwable t) {
            return false;
        }
    }

    public static Intent exactAlarmSettingsIntent(Context context) {
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + context.getPackageName()));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                return i;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static long nextDaily(long from) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(from);
        int minutes = getMinutes();
        cal.set(Calendar.HOUR_OF_DAY, minutes / 60);
        cal.set(Calendar.MINUTE, minutes % 60);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= from + 2000L) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return cal.getTimeInMillis();
    }

    /** Next trigger as currently scheduled (or a projection when nothing is stored yet). */
    public static long nextTriggerMillis() {
        long now = System.currentTimeMillis();
        long stored = Prefs.getLong(Prefs.AUTO_NEXT_TRIGGER, 0L);
        if (MODE_DAILY.equals(getMode())) {
            return nextDaily(now);
        }
        if (stored > now) return stored;
        return now + getIntervalHours() * HOUR_MS;
    }

    public static String nextTriggerLabel() {
        if (!isEnabled()) return "Off";
        long next = nextTriggerMillis();
        SimpleDateFormat fmt = new SimpleDateFormat("EEE, MMM d · HH:mm", Locale.US);
        String suffix = canScheduleExactSafe() ? "" : " (inexact — allow exact alarms)";
        return "Next (" + cadenceLabel() + "): " + fmt.format(new Date(next)) + suffix;
    }

    private static Context cachedContext;

    private static boolean canScheduleExactSafe() {
        try {
            return cachedContext == null || canScheduleExact(cachedContext);
        } catch (Throwable t) {
            return false;
        }
    }

    public static String lastRunLabel() {
        String last = Prefs.getString(Prefs.AUTO_LAST_STATUS, "");
        String time = Prefs.getString(Prefs.AUTO_LAST_TIME, "");
        if (last == null || last.isEmpty()) return "Last run: never";
        String when = "";
        try {
            if (time != null && !time.isEmpty()) {
                when = new SimpleDateFormat("MMM d · HH:mm", Locale.US).format(new Date(Long.parseLong(time))) + " · ";
            }
        } catch (Throwable ignored) {
        }
        String shortLast = last.length() > 140 ? last.substring(0, 140) + "…" : last;
        return "Last run: " + when + shortLast;
    }

    private static void arm(Context app, long trigger) {
        try {
            AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            PendingIntent pi = pendingIntent(app);
            if (Build.VERSION.SDK_INT >= 31) {
                if (am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi);
                else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi);
            } else if (Build.VERSION.SDK_INT >= 23) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi);
            } else {
                am.setExact(AlarmManager.RTC_WAKEUP, trigger, pi);
            }
        } catch (Throwable ignored) {
        }
    }

    /** (Re)arms the alarm, preserving a future interval slot if one is stored. */
    public static void schedule(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        cachedContext = app;
        Prefs.init(app);
        Prefs.setBool(Prefs.AUTO_TEST_PENDING, false);
        if (!isEnabled()) {
            cancelNow(app);
            return;
        }
        long now = System.currentTimeMillis();
        long next;
        if (MODE_DAILY.equals(getMode())) {
            next = nextDaily(now);
        } else {
            long stored = Prefs.getLong(Prefs.AUTO_NEXT_TRIGGER, 0L);
            if (stored > now) {
                next = stored;
            } else if (stored > 0L) {
                // Missed slot (device was off / alarm dropped): keep the cadence anchored.
                long step = Math.max(1L, getIntervalHours()) * HOUR_MS;
                long missed = ((now - stored) / step) + 1L;
                next = stored + missed * step;
            } else {
                next = now + Math.max(1, getIntervalHours()) * HOUR_MS;
            }
        }
        Prefs.setLong(Prefs.AUTO_NEXT_TRIGGER, next);
        arm(app, next);
    }

    /** Called after a run finishes: anchors the next slot after the run start. */
    public static void scheduleAfterRun(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        cachedContext = app;
        Prefs.init(app);
        if (!isEnabled()) {
            cancelNow(app);
            return;
        }
        long now = System.currentTimeMillis();
        long next;
        if (MODE_DAILY.equals(getMode())) {
            next = nextDaily(now);
        } else {
            // Anchor to the slot that just fired so slow runs don't drift the schedule.
            long step = Math.max(1, getIntervalHours()) * HOUR_MS;
            long stored = Prefs.getLong(Prefs.AUTO_NEXT_TRIGGER, 0L);
            long base = stored > 0L ? stored : now;
            next = base + step;
            while (next <= now + 1000L) next += step;
        }
        Prefs.setLong(Prefs.AUTO_NEXT_TRIGGER, next);
        arm(app, next);
    }

    /**
     * Called when an alarm run finishes. A real alarm advances the cadence; a test alarm or a
     * deferred (unlock-replayed) run re-arms the stored future slot unchanged.
     */
    public static void finishRun(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Prefs.init(app);
        boolean deferred = Prefs.getBool(Prefs.AUTO_DEFERRED_RUN, false);
        boolean testAlarm = Prefs.getBool(Prefs.AUTO_TEST_PENDING, false);
        if (deferred) Prefs.setBool(Prefs.AUTO_DEFERRED_RUN, false);
        if (deferred || testAlarm) {
            Prefs.setBool(Prefs.AUTO_TEST_PENDING, false);
            rearmStored(app);
        } else {
            scheduleAfterRun(app);
        }
    }

    /** Re-arm the stored future slot (used after a deferred run so the cadence is not advanced twice). */
    public static void rearmStored(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        cachedContext = app;
        Prefs.init(app);
        if (!isEnabled()) {
            cancelNow(app);
            return;
        }
        long stored = Prefs.getLong(Prefs.AUTO_NEXT_TRIGGER, 0L);
        if (stored <= System.currentTimeMillis()) {
            schedule(app);
            return;
        }
        arm(app, stored);
    }

    /** Re-arm the same broadcast alarm after a short cold-start wait (no cadence change). */
    public static void scheduleRetryIn(Context context, long delayMs) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        cachedContext = app;
        Prefs.init(app);
        arm(app, System.currentTimeMillis() + Math.max(2000L, delayMs));
    }

    /** Test helper: arm the real alarm receiver a few seconds from now (same PendingIntent) without moving the cadence. */
    public static void scheduleTestIn(Context context, long delayMs) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        cachedContext = app;
        Prefs.init(app);
        Prefs.setBool(Prefs.AUTO_TEST_PENDING, true);
        arm(app, System.currentTimeMillis() + Math.max(1000L, delayMs));
    }

    public static void cancel(Context context) {
        if (context != null) cancelNow(context.getApplicationContext());
    }

    private static void cancelNow(Context app) {
        try { Prefs.setBool(Prefs.AUTO_TEST_PENDING, false); } catch (Throwable ignored) {
        }
        try {
            AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
            if (am != null) am.cancel(pendingIntent(app));
        } catch (Throwable ignored) {
        }
    }

    public static void rescheduleIfEnabled(Context context) {
        if (context == null) return;
        Prefs.init(context.getApplicationContext());
        cachedContext = context.getApplicationContext();
        if (isEnabled()) schedule(cachedContext);
    }
}
