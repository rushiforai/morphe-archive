package app.morphe.extension;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.widget.Toast;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class GmsCore {
    private GmsCore() {}

    // Pin the signing certificate from the tested MicroG-RE 7.6.2 installation.
    // The Maps SDK executes CreatorImpl in Moovit's process.
    private static final String MAPS_SIGNER =
            "0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7";

    @SuppressWarnings("deprecation")
    public static Context mapsContext(Context context) {
        String pkg = "app.revanced.android.gms";
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(pkg, PackageManager.GET_SIGNATURES);
            if (info.applicationInfo == null || !info.applicationInfo.enabled ||
                    info.signatures == null || info.signatures.length != 1) return null;
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(info.signatures[0].toByteArray());
            for (int i = 0; i < digest.length; i++) {
                if ((digest[i] & 255) != Integer.parseInt(MAPS_SIGNER.substring(i * 2, i * 2 + 2), 16)) return null;
            }
            return context.createPackageContext(pkg, Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY);
        } catch (PackageManager.NameNotFoundException | NoSuchAlgorithmException | SecurityException unavailable) {
            return null;
        }
    }

    public static String servicePackage(String action) {
        return "com.google.android.location.internal.GoogleLocationManagerService.START".equals(action)
                ? "com.google.android.gms" : "app.revanced.android.gms";
    }

    // Match the Google services status codes used by the app's service clients.
    public static int availability(Context context, int minimumVersion) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo("app.revanced.android.gms", 0);
            if (info.applicationInfo == null || !info.applicationInfo.enabled) return 3;
            return info.versionCode / 1000 < minimumVersion / 1000 ? 2 : 0;
        } catch (PackageManager.NameNotFoundException missing) {
            return 1;
        }
    }

    public static void check(Context context) {
        if (availability(context, 0) != 0) {
            Toast.makeText(context, "Install or enable ReVanced GmsCore for this Moovit build.", Toast.LENGTH_LONG).show();
        }
    }
}
