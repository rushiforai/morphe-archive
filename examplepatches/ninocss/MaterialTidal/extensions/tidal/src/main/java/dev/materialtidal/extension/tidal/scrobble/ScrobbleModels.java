package dev.materialtidal.extension.tidal.scrobble;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure-JVM data models, threshold calculator, and lightweight JSON serializer/parser for
 * Last.fm &amp; ListenBrainz scrobbling.
 */
@SuppressWarnings("unused")
public final class ScrobbleModels {

    public static final int MIN_SCROBBLE_DURATION_SEC = 30;
    public static final long MAX_SCROBBLE_THRESHOLD_MS = 240_000L;

    private ScrobbleModels() {
    }

    /**
     * Computes the listening duration required before submitting a scrobble.
     * Follows the standard Last.fm / ListenBrainz rule:
     * tracks shorter than 30s are ineligible ({@code -1}); otherwise
     * {@code min(durationMs * thresholdPercent / 100, 240_000)}.
     */
    public static long computeThresholdMs(int durationSec, int thresholdPercent) {
        if (durationSec < MIN_SCROBBLE_DURATION_SEC) {
            return -1L;
        }
        int clampedPct = Math.max(25, Math.min(95, thresholdPercent));
        long durationMs = durationSec * 1000L;
        long target = (durationMs * clampedPct) / 100L;
        return Math.min(target, MAX_SCROBBLE_THRESHOLD_MS);
    }

    public static final class ScrobbleTrack {
        public final String trackId;
        public final String title;
        public final String artist;
        public final String album;
        public final String albumArtist;
        public final int durationSec;
        public final int trackNumber;
        public final long startedAtEpochSec;

        public ScrobbleTrack(
                String trackId,
                String title,
                String artist,
                String album,
                String albumArtist,
                int durationSec,
                int trackNumber,
                long startedAtEpochSec
        ) {
            this.trackId = nonNull(trackId);
            this.title = nonNull(title);
            this.artist = nonNull(artist);
            this.album = nonNull(album);
            this.albumArtist = nonNull(albumArtist);
            this.durationSec = Math.max(0, durationSec);
            this.trackNumber = Math.max(0, trackNumber);
            this.startedAtEpochSec = startedAtEpochSec;
        }

        public boolean isScrobbleEligible() {
            return !title.isEmpty() && !artist.isEmpty() && durationSec >= MIN_SCROBBLE_DURATION_SEC;
        }

        public boolean isNowPlayingEligible() {
            return !title.isEmpty() && !artist.isEmpty();
        }

        public String summary() {
            return artist + " – " + title;
        }

        public String toJson() {
            return "{"
                    + "\"trackId\":" + quoteJson(trackId)
                    + ",\"title\":" + quoteJson(title)
                    + ",\"artist\":" + quoteJson(artist)
                    + ",\"album\":" + quoteJson(album)
                    + ",\"albumArtist\":" + quoteJson(albumArtist)
                    + ",\"durationSec\":" + durationSec
                    + ",\"trackNumber\":" + trackNumber
                    + ",\"startedAtEpochSec\":" + startedAtEpochSec
                    + "}";
        }

        public static ScrobbleTrack fromMap(Map<String, Object> m) {
            return new ScrobbleTrack(
                    asString(m.get("trackId")),
                    asString(m.get("title")),
                    asString(m.get("artist")),
                    asString(m.get("album")),
                    asString(m.get("albumArtist")),
                    asInt(m.get("durationSec"), 0),
                    asInt(m.get("trackNumber"), 0),
                    asLong(m.get("startedAtEpochSec"), 0L)
            );
        }
    }

    public static final class QueuedScrobble {
        public final ScrobbleTrack track;
        public boolean pendingLastFm;
        public boolean pendingListenBrainz;
        public int attempts;
        public long nextRetryAtMs;

        public QueuedScrobble(
                ScrobbleTrack track,
                boolean pendingLastFm,
                boolean pendingListenBrainz,
                int attempts,
                long nextRetryAtMs
        ) {
            this.track = track;
            this.pendingLastFm = pendingLastFm;
            this.pendingListenBrainz = pendingListenBrainz;
            this.attempts = Math.max(0, attempts);
            this.nextRetryAtMs = Math.max(0L, nextRetryAtMs);
        }

        public boolean isComplete() {
            return !pendingLastFm && !pendingListenBrainz;
        }

        public String dedupeKey() {
            String idPart = track.trackId.isEmpty() ? (track.artist + "|" + track.title) : track.trackId;
            return idPart + "@" + track.startedAtEpochSec;
        }

        public String toJson() {
            return "{"
                    + "\"track\":" + track.toJson()
                    + ",\"pendingLastFm\":" + pendingLastFm
                    + ",\"pendingListenBrainz\":" + pendingListenBrainz
                    + ",\"attempts\":" + attempts
                    + ",\"nextRetryAtMs\":" + nextRetryAtMs
                    + "}";
        }

        @SuppressWarnings("unchecked")
        public static QueuedScrobble fromMap(Map<String, Object> m) {
            Object trackObj = m.get("track");
            if (!(trackObj instanceof Map)) {
                return null;
            }
            ScrobbleTrack track = ScrobbleTrack.fromMap((Map<String, Object>) trackObj);
            if (!track.isScrobbleEligible()) {
                return null;
            }
            return new QueuedScrobble(
                    track,
                    asBool(m.get("pendingLastFm"), false),
                    asBool(m.get("pendingListenBrainz"), false),
                    asInt(m.get("attempts"), 0),
                    asLong(m.get("nextRetryAtMs"), 0L)
            );
        }
    }

    public static String nonNull(String s) {
        return s == null ? "" : s.trim();
    }

    public static String quoteJson(String s) {
        if (s == null) {
            return "\"\"";
        }
        StringBuilder sb = new StringBuilder(s.length() + 2);
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    public static Object parseJson(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        return new MiniJsonParser(json).parseValue();
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseJsonObject(String json) {
        Object v = parseJson(json);
        return v instanceof Map ? (Map<String, Object>) v : null;
    }

    @SuppressWarnings("unchecked")
    public static List<Object> parseJsonArray(String json) {
        Object v = parseJson(json);
        return v instanceof List ? (List<Object>) v : null;
    }

    public static String asString(Object v) {
        return v == null ? "" : String.valueOf(v).trim();
    }

    public static boolean asBool(Object v, boolean fallback) {
        if (v instanceof Boolean) {
            return ((Boolean) v).booleanValue();
        }
        if (v instanceof String) {
            String s = ((String) v).trim();
            if ("true".equalsIgnoreCase(s)) return true;
            if ("false".equalsIgnoreCase(s)) return false;
        }
        return fallback;
    }

    public static int asInt(Object v, int fallback) {
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        if (v instanceof String) {
            try {
                return Integer.parseInt(((String) v).trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return fallback;
    }

    public static long asLong(Object v, long fallback) {
        if (v instanceof Number) {
            return ((Number) v).longValue();
        }
        if (v instanceof String) {
            try {
                return Long.parseLong(((String) v).trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return fallback;
    }

    private static final class MiniJsonParser {
        private final String s;
        private int pos;

        MiniJsonParser(String s) {
            this.s = s;
        }

        Object parseValue() {
            skipWs();
            if (pos >= s.length()) {
                return null;
            }
            char c = s.charAt(pos);
            if (c == '{') return parseObject();
            if (c == '[') return parseArray();
            if (c == '"') return parseString();
            if (c == 't' && s.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
            if (c == 'f' && s.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
            if (c == 'n' && s.startsWith("null", pos)) { pos += 4; return null; }
            return parseNumber();
        }

        private Map<String, Object> parseObject() {
            Map<String, Object> map = new LinkedHashMap<>();
            pos++; // {
            skipWs();
            if (pos < s.length() && s.charAt(pos) == '}') {
                pos++;
                return map;
            }
            while (pos < s.length()) {
                skipWs();
                if (pos >= s.length() || s.charAt(pos) != '"') break;
                String key = parseString();
                skipWs();
                if (pos < s.length() && s.charAt(pos) == ':') pos++;
                Object val = parseValue();
                map.put(key, val);
                skipWs();
                if (pos < s.length() && s.charAt(pos) == ',') {
                    pos++;
                } else {
                    if (pos < s.length() && s.charAt(pos) == '}') pos++;
                    break;
                }
            }
            return map;
        }

        private List<Object> parseArray() {
            List<Object> list = new ArrayList<>();
            pos++; // [
            skipWs();
            if (pos < s.length() && s.charAt(pos) == ']') {
                pos++;
                return list;
            }
            while (pos < s.length()) {
                list.add(parseValue());
                skipWs();
                if (pos < s.length() && s.charAt(pos) == ',') {
                    pos++;
                } else {
                    if (pos < s.length() && s.charAt(pos) == ']') pos++;
                    break;
                }
            }
            return list;
        }

        private String parseString() {
            pos++; // "
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\' && pos < s.length()) {
                    char e = s.charAt(pos++);
                    switch (e) {
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case '/': sb.append('/'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'u':
                            if (pos + 4 <= s.length()) {
                                String hex = s.substring(pos, pos + 4);
                                try {
                                    sb.append((char) Integer.parseInt(hex, 16));
                                } catch (NumberFormatException ignored) {
                                }
                                pos += 4;
                            }
                            break;
                        default:
                            sb.append(e);
                    }
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }

        private Number parseNumber() {
            int start = pos;
            boolean isFloat = false;
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c == '-' || c == '+' || (c >= '0' && c <= '9')) {
                    pos++;
                } else if (c == '.' || c == 'e' || c == 'E') {
                    isFloat = true;
                    pos++;
                } else {
                    break;
                }
            }
            String num = s.substring(start, pos);
            try {
                if (isFloat) {
                    return Double.parseDouble(num);
                }
                return Long.parseLong(num);
            } catch (NumberFormatException e) {
                return 0L;
            }
        }

        private void skipWs() {
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                    pos++;
                } else {
                    break;
                }
            }
        }
    }
}
