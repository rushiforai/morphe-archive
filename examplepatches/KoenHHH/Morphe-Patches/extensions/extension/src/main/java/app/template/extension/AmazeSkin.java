package app.template.extension;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

/**
 * Amaze paints its header from colors the user saved, so AMOLED swaps those for black
 * and puts the originals back when switched off.
 */
final class AmazeSkin {
    private static final String[] KEYS = {"skin", "skin_two"};
    private static final int BLACK = 0xff000000;

    static boolean present(Context c) {
        return Morphe.res(c, "morphe_amoled_prefs", "string") != 0;
    }

    static boolean on(Context c) {
        return present(c) && Morphe.prefs(c).getBoolean("amoled", true);
    }

    private static SharedPreferences app(Context c) {
        return c.getSharedPreferences(c.getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    static int accent(Context c) {
        return app(c).getInt("accent_skin", 0xffe91e63);
    }

    static void sync(Context c) {
        if (!present(c)) return;
        boolean on = on(c);
        SharedPreferences own = Morphe.prefs(c), theirs = app(c);
        SharedPreferences.Editor backup = own.edit(), colors = theirs.edit();
        for (String key : KEYS) {
            String saved = "saved_" + key, set = "swapped_" + key;
            if (on) {
                // Remember what the user had, also if they picked a new color meanwhile.
                if (!own.getBoolean(set, false) || theirs.getInt(key, BLACK) != BLACK) {
                    if (theirs.contains(key)) backup.putInt(saved, theirs.getInt(key, BLACK));
                    else backup.remove(saved);
                    backup.putBoolean(set, true);
                }
                colors.putInt(key, BLACK);
            } else if (own.getBoolean(set, false)) {
                if (own.contains(saved)) colors.putInt(key, own.getInt(saved, BLACK));
                else colors.remove(key);
                backup.remove(set).remove(saved);
            }
        }
        backup.commit();
        colors.commit();
    }

    /** Amaze caches its colors, so start it again. */
    static void restart(Context c) {
        sync(c);
        Intent launch = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
        c.startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
        Runtime.getRuntime().exit(0);
    }
}
