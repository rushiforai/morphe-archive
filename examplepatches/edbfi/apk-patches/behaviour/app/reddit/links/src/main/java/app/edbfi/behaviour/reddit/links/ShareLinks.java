// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.links;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Reddit share links ({@code reddit.com/r/<sub>/s/<code>}, {@code /u/<name>/s/<code>}), which neither app can
 * classify. Reddit answers a share link with a redirect to the post or comment it names.
 *
 * <p>The link is requested once, from {@code https://www.reddit.com}: its other hosts answer with a redirect to the
 * share link on www ({@code np.}, {@code m.}) or to a login page ({@code old.}). Any https Reddit page the answer names
 * is the result, which each app's router classifies. Each edition supplies the HTTP transport, with the app's Reddit
 * User-Agent and its own timeout.
 */
public final class ShareLinks {
    private static final String WWW = "https://www.reddit.com";
    // The path is copied as it is: Reddit matches the subreddit's case, and the code's.
    private static final Pattern SHARE_PATH = Pattern.compile("/(?:r|u|user)/[A-Za-z0-9_-]+/s/[A-Za-z0-9]+/?");

    private ShareLinks() {}

    /** A reply's status and every Location header it has. */
    public static final class Reply {
        public final int status;
        public final List<String> locations;

        public Reply(int status, List<String> locations) {
            this.status = status;
            this.locations = locations == null ? Collections.<String>emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(locations));
        }

        public Reply(int status, String location) {
            this(status, location == null ? null : Collections.singletonList(location));
        }
    }

    /** One GET on the calling thread, without following redirects or reading the body; a fake in tests. */
    public interface Transport {
        /** The reply, whatever its status. Throws IOException only when there is none, such as a lost connection. */
        Reply get(String url) throws IOException;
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
        if (link == null) return null;
        URI uri = uri(link.startsWith("/") && !link.startsWith("//") ? WWW + link : link);
        if (uri == null || !onReddit(uri)) return null;
        String path = uri.getRawPath();
        return path != null && SHARE_PATH.matcher(path).matches() ? WWW + path : null;
    }

    /**
     * The page Reddit's answer to {@code request} names, without tracking parameters, or null. Only a redirect (301,
     * 302, 303, 307, 308) with one Location counts, and its target must be https on Reddit, not another share link and
     * not the login page an unusable answer sends to.
     */
    public static String target(String request, int status, List<String> locations) {
        boolean redirect = status == 301 || status == 302 || status == 303 || status == 307 || status == 308;
        if (!redirect || locations == null || locations.size() != 1 || locations.get(0) == null) return null;
        URI base = uri(request);
        URI location = uri(locations.get(0).trim());
        if (base == null || location == null) return null;
        // A Location with neither a host nor a path (empty, or only a query or fragment) would resolve to the share
        // link's own directory, /r/<sub>/s/.
        String locationPath = location.getRawPath();
        if (location.getRawAuthority() == null && (locationPath == null || locationPath.isEmpty())) return null;
        URI target;
        try {
            target = base.resolve(location);
        } catch (IllegalArgumentException error) {
            return null;
        }
        if (!"https".equals(lower(target.getScheme())) || !onReddit(target)) return null;
        String path = target.getRawPath() == null ? "" : target.getRawPath();
        if (SHARE_PATH.matcher(path).matches() || isLogin(path)) return null;
        // The host in lowercase and without the default port, which the apps' routers don't expect.
        String query = target.getRawQuery() == null ? "" : "?" + target.getRawQuery();
        String fragment = target.getRawFragment() == null ? "" : "#" + target.getRawFragment();
        return withoutTracking("https://" + host(target) + path + query + fragment);
    }

    /**
     * Requests a share link once and returns the page it opens, or null for a link that isn't one or an answer that
     * names no page. Throws IOException only for the transport's lost connection.
     */
    public static String resolve(String link, Transport transport) throws IOException {
        String request = request(link);
        if (request == null) return null;
        Reply reply = transport.get(request);
        return reply == null ? null : target(request, reply.status, reply.locations);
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
        String lower = lower(path);
        return lower.equals("/login") || lower.startsWith("/login/");
    }

    /**
     * Whether the URI is http or https on reddit.com or a subdomain, with its scheme's default port, no user info and
     * no empty port ({@code reddit.com:}).
     */
    private static boolean onReddit(URI uri) {
        String scheme = lower(uri.getScheme());
        if (uri.getHost() == null || uri.getRawUserInfo() != null) return false;
        String authority = uri.getRawAuthority();
        if (authority == null || authority.endsWith(":")) return false;
        int port = uri.getPort();
        if (scheme.equals("https")) {
            if (port != -1 && port != 443) return false;
        } else if (scheme.equals("http")) {
            if (port != -1 && port != 80) return false;
        } else {
            return false;
        }
        String host = host(uri);
        return host.equals("reddit.com") || host.endsWith(".reddit.com");
    }

    /** The host in lowercase, without the trailing dot of a fully qualified name ({@code reddit.com.}). */
    private static String host(URI uri) {
        String host = lower(uri.getHost());
        return host.endsWith(".") ? host.substring(0, host.length() - 1) : host;
    }

    private static String lower(String text) {
        return text == null ? "" : text.toLowerCase(Locale.ROOT);
    }

    private static URI uri(String link) {
        try {
            return new URI(link);
        } catch (URISyntaxException error) {
            return null;
        }
    }
}
