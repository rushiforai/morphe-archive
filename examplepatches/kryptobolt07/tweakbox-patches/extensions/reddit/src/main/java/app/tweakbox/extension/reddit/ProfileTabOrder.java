package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
        return search(nav, order, Collections.emptySet());
    }

    static boolean search(JSONObject nav, List<String> order, Set<String> hidden) throws JSONException {
        final JSONObject presentation = nav.optJSONObject("listPresentation");
        final JSONArray items = presentation == null ? null : presentation.optJSONArray("items");
        final JSONArray actions = nav.optJSONArray("behaviors");
        if (items == null || actions == null) return false;
        final List<JSONObject> tabs = new ArrayList<>();
        final List<Integer> actionSlots = new ArrayList<>();
        final Map<JSONObject, Integer> slotByTab = new HashMap<>();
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
            slotByTab.put(tab, slot);
        }

        final List<JSONObject> keptOriginal = new ArrayList<>(tabs.size());
        final Set<Integer> droppedSlots = new HashSet<>();
        if (hidden != null && !hidden.isEmpty()) {
            for (JSONObject tab : tabs) {
                final boolean isHidden = hidden.contains(searchKey(tab.optString("id")));
                if (isHidden && !tab.optBoolean("isSelected", false)) {
                    droppedSlots.add(slotByTab.get(tab));
                } else {
                    keptOriginal.add(tab);
                }
            }
            if (keptOriginal.isEmpty()) {
                keptOriginal.addAll(tabs);
                droppedSlots.clear();
            }
        } else {
            keptOriginal.addAll(tabs);
        }

        final List<JSONObject> reordered = new ArrayList<>(keptOriginal);
        arrange(reordered, order, tab -> searchKey(tab.optString("id")));
        final boolean removed = keptOriginal.size() != tabs.size();
        if (!removed && reordered.equals(keptOriginal)) return false;

        final Set<Integer> keptSlotSet = new HashSet<>();
        for (JSONObject tab : keptOriginal) keptSlotSet.add(slotByTab.get(tab));
        final JSONArray paired = new JSONArray();
        int nextTab = 0;
        for (int j = 0; j < actions.length(); j++) {
            if (droppedSlots.contains(j)) continue;
            if (keptSlotSet.contains(j)) {
                paired.put(actions.get(slotByTab.get(reordered.get(nextTab++))));
            } else {
                paired.put(actions.get(j));
            }
        }
        presentation.put("items", new JSONArray(reordered));
        nav.put("behaviors", paired);
        return true;
    }
}
