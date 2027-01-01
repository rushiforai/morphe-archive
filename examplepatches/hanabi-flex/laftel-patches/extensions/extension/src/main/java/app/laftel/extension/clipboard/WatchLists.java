package app.laftel.extension.clipboard;

import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.Utils;

/**
 * Titles of the user's 시청 기록, 보고싶다 and 다 본 작품 lists, as far as the app itself has loaded them
 * ({@link WatchListReader}). Kept in the app's private preferences, so that they are there after a
 * restart; nothing is requested from here.
 */
final class WatchLists {

    static final String HISTORY = "history";
    static final String WISH = "wish";
    static final String FINISHED = "finished";
    private static final String[] KEYS = {HISTORY, WISH, FINISHED};

    private static final String PREF_LIST = "clipboard.list.";
    /** Hash of the profile the lists belong to; another profile's lists are dropped. */
    private static final String PREF_OWNER = "clipboard.list_owner";
    private static final int MAX_TITLES = 1000;

    private static volatile int version;
    /** The profile the app loaded something for last, also while the lists are off. Not stored then. */
    private static String seenOwner;

    /** One saved list. */
    static final class Titles {
        final List<String> names;
        /** How many works the app says the list has; -1 unknown. */
        final int count;
        /**
         * How far count was above the names when the app had loaded all of it (works of the same name,
         * {@link #MAX_TITLES}); 0 before that.
         */
        final int unnamed;

        Titles(List<String> names, int count, int unnamed) {
            this.names = names;
            this.count = count;
            this.unnamed = unnamed;
        }

        /** Whether the list has works that the app has not loaded yet. */
        boolean hasMore() {
            return count - names.size() > unnamed;
        }
    }

    /** Pages the app is loading one after the other, from the first on. */
    static final class Pass {
        final String sorting;
        final Set<String> names = new LinkedHashSet<>();
        int next;

        Pass(String sorting) {
            this.sorting = sorting;
        }
    }

    private static final Map<String, Pass> passes = new HashMap<>();

    private WatchLists() {
    }

    /** Changes whenever a list does. */
    static int version() {
        return version;
    }

    static synchronized Titles get(String key) {
        SharedPreferences prefs = PatchSettings.prefs();
        String raw = prefs == null ? null : prefs.getString(PREF_LIST + key, null);
        if (raw != null) {
            try {
                JSONObject json = new JSONObject(raw);
                JSONArray array = json.getJSONArray("names");
                List<String> names = new ArrayList<>(array.length());
                for (int i = 0; i < array.length(); i++) names.add(array.getString(i));
                return new Titles(names, json.optInt("count", -1), json.optInt("unnamed", 0));
            } catch (JSONException ex) {
                Utils.logException("Title clipboard: saved list " + key + " is broken", ex);
            }
        }
        return new Titles(Collections.<String>emptyList(), -1, 0);
    }

    /**
     * The app loaded one page of a list.
     *
     * @param page  the titles in it.
     * @param size  how many works it had, with or without a title.
     * @param count how many the whole list has, or -1.
     */
    static synchronized void onPage(String key, List<String> page, int size, int offset, int count, String sorting) {
        SharedPreferences prefs = PatchSettings.prefs();
        // Asked again under the lock: the lists may have been switched off and cleared meanwhile.
        if (prefs == null || !TitleClipboard.isListsOn()) return;
        Titles old = get(key);
        Titles now = next(passes, key, old, page, size, offset, count, sorting);
        if (now.names.equals(old.names) && now.count == old.count && now.unnamed == old.unnamed) return;
        try {
            JSONObject json = new JSONObject();
            json.put("names", new JSONArray(now.names));
            json.put("count", now.count);
            json.put("unnamed", now.unnamed);
            SharedPreferences.Editor editor = prefs.edit().putString(PREF_LIST + key, json.toString());
            // Not every list names its profile: without an owner the next profile would take this one over.
            if (seenOwner != null && !prefs.contains(PREF_OWNER)) editor.putString(PREF_OWNER, seenOwner);
            editor.apply();
        } catch (JSONException ex) {
            Utils.logException("Title clipboard: list " + key + " not saved", ex);
            return;
        }
        version++;
        Utils.logDebug("Title clipboard: " + key + " has " + now.names.size() + " of " + now.count);
    }

    /**
     * The list after a page. The app loads only the first page again on most visits, and the same list
     * in more than one order (the 보고싶다 preview, the sort menu): titles known before stay, and only
     * when all pages were loaded one after the other are those that left the list dropped.
     */
    static Titles next(Map<String, Pass> passes, String key, Titles old, List<String> page, int size,
                       int offset, int count, String sorting) {
        Pass pass = offset == 0 ? new Pass(sorting) : passes.get(key);
        if (pass != null && pass.next == offset && pass.sorting.equals(sorting)) {
            pass.names.addAll(page);
            pass.next += size;
            passes.put(key, pass);
            if (count >= 0 && pass.next >= count) {
                passes.remove(key);
                List<String> all = limit(new ArrayList<>(pass.names));
                return new Titles(all, count, count - all.size());
            }
        }
        return new Titles(merge(old.names, page, offset), count, old.unnamed);
    }

    /** Puts a page at its place in the titles known so far. */
    static List<String> merge(List<String> old, List<String> page, int offset) {
        Set<String> added = new LinkedHashSet<>(page);
        List<String> result = new ArrayList<>(old.size() + page.size());
        for (String name : old) if (!added.contains(name)) result.add(name);
        result.addAll(Math.min(Math.max(0, offset), result.size()), added);
        return limit(result);
    }

    private static List<String> limit(List<String> names) {
        while (names.size() > MAX_TITLES) names.remove(names.size() - 1);
        return names;
    }

    /** The app loaded something for this profile: lists of another one are dropped. */
    static synchronized void onOwner(String profile) {
        String owner = Integer.toHexString(profile.hashCode());
        seenOwner = owner;
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null || !TitleClipboard.isListsOn()) return;
        String known = prefs.getString(PREF_OWNER, null);
        if (owner.equals(known)) return;
        SharedPreferences.Editor editor = prefs.edit().putString(PREF_OWNER, owner);
        if (known != null) {
            for (String key : KEYS) editor.remove(PREF_LIST + key);
            passes.clear();
            Utils.logDebug("Title clipboard: another profile, lists dropped");
        }
        editor.apply();
        version++;
    }

    static synchronized void clear() {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return;
        SharedPreferences.Editor editor = prefs.edit().remove(PREF_OWNER);
        passes.clear();
        for (String key : KEYS) editor.remove(PREF_LIST + key);
        editor.apply();
        version++;
    }
}
