package app.tweakbox.extension.reddit;

import android.util.Log;

import java.util.Collections;
import java.util.Set;

/**
 * Our row in Reddit's settings list. The patch makes this class implement Reddit's row contract and adds the methods
 * the list calls, each of which forwards here. Reddit's own defaults stay for everything else.
 */
@SuppressWarnings("unused")
public final class SettingsEntry {
    static final String KEY = "tweakbox_extra_features";
    /** After Reddit's own rows of the section. */
    static final int ORDER = 1000;

    public SettingsEntry() {}

    /** Only for signed-in accounts, where every feature applies. */
    static Set<Object> sessions() {
        try {
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object signedIn = Enum.valueOf((Class) Class.forName("com.reddit.settings.usersettings.UserSettingsSession"),
                    "LoggedIn");
            return Collections.singleton(signedIn);
        } catch (ClassNotFoundException | RuntimeException missing) {
            Log.w("Tweakbox", "Could not read settings sessions", missing);
            return Collections.emptySet();
        }
    }

    static void draw(Object composer) {
        try {
            TweakboxSettings.drawEntry(composer);
        } catch (RuntimeException | LinkageError unavailable) {
            Log.w("Tweakbox", "Could not draw the extra features row", unavailable);
        }
    }
}
