package me.toidicakhia.extension.locket.camera;

import android.Manifest;
import android.app.Activity;
import android.app.TimePickerDialog;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

public final class LocketStreakReminder extends BroadcastReceiver {
    private static final int ID = 0x4C53;
    private static final String CHANNEL = "locket_streak_reminder";

    public static void chooseTime(Activity activity, Runnable onSaved) {
        LocalTime time = reminderTime();
        new TimePickerDialog(activity, (picker, hour, minute) -> {
            LocketSettings.STREAK_REMINDER_TIME.set(activity, LocalTime.of(hour, minute).toString());
            schedule(activity);
            onSaved.run();
        }, time.getHour(), time.getMinute(), android.text.format.DateFormat.is24HourFormat(activity)).show();
    }

    private static LocalTime reminderTime() {
        try { return LocalTime.parse(LocketSettings.STREAK_REMINDER_TIME.get()); }
        catch (RuntimeException invalid) { return LocalTime.of(20, 0); }
    }

    public static void configure(Activity activity) {
        if (LocketSettings.STREAK_REMINDER.isActive() && Build.VERSION.SDK_INT >= 33
                && activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            activity.requestPermissions(new String[] {Manifest.permission.POST_NOTIFICATIONS}, ID);
        }
        schedule(activity);
    }

    private static String dayKey() {
        String uid = me.toidicakhia.extension.locket.friends.LocketUsernameLookup.signedInUid();
        return (uid == null ? "" : uid) + "|" + LocalDate.now();
    }

    public static void markLit(Context context) {
        LocketSettings.STREAK_LIT_DAY.set(context, dayKey());
        context.getSystemService(NotificationManager.class).cancel(ID);
    }

    public static void schedule(Context context) {
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        PendingIntent intent = PendingIntent.getBroadcast(context, ID,
                new Intent(context, LocketStreakReminder.class).setAction("locket.streak.REMIND"),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (!LocketSettings.STREAK_REMINDER.isActive()) {
            alarms.cancel(intent);
            context.getSystemService(NotificationManager.class).cancel(ID);
            return;
        }
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime next = now.toLocalDate().atTime(reminderTime()).atZone(ZoneId.systemDefault());
        if (!next.isAfter(now)) next = next.plusDays(1);
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.toInstant().toEpochMilli(), intent);
    }

    @Override public void onReceive(Context context, Intent intent) {
        LocketPreferences.init(context);
        if ("locket.streak.REMIND".equals(intent.getAction()) && LocketSettings.STREAK_REMINDER.isActive()
                && !dayKey().equals(LocketSettings.STREAK_LIT_DAY.get())) {
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (launch != null) {
                NotificationManager manager = context.getSystemService(NotificationManager.class);
                manager.createNotificationChannel(new NotificationChannel(CHANNEL,
                        LocketStrings.t("locket.streak_reminder"), NotificationManager.IMPORTANCE_DEFAULT));
                PendingIntent open = PendingIntent.getActivity(context, ID, launch,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                Notification notification = new Notification.Builder(context, CHANNEL)
                        .setSmallIcon(android.R.drawable.ic_popup_reminder)
                        .setContentTitle(LocketStrings.t("locket.streak_reminder"))
                        .setContentText(LocketStrings.t("locket.streak_reminder_open"))
                        .setContentIntent(open).setAutoCancel(true).build();
                if (Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(
                        Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                    manager.notify(ID, notification);
                }
            }
        }
        schedule(context);
    }
}
