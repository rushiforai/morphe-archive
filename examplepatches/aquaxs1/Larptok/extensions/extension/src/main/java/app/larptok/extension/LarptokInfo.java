package app.larptok.extension;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;

/** Versions shown on the Info page and written at the top of exported logs. */
public final class LarptokInfo {
    public static final String VERSION = BuildConfig.LARPTOK_VERSION;

    private LarptokInfo() {
    }

    /** TikTok's own version, e.g. "47.4.3 (2024704030)". */
    public static String tiktokVersion(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            long code = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
            return info.versionName + " (" + code + ")";
        } catch (Throwable t) {
            return "unbekannt";
        }
    }

    public static String androidVersion() {
        return Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")";
    }

    public static String device() {
        return Build.MANUFACTURER + " " + Build.MODEL;
    }

    /** One line per fact, for the head of an exported log. */
    public static String summary(Context context) {
        return "Larptok " + VERSION + "\n"
                + "TikTok " + tiktokVersion(context) + "\n"
                + "Android " + androidVersion() + "\n"
                + "Gerät " + device() + "\n";
    }
}
