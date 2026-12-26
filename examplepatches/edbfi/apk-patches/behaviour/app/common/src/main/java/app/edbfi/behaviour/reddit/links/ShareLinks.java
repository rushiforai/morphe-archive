// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.links;

import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.net.http.WebLinks;
import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Reddit share links ({@code reddit.com/r/<sub>/s/<code>}, {@code /u/<name>/s/<code>}), which neither app can
 * classify. Reddit answers a share link with a redirect to the post or comment it names.
 *
 * <p>The link is requested once, from {@code https://www.reddit.com}: its other hosts answer with a redirect to the
 * share link on www ({@code np.}, {@code m.}) or to a login page ({@code old.}). Any https Reddit page the answer names
 * is the result, which each app's router classifies. The caller supplies the HTTP transport, with the app's Reddit
 * User-Agent and its own timeout.
 */
public final class ShareLinks {
    private static final List<Integer> REDIRECTS = Arrays.asList(301, 302, 303, 307, 308);
    private static final String WWW = "https://www.reddit.com";
    // The path is copied as it is: Reddit matches the subreddit's case, and the code's.
    private static final Pattern SHARE_PATH = Pattern.compile("/(?:r|u|user)/[A-Za-z0-9_-]+/s/[A-Za-z0-9]+/?");

    private ShareLinks() {}

    /** One GET on the calling thread, without following redirects or reading the body; a fake in tests. */
    public interface Transport {
        /** The reply, whatever its status. Throws IOException only when there is none, such as a lost connection. */
        Http.Reply get(String url) throws IOException;
    }

    /** Whether the link is a Reddit share link. */
    public static boolean isShareLink(String link) {
        return request(link) != null;
    }

    /**
     * The URL to request for a share link, {@code https://www.reddit.com<path>}, without its query or fragment, or null
     * for any other link. The link is http or https on reddit.com or a subdomain, with its scheme's default port and no
     * user info, or a path alone ({@code /r/<sub>/s/<code>}), as Sync passes a relative Markdown link.
     */
    public static String request(String link) {
        if (link == null || !link.contains("/s/")) return null;
        URI uri = RedditHost.parse(link.startsWith("/") && !link.startsWith("//") ? WWW + link : link);
        if (uri == null) return null;
        String path = uri.getRawPath();
        return path != null && SHARE_PATH.matcher(path).matches() ? WWW + path : null;
    }

    /**
     * The page Reddit's answer to {@code request} names, without tracking parameters, or null. Only a redirect counts, and
     * its target must be https on Reddit, not another share link and not the login page an unusable answer sends to.
     */
    public static String target(String request, int status, String location) {
        if (!REDIRECTS.contains(status)) return null;
        // An empty Location, or only a query or fragment, would resolve to the share link's own directory, /r/<sub>/s/.
        if (location == null || location.trim().matches("(?:[?#].*)?")) return null;
        URI target;
        try {
            target = RedditHost.parse(URI.create(request).resolve(location.trim()).toString());
        } catch (IllegalArgumentException badLocation) {
            return null;
        }
        if (target == null || !"https".equalsIgnoreCase(target.getScheme())) return null;
        String path = target.getRawPath() == null ? "" : target.getRawPath();
        if (SHARE_PATH.matcher(path).matches() || isLogin(path)) return null;
        // The host in lowercase and without the default port, which the apps' routers don't expect.
        String query = target.getRawQuery() == null ? "" : "?" + target.getRawQuery();
        String fragment = target.getRawFragment() == null ? "" : "#" + target.getRawFragment();
        return withoutTracking("https://" + WebLinks.host(target) + path + query + fragment);
    }

    /**
     * Requests a share link once and returns the page it opens, or null for a link that isn't one or an answer that
     * names no page. Throws IOException only for the transport's lost connection.
     */
    public static String resolve(String link, Transport transport) throws IOException {
        String request = request(link);
        if (request == null) return null;
        Http.Reply reply = transport.get(request);
        return reply == null ? null : target(request, reply.status, reply.header("Location"));
    }

    /** Drops the share and campaign parameters Reddit adds to the redirect target. */
    public static String withoutTracking(String url) {
        int fragmentAt = url.indexOf('#');
        String fragment = fragmentAt >= 0 ? url.substring(fragmentAt) : "";
        String rest = fragmentAt >= 0 ? url.substring(0, fragmentAt) : url;
        int queryAt = rest.indexOf('?');
        if (queryAt < 0) return url;
        StringBuilder kept = new StringBuilder(rest.substring(0, queryAt));
        char separator = '?';
        for (String parameter : rest.substring(queryAt + 1).split("&")) {
            String name = parameter.split("=", 2)[0];
            if (parameter.isEmpty() || name.equals("share_id") || name.startsWith("utm_")) continue;
            kept.append(separator).append(parameter);
            separator = '&';
        }
        return kept.append(fragment).toString();
    }

    /** Whether the path is Reddit's login page, {@code /login} or below it, in any case. */
    private static boolean isLogin(String path) {
        String lower = path.toLowerCase(Locale.ROOT);
        return lower.equals("/login") || lower.startsWith("/login/");
    }
}
