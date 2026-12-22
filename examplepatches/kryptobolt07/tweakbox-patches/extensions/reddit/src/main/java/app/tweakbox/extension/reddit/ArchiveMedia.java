package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Converts the media of an archive record (Reddit's public JSON shape: {@code preview}, {@code media_metadata},
 * {@code gallery_data}, {@code secure_media}, {@code crosspost_parent_list}) into the exact GraphQL objects Reddit's
 * app reads: feed media cells, a post's {@code Media}, {@code gallery} and {@code thumbnail}, and the
 * {@code richtextMedia} assets and richtext elements of post and comment bodies.
 *
 * <p>Pure: no network and no Android types, so every shape is checked in JVM tests.
 */
final class ArchiveMedia {
    private ArchiveMedia() {}

    private static final DateTimeFormatter ISO = DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSxx", Locale.ROOT).withZone(ZoneOffset.UTC);
    /** Reddit's still-image sizes, by the widths its preview service produces. */
    static final String[][] STILL_SIZES = {
            {"small", "108"}, {"medium", "216"}, {"large", "320"}, {"xlarge", "640"},
            {"xxlarge", "960"}, {"xxxlarge", "1080"}};
    /** The two extra sizes of {@code StillMedia}; archives do not keep them, so the next larger size stands in. */
    private static final String[][] STILL_EXTRA = {{"midlarge480", "480"}, {"xlargePlus720", "720"}};
    private static final int FEED_WIDTH = 1080;

    /** What a post shows, decided the way Reddit decides its own cards; {@link #GIF} is an animated image. */
    enum Kind { TEXT, IMAGE, GIF, GALLERY, VIDEO, EMBED, LINK }

    /** One image: url, width, height. */
    static final class Image {
        final String url;
        final int width, height;

        Image(String url, int width, int height) {
            this.url = url;
            this.width = Math.max(1, width);
            this.height = Math.max(1, height);
        }
    }

    /** A Reddit-hosted video: stream urls, size in pixels, length in seconds, and whether it loops like a gif. */
    static final class Video {
        final String dash, hls, fallback, scrubber;
        final int width, height, duration;
        final boolean gif;

        Video(String dash, String hls, String fallback, String scrubber, int width, int height, int duration,
              boolean gif) {
            this.dash = dash;
            this.hls = hls;
            this.fallback = fallback;
            this.scrubber = scrubber;
            this.width = Math.max(1, width);
            this.height = Math.max(1, height);
            this.duration = Math.max(0, duration);
            this.gif = gif;
        }
    }

    /** One gallery page, or one image of a body: the id Reddit refers to it by, its type and its sizes. */
    static final class Page {
        final String id, mime;
        final boolean animated;
        /** The full image: its canonical url and its real size. */
        final Image source;
        /** The resized copies, smallest first. */
        final List<Image> sizes;
        /** The page's entry in {@code gallery_data}, or {@code null} outside galleries. */
        final JSONObject ref;
        /** Reddit's blurred copies of the page (NSFW or spoiler), smallest first; empty when it has none. */
        final List<Image> blurred;

        Page(String id, String mime, boolean animated, Image source, List<Image> sizes, JSONObject ref) {
            this(id, mime, animated, source, sizes, ref, Collections.<Image>emptyList());
        }

        Page(String id, String mime, boolean animated, Image source, List<Image> sizes, JSONObject ref,
             List<Image> blurred) {
            this.id = id;
            this.mime = mime;
            this.animated = animated;
            this.source = source;
            this.sizes = sizes;
            this.ref = ref;
            this.blurred = blurred;
        }
    }

    // ---- Small helpers ----------------------------------------------------------------------------------------------

    /** An http(s) url with HTML escapes undone, as archives store them ({@code &amp;}); otherwise {@code null}. */
    static String url(String raw) {
        if (raw == null) return null;
        String value = raw.trim().replace("&amp;", "&");
        return value.startsWith("https://") || value.startsWith("http://") ? value : null;
    }

    static Object orNull(Object value) {
        return value == null ? JSONObject.NULL : value;
    }

    static String text(JSONObject record, String key) {
        if (record == null || record.isNull(key)) return null;
        String value = record.optString(key, "").trim();
        return value.isEmpty() || "null".equals(value) ? null : value;
    }

    static String host(String link) {
        if (link == null) return "";
        int start = link.indexOf("://") + 3;
        int end = link.length();
        for (char stop : new char[]{'/', '?', '#'}) {
            int at = link.indexOf(stop, start);
            if (at >= 0 && at < end) end = at;
        }
        String host = link.substring(Math.min(start, end), end).toLowerCase(Locale.ROOT);
        int port = host.indexOf(':');
        if (port >= 0) host = host.substring(0, port);
        return host.startsWith("www.") ? host.substring(4) : host;
    }

    /** The path of a url without query or fragment, original case. */
    static String path(String link) {
        if (link == null) return "";
        int start = link.indexOf("://") + 3;
        int slash = link.indexOf('/', start);
        if (slash < 0) return "";
        int end = link.length();
        for (char stop : new char[]{'?', '#'}) {
            int at = link.indexOf(stop, slash);
            if (at >= 0 && at < end) end = at;
        }
        return link.substring(slash, end);
    }

    private static String extension(String link) {
        String path = path(link).toLowerCase(Locale.ROOT);
        int dot = path.lastIndexOf('.');
        return dot < 0 || dot < path.lastIndexOf('/') ? "" : path.substring(dot + 1);
    }

    private static boolean redditHost(String host) {
        return host.equals("reddit.com") || host.endsWith(".reddit.com") || host.equals("redd.it");
    }

    private static boolean imgurHost(String host) {
        return host.equals("imgur.com") || host.endsWith(".imgur.com");
    }

    private static String bare(String id) {
        if (id == null) return null;
        String value = id.trim().toLowerCase(Locale.ROOT);
        if (value.startsWith("t3_")) value = value.substring(3);
        return value.isEmpty() ? null : value;
    }

    private static String cellId(String type, String fullname) {
        return Base64.getEncoder().encodeToString((type + "-" + fullname).getBytes(StandardCharsets.UTF_8));
    }

    static boolean valid(JSONObject entry) {
        return "valid".equalsIgnoreCase(entry.optString("status", "valid"));
    }

    // ---- Image sizes ------------------------------------------------------------------------------------------------

    /** The first preview image of a record. */
    private static JSONObject firstPreview(JSONObject post) {
        JSONObject preview = post.optJSONObject("preview");
        JSONArray images = preview == null ? null : preview.optJSONArray("images");
        return images == null || images.length() == 0 ? null : images.optJSONObject(0);
    }

    /** All sizes of a {@code {source, resolutions[]}} holder, smallest first, source last. */
    static List<Image> sizes(JSONObject holder) {
        List<Image> sizes = new ArrayList<>();
        if (holder == null) return sizes;
        JSONArray resolutions = holder.optJSONArray("resolutions");
        for (int i = 0; resolutions != null && i < resolutions.length(); i++) {
            JSONObject size = resolutions.optJSONObject(i);
            String link = size == null ? null : url(size.optString("url"));
            if (link != null) sizes.add(new Image(link, size.optInt("width"), size.optInt("height")));
        }
        JSONObject source = holder.optJSONObject("source");
        String link = source == null ? null : url(source.optString("url"));
        if (link != null) sizes.add(new Image(link, source.optInt("width"), source.optInt("height")));
        return sizes;
    }

    /** The size Reddit's feed uses: the widest at most 1080 px, else the smallest. */
    static Image feedSize(List<Image> sizes) {
        Image best = null;
        for (Image size : sizes) {
            if (size.width <= FEED_WIDTH && (best == null || size.width > best.width)) best = size;
        }
        return best != null ? best : sizes.isEmpty() ? null : sizes.get(0);
    }

    static Image exact(List<Image> sizes, int width) {
        Image match = null;
        for (Image size : sizes) if (size.width == width) match = size;
        return match;
    }

    private static Image atLeast(List<Image> sizes, int width) {
        Image best = null;
        for (Image size : sizes) if (size.width >= width && (best == null || size.width < best.width)) best = size;
        return best;
    }

    /** An image whose size the record does not give: the preview's source size, else the thumbnail's proportions. */
    private static Image guessed(JSONObject post, String link) {
        JSONObject source = firstPreview(post) == null ? null : firstPreview(post).optJSONObject("source");
        if (source != null && source.optInt("width") > 0 && source.optInt("height") > 0) {
            return new Image(link, source.optInt("width"), source.optInt("height"));
        }
        int tw = post.optInt("thumbnail_width"), th = post.optInt("thumbnail_height");
        if (tw > 0 && th > 0) return new Image(link, FEED_WIDTH, Math.round(FEED_WIDTH * (th / (float) tw)));
        return new Image(link, FEED_WIDTH, FEED_WIDTH);
    }

    // ---- Classification ---------------------------------------------------------------------------------------------

    /**
     * The record whose media a post shows: the post itself, or for a crosspost with no media of its own (its
     * {@code url} is the original's page) the first of {@code crosspost_parent_list}.
     */
    static JSONObject effective(JSONObject post) {
        JSONArray parents = post.optJSONArray("crosspost_parent_list");
        JSONObject parent = parents == null ? null : parents.optJSONObject(0);
        if (parent == null) return post;
        Kind own = kindOf(post);
        String link = url(post.optString("url"));
        boolean pointsAtPost = link != null && redditHost(host(link)) && path(link).contains("/comments/");
        if (own != Kind.TEXT && !(own == Kind.LINK && pointsAtPost)) return post;
        return kindOf(parent) == Kind.TEXT ? post : parent;
    }

    static Kind kind(JSONObject post) {
        return kindOf(effective(post));
    }

    private static Kind kindOf(JSONObject post) {
        if (ArchiveGallery.pages(post) != null) return Kind.GALLERY;
        if (video(post) != null) return Kind.VIDEO;
        Animated animated = animated(post);
        if (animated != null && animated.hasMp4()) return Kind.GIF;
        if (oembed(post) != null) return Kind.EMBED;
        if (animated != null) return Kind.GIF;
        String link = url(post.optString("url"));
        boolean self = isSelf(post);
        if (!self && !stillsOf(post).isEmpty()
                && (directImage(link) || "image".equals(post.optString("post_hint")))) return Kind.IMAGE;
        if (!self && link != null && !link.contains("/comments/" + bare(post.optString("id")))) return Kind.LINK;
        return Kind.TEXT;
    }

    private static boolean isSelf(JSONObject post) {
        return post.optBoolean("is_self") || post.optString("domain", "").startsWith("self.");
    }

    private static boolean directImage(String link) {
        if (link == null) return false;
        String host = host(link);
        if (host.equals("i.redd.it") || host.equals("preview.redd.it") || host.equals("external-preview.redd.it")) {
            return true;
        }
        String ext = extension(link);
        return ext.equals("jpg") || ext.equals("jpeg") || ext.equals("png") || ext.equals("webp");
    }

    // ---- Stills -----------------------------------------------------------------------------------------------------

    /**
     * The best stills of a post, smallest first, the full image last: the archived preview, else the original image
     * itself, else the embed's thumbnail, else the post's thumbnail. Empty when the record keeps no picture at all.
     */
    static List<Image> stills(JSONObject post) {
        return stillsOf(effective(post));
    }

    private static List<Image> stillsOf(JSONObject post) {
        List<Image> sizes = sizes(firstPreview(post));
        if (!sizes.isEmpty()) return sizes;
        String link = url(post.optString("url"));
        if (!isSelf(post) && directImage(link)) return Collections.singletonList(guessed(post, link));
        JSONObject embed = oembed(post);
        String thumb = embed == null ? null : url(embed.optString("thumbnail_url"));
        if (thumb != null) {
            return Collections.singletonList(new Image(thumb, embed.optInt("thumbnail_width", 480),
                    embed.optInt("thumbnail_height", 360)));
        }
        Image small = thumbnailImage(post);
        return small == null ? Collections.<Image>emptyList() : Collections.singletonList(small);
    }

    private static Image thumbnailImage(JSONObject post) {
        String thumb = url(post.optString("thumbnail"));
        if (thumb == null) return null;
        return new Image(thumb, post.optInt("thumbnail_width", 140), post.optInt("thumbnail_height", 140));
    }

    /**
     * Reddit's own blurred copies of a post's preview ({@code variants.obfuscated}, older records
     * {@code variants.nsfw}), smallest first. They are signed urls, so they cannot be made from the plain ones.
     */
    static List<Image> blurred(JSONObject post) {
        JSONObject preview = firstPreview(effective(post));
        JSONObject variants = preview == null ? null : preview.optJSONObject("variants");
        if (variants == null) return Collections.emptyList();
        JSONObject holder = variants.optJSONObject("obfuscated");
        if (holder == null) holder = variants.optJSONObject("nsfw");
        return sizes(holder);
    }

    /** The blurred copy closest in width to {@code image}, else no preview. */
    private static String blurredPath(Image image, List<Image> blurred) {
        Image best = null;
        if (blurred != null) {
            for (Image size : blurred) {
                if (best == null || Math.abs(size.width - image.width) < Math.abs(best.width - image.width)) best = size;
            }
        }
        return best != null ? best.url : null;
    }

    private static JSONObject cellMedia(Image image, List<Image> variants) throws JSONException {
        boolean obfuscated = !variants.isEmpty();
        // Reddit loads obfuscatedPath whenever isObfuscated is set: a null path is its "can't load" state.
        return new JSONObject()
                .put("__typename", "CellMediaSource")
                .put("isObfuscated", obfuscated)
                .put("obfuscatedPath", obfuscated ? blurredPath(image, variants) : JSONObject.NULL)
                .put("path", image.url)
                .put("size", new JSONObject().put("height", image.height).put("width", image.width));
    }

    static JSONObject mediaSource(Image image) throws JSONException {
        return new JSONObject()
                .put("__typename", "MediaSource")
                .put("dimensions", new JSONObject().put("height", image.height).put("width", image.width))
                .put("url", image.url);
    }

    /** Reddit's {@code StillMedia}: every named size the record has, others null. */
    static JSONObject still(List<Image> sizes, boolean withAlt) throws JSONException {
        JSONObject still = new JSONObject().put("__typename", "StillMedia");
        if (withAlt) still.put("altText", JSONObject.NULL);
        for (String[] named : STILL_SIZES) {
            Image match = exact(sizes, Integer.parseInt(named[1]));
            still.put(named[0], match == null ? JSONObject.NULL : mediaSource(match));
        }
        if (withAlt) {
            for (String[] named : STILL_EXTRA) {
                Image match = atLeast(sizes, Integer.parseInt(named[1]));
                still.put(named[0], match == null ? JSONObject.NULL : mediaSource(match));
            }
            Image source = sizes.isEmpty() ? null : sizes.get(sizes.size() - 1);
            still.put("source", source == null ? JSONObject.NULL : mediaSource(source));
        } else {
            still.put("source", JSONObject.NULL);
        }
        return still;
    }

    /**
     * Reddit's {@code obfuscated_still}: the blurred copies the post page shows when the account blurs NSFW media or
     * the post is a spoiler. Reddit has no blurred variant without a {@code source}.
     */
    static JSONObject obfuscatedStill(List<Image> blurred) throws JSONException {
        JSONObject still = still(blurred, false);
        if (!blurred.isEmpty()) still.put("source", mediaSource(blurred.get(blurred.size() - 1)));
        return still;
    }

    /** The post's {@code thumbnail} {@code MediaSource}: the archived thumbnail, else the smallest preview. */
    static Object thumbnail(JSONObject post) throws JSONException {
        Image small = thumbnailImage(post);
        if (small == null && !post.optBoolean("over_18") && !post.optBoolean("spoiler")) {
            Image smallest = null;
            for (Image size : sizes(firstPreview(effective(post)))) {
                if (smallest == null || size.width < smallest.width) smallest = size;
            }
            small = smallest;
        }
        return small == null ? JSONObject.NULL : mediaSource(small);
    }

    // ---- Videos -----------------------------------------------------------------------------------------------------

    /**
     * The Reddit-hosted video of a post, or {@code null}. Missing stream urls are rebuilt from the {@code v.redd.it}
     * id, so a post whose record lost {@code secure_media} still plays whatever Reddit still hosts.
     */
    static Video video(JSONObject post) {
        JSONObject found = null;
        for (String key : new String[]{"secure_media", "media"}) {
            JSONObject media = post.optJSONObject(key);
            JSONObject video = media == null ? null : media.optJSONObject("reddit_video");
            if (video != null) {
                found = video;
                break;
            }
        }
        String link = url(post.optString("url"));
        String dash = found == null ? null : url(found.optString("dash_url"));
        String hls = found == null ? null : url(found.optString("hls_url"));
        String fallback = found == null ? null : url(found.optString("fallback_url"));
        String id = null;
        for (String candidate : new String[]{dash, hls, fallback, link}) {
            if (candidate != null && host(candidate).equals("v.redd.it")) {
                String segment = path(candidate).replaceFirst("^/", "");
                int slash = segment.indexOf('/');
                id = slash < 0 ? segment : segment.substring(0, slash);
                if (!id.isEmpty()) break;
                id = null;
            }
        }
        if (found == null && id == null) return null;
        if (dash == null && id != null) dash = "https://v.redd.it/" + id + "/DASHPlaylist.mpd";
        if (hls == null && id != null) hls = "https://v.redd.it/" + id + "/HLSPlaylist.m3u8";
        if (dash == null) return null;
        int width = found == null ? 0 : found.optInt("width");
        int height = found == null ? 0 : found.optInt("height");
        if (width <= 0 || height <= 0) {
            Image guess = guessed(post, dash);
            width = guess.width;
            height = guess.height;
        }
        return new Video(dash, hls, fallback, found == null ? null : url(found.optString("scrubber_media_url")),
                width, height, found == null ? 0 : found.optInt("duration"),
                found != null && found.optBoolean("is_gif"));
    }

    // ---- Animated images --------------------------------------------------------------------------------------------

    /** The mp4 and gif renditions of an animated image, each smallest first with the source last. */
    static final class Animated {
        final List<Image> mp4, gif;

        Animated(List<Image> mp4, List<Image> gif) {
            this.mp4 = mp4;
            this.gif = gif;
        }

        boolean hasMp4() {
            return !mp4.isEmpty();
        }
    }

    /**
     * The animated renditions of a post: the preview's {@code variants}, the {@code reddit_video_preview} mp4, an
     * imgur {@code .gifv} as its {@code .mp4}, or a plain {@code .gif} link. {@code null} when it is not animated.
     */
    static Animated animated(JSONObject post) {
        if (isSelf(post)) return null;
        JSONObject image = firstPreview(post);
        JSONObject variants = image == null ? null : image.optJSONObject("variants");
        List<Image> mp4 = sizes(variants == null ? null : variants.optJSONObject("mp4"));
        List<Image> gif = sizes(variants == null ? null : variants.optJSONObject("gif"));
        String link = url(post.optString("url"));
        String ext = extension(link);
        if (mp4.isEmpty()) {
            JSONObject preview = post.optJSONObject("preview");
            JSONObject clip = preview == null ? null : preview.optJSONObject("reddit_video_preview");
            String clipUrl = clip == null ? null : url(clip.optString("fallback_url"));
            if (clipUrl != null) {
                mp4 = Collections.singletonList(new Image(clipUrl, clip.optInt("width"), clip.optInt("height")));
            } else if (link != null && (ext.equals("gifv") || (imgurHost(host(link)) && ext.equals("gif")))) {
                mp4 = Collections.singletonList(guessed(post, link.replaceFirst("\\.[A-Za-z0-9]+(?=$|[?#])", ".mp4")));
            }
        }
        if (gif.isEmpty() && link != null && ext.equals("gif")) {
            gif = Collections.singletonList(guessed(post, link));
        }
        return mp4.isEmpty() && gif.isEmpty() ? null : new Animated(mp4, gif);
    }

    private static JSONObject animatedJson(Animated animated) throws JSONException {
        JSONObject json = new JSONObject().put("__typename", "AnimatedMedia");
        for (String format : new String[]{"mp4", "gif"}) {
            List<Image> sizes = "mp4".equals(format) ? animated.mp4 : animated.gif;
            for (String[] named : STILL_SIZES) {
                Image match = exact(sizes, Integer.parseInt(named[1]));
                json.put(format + "_" + named[0], match == null ? JSONObject.NULL : mediaSource(match));
            }
            json.put(format + "_source", sizes.isEmpty() ? JSONObject.NULL : mediaSource(sizes.get(sizes.size() - 1)));
        }
        return json;
    }

    // ---- Embeds -----------------------------------------------------------------------------------------------------

    /** The {@code oembed} block of an embedded player that has something to show, else {@code null}. */
    static JSONObject oembed(JSONObject post) {
        for (String key : new String[]{"secure_media", "media"}) {
            JSONObject media = post.optJSONObject(key);
            JSONObject oembed = media == null ? null : media.optJSONObject("oembed");
            if (oembed == null || (text(oembed, "html") == null && text(oembed, "provider_name") == null)) continue;
            boolean picture = url(oembed.optString("thumbnail_url")) != null
                    || !sizes(firstPreview(post)).isEmpty();
            if (picture) return oembed;
        }
        return null;
    }

    static boolean youtube(JSONObject post) {
        JSONObject oembed = oembed(post);
        if (oembed != null && "youtube".equalsIgnoreCase(oembed.optString("provider_name"))) return true;
        String host = host(url(post.optString("url")));
        return host.equals("youtube.com") || host.endsWith(".youtube.com") || host.equals("youtu.be");
    }

    // ---- Post media -------------------------------------------------------------------------------------------------

    /**
     * A post's {@code media} as {@code PostsByIds} sends it: {@code NULL} for text and galleries (they carry
     * {@code gallery} instead) and for links with no picture at all.
     */
    static Object media(JSONObject post) throws JSONException {
        JSONObject shown = effective(post);
        Kind kind = kindOf(shown);
        if (kind == Kind.TEXT || kind == Kind.GALLERY) return JSONObject.NULL;
        List<Image> sizes = stills(shown);
        if (sizes.isEmpty() && kind == Kind.LINK) return JSONObject.NULL;
        JSONObject media = new JSONObject()
                .put("__typename", "Media")
                .put("animated", JSONObject.NULL)
                .put("download", JSONObject.NULL)
                .put("obfuscated_still", obfuscatedStill(blurred(post)))
                .put("packagedMedia", JSONObject.NULL)
                .put("still", linkStill(kind, sizes))
                .put("streaming", JSONObject.NULL)
                .put("typeHint", kind == Kind.VIDEO ? "VIDEO" : kind == Kind.EMBED ? "EMBED"
                        : kind == Kind.LINK ? "LINK" : "IMAGE")
                .put("video", JSONObject.NULL);
        if (kind == Kind.VIDEO) {
            Video video = video(shown);
            media.put("streaming", new JSONObject()
                    .put("__typename", "StreamingMedia")
                    .put("dashUrl", video.dash)
                    .put("dimensions", new JSONObject().put("height", video.height).put("width", video.width))
                    .put("duration", video.duration)
                    .put("hlsUrl", orNull(video.hls))
                    .put("isGif", video.gif)
                    .put("scrubberMediaUrl", orNull(video.scrubber)));
        } else if (kind == Kind.GIF) {
            media.put("animated", animatedJson(animated(shown)));
        } else if (kind == Kind.EMBED) {
            JSONObject oembed = oembed(shown);
            media.put("video", new JSONObject()
                    .put("__typename", "VideoMedia")
                    .put("attribution", new JSONObject()
                            .put("authorName", orNull(text(oembed, "author_name")))
                            .put("authorUrl", orNull(url(oembed.optString("author_url"))))
                            .put("description", JSONObject.NULL)
                            .put("providerName", orNull(text(oembed, "provider_name")))
                            .put("providerUrl", orNull(url(oembed.optString("provider_url"))))
                            .put("title", orNull(text(oembed, "title"))))
                    .put("dimensions", new JSONObject().put("height", oembed.optInt("height"))
                            .put("width", oembed.optInt("width")))
                    .put("embedHtml", orNull(text(oembed, "html")))
                    .put("url", orNull(ownOrShownLink(post, shown))));
        }
        return media;
    }

    /** A link's thumbnail is its one small square picture, so it is the {@code small} still as well as the source. */
    private static JSONObject linkStill(Kind kind, List<Image> sizes) throws JSONException {
        JSONObject still = still(sizes, true);
        if (kind == Kind.LINK && sizes.size() == 1 && still.isNull("small")) {
            still.put("small", mediaSource(sizes.get(0)));
        }
        return still;
    }

    // ---- Feed cells -------------------------------------------------------------------------------------------------

    /**
     * The feed media cell of a post ({@code ImageCell}, {@code GalleryCell}, {@code LegacyVideoCell},
     * {@code YoutubeCell} or {@code LinkCell}), or {@code null} for a text post.
     *
     * @param fullname     the post's {@code t3_} id, which the cell ids derive from
     * @param obfuscated   whether the feed blurs it (NSFW or spoiler)
     * @param subredditId  the community's {@code t5_} id for video cells, or {@code null}
     */
    static JSONObject cell(JSONObject post, String fullname, boolean obfuscated, String subredditId)
            throws JSONException {
        List<Image> variants = obfuscated ? blurred(post) : Collections.<Image>emptyList();
        if (obfuscated && variants.isEmpty() && kind(post) != Kind.GALLERY) return null;
        JSONObject shown = effective(post);
        switch (kindOf(shown)) {
            case GALLERY: {
                JSONArray pages = new JSONArray();
                int height = 0;
                for (Page page : ArchiveGallery.pages(shown)) {
                    Image size = feedSize(page.sizes.isEmpty() ? Collections.singletonList(page.source) : page.sizes);
                    if (pages.length() == 0) height = Math.round(size.height * (FEED_WIDTH / (float) size.width));
                    if (obfuscated && page.blurred.isEmpty()) return null;
                    pages.put(new JSONObject().put("__typename", "GalleryCellPage").put("image",
                            cellMedia(size, obfuscated ? page.blurred : variants)));
                }
                return new JSONObject()
                        .put("__typename", "GalleryCell")
                        .put("height", Math.max(1, Math.min(height, 1920)))
                        .put("id", cellId("GalleryCell", fullname))
                        .put("pages", pages);
            }
            case VIDEO: {
                Video video = video(shown);
                return videoCell(post, fullname, variants, subredditId, "DASH",
                        new Image(video.dash, video.width, video.height), video.gif, shown);
            }
            case GIF: {
                Animated animated = animated(shown);
                if (!animated.hasMp4()) return imageCell(feedSize(animated.gif), fullname, variants);
                return videoCell(post, fullname, variants, subredditId, "MP4", feedSize(animated.mp4), true,
                        shown);
            }
            case EMBED: {
                Image size = feedSize(stills(shown));
                JSONObject oembed = oembed(shown);
                String link = ownOrShownLink(post, shown);
                if (size == null || link == null) return null;
                if (!youtube(shown)) return imageCell(size, fullname, variants);
                return new JSONObject()
                        .put("__typename", "YoutubeCell")
                        .put("createdAt", iso(post.optLong("created_utc")))
                        .put("id", cellId("YoutubeCell", fullname))
                        .put("isAdPost", false)
                        .put("preview", cellMedia(size, variants))
                        .put("title", post.optString("title"))
                        .put("video", cellMedia(new Image(link, oembed.optInt("width"), oembed.optInt("height")),
                                variants));
            }
            case IMAGE:
                return imageCell(feedSize(stills(shown)), fullname, variants);
            case LINK: {
                String link = url(shown.optString("url"));
                List<Image> sizes = stills(shown);
                Image thumb = thumbnailImage(shown);
                Image shownImage = thumb != null ? thumb : feedSize(sizes);
                String domain = text(shown, "domain");
                return new JSONObject()
                        .put("__typename", "LinkCell")
                        .put("authorInfo", JSONObject.NULL)
                        .put("domain", domain != null ? domain : host(link))
                        .put("id", cellId("LinkCell", fullname))
                        .put("linkedComment", JSONObject.NULL)
                        .put("media", shownImage == null ? JSONObject.NULL : cellMedia(shownImage, variants))
                        .put("path", link);
            }
            default:
                return null;
        }
    }

    /** The post's own link, else its crosspost original's. */
    private static String ownOrShownLink(JSONObject post, JSONObject shown) {
        String own = url(post.optString("url"));
        return own != null && shown == post ? own : url(shown.optString("url"));
    }

    private static JSONObject imageCell(Image size, String fullname, List<Image> variants) throws JSONException {
        return new JSONObject()
                .put("__typename", "ImageCell")
                .put("id", cellId("ImageCell", fullname))
                .put("media", cellMedia(size, variants));
    }

    private static JSONObject videoCell(JSONObject post, String fullname, List<Image> variants, String subredditId,
                                        String type, Image stream, boolean gif, JSONObject shown)
            throws JSONException {
        Image preview = feedSize(stills(shown));
        return new JSONObject()
                .put("__typename", "LegacyVideoCell")
                .put("callToAction", "")
                .put("id", cellId("LegacyVideoCell", fullname))
                .put("isGif", gif)
                .put("media", cellMedia(stream, variants))
                .put("packagedMedia", JSONObject.NULL)
                .put("preview", preview == null ? JSONObject.NULL : cellMedia(preview, variants))
                .put("subredditId", orNull(subredditId))
                .put("subredditVisualName", post.optString("subreddit"))
                .put("title", post.optString("title"))
                .put("type", type)
                .put("videoIdentifier", bare(post.optString("id")));
    }

    private static String iso(long epochSeconds) {
        return ISO.format(Instant.ofEpochSecond(epochSeconds));
    }

}
