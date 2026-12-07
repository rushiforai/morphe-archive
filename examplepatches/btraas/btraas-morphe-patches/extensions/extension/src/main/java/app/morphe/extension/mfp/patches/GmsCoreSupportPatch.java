package app.morphe.extension.mfp.patches;

import android.content.Context;
import android.content.pm.PackageManager;

/**
 * GmsCore (microG) support: Google sign-in goes through GmsCore, which presents the
 * patched app to Google as the original MyFitnessPal.
 */
@SuppressWarnings("unused")
public final class GmsCoreSupportPatch {
    public static final String GMS_CORE_PACKAGE_NAME = "app.revanced.android.gms";
    public static final String GMS_CORE_DOWNLOAD = "https://morphe.software/microg";

    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    public static boolean isGmsCoreInstalled(Context context) {
        return gmsCoreVersion(context) != null;
    }

    /**
     * MicroG-RE (versions 1 and up) presents the app's original package name to Google for
     * sign-in only since 7.2.1. Without it Google rejects the sign-in. Other GmsCore builds
     * (versions 0.x) are not checked.
     */
    public static boolean isGmsCoreOutdated(Context context) {
        String version = gmsCoreVersion(context);
        if (version == null) return false;
        try {
            String[] parts = version.split("[^0-9]+");
            int major = Integer.parseInt(parts[0]);
            int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            int patch = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
            if (major == 0) return false;
            return major < 7 || (major == 7 && (minor < 2 || (minor == 2 && patch < 1)));
        } catch (Exception ex) {
            return false;
        }
    }

    private static String gmsCoreVersion(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(GMS_CORE_PACKAGE_NAME, 0).versionName;
        } catch (PackageManager.NameNotFoundException ex) {
            return null;
        }
    }
}
