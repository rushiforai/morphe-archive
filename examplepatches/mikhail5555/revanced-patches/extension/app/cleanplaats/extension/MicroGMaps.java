package app.cleanplaats.extension;

import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;

/**
 * Lets MicroG-RE draw the maps.
 *
 * The app does not contain the code that draws a Google map, it loads that from Google Play Services. There
 * the certificate of the app is checked against the map key, which fails for a patched app. MicroG-RE has the
 * same code with a map of its own (OpenStreetMap), which needs no key.
 *
 * Follows "Restore location maps via MicroG-RE" from https://github.com/andrewliang25/morphe-patches (GPLv3).
 */
@SuppressWarnings("unused")
public final class MicroGMaps {
    private static final String TAG = "Cleanplaats";

    /** MicroG-RE since version 8, and before that. */
    private static final String[] PACKAGES = {"app.morphe.android.gms", "app.revanced.android.gms"};
    /** SHA-256 of the certificate of the official releases, https://github.com/MorpheApp/MicroG-RE#readme */
    private static final String CERTIFICATE = "0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7";
    private static final int CERT_INPUT_SHA256 = 1;
    /** CONTEXT_INCLUDE_CODE and CONTEXT_IGNORE_SECURITY, needed to load code from another app. */
    private static final int INCLUDE_CODE = 1 | 2;

    private static boolean tried;
    private static Context microG;

    /** Where to load the map code from, or null for Google Play Services as usual. */
    public static synchronized Context getMapsContext(Context context) {
        if (tried || context == null) return microG;
        tried = true;
        for (String name : PACKAGES) {
            try {
                // The code runs inside this app, so it has to be the official MicroG-RE.
                // This is false as well when it is not installed.
                if (!context.getPackageManager().hasSigningCertificate(name, certificate(), CERT_INPUT_SHA256)) continue;

                Context candidate = context.createPackageContext(name, INCLUDE_CODE);
                // Versions before 7 have no maps.
                candidate.getClassLoader().loadClass("com.google.android.gms.maps.internal.CreatorImpl");
                microG = candidate;
                Log.i(TAG, "Maps come from " + name);
                return microG;
            } catch (Throwable e) {
                Log.w(TAG, "No maps in " + name, e);
            }
        }
        Log.i(TAG, "No official MicroG-RE with maps, using Google Play Services");
        return null;
    }

    private static byte[] certificate() {
        byte[] bytes = new byte[CERTIFICATE.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) Integer.parseInt(CERTIFICATE.substring(i * 2, i * 2 + 2), 16);
        }
        return bytes;
    }
}
