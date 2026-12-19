package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/**
 * One resumable traversal of the server's room list. Progress is saved with each page. A finished list stays valid
 * until {@link #due}, because native sync reports every later change. Never treat a short or empty page as the end.
 */
final class ChatRoomPages {
    interface Source { JSONObject read(String cursor) throws IOException, JSONException, InterruptedException; }

    static final long KEEP_MS = 7 * 86_400_000L;
    static final long RETRY_MS = 86_400_000L;
    private static final int MAX_IDLE = 3;

    private final Set<String> seen = new HashSet<>();
    private String next;
    private boolean resumed;
    private int idle;
    private boolean stalled;
    boolean complete;
    long due;

    String cursor() { return next; }
    boolean partial() { return !complete; }
    boolean resting() { return complete || stalled; }

    void restart() {
        next = null;
        resumed = complete = stalled = false;
        idle = 0;
        due = 0;
        seen.clear();
    }

    /** A clock that moved backwards must not freeze the list, so reject deadlines further out than we ever set. */
    void restore(String cursor, long until, boolean partial, long now) {
        if (now >= until || until - now > KEEP_MS) return;
        due = until;
        if (cursor != null && !cursor.isEmpty()) {
            next = cursor;
            resumed = true;
        } else if (partial) stalled = true;
        else complete = true;
    }

    void collect(ChatCatalog catalog, Source source, Runnable saved)
            throws IOException, JSONException, InterruptedException {
        if (stalled) throw new IOException();
        while (!complete) {
            JSONObject page;
            try {
                page = source.read(next);
            } catch (ChatDirectoryClient.Failure error) {
                // A saved cursor can expire. Start again once. Any other failure keeps the position.
                if (!resumed || (error.code != 400 && error.code != 404 && error.code != 410)) throw error;
                restart();
                continue;
            }
            JSONArray batch = page.getJSONArray("rooms");
            // Android's org.json turns JSON null into "null" in optString; treat both as end of list.
            String cursor = page.isNull("next_batch") ? "" : page.optString("next_batch", "").trim();
            if ("null".equalsIgnoreCase(cursor)) cursor = "";
            if (next == null) catalog.rooms.begin();
            resumed = false;
            catalog.rooms.page();
            int added = 0;
            for (int i = 0; i < batch.length(); i++) if (catalog.add(batch.getJSONObject(i))) added++;
            idle = added == 0 ? idle + 1 : 0;
            long now = System.currentTimeMillis();
            if (cursor.isEmpty()) {
                complete = true;
                next = null;
                due = now + KEEP_MS;
                seen.clear();
            } else if (!seen.add(cursor) || idle >= MAX_IDLE) {
                stalled = true;
                next = null;
                due = now + RETRY_MS;
            } else {
                next = cursor;
                due = now + RETRY_MS;
            }
            saved.run();
            if (stalled) throw new IOException();
        }
    }
}
