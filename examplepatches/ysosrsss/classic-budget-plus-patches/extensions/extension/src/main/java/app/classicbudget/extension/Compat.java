package app.classicbudget.extension;

import android.content.Context;
import android.content.pm.PackageManager;
import android.telephony.TelephonyManager;

/**
 * Runtime part of "Install on Android 14 and newer". With target SDK 24 Android enforces runtime
 * permissions, which the 2016 app never requests: reading the phone ID and the location then
 * throw SecurityException. These helpers return "not available" instead.
 */
@SuppressWarnings("unused")
public final class Compat {
    /** TelephonyManager.getDeviceId() or null when the app may not read it (the app then uses its own ID). */
    public static String deviceId(TelephonyManager manager) {
        try {
            return manager == null ? null : manager.getDeviceId();
        } catch (SecurityException | UnsupportedOperationException e) {
            return null;
        }
    }

    /** The original location helper registers the GPS provider, which needs precise access. */
    public static boolean locationAllowed(Context context) {
        if (context == null) return false;
        return context.checkCallingOrSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * From target SDK 24 Android stops the app when an Intent carries a file:// address. The original opens its
     * licences in its own WebViewActivity with file:///android_asset/licenses.html (Settings → Licences), which then
     * crashed (FileUriExposedException, found by the 1.0.6 monkey runs). The app was built for an older Android that
     * had no such check: drop it again, at the start of Application.onCreate.
     */
    public static void allowFileUris() {
        android.os.StrictMode.setVmPolicy(android.os.StrictMode.VmPolicy.LAX);
    }
}
