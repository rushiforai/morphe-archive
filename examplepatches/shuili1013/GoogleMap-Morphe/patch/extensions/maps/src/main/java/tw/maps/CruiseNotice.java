package tw.maps;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.drawable.Icon;

/** The notification on the phone for what has just been announced without a destination: over the map, as the sound begins, until it is passed. */
final class CruiseNotice {
    private static final String CHANNEL = "pamogug_cruise", TAG = "pamogug_cruise";
    private static final int ID = 1;
    /** Should nobody take it away. */
    private static final long LEFT_MS = 60_000;

    private static CruiseAlert.Text shown;

    private CruiseNotice() {}

    /** Also again and again with the distance, which makes no new one of it. */
    static void show(Context app, CruiseAlert.Text text, boolean chinese) {
        if (text.same(shown)) return;
        NotificationManager manager = app.getSystemService(NotificationManager.class);
        NotificationChannel channel = new NotificationChannel(CHANNEL, chinese ? "巡航提醒" : "Cruise alerts", NotificationManager.IMPORTANCE_HIGH);
        // The tone or the voice is ours.
        channel.setSound(null, null);
        channel.enableVibration(false);
        channel.setShowBadge(false);
        manager.createNotificationChannel(channel);
        // The next place is a notification of its own, or it would not come up over the map.
        if (shown != null && shown.id != text.id) cancel(manager);
        float density = app.getResources().getDisplayMetrics().density;
        manager.notify(tag(text), ID, new Notification.Builder(app, CHANNEL)
                .setSmallIcon(Icon.createWithBitmap(NativeCameraIcons.glyph(text.kind, 24, density)))
                .setLargeIcon(Icon.createWithBitmap(NativeCameraIcons.icon(text.kind, 48, density, false, false)))
                .setContentTitle(text.limit.isEmpty() ? text.title : text.title + " " + text.limit).setContentText(text.where)
                .setColor(NativeCameraIcons.colour(text.kind, false)).setCategory(Notification.CATEGORY_NAVIGATION)
                .setVisibility(Notification.VISIBILITY_PUBLIC).setOnlyAlertOnce(true).setShowWhen(false).setLocalOnly(true).setTimeoutAfter(LEFT_MS).build());
        shown = text;
    }

    static void hide(Context app) {
        if (shown == null) return;
        cancel(app.getSystemService(NotificationManager.class));
        shown = null;
    }

    private static void cancel(NotificationManager manager) { manager.cancel(tag(shown), ID); }

    private static String tag(CruiseAlert.Text text) { return TAG + text.id; }
}
