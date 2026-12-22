package app.tweakbox.extension.reddit;

import android.util.Log;
import okhttp3.Interceptor;
import okhttp3.Request;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Bind private panes to Reddit's own profile Search navigation and render native result children. */
public final class PersonalSearch {
    static final String SAVED = "tbx_saved", HISTORY = "tbx_history", AFTER = "tbx_list:";
    static final String HIDDEN = "tbx_hidden", UPVOTED = "tbx_upvoted", DOWNVOTED = "tbx_downvoted";
    static final int PAGE = 25;
    static final int MAX_LOAD_ROUNDS = 50;
    static final int MAX_LOCAL_BATCHES = 20;
    private static volatile PersonalSearch current;
    private final String owner, shell;
    /** Reddit's link from this profile to all of Reddit, or null when its reply had none. */
    private String scopeLink;
    private final PersonalFilters filters = new PersonalFilters();

    private PersonalSearch(String owner, JSONObject shell) {
        this.owner = owner;
        this.shell = shell.toString();
    }

    static void reset() {
        current = null;
        SearchFilters.clear();
    }

    static String listKey(String pane) {
        if (SAVED.equals(pane)) return PersonalLists.SAVED;
        if (HISTORY.equals(pane)) return PersonalLists.HISTORY;
        if (HIDDEN.equals(pane)) return PersonalLists.HIDDEN;
        if (UPVOTED.equals(pane)) return PersonalLists.UPVOTED;
        if (DOWNVOTED.equals(pane)) return PersonalLists.DOWNVOTED;
        return null;
    }

    private static void configure(JSONObject nav, String owner) throws JSONException {
        for (String key : PersonalListOptions.order(owner)) {
            if (!PersonalListOptions.active(owner, key)) continue;
            String pane = paneForList(key);
            String labelKey = labelForList(key);
            if (pane != null && labelKey != null) append(nav, pane, RecoveryInterceptor.label(labelKey));
        }
        if (PersonalListOptions.custom(owner, true))
            ProfileTabOrder.search(nav, PersonalListOptions.tabs(owner, true),
                    PersonalListOptions.hiddenTabs(owner, true));
    }

    static String paneForList(String key) {
        if (PersonalLists.SAVED.equals(key)) return SAVED;
        if (PersonalLists.HISTORY.equals(key)) return HISTORY;
        if (PersonalLists.HIDDEN.equals(key)) return HIDDEN;
        if (PersonalLists.UPVOTED.equals(key)) return UPVOTED;
        if (PersonalLists.DOWNVOTED.equals(key)) return DOWNVOTED;
        return null;
    }

    static String labelForList(String key) {
        if (PersonalLists.SAVED.equals(key)) return "settings_search_saved";
        if (PersonalLists.HISTORY.equals(key)) return "settings_search_visits";
        if (PersonalLists.HIDDEN.equals(key)) return "settings_search_hidden";
        if (PersonalLists.UPVOTED.equals(key)) return "settings_search_upvoted";
        if (PersonalLists.DOWNVOTED.equals(key)) return "settings_search_downvoted";
        return null;
    }

    static boolean enabled() {
        return PersonalListOptions.active(PersonalLists.SAVED)
                || PersonalListOptions.active(PersonalLists.HISTORY)
                || PersonalListOptions.active(PersonalLists.HIDDEN)
                || PersonalListOptions.active(PersonalLists.UPVOTED)
                || PersonalListOptions.active(PersonalLists.DOWNVOTED);
    }

    /** Force-refresh Reddit's in-memory search response cache for private local list panes and cursors. */
    public static boolean bypassCache(String cacheKey) {
        try {
            return cacheKey != null && (SignedOutSettings.searchChanged() || enabled() && isPrivateCacheKey(cacheKey));
        } catch (RuntimeException failed) {
            Log.w("TweakboxRecover", "Search cache bypass skipped (" + failed.getClass().getSimpleName() + ")");
            return false;
        }
    }

    static boolean isPrivateCacheKey(String cacheKey) {
        if (cacheKey == null) return false;
        if (!cacheKey.contains(SAVED) && !cacheKey.contains(HISTORY) && !cacheKey.contains(HIDDEN)
                && !cacheKey.contains(UPVOTED) && !cacheKey.contains(DOWNVOTED) && !cacheKey.contains(AFTER)) {
            return false;
        }
        try {
            JSONObject vars = new JSONObject(cacheKey).optJSONObject("variables");
            JSONArray options = vars == null ? null : vars.optJSONArray("options");
            if (options == null) return false;
            for (int i = 0; i < options.length(); i++) {
                JSONObject opt = options.optJSONObject(i);
                if (opt == null || opt.isNull("value")) continue;
                String key = opt.optString("key", "");
                String value = opt.optString("value", "");
                if ("pane".equalsIgnoreCase(key) && listKey(value.trim()) != null) {
                    return true;
                }
                if ("after".equalsIgnoreCase(key) && value.startsWith(AFTER)) return true;
            }
            return false;
        } catch (JSONException ignored) {
            return false;
        }
    }

    static boolean local(NativeSearchReplay.RequestSpec spec) {
        return spec != null && (listKey(spec.pane) != null
                || spec.after != null && spec.after.startsWith(AFTER));
    }

    static boolean ordering() {
        final String owner = PersonalLists.owner();
        return PersonalListOptions.custom(owner, true) || PersonalListOptions.custom(owner, false);
    }

    static boolean orderEligible(NativeSearchReplay.RequestSpec spec) {
        if (spec == null || spec.hasOtherScope || !ordering() || SignedOutEntry.isLoggedOut()) return false;
        final String owner = PersonalLists.owner();
        return PersonalListOptions.custom(owner, SignedOutEntry.ownsProfile(spec.author, owner));
    }

    static boolean eligible(NativeSearchReplay.RequestSpec spec) {
        return spec != null && !spec.hasOtherScope && enabled()
                && SignedOutEntry.ownsProfile(spec.author, PersonalLists.owner());
    }

    /** True only when {@code pane} names an enabled private list owned by the active signed-in profile. */
    static boolean canUsePane(String author, String pane) {
        String key = listKey(pane);
        String owner = PersonalLists.owner();
        return key != null && author != null && owner != null
                && PersonalListOptions.active(owner, key)
                && SignedOutEntry.ownsProfile(author, owner);
    }

    private static PersonalSearch bootstrap(Interceptor.Chain chain, Request request,
                                            NativeSearchReplay.RequestSpec spec) throws Exception {
        if (spec.payload == null) return null;
        JSONObject copy = new JSONObject(spec.payload.toString());
        PersonalFilters.strip(copy);
        JSONObject vars = copy.getJSONObject("variables");
        JSONArray oldOptions = vars.optJSONArray("options");
        JSONArray newOptions = new JSONArray();
        boolean replacedPane = false;
        for (int i = 0; oldOptions != null && i < oldOptions.length(); i++) {
            JSONObject opt = oldOptions.optJSONObject(i);
            if (opt == null) continue;
            String key = opt.optString("key", "");
            if ("after".equalsIgnoreCase(key)) continue;
            if ("pane".equalsIgnoreCase(key)) {
                newOptions.put(new JSONObject().put("key", key).put("value", "posts"));
                replacedPane = true;
                continue;
            }
            newOptions.put(opt);
        }
        if (!replacedPane) newOptions.put(new JSONObject().put("key", "pane").put("value", "posts"));
        vars.put("options", newOptions);
        try (okhttp3.Response response = chain.proceed(RecoveryInterceptor.jsonRequest(request, copy.toString()))) {
            JSONObject reply = RecoveryInterceptor.readJson(response);
            if (reply != null && ribbon(reply, spec)) return current;
            return null;
        }
    }

    static boolean ribbon(JSONObject reply, NativeSearchReplay.RequestSpec spec) throws JSONException {
        String owner = PersonalLists.owner();
        if (owner == null || SignedOutEntry.isLoggedOut()) return false;
        JSONObject layout = NativeSearchReplay.componentsOf(reply);
        JSONObject top = layout == null ? null : layout.optJSONObject("top");
        JSONObject nav = top == null ? null : top.optJSONObject("navigation");
        if (nav == null) return false;
        final boolean own = SignedOutEntry.ownsProfile(spec.author, owner);
        if (!own || !enabled()) return PersonalListOptions.custom(owner, own)
                && ProfileTabOrder.search(nav, PersonalListOptions.tabs(owner, own),
                        PersonalListOptions.hiddenTabs(owner, own));
        JSONObject shell = new JSONObject().put("top", top).put("telemetry", layout.getJSONObject("telemetry"))
                .put("appliedState", layout.getJSONObject("appliedState"));
        PersonalSearch clean = new PersonalSearch(owner, shell);
        PersonalSearch before = current;
        clean.scopeLink = scopeLink(layout);
        if (clean.scopeLink == null && before != null && before.owner.equals(owner)) clean.scopeLink = before.scopeLink;
        configure(nav, owner);
        current = clean;
        return true;
    }

    static String scopeLink(JSONObject layout) {
        JSONObject main = layout.optJSONObject("main");
        JSONArray edges = main == null ? null : main.optJSONArray("edges");
        for (int i = 0; edges != null && i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            if (node != null && "SearchScopeSwitcher".equals(node.optString("__typename"))) return edge.toString();
        }
        return null;
    }

    /** Reddit's link to all of Reddit for the words on screen, or null when there is nothing to search for. */
    static JSONObject scopeLink(String saved, String query) throws JSONException {
        if (saved == null || query == null || query.trim().isEmpty()) return null;
        JSONObject edge = new JSONObject(saved);
        JSONObject behaviors = edge.getJSONObject("node").optJSONObject("behaviors");
        JSONObject wider = behaviors == null ? null : behaviors.optJSONObject("suggestedScope");
        if (wider == null) return null;
        wider.put("query", query);
        return edge;
    }

    /** Takes our list tab and its cursor out of a search that is not of the own profile. True when it had one. */
    static boolean leave(JSONObject payload) throws JSONException {
        JSONObject vars = payload == null ? null : payload.optJSONObject("variables");
        JSONArray options = vars == null ? null : vars.optJSONArray("options");
        boolean changed = false;
        for (int i = options == null ? -1 : options.length() - 1; i >= 0; i--) {
            JSONObject option = options.optJSONObject(i);
            if (option == null || option.isNull("value")) continue;
            String key = option.optString("key"), value = option.optString("value");
            if ("pane".equalsIgnoreCase(key) && listKey(value.trim()) != null
                    || "after".equalsIgnoreCase(key) && value.startsWith(AFTER)) {
                options.remove(i);
                changed = true;
            }
        }
        return changed;
    }

    static void append(JSONObject nav, String pane, String title) throws JSONException {
        JSONArray items = nav.getJSONObject("listPresentation").getJSONArray("items");
        JSONArray actions = nav.getJSONArray("behaviors");
        for (int i = 0; i < items.length(); i++) if (pane.equals(items.getJSONObject(i).optString("id"))) return;
        for (int i = 0; i < actions.length(); i++) {
            JSONObject action = actions.optJSONObject(i);
            if (action == null || !"SearchFilterBehavior".equals(action.optString("__typename"))) continue;
            JSONObject copy = new JSONObject(action.toString()).put("id", pane).put("pane", pane);
            JSONArray opts = copy.optJSONArray("options");
            for (int k = 0; opts != null && k < opts.length(); k++) {
                JSONObject option = opts.getJSONObject(k);
                if ("pane".equals(option.optString("key"))) option.put("value", pane);
            }
            items.put(new JSONObject().put("id", pane).put("text", title).put("isSelected", false)
                    .put("iconIndicator", JSONObject.NULL));
            actions.put(copy);
            return;
        }
        throw new JSONException("Missing navigation action");
    }

    static final class Cursor {
        final String pane;
        final int offset;
        final boolean emittedBefore;

        Cursor(String pane, int offset, boolean emittedBefore) {
            this.pane = pane;
            this.offset = offset;
            this.emittedBefore = emittedBefore;
        }

        static Cursor parse(String after, String defaultPane) throws IOException {
            if (after == null || !after.startsWith(AFTER)) {
                return new Cursor(defaultPane, 0, false);
            }
            String rest = after.substring(AFTER.length());
            String[] parts = rest.split(":", -1);
            if ((parts.length != 2 && parts.length != 3) || parts[0].isEmpty()) {
                throw new IOException("Invalid list cursor");
            }
            final int offset;
            try {
                offset = Integer.parseInt(parts[1]);
            } catch (NumberFormatException invalid) {
                throw new IOException("Invalid list cursor");
            }
            if (offset < 0) throw new IOException("Invalid list cursor");
            if (parts.length == 3) {
                if (!"0".equals(parts[2])) throw new IOException("Invalid list cursor");
                return new Cursor(parts[0], offset, false);
            }
            return new Cursor(parts[0], offset, offset > 0);
        }

        static String format(String pane, int scanOffset, boolean emittedAny) {
            return emittedAny ? AFTER + pane + ":" + scanOffset : AFTER + pane + ":" + scanOffset + ":0";
        }
    }

    interface ScanSource {
        List<ListRecord> read(int offset, int limit) throws Exception;
        Map<String, JSONObject> load(List<ListRecord> batch, int limit) throws JSONException;
        JSONObject render(ListRecord row, Map<String, JSONObject> live) throws JSONException;
        boolean advance() throws Exception;
        void checkActive() throws IOException;
    }

    static final class PageResult {
        final JSONArray children;
        final int scanOffset;
        final boolean hasPreviousPage;
        final boolean hasNextPage;
        final boolean emittedBefore;
        final boolean emitEmpty;
        final String endCursor;
        final int rounds;
        final boolean offlineMore;

        PageResult(JSONArray children, int scanOffset, boolean hasPreviousPage, boolean hasNextPage,
                   boolean emittedBefore, String endCursor, int rounds, boolean offlineMore) {
            this.children = children;
            this.scanOffset = scanOffset;
            this.hasPreviousPage = hasPreviousPage;
            this.hasNextPage = hasNextPage;
            this.emittedBefore = emittedBefore;
            this.emitEmpty = shouldEmitEmpty(children.length(), hasNextPage, emittedBefore);
            this.endCursor = endCursor;
            this.rounds = rounds;
            this.offlineMore = offlineMore;
        }
    }

    static boolean shouldEmitEmpty(int childCount, boolean hasNextPage, boolean emittedBefore) {
        return childCount == 0 && !hasNextPage && !emittedBefore;
    }

    static PageResult scanPage(String pane, Cursor cursor, boolean hasUpstream, boolean fresh,
                               int pageSize, int maxLoadRounds, int maxLocalBatches,
                               ScanSource source) throws Exception {
        boolean more = hasUpstream;
        boolean offlineMore = false;
        IOException pendingOffline = null;
        if (more && cursor.offset == 0 && fresh) {
            try {
                more = source.advance();
            } catch (IOException offline) {
                more = false;
                offlineMore = true;
                pendingOffline = offline;
            }
        }

        int scanOffset = cursor.offset;
        JSONArray children = new JSONArray();
        boolean hasLocalMore = false;
        int rounds = 0;
        int localBatches = 0;

        while (children.length() < pageSize) {
            int needed = pageSize - children.length();
            List<ListRecord> batch = source.read(scanOffset, needed + 1);
            hasLocalMore = batch.size() > needed;
            int toConsume = Math.min(batch.size(), needed);

            if (toConsume > 0) {
                Map<String, JSONObject> live = source.load(batch, toConsume);
                for (int i = 0; i < toConsume; i++) {
                    JSONObject child = source.render(batch.get(i), live);
                    scanOffset++;
                    if (child != null) {
                        children.put(child);
                    }
                }
                if (children.length() >= pageSize) {
                    break;
                }
                if (hasLocalMore) {
                    if (++localBatches >= maxLocalBatches) {
                        break;
                    }
                    continue;
                }
            }

            if (!more) {
                break;
            }
            source.checkActive();
            if (rounds >= maxLoadRounds) {
                break;
            }
            rounds++;
            try {
                more = source.advance();
            } catch (IOException offline) {
                offlineMore = true;
                pendingOffline = offline;
                more = false;
                break;
            }
        }

        if (children.length() == 0 && pendingOffline != null) {
            throw pendingOffline;
        }
        boolean hasNextPage = hasLocalMore || more || offlineMore;
        boolean emittedAny = cursor.emittedBefore || children.length() > 0;
        String endCursor = hasNextPage ? Cursor.format(pane, scanOffset, emittedAny) : null;
        boolean hasPreviousPage = cursor.offset > 0 && cursor.emittedBefore;
        return new PageResult(children, scanOffset, hasPreviousPage, hasNextPage,
                cursor.emittedBefore, endCursor, rounds, offlineMore);
    }

    static JSONObject page(Interceptor.Chain chain, Request request, NativeSearchReplay.RequestSpec spec) throws Exception {
        PersonalSearch session = current;
        Cursor cursor = Cursor.parse(spec.after, spec.pane);
        String pane = spec.pane;
        if (spec.after != null && spec.after.startsWith(AFTER)) {
            if (!spec.unknownPane() && !cursor.pane.equals(pane)) throw new IOException("List cursor mismatch");
            pane = cursor.pane;
        }
        String key = listKey(pane);
        if (key == null) throw new IOException("Unknown list");
        String activeOwner = PersonalLists.owner();
        if (!eligible(spec) || activeOwner == null || !PersonalListOptions.active(activeOwner, key))
            throw new IOException("Inactive list");
        if (session == null || !session.owner.equals(activeOwner)) {
            session = bootstrap(chain, request, spec);
            if (session == null || !session.owner.equals(activeOwner)) throw new IOException("Inactive list");
        }
        // An empty search has no link. Ask once more when words follow it, unless that would drop chosen filters.
        if (session.scopeLink == null && cursor.offset == 0 && !spec.rawQuery.trim().isEmpty()
                && !session.filters.read(pane, filtersOf(spec)).active()) {
            PersonalSearch linked = bootstrap(chain, request, spec);
            if (linked != null && linked.owner.equals(activeOwner)) session = linked;
            if (session.scopeLink == null) session.scopeLink = "";
        }
        String term = spec.rawQuery.trim().toLowerCase(Locale.getDefault());
        String[] words = term.isEmpty() ? new String[0] : term.split("\\s+");
        JSONObject reply = NativeSearchReplay.emptyTerminal(new JSONObject(session.shell), spec);
        JSONObject layout = NativeSearchReplay.componentsOf(reply);
        layout.getJSONObject("appliedState").put("query", spec.rawQuery).put("pane", pane);
        JSONObject top = layout.getJSONObject("top");
        top.put("filterBar", new JSONArray());
        configure(top.getJSONObject("navigation"), session.owner);
        JSONArray tabs = top.getJSONObject("navigation").getJSONObject("listPresentation").getJSONArray("items");
        for (int i = 0; i < tabs.length(); i++) {
            JSONObject tab = tabs.getJSONObject(i);
            tab.put("isSelected", pane.equals(tab.optString("id")));
        }
        JSONObject telemetry = layout.getJSONObject("telemetry");
        JSONObject tracking = telemetry.optJSONObject("trackingContext");
        JSONObject search = tracking == null ? null : tracking.optJSONObject("search");
        if (search != null) {
            search.put("query", spec.rawQuery);
            if (spec.queryId != null) search.put("queryID", spec.queryId);
        }
        long revision = PersonalLists.historyRevision();
        boolean saved = PersonalLists.SAVED.equals(key);
        boolean feed = PersonalLists.isFeedList(key);
        SavedPages savedSource = saved ? SavedPages.current() : null;
        PersonalListPages feedSource = feed ? PersonalListPages.current(key) : null;

        final String ownerFinal = session.owner;
        boolean enabled = ExtraFeatures.read(ExtraFeatures.FEED_FILTERS);
        JSONArray filters = enabled ? filtersOf(spec) : null;
        boolean indexed = PersonalListOptions.indexed(ownerFinal, key);
        boolean includeSource = enabled && !feed && indexed && PersonalListOptions.enabled(ownerFinal, PersonalLists.ARCHIVED);
        PersonalFilters.Selection selected = session.filters.read(pane, filters);
        PersonalFilters.Selection filter = includeSource || selected.source.isEmpty() ? selected : selected.change(4, "");
        boolean hasUpstream = (saved || feed) && !filter.archiveOnly();
        if (!saved && !feed && !filter.archiveOnly() && cursor.offset == 0) PersonalCards.recent(chain, request, ownerFinal);
        PersonalFilters.Choices names = enabled && cursor.offset == 0 ? new PersonalFilters.Choices() : null;
        if (names != null) names.includeSource = includeSource;
        boolean fresh = saved ? savedSource.fresh(filter) : feed && feedSource.fresh();
        boolean adult = PersonalLists.HISTORY.equals(key)
                ? PersonalListOptions.enabled(activeOwner, PersonalLists.ADULT) && NsfwPolicy.allowed()
                : !NsfwPolicy.hidden();
        PageResult result = scanPage(pane, cursor, hasUpstream, fresh, PAGE, MAX_LOAD_ROUNDS, MAX_LOCAL_BATCHES,
                new ScanSource() {
                    @Override
                    public List<ListRecord> read(int offset, int limit) throws Exception {
                        if (indexed) {
                            return PersonalLists.read(() -> PersonalLists.matches(activeOwner, key, words, offset, limit, filter, names));
                        }
                        return PersonalSessionStore.matches(activeOwner, key, words, offset, limit, adult, filter, names);
                    }

                    @Override
                    public Map<String, JSONObject> load(List<ListRecord> batch, int limit) throws JSONException {
                        return PersonalCards.load(chain, request, ownerFinal, batch, limit);
                    }

                    @Override
                    public JSONObject render(ListRecord row, Map<String, JSONObject> live) throws JSONException {
                        return PersonalCards.child(row, telemetry, saved, live, adult);
                    }

                    @Override
                    public boolean advance() throws Exception {
                        return saved ? savedSource.advance(chain, request, ownerFinal, filter)
                                : feedSource.advance(chain, request, ownerFinal);
                    }

                    @Override
                    public void checkActive() throws IOException {
                        boolean stale = saved ? savedSource != SavedPages.current()
                                : feed && feedSource != PersonalListPages.current(key);
                        if (stale || !eligible(spec)) throw new IOException("Search interrupted");
                    }
                });
        boolean stale = saved ? savedSource != SavedPages.current()
                : feed && feedSource != PersonalListPages.current(key);
        if (revision != PersonalLists.historyRevision() || stale || !eligible(spec)
                || indexed != PersonalListOptions.indexed(ownerFinal, key) || !PersonalListOptions.active(ownerFinal, key))
            throw new IOException("List changed");
        if (filter.active()) layout.getJSONObject("appliedState").put("filters", filters);
        if (names != null) top.put("filterBar", session.filters.bar(top.getJSONObject("navigation"), filter, names));
        JSONObject main = layout.getJSONObject("main");
        JSONArray edges = main.getJSONArray("edges");
        JSONObject link = cursor.offset == 0 && !"".equals(session.scopeLink)
                ? scopeLink(session.scopeLink, spec.rawQuery) : null;
        if (link != null) edges.put(link);
        if (result.children.length() > 0) edges.put(SearchRows.list(result.children, telemetry));
        else if (result.emitEmpty) edges.put(SearchRows.empty(telemetry));
        main.getJSONObject("pageInfo").put("hasPreviousPage", result.hasPreviousPage)
                .put("hasNextPage", result.hasNextPage)
                .put("endCursor", result.hasNextPage ? result.endCursor : JSONObject.NULL);
        return reply;
    }

    private static JSONArray filtersOf(NativeSearchReplay.RequestSpec spec) {
        JSONObject vars = spec.payload == null ? null : spec.payload.optJSONObject("variables");
        return vars == null ? null : vars.optJSONArray("filters");
    }

    static JSONObject child(ListRecord row, JSONObject telemetry, boolean saved) throws JSONException {
        boolean comment = row.id.startsWith("t1_");
        String post = row.post.substring(3);
        JSONObject parent = PersonalModel.raw(row);
        JSONObject postInfo = PersonalModel.post(row);
        if (postInfo == null) return null;
        JSONObject record;
        if (comment) {
            postInfo.put("title", row.title);
            record = new JSONObject().put("id", row.id).put("link_id", row.post)
                    .put("subreddit", row.community).put("body", row.preview.isEmpty() ? row.title : row.preview)
                    .put("created_utc", Math.max(1, row.created)).put("author", row.author)
                    .put("score", row.meta().optInt("tbx_comment_score", row.meta().optInt("score", 1)));
            ArchiveModel.Icons icons = PersonalModel.icons(row.meta());
            JSONObject value = ArchiveModel.comment(record, parent, icons);
            if (value == null) return null;
            value.put("authorInfo", SearchRows.searchPerson(record, icons)).put("postInfo", postInfo)
                    .put("parent", new JSONObject().put("id", row.post));
            record.put("post_info", postInfo);
            record.put("public_comment", value);
        } else {
            record = new JSONObject().put("public_post", postInfo);
        }
        ActivityIndex.Item item = new ActivityIndex.Item(row.id, post, row.title, row.community, row.created,
                ActivityIndex.Source.NATIVE, false);
        JSONObject result = SearchRows.child(item, record, parent, telemetry, true);
        if (result != null) result.getJSONObject(comment ? "comment" : "post")
                .put("isSaved", saved)
                .put("isScoreHidden", row.meta().optBoolean("tbx_score_hidden", row.meta().isNull("score")));
        return result;
    }
}
