package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Per-account overrides. The old device-wide switches and limits are read-only defaults. */
final class PersonalListOptions {
    enum Mode { OFF, LIVE, INDEX }

    static final int[] LIMITS = {20, 100, 500, 1000, 5000, 0};
    static final List<String> DEFAULT_ORDER = Collections.unmodifiableList(Arrays.asList(
            PersonalLists.SAVED, PersonalLists.HISTORY, PersonalLists.HIDDEN,
            PersonalLists.UPVOTED, PersonalLists.DOWNVOTED));

    private static final String LIST_ORDER = "list_order";
    private static final String OTHER_ORDER = "other_profile_order";
    private static final String MODE_SUFFIX = ".mode";
    private static final String NATIVE_HISTORY = "history_native";
    private static final String HIDDEN_SUFFIX = ".hidden";
    private static final List<String> OWN_PROFILE_BASE_TABS = Collections.unmodifiableList(Arrays.asList(
            "posts", "comments", "about", PersonalLists.SAVED, PersonalLists.HISTORY));
    private static final List<String> OTHER_PROFILE_TABS = Collections.unmodifiableList(Arrays.asList(
            "posts", "comments", "about"));
    private static final List<String> SEARCH_BASE_TABS = Collections.unmodifiableList(Arrays.asList(
            "posts", "media", "comments"));

    private static volatile SharedPreferences storage;

    private PersonalListOptions() {}

    static boolean isListKey(String key) {
        return PersonalLists.SAVED.equals(key)
                || PersonalLists.HISTORY.equals(key)
                || PersonalLists.isFeedList(key);
    }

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

    static Mode parseMode(String raw, boolean legacyEnabled) {
        if ("index".equalsIgnoreCase(raw)) return Mode.INDEX;
        if ("live".equalsIgnoreCase(raw)) return Mode.LIVE;
        if ("off".equalsIgnoreCase(raw)) return Mode.OFF;
        return legacyEnabled ? Mode.INDEX : Mode.OFF;
    }

    private static String modeValue(Mode mode) {
        if (mode == Mode.INDEX) return "index";
        if (mode == Mode.LIVE) return "live";
        return "off";
    }

    static Mode mode(String key) {
        return mode(PersonalLists.owner(), key);
    }

    static Mode mode(String owner, String key) {
        if (!InstalledPatches.personalLists() || owner == null || !isListKey(key)) return Mode.OFF;
        final SharedPreferences prefs = prefs();
        if (prefs == null) return Mode.OFF;
        final String legacyKey = scoped(owner, key);
        // Customized tabs list History as on. Until a mode is chosen, that means Reddit's recent posts, not a copy.
        if (PersonalLists.HISTORY.equals(key) && !modeChosen(prefs, owner, key) && !ExtraFeatures.read(key)
                && custom(owner, true) && !isTabHidden(owner, true, key)) return Mode.LIVE;
        return parseMode(
                prefs.getString(legacyKey + MODE_SUFFIX, null),
                prefs.getBoolean(legacyKey, ExtraFeatures.read(key))
        );
    }

    private static boolean modeChosen(SharedPreferences prefs, String owner, String key) {
        final String legacyKey = scoped(owner, key);
        return prefs.contains(legacyKey + MODE_SUFFIX) || prefs.contains(legacyKey);
    }

    /** Whether Reddit itself gives this account a History tab, as last seen on the profile. */
    static boolean nativeHistory(String owner) {
        final SharedPreferences prefs = owner == null ? null : prefs();
        return prefs != null && prefs.getBoolean(scoped(owner, NATIVE_HISTORY), false);
    }

    static void setNativeHistory(String owner, boolean supplied) {
        final SharedPreferences prefs = owner == null ? null : prefs();
        if (prefs == null || nativeHistory(owner) == supplied) return;
        prefs.edit().putBoolean(scoped(owner, NATIVE_HISTORY), supplied).apply();
    }

    /** History has a tab: Reddit's own, or ours. */
    static boolean historyShown(String owner) {
        return nativeHistory(owner) || active(owner, PersonalLists.HISTORY);
    }

    /** Turning on this tab also needs its list turned on. */
    static boolean tabNeedsList(String owner, String key) {
        if (PersonalLists.isFeedList(key)) return !active(owner, key);
        if (!PersonalLists.HISTORY.equals(key) || historyShown(owner)) return false;
        final SharedPreferences prefs = owner == null ? null : prefs();
        return prefs != null && modeChosen(prefs, owner, key);
    }

    static void setMode(String owner, String key, Mode mode) {
        synchronized (PersonalLists.class) {
            if (owner == null || !owner.equals(PersonalLists.owner()) || !isListKey(key) || mode == null) return;
            final SharedPreferences prefs = prefs();
            if (prefs == null) return;
            final String legacyKey = scoped(owner, key);
            final String modeKey = legacyKey + MODE_SUFFIX;
            if (mode(owner, key) == mode && prefs.contains(modeKey)) return;
            prefs.edit()
                    .putString(modeKey, modeValue(mode))
                    .putBoolean(legacyKey, mode == Mode.INDEX)
                    .apply();
            // Never delete SQLite rows when disabling or switching modes.
            PersonalSessionStore.clear(owner, key);
            PersonalCards.reset();
            if (PersonalLists.SAVED.equals(key)) SavedPages.reset();
            if (PersonalLists.isFeedList(key)) PersonalListPages.reset(key);
            if (PersonalLists.HISTORY.equals(key)) PersonalLists.resetHistoryMemory(owner);
        }
    }

    static boolean active(String key) {
        return active(PersonalLists.owner(), key);
    }

    static boolean active(String owner, String key) {
        return InstalledPatches.personalLists() && mode(owner, key) != Mode.OFF;
    }

    static boolean indexed(String key) {
        return indexed(PersonalLists.owner(), key);
    }

    static boolean indexed(String owner, String key) {
        return InstalledPatches.personalLists() && mode(owner, key) == Mode.INDEX;
    }

    static boolean enabled(String key) {
        return enabled(PersonalLists.owner(), key);
    }

    static boolean enabled(String owner, String key) {
        if (!InstalledPatches.personalLists()) return false;
        if (isListKey(key)) return indexed(owner, key);
        if (owner == null) return false;
        SharedPreferences prefs = prefs();
        return prefs != null && prefs.getBoolean(scoped(owner, key), ExtraFeatures.read(key));
    }

    static void set(String owner, String key, boolean value) {
        if (isListKey(key)) {
            setMode(owner, key, value ? Mode.INDEX : Mode.OFF);
            return;
        }
        synchronized (PersonalLists.class) {
            if (owner == null || !owner.equals(PersonalLists.owner())) return;
            SharedPreferences prefs = prefs();
            if (prefs == null || enabled(owner, key) == value) return;
            prefs.edit().putBoolean(scoped(owner, key), value).apply();
            if (!value && PersonalLists.ADULT.equals(key)) {
                PersonalLists.clear(owner, PersonalLists.ADULT);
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
            if (!canChange(owner, PersonalLists.owner(), indexed(owner, list)) || validLimit(list, value) != value) return;
            SharedPreferences prefs = prefs();
            if (prefs == null || limit(owner, list) == value) return;
            if (PersonalLists.SAVED.equals(list)) SavedPages.reset();
            if (PersonalLists.isFeedList(list)) PersonalListPages.reset(list);
            prefs.edit().putInt(scoped(owner, list) + ".limit", value).apply();
            if (value != 0) PersonalLists.execute(() -> {
                if (indexed(owner, list)) PersonalLists.trim(owner, list);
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
        return scoped(owner, own ? LIST_ORDER : OTHER_ORDER);
    }

    private static String hiddenKey(String owner, boolean own) {
        return orderKey(owner, own) + HIDDEN_SUFFIX;
    }

    static boolean custom(String owner, boolean own) {
        if (!InstalledPatches.profileTabs()) return false;
        final SharedPreferences prefs = owner == null ? null : prefs();
        if (prefs == null) return false;
        final String key = orderKey(owner, own);
        return prefs.getBoolean(key + ".enabled", prefs.contains(key));
    }

    static void customize(String owner, boolean own, boolean value) {
        synchronized (PersonalLists.class) {
            if (!InstalledPatches.profileTabs() || owner == null || !owner.equals(PersonalLists.owner())) return;
            final SharedPreferences prefs = prefs();
            if (prefs != null) prefs.edit().putBoolean(orderKey(owner, own) + ".enabled", value).apply();
        }
    }

    static List<String> tabs(String owner, boolean own) {
        final String saved = InstalledPatches.profileTabs() && custom(owner, own)
                ? prefs().getString(orderKey(owner, own), null) : null;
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

    static Set<String> parseHidden(String saved, boolean own) {
        if (saved == null || saved.isEmpty()) return new LinkedHashSet<>();
        final List<String> allowed = ProfileTabOrder.parse(null, own);
        final Set<String> result = new LinkedHashSet<>();
        for (String part : saved.split(",")) {
            final String key = part.trim();
            if (!key.isEmpty() && allowed.contains(key)) result.add(key);
        }
        return result;
    }

    static Set<String> hiddenTabs(String owner, boolean own) {
        if (!InstalledPatches.profileTabs()) return new LinkedHashSet<>();
        final SharedPreferences prefs = owner == null ? null : prefs();
        if (prefs == null) return new LinkedHashSet<>();
        return parseHidden(prefs.getString(hiddenKey(owner, own), null), own);
    }

    static boolean isTabHidden(String owner, boolean own, String key) {
        return key != null && hiddenTabs(owner, own).contains(key);
    }

    static boolean canHide(boolean own, Set<String> currentHidden, Set<String> activeLists, String key) {
        if (key == null || key.isEmpty()) return false;
        if (currentHidden != null && currentHidden.contains(key)) return true;
        final Set<String> simulated = currentHidden == null
                ? new LinkedHashSet<>() : new LinkedHashSet<>(currentHidden);
        simulated.add(key);

        final Set<String> profileTabs = new LinkedHashSet<>(own ? OWN_PROFILE_BASE_TABS : OTHER_PROFILE_TABS);
        final Set<String> searchTabs = new LinkedHashSet<>(SEARCH_BASE_TABS);
        if (own && activeLists != null) {
            for (String listKey : DEFAULT_ORDER) {
                if (!activeLists.contains(listKey)) continue;
                searchTabs.add(listKey);
                if (PersonalLists.isFeedList(listKey)) profileTabs.add(listKey);
            }
        }
        return hasVisible(profileTabs, simulated) && hasVisible(searchTabs, simulated);
    }

    private static boolean hasVisible(Set<String> surface, Set<String> hidden) {
        for (String tab : surface) {
            if (!hidden.contains(tab)) return true;
        }
        return false;
    }

    static boolean canHideTab(String owner, boolean own, String key) {
        final Set<String> activeLists = new LinkedHashSet<>();
        if (own && owner != null) {
            for (String listKey : DEFAULT_ORDER) {
                if (active(owner, listKey)) activeLists.add(listKey);
            }
        }
        final Set<String> gone = hiddenTabs(owner, own);
        if (own && !historyShown(owner)) gone.add(PersonalLists.HISTORY);
        return canHide(own, gone, activeLists, key);
    }

    static boolean setTabHidden(String owner, boolean own, String key, boolean hidden) {
        synchronized (PersonalLists.class) {
            if (owner == null || !owner.equals(PersonalLists.owner()) || !custom(owner, own)) return false;
            final SharedPreferences prefs = prefs();
            if (prefs == null || key == null || key.isEmpty()) return false;
            if (!ProfileTabOrder.parse(null, own).contains(key)) return false;
            final Set<String> current = hiddenTabs(owner, own);
            if (hidden && !canHideTab(owner, own, key)) return false;
            if (hidden) current.add(key);
            else current.remove(key);
            final SharedPreferences.Editor edit = prefs.edit();
            final String prefKey = hiddenKey(owner, own);
            if (current.isEmpty()) edit.remove(prefKey);
            else edit.putString(prefKey, String.join(",", current));
            edit.apply();
            return true;
        }
    }

    static void resetTabs(String owner, boolean own) {
        synchronized (PersonalLists.class) {
            if (owner == null || !owner.equals(PersonalLists.owner())) return;
            final SharedPreferences prefs = prefs();
            if (prefs == null) return;
            prefs.edit()
                    .remove(orderKey(owner, own))
                    .remove(hiddenKey(owner, own))
                    .apply();
        }
    }
}
