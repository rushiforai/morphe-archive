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

public final class ChatHeadAction {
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
        if (Build.VERSION.SDK_INT < 30) {
            service.startForeground(id, notification);
            return;
        }
        int location = granted(service, Manifest.permission.ACCESS_FINE_LOCATION)
                || granted(service, Manifest.permission.ACCESS_COARSE_LOCATION)
                ? ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION : 0;
        int media = (granted(service, Manifest.permission.CAMERA) ? ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA : 0)
                | (granted(service, Manifest.permission.RECORD_AUDIO) ? ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE : 0);
        if ((location | media) == 0) {
            service.startForeground(id, notification);
            return;
        }
        try {
            service.startForeground(id, notification, location | media);
        } catch (SecurityException e) {
            // Camera and microphone types are refused when the service (re)starts while Zalo is in the background.
            NezumiLog.w(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, "ChatHeadAction", "Camera/microphone foreground types refused", e);
            if (location == 0) service.startForeground(id, notification);
            else service.startForeground(id, notification, location);
        }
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
