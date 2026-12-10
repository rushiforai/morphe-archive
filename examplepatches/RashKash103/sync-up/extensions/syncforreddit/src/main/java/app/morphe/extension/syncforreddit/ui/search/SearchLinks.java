package app.morphe.extension.syncforreddit.ui.search;

import android.content.Context;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * An address pasted into the search panel is opened, not searched for.
 *
 * <p>Sync already had half of this: a query beginning {@code https://} was offered as an
 * <i>Open link</i> row. But the search button and the keyboard's search key still searched
 * Reddit for the address, and anything short of a whole address with its scheme was searched as
 * well, so {@code r/pics/comments/abc123} came out as <i>Open u/r/pics/comments/abc123</i>.
 *
 * <p>Whatever is recognised here is handed to {@code Ly7/b;->b}, which is exactly what a link
 * tapped in a post or a comment goes through. So a Reddit address opens in Sync, an Imgur one in
 * Sync's own viewer, an Instagram or X one through a mirror where one is set up, and anything
 * else wherever Sync would send it — with nothing decided here about any of them.
 *
 * <p><b>Turned off, every answer here is Sync's own</b>: only a query beginning {@code https://}
 * is offered as a row, the row says <i>Open link</i>, the button says <i>Search all</i>, and the
 * button and the keyboard search for what was typed.
 *
 * @noinspection unused
 */
public final class SearchLinks {
    /** What Sync's own <i>Open link</i> row is keyed by, written as {@code d7.d.e} writes it. */
    private static final String ROW = "open-url###";

    /** A whole address, scheme and all. */
    private static final Pattern WHOLE = Pattern.compile("(?i)^https?://\\S+$");

    /** The latter half of a Reddit address: a subreddit, a profile, or a post and its comments. */
    private static final Pattern REDDIT_PATH =
            Pattern.compile("(?i)^/?((?:r|u|user|comments)/[a-z0-9_-]{2,}(?:[/?#]\\S*)?)$");

    /** An address without its scheme: a host, a port maybe, and anything after it. */
    private static final Pattern NO_SCHEME = Pattern.compile(
            "(?i)^((?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+([a-z]{2,24}))(:\\d{1,5})?([/?#]\\S*)?$");

    /**
     * Endings common enough that a host alone, with no path, is taken for an address. Anything
     * else needs a path, so that searching for {@code node.js} still searches.
     */
    private static final Set<String> COMMON = new HashSet<>(Arrays.asList(
            "com", "org", "net", "io", "it", "co", "me", "tv", "gg", "app", "dev", "be", "uk",
            "us", "ca", "de", "fr", "jp", "ly", "gl", "gd", "so", "to", "xyz", "info", "edu",
            "gov", "social"));

    /** The query the panel last asked about, which is what the search button is dressed for. */
    @Nullable
    private static volatile String lastQuery;

    /** The switch under History, Links in search. */
    private static final String ON = "sync_up_search_links";

    private SearchLinks() {}

    /** @return Whether the reader wants what is typed opened rather than searched for. */
    private static boolean on() {
        return SyncUpSettings.flag(ON, true);
    }

    /** @return The whole address a query stands for, or null where it is not one. */
    @Nullable
    public static String linkFor(@Nullable String query) {
        if (query == null) {
            return null;
        }
        String text = query.trim();
        if (text.isEmpty() || text.matches(".*\\s.*")) {
            return null;
        }
        if (WHOLE.matcher(text).matches()) {
            return text;
        }
        Matcher reddit = REDDIT_PATH.matcher(text);
        if (reddit.matches()) {
            return "https://www.reddit.com/" + reddit.group(1);
        }
        Matcher host = NO_SCHEME.matcher(text);
        if (host.matches()) {
            String ending = host.group(2).toLowerCase(Locale.ROOT);
            if (host.group(4) != null || COMMON.contains(ending)) {
                return "https://" + text;
            }
        }
        return null;
    }

    /**
     * Stands in for the panel's {@code query.startsWith("https://")}, which decides whether its
     * Actions offer the one <i>Open link</i> row or the <i>Open u/</i> and <i>Open r/</i> pair.
     * Same shape as the call it replaces, so no branch around it moves.
     */
    public static boolean isLink(String query, String prefix) {
        lastQuery = query;
        if (!on()) {
            return query != null && prefix != null && query.startsWith(prefix);
        }
        return linkFor(query) != null;
    }

    /** The <i>Open link</i> row's key, made from the whole address rather than what was typed. */
    public static String openRowFor(String query) {
        String link = on() ? linkFor(query) : null;
        return ROW + (link != null ? link : query);
    }

    /** What the <i>Open link</i> row says: the address it opens, so a partial one can be checked. */
    public static String rowSays(@Nullable String item) {
        if (item == null || !on() || !item.regionMatches(true, 0, ROW, 0, ROW.length())) {
            return "Open link";
        }
        String shown = item.substring(ROW.length())
                .replaceFirst("(?i)^https?://", "")
                .replaceFirst("(?i)^www\\.", "");
        if (shown.endsWith("/")) {
            shown = shown.substring(0, shown.length() - 1);
        }
        if (shown.length() > 60) {
            shown = shown.substring(0, 59) + "…";
        }
        return "Open " + shown;
    }

    /** @return What the search button says while the query is an address, or null to leave it. */
    @Nullable
    public static String buttonSays() {
        return on() && linkFor(lastQuery) != null ? "Open URL" : null;
    }

    /** Opens the query where it is an address, from the panel's sheet. */
    public static boolean opened(@Nullable Context context, String query) {
        String link = on() ? linkFor(query) : null;
        if (link == null || context == null) {
            return false;
        }
        try {
            Logger.printInfo(() -> "search: opening what was typed as an address");
            y7.b.b(context, link);
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "search: could not open the address, so it is searched for: "
                    + ex);
            return false;
        }
    }

    /** The same, from the drawer's own search field. */
    public static boolean opened(@Nullable View field, String query) {
        return field != null && opened(field.getContext(), query);
    }
}
