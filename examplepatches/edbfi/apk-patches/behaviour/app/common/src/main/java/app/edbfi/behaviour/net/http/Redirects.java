// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.net.http;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

/**
 * GETs that carry credentials, with redirects followed by hand so the credentials never leave the hosts allowed. Each
 * hop, the first included, must be an https URL without user info, on the default port (none or 443), that the caller
 * allows. A redirect's body is never read; the byte limit applies to the final answer.
 */
public final class Redirects {
    /** Which URLs may get the request's headers. */
    public interface Allowed {
        /** Called only for https URLs with a host, without user info and on the default port. */
        boolean allows(URI uri);
    }

    private Redirects() {}

    /**
     * A GET of {@code url} with {@code headers}, following at most {@code maxRedirects} redirects to allowed URLs.
     * Throws IOException, before anything is sent there, for a URL that isn't allowed or one redirect too many.
     */
    public static Http.Reply get(Http.Transport transport, String url, Map<String, String> headers, Allowed allowed,
            int maxRedirects, int timeoutMs, int maxBytes) throws IOException {
        for (int hop = 0; hop <= maxRedirects; hop++) {
            if (!allowed(url, allowed)) throw new IOException("Not an allowed URL: " + url);
            Http.Reply reply = transport.send("GET", url, headers, null, false, timeoutMs, maxBytes);
            String target = target(url, reply.status, reply.header("Location"));
            if (target == null) return reply;
            url = target;
        }
        throw new IOException("Too many redirects, last to " + url);
    }

    /**
     * Whether {@code url} is an https URL with a host, without user info, on the default port (none or 443), that is
     * allowed.
     */
    public static boolean allowed(String url, Allowed allowed) {
        if (url == null) return false;
        try {
            URI uri = new URI(url);
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && uri.getRawUserInfo() == null
                    && (uri.getPort() == -1 || uri.getPort() == 443) && allowed.allows(uri);
        } catch (URISyntaxException error) {
            return false;
        }
    }

    /** Whether the status is one of a redirect that names where to go. */
    public static boolean isRedirect(int status) {
        return status == 301 || status == 302 || status == 303 || status == 307 || status == 308;
    }

    /** Where a redirect reply to {@code url} points, or null for a reply that isn't a redirect. */
    public static String target(String url, int status, String location) throws IOException {
        if (!isRedirect(status) || location == null) return null;
        try {
            return new URI(url).resolve(location.trim()).toString();
        } catch (URISyntaxException | IllegalArgumentException error) {
            throw new IOException("Bad redirect from " + url, error);
        }
    }
}
