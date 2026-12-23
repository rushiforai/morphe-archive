package io.github.jordanwoodson.extension.shared.twitch;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;

import io.github.jordanwoodson.extension.shared.Guarded;
import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.LurkHttp;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * 7TV badges on chat lines (switch {@code badges_7tv}, off by default). 7TV publishes no list of badge
 * holders; its event service pushes the badge each chatter has chosen as 7TV sees them in a channel, which is
 * how 7TV's own browser extension learns them. While a channel's chat is open and the switch is on, one
 * WebSocket to events.7tv.io subscribes to that channel's cosmetics and entitlements. 7TV learns the channel,
 * as it does from the 7TV emotes switch, and nothing about the viewer or which chatters are on screen: no
 * chatter is looked up. The connection closes after ten minutes without a chat line.
 */
@SuppressWarnings({"rawtypes", "unchecked"})
final class TwitchSevenTvBadges {
    static final String KEY = "badges_7tv";
    /** My 7TV badge: look up the signed-in account's own badge, which the event service never reports to it. */
    static final String KEY_SELF = "badges_7tv_self";
    static final String HOST = "events.7tv.io";
    static final String PATH = "/v3";
    static final long IDLE_MS = 10 * 60_000L;
    static final long RETRY_MS = 60_000L;
    /** A connection the service ends sooner than this counts as refused. Shortened by tests. */
    static volatile long shortSessionMs = 30_000L;
    private static final int MAX_USERS = 20_000;
    private static final int MAX_FRAME = 1 << 20;
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    /** How long the server may take over each step of the WebSocket handshake. Shortened by tests. */
    static volatile int handshakeTimeoutMs = 15_000;
    /** How often a connection with nothing arriving is looked at (idle, switched off, dead). Shortened by tests. */
    static volatile int pollMs = 15_000;
    /** The service's heartbeat interval until its hello names one, as its own clients assume. */
    private static final int HEARTBEAT_MS = 30_000;
    /** The current connection's heartbeat interval. */
    private static volatile int heartbeatMs = HEARTBEAT_MS;
    private static final String GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";

    /** 7TV badge ID -> the badge. Definitions arrive as cosmetic events, usually before their first holder. */
    private static final ConcurrentHashMap<String, TwitchBadges.Badge> BADGES = new ConcurrentHashMap<>();
    /** Twitch user ID -> 7TV badge ID of the chatters 7TV has reported; the oldest are dropped past the bound. */
    private static final Map<Long, String> USERS = Collections.synchronizedMap(
            new LinkedHashMap<Long, String>(256, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<Long, String> eldest) {
                    return size() > MAX_USERS;
                }
            });
    /** The channel whose chat is open (a Twitch channel ID), for the subscription. */
    private static volatile String channel;
    private static volatile long lastUse;
    private static volatile long retryAt;
    /** Connections in a row that the service ended within {@link #shortSessionMs}: each doubles the wait for the next. */
    private static volatile int shortSessions;
    /** Replaced by tests with a plain socket to a local server. */
    static volatile Transport transport = TwitchSevenTvBadges::openTls;
    /** The signed-in account's Twitch user ID, 0 signed out. Replaced by tests. */
    static volatile LongSupplier signedInUser = TwitchSevenTvBadges::storedUser;
    /** HTTP for the own-badge lookup: a GET, or a POST of {@code body}; null on HTTP 404. Replaced by tests. */
    static volatile Fetch fetch = TwitchSevenTvBadges::http;
    /** The account whose own badge was looked up (or is being), and the 7TV badge it chose. */
    private static volatile long selfUser;
    private static volatile String selfBadge;
    private static volatile long selfRetryAt;
    private static Connection current;

    private TwitchSevenTvBadges() {
    }

    interface Transport {
        Socket open(String host) throws IOException;
    }

    interface Fetch {
        String get(String url, String body) throws IOException;
    }

    // ---------------------------------------------------------------------------------------------
    // Provider API, called by TwitchBadges and the chat hooks

    /** Chat is opening {@code channelId}'s room: subscribe there once the switch asks for badges. */
    static void onChannel(String channelId) {
        if (channelId == null || channelId.isEmpty() || !enabled()) return;
        channel = channelId;
        Connection connection;
        synchronized (TwitchSevenTvBadges.class) {
            connection = current;
        }
        if (connection != null) connection.follow(channelId);
    }

    /**
     * A React Native chat row in {@code viewed}'s chat: the same as a native chat line there. In a shared chat the
     * row can come from another channel; following each row's channel moved the subscription back and forth.
     */
    static void requestRn(String viewed, BooleanSupplier wanted) {
        if (!badgesEnabled() || wanted == null || !wanted.getAsBoolean()) return;
        onChannel(viewed);
        ensure();
    }

    /** A chat line is being drawn with the switch on: keep (or open) the connection for the open channel. */
    static void ensure() {
        ensureSelf();
        lastUse = SystemClock.elapsedRealtime();
        String id = channel;
        if (id == null) return;
        synchronized (TwitchSevenTvBadges.class) {
            if (current != null && current.alive()) return;
            if (SystemClock.elapsedRealtime() < retryAt) return;
            current = new Connection(id);
            current.start();
        }
    }

    /** {@code out} (or a copy of {@code badges}) with the sender's 7TV badge appended, when 7TV reported one. */
    static List add(List out, List badges, long userId, Class<?> badgeClass) throws ReflectiveOperationException {
        TwitchBadges.Badge badge = badgeOf(userId);
        if (badge == null) return out;
        if (out == null) out = new ArrayList(badges);
        out.add(badge.model(badgeClass));
        return out;
    }

    /** { title, image URL } of {@code userId}'s 7TV badge, or null. Reads the maps only. */
    static String[] cachedRn(long userId) {
        TwitchBadges.Badge badge = badgeOf(userId);
        return badge == null ? null : new String[]{badge.title, badge.url};
    }

    /** Emote and badge info: { "7TV badge", title } for a 7TV badge image URL, or null. */
    static String[] describe(String url) {
        for (TwitchBadges.Badge badge : BADGES.values()) {
            if (badge.url.equals(url)) return new String[]{Strings.format("%s badge", "7TV"), badge.title};
        }
        return null;
    }

    /** 7TV name paints, which arrive on the same event connection. Set by TwitchSevenTvPaints once it loads. */
    interface Paints {
        boolean enabled();

        /** A PAINT cosmetic or entitlement event, with the Twitch user ID an entitlement is for. */
        void event(String type, JSONObject object, long user);
    }

    static volatile Paints paints;

    /** Whether anything needs the event connection: badges, or the name paints that arrive on it too. */
    static boolean enabled() {
        Paints listener = paints;
        return badgesEnabled() || listener != null && listener.enabled();
    }

    static boolean badgesEnabled() {
        return Settings.isRegistered(KEY) && Settings.isEnabled(KEY);
    }

    private static TwitchBadges.Badge badgeOf(long userId) {
        String id = USERS.get(userId);
        if (id == null && userId == selfUser && Settings.isEnabled(KEY_SELF)) id = selfBadge;
        return id == null ? null : BADGES.get(id);
    }

    // ---------------------------------------------------------------------------------------------
    // My 7TV badge (issue 60)

    /**
     * With My 7TV badge on: looks up, once per account and start, the badge the signed-in account chose on 7TV.
     * The event service only reports chatters whose own 7TV client announces them in a channel, which Lurk never
     * does, so without this your own lines never show it. Sends your Twitch user ID to 7tv.io; nothing else, and
     * other viewers still don't see the badge unless their client learns it from 7TV.
     */
    static void ensureSelf() {
        if (!badgesEnabled() || !Settings.isRegistered(KEY_SELF) || !Settings.isEnabled(KEY_SELF)) return;
        long user = signedInUser.getAsLong();
        if (user <= 0 || user == selfUser || SystemClock.elapsedRealtime() < selfRetryAt) return;
        synchronized (TwitchSevenTvBadges.class) {
            if (user == selfUser) return;
            selfUser = user;
            selfBadge = null;
        }
        Logger.d("badges: 7TV: looking up your own badge");
        Thread thread = new Thread(Guarded.task("badges: 7TV", () -> lookupSelf(user)), "lurk-7tv-self");
        thread.setDaemon(true);
        thread.start();
    }

    static void lookupSelf(long user) {
        try {
            String profile = fetch.get("https://7tv.io/v3/users/twitch/" + user, null);
            JSONObject style = profile == null ? null : optPath(new JSONObject(profile), "user", "style");
            String badgeId = style == null ? null : style.optString("badge_id", null);
            if (badgeId == null || badgeId.isEmpty() || !badgeId.matches("[0-9A-Za-z]{1,64}")) {
                Logger.d("badges: 7TV: no badge chosen for your account");
                return;
            }
            if (!BADGES.containsKey(badgeId)) {
                String query = new JSONObject().put("query", "query($list:[ObjectID!]){cosmetics(list:$list){badges{" +
                        "id name tooltip host{url files{name static_name width frame_count}}}}}")
                        .put("variables", new JSONObject().put("list", new JSONArray().put(badgeId))).toString();
                String answer = fetch.get("https://7tv.io/v3/gql", query);
                JSONObject data = answer == null ? null : optPath(new JSONObject(answer), "data", "cosmetics");
                JSONArray badges = data == null ? null : data.optJSONArray("badges");
                JSONObject definition = null;
                for (int i = 0; badges != null && i < badges.length(); i++) {
                    JSONObject candidate = badges.optJSONObject(i);
                    if (candidate != null && badgeId.equals(candidate.optString("id"))) definition = candidate;
                }
                TwitchBadges.Badge badge = definition == null ? null : parseBadge(badgeId, definition);
                if (badge == null) {
                    Logger.d("badges: 7TV: your badge has no usable image");
                    return;
                }
                BADGES.putIfAbsent(badgeId, badge);
            }
            if (selfUser != user) return;
            selfBadge = badgeId;
            Logger.d("badges: 7TV: your badge is " + BADGES.get(badgeId).title);
            TwitchThirdParty.catalogChanged();
        } catch (IOException | org.json.JSONException | RuntimeException e) {
            Logger.d("badges: 7TV: your badge lookup failed: " + e);
            synchronized (TwitchSevenTvBadges.class) {
                if (selfUser == user) selfUser = 0;
            }
            selfRetryAt = SystemClock.elapsedRealtime() + RETRY_MS;
        }
    }

    private static JSONObject optPath(JSONObject object, String... keys) {
        for (String key : keys) {
            if (object == null) return null;
            object = object.optJSONObject(key);
        }
        return object;
    }

    /** The signed-in account's Twitch user ID from Twitch's own account store, or 0. */
    private static long storedUser() {
        Context context = TwitchContext.application();
        if (context == null) return 0;
        for (String file : new String[]{"twitch_user_prefs", "user"}) {
            SharedPreferences preferences = context.getSharedPreferences(file, Context.MODE_PRIVATE);
            try {
                String value = preferences.getString("userIdString", null);
                long id = value == null ? 0 : Long.parseLong(value);
                if (id > 0) return id;
            } catch (ClassCastException | NumberFormatException e) {
                // Not a user ID: keep looking.
            }
        }
        return 0;
    }

    /** Through {@link LurkHttp}, which has no cookie jar: 7TV gets the user ID in the address and nothing else. */
    private static String http(String url, String body) throws IOException {
        LurkHttp.Request request = new LurkHttp.Request(url)
                .header("User-Agent", LurkHttp.USER_AGENT)
                .header("Accept", "application/json")
                .timeouts(15_000, 15_000);
        if (body != null) request.post("application/json", body.getBytes(StandardCharsets.UTF_8));
        try (LurkHttp.Response response = LurkHttp.open(request)) {
            if (response.status == 404) return null;
            if (response.status != 200) throw new IOException("HTTP " + response.status);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int read; (read = response.body.read(buffer)) != -1; ) {
                out.write(buffer, 0, read);
                if (out.size() > 512 * 1024) throw new IOException("response too large");
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Event handling (no I/O; tests feed frames here directly)

    /** One text frame from the event service. Returns false when the service asked for a reconnect. */
    static boolean handle(String text) {
        JSONObject message;
        try {
            message = new JSONObject(text);
        } catch (org.json.JSONException | RuntimeException e) {
            return true;
        }
        switch (message.optInt("op", -1)) {
            case 0:
                dispatch(message.optJSONObject("d"));
                return true;
            case 1: { // hello: how often a heartbeat (op 2) follows
                JSONObject hello = message.optJSONObject("d");
                int interval = hello == null ? 0 : hello.optInt("heartbeat_interval", 0);
                heartbeatMs = interval <= 0 ? HEARTBEAT_MS : Math.max(1000, Math.min(60_000, interval));
                return true;
            }
            case 4: // reconnect
            case 7: // end of stream
                return false;
            case 6:
                Logger.d("badges: 7TV event error: " + message.optJSONObject("d"));
                return true;
            default:
                return true;
        }
    }

    private static void dispatch(JSONObject d) {
        if (d == null) return;
        String type = d.optString("type");
        JSONObject body = d.optJSONObject("body");
        JSONObject object = body == null ? null : body.optJSONObject("object");
        if (object != null && "PAINT".equals(object.optString("kind"))) {
            Paints listener = paints;
            if (listener != null) listener.event(type, object, twitchUser(object.optJSONObject("user")));
            return;
        }
        if (object == null || !"BADGE".equals(object.optString("kind"))) return;
        boolean changed = false;
        if (type.startsWith("cosmetic.")) {
            JSONObject data = object.optJSONObject("data");
            String id = data == null ? null : data.optString("id", null);
            if (id == null || id.isEmpty()) return;
            if (type.equals("cosmetic.delete")) {
                changed = BADGES.remove(id) != null;
            } else {
                TwitchBadges.Badge badge = parseBadge(id, data);
                if (badge != null) {
                    TwitchBadges.Badge previous = BADGES.put(id, badge);
                    changed = previous == null || !previous.url.equals(badge.url);
                }
            }
        } else if (type.startsWith("entitlement.")) {
            String badgeId = object.optString("ref_id", null);
            long user = twitchUser(object.optJSONObject("user"));
            if (badgeId == null || badgeId.isEmpty() || user <= 0) return;
            if (type.equals("entitlement.delete")) {
                changed = USERS.remove(user, badgeId);
            } else {
                changed = !badgeId.equals(USERS.put(user, badgeId));
            }
        }
        if (changed) {
            TwitchThirdParty.catalogChanged();
            int holders = USERS.size();
            if (holders == 1 || holders % 100 == 0) Logger.d("badges: 7TV: " + BADGES.size() + " badges, " + holders + " holders");
        }
    }

    /**
     * A badge from its cosmetic data: { "id", "name", "tooltip", "host": { "url": "//cdn.7tv.app/badge/<id>",
     * "files": [ { "name": "3x.webp", "static_name", "width", "frame_count", ... } ] } }. The largest file up to
     * 3x is used, its still copy when it's animated.
     */
    private static TwitchBadges.Badge parseBadge(String id, JSONObject data) {
        JSONObject host = data.optJSONObject("host");
        JSONArray files = host == null ? null : host.optJSONArray("files");
        String base = host == null ? null : host.optString("url", null);
        if (files == null || base == null || !base.startsWith("//cdn.7tv.app/")) return null;
        String chosen = null;
        int chosenWidth = 0;
        for (int i = 0; i < files.length(); i++) {
            JSONObject file = files.optJSONObject(i);
            if (file == null) continue;
            String name = file.optString("name", "");
            int width = file.optInt("width", 0);
            if (!name.endsWith(".webp") && !name.endsWith(".png")) continue;
            if (name.startsWith("4x") || width > 72 || width <= chosenWidth) continue;
            if (file.optInt("frame_count", 1) > 1) name = file.optString("static_name", name);
            chosen = name;
            chosenWidth = width;
        }
        if (chosen == null || chosen.contains("/") || chosen.contains("?")) return null;
        String title = data.optString("tooltip", "");
        if (title.isEmpty()) title = data.optString("name", "7TV badge");
        return new TwitchBadges.Badge("7tv-" + id.toLowerCase(Locale.ROOT), "https:" + base + "/" + chosen,
                new long[0], title);
    }

    /** The Twitch user ID among a 7TV user's connections, or 0. */
    private static long twitchUser(JSONObject user) {
        JSONArray connections = user == null ? null : user.optJSONArray("connections");
        if (connections == null) return 0;
        for (int i = 0; i < connections.length(); i++) {
            JSONObject connection = connections.optJSONObject(i);
            if (connection == null || !"TWITCH".equals(connection.optString("platform"))) continue;
            try {
                return Long.parseLong(connection.optString("id", ""));
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }

    static String subscription(int op, String type, String channelId) {
        try {
            JSONObject condition = new JSONObject().put("platform", "TWITCH").put("ctx", "channel").put("id", channelId);
            return new JSONObject().put("op", op).put("d", new JSONObject().put("type", type)
                    .put("condition", condition)).toString();
        } catch (RuntimeException | org.json.JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // The connection

    /** A TLS connection of Lurk's own (see {@link LurkHttp#connect}): the connect and the handshake are bounded. */
    private static Socket openTls(String host) throws IOException {
        return LurkHttp.connect(host, 443, true, CONNECT_TIMEOUT_MS);
    }

    private static final String[] TYPES = {"entitlement.*", "cosmetic.*"};
    /**
     * Sends a resubscription. Chat reports a new channel on the UI thread, where Android refuses network I/O, so
     * the frames are written here; one thread, so they go out in order.
     */
    private static final ThreadPoolExecutor SENDER = TwitchThirdParty.lane("7tv-events-send", 1, 8);

    /** One WebSocket session on its own daemon thread. */
    private static final class Connection extends Thread {
        /** The channel whose events are wanted now. */
        private volatile String wanted;
        /** The channel the service was last told, null before the first subscription. Guarded by this. */
        private String subscribed;
        private volatile boolean closed;
        private volatile WebSocket socket;

        Connection(String channelId) {
            super("lurk-7tv-events");
            wanted = channelId;
            setDaemon(true);
        }

        boolean alive() {
            return !closed && isAlive();
        }

        /**
         * Moves the subscription to {@code channelId}. Only notes it and hands the writing to {@link #SENDER}:
         * the caller may be the UI thread. A connection that is still opening subscribes to it once it is open.
         */
        void follow(String channelId) {
            if (channelId.equals(wanted)) return;
            wanted = channelId;
            if (socket == null || closed) return;
            try {
                SENDER.execute(this::resubscribe);
            } catch (RejectedExecutionException e) {
                // Not closed here (that writes to the socket): the reader ends at its next look, and the next
                // chat line opens a connection for the channel that is wanted.
                shutdown("resubscribe not queued");
            }
        }

        private void resubscribe() {
            try {
                subscribe();
            } catch (IOException | RuntimeException e) {
                // Whatever went wrong, the service may not know the channel: start over rather than stay
                // connected to the previous one.
                shutdown("resubscribe failed: " + e);
                WebSocket open = socket;
                if (open != null) open.abort();
            }
        }

        /** Tells the service the channel that is wanted, after taking back the one it was told before. */
        private synchronized void subscribe() throws IOException {
            WebSocket open = socket;
            String target = wanted;
            if (open == null || closed || target.equals(subscribed)) return;
            for (String type : TYPES) {
                if (subscribed != null) open.send(subscription(36, type, subscribed));
                open.send(subscription(35, type, target));
            }
            if (subscribed != null) Logger.d("badges: 7TV events moved to channel " + target);
            subscribed = target;
        }

        @Override
        public void run() {
            WebSocket open = null;
            try {
                heartbeatMs = HEARTBEAT_MS;
                open = new WebSocket(transport.open(HOST), HOST, PATH);
                socket = open;
                subscribe();
                long opened = SystemClock.elapsedRealtime();
                Logger.d("badges: 7TV events connected for channel " + wanted);
                while (!closed) {
                    try {
                        String text = open.receive();
                        if (text == null || !handle(text)) break;
                    } catch (SocketTimeoutException quiet) {
                        // Nothing arrived for a while; whether that is too long is decided below.
                    }
                    long now = SystemClock.elapsedRealtime();
                    if (now - lastUse > IDLE_MS || !enabled()) {
                        shutdown(enabled() ? "idle" : "switched off");
                        open.close();
                        return;
                    }
                    // The service sends a heartbeat every interval. Two missed: the connection is dead (a
                    // network change, a dropped NAT entry), although nothing ever closed it.
                    if (now - open.heard > 2L * heartbeatMs + 1000) {
                        Logger.d("badges: 7TV events went quiet, connecting again");
                        break;
                    }
                }
                long now = SystemClock.elapsedRealtime();
                if (!closed) shortSessions = now - opened < shortSessionMs ? Math.min(shortSessions + 1, 7) : 0;
                retryAt = now + (closed ? 0 : Math.min(RETRY_MS, 1000L << Math.max(0, shortSessions - 1)));
                open.close();
            } catch (IOException | RuntimeException e) {
                if (!closed) {
                    retryAt = SystemClock.elapsedRealtime() + RETRY_MS;
                    Logger.d("badges: 7TV events unavailable: " + e);
                }
                if (open != null) open.abort();
            } finally {
                closed = true;
            }
        }

        private void shutdown(String why) {
            closed = true;
            Logger.d("badges: 7TV events closed: " + why);
        }
    }

    /** A minimal RFC 6455 client: text frames in and out, ping, pong and close; no extensions. */
    static final class WebSocket {
        private final Socket socket;
        private final InputStream in;
        private final OutputStream out;
        private final SecureRandom random = new SecureRandom();
        /** When the last frame of any kind arrived (or the connection opened). */
        volatile long heard;

        WebSocket(Socket socket, String host, String path) throws IOException {
            this.socket = socket;
            try {
                // A server that accepts the connection and then says nothing is given up on.
                socket.setSoTimeout(handshakeTimeoutMs);
                in = new BufferedInputStream(socket.getInputStream());
                out = socket.getOutputStream();
                byte[] nonce = new byte[16];
                random.nextBytes(nonce);
                String key = Base64.getEncoder().encodeToString(nonce);
                out.write(("GET " + path + " HTTP/1.1\r\nHost: " + host + "\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n"
                        + "Sec-WebSocket-Key: " + key + "\r\nSec-WebSocket-Version: 13\r\nUser-Agent: " + LurkHttp.USER_AGENT
                        + "\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
                out.flush();
                String response = readHeaders();
                String expected = Base64.getEncoder().encodeToString(sha1((key + GUID).getBytes(StandardCharsets.US_ASCII)));
                if (!response.startsWith("HTTP/1.1 101") || !response.toLowerCase(Locale.ROOT)
                        .contains("sec-websocket-accept: " + expected.toLowerCase(Locale.ROOT))) {
                    throw new IOException("handshake refused: " + response.split("\r\n", 2)[0]);
                }
                // From here a read that times out between two frames only means a quiet moment.
                socket.setSoTimeout(pollMs);
                heard = SystemClock.elapsedRealtime();
            } catch (IOException | RuntimeException e) {
                abort();
                throw e;
            }
        }

        private String readHeaders() throws IOException {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            int matched = 0;
            while (matched < 4) {
                int b = in.read();
                if (b < 0) throw new EOFException("handshake cut short");
                buffer.write(b);
                matched = b == ("\r\n\r\n".charAt(matched)) ? matched + 1 : b == '\r' ? 1 : 0;
                if (buffer.size() > 16384) throw new IOException("handshake too long");
            }
            return buffer.toString("ISO-8859-1");
        }

        synchronized void send(String text) throws IOException {
            frame(1, text.getBytes(StandardCharsets.UTF_8));
        }

        private synchronized void frame(int opcode, byte[] payload) throws IOException {
            ByteArrayOutputStream frame = new ByteArrayOutputStream(payload.length + 14);
            frame.write(0x80 | opcode);
            if (payload.length < 126) {
                frame.write(0x80 | payload.length);
            } else if (payload.length < 65536) {
                frame.write(0x80 | 126);
                frame.write(payload.length >>> 8);
                frame.write(payload.length);
            } else {
                frame.write(0x80 | 127);
                for (int shift = 56; shift >= 0; shift -= 8) frame.write((int) ((long) payload.length >>> shift));
            }
            byte[] mask = new byte[4];
            random.nextBytes(mask);
            frame.write(mask);
            for (int i = 0; i < payload.length; i++) frame.write(payload[i] ^ mask[i & 3]);
            out.write(frame.toByteArray());
            out.flush();
        }

        /**
         * The next text message, or null once the server closed. Pings are answered here. A read that times out
         * before a frame starts throws SocketTimeoutException and loses nothing: call again. One that times out
         * inside a frame or a message in parts would leave the stream out of step, so it ends the connection.
         */
        String receive() throws IOException {
            ByteArrayOutputStream message = null;
            while (true) {
                int first;
                try {
                    first = read();
                } catch (SocketTimeoutException quiet) {
                    if (message != null) throw new IOException("message cut off");
                    throw quiet;
                }
                byte[] payload;
                try {
                    payload = payload(read());
                } catch (SocketTimeoutException stalled) {
                    throw new IOException("frame cut off");
                }
                heard = SystemClock.elapsedRealtime();
                boolean fin = (first & 0x80) != 0;
                int opcode = first & 0x0f;
                switch (opcode) {
                    case 0:
                    case 1:
                        if (opcode == 1) message = new ByteArrayOutputStream();
                        if (message == null) throw new IOException("continuation without a start");
                        message.write(payload);
                        if (message.size() > MAX_FRAME) throw new IOException("message too large");
                        if (fin) return message.toString("UTF-8");
                        break;
                    case 8:
                        try { frame(8, new byte[0]); } catch (IOException ignored) { }
                        return null;
                    case 9:
                        frame(10, payload);
                        break;
                    default:
                        break; // pong, binary
                }
            }
        }

        /** The rest of a frame after its first byte: the length, the mask if any, and the payload, unmasked. */
        private byte[] payload(int second) throws IOException {
            boolean masked = (second & 0x80) != 0;
            long length = second & 0x7f;
            if (length == 126) length = (read() << 8) | read();
            else if (length == 127) {
                length = 0;
                for (int i = 0; i < 8; i++) length = (length << 8) | read();
            }
            if (length > MAX_FRAME || length < 0) throw new IOException("frame too large: " + length);
            byte[] mask = masked ? readFully(4) : null;
            byte[] payload = readFully((int) length);
            if (mask != null) for (int i = 0; i < payload.length; i++) payload[i] ^= mask[i & 3];
            return payload;
        }

        private int read() throws IOException {
            int b = in.read();
            if (b < 0) throw new EOFException("connection closed");
            return b;
        }

        private byte[] readFully(int length) throws IOException {
            byte[] bytes = new byte[length];
            int at = 0;
            while (at < length) {
                int read = in.read(bytes, at, length - at);
                if (read < 0) throw new EOFException("connection closed");
                at += read;
            }
            return bytes;
        }

        void close() {
            try {
                frame(8, new byte[0]);
            } catch (IOException | RuntimeException ignored) {
                // Closing anyway.
            }
            abort();
        }

        /** Closes the socket without a goodbye, which also ends a read waiting on it. */
        void abort() {
            try {
                socket.close();
            } catch (IOException | RuntimeException ignored) {
                // Closed.
            }
        }

        private static byte[] sha1(byte[] bytes) throws IOException {
            try {
                return MessageDigest.getInstance("SHA-1").digest(bytes);
            } catch (java.security.NoSuchAlgorithmException e) {
                throw new IOException(e);
            }
        }
    }
}
