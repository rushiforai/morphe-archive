package app.morphe.extension.chmate;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;

/** Network gate shared by MEGA backup/sync and Siki sync. */
final class SyncNetworkPolicy {
    static boolean wifiConnected(Context context) {
        if (context == null) return false;
        try {
            ConnectivityManager manager = (ConnectivityManager)
                    context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (manager == null) return false;
            if (Build.VERSION.SDK_INT >= 23) {
                Network active = manager.getActiveNetwork();
                NetworkCapabilities capabilities = active == null ? null : manager.getNetworkCapabilities(active);
                return capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
            }
            NetworkInfo active = manager.getActiveNetworkInfo();
            return active != null && active.isConnected()
                    && active.getType() == ConnectivityManager.TYPE_WIFI;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    static boolean allowed(Context context, boolean wifiOnly) {
        return !wifiOnly || wifiConnected(context);
    }

    private SyncNetworkPolicy() { }
}
