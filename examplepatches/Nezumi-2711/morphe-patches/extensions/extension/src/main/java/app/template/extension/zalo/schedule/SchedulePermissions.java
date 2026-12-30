package app.template.extension.zalo.schedule;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.PowerManager;
import android.provider.Settings;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.ui.ZaloUi;

/** What Android must allow for a send on time while Zalo is closed: exact alarms and no battery restriction. */
final class SchedulePermissions {
    private SchedulePermissions() { }

    static boolean complete(Context context) {
        return ScheduleAlarm.isExact(context) && isUnrestricted(context);
    }

    private static boolean isUnrestricted(Context context) {
        return ((PowerManager) context.getSystemService(Context.POWER_SERVICE)).isIgnoringBatteryOptimizations(context.getPackageName());
    }

    /** After the first message was scheduled; later on the list page asks. */
    static void askOnce(Activity activity) {
        if (complete(activity) || NezumiPrefs.bool(activity, NezumiPrefs.SCHEDULE_ASKED, false)) return;
        NezumiPrefs.of(activity).edit().putBoolean(NezumiPrefs.SCHEDULE_ASKED, true).apply();
        boolean vi = ScheduleMessages.vi(activity);
        ZaloUi.confirm(activity, ZaloUi.isDarkMode(activity), vi ? "Cho phép gửi đúng giờ?" : "Allow sending on time?", vi
            ? "Android có thể dừng Zalo khi bạn không mở. Hãy cho phép Zalo chạy không giới hạn pin; nếu không, tin có thể gửi trễ hoặc không gửi được."
            : "Android may stop Zalo while it is closed. Let Zalo run without battery limits; otherwise messages may be late or not sent.",
            vi ? "Để sau" : "Not now", vi ? "Cho phép" : "Allow", null, () -> request(activity));
    }

    /** Opens Android's screen for the first missing permission. */
    static void request(Activity activity) {
        Uri self = Uri.parse("package:" + activity.getPackageName());
        try {
            activity.startActivity(new Intent(isUnrestricted(activity) ? Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                : Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, self));
        } catch (ActivityNotFoundException | SecurityException missing) {
            NezumiLog.w(Patch.SCHEDULE_MESSAGES, "SchedulePermissions", "no permission screen", missing);
            activity.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, self));
        }
    }
}
