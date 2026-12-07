package io.github.luckylunch6727.twitch.extension.adblock;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Reads and rewrites HLS playlists of Twitch.
 * <p>
 * A media playlist lists the segments of one quality. Twitch inserts ads as segments whose
 * {@code #EXTINF} title is not "live" (for example "Amazon|..."), announced by an
 * {@code #EXT-X-DATERANGE} with the class "twitch-stitched-ad".
 */
final class Playlists {
    private Playlists() {
    }

    // region Master playlist.

    /** One quality of a master playlist. */
    static final class Variant {
        final String url;
        final int width;
        final int height;
        final int frameRate;
        final long bandwidth;
        final boolean audioOnly;

        Variant(String url, int width, int height, int frameRate, long bandwidth, boolean audioOnly) {
            this.url = url;
            this.width = width;
            this.height = height;
            this.frameRate = frameRate;
            this.bandwidth = bandwidth;
            this.audioOnly = audioOnly;
        }

        boolean sameQuality(Variant other) {
            return audioOnly == other.audioOnly && height == other.height
                    && Math.abs(frameRate - other.frameRate) <= 2;
        }
    }

    static boolean isMaster(String text) {
        return text.startsWith("#EXTM3U") && text.contains("#EXT-X-STREAM-INF");
    }

    static boolean isMedia(String text) {
        return text.startsWith("#EXTM3U") && text.contains("#EXTINF");
    }

    static List<Variant> variants(String master, String baseUrl) {
        List<Variant> variants = new ArrayList<>();
        String[] lines = master.split("\r?\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (!line.startsWith("#EXT-X-STREAM-INF:")) continue;
            String url = null;
            for (int j = i + 1; j < lines.length; j++) {
                String next = lines[j].trim();
                if (next.isEmpty() || next.startsWith("#")) continue;
                url = next;
                break;
            }
            if (url == null) continue;
            String attributes = line.substring("#EXT-X-STREAM-INF:".length());
            int width = 0;
            int height = 0;
            String resolution = attribute(attributes, "RESOLUTION");
            if (resolution != null) {
                int x = resolution.indexOf('x');
                if (x > 0) {
                    width = parseInt(resolution.substring(0, x));
                    height = parseInt(resolution.substring(x + 1));
                }
            }
            int frameRate = Math.round(parseFloat(attribute(attributes, "FRAME-RATE")));
            long bandwidth = parseLong(attribute(attributes, "BANDWIDTH"));
            String video = attribute(attributes, "VIDEO");
            boolean audioOnly = height == 0 || (video != null && video.toLowerCase(Locale.ROOT).contains("audio"));
            variants.add(new Variant(resolve(baseUrl, url), width, height, frameRate, bandwidth, audioOnly));
        }
        return variants;
    }

    /** Value of an attribute of an #EXT-X tag, without quotes, or null. */
    static String attribute(String attributes, String name) {
        int index = 0;
        while (index < attributes.length()) {
            int found = attributes.indexOf(name + "=", index);
            if (found < 0) return null;
            if (found == 0 || attributes.charAt(found - 1) == ',') {
                int start = found + name.length() + 1;
                if (start < attributes.length() && attributes.charAt(start) == '"') {
                    int end = attributes.indexOf('"', start + 1);
                    return end < 0 ? attributes.substring(start + 1) : attributes.substring(start + 1, end);
                }
                int end = attributes.indexOf(',', start);
                return end < 0 ? attributes.substring(start) : attributes.substring(start, end);
            }
            index = found + 1;
        }
        return null;
    }

    // endregion

    // region Media playlist.

    /** What a media playlist contains. */
    static final class AdInfo {
        int segments;
        int adSegments;
        boolean hasSignifier;

        /** True if no segment has a title, then only the ad markers tell about ads. */
        boolean titlesMissing;

        /**
         * An ad marker counts even before the ad segments arrive: the app starts its ad mode
         * (the "thank you for watching this ad" banner, no player controls) from the marker
         * alone, and never leaves it if the ad then does not play. So the player must not see it.
         */
        boolean hasAds() {
            return adSegments > 0 || hasSignifier;
        }
    }

    static AdInfo inspect(String media, AdblockConfig config) {
        AdInfo info = new AdInfo();
        boolean anyTitle = false;
        for (String line : media.split("\r?\n")) {
            if (line.startsWith("#EXTINF:")) {
                info.segments++;
                String title = segmentTitle(line);
                if (!title.isEmpty()) anyTitle = true;
                if (!title.isEmpty() && !isLiveTitle(title, config)) info.adSegments++;
            } else if (line.startsWith("#EXT-X-")) {
                for (String signifier : config.adSignifiers) {
                    if (line.contains(signifier)) {
                        info.hasSignifier = true;
                        break;
                    }
                }
            }
        }
        info.titlesMissing = !anyTitle;
        return info;
    }

    /** Result of {@link #strip}. */
    static final class StripResult {
        final String playlist;
        final int removed;

        StripResult(String playlist, int removed) {
            this.playlist = playlist;
            this.removed = removed;
        }
    }

    /**
     * Removes the ad segments, the ad date ranges and the prefetch hints.
     * The media sequence (and discontinuity sequence) are moved forward by what was removed
     * before the first remaining segment, so the player keeps counting segments correctly.
     * If every segment was an ad, the playlist has no segments and the player waits for the next one.
     */
    static StripResult strip(String media, AdblockConfig config) {
        String[] lines = media.split("\r?\n");
        List<String> header = new ArrayList<>();
        List<String> body = new ArrayList<>();
        List<String> pendingTags = new ArrayList<>();
        String pendingInf = null;
        boolean inSegments = false;
        int removed = 0;
        int removedBeforeFirstKept = 0;
        int discontinuitiesBeforeFirstKept = 0;
        boolean keptAny = false;
        long mediaSequence = -1;
        long discontinuitySequence = -1;

        for (String line : lines) {
            if (line.isEmpty()) continue;
            if (line.startsWith("#EXT-X-MEDIA-SEQUENCE:")) {
                mediaSequence = parseLong(line.substring("#EXT-X-MEDIA-SEQUENCE:".length()));
                continue;
            }
            if (line.startsWith("#EXT-X-DISCONTINUITY-SEQUENCE:")) {
                discontinuitySequence = parseLong(line.substring("#EXT-X-DISCONTINUITY-SEQUENCE:".length()));
                continue;
            }
            if (line.startsWith("#EXT-X-DATERANGE") && isAdLine(line, config)) continue;
            if (line.startsWith("#EXT-X-TWITCH-PREFETCH:")) continue;

            if (line.startsWith("#EXTINF:")) {
                inSegments = true;
                pendingInf = line;
                continue;
            }
            if (!line.startsWith("#")) {
                // Segment URI.
                if (pendingInf == null) {
                    (inSegments ? body : header).add(line);
                    continue;
                }
                String title = segmentTitle(pendingInf);
                boolean ad = !title.isEmpty() && !isLiveTitle(title, config);
                if (ad) {
                    removed++;
                    if (!keptAny) {
                        removedBeforeFirstKept++;
                        for (String tag : pendingTags) {
                            if (tag.startsWith("#EXT-X-DISCONTINUITY") && !tag.startsWith("#EXT-X-DISCONTINUITY-SEQUENCE")) {
                                discontinuitiesBeforeFirstKept++;
                            }
                        }
                    }
                } else {
                    keptAny = true;
                    body.addAll(pendingTags);
                    body.add(pendingInf);
                    body.add(line);
                }
                pendingTags.clear();
                pendingInf = null;
                continue;
            }
            // Other tags: before the first segment they belong to the header,
            // after it they belong to the next segment.
            if (!inSegments && !isSegmentTag(line)) {
                header.add(line);
            } else {
                inSegments = true;
                pendingTags.add(line);
            }
        }
        // Tags after the last segment, such as #EXT-X-ENDLIST.
        for (String tag : pendingTags) {
            if (!isSegmentTag(tag)) body.add(tag);
        }

        StringBuilder out = new StringBuilder(media.length());
        for (String line : header) out.append(line).append('\n');
        if (mediaSequence >= 0) {
            out.append("#EXT-X-MEDIA-SEQUENCE:").append(mediaSequence + removedBeforeFirstKept).append('\n');
        }
        if (discontinuitySequence >= 0 || discontinuitiesBeforeFirstKept > 0) {
            long base = Math.max(0, discontinuitySequence);
            out.append("#EXT-X-DISCONTINUITY-SEQUENCE:").append(base + discontinuitiesBeforeFirstKept).append('\n');
        }
        for (String line : body) out.append(line).append('\n');
        return new StripResult(out.toString(), removed);
    }

    /** Tags that describe the next segment. */
    static boolean isSegmentTag(String line) {
        return line.startsWith("#EXT-X-PROGRAM-DATE-TIME") || line.startsWith("#EXT-X-DISCONTINUITY")
                || line.startsWith("#EXT-X-BYTERANGE") || line.startsWith("#EXT-X-KEY")
                || line.startsWith("#EXT-X-MAP") || line.startsWith("#EXT-X-GAP")
                || line.startsWith("#EXT-X-DATERANGE");
    }

    private static boolean isAdLine(String line, AdblockConfig config) {
        for (String signifier : config.adSignifiers) {
            if (line.contains(signifier)) return true;
        }
        return false;
    }

    /** "#EXTINF:2.000,live" gives "live". */
    private static String segmentTitle(String extinf) {
        int comma = extinf.indexOf(',');
        return comma < 0 ? "" : extinf.substring(comma + 1).trim();
    }

    private static boolean isLiveTitle(String title, AdblockConfig config) {
        return title.toLowerCase(Locale.ROOT).startsWith(config.liveSegmentTitle.toLowerCase(Locale.ROOT));
    }

    // endregion

    static String resolve(String base, String url) {
        try {
            return base == null ? url : URI.create(base).resolve(url).toString();
        } catch (Throwable t) {
            return url;
        }
    }

    private static int parseInt(String value) {
        try {
            return value == null ? 0 : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static long parseLong(String value) {
        try {
            return value == null ? 0 : Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static float parseFloat(String value) {
        try {
            return value == null ? 0 : Float.parseFloat(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
