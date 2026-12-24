// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.imgur.api;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Reads Imgur IDs from Imgur links. Newer links put a title before the ID ({@code /a/funny-cat-AbC1234}), which both
 * apps take for the ID.
 */
public final class ImgurLinks {
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9]+");
    // Imgur's IDs have 7 characters, or 5 for old posts.
    private static final Pattern TITLED_ID = Pattern.compile("[A-Za-z0-9]{5}|[A-Za-z0-9]{7}");
    // Where an ID ends: a query, a fragment, an extension, or a backtick left over from Markdown.
    private static final char[] ID_END = {'#', '?', '&', '.', '`'};
    // The path of rif's album URLs on its developer's proxy: …/album/<id> or …/gallery/album/<id>.
    private static final String RIF_PROXY_PATH = "/api/imgur/3/";

    private ImgurLinks() {}

    /** Whether the value can be an Imgur ID: letters and digits only, so it is safe in a path. */
    public static boolean isId(String value) {
        return value != null && ID.matcher(value).matches();
    }

    /**
     * One path segment without the title before its ID: the ID with whatever followed it, such as an extension. Every
     * other segment is returned as it was.
     */
    public static String withoutTitle(String segment) {
        if (segment == null) return null;
        int end = idEnd(segment);
        String name = segment.substring(0, end);
        int dash = name.lastIndexOf('-');
        if (dash <= 0) return segment;
        String id = name.substring(dash + 1);
        return TITLED_ID.matcher(id).matches() ? id + segment.substring(end) : segment;
    }

    /**
     * The Imgur ID in one path segment, without its title or whatever follows it. Throws for a segment without one.
     */
    public static String id(String segment) {
        if (segment == null) throw new IllegalArgumentException("No Imgur ID in null");
        String id = withoutTitle(segment);
        id = id.substring(0, idEnd(id));
        if (!isId(id)) throw new IllegalArgumentException("No Imgur ID in " + segment);
        return id;
    }

    private static int idEnd(String segment) {
        int end = segment.length();
        for (char stop : ID_END) {
            int at = segment.indexOf(stop);
            if (at >= 0 && at < end) end = at;
        }
        return end;
    }

    /**
     * The album ID of an Imgur album link: {@code /a/<id>}, {@code /gallery/<id>} or {@code /t/<tag>/<id>}, on any
     * host. Throws for any other link.
     */
    public static String linkAlbumId(String url) {
        List<String> segments = segments(url);
        String segment = null;
        if (segments.size() >= 2 && ("a".equals(segments.get(0)) || "gallery".equals(segments.get(0)))) {
            segment = segments.get(1);
        } else if (segments.size() >= 3 && "t".equals(segments.get(0))) {
            segment = segments.get(2);
        }
        if (segment == null) throw new IllegalArgumentException("Not an Imgur album link: " + url);
        return id(segment);
    }

    /**
     * The album ID at the end of the URL rif's album viewer builds for its developer's proxy,
     * {@code …/api/imgur/3/album/<id>} or {@code …/api/imgur/3/gallery/album/<id>}. The viewer puts in the link's whole
     * segment, percent-encoded, title included. Throws for any other URL.
     */
    public static String rifProxyAlbumId(String url) {
        String path;
        try {
            path = url == null ? null : new URI(url).getPath();
        } catch (URISyntaxException error) {
            throw new IllegalArgumentException("Bad URL: " + url, error);
        }
        if (path == null || !path.startsWith(RIF_PROXY_PATH)) {
            throw new IllegalArgumentException("Unexpected Imgur album URL: " + url);
        }
        String[] segments = path.substring(RIF_PROXY_PATH.length()).split("/", -1);
        boolean album = segments.length == 2 && segments[0].equals("album")
                || segments.length == 3 && segments[0].equals("gallery") && segments[1].equals("album");
        if (!album) throw new IllegalArgumentException("Unexpected Imgur album URL: " + url);
        return id(segments[segments.length - 1]);
    }

    /** {@link #linkAlbumId}, or null for a link that isn't an album link. */
    public static String albumIdOrNull(String url) {
        try {
            return linkAlbumId(url);
        } catch (IllegalArgumentException notAnAlbum) {
            return null;
        }
    }

    /**
     * Whether the URL is a page on Imgur's own site: http or https, imgur.com, www., m. or i.imgur.com, without a port
     * or user info.
     */
    public static boolean isPage(String url) {
        if (url == null) return false;
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme == null || host == null) return false;
            scheme = scheme.toLowerCase(Locale.ROOT);
            host = host.toLowerCase(Locale.ROOT);
            return (scheme.equals("https") || scheme.equals("http"))
                    && (host.equals("imgur.com") || host.equals("www.imgur.com") || host.equals("m.imgur.com")
                            || host.equals("i.imgur.com"))
                    && uri.getPort() == -1 && uri.getRawUserInfo() == null;
        } catch (URISyntaxException notAUrl) {
            return false;
        }
    }

    private static List<String> segments(String url) {
        if (url == null) throw new IllegalArgumentException("No URL");
        String path;
        try {
            path = new URI(url).getPath();
        } catch (URISyntaxException error) {
            throw new IllegalArgumentException("Bad URL: " + url, error);
        }
        List<String> segments = new ArrayList<>();
        if (path == null) return segments;
        for (String segment : path.split("/")) {
            if (!segment.isEmpty()) segments.add(segment);
        }
        return segments;
    }
}
