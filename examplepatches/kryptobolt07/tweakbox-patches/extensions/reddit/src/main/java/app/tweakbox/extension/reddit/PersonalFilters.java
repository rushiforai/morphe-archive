package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ActivityFilters.str;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.UUID;

/** The filters of one search session. Only opaque handles, never list members, go in filter state. */
final class PersonalFilters {
    static final String OPTION = "tbx_list_filter";
    /** The dropdowns that take several names: Subreddit and Author. Their axis follows {@link #OPTION} in their id. */
    static final int COMMUNITY_AXIS = 2, AUTHOR_AXIS = 3;
    /** The dropdowns only {@link SearchFilters} has. */
    static final int NSFW_AXIS = 5, SCORE_AXIS = 6, FLAIR_AXIS = 7;
    private static final String[] TYPES = {"", "POST", "COMMENT", "TEXT", "IMAGE", "GIF", "VIDEO", "GALLERY", "EMBED", "LINK"};
    private static final String[] RANGES = {"", "day", "week", "month", "year"};
    private static final int MAX_CHOICES = 60;
    /** The picker searches locally, so it can list more communities than a plain dropdown shows. */
    private static final int MAX_COMMUNITIES = 300;
    private final Map<String, Selection> actions = new LinkedHashMap<String, Selection>(128, .75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Selection> entry) { return size() > 2048; }
    };

    static final class Selection {
        final String pane, type, range, source;
        final java.util.Set<String> communities, authors;
        /** The choice of each dropdown past {@link #source} that is not at its "all". */
        private final Map<Integer, String> more;
        final long since;

        Selection(String pane, String type, String range, java.util.Collection<String> communities,
                  java.util.Collection<String> authors) {
            this(pane, type, range, communities, authors, "", java.util.Collections.emptyMap());
        }

        private Selection(String pane, String type, String range, java.util.Collection<String> communities,
                          java.util.Collection<String> authors, String source, Map<Integer, String> more) {
            this.more = more;
            this.source = source;
            this.pane = pane;
            this.type = type;
            this.range = range;
            this.communities = names(communities);
            this.authors = names(authors);
            this.since = NativeSearch.minEpochSeconds(range);
        }

        private static java.util.Set<String> names(java.util.Collection<String> from) {
            TreeSet<String> out = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            out.addAll(from);
            return java.util.Collections.unmodifiableSet(out);
        }

        boolean wants(boolean comments) {
            return type.isEmpty() || comments == "COMMENT".equals(type);
        }

        boolean active() {
            return !(more.isEmpty() && source.isEmpty() && type.isEmpty() && range.isEmpty() && communities.isEmpty()
                    && authors.isEmpty());
        }

        boolean archiveOnly() { return "archive".equals(source); }

        boolean matchesSource(JSONObject metadata) {
            return source.isEmpty() || archiveOnly() == (metadata != null && metadata.optBoolean("tbx_archived"));
        }

        boolean matches(ListRecord row) {
            return (since == 0 || row.created >= since)
                    && (type.isEmpty() || type.equals(row.type) || "POST".equals(type) && !"COMMENT".equals(row.type))
                    && (communities.isEmpty() || NamePart.covers(communities, row.community))
                    && (authors.isEmpty() || NamePart.covers(authors, row.author));
        }

        /** The choice of a dropdown past Source, or empty. */
        String one(int axis) { return more.getOrDefault(axis, ""); }

        /** The same choices on another tab, less a post type that tab does not offer. */
        Selection on(String tab) {
            if (pane.equals(tab)) return this;
            return new Selection(tab, searchType(tab, type) ? type : "", range, communities, authors, source, more);
        }

        Selection change(int axis, String value) {
            if (axis >= NSFW_AXIS) {
                Map<Integer, String> now = new java.util.HashMap<>(more);
                if (value.isEmpty()) now.remove(axis);
                else now.put(axis, value);
                return new Selection(pane, type, range, communities, authors, source, now);
            }
            if (axis == COMMUNITY_AXIS || axis == AUTHOR_AXIS) {
                return choose(axis, value.isEmpty() ? java.util.Collections.emptySet()
                        : java.util.Collections.singleton(value));
            }
            return new Selection(pane, axis == 0 ? value : type, axis == 1 ? value : range, communities, authors,
                    axis == 4 ? value : source, more);
        }

        Selection choose(int axis, java.util.Collection<String> names) {
            return new Selection(pane, type, range, axis == COMMUNITY_AXIS ? names : communities,
                    axis == AUTHOR_AXIS ? names : authors, source, more);
        }

        java.util.Set<String> chosen(int axis) { return axis == COMMUNITY_AXIS ? communities : authors; }
    }

    static final class Choices {
        final TreeSet<String> subs = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        final TreeSet<String> authors = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        final TreeSet<String> flairs = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

        void add(String sub, String author) {
            if (subs.size() < MAX_COMMUNITIES && sub != null && !sub.isEmpty()) subs.add(sub);
            if (authors.size() < MAX_CHOICES && author != null && !author.isEmpty() && !"[deleted]".equals(author))
                authors.add(author);
        }

        boolean includeSource;
        private int lookahead = 200;

        // Limit work beyond the actual page even when a long list has a single author or community.
        boolean stopAfterPage() { return full() || lookahead-- <= 0; }
        private boolean full() { return subs.size() >= MAX_COMMUNITIES && authors.size() >= MAX_CHOICES; }
    }

    static boolean strip(JSONObject payload) {
        JSONObject vars = payload == null ? null : payload.optJSONObject("variables");
        JSONArray filters = vars == null ? null : vars.optJSONArray("filters");
        boolean changed = false;
        for (int i = filters == null ? -1 : filters.length() - 1; i >= 0; i--) {
            JSONObject entry = filters.optJSONObject(i);
            if (entry != null && OPTION.equals(entry.optString("key"))) {
                filters.remove(i);
                changed = true;
            }
        }
        return changed;
    }

    /** The handle of the choice a request carries, or null. */
    static String handle(JSONArray filters) {
        String handle = null;
        for (int i = 0; filters != null && i < filters.length(); i++) {
            JSONObject option = filters.optJSONObject(i);
            if (option != null && OPTION.equals(option.optString("key"))) handle = option.optString("value");
        }
        return handle;
    }

    synchronized Selection find(String handle) { return handle == null ? null : actions.get(handle); }

    synchronized Selection read(String pane, JSONArray filters) {
        for (int i = 0; filters != null && i < filters.length(); i++) {
            JSONObject option = filters.optJSONObject(i);
            if (option == null || !OPTION.equals(option.optString("key"))) continue;
            Selection found = actions.get(option.optString("value"));
            if (found != null && pane.equals(found.pane)) return found;
        }
        return none(pane);
    }

    static Selection none(String pane) {
        return new Selection(pane, "", "", java.util.Collections.emptySet(), java.util.Collections.emptySet());
    }

    synchronized JSONArray bar(JSONObject navigation, Selection state, Choices names) throws JSONException {
        JSONArray items = new JSONArray();
        JSONObject template = template(navigation, state.pane);
        if (template == null) return items;
        Bar bar = new Bar(state, false);
        boolean saved = PersonalSearch.SAVED.equals(state.pane);
        dropdown(items, template, bar, 0, str("filter_post_type", "Post type"), state.type,
                types(type -> saved || !"POST".equals(type) && !"COMMENT".equals(type)));
        Map<String, String> dates = new LinkedHashMap<>();
        String[] dateLabels = {"Any time", "Past 24 hours", "Past week", "Past month", "Past year"};
        for (int i = 0; i < RANGES.length; i++)
            dates.put(RANGES[i], str("filter_date_" + (i == 0 ? "any" : RANGES[i]), dateLabels[i]));
        dropdown(items, template, bar, 1, str("filter_date", "Date"), state.range, dates);
        communities(items, template, bar, names);
        authors(items, template, bar, names);
        if (names.includeSource) {
            Map<String, String> sources = new LinkedHashMap<>();
            sources.put("", str("filter_source_all", "All sources"));
            sources.put("reddit", str("filter_reddit", "Reddit only"));
            sources.put("archive", str("filter_activity_archive", "Archived only"));
            dropdown(items, template, bar, 4, str("filter_source", "Source"), state.source, sources);
        }
        return items;
    }

    /**
     * The dropdowns of a search of Reddit's own, after Sort and Time: what the tab {@code state} is on can be narrowed
     * by. Empty on tabs of communities and people.
     */
    synchronized JSONArray searchBar(JSONObject navigation, Selection state, Choices names, boolean anyCommunity,
                                     boolean anyAuthor, boolean adult) throws JSONException {
        JSONArray items = new JSONArray();
        JSONObject template = template(navigation, state.pane);
        boolean posts = "posts".equals(state.pane), media = "media".equals(state.pane);
        if (template == null || !posts && !media && !"comments".equals(state.pane)) return items;
        Bar bar = new Bar(state, true);
        if (posts || media) dropdown(items, template, bar, 0, str("filter_post_type", "Post type"), state.type,
                types(type -> searchType(state.pane, type)));
        if (anyCommunity) communities(items, template, bar, names);
        if (anyAuthor) authors(items, template, bar, names);
        if (!anyCommunity && posts) {
            Map<String, String> flairs = new LinkedHashMap<>();
            flairs.put("", str("filter_all_flairs", "All flairs"));
            String on = state.one(FLAIR_AXIS);
            if (!on.isEmpty()) names.flairs.add(on);
            for (String flair : names.flairs) flairs.put(flair, flair);
            dropdown(items, template, bar, FLAIR_AXIS, str("filter_flair", "Post flair"), on, flairs);
        }
        Map<String, String> scores = new LinkedHashMap<>();
        for (int score : FeedFilter.SCORES) scores.put(score == 0 ? "" : Integer.toString(score), ProfileFilterRows.atLeast(score));
        if (!media) dropdown(items, template, bar, SCORE_AXIS, str("filter_upvotes", "Upvotes"), state.one(SCORE_AXIS), scores);
        if (adult) {
            Map<String, String> nsfw = new LinkedHashMap<>();
            nsfw.put("", str("filter_show", "Show"));
            nsfw.put("hide", str("filter_hide", "Hide"));
            nsfw.put("only", str("filter_nsfw_only", "Only NSFW"));
            dropdown(items, template, bar, NSFW_AXIS, str("filter_nsfw", "NSFW"), state.one(NSFW_AXIS), nsfw);
        }
        return items;
    }

    /** Pure: whether a tab of Reddit's search offers this post type. "All" always is one. */
    static boolean searchType(String pane, String type) {
        if (type.isEmpty()) return true;
        if ("POST".equals(type) || "COMMENT".equals(type)) return false;
        boolean visual = !"TEXT".equals(type) && !"LINK".equals(type) && !"EMBED".equals(type);
        return "posts".equals(pane) || "media".equals(pane) && visual;
    }

    private static JSONObject template(JSONObject navigation, String pane) {
        JSONArray behaviors = navigation.optJSONArray("behaviors");
        for (int i = 0; behaviors != null && i < behaviors.length(); i++) {
            JSONObject item = behaviors.optJSONObject(i);
            if (item != null && pane.equals(item.optString("pane"))) return item;
        }
        return null;
    }

    private static Map<String, String> types(java.util.function.Predicate<String> offered) {
        String[] labels = {"All types", "Posts", "Comments", "Text", "Image", "GIF", "Video", "Gallery", "Embedded media", "Link"};
        Map<String, String> types = new LinkedHashMap<>();
        for (int i = 0; i < TYPES.length; i++) {
            if (!offered.test(TYPES[i])) continue;
            String key = TYPES[i].isEmpty() ? "all" : TYPES[i].toLowerCase(java.util.Locale.ROOT);
            types.put(TYPES[i], str("filter_type_" + key, labels[i]));
        }
        return types;
    }

    private void communities(JSONArray items, JSONObject template, Bar bar, Choices names) throws JSONException {
        Map<String, String> communities = new LinkedHashMap<>();
        communities.put("", str("filter_everywhere", "All subreddits"));
        keep(bar.shown.communities, names.subs, communities);
        for (String sub : names.subs) communities.put(sub, ArchiveModel.prefixed(sub));
        dropdown(items, template, bar, COMMUNITY_AXIS, str("filter_community", "Subreddit"), "", communities);
    }

    private void authors(JSONArray items, JSONObject template, Bar bar, Choices names) throws JSONException {
        Map<String, String> authors = new LinkedHashMap<>();
        authors.put("", str("filter_authors", "All authors"));
        keep(bar.shown.authors, names.authors, authors);
        for (String author : names.authors) authors.put(author, author.startsWith("u/") ? author : "u/" + author);
        dropdown(items, template, bar, AUTHOR_AXIS, str("filter_author", "Author"), "", authors);
    }

    /** Keeps what is chosen on offer, so a dropdown that found nothing can still be cleared. */
    private static void keep(java.util.Set<String> chosen, TreeSet<String> names, Map<String, String> options) {
        for (String choice : chosen) {
            if (NamePart.is(choice)) options.put(choice, NamePart.label(choice));
            else names.add(choice);
        }
    }

    /** Names each row of dropdowns, so one that comes back into view still changes its own search. */
    private static final java.util.concurrent.atomic.AtomicLong BAR_IDS = new java.util.concurrent.atomic.AtomicLong();
    private static final Map<String, Bar> BARS = java.util.Collections.synchronizedMap(
            new LinkedHashMap<String, Bar>(32, .75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Bar> entry) { return size() > 32; }
            });

    /** One row of dropdowns as sent to Reddit: the choices it shows and the handle of each dropdown's "all". */
    final class Bar {
        private final Selection shown;
        /** Names can be typed as well: the search is not limited to those seen so far. */
        final boolean open;
        private final String id = Long.toString(BAR_IDS.incrementAndGet(), 36);
        private final Map<Integer, String> allHandles = new java.util.HashMap<>();

        private Bar(Selection shown, boolean open) {
            this.shown = shown;
            this.open = open;
            BARS.put(id, this);
        }

        java.util.Set<String> chosen(int axis) { return shown.chosen(axis); }

        /**
         * Makes the dropdown's first choice stand for these names. Reddit then applies them by its normal path when
         * that choice is sent.
         */
        boolean prepare(int axis, java.util.Collection<String> names) {
            synchronized (PersonalFilters.this) {
                String handle = allHandles.get(axis);
                if (handle == null) return false;
                actions.put(handle, shown.choose(axis, names));
                return true;
            }
        }
    }

    /** The row a dropdown's choice belongs to, or null when it is long gone. */
    static Bar barOf(String behavior) {
        String[] parts = behavior.split("_");
        return parts.length < 2 ? null : BARS.get(parts[parts.length - 2]);
    }

    private static String button(Selection state, int axis, String title) {
        java.util.List<String> names = new java.util.ArrayList<>(state.chosen(axis));
        if (names.isEmpty()) return title;
        boolean community = axis == COMMUNITY_AXIS;
        if (names.size() == 1 && NamePart.is(names.get(0))) return NamePart.label(names.get(0));
        if (names.size() == 1) return (community ? "r/" : "u/") + names.get(0);
        return community ? NamePart.count(names, "filter_n_communities", "%d subreddits")
                : NamePart.count(names, "filter_n_authors", "%d authors");
    }

    private void dropdown(JSONArray items, JSONObject template, Bar bar, int axis, String title,
                          String selected, Map<String, String> values) throws JSONException {
        if (values.size() < 2) return;
        Selection state = bar.shown;
        String id = OPTION + axis + "_" + bar.id;
        boolean many = axis == COMMUNITY_AXIS || axis == AUTHOR_AXIS;
        JSONArray options = new JSONArray(), behaviors = new JSONArray();
        for (Map.Entry<String, String> entry : values.entrySet()) {
            String value = entry.getKey();
            String handle = UUID.randomUUID().toString();
            actions.put(handle, state.change(axis, value));
            if (many && value.isEmpty()) bar.allHandles.put(axis, handle);
            options.put(new JSONObject().put("text", entry.getValue()).put("secondaryText", JSONObject.NULL)
                    .put("isSelected", !many ? selected.equalsIgnoreCase(value)
                            : value.isEmpty() ? state.chosen(axis).isEmpty() : state.chosen(axis).contains(value)));
            JSONArray params = new JSONArray().put(new JSONObject().put("key", OPTION).put("value", handle));
            behaviors.put(new JSONObject().put("__typename", "SearchFilterBehavior")
                    .put("id", id + "_" + behaviors.length()).put("pane", state.pane)
                    .put("query", JSONObject.NULL).put("filters", params).put("options", new JSONArray())
                    .put("isAppliedFiltersRemoved", false).put("isAppliedOptionsRemoved", true)
                    .put("navigationType", "REPLACE").put("telemetry", template.opt("telemetry")));
        }
        items.put(new JSONObject().put("__typename", "SearchDropdown")
                .put("presentation", new JSONObject().put("__typename", "SearchFilterOptionListPresentation")
                        .put("id", id).put("title", title).put("buttonText", many ? button(state, axis, title)
                                : selected.isEmpty() ? title : values.getOrDefault(selected, title))
                        .put("options", options)).put("behaviors", behaviors));
    }
}
