// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.media;

import app.edbfi.behaviour.reddit.links.RedditHost;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A Reddit-hosted video played from its ID alone. Every v.redd.it video serves its playlists at
 * {@code https://v.redd.it/<id>/DASHPlaylist.mpd} and {@code /HLSPlaylist.m3u8}, a video embedded in a comment too,
 * while Reddit's API finds a video only by the post it belongs to.
 */
public final class RedditVideos {
    /** A v.redd.it path: the video's ID, alone or followed by one of its files. */
    private static final Pattern VIDEO_HOST_PATH = Pattern.compile("/([A-Za-z0-9]+)(?:/.*)?");
    /** A Reddit path to a video: {@code /video/<id>} or a player link's {@code /link/<ID>/video/<id>}. */
    private static final Pattern REDDIT_PATH =
            Pattern.compile("/(?:video|link/[A-Za-z0-9]+/video)/([A-Za-z0-9]+)(?:/.*)?");
    /**
     * An audio track in a DASH playlist: an adaptation set or representation with {@code contentType="audio"} or
     * {@code mimeType="audio/mp4"}.
     */
    private static final Pattern AUDIO = Pattern.compile(
            "<(?:AdaptationSet|Representation)\\b[^>]*\\b(?:contentType|mimeType)\\s*=\\s*[\"']audio\\b");
    /** A whole DASH playlist: the document is its root element, opened and closed, after an optional declaration. */
    private static final Pattern MPD =
            Pattern.compile("\\s*(?:<\\?xml[^>]*\\?>\\s*)?<MPD[\\s>][\\s\\S]*</MPD\\s*>\\s*");

    private RedditVideos() {}

    /**
     * The video's metadata as Reddit's API names it ({@code reddit_video}), with only its playlists and no GIF flag,
     * for a link to a Reddit-hosted video: http or https on {@code v.redd.it}, or a {@code /video/<id>} or
     * {@code /link/…/video/<id>} path on reddit.com or a subdomain. Null for any other link, such as a video file
     * elsewhere whose path happens to read {@code /video/<n>/}. The player reads the video's size from the stream.
     */
    public static String metadata(String link) {
        return metadata(link, false);
    }

    /**
     * {@link #metadata(String)} with Reddit's GIF flag, which makes a player loop the video without sound. A GIF
     * uploaded to Reddit becomes a video without an audio track; {@link #hasAudio(String)} tells from its playlist.
     */
    public static String metadata(String link, boolean gif) {
        String id = id(link);
        if (id == null) return null;
        String video = "https://v.redd.it/" + id;
        return "{\"dash_url\":\"" + video + "/DASHPlaylist.mpd\",\"hls_url\":\"" + video
                + "/HLSPlaylist.m3u8\",\"is_gif\":" + gif + "}";
    }

    /** The DASH playlist of the Reddit-hosted video a link names, as {@link #metadata(String)} accepts it, or null. */
    public static String playlist(String link) {
        String id = id(link);
        return id == null ? null : "https://v.redd.it/" + id + "/DASHPlaylist.mpd";
    }

    /**
     * Whether a text is a whole DASH playlist, so that {@link #hasAudio(String)} can tell from it: not an error page a
     * proxy or captive portal answers with, nor a playlist cut off before its audio track.
     */
    public static boolean isPlaylist(String text) {
        return text != null && MPD.matcher(text).matches();
    }

    /** Whether a DASH playlist names an audio track: an adaptation set or representation of audio content or type. */
    public static boolean hasAudio(String playlist) {
        return playlist != null && AUDIO.matcher(playlist).find();
    }

    /** The video ID a Reddit video link names, or null. */
    private static String id(String link) {
        if (link == null) return null;
        URI uri;
        try {
            uri = new URI(link);
        } catch (URISyntaxException error) {
            return null;
        }
        String scheme = uri.getScheme();
        String host = uri.getHost();
        String path = uri.getRawPath();
        if (scheme == null || host == null || path == null) return null;
        scheme = scheme.toLowerCase(Locale.ROOT);
        if (!scheme.equals("https") && !scheme.equals("http")) return null;
        host = host.toLowerCase(Locale.ROOT);
        Matcher matcher;
        if (host.equals("v.redd.it")) {
            matcher = VIDEO_HOST_PATH.matcher(path);
        } else if (RedditHost.matches(host)) {
            matcher = REDDIT_PATH.matcher(path);
        } else {
            return null;
        }
        return matcher.matches() ? matcher.group(1) : null;
    }
}
