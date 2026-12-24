package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/**
 * The filters every profile tab shares beyond date and post type: communities, authors and link sites (several at
 * once), NSFW, spoilers and minimum scores. Values Reddit did not send never hide a row, except the community: it is
 * looked up first ({@link CommentCommunities}), and every row under a community filter must be from one that was chosen.
 */
final class FeedFilter {
    enum Nsfw { SHOW, HIDE, ONLY }
    enum Vote { ANY, UP, DOWN, NONE }

    /** The signed-in account's vote on a saved row, as Reddit's reply names it: UP, DOWN or NONE. */
    static final String VOTE = "tbx_vote";

    static final int[] SCORES = {0, 10, 100, 1_000, 10_000};
    static final int[] COUNTS = {0, 10, 100, 1_000};

    final Set<String> communities = synced(), authors = synced(), sites = synced();
    volatile Nsfw nsfw = Nsfw.SHOW;
    volatile Vote vote = Vote.ANY;
    volatile boolean hideSpoilers;
    volatile int minScore, minComments;
    /** Names the list holds, offered by the pickers. */
    final Set<String> seenCommunities = synced(), seenAuthors = synced(), seenSites = synced();

    private static Set<String> synced() {
        return Collections.synchronizedSet(new TreeSet<>(String.CASE_INSENSITIVE_ORDER));
    }

    /** What one row offers to the filters. Null fields and negative numbers are unknown. */
    static final class Row {
        final String community, author, site;
        final Boolean nsfw, spoiler;
        final long score, comments;
        /** A text post: known to link nowhere. */
        final boolean self;
        /** UP, DOWN, NONE, or empty when Reddit did not send it. */
        String vote = "";

        Row(String community, String author, String site, Boolean nsfw, Boolean spoiler, long score, long comments) {
            this(community, author, site, nsfw, spoiler, score, comments, false);
        }

        Row(String community, String author, String site, Boolean nsfw, Boolean spoiler, long score, long comments,
            boolean self) {
            this.self = self;
            this.community = clean(community, true);
            this.author = clean(author, false);
            this.site = site(site);
            this.nsfw = nsfw;
            this.spoiler = spoiler;
            this.score = score;
            this.comments = comments;
        }
    }

    /** Count of the rows under More filters that are set, for the row's subtitle. */
    int moreCount() { return moreCount(true); }

    int moreCount(boolean posts) {
        int count = 0;
        if (!authors.isEmpty()) count++;
        if (nsfw != Nsfw.SHOW) count++;
        if (vote != Vote.ANY) count++;
        if (hideSpoilers) count++;
        if (minScore > 0) count++;
        if (posts) {
            if (minComments > 0) count++;
            if (!sites.isEmpty()) count++;
        }
        return count;
    }

    boolean isDefault() { return isDefault(true); }

    boolean isDefault(boolean posts) { return communities.isEmpty() && moreCount(posts) == 0; }

    String signature() {
        return java.util.Arrays.asList(sorted(communities), sorted(authors), sorted(sites), nsfw, vote, hideSpoilers,
                minScore, minComments).toString();
    }

    void reset() {
        communities.clear();
        authors.clear();
        sites.clear();
        nsfw = Nsfw.SHOW;
        vote = Vote.ANY;
        hideSpoilers = false;
        minScore = 0;
        minComments = 0;
    }

    /** Remembers what a row offers to the pickers, whether or not it matches. */
    void see(Row row) {
        if (row == null) return;
        if (!row.community.isEmpty() && seenCommunities.size() < 500) seenCommunities.add(row.community);
        if (!row.author.isEmpty() && seenAuthors.size() < 500) seenAuthors.add(row.author);
        if (!row.site.isEmpty() && seenSites.size() < 200) seenSites.add(row.site);
    }

    boolean matches(Row row, boolean comments) {
        if (row == null) return true;
        if (!communities.isEmpty() && !NamePart.covers(communities, row.community)) return false;
        if (!authors.isEmpty() && !row.author.isEmpty() && !NamePart.covers(authors, row.author)) return false;
        if (row.nsfw != null && (nsfw == Nsfw.HIDE && row.nsfw || nsfw == Nsfw.ONLY && !row.nsfw)) return false;
        if (vote != Vote.ANY && !row.vote.isEmpty() && !vote.name().equals(row.vote)) return false;
        if (hideSpoilers && Boolean.TRUE.equals(row.spoiler)) return false;
        if (minScore > 0 && row.score >= 0 && row.score < minScore) return false;
        if (comments) return true;
        if (minComments > 0 && row.comments >= 0 && row.comments < minComments) return false;
        if (sites.isEmpty()) return true;
        return row.site.isEmpty() ? !row.self : NamePart.covers(sites, row.site);
    }

    static List<String> sorted(Set<String> names) {
        synchronized (names) { return new ArrayList<>(names); }
    }

    // ---- Reading rows ----------------------------------------------------------------------------

    /** A row from Reddit's archive-style or projected metadata ({@code subreddit}, {@code score}, ...). */
    static Row fromRecord(JSONObject row) {
        if (row == null) return null;
        String url = row.optString("url", "");
        String domain = row.optString("domain", "");
        boolean self = row.optBoolean("is_self", domain.startsWith("self."));
        AuthorIcons.wantCommunity(row.optString("subreddit_id", ""), row.optString("subreddit", ""));
        Row facts = new Row(row.optString("subreddit", ""), row.optString("author", ""),
                self ? "" : domain.isEmpty() ? host(url) : domain,
                row.has("over_18") ? row.optBoolean("over_18") : null,
                row.has("spoiler") ? row.optBoolean("spoiler") : null,
                row.has("score") && !row.optBoolean("tbx_score_hidden") ? row.optLong("score", -1) : -1,
                row.has("num_comments") ? row.optLong("num_comments", -1) : -1, self);
        facts.vote = row.optString(VOTE, "");
        return facts;
    }

    /** A row from one of Reddit's GraphQL post or comment nodes, including feed cells. */
    static Row fromNode(JSONObject node, String community) {
        if (node == null) return null;
        Boolean nsfw = bool(node, "isNsfw"), spoiler = bool(node, "isSpoiler");
        long score = number(node, "score"), comments = number(node, "commentCount");
        String author = name(node.optJSONObject("authorInfo"));
        String site = "";
        JSONObject content = node.optJSONObject("content");
        String url = node.optString("url", content == null ? "" : content.optString("url", ""));
        boolean self = node.optBoolean("isSelfPost", false);
        if (!self) site = node.optString("domain", host(url));
        JSONArray cells = node.optJSONArray("cells");
        for (int i = 0; cells != null && i < cells.length(); i++) {
            JSONObject cell = cells.optJSONObject(i);
            if (cell == null) continue;
            if (nsfw == null) nsfw = bool(cell, "isNsfw");
            if (spoiler == null) spoiler = bool(cell, "isSpoiler");
            if (score < 0) score = number(cell, "score");
            if (comments < 0) comments = number(cell, "commentCount");
            if (author.isEmpty()) author = cell.optString("authorName", "");
            String type = cell.optString("__typename", "");
            if (site.isEmpty() && type.contains("Link")) {
                site = cell.optString("displayAddress", cell.optString("domain", host(cell.optString("url", ""))));
            }
        }
        return new Row(community, author, site, nsfw, spoiler, score, comments, self);
    }

    private static String name(JSONObject author) {
        if (author == null) return "";
        String name = author.optString("name", "");
        return name.isEmpty() ? author.optString("displayName", "") : name;
    }

    private static Boolean bool(JSONObject node, String key) {
        Object value = node.opt(key);
        return value instanceof Boolean ? (Boolean) value : null;
    }

    private static long number(JSONObject node, String key) {
        Object value = node.opt(key);
        if (value instanceof Number) return Math.max(-1, Math.round(((Number) value).doubleValue()));
        return -1;
    }

    static String host(String url) {
        if (url == null) return "";
        int start = url.indexOf("://");
        if (start < 0) return "";
        int end = url.length();
        for (char stop : new char[]{'/', '?', '#', ':'}) {
            int at = url.indexOf(stop, start + 3);
            if (at > 0 && at < end) end = at;
        }
        return url.substring(start + 3, end);
    }

    static String site(String raw) {
        String site = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
        if (site.startsWith("www.")) site = site.substring(4);
        if (site.startsWith("self.") || site.contains(" ")) return "";
        return site;
    }

    private static String clean(String value, boolean community) {
        String text = value == null ? "" : value.trim();
        if (community) text = text.replaceFirst("(?i)^r/", "");
        else text = text.replaceFirst("(?i)^u/", "");
        return "[deleted]".equals(text) ? "" : text;
    }
}
