package app.czyeru.extension.tiktok.playlists;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.HapticFeedbackConstants;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.SignedInUser;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;

/**
 * Collections pinned by holding their card, per signed-in account, oldest pin first.
 * <p>
 * A pin keeps the collection's card data, so one that the first page does not hold can still be
 * shown there. The real item replaces it when its own page loads.
 */
public final class PinnedCollections {
    private static final String PREFERENCES_NAME = "czyeru_pinned_collections";
    /** TikTok's page size. A shorter quick-save list holds every collection there is. */
    private static final int PAGE_SIZE = 30;

    private PinnedCollections() {
    }

    static boolean enabled() {
        return SettingsStatus.pinCollectionsEnabled && Settings.PIN_COLLECTIONS.get();
    }

    private static SharedPreferences preferences() {
        Context context = Utils.getContext();
        return context == null ? null : context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    private static synchronized List<JSONObject> load() {
        List<JSONObject> pins = new ArrayList<>();
        String user = SignedInUser.id();
        SharedPreferences preferences = preferences();
        if (user == null || user.isEmpty() || preferences == null) {
            return pins;
        }
        try {
            JSONArray array = new JSONArray(preferences.getString(user, "[]"));
            for (int index = 0; index < array.length(); index++) {
                pins.add(array.getJSONObject(index));
            }
        } catch (Throwable throwable) {
            Logger.printException(() -> "Load pinned collections failed", throwable);
        }
        return pins;
    }

    private static synchronized void save(List<JSONObject> pins) {
        String user = SignedInUser.id();
        SharedPreferences preferences = preferences();
        if (user != null && !user.isEmpty() && preferences != null) {
            preferences.edit().putString(user, new JSONArray(pins).toString()).apply();
        }
    }

    private static int indexOf(List<JSONObject> pins, String id) {
        for (int index = 0; index < pins.size(); index++) {
            if (pins.get(index).optString("id").equals(id)) {
                return index;
            }
        }
        return -1;
    }

    static boolean isPinned(Object detail) {
        String id = CollectionListPatch.getId(detail);
        return id != null && indexOf(load(), id) >= 0;
    }

    /** Pins or unpins, and returns whether the collection is pinned now. */
    static boolean toggle(Object detail) throws Exception {
        List<JSONObject> pins = load();
        int index = indexOf(pins, CollectionListPatch.getId(detail));
        if (index >= 0) {
            pins.remove(index);
        } else {
            JSONObject json = CollectionListPatch.toJson(detail);
            if (json == null) {
                return false;
            }
            pins.add(json);
        }
        save(pins);
        return index < 0;
    }

    static boolean onLongPress(android.view.View view, Object detail) {
        try {
            if (!enabled() || CollectionListPatch.getId(detail) == null) {
                return false;
            }
            boolean pinned = toggle(detail);
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            Utils.showToastShort(pinned ? "Pinned. It moves to the top the next time the list loads."
                    : "Unpinned. It moves back the next time the list loads.");
        } catch (Throwable throwable) {
            Logger.printException(() -> "Pin collection failed", throwable);
        }
        return true;
    }

    /** Before anything else changes the list: a page's real item replaces the pin standing in for it. */
    static void replaceStandIns(List<Object> items, int previousSize) {
        if (previousSize <= 0 || previousSize > items.size()) {
            return;
        }
        List<JSONObject> pins = load();
        for (int index = items.size() - 1; index >= previousSize; index--) {
            String id = CollectionListPatch.getId(CollectionListPatch.getDetail(items.get(index)));
            if (id == null || indexOf(pins, id) < 0) {
                continue;
            }
            for (int shown = 0; shown < previousSize; shown++) {
                if (id.equals(CollectionListPatch.getId(CollectionListPatch.getDetail(items.get(shown))))) {
                    items.set(shown, items.remove(index));
                    break;
                }
            }
        }
    }

    /** After sorting. Only collection slots change, so headers stay where TikTok put them. */
    static void apply(List<Object> items, boolean firstPage, boolean hasMore) {
        List<JSONObject> pins = load();
        if (pins.isEmpty()) {
            return;
        }
        if (firstPage && hasMore) {
            addMissing(items, pins);
        }

        List<Integer> slots = new ArrayList<>();
        List<Object> collections = new ArrayList<>();
        for (int index = 0; index < items.size(); index++) {
            if (CollectionListPatch.isCollection(items.get(index))) {
                slots.add(index);
                collections.add(items.get(index));
            }
        }
        List<Object> ordered = order(collections, pins);
        for (int index = 0; index < slots.size(); index++) {
            items.set(slots.get(index), ordered.get(index));
        }
    }

    private static void addMissing(List<Object> items, List<JSONObject> pins) {
        Object sample = null;
        Set<String> shown = new HashSet<>();
        String user = SignedInUser.id();
        for (Object item : items) {
            if (!CollectionListPatch.isCollection(item)) {
                continue;
            }
            Object detail = CollectionListPatch.getDetail(item);
            shown.add(CollectionListPatch.getId(detail));
            // Another account's profile uses the same loader and must not get these pins.
            if (user != null && user.equals(CollectionListPatch.readField(detail, "uid"))) {
                sample = item;
            }
        }
        if (sample == null) {
            return;
        }
        Class<?> type = CollectionListPatch.getDetail(sample).getClass();
        for (JSONObject pin : pins) {
            try {
                if (!shown.contains(pin.optString("id"))) {
                    Object item = CollectionListPatch.newItem(sample, CollectionListPatch.fromJson(pin, type));
                    if (item != null) {
                        items.add(item);
                    }
                }
            } catch (Throwable throwable) {
                Logger.printException(() -> "Add pinned collection failed", throwable);
            }
        }
    }

    private static List<Object> order(List<Object> collections, List<JSONObject> pins) {
        List<Object> result = new ArrayList<>(collections.size());
        for (JSONObject pin : pins) {
            for (Object item : collections) {
                Object detail = CollectionListPatch.getDetail(item);
                if (pin.optString("id").equals(CollectionListPatch.getId(detail == null ? item : detail))) {
                    result.add(item);
                    break;
                }
            }
        }
        Set<Object> first = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        first.addAll(result);
        for (Object item : collections) {
            if (!first.contains(item)) {
                result.add(item);
            }
        }
        return result;
    }

    /** Quick-save popup: a list of CollectionDetail, pinned ones first. */
    public static List<Object> orderDetails(Iterable<?> details) {
        List<Object> list = new ArrayList<>();
        for (Object detail : details) {
            list.add(detail);
        }
        try {
            List<JSONObject> pins = enabled() ? load() : new ArrayList<>();
            if (pins.isEmpty() || list.isEmpty()) {
                return list;
            }
            if (list.size() >= PAGE_SIZE) {
                Set<String> shown = new HashSet<>();
                for (Object detail : list) {
                    shown.add(CollectionListPatch.getId(detail));
                }
                for (JSONObject pin : pins) {
                    if (!shown.contains(pin.optString("id"))) {
                        list.add(CollectionListPatch.fromJson(pin, list.get(0).getClass()));
                    }
                }
            }
            return order(list, pins);
        } catch (Throwable throwable) {
            Logger.printException(() -> "Order quick-save collections failed", throwable);
            return list;
        }
    }
}
