package app.morphe.extension.reddit.settings.preference;

import android.content.Context;
import android.preference.PreferenceManager;
import android.preference.PreferenceScreen;

@SuppressWarnings("deprecation")
public final class RedditSettingsStyle {
    public static boolean isModernStyle() {
        return false;
    }

    public static PreferenceScreen createSubPage(PreferenceManager preferenceManager,
                                                 Context context,
                                                 String key,
                                                 CharSequence title,
                                                 CharSequence summary) {
        return null;
    }
}
