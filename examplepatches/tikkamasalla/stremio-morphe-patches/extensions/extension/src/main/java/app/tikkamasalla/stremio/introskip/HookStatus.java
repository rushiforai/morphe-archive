package app.tikkamasalla.stremio.introskip;

import android.app.Activity;
import android.util.Log;

/** Which mod features have no hook in this Stremio version: found while patching, logged at app start, shown in Mod settings. */
public final class HookStatus {
    private static boolean logged;

    private HookStatus() {
    }

    /** "; " separated names; the patch replaces this empty text (HookReport.kt). */
    public static String inactive() {
        return "";
    }

    /** MainActivity.onCreate (called from the patch); Stremio recreates it while starting, one line is enough. */
    public static void onAppStart(Activity activity) {
        if (logged) return;
        logged = true;
        app.tikkamasalla.stremio.oneahead.demux.ChipDsp.prepare(); // SPEED-2: long before the first play
        try {
            String version = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
            Log.i("ModSettings", line(version, inactive()));
        } catch (Throwable t) {
            Log.w("ModSettings", "feature list not logged", t);
        }
    }

    static String line(String version, String inactive) {
        return "Stremio " + version + ": inactive mod features: " + (inactive.isEmpty() ? "none" : inactive);
    }
}
