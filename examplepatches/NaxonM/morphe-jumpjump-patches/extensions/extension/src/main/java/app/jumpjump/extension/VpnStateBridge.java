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
     * Marks the VPN tunnel unmetered (Android 10+) and excludes private/local IPv4 subnets
     * (Android 13+) so routers, printers, smart TVs, mDNS/Cast, CGNAT/Tailscale, and LAN
     * services stay reachable while connected.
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
            Api33VpnHelper.excludePrivateLanRoutes(builder);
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
        private static final String[][] EXCLUDED_PREFIXES = {
                {"10.0.0.0", "8"},       // RFC1918
                {"172.16.0.0", "12"},    // RFC1918
                {"192.168.0.0", "16"},   // RFC1918
                {"100.64.0.0", "10"},    // RFC6598 CGNAT / Tailscale
                {"169.254.0.0", "16"},   // RFC3927 link-local
                {"224.0.0.0", "4"},      // Multicast / mDNS / Cast
        };

        private Api33VpnHelper() {
        }

        static void excludePrivateLanRoutes(VpnService.Builder builder) {
            for (String[] entry : EXCLUDED_PREFIXES) {
                try {
                    builder.excludeRoute(new IpPrefix(InetAddress.getByName(entry[0]), Integer.parseInt(entry[1])));
                } catch (Throwable t) {
                    Log.w(TAG, "excludeRoute " + entry[0] + "/" + entry[1] + " skipped: " + t.getClass().getSimpleName());
                }
            }
        }
    }
}
