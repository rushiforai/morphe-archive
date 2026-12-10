package app.variablenine.archive.shift;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.variablenine.archive.merge.Cursor;

/**
 * Asks the Arctic Shift archive what a person posted or commented.
 *
 * <p>Arctic Shift is a free service run by a volunteer. It is asked as little as
 * possible: one request per page that is shown, a second one only when something about
 * the posts that comments are under is missing, never in a loop, and not at all for a
 * while after it said it is busy. Which posts the second one asks about depends on
 * what the archive's own records lack, and on nothing about the person who is looking.
 * How far down a list the archive is asked is another matter: where nothing it returned
 * for a page can be shown to that person, it is asked for older things, a few times at
 * the most.</p>
 *
 * <p>The requests go out over the platform's own connection, never through the Reddit
 * app's network stack. That stack adds the signed-in person's Reddit token and device
 * ids to everything that passes through it, and none of that may reach a third party.
 * What the archive is sent: the name of the profile that is being looked at, the time
 * from which on its things are wanted, the ids of posts that comments are under where
 * their titles or their marks are missing, and a name for this patch that is the same
 * on every phone. What it sees besides is the network address the request comes from,
 * as every server does.</p>
 */
public final class ArcticShift {

    /** Tests point this at a server on the same machine. */
    static volatile String base = "https://arctic-shift.photon-reddit.com";

    /**
     * Things asked for at once, the most the archive hands out with a fixed number. Fewer
     * would mean more requests for the same list, and requests are what the archive
     * counts. A hundred comments are about 200 kB, sent packed as 25 kB.
     */
    public static final int LIMIT = 100;

    private static final int CONNECT_TIMEOUT_MS = 3_000;
    private static final int READ_TIMEOUT_MS = 5_000;
    /** A page of LIMIT things is a few hundred kB. Far more than that is not an answer to our question. */
    private static final int MAX_BYTES = 4 * 1024 * 1024;

    /**
     * After this many failures in a row the archive is left alone for a while, and for
     * twice as long after every further failure. Until then every profile that is opened
     * waits for an archive that does not answer. An answer that did not come in the time
     * a page could wait for it is a failure too: see {@link #tooSlow}.
     */
    private static final int FAILURES_BEFORE_PAUSE = 2;
    private static final long PAUSE_MS = 60_000;
    private static final long LONGEST_PAUSE_MS = 10 * 60_000;

    /** The archive takes up to 500 ids at once. */
    private static final int MOST_IDS = 400;

    /** What the archive has about a post that a comment is under. */
    public static final class About {
        /** Null: the archive has none. */
        public final String title;
        /** Whether the post was marked as mature when the archive saw it. Null: its record does not say. */
        public final Boolean mature;

        About(String title, Boolean mature) {
            this.title = title;
            this.mature = mature;
        }
    }

    /** A post the archive was asked about and does not have. */
    private static final About UNKNOWN = new About(null, null);

    /**
     * Posts that were asked about before. People comment under the same post many times,
     * and a list is scrolled page after page: without this the same posts would be
     * asked about with every page.
     */
    private static final Map<String, About> POSTS = new LinkedHashMap<String, About>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, About> eldest) {
            return size() > 2_000;
        }
    };

    private static final Object LOCK = new Object();
    private static int failures;
    private static long pausedUntil;

    private ArcticShift() {
    }

    /** One answer of the archive. */
    public static final class Page {
        public final List<Thing> things;
        /** The archive returned as many things as were asked for, so it may hold older ones. */
        public final boolean more;

        Page(List<Thing> things, boolean more) {
            this.things = things;
            this.more = more;
        }
    }

    /** A request that can be given up from another thread. */
    public static final class Call {
        private volatile HttpURLConnection connection;
        private volatile boolean cancelled;
        /** Counted as a failure already. Read and written with {@link #LOCK} held. */
        private boolean counted;

        public void cancel() {
            cancelled = true;
            HttpURLConnection c = connection;
            if (c != null) {
                try {
                    c.disconnect();
                } catch (Throwable ignored) {
                    // Giving up cannot fail in a way that matters.
                }
            }
        }
    }

    /** @return false while the archive is being left alone after failures or a "slow down" */
    public static boolean available() {
        synchronized (LOCK) {
            return now() >= pausedUntil;
        }
    }

    /** @return for how many more milliseconds the archive is being left alone, 0 if it is not */
    public static long pauseLeft() {
        synchronized (LOCK) {
            return Math.max(0, pausedUntil - now());
        }
    }

    /**
     * Whoever asked could not wait any longer for the answer. To the page that waited,
     * an archive that answers too late is one that does not answer, and it is left alone
     * after as many of these as after any other failure. Not for a request that was
     * given up because the app no longer wants the page.
     */
    public static void tooSlow(Call call) {
        failed(call);
    }

    /** Whether a name can be a Reddit user name. Nothing else is ever put into an address. */
    public static boolean isUserName(String name) {
        if (name == null || name.isEmpty() || name.length() > 40) return false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            boolean ok = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == '-';
            if (!ok) return false;
        }
        return true;
    }

    /**
     * The newest things of a person, newest first.
     *
     * @param notNewerThan only things made in this second or earlier; {@link Cursor#NEWEST} for no bound
     * @throws IOException when the archive cannot be reached, is busy, or answers something else than a list
     */
    public static Page search(Call call, boolean posts, String author, long notNewerThan) throws IOException {
        if (!isUserName(author)) throw new IOException("name");
        if (!available()) throw new IOException("paused");

        StringBuilder url = new StringBuilder(base).append("/api/").append(posts ? "posts" : "comments")
                .append("/search?author=").append(URLEncoder.encode(author, "UTF-8"))
                .append("&sort=desc&limit=").append(LIMIT);
        // The archive's "before" leaves the named second out (tried on 2026-12-09), so the
        // second after is named. Should that ever change, whoever merges drops the surplus.
        if (notNewerThan != Cursor.NEWEST) url.append("&before=").append(notNewerThan + 1);

        JSONArray data = list(call, url.toString());
        List<Thing> things = new ArrayList<>(data.length());
        for (int i = 0; i < data.length(); i++) {
            JSONObject o = data.optJSONObject(i);
            Thing thing = posts ? Thing.post(o) : Thing.comment(o);
            // Asked for one person's things, and nothing else is ever put on that person's profile.
            if (thing != null && author.equalsIgnoreCase(thing.author)) things.add(thing);
        }
        return new Page(things, data.length() >= LIMIT);
    }

    /**
     * The posts that comments are under, for comments that the archive stored without
     * the title of their post or without its mark.
     *
     * @return what the archive has, by post id; posts it does not have are left out
     */
    public static Map<String, About> posts(Call call, Set<String> postIds) throws IOException {
        Map<String, About> out = new HashMap<>();
        Set<String> ids = new LinkedHashSet<>();
        synchronized (POSTS) {
            for (String id : postIds) {
                if (!Thing.isId(id)) continue;
                About known = POSTS.get(id);
                if (known == null) {
                    if (ids.size() < MOST_IDS) ids.add(id);
                } else if (known != UNKNOWN) {
                    out.put(id, known);
                }
            }
        }
        if (ids.isEmpty()) return out;
        if (!available()) throw new IOException("paused");

        StringBuilder url = new StringBuilder(base).append("/api/posts/ids?fields=id,title,over_18&ids=");
        boolean first = true;
        for (String id : ids) {
            if (!first) url.append(',');
            url.append(id);
            first = false;
        }
        JSONArray data = list(call, url.toString());
        Map<String, About> found = new HashMap<>();
        for (int i = 0; i < data.length(); i++) {
            JSONObject o = data.optJSONObject(i);
            if (o == null) continue;
            Object id = o.opt("id");
            // Only what was asked about. An answer is not taken at its word about anything else.
            if (!(id instanceof String) || !ids.contains(id)) continue;
            Object title = o.opt("title");
            found.put((String) id, new About(title instanceof String ? (String) title : null, Thing.mark(o)));
        }
        out.putAll(found);
        synchronized (POSTS) {
            // What the archive does not have is remembered too.
            for (String id : ids) POSTS.put(id, found.containsKey(id) ? found.get(id) : UNKNOWN);
        }
        return out;
    }

    private static JSONArray list(Call call, String url) throws IOException {
        try {
            String text = get(call, url);
            JSONObject root = new JSONObject(text);
            JSONArray data = root.optJSONArray("data");
            // A busy archive answers {"data":null,"error":"Timeout. Maybe slow down a bit"},
            // with status 422, which does not get this far. This is for the same text sent as a success.
            if (data == null) throw new IOException("no list");
            succeeded();
            return data;
        } catch (Busy e) {
            throw e;
        } catch (IOException e) {
            if (!call.cancelled) failed(call);
            throw e;
        } catch (Exception e) {
            if (!call.cancelled) failed(call);
            throw new IOException("unreadable");
        }
    }

    private static String get(Call call, String url) throws IOException {
        if (call.cancelled) throw new IOException("cancelled");
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        call.connection = connection;
        try {
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("Accept", "application/json");
            // Without this the platform sends one of its own, which names the phone's model and system.
            connection.setRequestProperty("User-Agent", "ProfileArchive/1 (patch for the Reddit Android app)");

            int status = connection.getResponseCode();
            if (status == 429) {
                // "Seconds until reset", says the archive's documentation.
                long seconds = 60;
                try {
                    seconds = Long.parseLong(connection.getHeaderField("X-RateLimit-Reset").trim());
                } catch (Exception ignored) {
                    // No usable header: a minute.
                }
                pause(Math.max(1_000, Math.min(LONGEST_PAUSE_MS, seconds * 1_000)));
                throw new Busy();
            }
            if (status != 200) throw new IOException("status");

            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream(64 * 1024);
                byte[] chunk = new byte[16 * 1024];
                int n;
                while ((n = in.read(chunk)) != -1) {
                    if (bytes.size() + n > MAX_BYTES) throw new IOException("too large");
                    bytes.write(chunk, 0, n);
                }
                return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            call.connection = null;
            connection.disconnect();
        }
    }

    private static void succeeded() {
        synchronized (LOCK) {
            failures = 0;
        }
    }

    /** Counts a request as a failure, once, whoever notices it first. */
    private static void failed(Call call) {
        synchronized (LOCK) {
            if (call.counted) return;
            call.counted = true;
            failures++;
            if (failures < FAILURES_BEFORE_PAUSE) return;
            int doublings = Math.min(failures - FAILURES_BEFORE_PAUSE, 10);
            long pause = Math.min(LONGEST_PAUSE_MS, PAUSE_MS << doublings);
            pausedUntil = Math.max(pausedUntil, now() + pause);
        }
    }

    /** The archive said how long to stay away. */
    private static void pause(long ms) {
        synchronized (LOCK) {
            pausedUntil = Math.max(pausedUntil, now() + ms);
        }
    }

    /** The archive asked for fewer requests. It said for how long, which is not a failure to count. */
    private static final class Busy extends IOException {
        Busy() {
            super("busy");
        }
    }

    /** For tests: forget failures and pauses. */
    static void reset() {
        synchronized (LOCK) {
            failures = 0;
            pausedUntil = 0;
        }
        synchronized (POSTS) {
            POSTS.clear();
        }
    }

    private static long now() {
        return System.nanoTime() / 1_000_000;
    }
}
