package app.jumpjump.extension;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.VpnService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@SuppressWarnings({"unused", "deprecation"})
public final class VpnNotificationReceiver extends BroadcastReceiver {

    private static final String TAG = "JJ_NOTIF";
    private static final String VPN_HELPER_CLASS = "app.jumpjumpvpn.jumpjumpvpn.vpn.service.h";
    private static final String VPN_SERVICE_CLASS = "app.jumpjumpvpn.jumpjumpvpn.vpn.service.V2RayVpnService";
    private static final long RESTART_DELAY_MS = 1500L;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null || intent.getAction() == null) {
            return;
        }
        final Context appCtx = context.getApplicationContext();
        String action = intent.getAction();
        if (VpnNotificationHelper.ACTION_STOP.equals(action)) {
            Log.i(TAG, "Stop requested from notification");
            invokeStopVpn(appCtx);
            VpnNotificationHelper.cancel();
        } else if (VpnNotificationHelper.ACTION_RESTART.equals(action)) {
            Log.i(TAG, "Restart requested from notification");
            VpnNotificationHelper.showRestarting(appCtx);
            invokeStopVpn(appCtx);
            final PendingResult pending = goAsync();
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    restartVpn(appCtx);
                } finally {
                    pending.finish();
                }
            }, RESTART_DELAY_MS);
        }
    }

    private static void invokeStopVpn(Context context) {
        try {
            Class<?> helperClass = Class.forName(VPN_HELPER_CLASS);
            Field instanceField = helperClass.getField("a");
            Object instance = instanceField.get(null);
            Method stopMethod = helperClass.getMethod("y0", Context.class, int.class);
            stopMethod.invoke(instance, context, 0);
        } catch (Throwable t) {
            Log.w(TAG, "invokeStopVpn failed: " + t.getClass().getSimpleName());
        }
    }

    private static void restartVpn(Context context) {
        try {
            if (VpnService.prepare(context) != null) {
                Log.w(TAG, "Restart skipped: VPN consent required");
                VpnNotificationHelper.cancel();
                return;
            }
            SharedPreferences corePrefs = context.getSharedPreferences("xvpn_core", Context.MODE_MULTI_PROCESS);
            String startOptions = corePrefs.getString("connectorStartOptions", "");
            if (startOptions == null || startOptions.isEmpty()) {
                Log.w(TAG, "Restart skipped: connectorStartOptions empty");
                VpnNotificationHelper.cancel();
                return;
            }
            Intent serviceIntent = new Intent();
            serviceIntent.setClassName(context, VPN_SERVICE_CLASS);
            serviceIntent.putExtra("from_qs", true);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent);
            } else {
                context.startService(serviceIntent);
            }
        } catch (Throwable t) {
            Log.w(TAG, "restartVpn failed: " + t.getClass().getSimpleName());
        }
    }
}
