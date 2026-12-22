package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

/** One profile or community, shared by its feed and native Search. */
final class ActivityIndex {
    enum Source { NATIVE, PUBLIC, ARCHIVE }
    static final class Item {
        final String id, post, text, community;
        final long time;
        final Source source;
        final boolean comment, removed;
        Item(String id, String post, String text, String community, long time, Source source, boolean removed) {
            this.id = id;
            this.post = post;
            this.text = text;
            this.community = community;
            this.time = time;
            this.source = source;
            this.removed = removed;
            comment = id.startsWith("t1_");
        }
    }

    static final class Page {
        final List<JSONObject> rows;
        final String next;
        Page(List<JSONObject> rows, String next) { this.rows = rows; this.next = next; }
    }

    private final Map<String, Item> items = new LinkedHashMap<>();
    private final Map<String, FutureTask<Page>> requests = new LinkedHashMap<>();
    // Retain references to recent source rows for building full native search cards.
    private final Map<String, JSONObject> records = new LinkedHashMap<String, JSONObject>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, JSONObject> eldest) {
            return size() > 150;
        }
    };
    volatile boolean filtered, unavailable;
    synchronized JSONObject record(String id) { return records.get(id); }

    synchronized void parents(Map<String, JSONObject> posts) {
        for (Map.Entry<String, JSONObject> entry : posts.entrySet()) records.putIfAbsent(entry.getKey(), entry.getValue());
    }

    volatile String accountId;
    private static final int MAX_ITEMS = 1200;

    /** A concurrent header, feed and search share the read. Never cache failures as empty history. */
    Page once(String key, Callable<Page> fetch) throws Exception {
        FutureTask<Page> task;
        synchronized (requests) {
            task = requests.get(key);
            if (task == null) {
                if (requests.size() >= 8) {
                    java.util.Iterator<FutureTask<Page>> iterator = requests.values().iterator();
                    while (iterator.hasNext()) {
                        if (iterator.next().isDone()) { iterator.remove(); break; }
                    }
                }
                task = new FutureTask<>(fetch);
                requests.put(key, task);
            }
        }
        task.run();
        Page result = null;
        try {
            result = task.get();
            return result;
        } finally {
            if (result == null && task.isDone()) {
                synchronized (requests) { requests.remove(key, task); }
            }
        }
    }

    Page load(Archive session, String name, boolean comments, Source source, String after) throws Exception {
        if (Archive.session() != session || !ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES)) return null;
        Page page = once(source + "/" + comments + "/" + after, () -> {
            if (source == Source.PUBLIC) {
                ProfileSearch result = ProfileSearch.read(name, comments, after);
                if (result == null) return null;
                result.records.removeIf(row -> !ActivityRows.eligible(row, name, false, accountId));
                return new Page(result.records, result.next);
            }
            if (!session.active()) return null;
            final long before = after == null ? 0 : Long.parseLong(after);
            List<JSONObject> records = session.page(comments ? Archive.Kind.COMMENT : Archive.Kind.POST, name, null, before);
            if (records == null) return null;
            ActivityRows.resolveQuarantined(records);
            long oldest = Long.MAX_VALUE;
            List<JSONObject> rows = new ArrayList<>();
            for (JSONObject row : records) {
                long time = row.optLong("created_utc");
                if (time <= 0 || (before > 0 && time >= before)) continue;
                oldest = Math.min(oldest, time);
                if (!ActivityRows.eligible(row, name, false, accountId)) continue;
                if (comments ? ProfileRecovery.node(row, null) != null : ActivityRows.post(row, "") != null) rows.add(row);
            }
            if (Diagnostics.RECORDING) Diagnostics.event("Index archive page raw="
                    + records.size() + " kept=" + rows.size() + " before=" + (before > 0));
            boolean full = records instanceof Archive.Records ? ((Archive.Records) records).full() : records.size() >= Archive.PAGE;
            String next = full && oldest != Long.MAX_VALUE ? Long.toString(oldest) : null;
            return new Page(rows, next);
        });
        if (page != null && session == Archive.session()) {
            for (JSONObject row : page.rows) add(row, comments, source);
        }
        return page;
    }

    private synchronized void put(Item item) {
        Item old = items.get(item.id);
        if (old != null) {
            final Item winner = old.source.ordinal() <= item.source.ordinal() ? old : item;
            final Item other = winner == old ? item : old;
            item = new Item(winner.id, winner.post, winner.text,
                    winner.community.isEmpty() ? other.community : winner.community,
                    winner.time == 0 ? other.time : winner.time, winner.source, winner.removed);
        }
        if (old == null && items.size() >= MAX_ITEMS) return;
        items.put(item.id, item);
    }

    synchronized void add(JSONObject row, boolean comment, Source source) {
        String raw = Archive.bare(row.optString("id", null), comment ? "t1_" : "t3_");
        String post = comment ? Archive.bare(row.optString("link_id", null), "t3_") : raw;
        String text = row.optString(comment ? "body" : "title", "");
        if (raw == null || post == null || row.isNull(comment ? "body" : "title") || !ThreadRecovery.usable(text)) return;
        String body = row.optString("selftext", "");
        if (!comment && !row.isNull("selftext") && ThreadRecovery.usable(body)) text += "\n" + body;
        String key = (comment ? "t1_" : "t3_") + raw;
        AuthorIcons.wantCommunity(row.optString("subreddit_id"), row.optString("subreddit"));
        JSONObject known = records.get(key);
        if (known == null || source == Source.PUBLIC) records.put(key, row);
        put(new Item(key, post, text, row.optString("subreddit"),
                row.optLong("created_utc"), source, !row.isNull("removed_by_category") || row.optBoolean("is_removed")));
    }

    /** Capture the untouched native nodes before adding any recovered rows. */
    void nativeRow(JSONObject node, boolean comments) {
        if (node == null || !ThreadRecovery.allowed(node)) return;
        JSONObject post = comments ? node.optJSONObject("postInfo") : node.optJSONObject("post");
        if (post == null && !comments) post = node;
        if (post == null || post.optBoolean("isNsfw") || post.optBoolean("isSpoiler")) return;
        String id = post.optString("groupId", post.optString("id"));
        if (!id.matches("t3_[a-z0-9]{1,13}")) return;
        String key = comments ? node.optString("id") : id;
        if (comments && !key.matches("t1_[a-z0-9]{1,13}")) return;
        JSONObject content = node.optJSONObject("content");
        String text = comments ? (content == null ? "" : content.optString("preview")) : post.optString("title");
        String community = ActivityMatching.community(node);
        JSONObject sub = post.optJSONObject("subreddit");
        JSONObject styles = sub == null ? null : sub.optJSONObject("styles");
        if (sub != null) AuthorIcons.wantCommunity(sub.optString("id"), community);
        if (styles != null) {
            AuthorIcons.rememberIcon(community, styles.optString("icon"));
            JSONObject legacy = styles.optJSONObject("legacyIcon");
            if (legacy != null) AuthorIcons.rememberIcon(community, legacy.optString("url"));
        }
        JSONArray cells = node.optJSONArray("cells");
        for (int i = 0; cells != null && i < cells.length(); i++) {
            JSONObject cell = cells.optJSONObject(i);
            if (cell == null) continue;
            JSONObject meta = cell.optJSONObject("metadataCell");
            if (meta == null) meta = cell;
            if (!meta.isNull("iconPath")) AuthorIcons.rememberIcon(community, meta.optString("iconPath"));
            if ("TitleCell".equals(cell.optString("__typename"))) text = cell.optString("title");
            if ("PreviewTextCell".equals(cell.optString("__typename"))) text += "\n" + cell.optString("text");
        }
        if (!ThreadRecovery.usable(text) || node.optBoolean("isRemoved") || !node.isNull("removedByCategory")) return;
        long time = ActivityRows.edgeTime(node, comments);
        put(new Item(key, id.substring(3), text, community,
                time, Source.NATIVE, false));
    }

    synchronized Set<String> communities() {
        Set<String> names = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Item item : items.values()) {
            if (item.community.matches("[A-Za-z0-9_]{2,21}")) names.add(item.community);
        }
        return names;
    }

    static boolean matchesQuery(String text, String query) {
        if (query == null || query.isEmpty()) return true;
        if (text == null || text.isEmpty()) return false;
        String lower = text.toLowerCase(Locale.ROOT);
        for (String token : query.toLowerCase(Locale.ROOT).trim().split("\\s+")) {
            if (!token.isEmpty() && !lower.contains(token)) return false;
        }
        return true;
    }

    synchronized List<Item> select(int tab, String query) {
        String term = query.toLowerCase(Locale.ROOT).trim();
        List<Item> result = new ArrayList<>();
        for (Item item : items.values()) {
            if (item.comment != (tab == 1)) continue;
            if (term.isEmpty() || matchesQuery(item.text, term)
                    || item.community.toLowerCase(Locale.ROOT).contains(term)) result.add(item);
        }
        result.sort(Comparator.comparingLong((Item item) -> item.time).reversed().thenComparing(item -> item.id));
        return result;
    }
}
