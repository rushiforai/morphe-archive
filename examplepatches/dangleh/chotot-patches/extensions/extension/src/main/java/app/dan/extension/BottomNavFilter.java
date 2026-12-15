package app.dan.extension;

import android.content.SharedPreferences;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Filters the server-driven bottom navigation tabs.
 * Called at the start of SDUIBottomNavConfig.<init>(int, ImmutableList, Source), i.e. after the
 * app has validated the server config (1..6 tabs, "home" required), so removing tabs here
 * cannot trigger the app's fallback config.
 */
@SuppressWarnings("unused")
public final class BottomNavFilter {
    private static final String TAG = "DanPatches";
    static final String KEY_HIDDEN_TABS = "nav_hidden_tabs";   // Set<String> of tab keys
    static final String KEY_SEEN_TABS = "nav_seen_tabs";       // Set<String> of "key|label"
    private static final String HOME = "home";

    private BottomNavFilter() {
    }

    public static Object filterTabs(Object tabs) {
        try {
            if (!(tabs instanceof List)) return tabs;
            List<?> list = (List<?>) tabs;
            SharedPreferences prefs = PatchSettings.prefsOrNull();
            if (prefs == null || list.isEmpty()) return tabs;

            Set<String> hidden = prefs.getStringSet(KEY_HIDDEN_TABS, Collections.emptySet());
            Map<String, String> seen = new LinkedHashMap<>();
            List<Object> kept = new ArrayList<>(list.size());

            for (Object tab : list) {
                String key = tabKey(tab);
                String label = String.valueOf(call(tab, "getLabel", "component2"));
                if (key != null) seen.put(key, label);
                if (key != null && !HOME.equals(key) && hidden.contains(key)) continue;
                kept.add(tab);
            }

            // Remember what the server sent so the settings screen can list real tab names.
            Set<String> seenSet = new HashSet<>();
            for (Map.Entry<String, String> e : seen.entrySet()) seenSet.add(e.getKey() + "|" + e.getValue());
            prefs.edit().putStringSet(KEY_SEEN_TABS, seenSet).apply();

            if (kept.size() == list.size() || kept.isEmpty()) return tabs;
            Class<?> ext = Class.forName("kotlinx.collections.immutable.ExtensionsKt");
            Method toImmutable = ext.getMethod("toImmutableList", Iterable.class);
            return toImmutable.invoke(null, kept);
        } catch (Throwable t) {
            Log.e(TAG, "filterTabs failed, keeping server tabs", t);
            return tabs;
        }
    }

    private static String tabKey(Object tab) {
        try {
            Object id = call(tab, "getId", "component1");
            if (id == null) return null;
            Method getKey = id.getClass().getMethod("getKey");
            Object key = getKey.invoke(id);
            return key == null ? null : key.toString();
        } catch (Throwable t) {
            return null;
        }
    }

    /** R8 renamed the fields (id/label became a/b), but the Kotlin getters keep their names. */
    private static Object call(Object target, String... methodNames) {
        for (String name : methodNames) {
            try {
                Method m = target.getClass().getMethod(name);
                return m.invoke(target);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
