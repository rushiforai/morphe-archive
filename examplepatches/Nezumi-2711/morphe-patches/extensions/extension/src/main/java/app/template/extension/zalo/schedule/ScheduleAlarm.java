package app.template.extension.zalo.schedule;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/** One alarm, for the soonest scheduled message of the signed-in account. */
final class ScheduleAlarm {
    private ScheduleAlarm() { }

    private static final int REQUEST = 0x4e90;

    static void arm(Context context, String account) {
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        // An alarm clock that starts the service itself: vivo drops other alarms and holds back broadcasts
        // of a frozen process.
        PendingIntent service = PendingIntent.getForegroundService(context, REQUEST,
            new Intent(context, ScheduleService.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent broadcast = PendingIntent.getBroadcast(context, REQUEST,
            new Intent(context, ScheduleReceiver.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarms.cancel(service);
        alarms.cancel(broadcast);
        if (!ScheduleMessages.isEnabled(context)) return;
        long soonest = Long.MAX_VALUE;
        for (ScheduledMessage message : ScheduleStore.of(context, account)) {
            // isDue at its own time: false for the ones that wait for an answer or a retry.
            if (message.isDue(Long.MAX_VALUE, true)) soonest = Math.min(soonest, message.at);
        }
        if (soonest == Long.MAX_VALUE) return;
        long at = Math.max(soonest, System.currentTimeMillis() + 1000);
        boolean exact = isExact(context);
        if (exact) alarms.setAlarmClock(new AlarmManager.AlarmClockInfo(at, null), service);
        // An inexact alarm may not start a service, only a receiver.
        else alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, broadcast);
        NezumiLog.i(Patch.SCHEDULE_MESSAGES, "ScheduleAlarm", "armed in " + (at - System.currentTimeMillis()) / 1000
            + " s, exact=" + exact);
    }

    static boolean isExact(Context context) {
        return Build.VERSION.SDK_INT < 31
            || ((AlarmManager) context.getSystemService(Context.ALARM_SERVICE)).canScheduleExactAlarms();
    }
}
