package app.tweakbox.extension.reddit;

import android.util.Log;

import okhttp3.Interceptor.Chain;
import okhttp3.Request;
import okhttp3.Response;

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

/**
 * More dropdowns beside Reddit's Sort and Time on every search but the own lists: all of Reddit, one community, one
 * profile. Reddit's search operators do what they can, so its paging stays right, and the rest is matched here, also
 * against archived rows. With nothing chosen the request goes out as Reddit wrote it.
 */
final class SearchFilters {
    /** Carries the operators from a chosen filter to the last step before the network. Never sent. */
    static final String TERMS = "tbx_search_terms", TYPE = "tbx_search_type";
    /** Reddit's own filter for the kinds of media a post has, which its Media tab uses. */
    private static final String POST_TYPES = "post_types";
    /** Rows that make a page worth showing. Matching rows can be rare, so more pages are read until then. */
    private static final int ENOUGH = 10;
    private static final int PAGES = 4, EMPTY_PAGES = 10;
    private static final long BUDGET_MS = 6500, EMPTY_BUDGET_MS = 15000;
    private static final int MAX_SEARCHES = 16;

    private static volatile PersonalFilters filters = new PersonalFilters();
    /** What each recent search has shown, for its Subreddit, Author and Flair choices on every tab. */
    private static final Map<String, PersonalFilters.Choices> SEEN = recent();
    /** Where a scan that found nothing yet goes on when Reddit asks for the same page again. */
    private static final Map<String, Paused> PAUSED = recent();

    private static final class Paused {
        final String after;
        final JSONObject layout;

        Paused(String after, JSONObject layout) {
            this.after = after;
            this.layout = layout;
        }
    }

    interface Search { Response run(Chain chain, Request request) throws IOException; }

    private SearchFilters() {}


    private static <T> Map<String, T> recent() {
        return java.util.Collections.synchronizedMap(new LinkedHashMap<String, T>(16, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<String, T> eldest) { return size() > MAX_SEARCHES; }
        });
    }

    static boolean enabled() { return ExtraFeatures.read(ExtraFeatures.SEARCH_FILTERS); }

    static void clear() {
        filters = new PersonalFilters();
        SEEN.clear();
        PAUSED.clear();
    }

    /** One search page: {@code reddit} answers it, with the chosen filters applied and their dropdowns added. */
    static Response search(Chain chain, Request request, Search reddit) throws IOException {
        if (!enabled()) return reddit.run(chain, request);
        Object[] read = RecoveryInterceptor.readPayload(request, "DynamicSearch");
        request = (Request) read[0];
        JSONObject payload = (JSONObject) read[1];
        JSONObject vars = payload == null ? null : payload.optJSONObject("variables");
        if (vars == null || vars.isNull("query") || vars.optJSONArray("filters") == null) return reddit.run(chain, request);
        NativeSearchReplay.RequestSpec spec = NativeSearchReplay.parseRequest(payload);
        if (PersonalSearch.local(spec) && PersonalSearch.eligible(spec)) return reddit.run(chain, request);
        String handle = PersonalFilters.handle(vars.optJSONArray("filters"));
        PersonalFilters.Selection chosen = filters.find(handle);
        String after = RecoverySearch.searchCursor(payload);
        boolean first = after == null || after.isEmpty();
        if (chosen == null || !chosen.active()) {
            if (PersonalFilters.strip(payload)) request = RecoveryInterceptor.jsonRequest(request, payload.toString());
            Response response = reddit.run(chain, request);
            return first ? decorated(response, payload, null, null) : response;
        }
        PersonalFilters.strip(payload);
        try {
            return filtered(chain, request, reddit, payload, chosen, handle, after);
        } catch (JSONException unreadable) {
            throw new IOException("Search page could not be filtered", unreadable);
        }
    }

    /** Adds the dropdowns to a page nothing was filtered from. Any trouble leaves Reddit's reply as it is. */
    private static Response decorated(Response response, JSONObject payload, PersonalFilters.Selection chosen, String handle) {
        try {
            JSONObject reply = RecoveryInterceptor.readJson(response);
            JSONObject layout = layout(reply);
            if (layout == null) return response;
            PersonalFilters.Choices names = names(payload);
            for (JSONObject child : rows(layout)) see(names, child);
            return decorate(layout, payload, names, chosen, handle)
                    ? RecoveryInterceptor.withBody(response, reply.toString()) : response;
        } catch (IOException | JSONException | RuntimeException failed) {
            Log.w("TweakboxRecover", "Search filters unavailable (" + failed.getClass().getSimpleName() + ")");
            return response;
        }
    }

    private static Response filtered(Chain chain, Request request, Search reddit, JSONObject payload,
                                     PersonalFilters.Selection picked, String handle, String after)
            throws IOException, JSONException {
        boolean first = after == null || after.isEmpty();
        JSONObject sent = new JSONObject(payload.toString());
        String pane = option(payload, "pane");
        PersonalFilters.Selection chosen = picked.on(pane.isEmpty() ? picked.pane : pane);
        String terms = terms(chosen, scoped(payload, "subreddit_names"), scoped(payload, "author_names"));
        String kind = kind(chosen.type);
        Chain through = terms.isEmpty() && kind.isEmpty() ? chain : withTerms(chain);
        JSONArray extra = sent.getJSONObject("variables").getJSONArray("filters");
        if (!terms.isEmpty()) extra.put(new JSONObject().put("key", TERMS).put("value", terms));
        if (!kind.isEmpty()) extra.put(new JSONObject().put("key", TYPE).put("value", kind));
        PersonalFilters.Choices names = names(payload);
        String pause = SearchStreams.retryKey(payload) + "/" + handle;
        Paused paused = PAUSED.remove(pause);
        String cursor = paused == null ? after : paused.after;

        Response shell = null;
        JSONObject reply = null, main = null;
        String next = null;
        Set<String> shown = new HashSet<>();
        long start = System.nanoTime();
        for (int page = 0; ; page++) {
            Response response;
            JSONObject body;
            try {
                JSONObject ask = cursor == null || cursor.isEmpty() ? sent : RecoverySearch.withCursor(sent, cursor);
                response = reddit.run(through, RecoveryInterceptor.jsonRequest(request, ask.toString()));
                body = RecoveryInterceptor.readJson(response);
            } catch (IOException failed) {
                if (reply == null) throw failed;
                break; // Show what was found. Reddit asks for this page again when it is reached.
            }
            JSONObject layout = layout(body);
            if (layout == null) {
                if (reply == null) return response;
                response.close();
                break;
            }
            JSONObject read = layout.getJSONObject("main");
            keep(read, chosen, names, shown);
            if (reply == null) {
                shell = response;
                reply = body;
                main = read;
            } else {
                append(main, read);
                response.close();
            }
            next = next(read, cursor);
            cursor = next;
            long spent = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            if (next == null || shown.size() >= ENOUGH || page + 1 >= (shown.isEmpty() ? EMPTY_PAGES : PAGES)
                    || spent >= (shown.isEmpty() ? EMPTY_BUDGET_MS : BUDGET_MS)) break;
        }
        if (cursor != null) next = cursor;
        JSONObject layout = layout(reply);
        if (paused != null && first) for (String part : new String[]{"top", "appliedState"})
            if (paused.layout.has(part)) layout.put(part, new JSONObject(paused.layout.getJSONObject(part).toString()));
        JSONObject telemetry = layout.optJSONObject("telemetry");
        boolean more = next != null;
        if (shown.isEmpty() && more) {
            // Reddit stops at a page without rows, so keep the place and let its own button go on from there.
            PAUSED.put(pause, new Paused(next, first ? new JSONObject(layout.toString()) : new JSONObject()));
            if (!first) throw new IOException("Search scan paused");
            main.put("edges", notices(main).put(SearchRows.loadMore(telemetry, "search_none_yet", "search_none_yet_more")));
            more = false;
        } else if (shown.isEmpty() && first && !hasMessage(main)) {
            main.getJSONArray("edges").put(SearchRows.empty(telemetry));
        }
        JSONObject info = main.optJSONObject("pageInfo");
        if (info == null) main.put("pageInfo", info = new JSONObject().put("hasPreviousPage", !first));
        info.put("hasNextPage", more).put("endCursor", more ? next : JSONObject.NULL);
        if (first) decorate(layout, payload, names, chosen, handle);
        if (Diagnostics.RECORDING) Diagnostics.event("Search filtered count=" + shown.size() + " next=" + more);
        return RecoveryInterceptor.withBody(shell, reply.toString());
    }

    // ---- The request --------------------------------------------------------------------------------

    /** Pure: Reddit's search operators for what they can express. A scope the search already has is left out. */
    static String terms(PersonalFilters.Selection chosen, boolean community, boolean author) {
        List<String> parts = new ArrayList<>();
        if (!community) parts.add(any("subreddit:", chosen.communities, ""));
        if (!author) parts.add(any("author:", chosen.authors, "\""));
        String flair = chosen.one(PersonalFilters.FLAIR_AXIS).replace("\"", "");
        if (!flair.isEmpty()) parts.add("flair_name:\"" + flair + "\"");
        String nsfw = chosen.one(PersonalFilters.NSFW_AXIS);
        if (!nsfw.isEmpty()) parts.add("only".equals(nsfw) ? "nsfw:yes" : "nsfw:no");
        if ("TEXT".equals(chosen.type)) parts.add("self:yes");
        parts.removeIf(String::isEmpty);
        return String.join(" ", parts);
    }

    private static String any(String operator, Set<String> names, String quote) {
        List<String> out = new ArrayList<>();
        for (String name : names) {
            // Reddit has no operator for a part of a name, and naming only the others would leave its rows out.
            if (!name.matches("[A-Za-z0-9_-]{2,30}")) return "";
            out.add(operator + quote + name + quote);
        }
        return out.size() < 2 ? String.join("", out) : "(" + String.join(" OR ", out) + ")";
    }

    static String withTerms(String terms, String query) {
        String typed = query.trim();
        if (typed.isEmpty()) return terms;
        return terms + " " + (typed.contains(" OR ") ? "(" + typed + ")" : typed);
    }

    /** Pure: the post type as {@link #POST_TYPES} names it, or empty when it has no name there. */
    static String kind(String type) {
        switch (type) {
            case "IMAGE": case "GIF": case "VIDEO": case "GALLERY": return type.toLowerCase(java.util.Locale.ROOT);
            default: return "";
        }
    }

    /** Asks for one kind of media. Returns the kinds the request asked for before, or null. */
    static String ask(JSONObject payload, String kind) throws JSONException {
        JSONArray filters = payload.getJSONObject("variables").getJSONArray("filters");
        String before = null;
        for (int i = filters.length() - 1; i >= 0; i--) {
            JSONObject entry = filters.optJSONObject(i);
            if (entry == null || !POST_TYPES.equals(entry.optString("key"))) continue;
            before = entry.optString("value");
            filters.remove(i);
        }
        filters.put(new JSONObject().put("key", POST_TYPES).put("value", kind));
        return before;
    }

    /** Puts back what {@link #ask} replaced: Reddit's reply repeats the filters, and the app sends them again. */
    static void unask(Object value, String kind, String before) throws JSONException {
        if (value instanceof JSONObject) {
            JSONObject object = (JSONObject) value;
            List<String> keys = new ArrayList<>();
            object.keys().forEachRemaining(keys::add);
            for (String key : keys) unask(object.opt(key), kind, before);
        } else if (value instanceof JSONArray) {
            JSONArray array = (JSONArray) value;
            for (int i = array.length() - 1; i >= 0; i--) {
                JSONObject entry = array.optJSONObject(i);
                if (entry == null || !POST_TYPES.equals(entry.optString("key")) || !kind.equals(entry.optString("value"))) {
                    unask(array.opt(i), kind, before);
                } else if (before == null) array.remove(i);
                else entry.put("value", before);
            }
        }
    }

    /** Takes one of our own entries out of a request's filters. Null when it has none. */
    static String take(JSONObject payload, String name) {
        JSONObject vars = payload == null ? null : payload.optJSONObject("variables");
        JSONArray list = vars == null ? null : vars.optJSONArray("filters");
        String terms = null;
        for (int i = list == null ? -1 : list.length() - 1; i >= 0; i--) {
            JSONObject entry = list.optJSONObject(i);
            if (entry == null || !name.equals(entry.optString("key"))) continue;
            terms = entry.optString("value");
            list.remove(i);
        }
        return terms;
    }

    /**
     * The same connection, which turns {@link #TERMS} into operators in the words Reddit is sent and {@link #TYPE} into
     * its own filter, and hides both from its reply again. Everything above it sees the words as typed, so archived matches and later taps stay right.
     */
    private static Chain withTerms(Chain chain) {
        return (Chain) java.lang.reflect.Proxy.newProxyInstance(Chain.class.getClassLoader(), new Class<?>[]{Chain.class},
                (proxy, method, args) -> {
                    if ("proceed".equals(method.getName()) && args != null && args.length == 1
                            && args[0] instanceof Request) return proceed(chain, (Request) args[0]);
                    try {
                        return method.invoke(chain, args);
                    } catch (java.lang.reflect.InvocationTargetException failed) {
                        throw failed.getCause();
                    }
                });
    }

    private static Response proceed(Chain chain, Request request) throws IOException {
        if (!"DynamicSearch".equals(SignedOutInterceptor.operation(request))) return chain.proceed(request);
        Object[] read = RecoveryInterceptor.readPayload(request, "DynamicSearch");
        JSONObject payload = (JSONObject) read[1];
        String terms = take(payload, TERMS), kind = take(payload, TYPE);
        if (terms == null && kind == null) return chain.proceed((Request) read[0]);
        try {
            JSONObject vars = payload.getJSONObject("variables");
            String typed = vars.optString("query"), full = terms == null ? typed : withTerms(terms, typed);
            vars.put("query", full);
            String before = kind == null ? null : ask(payload, kind);
            Response response = chain.proceed(RecoveryInterceptor.jsonRequest(request, payload.toString()));
            JSONObject reply = RecoveryInterceptor.readJson(response);
            if (reply == null) return response;
            if (terms != null) replace(reply, full, typed);
            if (kind != null) unask(reply, kind, before);
            return RecoveryInterceptor.withBody(response, reply.toString());
        } catch (JSONException unreadable) {
            throw new IOException("Search request unreadable", unreadable);
        }
    }

    /** Replaces every text that is exactly {@code from}, such as the query in Reddit's tabs and sort choices. */
    static void replace(Object value, String from, String to) throws JSONException {
        if (value instanceof JSONObject) {
            JSONObject object = (JSONObject) value;
            List<String> keys = new ArrayList<>();
            object.keys().forEachRemaining(keys::add);
            for (String key : keys) {
                Object item = object.opt(key);
                if (from.equals(item)) object.put(key, to);
                else replace(item, from, to);
            }
        } else if (value instanceof JSONArray) {
            JSONArray array = (JSONArray) value;
            for (int i = 0; i < array.length(); i++) {
                Object item = array.opt(i);
                if (from.equals(item)) array.put(i, to);
                else replace(item, from, to);
            }
        }
    }

    private static String option(JSONObject payload, String key) {
        JSONObject vars = payload.optJSONObject("variables");
        JSONArray options = vars == null ? null : vars.optJSONArray("options");
        for (int i = 0; options != null && i < options.length(); i++) {
            JSONObject entry = options.optJSONObject(i);
            if (entry != null && key.equalsIgnoreCase(entry.optString("key")) && !entry.isNull("value"))
                return entry.optString("value").trim();
        }
        return "";
    }

    private static boolean scoped(JSONObject payload, String key) {
        JSONObject vars = payload.optJSONObject("variables");
        JSONArray list = vars == null ? null : vars.optJSONArray("filters");
        for (int i = 0; list != null && i < list.length(); i++) {
            JSONObject entry = list.optJSONObject(i);
            if (entry != null && key.equalsIgnoreCase(entry.optString("key")) && !entry.isNull("value")) return true;
        }
        return false;
    }

    // ---- The reply ----------------------------------------------------------------------------------

    /** The result page of a reply, or null for errors and layouts without results, such as answers. */
    private static JSONObject layout(JSONObject reply) {
        JSONObject layout = reply == null || reply.has("errors") ? null : NativeSearchReplay.componentsOf(reply);
        JSONObject main = layout == null ? null : layout.optJSONObject("main");
        return main == null || main.optJSONArray("edges") == null ? null : layout;
    }

    private static JSONArray children(JSONObject edge) {
        JSONObject node = edge == null ? null : edge.optJSONObject("node");
        String type = node == null ? "" : node.optString("__typename");
        return "SearchListComponent".equals(type) || "SearchGridComponent".equals(type) ? node.optJSONArray("children") : null;
    }

    private static List<JSONObject> rows(JSONObject layout) {
        List<JSONObject> out = new ArrayList<>();
        JSONArray edges = layout.optJSONObject("main").optJSONArray("edges");
        for (int i = 0; i < edges.length(); i++) {
            JSONArray children = children(edges.optJSONObject(i));
            for (int k = 0; children != null && k < children.length(); k++) out.add(children.optJSONObject(k));
        }
        return out;
    }

    /** The post or comment a result row shows, or null for a community, person or ad. */
    private static JSONObject content(JSONObject child) {
        if (child == null) return null;
        JSONObject comment = child.optJSONObject("comment");
        return comment != null ? comment : child.optJSONObject("post");
    }

    private static FeedFilter.Row facts(JSONObject content) {
        JSONObject post = content.optJSONObject("postInfo");
        FeedFilter.Row row = FeedFilter.fromNode(content, ActivityMatching.community(content));
        Boolean adult = row.nsfw != null || post == null || !post.has("isNsfw") ? row.nsfw
                : Boolean.valueOf(post.optBoolean("isNsfw"));
        return new FeedFilter.Row(row.community, row.author, row.site, adult, row.spoiler,
                content.optBoolean("isScoreHidden") ? -1 : row.score, row.comments, row.self);
    }

    private static String flair(JSONObject content) {
        JSONObject post = content.optJSONObject("postInfo");
        JSONObject flair = (post == null ? content : post).optJSONObject("flair");
        return flair == null || flair.isNull("text") ? "" : flair.optString("text").trim();
    }

    private static void see(PersonalFilters.Choices names, JSONObject child) {
        JSONObject content = content(child);
        if (content == null) return;
        FeedFilter.Row row = facts(content);
        names.add(row.community, row.author);
        JSONObject post = content.optJSONObject("postInfo");
        JSONObject community = (post == null ? content : post).optJSONObject("subreddit");
        if (community != null) AuthorIcons.wantCommunity(community.optString("id"), row.community);
        String flair = flair(content);
        if (!flair.isEmpty() && names.flairs.size() < 60) names.flairs.add(flair);
    }

    /** What Reddit leaves unsaid never hides a row, as on the profile tabs. */
    static boolean matches(PersonalFilters.Selection chosen, JSONObject content) {
        FeedFilter.Row row = facts(content);
        if (!chosen.communities.isEmpty() && !row.community.isEmpty() && !NamePart.covers(chosen.communities, row.community)) return false;
        if (!chosen.authors.isEmpty() && !row.author.isEmpty() && !NamePart.covers(chosen.authors, row.author)) return false;
        String nsfw = chosen.one(PersonalFilters.NSFW_AXIS);
        if (!nsfw.isEmpty() && row.nsfw != null && row.nsfw != "only".equals(nsfw)) return false;
        String score = chosen.one(PersonalFilters.SCORE_AXIS);
        if (!score.isEmpty() && row.score >= 0 && row.score < Long.parseLong(score)) return false;
        String flair = chosen.one(PersonalFilters.FLAIR_AXIS);
        if (!flair.isEmpty() && !flair.equalsIgnoreCase(flair(content))) return false;
        return chosen.type.isEmpty() || content.has("postInfo") || chosen.type.equals(type(content));
    }

    /** The post's type, named as the Post type choices are. A crosspost has the type of what it shows. */
    static String type(JSONObject post) {
        JSONObject root = post.optJSONObject("crosspostRoot");
        if (root != null && root.optJSONObject("post") != null) post = root.optJSONObject("post");
        JSONObject gallery = post.optJSONObject("gallery");
        JSONArray items = gallery == null ? null : gallery.optJSONArray("items");
        if (items != null && items.length() > 0) return "GALLERY";
        if (post.optBoolean("isSelfPost")) return "TEXT";
        JSONObject media = post.optJSONObject("media");
        String hint = media == null || media.isNull("typeHint") ? "" : media.optString("typeHint");
        JSONObject stream = media == null ? null : media.optJSONObject("streaming");
        switch (hint) {
            case "GIFVIDEO": return "GIF";
            case "EMBED": return "EMBED";
            case "IMAGE": return media.optJSONObject("animated") != null ? "GIF" : "IMAGE";
            case "VIDEO": case "RPAN": return stream != null && stream.optBoolean("isGif") ? "GIF" : "VIDEO";
            default: return stream != null ? "VIDEO" : "LINK";
        }
    }

    /** Drops rows that do not match or were shown already, and lists left without any. */
    private static void keep(JSONObject main, PersonalFilters.Selection chosen, PersonalFilters.Choices names,
                             Set<String> shown) throws JSONException {
        JSONArray edges = main.getJSONArray("edges"), kept = new JSONArray();
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONArray children = children(edge);
            if (children == null) {
                // Other searches to try leave the filters behind, and would sit among the few rows that match.
                if (!suggestions(edge)) kept.put(edge);
                continue;
            }
            JSONArray rows = new JSONArray();
            for (int k = 0; k < children.length(); k++) {
                JSONObject child = children.optJSONObject(k), content = content(child);
                if (content == null) {
                    rows.put(child);
                    continue;
                }
                see(names, child);
                if (matches(chosen, content) && shown.add(content.optString("id"))) rows.put(child);
            }
            if (rows.length() == 0) continue;
            edge.getJSONObject("node").put("children", rows);
            kept.put(edge);
        }
        main.put("edges", kept);
    }

    private static boolean suggestions(JSONObject edge) {
        JSONObject node = edge == null ? null : edge.optJSONObject("node");
        JSONArray items = node == null ? null : node.optJSONArray("children");
        JSONObject first = items == null ? null : items.optJSONObject(0);
        return first != null && "SearchQuerySuggestion".equals(first.optString("__typename"));
    }

    /** Adds a later page's rows to the last list of the same kind, as one list. */
    private static void append(JSONObject main, JSONObject later) throws JSONException {
        JSONArray edges = main.getJSONArray("edges"), added = later.getJSONArray("edges");
        for (int i = 0; i < added.length(); i++) {
            JSONObject edge = added.optJSONObject(i);
            JSONArray rows = children(edge), onto = null;
            if (rows == null) continue;
            String type = edge.getJSONObject("node").optString("__typename");
            for (int k = edges.length() - 1; k >= 0 && onto == null; k--) {
                JSONArray there = children(edges.optJSONObject(k));
                if (there != null && type.equals(edges.getJSONObject(k).getJSONObject("node").optString("__typename"))) onto = there;
            }
            if (onto == null) edges.put(edge);
            else for (int k = 0; k < rows.length(); k++) onto.put(rows.get(k));
        }
    }

    private static String next(JSONObject main, String asked) {
        JSONObject info = main.optJSONObject("pageInfo");
        String next = info == null || !info.optBoolean("hasNextPage") || info.isNull("endCursor") ? null
                : info.optString("endCursor");
        return next == null || next.isEmpty() || next.equals(asked) ? null : next;
    }

    private static boolean hasMessage(JSONObject main) {
        return notices(main).length() < main.optJSONArray("edges").length();
    }

    /** The page's edges without Reddit's "no results" message. */
    private static JSONArray notices(JSONObject main) {
        JSONArray edges = main.optJSONArray("edges"), out = new JSONArray();
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i), node = edge == null ? null : edge.optJSONObject("node");
            if (node == null || !"SearchErrorMessage".equals(node.optString("__typename"))) out.put(edge);
        }
        return out;
    }

    /** The choices of one search, whichever tab, sort or filter it shows. */
    private static PersonalFilters.Choices names(JSONObject payload) {
        JSONObject vars = payload.optJSONObject("variables");
        String key = vars == null ? "" : vars.optString("query") + "\n" + vars.optJSONArray("filters");
        synchronized (SEEN) {
            PersonalFilters.Choices names = SEEN.get(key);
            if (names == null) SEEN.put(key, names = new PersonalFilters.Choices());
            return names;
        }
    }

    private static boolean decorate(JSONObject layout, JSONObject payload, PersonalFilters.Choices names,
                                    PersonalFilters.Selection chosen, String handle) throws JSONException {
        JSONObject top = layout.optJSONObject("top"), state = layout.optJSONObject("appliedState");
        JSONObject navigation = top == null ? null : top.optJSONObject("navigation");
        if (navigation == null || state == null) return false;
        String pane = state.optString("pane");
        PersonalFilters.Selection selection = (chosen == null ? PersonalFilters.none(pane) : chosen).on(pane);
        JSONArray ours;
        synchronized (names) {
            ours = filters.searchBar(navigation, selection, names, !scoped(payload, "subreddit_names"),
                    !scoped(payload, "author_names"), !NsfwPolicy.hidden());
        }
        if (ours.length() == 0) return false;
        JSONArray bar = top.optJSONArray("filterBar");
        if (bar == null) top.put("filterBar", bar = new JSONArray());
        for (int i = 0; i < ours.length(); i++) bar.put(ours.get(i));
        if (chosen != null) {
            // Reddit sends the applied filters along when its own Sort or Time changes.
            JSONArray applied = state.optJSONArray("filters");
            if (applied == null) state.put("filters", applied = new JSONArray());
            applied.put(new JSONObject().put("key", PersonalFilters.OPTION).put("value", handle));
        }
        return true;
    }
}
