package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifySheet;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * What an extension keeps on the phone: a JSON object for each Spotify uri, the least recently changed
 * first, in SharedPreferences {@code spicetify_<name>}. It holds at most {@code cap} of them. Past that
 * the oldest goes when it {@code evicts}, and otherwise a new one is refused, so nothing the user wrote
 * is lost.
 * <p>
 * Every change writes the whole list, which the caps keep small. Every method is synchronized: the
 * bridge, menu and UI threads all use it.
 */
final class LocalData {
    private static final String ENTRIES = "entries";

    private final String name;
    private final int cap;
    private final boolean evicts;
    private Map<String, JSONObject> entries; // read from the preferences once

    LocalData(String name, int cap, boolean evicts) {
        this.name = name;
        this.cap = cap;
        this.evicts = evicts;
    }

    synchronized JSONObject get(Context context, String uri) {
        return entries(context).get(uri);
    }

    /** Keeps {@code entry} for {@code uri}, as the latest one. False when there's no room for a new one. */
    synchronized boolean put(Context context, String uri, JSONObject entry) {
        Map<String, JSONObject> kept = entries(context);
        if (kept.remove(uri) == null && kept.size() >= cap) {
            if (!evicts) return false;
            kept.remove(kept.keySet().iterator().next());
        }
        kept.put(uri, entry);
        save(context);
        return true;
    }

    synchronized void remove(Context context, String uri) {
        if (entries(context).remove(uri) != null) save(context);
    }

    /** A copy of every entry, the least recently changed first. */
    synchronized Map<String, JSONObject> all(Context context) {
        return new LinkedHashMap<>(entries(context));
    }

    synchronized void clear(Context context) {
        entries(context).clear();
        save(context);
    }

    private Map<String, JSONObject> entries(Context context) {
        if (entries != null) return entries;
        entries = new LinkedHashMap<>();
        try {
            // An array of [uri, entry] pairs, since a JSON object needn't keep their order.
            JSONArray saved = new JSONArray(preferences(context).getString(ENTRIES, "[]"));
            for (int i = 0; i < saved.length(); i++) {
                JSONArray pair = saved.getJSONArray(i);
                entries.put(pair.getString(0), pair.getJSONObject(1));
            }
        } catch (JSONException malformed) {
            Log.w("Spicetify", "Couldn't read " + name, malformed);
        }
        return entries;
    }

    private void save(Context context) {
        JSONArray saved = new JSONArray();
        for (Map.Entry<String, JSONObject> entry : entries.entrySet()) {
            saved.put(new JSONArray().put(entry.getKey()).put(entry.getValue()));
        }
        preferences(context).edit().putString(ENTRIES, saved.toString()).apply();
    }

    private SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences("spicetify_" + name, Context.MODE_PRIVATE);
    }

    /** A settings row that asks first, then runs {@code clear}. Its failures become extension {@code id}'s status. */
    static void clearRow(LinearLayout rows, String id, String title, String question, Runnable clear) {
        confirmRow(rows, id, title, null, title + "?", question, "Clear", clear);
    }

    /** As {@link #clearRow}, for removing one kept thing, named by {@code title} and {@code detail}. */
    static void removeRow(LinearLayout rows, String id, String title, String detail, Runnable remove) {
        confirmRow(rows, id, title, detail, "Remove this?", title + ", " + detail, "Remove", remove);
        describeLastRow(rows, title, detail);
    }

    /** Has a screen reader say the detail of the last row too, which it otherwise leaves out of an action row. */
    static void describeLastRow(LinearLayout rows, String title, String detail) {
        if (detail != null) rows.getChildAt(rows.getChildCount() - 1).setContentDescription(title + ". " + detail);
    }

    private static void confirmRow(LinearLayout rows, String id, String title, String detail, String heading,
            String question, String button, Runnable action) {
        Context context = rows.getContext();
        SpotifyStyle.actionRow(rows, title, detail, view -> Skips.tap(id, () ->
                new SpotifySheet(context, heading, question)
                        .primary(button, () -> {
                            Skips.tap(id, action);
                            return true;
                        })
                        .secondary("Cancel")
                        .show()));
    }

    /** "1 song", "3 songs". */
    static String count(int number, String noun) {
        return number + " " + noun + (number == 1 ? "" : "s");
    }
}
