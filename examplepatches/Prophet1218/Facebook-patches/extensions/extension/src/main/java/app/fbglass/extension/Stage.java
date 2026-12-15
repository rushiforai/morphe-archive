package app.fbglass.extension;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Safety stages: if the glass bar's own code crashes Facebook, the next start uses a
 * more careful stage (full glass -> no refraction -> off).
 */
final class Stage {
    static final int FULL = 0;
    static final int NO_LENS = 1;
    static final int OFF = 2;

    private Stage() {}

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences("fbglass", 0);
    }

    static String name(int s) {
        switch (s) {
            case FULL: return "1 full glass";
            case NO_LENS: return "2 no refraction";
            default: return "3 off";
        }
    }

    static int current(Context c) {
        return prefs(c).getInt("stage2", FULL);
    }

    /**
     * Called at start: the stage to run in. A newly installed app (patched again, or updated)
     * starts again from full glass: the crash that stepped it down may be fixed there.
     */
    static int begin(Context c) {
        try {
            long installed = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).lastUpdateTime;
            SharedPreferences p = prefs(c);
            if (p.getLong("stageInstall", 0L) != installed) {
                p.edit().putLong("stageInstall", installed).putInt("stage2", FULL).commit();
            }
        } catch (Throwable ignored) {
        }
        return current(c);
    }

    /** Kept for the callers; nothing to do. */
    static void survived(Context c) {
    }

    /** The glass bar's own code crashed Facebook: the next start uses a more careful stage. */
    static void crashed(Context c) {
        int s = current(c);
        if (s < OFF) prefs(c).edit().putInt("stage2", s + 1).commit();
    }
}
