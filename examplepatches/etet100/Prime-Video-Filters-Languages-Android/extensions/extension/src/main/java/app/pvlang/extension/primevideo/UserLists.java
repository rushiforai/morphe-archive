package app.pvlang.extension.primevideo;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The user's own lists, stored locally in SharedPreferences (no sync with the Amazon account):
 * <ul>
 *   <li>{@link #WATCH} – "To watch",</li>
 *   <li>{@link #HIDDEN} – titles hidden by the user (removed from carousels / search / browse).</li>
 * </ul>
 * Also decides which tiles are dimmed or removed by the panel filters (included / audio / subtitles).
 * <p>
 * Reads happen on the UI thread during the draw phase – they use immutable snapshots, writes are synchronized.
 */
@SuppressWarnings("unused")
public final class UserLists {

    private static final String TAG = "PVLang";
    private static final String PREFS = "pvlang_user_lists";

    static final String WATCH = "watch";
    static final String HIDDEN = "hidden";

    /** One list entry. The title and image are captured when the entry is added (the list works offline). */
    static final class Entry {
        final String id;
        final String title;
        final String image;
        final long addedAt;

        Entry(String id, String title, String image, long addedAt) {
            this.id = id;
            this.title = title;
            this.image = image;
            this.addedAt = addedAt;
        }

        String label() {
            return title == null || title.isEmpty() ? id : title;
        }

        JSONObject toJson() throws Exception {
            JSONObject o = new JSONObject();
            o.put("id", id);
            if (title != null) o.put("t", title);
            if (image != null) o.put("img", image);
            o.put("at", addedAt);
            return o;
        }

        static Entry fromJson(JSONObject o) {
            String id = o.optString("id", null);
            if (id == null || id.isEmpty()) return null;
            return new Entry(id, o.optString("t", null), o.optString("img", null), o.optLong("at", 0));
        }
    }

    /** Newest first. Guarded by the class lock; readers use the snapshots below. */
    private static final Map<String, LinkedHashMap<String, Entry>> LISTS = new LinkedHashMap<>();
    private static volatile Map<String, Entry> watchSnapshot = Collections.emptyMap();
    private static volatile Map<String, Entry> hiddenSnapshot = Collections.emptyMap();
    private static volatile boolean loaded;

    /** ASIN -> the last tile view model seen for it (title / image when the user adds the title from a tile). */
    private static final Map<String, WeakReference<Object>> VIEW_MODELS = new LinkedHashMap<String, WeakReference<Object>>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, WeakReference<Object>> eldest) {
            return size() > 500;
        }
    };

    private UserLists() {
    }

    // region Storage

    private static SharedPreferences prefs() {
        Context context = LanguageBadges.context();
        return context == null ? null : context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static void ensureLoaded() {
        if (loaded) return;
        synchronized (UserLists.class) {
            if (loaded) return;
            SharedPreferences prefs = prefs();
            if (prefs == null) return; // retried on the next call
            for (String list : new String[]{WATCH, HIDDEN}) {
                LinkedHashMap<String, Entry> map = new LinkedHashMap<>();
                try {
                    JSONArray array = new JSONArray(prefs.getString(list, "[]"));
                    for (int i = 0; i < array.length(); i++) {
                        Entry entry = Entry.fromJson(array.getJSONObject(i));
                        if (entry != null) map.put(entry.id, entry);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "load list " + list, t);
                }
                LISTS.put(list, map);
            }
            publish();
            loaded = true;
        }
    }

    /** Must hold the class lock. */
    private static void publish() {
        watchSnapshot = Collections.unmodifiableMap(new LinkedHashMap<>(list(WATCH)));
        hiddenSnapshot = Collections.unmodifiableMap(new LinkedHashMap<>(list(HIDDEN)));
    }

    /** Must hold the class lock. */
    private static LinkedHashMap<String, Entry> list(String name) {
        LinkedHashMap<String, Entry> map = LISTS.get(name);
        if (map == null) {
            map = new LinkedHashMap<>();
            LISTS.put(name, map);
        }
        return map;
    }

    /** Must hold the class lock. */
    private static void save(String name) {
        SharedPreferences prefs = prefs();
        if (prefs == null) return;
        try {
            JSONArray array = new JSONArray();
            for (Entry entry : list(name).values()) array.put(entry.toJson());
            prefs.edit().putString(name, array.toString()).apply();
        } catch (Throwable t) {
            Log.e(TAG, "save list " + name, t);
        }
    }

    // endregion

    // region Queries (UI thread, draw phase)

    static boolean isWatch(String id) {
        ensureLoaded();
        return id != null && watchSnapshot.containsKey(id);
    }

    static boolean isHidden(String id) {
        ensureLoaded();
        return id != null && hiddenSnapshot.containsKey(id);
    }

    /** Entries newest first. */
    static List<Entry> entries(String name) {
        ensureLoaded();
        Map<String, Entry> snapshot = WATCH.equals(name) ? watchSnapshot : hiddenSnapshot;
        List<Entry> result = new ArrayList<>(snapshot.values());
        Collections.reverse(result); // insertion order -> newest first
        return result;
    }

    static int size(String name) {
        ensureLoaded();
        return (WATCH.equals(name) ? watchSnapshot : hiddenSnapshot).size();
    }

    // endregion

    // region Changes

    /** From exitTileBadge: remembers the view model so a tile button can read the title and image. */
    static void rememberViewModel(String id, Object viewModel) {
        if (id == null || viewModel == null) return;
        synchronized (VIEW_MODELS) {
            WeakReference<Object> ref = VIEW_MODELS.get(id);
            if (ref == null || ref.get() != viewModel) VIEW_MODELS.put(id, new WeakReference<>(viewModel));
        }
    }

    private static Object viewModel(String id) {
        synchronized (VIEW_MODELS) {
            WeakReference<Object> ref = VIEW_MODELS.get(id);
            return ref == null ? null : ref.get();
        }
    }

    /** Adds or removes the title; returns true when the title is on the list afterwards. */
    static boolean toggle(String name, String id, Object viewModel) {
        if (id == null) return false;
        ensureLoaded();
        boolean added;
        synchronized (UserLists.class) {
            LinkedHashMap<String, Entry> map = list(name);
            if (map.remove(id) != null) {
                added = false;
            } else {
                Object vm = viewModel != null ? viewModel : viewModel(id);
                map.put(id, new Entry(id, titleOf(vm), imageOf(vm), System.currentTimeMillis()));
                added = true;
            }
            save(name);
            publish();
        }
        changed();
        return added;
    }

    static void remove(String name, String id) {
        ensureLoaded();
        synchronized (UserLists.class) {
            if (list(name).remove(id) == null) return;
            save(name);
            publish();
        }
        changed();
    }

    /** Tile button / long-press menu: toggles a list and shows a short confirmation. */
    static void toggleWithToast(String name, String id, Object viewModel) {
        boolean added = toggle(name, id, viewModel);
        String title = titleFor(name, id, viewModel);
        String text;
        if (WATCH.equals(name)) {
            text = added ? "Added to To watch" : "Removed from To watch";
        } else {
            text = added ? "Hidden" : "Unhidden";
        }
        toast(title == null ? text : text + ": " + title);
    }

    private static String titleFor(String name, String id, Object viewModel) {
        String title = titleOf(viewModel != null ? viewModel : viewModel(id));
        if (title != null) return title;
        Entry entry = (WATCH.equals(name) ? watchSnapshot : hiddenSnapshot).get(id);
        return entry == null ? null : entry.title;
    }

    private static void changed() {
        LanguageFetcher.refreshNow();
        Panel.onListsChanged();
    }

    private static String titleOf(Object viewModel) {
        Object title = viewModel == null ? null : Reflect.callOrNull(viewModel, "getTitle");
        return title instanceof String && !((String) title).isEmpty() ? (String) title : null;
    }

    private static String imageOf(Object viewModel) {
        Object image = viewModel == null ? null : Reflect.callOrNull(viewModel, "getSizedImageUrl");
        return image instanceof String ? (String) image : null;
    }

    // endregion

    // region Backup (clipboard)

    static String exportJson() throws Exception {
        ensureLoaded();
        JSONObject root = new JSONObject();
        root.put("format", "pvlang-lists-1");
        synchronized (UserLists.class) {
            for (String name : new String[]{WATCH, HIDDEN}) {
                JSONArray array = new JSONArray();
                for (Entry entry : list(name).values()) array.put(entry.toJson());
                root.put(name, array);
            }
        }
        return root.toString();
    }

    /** Merges the exported lists into the current ones; returns the number of added entries. */
    static int importJson(String json) throws Exception {
        ensureLoaded();
        JSONObject root = new JSONObject(json);
        int added = 0;
        synchronized (UserLists.class) {
            for (String name : new String[]{WATCH, HIDDEN}) {
                JSONArray array = root.optJSONArray(name);
                if (array == null) continue;
                LinkedHashMap<String, Entry> map = list(name);
                for (int i = 0; i < array.length(); i++) {
                    Entry entry = Entry.fromJson(array.getJSONObject(i));
                    if (entry != null && !map.containsKey(entry.id)) {
                        map.put(entry.id, entry);
                        added++;
                    }
                }
                save(name);
            }
            publish();
        }
        changed();
        return added;
    }

    // endregion

    // region Filters

    /**
     * Whether a tile should be dimmed (draw phase): hidden by the user (until the list reloads without it),
     * or not matching the panel filters with the data known so far.
     */
    static boolean shouldDim(String id) {
        if (isHidden(id)) return true;
        return failsFilters(id, TileIcons.entitlement(id));
    }

    /** Filters from the panel: included only / audio only / subtitles only. Unknown data never fails. */
    static boolean failsFilters(String id, int access) {
        if (!Settings.anyFilter()) return false;
        if (Settings.onlyIncluded() && access == TileIcons.PAID) return true;
        LanguageBadges.LangInfo info = LanguageBadges.cached(id);
        if (info == null) return false;
        if (Settings.onlyAudio() && !info.audio) return true;
        return Settings.onlySubtitles() && !info.subtitles;
    }

    /**
     * Hook: every return of the methods building tile lists (home carousels, search results, browse).
     * Removes titles hidden by the user and – when "Dim instead of hiding" is off – titles that are already
     * known not to match the filters. Never returns an empty list for a non-empty input (an empty page
     * would end paging / leave an empty carousel), so in that case the original list is kept.
     */
    public static Object filterTiles(Object result) {
        try {
            if (!(result instanceof List)) return result;
            List<?> list = (List<?>) result;
            if (list.isEmpty()) return result;
            ensureLoaded();
            boolean filterRemoval = Settings.anyFilter() && !Settings.dimInsteadOfHide();
            if (hiddenSnapshot.isEmpty() && !filterRemoval) return result;

            List<Object> kept = new ArrayList<>(list.size());
            for (Object item : list) {
                if (!shouldRemove(item, filterRemoval)) kept.add(item);
            }
            if (kept.size() == list.size() || kept.isEmpty()) return result;
            REMOVED.addAndGet(list.size() - kept.size());
            return kept;
        } catch (Throwable t) {
            Log.e(TAG, "filterTiles", t);
            return result;
        }
    }

    /** Diagnostics: tiles removed from lists since the app started. */
    static final java.util.concurrent.atomic.AtomicInteger REMOVED = new java.util.concurrent.atomic.AtomicInteger();

    private static boolean shouldRemove(Object item, boolean filterRemoval) {
        if (item == null) return false;
        Object viewModel = item;
        // Search results in list mode: SearchResults wraps a single tile.
        // (Class name check first: Reflect does not cache misses, so no lookup on every tile.)
        if (item.getClass().getName().endsWith(".SearchResults")) {
            Object tiles = Reflect.callOrNull(item, "getTileData");
            if (!(tiles instanceof Collection)) return false;
            Collection<?> collection = (Collection<?>) tiles;
            if (collection.size() != 1) return false;
            viewModel = collection.iterator().next();
        }
        if (viewModel == null) return false;
        Object id = Reflect.callOrNull(viewModel, "getTitleId");
        if (!(id instanceof String)) return false;
        String titleId = (String) id;
        if (hiddenSnapshot.containsKey(titleId)) return true;
        if (!filterRemoval) return false;
        int access = LanguageBadges.entitlementOf(viewModel);
        if (access == TileIcons.UNKNOWN) access = TileIcons.entitlement(titleId);
        return failsFilters(titleId, access);
    }

    // endregion

    static void toast(final String text) {
        final Context context = LanguageBadges.context();
        if (context == null) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
            } catch (Throwable t) {
                Log.e(TAG, "toast", t);
            }
        });
    }
}
