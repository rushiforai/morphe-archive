/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import androidx.annotation.Nullable;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hushpinterest.extension.pinterest.ads.ModelFields;
import app.hushpinterest.extension.pinterest.ads.ModuleItems;
import app.hushpinterest.extension.pinterest.privacy.PlainPinLinks;
import app.hushpinterest.extension.shared.Logger;

/** Resolves public media and metadata Pinterest already supplied with a pin, without inspecting a file. */
final class PinMedia {
    private PinMedia() {}

    /** A pin's, board's or person's id: digits only, thirty at most. Compiled once, not per check. */
    private static final Pattern NUMERIC_ID = Pattern.compile("[0-9]{1,30}");
    /** An idea pin's total_video_duration that isn't all zeros. */
    private static final Pattern SOME_DURATION = Pattern.compile(".*[1-9].*");
    /** An images map's width-only size key, such as 736x. */
    private static final Pattern SIZE_KEY = Pattern.compile("[1-9][0-9]{0,4}x");

    /** True when [id] is a numeric id the way Pinterest writes a pin's, a board's or a person's. */
    static boolean isNumericId(@Nullable String id) {
        return id != null && NUMERIC_ID.matcher(id).matches();
    }

    static Object field(Object model, String name) {
        if (model == null) return null;
        if (model instanceof Map<?, ?>) return ((Map<?, ?>) model).get(name);
        return ModelFields.read(ModelFields.of(model.getClass()), model, name);
    }

    static String id(Object pin) {
        // Download board keeps a loaded pin as its resolved media, which only a verified pin has.
        if (pin instanceof Resolution) return ((Resolution) pin).id;
        Object id = field(pin, "id");
        if (!(id instanceof String) || !isNumericId((String) id)) return null;
        // Boards and people also have numeric ids. A pin declares both media model fields,
        // even for an image whose videos field is null. A board cover can have images alone.
        if (pin instanceof Map<?, ?>) {
            Map<?, ?> fields = (Map<?, ?>) pin;
            if (!fields.containsKey("images") && !fields.containsKey("videos")) return null;
        } else if (!ModelFields.of(pin.getClass()).containsKey("images") ||
                !ModelFields.of(pin.getClass()).containsKey("videos")) return null;
        return (String) id;
    }

    static String pinUrl(Object pin) {
        String id = id(pin);
        return id == null ? null : "https://www.pinterest.com/pin/" + id + "/";
    }

    static URI webUri(String url) {
        if (url == null || url.length() > 16384 || !url.equals(url.trim())) return null;
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            if (!("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)) ||
                    uri.getHost() == null || uri.getRawUserInfo() != null || uri.getPort() == 0 ||
                    uri.getPort() < -1 || uri.getPort() > 65535) return null;
            return uri;
        } catch (URISyntaxException malformed) {
            return null;
        }
    }

    /**
     * True for Pinterest's own hosts: pin.it, any pinterest.com subdomain and the country sites
     * Pinterest claims. A host that only starts with "pinterest." (pinterest.evil.example) isn't
     * one, so a link there still leaves for the browser.
     */
    static boolean pinterestUri(URI uri) {
        String host = uri.getHost().toLowerCase(java.util.Locale.ROOT).replaceFirst("\\.$", "");
        return host.equals("pin.it") || host.endsWith(".pin.it") || host.endsWith(".pinterest.com") ||
                PlainPinLinks.pinterestSite(host);
    }

    static URI mediaUri(String url) {
        URI uri = webUri(url);
        if (uri == null || !"https".equalsIgnoreCase(uri.getScheme()) ||
                (uri.getPort() != -1 && uri.getPort() != 443)) return null;
        String host = uri.getHost().toLowerCase(java.util.Locale.ROOT);
        return host.equals("pinimg.com") || host.endsWith(".pinimg.com") ? uri : null;
    }

    static Source source(Object pin) {
        Resolution media = resolve(pin);
        return media == null ? null : media.source;
    }

    /**
     * Null means the model isn't a verified pin; a known pin can carry a specific refusal. A carousel
     * pin resolves to its cover, carrying its slides in {@link Resolution#parts}.
     */
    static Resolution resolve(Object pin) {
        if (pin instanceof Resolution) return (Resolution) pin;
        Resolution cover = cover(pin);
        if (cover == null) return null;
        List<Resolution> slides = slides(cover.id, pin);
        return slides.isEmpty() ? cover : new Resolution(cover, 0, 0, slides);
    }

    /**
     * What a download from a pin's closeup saves: the slide a carousel's closeup shows now, or the
     * cover when no closeup of it is on screen, else what {@link #resolve} gives.
     */
    static Resolution onScreen(Object pin) {
        Resolution media = resolve(pin);
        if (media == null || media.parts.isEmpty()) return media;
        int index = CarouselSlides.index(media.id);
        return index >= 0 && index < media.parts.size() ? media.parts.get(index) : media;
    }

    /** What a batch saves for a pin: every slide of a carousel, else its one media. Empty for no pin. */
    static List<Resolution> every(Object pin) {
        Resolution media = resolve(pin);
        if (media == null) return Collections.emptyList();
        return media.parts.isEmpty() ? Collections.singletonList(media) : media.parts;
    }

    /**
     * A carousel pin's slides, in the order its closeup shows them: each slot of carousel_data that
     * has a video list or a picture, the video first, numbered. A slot with neither isn't shown, so it
     * isn't a slide. Empty for fewer than two, since a carousel of one shows as a single pin.
     */
    private static List<Resolution> slides(String id, Object pin) {
        Object slots = field(field(pin, "carousel_data"), "carousel_slots");
        if (!(slots instanceof List<?>)) return Collections.emptyList();
        List<Resolution> found = new ArrayList<>();
        for (Object slot : (List<?>) slots) {
            Resolution slide = videoFrom(id, field(field(slot, "videos"), "video_list"));
            Object images = field(slot, "images");
            if (slide == null && pictured(images)) slide = imageFrom(id, images);
            if (slide != null) found.add(slide);
        }
        if (found.size() < 2) return Collections.emptyList();
        List<Resolution> numbered = new ArrayList<>(found.size());
        for (int at = 0; at < found.size(); at++) numbered.add(new Resolution(found.get(at), at + 1, found.size(), Collections.emptyList()));
        return Collections.unmodifiableList(numbered);
    }

    private static boolean pictured(Object images) {
        if (!(images instanceof Map<?, ?>)) return false;
        for (Object image : ((Map<?, ?>) images).values()) if (image != null) return true;
        return false;
    }

    /** A pin's own media, as a pin that isn't a carousel has it. Null when the model isn't a verified pin. */
    private static Resolution cover(Object pin) {
        String id = id(pin);
        if (id == null) return null;
        Resolution listed = videoFrom(id, field(field(pin, "videos"), "video_list"));
        if (listed != null && listed.source != null) return listed;
        // An idea pin keeps its video on its pages, or in a block on a page, not in videos (#45).
        Object story = field(pin, "story_pin_data");
        Resolution paged = pageVideo(id, story);
        if (paged != null && paged.source != null) return paged;
        if (listed != null) return listed;
        if (paged != null) return paged;
        // A video thumbnail is not the video the user asked to save.
        if (Boolean.TRUE.equals(field(pin, "is_video"))) return new Resolution(id, null, Refusal.MP4_MISSING, null, null);
        // A pin that says how long its pages run is a video even when none of them came with this model.
        Object duration = field(story, "total_video_duration");
        if (duration instanceof String && SOME_DURATION.matcher((String) duration).matches()) {
            return new Resolution(id, null, Refusal.MP4_MISSING, null, null);
        }
        return imageFrom(id, field(pin, "images"));
    }

    /** The best picture in an images map: a supplied original, else the widest uncropped size, else a refusal. */
    private static Resolution imageFrom(String id, Object images) {
        // Pinterest's web models name the original orig; the app's own image models read originals.
        String supplied = field(images, ORIGINAL) != null ? ORIGINAL : ORIGINALS;
        Object original = field(images, supplied);
        Object url = field(original, "url");
        Source source = sourceUrl(url, false);
        if (source != null && !isSizedUrl(source.url)) {
            return remembered(new Resolution(id, source, null, original, supplied));
        }
        // Pinterest's app asks its API for display sizes only, so a live pin seldom carries orig.
        // The largest uncropped size it did supply stands in, and downloads look for its original.
        // If orig/originals carries a sized rendition path, let wider display sizes in the map beat it.
        Object refused = original;
        Source largest = source;
        Object selected = source != null ? original : null;
        String size = source != null ? sizedKey(source.url) : null;
        int bound = source != null ? sizedWidth(source.url) : -1;
        int widest = -1;
        if (images instanceof Map<?, ?>) {
            // A size key bounds the width, so a wider key is never a smaller image. Keys with a
            // height too, such as 150x150, are crops of it.
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) images).entrySet()) {
                if (!(entry.getKey() instanceof String) || !SIZE_KEY.matcher((String) entry.getKey()).matches()) continue;
                String key = (String) entry.getKey();
                int width = Integer.parseInt(key.substring(0, key.length() - 1));
                // Without an original, the widest size Pinterest supplied explains a refusal.
                if (!(url instanceof String) && field(entry.getValue(), "url") instanceof String && width > widest) {
                    refused = entry.getValue();
                    widest = width;
                }
                Source candidate = sourceUrl(field(entry.getValue(), "url"), false);
                if (candidate == null || width <= bound) continue;
                largest = candidate;
                selected = entry.getValue();
                size = key;
                bound = width;
            }
        }
        if (largest != null) return remembered(new Resolution(id, largest, null, selected, size));
        Object link = field(refused, "url");
        Refusal refusal = !(link instanceof String) ? Refusal.IMAGE_MISSING
                : mediaUri((String) link) == null ? Refusal.PUBLIC_LINK : Refusal.IMAGE_TYPE;
        return new Resolution(id, null, refusal, refused, null);
    }

    /**
     * The best video in a video_list: the largest picture among its MP4 files and HLS streams, else a
     * refusal naming what was offered. Null when there's no list or it's empty.
     *
     * <p>Pinterest's app asks for HLS streams and HEVC MP4 tiers side by side, and a pin often gets
     * only a small MP4 tier next to a 720p stream (#58), so size decides first and the kind of file
     * only breaks a tie. At the same size an MP4 wins over a stream, since Android's Downloads
     * fetches it whole without HushPinterest joining parts, and then H.264 wins over HEVC and AV1,
     * since it plays in every gallery and on any computer. Last, the higher MP4 tier wins.
     *
     * <p>Pinterest gives every HEVC MP4 tier the source's width and height, so the 360 px tier says
     * 720x1280 like the rest (#58, seen on 14.46.0). The tier's file name holds its real width
     * ({@code _360w_t1.mp4}), and {@link #videoArea} reads it from there.
     */
    private static Resolution videoFrom(String id, Object videoList) {
        if (!(videoList instanceof Map<?, ?>)) return null;
        // A sorted copy makes equal-size alternatives deterministic across model map types.
        TreeMap<String, Object> videos = new TreeMap<>();
        for (Map.Entry<?, ?> entry : ((Map<?, ?>) videoList).entrySet()) {
            if (entry.getKey() instanceof String) videos.put((String) entry.getKey(), entry.getValue());
        }
        Source best = null;
        Object selected = null, unsupported = null;
        String chosenKey = null;
        double largest = -1;
        int bestCodec = Integer.MAX_VALUE;
        int bestTier = -1;
        double largestUnsupported = -1;
        boolean adaptive = false;
        for (Map.Entry<String, Object> entry : videos.entrySet()) {
            Object video = entry.getValue();
            double area = videoArea(video);
            URI supplied = field(video, "url") instanceof String ? mediaUri((String) field(video, "url")) : null;
            if (supplied != null && supplied.getPath() != null) {
                String path = supplied.getPath().toLowerCase(java.util.Locale.ROOT);
                adaptive |= path.endsWith(".m3u8") || path.endsWith(".mpd");
            }
            if (unsupported == null || area > largestUnsupported) {
                unsupported = video;
                largestUnsupported = area;
            }
            Source candidate = sourceUrl(field(video, "url"), true);
            // Pinterest streams most videos as HLS alone. Download pin joins the stream into an MP4 (#27).
            if (candidate == null) candidate = streamUrl(field(video, "url"));
            if (candidate == null) continue;
            int codec = codec(entry.getKey(), candidate.url);
            int tier = tier(entry.getKey(), candidate.url);
            if (best == null || area > largest || (area == largest && ((best.stream && !candidate.stream)
                    || (best.stream == candidate.stream && (codec < bestCodec
                    || (codec == bestCodec && tier > bestTier)))))) {
                best = candidate;
                selected = video;
                chosenKey = entry.getKey();
                largest = area;
                bestCodec = codec;
                bestTier = tier;
            }
        }
        String chosen = chosenKey;
        Logger.printDebug(() -> "Video list for pin " + id + ": " + describe(videos) + "; chose " + (chosen == null ? "none" : chosen));
        if (best != null) return new Resolution(id, best, null, selected, null);
        // A supplied playlist still identifies a video when is_video was omitted.
        if (videos.isEmpty()) return null;
        return new Resolution(id, null, adaptive ? Refusal.ADAPTIVE_VIDEO : Refusal.MP4_MISSING, unsupported, null);
    }

    /** An MP4 tier's file name: its width in pixels and its tier, as in {@code ..._720w_t2.mp4}. */
    private static final Pattern NAMED_TIER = Pattern.compile("_(\\d{2,5})w_t(\\d{1,2})\\.mp4$");

    /**
     * A video_list entry's picture size. When its file name says how wide it really is (#58), that
     * width counts, with the height scaled to match, over the width and height Pinterest copied
     * from the source.
     */
    static double videoArea(Object video) {
        double width = dimension(field(video, "width")), height = dimension(field(video, "height"));
        Object url = field(video, "url");
        int named = url instanceof String ? namedWidth((String) url) : 0;
        if (named <= 0) return width * height;
        double scaled = width > 0 && height > 0 ? height * named / width : 0;
        return named * scaled;
    }

    /** The width an MP4 tier's file name gives ({@code _360w_t1.mp4} is 360), or 0. */
    static int namedWidth(String url) {
        Matcher matcher = url == null ? null : NAMED_TIER.matcher(stripQuery(url));
        return matcher != null && matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    /** The tier an MP4's file name gives ({@code _720w_t2.mp4} is 2), or 0. A higher tier is a bigger file. */
    static int namedTier(String url) {
        Matcher matcher = url == null ? null : NAMED_TIER.matcher(stripQuery(url));
        return matcher != null && matcher.find() ? Integer.parseInt(matcher.group(2)) : 0;
    }

    /** A video_list key's MP4 tier: {@code V_HEVC_MP4_T5_V2} and {@code V_AV1_V2_MP4_T5} are 5. */
    private static final Pattern KEY_TIER = Pattern.compile("_MP4_T(\\d{1,2})(?:_|$)");

    /** The tier a video_list key names, or 0. Pinterest numbers them from its smallest file up. */
    static int keyTier(String key) {
        Matcher matcher = key == null ? null : KEY_TIER.matcher(key.toUpperCase(java.util.Locale.ROOT));
        return matcher != null && matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    /**
     * How an MP4 ranks against others of the same size and codec, higher first: its file name's tier,
     * then its key's (#77). The two numbers differ ({@code V_HEVC_MP4_T3_V2} was {@code _720w_t2.mp4}
     * on 14.46.0) but rise together. On 14.47.0 every tier says 720x1280 and the names carry no width
     * or tier, so without the key the first one, the smallest file, won.
     */
    static int tier(String key, String url) {
        return namedTier(url) * 100 + keyTier(key);
    }

    private static String stripQuery(String url) {
        int cut = url.indexOf('?');
        return cut < 0 ? url : url.substring(0, cut);
    }

    /** How widely a video plays, best first: H.264 (and anything unnamed), then HEVC, then AV1. */
    static final int AVC = 0, HEVC = 1, AV1 = 2;

    /**
     * The codec a video_list entry names in its key or its link: Pinterest keys its HEVC files
     * V_HEVC_MP4_T1_V2 to T5 and V_HLS_HEVC, its AV1 ones V_AV1_V2_MP4_T1 to T5 and V_HLS_AV1_V2, and
     * keeps them under hevc and av1 folders on the media host. The rest, V_HLSV3_MOBILE and the
     * older V_720P and V_EXP sizes, are H.264.
     */
    static int codec(String key, String url) {
        String named = (key + " " + (url == null ? "" : url)).toLowerCase(java.util.Locale.ROOT);
        if (named.contains("av1")) return AV1;
        if (named.contains("hevc") || named.contains("h265") || named.contains("hvc1")) return HEVC;
        return AVC;
    }

    /** Each entry's key, size and kind of file, for Debug logging. No links. */
    private static String describe(Map<String, Object> videos) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, Object> entry : videos.entrySet()) {
            if (out.length() > 0) out.append(", ");
            Object url = field(entry.getValue(), "url");
            String kind = sourceUrl(url, true) != null ? "mp4" : streamUrl(url) != null ? "hls" : "other";
            out.append(entry.getKey()).append(' ').append(suppliedDimension(field(entry.getValue(), "width")))
                    .append('x').append(suppliedDimension(field(entry.getValue(), "height"))).append(' ').append(kind);
            // Whether the file name still says its width and tier, without the link itself.
            if (url instanceof String && namedWidth((String) url) > 0) {
                out.append(' ').append(namedWidth((String) url)).append("w t").append(namedTier((String) url));
            }
        }
        return out.toString();
    }

    /**
     * The first video an idea pin's pages offer, on a page itself or in one of its blocks. The full
     * pages come first, then the previews a grid pin may carry instead. Pinterest wraps each block in
     * a holder with no JSON names, one slot per block type. Null when no page has a video.
     */
    private static Resolution pageVideo(String id, Object story) {
        Resolution refused = null;
        for (String pages : new String[]{"pages", "pages_preview"}) {
            Object list = field(story, pages);
            if (!(list instanceof List<?>)) continue;
            for (Object page : (List<?>) list) {
                List<Object> holders = new ArrayList<>();
                holders.add(page);
                Object blocks = field(page, "blocks");
                if (blocks instanceof List<?>) {
                    for (Object block : (List<?>) blocks) {
                        holders.add(block instanceof Map<?, ?> ? block : ModuleItems.model(block));
                    }
                }
                for (Object holder : holders) {
                    Resolution found = videoFrom(id, field(field(holder, "video"), "video_list"));
                    if (found == null) continue;
                    if (found.source != null) return found;
                    if (refused == null) refused = found;
                }
            }
        }
        return refused;
    }

    /** Pinterest's keys for the original upload in a pin's images. */
    static final String ORIGINAL = "orig", ORIGINALS = "originals";

    /** Standard large display width Pinterest generates on its media host. */
    static final int LARGE_WIDTH = 736;

    /** A supplied size's media-host path: the size, three folders named for the hash's start, then the hash. */
    private static final Pattern SIZED = Pattern.compile("/([1-9][0-9]{0,4})x/((?:[0-9a-f]{2}/){3})([0-9a-f]{16,64})\\.[a-z]{3,4}");

    /** Any canonical media-host image path (original or sized) carrying the three-folder hash prefix. */
    private static final Pattern HASHED = Pattern.compile("/(?:originals|[1-9][0-9]{0,4}x)/((?:[0-9a-f]{2}/){3})([0-9a-f]{16,64})\\.[a-z]{3,4}");

    /**
     * Highest-resolution single-image resolution seen per (pin id, media hash), so opening a pin
     * whose closeup model carries only a small rendition (e.g. 236x) keeps the sharper copy already
     * seen in the feed (#71). Keying by both pin id and hash ensures an edited pin or different
     * picture is never crossed with an earlier one.
     */
    private static final int BEST_IMAGE_LIMIT = 128;
    private static final Map<String, Resolution> BEST_IMAGE =
            new LinkedHashMap<String, Resolution>(32, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Resolution> eldest) {
                    return size() > BEST_IMAGE_LIMIT;
                }
            };

    private static Resolution remembered(Resolution resolved) {
        if (resolved == null || resolved.source == null) return resolved;
        String hash = mediaHash(resolved.source.url);
        if (hash == null) return resolved;
        String key = resolved.id + ":" + hash;
        synchronized (BEST_IMAGE) {
            Resolution known = BEST_IMAGE.get(key);
            if (known != null && better(known, resolved)) return known;
            if (known == null || better(resolved, known)) BEST_IMAGE.put(key, resolved);
        }
        return resolved;
    }

    /** Clears remembered per-pin resolutions. For test isolation only. */
    static void forget() {
        synchronized (BEST_IMAGE) {
            BEST_IMAGE.clear();
        }
    }

    private static boolean better(Resolution candidate, Resolution current) {
        int cRank = qualityRank(candidate), curRank = qualityRank(current);
        if (cRank != curRank) return cRank > curRank;
        if (candidate.width != null && current.width != null && !candidate.width.equals(current.width)) {
            return candidate.width > current.width;
        }
        if (candidate.width != null && current.width == null) return true;
        if (candidate.width == null && current.width != null) return false;
        return !hasQuery(candidate.source.url) && hasQuery(current.source.url);
    }

    private static int qualityRank(Resolution media) {
        if (media == null || media.source == null) return -1;
        if (!standIn(media)) return Integer.MAX_VALUE;
        int width = sizedWidth(media.source.url);
        if (width > 0) return width;
        if (media.size != null && media.size.matches("[1-9][0-9]{0,4}x")) {
            return Integer.parseInt(media.size.substring(0, media.size.length() - 1));
        }
        return media.width != null ? media.width : 0;
    }

    private static boolean hasQuery(String url) {
        URI uri = mediaUri(url);
        return uri != null && uri.getRawQuery() != null;
    }

    private static String mediaHash(String url) {
        URI uri = mediaUri(url);
        if (uri == null || uri.getRawFragment() != null || uri.getRawPath() == null) return null;
        Matcher matcher = HASHED.matcher(uri.getRawPath());
        if (!matcher.matches()) return null;
        String folders = matcher.group(1), hash = matcher.group(2);
        return hash.startsWith(folders.replace("/", "")) ? hash : null;
    }

    private static Matcher sizedMatch(String url) {
        URI uri = mediaUri(url);
        if (uri == null || uri.getRawFragment() != null || uri.getRawPath() == null) return null;
        Matcher sized = SIZED.matcher(uri.getRawPath());
        if (!sized.matches()) return null;
        String folders = sized.group(2), hash = sized.group(3);
        return hash.startsWith(folders.replace("/", "")) ? sized : null;
    }

    /** True when [url] is a sized rendition path (e.g. /236x/... or /736x/...) on Pinterest's media host. */
    static boolean isSizedUrl(String url) {
        return sizedMatch(url) != null;
    }

    /** The width prefix (e.g. 236, 736) of a sized media-host URL, or 0 for any other address. */
    static int sizedWidth(String url) {
        Matcher sized = sizedMatch(url);
        return sized == null ? 0 : Integer.parseInt(sized.group(1));
    }

    /** The size key (e.g. "736x") of a sized media-host URL, or null for any other address. */
    static String sizedKey(String url) {
        Matcher sized = sizedMatch(url);
        return sized == null ? null : sized.group(1) + "x";
    }

    /**
     * Where Pinterest's media host keeps the original behind a supplied size, one address per
     * image type it may have been uploaded as, in the order to ask. Query parameters on the
     * supplied display URL are stripped rather than forwarded (#71). Empty for any other address.
     */
    static List<Source> originals(Source supplied) {
        URI uri = supplied == null ? null : mediaUri(supplied.url);
        if (uri == null || uri.getRawFragment() != null || uri.getRawPath() == null) {
            return Collections.emptyList();
        }
        Matcher sized = SIZED.matcher(uri.getRawPath());
        if (!sized.matches()) return Collections.emptyList();
        String folders = sized.group(2), hash = sized.group(3);
        if (!hash.startsWith(folders.replace("/", ""))) return Collections.emptyList();
        List<Source> found = new ArrayList<>();
        for (String suffix : new String[]{".jpg", ".png", ".gif", ".webp"}) {
            Source original = sourceUrl("https://" + uri.getHost() + "/originals/" + folders + hash + suffix, false);
            if (original != null) found.add(original);
        }
        return found;
    }

    /**
     * The standard 736x copy behind a smaller sized URL (such as a 236x-only closeup model, #71),
     * tried only if the media host refuses every /originals/ address. Null for 736x and wider,
     * originals, or any address without the hash path.
     */
    static Source largerFallback(Source supplied) {
        URI uri = supplied == null ? null : mediaUri(supplied.url);
        if (uri == null || uri.getRawFragment() != null || uri.getRawPath() == null) return null;
        Matcher sized = SIZED.matcher(uri.getRawPath());
        if (!sized.matches()) return null;
        int width = Integer.parseInt(sized.group(1));
        if (width >= LARGE_WIDTH) return null;
        String folders = sized.group(2), hash = sized.group(3);
        if (!hash.startsWith(folders.replace("/", ""))) return null;
        return sourceUrl("https://" + uri.getHost() + "/" + LARGE_WIDTH + "x/" + folders + hash + ".jpg", false);
    }

    private static double dimension(Object value) {
        if (!(value instanceof Number)) return 0;
        double number = ((Number) value).doubleValue();
        return Double.isFinite(number) && number > 0 && number <= 100000 ? number : 0;
    }

    private static Integer suppliedDimension(Object value) {
        double number = dimension(value);
        return number > 0 && number == Math.rint(number) ? (int) number : null;
    }

    enum Refusal { IMAGE_MISSING, IMAGE_TYPE, PUBLIC_LINK, MP4_MISSING, ADAPTIVE_VIDEO }

    /** What a batch chooser filters by. */
    enum Kind { IMAGE, VIDEO }

    /**
     * A video when Pinterest supplied one or said the pin is one, otherwise an image, read from the
     * same supplied fields a download uses and never from a file or a thumbnail. Null for no pin.
     */
    static Kind kind(Resolution media) {
        if (media == null) return null;
        if (media.source != null) return media.source.mime.startsWith("video/") ? Kind.VIDEO : Kind.IMAGE;
        return media.refusal == Refusal.MP4_MISSING || media.refusal == Refusal.ADAPTIVE_VIDEO ? Kind.VIDEO : Kind.IMAGE;
    }

    /** What people call a picture's type, the same in every language, or null for one Pinterest's pictures don't come in. */
    @Nullable
    static String typeName(@Nullable String mime) {
        if (mime == null) return null;
        switch (mime) {
            case "image/jpeg": return "JPEG";
            case "image/png": return "PNG";
            case "image/webp": return "WebP";
            case "image/gif": return "GIF";
            default: return null;
        }
    }

    static final class Resolution {
        final String id;
        final Source source;
        final Refusal refusal;
        final Integer width, height;
        final String urlType;
        /** The images key the source came from: orig, a stand-in size such as 736x, or null for a video. */
        final String size;
        /** A carousel slide's place, 1 for the first, and how many slides its pin has. 0 and 0 for anything else. */
        final int slide, slides;
        /** On the cover a carousel pin resolves to, its slides in order. Empty for any other media. */
        final List<Resolution> parts;

        private Resolution(String id, Source source, Refusal refusal, Object supplied, String size) {
            this.id = id;
            this.source = source;
            this.refusal = refusal;
            this.size = size;
            width = suppliedDimension(field(supplied, "width"));
            height = suppliedDimension(field(supplied, "height"));
            // Type comes only from a supported supplied URL, never a probe or a thumbnail.
            urlType = source == null ? null : source.stream ? HlsPlaylist.TYPE : source.mime;
            slide = 0;
            slides = 0;
            parts = Collections.emptyList();
        }

        /** [media] as slide [slide] of [slides], or as a carousel's cover holding its [parts]. */
        private Resolution(Resolution media, int slide, int slides, List<Resolution> parts) {
            id = media.id;
            source = media.source;
            refusal = media.refusal;
            width = media.width;
            height = media.height;
            urlType = media.urlType;
            size = media.size;
            this.slide = slide;
            this.slides = slides;
            this.parts = parts;
        }
    }

    static Source sourceUrl(Object value, boolean video) {
        if (!(value instanceof String)) return null;
        URI uri = mediaUri((String) value);
        if (uri == null || uri.getPath() == null) return null;
        String path = uri.getPath().toLowerCase(java.util.Locale.ROOT);
        if (video) return path.endsWith(".mp4") ? new Source(uri.toString(), "video/mp4", ".mp4") : null;
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return new Source(uri.toString(), "image/jpeg", ".jpg");
        if (path.endsWith(".png")) return new Source(uri.toString(), "image/png", ".png");
        if (path.endsWith(".webp")) return new Source(uri.toString(), "image/webp", ".webp");
        if (path.endsWith(".gif")) return new Source(uri.toString(), "image/gif", ".gif");
        return null;
    }

    /**
     * A supplied HLS playlist on the media host, as the MP4 Download pin makes of it. Null for any
     * other link: a DASH manifest stays unsupported.
     */
    static Source streamUrl(Object value) {
        if (!(value instanceof String)) return null;
        URI uri = mediaUri((String) value);
        if (uri == null || uri.getPath() == null) return null;
        String path = uri.getPath().toLowerCase(java.util.Locale.ROOT);
        return path.endsWith(".m3u8") ? new Source(uri.toString(), "video/mp4", ".mp4", true) : null;
    }

    /** True when the source is a supplied size standing in for an original Pinterest didn't supply. */
    static boolean standIn(Resolution media) {
        if (media == null || media.source == null || media.size == null) return false;
        return (!ORIGINAL.equals(media.size) && !ORIGINALS.equals(media.size)) || isSizedUrl(media.source.url);
    }

    static final class Source {
        final String url;
        final String mime;
        final String suffix;
        /**
         * True for an HLS playlist rather than a file. Download pin fetches its parts and joins them
         * into one file of [mime]; Android's Downloads never gets it.
         */
        final boolean stream;

        Source(String url, String mime, String suffix) {
            this(url, mime, suffix, false);
        }

        Source(String url, String mime, String suffix, boolean stream) {
            this.url = url;
            this.mime = mime;
            this.suffix = suffix;
            this.stream = stream;
        }
    }
}
