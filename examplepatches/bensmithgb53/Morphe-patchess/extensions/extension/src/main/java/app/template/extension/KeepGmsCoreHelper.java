package app.template.extension;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

/**
 * Runtime helpers for MicroG RE (app.revanced.android.gms) compatibility in Google Keep.
 */
public final class KeepGmsCoreHelper {

    public static final String GMS_CORE_PACKAGE = "app.revanced.android.gms";
    private static volatile boolean checkedAvailability = false;

    private KeepGmsCoreHelper() {
    }

    /**
     * Returns true when the inspected PackageInfo belongs to MicroG RE so
     * GoogleSignatureVerifier accepts it without Google's signing certificate.
     */
    public static boolean isGmsCorePackage(PackageInfo packageInfo) {
        if (packageInfo == null) {
            return false;
        }
        String pkg = packageInfo.packageName;
        return GMS_CORE_PACKAGE.equals(pkg) || "com.google.android.gms".equals(pkg);
    }

    /**
     * Returns true when MicroG RE (app.revanced.android.gms) is installed and enabled.
     */
    public static boolean isGmsCoreInstalled(Context context) {
        if (context == null) {
            return false;
        }
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(GMS_CORE_PACKAGE, 0);
            return info != null && info.applicationInfo != null && info.applicationInfo.enabled;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Checks once per process whether MicroG RE is installed and notifies the user if missing.
     */
    public static void checkGmsCoreAvailability(Context context) {
        if (checkedAvailability || context == null) {
            return;
        }
        checkedAvailability = true;

        final Context appContext = context.getApplicationContext();
        if (appContext == null) {
            return;
        }

        try {
            appContext.getPackageManager().getPackageInfo(GMS_CORE_PACKAGE, 0);
        } catch (PackageManager.NameNotFoundException e) {
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(
                        appContext,
                        "MicroG RE (" + GMS_CORE_PACKAGE + ") is not installed. Google sign-in requires MicroG RE.",
                        Toast.LENGTH_LONG
                    ).show();
                }
            });
        } catch (Throwable ignored) {
        }
    }
}
