/*
 * Based on GmsCoreSupport.java from https://github.com/zahid450/zee-morphe-patches (GPLv3), which is a
 * rewrite of app.morphe.extension.shared.patches.GmsCoreSupportPatch:
 *
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 *
 * Modified: checks for Morphe MicroG 8 (app.morphe.android.gms), and only when the user logs in with Google.
 */
package app.markgyoni.extension.beeper;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

/** The "Google login" patch calls this from the app code. */
@SuppressWarnings("unused")
public final class MicroGPatch {
    private static final String TAG = "MorpheMicroG";

    private static final String MICROG_PACKAGE = "app.morphe.android.gms";
    /** MicroG 7 and older. The patched app cannot use it. */
    private static final String OLD_MICROG_PACKAGE = "app.revanced.android.gms";

    private static final String DOWNLOAD_URL = "https://github.com/MorpheApp/MicroG-RE/releases/latest";

    private MicroGPatch() {
    }

    /**
     * Called when a Google login starts. Tells the user if MicroG is missing. Never throws.
     *
     * @param context null when the app continues a login that already started.
     */
    public static void checkMicroG(Context context) {
        if (context == null) {
            return;
        }
        try {
            PackageManager packageManager = context.getPackageManager();
            if (isEnabled(packageManager, MICROG_PACKAGE)) {
                return;
            }
            String message = isEnabled(packageManager, OLD_MICROG_PACKAGE)
                    ? "Google login needs MicroG 8 or newer. Your MicroG is too old."
                    : "Google login needs MicroG 8 or newer, which is not installed.";
            Context appContext = context.getApplicationContext();
            new Handler(Looper.getMainLooper()).post(() -> {
                Toast.makeText(appContext, message, Toast.LENGTH_LONG).show();
                try {
                    appContext.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DOWNLOAD_URL))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                } catch (Exception exception) {
                    Log.e(TAG, "Could not open " + DOWNLOAD_URL, exception);
                }
            });
        } catch (Throwable throwable) {
            Log.e(TAG, "Could not check MicroG", throwable);
        }
    }

    private static boolean isEnabled(PackageManager packageManager, String packageName) {
        try {
            return packageManager.getApplicationInfo(packageName, 0).enabled;
        } catch (PackageManager.NameNotFoundException exception) {
            return false;
        }
    }
}
