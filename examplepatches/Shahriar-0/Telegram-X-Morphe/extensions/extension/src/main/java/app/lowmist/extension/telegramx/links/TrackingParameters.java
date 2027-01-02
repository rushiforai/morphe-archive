package app.lowmist.extension.telegramx.links;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Removes the parts of a link that only tell a website where the visitor comes from.
 */
final class TrackingParameters {

    private static final Pattern LINK = Pattern.compile("https?://[^\\s<>\"]*[^\\s<>\".,;:!?)\\]]", Pattern.CASE_INSENSITIVE);

    /**
     * These mean the same on every website.
     */
    private static final Set<String> NAMES = new HashSet<>(Arrays.asList(
            "fbclid", "gclid", "gclsrc", "dclid", "gbraid", "wbraid", "msclkid", "yclid", "ysclid", "twclid", "ttclid",
            "igsh", "igshid", "mc_cid", "mc_eid", "mkt_tok", "_openstat", "vero_id", "oly_anon_id", "oly_enc_id",
            "_hsenc", "_hsmi", "ref_src", "ref_url"
    ));

    private static final String[] PREFIXES = {"utm_", "__cft__", "__tn__"};

    /**
     * "si" is who shared the link on these, but can be anything on others.
     */
    private static final String[] SITES_WITH_SI = {"youtube.com", "youtu.be", "spotify.com"};

    static final class Change {
        final int start;
        final int end;
        final String link;

        Change(int start, int end, String link) {
            this.start = start;
            this.end = end;
            this.link = link;
        }
    }

    private TrackingParameters() {
    }

    /**
     * @return The links in the text to replace. The last one is first, so replacing one does not move the others.
     */
    static List<Change> findChanges(CharSequence text) {
        List<Change> changes = new ArrayList<>();
        Matcher matcher = LINK.matcher(text);
        while (matcher.find()) {
            String link = matcher.group();
            String changed = removeFromLink(link);
            if (!changed.equals(link)) changes.add(0, new Change(matcher.start(), matcher.end(), changed));
        }
        return changes;
    }

    /**
     * Everything else stays exactly as it is, as some websites care about the order or the encoding.
     */
    static String removeFromLink(String link) {
        int fragmentStart = link.indexOf('#');
        String fragment = fragmentStart < 0 ? "" : link.substring(fragmentStart);
        String address = fragmentStart < 0 ? link : link.substring(0, fragmentStart);

        int queryStart = address.indexOf('?');
        if (queryStart < 0) return link;

        boolean hasSi = isSiteWithSi(address.substring(0, queryStart));
        StringBuilder query = new StringBuilder();
        boolean isChanged = false;
        for (String parameter : address.substring(queryStart + 1).split("&", -1)) {
            if (isTracking(parameter, hasSi)) {
                isChanged = true;
            } else {
                query.append(query.length() == 0 ? '?' : '&').append(parameter);
            }
        }
        return isChanged ? address.substring(0, queryStart) + query + fragment : link;
    }

    private static boolean isTracking(String parameter, boolean hasSi) {
        int nameEnd = parameter.indexOf('=');
        if (nameEnd < 0) return false;

        String name = parameter.substring(0, nameEnd).toLowerCase(Locale.ROOT);
        for (String prefix : PREFIXES) {
            if (name.startsWith(prefix)) return true;
        }
        return NAMES.contains(name) || hasSi && name.equals("si");
    }

    private static boolean isSiteWithSi(String address) {
        int hostStart = address.indexOf("://") + 3;
        int hostEnd = address.indexOf('/', hostStart);
        String host = address.substring(hostStart, hostEnd < 0 ? address.length() : hostEnd).toLowerCase(Locale.ROOT);
        for (String site : SITES_WITH_SI) {
            if (host.equals(site) || host.endsWith("." + site)) return true;
        }
        return false;
    }
}
