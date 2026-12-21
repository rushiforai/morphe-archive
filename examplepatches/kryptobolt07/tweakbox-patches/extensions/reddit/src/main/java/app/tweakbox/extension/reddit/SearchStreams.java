package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Pages a scoped profile or archived-community search from two sources: Reddit's own results and the opted-in
 * archive. Each page is answered under a {@code tbx_sm:} cursor that never reaches Reddit; it names a stored
 * snapshot, so a retry of the same cursor replays the same state. Search terms are matched on the device and never
 * sent to the archive.
 */
final class SearchStreams {
    static final String PREFIX = "tbx_sm:";
    static final int PAGE = 25;
    /** Marks where Reddit's results stood among a page's edges. */
    private static final String RESULTS = "tbx_results";
    private static final int MAX_STREAMS = 24;
    private static final long BUDGET_MS = 6500;
    /** Reddit ends paging at an empty page, so a page with nothing to show yet reads on up to this long. */
    private static final long EMPTY_BUDGET_MS = 15000;
    private static final int ARCHIVE_READS = 4;
    private static final int LIVE_READS = 2;
    private static final int RANKED_ARCHIVE_READS = 2;
    private static final AtomicLong IDS = new AtomicLong();
    private static final Map<String, Stream> STREAMS = new LinkedHashMap<String, Stream>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Stream> eldest) {
            return size() > MAX_STREAMS;
        }
    };
    private static Archive streamsOwner;

    private SearchStreams() {}

    /** Reddit's next page for a live cursor, or an exception to let Reddit offer its own retry. */
    interface Live {
        JSONObject fetch(String after) throws IOException;
    }

    /** A row from the archive (or Reddit's public author search) and what it needs to be drawn. */
    static final class Candidate {
        final ActivityIndex.Item item;
        final JSONObject row;

        Candidate(ActivityIndex.Item item, JSONObject row) {
            this.item = item;
            this.row = row;
        }
    }

    static final class Stream {
        final String name, term, pane;
        final boolean community, comments, media, liveHandled, nsfwAllowed;
        final long minTime;
        final JSONObject shell, telemetry;
        final SearchMerge merge;
        String liveAfter, archiveAfter;
        boolean displayed;
        String retryKey;
        /** Shape log only: the last shown row's time and how many rows broke newest-first order. */
        long lastShown = Long.MAX_VALUE;
        int outOfOrder;

        Stream(NativeSearch search, JSONObject shell, JSONObject telemetry, boolean liveHandled, boolean nsfwAllowed) {
            name = search.name;
            term = search.term;
            pane = search.comments ? "comments" : search.media ? "media" : "posts";
            community = search.community;
            comments = search.comments;
            media = search.media;
            this.liveHandled = liveHandled;
            this.nsfwAllowed = nsfwAllowed;
            minTime = NativeSearch.minEpochSeconds(search.range);
            this.shell = shell;
            this.telemetry = telemetry;
            merge = new SearchMerge(SearchMerge.Order.of(search.sort, search.comments));
        }

        Stream(Stream old) {
            name = old.name;
            term = old.term;
            pane = old.pane;
            community = old.community;
            comments = old.comments;
            media = old.media;
            liveHandled = old.liveHandled;
            nsfwAllowed = old.nsfwAllowed;
            minTime = old.minTime;
            shell = old.shell;
            telemetry = old.telemetry;
            merge = new SearchMerge(old.merge);
            displayed = old.displayed;
            retryKey = old.retryKey;
            liveAfter = old.liveAfter;
            archiveAfter = old.archiveAfter;
            lastShown = old.lastShown;
            outOfOrder = old.outOfOrder;
        }
    }

    static void clear() {
        synchronized (STREAMS) {
            STREAMS.clear();
            streamsOwner = null;
        }
    }

    // A native retry has no after cursor. Match the exact scope, term, filters and pane across query IDs.
    static String retryKey(JSONObject payload) {
        JSONObject vars = payload == null ? null : payload.optJSONObject("variables");
        if (vars == null || vars.optJSONArray("filters") == null || vars.optJSONArray("filters").length() == 0
                || vars.optJSONArray("options") == null || vars.isNull("query")) return null;
        java.util.TreeMap<String, String> fields = new java.util.TreeMap<>();
        java.util.Iterator<String> keys = vars.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            if (!"queryId".equals(key)) fields.put(key, String.valueOf(vars.opt(key)));
        }
        String digest = ArchiveStore.digest(new JSONObject(fields).toString());
        return digest == null ? null : "pending:" + digest;
    }

    static String pending(JSONObject payload, Archive owner, boolean profiles, boolean communities) {
        synchronized (STREAMS) {
            if (streamsOwner != owner) return null;
            boolean paused = false;
            for (String id : STREAMS.keySet()) if (id.startsWith("pending:")) { paused = true; break; }
            if (!paused) return null;
        }
        String key = retryKey(payload);
        Stream stored;
        synchronized (STREAMS) {
            stored = streamsOwner == owner ? STREAMS.get(key) : null;
        }
        if (stored == null || !(stored.community ? communities : profiles) || (!stored.merge.archiveDone && !owner.active())
                || (stored.nsfwAllowed && NsfwPolicy.hidden())) return null;
        return key;
    }

    static boolean isCursor(String after) {
        return after != null && after.startsWith(PREFIX);
    }

    /**
     * The first page: Reddit's reply is in hand. Returns true when the reply was rewritten into a merged page.
     * {@code live} fetches Reddit's later pages for this stream only while the reply is being answered.
     */
    static boolean first(JSONObject reply, NativeSearch search, Archive owner, Live live, boolean liveHandled,
                         boolean publicLookup, boolean nsfwAllowed, JSONObject payload) throws Exception {
        JSONObject layout = NativeSearchReplay.componentsOf(reply);
        JSONObject main = layout == null ? null : layout.optJSONObject("main");
        if (main == null || main.optJSONArray("edges") == null) return false;
        ActivityIndex index = owner.activity.existing(search.name, search.community);
        if (index == null) return false;
        if (search.community && owner.activity.archivedCommunity(search.name) == null) return false;
        if (!owner.active() && !publicLookup) return false;
        JSONObject shell = new JSONObject();
        for (String key : new String[]{"appliedState", "top", "telemetry"}) {
            if (layout.has(key) && !layout.isNull(key)) shell.put(key, new JSONObject(layout.getJSONObject(key).toString()));
        }
        Stream stream = new Stream(search, shell, layout.optJSONObject("telemetry"), liveHandled, nsfwAllowed);

        JSONObject info = main.optJSONObject("pageInfo");
        boolean liveMore = info != null && info.optBoolean("hasNextPage") && !info.isNull("endCursor");
        stream.liveAfter = liveMore ? info.optString("endCursor") : null;
        JSONArray kept = new JSONArray();
        List<SearchMerge.Row> rows = liveRows(main.getJSONArray("edges"), stream, kept);
        stream.merge.addLive(rows, !liveMore);
        if (!owner.active()) stream.merge.addArchive(new ArrayList<>(), 0, true);
        if (publicLookup && !search.community && !liveHandled) {
            ProfileSearch found = ProfileSearch.read(search.name, search.comments, null);
            if (found != null) found.records.removeIf(row -> !ActivityRows.eligible(row, search.name, false, index.accountId));
            if (found != null) stream.merge.addArchive(candidates(found.records, stream, ActivityIndex.Source.PUBLIC),
                    0, stream.merge.archiveDone);
        }
        Page page = fill(stream, owner, index, live);
        JSONArray edges = new JSONArray();
        boolean hasRows = page.rows.length() > 0, placed = false, keptNativeEmpty = false;
        boolean dropNativeEmpty = hasRows || stream.merge.more() || page.failed;
        for (int i = 0; i < kept.length(); i++) {
            JSONObject edge = kept.getJSONObject(i);
            if (edge.has(RESULTS)) {
                // The merged list takes the place of Reddit's own results.
                if (hasRows && !placed) edges.put(container(page.rows, stream));
                placed = true;
                continue;
            }
            JSONObject node = edge.optJSONObject("node");
            if (node != null && "SearchErrorMessage".equals(node.optString("__typename"))) {
                if (dropNativeEmpty || keptNativeEmpty) continue;
                keptNativeEmpty = true;
            }
            edges.put(edge);
        }
        if (hasRows && !placed) edges.put(container(page.rows, stream));
        else if (!hasRows && (!stream.merge.more() || page.failed)) {
            if (!keptNativeEmpty) edges.put(SearchRows.empty(stream.telemetry, page.failed));
        }
        main.put("edges", edges);
        if (!hasRows && stream.merge.more()) stream.retryKey = retryKey(payload);
        finish(main, edges, stream, owner, page);
        if (Diagnostics.RECORDING) log("first", stream, page);
        return true;
    }

    /** A later page for a {@code tbx_sm:} cursor. Null when the stream is gone (recovery turned off, restart). */
    static JSONObject next(String cursor, Archive owner, Live live) throws IOException {
        Stream stored;
        synchronized (STREAMS) {
            stored = streamsOwner == owner ? STREAMS.get(cursor) : null;
        }
        if (stored == null || owner != Archive.session() || (stored.nsfwAllowed && NsfwPolicy.hidden())) return null;
        Stream stream = new Stream(stored);
        ActivityIndex index = owner.activity.existing(stream.name, stream.community);
        try {
            if (index == null || !owner.active()) stream.merge.addArchive(new ArrayList<>(), 0, true);
            Page page = fill(stream, owner, index, live);
            if (owner != Archive.session()) return null;
            if (page.rows.length() == 0 && stream.displayed && (page.failed || stream.merge.more())) {
                // Appending a zero-row page terminates Reddit's list. Keep its native pagination retry
                // footer and advance the existing cursor, without clearing already displayed rows.
                store(cursor, stream, owner);
                throw new IOException(page.failed ? "Archive page unavailable" : "Search scan paused");
            }
            JSONObject layout = new JSONObject().put("__typename", "SearchResultsMainLayout");
            for (String key : new String[]{"appliedState", "top", "telemetry"}) {
                if (stream.shell.has(key)) layout.put(key, new JSONObject(stream.shell.getJSONObject(key).toString()));
            }
            JSONArray edges = new JSONArray();
            if (page.rows.length() > 0) edges.put(container(page.rows, stream));
            JSONObject main = new JSONObject().put("edges", edges).put("pageInfo", new JSONObject());
            layout.put("main", main);
            if (!stream.displayed && page.rows.length() == 0 && (page.failed || !stream.merge.more())) {
                edges.put(SearchRows.empty(stream.telemetry, page.failed));
            }
            finish(main, edges, stream, owner, page);
            if (cursor.equals(stream.retryKey) && (stream.displayed || !stream.merge.more())) {
                synchronized (STREAMS) {
                    if (STREAMS.get(cursor) == stored) STREAMS.remove(cursor);
                }
            }
            if (Diagnostics.RECORDING) log("next", stream, page);
            return new JSONObject().put("data", new JSONObject().put("search", new JSONObject()
                    .put("dynamic", new JSONObject().put("components", layout))));
        } catch (JSONException invalid) {
            throw new IOException("Search page could not be built", invalid);
        }
    }

    /** Reddit stops at an empty page even with a cursor. Offer its retry action to resume the scan. */
    private static void finish(JSONObject main, JSONArray edges, Stream stream, Archive owner, Page page)
            throws JSONException {
        boolean previous = stream.displayed;
        stream.displayed |= page.rows.length() != 0;
        if (!stream.displayed && stream.merge.more() && stream.retryKey != null) {
            if (!page.failed) edges.put(SearchRows.loadMore(stream.telemetry));
            store(stream.retryKey, stream, owner);
            main.put("pageInfo", new JSONObject().put("hasNextPage", false)
                    .put("hasPreviousPage", false).put("endCursor", JSONObject.NULL));
            return;
        }
        pageInfo(main, stream, owner, previous);
    }

    private static final class Page {
        final JSONArray rows = new JSONArray();
        boolean failed;
        int liveReads, archiveReads;
    }

    /** Reads whichever source the sort waits on until a page is ready or the time budget runs out. */
    private static Page fill(Stream stream, Archive owner, ActivityIndex index, Live live)
            throws IOException, JSONException {
        Page page = new Page();
        SearchMerge merge = stream.merge;
        boolean ranked = merge.order == SearchMerge.Order.TOP || merge.order == SearchMerge.Order.COMMENTS;
        long start = System.nanoTime();
        long deadline = start + TimeUnit.MILLISECONDS.toNanos(BUDGET_MS);
        long emptyDeadline = start + TimeUnit.MILLISECONDS.toNanos(EMPTY_BUDGET_MS);
        do {
            readUntilReady(stream, owner, index, live, page, emptyDeadline, deadline, ranked);
            List<SearchMerge.Row> taken = merge.take(PAGE);
            if (taken.isEmpty()) break;
            render(taken, stream, owner, page);
            if (Diagnostics.RECORDING) for (SearchMerge.Row row : taken) {
                if (merge.knownShown(row.id)) {
                    if (row.time > stream.lastShown) stream.outOfOrder++;
                    stream.lastShown = Math.min(stream.lastShown, row.time);
                }
            }
            // A whole batch of text-only posts can be discarded by the Media renderer.
        } while (page.rows.length() == 0 && !page.failed && merge.more() && System.nanoTime() < emptyDeadline);
        return page;
    }

    private static void readUntilReady(Stream stream, Archive owner, ActivityIndex index, Live live, Page page,
                                       long emptyDeadline, long deadline, boolean ranked) throws IOException, JSONException {
        SearchMerge merge = stream.merge;
        while (owner == Archive.session()) {
            int ready = merge.ready();
            if (System.nanoTime() >= (ready == 0 ? emptyDeadline : deadline)) break;
            boolean wantRanked = ranked && merge.bufferedArchive() < PAGE && !merge.archiveDone && page.archiveReads < RANKED_ARCHIVE_READS;
            if (!wantRanked && ready >= PAGE) break;
            SearchMerge.Lane lane = wantRanked ? SearchMerge.Lane.ARCHIVE : merge.next();
            if (lane == SearchMerge.Lane.NONE) break;
            if (lane == SearchMerge.Lane.LIVE) {
                if (page.liveReads >= LIVE_READS || live == null || stream.liveAfter == null) {
                    if (stream.liveAfter == null) merge.addLive(new ArrayList<>(), true);
                    if (page.liveReads >= LIVE_READS || live == null) break;
                    continue;
                }
                JSONObject reply = live.fetch(stream.liveAfter);
                page.liveReads++;
                JSONObject layout = NativeSearchReplay.componentsOf(reply);
                JSONObject main = layout == null ? null : layout.optJSONObject("main");
                if (main == null) throw new IOException("Unexpected search page");
                JSONObject info = main.optJSONObject("pageInfo");
                boolean more = info != null && info.optBoolean("hasNextPage") && !info.isNull("endCursor");
                String after = more ? info.optString("endCursor") : null;
                if (after != null && after.equals(stream.liveAfter)) after = null;
                JSONArray edges = main.optJSONArray("edges");
                merge.addLive(liveRows(edges == null ? new JSONArray() : edges, stream, null), after == null);
                stream.liveAfter = after;
            } else {
                if (page.archiveReads >= ARCHIVE_READS) break;
                if (!readArchive(stream, owner, index)) {
                    page.failed = true;
                    break;
                }
                page.archiveReads++;
            }
        }
    }

    /** One archive page for the scope. False when the archive could not answer now. */
    private static boolean readArchive(Stream stream, Archive owner, ActivityIndex index) {
        SearchMerge merge = stream.merge;
        if (!owner.active() || index == null) {
            merge.addArchive(new ArrayList<>(), 0, true);
            return true;
        }
        try {
            if (stream.community) return readCommunity(stream, owner);
            ActivityIndex.Page read = index.load(owner, stream.name, stream.comments, ActivityIndex.Source.ARCHIVE,
                    stream.archiveAfter);
            if (read == null) return false;
            boolean done = read.next == null || read.next.equals(stream.archiveAfter);
            long floor = done ? 0 : Long.parseLong(read.next);
            if (!done && stream.minTime > 0 && floor < stream.minTime) done = true;
            merge.addArchive(candidates(read.rows, stream, ActivityIndex.Source.ARCHIVE), floor, done);
            stream.archiveAfter = read.next;
            return true;
        } catch (Exception unavailable) {
            if (unavailable instanceof InterruptedException) Thread.currentThread().interrupt();
            return false;
        }
    }

    private static boolean readCommunity(Stream stream, Archive owner) {
        ActivityRecovery.Scope scope = owner.activity.archivedCommunity(stream.name);
        if (scope == null || !CommunityPages.enabled()) {
            stream.merge.addArchive(new ArrayList<>(), 0, true);
            return true;
        }
        long before = stream.archiveAfter == null ? 0 : Long.parseLong(stream.archiveAfter);
        List<JSONObject> rows = owner.scan(stream.comments ? Archive.Kind.COMMENT : Archive.Kind.POST,
                null, stream.name, before);
        if (rows == null) return false;
        long oldest = Long.MAX_VALUE;
        List<JSONObject> eligible = new ArrayList<>();
        for (JSONObject row : rows) {
            long time = row.optLong("created_utc");
            if (time > 0) oldest = Math.min(oldest, time);
            if (!ActivityRows.eligible(row, stream.name, true, scope.id) || !NsfwPolicy.visible(row)
                    || (scope.id != null && !row.isNull("subreddit_id")
                    && !scope.id.equalsIgnoreCase(row.optString("subreddit_id")))) continue;
            eligible.add(row);
        }
        boolean done = oldest == Long.MAX_VALUE || (before > 0 && oldest >= before)
                || !(rows instanceof Archive.Records) || !((Archive.Records) rows).full()
                || (stream.minTime > 0 && oldest < stream.minTime);
        stream.merge.addArchive(candidates(eligible, stream, ActivityIndex.Source.ARCHIVE), done ? 0 : oldest, done);
        stream.archiveAfter = done ? null : Long.toString(oldest);
        return true;
    }

    /** The rows of one archive page that match the search, as merge rows. */
    static List<SearchMerge.Row> candidates(List<JSONObject> rows, Stream stream, ActivityIndex.Source source) {
        List<SearchMerge.Row> out = new ArrayList<>();
        String prefix = stream.comments ? "t1_" : "t3_";
        for (JSONObject row : rows) {
            String raw = Archive.bare(row.optString("id", null), prefix);
            String post = stream.comments ? Archive.bare(row.optString("link_id", null), "t3_") : raw;
            long time = row.optLong("created_utc");
            if (raw == null || post == null || time <= 0) continue;
            if (!stream.name.equalsIgnoreCase(row.optString(stream.community ? "subreddit" : "author"))
                    || !ThreadRecovery.allowed(row) || row.optBoolean("spoiler")
                    || (!stream.nsfwAllowed && row.optBoolean("over_18"))
                    || (stream.minTime > 0 && time < stream.minTime)) continue;
            String text = row.optString(stream.comments ? "body" : "title", "");
            if (row.isNull(stream.comments ? "body" : "title") || !ThreadRecovery.usable(text)) continue;
            String body = row.optString("selftext", "");
            if (!stream.comments && !row.isNull("selftext") && ThreadRecovery.usable(body)) text += "\n" + body;
            String community = row.optString("subreddit", "");
            if (!stream.term.isEmpty() && !ActivityIndex.matchesQuery(text, stream.term)
                    && !community.toLowerCase(java.util.Locale.ROOT).contains(stream.term)) continue;
            String id = prefix + raw;
            boolean removed = !row.isNull("removed_by_category") || row.optBoolean("is_removed");
            ActivityIndex.Item item = new ActivityIndex.Item(id, post, text, community, time, source, removed);
            out.add(new SearchMerge.Row(id, time, row.optLong("score", 1), row.optLong("num_comments", 0), false,
                    new Candidate(item, row)));
        }
        return out;
    }

    /** Reddit's result rows from a page's edges. Other edges go to {@code kept}, when given. */
    static List<SearchMerge.Row> liveRows(JSONArray edges, Stream stream, JSONArray kept) throws JSONException {
        List<SearchMerge.Row> rows = new ArrayList<>();
        boolean marked = false;
        String container = stream.media ? "SearchGridComponent" : "SearchListComponent";
        String child = stream.comments ? "SearchComment" : stream.media ? "SearchMediaPost" : "SearchPost";
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            if (node == null) continue;
            JSONObject presentation = node.optJSONObject("presentation");
            String presentationType = presentation == null ? "" : presentation.optString("__typename", "");
            boolean results = container.equals(node.optString("__typename")) && (stream.media
                    || presentationType.isEmpty() || "SearchListComponentDefaultPresentation".equals(presentationType));
            if (!results) {
                if (kept != null) kept.put(edge);
                continue;
            }
            if (kept != null && !marked) kept.put(new JSONObject().put(RESULTS, true));
            marked = true;
            JSONArray children = node.optJSONArray("children");
            for (int j = 0; children != null && j < children.length(); j++) {
                JSONObject item = children.optJSONObject(j);
                if (item == null || !child.equals(item.optString("__typename"))) continue;
                JSONObject entity = item.optJSONObject(stream.comments ? "comment" : "post");
                String id = entity == null ? "" : entity.optString("id", "");
                if (id.isEmpty()) continue;
                rows.add(new SearchMerge.Row(id, seconds(entity.optString("createdAt", "")),
                        entity.optLong("score", 0), entity.optLong("commentCount", 0), true, item));
            }
        }
        return rows;
    }

    static long seconds(String iso) {
        if (iso == null || iso.isEmpty()) return 0;
        // Reddit writes offsets as +0000; the ISO parser wants +00:00.
        if (iso.matches(".*[+-]\\d{4}$")) iso = iso.substring(0, iso.length() - 2) + ":" + iso.substring(iso.length() - 2);
        try {
            return java.time.OffsetDateTime.parse(iso).toEpochSecond();
        } catch (RuntimeException unparsed) {
            try {
                return java.time.Instant.parse(iso).getEpochSecond();
            } catch (RuntimeException unknown) {
                return 0;
            }
        }
    }

    /** Draws the taken rows in order. A comment whose post could not load now stops the page there, keeping order. */
    private static void render(List<SearchMerge.Row> taken, Stream stream, Archive owner, Page page) throws JSONException {
        Map<String, JSONObject> parents = new java.util.HashMap<>();
        Set<String> authors = new HashSet<>();
        Map<String, String> communities = new LinkedHashMap<>();
        if (stream.comments) {
            Set<String> wanted = new HashSet<>();
            for (SearchMerge.Row row : taken) {
                if (row.live) continue;
                Candidate candidate = (Candidate) row.value;
                if (!candidate.row.has("public_comment")) wanted.add("t3_" + candidate.item.post);
            }
            if (!wanted.isEmpty() && owner.active()) parents.putAll(owner.byIds(Archive.Kind.POST, wanted));
        }
        for (SearchMerge.Row row : taken) {
            if (row.live) continue;
            Candidate candidate = (Candidate) row.value;
            String author = candidate.row.optString("author", "");
            if (!ArchiveModel.deletedName(author)) authors.add(author);
            JSONObject parent = stream.comments ? parents.get("t3_" + candidate.item.post) : candidate.row;
            if (parent != null && parent.optString("subreddit_id").matches("t5_[a-z0-9]{1,13}")) {
                communities.put(parent.optString("subreddit_id"), parent.optString("subreddit", ""));
            }
        }
        if (!authors.isEmpty()) AuthorIcons.prefetchCurrent(authors);
        if (!communities.isEmpty()) AuthorIcons.prefetchCommunityIdsCurrent(communities);
        for (int i = 0; i < taken.size(); i++) {
            SearchMerge.Row row = taken.get(i);
            if (row.live) {
                page.rows.put(row.value);
                continue;
            }
            Candidate candidate = (Candidate) row.value;
            JSONObject parent = null;
            if (stream.comments && !candidate.row.has("public_comment")) {
                String parentId = "t3_" + candidate.item.post;
                parent = parents.get(parentId);
                if (parent == null && !owner.answered(Archive.Kind.POST, parentId)) {
                    stream.merge.restore(taken.subList(i, taken.size()));
                    page.failed = true;
                    return;
                }
            }
            JSONObject child = stream.media
                    ? SearchRows.mediaChild(candidate.item, candidate.row, stream.telemetry, stream.nsfwAllowed)
                    : SearchRows.child(candidate.item, candidate.row, parent, stream.telemetry, stream.nsfwAllowed);
            if (child != null) page.rows.put(child);
        }
    }

    private static JSONObject container(JSONArray rows, Stream stream) throws JSONException {
        return stream.media ? SearchRows.grid(rows, stream.telemetry) : SearchRows.list(rows, stream.telemetry);
    }

    private static void pageInfo(JSONObject main, Stream stream, Archive owner, boolean previous) throws JSONException {
        JSONObject info = main.optJSONObject("pageInfo");
        if (info == null) main.put("pageInfo", info = new JSONObject());
        if (!stream.merge.more()) {
            info.put("hasNextPage", false).put("hasPreviousPage", previous).put("endCursor", JSONObject.NULL);
            return;
        }
        String cursor = PREFIX + stream.pane + ":" + IDS.incrementAndGet();
        store(cursor, stream, owner);
        info.put("hasNextPage", true).put("hasPreviousPage", previous).put("endCursor", cursor);
    }

    private static void store(String cursor, Stream stream, Archive owner) {
        synchronized (STREAMS) {
            if (owner != Archive.session()) return;
            if (streamsOwner != owner) {
                STREAMS.clear();
                streamsOwner = owner;
            }
            STREAMS.put(cursor, stream);
        }
    }

    private static void log(String step, Stream stream, Page page) {
        SearchMerge merge = stream.merge;
        Diagnostics.event("Search merge " + step + " " + stream.pane + " order=" + merge.order
                + " rows=" + page.rows.length() + " liveReads=" + page.liveReads + " archiveReads=" + page.archiveReads
                + " liveDone=" + merge.liveDone + " archiveDone=" + merge.archiveDone + " more=" + merge.more()
                + " failed=" + page.failed + (merge.order == SearchMerge.Order.NEW ? " outOfOrder=" + stream.outOfOrder : ""));
    }
}
