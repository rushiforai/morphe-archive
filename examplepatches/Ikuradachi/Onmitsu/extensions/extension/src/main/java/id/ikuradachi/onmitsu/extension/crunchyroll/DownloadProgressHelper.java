package id.ikuradachi.onmitsu.extension.crunchyroll;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.service.notification.StatusBarNotification;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tracks the active episode download progress and updates matching ongoing
 * season summary notifications without per-tick database lookups.
 */
public final class DownloadProgressHelper {

    private static final Object LOCK = new Object();
    private static final Map<Integer, Set<String>> SEASON_QUEUES = new HashMap<>();
    private static final Map<Integer, Integer> LAST_POSTED_PERCENT = new HashMap<>();

    private static final long TICK_MAX_AGE_NANOS = 3_000_000_000L;

    private static Context appContext;
    private static String activeDownloadId;
    private static int activePercent = -1;
    private static long activeTickNanos;

    private DownloadProgressHelper() {
    }

    public static int onSeasonNotification(Context context, int notificationId, List<?> queueIds) {
        if (context != null) {
            Context app = context.getApplicationContext();
            synchronized (LOCK) {
                appContext = app != null ? app : context;
            }
        }

        Set<String> ids = new HashSet<>();
        if (queueIds != null) {
            for (Object item : queueIds) {
                if (item instanceof String) {
                    ids.add((String) item);
                }
            }
        }

        synchronized (LOCK) {
            if (ids.isEmpty()) {
                SEASON_QUEUES.remove(notificationId);
                LAST_POSTED_PERCENT.remove(notificationId);
                return -1;
            }
            SEASON_QUEUES.put(notificationId, ids);
            if (activeDownloadId != null && activePercent > 0 && ids.contains(activeDownloadId)
                    && System.nanoTime() - activeTickNanos < TICK_MAX_AGE_NANOS) {
                LAST_POSTED_PERCENT.put(notificationId, activePercent);
                return activePercent;
            }
            LAST_POSTED_PERCENT.remove(notificationId);
            return -1;
        }
    }

    public static void onProgressTick(String downloadId, float percent, Object state) {
        if (downloadId == null || !isInProgress(state)) {
            return;
        }
        int p = clampPercent(percent);

        Integer notifId = null;
        Context ctx;
        synchronized (LOCK) {
            activeDownloadId = downloadId;
            activePercent = p;
            activeTickNanos = System.nanoTime();
            for (Map.Entry<Integer, Set<String>> entry : SEASON_QUEUES.entrySet()) {
                if (entry.getValue().contains(downloadId)) {
                    notifId = entry.getKey();
                    break;
                }
            }
            if (notifId == null) {
                return;
            }
            Integer last = LAST_POSTED_PERCENT.get(notifId);
            if (p == (last == null ? -1 : last)) {
                return;
            }
            ctx = appContext;
            if (ctx == null) {
                return;
            }
        }

        int id = notifId;
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) {
                return;
            }
            Notification target = null;
            StatusBarNotification[] active = nm.getActiveNotifications();
            if (active != null) {
                for (StatusBarNotification sbn : active) {
                    if (sbn != null && sbn.getId() == id && sbn.getTag() == null) {
                        target = sbn.getNotification();
                        break;
                    }
                }
            }
            if (target == null || (target.flags & Notification.FLAG_ONGOING_EVENT) == 0) {
                return;
            }
            Notification rebuilt = Notification.Builder.recoverBuilder(ctx, target)
                    .setProgress(100, p > 0 ? p : 100, p <= 0)
                    .build();
            nm.notify(id, rebuilt);
            synchronized (LOCK) {
                LAST_POSTED_PERCENT.put(notifId, p);
            }
        } catch (Throwable ignored) {
        }
    }

    static int clampPercent(float percent) {
        if (Float.isNaN(percent) || Float.isInfinite(percent) || percent <= 0f) {
            return -1;
        }
        int rounded = (int) percent;
        if (rounded <= 0) {
            return -1;
        }
        return Math.min(100, rounded);
    }

    static boolean isInProgress(Object state) {
        return state instanceof Enum && "IN_PROGRESS".equals(((Enum<?>) state).name());
    }

    static void resetForTest() {
        synchronized (LOCK) {
            SEASON_QUEUES.clear();
            LAST_POSTED_PERCENT.clear();
            appContext = null;
            activeDownloadId = null;
            activePercent = -1;
            activeTickNanos = 0L;
        }
    }
}
