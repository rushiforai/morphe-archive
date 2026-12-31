package app.flip.microg;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.Service;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Guards against Android 14+ (SDK 34+) crashes where a CallStyle foreground service notification
 * without a fullScreenIntent (such as Voice's ongoing call notification -4300 on ONGOING_CALL_V2)
 * is detached via stopForeground(STOP_FOREGROUND_DETACH / false) or updated via
 * NotificationManager.notify() while not bound to an active foreground service.
 */
public final class CallStyleCrashGuard {
    private static final String TAG = "MorpheCallStyleGuard";
    private static final String CALL_STYLE_TEMPLATE = "android.app.Notification$CallStyle";
    private static final Map<Service, Boolean> DETACH_UNSAFE_CALL_STYLE = new WeakHashMap<>();

    private CallStyleCrashGuard() {
    }

    private static boolean isDetachUnsafeCallStyle(Notification notification) {
        if (notification == null || Build.VERSION.SDK_INT < 34 || notification.fullScreenIntent != null) {
            return false;
        }
        Bundle extras = notification.extras;
        String template = extras != null ? extras.getString(Notification.EXTRA_TEMPLATE) : null;
        return (template != null && (CALL_STYLE_TEMPLATE.equals(template) || template.contains("CallStyle")))
                || Notification.CATEGORY_CALL.equals(notification.category);
    }

    private static boolean isCallStyleError(Throwable t) {
        Throwable cur = t;
        for (int depth = 0; cur != null && depth <= 3; depth++, cur = cur.getCause()) {
            String msg = cur.getMessage();
            if (msg != null && (msg.contains("CallStyle") || msg.contains("fullScreenIntent"))) {
                return true;
            }
        }
        return false;
    }

    private static void recordFgsNotification(Service service, int id, Notification notification) {
        if (service == null) return;
        boolean unsafe = isDetachUnsafeCallStyle(notification);
        if (unsafe) {
            Log.w(TAG, "Tracking detach-unsafe CallStyle FGS id=" + id + " on " + service.getClass().getSimpleName());
        }
        synchronized (DETACH_UNSAFE_CALL_STYLE) {
            DETACH_UNSAFE_CALL_STYLE.put(service, unsafe);
        }
    }

    private static boolean clearFgsNotification(Service service) {
        if (service == null) return false;
        synchronized (DETACH_UNSAFE_CALL_STYLE) {
            return Boolean.TRUE.equals(DETACH_UNSAFE_CALL_STYLE.remove(service));
        }
    }

    public static void startForeground(Service service, int id, Notification notification) {
        service.startForeground(id, notification);
        recordFgsNotification(service, id, notification);
    }

    public static void startForeground(
            Service service,
            int id,
            Notification notification,
            int foregroundServiceType
    ) {
        if (Build.VERSION.SDK_INT >= 29) {
            service.startForeground(id, notification, foregroundServiceType);
        } else {
            service.startForeground(id, notification);
        }
        recordFgsNotification(service, id, notification);
    }

    public static void stopForeground(Service service, int flags) {
        boolean detachUnsafe = clearFgsNotification(service);
        int effectiveFlags = flags;
        if (detachUnsafe && Build.VERSION.SDK_INT >= 34 && (effectiveFlags & Service.STOP_FOREGROUND_REMOVE) == 0) {
            Log.w(TAG, "Converting stopForeground(flags=" + flags + ") to STOP_FOREGROUND_REMOVE on "
                    + service.getClass().getSimpleName() + " to prevent Android 14+ CallStyle detach crash");
            effectiveFlags = Service.STOP_FOREGROUND_REMOVE;
        }
        try {
            invokeStopForegroundInt(service, effectiveFlags);
        } catch (IllegalArgumentException e) {
            if (isCallStyleError(e) && (effectiveFlags & Service.STOP_FOREGROUND_REMOVE) == 0) {
                Log.w(TAG, "Caught CallStyle stopForeground crash; retrying with STOP_FOREGROUND_REMOVE", e);
                try {
                    invokeStopForegroundInt(service, Service.STOP_FOREGROUND_REMOVE);
                } catch (Throwable retryErr) {
                    Log.w(TAG, "Retry stopForeground(STOP_FOREGROUND_REMOVE) also failed", retryErr);
                }
                return;
            }
            throw e;
        }
    }

    @SuppressWarnings("deprecation")
    private static void invokeStopForegroundInt(Service service, int flags) {
        if (Build.VERSION.SDK_INT >= 24) {
            service.stopForeground(flags);
        } else {
            service.stopForeground((flags & Service.STOP_FOREGROUND_REMOVE) != 0);
        }
    }

    @SuppressWarnings("deprecation")
    public static void stopForeground(Service service, boolean removeNotification) {
        boolean detachUnsafe = clearFgsNotification(service);
        boolean effectiveRemove = removeNotification;
        if (!effectiveRemove && detachUnsafe && Build.VERSION.SDK_INT >= 34) {
            Log.w(TAG, "Converting stopForeground(false) to stopForeground(true) on "
                    + service.getClass().getSimpleName() + " to prevent Android 14+ CallStyle detach crash");
            effectiveRemove = true;
        }
        try {
            service.stopForeground(effectiveRemove);
        } catch (IllegalArgumentException e) {
            if (isCallStyleError(e) && !effectiveRemove) {
                Log.w(TAG, "Caught CallStyle stopForeground(false) crash; retrying with true", e);
                try {
                    service.stopForeground(true);
                } catch (Throwable retryErr) {
                    Log.w(TAG, "Retry stopForeground(true) also failed", retryErr);
                }
                return;
            }
            throw e;
        }
    }

    public static void notify(NotificationManager nm, int id, Notification notification) {
        try {
            nm.notify(id, notification);
        } catch (IllegalArgumentException e) {
            if (isCallStyleError(e)) {
                Log.w(TAG, "Suppressed CallStyle non-FGS notify crash (id=" + id + ")", e);
                return;
            }
            throw e;
        }
    }

    public static void notify(NotificationManager nm, String tag, int id, Notification notification) {
        try {
            nm.notify(tag, id, notification);
        } catch (IllegalArgumentException e) {
            if (isCallStyleError(e)) {
                Log.w(TAG, "Suppressed CallStyle non-FGS notify crash (tag=" + tag + ", id=" + id + ")", e);
                return;
            }
            throw e;
        }
    }
}
