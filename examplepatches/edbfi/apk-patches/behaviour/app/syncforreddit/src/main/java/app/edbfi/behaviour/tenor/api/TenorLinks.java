// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.tenor.api;

import app.edbfi.behaviour.net.http.WebLinks;
import java.net.URI;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tenor links, which Sync sends to its developer's image server for a preview whenever a link holds "tenor.com". Only
 * three kinds have a preview: a GIF's page, a share link that redirects to one, and an image on Tenor's media hosts.
 * Every other Tenor URL (search, help, other subdomains) has none, so nothing is fetched for it.
 */
public final class TenorLinks {
    // An optional locale (en-GB, es-419), the GIF's name, and an extension or slash oEmbed refuses.
    private static final Pattern PAGE = Pattern.compile("((?:/[A-Za-z0-9-]+)?/view/[^/]+?)(?:\\.(?i:gif|webm|mp4))?/?");
    // A share link, https://tenor.com/bA1cD.gif. A bare path segment is one of Tenor's own pages.
    private static final Pattern SHARE = Pattern.compile("/[A-Za-z0-9]+\\.(?i:gif)");
    private static final Pattern MEDIA_HOST = Pattern.compile("(?:media[0-9]*|c)\\.tenor\\.com");
    private static final Pattern IMAGE = Pattern.compile(".*\\.(?i:gif|png|jpe?g|webp)");

    private TenorLinks() {}

    /** Whether the link is a plain web link ({@link WebLinks#parse}) on tenor.com or a subdomain. */
    public static boolean handles(String link) {
        URI uri = WebLinks.parse(link);
        if (uri == null) return false;
        String host = WebLinks.host(uri);
        return host.equals("tenor.com") || host.endsWith(".tenor.com");
    }

    /**
     * The GIF page a link names, {@code https://tenor.com/[<locale>/]view/<name>}, without the query, fragment or file
     * extension ({@code <name>.gif}) oEmbed refuses (404), or null for other links.
     */
    public static String page(String link) {
        URI uri = site(link);
        if (uri == null) return null;
        Matcher page = PAGE.matcher(uri.getRawPath());
        return page.matches() ? "https://tenor.com" + page.group(1) : null;
    }

    /** A share link such as {@code https://tenor.com/bA1cD.gif} over https, or null for other links. */
    public static String shareLink(String link) {
        URI uri = site(link);
        if (uri == null || !SHARE.matcher(uri.getRawPath()).matches()) return null;
        return "https://tenor.com" + uri.getRawPath();
    }

    /**
     * An image on Tenor's media hosts ({@code media.tenor.com}, {@code media1.tenor.com}, {@code c.tenor.com}) over
     * https, without its fragment, or null for other links. Old comments link over http.
     */
    public static String mediaImage(String link) {
        URI uri = WebLinks.parse(link);
        if (uri == null || !MEDIA_HOST.matcher(WebLinks.host(uri)).matches()) return null;
        String path = uri.getRawPath();
        if (path == null || !IMAGE.matcher(path).matches()) return null;
        String query = uri.getRawQuery();
        return "https://" + WebLinks.host(uri) + path + (query == null ? "" : "?" + query);
    }

    /** Whether an image URL Tenor gave is on its media hosts: https, the default port, no user info. */
    public static boolean isMediaUrl(String url) {
        URI uri = WebLinks.https(url);
        return uri != null && MEDIA_HOST.matcher(WebLinks.host(uri)).matches();
    }

    /** A link on tenor.com or www.tenor.com itself, or null. */
    private static URI site(String link) {
        URI uri = WebLinks.parse(link);
        if (uri == null || uri.getRawPath() == null) return null;
        String host = WebLinks.host(uri);
        return host.equals("tenor.com") || host.equals("www.tenor.com") ? uri : null;
    }
}
