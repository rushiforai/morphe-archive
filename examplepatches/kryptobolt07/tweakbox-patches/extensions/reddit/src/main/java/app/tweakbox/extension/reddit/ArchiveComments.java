package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reddit-native comment paging for archived posts: a first page of top-level trees, then a top-level "more" row whose
 * local cursor ({@link #CURSOR}) Reddit's own list sends back as {@code PostComments.after}. The thread is read from
 * the archive a chunk (300 comments, oldest first) at a time as pages are asked for, and the last few threads stay
 * cached so paging does not read them again.
 *
 * <p>Top-level order is stable while chunks are appended: chunk by chunk, best first inside a chunk. A reply whose
 * parent sits in an earlier chunk is listed as a top-level comment of its own chunk.
 */
final class ArchiveComments {
    private ArchiveComments() {}

    /** {@code "tbx_more:" + post fullname + ":" + index of the first top-level comment still to show}. */
    static final String CURSOR = "tbx_more:";
    /** {@code "tbx_deep:" + comment fullname}: the replies of a comment below the depth limit. */
    static final String DEEP = "tbx_deep:";
    /** Comments a page shows before it ends in a "more" row. */
    static final int PAGE_COMMENTS = 200;
    static final int CHUNK_PAGES = 3;
    static final int CHUNK_COMMENTS = 100 * CHUNK_PAGES;
    static final int CACHE_POSTS = 4;
    static final int DEFAULT_DEPTH = 8;

    /** Reads the next stretch of a thread after {@code fromUtc}; null when the archive cannot answer now. */
    interface Source {
        List<JSONObject> next(String postFullname, long fromUtc);
    }

    static boolean isLocal(String cursor) {
        return cursor != null && (cursor.startsWith(CURSOR) || cursor.startsWith(DEEP));
    }

    static String cursor(String postFullname, int offset) {
        return CURSOR + postFullname + ":" + offset;
    }

    /** The post fullname inside a {@link #CURSOR}, or null. */
    static String cursorPost(String cursor) {
        if (cursor == null || !cursor.startsWith(CURSOR)) return null;
        int end = cursor.lastIndexOf(':');
        return end <= CURSOR.length() ? null : cursor.substring(CURSOR.length(), end);
    }

    /** The offset inside a {@link #CURSOR}, or -1. */
    static int cursorOffset(String cursor) {
        if (cursor == null || !cursor.startsWith(CURSOR)) return -1;
        try {
            int offset = Integer.parseInt(cursor.substring(cursor.lastIndexOf(':') + 1));
            return offset < 0 ? -1 : offset;
        } catch (NumberFormatException invalid) {
            return -1;
        }
    }

    /** The depth limit a request asks for, as Reddit's own list. */
    static int depth(JSONObject variables) {
        int asked = variables == null ? 0 : variables.optInt("maxDepth", 0);
        return asked <= 0 ? DEFAULT_DEPTH : Math.min(asked, 10);
    }

    private static final class Chunk {
        final Map<String, List<JSONObject>> children;
        final List<JSONObject> roots;
        boolean prefetched;

        Chunk(String postKey, List<JSONObject> records) {
            children = ArchiveModel.childrenOf(postKey, records);
            List<JSONObject> list = children.get(postKey);
            roots = list == null ? Collections.<JSONObject>emptyList() : list;
        }

        /** Comments in a root's whole subtree. */
        int size(JSONObject root) {
            int count = 0;
            ArrayDeque<JSONObject> pending = new ArrayDeque<>();
            pending.add(root);
            while (!pending.isEmpty()) {
                JSONObject record = pending.poll();
                count++;
                List<JSONObject> below = children.get("t1_" + Archive.bare(record.optString("id", null), "t1_"));
                if (below != null) pending.addAll(below);
            }
            return count;
        }
    }

    /** One archived thread being paged. */
    static final class Held {
        final String postId;
        /** {@code t3_} plus {@link #postId}. */
        final String key;
        final JSONObject post;
        final ArchiveModel.Where where;
        private final List<Chunk> chunks = new ArrayList<>();
        private final List<JSONObject> all = new ArrayList<>();
        /** Also read by other threads while a page is loading. */
        private final Map<String, JSONObject> byId = new java.util.concurrent.ConcurrentHashMap<>();
        private final Set<String> seen = new HashSet<>();
        private long boundary;
        private boolean complete;

        Held(String postId, JSONObject post, ArchiveModel.Where where) {
            this.postId = postId;
            this.key = "t3_" + postId;
            this.post = post;
            this.where = where;
        }

        /** Reads the next chunk. False when the archive could not answer. */
        private boolean fetch(Source source) {
            List<JSONObject> records = source.next(key, boundary);
            if (records == null) return false;
            List<JSONObject> fresh = new ArrayList<>();
            long last = boundary;
            for (JSONObject record : records) {
                last = Math.max(last, record.optLong("created_utc", last));
                String id = Archive.bare(record.optString("id", null), "t1_");
                if (id == null || !ThreadRecovery.allowed(record)
                        || record.has("link_id") && !key.equalsIgnoreCase(record.optString("link_id"))
                        || !seen.add(id)) continue;
                fresh.add(record);
                all.add(record);
                byId.put("t1_" + id, record);
            }
            boolean reachedEnd = records instanceof Archive.ThreadRecords
                    ? ((Archive.ThreadRecords) records).complete
                    : records.size() < CHUNK_COMMENTS;
            if (reachedEnd || last <= boundary) complete = true;
            boundary = last;
            if (!fresh.isEmpty()) chunks.add(new Chunk(key, fresh));
            else if (!complete) complete = true;
            return true;
        }

        // The caller holds this thread's lock while scanning a page.
        int size() { return all.size(); }
        boolean complete() { return complete; }
        JSONObject at(int i) { return all.get(i); }
        boolean load(Source source) { return fetch(source); }

        // Never waits for a page that is loading: every live comment thread asks this first.
        boolean knows(String commentId) { return commentId != null && byId.containsKey(commentId); }

        /**
         * The forest for the top-level comments from {@code offset}: about {@link #PAGE_COMMENTS} comments, then a
         * "more" row when top-level comments remain or the archive has more. Null when nothing could be read.
         */
        synchronized JSONObject page(Source source, int offset, int maxDepth, ArchiveModel.Icons icons)
                throws JSONException {
            JSONArray trees = new JSONArray();
            int index = 0, next = -1, remaining = 0, budget = 0, chunk = 0;
            boolean failed = false;
            while (true) {
                if (chunk == chunks.size()) {
                    if (next >= 0 || complete) break;
                    if (budget >= PAGE_COMMENTS) {
                        next = index;
                        break;
                    }
                    if (!fetch(source)) {
                        failed = true;
                        break;
                    }
                    continue;
                }
                Chunk current = chunks.get(chunk++);
                if (index + current.roots.size() <= offset) {
                    index += current.roots.size();
                    continue;
                }
                if (next < 0 && !current.prefetched) {
                    current.prefetched = true;
                    prefetch(icons, current);
                }
                for (JSONObject root : current.roots) {
                    if (index++ < offset) continue;
                    if (next < 0 && budget >= PAGE_COMMENTS) next = index - 1;
                    if (next >= 0) {
                        remaining += current.size(root);
                    } else {
                        int before = trees.length();
                        ArchiveModel.addTree(trees, current.children, root, null, 0, maxDepth, post, icons);
                        budget += trees.length() - before;
                    }
                }
            }
            if (failed && trees.length() == 0 && chunks.isEmpty()) return null;
            // A failed read is not the end: its row asks for the same place again.
            boolean more = next >= 0 || !complete;
            int total = Math.max(post.optInt("num_comments"), all.size());
            if (more) {
                int count = remaining;
                if (!complete) count = Math.max(count, Math.max(0, total - (all.size() - remaining)));
                trees.put(ArchiveModel.moreTree(Math.max(1, count), 0, cursor(key, next >= 0 ? next
                        : index), null, false));
            }
            return ArchiveModel.forestOf(trees, total, more && !failed);
        }

        /** A comment and its replies (or only the replies), from the loaded part of the thread. */
        synchronized JSONObject subtree(String commentId, boolean withSelf, int maxDepth, ArchiveModel.Icons icons)
                throws JSONException {
            JSONObject record = byId.get(commentId);
            if (record == null) return null;
            Map<String, List<JSONObject>> children = ArchiveModel.childrenOf(key, all);
            JSONArray trees = new JSONArray();
            if (withSelf) ArchiveModel.addTree(trees, children, record, null, 0, maxDepth, post, icons);
            else ArchiveModel.addTrees(trees, children, commentId, commentId, 0, maxDepth, post, icons);
            return ArchiveModel.forestOf(trees, trees.length(), false);
        }

        private void prefetch(ArchiveModel.Icons icons, Chunk chunk) {
            if (!(icons instanceof AuthorIcons)) return;
            Set<String> authors = new LinkedHashSet<>();
            for (List<JSONObject> list : chunk.children.values()) {
                for (JSONObject record : list) authors.add(record.optString("author"));
            }
            ((AuthorIcons) icons).prefetch(authors);
        }
    }

    private static final Map<String, Held> HELD = new LinkedHashMap<String, Held>(8, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Held> eldest) {
            return size() > CACHE_POSTS;
        }
    };

    /** A fresh paging state for a post's first page; replaces what was cached. */
    static Held begin(String postFullname, JSONObject post, ArchiveModel.Where where) {
        Held held = new Held(Archive.bare(postFullname, "t3_"), post, where);
        synchronized (HELD) { HELD.put(postFullname, held); }
        return held;
    }

    /** The page at {@code cursor} could not be read now: only a row that asks for it again. */
    static JSONObject retry(String cursor) throws JSONException {
        return ArchiveModel.forestOf(new JSONArray().put(ArchiveModel.moreTree(1, 0, cursor, null, false)), 1, false);
    }

    static Held cached(String postFullname) {
        synchronized (HELD) { return HELD.get(postFullname); }
    }

    /** The cached thread holding this comment, or null. */
    static Held owner(String commentFullname) {
        List<Held> held;
        synchronized (HELD) { held = new ArrayList<>(HELD.values()); }
        for (Held thread : held) if (thread.knows(commentFullname)) return thread;
        return null;
    }

    static void clear() {
        synchronized (HELD) { HELD.clear(); }
    }
}
