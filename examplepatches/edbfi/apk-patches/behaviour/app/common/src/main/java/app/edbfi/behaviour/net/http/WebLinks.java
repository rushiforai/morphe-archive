// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.net.http;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/** Links to web pages, which the rules for each service's links read the same way. */
public final class WebLinks {
    private WebLinks() {}

    /**
     * The link as a URI, or null for any but a plain web link: http or https with a host, no user info, and its scheme's
     * default port, if any.
     */
    public static URI parse(String link) {
        if (link == null) return null;
        try {
            URI uri = new URI(link);
            boolean https = "https".equalsIgnoreCase(uri.getScheme());
            boolean plain = (https || "http".equalsIgnoreCase(uri.getScheme())) && uri.getHost() != null
                    && uri.getRawUserInfo() == null && (uri.getPort() == -1 || uri.getPort() == (https ? 443 : 80))
                    && !uri.getRawAuthority().endsWith(":");
            return plain ? uri : null;
        } catch (URISyntaxException error) {
            return null;
        }
    }

    /** {@link #parse}, but null for http too. */
    public static URI https(String link) {
        URI uri = parse(link);
        return uri != null && "https".equalsIgnoreCase(uri.getScheme()) ? uri : null;
    }

    /** The host in lowercase, without the trailing dot of a fully qualified name ({@code reddit.com.}). */
    public static String host(URI uri) {
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        return host.endsWith(".") ? host.substring(0, host.length() - 1) : host;
    }
}
