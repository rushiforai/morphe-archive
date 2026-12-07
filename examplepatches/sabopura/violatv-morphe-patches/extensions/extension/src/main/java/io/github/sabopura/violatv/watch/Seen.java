package io.github.sabopura.violatv.watch;

import android.content.SharedPreferences;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;

/**
 * What was already told, so each stream tells each reason once: a key per reason (Situations) and when it was told.
 * Kept in this app only; keys older than KEEP_MILLIS go, and at most MOST stay (the oldest go first). A stored value
 * that can't be read counts as nothing told.
 */
final class Seen {
    static final String KEY = "seen";
    /** A stream lasts a day at most, and its id is never used again; two days covers one that ran past midnight. */
    static final long KEEP_MILLIS = 2L * 24 * 60 * 60 * 1000;
    static final int MOST = 300;

    final Map<String, Long> told = new LinkedHashMap<>();
    final long now;

    Seen(long now) {
        this.now = now;
    }

    static Seen read(SharedPreferences store, long now) {
        Seen seen = new Seen(now);
        List<Map.Entry<String, Long>> kept = new ArrayList<>();
        try {
            JSONObject stored = new JSONObject(store.getString(KEY, "{}"));
            for (Iterator<String> keys = stored.keys(); keys.hasNext(); ) {
                String key = keys.next();
                long at = stored.optLong(key);
                if (now - at < KEEP_MILLIS && at <= now) kept.add(new AbstractMap.SimpleEntry<>(key, at));
            }
        } catch (Exception unreadable) {
            kept.clear();
        }
        // JSON keeps no order: oldest first again, so the oldest go first when there are too many.
        kept.sort((one, other) -> Long.compare(one.getValue(), other.getValue()));
        for (Map.Entry<String, Long> entry : kept) seen.told.put(entry.getKey(), entry.getValue());
        return seen;
    }

    /** Whether [key] is new; it counts as told from now on. */
    boolean first(String key) {
        if (told.containsKey(key)) return false;
        told.put(key, now);
        return true;
    }

    void write(SharedPreferences store) throws Exception {
        JSONObject kept = new JSONObject();
        int skip = Math.max(0, told.size() - MOST);
        for (Map.Entry<String, Long> entry : told.entrySet()) {
            if (skip-- > 0) continue;
            kept.put(entry.getKey(), entry.getValue());
        }
        store.edit().putString(KEY, kept.toString()).commit();
    }
}
