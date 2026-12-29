package app.jumpjump.extension;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.IpPrefix;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.VpnService;
import android.os.Build;
import android.os.Process;
import android.service.quicksettings.TileService;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;

@SuppressWarnings("unused")
public final class VpnStateBridge {

    public static final String STATE_DISCONNECTED = "DISCONNECTED";
    public static final String STATE_CONNECTING = "CONNECTING";
    public static final String STATE_CONNECTED = "CONNECTED";
    public static final String STATE_DISCONNECTING = "DISCONNECTING";

    private static final String TAG = "JJ_VPN";
    private static final String VPN_HELPER_CLASS = "app.jumpjumpvpn.jumpjumpvpn.vpn.service.h";
    private static final String VPN_SERVICE_CLASS = "app.jumpjumpvpn.jumpjumpvpn.vpn.service.V2RayVpnService";
    private static final String TILE_SERVICE_CLASS = "app.jumpjump.extension.QuickTileService";
    private static final String STATE_FILE_NAME = "jj_vpn_state";
    private static volatile Context serviceAppContext;
    public static volatile boolean qsMode = false;

    @SuppressWarnings("deprecation")
    public static boolean isOwnVpnServiceRunning(Context context) {
        if (context == null) {
            return false;
        }
        try {
            ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (am == null) {
                return false;
            }
            java.util.List<ActivityManager.RunningServiceInfo> services = am.getRunningServices(100);
            if (services == null) {
                return false;
            }
            String pkg = context.getPackageName();
            for (ActivityManager.RunningServiceInfo info : services) {
                if (info.service != null
                        && pkg.equals(info.service.getPackageName())
                        && VPN_SERVICE_CLASS.equals(info.service.getClassName())) {
                    return true;
                }
            }
            return false;
        } catch (Throwable t) {
            Log.w(TAG, "isOwnVpnServiceRunning failed: " + t.getClass().getSimpleName());
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    public static boolean hasVpnTransport(Context context) {
        if (context == null) {
            return false;
        }
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                Network[] networks = cm.getAllNetworks();
                if (networks != null) {
                    for (Network network : networks) {
                        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
                        if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                            return true;
                        }
                    }
                    return false;
                }
            }
            NetworkInterface tun = NetworkInterface.getByName("tun0");
            return tun != null && tun.isUp();
        } catch (Throwable t) {
            Log.w(TAG, "hasVpnTransport failed: " + t.getClass().getSimpleName());
            return false;
        }
    }

    public static void onServiceStart(Context context, Intent intent) {
        if (context != null) {
            serviceAppContext = context.getApplicationContext();
        }
        captureFromQs(intent);
        writeOwnState(serviceAppContext, STATE_CONNECTING);
        requestTileRefresh(serviceAppContext);
    }

    public static void onServiceStopped(Context context) {
        if (context != null) {
            serviceAppContext = context.getApplicationContext();
        }
        qsMode = false;
        writeOwnState(serviceAppContext, STATE_DISCONNECTED);
        requestTileRefresh(serviceAppContext);
    }

    public static void onVpnStateChanged(Enum<?> state) {
        if (state == null) {
            return;
        }
        String raw = state.name();
        if ("NODEMEASURESUCCESS".equals(raw)) {
            return;
        }
        String normalized;
        if (STATE_CONNECTED.equals(raw)) {
            normalized = STATE_CONNECTED;
        } else if (STATE_CONNECTING.equals(raw)) {
            normalized = STATE_CONNECTING;
        } else if (STATE_DISCONNECTING.equals(raw)) {
            normalized = STATE_DISCONNECTING;
        } else {
            // DISCONNECTED, CONNECTERROR, or unknown terminal states collapse to DISCONNECTED.
            normalized = STATE_DISCONNECTED;
        }
        writeOwnState(serviceAppContext, normalized);
        requestTileRefresh(serviceAppContext);
    }

    /**
     * Resolves JumpJump's own VPN state across main and :RunCoreLibDaemon processes by combining:
     * 1. Own service liveness (prevents attributing another VPN app's TRANSPORT_VPN to JumpJump),
     * 2. Persisted atomic state recorded by JumpJump's own state machine (distinguishes CONNECTING/DISCONNECTING),
     * 3. ConnectivityManager TRANSPORT_VPN capability (confirms a live tunnel interface exists).
     */
    public static String getOwnVpnState(Context context) {
        if (context == null || !isOwnVpnServiceRunning(context)) {
            return STATE_DISCONNECTED;
        }
        String recorded = readOwnState(context);
        boolean vpnTransport = hasVpnTransport(context);
        if (STATE_CONNECTED.equals(recorded)) {
            return vpnTransport ? STATE_CONNECTED : STATE_CONNECTING;
        }
        if (STATE_DISCONNECTING.equals(recorded)) {
            return STATE_DISCONNECTING;
        }
        if (STATE_CONNECTING.equals(recorded)) {
            return STATE_CONNECTING;
        }
        return STATE_DISCONNECTED;
    }

    private static void writeOwnState(Context context, String state) {
        if (context == null || state == null) {
            return;
        }
        File dir = context.getFilesDir();
        if (dir == null) {
            return;
        }
        File target = new File(dir, STATE_FILE_NAME);
        File tmp = new File(dir, STATE_FILE_NAME + ".tmp");
        try {
            byte[] data = (state + "\n" + Process.myPid() + "\n" + System.currentTimeMillis()).getBytes(StandardCharsets.UTF_8);
            try (FileOutputStream fos = new FileOutputStream(tmp, false)) {
                fos.write(data);
            }
            if (!tmp.renameTo(target)) {
                try (FileOutputStream fos = new FileOutputStream(target, false)) {
                    fos.write(data);
                }
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        } catch (Throwable t) {
            Log.w(TAG, "writeOwnState failed: " + t.getClass().getSimpleName());
        }
    }

    private static String readOwnState(Context context) {
        File dir = context.getFilesDir();
        if (dir == null) {
            return STATE_DISCONNECTED;
        }
        File file = new File(dir, STATE_FILE_NAME);
        if (!file.isFile()) {
            return STATE_DISCONNECTED;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line == null) {
                return STATE_DISCONNECTED;
            }
            String s = line.trim();
            if (STATE_CONNECTED.equals(s) || STATE_CONNECTING.equals(s) || STATE_DISCONNECTING.equals(s)) {
                return s;
            }
            return STATE_DISCONNECTED;
        } catch (Throwable t) {
            Log.w(TAG, "readOwnState failed: " + t.getClass().getSimpleName());
            return STATE_DISCONNECTED;
        }
    }

    private static void requestTileRefresh(Context context) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return;
        }
        try {
            TileService.requestListeningState(context, new ComponentName(context, TILE_SERVICE_CLASS));
        } catch (Throwable ignored) {
        }
    }

    private VpnStateBridge() {
    }

    /**
     * Invokes JumpJump's stopVpn(Context, int) helper dynamically across app versions
     * (e.g. h.y0 in 3.6.5, h.G0 in 3.6.6).
     */
    public static boolean stopVpn(Context context) {
        if (context == null) {
            return false;
        }
        try {
            Class<?> helperClass = Class.forName(VPN_HELPER_CLASS);
            Object instance = null;
            for (Field f : helperClass.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) && f.getType() == helperClass) {
                    f.setAccessible(true);
                    instance = f.get(null);
                    break;
                }
            }
            if (instance == null) {
                return false;
            }
            Method stopMethod = null;
            for (Method m : helperClass.getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers()) || m.getReturnType() != void.class) {
                    continue;
                }
                Class<?>[] params = m.getParameterTypes();
                if (params.length == 2 && params[0] == Context.class && params[1] == int.class) {
                    if (stopMethod != null) {
                        Log.w(TAG, "Ambiguous stopVpn(Context, int) methods in " + VPN_HELPER_CLASS);
                        return false;
                    }
                    stopMethod = m;
                }
            }
            if (stopMethod == null) {
                return false;
            }
            stopMethod.setAccessible(true);
            stopMethod.invoke(instance, context, 0);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "stopVpn failed: " + t.getClass().getSimpleName());
            return false;
        }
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
