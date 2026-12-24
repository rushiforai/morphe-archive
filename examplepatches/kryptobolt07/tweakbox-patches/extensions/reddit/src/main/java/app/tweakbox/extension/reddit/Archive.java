package app.tweakbox.extension.reddit;

import android.util.Log;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Reads the public Arctic Shift archive of Reddit (ADR 0019). Off until the user switches on the archive, and then
 * only ids, a username or a community name are sent: never Reddit credentials, the reader's account or cookies.
 * Public pages are cached privately for a day, scoped to the active account.
 */
final class Archive {
    private static final String LOG_TAG = "TweakboxArchive";
    private static final String BASE = "https://arctic-shift.photon-reddit.com/api/";
    /** Arctic Shift accepts more, but replies stay bounded. */
    static final int MAX_IDS = 100;
    static final int PAGE = 25;
    private static final int AUTHOR_PAGE = 100;
    private static final long TIMEOUT_S = 12;
    /** Largest reply read, so a broken or hostile reply cannot fill memory. */
    private static final long MAX_BYTES = 4L * 1024 * 1024;
    private static final int CACHE_SIZE = 1000;

    private static final Object LOCK = new Object();
    private static final long MIN_SPACING_MS = 350L;
    private static volatile OkHttpClient http;
    private static long coolUntil;
    private static long nextRequestAt;
    /** An archive that is down answers nobody. Asking it for every page would only hold each of them up. */
    private static final int DOWN_AFTER = 2;
    private static final long DOWN_MS = 30_000L;
    private static int failures;
    private static long downUntil;

    /** Counts an unanswered request or a server error, and pauses requests after {@link #DOWN_AFTER} in a row. */
    static void answered(boolean ok, long now) {
        synchronized (LOCK) {
            if (ok) {
                failures = 0;
                downUntil = 0;
            } else if (++failures >= DOWN_AFTER) {
                downUntil = now + DOWN_MS;
            }
        }
    }

    static boolean down(long now) {
        synchronized (LOCK) { return now < downUntil; }
    }

    private static volatile Archive current = new Archive();
    /** Records by fullname ({@code t1_…}, {@code t3_…}). A {@code null} value means the archive does not have it. */
    private final Map<String, JSONObject> cache = new LinkedHashMap<String, JSONObject>(256, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, JSONObject> eldest) {
            return size() > CACHE_SIZE;
        }
    };

    final ActivityRecovery activity = new ActivityRecovery();
    private Archive() {}

    static Archive session() { return current; }
    boolean active() { return this == current && ExtraFeatures.archive(); }

    enum Kind {
        COMMENT("comments", "t1_"), POST("posts", "t3_");
        final String path;
        final String prefix;
        Kind(String path, String prefix) { this.path = path; this.prefix = prefix; }
    }

    private static volatile String owner;

    static synchronized void bind(Object id, boolean switched) {
        if (switched) clear();
        String digest = id == null ? null : ArchiveStore.digest(id.toString());
        owner = digest == null ? null : digest + "-";
        store = null;
    }

    /** Forgets everything, as on an account switch. */
    static synchronized void clear() {
        current = new Archive();
        SearchStreams.clear();
        NativeSearchReplay.clear();
        ArchiveStore kept = ArchiveStore.app("");
        if (kept != null) kept.clear();
        store = null;
        ArchiveComments.clear();
        NsfwPolicy.reset();
        AuthorIcons.clear();
        CommentCommunities.clear();
        ActivityBadges.clear();
        ActivityFilters.clear();
    }

    /**
     * Archive records for the given ids (with or without their prefix), keyed by fullname. Missing ids are left out.
     * Blocks the calling thread: never call it on the main thread.
     */
    Map<String, JSONObject> byIds(Kind kind, Collection<String> ids) {
        Map<String, JSONObject> found = new HashMap<>();
        List<String> wanted = new ArrayList<>();
        synchronized (LOCK) {
            for (String raw : ids) {
                String id = bare(raw, kind.prefix);
                if (id == null) continue;
                String key = kind.prefix + id;
                if (cache.containsKey(key)) {
                    JSONObject known = cache.get(key);
                    if (known != null) found.put(key, known);
                } else if (!wanted.contains(id)) {
                    wanted.add(id);
                }
            }
        }
        ArchiveStore disk = kind == Kind.POST && !wanted.isEmpty() ? store() : null;
        if (disk != null) {
            long now = System.currentTimeMillis();
            for (java.util.Iterator<String> it = wanted.iterator(); it.hasNext();) {
                String id = it.next();
                JSONObject saved = disk.post(id, now);
                if (saved == null) continue;
                found.put(kind.prefix + id, saved);
                synchronized (LOCK) { cache.put(kind.prefix + id, saved); }
                it.remove();
            }
        }
        for (List<String> batch : batches(wanted, MAX_IDS)) {
            JSONArray data = get(HttpUrl.parse(BASE + kind.path + "/ids").newBuilder()
                    .addQueryParameter("ids", String.join(",", batch))
                    .addQueryParameter("md2html", "false")
                    .build());
            if (data == null) break;
            Map<String, JSONObject> page = new HashMap<>();
            for (int i = 0; i < data.length(); i++) {
                JSONObject record = data.optJSONObject(i);
                String id = record == null ? null : bare(record.optString("id", null), kind.prefix);
                if (id != null && batch.contains(id)) page.put(kind.prefix + id, record);
            }
            synchronized (LOCK) {
                for (String id : batch) remember(kind, kind.prefix + id, page.get(kind.prefix + id));
            }
            found.putAll(page);
        }
        return found;
    }

    // Called under LOCK. An overlapping empty or placeholder page cannot erase an earlier success.
    private void remember(Kind kind, String key, JSONObject value) {
        JSONObject old = cache.get(key);
        if (old != null && value == null) return;
        if (kind == Kind.COMMENT && old != null && ThreadRecovery.usable(old.optString("body", null))
                && ThreadRecovery.allowed(value) && (!ThreadRecovery.usable(value.optString("body", null))
                || value.isNull("author") && !old.isNull("author"))) return;
        cache.put(key, value);
    }

    void rememberThread(String post, List<JSONObject> rows) {
        if (rows == null) return;
        synchronized (LOCK) {
            for (JSONObject row : rows) {
                String id = bare(row.optString("id"), "t1_");
                if (id != null && post.equalsIgnoreCase(row.optString("link_id"))) remember(Kind.COMMENT, "t1_" + id, row);
            }
        }
    }

    JSONObject cachedPost(String id) {
        synchronized (LOCK) { return cache.get(id); }
    }

    Map<String, JSONObject> knownComments(Collection<String> ids) {
        Map<String, JSONObject> known = new HashMap<>();
        synchronized (LOCK) {
            for (String id : ids) {
                JSONObject row = cache.get(id);
                if (row != null) known.put(id, row);
            }
        }
        return known;
    }

    /** Whether the archive already answered for this record, even if only to say it has none. */
    boolean answered(Kind kind, String fullname) {
        String id = bare(fullname, kind.prefix);
        if (id == null) return false;
        synchronized (LOCK) { return cache.containsKey(kind.prefix + id); }
    }

    /**
     * One page of a user's or a community's archived activity, newest first. {@code before} is the
     * {@code created_utc} of the last record on the previous page, or 0 for the first page. Null when the archive
     * cannot answer now.
     */
    List<JSONObject> page(Kind kind, String author, String subreddit, long before) {
        return page(kind, author, subreddit, before, false);
    }

    /** One page of archived activity in newest-first ({@code ascending=false}) or oldest-first order. */
    List<JSONObject> page(Kind kind, String author, String subreddit, long boundary, boolean ascending) {
        // A small first read helps cold profiles. Later author pages cost about the same at 100 rows as at 10, and
        // skipping long runs of ineligible rows (a quarantined community, say) would otherwise take ten times the calls.
        return page(kind, author, subreddit, boundary, ascending,
                author == null && kind == Kind.POST ? PAGE : boundary > 0 && author != null ? AUTHOR_PAGE : 10);
    }

    /**
     * A newest-first page sized for a search scan, which matches terms on the device: the largest page the archive
     * serves, since most rows will not match. Null when the archive cannot answer now.
     */
    List<JSONObject> scan(Kind kind, String author, String subreddit, long before) {
        return page(kind, author, subreddit, before, false, AUTHOR_PAGE);
    }

    private List<JSONObject> page(Kind kind, String author, String subreddit, long boundary, boolean ascending,
                                  int size) {
        int[] limit = {size};
        JSONArray data = pageRaw(kind, author, subreddit, boundary, ascending, limit);
        if (data == null) return null;
        Records records = new Records(limit[0]);
        synchronized (LOCK) {
            for (int i = 0; i < data.length(); i++) {
                JSONObject record = data.optJSONObject(i);
                String id = record == null ? null : bare(record.optString("id", null), kind.prefix);
                if (id == null) continue;
                records.add(record);
                if ((author == null || author.equalsIgnoreCase(record.optString("author")))
                        && (subreddit == null || subreddit.equalsIgnoreCase(record.optString("subreddit")))) {
                    remember(kind, kind.prefix + id, record);
                }
            }
        }
        return records;
    }

    /** One archive page and the page size it was asked for: a full page means more may follow. */
    static final class Records extends ArrayList<JSONObject> {
        final int limit;

        Records(int limit) {
            this.limit = limit;
        }

        boolean full() {
            return size() >= limit;
        }
    }

    private JSONArray pageRaw(Kind kind, String author, String subreddit, long boundary, boolean ascending,
                              int[] asked) {
        int limit = asked[0];
        HttpUrl.Builder url = HttpUrl.parse(BASE + kind.path + "/search").newBuilder()
                .addQueryParameter("sort", ascending ? "asc" : "desc")
                .addQueryParameter("limit", String.valueOf(limit));
        if (author != null) url.addQueryParameter("author", author.toLowerCase(java.util.Locale.ROOT));
        if (subreddit != null) url.addQueryParameter("subreddit", subreddit);
        if (boundary > 0) url.addQueryParameter(ascending ? "after" : "before", String.valueOf(boundary));
        JSONArray data = get(url.build(), limit > 10 ? 0 : 1);
        if (data == null && limit > 10 && active() && !coolingDown() && !down(System.currentTimeMillis())) {
            try { Thread.sleep(600); } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return null;
            }
            // A busy archive answers smaller pages; the caller pages on, judging fullness against this size.
            asked[0] = 10;
            return pageRaw(kind, author, subreddit, boundary, ascending, asked);
        }
        return data;
    }

    /**
     * Comments of one post created between {@code after} and {@code before} (epoch seconds, exclusive), oldest first,
     * at most {@code pages} pages. Null when the archive cannot answer now.
     */
    List<JSONObject> threadWindow(String postId, long after, long before, int pages) {
        String id = bare(postId, Kind.POST.prefix);
        if (id == null) return null;
        List<JSONObject> records = new ArrayList<>();
        long from = after;
        for (int page = 0; page < pages; page++) {
            JSONArray data = get(HttpUrl.parse(BASE + "comments/search").newBuilder()
                    .addQueryParameter("link_id", id)
                    .addQueryParameter("after", String.valueOf(from))
                    .addQueryParameter("before", String.valueOf(before))
                    .addQueryParameter("sort", "asc")
                    .addQueryParameter("limit", String.valueOf(PAGE))
                    .addQueryParameter("md2html", "false")
                    .build());
            if (data == null) return page == 0 ? null : records;
            long last = from;
            for (int i = 0; i < data.length(); i++) {
                JSONObject record = data.optJSONObject(i);
                if (record == null) continue;
                records.add(record);
                last = Math.max(last, record.optLong("created_utc", last));
            }
            if (data.length() < PAGE || last <= from) break;
            // Records sharing the boundary second are read again on the next page; callers match by id or time.
            from = last - 1;
        }
        return records;
    }

    /**
     * A whole thread's comments, oldest first, up to {@code pages} pages of 100. The archive answers large threads
     * only in this order, and when a page of 100 runs too long it is asked for pages of 25 instead. Null when it
     * cannot answer now.
     */
    List<JSONObject> thread(String postId, int pages) {
        List<JSONObject> records = thread(postId, pages, 100);
        return records != null ? records : thread(postId, pages * 2, PAGE);
    }

    private List<JSONObject> thread(String postId, int pages, int size) {
        return threadFrom(postId, 0, pages, size, size == 100 ? 0 : RETRIES);
    }

    /** One stretch of an archived thread's comments, plus whether the archive genuinely reached its end. */
    static final class ThreadRecords extends ArrayList<JSONObject> {
        final boolean complete;

        ThreadRecords(boolean complete) {
            this.complete = complete;
        }
    }

    /**
     * The next stretch of a thread for comment paging: up to {@code pages} pages of 100, oldest first, starting at
     * {@code fromUtc} (epoch seconds; 0 for the start). Records of the boundary second come again, callers match by
     * id. Stops after a soft wall-clock budget once at least one page has loaded, so long threads return a first page
     * plus a native More row instead of timing out. Null when the archive cannot answer now.
     */
    List<JSONObject> threadFrom(String postId, long fromUtc, int pages) {
        List<JSONObject> records = threadFrom(postId, fromUtc, pages, 100, 0);
        return records != null ? records : threadFrom(postId, fromUtc, pages * 4, PAGE, RETRIES);
    }

    private static final long THREAD_BUDGET_MS = 5500L;

    private List<JSONObject> threadFrom(String postId, long fromUtc, int pages, int size, int retries) {
        String id = bare(postId, Kind.POST.prefix);
        if (id == null) return null;
        List<JSONObject> records = new ArrayList<>();
        long from = Math.max(0, fromUtc);
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(THREAD_BUDGET_MS);
        boolean complete = false;
        for (int page = 0; page < pages; page++) {
            if (page > 0 && System.nanoTime() >= deadline) break;
            HttpUrl.Builder url = HttpUrl.parse(BASE + "comments/search").newBuilder()
                    .addQueryParameter("link_id", id)
                    .addQueryParameter("sort", "asc")
                    .addQueryParameter("limit", String.valueOf(size))
                    .addQueryParameter("md2html", "false");
            if (from > 0) url.addQueryParameter("after", String.valueOf(from - 1));
            JSONArray data = get(url.build(), page == 0 ? retries : 0);
            if (data == null) {
                if (page == 0) return null;
                break;
            }
            long last = from;
            for (int i = 0; i < data.length(); i++) {
                JSONObject record = data.optJSONObject(i);
                if (record == null) continue;
                records.add(record);
                last = Math.max(last, record.optLong("created_utc", last));
            }
            if (data.length() < size || last <= from) {
                complete = true;
                break;
            }
            from = last;
        }
        ThreadRecords out = new ThreadRecords(complete);
        out.addAll(records);
        return out;
    }

    /** Posts with at most this many comments have their whole archived thread read to find left-out replies. */
    static final int DISCOVER_MAX_COMMENTS = 1000;
    private final Map<String, List<JSONObject>> discovered = java.util.Collections.synchronizedMap(
            new java.util.LinkedHashMap<String, List<JSONObject>>(16, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, List<JSONObject>> eldest) {
                    return size() > 8;
                }
            });

    /** A post's archived thread for finding left-out replies, read once per session. Null when unavailable now. */
    List<JSONObject> discoveryThread(String postId) {
        List<JSONObject> known = discovered.get(postId);
        if (known != null) return known;
        List<JSONObject> records = thread(postId, DISCOVER_MAX_COMMENTS / 100);
        // A part of a thread serves this view. The next one reads on.
        if (records instanceof ThreadRecords && ((ThreadRecords) records).complete) discovered.put(postId, records);
        return records;
    }

    private final Map<String, JSONObject> communities = new HashMap<>();

    /** The archive's record of a community (matched case-insensitively on {@code display_name}), or null. */
    JSONObject community(String name, String id) {
        if (name == null || name.isEmpty()) return null;
        String lower = name.toLowerCase(java.util.Locale.ROOT);
        synchronized (communities) {
            if (communities.containsKey(lower)) return communities.get(lower);
        }
        JSONObject found = lookupCommunity(lower, id);
        if (found != null) {
            synchronized (communities) { communities.put(lower, found); }
        }
        return found;
    }

    /** The community's record if it was looked up already this session; never blocks. */
    JSONObject knownCommunity(String name) {
        if (name == null) return null;
        synchronized (communities) { return communities.get(name.toLowerCase(java.util.Locale.ROOT)); }
    }

    private JSONObject lookupCommunity(String lower, String id) {
        String bare = bare(id, "t5_");
        if (bare == null) return null;
        JSONArray data = get(HttpUrl.parse(BASE + "subreddits/search").newBuilder()
                .addQueryParameter("subreddit", lower).build(), 0);
        if (data != null && data.length() == 0) {
            data = get(HttpUrl.parse(BASE + "subreddits/ids").newBuilder()
                    .addQueryParameter("ids", bare).build(), 0);
        }
        return matchingCommunity(data, lower, bare);
    }

    static JSONObject matchingCommunity(JSONArray data, String name, String id) {
        for (int i = 0; data != null && i < data.length(); i++) {
            JSONObject item = data.optJSONObject(i);
            if (item != null && name.equalsIgnoreCase(item.optString("display_name"))
                    && id.equals(bare(item.optString("id"), "t5_"))) return item;
        }
        return null;
    }

    /** True while the archive asked us to wait. */
    static boolean coolingDown() {
        synchronized (LOCK) { return System.currentTimeMillis() < coolUntil; }
    }

    // A second view of a thread can arrive before its first lookup has finished.
    private final Map<HttpUrl, java.util.concurrent.FutureTask<JSONArray>> inFlight = new HashMap<>();

    private static final long KEEP_MS = 10 * 60_000L;
    // Parsed responses retain entire JSON trees. Disk still serves evicted pages.
    private static final int KEEP = 24;

    /** Recent answers by URL, so revisiting a page or thread doesn't ask the archive again. */
    private final Map<HttpUrl, Object[]> answers = new java.util.LinkedHashMap<HttpUrl, Object[]>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<HttpUrl, Object[]> eldest) {
            return size() > KEEP;
        }
    };

    private JSONArray get(HttpUrl url) {
        return get(url, RETRIES);
    }

    private JSONArray get(HttpUrl url, int retries) {
        synchronized (answers) {
            Object[] kept = answers.get(url);
            if (kept != null && System.currentTimeMillis() - (Long) kept[0] < KEEP_MS) return (JSONArray) kept[1];
        }
        return share(url, retries);
    }

    private JSONArray load(HttpUrl url, int retries) {
        if (!active()) return null;
        ArchiveStore store = store();
        JSONArray data = store == null ? null : store.read(url.toString(), System.currentTimeMillis());
        if (data == null) {
            data = fetch(url, retries);
            if (data != null && store != null && active()) store.write(url.toString(), data);
        }
        if (data != null) {
            synchronized (answers) { answers.put(url, new Object[]{System.currentTimeMillis(), data}); }
        }
        return data;
    }

    private static volatile ArchiveStore store;

    private static synchronized ArchiveStore store() {
        if (owner == null) return null;
        ArchiveStore kept = store;
        if (kept == null) kept = store = ArchiveStore.app(owner);
        return kept;
    }

    private JSONArray share(HttpUrl url, int retries) {
        java.util.concurrent.FutureTask<JSONArray> job;
        synchronized (inFlight) {
            job = inFlight.get(url);
            if (job == null) {
                // A previous task may have completed between the fast cache check and joining this flight.
                synchronized (answers) {
                    Object[] kept = answers.get(url);
                    if (kept != null && System.currentTimeMillis() - (Long) kept[0] < KEEP_MS) return (JSONArray) kept[1];
                }
                job = new java.util.concurrent.FutureTask<>(() -> load(url, retries));
                inFlight.put(url, job);
            }
        }
        job.run();
        try {
            return job.get();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return null;
        } catch (java.util.concurrent.ExecutionException failed) {
            Log.w(LOG_TAG, "Archive lookup failed");
            return null;
        } finally {
            synchronized (inFlight) {
                if (job.isDone() && inFlight.get(url) == job) inFlight.remove(url);
            }
        }
    }

    private JSONArray fetch(HttpUrl url, int retries) {
        int[] status = new int[1];
        JSONArray data = fetchOnce(url, status);
        // The archive answers 422 when a query runs past its time limit under load; a later try often succeeds.
        for (int attempt = 1; data == null && status[0] == 422 && attempt <= retries; attempt++) {
            try { Thread.sleep(RETRY_MS * attempt); } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return null;
            }
            data = fetchOnce(url, status);
        }
        return data;
    }

    private static final long RETRY_MS = 800L;
    private static final int RETRIES = 2;

    private JSONArray fetchOnce(HttpUrl url, int[] status) {
        if (!active()) return null;
        long waitMs;
        synchronized (LOCK) {
            long now = System.currentTimeMillis();
            if (now < coolUntil || now < downUntil) return null;
            waitMs = nextRequestAt - now;
            nextRequestAt = Math.max(now, nextRequestAt) + MIN_SPACING_MS;
        }
        if (waitMs > 0) {
            try { Thread.sleep(Math.min(waitMs, 1500L)); } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        if (!active()) return null;
        Request request = new Request.Builder().url(url)
                .header("User-Agent", "Tweakbox (Android)")
                .header("Accept", "application/json")
                .build();
        try (Response response = client().newCall(request).execute()) {
            status[0] = response.code();
            answered(response.code() < 500, System.currentTimeMillis());
            String reset = response.header("Retry-After");
            if (reset == null || reset.trim().isEmpty()) reset = response.header("X-RateLimit-Reset");
            long until = cooldown(System.currentTimeMillis(), response.code(),
                    response.header("X-RateLimit-Remaining"), reset);
            if (until > 0) {
                synchronized (LOCK) { coolUntil = Math.max(coolUntil, until); }
            }
            ResponseBody body = response.body();
            if (!response.isSuccessful() || body == null) {
                Log.w(LOG_TAG, "Archive HTTP " + response.code());
                return null;
            }
            String text = TweakboxNetwork.readBoundedUtf8(body, MAX_BYTES);
            if (text == null) {
                Log.w(LOG_TAG, "Archive reply too large");
                return null;
            }
            JSONObject json = new JSONObject(text);
            JSONArray data = json.optJSONArray("data");
            return active() ? data : null;
        } catch (Exception failed) {
            if (failed instanceof java.io.IOException && !Thread.currentThread().isInterrupted()) {
                answered(false, System.currentTimeMillis());
            }
            Log.w(LOG_TAG, "Archive request failed (" + failed.getClass().getSimpleName() + ")");
            return null;
        }
    }

    /**
     * When to try again after a reply, or 0 to go on. A 429 without a time waits a minute. A wait never exceeds ten
     * minutes, so a wrong header cannot switch the archive off for good.
     */
    static long cooldown(long now, int status, String remaining, String reset) {
        boolean exhausted = status == 429 || "0".equals(remaining == null ? null : remaining.trim());
        if (!exhausted) return 0;
        long until = 0;
        if (reset != null) {
            try {
                double value = Double.parseDouble(reset.trim());
                if (value > 1e12) until = (long) value;
                else if (value > 1e9) until = (long) (value * 1000);
                else if (value >= 0) until = now + (long) (value * 1000);
            } catch (NumberFormatException ignored) {
                // Fall through to the default wait.
            }
        }
        if (until <= now) until = now + 60_000L;
        return Math.min(until, now + 600_000L);
    }

    /** The id without its prefix, or null when it is not a plain base-36 id. */
    static String bare(String id, String prefix) {
        if (id == null) return null;
        String value = id.trim().toLowerCase(java.util.Locale.US);
        if (value.startsWith(prefix)) value = value.substring(prefix.length());
        if (value.isEmpty() || value.length() > 13) return null;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'z'))) return null;
        }
        return value;
    }

    static <T> List<List<T>> batches(List<T> items, int size) {
        if (items.isEmpty()) return Collections.emptyList();
        List<List<T>> out = new ArrayList<>();
        for (int i = 0; i < items.size(); i += size) out.add(items.subList(i, Math.min(items.size(), i + size)));
        return out;
    }

    private static OkHttpClient client() {
        OkHttpClient current = http;
        if (current != null) return current;
        synchronized (LOCK) {
            if (http == null) http = SignedOutToken.plainClient(TIMEOUT_S);
            return http;
        }
    }
}
