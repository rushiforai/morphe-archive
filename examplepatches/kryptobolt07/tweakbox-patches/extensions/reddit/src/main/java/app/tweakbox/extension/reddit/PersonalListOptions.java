package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;

/** Per-account overrides. The old device-wide switches and limits are read-only defaults. */
final class PersonalListOptions {
    static final int[] LIMITS = {20, 100, 500, 1000, 5000, 0};

    private static volatile SharedPreferences storage;

    private PersonalListOptions() {}

    static String scoped(String owner, String key) {
        if (owner == null || owner.isEmpty()) throw new IllegalArgumentException("No list owner");
        return owner + "." + key;
    }

    private static SharedPreferences prefs() {
        SharedPreferences known = storage;
        if (known != null) return known;
        Context context = AppContext.get();
        if (context == null) return null;
        return storage = context.getSharedPreferences("tweakbox_list_limits", Context.MODE_PRIVATE);
    }

    static boolean enabled(String key) {
        return enabled(PersonalLists.owner(), key);
    }

    static boolean enabled(String owner, String key) {
        if (owner == null) return false;
        SharedPreferences prefs = prefs();
        return prefs != null && prefs.getBoolean(scoped(owner, key), ExtraFeatures.read(key));
    }

    static void set(String owner, String key, boolean value) {
        synchronized (PersonalLists.class) {
            if (owner == null || !owner.equals(PersonalLists.owner())) return;
            SharedPreferences prefs = prefs();
            if (prefs == null || enabled(owner, key) == value) return;
            prefs.edit().putBoolean(scoped(owner, key), value).apply();
            if (!value && (PersonalLists.HISTORY.equals(key) || PersonalLists.SAVED.equals(key)
                    || PersonalLists.ADULT.equals(key))) PersonalLists.clear(owner, key);
        }
    }

    static int validLimit(String list, int value) {
        for (int limit : LIMITS) if (limit == value) return value;
        return PersonalLists.SAVED.equals(list) ? 1000 : 100;
    }

    static int limit(String owner, String list) {
        SharedPreferences prefs = prefs();
        return validLimit(list, prefs == null || owner == null ? -1 :
                prefs.getInt(scoped(owner, list) + ".limit", prefs.getInt(list, -1)));
    }

    static boolean canChange(String owner, String active, boolean enabled) {
        return enabled && owner != null && owner.equals(active);
    }

    static void setLimit(String owner, String list, int value) {
        synchronized (PersonalLists.class) {
            if (!canChange(owner, PersonalLists.owner(), enabled(owner, list)) || validLimit(list, value) != value) return;
            SharedPreferences prefs = prefs();
            if (prefs == null || limit(owner, list) == value) return;
            prefs.edit().putInt(scoped(owner, list) + ".limit", value).apply();
            if (value != 0) PersonalLists.execute(() -> {
                if (enabled(owner, list)) PersonalLists.trim(owner, list);
            });
        }
    }
}
