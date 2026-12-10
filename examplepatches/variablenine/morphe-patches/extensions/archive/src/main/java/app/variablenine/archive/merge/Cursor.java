package app.variablenine.archive.merge;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

/**
 * Where a merged list stands after a page, packed into the "next page" cursor that is
 * handed to the Reddit app.
 *
 * <p>The app treats a cursor as an opaque string and sends it back untouched to ask for
 * the next page. That makes the cursor the one place where state can be kept without
 * remembering anything in memory: whatever is needed to continue is in here, so paging
 * survives the app being put away and reopened, and two profiles open at once cannot
 * get mixed up.</p>
 */
public final class Cursor {

    /**
     * Marks a cursor as ours. The colon cannot occur in a cursor made by Reddit, which
     * are either thing ids or base64.
     */
    static final String PREFIX = "pa1:";

    /** No upper bound yet: the first page. */
    public static final long NEWEST = Long.MAX_VALUE;

    /** Reddit's own cursor to ask Reddit's next page with. Null: from the start. */
    public final String live;

    /**
     * Everything newer than this second (UTC) has been shown. Things made in exactly
     * this second have been shown only if they are in {@link #shown}.
     */
    public final long before;

    /** Ids already shown among the things made in the second {@link #before}. */
    public final List<String> shown;

    /** Reddit has nothing more: only the archive is left. */
    public final boolean liveDone;

    /**
     * The page {@link #live} points at was shown in part. It is asked for again and
     * what was shown is left out.
     */
    public final boolean again;

    /** Ids that were shown out of order (pinned posts) and must not be added a second time. */
    public final List<String> pinned;

    public Cursor(String live, long before, List<String> shown, boolean liveDone, boolean again,
                  List<String> pinned) {
        this.live = live;
        this.before = before;
        this.shown = shown == null ? Collections.<String>emptyList() : shown;
        this.liveDone = liveDone;
        this.again = again;
        this.pinned = pinned == null ? Collections.<String>emptyList() : pinned;
    }

    /** The state before the first page. */
    public static Cursor start() {
        return new Cursor(null, NEWEST, null, false, false, null);
    }

    public static boolean isOurs(String cursor) {
        return cursor != null && cursor.startsWith(PREFIX);
    }

    public String encode() {
        try {
            JSONObject o = new JSONObject();
            if (live != null) o.put("c", live);
            if (before != NEWEST) o.put("t", before);
            if (!shown.isEmpty()) o.put("x", new JSONArray(shown));
            if (liveDone) o.put("d", true);
            if (again) o.put("a", true);
            if (!pinned.isEmpty()) o.put("p", new JSONArray(pinned));
            byte[] bytes = o.toString().getBytes(StandardCharsets.UTF_8);
            return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        } catch (Exception e) {
            // JSONObject.put only refuses values that are never put here.
            throw new IllegalStateException(e);
        }
    }

    /** @return null if the text is not a cursor made by {@link #encode()}. */
    public static Cursor decode(String text) {
        if (!isOurs(text)) return null;
        try {
            byte[] bytes = Base64.getUrlDecoder().decode(text.substring(PREFIX.length()));
            JSONObject o = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            String live = o.has("c") ? o.getString("c") : null;
            long before = o.has("t") ? o.getLong("t") : NEWEST;
            return new Cursor(live, before, strings(o.optJSONArray("x")), o.optBoolean("d", false),
                    o.optBoolean("a", false), strings(o.optJSONArray("p")));
        } catch (Exception e) {
            return null;
        }
    }

    private static List<String> strings(JSONArray array) throws Exception {
        if (array == null) return null;
        List<String> out = new ArrayList<>(array.length());
        for (int i = 0; i < array.length(); i++) out.add(array.getString(i));
        return out;
    }
}
