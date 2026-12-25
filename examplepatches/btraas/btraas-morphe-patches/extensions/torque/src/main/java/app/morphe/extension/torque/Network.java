package app.morphe.extension.torque;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.webkit.WebView;

import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpUriRequest;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

/**
 * Every network call of the app goes through this class, which the network patches enforce:
 * <ul>
 *     <li>"Disable network": only addresses on the local network, such as a Wi-Fi OBD adapter.</li>
 *     <li>"Disable telemetry": also OpenStreetMap, the webserver the user entered for web upload, and
 *     the theme list and theme downloads while the theme screen is open. Never Torque's own sites
 *     otherwise.</li>
 * </ul>
 * A blocked call fails with an IOException, which the app already handles as a connection problem.
 */
@SuppressWarnings("unused")
public final class Network {
    private static final String TAG = "morphe: torque";

    private static final String THEME_ACTIVITY = "org.prowl.torque.theme.ThemeManagement";

    /** Torque's own settings file, which holds the web upload URL. */
    private static final String PREFERENCES = "org.prowl.torque.Torque";
    private static final String UPLOAD_URL = "uploadUrl";
    private static final String UPLOAD_ENABLED = "uploadToServer";

    private static final String[] OFFICIAL_DOMAINS = {"torque-bhp.com", "ian-hawkins.com"};
    private static final String[] OPENSTREETMAP_DOMAINS = {"openstreetmap.org", "openstreetmap.de", "openstreetmap.nl"};

    /** The theme list. Torque picks one of these hosts at random. */
    private static final Pattern THEME_LIST_HOST = Pattern.compile("themes\\d*\\.torque-bhp\\.com");
    /** Hosts that the theme list links to for previews and downloads. */
    private static final String[] THEME_FILE_DOMAINS = {"adwheelerphotography.com"};

    private static final Pattern IPV4 = Pattern.compile("\\d{1,3}(\\.\\d{1,3}){3}");

    private static final AtomicInteger openThemeScreens = new AtomicInteger();
    private static final Set<String> loggedHosts = Collections.synchronizedSet(new HashSet<>());
    private static volatile Context context;
    private static boolean registered;

    private Network() {
    }

    private static boolean isActive() {
        return DisableTelemetryPatch.isPatchIncluded() || DisableNetworkPatch.isPatchIncluded();
    }

    static void onMainCreated(Activity activity) {
        context = activity.getApplicationContext();
        if (!isActive()) return;

        if (DisableTelemetryPatch.isPatchIncluded()) clearOfficialUploadUrl(context);
        trackThemeScreen(activity.getApplication());
    }

    /**
     * Without this patch web upload goes to Torque's servers by default. Clears that, so the user
     * has to enter a webserver before turning web upload on.
     */
    private static void clearOfficialUploadUrl(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        String url = preferences.getString(UPLOAD_URL, "");
        if (url.isEmpty() || isOfficial(hostOf(url))) {
            preferences.edit().putString(UPLOAD_URL, "").putBoolean(UPLOAD_ENABLED, false).apply();
        }
    }

    private static synchronized void trackThemeScreen(Application application) {
        if (registered) return;
        registered = true;

        application.registerActivityLifecycleCallbacks(new ActivityCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
                if (THEME_ACTIVITY.equals(activity.getClass().getName())) openThemeScreens.incrementAndGet();
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                if (THEME_ACTIVITY.equals(activity.getClass().getName())) {
                    openThemeScreens.updateAndGet(count -> Math.max(0, count - 1));
                }
            }
        });
    }

    // region Injection points, which replace the app's own calls.

    public static URLConnection openConnection(URL url) throws IOException {
        check(url.getHost(), url.getPath());
        return url.openConnection();
    }

    public static URLConnection openConnection(URL url, Proxy proxy) throws IOException {
        check(url.getHost(), url.getPath());
        return url.openConnection(proxy);
    }

    private static final String OPENSTREETMAP_USER_AGENT = "TorquePro/1.8.202 (Morphe patches; Android)";

    public static HttpResponse execute(HttpClient client, HttpUriRequest request) throws IOException {
        URI uri = request.getURI();
        String host = uri == null ? null : uri.getHost();
        check(host, uri == null ? null : uri.getRawPath());
        // OpenStreetMap asks apps to say who they are, and may block the HTTP library's default.
        if (host != null && inDomains(host.toLowerCase(Locale.ROOT), OPENSTREETMAP_DOMAINS) && !request.containsHeader("User-Agent")) {
            request.setHeader("User-Agent", OPENSTREETMAP_USER_AGENT);
        }
        return client.execute(request);
    }

    public static void connect(Socket socket, SocketAddress address) throws IOException {
        check(address);
        socket.connect(address);
    }

    public static void connect(Socket socket, SocketAddress address, int timeout) throws IOException {
        check(address);
        socket.connect(address, timeout);
    }

    /** Replaces new Socket(host, port), which connects at once. Checks before the host is looked up. */
    public static void connect(Socket socket, String host, int port) throws IOException {
        check(host == null ? "localhost" : host, null);
        socket.connect(new InetSocketAddress(host, port));
    }

    public static void send(DatagramSocket socket, DatagramPacket packet) throws IOException {
        InetAddress address = packet.getAddress() != null ? packet.getAddress() : socket.getInetAddress();
        if (isActive() && (address == null || !isLocal(address))) {
            throw blocked(address == null ? null : address.getHostAddress());
        }
        socket.send(packet);
    }

    public static void loadUrl(WebView view, String url) {
        Uri uri = Uri.parse(url);
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if (isActive() && (scheme.equals("http") || scheme.equals("https")) && !isAllowed(uri.getHost(), uri.getPath())) {
            log(uri.getHost());
            view.loadUrl("about:blank");
            return;
        }
        view.loadUrl(url);
    }

    // endregion

    private static void check(SocketAddress address) throws IOException {
        if (!isActive()) return;
        if (!(address instanceof InetSocketAddress)) throw blocked(String.valueOf(address));

        InetSocketAddress socketAddress = (InetSocketAddress) address;
        InetAddress resolved = socketAddress.getAddress();
        if (resolved != null && isLocal(resolved)) return;
        check(socketAddress.getHostString(), null);
    }

    private static void check(String host, String path) throws IOException {
        if (isActive() && !isAllowed(host, path)) throw blocked(host);
    }

    private static IOException blocked(String host) {
        log(host);
        return new IOException("Blocked by Morphe: " + host);
    }

    private static void log(String host) {
        if (loggedHosts.add(String.valueOf(host))) Log.i(TAG, "Blocked network access to " + host);
    }

    static boolean isAllowed(String host, String path) {
        if (host == null || host.isEmpty()) return false;
        host = host.toLowerCase(Locale.ROOT);
        if (host.startsWith("[") && host.endsWith("]")) host = host.substring(1, host.length() - 1);
        if (host.endsWith(".")) host = host.substring(0, host.length() - 1);

        if (isLocalHost(host)) return true;
        if (DisableNetworkPatch.isPatchIncluded()) return false;

        boolean themeScreenOpen = openThemeScreens.get() > 0;
        if (isOfficial(host)) return themeScreenOpen && THEME_LIST_HOST.matcher(host).matches();
        if (themeScreenOpen && inDomains(host, THEME_FILE_DOMAINS)) return true;
        // The OpenStreetMap API is only used to upload tracks.
        if (inDomains(host, OPENSTREETMAP_DOMAINS)) return path == null || !path.startsWith("/api/");
        return host.equals(customUploadHost());
    }

    /** The host of the webserver the user entered for web upload, if any. */
    private static String customUploadHost() {
        Context context = context();
        if (context == null) return null;
        String host = hostOf(context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(UPLOAD_URL, ""));
        return host == null || isOfficial(host) ? null : host;
    }

    static Context context() {
        if (context != null) return context;
        // Torque can start in the background on boot, before the main screen.
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (application instanceof Context) context = (Context) application;
        } catch (Exception ex) {
            Log.e(TAG, "Could not get the app context", ex);
        }
        return context;
    }

    private static String hostOf(String url) {
        if (url == null) return null;
        String host = Uri.parse(url.trim()).getHost();
        return host == null ? null : host.toLowerCase(Locale.ROOT);
    }

    private static boolean isOfficial(String host) {
        return host != null && inDomains(host, OFFICIAL_DOMAINS);
    }

    private static boolean inDomains(String host, String[] domains) {
        for (String domain : domains) {
            if (host.equals(domain) || host.endsWith("." + domain)) return true;
        }
        return false;
    }

    /** Only addresses written as numbers, so that checking a name never looks it up. */
    private static boolean isLocalHost(String host) {
        if (host.equals("localhost")) return true;
        if (!IPV4.matcher(host).matches() && !host.contains(":")) return false;
        try {
            return isLocal(InetAddress.getByName(host));
        } catch (IOException ex) {
            return false;
        }
    }

    private static boolean isLocal(InetAddress address) {
        if (address.isLoopbackAddress() || address.isSiteLocalAddress() || address.isLinkLocalAddress()
                || address.isAnyLocalAddress() || address.isMulticastAddress()) {
            return true;
        }
        byte[] bytes = address.getAddress();
        // Broadcast, used to find Wi-Fi adapters.
        if (bytes.length == 4 && bytes[0] == -1 && bytes[1] == -1 && bytes[2] == -1 && bytes[3] == -1) return true;
        // IPv6 unique local addresses, fc00::/7.
        return bytes.length == 16 && (bytes[0] & 0xFE) == 0xFC;
    }

    /** Lifecycle callbacks that do nothing unless overridden. */
    abstract static class ActivityCallbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle state) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityResumed(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle state) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }
    }
}
