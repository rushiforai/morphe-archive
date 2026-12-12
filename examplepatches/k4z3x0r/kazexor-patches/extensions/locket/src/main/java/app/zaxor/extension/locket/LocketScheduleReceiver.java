/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketScheduleReceiver.java
// Java / Android API 26+ / Scheduled Locket Queue BroadcastReceiver posting BigPictureStyle 1-Tap Send notification

package app.zaxor.extension.locket;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fires when a scheduled Locket reaches its target timestamp, posting a private-visibility rich
 * notification with photo thumbnail decoded off the main thread and 1-tap launch into Locket.
 */
@SuppressWarnings("unused")
public final class LocketScheduleReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "zaxor_locket_schedule";
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketScheduleRx");
        t.setDaemon(true);
        return t;
    });

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        final Context appCtx = context.getApplicationContext();
        LocketPatchesSettings.init(appCtx);
        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            LocketScheduleStore.rescheduleAllPending(appCtx);
            return;
        }
        if (!LocketScheduleStore.isFeatureActive()) {
            return;
        }
        final String id = intent.getStringExtra(LocketScheduleStore.EXTRA_SCHEDULE_ID);
        final LocketScheduleStore.ScheduledItem item = LocketScheduleStore.findById(id);
        if (item == null) {
            return;
        }
        LocketScheduleStore.markFiredOrRescheduleDaily(appCtx, id);
        final PendingResult pending = goAsync();
        WORKER.execute(() -> {
            try {
                postNotification(appCtx, item);
            } finally {
                if (pending != null) {
                    try {
                        pending.finish();
                    } catch (Throwable ignored) {
                    }
                }
            }
        });
    }

    private static void postNotification(Context context, LocketScheduleStore.ScheduledItem item) {
        Bitmap thumb = null;
        try {
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) {
                return;
            }
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    LocketI18n.tr("Lịch hẹn đăng Locket", "Scheduled Locket Reminders"),
                    NotificationManager.IMPORTANCE_HIGH
            );
            nm.createNotificationChannel(ch);

            Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (launch == null) {
                launch = new Intent();
                launch.setClassName(context.getPackageName(), LocketLifecycle.getHostMainActivityClassName());
            }
            launch.setAction(LocketScheduleStore.ACTION_LAUNCH_SCHEDULED);
            launch.putExtra(LocketScheduleStore.EXTRA_SCHEDULE_ID, item.id);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            int reqCode = 42_500 + Math.abs(item.id.hashCode() % 5_000);
            PendingIntent pi = PendingIntent.getActivity(
                    context, reqCode, launch, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            String title = LocketI18n.tr("⏰ Đến giờ gửi Locket!", "⏰ Time to send your scheduled Locket!");
            String body = !item.caption.isEmpty()
                    ? ("\"" + item.caption + "\"" + (!item.note.isEmpty() ? (" — " + item.note) : ""))
                    : (!item.note.isEmpty() ? item.note : LocketI18n.tr("Chạm để mở & gửi ngay!", "Tap to open & send now!"));

            int iconRes = context.getResources().getIdentifier("ic_locket_logomark", "drawable", context.getPackageName());
            if (iconRes == 0) {
                iconRes = android.R.drawable.ic_menu_camera;
            }

            Notification.Builder b = new Notification.Builder(context, CHANNEL_ID)
                    .setSmallIcon(iconRes)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setVisibility(Notification.VISIBILITY_PRIVATE)
                    .setAutoCancel(true)
                    .setContentIntent(pi);

            if (!item.photoPath.isEmpty()) {
                File f = new File(item.photoPath);
                if (LocketScheduleStore.isInsideScheduleDir(context, f) && f.isFile()) {
                    thumb = LocketBitmapLoader.decodeOriented(f, 512);
                    if (thumb != null) {
                        b.setLargeIcon(thumb);
                        b.setStyle(new Notification.BigPictureStyle().bigPicture(thumb).setSummaryText(body));
                    }
                }
            }
            nm.notify(reqCode, b.build());
        } catch (Throwable t) {
            LocketPatchesLogger.warn("Schedule", "Failed posting schedule notification: " + t.getMessage());
        } finally {
            if (thumb != null && !thumb.isRecycled()) {
                thumb.recycle();
            }
        }
    }
}
