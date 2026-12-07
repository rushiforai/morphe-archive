package fr.jakubiak.extension.cloud;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

@SuppressWarnings("unused")
public final class CloudRedirect {
    private static final String PREFERENCES = "rmcloud";
    private static final String ENABLED = "enabled";
    private static final String HOST = "host";
    private static final String PORT = "port";
    private static final String HTTPS = "https";

    private static boolean initialized;

    private CloudRedirect() {
    }

    static final class Config {
        final boolean enabled;
        final String host;
        final int port;
        final boolean https;

        Config(boolean enabled, String host, int port, boolean https) {
            this.enabled = enabled;
            this.host = host;
            this.port = port;
            this.https = https;
        }

        boolean isActive() {
            return enabled && !host.isEmpty() && port > 0 && port <= 65535;
        }

        String baseUrl() {
            String authority = host.contains(":") ? "[" + host + "]" : host;
            return (https ? "https://" : "http://") + authority + ":" + port;
        }
    }

    static Config load(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        return new Config(
                preferences.getBoolean(ENABLED, false),
                preferences.getString(HOST, ""),
                preferences.getInt(PORT, 443),
                preferences.getBoolean(HTTPS, true));
    }

    /** Writes synchronously, because the app process is restarted right afterwards. */
    static boolean save(Context context, Config config) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                .putBoolean(ENABLED, config.enabled)
                .putString(HOST, config.host)
                .putInt(PORT, config.port)
                .putBoolean(HTTPS, config.https)
                .commit();
    }

    /** Injection point: start of MainActivity.onCreate, before Qt is loaded. */
    public static synchronized void init(Context context) {
        if (initialized) return;
        Config config = load(context);
        if (config.isActive()) {
            System.loadLibrary("rmcloud");
            if (!nativeInstall(config.host, config.port, config.https)) {
                // Continuing would silently send the user's data to the official cloud.
                throw new IllegalStateException("Could not redirect to the custom cloud server");
            }
        }
        initialized = true;
    }

    /** Injection point: Qt opening a URL. Sends the pairing page to the custom server. */
    public static String rewriteBrowserUrl(Context context, String url) {
        if (url == null) return null;
        Uri uri = Uri.parse(url);
        if (!"my.remarkable.com".equalsIgnoreCase(uri.getHost()) || !"mobile".equals(uri.getFragment())) {
            return url;
        }
        Config config = load(context);
        return config.isActive() ? config.baseUrl() + "/" : url;
    }

    private static native boolean nativeInstall(String host, int port, boolean https);
}
