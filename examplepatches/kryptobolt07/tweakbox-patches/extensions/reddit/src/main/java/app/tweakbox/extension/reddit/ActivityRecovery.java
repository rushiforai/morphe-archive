package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** Scope, multi-page stream merging, and filter-aware paging for profile and community reads. */
final class ActivityRecovery {
    static final String USER = "UserProfileDetails", SUB = "SubredditInfoByName";
    static final String POSTS = "SubmittedPostsFeedSdui", FEED = "SubredditFeedSdui";
    private static final String COMMENTS = ProfileRecovery.COMMENTS;
    /** Max extra pages fetched in one round-trip when filling a filtered view or aligning with deep native pages. */
    private static final int MAX_PAGES_PER_STEP = 3;
    private static final int TARGET_ROWS_PER_STEP = 12;

    private final Map<String, ActivityIndex> indexes = bounded(4);
    private final Map<String, Scope> scopes = bounded(16);
    private final Map<String, Cursor> cursors = bounded(64);
    private final Map<String, ProfilePages> streams = bounded(8);
    private final Map<String, Boolean> viewerBlocked = bounded(16);
    /** Profiles the signed-in viewer has blocked; Reddit's signed-in search leaves their posts out. */
    private final Map<String, Boolean> blockedByViewer = bounded(16);

    private static final java.util.concurrent.ExecutorService META_POOL =
            java.util.concurrent.Executors.newCachedThreadPool(r -> {
                Thread t = new Thread(r, "tweakbox-sub-meta");
                t.setDaemon(true);
                return t;
            });

    ActivityIndex index(String name) { return index(name, false); }

    ActivityIndex index(String name, boolean community) {
        synchronized (indexes) {
            return indexes.computeIfAbsent(key(name, community), ignored -> new ActivityIndex());
        }
    }

    boolean hasSearchData() { return !indexes.isEmpty(); }

    ActivityIndex existing(String name, boolean community) {
        return indexes.get(key(name, community));
    }

    void markViewerBlocked(String name) {
        if (name != null) viewerBlocked.put(key(name, false), Boolean.TRUE);
    }

    boolean isViewerBlocked(String name) {
        return name != null && Boolean.TRUE.equals(viewerBlocked.get(key(name, false)));
    }

    /** True when the viewer blocked this profile: the profile still loads signed in, but searches must not. */
    boolean isBlockedByViewer(String name) {
        return name != null && Boolean.TRUE.equals(blockedByViewer.get(key(name, false)));
    }

    /** Replay this profile's search signed out: either side of a block hides its rows from signed-in search. */
    boolean searchesSignedOut(String name) {
        return isViewerBlocked(name) || isBlockedByViewer(name);
    }

    private static <T> Map<String, T> bounded(int size) {
        return Collections.synchronizedMap(new LinkedHashMap<String, T>(size, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<String, T> entry) { return size() > size; }
        });
    }

    static final class Scope {
        final String id;
        final boolean archived;
        final boolean filtered;
        // Consume the evidence used for an unavailable header when Reddit requests its corresponding tab.
        private List<JSONObject> first;
        private boolean comments;
        String communityIcon;
        /** A closed community's record (Reddit's or the archive's) and the post flairs seen in its archived posts. */
        volatile JSONObject meta;
        volatile String name;
        final Map<String, JSONObject> flairs = new java.util.concurrent.ConcurrentHashMap<>();

        void learnFlairs(List<JSONObject> rows) {
            if (rows == null) return;
            for (JSONObject row : rows) {
                String id = row.optString("link_flair_template_id", "");
                String text = row.isNull("link_flair_text") ? "" : row.optString("link_flair_text", "").trim();
                if (!id.matches("[A-Za-z0-9-]{8,64}") || text.isEmpty() || flairs.size() >= 40) continue;
                flairs.putIfAbsent(id, row);
            }
        }

        Scope(String id, boolean archived, boolean filtered) {
            this.id = id;
            this.archived = archived;
            this.filtered = filtered;
        }

        synchronized List<JSONObject> peek(boolean forComments) {
            return comments == forComments ? first : null;
        }
    }

    private static final class Cursor {
        final String op, name;
        final Scope scope;
        final ProfilePages search;
        final long boundary;
        final boolean ascending;
        final FeedOrder order;
        /** Post flair template ids a community feed is limited to (Reddit's flair chips), or null for all. */
        final java.util.Set<String> flairs;

        Cursor(String op, String name, Scope scope, ProfilePages search, long boundary, boolean ascending) {
            this(op, name, scope, search, boundary, ascending, null, FeedOrder.DEFAULT);
        }

        Cursor(String op, String name, Scope scope, ProfilePages search, long boundary, boolean ascending,
               java.util.Set<String> flairs, FeedOrder order) {
            this.order = order;
            this.op = op;
            this.name = name;
            this.scope = scope;
            this.search = search;
            this.boundary = boundary;
            this.ascending = ascending;
            this.flairs = flairs;
        }
    }

    /** A closed community shown from the archive this session, or null. */
    Scope archivedCommunity(String name) {
        if (name == null) return null;
        Scope scope = scopes.get(key(name, true));
        return scope != null && scope.archived ? scope : null;
    }

    /** The recovered scope of a deleted or suspended account whose header came from the archive, or null. */
    Scope archivedAccount(String name) {
        if (name == null) return null;
        Scope scope = scopes.get(key(name, false));
        return scope != null && scope.archived ? scope : null;
    }

    /** Side replies can race the unavailable header. Never initiate a lookup or wait for live communities. */
    Scope awaitArchivedCommunity(String name) {
        long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(1200);
        synchronized (scopes) {
            while (archivedCommunity(name) == null) {
                long left = deadline - System.nanoTime();
                if (left <= 0) return null;
                try {
                    java.util.concurrent.TimeUnit.NANOSECONDS.timedWait(scopes, left);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
            return archivedCommunity(name);
        }
    }

    /** Whether a {@code t5_} id or community name belongs to a closed community shown from the archive. */
    boolean isArchivedCommunity(String idOrName) {
        if (idOrName == null || idOrName.isEmpty()) return false;
        if (AuthorIcons.isClosedCommunity(idOrName)) return true;
        String value = idOrName.startsWith("r/") ? idOrName.substring(2) : idOrName;
        synchronized (scopes) {
            for (Map.Entry<String, Scope> entry : scopes.entrySet()) {
                Scope scope = entry.getValue();
                if (!scope.archived || !entry.getKey().startsWith("r/")) continue;
                if (value.equalsIgnoreCase(scope.id) || ("r/" + value).equalsIgnoreCase(entry.getKey())) return true;
            }
        }
        return false;
    }

    /** The name of the closed community with this {@code t5_} id shown from the archive, or null. */
    String communityName(String id) {
        synchronized (scopes) {
            for (Map.Entry<String, Scope> entry : scopes.entrySet()) {
                if (entry.getValue().archived && id.equalsIgnoreCase(entry.getValue().id)
                        && entry.getKey().startsWith("r/")) return entry.getKey().substring(2);
            }
        }
        return null;
    }

    /** The post flair template ids a community feed request is limited to, or null. */
    static java.util.Set<String> flairFilter(JSONObject vars) {
        JSONObject context = vars == null ? null : vars.optJSONObject("feedContextInput");
        JSONObject filters = context == null ? null : context.optJSONObject("feedFilters");
        JSONArray allow = filters == null ? null : filters.optJSONArray("flairAllowList");
        if (allow == null || allow.length() == 0) return null;
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (int i = 0; i < allow.length(); i++) {
            String id = allow.optString(i, "");
            if (!id.isEmpty()) ids.add(id);
        }
        return ids.isEmpty() ? null : ids;
    }

    static boolean feed(String op) { return COMMENTS.equals(op) || POSTS.equals(op) || FEED.equals(op); }
    static boolean handles(String op) { return USER.equals(op) || SUB.equals(op) || feed(op); }

    static boolean enabled(String op) {
        if (SUB.equals(op) || FEED.equals(op)) return ExtraFeatures.archive() && ExtraFeatures.read(ExtraFeatures.COMMUNITIES);
        if (POSTS.equals(op) && ExtraFeatures.read(ExtraFeatures.FEED_FILTERS)) return true;
        if (COMMENTS.equals(op) && ExtraFeatures.read(ExtraFeatures.COMMENT_FILTERS)) return true;
        return handles(op) && ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES);
    }

    static String parent(String op) {
        return COMMENTS.equals(op) ? "redditorInfoByName" : POSTS.equals(op) ? "profileFeed" : "subredditV3";
    }

    static String field(String op) { return COMMENTS.equals(op) ? "comments" : "elements"; }

    static String name(String op, JSONObject variables) {
        if (variables == null) return null;
        if (!SUB.equals(op) && !FEED.equals(op)) return ProfileRecovery.username(variables);
        String name = variables.optString("subredditName", "");
        return !variables.isNull("subredditName") && name.matches("[A-Za-z0-9_]{2,21}") ? name : null;
    }

    private static String key(String name, boolean community) {
        return (community ? "r/" : "u/") + name.toLowerCase(Locale.ROOT);
    }

    /**
     * Handles live profile and community headers inline without queuing on {@link RecoveryInterceptor}'s worker pool.
     * Returns {@code true} when the reply is a live header that needs no archive lookup or response mutation.
     */
    boolean handleLiveHeaderInline(String op, JSONObject vars, JSONObject data) {
        if (feed(op) || data == null) return false;
        String name = name(op, vars);
        if (name == null) return true;
        final boolean community = SUB.equals(op);
        String field = community ? "subredditInfoByName" : "redditorInfoByName";
        if (!data.has(field)) return true;
        String key = key(name, community);
        ActivityFilters.recordScope(name, community);
        final boolean recover = community
                ? ExtraFeatures.archive() && ExtraFeatures.read(ExtraFeatures.COMMUNITIES)
                : ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES);
        if (!recover) return true;
        JSONObject node = data.optJSONObject(field);
        if (node == null) {
            scopes.remove(key);
            return true;
        }
        if (community ? ActivityHeaders.closed(node) : ActivityHeaders.missingAccount(node)) {
            return false;
        }
        scopes.remove(key);
        if (!community) {
            String id = node.optString("id");
            if (id.matches("t2_[a-z0-9]{1,13}")) {
                ActivityIndex index = index(name);
                if (index.accountId != null && !id.equals(index.accountId)) {
                    indexes.remove(key);
                    index = index(name);
                }
                index.accountId = id;
                index.filtered = node.optBoolean("isProfileContentFiltered");
                if (node.optBoolean("isBlocked")) blockedByViewer.put(key, Boolean.TRUE);
                else blockedByViewer.remove(key);
                index.unavailable = false;
                if ("Redditor".equals(node.optString("__typename"))
                        && node.optBoolean("isProfileContentFiltered")
                        && name.equalsIgnoreCase(node.optString("name"))
                        && !node.optBoolean("isBlocked")) {
                    scopes.put(key, new Scope(id, false, true));
                }
            }
        }
        return true;
    }

    boolean apply(Archive archive, String op, JSONObject vars, JSONObject data) throws Exception {
        String name = name(op, vars);
        if (name == null || data == null || !data.has(feed(op) ? parent(op)
                : USER.equals(op) ? "redditorInfoByName" : "subredditInfoByName")) return false;
        final boolean community = SUB.equals(op) || FEED.equals(op);
        final boolean recover = community
                ? ExtraFeatures.archive() && ExtraFeatures.read(ExtraFeatures.COMMUNITIES)
                : ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES);
        String key = key(name, community);
        ActivityFilters.recordScope(name, community);
        if (!feed(op)) return recover && header(archive, data, name, key, community);
        Scope scope = scopes.get(key);
        ActivityFilters.State filter = ActivityFilters.forFeed(name, community, COMMENTS.equals(op));
        if (ExtraFeatures.read(ExtraFeatures.FEED_FILTERS) && vars.isNull("after") && !COMMENTS.equals(op) && (!community || scope != null)) {
            filter = ActivityFilters.getOrCreate(key);
            if (!filter.resent) filter.allTime = "ALL".equalsIgnoreCase(vars.optString("time"));
        }
        boolean filterActive = filter != null && !filter.isDefault();
        if (community && scope == null && !filterActive) return false;
        JSONObject parent = data.optJSONObject(parent(op));
        JSONObject connection = ActivityRows.connection(op, data);
        if (COMMENTS.equals(op) && connection != null) CommentCommunities.resolve(connection.optJSONArray("edges"), filter);
        if (!recover) return filterNative(parent, name, op, community, connection, filter);
        boolean archived = scope != null && scope.archived;
        boolean oldestFirst = filter != null && filter.oldestFirst && archive.active();
        boolean archiveOnly = filter != null && filter.activity == ActivityFilters.ActivityMode.ARCHIVE && archive.active();
        if (archived || oldestFirst || archiveOnly) {
            if (!vars.isNull("after")) return false;
            JSONArray preserved = new JSONArray();
            if (community && connection != null) {
                JSONArray orig = connection.optJSONArray("edges");
                if (orig != null && orig.length() > 0 && ActivityRows.isSortEdge(orig.optJSONObject(0).optJSONObject("node"))) {
                    preserved.put(orig.optJSONObject(0));
                }
            }
            if (community && archived && preserved.length() == 0) {
                // Keep Feed Options reachable even when Reddit suppresses post channels.
                preserved.put(new JSONObject().put("__typename", "FeedElementEdge").put("node", ActivityRows.sortGroup(name)));
            }
            Scope useScope = scope != null ? scope : new Scope(null, archived, false);
            JSONObject replacement = new JSONObject().put("edges", preserved);
            java.util.Set<String> flairs = community ? flairFilter(vars) : null;
            if (community && filter != null && filter.flair != null) flairs = java.util.Collections.singleton(filter.flair);
            Cursor start = new Cursor(op, name, useScope, null, 0, oldestFirst, flairs, new FeedOrder(vars));
            if (!archive.active() || !history(archive, start, replacement, filter)) return false;
            if (archived) {
                data.put(parent(op), ActivityRows.page(op, useScope.id, replacement).get(parent(op)));
            } else if (connection != null) {
                connection.put("edges", replacement.getJSONArray("edges"));
                connection.put("pageInfo", replacement.optJSONObject("pageInfo"));
                if (!COMMENTS.equals(op)) connection.put("dist", replacement.getJSONArray("edges").length());
            }
            return true;
        }
        if (parent == null || connection == null || (POSTS.equals(op)
                && !"SDProfileFeed".equals(parent.optString("__typename")))) return false;
        if (COMMENTS.equals(op)) {
            if (!"Redditor".equals(parent.optString("__typename"))) return false;
            String id = parent.optString("id");
            if (!id.matches("t2_[a-z0-9]{1,13}") || (scope != null && scope.id != null && !scope.id.equals(id))) return false;
            if (scope == null) scope = new Scope(id, false, false);
        }
        JSONArray edges = connection.optJSONArray("edges");
        if (edges == null) return false;
        boolean filtered = scope != null && scope.filtered;
        boolean hasBanner = false;
        boolean empty = true;
        long oldestNative = Long.MAX_VALUE;
        for (int i = 0; i < edges.length(); i++) {
            JSONObject node = edges.getJSONObject(i).optJSONObject("node");
            if (ActivityRows.banner(node)) {
                hasBanner = true;
                filtered |= "ProfileVisibilityBannerUnit".equals(node.optString("__typename"))
                        || node.optString("profileNoContentType").contains("FILTERED");
            } else if (!ActivityRows.isSortEdge(node)) {
                empty = false;
                long t = ActivityRows.edgeTime(node, COMMENTS.equals(op));
                if (t > 0 && !FeedOrder.pinned(node)) oldestNative = Math.min(oldestNative, t);
                if (!community) index(name).nativeRow(node, COMMENTS.equals(op));
            }
        }
        if (community) return false;
        boolean firstPage = vars.isNull("after");
        ActivityIndex index = index(name);
        filtered |= index.filtered;
        if (filtered) index.filtered = true;
        String streamKey = op + "/" + key + "/";
        ProfilePages previous = firstPage ? null : streams.get(streamKey + vars.optString("after"));
        ProfilePages stream = previous == null ? new ProfilePages(new FeedOrder(vars), COMMENTS.equals(op))
                : new ProfilePages(previous);
        for (int i = 0; i < edges.length(); i++) {
            JSONObject node = edges.getJSONObject(i).optJSONObject("node");
            if (node != null && !ActivityRows.banner(node)) stream.nativeId(node.optString("groupId", node.optString("id")));
        }
        stream.publicLookup |= filtered || hasBanner || (empty && firstPage);
        if (scope == null) scope = new Scope(index.accountId, false, filtered);
        JSONObject info = connection.optJSONObject("pageInfo");
        boolean nativeMore = info != null && info.optBoolean("hasNextPage") && !info.isNull("endCursor");
        long floor = nativeMore && !empty && !stream.order.ranked() ? oldestNative : 0;
        stream.rankAfter(edges, nativeMore && !empty);
        boolean changed = profile(archive, op, name, scope, stream, connection, filter, floor, nativeMore, false);
        if (nativeMore) streams.put(streamKey + info.optString("endCursor"), stream);
        if (hasBanner && !firstPage && previous != null) {
            JSONArray result = connection.getJSONArray("edges");
            for (int i = result.length() - 1; i >= 0; i--) {
                if (ActivityRows.banner(result.getJSONObject(i).optJSONObject("node"))) result.remove(i);
            }
            connection.put("dist", result.length());
            return true;
        }
        return changed;
    }

    /** Applies only the chosen filters to Reddit's page. Returns whether that removed anything. */
    boolean filterOnly(String op, JSONObject vars, JSONObject data) throws JSONException {
        String name = name(op, vars);
        if (name == null || !feed(op)) return false;
        boolean community = FEED.equals(op);
        ActivityFilters.State filter = ActivityFilters.forFeed(name, community, COMMENTS.equals(op));
        return filter != null && !filter.isDefault() && filterNative(data.optJSONObject(parent(op)), name, op, community,
                ActivityRows.connection(op, data), filter);
    }

    private boolean filterNative(JSONObject parent, String name, String op, boolean community,
                                 JSONObject connection, ActivityFilters.State filter) throws JSONException {
        final boolean isComments = COMMENTS.equals(op);
        if (parent == null || connection == null
                || (POSTS.equals(op) && !"SDProfileFeed".equals(parent.optString("__typename")))
                || (isComments && !"Redditor".equals(parent.optString("__typename")))) {
            return false;
        }
        JSONArray edges = connection.optJSONArray("edges");
        if (edges == null) return false;
        JSONArray kept = new JSONArray();
        boolean changed = false;
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.getJSONObject(i);
            JSONObject node = edge.optJSONObject("node");
            if (node != null && !ActivityRows.banner(node) && !ActivityRows.isSortEdge(node)) {
                if (!community) index(name).nativeRow(node, isComments);
                if (filter != null && !ActivityMatching.matchesNode(filter, node, isComments, true, null)) {
                    changed = true;
                    continue;
                }
            }
            kept.put(edge);
        }
        if (!changed) return false;
        connection.put("edges", kept);
        if (!isComments) connection.put("dist", kept.length());
        return true;
    }

    private boolean profile(Archive archive, String op, String name, Scope scope, ProfilePages stream,
                            JSONObject connection, ActivityFilters.State filter, long floor,
                            boolean nativeMore, boolean continuation) throws Exception {
        if (!ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES)) return false;
        long since = filter == null ? 0 : filter.minTimestamp(System.currentTimeMillis() / 1000L);
        List<JSONObject> rows = stream.read(archive, index(name), name, floor, META_POOL, continuation, since);
        if (archive != Archive.session()) return false;
        if (Diagnostics.RECORDING) Diagnostics.event("Profile " + op + " added=" + rows.size() + " archiveIds=" + stream.archiveIds().size()
                        + " more=" + stream.more() + " " + stream.state() + " floor=" + (floor > 0));
        boolean aligned = stream.alignNative(connection, floor);
        String next = !nativeMore && stream.more() ? remember(new Cursor(op, name, scope, stream, 0, false)) : null;
        return ActivityRows.append(connection, rows, stream.comments, false, null, ActivityBadges.Kind.HIDDEN,
                next, filter, stream.order, stream.archiveIds()) || aligned;
    }

    private static int countMatching(List<JSONObject> rows, boolean comments, ActivityFilters.State filter,
                                     ActivityBadges.Kind badge) {
        int count = 0;
        for (JSONObject row : rows) {
            boolean removed = !row.isNull("removed_by_category") || row.optBoolean("is_removed");
            if (ActivityMatching.matchesRecord(filter, row, comments, removed ? ActivityBadges.Kind.REMOVED : badge)) {
                count++;
            }
        }
        return count;
    }

    private boolean header(Archive archive, JSONObject data, String name, String key, boolean community) throws Exception {
        String field = community ? "subredditInfoByName" : "redditorInfoByName";
        JSONObject node = data.optJSONObject(field);
        scopes.remove(key);
        if (node == null) return false;
        String id = node.optString("id");
        if (!community) {
            if (!id.matches("t2_[a-z0-9]{1,13}")) return false;
            ActivityIndex index = index(name);
            if (index.accountId != null && !id.equals(index.accountId)) {
                indexes.remove(key);
                index = index(name);
            }
            index.accountId = id;
            index.filtered = node.optBoolean("isProfileContentFiltered");
            if (node.optBoolean("isBlocked")) blockedByViewer.put(key, Boolean.TRUE);
            else blockedByViewer.remove(key);
            index.unavailable = ActivityHeaders.missingAccount(node);
        }
        if (!community && "Redditor".equals(node.optString("__typename"))) {
            if (node.optBoolean("isProfileContentFiltered") && name.equalsIgnoreCase(node.optString("name"))
                    && !node.optBoolean("isBlocked") && id.matches("t2_[a-z0-9]{1,13}")) {
                scopes.put(key, new Scope(id, false, true));
            }
            return false;
        }
        if (!archive.active() || !(community ? ActivityHeaders.closed(node) : ActivityHeaders.missingAccount(node))) {
            return false;
        }
        Scope scope = new Scope(id, true, false);
        java.util.concurrent.Future<JSONObject> metaFuture = community
                ? META_POOL.submit(() -> archive.community(name, id)) : null;
        scope.first = records(archive, new Cursor(community ? FEED : POSTS, name, scope, null, 0, false));
        if (scope.first.isEmpty() && !community && archive.active()) {
            scope.comments = true;
            scope.first = records(archive, new Cursor(COMMENTS, name, scope, null, 0, false));
        }
        if (scope.first.isEmpty() || !archive.active()) {
            if (metaFuture != null) metaFuture.cancel(true);
            return false;
        }
        long earliest = Long.MAX_VALUE;
        for (JSONObject row : scope.first) earliest = Math.min(earliest, row.getLong("created_utc"));
        JSONObject meta = null;
        if (metaFuture != null) {
            try {
                meta = metaFuture.get(250, java.util.concurrent.TimeUnit.MILLISECONDS);
            } catch (java.util.concurrent.TimeoutException pending) {
                // Optional art can finish for the style request or a later visit.
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return false;
            } catch (java.util.concurrent.ExecutionException unavailable) {
                // Keep the native default artwork.
            }
        }
        if (community && meta == null) meta = AuthorIcons.community(name);
        if (meta != null) {
            String icon = ActivityCards.sanitizeRedditUrl(meta.optString("community_icon", ""));
            if (icon.isEmpty()) icon = ActivityCards.sanitizeRedditUrl(meta.optString("icon_img", ""));
            if (!icon.isEmpty()) scope.communityIcon = icon;
        }
        String label = ActivityHeaders.stateLabel(community ? "PRIVATE".equals(node.optString("forbiddenReason"))
                ? "private_community" : "banned_community"
                : "DeletedRedditor".equals(node.optString("__typename")) ? "deleted_account" : "suspended_account");
        if (community && meta == null) meta = ActivityHeaders.fromPosts(scope.first);
        if (community) {
            scope.meta = meta;
            scope.name = name;
            scope.learnFlairs(scope.first);
            if (meta != null && !meta.has("over18") && !meta.has("over_18")) meta.put("over18", ActivityHeaders.mostlyNsfw(scope.first));
        }
        data.put(field, community ? ActivityHeaders.community(name, id, label, earliest, meta, !scope.flairs.isEmpty())
                : ActivityHeaders.account(name, id, label, earliest, scope.comments ? 0 : scope.first.size(),
                scope.comments ? scope.first.size() : 0));
        synchronized (scopes) {
            scopes.put(key, scope);
            scopes.notifyAll();
        }
        return true;
    }

    /** Archive rows Reddit can show, plus the size and oldest time of the raw page, which decide paging. */
    private static final class Batch extends ArrayList<JSONObject> {
        int raw;
        long last;
        /** Whether the archive's page was full, so another may follow. */
        boolean full;
        /** The archive did not answer, which says nothing about whether it has more. */
        boolean failed;
    }

    private static Batch records(Archive archive, Cursor from) throws Exception {
        boolean community = FEED.equals(from.op);
        boolean comments = COMMENTS.equals(from.op);
        Batch rows = new Batch();
        if (!community && !from.ascending) {
            ActivityIndex.Page page = archive.activity.index(from.name).load(archive, from.name, comments,
                    ActivityIndex.Source.ARCHIVE, from.boundary > 0 ? Long.toString(from.boundary) : null);
            if (page == null) {
                rows.failed = true;
                return rows;
            }
            rows.addAll(page.rows);
            rows.raw = page.next == null ? page.rows.size() : Math.max(1, page.rows.size());
            rows.full = page.next != null;
            rows.last = page.next != null ? Long.parseLong(page.next) : page.rows.isEmpty() ? 0
                    : page.rows.get(page.rows.size() - 1).optLong("created_utc");
            return rows;
        }
        List<JSONObject> raw = archive.page(comments ? Archive.Kind.COMMENT : Archive.Kind.POST,
                community ? null : from.name, community ? from.name : null, from.boundary, from.ascending);
        if (raw == null) {
            rows.failed = true;
            return rows;
        }
        rows.raw = raw.size();
        rows.full = raw instanceof Archive.Records ? ((Archive.Records) raw).full() : raw.size() >= Archive.PAGE;
        for (JSONObject row : raw) {
            long created = row.optLong("created_utc");
            if (created > 0) rows.last = created;
            if (!ActivityRows.eligible(row, from.name, community, from.scope.id)) continue;
            if (community && from.scope.id != null && !row.isNull("subreddit_id")
                    && !from.scope.id.equalsIgnoreCase(row.optString("subreddit_id"))) continue;
            if (from.boundary > 0 && (from.ascending ? created <= from.boundary : created >= from.boundary)) continue;
            if (comments ? ProfileRecovery.node(row, null) != null : ActivityRows.post(row, "") != null) rows.add(row);
        }
        return rows;
    }

    private boolean history(Archive archive, Cursor from, JSONObject connection, ActivityFilters.State filter)
            throws Exception {
        final boolean comments = COMMENTS.equals(from.op);
        final boolean community = FEED.equals(from.op);
        List<JSONObject> collected = new ArrayList<>();
        long boundary = from.boundary;
        boolean hasMore = false;
        int maxPages = from.flairs != null ? MAX_PAGES_PER_STEP * 2 : MAX_PAGES_PER_STEP;
        for (int p = 0; p < maxPages && archive.active(); p++) {
            if (Archive.coolingDown()) {
                hasMore = true;
                break;
            }
            List<JSONObject> first = (p == 0 && boundary == 0 && !from.ascending) ? from.scope.peek(comments) : null;
            Batch rows = first instanceof Batch ? (Batch) first
                    : records(archive, new Cursor(from.op, from.name, from.scope, null, boundary, from.ascending));
            if (rows.failed) {
                // Not the end: the next request asks for this page again.
                hasMore = true;
                break;
            }
            if (rows.raw == 0 || rows.last <= 0) {
                hasMore = false;
                break;
            }
            if (community) from.scope.learnFlairs(rows);
            if (from.flairs == null) {
                collected.addAll(rows);
            } else {
                for (JSONObject row : rows) {
                    if (from.flairs.contains(row.optString("link_flair_template_id"))) collected.add(row);
                }
            }
            // Page on the archive's own page, not on the rows left after filtering, or a page of removed posts ends the feed.
            hasMore = rows.full && rows.last != boundary;
            boundary = rows.last;
            long cutoff = filter == null ? 0 : filter.minTimestamp(System.currentTimeMillis() / 1000L);
            if (!from.ascending && boundary < Math.max(from.order.since, cutoff)) hasMore = false;
            if (!hasMore || (!collected.isEmpty() && countMatching(collected, comments, filter, ActivityBadges.Kind.ARCHIVE)
                    >= (filter != null && filter.filtersItems() ? TARGET_ROWS_PER_STEP : 1))) {
                break;
            }
        }
        if (!archive.active()) return false;
        from.order.order(collected, from.ascending);
        String next = hasMore ? remember(new Cursor(from.op, from.name, from.scope, null, boundary, from.ascending,
                from.flairs, from.order)) : null;
        if (collected.isEmpty() && !hasMore) {
            connection.put("pageInfo", ActivityRows.pageInfo(null)).put("dist", connection.getJSONArray("edges").length());
            return true;
        }
        ActivityIndex historyIndex = index(from.name, community);
        for (JSONObject row : collected) historyIndex.add(row, comments, ActivityIndex.Source.ARCHIVE);
        boolean appended = ActivityRows.append(connection, collected, comments, community, from.scope.communityIcon,
                ActivityBadges.Kind.ARCHIVE, next, filter, from.order);
        if (!appended) connection.put("pageInfo", ActivityRows.pageInfo(next))
                .put("dist", connection.getJSONArray("edges").length());
        return true;
    }

    /** Public search could not answer a continuation page (rate limit, timeout or error); Reddit may retry it. */
    static final class Unavailable extends Exception {
        /** Reddit's rows are all shown and only the archive, which has given nothing yet, did not answer. */
        final boolean complete;

        Unavailable(boolean complete) {
            super("Public activity search unavailable");
            this.complete = complete;
        }

        static boolean complete(Throwable failure) {
            for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                if (cause instanceof Unavailable) return ((Unavailable) cause).complete;
            }
            return false;
        }
    }

    private String remember(Cursor cursor) {
        String token = ProfileRecovery.CURSOR + UUID.randomUUID();
        cursors.put(token, cursor);
        return token;
    }

    boolean remembers(String token) { return cursors.containsKey(token); }

    JSONObject continuation(Archive archive, String op, JSONObject vars, boolean enabled) throws Exception {
        Cursor cursor = cursors.get(vars.optString("after"));
        boolean valid = cursor != null && op.equals(cursor.op) && cursor.name.equalsIgnoreCase(name(op, vars));
        JSONObject connection = new JSONObject().put("pageInfo", ActivityRows.pageInfo(null))
                .put("edges", new JSONArray()).put("dist", 0);
        if (valid && enabled) {
            boolean community = FEED.equals(op);
            ActivityFilters.State filter = ActivityFilters.forFeed(cursor.name, community, COMMENTS.equals(cursor.op));
            if (cursor.search != null) profile(archive, op, cursor.name, cursor.scope, new ProfilePages(cursor.search),
                    connection, filter, 0, false, true);
            else if (archive.active()) history(archive, cursor, connection, filter);
        }
        return ActivityRows.page(op, valid ? cursor.scope.id : "", connection);
    }
}
