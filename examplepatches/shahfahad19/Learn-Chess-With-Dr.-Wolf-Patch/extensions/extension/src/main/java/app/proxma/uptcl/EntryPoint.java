package app.proxma.uptcl;

import android.app.Activity;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.concurrent.atomic.AtomicBoolean;

public final class EntryPoint {
    private static final String TAG = "ProxmaUPTCL";
    private static final AtomicBoolean NETWORK_REGISTERED = new AtomicBoolean(false);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile Context appContext;

    private EntryPoint() {
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static void onActivityCreate(Activity activity) {
        if (activity == null) return;
        try {
            Context ctx = activity.getApplicationContext();
            if (ctx != null) {
                appContext = ctx;
                AutoClaim.init(ctx);
                registerNetworkCallback(ctx);
            }
            // Give the app a moment to finish auth/session init, then check unclaimed rewards.
            MAIN.postDelayed(AutoClaim::triggerPendingIfNeeded, 3000L);
        } catch (Throwable t) {
            Log.w(TAG, "onActivityCreate error", t);
        }
    }

    private static void registerNetworkCallback(Context ctx) {
        if (!NETWORK_REGISTERED.compareAndSet(false, true)) return;
        try {
            ConnectivityManager cm =
                    (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return;

            NetworkRequest request = new NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build();

            cm.registerNetworkCallback(request, new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(Network network) {
                    MAIN.postDelayed(AutoClaim::triggerPendingIfNeeded, 2000L);
                }
            });
        } catch (Throwable t) {
            NETWORK_REGISTERED.set(false);
            Log.w(TAG, "registerNetworkCallback error", t);
        }
    }
}
