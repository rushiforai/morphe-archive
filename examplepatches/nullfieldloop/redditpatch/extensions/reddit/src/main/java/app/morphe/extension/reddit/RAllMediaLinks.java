/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Recognises image / GIF / short-video links (i.redd.it, preview.redd.it, imgur, giphy) so r/all can show
 * the media instead of the bare link, in posts, text posts and comments. Pure Java for unit tests.
 */
public final class RAllMediaLinks {
    private RAllMediaLinks() {}

    public static final class Media {
        /** Displayable image or GIF URL (null when only {@link #mp4} exists). */
        public String url;
        /** Looping MP4 for animated media that has no GIF (e.g. imgur .gifv). */
        public String mp4;
        /** Still image to show before an mp4 plays. */
        public String poster;
        public boolean animated;
        public int width;
        public int height;
        /** Identity used to match the same media in links and media_metadata. */
        public String key;
        /** Where it comes from, for the per-source switches: one of the SOURCE_* constants. */
        public String source = SOURCE_OTHER;
        /** For YouTube / Instagram: the link to open on tap (they are previews, not played inline). */
        public String openUrl;
        /** True for a text-only link card (Instagram has no public preview image). */
        public boolean card;
    }

    /** Images and GIFs hosted by Reddit (i.redd.it, preview.redd.it, uploads in comments). */
    public static final String SOURCE_REDDIT = "reddit";
    /** Giphy, imgur and direct image links on other sites. */
    public static final String SOURCE_OTHER = "other";
    public static final String SOURCE_YOUTUBE = "youtube";
    public static final String SOURCE_INSTAGRAM = "instagram";

    private static final Pattern YOUTUBE = Pattern.compile(
        "(?i)^https?://(?:www\\.|m\\.|music\\.)?(?:youtube\\.com/(?:watch\\?(?:[^#]*&)?v=|shorts/|live/|embed/)|youtu\\.be/)"
            + "([A-Za-z0-9_-]{11})(?![A-Za-z0-9_-])");
    private static final Pattern INSTAGRAM = Pattern.compile(
        "(?i)^https?://(?:www\\.)?instagram\\.com/(?:[A-Za-z0-9_.]+/)?(p|reels?|tv)/([A-Za-z0-9_-]+)");

    /**
     * Previews for comment / text-post links that aren't media files: a YouTube thumbnail or an Instagram link
     * card. Kept out of {@link #fromLink} so link posts and tapped links keep opening normally.
     */
    public static Media embedPreview(String url) {
        if (url == null) return null;
        String clean = url.replace("&amp;", "&");
        Matcher y = YOUTUBE.matcher(clean);
        if (y.find()) {
            Media m = new Media();
            m.key = "youtube:" + y.group(1);
            m.url = "https://i.ytimg.com/vi/" + y.group(1) + "/hqdefault.jpg";
            m.width = 480;
            m.height = 360;
            m.openUrl = clean;
            m.source = SOURCE_YOUTUBE;
            return m;
        }
        Matcher i = INSTAGRAM.matcher(clean);
        if (i.find()) {
            Media m = new Media();
            m.key = "instagram:" + i.group(2);
            m.openUrl = clean;
            m.card = true;
            m.source = SOURCE_INSTAGRAM;
            return m;
        }
        return null;
    }

    /** The media whose source is in {@code enabled}, in order. */
    public static List<Media> filterBySource(List<Media> media, Set<String> enabled) {
        List<Media> out = new ArrayList<>();
        if (media == null || enabled == null) return out;
        for (Media m : media) if (enabled.contains(m.source)) out.add(m);
        return out;
    }

    /** Source of a media URL: Reddit's own image hosts, or another site. */
    static String sourceOf(String url) {
        String hp = hostPath(url);
        return hp.startsWith("i.redd.it/") || hp.startsWith("preview.redd.it/")
            || hp.startsWith("external-preview.redd.it/") ? SOURCE_REDDIT : SOURCE_OTHER;
    }

    private static final Pattern URL_IN_TEXT = Pattern.compile("https?://[^\\s)\\]<>\"]+");
    private static final Pattern GIPHY_MEDIA = Pattern.compile("(?i)https?://(?:media\\d*|i)\\.giphy\\.com/media/(?:v1\\.[^/]+/)?([A-Za-z0-9]+)/");
    private static final Pattern GIPHY_PAGE = Pattern.compile("(?i)https?://(?:www\\.)?giphy\\.com/(?:gifs|embed|stickers)/(?:[^/?#]*-)?([A-Za-z0-9]+)(?:[/?#].*)?$");

    /** Lowercase path without query, e.g. "preview.redd.it/abc.png". */
    static String hostPath(String url) {
        return rawHostPath(url).toLowerCase(Locale.US);
    }

    /** Like {@link #hostPath} but keeps case (imgur ids are case-sensitive). */
    private static String rawHostPath(String url) {
        if (url == null) return "";
        String u = url.replaceFirst("(?i)^https?://", "");
        int q = u.indexOf('?');
        if (q >= 0) u = u.substring(0, q);
        int h = u.indexOf('#');
        if (h >= 0) u = u.substring(0, h);
        return u;
    }

    private static String query(String url) {
        int q = url == null ? -1 : url.indexOf('?');
        return q < 0 ? "" : url.substring(q + 1).toLowerCase(Locale.US);
    }

    private static String fileId(String hostPath) {
        int slash = hostPath.lastIndexOf('/');
        String name = slash >= 0 ? hostPath.substring(slash + 1) : hostPath;
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }

    private static String ext(String hostPath) {
        int slash = hostPath.lastIndexOf('/');
        String name = slash >= 0 ? hostPath.substring(slash + 1) : hostPath;
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(dot + 1) : "";
    }

    /** True for a URL that serves an animated GIF (Reddit previews with format=png/jpg are stills). */
    public static boolean isGif(String url) {
        if (url == null) return false;
        String hp = hostPath(url);
        if (!hp.endsWith(".gif")) return false;
        String q = query(url);
        return !(q.contains("format=png") || q.contains("format=jpg") || q.contains("format=pjpg")
            || q.contains("format=mp4"));
    }

    /** Key that identifies a media item across links and media_metadata ids. */
    public static String keyOf(String url) {
        if (url == null) return null;
        Media embed = embedPreview(url);
        if (embed != null) return embed.key;
        Matcher g = GIPHY_MEDIA.matcher(url);
        if (g.find()) return "giphy:" + g.group(1).toLowerCase(Locale.US);
        g = GIPHY_PAGE.matcher(url);
        if (g.find()) return "giphy:" + g.group(1).toLowerCase(Locale.US);
        String hp = hostPath(url);
        if (hp.startsWith("i.redd.it/") || hp.startsWith("preview.redd.it/") || hp.startsWith("external-preview.redd.it/")
            || hp.startsWith("i.imgur.com/") || hp.startsWith("imgur.com/")) {
            return fileId(hp).toLowerCase(Locale.US);
        }
        return hp;
    }

    /** Media for a direct link, or null when the link isn't a recognised image/GIF/video host. */
    public static Media fromLink(String url) {
        if (url == null || url.isEmpty()) return null;
        String clean = url.replace("&amp;", "&");
        String hp = hostPath(clean);
        String e = ext(hp);
        Media m = new Media();
        m.key = keyOf(clean);
        m.source = sourceOf(clean);

        String giphyId = null;
        Matcher g = GIPHY_MEDIA.matcher(clean);
        if (g.find()) {
            giphyId = g.group(1);
        } else {
            Matcher gp = GIPHY_PAGE.matcher(clean);
            if (gp.find()) giphyId = gp.group(1);
        }
        if (giphyId != null) {
            String id = giphyId;
            m.url = "https://media.giphy.com/media/" + id + "/giphy.gif";
            m.mp4 = "https://media.giphy.com/media/" + id + "/giphy.mp4";
            m.animated = true;
            return m;
        }
        if (hp.startsWith("i.imgur.com/")) {
            String id = fileId(rawHostPath(clean));
            if (e.equals("gifv") || e.equals("mp4")) {
                m.mp4 = "https://i.imgur.com/" + id + ".mp4";
                m.poster = "https://i.imgur.com/" + id + ".jpg";
                m.animated = true;
                return m;
            }
            if (e.equals("gif")) {
                m.url = "https://i.imgur.com/" + id + ".gif";
                m.mp4 = "https://i.imgur.com/" + id + ".mp4";
                m.animated = true;
                return m;
            }
            if (e.matches("jpe?g|png|webp")) {
                m.url = clean;
                return m;
            }
            return null;
        }
        boolean redditImageHost = hp.startsWith("i.redd.it/") || hp.startsWith("preview.redd.it/")
            || hp.startsWith("external-preview.redd.it/");
        if (redditImageHost && e.matches("jpe?g|png|webp|gif")) {
            m.url = clean;
            m.animated = isGif(clean);
            return m;
        }
        if (e.matches("jpe?g|png|webp|gif") && !hp.contains("reddit.com/")) {
            m.url = clean;
            m.animated = isGif(clean);
            return m;
        }
        return null;
    }

    /** Media links (and YouTube / Instagram previews) found in plain/markdown text, in order, without duplicates. */
    public static List<Media> fromText(String text) {
        List<Media> out = new ArrayList<>();
        if (text == null) return out;
        Matcher m = URL_IN_TEXT.matcher(text);
        while (m.find()) {
            Media media = fromLink(m.group());
            if (media == null) media = embedPreview(m.group());
            if (media != null && !containsKey(out, media.key)) out.add(media);
        }
        return out;
    }

    public static boolean containsKey(List<Media> list, String key) {
        if (key == null) return false;
        for (Media m : list) if (key.equals(m.key)) return true;
        return false;
    }

    /** Key for a media_metadata id ("abc123", or "giphy|abc|downsized"). */
    public static String keyOfMetadataId(String id) {
        if (id == null) return null;
        if (id.startsWith("giphy|")) {
            String[] parts = id.split("\\|");
            return parts.length > 1 ? "giphy:" + parts[1].toLowerCase(Locale.US) : id;
        }
        return id.toLowerCase(Locale.US);
    }
}
