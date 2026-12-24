package fr.josselinonduty.snapchat.tools;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import fr.josselinonduty.snapchat.Prefs;

/**
 * 2-3 minute background loop for Auto Spotlight. Separate PendingIntent/request code from the
 * Auto-Snap alarm so both schedulers can run together without cancelling each other.
 */
public final class AutoSpotlightScheduler {
    public static final String ACTION_RUN = "fr.josselinonduty.snapchat.action.AUTO_SPOTLIGHT_RUN";
    private static final int REQUEST_CODE = 4202;
    private static final long MINUTE_MS = 60_000L;

    private AutoSpotlightScheduler() {}

    public static boolean isEnabled() {
        return Prefs.getBool(Prefs.AUTO_SPOTLIGHT_ENABLED, false);
    }

    public static int getIntervalMinutes() {
        int v = Prefs.getInt(Prefs.AUTO_SPOTLIGHT_INTERVAL_MIN, 2);
        if (v < 1) v = 2;
        if (v > 30) v = 30;
        return v;
    }

    public static void setIntervalMinutes(int minutes) {
        if (minutes < 2) minutes = 2;
        if (minutes > 3) minutes = 3;
        Prefs.setInt(Prefs.AUTO_SPOTLIGHT_INTERVAL_MIN, minutes);
    }

    public static int nextIntervalChoice() {
        return getIntervalMinutes() == 2 ? 3 : 2;
    }

    /** Called from dialog / tests: updating the pref notifies ModOverlay which applies it. */
    public static void setEnabled(Context context, boolean enabled) {
        boolean cur = Prefs.getBool(Prefs.AUTO_SPOTLIGHT_ENABLED, false);
        if (cur != enabled) {
            Prefs.setBool(Prefs.AUTO_SPOTLIGHT_ENABLED, enabled);
        } else {
            applyPref(context);
        }
    }

    public static void applyPref(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Prefs.init(app);
        if (isEnabled()) {
            Prefs.setLong(Prefs.AUTO_SPOTLIGHT_NEXT_TRIGGER, System.currentTimeMillis() + 6000L);
            arm(app, System.currentTimeMillis() + 6000L);
        } else {
            Prefs.remove(Prefs.AUTO_SPOTLIGHT_NEXT_TRIGGER);
            cancel(app);
        }
    }

    private static PendingIntent pendingIntent(Context context) {
        Intent intent = new Intent(context, AutoSpotlightReceiver.class);
        intent.setAction(ACTION_RUN);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context.getApplicationContext(), REQUEST_CODE, intent, flags);
    }

    private static void arm(Context app, long triggerMs) {
        try {
            AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            PendingIntent pi = pendingIntent(app);
            if (Build.VERSION.SDK_INT >= 31) {
                if (am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi);
                else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi);
            } else if (Build.VERSION.SDK_INT >= 23) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi);
            } else {
                am.setExact(AlarmManager.RTC_WAKEUP, triggerMs, pi);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void cancel(Context app) {
        try {
            AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
            if (am != null) am.cancel(pendingIntent(app));
        } catch (Throwable ignored) {
        }
    }

    /** Re-arm after boot/update, preserving a stored future slot when possible. */
    public static void rescheduleIfEnabled(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Prefs.init(app);
        if (!isEnabled()) return;
        long now = System.currentTimeMillis();
        long stored = Prefs.getLong(Prefs.AUTO_SPOTLIGHT_NEXT_TRIGGER, 0L);
        long next = stored > now ? stored : now + getIntervalMinutes() * MINUTE_MS;
        Prefs.setLong(Prefs.AUTO_SPOTLIGHT_NEXT_TRIGGER, next);
        arm(app, next);
    }

    public static void scheduleAfterRun(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Prefs.init(app);
        if (!isEnabled()) {
            cancel(app);
            return;
        }
        long next = System.currentTimeMillis() + getIntervalMinutes() * MINUTE_MS;
        Prefs.setLong(Prefs.AUTO_SPOTLIGHT_NEXT_TRIGGER, next);
        arm(app, next);
    }

    public static void scheduleTestIn(Context context, long delayMs) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Prefs.init(app);
        arm(app, System.currentTimeMillis() + Math.max(1000L, delayMs));
    }

    public static String nextTriggerLabel() {
        if (!isEnabled()) return "Off";
        long next = Prefs.getLong(Prefs.AUTO_SPOTLIGHT_NEXT_TRIGGER, 0L);
        if (next <= 0L) next = System.currentTimeMillis() + getIntervalMinutes() * MINUTE_MS;
        SimpleDateFormat fmt = new SimpleDateFormat("HH:mm:ss", Locale.US);
        return "Next run: " + fmt.format(new Date(next)) + " (every " + getIntervalMinutes() + " min)";
    }

    public static String lastRunLabel() {
        String last = Prefs.getString(Prefs.AUTO_SPOTLIGHT_LAST_STATUS, "");
        if (last == null || last.isEmpty()) return "Last run: never";
        String time = Prefs.getString(Prefs.AUTO_SPOTLIGHT_LAST_TIME, "");
        String when = "";
        try {
            if (time != null && !time.isEmpty()) {
                when = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date(Long.parseLong(time))) + " · ";
            }
        } catch (Throwable ignored) {
        }
        String shortLast = last.length() > 180 ? last.substring(0, 180) + "…" : last;
        return "Last run: " + when + shortLast;
    }
}
