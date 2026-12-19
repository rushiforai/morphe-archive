package io.github.wunderwungiel.patches.safeintercom.runtime;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Process;

/** Asks for the Android 17 local network permission once per process, from the launcher activity. */
public final class LocalNetworkPermission {
    private static final String PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK";
    private static final int REQUEST_CODE = 0x4C4E;
    private static volatile boolean asked;

    private LocalNetworkPermission() {
    }

    public static void request(Activity activity) {
        try {
            if (Build.VERSION.SDK_INT < 37 || asked) {
                return;
            }
            if (activity.checkPermission(PERMISSION, Process.myPid(), Process.myUid())
                    == PackageManager.PERMISSION_GRANTED) {
                return;
            }
            asked = true;
            // The build stubs predate API 23; the app's minSdk (29) guarantees the method exists at runtime.
            Activity.class.getMethod("requestPermissions", String[].class, int.class)
                    .invoke(activity, new String[] {PERMISSION}, REQUEST_CODE);
        } catch (Throwable ignored) {
            // Never let the permission prompt crash the app.
        }
    }
}
