/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5609
 * https://github.com/MorpheApp/morphe-patches/pull/5671
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified for Nyandex (Copyright 2026 Nyandex contributors, GPL-3.0): the OAuth2 PKCE helpers,
 * identify properties, presence payload and Discord app RPC frame are adapted from Morphe's
 * DiscordAuth, DiscordApi, DiscordPresence and DiscordAppClient, rewritten as plain Java without
 * Android classes so the unit tests can run them. This is not the original Morphe code.
 */

package app.nyandex.extension.yandexmusic.discord;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/**
 * The plain Java part of the Discord status: gateway payloads, the track to activity mapping,
 * reconnect rules and a small JSON reader. No Android classes, so the unit tests compile and run
 * it directly.
 */
public final class DiscordCore {
    private DiscordCore() {
    }

    // region Constants

    public static final String GATEWAY_URL = "wss://gateway.discord.gg/?v=10&encoding=json&compress=zlib-stream";
    /** Appended to {@code resume_gateway_url}, which READY sends without a query. */
    public static final String GATEWAY_QUERY = "/?v=10&encoding=json&compress=zlib-stream";
    public static final String API = "https://discord.com/api/v10";
    /** Nyandex's Discord application: the presence belongs to it and the user authorizes it. */
    public static final String APPLICATION_ID = "1584260166390649023";
    /** Client name in the User-Agent and the identify properties. */
    public static final String CLIENT_NAME = "Nyandex";

    public static final String AUTHORIZE_URL = "https://discord.com/oauth2/authorize";
    public static final String TOKEN_URL = API + "/oauth2/token";
    public static final String REVOKE_URL = API + "/oauth2/token/revoke";
    /** Discord's default presence scopes of the Social SDK. */
    public static final String SCOPES = "openid sdk.social_layer_presence";
    /**
     * Registered with the application. The login page in the WebView catches it and never
     * loads it, so no activity has to receive it. The form Discord documents for mobile apps.
     */
    public static final String REDIRECT_URI = "discord-" + APPLICATION_ID + ":/authorize/callback";
    /** The issuer Discord adds to the redirect (RFC 9207). */
    static final String ISSUER = "https://discord.com";
    /** The access token is refreshed when it expires within this time. */
    public static final long REFRESH_BEFORE_EXPIRY_MS = 24 * 60 * 60 * 1000L;
    /** The name after "Listening to" in the status. */
    public static final String ACTIVITY_NAME = "Яндекс Музыка";
    public static final int ACTIVITY_TYPE_LISTENING = 2;
    /** Discord cuts activity text fields at 128 bytes of UTF-8 and wants at least 2 characters. */
    static final int TEXT_LIMIT_BYTES = 128;
    private static final char ELLIPSIS = 0x2026;
    /** Braille pattern blank: shows as a space, but Discord does not trim it. */
    private static final char BLANK = 0x2800;
    /** Discord accepts five presence updates per 20 s; one every 5 s stays well inside. */
    public static final long PRESENCE_INTERVAL_MS = 5_000;
    /** A position jump larger than this, against the expected position, is a seek. */
    public static final long SEEK_TOLERANCE_MS = 3_000;

    public static final int OP_DISPATCH = 0;
    public static final int OP_HEARTBEAT = 1;
    public static final int OP_IDENTIFY = 2;
    public static final int OP_PRESENCE = 3;
    public static final int OP_RESUME = 6;
    public static final int OP_RECONNECT = 7;
    public static final int OP_INVALID_SESSION = 9;
    public static final int OP_HELLO = 10;
    public static final int OP_HEARTBEAT_ACK = 11;

    // endregion

    // region Track and activity

    /** What the app's media session reports. Immutable. */
    public static final class Track {
        public final String title;
        public final String artist;
        public final String album;
        public final long durationMs;
        /** An http(s) cover address, or null. */
        public final String coverUrl;

        public Track(String title, String artist, String album, long durationMs, String coverUrl) {
            this.title = title;
            this.artist = artist;
            this.album = album;
            this.durationMs = durationMs;
            this.coverUrl = coverUrl;
        }

        /** Whether both describe the same track (the cover may arrive later). */
        public boolean sameTrack(Track other) {
            return other != null && equal(title, other.title) && equal(artist, other.artist)
                    && equal(album, other.album) && durationMs == other.durationMs;
        }

        public boolean sameAs(Track other) {
            return sameTrack(other) && equal(coverUrl, other.coverUrl);
        }
    }

    /**
     * The activity JSON for a playing track, or null when there is nothing to show (no title).
     *
     * @param positionMs    playback position now
     * @param nowMs         wall clock now (epoch ms)
     * @param applicationId the Discord application id, or null
     * @param largeImage    an asset key such as {@code mp:external/...}, or null
     */
    public static String activity(Track track, long positionMs, long nowMs, String applicationId, String largeImage) {
        if (track == null || isBlank(track.title)) return null;
        StringBuilder json = new StringBuilder(256);
        json.append("{\"name\":").append(quote(ACTIVITY_NAME));
        json.append(",\"type\":").append(ACTIVITY_TYPE_LISTENING);
        if (!isBlank(applicationId)) json.append(",\"application_id\":").append(quote(applicationId));
        json.append(",\"details\":").append(quote(fitText(track.title)));
        if (!isBlank(track.artist)) json.append(",\"state\":").append(quote(fitText(track.artist)));
        json.append(",\"timestamps\":{\"start\":").append(startTime(track, positionMs, nowMs));
        if (track.durationMs > 0) {
            json.append(",\"end\":").append(startTime(track, positionMs, nowMs) + track.durationMs);
        }
        json.append('}');
        if (!isBlank(largeImage)) {
            json.append(",\"assets\":{\"large_image\":").append(quote(largeImage));
            if (!isBlank(track.album)) json.append(",\"large_text\":").append(quote(fitText(track.album)));
            json.append('}');
        }
        json.append('}');
        return json.toString();
    }

    /** When the track would have started, at normal speed, to be at the position now. */
    public static long startTime(Track track, long positionMs, long nowMs) {
        long position = Math.max(0, positionMs);
        if (track.durationMs > 0) position = Math.min(position, track.durationMs);
        return nowMs - position;
    }

    /**
     * Cut to Discord's 128 UTF-8 bytes without splitting a character, and pad a one-character
     * text (Discord rejects shorter than 2) with a Braille blank.
     */
    static String fitText(String text) {
        String value = text.trim();
        if (value.getBytes(StandardCharsets.UTF_8).length > TEXT_LIMIT_BYTES) {
            StringBuilder cut = new StringBuilder();
            int bytes = 0;
            int limit = TEXT_LIMIT_BYTES - 3; // room for the ellipsis
            for (int i = 0; i < value.length(); ) {
                int codePoint = value.codePointAt(i);
                int size = new String(Character.toChars(codePoint)).getBytes(StandardCharsets.UTF_8).length;
                if (bytes + size > limit) break;
                cut.appendCodePoint(codePoint);
                bytes += size;
                i += Character.charCount(codePoint);
            }
            value = cut.toString().trim() + ELLIPSIS;
        }
        if (value.codePointCount(0, value.length()) < 2) value = value + BLANK;
        return value;
    }

    /** The playback position now, from the last reported position, its time and the speed. */
    public static long expectedPosition(long positionMs, long updateTimeMs, float speed, long nowMs) {
        if (updateTimeMs <= 0 || speed <= 0) return positionMs;
        return positionMs + (long) ((nowMs - updateTimeMs) * speed);
    }

    /** Whether a reported position does not match the start time shown: the user seeked. */
    public static boolean isSeek(long shownStartMs, long reportedPositionMs, long nowMs) {
        long shownPosition = nowMs - shownStartMs;
        return Math.abs(shownPosition - reportedPositionMs) > SEEK_TOLERANCE_MS;
    }

    // endregion

    // region Gateway payloads

    /** The value of the Authorization header and of the gateway token. */
    public static String authorization(String accessToken) {
        return "Bearer " + accessToken;
    }

    /** IDENTIFY with the OAuth authorization ("Bearer ..."), as Morphe sends it. */
    public static String identify(String authorization) {
        return "{\"op\":" + OP_IDENTIFY + ",\"d\":{\"token\":" + quote(authorization)
                + ",\"intents\":0"
                + ",\"properties\":{\"os\":\"Android\",\"browser\":" + quote(CLIENT_NAME)
                + ",\"device\":" + quote(CLIENT_NAME) + "}"
                + ",\"compress\":false}}";
    }

    public static String heartbeat(long sequence) {
        return "{\"op\":" + OP_HEARTBEAT + ",\"d\":" + (sequence > 0 ? Long.toString(sequence) : "null") + "}";
    }

    public static String resume(String token, String sessionId, long sequence) {
        return "{\"op\":" + OP_RESUME + ",\"d\":{\"token\":" + quote(token)
                + ",\"session_id\":" + quote(sessionId) + ",\"seq\":" + sequence + "}}";
    }

    /**
     * The presence object: the activity (or none, which clears the status) and the user's own
     * status as far as Discord told the session (READY's user_settings), else "online"; whether
     * Discord sends it to an OAuth session is not documented. {@code afk} keeps
     * Discord's push notifications going to the user's phone app.
     */
    public static String presence(String activity, String status) {
        return "{\"since\":0,\"activities\":[" + (activity == null ? "" : activity) + "],\"status\":"
                + quote(normalizeStatus(status)) + ",\"afk\":true}";
    }

    public static String presenceUpdate(String activity, String status) {
        return "{\"op\":" + OP_PRESENCE + ",\"d\":" + presence(activity, status) + "}";
    }

    /** online, idle, dnd or invisible; anything else is online. */
    public static String normalizeStatus(String status) {
        if ("idle".equals(status) || "dnd".equals(status) || "invisible".equals(status)) return status;
        return "online";
    }

    /** A received gateway payload. Values nested deeper than the parse depth are null. */
    public static final class Message {
        public final int op;
        public final String type;
        public final long sequence;
        public final Object data;

        Message(int op, String type, long sequence, Object data) {
            this.op = op;
            this.type = type;
            this.sequence = sequence;
            this.data = data;
        }

        public Object get(String... path) {
            Object value = data;
            for (String key : path) {
                if (!(value instanceof Map)) return null;
                value = ((Map<?, ?>) value).get(key);
            }
            return value;
        }

        public String string(String... path) {
            Object value = get(path);
            return value instanceof String ? (String) value : null;
        }

        public long number(String... path) {
            Object value = get(path);
            return value instanceof Number ? ((Number) value).longValue() : 0;
        }
    }

    /**
     * Parse a gateway payload. READY of a user account lists every server and can be megabytes,
     * so only the first levels are kept: {@code d.user.username}, {@code d.session_id} and
     * {@code d.user_settings.status} are all the client needs.
     */
    public static Message parseMessage(String text) {
        Object root = new JsonReader(text, 3).read();
        if (!(root instanceof Map)) return null;
        Map<?, ?> map = (Map<?, ?>) root;
        Object op = map.get("op");
        if (!(op instanceof Number)) return null;
        Object sequence = map.get("s");
        Object type = map.get("t");
        return new Message(((Number) op).intValue(), type instanceof String ? (String) type : null,
                sequence instanceof Number ? ((Number) sequence).longValue() : 0, map.get("d"));
    }

    /** What to do after the gateway closed the connection with a code. */
    public enum CloseAction {
        /** Reconnect and resume the session. */
        RESUME,
        /** Reconnect with a new session. */
        IDENTIFY,
        /** The token is no longer valid: forget it. */
        LOGGED_OUT,
        /** Do not reconnect: a client bug, such as an unsupported version. */
        STOP,
    }

    public static CloseAction closeAction(int code) {
        switch (code) {
            case 4004: // authentication failed
                return CloseAction.LOGGED_OUT;
            case 4010: // invalid shard
            case 4011: // sharding required
            case 4012: // invalid API version
            case 4013: // invalid intents
            case 4014: // disallowed intents
                return CloseAction.STOP;
            case 4001: // unknown opcode
            case 4002: // decode error
            case 4003: // not authenticated
            case 4005: // already authenticated
            case 4007: // invalid seq
            case 4008: // rate limited
            case 4009: // session timed out
                return CloseAction.IDENTIFY;
            default: // network loss, 1000/1001, 4000 and our own reconnects
                return CloseAction.RESUME;
        }
    }

    /** 2 s, 4 s, 8 s … up to 5 minutes; a rate limit (4008) waits a minute. */
    public static long backoffMs(int attempt, int closeCode) {
        if (closeCode == 4008) return 60_000;
        int step = Math.max(0, Math.min(attempt, 8));
        return Math.min(300_000L, 2_000L << step);
    }

    /** The resume address from READY's {@code resume_gateway_url}, or the default gateway. */
    public static String resumeUrl(String resumeGatewayUrl) {
        if (isBlank(resumeGatewayUrl) || !resumeGatewayUrl.startsWith("wss://")) return GATEWAY_URL;
        String base = resumeGatewayUrl;
        int query = base.indexOf('?');
        if (query >= 0) base = base.substring(0, query);
        while (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        return base + GATEWAY_QUERY;
    }

    // endregion

    // region Login, assets and the Discord app

    // OAuth2 with PKCE (RFC 7636): a public client, since an app cannot keep a client secret.

    /** A random base64url value of {@code byteCount} bytes, for the verifier and the state. */
    public static String randomBase64Url(java.security.SecureRandom random, int byteCount) {
        byte[] bytes = new byte[byteCount];
        random.nextBytes(bytes);
        return base64Url(bytes);
    }

    /** The S256 code challenge of a verifier. */
    public static String codeChallenge(String verifier) {
        try {
            byte[] hash = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(verifier.getBytes(StandardCharsets.US_ASCII));
            return base64Url(hash);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The address of Discord's authorization page. */
    public static String authorizeUrl(String state, String verifier) {
        return AUTHORIZE_URL
                + "?client_id=" + encode(APPLICATION_ID)
                + "&response_type=code"
                + "&redirect_uri=" + encode(REDIRECT_URI)
                + "&scope=" + encode(SCOPES)
                + "&state=" + encode(state)
                + "&code_challenge=" + encode(codeChallenge(verifier))
                + "&code_challenge_method=S256";
    }

    /** Whether an address is the redirect of the authorization page. */
    public static boolean isRedirect(String url) {
        return url != null && (url.equals(REDIRECT_URI) || url.startsWith(REDIRECT_URI + "?")
                || url.startsWith(REDIRECT_URI + "#"));
    }

    /** What the redirect of the authorization page says. */
    public static final class Redirect {
        /** The authorization code, when the user approved; else null. */
        public final String code;
        /** Why there is no code: "state", "issuer", "no_code" or Discord's error (access_denied). */
        public final String error;

        Redirect(String code, String error) {
            this.code = code;
            this.error = error;
        }
    }

    /**
     * Read the redirect. The state must be the one this login sent: anything else is another
     * login or did not come from Discord. An issuer, when present, must be Discord.
     */
    public static Redirect parseRedirect(String url, String expectedState) {
        Map<String, String> query = query(url);
        String state = query.get("state");
        if (isBlank(expectedState) || !expectedState.equals(state)) return new Redirect(null, "state");
        String issuer = query.get("iss");
        if (issuer != null && !ISSUER.equals(issuer)) return new Redirect(null, "issuer");
        String error = query.get("error");
        if (error != null) return new Redirect(null, error.isEmpty() ? "error" : error);
        String code = query.get("code");
        if (isBlank(code)) return new Redirect(null, "no_code");
        return new Redirect(code, null);
    }

    /** The form of the code exchange (without the client id, which {@link #tokenForm} adds). */
    public static String codeGrant(String code, String verifier) {
        return "grant_type=authorization_code&code=" + encode(code)
                + "&redirect_uri=" + encode(REDIRECT_URI)
                + "&code_verifier=" + encode(verifier);
    }

    public static String refreshGrant(String refreshToken) {
        return "grant_type=refresh_token&refresh_token=" + encode(refreshToken);
    }

    public static String revokeForm(String refreshToken) {
        return tokenForm("token=" + encode(refreshToken) + "&token_type_hint=refresh_token");
    }

    /** A token endpoint form: the public client sends its id instead of a secret. */
    public static String tokenForm(String grant) {
        return "client_id=" + encode(APPLICATION_ID) + "&" + grant;
    }

    /** The tokens of a token endpoint answer. */
    public static final class Tokens {
        public final String accessToken;
        public final String refreshToken;
        /** Epoch ms when the access token expires. */
        public final long expiresAtMs;

        public Tokens(String accessToken, String refreshToken, long expiresAtMs) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.expiresAtMs = expiresAtMs;
        }
    }

    /**
     * The tokens of a token endpoint answer, or null if it has none. A refresh answer without
     * a new refresh token keeps {@code previousRefresh}.
     */
    public static Tokens parseTokens(String body, String previousRefresh, long nowMs) {
        Object root;
        try {
            root = new JsonReader(body, 1).read();
        } catch (RuntimeException e) {
            return null;
        }
        if (!(root instanceof Map)) return null;
        Map<?, ?> map = (Map<?, ?>) root;
        Object access = map.get("access_token");
        Object refresh = map.get("refresh_token");
        Object expires = map.get("expires_in");
        if (!(access instanceof String) || isBlank((String) access)) return null;
        String refreshToken = refresh instanceof String && !isBlank((String) refresh) ? (String) refresh : previousRefresh;
        if (isBlank(refreshToken)) return null;
        long expiresIn = expires instanceof Number ? ((Number) expires).longValue() : 0;
        return new Tokens((String) access, refreshToken, nowMs + Math.max(0, expiresIn) * 1000);
    }

    /** Whether the access token has to be refreshed before use. */
    public static boolean needsRefresh(String accessToken, long expiresAtMs, long nowMs) {
        return isBlank(accessToken) || nowMs >= expiresAtMs - REFRESH_BEFORE_EXPIRY_MS;
    }

    /** Whether a token endpoint error means the authorization is gone (removed by the user). */
    public static boolean isInvalidGrant(int status, String body) {
        return status == 400 && "invalid_grant".equals(oauthError(body));
    }

    /** The "error" of an OAuth error answer, or null. */
    public static String oauthError(String body) {
        if (isBlank(body)) return null;
        try {
            Object root = new JsonReader(body, 1).read();
            if (!(root instanceof Map)) return null;
            Object error = ((Map<?, ?>) root).get("error");
            return error instanceof String ? (String) error : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** The query parameters of an address, decoded; later duplicates win. */
    static Map<String, String> query(String url) {
        Map<String, String> result = new LinkedHashMap<>();
        if (url == null) return result;
        int start = url.indexOf('?');
        if (start < 0) return result;
        int end = url.indexOf('#', start);
        String query = url.substring(start + 1, end < 0 ? url.length() : end);
        for (String part : query.split("&")) {
            if (part.isEmpty()) continue;
            int equals = part.indexOf('=');
            String key = decode(equals < 0 ? part : part.substring(0, equals));
            String value = equals < 0 ? "" : decode(part.substring(equals + 1));
            result.put(key, value);
        }
        return result;
    }

    static String encode(String value) {
        try {
            return java.net.URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        } catch (java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String decode(String value) {
        try {
            return java.net.URLDecoder.decode(value, "UTF-8");
        } catch (Exception e) {
            return value;
        }
    }

    static String base64Url(byte[] data) {
        String standard = base64(data);
        int end = standard.length();
        while (end > 0 && standard.charAt(end - 1) == '=') end--;
        return standard.substring(0, end).replace('+', '-').replace('/', '_');
    }

    // Discord app on this phone (Social SDK RPC service).

    /**
     * The SET_ACTIVITY frame of the Discord RPC, which the Discord app's RPC service takes.
     * {@code activity} null removes the status.
     */
    public static String setActivityFrame(int pid, String activity, String nonce) {
        return "{\"cmd\":\"SET_ACTIVITY\",\"args\":{\"pid\":" + pid + ",\"activity\":"
                + (activity == null ? "null" : activity) + "},\"nonce\":" + quote(nonce) + "}";
    }

    /**
     * Whether an ERROR message refuses the connection, rather than answering one command: a
     * command's error carries its nonce and its command, a refusal is a DISPATCH without nonce.
     */
    public static boolean isRpcRefusal(String frame) {
        try {
            Object root = new JsonReader(frame, 1).read();
            if (!(root instanceof Map)) return false;
            Map<?, ?> map = (Map<?, ?>) root;
            if (!"ERROR".equals(map.get("evt"))) return false;
            Object nonce = map.get("nonce");
            Object command = map.get("cmd");
            return (nonce == null || "".equals(nonce)) && (command == null || "DISPATCH".equals(command));
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** The "evt" of a Discord app RPC message ("READY", "ERROR", ...), or null. */
    public static String rpcEvent(String frame) {
        try {
            Object root = new JsonReader(frame, 1).read();
            if (!(root instanceof Map)) return null;
            Object event = ((Map<?, ?>) root).get("evt");
            return event instanceof String ? (String) event : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Path of an API address without query, for logs: never a token or other parameters. */
    public static String apiPath(String url) {
        if (url == null) return "";
        int scheme = url.indexOf("://");
        int start = url.indexOf('/', scheme < 0 ? 0 : scheme + 3);
        if (start < 0) return "/";
        int end = url.length();
        int query = url.indexOf('?', start);
        if (query >= 0) end = query;
        int fragment = url.indexOf('#', start);
        if (fragment >= 0 && fragment < end) end = fragment;
        return url.substring(start, end);
    }

    /**
     * Discord's error code and message from an error answer ({"code":50001,"message":"..."}),
     * for logs; at most 200 characters. Anything that is not such an object gives "".
     */
    public static String apiError(String body) {
        if (isBlank(body)) return "";
        Object root;
        try {
            root = new JsonReader(body, 1).read();
        } catch (RuntimeException e) {
            return "";
        }
        if (!(root instanceof Map)) return "";
        Object code = ((Map<?, ?>) root).get("code");
        Object message = ((Map<?, ?>) root).get("message");
        StringBuilder out = new StringBuilder();
        if (code instanceof Number) out.append(((Number) code).longValue());
        if (message instanceof String) {
            if (out.length() > 0) out.append(' ');
            out.append((String) message);
        }
        return out.length() > 200 ? out.substring(0, 200) : out.toString();
    }

    public static String externalAssetsBody(String url) {
        return "{\"urls\":[" + quote(url) + "]}";
    }

    /** {@code mp:external/...} from the external-assets answer, or null. */
    public static String externalAssetKey(String response) {
        Object root;
        try {
            root = new JsonReader(response, 3).read();
        } catch (RuntimeException e) {
            return null;
        }
        if (!(root instanceof List) || ((List<?>) root).isEmpty()) return null;
        Object first = ((List<?>) root).get(0);
        if (!(first instanceof Map)) return null;
        Object path = ((Map<?, ?>) first).get("external_asset_path");
        return path instanceof String && !isBlank((String) path) ? "mp:" + path : null;
    }

    /** The display name, else the username, in a {@code /users/@me} answer; or null. */
    public static String username(String response) {
        try {
            Object root = new JsonReader(response, 2).read();
            if (!(root instanceof Map)) return null;
            Object global = ((Map<?, ?>) root).get("global_name");
            if (global instanceof String && !isBlank((String) global)) return (String) global;
            Object name = ((Map<?, ?>) root).get("username");
            return name instanceof String ? (String) name : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    // endregion

    // region zlib-stream

    /**
     * Discord's transport compression: one zlib stream for the whole connection; a message is
     * complete when the received bytes end with {@code 00 00 FF FF}.
     */
    public static final class ZlibStream {
        private final Inflater inflater = new Inflater();
        private final ByteArrayOutputStream pending = new ByteArrayOutputStream();
        private final byte[] buffer = new byte[16 * 1024];

        /** Add a binary message; returns the decoded text when it is complete, else null. */
        public String add(byte[] frame) throws DataFormatException {
            pending.write(frame, 0, frame.length);
            int size = pending.size();
            if (size < 4) return null;
            byte[] data = pending.toByteArray();
            if (data[size - 4] != 0 || data[size - 3] != 0 || data[size - 2] != (byte) 0xFF
                    || data[size - 1] != (byte) 0xFF) {
                return null;
            }
            pending.reset();
            inflater.setInput(data);
            ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(256, size * 4));
            while (true) {
                int count = inflater.inflate(buffer);
                if (count > 0) {
                    out.write(buffer, 0, count);
                    continue;
                }
                if (inflater.needsDictionary()) throw new DataFormatException("zlib dictionary");
                break;
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }

        public void close() {
            inflater.end();
        }
    }

    // endregion

    // region JSON

    static String quote(String value) {
        if (value == null) return "null";
        StringBuilder out = new StringBuilder(value.length() + 2);
        out.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"':
                    out.append('\\').append('"');
                    break;
                case '\\':
                    out.append('\\').append('\\');
                    break;
                case '\n':
                    out.append('\\').append('n');
                    break;
                case '\r':
                    out.append('\\').append('r');
                    break;
                case '\t':
                    out.append('\\').append('t');
                    break;
                default:
                    if (c < 0x20 || c == 0x2028 || c == 0x2029) {
                        out.append('\\').append('u').append(String.format("%04x", (int) c));
                    } else {
                        out.append(c);
                    }
            }
        }
        return out.append('"').toString();
    }

    /**
     * A small JSON reader: objects become maps, arrays lists, numbers Long or Double. Values
     * nested deeper than {@code maxDepth} are skipped and read as null, without building them.
     */
    static final class JsonReader {
        private final String text;
        private final int maxDepth;
        private int index;

        JsonReader(String text, int maxDepth) {
            this.text = text;
            this.maxDepth = maxDepth;
        }

        Object read() {
            Object value = value(0);
            skipSpace();
            if (index != text.length()) throw error("trailing data");
            return value;
        }

        private Object value(int depth) {
            skipSpace();
            if (index >= text.length()) throw error("end of input");
            char c = text.charAt(index);
            boolean keep = depth <= maxDepth;
            switch (c) {
                case '{':
                    return object(depth, keep);
                case '[':
                    return array(depth, keep);
                case '"':
                    return keep ? string() : skipString();
                case 't':
                    literal("true");
                    return keep ? Boolean.TRUE : null;
                case 'f':
                    literal("false");
                    return keep ? Boolean.FALSE : null;
                case 'n':
                    literal("null");
                    return null;
                default:
                    return number(keep);
            }
        }

        private Map<String, Object> object(int depth, boolean keep) {
            index++;
            Map<String, Object> map = keep ? new LinkedHashMap<String, Object>() : null;
            skipSpace();
            if (peek() == '}') {
                index++;
                return map;
            }
            while (true) {
                skipSpace();
                if (peek() != '"') throw error("key expected");
                String key = keep ? string() : skipString();
                skipSpace();
                expect(':');
                Object value = value(depth + 1);
                if (keep) map.put(key, value);
                skipSpace();
                char c = next();
                if (c == '}') return map;
                if (c != ',') throw error("',' or '}' expected");
            }
        }

        private List<Object> array(int depth, boolean keep) {
            index++;
            List<Object> list = keep ? new ArrayList<Object>() : null;
            skipSpace();
            if (peek() == ']') {
                index++;
                return list;
            }
            while (true) {
                Object value = value(depth + 1);
                if (keep) list.add(value);
                skipSpace();
                char c = next();
                if (c == ']') return list;
                if (c != ',') throw error("',' or ']' expected");
            }
        }

        private String string() {
            expect('"');
            StringBuilder out = null;
            int start = index;
            while (true) {
                if (index >= text.length()) throw error("unterminated string");
                char c = text.charAt(index++);
                if (c == '"') {
                    return out == null ? text.substring(start, index - 1) : out.toString();
                }
                if (c == '\\') {
                    if (out == null) out = new StringBuilder(text.substring(start, index - 1));
                    if (index >= text.length()) throw error("bad escape");
                    char e = text.charAt(index++);
                    switch (e) {
                        case 'b': out.append('\b'); break;
                        case 'f': out.append('\f'); break;
                        case 'n': out.append('\n'); break;
                        case 'r': out.append('\r'); break;
                        case 't': out.append('\t'); break;
                        case 'u':
                            if (index + 4 > text.length()) throw error("bad escape");
                            try {
                                out.append((char) Integer.parseInt(text.substring(index, index + 4), 16));
                            } catch (NumberFormatException ex) {
                                throw error("bad escape");
                            }
                            index += 4;
                            break;
                        default: out.append(e);
                    }
                } else if (out != null) {
                    out.append(c);
                }
            }
        }

        private String skipString() {
            expect('"');
            while (true) {
                if (index >= text.length()) throw error("unterminated string");
                char c = text.charAt(index++);
                if (c == '"') return null;
                if (c == '\\') index++;
            }
        }

        private Object number(boolean keep) {
            int start = index;
            while (index < text.length() && "+-0123456789.eE".indexOf(text.charAt(index)) >= 0) index++;
            if (start == index) throw error("unexpected character");
            if (!keep) return null;
            String number = text.substring(start, index);
            try {
                if (number.indexOf('.') < 0 && number.indexOf('e') < 0 && number.indexOf('E') < 0) {
                    return Long.parseLong(number);
                }
                return Double.parseDouble(number);
            } catch (NumberFormatException e) {
                throw error("bad number");
            }
        }

        private void literal(String word) {
            if (!text.startsWith(word, index)) throw error("unexpected literal");
            index += word.length();
        }

        private void skipSpace() {
            while (index < text.length()) {
                char c = text.charAt(index);
                if (c != ' ' && c != '\n' && c != '\r' && c != '\t') break;
                index++;
            }
        }

        private char peek() {
            if (index >= text.length()) throw error("end of input");
            return text.charAt(index);
        }

        private char next() {
            char c = peek();
            index++;
            return c;
        }

        private void expect(char c) {
            if (next() != c) throw error("'" + c + "' expected");
        }

        private IllegalArgumentException error(String message) {
            return new IllegalArgumentException("JSON: " + message + " at " + index);
        }
    }

    // endregion

    // region Helpers

    static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    static boolean equal(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private static final char[] BASE64 =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".toCharArray();

    /** Standard base64 with padding (java.util.Base64 needs Android 8). */
    public static String base64(byte[] data) {
        StringBuilder out = new StringBuilder((data.length + 2) / 3 * 4);
        for (int i = 0; i < data.length; i += 3) {
            int b0 = data[i] & 0xFF;
            int b1 = i + 1 < data.length ? data[i + 1] & 0xFF : 0;
            int b2 = i + 2 < data.length ? data[i + 2] & 0xFF : 0;
            out.append(BASE64[b0 >> 2]);
            out.append(BASE64[((b0 & 3) << 4) | (b1 >> 4)]);
            out.append(i + 1 < data.length ? BASE64[((b1 & 15) << 2) | (b2 >> 6)] : '=');
            out.append(i + 2 < data.length ? BASE64[b2 & 63] : '=');
        }
        return out.toString();
    }

    // endregion
}
