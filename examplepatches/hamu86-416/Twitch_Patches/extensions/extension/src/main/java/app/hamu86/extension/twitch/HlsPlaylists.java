package app.hamu86.extension.twitch;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * HLS playlist helpers. No Android dependencies, so this can be unit tested on a desktop JVM.
 * <p>
 * Based on the playlist handling of TwitchAdSolutions vaft (MIT License).
 * https://github.com/pixeltris/TwitchAdSolutions
 */
public final class HlsPlaylists {
    /** Text Twitch puts in playlists that contain ads (server side inserted "stitched" ads). */
    public static final String AD_SIGNIFIER = "stitched";

    private HlsPlaylists() {
    }

    /** One quality of a master playlist. */
    public static final class Variant {
        public final String url;
        public final String resolution;
        public final String frameRate;
        public final String codecs;

        Variant(String url, String resolution, String frameRate, String codecs) {
            this.url = url;
            this.resolution = resolution;
            this.frameRate = frameRate;
            this.codecs = codecs;
        }

        /** "avc", "hev", "av0" etc. Used so a backup stream is only used with the same codec. */
        public String codecFamily() {
            return HlsPlaylists.codecFamily(codecs);
        }

        @Override
        public String toString() {
            return resolution + "@" + frameRate + " " + codecs;
        }
    }

    public static boolean hasAds(String playlist) {
        return playlist != null && playlist.contains(AD_SIGNIFIER);
    }

    static String codecFamily(String codecs) {
        if (codecs == null) return "";
        String first = codecs.split(",")[0].trim().toLowerCase();
        if (first.startsWith("hvc") || first.startsWith("hev")) return "hevc";
        if (first.startsWith("av01") || first.startsWith("av1")) return "av1";
        if (first.startsWith("avc")) return "avc";
        return first.length() >= 3 ? first.substring(0, 3) : first;
    }

    private static String[] lines(String text) {
        return text.replace("\r", "").split("\n", -1);
    }

    /** Parses the attribute list of a tag such as #EXT-X-STREAM-INF. Quoted values may contain commas. */
    public static Map<String, String> parseAttributes(String line) {
        Map<String, String> result = new LinkedHashMap<>();
        int colon = line.indexOf(':');
        String text = colon >= 0 && line.startsWith("#") ? line.substring(colon + 1) : line;

        int i = 0;
        final int length = text.length();
        while (i < length) {
            int equals = text.indexOf('=', i);
            if (equals < 0) break;
            String key = text.substring(i, equals).trim();
            int valueStart = equals + 1;
            String value;
            int next;
            if (valueStart < length && text.charAt(valueStart) == '"') {
                int endQuote = text.indexOf('"', valueStart + 1);
                if (endQuote < 0) endQuote = length;
                value = text.substring(valueStart + 1, endQuote);
                next = text.indexOf(',', endQuote);
            } else {
                next = text.indexOf(',', valueStart);
                value = text.substring(valueStart, next < 0 ? length : next);
            }
            result.put(key, value);
            if (next < 0) break;
            i = next + 1;
        }
        return result;
    }

    /** All qualities of a master playlist, in playlist order. */
    public static List<Variant> parseVariants(String master) {
        List<Variant> variants = new ArrayList<>();
        String[] lines = lines(master);
        for (int i = 0; i < lines.length - 1; i++) {
            String line = lines[i];
            String next = lines[i + 1].trim();
            if (line.startsWith("#EXT-X-STREAM-INF") && next.contains(".m3u8")) {
                Map<String, String> attributes = parseAttributes(line);
                variants.add(new Variant(
                        next,
                        attributes.get("RESOLUTION"),
                        attributes.get("FRAME-RATE"),
                        attributes.get("CODECS")
                ));
            }
        }
        return variants;
    }

    private static long pixels(String resolution) {
        if (resolution == null) return 0;
        String[] parts = resolution.toLowerCase().split("x");
        if (parts.length != 2) return 0;
        try {
            return Long.parseLong(parts[0].trim()) * Long.parseLong(parts[1].trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /**
     * Finds the quality of a backup master playlist that matches the quality the player selected.
     *
     * @return The media playlist url, or null if the backup has no quality with the same codec.
     */
    public static String findMatchingVariantUrl(String backupMaster, Variant target) {
        List<Variant> variants = parseVariants(backupMaster);
        final String family = target.codecFamily();

        // Audio only has no resolution. Match by codecs.
        if (target.resolution == null) {
            for (Variant variant : variants) {
                if (variant.resolution == null && sameText(variant.codecs, target.codecs)) {
                    return variant.url;
                }
            }
            return null;
        }

        String exactResolution = null;
        String closest = null;
        long closestDifference = Long.MAX_VALUE;
        final long targetPixels = pixels(target.resolution);

        for (Variant variant : variants) {
            if (variant.resolution == null || !family.equals(variant.codecFamily())) continue;

            if (variant.resolution.equals(target.resolution)) {
                if (sameText(variant.frameRate, target.frameRate)) {
                    return variant.url;
                }
                if (exactResolution == null) exactResolution = variant.url;
            }

            long difference = Math.abs(pixels(variant.resolution) - targetPixels);
            if (difference < closestDifference) {
                closestDifference = difference;
                closest = variant.url;
            }
        }
        return exactResolution != null ? exactResolution : closest;
    }

    private static boolean sameText(String a, String b) {
        if (a == null) return b == null;
        if (b == null) return false;
        // Frame rates can be "30.000" or "30".
        try {
            return Double.parseDouble(a) == Double.parseDouble(b);
        } catch (NumberFormatException ex) {
            return a.equals(b);
        }
    }

    /**
     * Removes ad segments from a media playlist.
     * <p>
     * This is only used if no backup stream without ads could be loaded.
     * Ad segments are segments where the #EXTINF title is not "live".
     * The playlist must stay valid for a live HLS player:
     * <ul>
     *     <li>Ads before the first live segment are removed and the media sequence number
     *     is increased, so the remaining segments keep their sequence numbers.</li>
     *     <li>At the first ad segment after a live segment the playlist ends.
     *     The player then waits for more segments instead of playing the ad.</li>
     * </ul>
     * Ad markers and low latency prefetch segments are removed,
     * so the app shows no ad overlay and the player cannot prefetch ad segments.
     */
    public static String stripAdSegments(String playlist) {
        String[] lines = lines(playlist);

        List<String> header = new ArrayList<>();
        List<List<String>> segments = new ArrayList<>();
        List<String> pending = new ArrayList<>();
        List<Boolean> segmentIsAd = new ArrayList<>();
        boolean pendingIsAd = false;
        boolean seenSegment = false;

        for (String line : lines) {
            if (line.isEmpty()) continue;

            // Ad markers and prefetch segments.
            if (line.contains(AD_SIGNIFIER)) continue;
            if (line.startsWith("#EXT-X-TWITCH-PREFETCH")) continue;

            if (!seenSegment && isHeaderTag(line)) {
                header.add(line);
                continue;
            }

            if (line.startsWith("#EXTINF")) {
                pendingIsAd = !line.contains(",live");
            }

            pending.add(line);
            if (!line.startsWith("#")) {
                // Segment url, end of this segment.
                seenSegment = true;
                segments.add(pending);
                segmentIsAd.add(pendingIsAd);
                pending = new ArrayList<>();
                pendingIsAd = false;
            }
        }

        int firstLive = segmentIsAd.indexOf(Boolean.FALSE);
        int removedBefore = firstLive < 0 ? segments.size() : firstLive;
        int removedDiscontinuities = 0;
        for (int i = 0; i < removedBefore; i++) {
            for (String line : segments.get(i)) {
                if (line.equals("#EXT-X-DISCONTINUITY")) removedDiscontinuities++;
            }
        }

        StringBuilder out = new StringBuilder();
        boolean wroteDiscontinuitySequence = false;
        for (String line : header) {
            if (line.startsWith("#EXT-X-MEDIA-SEQUENCE:") && removedBefore > 0) {
                long sequence = parseLong(line.substring(line.indexOf(':') + 1), 0);
                line = "#EXT-X-MEDIA-SEQUENCE:" + (sequence + removedBefore);
            } else if (line.startsWith("#EXT-X-DISCONTINUITY-SEQUENCE:")) {
                long sequence = parseLong(line.substring(line.indexOf(':') + 1), 0);
                line = "#EXT-X-DISCONTINUITY-SEQUENCE:" + (sequence + removedDiscontinuities);
                wroteDiscontinuitySequence = true;
            }
            out.append(line).append('\n');
        }
        if (!wroteDiscontinuitySequence && removedDiscontinuities > 0) {
            out.append("#EXT-X-DISCONTINUITY-SEQUENCE:").append(removedDiscontinuities).append('\n');
        }

        if (firstLive >= 0) {
            for (int i = firstLive; i < segments.size(); i++) {
                if (segmentIsAd.get(i)) break; // An ad starts. End the playlist here.
                for (String line : segments.get(i)) {
                    out.append(line).append('\n');
                }
            }
        }
        return out.toString();
    }

    private static boolean isHeaderTag(String line) {
        return line.startsWith("#EXTM3U")
                || line.startsWith("#EXT-X-VERSION")
                || line.startsWith("#EXT-X-TARGETDURATION")
                || line.startsWith("#EXT-X-MEDIA-SEQUENCE")
                || line.startsWith("#EXT-X-DISCONTINUITY-SEQUENCE")
                || line.startsWith("#EXT-X-PLAYLIST-TYPE")
                || line.startsWith("#EXT-X-INDEPENDENT-SEGMENTS")
                || line.startsWith("#EXT-X-START")
                || line.startsWith("#EXT-X-SERVER-CONTROL")
                || line.startsWith("#EXT-X-TWITCH-ELAPSED-SECS")
                || line.startsWith("#EXT-X-TWITCH-TOTAL-SECS")
                || line.startsWith("#EXT-X-TWITCH-LIVE-SEQUENCE")
                || line.startsWith("#EXT-X-TWITCH-INFO")
                || line.startsWith("#EXT-X-SESSION");
    }

    private static long parseLong(String text, long fallback) {
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
