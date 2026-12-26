package com.hfbauman.waze.extension.vehicletype;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.Locale;

/**
 * Listens for AARE's per-head-unit vehicle type broadcast and switches Waze's
 * CONFIG_VALUE_ROUTING_VEHICLE_TYPE_CHOICE accordingly.
 */
public final class VehicleTypeReceiver {
    private static final String TAG = "AareVehicleType";
    private static final String ACTION_VEHICLE_TYPE = "net.prototux.aare.ACTION_VEHICLE_TYPE";
    private static final String EXTRA_VEHICLE_TYPE = "vehicle_type";
    private static final long RETRY_DELAY_MS = 1500L;
    private static final int MAX_RETRIES = 6;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile boolean registered;
    private static volatile String pendingType;
    private static int retryCount;

    private VehicleTypeReceiver() {
    }

    /** Hooked at the start of WazeMobileApplication.onCreate(). */
    public static void init(Context context) {
        if (registered || context == null) {
            return;
        }
        registered = true;
        Context app = context.getApplicationContext();
        if (app == null) {
            app = context;
        }
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context ctx, Intent intent) {
                if (intent == null || !ACTION_VEHICLE_TYPE.equals(intent.getAction())) {
                    return;
                }
                String normalized = normalize(intent.getStringExtra(EXTRA_VEHICLE_TYPE));
                if (normalized == null) {
                    Log.w(TAG, "Ignoring unsupported vehicle_type extra: " + intent.getStringExtra(EXTRA_VEHICLE_TYPE));
                    return;
                }
                Log.i(TAG, "Received vehicle_type=" + normalized);
                pendingType = normalized;
                retryCount = 0;
                MAIN.removeCallbacks(RETRY_TASK);
                MAIN.post(RETRY_TASK);
            }
        };
        IntentFilter filter = new IntentFilter(ACTION_VEHICLE_TYPE);
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                app.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
            } else {
                app.registerReceiver(receiver, filter);
            }
            Log.i(TAG, "Registered AARE vehicle type receiver");
        } catch (Throwable t) {
            registered = false;
            Log.w(TAG, "Failed to register AARE vehicle type receiver", t);
        }
    }

    /** Hooked on Waze's config-sync callbacks so a value received before native init still lands. */
    public static void onConfigSynced() {
        if (pendingType != null) {
            MAIN.removeCallbacks(RETRY_TASK);
            MAIN.post(RETRY_TASK);
        }
    }

    private static final Runnable RETRY_TASK = VehicleTypeReceiver::tryApply;

    private static synchronized void tryApply() {
        String target = pendingType;
        if (target == null) {
            return;
        }
        try {
            boolean written = applyNative(target);
            if (written) {
                String current = readNative();
                Log.i(TAG, "Applied vehicle type " + target + " (current=" + current + ")");
                if (target.equals(current) || retryCount >= 3) {
                    pendingType = null;
                    return;
                }
            } else {
                Log.d(TAG, "ConfigManager not ready yet for vehicle type " + target);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed applying vehicle type " + target, t);
        }
        if (retryCount < MAX_RETRIES) {
            retryCount++;
            MAIN.removeCallbacks(RETRY_TASK);
            MAIN.postDelayed(RETRY_TASK, RETRY_DELAY_MS);
        } else {
            Log.w(TAG, "Giving up applying vehicle type " + target + " after " + MAX_RETRIES + " retries");
            pendingType = null;
        }
    }

    private static String normalize(String raw) {
        if (raw == null) {
            return null;
        }
        String upper = raw.trim().toUpperCase(Locale.ROOT);
        if ("PRIVATE".equals(upper) || "MOTORCYCLE".equals(upper) || "TAXI".equals(upper)) {
            return upper;
        }
        return null;
    }

    /** Replaced at patch time: writes CONFIG_VALUE_ROUTING_VEHICLE_TYPE_CHOICE via ConfigManager. */
    private static boolean applyNative(String value) {
        return false;
    }

    /** Replaced at patch time: reads CONFIG_VALUE_ROUTING_VEHICLE_TYPE_CHOICE. */
    private static String readNative() {
        return null;
    }
}
