package app.laftel.extension.shared;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;

/** What the patched Laftel version has, where the supported versions differ. */
public final class AppFeatures {

    /** 3.124.0, the last supported version with moments (모먼트). 3.126.0 removed them. */
    private static final long LAST_VERSION_WITH_MOMENTS = 4194491;

    private static volatile Boolean moments;

    private AppFeatures() {
    }

    /** Whether this app version can create moments (the player's "모먼트" button and its editor). */
    public static boolean hasMoments() {
        Boolean known = moments;
        if (known != null) return known;
        Context context = Utils.getContext();
        if (context == null) return true;
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            long code = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
            known = code <= LAST_VERSION_WITH_MOMENTS;
        } catch (Throwable ex) {
            Utils.logException("App version check failure", ex);
            known = true; // Without the button and the editor the moment code finds nothing to act on.
        }
        moments = known;
        return known;
    }
}
