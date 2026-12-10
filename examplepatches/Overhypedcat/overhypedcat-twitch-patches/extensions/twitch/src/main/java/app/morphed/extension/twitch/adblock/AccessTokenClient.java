package app.morphed.extension.twitch.adblock;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import app.morphed.extension.twitch.net.JsonParser;

/**
 * Requests a playback access token for another player, as Twitch's own players ask for theirs. A type is a player
 * type, then where it plays and whether it asks logged out: {@code site@android} is the site player as Twitch's
 * Android app, with the viewer's login; {@code autoplay~anon} is the 360p autoplay player asked logged out, as a
 * new device. With the login, the ask goes as Twitch's Android app (its client id: the login is the app's); logged
 * out, as Twitch's website.
 */
public final class AccessTokenClient {
    public static final class Token {
        public final String value;
        public final String signature;

        Token(String value, String signature) {
            this.value = value;
            this.signature = signature;
        }
    }

    private static final String GQL_URL = "https://gql.twitch.tv/gql";
    // Public web client id and the PlaybackAccessToken persisted query hash, both taken from vaft.
    static final String CLIENT_ID = "kimne78kx3ncx6brgo4mv6wki5h1ko";
    /** Twitch's Android app's client id: the viewer's login is the app's, and works with it only. */
    static final String ANDROID_CLIENT_ID = "kd1unb4b3q4t58fwlpcbzcbnm76a8fp";
    private static final String ANON = "~anon";
    private static final String QUERY_HASH = "ed230aa1e33e07eebb8928504583da78a5173989fadfb1ac94be06a04f3cdbe9";

    /** A type taken apart: the player type Twitch is told, where it plays, and whether it's asked logged out. */
    static final class Type {
        final String playerType;
        final String platform;
        final boolean anon;

        private Type(String playerType, String platform, boolean anon) {
            this.playerType = playerType;
            this.platform = platform;
            this.anon = anon;
        }

        /** {@code site@android~anon}; with no {@code @}, the website (autoplay: Android, its 360p stream). */
        static Type of(String type) {
            boolean anon = type.endsWith(ANON);
            String name = anon ? type.substring(0, type.length() - ANON.length()) : type;
            int at = name.indexOf('@');
            String playerType = at < 0 ? name : name.substring(0, at);
            String platform = at >= 0 ? name.substring(at + 1) : "autoplay".equals(playerType) ? "android" : "web";
            return new Type(playerType, platform, anon);
        }
    }

    private final Http http;
    private final String deviceId;
    /** For the asks made logged out: a device of their own, not the one asked with the login. */
    private final String anonDeviceId;
    /** The viewer's login (the app's OAuth token), read at each ask and never kept; null when logged out. */
    private final Supplier<String> login;
    private final Logger logger;
    /**
     * The login Twitch last refused, by its hash only (the login itself is never kept), and when: it's asked logged
     * out for a while (or until the app has another one), instead of being refused on every ask.
     */
    private volatile Integer refusedLogin;
    private volatile long refusedAt;
    /** How long a refused login is left out before it's tried again. */
    static final long REFUSED_LOGIN_MS = 10 * 60_000;
    /** The time in ms (a test sets its own). */
    java.util.function.LongSupplier clock = () -> System.nanoTime() / 1_000_000;

    public AccessTokenClient(Http http, Supplier<String> login, Logger logger) {
        this(http, randomDeviceId(), randomDeviceId(), login, logger);
    }

    AccessTokenClient(Http http, String deviceId) {
        this(http, deviceId, deviceId + "-anon", () -> null, Logger.NONE);
    }

    AccessTokenClient(Http http, String deviceId, String anonDeviceId, Supplier<String> login, Logger logger) {
        this.http = http;
        this.deviceId = deviceId;
        this.anonDeviceId = anonDeviceId;
        this.login = login;
        this.logger = logger;
    }

    /** The token, or null when Twitch did not hand one out for this type. */
    public Token fetch(String channel, String type) throws IOException {
        boolean anon = Type.of(type).anon;
        String loginToken = anon ? null : readLogin();
        Integer refused = refusedLogin;
        if (loginToken != null && refused != null && refused == loginToken.hashCode()
                && clock.getAsLong() - refusedAt < REFUSED_LOGIN_MS) {
            loginToken = null;
        }
        Map<String, String> headers = headers(loginToken, anon);
        Http.Response response = http.post(GQL_URL, headers, requestBody(channel, type));
        if (loginToken != null && response.status == 401) {
            // A login Twitch no longer takes (expired, revoked): asked again logged out, as the website.
            refusedAt = clock.getAsLong();
            refusedLogin = loginToken.hashCode();
            logger.log("Token " + type + " for " + channel + ": the login was refused (" + response.status
                    + "), asked logged out");
            headers = headers(null, false);
            response = http.post(GQL_URL, headers, requestBody(channel, type));
        }
        // (what Twitch made of the ask: whether a copy can be free of ads is read from here; header names only)
        String sent = sentHeaders(headers);
        if (!response.isOk()) {
            logger.log("Token " + type + " for " + channel + " refused: " + response.status + " (sent " + sent + ")");
            return null;
        }
        Token token = parse(response.body);
        logger.log("Token " + type + " for " + channel + ": " + (token == null ? "none in the answer"
                : describe(token.value)) + " (sent " + sent + ")");
        return token;
    }

    private String readLogin() {
        try {
            String token = login.get();
            return token == null || token.isEmpty() ? null : token;
        } catch (RuntimeException e) {
            return null; // (asked logged out instead: the login is only a better chance at an ad-free copy)
        }
    }

    /**
     * The headers of an ask: with a login, as Twitch's Android app; without, as its website. An ask made logged out on
     * purpose (anon) goes as a device of its own, not the one asked with the login.
     */
    Map<String, String> headers(String loginToken, boolean anon) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Client-ID", loginToken != null ? ANDROID_CLIENT_ID : CLIENT_ID);
        if (loginToken != null) headers.put("Authorization", "OAuth " + loginToken);
        headers.put("X-Device-Id", anon ? anonDeviceId : deviceId);
        headers.put("Content-Type", "text/plain;charset=UTF-8");
        return headers;
    }

    private static String sentHeaders(Map<String, String> headers) {
        List<String> names = new ArrayList<>();
        for (String name : headers.keySet()) {
            if (!name.equals("Client-ID") && !name.equals("Content-Type")) names.add(name);
        }
        return String.join(", ", names);
    }

    /**
     * What a token says of how Twitch saw its ask, for the log: logged in or not, and its ad flags. Never the
     * viewer's id, address or device: only whether there is one.
     */
    static String describe(String value) {
        Object token;
        try {
            token = JsonParser.parse(value);
        } catch (IllegalArgumentException e) {
            return "unreadable";
        }
        if (!(token instanceof Map)) return "unreadable";
        Map<?, ?> fields = (Map<?, ?>) token;
        Object user = fields.get("user_id");
        StringBuilder out = new StringBuilder(user != null && !"".equals(user) ? "logged in" : "logged out");
        for (String flag : new String[]{"show_ads", "server_ads", "hide_ads", "turbo", "subscriber"}) {
            Object said = fields.get(flag);
            out.append(", ").append(flag).append(' ').append(said == null ? "-" : said);
        }
        Object playerType = fields.get("player_type"), platform = fields.get("platform");
        return out.append(", as ").append(playerType == null ? "?" : playerType).append('/')
                .append(platform == null ? "?" : platform).toString();
    }

    static String requestBody(String channel, String type) {
        Type parts = Type.of(type);
        return "{\"operationName\":\"PlaybackAccessToken\",\"variables\":{"
                + "\"isLive\":true,\"login\":" + Json.quote(channel)
                + ",\"isVod\":false,\"vodID\":\"\",\"playerType\":" + Json.quote(parts.playerType)
                + ",\"platform\":" + Json.quote(parts.platform) + "},"
                + "\"extensions\":{\"persistedQuery\":{\"version\":1,\"sha256Hash\":\"" + QUERY_HASH + "\"}}}";
    }

    static Token parse(String body) {
        int tokenStart = body.indexOf("\"streamPlaybackAccessToken\"");
        if (tokenStart < 0) return null;
        String value = Json.stringValue(body, "value", tokenStart);
        String signature = Json.stringValue(body, "signature", tokenStart);
        if (value == null || signature == null) return null;
        return new Token(value, signature);
    }

    private static String randomDeviceId() {
        String characters = "abcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder id = new StringBuilder(32);
        for (int i = 0; i < 32; i++) id.append(characters.charAt(random.nextInt(characters.length())));
        return id.toString();
    }
}
