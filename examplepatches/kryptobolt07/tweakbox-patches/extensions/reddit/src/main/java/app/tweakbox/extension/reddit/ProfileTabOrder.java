package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/** One stable order projected onto the destinations present on each native surface. */
final class ProfileTabOrder {
    private ProfileTabOrder() {}

    static List<String> parse(String saved, boolean own) {
        final List<String> defaults = new ArrayList<>(Arrays.asList("posts", "media", "comments"));
        if (own) defaults.addAll(PersonalListOptions.DEFAULT_ORDER);
        defaults.add("about");
        if (saved == null || saved.isEmpty()) return defaults;
        final List<String> result = new ArrayList<>();
        boolean hasPublic = false;
        for (String part : saved.split(",")) {
            final String key = part.trim();
            if (!defaults.contains(key) || result.contains(key)) continue;
            result.add(key);
            if (!PersonalListOptions.DEFAULT_ORDER.contains(key)) hasPublic = true;
        }
        // Legacy preferences only specified the order of personal lists.
        if (own && !hasPublic) result.addAll(0, defaults.subList(0, 3));
        for (String key : defaults) if (!result.contains(key)) result.add(key);
        return result;
    }

    static String profileKey(String pane) {
        if ("profile_about".equals(pane)) return "about";
        return searchKey(ProfileSearchTab.mapProfileTab(pane));
    }

    private static String searchKey(String pane) {
        final String key = PersonalSearch.listKey(pane);
        return key == null ? pane : key;
    }

    // Keep unknown host-specific tabs in their original slots.
    static <T> void arrange(List<T> list, List<String> order, Function<T, String> key) {
        final List<T> known = new ArrayList<>();
        final List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            if (!order.contains(key.apply(list.get(i)))) continue;
            known.add(list.get(i));
            slots.add(i);
        }
        Collections.sort(known, (a, b) -> Integer.compare(order.indexOf(key.apply(a)), order.indexOf(key.apply(b))));
        for (int i = 0; i < known.size(); i++) list.set(slots.get(i), known.get(i));
    }

    static boolean search(JSONObject nav, List<String> order) throws JSONException {
        final JSONObject presentation = nav.optJSONObject("listPresentation");
        final JSONArray items = presentation == null ? null : presentation.optJSONArray("items");
        final JSONArray actions = nav.optJSONArray("behaviors");
        if (items == null || actions == null) return false;
        final List<JSONObject> tabs = new ArrayList<>();
        final List<Integer> actionSlots = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            final JSONObject tab = items.optJSONObject(i);
            if (tab == null || tab.optString("id").isEmpty()) return false;
            tabs.add(tab);
            int slot = -1;
            for (int j = 0; j < actions.length(); j++) {
                final JSONObject action = actions.optJSONObject(j);
                if (action != null && tab.optString("id").equals(action.optString("id"))) {
                    if (slot >= 0) return false;
                    slot = j;
                }
            }
            if (slot < 0 || actionSlots.contains(slot)) return false;
            actionSlots.add(slot);
        }
        final List<JSONObject> original = new ArrayList<>(tabs);
        arrange(tabs, order, tab -> searchKey(tab.optString("id")));
        if (tabs.equals(original)) return false;
        final JSONArray paired = new JSONArray();
        for (int i = 0; i < actions.length(); i++) paired.put(actions.get(i));
        final List<Integer> destinations = new ArrayList<>(actionSlots);
        Collections.sort(destinations);
        for (int i = 0; i < tabs.size(); i++) {
            final int old = original.indexOf(tabs.get(i));
            paired.put(destinations.get(i), actions.get(actionSlots.get(old)));
        }
        presentation.put("items", new JSONArray(tabs));
        nav.put("behaviors", paired);
        return true;
    }
}
