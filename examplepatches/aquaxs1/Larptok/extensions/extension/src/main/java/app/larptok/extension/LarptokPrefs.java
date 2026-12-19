package app.larptok.extension;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Central store for every Larptok setting. Nothing reads or writes it yet; the Hub's switches
 * will (Build.md phase 2 onwards).
 */
@SuppressWarnings("unused")
public final class LarptokPrefs {
    public static final String FILE = "larptok_prefs";

    private LarptokPrefs() {
    }

    public static SharedPreferences get(Context context) {
        return context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
}
