package io.github.sabopura.violatv.ads;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A stream's media playlist from Twitch (HLS), read just enough to find its ads and to serve it under the
 * stream's own segment numbers. Twitch numbers a stream's segments the same in every session and rendition
 * (EXT-X-TWITCH-LIVE-SEQUENCE), so segments from another session can stand in for a session's own.
 */
final class Playlist {
    private static final Pattern MEDIA_SEQUENCE = Pattern.compile("^#EXT-X-MEDIA-SEQUENCE:(\\d+)");
    private static final Pattern LIVE_SEQUENCE = Pattern.compile("^#EXT-X-TWITCH-LIVE-SEQUENCE:(\\d+)");
    private static final Pattern DISCONTINUITY_SEQUENCE = Pattern.compile("^#EXT-X-DISCONTINUITY-SEQUENCE:(\\d+)");
    private static final Pattern CLASS = Pattern.compile("CLASS=\"([^\"]*)\"");
    private static final Pattern SOURCE = Pattern.compile("X-TV-TWITCH-STREAM-SOURCE=\"([^\"]*)\"");
    /** Cues of an ad, which no longer hold once the ad is gone from what is served. */
    private static final Set<String> AD_CUES = set("twitch-stitched-ad", "twitch-ad-quartile");
    /** Cues that name the session a playlist came from (they reach the player's watch reports and trigger URL). */
    private static final Set<String> SESSION_CUES = set("twitch-assignment", "twitch-session", "twitch-trigger");

    /** A segment: its number in the stream, its title (a stream's is "live", an ad's is the ad server's), and its lines. */
    static final class Segment {
        long sequence;
        final String title;
        final List<String> lines;
        /** Whether [sequence] is the stream's own number (else only this session's, as in a preroll's playlist). */
        boolean numbered;

        Segment(long sequence, String title, List<String> lines) {
            this.sequence = sequence;
            this.title = title;
            this.lines = lines;
        }

        boolean ad() {
            return !title.isEmpty() && !title.startsWith("live");
        }
    }

    /** The lines before the first segment, and after the last (prefetch hints). */
    final List<String> head = new ArrayList<>();
    final List<String> tail = new ArrayList<>();
    final List<Segment> segments = new ArrayList<>();
    /** The discontinuities Twitch's own playlist says have left it. */
    long discontinuities;
    /** Whether Twitch marked the stream as ended (#EXT-X-ENDLIST). */
    boolean ended;

    private Playlist() {
    }

    private static Set<String> set(String... values) {
        Set<String> set = new java.util.HashSet<>();
        Collections.addAll(set, values);
        return set;
    }

    /**
     * Reads a media playlist and numbers its segments by the stream's own numbering. Twitch gives that number
     * for the segment after each EXT-X-TWITCH-LIVE-SEQUENCE line: in the head for the first segment, and in
     * the middle where the stream comes back after an ad. The ones after count on from it; ads before the
     * first such line (a preroll) count back from it. A playlist without one (a preroll that hasn't ended)
     * keeps the session's own numbers, and its segments are not [Segment.numbered].
     */
    static Playlist read(String text) {
        Playlist playlist = new Playlist();
        long media = 0;
        List<long[]> anchors = new ArrayList<>();
        List<String> pending = new ArrayList<>();
        String title = "";
        boolean inSegments = false;
        for (String line : text.split("\r?\n")) {
            if (line.isEmpty()) continue;
            if (line.equals("#EXT-X-ENDLIST")) playlist.ended = true;
            Matcher found = MEDIA_SEQUENCE.matcher(line);
            if (found.find()) media = Long.parseLong(found.group(1));
            found = LIVE_SEQUENCE.matcher(line);
            if (found.find()) {
                anchors.add(new long[] {playlist.segments.size(), Long.parseLong(found.group(1))});
                if (inSegments) continue;
            }
            found = DISCONTINUITY_SEQUENCE.matcher(line);
            if (found.find()) {
                playlist.discontinuities = Long.parseLong(found.group(1));
                continue;
            }
            if (!inSegments && (line.startsWith("#EXT-X-PROGRAM-DATE-TIME") || line.startsWith("#EXTINF") || line.equals("#EXT-X-DISCONTINUITY") || line.startsWith("#EXT-X-MAP:"))) {
                inSegments = true;
            }
            if (!inSegments) {
                playlist.head.add(line);
                continue;
            }
            pending.add(line);
            if (line.startsWith("#EXTINF")) {
                int comma = line.indexOf(',');
                title = comma < 0 ? "" : line.substring(comma + 1).trim();
            } else if (!line.startsWith("#")) {
                playlist.segments.add(new Segment(media + playlist.segments.size(), title, pending));
                pending = new ArrayList<>();
                title = "";
            }
        }
        playlist.tail.addAll(pending);
        // Each segment counts from the nearest anchor before it, or back from the first one after it.
        for (int i = 0; i < playlist.segments.size() && !anchors.isEmpty(); i++) {
            long[] from = anchors.get(0);
            for (long[] at : anchors) {
                if (at[0] <= i) from = at;
            }
            Segment segment = playlist.segments.get(i);
            segment.sequence = from[1] + (i - from[0]);
            segment.numbered = true;
        }
        return playlist;
    }

    /** Whether a segment after [served] (the last one the player has) is an ad; a preroll's unnumbered ads always are. */
    boolean adAfter(long served) {
        for (Segment segment : segments) {
            if (segment.ad() && (!segment.numbered || segment.sequence > served)) return true;
        }
        return false;
    }

    boolean hasAd() {
        return adAfter(Long.MIN_VALUE);
    }

    /**
     * Whether this playlist carries live segments ready to serve from [first] and past [served]: either no ads at all
     * (with at least one segment at or past [first]), or its ad break has already ended and numbered live segments
     * follow its last ad (while old ad segments leave the 30s HLS window).
     */
    boolean cleanAfter(long first, long served) {
        return cleanPast(first, Math.max(lastAd(), served));
    }

    /** As [cleanAfter], for an already-open session reloading between 2s segment ticks (when last() still equals served). */
    boolean cleanReload(long first) {
        return cleanPast(first, lastAd());
    }

    private boolean cleanPast(long first, long past) {
        if (segments.isEmpty() || ended) return false;
        if (!hasAd()) return hasSegmentsFrom(Math.max(first, 0));
        for (Segment segment : segments) {
            if (!segment.numbered) return false;
            if (segment.sequence > past && segment.sequence >= first) return true;
        }
        return false;
    }

    /** The number of the last ad segment, or -1. */
    long lastAd() {
        long last = -1;
        for (Segment segment : segments) {
            if (segment.ad()) last = segment.sequence;
        }
        return last;
    }

    long last() {
        return segments.isEmpty() ? -1 : segments.get(segments.size() - 1).sequence;
    }

    /** Whether this playlist has at least one segment at or past [from]. */
    boolean hasSegmentsFrom(long from) {
        for (Segment segment : segments) {
            if (segment.sequence >= from) return true;
        }
        return false;
    }

    /**
     * Whether this main playlist can safely resume playback after a backup served up to [served] from [first]:
     * no ads past [served], and at least one numbered live segment at or past [Math.max(first, lastAd() + 1)]
     * (and while old ads remain in the window, its live edge has reached [served] so playback doesn't jump backwards).
     */
    boolean canResume(long first, long served) {
        if (adAfter(served)) return false;
        long from = Math.max(Math.max(first, 0), lastAd() + 1);
        long lastLive = -1;
        for (Segment segment : segments) {
            if (segment.numbered && !segment.ad() && segment.sequence >= from) lastLive = segment.sequence;
        }
        if (lastLive < 0) return false;
        return !hasAd() || lastLive >= served;
    }

    /**
     * The playlist as served: from segment [first] on, numbered by the stream, with a discontinuity before
     * each segment in [breaks] (where the picture changed size or rescued mid-break), without ad cues once no ad is
     * served ([withoutAds]), without the cues naming its session when it is another session's ([foreign]), and with a
     * "twitch-stream-source=live" cue on any segment in [liveCues] while that segment remains in the served window.
     */
    String serve(long first, Set<Long> breaks, Set<Long> liveCues, boolean withoutAds, boolean foreign) {
        List<Segment> kept = new ArrayList<>();
        String carriedMap = null;
        String carriedAdCue = null;
        for (Segment segment : segments) {
            if (segment.sequence >= first) {
                kept.add(segment);
            } else {
                for (String line : segment.lines) {
                    if (line.equals("#EXT-X-DISCONTINUITY")) carriedMap = null;
                    else if (line.startsWith("#EXT-X-MAP:") && !(withoutAds && segment.ad())) carriedMap = line;
                    else if (!withoutAds && segment.ad() && isStitchedAdCue(line)) carriedAdCue = line;
                }
                if (!segment.ad()) carriedAdCue = null;
            }
        }
        long start = kept.isEmpty() ? Math.max(first, last() + 1) : kept.get(0).sequence;
        // A discontinuity that left the window still counts, so the player keeps its place.
        // Twitch's own discontinuities mark where its ads begin and end, so they go with the ads.
        long gone = withoutAds ? 0 : discontinuities;
        for (long at : breaks) {
            if (at < start) gone++;
        }
        StringBuilder out = new StringBuilder();
        for (String line : head) {
            if (line.startsWith("#EXT-X-MEDIA-SEQUENCE:")) {
                out.append("#EXT-X-MEDIA-SEQUENCE:").append(start).append('\n');
                if (gone > 0) out.append("#EXT-X-DISCONTINUITY-SEQUENCE:").append(gone).append('\n');
                // The stream's number of the first segment, which a preroll's playlist has only further down.
                if (!kept.isEmpty() && kept.get(0).numbered) out.append("#EXT-X-TWITCH-LIVE-SEQUENCE:").append(start).append('\n');
                continue;
            }
            if (line.startsWith("#EXT-X-TWITCH-LIVE-SEQUENCE:")) continue;
            if (!dropped(line, withoutAds, foreign)) out.append(line).append('\n');
        }
        boolean emitMap = carriedMap != null;
        boolean emitAdCue = carriedAdCue != null;
        for (Segment segment : kept) {
            if (emitAdCue) {
                if (segment.ad() && !hasStitchedAdCue(segment)) out.append(carriedAdCue).append('\n');
                emitAdCue = false;
            }
            if (liveCues.contains(segment.sequence) && !hasLiveSourceCue(segment)) {
                String dateTime = programDateTime(segment);
                if (dateTime != null) {
                    out.append("#EXT-X-DATERANGE:ID=\"source-live-").append(segment.sequence)
                            .append("\",CLASS=\"twitch-stream-source\",START-DATE=\"").append(dateTime)
                            .append("\",END-ON-NEXT=YES,X-TV-TWITCH-STREAM-SOURCE=\"live\"\n");
                }
            }
            if (breaks.contains(segment.sequence)) out.append("#EXT-X-DISCONTINUITY\n");
            if (emitMap) {
                if (mapLine(segment) == null && !hasDiscontinuity(segment)) out.append(carriedMap).append('\n');
                emitMap = false;
            }
            for (String line : segment.lines) {
                if (withoutAds && line.equals("#EXT-X-DISCONTINUITY")) continue;
                if (!dropped(line, withoutAds, foreign)) out.append(line).append('\n');
            }
        }
        for (String line : tail) {
            if (!dropped(line, withoutAds, foreign)) out.append(line).append('\n');
        }
        return out.toString();
    }

    static String mapLine(Segment segment) {
        String last = null;
        for (String line : segment.lines) {
            if (line.startsWith("#EXT-X-MAP:")) last = line;
        }
        return last;
    }

    static boolean hasDiscontinuity(Segment segment) {
        for (String line : segment.lines) {
            if (line.equals("#EXT-X-DISCONTINUITY")) return true;
        }
        return false;
    }

    static String programDateTime(Segment segment) {
        for (String line : segment.lines) {
            if (line.startsWith("#EXT-X-PROGRAM-DATE-TIME:")) {
                return line.substring("#EXT-X-PROGRAM-DATE-TIME:".length()).trim();
            }
        }
        return null;
    }

    static boolean isStitchedAdCue(String line) {
        return line.startsWith("#EXT-X-DATERANGE") && line.contains("CLASS=\"twitch-stitched-ad\"");
    }

    static boolean hasStitchedAdCue(Segment segment) {
        for (String line : segment.lines) {
            if (isStitchedAdCue(line)) return true;
        }
        return false;
    }

    static boolean hasLiveSourceCue(Segment segment) {
        for (String line : segment.lines) {
            if (line.startsWith("#EXT-X-DATERANGE") && line.contains("CLASS=\"twitch-stream-source\"")
                    && line.contains("X-TV-TWITCH-STREAM-SOURCE=\"live\"")) return true;
        }
        return false;
    }

    /** Whether a cue [line] goes: an ad's once no ad is served, a session's when it is another session's. */
    static boolean dropped(String line, boolean withoutAds, boolean foreign) {
        if (!line.startsWith("#EXT-X-DATERANGE")) return false;
        Matcher kind = CLASS.matcher(line);
        String name = kind.find() ? kind.group(1) : "";
        if (foreign && SESSION_CUES.contains(name)) return true;
        if (!withoutAds) return false;
        if (AD_CUES.contains(name)) return true;
        Matcher source = SOURCE.matcher(line);
        return "twitch-stream-source".equals(name) && source.find() && !"live".equals(source.group(1));
    }
}
