package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Keeps a filtered profile or community feed from stalling on a page the filter empties. Reddit asks for the next
 * page only while the end of a list it can see is on screen, so after an empty page it would show its loading
 * Snoo forever. One request therefore reads on, through Reddit's pages and the archive, until something matches
 * or {@link #MORE_PAGES} pages or {@link #BUDGET_MS} have gone by. Then it fails and Reddit shows its own paging
 * error with Try again; that retry carries on from where the scan stopped instead of reading the same pages again.
 */
final class FeedPacing {
    static final int MORE_PAGES = 6;
    static final long BUDGET_MS = 10_000;
    private static final Map<String, String> RESUME = new LinkedHashMap<String, String>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) { return size() > 32; }
    };

    /** The scan stopped with nothing to show; Reddit's Try again carries on from where it stopped. */
    static final class Paused extends IOException {
        Paused(Throwable cause) { super("Nothing to show yet", cause); }
    }

    interface Pages {
        /** The recovered data of the page after {@code cursor}, or null when it cannot be read now. */
        JSONObject read(String cursor) throws Exception;
    }

    private FeedPacing() {}

    /** Where a retried request should carry on, or null to read the cursor it asks for. */
    static String resume(String op, JSONObject variables) {
        String key = key(op, variables);
        if (key == null) return null;
        synchronized (RESUME) {
            return RESUME.remove(key);
        }
    }

    /** Reads past pages that show nothing; throws when the budget ends with nothing to show yet. */
    static void fill(String op, JSONObject variables, JSONObject data, Pages pages) throws IOException {
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(BUDGET_MS);
        int read = 0;
        Exception failed = null;
        try {
            while (emptyWithMore(op, data) && read < MORE_PAGES && System.nanoTime() < deadline) {
                JSONObject more = pages.read(endCursor(op, data));
                if (more == null) break;
                carry(op, data, more);
                read++;
            }
        } catch (Exception unavailable) {
            // A slow or failed page also waits for Try again, which reads it again.
            if (unavailable instanceof InterruptedException) Thread.currentThread().interrupt();
            failed = unavailable;
        }
        if ((read == 0 && failed == null) || !emptyWithMore(op, data)) return;
        String key = key(op, variables);
        if (key != null) {
            synchronized (RESUME) {
                RESUME.put(key, endCursor(op, data));
            }
        }
        throw new Paused(failed);
    }

    static boolean emptyWithMore(String op, JSONObject data) {
        JSONObject connection = data == null ? null : ActivityRows.connection(op, data);
        if (connection == null || endCursor(op, data) == null) return false;
        JSONArray edges = connection.optJSONArray("edges");
        for (int i = 0; edges != null && i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            if (shown(edge == null ? null : edge.optJSONObject("node"))) return false;
        }
        return true;
    }

    static String endCursor(String op, JSONObject data) {
        JSONObject connection = data == null ? null : ActivityRows.connection(op, data);
        JSONObject info = connection == null ? null : connection.optJSONObject("pageInfo");
        if (info == null || !info.optBoolean("hasNextPage") || info.isNull("endCursor")) return null;
        String cursor = info.optString("endCursor");
        return cursor.isEmpty() ? null : cursor;
    }

    /** Adds the next page's rows and cursor to a page that showed nothing, keeping its banners and sort row. */
    static void carry(String op, JSONObject data, JSONObject more) throws IOException {
        JSONObject into = ActivityRows.connection(op, data);
        JSONObject from = ActivityRows.connection(op, more);
        if (into == null || from == null) throw new IOException("Unexpected feed page");
        try {
            JSONArray edges = into.optJSONArray("edges");
            if (edges == null) into.put("edges", edges = new JSONArray());
            JSONArray added = from.optJSONArray("edges");
            for (int i = 0; added != null && i < added.length(); i++) {
                JSONObject edge = added.optJSONObject(i);
                if (edge != null && shown(edge.optJSONObject("node"))) edges.put(edge);
            }
            into.put("pageInfo", from.has("pageInfo") ? from.get("pageInfo") : ActivityRows.pageInfo(null));
            if (into.has("dist")) into.put("dist", edges.length());
        } catch (JSONException invalid) {
            throw new IOException("Unexpected feed page", invalid);
        }
    }

    private static boolean shown(JSONObject node) {
        return node != null && !ActivityRows.banner(node) && !ActivityRows.isSortEdge(node);
    }

    private static String key(String op, JSONObject variables) {
        if (variables == null || !ActivityRecovery.feed(op)) return null;
        String name = ActivityRecovery.name(op, variables);
        return name == null ? null : op + "/" + name.toLowerCase(Locale.ROOT) + "/" + variables.optString("after", "");
    }
}
