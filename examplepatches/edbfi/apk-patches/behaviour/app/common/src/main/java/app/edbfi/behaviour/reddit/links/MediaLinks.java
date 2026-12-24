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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reddit's links to its own media, which the apps misread:
 *
 * <ul>
 *   <li>Media viewer links, {@code reddit.com/media?url=<image or video URL>}. An app that reads the path
 *       {@code /media} as a short link to a post with the ID "media" opens the image or video instead.
 *   <li>Video player links, {@code reddit.com/link/<post or comment ID>/video/<media ID>/player}, which Reddit puts
 *       in comments and posts with an embedded video. Reddit answers one with a redirect to
 *       {@code /r/subreddit/comments/<post or comment ID>/}, which for a comment's video is a post that doesn't
 *       exist. Either kind opens the video at {@code https://v.redd.it/<media ID>} instead.
 * </ul>
 */
public final class MediaLinks {
    /** Reddit's image hosts, the only ones its viewer wraps that are unwrapped as they are. */
    private static final Set<String> MEDIA_HOSTS =
            new HashSet<>(Arrays.asList("i.redd.it", "preview.redd.it", "external-preview.redd.it"));
    private static final String VIDEO_HOST = "v.redd.it";
    /** A video player link's path. Reddit's IDs are base 36; the media ID is kept in its case. */
    private static final Pattern PLAYER_PATH =
            Pattern.compile("/link/[A-Za-z0-9]+/video/([A-Za-z0-9]+)(?:/player)?/?");
    /** A v.redd.it video's path: its ID, alone or followed by one of its playlists, as old Reddit's viewer wraps it. */
    private static final Pattern VIDEO_PATH =
            Pattern.compile("/([A-Za-z0-9]+)(?:/(?:HLSPlaylist\\.m3u8|DASHPlaylist\\.mpd))?/?");

    private MediaLinks() {}

    /**
     * The image URL a media viewer link wraps, {@code https://v.redd.it/<media ID>} for a video it wraps or a video
     * player link, or the link unchanged. Each edition calls it first in the app's link opener.
     * Never throws.
     */
    public static String unwrap(String url) {
        // Called for every link. Both supported raw paths contain one of these literal segments.
        if (url == null || (!url.contains("/media") && !url.contains("/link/"))) return url;
        URI uri = parse(url);
        if (uri == null || !isReddit(uri)) return url;
        String path = uri.getRawPath();
        if (path == null) return url;
        Matcher player = PLAYER_PATH.matcher(path);
        if (player.matches()) return video(player.group(1));
        if (!"/media".equals(path) && !"/media/".equals(path)) return url;
        String wrapped = parameter(uri.getRawQuery(), "url");
        URI media = parse(wrapped);
        if (media == null || !"https".equalsIgnoreCase(media.getScheme()) || media.getHost() == null) return url;
        String host = media.getHost().toLowerCase(Locale.ROOT);
        if (MEDIA_HOSTS.contains(host)) return wrapped;
        if (VIDEO_HOST.equals(host) && media.getRawPath() != null) {
            Matcher video = VIDEO_PATH.matcher(media.getRawPath());
            if (video.matches()) return video(video.group(1));
        }
        return url;
    }

    /** The link each app opens as a Reddit-hosted video, the form a video post links to. */
    private static String video(String id) {
        return "https://" + VIDEO_HOST + "/" + id;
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
