package app.template.extension;

import android.content.Context;
import android.os.Bundle;

/** Whether Firefox comes back in private mode after being closed there. */
public final class Privacy {
    private Privacy() {}

    /** Called as Firefox's main screen is created, before it reads the last mode. */
    public static void start(Object activity, Object saved) {
        if (saved instanceof Bundle) return;
        Context c = (Context) activity;
        if (Pages.firefox(c, "fxmods_reopen_private", true)) return;
        c.getSharedPreferences("fenix_preferences", 0).edit()
                .putBoolean("pref_key_last_known_mode_private", false).commit();
    }
}
