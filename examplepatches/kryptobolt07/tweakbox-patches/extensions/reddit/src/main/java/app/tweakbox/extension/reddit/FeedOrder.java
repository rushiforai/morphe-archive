package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Immutable presentation of an archive cursor. Reddit sends layout separately from sort. */
final class FeedOrder {
    static final FeedOrder DEFAULT = new FeedOrder(new JSONObject());
    final boolean compact;
    final String sort;
    final long since;

    FeedOrder(JSONObject vars) {
        JSONObject context = vars.optJSONObject("feedContextInput");
        String layout = context == null ? "" : context.optString("layout");
        compact = "CLASSIC".equalsIgnoreCase(layout) || "COMPACT".equalsIgnoreCase(layout);
        sort = vars.optString("sort", "NEW").toUpperCase(Locale.ROOT);
        since = ("TOP".equals(sort) || "CONTROVERSIAL".equals(sort))
                ? NativeSearch.minEpochSeconds(vars.optString(vars.has("range") ? "range" : "time").toLowerCase(Locale.ROOT)) : 0;
    }

    boolean ranked() {
        return !"NEW".equals(sort) && !sort.isEmpty();
    }

    void order(List<JSONObject> rows, boolean ascending) {
        if (since > 0) rows.removeIf(row -> row.optLong("created_utc") < since);
        Comparator<JSONObject> byTime = Comparator.comparingLong(row -> row.optLong("created_utc"));
        if (!ascending) byTime = byTime.reversed();
        if (!ascending && ranked()) byTime = Comparator.comparingDouble(this::rank).reversed().thenComparing(byTime);
        rows.sort(byTime.thenComparing(row -> row.optString("id")));
    }

    /** Reddit's rows carry what this sort ranks by, so archived rows can be placed between them. */
    private boolean comparable() { return "TOP".equals(sort) || "HOT".equals(sort); }

    /**
     * Where one of Reddit's rows stands among archived ones. Its own order wins: a row whose votes are unknown stays
     * with the row before it, and a sort we cannot measure puts every archived row after Reddit's.
     */
    double nativeRank(JSONObject node, boolean comments, double before) {
        if (!comparable() || node == null || pinned(node) || ActivityRows.isSortEdge(node)) return Double.POSITIVE_INFINITY;
        FeedFilter.Row facts = FeedFilter.fromNode(node, "");
        if (facts == null || facts.score < 0) return before;
        try {
            return Math.min(before, rank(new JSONObject().put("score", facts.score)
                    .put("created_utc", ActivityRows.edgeTime(node, comments))));
        } catch (org.json.JSONException impossible) {
            return before;
        }
    }

    /** The lowest rank on a page of Reddit's: archived rows below it belong to a later page. */
    double lowest(JSONArray edges, boolean comments) {
        double rank = Double.POSITIVE_INFINITY;
        for (int i = 0; edges != null && i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            rank = nativeRank(edge == null ? null : edge.optJSONObject("node"), comments, rank);
        }
        return rank;
    }

    // The archive exposes creation order, score and (sometimes) vote ratio. Rank a bounded window,
    // never assume access to Reddit's personal recommendations or live vote velocity.
    double rank(JSONObject row) {
        final double score = row.optDouble("score", 0);
        final double comments = Math.max(0, row.optDouble("num_comments", 0));
        final double recency = row.optLong("created_utc") / 45000.0;
        switch (sort) {
            case "TOP": return score;
            case "CONTROVERSIAL":
                final double ratio = Math.max(0, Math.min(1, row.optDouble("upvote_ratio", .5)));
                return (1 - Math.abs(2 * ratio - 1)) * Math.log1p(comments + Math.abs(score));
            case "RISING": return Math.log1p(comments) + recency * 2;
            case "HOT": return Math.signum(score) * Math.log10(Math.max(1, Math.abs(score))) + recency;
            default: return score + Math.log1p(comments);
        }
    }

    static boolean pinned(JSONObject node) {
        JSONArray cells = node == null ? null : node.optJSONArray("cells");
        for (int i = 0; cells != null && i < cells.length(); i++) {
            JSONObject cell = cells.optJSONObject(i);
            if (cell == null) continue;
            if (cell.optString("__typename").startsWith("Pinned")) return true;
            JSONArray flags = cell.optJSONArray("statusIndicators");
            for (int j = 0; flags != null && j < flags.length(); j++) {
                if ("PINNED".equals(flags.optString(j))) return true;
            }
        }
        return false;
    }
}
