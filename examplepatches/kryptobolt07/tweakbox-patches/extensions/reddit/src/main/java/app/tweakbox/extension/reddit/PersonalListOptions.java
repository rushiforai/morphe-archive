package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Per-account overrides. The old device-wide switches and limits are read-only defaults. */
final class PersonalListOptions {
    static final int[] LIMITS = {20, 100, 500, 1000, 5000, 0};
    static final List<String> DEFAULT_ORDER = Collections.unmodifiableList(Arrays.asList(
            PersonalLists.SAVED, PersonalLists.HISTORY, PersonalLists.HIDDEN,
            PersonalLists.UPVOTED, PersonalLists.DOWNVOTED));

    private static final String LIST_ORDER = "list_order";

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
                    || PersonalLists.ADULT.equals(key) || PersonalLists.isFeedList(key))) {
                PersonalLists.clear(owner, key);
            }
        }
    }

    static int validLimit(String list, int value) {
        for (int limit : LIMITS) if (limit == value) return value;
        return PersonalLists.SAVED.equals(list) || PersonalLists.isFeedList(list) ? 1000 : 100;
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
            if (PersonalLists.SAVED.equals(list)) SavedPages.reset();
            if (PersonalLists.isFeedList(list)) PersonalListPages.reset(list);
            prefs.edit().putInt(scoped(owner, list) + ".limit", value).apply();
            if (value != 0) PersonalLists.execute(() -> {
                if (enabled(owner, list)) PersonalLists.trim(owner, list);
            });
        }
    }

    static List<String> parseOrder(String saved) {
        if (saved == null || saved.isEmpty()) return new ArrayList<>(DEFAULT_ORDER);
        final String[] parts = saved.split(",");
        final List<String> keys = new ArrayList<>(parts.length);
        for (String part : parts) keys.add(part.trim());
        return normalizeOrder(keys);
    }

    static String serializeOrder(List<String> keys) {
        final List<String> normalized = normalizeOrder(keys);
        final StringBuilder out = new StringBuilder();
        for (int i = 0; i < normalized.size(); i++) {
            if (i > 0) out.append(',');
            out.append(normalized.get(i));
        }
        return out.toString();
    }

    private static List<String> normalizeOrder(List<String> keys) {
        final List<String> result = new ArrayList<>(DEFAULT_ORDER.size());
        if (keys != null) {
            for (String key : keys) {
                if (key != null && DEFAULT_ORDER.contains(key) && !result.contains(key)) {
                    result.add(key);
                }
            }
        }
        for (String canonical : DEFAULT_ORDER) {
            if (!result.contains(canonical)) result.add(canonical);
        }
        return result;
    }

    private static String orderKey(String owner, boolean own) {
        return scoped(owner, own ? LIST_ORDER : "other_profile_order");
    }

    static boolean custom(String owner, boolean own) {
        final SharedPreferences prefs = owner == null ? null : prefs();
        if (prefs == null) return false;
        final String key = orderKey(owner, own);
        return prefs.getBoolean(key + ".enabled", prefs.contains(key));
    }

    static void customize(String owner, boolean own, boolean value) {
        synchronized (PersonalLists.class) {
            if (owner == null || !owner.equals(PersonalLists.owner())) return;
            final SharedPreferences prefs = prefs();
            if (prefs != null) prefs.edit().putBoolean(orderKey(owner, own) + ".enabled", value).apply();
        }
    }

    static List<String> tabs(String owner, boolean own) {
        final String saved = custom(owner, own) ? prefs().getString(orderKey(owner, own), null) : null;
        return ProfileTabOrder.parse(saved, own);
    }

    static List<String> order(String owner) {
        final List<String> lists = tabs(owner, true);
        lists.retainAll(DEFAULT_ORDER);
        return lists;
    }

    static void setOrder(String owner, boolean own, List<String> keys) {
        synchronized (PersonalLists.class) {
            if (owner == null || !owner.equals(PersonalLists.owner()) || !custom(owner, own)) return;
            final SharedPreferences prefs = prefs();
            if (prefs == null) return;
            final String key = orderKey(owner, own);
            final SharedPreferences.Editor edit = prefs.edit().putBoolean(key + ".enabled", true);
            if (keys == null) edit.remove(key);
            else edit.putString(key, String.join(",", keys));
            edit.apply();
        }
    }
}
