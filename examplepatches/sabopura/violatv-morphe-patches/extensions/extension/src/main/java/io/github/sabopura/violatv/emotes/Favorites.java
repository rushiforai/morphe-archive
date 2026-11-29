package io.github.sabopura.violatv.emotes;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The third-party emotes kept as favorites, by name, in the order they were added. They stay on the device,
 * in a file of their own beside ViolaTV's settings.
 */
final class Favorites {
    private static final String FILE = "violatv_emote_favorites";
    private static final String KEY = "names";
    /** Null until read. A new list on each change, so the picker sees the change by identity. */
    private static volatile List<String> names;

    private Favorites() {
    }

    static List<String> names(Context context) {
        List<String> known = names;
        if (known == null) {
            String stored = preferences(context).getString(KEY, "");
            known = stored.isEmpty() ? Collections.emptyList() : Collections.unmodifiableList(Arrays.asList(stored.split("\n")));
            names = known;
        }
        return known;
    }

    /** Adds [name] to the favorites, or takes it out when it is one; true when it was added. */
    static synchronized boolean toggle(Context context, String name) {
        List<String> changed = new ArrayList<>(names(context));
        boolean added = !changed.remove(name);
        if (added) changed.add(name);
        preferences(context).edit().putString(KEY, String.join("\n", changed)).apply();
        names = Collections.unmodifiableList(changed);
        return added;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
}
