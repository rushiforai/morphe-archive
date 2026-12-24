package dev.jason.gboardpatches.extension.appsuggestions;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Apps picked in settings, behind an on/off switch, cached until either preference changes. */
public final class GboardAppSet {
    public final String enabledKey;
    /** Preference holding the apps, package TAB label per line. */
    public final String appsKey;
    private volatile Set<String> active;
    // Held strongly: SharedPreferences keeps listeners only weakly.
    private SharedPreferences.OnSharedPreferenceChangeListener listener;

    public GboardAppSet(String enabledKey, String appsKey) {
        this.enabledKey = enabledKey;
        this.appsKey = appsKey;
    }

    public boolean enabled(SharedPreferences preferences) {
        return preferences != null && preferences.getBoolean(enabledKey, true);
    }

    public Map<String, String> apps(SharedPreferences preferences) {
        return GboardManualIncognitoSettings.decodeApps(
                preferences == null ? null : preferences.getString(appsKey, null));
    }

    public boolean contains(Context context, String packageName) {
        Set<String> current = active;
        return (current != null ? current : load(context)).contains(packageName);
    }

    private synchronized Set<String> load(Context context) {
        if (active != null) return active;
        SharedPreferences preferences = context == null
                || !GboardPatchesSettings.isUserUnlocked(context) ? null
                : GboardPatchesSettings.preferencesOrNull(context);
        // Locked storage: no app matches now; look again on the next field.
        if (preferences == null) return Collections.emptySet();
        listener = (changed, key) -> {
            if (key == null || enabledKey.equals(key) || appsKey.equals(key)) {
                active = read(changed);
            }
        };
        preferences.registerOnSharedPreferenceChangeListener(listener);
        active = read(preferences);
        return active;
    }

    private Set<String> read(SharedPreferences preferences) {
        return enabled(preferences) ? Collections.unmodifiableSet(apps(preferences).keySet())
                : Collections.emptySet();
    }
}
