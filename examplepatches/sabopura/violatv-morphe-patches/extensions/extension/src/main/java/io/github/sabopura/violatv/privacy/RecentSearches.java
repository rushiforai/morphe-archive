package io.github.sabopura.violatv.privacy;

import android.content.SharedPreferences;

import java.util.ArrayList;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature C4. Twitch keeps the searches you made in a setting on the device ("recentSearches", a
 * JSON list) and shows them under the search field. Its repository reads the list once, keeps it in
 * memory, and saves it whenever a search is added. While the switch is on, no search is added, and
 * the read at the next start finds the list empty and removes what an earlier session stored.
 */
public final class RecentSearches {
    /** The setting Twitch keeps the list in; the patch finds the reading method by this name. */
    static final String KEY = "recentSearches";
    private static final int FEATURE = Features.PRIVACY_RECENT_SEARCHES;

    private RecentSearches() {
    }

    /** Hook (ReplaceReturn of Twitch's read of the recent searches). */
    public static ArrayList<?> read(Object store, ArrayList<?> stored) {
        try {
            if (!Settings.enabled(FEATURE) || Guard.failed(FEATURE)) return stored;
            SharedPreferences preferences = preferences(store);
            if (preferences != null) preferences.edit().remove(KEY).apply();
            return new ArrayList<>();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return stored;
        }
    }

    /** Hook (SkipIf at the entry of the repository's add): while on, a search is not kept. */
    public static boolean dontKeep() {
        try {
            return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** A bridge: the patch fills this with a call of the store's method that returns its SharedPreferences. */
    static SharedPreferences preferences(Object store) {
        return null;
    }
}
