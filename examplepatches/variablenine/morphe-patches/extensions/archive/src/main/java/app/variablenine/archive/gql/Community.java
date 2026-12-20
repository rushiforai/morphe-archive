package app.variablenine.archive.gql;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

import app.variablenine.archive.core.SortMenu;
import app.variablenine.archive.merge.Merger;
import app.variablenine.archive.shift.Thing;

/**
 * The list of posts of a community, newest first.
 *
 * <p>The app asks with the operation {@code SubredditFeedSdui} and gets the same pieces
 * of screen as for the Posts tab of a profile, in another envelope:</p>
 * <pre>
 * {"data":{"subredditV3":{"elements":{"dist":25,"pageInfo":{"endCursor":".."},
 *   "edges":[{"__typename":"FeedElementEdge","node":{"__typename":"CellGroup", ..}}]}}}}
 * </pre>
 * <p>The list does not say whether there is a next page: there is one wherever it names
 * a cursor. Its rows are read and written by {@link Posts}, the app reading both lists
 * with the same code.</p>
 *
 * <p>What is added here is what is gone: posts the archive has for the stretch of time
 * a page covers, which Reddit does not list, and of which Reddit says today that they
 * were removed or deleted. See {@link #unwanted}.</p>
 *
 * <p>Read with nothing but what is gone, for the entry "Removed" of the sort menu
 * ({@code core/SortMenu}), it is the same list without Reddit's own posts: Reddit is
 * asked for the first page all the same, so that a community this person may not read
 * stays closed, and from there on the list is the archive's.</p>
 */
public final class Community implements Feed {

    public static final String OPERATION = "SubredditFeedSdui";

    private static final String BEFORE = "{\"data\":{\"subredditV3\":{\"elements\":";
    private static final String AFTER = "}}}";

    private static final Posts POSTS = new Posts();

    private static final class CommunityPage extends Page {
        final ListPage list;

        CommunityPage(ListPage list) {
            super(list.entries, list.hasNext, list.next);
            this.list = list;
        }

        /** A page of which Reddit's own posts are left out, and with them the rest of Reddit's list. */
        CommunityPage(ListPage list, List<Merger.Live<String>> entries) {
            super(entries, false, null);
            this.list = list;
        }
    }

    /** Whether the list is read with nothing but what is gone: the entry "Removed" of the sort menu. */
    private final boolean goneOnly;

    public Community() {
        this(false);
    }

    public Community(boolean goneOnly) {
        this.goneOnly = goneOnly;
    }

    /**
     * Whether a request starts a list that is read with nothing but what is gone. Asked
     * of every first page of a community's list, whatever its order: that is how a
     * choice in the sort menu finds its list, and how another order ends it.
     */
    public static boolean goneOnly(JSONObject variables) {
        Object after = variables.opt("after");
        if (after != null && after != JSONObject.NULL) return false;
        Object name = variables.opt("subredditName");
        if (!(name instanceof String)) return false;
        // One visit to a community's list is told from the next, where the app says which it is.
        JSONObject context = variables.optJSONObject("feedContextInput");
        Object visit = context == null ? null : context.opt("navigationSessionId");
        String list = ((String) name).toLowerCase(Locale.ROOT) + (visit instanceof String ? "|" + visit : "");
        return SortMenu.firstPage(list, byNew(variables));
    }

    @Override
    public boolean archiveOnly() {
        return goneOnly;
    }

    @Override
    public boolean posts() {
        return true;
    }

    @Override
    public boolean community() {
        return true;
    }

    /** The name of the community, for a list sorted by time and not narrowed down. */
    @Override
    public String user(JSONObject variables) {
        if (!byNew(variables)) return null;
        Object name = variables.opt("subredditName");
        return name instanceof String ? (String) name : null;
    }

    /** Whether a list is sorted by time and not narrowed down. */
    private static boolean byNew(JSONObject variables) {
        // Hot, top, best and the others are orders only Reddit can make.
        if (!"NEW".equals(variables.opt("sort"))) return false;
        Object time = variables.opt("time");
        if (time != null && time != JSONObject.NULL) return false;
        // A list narrowed down, to one of a community's channels or to some flairs: the
        // archive knows neither by the ids the app asks with.
        JSONObject context = variables.optJSONObject("feedContextInput");
        Object filters = context == null ? null : context.opt("feedFilters");
        return filters == null || filters == JSONObject.NULL || empty(filters);
    }

    /** Whether a set of filters filters nothing: every one of them is absent, null or an empty list. */
    private static boolean empty(Object filters) {
        if (!(filters instanceof JSONObject)) return false;
        JSONObject set = (JSONObject) filters;
        for (java.util.Iterator<String> keys = set.keys(); keys.hasNext(); ) {
            Object value = set.opt(keys.next());
            if (value == null || value == JSONObject.NULL) continue;
            if (value instanceof JSONArray && ((JSONArray) value).length() == 0) continue;
            return false;
        }
        return true;
    }

    @Override
    public Boolean own(JSONObject variables) {
        return null;
    }

    @Override
    public Page read(String text) {
        JsonText.check(text);
        if (ListPage.failed(text)) return null;
        int[] feed = JsonText.find(text, "data", "subredditV3");
        // No community: banned, private, or not there. Nothing is put where Reddit shows none.
        if (feed == null || JsonText.isNull(text, feed)) return null;
        int[] elements = JsonText.member(text, feed, "elements");
        if (elements == null || JsonText.isNull(text, elements)) return null;
        ListPage list = ListPage.read(text, elements, new ListPage.Entries() {
            @Override
            public Merger.Live<String> read(String edge) {
                return Posts.entry(edge, new HashSet<String>());
            }
        }, true);
        if (list == null) return null;
        if (!goneOnly) return new CommunityPage(list);
        // Reddit has answered that there is such a community and that this person may read
        // it. Its posts are not what was asked for: what is no post stays.
        List<Merger.Live<String>> rest = new ArrayList<>();
        for (Merger.Live<String> entry : list.entries) {
            if (entry.id == null) rest.add(entry);
        }
        return new CommunityPage(list, rest);
    }

    @Override
    public Page none() {
        return new CommunityPage(ListPage.none());
    }

    @Override
    public String write(Page read, Merger.Result<String, Thing> result, Notes notes) throws Exception {
        CommunityPage page = (CommunityPage) read;
        StringBuilder edges = new StringBuilder(8192).append('[');
        for (Merger.Row<String, Thing> row : result.rows) {
            if (edges.length() > 1) edges.append(',');
            edges.append(row.archived == null ? row.live : Posts.edge(row.archived, notes, true));
        }
        edges.append(']');
        return page.list.write(edges, result.next, BEFORE, AFTER);
    }

    @Override
    public String lookupOperation() {
        return POSTS.lookupOperation();
    }

    @Override
    public String lookupId() {
        return POSTS.lookupId();
    }

    @Override
    public JSONObject lookupVariables(List<String> ids) throws Exception {
        return POSTS.lookupVariables(ids);
    }

    @Override
    public LookupAnswer readLookup(String text) throws Exception {
        return POSTS.readLookup(text);
    }

    @Override
    public boolean withheld(Thing thing, Notes notes) {
        return POSTS.withheld(thing, notes);
    }

    @Override
    public boolean answered(Thing thing, Notes notes) {
        return POSTS.answered(thing, notes);
    }

    @Override
    public Boolean mature(Thing thing, Notes notes) {
        return POSTS.mature(thing, notes);
    }

    @Override
    public boolean unwanted(Thing thing, Notes notes) {
        return !answered(thing, notes) || Fate.of(thing, notes).live;
    }
}
