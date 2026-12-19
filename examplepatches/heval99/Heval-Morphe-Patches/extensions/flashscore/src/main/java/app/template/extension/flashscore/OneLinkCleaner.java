package app.template.extension.flashscore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure text logic of "Clean shared links" (no Android classes, so JVM unit tests cover it).
 *
 * <p>The 26.12.1 news share text is the article address
 * ({@code https://<host>/r/?t=<n>&id=<articleId>&utm_source=...&utm_medium=share_news}) on its own,
 * or, in the app's A/B share experiment, {@code <intro>\n<url>\n\n<line>\n<app link>}: the app link
 * is an AppsFlyer OneLink ({@code https://flashscore.onelink.me/...?deep_link_value=<articleId>&...})
 * and {@code <line>} ("Get the Flashscore app:", "Read the full story and get the Flashscore app ...:")
 * only introduces it.
 *
 * <p>Two steps: every OneLink is removed together with the line it sits on (a line whose only link is
 * the OneLink exists for the app link), and when the OneLink stands alone on its line, the link-free
 * line right before it goes too (it introduces the OneLink, the article address lies elsewhere);
 * leftover blank lines are collapsed. Then the {@code utm_*} query parameters, and only those, are
 * dropped from Flashscore addresses, keeping every other parameter, its order and its encoding.
 * Anything unexpected (a OneLink sharing its line with another link, a OneLink not found as a whole
 * link, nothing left over) leaves the whole text unchanged; a malformed Flashscore address is left
 * as it is.
 */
public final class OneLinkCleaner {

    /**
     * A link: http(s), case-insensitive, running to the next whitespace. It must not be preceded by a
     * word character or one of {@code /.?&=#%+-}, so a link inside another link's query or glued to a
     * word is not taken as a link of its own; a colon is allowed (a line ending in one).
     */
    private static final Pattern LINK = Pattern.compile("(?<![\\w/.?&=#%+\\-])(?i:https?://)\\S+");

    /**
     * A Flashscore host, any case: optional subdomains (www, m, ...), then flashscore. and a top-level
     * domain (com, de, ...) or co/com/net/org plus a country code (co.uk, com.au, ...); so
     * flashscore.evil.com is not one.
     */
    private static final Pattern FLASHSCORE_HOST = Pattern.compile(
            "(?:[a-z0-9](?:[a-z0-9\\-]*[a-z0-9])?\\.)*flashscore\\.(?:[a-z]{2,6}|(?:co|com|net|org)\\.[a-z]{2})",
            Pattern.CASE_INSENSITIVE);

    /** One query parameter: unreserved, sub-delims, ':', '@', '/', '?' or a valid %XX escape. */
    private static final Pattern QUERY_PART =
            Pattern.compile("(?:[A-Za-z0-9._~!$'()*+,;:@/?=\\-]|%[0-9A-Fa-f]{2})*");

    private static final String ONE_LINK_HOST = "flashscore.onelink.me";

    /** Punctuation that ends a sentence after a link rather than belonging to it. */
    private static final String TRAILING = ".,;:!?)]}>'\"\u00bb\u201d\u2019";

    private OneLinkCleaner() { }

    /** {@code text} without the app link and the utm parameters; the same instance when nothing changes. */
    public static String clean(String text) {
        if (text == null || text.isEmpty()) return text;
        String withoutOneLinks = removeOneLinks(text);
        if (withoutOneLinks == null) return text;
        String out = stripUtm(withoutOneLinks);
        return out.equals(text) ? text : out;
    }

    /** {@code text} without its OneLink lines (same instance when there are none); null when unexpected. */
    static String removeOneLinks(String text) {
        String[] lines = text.split("\n", -1);
        boolean[] drop = new boolean[lines.length];
        boolean found = false;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            List<String> links = links(line);
            int oneLinks = 0;
            for (String link : links) if (isOneLink(link)) oneLinks++;
            boolean mentions = line.toLowerCase(Locale.ROOT).contains(ONE_LINK_HOST);
            if (oneLinks == 0) {
                // A OneLink glued to a word or nested in another link: not a link of its own.
                if (mentions) return null;
                continue;
            }
            if (oneLinks != links.size()) return null;
            found = true;
            drop[i] = true;
            boolean alone = links.size() == 1 && stripTrailing(line.trim()).equals(links.get(0));
            int previous = i - 1;
            if (alone && previous >= 0 && !drop[previous] && !lines[previous].trim().isEmpty()
                    && links(lines[previous]).isEmpty()
                    && !lines[previous].toLowerCase(Locale.ROOT).contains(ONE_LINK_HOST)) {
                drop[previous] = true;
            }
        }
        if (!found) return text;

        // Rebuild without the dropped lines: no leading blank lines, one blank line at most in a row,
        // no trailing whitespace.
        StringBuilder out = new StringBuilder(text.length());
        boolean pendingBlank = false;
        for (int i = 0; i < lines.length; i++) {
            if (drop[i]) continue;
            String line = lines[i];
            if (line.trim().isEmpty()) {
                pendingBlank = out.length() > 0;
                continue;
            }
            if (out.length() > 0) out.append(pendingBlank ? "\n\n" : "\n");
            pendingBlank = false;
            out.append(line);
        }
        int end = out.length();
        while (end > 0 && Character.isWhitespace(out.charAt(end - 1))) end--;
        out.setLength(end);
        return out.length() == 0 ? null : out.toString();
    }

    /** {@code text} with the utm parameters dropped from every Flashscore address. */
    static String stripUtm(String text) {
        Matcher matcher = LINK.matcher(text);
        StringBuilder out = null;
        int last = 0;
        while (matcher.find()) {
            String link = stripTrailing(matcher.group());
            String cleaned = stripUtmFromUrl(link);
            if (cleaned == null) continue;
            if (out == null) out = new StringBuilder(text.length());
            out.append(text, last, matcher.start()).append(cleaned);
            last = matcher.start() + link.length();
        }
        if (out == null) return text;
        return out.append(text, last, text.length()).toString();
    }

    /**
     * {@code url} without its {@code utm_*} query parameters when it is a well-formed Flashscore
     * address that has any; else null.
     */
    static String stripUtmFromUrl(String url) {
        int hostStart = url.indexOf("://");
        if (hostStart < 0) return null;
        hostStart += 3;
        int hostEnd = hostStart;
        while (hostEnd < url.length() && "/?#".indexOf(url.charAt(hostEnd)) < 0) hostEnd++;
        String host = url.substring(hostStart, hostEnd);
        if (!FLASHSCORE_HOST.matcher(host).matches() || isOneLinkHost(host)) return null;

        int fragment = url.indexOf('#', hostEnd);
        int query = url.indexOf('?', hostEnd);
        if (query < 0 || (fragment >= 0 && query > fragment)) return null;
        int queryEnd = fragment >= 0 ? fragment : url.length();

        String[] parts = url.substring(query + 1, queryEnd).split("&", -1);
        List<String> kept = new ArrayList<>(parts.length);
        for (String part : parts) {
            if (!QUERY_PART.matcher(part).matches()) return null;
            int equals = part.indexOf('=');
            String name = equals < 0 ? part : part.substring(0, equals);
            if (!name.toLowerCase(Locale.ROOT).startsWith("utm_")) kept.add(part);
        }
        if (kept.size() == parts.length) return null;

        StringBuilder out = new StringBuilder(url.length()).append(url, 0, query);
        if (!kept.isEmpty()) {
            out.append('?');
            for (int i = 0; i < kept.size(); i++) {
                if (i > 0) out.append('&');
                out.append(kept.get(i));
            }
        }
        return out.append(url, queryEnd, url.length()).toString();
    }

    /** The links in {@code line}, each without trailing punctuation. */
    private static List<String> links(String line) {
        List<String> links = new ArrayList<>(2);
        Matcher matcher = LINK.matcher(line);
        while (matcher.find()) links.add(stripTrailing(matcher.group()));
        return links;
    }

    private static boolean isOneLink(String link) {
        int hostStart = link.indexOf("://") + 3;
        int hostEnd = hostStart;
        while (hostEnd < link.length() && "/?#".indexOf(link.charAt(hostEnd)) < 0) hostEnd++;
        return isOneLinkHost(link.substring(hostStart, hostEnd));
    }

    private static boolean isOneLinkHost(String host) {
        return host.equalsIgnoreCase(ONE_LINK_HOST);
    }

    /** {@code link} without the sentence punctuation that follows it. */
    private static String stripTrailing(String link) {
        int end = link.length();
        while (end > 0 && TRAILING.indexOf(link.charAt(end - 1)) >= 0) end--;
        return link.substring(0, end);
    }
}
