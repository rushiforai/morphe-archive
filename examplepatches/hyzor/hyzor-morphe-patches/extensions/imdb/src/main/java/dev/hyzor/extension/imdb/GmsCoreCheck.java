/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3. The package moved from app.jofslash.extension.imdb to
 * dev.hyzor.extension.imdb.
 */

package dev.hyzor.extension.imdb;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Used by the GmsCore support patch. Signing in with Google goes through Morphe MicroG,
 * so tell the user when it is missing.
 */
@SuppressWarnings("unused")
public final class GmsCoreCheck {
    private static final String TAG = "GmsCoreCheck";
    private static final String GMS_CORE_PACKAGE = "app.morphe.android.gms";
    /** SHA-256 of the official Morphe MicroG signing certificate. */
    private static final String GMS_CORE_SIGNATURE_SHA256 =
            "0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7";
    private static final String PREFERENCES = "hyzor_imdb_gmscore";
    /**
     * Named after the package: builds for MicroG-RE 7 used "told_missing", and a value left by one
     * must not hide the message about the new package.
     */
    private static final String TOLD = "told_missing_" + GMS_CORE_PACKAGE;
    private static final String MESSAGE =
            "Install Morphe MicroG 8 to sign in to IMDb with Google and get notifications.";

    private GmsCoreCheck() {
    }

    public static void check(Context context) {
        try {
            final Context app = context.getApplicationContext() != null
                    ? context.getApplicationContext() : context;
            final SharedPreferences preferences =
                    app.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            if (isInstalled(app)) {
                // Installed: say it again if it goes missing later.
                if (preferences.getBoolean(TOLD, false)) preferences.edit().remove(TOLD).apply();
                return;
            }
            // Already warned while Morphe MicroG was missing: stay quiet.
            if (preferences.getBoolean(TOLD, false)) return;

            if (!(app instanceof Application)) {
                showWarning(app, preferences);
                return;
            }

            // Background starts may not be allowed to show a toast (and must not consume the
            // one-time warning). Wait for the first activity to come to the foreground.
            final Application application = (Application) app;
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityResumed(Activity activity) {
                    application.unregisterActivityLifecycleCallbacks(this);
                    if (isInstalled(application)) {
                        preferences.edit().remove(TOLD).apply();
                    } else {
                        showWarning(application, preferences);
                    }
                }

                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                }

                @Override
                public void onActivityStarted(Activity activity) {
                }

                @Override
                public void onActivityPaused(Activity activity) {
                }

                @Override
                public void onActivityStopped(Activity activity) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
                }

                @Override
                public void onActivityDestroyed(Activity activity) {
                }
            });
        } catch (Throwable error) {
            // Never break the app start; log instead of swallowing silently.
            Log.w(TAG, "Morphe MicroG check failed", error);
        }
    }

    /** Present only when the package uses the official Morphe MicroG signing certificate. */
    @SuppressWarnings("deprecation")
    private static boolean isInstalled(Context app) {
        try {
            PackageInfo info = app.getPackageManager().getPackageInfo(
                    GMS_CORE_PACKAGE, PackageManager.GET_SIGNATURES);
            Signature[] signatures = info.signatures;
            if (signatures == null) return false;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (Signature signature : signatures) {
                if (GMS_CORE_SIGNATURE_SHA256.equals(hex(digest.digest(signature.toByteArray())))) {
                    return true;
                }
            }
            return false;
        } catch (PackageManager.NameNotFoundException | NoSuchAlgorithmException missing) {
            return false;
        }
    }

    private static String hex(byte[] bytes) {
        StringBuilder out = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            out.append(Character.forDigit((value >> 4) & 0xf, 16));
            out.append(Character.forDigit(value & 0xf, 16));
        }
        return out.toString();
    }

    private static void showWarning(Context app, SharedPreferences preferences) {
        preferences.edit().putBoolean(TOLD, true).apply();
        Toast.makeText(app, MESSAGE, Toast.LENGTH_LONG).show();
    }
}
