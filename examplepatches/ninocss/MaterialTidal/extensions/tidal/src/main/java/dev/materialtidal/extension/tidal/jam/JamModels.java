package dev.materialtidal.extension.tidal.jam;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pure-Java data models and join-link parser for MaterialTidal Jam Sessions.
 */
public final class JamModels {

    public static final int MODE_IDLE = 0;
    public static final int MODE_HOST = 1;
    public static final int MODE_GUEST = 2;

    private static final char[] CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final char[] TOKEN_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private JamModels() {
    }

    public static String generateSessionCode() {
        StringBuilder sb = new StringBuilder(7);
        for (int i = 0; i < 6; i++) {
            if (i == 3) {
                sb.append('-');
            }
            sb.append(CODE_ALPHABET[RANDOM.nextInt(CODE_ALPHABET.length)]);
        }
        return sb.toString();
    }

    public static String normalizeSessionCode(String code) {
        if (code == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < code.length(); i++) {
            char c = Character.toUpperCase(code.charAt(i));
            if ((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')) {
                sb.append(c);
            }
        }
        if (sb.length() == 6) {
            return sb.substring(0, 3) + "-" + sb.substring(3, 6);
        }
        return sb.toString();
    }

    /**
     * Strips non-alphanumeric characters, uppercases, and truncates to at most 6 code characters
     * (e.g. {@code "ab-c1 234"} -&gt; {@code "ABC123"}).
     */
    public static String sanitizeCodeDigits(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < raw.length() && sb.length() < 6; i++) {
            char c = Character.toUpperCase(raw.charAt(i));
            if ((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Returns {@code true} when trimmed input resembles a Jam join URL, custom scheme, WebSocket
     * relay URL, or bare {@code host:port} / dotted address rather than a 6-character room code.
     */
    public static boolean looksLikeJoinLink(String raw) {
        if (raw == null) {
            return false;
        }
        String t = raw.trim();
        if (t.isEmpty()) {
            return false;
        }
        String lower = t.toLowerCase(Locale.ROOT);
        return lower.startsWith("http://")
                || lower.startsWith("https://")
                || lower.startsWith("ws://")
                || lower.startsWith("wss://")
                || lower.startsWith("materialtidal://")
                || lower.startsWith("tidal://")
                || t.contains(":")
                || t.contains(".");
    }

    /**
     * Returns {@code true} when {@code raw} is a direct Jam deep-link URI targeting the patched
     * MaterialTidal app ({@code materialtidal://jam...} or {@code tidal://jam...}).
     */
    public static boolean isAppJamDeepLinkUri(String raw) {
        if (raw == null) {
            return false;
        }
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        return lower.startsWith("materialtidal://jam") || lower.startsWith("tidal://jam");
    }

    /**
     * Builds a {@code materialtidal://jam?...} deep link that opens directly inside patched TIDAL
     * (for LAN hosts, Relay rooms, or both).
     */
    public static String buildAppDeepLink(
            String host,
            int port,
            String token,
            String sessionCode,
            String relayUrl
    ) {
        StringBuilder sb = new StringBuilder("materialtidal://jam");
        char sep = '?';
        if (host != null && !host.trim().isEmpty() && port > 0 && port <= 65535) {
            sb.append(sep).append("host=").append(urlEnc(host.trim()));
            sep = '&';
            sb.append(sep).append("port=").append(port);
        }
        if (relayUrl != null && !relayUrl.trim().isEmpty()) {
            sb.append(sep).append("relay=").append(urlEnc(relayUrl.trim()));
            sep = '&';
        }
        if (sessionCode != null && !sessionCode.trim().isEmpty()) {
            sb.append(sep).append("code=").append(urlEnc(normalizeSessionCode(sessionCode.trim())));
            sep = '&';
        }
        if (token != null && !token.trim().isEmpty()) {
            sb.append(sep).append("t=").append(urlEnc(token.trim()));
        }
        return sb.toString();
    }

    private static String urlEnc(String v) {
        try {
            return URLEncoder.encode(v, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            return v;
        }
    }

    public static String generateJoinToken() {
        StringBuilder sb = new StringBuilder(16);
        for (int i = 0; i < 16; i++) {
            sb.append(TOKEN_ALPHABET[RANDOM.nextInt(TOKEN_ALPHABET.length)]);
        }
        return sb.toString();
    }

    public static String coverUrl(String coverUuid, int size) {
        if (coverUuid == null || coverUuid.trim().isEmpty()) {
            return "";
        }
        String trimmed = coverUuid.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        String path = trimmed.replace('-', '/');
        int s = size > 0 ? size : 320;
        return "https://resources.tidal.com/images/" + path + "/" + s + "x" + s + ".jpg";
    }

    public static final class JamTrack {
        public String trackId = "";
        public String title = "";
        public String version = "";
        public String artist = "";
        public String album = "";
        public String coverUuid = "";
        public int durationSec;
        public boolean explicit;
        public int albumId;
        public int artistId;
        public int trackNumber;
        public int volumeNumber = 1;
        public List<String> audioModes = new ArrayList<>();
        public List<String> mediaTags = new ArrayList<>();
        public String addedBy = "";
        public String addedById = "";
        public String addedByAvatarUrl = "";
        public String queueUid = "";
        public int queueIndex = -1;
        public boolean isCurrent;
        public boolean isActive = true;

        public String displayTitle() {
            if (version != null && !version.trim().isEmpty()
                    && (title == null || !title.toLowerCase(Locale.ROOT).contains(version.trim().toLowerCase(Locale.ROOT)))) {
                return title + " (" + version.trim() + ")";
            }
            return title != null ? title : "";
        }

        public Map<String, Object> toMap() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("trackId", trackId);
            m.put("title", title);
            m.put("version", version);
            m.put("artist", artist);
            m.put("album", album);
            m.put("coverUuid", coverUuid);
            m.put("coverUrl", coverUrl(coverUuid, 320));
            m.put("durationSec", durationSec);
            m.put("explicit", explicit);
            m.put("albumId", albumId);
            m.put("artistId", artistId);
            m.put("trackNumber", trackNumber);
            m.put("volumeNumber", volumeNumber);
            if (!audioModes.isEmpty()) {
                m.put("audioModes", new ArrayList<>(audioModes));
            }
            if (!mediaTags.isEmpty()) {
                m.put("mediaTags", new ArrayList<>(mediaTags));
            }
            m.put("addedBy", addedBy);
            m.put("addedById", addedById);
            m.put("addedByAvatarUrl", addedByAvatarUrl);
            m.put("queueUid", queueUid);
            m.put("queueIndex", queueIndex);
            m.put("isCurrent", isCurrent);
            m.put("isActive", isActive);
            return m;
        }

        public static JamTrack fromMap(Map<String, Object> m) {
            JamTrack t = new JamTrack();
            if (m == null) {
                return t;
            }
            t.trackId = JamJson.str(m, "trackId", JamJson.str(m, "id", ""));
            t.title = JamJson.str(m, "title", "");
            t.version = JamJson.str(m, "version", "");
            t.artist = JamJson.str(m, "artist", "");
            t.album = JamJson.str(m, "album", "");
            t.coverUuid = JamJson.str(m, "coverUuid", JamJson.str(m, "cover", ""));
            t.durationSec = JamJson.intVal(m, "durationSec", JamJson.intVal(m, "duration", 0));
            t.explicit = JamJson.boolVal(m, "explicit", false);
            t.albumId = JamJson.intVal(m, "albumId", 0);
            t.artistId = JamJson.intVal(m, "artistId", 0);
            t.trackNumber = JamJson.intVal(m, "trackNumber", 0);
            t.volumeNumber = JamJson.intVal(m, "volumeNumber", 1);
            List<Object> am = JamJson.arr(m, "audioModes");
            if (am != null) {
                for (Object o : am) {
                    if (o != null) {
                        t.audioModes.add(String.valueOf(o));
                    }
                }
            }
            List<Object> mt = JamJson.arr(m, "mediaTags");
            if (mt != null) {
                for (Object o : mt) {
                    if (o != null) {
                        t.mediaTags.add(String.valueOf(o));
                    }
                }
            }
            t.addedBy = JamJson.str(m, "addedBy", "");
            t.addedById = JamJson.str(m, "addedById", "");
            t.addedByAvatarUrl = JamJson.str(m, "addedByAvatarUrl", "");
            t.queueUid = JamJson.str(m, "queueUid", "");
            t.queueIndex = JamJson.intVal(m, "queueIndex", -1);
            t.isCurrent = JamJson.boolVal(m, "isCurrent", false);
            t.isActive = JamJson.boolVal(m, "isActive", true);
            return t;
        }
    }

    public static final class TrackAttribution {
        public final String addedBy;
        public final String addedById;
        public final String avatarUrl;
        public final long createdAtMs;

        public TrackAttribution(String addedBy, String addedById, String avatarUrl) {
            this(addedBy, addedById, avatarUrl, System.currentTimeMillis());
        }

        public TrackAttribution(String addedBy, String addedById, String avatarUrl, long createdAtMs) {
            this.addedBy = addedBy != null ? addedBy : "";
            this.addedById = addedById != null ? addedById : "";
            this.avatarUrl = avatarUrl != null ? avatarUrl : "";
            this.createdAtMs = createdAtMs;
        }
    }

    public static final class JamParticipant {
        public String id = "";
        public String name = "";
        public String role = "guest"; // "host" | "guest"
        public String clientType = "web"; // "web" | "app"
        public String avatarUrl = "";
        public long joinedAtMs;
        public long lastSeenMs;

        public JamParticipant() {
        }

        public JamParticipant(String id, String name, String role, String clientType, long nowMs) {
            this(id, name, role, clientType, "", nowMs);
        }

        public JamParticipant(String id, String name, String role, String clientType, String avatarUrl, long nowMs) {
            this.id = id != null ? id : "";
            this.name = name != null ? name : "";
            this.role = role != null ? role : "guest";
            this.clientType = clientType != null ? clientType : "web";
            this.avatarUrl = avatarUrl != null ? avatarUrl : "";
            this.joinedAtMs = nowMs;
            this.lastSeenMs = nowMs;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", id);
            m.put("name", name);
            m.put("role", role);
            m.put("clientType", clientType);
            m.put("avatarUrl", avatarUrl);
            m.put("joinedAtMs", joinedAtMs);
            m.put("lastSeenMs", lastSeenMs);
            return m;
        }

        public static JamParticipant fromMap(Map<String, Object> m) {
            JamParticipant p = new JamParticipant();
            if (m == null) {
                return p;
            }
            p.id = JamJson.str(m, "id", "");
            p.name = JamJson.str(m, "name", "");
            p.role = JamJson.str(m, "role", "guest");
            p.clientType = JamJson.str(m, "clientType", "web");
            p.avatarUrl = JamJson.str(m, "avatarUrl", "");
            p.joinedAtMs = JamJson.longVal(m, "joinedAtMs", 0L);
            p.lastSeenMs = JamJson.longVal(m, "lastSeenMs", 0L);
            return p;
        }
    }

    public static final class JamPermissions {
        public boolean allowGuestPlaybackControl = true;
        public boolean allowGuestQueueEdit = true;
        public boolean allowGuestPlayNext = true;

        public JamPermissions() {
        }

        public JamPermissions(boolean playbackControl, boolean queueEdit, boolean playNext) {
            this.allowGuestPlaybackControl = playbackControl;
            this.allowGuestQueueEdit = queueEdit;
            this.allowGuestPlayNext = playNext;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("allowGuestPlaybackControl", allowGuestPlaybackControl);
            m.put("allowGuestQueueEdit", allowGuestQueueEdit);
            m.put("allowGuestPlayNext", allowGuestPlayNext);
            return m;
        }

        public static JamPermissions fromMap(Map<String, Object> m) {
            if (m == null) {
                return new JamPermissions();
            }
            return new JamPermissions(
                    JamJson.boolVal(m, "allowGuestPlaybackControl", true),
                    JamJson.boolVal(m, "allowGuestQueueEdit", true),
                    JamJson.boolVal(m, "allowGuestPlayNext", true)
            );
        }
    }

    public static final class JamSessionState {
        public String sessionId = "";
        public String sessionCode = "";
        public String joinToken = "";
        public String hostName = "";
        public int mode = MODE_IDLE;
        public String lanUrl = "";
        public String relayRoomUrl = "";
        public boolean isPlaying;
        public int positionMs;
        public int durationMs;
        public boolean isShuffled;
        public String repeatMode = "OFF";
        public boolean hasPrevious;
        public boolean hasNext;
        public boolean ended;
        public long stateUpdatedAtMs;
        public JamTrack currentTrack;
        public List<JamTrack> queue = new ArrayList<>();
        public List<JamParticipant> participants = new ArrayList<>();
        public JamPermissions permissions = new JamPermissions();
        public long revision;

        public Map<String, Object> toMap() {
            return toMap(true);
        }

        public Map<String, Object> toMap(boolean includeJoinToken) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("sessionId", sessionId);
            m.put("sessionCode", sessionCode);
            if (includeJoinToken) {
                m.put("joinToken", joinToken);
            }
            m.put("hostName", hostName);
            m.put("mode", mode);
            m.put("lanUrl", lanUrl);
            m.put("relayRoomUrl", relayRoomUrl);
            m.put("isPlaying", isPlaying);
            m.put("positionMs", positionMs);
            m.put("durationMs", durationMs);
            m.put("isShuffled", isShuffled);
            m.put("repeatMode", repeatMode != null && !repeatMode.isEmpty() ? repeatMode : "OFF");
            m.put("hasPrevious", hasPrevious);
            m.put("hasNext", hasNext);
            m.put("ended", ended);
            m.put("stateUpdatedAtMs", stateUpdatedAtMs);
            m.put("currentTrack", currentTrack != null ? currentTrack.toMap() : null);
            List<Map<String, Object>> qList = new ArrayList<>(queue.size());
            for (JamTrack t : queue) {
                qList.add(t.toMap());
            }
            m.put("queue", qList);
            List<Map<String, Object>> pList = new ArrayList<>(participants.size());
            for (JamParticipant p : participants) {
                pList.add(p.toMap());
            }
            m.put("participants", pList);
            m.put("permissions", permissions != null ? permissions.toMap() : new JamPermissions().toMap());
            m.put("revision", revision);
            return m;
        }

        public String toJson() {
            return JamJson.stringify(toMap(true));
        }

        public String toPublicJson() {
            return JamJson.stringify(toMap(false));
        }

        public static JamSessionState fromJson(String json) {
            Map<String, Object> m = JamJson.parseObject(json);
            return m != null ? fromMap(m) : null;
        }

        @SuppressWarnings("unchecked")
        public static JamSessionState fromMap(Map<String, Object> m) {
            JamSessionState s = new JamSessionState();
            if (m == null) {
                return s;
            }
            s.sessionId = JamJson.str(m, "sessionId", "");
            s.sessionCode = JamJson.str(m, "sessionCode", "");
            s.joinToken = JamJson.str(m, "joinToken", "");
            s.hostName = JamJson.str(m, "hostName", "");
            s.mode = JamJson.intVal(m, "mode", MODE_IDLE);
            s.lanUrl = JamJson.str(m, "lanUrl", "");
            s.relayRoomUrl = JamJson.str(m, "relayRoomUrl", "");
            s.isPlaying = JamJson.boolVal(m, "isPlaying", false);
            s.positionMs = JamJson.intVal(m, "positionMs", 0);
            s.durationMs = JamJson.intVal(m, "durationMs", 0);
            s.isShuffled = JamJson.boolVal(m, "isShuffled", false);
            s.repeatMode = JamJson.str(m, "repeatMode", "OFF");
            s.hasPrevious = JamJson.boolVal(m, "hasPrevious", false);
            s.hasNext = JamJson.boolVal(m, "hasNext", false);
            s.ended = JamJson.boolVal(m, "ended", false);
            s.stateUpdatedAtMs = JamJson.longVal(m, "stateUpdatedAtMs", 0L);
            Map<String, Object> cur = JamJson.obj(m, "currentTrack");
            if (cur != null) {
                s.currentTrack = JamTrack.fromMap(cur);
            }
            List<Object> qArr = JamJson.arr(m, "queue");
            if (qArr != null) {
                for (Object item : qArr) {
                    if (item instanceof Map) {
                        s.queue.add(JamTrack.fromMap((Map<String, Object>) item));
                    }
                }
            }
            List<Object> pArr = JamJson.arr(m, "participants");
            if (pArr != null) {
                for (Object item : pArr) {
                    if (item instanceof Map) {
                        s.participants.add(JamParticipant.fromMap((Map<String, Object>) item));
                    }
                }
            }
            s.permissions = JamPermissions.fromMap(JamJson.obj(m, "permissions"));
            s.revision = JamJson.longVal(m, "revision", 0L);
            return s;
        }
    }

    public static final class DiscoveredJam {
        public String sessionId = "";
        public String sessionCode = "";
        public String hostName = "";
        public String hostIp = "";
        public int port;
        public String joinToken = "";
        public int participantCount = 1;
        public String currentTrackTitle = "";
        public String currentTrackArtist = "";
        public long discoveredAtMs;

        public String baseUrl() {
            return "http://" + hostIp + ":" + port;
        }

        public String fullJoinUrl() {
            if (joinToken != null && !joinToken.isEmpty()) {
                return baseUrl() + "/?t=" + joinToken;
            }
            return baseUrl() + "/";
        }
    }

    public static final class JoinTarget {
        public static final int KIND_INVALID = 0;
        public static final int KIND_LAN = 1;
        public static final int KIND_RELAY = 2;
        public static final int KIND_ROOM_CODE = 3;

        public final int kind;
        public final String baseUrl;
        public final String token;
        public final String sessionCode;

        public JoinTarget(int kind, String baseUrl, String token, String sessionCode) {
            this.kind = kind;
            this.baseUrl = baseUrl != null ? baseUrl : "";
            this.token = token != null ? token : "";
            this.sessionCode = sessionCode != null ? sessionCode : "";
        }

        public boolean isValid() {
            return kind != KIND_INVALID;
        }
    }

    /**
     * Parses any join input pasted or typed by a user:
     * <ul>
     *     <li>{@code http://192.168.1.20:8765/?t=TOKEN}</li>
     *     <li>{@code 192.168.1.20:8765} or {@code 192.168.1.20:8765?t=TOKEN}</li>
     *     <li>{@code materialtidal://jam?host=192.168.1.20&port=8765&t=TOKEN}</li>
     *     <li>{@code wss://relay.example.com/ws?room=ABC-DEF&t=TOKEN} or {@code #code=ABC-DEF&t=TOKEN}</li>
     *     <li>{@code ABC-DEF} or {@code ABCDEF} (6-char room code)</li>
     * </ul>
     */
    public static JoinTarget parseJoinInput(String raw) {
        if (raw == null) {
            return new JoinTarget(JoinTarget.KIND_INVALID, "", "", "");
        }
        String input = raw.trim();
        if (input.isEmpty()) {
            return new JoinTarget(JoinTarget.KIND_INVALID, "", "", "");
        }

        String lower = input.toLowerCase(Locale.ROOT);
        if (lower.startsWith("materialtidal://") || lower.startsWith("tidal://")) {
            Map<String, String> q = parseQuery(extractQueryOrFragment(input));
            String relay = q.getOrDefault("relay", "");
            String code = normalizeSessionCode(q.getOrDefault("code", q.getOrDefault("room", "")));
            String token = q.getOrDefault("t", q.getOrDefault("token", ""));
            if (!relay.isEmpty()) {
                return new JoinTarget(JoinTarget.KIND_RELAY, relay, token, code);
            }
            String host = q.getOrDefault("host", "");
            int port = parseIntSafe(q.getOrDefault("port", "8765"), 8765);
            if (!host.isEmpty() && port > 0 && port <= 65535) {
                return new JoinTarget(JoinTarget.KIND_LAN, "http://" + host + ":" + port, token, code);
            }
            return new JoinTarget(JoinTarget.KIND_INVALID, "", "", "");
        }

        if (lower.startsWith("ws://") || lower.startsWith("wss://")) {
            int hashIdx = input.indexOf('#');
            int qIdx = input.indexOf('?');
            String base = input;
            if (qIdx >= 0 && (hashIdx < 0 || qIdx < hashIdx)) {
                base = input.substring(0, qIdx);
            } else if (hashIdx >= 0) {
                base = input.substring(0, hashIdx);
            }
            Map<String, String> params = new LinkedHashMap<>();
            if (qIdx >= 0) {
                String qs = (hashIdx > qIdx) ? input.substring(qIdx + 1, hashIdx) : input.substring(qIdx + 1);
                params.putAll(parseQuery(qs));
            }
            if (hashIdx >= 0) {
                params.putAll(parseQuery(input.substring(hashIdx + 1)));
            }
            String code = normalizeSessionCode(params.getOrDefault("code", params.getOrDefault("room", "")));
            String token = params.getOrDefault("t", params.getOrDefault("token", ""));
            return new JoinTarget(JoinTarget.KIND_RELAY, base, token, code);
        }

        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            int qIdx = input.indexOf('?');
            int hashIdx = input.indexOf('#');
            int cut = input.length();
            if (qIdx >= 0) cut = Math.min(cut, qIdx);
            if (hashIdx >= 0) cut = Math.min(cut, hashIdx);
            String originAndPath = input.substring(0, cut);
            // Strip trailing path to keep scheme://host:port
            int schemeEnd = originAndPath.indexOf("://") + 3;
            int slashIdx = originAndPath.indexOf('/', schemeEnd);
            String base = slashIdx >= 0 ? originAndPath.substring(0, slashIdx) : originAndPath;
            Map<String, String> q = parseQuery(extractQueryOrFragment(input));
            String token = q.getOrDefault("t", q.getOrDefault("token", ""));
            String code = normalizeSessionCode(q.getOrDefault("code", q.getOrDefault("room", "")));
            return new JoinTarget(JoinTarget.KIND_LAN, base, token, code);
        }

        // Bare host:port[?t=...]
        if (input.contains(":") || input.contains(".")) {
            String withScheme = "http://" + input;
            return parseJoinInput(withScheme);
        }

        // 6-character room code (e.g. ABC-DEF or ABCDEF)
        String normalized = normalizeSessionCode(input);
        if (normalized.length() == 7 && normalized.charAt(3) == '-') {
            return new JoinTarget(JoinTarget.KIND_ROOM_CODE, "", "", normalized);
        }

        return new JoinTarget(JoinTarget.KIND_INVALID, "", "", "");
    }

    public static Map<String, String> parseQuery(String query) {
        if (query == null || query.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> map = new LinkedHashMap<>();
        String q = query;
        if (q.startsWith("?") || q.startsWith("#")) {
            q = q.substring(1);
        }
        for (String pair : q.split("&")) {
            if (pair.isEmpty()) {
                continue;
            }
            int eq = pair.indexOf('=');
            try {
                if (eq >= 0) {
                    String k = URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8.name());
                    String v = URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8.name());
                    map.put(k, v);
                } else {
                    map.put(URLDecoder.decode(pair, StandardCharsets.UTF_8.name()), "");
                }
            } catch (Exception ignored) {
            }
        }
        return map;
    }

    private static String extractQueryOrFragment(String url) {
        StringBuilder sb = new StringBuilder();
        int qIdx = url.indexOf('?');
        int hIdx = url.indexOf('#');
        if (qIdx >= 0) {
            String qs = (hIdx > qIdx) ? url.substring(qIdx + 1, hIdx) : url.substring(qIdx + 1);
            sb.append(qs);
        }
        if (hIdx >= 0) {
            if (sb.length() > 0) sb.append('&');
            sb.append(url.substring(hIdx + 1));
        }
        return sb.toString();
    }

    private static int parseIntSafe(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }
}
