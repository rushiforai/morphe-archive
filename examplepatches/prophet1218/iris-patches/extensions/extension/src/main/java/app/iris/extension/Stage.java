package app.iris.extension;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Safety stages: if the glass bar makes Instagram crash, the next start uses a more careful stage
 * (full glass -> no refraction -> off).
 *
 * A stage is only given up for a crash in the patch's own code, or when two starts in a row end
 * within a few seconds (a crash the Java handler cannot see, e.g. in the renderer). A crash of
 * Instagram's own, or closing the app quickly once, no longer counts. A new Instagram version
 * starts again from full glass.
 */
final class Stage {
    static final int FULL = 0;
    static final int NO_LENS = 1;
    static final int OFF = 2;

    // new keys: everyone starts once more from full glass (earlier versions also counted
    // Instagram's own crashes and quick closes, so the glass could switch itself off for good)
    private static final String STAGE = "stage3";
    private static final String RUNNING = "running3";
    private static final String QUICK = "quick3";
    private static final String OURS = "ours3";
    private static final String VERSION = "igver3";

    /** The stage chosen at this process's start (begin() counts only once per process). */
    private static int current = -1;

    private Stage() {}

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences("iris_glass", 0);
    }

    static String name(int s) {
        switch (s) {
            case FULL: return "1 full glass";
            case NO_LENS: return "2 no refraction";
            default: return "3 off";
        }
    }

    static int current(Context c) {
        return prefs(c).getInt(STAGE, FULL);
    }

    private static String version(Context c) {
        try {
            android.content.pm.PackageInfo pi = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            long code = android.os.Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : legacyCode(pi);
            return pi.versionName + "/" + code;
        } catch (Throwable t) {
            return "?";
        }
    }

    @SuppressWarnings("deprecation")
    private static long legacyCode(android.content.pm.PackageInfo pi) {
        return pi.versionCode;
    }

    /** Called at start: if the last run didn't survive, go one stage more careful. */
    static synchronized int begin(Context c) {
        if (current >= 0) return current;
        SharedPreferences p = prefs(c);
        int s = p.getInt(STAGE, FULL);
        int quick = p.getInt(QUICK, 0);
        String ver = version(c);
        if (!ver.equals(p.getString(VERSION, null))) {
            s = FULL;
            quick = 0;
        } else if (p.getBoolean(OURS, false)) {
            if (s < OFF) s++;
            quick = 0;
        } else if (p.getBoolean(RUNNING, false)) {
            if (++quick >= 2) {
                if (s < OFF) s++;
                quick = 0;
            }
        } else {
            quick = 0;
        }
        p.edit().putInt(STAGE, s).putInt(QUICK, quick).putString(VERSION, ver)
            .putBoolean(OURS, false).putBoolean(RUNNING, true).commit();
        current = s;
        return s;
    }

    /** The app has been running fine for a while with the glass bar. */
    static void survived(Context c) {
        prefs(c).edit().putBoolean(RUNNING, false).putInt(QUICK, 0).apply();
    }

    /** A crash in the patch's own code: the next start moves on a stage. */
    static void crashed(Context c) {
        prefs(c).edit().putBoolean(OURS, true).commit();
    }
}
