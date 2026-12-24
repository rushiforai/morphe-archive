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
    static final int MORE_PAGES = 20;
    static final long BUDGET_MS = 10_000;
    /** A stopped scan is only worth carrying on for a moment: later, newer rows may match. */
    static final long RESUME_MS = 120_000;
    private static final Map<String, Stop> RESUME = new LinkedHashMap<String, Stop>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Stop> eldest) { return size() > 32; }
    };

    private static final class Stop {
        final String cursor;
        final long at = System.nanoTime();

        Stop(String cursor) { this.cursor = cursor; }
    }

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
    static String resume(String key) {
        if (key == null) return null;
        Stop stop;
        synchronized (RESUME) {
            stop = RESUME.remove(key);
        }
        return stop == null || System.nanoTime() - stop.at > TimeUnit.MILLISECONDS.toNanos(RESUME_MS) ? null : stop.cursor;
    }

    /**
     * Reads past pages that show nothing; throws when the budget ends with nothing to show yet.
     *
     * @param rowsShown whether the request continues a list that already shows rows
     * @param key from {@link #key} for the request as Reddit sent it, before any resume changed its cursor
     */
    static void fill(String op, String key, JSONObject data, boolean rowsShown, Pages pages) throws IOException {
        if (!emptyWithMore(op, data)) return;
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
        // A page that could not be read is not the end of the list either: an empty one would say so.
        if (!emptyWithMore(op, data)) return;
        if (rowsShown && ActivityRecovery.Unavailable.complete(failed)) {
            // Reddit's list was read to its end. An archive that is down is no reason for an error under it.
            end(op, data);
            return;
        }
        if (key != null) {
            synchronized (RESUME) {
                RESUME.put(key, new Stop(endCursor(op, data)));
            }
        }
        throw new Paused(failed);
    }

    private static void end(String op, JSONObject data) throws IOException {
        try {
            ActivityRows.connection(op, data).put("pageInfo", ActivityRows.pageInfo(null));
        } catch (JSONException invalid) {
            throw new IOException("Unexpected feed page", invalid);
        }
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

    /**
     * Names one request with the sort and filters it is read for, or null for other requests. A scan only skipped
     * rows its own filters left out, so another choice must start from the top.
     */
    static String key(String op, JSONObject variables) {
        if (variables == null || !ActivityRecovery.feed(op)) return null;
        String name = ActivityRecovery.name(op, variables);
        if (name == null) return null;
        ActivityFilters.State state = ActivityFilters.forFeed(name, ActivityRecovery.FEED.equals(op),
                ProfileRecovery.COMMENTS.equals(op));
        return op + "/" + name.toLowerCase(Locale.ROOT) + "/" + variables.optString("after", "") + "/"
                + variables.optString("sort") + variables.optString("time") + variables.optString("range") + "/"
                + (state == null ? "" : state.signature());
    }
}
