package app.morphe.extension.chmate;

import android.content.Context;

/** Controls the notice for a post the native editor has already rejected. */
public final class RepeatPostNotice {
    static final String KEY = "showRepeatPostNotice";

    private RepeatPostNotice() {}

    public static boolean hide() {
        Context context = Haiagaru.applicationContextForExtension();
        return context != null && !SettingsProfiles.prefs(context).getBoolean(KEY, true);
    }
}
