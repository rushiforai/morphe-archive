package app.morphe.extension.chmate;

import android.app.*;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import java.security.MessageDigest;
import java.util.*;

/** Keeps an explicitly enabled Bakusai multi-page read alive and publishes its state. */
public final class BakusaiThreadFetchService extends Service {
    private static final String CHANNEL = "haiagaru-bakusai-thread-fetch";
    private static final int FOREGROUND_ID = 0x484742;
    private static final String START = "app.morphe.extension.chmate.bakusai.START";
    private static final String UPDATE = "app.morphe.extension.chmate.bakusai.UPDATE";
    private static final String COMPLETE = "app.morphe.extension.chmate.bakusai.COMPLETE";
    private static final String EXTRA_ID = "request-id";
    private static final String EXTRA_STATUS = "request-status";
    private final LinkedHashMap<String, Item> active = new LinkedHashMap<>();

    static final class Session {
        final Context context;
        final String id;
        final boolean foreground;
        final boolean notifications;
        private String status = "取得中…";
        private long updated;
        private boolean finished;

        Session(Context context, String id, boolean foreground, boolean notifications) {
            this.context = context;
            this.id = id;
            this.foreground = foreground;
            this.notifications = notifications;
        }

        synchronized void update(String next) {
            if (finished || next.equals(status) || !foreground && !notifications) return;
            status = next;
            long now = android.os.SystemClock.elapsedRealtime();
            if (now - updated < 1500) return;
            updated = now;
            send(context, foreground ? UPDATE : UPDATE, id, status, foreground);
        }

        synchronized void finish(boolean succeeded, String detail) {
            if (finished) return;
            finished = true;
            if (foreground || notifications)
                send(context, COMPLETE, id, succeeded ? "取得済み" + detail : "取得に失敗しました。取得済みページは次回も再利用します", foreground);
        }
    }

    private static final class Item {
        final String id;
        String status;
        Item(String id, String status) { this.id = id; this.status = status; }
    }

    static Session begin(Context context, String url, boolean notify, boolean background) {
        if (context == null || !notify && !background) return null;
        Context app = context.getApplicationContext();
        String id = id(url);
        boolean foreground = background && start(app, new Intent(app, BakusaiThreadFetchService.class)
                .setAction(START).putExtra(EXTRA_ID, id).putExtra(EXTRA_STATUS, "取得中…"));
        if (!foreground && !notify) return null;
        if (!foreground && notify) send(app, UPDATE, id, "取得中…", false);
        return new Session(app, id, foreground, notify);
    }

    private static boolean start(Context context, Intent intent) {
        try {
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent);
            else context.startService(intent);
            return true;
        } catch (RuntimeException unavailable) {
            android.util.Log.w("HaiagaruBakusai", "Could not start background read service", unavailable);
            return false;
        }
    }

    private static void send(Context context, String action, String id, String status, boolean foreground) {
        if (foreground) {
            Intent intent = new Intent(context, BakusaiThreadFetchService.class).setAction(action)
                    .putExtra(EXTRA_ID, id).putExtra(EXTRA_STATUS, status);
            try { context.startService(intent); }
            catch (RuntimeException unavailable) {
                android.util.Log.w("HaiagaruBakusai", "Could not update background read service", unavailable);
            }
            return;
        }
        try {
            ensureChannel(context);
            ((NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE))
                    .notify(notificationId(id), notification(context, id, status, COMPLETE.equals(action)));
        } catch (RuntimeException unavailable) {
            android.util.Log.w("HaiagaruBakusai", "Notification unavailable", unavailable);
        }
    }

    private static int notificationId(String id) { return 0x10000000 | (id.hashCode() & 0x0fffffff); }

    private static String id(String url) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(url.getBytes("UTF-8"));
            StringBuilder value = new StringBuilder(16);
            for (int i = 0; i < 8; i++) value.append(String.format(Locale.ROOT, "%02x", bytes[i] & 255));
            return value.toString();
        } catch (Exception impossible) { throw new IllegalStateException(impossible); }
    }

    private static void ensureChannel(Context context) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager.getNotificationChannel(CHANNEL) == null)
            manager.createNotificationChannel(new NotificationChannel(CHANNEL, "爆サイのスレ取得", NotificationManager.IMPORTANCE_LOW));
    }

    private static Notification notification(Context context, String id, String status, boolean completed) {
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, CHANNEL) : new Notification.Builder(context);
        return builder.setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle("爆サイのスレ本文")
                .setContentText(status)
                .setOngoing(!completed)
                .setOnlyAlertOnce(true)
                .setAutoCancel(completed)
                .build();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) { stopSelf(startId); return START_NOT_STICKY; }
        String requestId = intent.getStringExtra(EXTRA_ID);
        if (requestId == null) { stopSelf(startId); return START_NOT_STICKY; }
        String action = intent.getAction();
        String status = intent.getStringExtra(EXTRA_STATUS);
        if (START.equals(action)) {
            Item item = new Item(requestId, status == null ? "取得中…" : status);
            active.put(requestId, item);
            ensureChannel(this);
            try {
                if (Build.VERSION.SDK_INT >= 29) startForeground(FOREGROUND_ID,
                        notification(this, requestId, foregroundText(), false), android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
                else startForeground(FOREGROUND_ID, notification(this, requestId, foregroundText(), false));
            } catch (RuntimeException unavailable) {
                android.util.Log.w("HaiagaruBakusai", "Could not promote background read", unavailable);
                active.remove(requestId);
                stopSelf(startId);
                return START_NOT_STICKY;
            }
        } else if (UPDATE.equals(action)) {
            Item item = active.get(requestId);
            if (item != null) {
                item.status = status == null ? item.status : status;
                ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).notify(FOREGROUND_ID,
                        notification(this, requestId, foregroundText(), false));
            }
        } else if (COMPLETE.equals(action)) {
            Item item = active.remove(requestId);
            if (item != null) {
                try {
                    ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).notify(notificationId(requestId),
                            notification(this, requestId, status == null ? "取得済み" : status, true));
                } catch (RuntimeException unavailable) {
                    android.util.Log.w("HaiagaruBakusai", "Completion notification unavailable", unavailable);
                }
            }
            if (active.isEmpty()) {
                stopForeground(true);
                stopSelf(startId);
            } else {
                ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).notify(FOREGROUND_ID,
                        notification(this, requestId, foregroundText(), false));
            }
        }
        return START_NOT_STICKY;
    }

    private String foregroundText() {
        if (active.size() == 1) return active.values().iterator().next().status;
        return "スレ本文を" + active.size() + "件取得中";
    }

    @Override public void onTimeout(int startId, int foregroundServiceType) {
        stopForeground(true);
        stopSelf();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
