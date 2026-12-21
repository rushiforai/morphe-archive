package io.github.wunderwungiel.patches.eduvulcan.runtime;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** One message list of a web mailbox, newest rows first. */
enum WebFolder {
    RECEIVED("OdebraneSkrzynka", 1), SENT("WyslaneSkrzynka", 2), DELETED("UsunieteSkrzynka", 3);

    static final int PAGE = 50;
    /** Lookups cover only the newest rows. */
    static final int MAX_PAGES = 10;

    private final String list;
    /** The app's number for this folder. */
    final int number;

    WebFolder(String list, int number) {
        this.list = list;
        this.number = number;
    }

    /** @param cursor the last seen row, which the web repeats, or 0 for the newest rows */
    JsonArray page(WebSession session, String box, long cursor, int size) throws Exception {
        return session.get("api/" + list + "?globalKeySkrzynka=" + PortalSite.encode(box) +
            "&idLastWiadomosc=" + cursor + "&pageSize=" + size).getAsJsonArray();
    }

    /** @return the row, or null when it is not among the newest ones */
    JsonObject find(WebSession session, String box, String key) throws Exception {
        return find(session, box, Collections.singleton(key)).rows.get(key);
    }

    /** Reads the newest rows once for all keys and stops when every key was found. */
    Lookup find(WebSession session, String box, Collection<String> keys) throws Exception {
        Lookup lookup = new Lookup();
        long cursor = 0;
        for (int page = 0; page < MAX_PAGES; page++) {
            JsonArray rows = page(session, box, cursor, PAGE);
            for (JsonElement item : rows) {
                JsonObject row = item.getAsJsonObject();
                String key = MessageMapper.text(row, "apiGlobalKey");
                if (keys.contains(key)) lookup.rows.put(key, row);
            }
            if (rows.size() < PAGE) lookup.whole = true;
            if (lookup.whole || lookup.rows.size() == keys.size()) break;
            cursor = rows.get(rows.size() - 1).getAsJsonObject().get("id").getAsLong();
        }
        return lookup;
    }

    static final class Lookup {
        final Map<String, JsonObject> rows = new HashMap<>();
        /** The whole folder was read, so a missing key is certainly not in it. */
        boolean whole;
    }
}
