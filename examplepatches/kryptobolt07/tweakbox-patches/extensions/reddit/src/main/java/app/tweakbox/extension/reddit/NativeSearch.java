package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads a scoped profile or community DynamicSearch reply: scope, pane, term, sort and range. {@link SearchStreams}
 * pages the results. Never owns the route or sends the typed query anywhere but Reddit.
 */
final class NativeSearch {
    private static final Pattern PATH = Pattern.compile("^/?(user|u|r)/([a-zA-Z0-9_-]{2,30})/?$", Pattern.CASE_INSENSITIVE);
    final String name, term, sort, range;
    final boolean community, comments, media;
    private final boolean allowNsfw;
    private final JSONArray edges;

    private NativeSearch(Matcher scope, boolean comments, boolean media, String term, String sort, String range,
                         JSONArray edges, JSONObject telemetry)
            throws JSONException {
        name = scope.group(2);
        community = "r".equalsIgnoreCase(scope.group(1));
        this.comments = comments;
        this.media = media;
        this.term = term;
        this.sort = sort;
        this.range = range;
        this.edges = edges;
        JSONObject search = telemetry.getJSONObject("trackingContext").getJSONObject("search");
        String safeSearch = search.isNull("safeSearch") ? "" : search.optString("safeSearch", "");
        allowNsfw = search.optBoolean("isNsfw", false) || "OFF".equalsIgnoreCase(safeSearch);
    }

    static NativeSearch parse(JSONObject reply) {
        if (reply == null || reply.has("errors")) return null;
        try {
            JSONObject layout = reply.getJSONObject("data").getJSONObject("search")
                    .getJSONObject("dynamic").getJSONObject("components");
            if (!"SearchResultsMainLayout".equals(layout.optString("__typename"))) return null;
            JSONObject state = layout.getJSONObject("appliedState");
            String pane = state.getString("pane");
            boolean comments = "comments".equalsIgnoreCase(pane);
            boolean media = "media".equalsIgnoreCase(pane);
            if (!comments && !media && !"posts".equalsIgnoreCase(pane)) return null;
            JSONObject telemetry = layout.getJSONObject("telemetry");
            JSONObject context = telemetry.getJSONObject("trackingContext").getJSONObject("search");
            Matcher scope = PATH.matcher(context.getJSONObject("scope").getString("path"));
            if (!scope.matches()) return null;
            String rawQuery = state.isNull("query") ? "" : state.optString("query", "");
            String term = rawQuery.trim().toLowerCase(Locale.ROOT);
            if (term.length() > 200 || term.contains(":") || term.contains("\"")) return null;
            String sort = optionValue(context, state, "sort", "sort");
            String range = optionValue(context, state, "range", "t", "time", "range");
            if (!validSort(sort) || !validRange(range)) return null;
            JSONArray edges = layout.getJSONObject("main").getJSONArray("edges");
            return new NativeSearch(scope, comments, media, term, sort, range, edges, telemetry);
        } catch (JSONException unknownLayout) {
            return null;
        }
    }

    private static String optionValue(JSONObject context, JSONObject state, String contextKey, String... optionKeys) {
        if (!context.isNull(contextKey)) {
            String value = context.optString(contextKey, "").trim().toLowerCase(Locale.ROOT);
            if (!value.isEmpty()) return value;
        }
        JSONArray options = state.optJSONArray("options");
        if (options != null) {
            for (int i = 0; i < options.length(); i++) {
                JSONObject opt = options.optJSONObject(i);
                if (opt == null) continue;
                String key = opt.optString("key", "");
                for (String candidate : optionKeys) {
                    if (candidate.equalsIgnoreCase(key) && !opt.isNull("value")) {
                        String value = opt.optString("value", "").trim().toLowerCase(Locale.ROOT);
                        if (!value.isEmpty()) return value;
                    }
                }
            }
        }
        return "";
    }

    private static boolean validSort(String value) {
        return value.isEmpty() || "relevance".equals(value) || "best".equals(value) || "new".equals(value)
                || "top".equals(value) || "hot".equals(value) || "comments".equals(value);
    }

    private static boolean validRange(String value) {
        return value.isEmpty() || "all".equals(value) || "all_time".equals(value) || "hour".equals(value)
                || "day".equals(value) || "week".equals(value) || "month".equals(value) || "year".equals(value);
    }

    static long minEpochSeconds(String range) {
        long now = System.currentTimeMillis() / 1000L;
        switch (range) {
            case "hour": return now - 3600L;
            case "day": return now - 86400L;
            case "week": return now - 7L * 86400L;
            case "month": return now - 30L * 86400L;
            case "year": return now - 365L * 86400L;
            default: return 0L;
        }
    }

    /** Whether this search, and this account's settings, allow NSFW results. */
    boolean nsfwAllowed() {
        return allowNsfw && !NsfwPolicy.hidden();
    }

    boolean enabled() {
        return community ? CommunityPages.enabled() : ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES);
    }

    /** Whether Reddit's own reply has any result rows. */
    boolean hasResults() {
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            if (node == null) continue;
            String type = node.optString("__typename");
            if ("SearchListComponent".equals(type) || "SearchGridComponent".equals(type)) {
                JSONArray children = node.optJSONArray("children");
                if (children != null && children.length() > 0) return true;
            }
        }
        return false;
    }
}
