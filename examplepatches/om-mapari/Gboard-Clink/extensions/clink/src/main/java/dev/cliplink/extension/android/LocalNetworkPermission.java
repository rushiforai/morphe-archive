package dev.cliplink.extension.android;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

/**
 * Checks the Android local network permission.
 *
 * <p>Android enforces the permission only when both the device API level and the target API
 * level of the app are 37 or higher. In other cases the permission is not needed.
 */
public final class LocalNetworkPermission {
    public static final String NAME = "android.permission.ACCESS_LOCAL_NETWORK";
    private static final int ENFORCEMENT_API = 37;

    private LocalNetworkPermission() {
    }

    /** True when the app may use the local network now. */
    public static boolean isGranted(Context context) {
        if (context == null) {
            return false;
        }
        try {
            if (isRequired(Build.VERSION.SDK_INT, context.getApplicationInfo().targetSdkVersion)) {
                return context.checkSelfPermission(NAME) == PackageManager.PERMISSION_GRANTED;
            }
            return true;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    static boolean isRequired(int platformSdk, int targetSdk) {
        return Math.min(platformSdk, targetSdk) >= ENFORCEMENT_API;
    }
}
