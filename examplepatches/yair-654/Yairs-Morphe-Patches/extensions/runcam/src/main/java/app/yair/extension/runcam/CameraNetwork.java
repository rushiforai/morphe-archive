package app.yair.extension.runcam;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.DhcpInfo;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.RouteInfo;
import android.net.wifi.WifiManager;
import android.os.Build;

import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * Lets the app find and use the camera without the location permission.
 *
 * Android hides the Wi-Fi name from apps without location permission. The app checks that name in two
 * places: the Scope Cam 2S path wants a name containing "SC2S", and the Helmetcam2 path (Bluetooth) wants
 * the exact name the camera sent over Bluetooth. Instead of the hidden name, this checks the Wi-Fi's
 * gateway address: a RunCam's own Wi-Fi always uses 192.168.1.1. When the phone is on the camera's Wi-Fi,
 * it reports the name the app expects.
 *
 * It also keeps the app's traffic on the camera's Wi-Fi, which has no internet. The Helmetcam2 path already
 * does that itself (plugin_wifi_connect); for the other path this class does it, and it only ever undoes
 * a lock it made itself.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class CameraNetwork {
    /** 192.168.1.1, as Android stores it in DhcpInfo (lowest byte first). */
    private static final int CAMERA_IP_INT = 0x0101a8c0;
    private static final String CAMERA_IP = "192.168.1.1";

    /** The Scope Cam 2S path enables its camera screens when the Wi-Fi name contains this. */
    private static final String SCOPE_CAM_NAME = "SC2S";

    /** The camera Wi-Fi name the app asked to join (Helmetcam2 path, read from the camera over Bluetooth). */
    private static volatile String joinedCameraName;

    /** Android answered that it joined that Wi-Fi. */
    private static volatile boolean joinedCamera;

    /** That Wi-Fi, when CameraJoin joined it. */
    private static volatile Network joinedNetwork;

    /** The Wi-Fi this class locked the app to, or null. */
    private static Network lockedByUs;
    private static String lastReport;

    private CameraNetwork() {
    }

    // region Hooks

    /** network_info_plus NetworkInfo.getWifiName(). Also manages the Wi-Fi lock. */
    public static String wifiName(String original, WifiManager wifiManager, ConnectivityManager connectivityManager) {
        try {
            Match match = findCamera(wifiManager, connectivityManager);
            updateLock(connectivityManager, match);
            return report("Wi-Fi name check", original, match.found);
        } catch (Throwable ignored) {
            return original;
        }
    }

    /** plugin_wifi_connect PluginWifiConnectPlugin.getSSID(). */
    public static String pluginWifiName(String original, Context context) {
        try {
            WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            ConnectivityManager connectivityManager =
                    (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            return report("Joined Wi-Fi check", original, findCamera(wifiManager, connectivityManager).found);
        } catch (Throwable ignored) {
            return original;
        }
    }

    /** plugin_wifi_connect onMethodCall(): remembers the camera Wi-Fi name the app asks to join. */
    public static void wifiConnectCall(Object methodCall) {
        try {
            String method = FlutterCall.method(methodCall);
            if (method != null && method.toLowerCase().contains("connect") && !"disconnect".equals(method)) {
                String name = FlutterCall.argument(methodCall, "ssid");
                if (name != null) joinedCameraName = name;
                joinedCamera = false;
                joinedNetwork = null;
                ConnectionLog.add("Wi-Fi: joining camera Wi-Fi \"" + name + "\"");
            } else if ("disconnect".equals(method)) {
                joinedCameraName = null;
                joinedCamera = false;
                joinedNetwork = null;
                ConnectionLog.add("Wi-Fi: leaving camera Wi-Fi");
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * wifi_iot loadWifiList(): one made-up network, in the plugin's own format. The app only checks that the list
     * isn't empty.
     */
    public static String wifiList() {
        return "[{\"SSID\":\"camera\",\"BSSID\":\"00:00:00:00:00:00\",\"capabilities\":\"\","
                + "\"frequency\":0,\"level\":0,\"timestamp\":0}]";
    }

    /** plugin_wifi_connect: Android's answer to the join request. */
    public static void wifiJoinAnswered(boolean joined) {
        joinedCamera = joined;
        ConnectionLog.add(joined ? "Wi-Fi: joined the camera's Wi-Fi" : "Wi-Fi: could NOT join the camera's Wi-Fi");
    }

    // endregion

    private static String report(String step, String original, boolean onCamera) {
        boolean nameHidden = original == null || original.isEmpty() || original.contains("unknown ssid");
        String result = original;
        if (onCamera && nameHidden) {
            String joined = joinedCameraName;
            // Same format Android uses: the name in quotes.
            result = joined != null ? "\"" + joined + "\"" : SCOPE_CAM_NAME;
        }
        String line = step + ": " + (onCamera ? "camera found at " + CAMERA_IP + ", name " + result : "not on a camera's Wi-Fi");
        synchronized (CameraNetwork.class) {
            if (!line.equals(lastReport)) {
                lastReport = line;
                ConnectionLog.add(line);
            }
        }
        return result;
    }

    /** Locks the app to the camera's Wi-Fi, and only ever undoes a lock made here (not the join plugin's own). */
    private static synchronized void updateLock(ConnectivityManager connectivityManager, Match match) {
        if (connectivityManager == null) return;
        Network bound = connectivityManager.getBoundNetworkForProcess();
        if (lockedByUs != null && !lockedByUs.equals(bound)) lockedByUs = null; // Someone else changed the lock.
        if (lockedByUs != null && !lockedByUs.equals(match.lockTo)) {
            connectivityManager.bindProcessToNetwork(null);
            lockedByUs = null;
            bound = null;
            ConnectionLog.add("Camera's Wi-Fi gone, lock released");
        }
        if (match.lockTo != null && bound == null) {
            if (connectivityManager.bindProcessToNetwork(match.lockTo)) {
                lockedByUs = match.lockTo;
                ConnectionLog.add("App locked to the camera's Wi-Fi");
            } else {
                ConnectionLog.add("Android refused to lock the app to the camera's Wi-Fi");
            }
        }
    }

    /** found: the phone is on a camera's Wi-Fi. lockTo: that Wi-Fi, or null when it isn't certain which one it is. */
    private static final class Match {
        final boolean found;
        final Network lockTo;

        Match(boolean found, Network lockTo) {
            this.found = found;
            this.lockTo = lockTo;
        }
    }

    /**
     * Looks at every Wi-Fi, because a phone can be on the home Wi-Fi and the camera's at the same time. Many home
     * routers also use 192.168.1.1, so a Wi-Fi Android found no internet on is taken before one that has internet.
     */
    /** CameraJoin put the app on the camera's Wi-Fi. */
    static void joinedCamera(String name, Network network) {
        joinedCameraName = name;
        joinedNetwork = network;
        joinedCamera = true;
    }

    /**
     * The camera's Wi-Fi when the phone is on it without the join popup. Many home routers use the camera's address
     * too, so the camera's own ports decide. Not on the main thread.
     */
    static Network findByHand(ConnectivityManager connectivityManager) {
        for (Network network : connectivityManager.getAllNetworks()) {
            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
            if (capabilities == null || !capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) continue;
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) continue;
            if (!hasCameraAddress(connectivityManager.getLinkProperties(network))) continue;
            boolean hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
            if (answersLikeCamera(network, hasInternet)) return network;
            // Android may be keeping the app off this Wi-Fi, so it can't check. CameraJoin tells the user then.
            if (!hasInternet && whyBlocked(network) != null) return network;
        }
        return null;
    }

    /**
     * The app controls the camera on port 8080. A router can have that open too, so on a Wi-Fi with internet one more of
     * the camera's ports has to answer: file downloads (21) or live view (554).
     */
    static boolean answersLikeCamera(Network network, boolean hasInternet) {
        return opens(network, 8080) && (!hasInternet || opens(network, 21) || opens(network, 554));
    }

    /** Android's reason for not letting the app use a Wi-Fi, or null when it may. */
    static String whyBlocked(Network network) {
        try (DatagramSocket socket = new DatagramSocket()) {
            network.bindSocket(socket);
            return null;
        } catch (Throwable refused) {
            return String.valueOf(refused.getMessage());
        }
    }

    /** Whether the camera answers without choosing its Wi-Fi, as when it is the phone's only connection. */
    static boolean cameraAnswers() {
        return opens(null, 8080);
    }

    private static boolean opens(Network network, int port) {
        try (Socket socket = network == null ? new Socket() : network.getSocketFactory().createSocket()) {
            socket.connect(new InetSocketAddress(CAMERA_IP, port), 1500);
            return true;
        } catch (Throwable closed) {
            return false;
        }
    }

    private static Match findCamera(WifiManager wifiManager, ConnectivityManager connectivityManager) {
        Network noInternet = null;
        boolean withInternet = false;
        int wifiCount = 0;
        if (connectivityManager != null) {
            Network joined = !joinedCamera ? null
                    : joinedNetwork != null ? joinedNetwork : connectivityManager.getBoundNetworkForProcess();
            for (Network network : connectivityManager.getAllNetworks()) {
                NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
                if (capabilities == null || !capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) continue;
                if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) continue;
                wifiCount++;
                // The Wi-Fi the app just joined for the camera, whatever address it uses: the join plugin locks to it.
                if (network.equals(joined) && !network.equals(lockedByUs)) return new Match(true, network);
                if (!hasCameraAddress(connectivityManager.getLinkProperties(network))) continue;
                // A Wi-Fi the app itself joined never has the "internet" mark on Android 10+.
                if (!capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                    return new Match(true, network);
                }
                if (capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) {
                    withInternet = true;
                } else if (noInternet == null) {
                    noInternet = network;
                }
            }
        }
        // Helmetcam2: the app joins the Wi-Fi itself, so on Android 10+ anything that got this far is another Wi-Fi.
        if (joinedCameraName != null && Build.VERSION.SDK_INT >= 29 && wifiCount > 0) return new Match(false, null);
        if (noInternet != null) return new Match(true, noInternet);
        // With Android's internet check turned off (possible on GrapheneOS), every Wi-Fi counts as having internet,
        // so this can be the camera or a home router: use it, but don't lock the app to it.
        if (withInternet) return new Match(true, null);
        if (wifiManager != null) {
            DhcpInfo dhcp = wifiManager.getDhcpInfo();
            if (dhcp != null && (dhcp.gateway == CAMERA_IP_INT || dhcp.serverAddress == CAMERA_IP_INT)) {
                return new Match(true, null);
            }
        }
        return new Match(false, null);
    }

    private static boolean hasCameraAddress(LinkProperties properties) {
        if (properties == null) return false;
        if (Build.VERSION.SDK_INT >= 30 && isCameraAddress(properties.getDhcpServerAddress())) return true;
        for (RouteInfo route : properties.getRoutes()) {
            if (route.hasGateway() && isCameraAddress(route.getGateway())) return true;
        }
        return false;
    }

    private static boolean isCameraAddress(InetAddress address) {
        return address != null && CAMERA_IP.equals(address.getHostAddress());
    }
}
