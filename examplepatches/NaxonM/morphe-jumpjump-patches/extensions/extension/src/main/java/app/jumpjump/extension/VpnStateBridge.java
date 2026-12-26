package app.jumpjump.extension;

import android.content.Intent;
import android.net.IpPrefix;
import android.net.VpnService;
import android.os.Build;
import android.util.Log;

import java.net.InetAddress;

@SuppressWarnings("unused")
public final class VpnStateBridge {

    private static final String TAG = "JJ_VPN";
    public static volatile boolean qsMode = false;

    private VpnStateBridge() {
    }

    public static void captureFromQs(Intent intent) {
        qsMode = intent != null && intent.getBooleanExtra("from_qs", false);
    }

    public static boolean isQsMode() {
        return qsMode;
    }

    public static String formatModVersion(String original) {
        if (original == null || original.isEmpty()) {
            return "MOD";
        }
        if (original.endsWith(" MOD")) {
            return original;
        }
        return original + " MOD";
    }

    /**
     * Marks the VPN tunnel unmetered (Android 10+) and excludes RFC1918 private LAN subnets
     * (Android 13+) so routers, printers, smart TVs, and local servers stay reachable.
     */
    public static void configureTunnelBuilder(VpnService.Builder builder) {
        if (builder == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                Api29VpnHelper.setUnmetered(builder);
            } catch (Throwable t) {
                Log.w(TAG, "setMetered(false) skipped: " + t.getClass().getSimpleName());
            }
        }
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                Api33VpnHelper.excludePrivateLanRoutes(builder);
            } catch (Throwable t) {
                Log.w(TAG, "LAN excludeRoute skipped: " + t.getClass().getSimpleName());
            }
        }
    }

    private static final class Api29VpnHelper {
        private Api29VpnHelper() {
        }

        static void setUnmetered(VpnService.Builder builder) {
            builder.setMetered(false);
        }
    }

    private static final class Api33VpnHelper {
        private Api33VpnHelper() {
        }

        static void excludePrivateLanRoutes(VpnService.Builder builder) throws Exception {
            builder.excludeRoute(new IpPrefix(InetAddress.getByName("10.0.0.0"), 8));
            builder.excludeRoute(new IpPrefix(InetAddress.getByName("172.16.0.0"), 12));
            builder.excludeRoute(new IpPrefix(InetAddress.getByName("192.168.0.0"), 16));
        }
    }
}
