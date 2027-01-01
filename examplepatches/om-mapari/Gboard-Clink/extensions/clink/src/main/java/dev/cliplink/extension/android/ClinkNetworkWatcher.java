package dev.cliplink.extension.android;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.os.Handler;
import android.os.Looper;

/**
 * Tells the service when the default network changes, so it can advertise the phone again.
 * Many callbacks can arrive together, so the watcher waits 1 second and sends one event.
 */
final class ClinkNetworkWatcher {
    interface Listener {
        void onNetworkChanged();
    }

    private static final long DEBOUNCE_MS = 1000L;

    private final ConnectivityManager connectivity;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Listener listener;
    private ConnectivityManager.NetworkCallback callback;
    private final Runnable fire = new Runnable() {
        @Override
        public void run() {
            listener.onNetworkChanged();
        }
    };

    ClinkNetworkWatcher(Context context, Listener listener) {
        this.connectivity = context.getSystemService(ConnectivityManager.class);
        this.listener = listener;
    }

    void start() {
        if (connectivity == null || callback != null) {
            return;
        }
        callback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                schedule();
            }

            @Override
            public void onLost(Network network) {
                schedule();
            }

            @Override
            public void onLinkPropertiesChanged(Network network, LinkProperties linkProperties) {
                schedule();
            }
        };
        try {
            connectivity.registerDefaultNetworkCallback(callback);
        } catch (RuntimeException failure) {
            callback = null;
        }
    }

    void stop() {
        handler.removeCallbacks(fire);
        ConnectivityManager.NetworkCallback registered = callback;
        callback = null;
        if (connectivity != null && registered != null) {
            try {
                connectivity.unregisterNetworkCallback(registered);
            } catch (RuntimeException ignored) {
                // Already removed.
            }
        }
    }

    private void schedule() {
        handler.removeCallbacks(fire);
        handler.postDelayed(fire, DEBOUNCE_MS);
    }
}
