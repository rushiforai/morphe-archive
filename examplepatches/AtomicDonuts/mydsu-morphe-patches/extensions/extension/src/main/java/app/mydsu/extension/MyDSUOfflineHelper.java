package app.mydsu.extension;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.system.Os;

/**
 * Runtime hook invoked from MainActivity / FlutterActivity lifecycle methods.
 * Sets POSIX environment proxy variables (read by Dart AOT HttpClient.findProxyFromEnvironment)
 * and JVM system proxy properties when launched in offline QR mode, or clears them on normal launch.
 */
@SuppressWarnings("unused")
public final class MyDSUOfflineHelper {
    public static final String ACTION_QR_OFFLINE = "com.ristocloudgroup.mydsu.action.QR_OFFLINE";
    public static final String ACTION_SHOW_QR = "com.ristocloudgroup.mydsu.ACTION_SHOW_QR";
    public static final String EXTRA_FORCE_OFFLINE = "FORCE_OFFLINE";

    private static final String LOOPBACK_PROXY = "127.0.0.1:9999";
    private static final String LOOPBACK_HOST = "127.0.0.1";
    private static final String LOOPBACK_PORT = "9999";
    private static final long AUTO_CLICK_INITIAL_DELAY_MS = 350L;
    private static Boolean sLastOfflineMode = null;

    private MyDSUOfflineHelper() {
    }

    public static boolean isOfflineLaunch(Activity activity, Intent intent) {
        if (activity != null && activity.getClass().getName().endsWith("QRMensaLauncher")) {
            return true;
        }
        if (intent == null) {
            return false;
        }
        String action = intent.getAction();
        if (ACTION_QR_OFFLINE.equals(action) || ACTION_SHOW_QR.equals(action)) {
            return true;
        }
        if (intent.getComponent() != null
                && intent.getComponent().getClassName().endsWith("QRMensaLauncher")) {
            return true;
        }
        if (intent.getBooleanExtra(EXTRA_FORCE_OFFLINE, false)) {
            return true;
        }
        Bundle extras = intent.getExtras();
        if (extras != null && extras.containsKey(EXTRA_FORCE_OFFLINE)) {
            Object raw = extras.get(EXTRA_FORCE_OFFLINE);
            return "true".equalsIgnoreCase(String.valueOf(raw));
        }
        return false;
    }

    public static void applyOfflineProxy(boolean enable) {
        if (enable) {
            System.setProperty("http.proxyHost", LOOPBACK_HOST);
            System.setProperty("http.proxyPort", LOOPBACK_PORT);
            System.setProperty("https.proxyHost", LOOPBACK_HOST);
            System.setProperty("https.proxyPort", LOOPBACK_PORT);

            try {
                Os.setenv("http_proxy", LOOPBACK_PROXY, true);
                Os.setenv("https_proxy", LOOPBACK_PROXY, true);
                Os.setenv("HTTP_PROXY", LOOPBACK_PROXY, true);
                Os.setenv("HTTPS_PROXY", LOOPBACK_PROXY, true);
                Os.setenv("all_proxy", LOOPBACK_PROXY, true);
                Os.setenv("ALL_PROXY", LOOPBACK_PROXY, true);
                Os.unsetenv("no_proxy");
                Os.unsetenv("NO_PROXY");
            } catch (Throwable ignored) {
            }
        } else {
            System.clearProperty("http.proxyHost");
            System.clearProperty("http.proxyPort");
            System.clearProperty("https.proxyHost");
            System.clearProperty("https.proxyPort");

            try {
                Os.unsetenv("http_proxy");
                Os.unsetenv("https_proxy");
                Os.unsetenv("HTTP_PROXY");
                Os.unsetenv("HTTPS_PROXY");
                Os.unsetenv("all_proxy");
                Os.unsetenv("ALL_PROXY");
            } catch (Throwable ignored) {
            }
        }
    }

    private static void scheduleAutoClick(Activity activity) {
        if (activity == null) {
            return;
        }
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new AutoClickRunnable(activity, handler), AUTO_CLICK_INITIAL_DELAY_MS);
    }

    public static void onActivityCreate(Activity activity) {
        Intent intent = activity != null ? activity.getIntent() : null;
        boolean offline = isOfflineLaunch(activity, intent);
        sLastOfflineMode = offline;
        applyOfflineProxy(offline);
        if (offline) {
            scheduleAutoClick(activity);
        }
    }

    public static void onActivityNewIntent(Activity activity, Intent intent) {
        if (activity == null) {
            return;
        }
        if (intent != null) {
            activity.setIntent(intent);
        }
        Intent effective = intent != null ? intent : activity.getIntent();
        boolean offline = isOfflineLaunch(activity, effective);
        applyOfflineProxy(offline);
        if (sLastOfflineMode != null && sLastOfflineMode != offline) {
            sLastOfflineMode = offline;
            activity.recreate();
        }
    }

    public static void onActivityPostResume(Activity activity) {
        Intent intent = activity != null ? activity.getIntent() : null;
        boolean offline = isOfflineLaunch(activity, intent);
        applyOfflineProxy(offline);
    }
}
