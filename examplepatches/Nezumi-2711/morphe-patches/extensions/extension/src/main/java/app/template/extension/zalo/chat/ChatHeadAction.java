package app.template.extension.zalo.chat;

import android.Manifest;
import android.app.Notification;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.os.Build;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

import java.lang.ref.WeakReference;

public final class ChatHeadAction {
    private static WeakReference<Service> miniChatService;
    private static int miniChatNotificationId;
    private static Notification miniChatNotification;

    private ChatHeadAction() { }

    public static void registerMiniChatReceiver(Context context, BroadcastReceiver receiver, IntentFilter filter) {
        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            context.registerReceiver(receiver, filter);
        }
    }

    /**
     * Starts the mini chat service in the foreground with every type it holds the permission for. Zalo's
     * call has no type, so the service ran as location only and Android cut the camera and microphone
     * of the overlay a few seconds after the app left the screen.
     */
    public static void startMiniChatForeground(Service service, int id, Notification notification) {
        miniChatService = new WeakReference<>(service);
        miniChatNotificationId = id;
        miniChatNotification = notification;
        if (Build.VERSION.SDK_INT < 30) {
            service.startForeground(id, notification);
            return;
        }
        int types = miniChatTypes(service);
        int location = types & ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION;
        if (types == 0) {
            service.startForeground(id, notification);
            return;
        }
        try {
            service.startForeground(id, notification, types);
        } catch (SecurityException e) {
            // Camera and microphone types are refused when the service (re)starts while Zalo is in the background.
            NezumiLog.w(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, "ChatHeadAction", "Camera/microphone foreground types refused", e);
            if (location == 0) service.startForeground(id, notification);
            else service.startForeground(id, notification, location);
        }
    }

    /**
     * Re-promotes the running mini chat service once the user answers a camera or microphone permission
     * prompt. On a fresh install the service starts before those grants, so it kept the old types and
     * Android cut the camera a few seconds after it opened.
     */
    public static void onMiniChatPermissionResult() {
        try {
            if (Build.VERSION.SDK_INT < 30) return;
            Service service = miniChatService == null ? null : miniChatService.get();
            Notification notification = miniChatNotification;
            if (service == null || notification == null) return;
            int types = miniChatTypes(service);
            int current = service.getForegroundServiceType();
            if ((current & types) == types) return;
            service.startForeground(miniChatNotificationId, notification, types);
            NezumiLog.i(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, "ChatHeadAction",
                    "Mini chat foreground types updated from " + current + " to " + types);
        } catch (RuntimeException e) {
            // SecurityException, or ForegroundServiceStartNotAllowedException when Android refuses the promotion.
            NezumiLog.w(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, "ChatHeadAction", "Mini chat foreground types update failed", e);
        }
    }

    private static int miniChatTypes(Context context) {
        int location = granted(context, Manifest.permission.ACCESS_FINE_LOCATION)
                || granted(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                ? ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION : 0;
        int media = (granted(context, Manifest.permission.CAMERA) ? ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA : 0)
                | (granted(context, Manifest.permission.RECORD_AUDIO) ? ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE : 0);
        return location | media;
    }

    private static boolean granted(Context context, String permission) {
        return context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
    }

    public static boolean canObservePosture(Context context) {
        boolean allowed = Build.VERSION.SDK_INT < 31 || context.isUiContext();
        if (!allowed) NezumiLog.i(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, "ChatHeadAction", "Skipping posture listener for non-UI context");
        return allowed;
    }
}
