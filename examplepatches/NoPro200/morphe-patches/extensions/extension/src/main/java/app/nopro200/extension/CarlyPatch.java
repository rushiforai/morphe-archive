package app.nopro200.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;

/** Called from the patched license checks instead of the original implementation. */
public final class CarlyPatch {
    private static final String GMS_CORE_PACKAGE = "app.revanced.android.gms";

    private CarlyPatch() {}

    public static boolean isPremium() {
        return true;
    }

    /**
     * Injected at the start of the launcher activity.
     *
     * The patch makes every Play Services availability check report success, so the app no longer
     * notices on its own when GmsCore is missing. This restores the warning.
     */
    public static void checkGmsCore(Activity activity) {
        if (isGmsCoreInstalled(activity)) {
            return;
        }

        // The activity is still being created at the injection point, so wait for it to settle.
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (activity.isFinishing()) {
                return;
            }

            new AlertDialog.Builder(activity)
                    .setTitle("GmsCore not installed")
                    .setMessage(
                            "Google sign-in needs GmsCore (microG). Install it, then reopen the app.")
                    .setPositiveButton("OK", null)
                    .show();
        }, 100);
    }

    private static boolean isGmsCoreInstalled(Activity activity) {
        try {
            activity.getPackageManager().getPackageInfo(GMS_CORE_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }
}
