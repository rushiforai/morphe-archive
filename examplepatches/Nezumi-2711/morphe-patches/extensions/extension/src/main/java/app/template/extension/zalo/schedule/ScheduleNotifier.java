package app.template.extension.zalo.schedule;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/** Notifications of scheduled messages: only when one was not sent, plus the silent one Android wants while sending. */
public final class ScheduleNotifier {
    private ScheduleNotifier() { }

    enum Reason { OFFLINE, REFUSED, UNFINISHED, INTERRUPTED }

    static final int ID_RUNNING = 0x4e90;
    private static final String CHANNEL_RUNNING = "nezumi_schedule_sending";
    private static final String CHANNEL_PROBLEM = "nezumi_schedule";
    private static final int IMMUTABLE = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

    /**
     * In place of Zalo's call: at every start it deletes the channels it does not know, and the notifications in them
     * go too, among them the ones about messages that became due while the app was stopped.
     */
    public static void deleteChannel(NotificationManager manager, String id) {
        if (!CHANNEL_PROBLEM.equals(id) && !CHANNEL_RUNNING.equals(id)) manager.deleteNotificationChannel(id);
    }

    static Notification running(Context context) {
        boolean vi = ScheduleMessages.vi(context);
        manager(context).createNotificationChannel(new NotificationChannel(CHANNEL_RUNNING,
            vi ? "Đang gửi tin hẹn giờ" : "Sending scheduled messages", NotificationManager.IMPORTANCE_LOW));
        return new Notification.Builder(context, CHANNEL_RUNNING).setSmallIcon(context.getApplicationInfo().icon)
            .setContentTitle(vi ? "Đang gửi tin hẹn giờ" : "Sending a scheduled message").build();
    }

    static void failed(Context context, ScheduledMessage message, Reason reason) {
        boolean vi = ScheduleMessages.vi(context);
        String why;
        switch (reason) {
            case OFFLINE: why = vi ? "Không có mạng." : "No network."; break;
            case UNFINISHED: why = vi ? "Zalo chưa gửi xong. Hãy xem lại cuộc trò chuyện trước khi thử lại."
                : "Zalo has not finished sending. Check the chat before you try again."; break;
            case INTERRUPTED: why = vi ? "Ứng dụng bị tắt giữa chừng. Hãy xem lại cuộc trò chuyện trước khi thử lại."
                : "The app was stopped midway. Check the chat before you try again."; break;
            default: why = vi ? "Zalo không gửi được." : "Zalo could not send it."; break;
        }
        show(context, message, vi ? "Chưa gửi được tin hẹn giờ" : "Scheduled message not sent", why,
            vi ? "Thử lại" : "Retry", null);
    }

    /** Over an hour late: a one-off asks, a repeating one says that this time was skipped. */
    static void late(Context context, ScheduledMessage message) {
        boolean vi = ScheduleMessages.vi(context);
        if (message.repeats()) {
            show(context, message, vi ? "Đã bỏ qua một lần gửi" : "One scheduled send was skipped",
                (vi ? "Đã quá giờ hẹn hơn 1 tiếng. Lần tới: " : "It was over an hour late. Next: ")
                    + ScheduleLabels.time(context, message.at, vi) + ".", null, null);
        } else {
            show(context, message, vi ? "Tin hẹn giờ đã trễ" : "A scheduled message is late",
                (vi ? "Hẹn gửi lúc " : "It was due ") + ScheduleLabels.time(context, message.at, vi) + ".",
                vi ? "Gửi ngay" : "Send now", vi ? "Bỏ" : "Discard");
        }
    }

    static void cancel(Context context, ScheduledMessage message) {
        manager(context).cancel(message.id, ID_RUNNING);
    }

    private static void show(Context context, ScheduledMessage message, String title, String text, String send, String discard) {
        boolean vi = ScheduleMessages.vi(context);
        NotificationManager manager = manager(context);
        manager.createNotificationChannel(new NotificationChannel(CHANNEL_PROBLEM,
            vi ? "Tin hẹn giờ" : "Scheduled messages", NotificationManager.IMPORTANCE_DEFAULT));
        String body = ScheduleLabels.chat(message.uid, vi) + ": " + text;
        Notification.Builder builder = new Notification.Builder(context, CHANNEL_PROBLEM)
            .setSmallIcon(context.getApplicationInfo().icon).setContentTitle(title).setContentText(body)
            .setStyle(new Notification.BigTextStyle().bigText(body)).setAutoCancel(true);
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch != null) builder.setContentIntent(PendingIntent.getActivity(context, ID_RUNNING, launch, IMMUTABLE));
        if (send != null) {
            builder.addAction(new Notification.Action.Builder(null, send, PendingIntent.getForegroundService(context, 0,
                ScheduleService.sendNow(context, message.id), IMMUTABLE)).build());
        }
        if (discard != null) {
            builder.addAction(new Notification.Action.Builder(null, discard, PendingIntent.getBroadcast(context, 0,
                ScheduleReceiver.discard(context, message.id), IMMUTABLE)).build());
        }
        manager.notify(message.id, ID_RUNNING, builder.build());
    }

    private static NotificationManager manager(Context context) {
        return (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
    }
}
