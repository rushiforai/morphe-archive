/*
 * Forked from https://github.com/SysAdminDoc/HushGram at 539b646 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Forked from:
 * https://github.com/andrewliang25/morphe-patches/blob/5db2e57e133aede5297c48b419168cf30fd89953/extensions/extension/src/main/java/app/andrewliang/extension/RenditionPicker.java
 * Copyright 2026 Andrew Liang (GPL-3.0).
 *
 * Modified for Hushfacebook (Facebook), 2026.
 * Modified for HushGram (Instagram), 2026.
 */
package app.morphe.extension.hushthreads.download;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds the best media address that an object holds, and ranks addresses against each other.
 *
 * <p>Two things shape this class.
 *
 * <p>First, <b>no Android type appears anywhere in it</b>. Every method takes and answers a
 * {@code String}, an {@code int}, a {@link MediaSave.Rendition} or a plain object, and a
 * {@code Uri} becomes a {@code String} through {@code String.valueOf}. The ranking is the part that
 * is easy to get wrong and impossible to see on a device, so it is the part that gets a test.
 *
 * <p>Second, <b>Meta renames the fields of its classes on every release</b> while the values
 * inside them keep their shape. So this class reads values and never names. It collects every
 * address that an object can reach and then asks which one looks best, rather than asking for the
 * field that held the best one last time.
 *
 * <p>The caller that knows a field name by other means must read that field directly with
 * {@link #fieldValue} and only fall back to {@link #harvest}. A caller that already holds the
 * renditions with their sizes, as Threads' media models list them, ranks them with
 * {@link #pickVideo} and {@link #pickImage}: a stated size outranks the address's own marker.
 */
final class RenditionPicker {

    private RenditionPicker() {}

    /** A progressive file: something that a single GET returns whole. */
    static final int TIER_PROGRESSIVE = 2;

    /** Plausible, but with nothing to say it is a file rather than a manifest. A last resort. */
    static final int TIER_PLAUSIBLE = 1;

    /** Rejected. */
    static final int TIER_NONE = 0;

    /** Stop the walk before it can wander into the app. */
    private static final int MAX_NODES = 512;

    /** Longer than any real address, and a guard against walking into a serialised blob. */
    private static final int MAX_URL = 4096;

    // ---------------------------------------------------------------- ranking (pure)

    /** Whether this text is an address that {@link MediaConnection} can fetch. */
    static boolean isHttpUrl(String text) {
        if (text == null) return false;
        if (text.length() < 11 || text.length() > MAX_URL) return false;

        String lower = text.toLowerCase(Locale.US);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false;

        // A real address holds no space. Inline XML that starts with a URL holds one.
        for (int i = 0; i < text.length(); i++) {
            if (Character.isWhitespace(text.charAt(i))) return false;
        }

        return true;
    }

    /**
     * Whether this text describes where the pieces of a video are, rather than being the video.
     *
     * <p>A manifest is the one answer that looks right and is useless: fetching it returns a few
     * kilobytes of XML named {@code .mp4} by the time anyone notices.
     */
    static boolean isManifest(String text) {
        if (text == null) return true;

        String lower = text.toLowerCase(Locale.US);
        if (lower.contains("<mpd") || lower.contains("<?xml")) return true;

        String path = pathOf(lower);
        return path.endsWith(".mpd")
            || path.endsWith(".m3u8")
            || path.endsWith(".m3u")
            || path.endsWith(".ism")
            || path.endsWith(".ismc");
    }

    /** How much this address looks like a video file. See the {@code TIER_} constants. */
    static int videoTier(String url) {
        if (!isHttpUrl(url) || isManifest(url)) return TIER_NONE;

        String lower = url.toLowerCase(Locale.US);
        String path = pathOf(lower);

        if (path.endsWith(".mp4") || path.endsWith(".m4v") || path.endsWith(".mov")) {
            return TIER_PROGRESSIVE;
        }

        // Facebook marks the single file variants of a video with this word. The measured
        // addresses of a reel carry it even when the path has no suffix.
        if (lower.contains("progressive")) return TIER_PROGRESSIVE;

        // A picture on the same host is not a video. Without this check, a photo story rates its
        // picture as a plausible video. Then the picture goes into Movies with a video name.
        if (hasImageSuffix(path)) return TIER_NONE;

        return isMetaHost(lower) ? TIER_PLAUSIBLE : TIER_NONE;
    }

    /** How much this address looks like a full size picture rather than a thumbnail. */
    static int imageTier(String url) {
        if (!isHttpUrl(url) || isManifest(url)) return TIER_NONE;

        String lower = url.toLowerCase(Locale.US);

        // Meta asks for a smaller copy by putting its size into the address. One of avatar size
        // looks like a success and is worthless, so it loses outright rather than ranks low. A
        // copy under full size ranks below any full one, and is kept when it's the largest there
        // is: on a 720 px screen Threads 451 holds a photo only as s648x648 and s750x750.
        int marked = markedSize(lower);
        if (marked > 0 && marked <= THUMBNAIL_MAX) return TIER_NONE;
        if (marked == 0 && lower.contains("stp=dst-jpg_s")) return TIER_NONE;
        boolean reduced = marked > 0 && marked < FULL_SIZE;

        if (hasImageSuffix(pathOf(lower))) return reduced ? TIER_PLAUSIBLE : TIER_PROGRESSIVE;

        return isMetaHost(lower) ? TIER_PLAUSIBLE : TIER_NONE;
    }

    /** The largest side a size marker may name and still be a thumbnail: avatars are 150 and 320. */
    static final int THUMBNAIL_MAX = 320;

    /** The side from which a marked copy counts as full size. */
    static final int FULL_SIZE = 1080;

    /** A size Meta writes into a picture's address: {@code s640x640} or {@code p1080x1080}. */
    private static final Pattern SIZE_MARKER = Pattern.compile("[/_]([sp](\\d{2,4})x(\\d{2,4}))");

    /**
     * The longest side of the smallest size [lower] names, or 0 when it names none. An address can
     * carry a size in its path and another in its {@code stp} transform, and the transform is what's
     * served, so a thumbnail size anywhere in it makes the copy a thumbnail.
     */
    private static int markedSize(String lower) {
        int smallest = 0;
        Matcher size = SIZE_MARKER.matcher(lower);
        while (size.find()) {
            int side = Math.max(Integer.parseInt(size.group(2)), Integer.parseInt(size.group(3)));
            if (smallest == 0 || side < smallest) smallest = side;
        }
        return smallest;
    }

    /**
     * The sizes an address names and whether the size rule or the manifest rule applies to it,
     * for the log of a save that found nothing to keep. Never its host, name or query, so a
     * thumbnail rule can be told from a missing picture without a copy of the address.
     */
    static String markersOf(String url) {
        if (!isHttpUrl(url)) return "not an address";
        String lower = url.toLowerCase(Locale.US);
        StringBuilder markers = new StringBuilder();
        Matcher size = SIZE_MARKER.matcher(lower);
        for (int sizes = 0; sizes < 3 && size.find(); sizes++) markers.append(' ').append(size.group(1));
        if (lower.contains("stp=dst-jpg_s")) markers.append(" stp-s");
        if (isManifest(url)) markers.append(" manifest");
        return markers.length() == 0 ? "no size" : markers.substring(1);
    }

    /**
     * The short side of this address in pixels, or {@code 0} when it says nothing.
     *
     * <p>Three markers, in a fixed order, so that the answer never depends on which one is looked
     * for first. {@code 720p} already means the short side, so a {@code WxH} pair reduces to the
     * same unit and the two never need separate scales.
     *
     * <p>Facebook does not always put the marker in plain sight. It packs the name of the variant
     * into the {@code efg} parameter as base64, and the marker is inside. Reading that parameter is
     * the difference between a real ranking and every address tying at zero.
     */
    static int qualityOf(String url) {
        if (url == null) return 0;

        // A measured marker first, wherever it is. Facebook writes the real one into the efg
        // parameter as often as into the address. An address can also carry a crude word that
        // disagrees with it. One seen here reads `tag=sd` while its efg states 360. A read of the
        // word first answered 480 for that address and stopped, which let a 360 outrank a 720
        // whose only marker sat inside its efg.
        int measured = markerIn(url);
        if (measured > 0) return measured;

        String efg = decodeEfg(url);
        if (efg != null) {
            measured = markerIn(efg);
            if (measured > 0) return measured;

            // The tag inside names the rendition as a bare number more often than as a marker:
            // `...C3.360.sve_sd` states 360 and never writes `360p`. Only the decoded tag is read
            // this way. The address itself is full of long digit runs that mean nothing, and so
            // are the efg's numeric fields: its `duration_s` of 1485 once made a 640x360 file
            // read as 1485p and outrank real 720p ones.
            measured = bareNumberIn(tagTextOf(efg));
            if (measured > 0) return measured;
        }

        // Only now the word, which says nothing more precise than "big" or "small".
        int word = wordIn(url);
        if (word > 0) return word;

        return efg == null ? 0 : wordIn(efg);
    }

    /**
     * Which of two addresses to prefer. Lower sorts better.
     *
     * <p>The last key is the address itself, and it has to be. The walk reads fields in whatever
     * order the runtime reports them, and the JVM and ART both leave that order unspecified. A tie
     * broken by the order they were found is a different answer on a different device. A compare
     * of the text makes the answer the same everywhere.
     */
    static int compare(String a, String b, boolean video) {
        int tierA = video ? videoTier(a) : imageTier(a);
        int tierB = video ? videoTier(b) : imageTier(b);
        if (tierA != tierB) return tierB - tierA;

        int qualityA = video ? qualityOf(a) : imageSideOf(a);
        int qualityB = video ? qualityOf(b) : imageSideOf(b);
        if (qualityA != qualityB) return qualityB - qualityA;

        return a.compareTo(b);
    }

    /** The best of these addresses, or {@code null} when none of them qualifies. */
    static String bestOf(Collection<String> urls, boolean video) {
        if (urls == null || urls.isEmpty()) return null;

        // The same address can arrive through two fields. Fold it first, so that a duplicate
        // cannot change the answer.
        Set<String> unique = new LinkedHashSet<>(urls);

        String best = null;
        for (String url : unique) {
            if ((video ? videoTier(url) : imageTier(url)) == TIER_NONE) continue;
            if (best == null || compare(url, best, video) < 0) best = url;
        }

        return best;
    }

    /**
     * The video address among these that suits [quality] best, or {@code null} when none is a
     * video. The best quality is {@link #bestOf}, as it always was. Below it, a single file still
     * wins over a plausible address first, then {@link DownloadQuality#compare} decides on the
     * stated qualities, and the address itself breaks a tie, for the same reason as in
     * {@link #compare}. An address that states no quality comes last but still counts, so a
     * ceiling never leaves a save with nothing.
     */
    static String bestVideo(Collection<String> urls, DownloadQuality quality) {
        if (quality == null || quality == DownloadQuality.BEST) return bestOf(urls, true);
        if (urls == null || urls.isEmpty()) return null;

        String best = null;
        for (String url : new LinkedHashSet<>(urls)) {
            if (videoTier(url) == TIER_NONE) continue;
            if (best == null || compare(url, best, quality) < 0) best = url;
        }

        return best;
    }

    /** {@link #compare} for a video save held to [quality]. Lower sorts better. */
    static int compare(String a, String b, DownloadQuality quality) {
        int tierA = videoTier(a);
        int tierB = videoTier(b);
        if (tierA != tierB) return tierB - tierA;

        int order = quality.compare(qualityOf(a), qualityOf(b));
        if (order != 0) return order;

        return a.compareTo(b);
    }

    // ---------------------------------------------------------------- renditions with a stated size

    /**
     * The quality of [rendition] in the {@code 720p} unit: the short side the app states for it,
     * else what its address says ({@link #qualityOf(String)}). The app's own size is read first, as
     * a DASH track's is: the address only hints, and a hint can be wrong.
     */
    static int qualityOf(MediaSave.Rendition rendition) {
        if (rendition == null) return 0;
        int declared = rendition.declaredShortSide();
        return declared > 0 ? declared : qualityOf(rendition.url);
    }

    /**
     * The best video of [renditions] for [quality], or {@code null} when none is a video: the rules
     * of {@link #bestVideo}, with each one's stated size as its quality and, between two of one
     * quality, its stated bitrate (the higher one, or the lower for the smallest file) before the
     * address breaks the tie. Two renditions of one address count once, as the first.
     */
    static MediaSave.Rendition pickVideo(Collection<MediaSave.Rendition> renditions, DownloadQuality quality) {
        DownloadQuality wanted = quality == null ? DownloadQuality.BEST : quality;
        MediaSave.Rendition best = null;
        for (MediaSave.Rendition rendition : unique(renditions)) {
            if (videoTier(rendition.url) == TIER_NONE) continue;
            if (best == null || compare(rendition, best, wanted) < 0) best = rendition;
        }
        return best;
    }

    /** The largest picture of [renditions] that isn't a thumbnail, by the rules of {@link #bestOf}, or {@code null}. */
    static MediaSave.Rendition pickImage(Collection<MediaSave.Rendition> renditions) {
        MediaSave.Rendition best = null;
        for (MediaSave.Rendition rendition : unique(renditions)) {
            if (imageTier(rendition.url) == TIER_NONE) continue;
            if (best == null || compare(rendition, best, null) < 0) best = rendition;
        }
        return best;
    }

    /**
     * The long side of a picture's address: the size marker Meta writes into it ({@link #markedSize}),
     * else whatever number it hints at ({@link #qualityOf(String)}). The long side, because that's
     * what the thumbnail and full size rules of {@link #imageTier} read.
     */
    static int imageSideOf(String url) {
        if (url == null) return 0;
        int marked = markedSize(url.toLowerCase(Locale.US));
        return marked > 0 ? marked : qualityOf(url);
    }

    /**
     * The long side of the picture [rendition] serves, or 0 when nothing says. The app's stated size
     * comes first, held to the address's size marker when there is one, since the marker is the
     * transform the CDN serves: a picture stated at 1440x1800 behind {@code s750x750} comes as 750.
     */
    static int imageSideOf(MediaSave.Rendition rendition) {
        if (rendition == null || rendition.url == null) return 0;
        int declared = rendition.width > 0 && rendition.height > 0 ? Math.max(rendition.width, rendition.height) : 0;
        int marked = markedSize(rendition.url.toLowerCase(Locale.US));
        if (declared > 0) return marked > 0 ? Math.min(declared, marked) : declared;
        return marked > 0 ? marked : qualityOf(rendition.url);
    }

    /**
     * {@link #imageTier(String)} with the app's stated size in it. A picture file under full size
     * ranks below a full one whether its address or the app says so, so a small unmarked copy no
     * longer outranks a bigger marked one only because its address carries no size. A thumbnail
     * address still loses outright, and a file with no stated size and no marker still counts as
     * full size, as it always did.
     */
    static int imageTier(MediaSave.Rendition rendition) {
        int tier = imageTier(rendition.url);
        if (tier != TIER_PROGRESSIVE) return tier;
        int declared = rendition.width > 0 && rendition.height > 0 ? Math.max(rendition.width, rendition.height) : 0;
        return declared > 0 && imageSideOf(rendition) < FULL_SIZE ? TIER_PLAUSIBLE : TIER_PROGRESSIVE;
    }

    /**
     * Which of two renditions to prefer, lower sorts better: a video's when [quality] is set, else a
     * picture's. A video's tier comes from its address and its quality from the short side the app
     * states. A picture's tier and size read the stated size and the address's marker together, as
     * its long side ({@link #imageTier(MediaSave.Rendition)}, {@link #imageSideOf(MediaSave.Rendition)}).
     */
    static int compare(MediaSave.Rendition a, MediaSave.Rendition b, DownloadQuality quality) {
        boolean video = quality != null;
        int tierA = video ? videoTier(a.url) : imageTier(a);
        int tierB = video ? videoTier(b.url) : imageTier(b);
        if (tierA != tierB) return tierB - tierA;

        int qualityA = video ? qualityOf(a) : imageSideOf(a);
        int qualityB = video ? qualityOf(b) : imageSideOf(b);
        int order = video && quality != DownloadQuality.BEST ? quality.compare(qualityA, qualityB)
            : Integer.compare(qualityB, qualityA);
        if (order != 0) return order;

        // Only a stated bitrate is weighed; one that isn't stated says nothing either way.
        if (a.bitrate > 0 && b.bitrate > 0 && a.bitrate != b.bitrate) {
            return quality == DownloadQuality.SMALLEST ? Long.compare(a.bitrate, b.bitrate)
                : Long.compare(b.bitrate, a.bitrate);
        }

        return a.url.compareTo(b.url);
    }

    /** [renditions] without a null, one with no address, or a second rendition of one address. */
    private static List<MediaSave.Rendition> unique(Collection<MediaSave.Rendition> renditions) {
        List<MediaSave.Rendition> unique = new ArrayList<>();
        if (renditions == null) return unique;
        Set<String> seen = new java.util.HashSet<>();
        for (MediaSave.Rendition rendition : renditions) {
            if (rendition != null && rendition.url != null && seen.add(rendition.url)) unique.add(rendition);
        }
        return unique;
    }

    // ---------------------------------------------------------------- reading an object

    /**
     * The value of one named field of [host] as text, or {@code null}.
     *
     * <p>For the caller that already knows the real name of the field. Walks the superclasses,
     * because the field is not always declared where the object says it is.
     */
    static String fieldValue(Object host, String fieldName) {
        if (host == null || fieldName == null) return null;

        for (Class<?> type = host.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(host);
                return value == null ? null : String.valueOf(value);
            } catch (NoSuchFieldException ignored) {
                // Declared further up, or renamed. Keep walking.
            } catch (Throwable t) {
                return null;
            }
        }

        return null;
    }

    /**
     * Every address that [host] can reach within [maxDepth] steps.
     *
     * <p>This is a walk with a fence around it, and the fence is the point. An object of Facebook
     * holds a view, a view holds a context, and a context holds the whole application. A walk that
     * follows every field thus reaches the entire app, on the thread that draws. The budget, the
     * depth and the check on the name of the class are what keep it to the media.
     */
    static List<String> harvest(Object host, int maxDepth) {
        return walk(host, maxDepth, RenditionPicker::isHttpUrl);
    }

    /**
     * The first DASH manifest [host] holds as text within [maxDepth] steps, or {@code null}.
     *
     * <p>A story's media carries its {@code playlist}, the manifest its player is built from, and
     * {@link #harvest} passes it by because it isn't an address.
     */
    static String manifestIn(Object host, int maxDepth) {
        List<String> found = walk(host, maxDepth, text -> text.contains("<MPD") && !isHttpUrl(text));
        return found.isEmpty() ? null : found.get(0);
    }

    /** Every text [host] can reach within [maxDepth] steps that [keep] takes. */
    private static List<String> walk(Object host, int maxDepth, Predicate<String> keep) {
        List<String> found = new ArrayList<>();
        if (host == null) return found;

        IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
        Deque<Object[]> queue = new ArrayDeque<>();
        queue.add(new Object[] { host, 0 });
        seen.put(host, Boolean.TRUE);

        int nodes = 0;

        while (!queue.isEmpty() && nodes < MAX_NODES) {
            Object[] entry = queue.poll();
            Object node = entry[0];
            int depth = (Integer) entry[1];
            nodes++;

            for (Class<?> type = node.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
                Field[] fields;
                try {
                    fields = type.getDeclaredFields();
                } catch (Throwable t) {
                    continue;
                }

                for (Field field : fields) {
                    // A static field is a constant or a cache, never the media of this item.
                    if (Modifier.isStatic(field.getModifiers())) continue;

                    Object value;
                    try {
                        field.setAccessible(true);
                        value = field.get(node);
                    } catch (Throwable t) {
                        // One unreadable field must not end the walk.
                        continue;
                    }

                    if (value == null) continue;
                    collect(value, depth, maxDepth, keep, found, seen, queue);
                }
            }
        }

        return found;
    }

    // ---------------------------------------------------------------- internals

    private static boolean hasImageSuffix(String lowerPath) {
        return lowerPath.endsWith(".jpg")
            || lowerPath.endsWith(".jpeg")
            || lowerPath.endsWith(".png")
            || lowerPath.endsWith(".webp")
            || lowerPath.endsWith(".heic")
            || lowerPath.endsWith(".avif")
            || lowerPath.endsWith(".gif");
    }

    private static void collect(
        Object value,
        int depth,
        int maxDepth,
        Predicate<String> keep,
        List<String> found,
        IdentityHashMap<Object, Boolean> seen,
        Deque<Object[]> queue
    ) {
        if (isText(value)) {
            String text = String.valueOf(value);
            if (keep.test(text)) found.add(text);
            return;
        }

        // One level into a list or an array, because a field can hold several variants of the
        // same video rather than one.
        if (value instanceof Iterable) {
            for (Object element : (Iterable<?>) value) {
                if (element != null && isText(element)) {
                    String text = String.valueOf(element);
                    if (keep.test(text)) found.add(text);
                }
            }
            return;
        }

        if (value.getClass().isArray()) {
            if (!mayHoldText(value.getClass())) return;
            int length = Array.getLength(value);
            for (int i = 0; i < length; i++) {
                Object element = Array.get(value, i);
                if (element != null && isText(element)) {
                    String text = String.valueOf(element);
                    if (keep.test(text)) found.add(text);
                }
            }
            return;
        }

        if (depth >= maxDepth) return;
        if (!isAppObject(value)) return;
        if (seen.put(value, Boolean.TRUE) != null) return;

        queue.add(new Object[] { value, depth + 1 });
    }

    /**
     * Whether an array of [arrayType] can hold an address. A media model keeps its decoded bytes,
     * pixel buffers and sample tables in primitive arrays, and boxing each of their elements
     * through {@link Array#get} to find no text was megabytes of garbage on every save.
     */
    static boolean mayHoldText(Class<?> arrayType) {
        Class<?> element = arrayType.getComponentType();
        return element != null && !element.isPrimitive();
    }

    /** Text, or something whose text is the address. An Android {@code Uri} is the second kind. */
    private static boolean isText(Object value) {
        return value instanceof CharSequence
            || value.getClass().getName().startsWith("android.net.Uri");
    }

    /**
     * Whether this is an object of the app rather than of the platform.
     *
     * <p>Threads puts its own classes in its own packages, shares Meta's libraries under
     * {@code com.facebook}, and puts its renamed ones in {@code X}. Everything else is a view, a
     * framework object or a container, and the walk stops there.
     */
    private static boolean isAppObject(Object value) {
        String name = value.getClass().getName();
        return name.startsWith("com.instagram.") || name.startsWith("com.facebook.") || name.startsWith("X.");
    }

    /** A host of Meta's media CDNs: Threads' cdninstagram.com, Facebook's fbcdn.net, or a scontent edge. */
    private static boolean isMetaHost(String lowerUrl) {
        String host = hostOf(lowerUrl);
        return host.endsWith(".fbcdn.net") || host.endsWith(".cdninstagram.com") || host.startsWith("scontent");
    }

    private static String hostOf(String lowerUrl) {
        int start = lowerUrl.indexOf("://");
        if (start < 0) return "";
        start += 3;

        int end = lowerUrl.length();
        for (int i = start; i < lowerUrl.length(); i++) {
            char c = lowerUrl.charAt(i);
            if (c == '/' || c == '?' || c == '#') {
                end = i;
                break;
            }
        }

        return lowerUrl.substring(start, end);
    }

    private static String pathOf(String lowerUrl) {
        int cut = lowerUrl.indexOf('?');
        String withoutQuery = cut < 0 ? lowerUrl : lowerUrl.substring(0, cut);

        cut = withoutQuery.indexOf('#');
        return cut < 0 ? withoutQuery : withoutQuery.substring(0, cut);
    }

    /** A number this text actually states: a `720p` marker, or the short side of a `1280x720`. */
    private static int markerIn(String text) {
        int marked = matchNumberBefore(text, 'p');
        if (marked > 0) return marked;

        return matchDimensionPair(text);
    }

    /** The heights Facebook encodes renditions at. A bare number is read only when it's one. */
    private static final int[] RENDITION_HEIGHTS = {144, 240, 270, 360, 480, 540, 720, 1080, 1440, 2160};

    /**
     * The text of [efg] a bare number may be read from: when it's the JSON Facebook writes, the
     * string values of its tag fields ({@code vencode_tag}) only, never a number field such as
     * {@code duration_s} or an id; otherwise all of it.
     */
    static String tagTextOf(String efg) {
        String text = efg.trim();
        if (!text.startsWith("{")) return efg;

        StringBuilder tags = new StringBuilder();
        int index = 0;
        while (true) {
            int keyStart = text.indexOf('"', index);
            if (keyStart < 0) break;
            int keyEnd = closingQuote(text, keyStart);
            if (keyEnd < 0) break;
            String key = unescape(text.substring(keyStart + 1, keyEnd));

            int colon = keyEnd + 1;
            while (colon < text.length() && Character.isWhitespace(text.charAt(colon))) colon++;
            if (colon >= text.length() || text.charAt(colon) != ':') {
                index = keyEnd + 1;
                continue;
            }
            int value = colon + 1;
            while (value < text.length() && Character.isWhitespace(text.charAt(value))) value++;
            if (value < text.length() && text.charAt(value) == '"') {
                int valueEnd = closingQuote(text, value);
                if (valueEnd < 0) break;
                if (key.toLowerCase(Locale.US).endsWith("tag")) {
                    tags.append(unescape(text.substring(value + 1, valueEnd))).append(' ');
                }
                index = valueEnd + 1;
            } else {
                index = value;
            }
        }
        return tags.toString();
    }

    /**
     * The index of the quote that closes the JSON string opened at [open], or -1. A quote after a
     * backslash is part of the string, and so is the second backslash of {@code \\}, so neither
     * {@code \"} nor a string ending in {@code \\} ends it in the wrong place. Read wrong, the rest
     * of the object shifts by one quote and a number field's text reads as a tag's.
     */
    private static int closingQuote(String text, int open) {
        for (int i = open + 1; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\') {
                i++;
            } else if (c == '"') {
                return i;
            }
        }
        return -1;
    }

    /**
     * A JSON string's content with its escapes read: a quote, a backslash, a slash, a four digit
     * code point, and a space for each control character.
     */
    private static String unescape(String raw) {
        if (raw.indexOf('\\') < 0) return raw;
        StringBuilder out = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c != '\\' || i + 1 >= raw.length()) {
                out.append(c);
                continue;
            }
            char escaped = raw.charAt(++i);
            if (escaped == 'u' && i + 4 < raw.length()) {
                try {
                    out.append((char) Integer.parseInt(raw.substring(i + 1, i + 5), 16));
                    i += 4;
                    continue;
                } catch (NumberFormatException ignored) {
                    // Not four hex digits: kept as the letter, like any other unknown escape.
                }
            }
            switch (escaped) {
                case 'n': case 'r': case 't': case 'b': case 'f': out.append(' '); break;
                default: out.append(escaped); break;
            }
        }
        return out.toString();
    }

    /**
     * The largest standalone number in [text] that is a height Facebook encodes at.
     *
     * Held to {@link #RENDITION_HEIGHTS}, so an id, a width such as the 640 of a 640x360 file, or
     * a timestamp in the same tag cannot be mistaken for one.
     */
    private static int bareNumberIn(String text) {
        int best = 0;
        int index = 0;

        while (index < text.length()) {
            if (!Character.isDigit(text.charAt(index))) {
                index++;
                continue;
            }

            int start = index;
            while (index < text.length() && Character.isDigit(text.charAt(index))) index++;

            int digits = index - start;
            if (digits < 3 || digits > 4) continue;

            try {
                int value = Integer.parseInt(text.substring(start, index));
                for (int height : RENDITION_HEIGHTS) {
                    if (value == height) best = Math.max(best, value);
                }
            } catch (NumberFormatException ignored) {
                // Cannot happen: every character was checked as a digit.
            }
        }

        return best;
    }

    /** The crude signal. Kept only for an address that states no number anywhere. */
    private static int wordIn(String text) {
        String lower = text.toLowerCase(Locale.US);

        if (containsWord(lower, "hd")) return 720;
        if (containsWord(lower, "sd")) return 480;

        return 0;
    }

    /**
     * The number in a marker such as {@code _720p}, or {@code 0}.
     *
     * <p>Written by hand rather than with a regular expression. This runs on every address of
     * every save, and a pattern here is not worth the cost to compile one.
     */
    private static int matchNumberBefore(String text, char suffix) {
        int best = 0;

        for (int i = 0; i < text.length(); i++) {
            if (Character.toLowerCase(text.charAt(i)) != suffix) continue;

            // A digit after the marker means this is part of a longer number, not a marker.
            if (i + 1 < text.length() && Character.isDigit(text.charAt(i + 1))) continue;

            int end = i;
            int start = i;
            while (start > 0 && Character.isDigit(text.charAt(start - 1))) start--;

            // Three or four digits is a resolution. Fewer is a version, more is an id.
            int digits = end - start;
            if (digits < 3 || digits > 4) continue;

            try {
                best = Math.max(best, Integer.parseInt(text.substring(start, end)));
            } catch (NumberFormatException ignored) {
                // Cannot happen: every character was checked as a digit.
            }
        }

        return best;
    }

    /** The short side of a {@code 1280x720} pair, or {@code 0}. */
    private static int matchDimensionPair(String text) {
        int best = 0;

        for (int i = 0; i < text.length(); i++) {
            char c = Character.toLowerCase(text.charAt(i));
            if (c != 'x') continue;

            int leftEnd = i;
            int leftStart = i;
            while (leftStart > 0 && Character.isDigit(text.charAt(leftStart - 1))) leftStart--;

            int rightStart = i + 1;
            int rightEnd = rightStart;
            while (rightEnd < text.length() && Character.isDigit(text.charAt(rightEnd))) rightEnd++;

            int leftDigits = leftEnd - leftStart;
            int rightDigits = rightEnd - rightStart;
            if (leftDigits < 2 || leftDigits > 5 || rightDigits < 2 || rightDigits > 5) continue;

            try {
                int width = Integer.parseInt(text.substring(leftStart, leftEnd));
                int height = Integer.parseInt(text.substring(rightStart, rightEnd));
                best = Math.max(best, Math.min(width, height));
            } catch (NumberFormatException ignored) {
                // Cannot happen: every character was checked as a digit.
            }
        }

        return best;
    }

    private static boolean containsWord(String lowerText, String word) {
        int from = 0;

        while (true) {
            int at = lowerText.indexOf(word, from);
            if (at < 0) return false;

            boolean startsCleanly = at == 0 || !Character.isLetterOrDigit(lowerText.charAt(at - 1));
            int after = at + word.length();
            boolean endsCleanly = after >= lowerText.length()
                || !Character.isLetterOrDigit(lowerText.charAt(after));

            if (startsCleanly && endsCleanly) return true;
            from = at + 1;
        }
    }

    /**
     * The {@code efg} parameter of this address, decoded, or {@code null}.
     *
     * <p>Facebook puts the name of the variant in here, so this is where the marker is when the
     * address itself shows none.
     */
    private static String decodeEfg(String url) {
        int at = url.indexOf("efg=");
        if (at < 0) return null;

        int start = at + 4;
        int end = url.length();
        for (int i = start; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c == '&' || c == '#') {
                end = i;
                break;
            }
        }

        String raw = url.substring(start, end);
        if (raw.isEmpty()) return null;

        try {
            // The padding of this parameter arrives percent-encoded, because it sits in a query
            // string. Left in place it is not base64 at all, so the decode throws and the whole
            // parameter is ignored without a word. That is what made a 360 look like a 480.
            String cleaned = raw.replace("%3D", "").replace("%3d", "").replace("=", "");

            StringBuilder padded = new StringBuilder(cleaned);
            while (padded.length() % 4 != 0) padded.append('=');

            byte[] decoded = java.util.Base64.getUrlDecoder().decode(padded.toString());
            return new String(decoded, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Throwable t) {
            // Not base64, or not for a URL. The address says nothing about its size.
            return null;
        }
    }
}
