package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Converts public activity to the app's existing SubmittedComments or SDUI feed edge types. */
final class ActivityRows {
    private ActivityRows() {}

    static boolean eligible(JSONObject record, String name, boolean community, String accountId) {
        if (record == null || !name.equalsIgnoreCase(record.optString(community ? "subreddit" : "author"))
                || (!community && record.optBoolean("quarantine") && !closedArchive(record))
                || !ThreadRecovery.allowed(record)) return false;
        String type = record.optString("subreddit_type", "public");
        if (!"public".equalsIgnoreCase(type) && !"restricted".equalsIgnoreCase(type)
                && !"user".equalsIgnoreCase(type)) return false;
        if (!community && accountId != null && !record.isNull("author_fullname")
                && !accountId.equalsIgnoreCase(record.optString("author_fullname"))) return false;
        final long time = record.optLong("created_utc");
        return time > 0 && time <= Instant.now().getEpochSecond() + 86400;
    }

    /**
     * Reddit's own lookup answered that the record's community is gone (banned), not merely quarantined. Its old
     * quarantine bit then no longer gates anything, as in the community's own recovered feed. A live quarantine still
     * needs Reddit's opt-in and stays hidden.
     */
    static boolean closedArchive(JSONObject record) {
        return CommunityPages.enabled() && (AuthorIcons.isClosedCommunity(record.optString("subreddit_id"))
                || AuthorIcons.isClosedCommunity(record.optString("subreddit")));
    }

    /** Asks Reddit, once per community, which quarantined records come from a community that is gone. */
    static void resolveQuarantined(List<JSONObject> records) {
        if (!CommunityPages.enabled()) return;
        java.util.Map<String, String> ids = new java.util.LinkedHashMap<>();
        for (JSONObject record : records) {
            String id = record.optString("subreddit_id");
            if (record.optBoolean("quarantine") && id.matches("t5_[a-z0-9]{1,13}")) ids.put(id, record.optString("subreddit"));
        }
        if (!ids.isEmpty()) AuthorIcons.prefetchCommunityIdsCurrent(ids);
    }

    static boolean banner(JSONObject node) {
        if (node == null) return false;
        String type = node.optString("__typename");
        return "ProfileVisibilityBannerUnit".equals(type) || "ProfilesNoContentBannerUnit".equals(type);
    }

    static JSONObject post(JSONObject row, String label) throws JSONException {
        return post(row, false, null, null);
    }

    static JSONObject post(JSONObject row, boolean communityFeed, String fallbackSubIcon, ActivityBadges.Kind badge)
            throws JSONException {
        if (!NsfwPolicy.visible(row)) return null;
        ArchiveModel.Where where = ArchivePages.where(Archive.session(), row);
        if (where.icon == null && fallbackSubIcon != null) {
            where = new ArchiveModel.Where(where.id, where.name, fallbackSubIcon, where.color, where.nsfw);
        }
        return ArchiveModel.card(row, where, communityFeed, AuthorIcons.current());
    }

    static JSONObject connection(String op, JSONObject data) {
        JSONObject parent = data.optJSONObject(ActivityRecovery.parent(op));
        return parent == null ? null : parent.optJSONObject(ActivityRecovery.field(op));
    }

    static JSONObject page(String op, String id, JSONObject connection) throws JSONException {
        JSONObject parent = new JSONObject().put(ActivityRecovery.field(op), connection);
        if (ProfileRecovery.COMMENTS.equals(op)) parent.put("__typename", "Redditor").put("id", id);
        if (ActivityRecovery.POSTS.equals(op)) parent.put("__typename", "SDProfileFeed");
        return new JSONObject().put(ActivityRecovery.parent(op), parent);
    }

    /** Preserve Reddit's rows and cursor on a partially filtered first page, interleaving newer hidden rows by time. */
    static boolean append(JSONObject connection, List<JSONObject> rows, boolean comments, String label,
                          String cursor) throws JSONException {
        return append(connection, rows, comments, false, null, null, cursor);
    }

    static boolean append(JSONObject connection, List<JSONObject> rows, boolean comments, boolean communityFeed,
                          String fallbackSubIcon, ActivityBadges.Kind badge, String cursor) throws JSONException {
        return append(connection, rows, comments, communityFeed, fallbackSubIcon, badge, cursor, null);
    }

    static boolean append(JSONObject connection, List<JSONObject> rows, boolean comments, boolean communityFeed,
                          String fallbackSubIcon, ActivityBadges.Kind badge, String cursor,
                          ActivityFilters.State filter) throws JSONException {
        return append(connection, rows, comments, communityFeed, fallbackSubIcon, badge, cursor, filter, FeedOrder.DEFAULT);
    }

    static boolean append(JSONObject connection, List<JSONObject> rows, boolean comments, boolean communityFeed,
                          String fallbackSubIcon, ActivityBadges.Kind badge, String cursor,
                          ActivityFilters.State filter, FeedOrder order) throws JSONException {
        return append(connection, rows, comments, communityFeed, fallbackSubIcon, badge, cursor, filter, order,
                java.util.Collections.emptySet());
    }

    static boolean append(JSONObject connection, List<JSONObject> rows, boolean comments, boolean communityFeed,
                          String fallbackSubIcon, ActivityBadges.Kind badge, String cursor,
                          ActivityFilters.State filter, FeedOrder order, Set<String> archiveIds) throws JSONException {
        java.util.List<JSONObject> nativeEdges = new java.util.ArrayList<>();
        java.util.List<Long> nativeTimes = new java.util.ArrayList<>();
        Set<String> seen = new HashSet<>();
        boolean hadBanner = false;
        boolean filteredOutNative = false;
        JSONArray original = connection.optJSONArray("edges");
        for (int i = 0; original != null && i < original.length(); i++) {
            JSONObject edge = original.getJSONObject(i);
            JSONObject node = edge.optJSONObject("node");
            if (banner(node)) { hadBanner = true; continue; }
            if (node != null) {
                seen.add(node.optString("id"));
                seen.add(node.optString("groupId"));
                JSONObject post = node.optJSONObject("post");
                if (post != null) seen.add(post.optString("id"));
            }
            if (!isSortEdge(node) && filter != null && filter.filtersItems()
                    && !ActivityMatching.matchesNode(filter, node, comments, true, null)) {
                filteredOutNative = true;
                continue;
            }
            nativeEdges.add(edge);
            nativeTimes.add(FeedOrder.pinned(node) ? 0L : edgeTime(node, comments));
        }
        if (!communityFeed) {
            java.util.Map<String, String> communities = new java.util.LinkedHashMap<>();
            for (JSONObject row : rows) {
                String subId = row.optString("subreddit_id", "");
                if (subId.matches("t5_[a-z0-9]{1,13}")) communities.put(subId, row.optString("subreddit", ""));
            }
            AuthorIcons.prefetchCommunityIdsCurrent(communities);
        }
        if (!comments) {
            // A community feed names each author; a profile names the author only for posts in its own u_ community.
            java.util.Set<String> authors = new java.util.LinkedHashSet<>();
            for (JSONObject row : rows) {
                String author = row.optString("author");
                if (communityFeed || row.optString("subreddit").equalsIgnoreCase("u_" + author)) authors.add(author);
            }
            AuthorIcons.prefetchCurrent(authors);
        }
        java.util.List<JSONObject> addedEdges = new java.util.ArrayList<>();
        java.util.List<Long> addedTimes = new java.util.ArrayList<>();
        java.util.List<Double> addedRanks = new java.util.ArrayList<>();
        List<JSONObject> sorted = rows;
        if (badge == ActivityBadges.Kind.HIDDEN) {
            sorted = new java.util.ArrayList<>(rows);
            if (!order.ranked()) FeedOrder.DEFAULT.order(sorted, false);
        }
        if (!comments) sorted = Crossposts.hydrate(sorted, Archive.session());
        for (JSONObject row : sorted) {
            boolean removed = !row.isNull("removed_by_category") || row.optBoolean("is_removed");
            String prefix = comments ? "t1_" : "t3_";
            boolean historical = archiveIds.contains(prefix + Archive.bare(row.optString("id"), prefix));
            ActivityBadges.Kind effectiveBadge = badge == null ? null : removed ? ActivityBadges.Kind.REMOVED
                    : historical ? ActivityBadges.Kind.ARCHIVE : badge;
            if (filter != null && filter.filtersItems()
                    && !ActivityMatching.matchesRecord(filter, row, comments, effectiveBadge)) {
                continue;
            }
            JSONObject node = comments ? ProfileRecovery.node(row, null)
                    : post(row, communityFeed, fallbackSubIcon, effectiveBadge);
            if (node == null) continue;
            if (!comments && order.compact) CompactCard.convert(node, row);
            String id = node.getString("id");
            // Reddit's cards carry an encoded id; the post's own id is the group id.
            String group = node.optString("groupId", id);
            if (seen.contains(group) || !seen.add(id)) continue;
            seen.add(group);
            // Reddit's header hooks look recovered posts up by their t3_ fullname (the group id), not the card id.
            if (effectiveBadge != null) ActivityBadges.mark(group, effectiveBadge);
            JSONObject edge = new JSONObject().put("node", node);
            if (!comments) edge.put("__typename", "FeedElementEdge");
            addedEdges.add(edge);
            addedTimes.add(row.optLong("created_utc", 0));
            addedRanks.add(order.ranked() ? order.rank(row) : 0);
        }
        if (addedEdges.isEmpty() && !filteredOutNative && !(hadBanner && !nativeEdges.isEmpty())) {
            // Rows Reddit already showed are not the end of the stream: keep paging from our cursor.
            JSONObject info = connection.optJSONObject("pageInfo");
            if (cursor == null || (info != null && info.optBoolean("hasNextPage"))) return false;
            connection.put("pageInfo", pageInfo(cursor));
            return true;
        }
        JSONArray edges = new JSONArray();
        int ni = 0, ai = 0;
        double rank = Double.POSITIVE_INFINITY;
        while (ni < nativeEdges.size() && ai < addedEdges.size()) {
            long nt = nativeTimes.get(ni);
            long at = addedTimes.get(ai);
            if (order.ranked()) rank = order.nativeRank(nativeEdges.get(ni).optJSONObject("node"), comments, rank);
            if (order.ranked() ? addedRanks.get(ai) > rank : nt > 0 && at > nt) {
                edges.put(addedEdges.get(ai++));
            } else {
                edges.put(nativeEdges.get(ni++));
            }
        }
        while (ni < nativeEdges.size()) edges.put(nativeEdges.get(ni++));
        while (ai < addedEdges.size()) edges.put(addedEdges.get(ai++));
        connection.put("edges", edges);
        if ((nativeEdges.isEmpty() || communityFeed
                || (nativeEdges.size() == 1 && isSortEdge(nativeEdges.get(0).optJSONObject("node"))))
                && (communityFeed || connection.optJSONObject("pageInfo") == null
                || !connection.optJSONObject("pageInfo").optBoolean("hasNextPage"))) {
            connection.put("pageInfo", pageInfo(cursor));
        } else if (cursor != null) {
            JSONObject existingInfo = connection.optJSONObject("pageInfo");
            if (existingInfo != null && !existingInfo.optBoolean("hasNextPage")) {
                connection.put("pageInfo", pageInfo(cursor));
            }
        }
        if (!comments) connection.put("dist", edges.length());
        return true;
    }

    /** Reddit's sort bar row ({@code SortCell}) at the top of a community feed. */
    static JSONObject sortGroup(String community) throws JSONException {
        String key = "sort_" + community.toLowerCase(java.util.Locale.ROOT);
        JSONObject cell = new JSONObject().put("__typename", "SortCell").put("id", ArchiveModel.cellId("SortCell", key))
                .put("isModerator", false).put("layoutOptions", JSONObject.NULL);
        return new JSONObject().put("__typename", "CellGroup").put("adPayload", JSONObject.NULL)
                .put("aiDisclosure", JSONObject.NULL).put("cells", new JSONArray().put(cell))
                .put("crosspostCells", new JSONArray().put(new JSONObject().put("__typename", "SortCell")))
                .put("groupId", key).put("groupRecommendationContext", JSONObject.NULL)
                .put("id", ArchiveModel.groupId(key)).put("payload", JSONObject.NULL);
    }

    static boolean isSortEdge(JSONObject node) {
        if (node == null) return false;
        JSONArray cells = node.optJSONArray("cells");
        return cells != null && cells.length() > 0
                && "SortCell".equals(cells.optJSONObject(0).optString("__typename"));
    }

    static long edgeTime(JSONObject node, boolean comments) {
        if (node == null) return 0;
        if (comments) return ThreadRecovery.epochSeconds(node.optString("createdAt"));
        long direct = ThreadRecovery.epochSeconds(node.optString("createdAt"));
        if (direct > 0) return direct;
        JSONArray cells = node.optJSONArray("cells");
        for (int i = 0; cells != null && i < cells.length(); i++) {
            JSONObject cell = cells.optJSONObject(i);
            if (cell == null) continue;
            JSONObject nested = cell.optJSONObject("metadataCell");
            if (nested != null) cell = nested;
            long cellTime = ThreadRecovery.epochSeconds(cell.optString("createdAt"));
            if (cellTime > 0) return cellTime;
        }
        return 0;
    }

    static JSONObject pageInfo(String cursor) throws JSONException {
        return new JSONObject().put("__typename", "PageInfo").put("hasNextPage", cursor != null)
                .put("endCursor", cursor == null ? JSONObject.NULL : cursor);
    }
}
