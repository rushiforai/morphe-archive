package io.github.luckylunch6727.twitch.extension.adblock;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps the segment numbers that the player sees consistent.
 * <p>
 * The player counts segments with {@code #EXT-X-MEDIA-SEQUENCE}. Playlists of other player
 * types number the same segments differently, and removing ad segments shifts the numbers too.
 * If the numbers jump back, the player waits for segments it thinks it already has, and the
 * video stops. So each segment gets its own number here, the first time it is given to the
 * player, and keeps it. The same segment in another playlist is found by its time
 * ({@code #EXT-X-PROGRAM-DATE-TIME}), or by its address within the same playlist.
 * <p>
 * The player expects the same number for the same moment in every quality, because it moves
 * between qualities by number. So the numbers are kept per stream, not per quality.
 * <p>
 * Without ads, the numbers are the same as in the original playlist.
 */
final class Sequencer {
    private static final int MAX_KNOWN_SEGMENTS = 120;
    private static final int MAX_PLAYLISTS = 40;
    /** Two segments with times closer than this are the same segment. */
    private static final long SAME_TIME_MS = 300;

    private static final Map<String, State> STATES = new ConcurrentHashMap<>();

    private Sequencer() {
    }

    private static final class Known {
        final long time;
        final String uri;
        final long number;
        final long discontinuity;

        Known(long time, String uri, long number, long discontinuity) {
            this.time = time;
            this.uri = uri;
            this.number = number;
            this.discontinuity = discontinuity;
        }
    }

    private static final class State {
        final List<Known> known = new ArrayList<>();
        final Map<String, Long> offsets = new HashMap<>();
        /** First number given to the player, per playlist. It must never go back. */
        final Map<String, Long> firstNumbers = new HashMap<>();
        /** Source of the text last given to the player, per playlist. */
        final Map<String, String> lastSources = new HashMap<>();
        long lastNumber = -1;
        long lastDiscontinuity;
        long lastTime = -1;
    }

    private static final class Segment {
        final List<String> tags = new ArrayList<>();
        boolean discontinuity;
        long time = -1;
        String inf;
        String uri;
        long sourceNumber;
        long number;
        long discontinuityNumber;
    }

    /**
     * @param streamKey   The stream (all its qualities share the numbers), such as the channel.
     * @param playlistKey The media playlist that the player asked for, without query.
     * @param source      Where the text comes from: the original or a backup playlist, per quality.
     * @return The playlist with consistent numbers, or the given text if it cannot be read.
     */
    static String process(String streamKey, String playlistKey, String source, String text) {
        try {
            return processUnsafe(streamKey, playlistKey, source, text);
        } catch (Throwable t) {
            AdblockLog.error("sequence", t);
            return text;
        }
    }

    private static String processUnsafe(String streamKey, String playlistKey, String source, String text) {
        if (streamKey == null || playlistKey == null || text == null || !text.startsWith("#EXTM3U")) return text;

        // Parse.
        List<String> header = new ArrayList<>();
        List<String> trailer = new ArrayList<>();
        List<Segment> segments = new ArrayList<>();
        long mediaSequence = 0;
        long discontinuitySequence = 0;
        Segment pending = new Segment();
        boolean inSegments = false;
        for (String line : text.split("\r?\n")) {
            if (line.isEmpty()) continue;
            if (line.startsWith("#EXT-X-MEDIA-SEQUENCE:")) {
                mediaSequence = parseLong(line.substring("#EXT-X-MEDIA-SEQUENCE:".length()));
            } else if (line.startsWith("#EXT-X-DISCONTINUITY-SEQUENCE:")) {
                discontinuitySequence = parseLong(line.substring("#EXT-X-DISCONTINUITY-SEQUENCE:".length()));
            } else if (line.equals("#EXT-X-DISCONTINUITY")) {
                inSegments = true;
                pending.discontinuity = true;
            } else if (line.startsWith("#EXTINF:")) {
                inSegments = true;
                pending.inf = line;
            } else if (line.startsWith("#EXT-X-PROGRAM-DATE-TIME:")) {
                inSegments = true;
                pending.time = parseTime(line.substring("#EXT-X-PROGRAM-DATE-TIME:".length()));
                pending.tags.add(line);
            } else if (!line.startsWith("#")) {
                if (pending.inf == null) {
                    // A URI without #EXTINF, keep it where it is.
                    (inSegments ? pending.tags : header).add(line);
                    continue;
                }
                pending.uri = line;
                pending.sourceNumber = mediaSequence + segments.size();
                segments.add(pending);
                pending = new Segment();
            } else if (!inSegments && !Playlists.isSegmentTag(line)) {
                header.add(line);
            } else {
                inSegments = true;
                pending.tags.add(line);
            }
        }
        // Tags after the last segment, such as prefetch hints.
        if (pending.discontinuity) trailer.add("#EXT-X-DISCONTINUITY");
        trailer.addAll(pending.tags);
        if (segments.isEmpty()) return text;

        if (STATES.size() > MAX_PLAYLISTS) STATES.clear();
        State state = STATES.get(streamKey);
        if (state == null) {
            state = new State();
            STATES.put(streamKey, state);
        }

        synchronized (state) {
            boolean fresh = state.lastNumber < 0;
            String lastSource = state.lastSources.get(playlistKey);
            boolean sourceChanged = lastSource != null && !lastSource.equals(source);
            Long firstNumberValue = state.firstNumbers.get(playlistKey);
            long firstNumber = firstNumberValue == null ? -1 : firstNumberValue;

            // Segments before the first one already given to the player are older than what it
            // has, unless none is known (then all are new).
            int start = 0;
            Known[] matches = new Known[segments.size()];
            for (int i = 0; i < segments.size(); i++) matches[i] = find(state, segments.get(i));
            for (int i = 0; i < segments.size(); i++) {
                if (matches[i] != null) {
                    start = i;
                    break;
                }
            }

            List<Segment> out = new ArrayList<>();
            for (int i = start; i < segments.size(); i++) {
                Segment segment = segments.get(i);
                Known known = matches[i];
                Segment previous = out.isEmpty() ? null : out.get(out.size() - 1);
                if (known != null) {
                    segment.number = known.number;
                    segment.discontinuityNumber = known.discontinuity;
                } else if (previous != null) {
                    segment.number = previous.number + 1;
                    segment.discontinuityNumber = previous.discontinuityNumber + (segment.discontinuity ? 1 : 0);
                } else if (fresh) {
                    segment.number = segment.sourceNumber;
                    segment.discontinuityNumber = discontinuitySequence + (segment.discontinuity ? 1 : 0);
                } else {
                    // New segment with nothing to align it to.
                    if (segment.time >= 0 && state.lastTime >= 0 && segment.time <= state.lastTime + SAME_TIME_MS) {
                        continue; // Older than what the player has.
                    }
                    Long offset = sourceChanged ? null : state.offsets.get(source);
                    long number = offset == null ? state.lastNumber + 1 : segment.sourceNumber + offset;
                    segment.number = Math.max(number, state.lastNumber + 1);
                    segment.discontinuityNumber = state.lastDiscontinuity + (segment.discontinuity ? 1 : 0);
                }

                if (segment.number < firstNumber) continue; // Never go back.
                if (previous != null) {
                    if (segment.number <= previous.number) continue;
                    if (segment.number > previous.number + 1) out.clear(); // Keep the newest run only.
                }
                out.add(segment);
            }

            if (out.isEmpty()) {
                // Nothing new yet. An empty playlist makes the player ask again.
                StringBuilder empty = new StringBuilder();
                for (String line : header) empty.append(line).append('\n');
                empty.append("#EXT-X-MEDIA-SEQUENCE:").append(Math.max(Math.max(state.lastNumber + 1, firstNumber), 0)).append('\n');
                empty.append("#EXT-X-DISCONTINUITY-SEQUENCE:").append(state.lastDiscontinuity).append('\n');
                return empty.toString();
            }

            // Remember.
            for (Segment segment : out) {
                if (find(state, segment) == null) {
                    state.known.add(new Known(segment.time, withoutQuery(segment.uri), segment.number,
                            segment.discontinuityNumber));
                }
            }
            while (state.known.size() > MAX_KNOWN_SEGMENTS) state.known.remove(0);
            Segment first = out.get(0);
            Segment last = out.get(out.size() - 1);
            long oldOffset = state.offsets.containsKey(source) ? state.offsets.get(source) : Long.MIN_VALUE;
            long offset = last.number - last.sourceNumber;
            state.offsets.put(source, offset);
            state.firstNumbers.put(playlistKey, first.number);
            state.lastNumber = Math.max(state.lastNumber, last.number);
            state.lastDiscontinuity = last.discontinuityNumber;
            for (Segment segment : out) state.lastTime = Math.max(state.lastTime, segment.time);
            if (sourceChanged || (!fresh && oldOffset != Long.MIN_VALUE && oldOffset != offset)) {
                AdblockLog.event("segment numbers aligned (" + (sourceChanged ? "playlist switched, " : "")
                        + "offset " + offset + ")");
            }
            state.lastSources.put(playlistKey, source);

            // Write.
            StringBuilder result = new StringBuilder(text.length() + 64);
            for (String line : header) result.append(line).append('\n');
            result.append("#EXT-X-MEDIA-SEQUENCE:").append(first.number).append('\n');
            result.append("#EXT-X-DISCONTINUITY-SEQUENCE:").append(first.discontinuityNumber).append('\n');
            long discontinuity = first.discontinuityNumber;
            for (Segment segment : out) {
                if (segment != first && segment.discontinuityNumber > discontinuity) {
                    result.append("#EXT-X-DISCONTINUITY\n");
                }
                discontinuity = segment.discontinuityNumber;
                for (String tag : segment.tags) result.append(tag).append('\n');
                result.append(segment.inf).append('\n');
                result.append(segment.uri).append('\n');
            }
            for (String line : trailer) result.append(line).append('\n');
            return result.toString();
        }
    }

    private static Known find(State state, Segment segment) {
        String uri = withoutQuery(segment.uri);
        for (int i = state.known.size() - 1; i >= 0; i--) {
            Known known = state.known.get(i);
            if (segment.time >= 0 && known.time >= 0) {
                if (Math.abs(segment.time - known.time) < SAME_TIME_MS) return known;
            } else if (uri != null && uri.equals(known.uri)) {
                return known;
            }
        }
        return null;
    }

    /** Forgets a playlist, for example when the stream is opened again. */
    static void forgetAll() {
        STATES.clear();
    }

    private static String withoutQuery(String url) {
        if (url == null) return null;
        int query = url.indexOf('?');
        return query < 0 ? url : url.substring(0, query);
    }

    private static long parseLong(String value) {
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** "2026-12-01T11:52:00.123Z" or with an offset such as "+09:00", in milliseconds, or -1. */
    static long parseTime(String value) {
        try {
            String text = value.trim();
            if (text.length() < 19) return -1;
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ROOT);
            format.setTimeZone(TimeZone.getTimeZone("UTC"));
            long time = format.parse(text.substring(0, 19)).getTime();
            int index = 19;
            if (index < text.length() && text.charAt(index) == '.') {
                int end = index + 1;
                while (end < text.length() && Character.isDigit(text.charAt(end))) end++;
                String fraction = (text.substring(index + 1, end) + "000").substring(0, 3);
                time += Long.parseLong(fraction);
                index = end;
            }
            if (index < text.length()) {
                char sign = text.charAt(index);
                if (sign == '+' || sign == '-') {
                    String zone = text.substring(index + 1).replace(":", "");
                    if (zone.length() >= 4) {
                        long minutes = Long.parseLong(zone.substring(0, 2)) * 60 + Long.parseLong(zone.substring(2, 4));
                        time += (sign == '+' ? -1 : 1) * minutes * 60_000L;
                    }
                }
            }
            return time;
        } catch (Throwable t) {
            return -1;
        }
    }
}
