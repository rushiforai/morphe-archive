package io.github.showfor.morphe.telegram.extension;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.SystemClock;

public final class NetworkWatcher {
    private static volatile Context appContext;
    private static volatile boolean cachedIsWifi = false;
    private static volatile long lastCheckMs = 0L;

    private NetworkWatcher() {}

    public static void init(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
            lastCheckMs = 0L;
        }
    }

    public static boolean isWifi() {
        long now = SystemClock.elapsedRealtime();
        if (now - lastCheckMs < 1500L) {
            return cachedIsWifi;
        }
        Context ctx = appContext;
        if (ctx == null) return false;
        boolean wifi = false;
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                Network active = cm.getActiveNetwork();
                if (active != null) {
                    NetworkCapabilities caps = cm.getNetworkCapabilities(active);
                    if (caps != null) {
                        wifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                                || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
                    }
                }
            }
        } catch (Throwable ignored) {
            wifi = false;
        }
        cachedIsWifi = wifi;
        lastCheckMs = now;
        return wifi;
    }

    public static String networkLabel() {
        return isWifi() ? "Wi-Fi" : "蜂窝";
    }
}
