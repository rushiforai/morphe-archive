// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.links;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Reddit's media viewer links, {@code reddit.com/media?url=<image URL>}. An app that reads the path {@code /media} as
 * a short link to a post with the ID "media" opens the image instead.
 */
public final class MediaLinks {
    /** Reddit's image hosts, the only ones its viewer wraps that are unwrapped. */
    private static final Set<String> MEDIA_HOSTS =
            new HashSet<>(Arrays.asList("i.redd.it", "preview.redd.it", "external-preview.redd.it"));

    private MediaLinks() {}

    /** The image URL a media viewer link wraps, or the link unchanged. Each edition calls it first in rif's opener. */
    public static String unwrap(String url) {
        URI uri = parse(url);
        if (uri == null || !isReddit(uri)) return url;
        String path = uri.getRawPath();
        if (!"/media".equals(path) && !"/media/".equals(path)) return url;
        String wrapped = parameter(uri.getRawQuery(), "url");
        URI image = parse(wrapped);
        if (image == null || !"https".equalsIgnoreCase(image.getScheme()) || image.getHost() == null) return url;
        return MEDIA_HOSTS.contains(image.getHost().toLowerCase(Locale.ROOT)) ? wrapped : url;
    }

    /** The decoded value of the first query parameter named {@code name}, or null. */
    static String parameter(String query, String name) {
        if (query == null) return null;
        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2 && parts[0].equals(name)) {
                try {
                    return URLDecoder.decode(parts[1], "UTF-8");
                } catch (UnsupportedEncodingException | IllegalArgumentException error) {
                    return null;
                }
            }
        }
        return null;
    }

    /** Whether the URI is http(s) on reddit.com or one of its subdomains. */
    private static boolean isReddit(URI uri) {
        String scheme = uri.getScheme();
        String host = uri.getHost();
        if (scheme == null || host == null) return false;
        if (!scheme.equalsIgnoreCase("https") && !scheme.equalsIgnoreCase("http")) return false;
        host = host.toLowerCase(Locale.ROOT);
        return host.equals("reddit.com") || host.endsWith(".reddit.com");
    }

    private static URI parse(String url) {
        if (url == null) return null;
        try {
            return new URI(url);
        } catch (URISyntaxException error) {
            return null;
        }
    }
}
