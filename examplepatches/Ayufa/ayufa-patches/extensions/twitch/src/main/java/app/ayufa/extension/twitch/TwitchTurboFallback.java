package app.ayufa.extension.twitch;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * On-device fallback playlist relay.
 *
 * Used when the primary VAFT/Turbo playlist server is unavailable and auto-fallback is enabled.
 * Playlist requests are fetched through public fallback HTTP proxies
 * (chromium.api.cdn-perfprod.com:2023 / firefox.api.cdn-perfprod.com:2023), with a direct
 * connection as a last resort, and the live stream's picture-by-picture (360p, ad-free) feed is
 * spliced over any stitched ad break exactly like the VAFT server's ad-swap logic.
 *
 * Only playlist requests are served from 127.0.0.1; video segments still come straight from Twitch's CDN.
 */
@SuppressWarnings("unused")
final class TwitchTurboFallback {
    private static final String[] PROXY_HOSTS = {
            "chromium.api.cdn-perfprod.com",
            "firefox.api.cdn-perfprod.com"
    };
    private static final int PROXY_PORT = 2023;

    private static final String CLIENT_ID = "kimne78kx3ncx6brgo4mv6wki5h1ko";
    private static final String TOKEN_HASH = "ed230aa1e33e07eebb8928504583da78a5173989fadfb1ac94be06a04f3cdbe9";
    private static final String USER_AGENT =
            "Mozilla/5.0 (Linux; Android 16) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";

    private static final int CONNECT_TIMEOUT_MS = 6_000;
    private static final int READ_TIMEOUT_MS = 8_000;
    private static final long PBP_MEDIA_MAX_AGE_MS = 1_500L;
    private static final long PBP_FAIL_COOLDOWN_MS = 10_000L;
    private static final long SESSION_MAX_AGE_MS = 6L * 60L * 60L * 1000L;
    private static final int MAX_SESSIONS = 64;

    private static final int MODE_PRIMARY = 0; // guard relay passes through the primary proxy
    private static final int MODE_ALT = 1;     // on-device ad swap via Twitch / alternate proxies

    private static final Pattern MASTER_PATH = Pattern.compile("^/ttv/([a-f0-9]{32})/master\\.m3u8$");
    private static final Pattern MEDIA_PATH = Pattern.compile("^/ttv/([a-f0-9]{32})/media/(\\d+)\\.m3u8$");
    private static final Pattern PRIMARY_MEDIA_PATH = Pattern.compile("^/media/[A-Za-z0-9_]{1,25}/(\\d{1,3})\\.m3u8$");
    private static final Pattern CHANNEL_PATTERN = Pattern.compile("^[a-z0-9_]{1,25}$");
    private static final Pattern URI_ATTR_PATTERN = Pattern.compile("URI=\"(https://[^\"]+)\"");
    private static final Pattern URI_ATTR_HTTP_PATTERN = Pattern.compile("URI=\"(https?://[^\"]+)\"");
    private static final Pattern RESOLUTION_PATTERN = Pattern.compile("RESOLUTION=\\d+x(\\d+)");
    private static final Pattern CODECS_PATTERN = Pattern.compile("CODECS=\"([^\"]+)\"");

    private static volatile LocalServer server;
    private static final LinkedHashMap<String, Session> SESSIONS = new LinkedHashMap<>(16, 0.75f, true);
    private static final Map<String, PbpEntry> PBP_ENTRIES = new HashMap<>();
    private static volatile int preferredProxyHostIndex = 0;

    private TwitchTurboFallback() {
    }

    static final class ProbeResult {
        final boolean ok;
        final String host;
        final long latencyMs;

        ProbeResult(boolean ok, String host, long latencyMs) {
            this.ok = ok;
            this.host = host;
            this.latencyMs = latencyMs;
        }
    }

    static String proxyEndpoint(int index) {
        int i = Math.max(0, Math.min(PROXY_HOSTS.length - 1, index));
        return PROXY_HOSTS[i] + ":" + PROXY_PORT;
    }

    static String preferredProxyEndpoint() {
        return proxyEndpoint(preferredProxyHostIndex);
    }

    static String createSession(String channel, String usherUrl) {
        return createSessionInternal(channel, usherUrl, false);
    }

    /**
     * Creates a session for the ad guard front relay. While the primary proxy serves ad-free
     * playlists the relay passes them through; as soon as an ad marker/segment is found (or the
     * primary fails), it switches to the alternate path and swaps the ad out on-device.
     */
    static String createGuardSession(String channel, String usherUrl) {
        return createSessionInternal(channel, usherUrl, true);
    }

    private static String createSessionInternal(String channel, String usherUrl, boolean guard) {
        if (channel == null || usherUrl == null) return null;
        String normalizedChannel = channel.toLowerCase(Locale.ROOT);
        if (!CHANNEL_PATTERN.matcher(normalizedChannel).matches()) return null;
        if (!isTwitchUrl(usherUrl)) return null;
        try {
            LocalServer s = ensureServer();
            if (s == null) return null;
            String key = normalizedChannel + "|" + usherUrl;
            String id = UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8))
                    .toString().replace("-", "");
            boolean vaft = TwitchTurboProxy.isLocalAdSwapMode();
            synchronized (SESSIONS) {
                long now = System.currentTimeMillis();
                Session existing = SESSIONS.get(id);
                if (existing != null && existing.guard == guard && existing.vaft == vaft
                        && now - existing.createdAt < SESSION_MAX_AGE_MS) {
                    existing.lastUsed = now;
                    existing.masterUrl = usherUrl;
                    return localBase(s.port) + "/ttv/" + id + "/master.m3u8";
                }
                boolean initialAlt = guard ? TwitchTurboProxy.isPrimaryKnownDown() : true;
                Session session = new Session(id, normalizedChannel, usherUrl, now, guard,
                        initialAlt ? MODE_ALT : MODE_PRIMARY, vaft);
                if (guard) {
                    if (TwitchTurboProxy.isLocalAdSwapMode()) {
                        // No external server: the on-device swap is the main route, not a fallback.
                        session.altMarked = true;
                        TwitchTurboProxy.markLocalAdSwap(normalizedChannel);
                    } else if (initialAlt) {
                        session.altMarked = true;
                        TwitchTurboProxy.markRelayFallback(normalizedChannel, "primary unavailable");
                    } else {
                        TwitchTurboProxy.markGuardPrimary(normalizedChannel);
                    }
                }
                SESSIONS.put(id, session);
                trimSessionsLocked(now);
                return localBase(s.port) + "/ttv/" + id + "/master.m3u8";
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    static void clearSessions() {
        synchronized (SESSIONS) {
            SESSIONS.clear();
        }
        synchronized (PBP_ENTRIES) {
            PBP_ENTRIES.clear();
        }
    }

    private static String localBase(int port) {
        return "http://127.0.0.1:" + port;
    }

    private static LocalServer ensureServer() {
        LocalServer s = server;
        if (s != null && !s.socket.isClosed()) return s;
        synchronized (TwitchTurboFallback.class) {
            s = server;
            if (s == null || s.socket.isClosed()) {
                try {
                    s = new LocalServer();
                    server = s;
                } catch (Throwable ignored) {
                    server = null;
                    return null;
                }
            }
            return s;
        }
    }

    private static void trimSessionsLocked(long now) {
        Iterator<Map.Entry<String, Session>> it = SESSIONS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Session> entry = it.next();
            Session s = entry.getValue();
            if (now - s.lastUsed > SESSION_MAX_AGE_MS) {
                it.remove();
            }
        }
        while (SESSIONS.size() > MAX_SESSIONS) {
            Iterator<String> first = SESSIONS.keySet().iterator();
            if (!first.hasNext()) break;
            first.next();
            first.remove();
        }
    }

    /** Probes the fallback HTTP proxies by opening a CONNECT tunnel to Twitch Usher. */
    static ProbeResult probeProxy() {
        int start = preferredProxyHostIndex;
        for (int offset = 0; offset < PROXY_HOSTS.length; offset++) {
            int idx = (start + offset) % PROXY_HOSTS.length;
            String host = PROXY_HOSTS[idx];
            long begin = System.currentTimeMillis();
            Socket socket = null;
            try {
                socket = new Socket();
                socket.connect(new InetSocketAddress(host, PROXY_PORT), 4_000);
                socket.setSoTimeout(4_000);
                String connect = "CONNECT usher.ttvnw.net:443 HTTP/1.1\r\n"
                        + "Host: usher.ttvnw.net:443\r\n"
                        + "User-Agent: " + USER_AGENT + "\r\n"
                        + "Proxy-Connection: keep-alive\r\n\r\n";
                OutputStream out = socket.getOutputStream();
                out.write(connect.getBytes(StandardCharsets.ISO_8859_1));
                out.flush();
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.ISO_8859_1));
                String statusLine = reader.readLine();
                long latency = Math.max(1L, System.currentTimeMillis() - begin);
                if (statusLine != null && statusLine.contains(" 200")) {
                    preferredProxyHostIndex = idx;
                    return new ProbeResult(true, host + ":" + PROXY_PORT, latency);
                }
            } catch (Throwable ignored) {
            } finally {
                if (socket != null) {
                    try {
                        socket.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return new ProbeResult(false, null, -1L);
    }

    // ---------------------------------------------------------------------
    // Local HTTP relay
    // ---------------------------------------------------------------------

    private static final class LocalServer {
        final ServerSocket socket;
        final int port;

        LocalServer() throws IOException {
            this.socket = new ServerSocket(0, 16, InetAddress.getByName("127.0.0.1"));
            this.port = socket.getLocalPort();
            Thread t = new Thread(new Runnable() {
                @Override
                public void run() {
                    acceptLoop();
                }
            }, "ayufa-ttv-relay");
            t.setDaemon(true);
            t.start();
        }

        private void acceptLoop() {
            while (!socket.isClosed()) {
                try {
                    final Socket client = socket.accept();
                    Thread worker = new Thread(new Runnable() {
                        @Override
                        public void run() {
                            handleClient(client);
                        }
                    }, "ayufa-ttv-client");
                    worker.setDaemon(true);
                    worker.start();
                } catch (Throwable ignored) {
                    if (socket.isClosed()) break;
                }
            }
        }
    }

    static final class Session {
        final String id;
        final String channel;
        final boolean guard;
        final boolean vaft; // on-device VAFT v6.1 multi-session swap (no external server)
        volatile int mode;
        volatile boolean altMarked;
        volatile String masterUrl;
        final long createdAt;
        volatile long lastUsed;
        final List<String> mediaUrls = new ArrayList<>();       // Twitch media playlists (alt mode)
        final List<String> variantCodecs = new ArrayList<>();
        final List<TwitchVaftSwap.Variant> vaftVariants = new ArrayList<>();
        volatile TwitchVaftSwap.Stream vaftStream;
        final Map<Integer, SwapState> swaps = new HashMap<>();
        final Map<Integer, String> primaryMediaUrls = new HashMap<>();  // primary proxy media playlists
        final Map<Integer, String> lastPrimaryPlaylists = new HashMap<>(); // clean primary outputs for seamless numbering
        final Map<Integer, String> lastServed = new HashMap<>(); // last ad-free playlist returned to the player per variant

        Session(String id, String channel, String masterUrl, long now, boolean guard, int mode, boolean vaft) {
            this.id = id;
            this.channel = channel;
            this.masterUrl = masterUrl;
            this.createdAt = now;
            this.lastUsed = now;
            this.guard = guard;
            this.mode = mode;
            this.vaft = vaft;
        }
    }

    private static void handleClient(Socket client) {
        try {
            client.setSoTimeout(READ_TIMEOUT_MS);
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(client.getInputStream(), StandardCharsets.ISO_8859_1));
            String requestLine = reader.readLine();
            if (requestLine == null || requestLine.isEmpty()) return;
            String line;
            int guard = 0;
            while ((line = reader.readLine()) != null && !line.isEmpty() && guard++ < 128) {
                // Drain request headers.
            }
            String[] parts = requestLine.split(" ");
            if (parts.length < 2) {
                writeResponse(client, 400, "text/plain", "Bad Request".getBytes(StandardCharsets.UTF_8), false);
                return;
            }
            String method = parts[0];
            String target = parts[1];
            boolean head = "HEAD".equalsIgnoreCase(method);
            if (!head && !"GET".equalsIgnoreCase(method)) {
                writeResponse(client, 405, "text/plain", "Method Not Allowed".getBytes(StandardCharsets.UTF_8), head);
                return;
            }
            int q = target.indexOf('?');
            if (q >= 0) target = target.substring(0, q);

            Matcher m = MASTER_PATH.matcher(target);
            if (m.matches()) {
                Session session = getSession(m.group(1));
                if (session == null) {
                    writeResponse(client, 404, "text/plain", "Unknown session".getBytes(StandardCharsets.UTF_8), head);
                    return;
                }
                if (session.vaft) {
                    // Default on-device mode: VAFT v6.1 multi-session swap.
                    FetchOutcome outcome = fetchMasterVaft(session);
                    if (outcome.body == null) {
                        writeResponse(client, 502, "text/plain", "Upstream error".getBytes(StandardCharsets.UTF_8), head);
                        return;
                    }
                    writeResponse(client, 200, "application/vnd.apple.mpegurl",
                            outcome.body.getBytes(StandardCharsets.UTF_8), head);
                    return;
                }
                if (session.guard) {
                    String body = handleGuardMaster(session);
                    if (body == null) {
                        writeResponse(client, 502, "text/plain", "Upstream error".getBytes(StandardCharsets.UTF_8), head);
                        return;
                    }
                    writeResponse(client, 200, "application/vnd.apple.mpegurl",
                            body.getBytes(StandardCharsets.UTF_8), head);
                    return;
                }
                // Primary recovered: hand the stream back immediately.
                if (TwitchTurboProxy.isPrimaryHealthyForReturn()) {
                    TwitchTurboProxy.markPrimaryRestored(session.channel);
                    writeRedirect(client, TwitchTurboProxy.primaryMasterUrl(
                            TwitchTurboProxy.primaryServerUrl(), session.channel), head);
                    return;
                }
                FetchOutcome outcome = fetchMaster(session);
                if (outcome.body == null) {
                    writeResponse(client, 502, "text/plain", "Upstream error".getBytes(StandardCharsets.UTF_8), head);
                    return;
                }
                writeResponse(client, 200, "application/vnd.apple.mpegurl",
                        outcome.body.getBytes(StandardCharsets.UTF_8), head);
                return;
            }

            m = MEDIA_PATH.matcher(target);
            if (m.matches()) {
                Session session = getSession(m.group(1));
                if (session == null) {
                    writeResponse(client, 404, "text/plain", "Unknown session".getBytes(StandardCharsets.UTF_8), head);
                    return;
                }
                int index;
                try {
                    index = Integer.parseInt(m.group(2));
                } catch (Throwable ignored) {
                    index = -1;
                }
                if (session.vaft) {
                    String body = TwitchVaftSwap.handleMedia(session, index);
                    if (body == null) {
                        writeResponse(client, 502, "text/plain", "Upstream error".getBytes(StandardCharsets.UTF_8), head);
                        return;
                    }
                    writeResponse(client, 200, "application/vnd.apple.mpegurl",
                            body.getBytes(StandardCharsets.UTF_8), head);
                    return;
                }
                if (session.guard) {
                    String body = fetchGuardMedia(session, index);
                    if (body == null) {
                        writeResponse(client, 502, "text/plain", "Upstream error".getBytes(StandardCharsets.UTF_8), head);
                        return;
                    }
                    writeResponse(client, 200, "application/vnd.apple.mpegurl",
                            body.getBytes(StandardCharsets.UTF_8), head);
                    return;
                }
                // Primary recovered mid-stream: redirect this variant's media playlist to the primary server.
                // Luminous-style proxies hand out Twitch CDN media URLs in their master and have no
                // /media/<channel>/<index>.m3u8 endpoint, so keep serving the working alt playlist.
                if (index >= 0 && TwitchTurboProxy.isPrimaryHealthyForReturn()
                        && !TwitchTurboProxy.isLuminousStyleServer(TwitchTurboProxy.primaryServerUrl())) {
                    TwitchTurboProxy.markPrimaryRestored(session.channel);
                    writeRedirect(client, TwitchTurboProxy.primaryMediaUrl(
                            TwitchTurboProxy.primaryServerUrl(), session.channel, index,
                            TwitchTurboProxy.codecsFromUsherUrl(session.masterUrl)), head);
                    return;
                }
                String body = fetchAltMedia(session, index);
                if (body == null) {
                    writeResponse(client, 502, "text/plain", "Upstream error".getBytes(StandardCharsets.UTF_8), head);
                    return;
                }
                writeResponse(client, 200, "application/vnd.apple.mpegurl",
                        body.getBytes(StandardCharsets.UTF_8), head);
                return;
            }

            writeResponse(client, 404, "text/plain", "Not Found".getBytes(StandardCharsets.UTF_8), head);
        } catch (Throwable ignored) {
        } finally {
            try {
                client.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static Session getSession(String id) {
        synchronized (SESSIONS) {
            Session s = SESSIONS.get(id);
            if (s != null) s.lastUsed = System.currentTimeMillis();
            return s;
        }
    }

    private static void writeRedirect(Socket client, String location, boolean head) {
        try {
            String headers = "HTTP/1.1 302 Found\r\n"
                    + "Location: " + location + "\r\n"
                    + "Content-Length: 0\r\n"
                    + "Cache-Control: no-store\r\n"
                    + "Access-Control-Allow-Origin: *\r\n"
                    + "Connection: close\r\n\r\n";
            OutputStream out = client.getOutputStream();
            out.write(headers.getBytes(StandardCharsets.ISO_8859_1));
            out.flush();
        } catch (Throwable ignored) {
        }
    }

    private static void writeResponse(Socket client, int code, String contentType, byte[] body, boolean head) {
        try {
            String reason;
            switch (code) {
                case 200: reason = "OK"; break;
                case 400: reason = "Bad Request"; break;
                case 404: reason = "Not Found"; break;
                case 405: reason = "Method Not Allowed"; break;
                default: reason = "Error"; break;
            }
            String headers = "HTTP/1.1 " + code + " " + reason + "\r\n"
                    + "Content-Type: " + contentType + "\r\n"
                    + "Content-Length: " + body.length + "\r\n"
                    + "Cache-Control: no-store\r\n"
                    + "Access-Control-Allow-Origin: *\r\n"
                    + "Connection: close\r\n\r\n";
            OutputStream out = client.getOutputStream();
            out.write(headers.getBytes(StandardCharsets.ISO_8859_1));
            if (!head) out.write(body);
            out.flush();
        } catch (Throwable ignored) {
        }
    }

    private static final class FetchOutcome {
        final String body;
        final String viaHost;

        FetchOutcome(String body, String viaHost) {
            this.body = body;
            this.viaHost = viaHost;
        }
    }

    // ---------------------------------------------------------------------
    // Ad guard: transparently front the primary proxy and switch to the
    // alternate on-device ad-swap path as soon as an ad is about to show.
    // ---------------------------------------------------------------------

    private static String handleGuardMaster(Session session) {
        // Once a session has switched to the alternate path, keep it there until the session ends.
        if (session.mode == MODE_ALT) {
            FetchOutcome alt = fetchMaster(session);
            return alt.body;
        }
        String body = null;
        if (!TwitchTurboProxy.isPrimaryKnownDown()) {
            body = fetchPrimaryMaster(session);
        }
        if (body != null) {
            synchronized (session) {
                session.mode = MODE_PRIMARY;
                session.lastPrimaryPlaylists.clear();
                session.lastServed.clear();
                session.swaps.clear();
                session.altMarked = false;
            }
            TwitchTurboProxy.markGuardPrimary(session.channel);
            return body;
        }
        FetchOutcome out = fetchMaster(session);
        if (out.body == null) return null;
        activateAlt(session, "primary unavailable");
        return out.body;
    }

    private static String fetchGuardMedia(Session session, int index) {
        if (index < 0) return null;
        if (session.mode == MODE_PRIMARY) {
            String upstream;
            synchronized (session) {
                upstream = session.primaryMediaUrls.get(index);
            }
            if (upstream == null) {
                String refreshed = fetchPrimaryMaster(session);
                if (refreshed != null) {
                    synchronized (session) {
                        upstream = session.primaryMediaUrls.get(index);
                    }
                }
            }
            if (upstream != null) {
                FetchResult res = fetchPrimary(upstream);
                if (res.code == 200 && isMediaPlaylist(res.text)) {
                    if (!hasAdSignals(res.text)) {
                        synchronized (session) {
                            session.lastPrimaryPlaylists.put(index, res.text);
                            session.lastServed.put(index, res.text);
                        }
                        return res.text;
                    }
                    // The primary is about to serve an ad: switch to the alternate path now and
                    // swap the break out before the player ever sees the ad segments.
                    ensureTwitchMapping(session);
                    activateAlt(session, "ad");
                    // Prefer the alternate path (Twitch via the fallback proxies + on-device swap);
                    // if that fetch fails, still scrub the primary playlist we already have.
                    String alt = fetchAltMedia(session, index);
                    if (alt != null) return alt;
                    return processAltPlaylist(session, index, codecFor(session, index), res.text, true);
                }
            }
            ensureTwitchMapping(session);
            activateAlt(session, "primary error");
        }
        String alt = fetchAltMedia(session, index);
        if (alt != null) return alt;
        // Keep the player on the last clean playlist rather than surfacing an error or an ad.
        return lastServedFor(session, index);
    }

    private static String lastServedFor(Session session, int index) {
        synchronized (session) {
            String last = session.lastServed.get(index);
            if (last == null) last = session.lastPrimaryPlaylists.get(index);
            return last;
        }
    }

    private static boolean isMediaPlaylist(String text) {
        if (text == null) return false;
        String trimmed = text.trim();
        return trimmed.startsWith("#EXTM3U") && trimmed.contains("#EXTINF:");
    }

    private static void ensureTwitchMapping(Session session) {
        boolean empty;
        synchronized (session) {
            empty = session.mediaUrls.isEmpty();
        }
        if (empty) fetchMaster(session);
    }

    private static String codecFor(Session session, int index) {
        synchronized (session) {
            return index >= 0 && index < session.variantCodecs.size()
                    ? session.variantCodecs.get(index) : "";
        }
    }

    private static void activateAlt(Session session, String reason) {
        boolean first;
        synchronized (session) {
            session.mode = MODE_ALT;
            first = !session.altMarked;
            session.altMarked = true;
        }
        if (!first) return;
        seedAlignersFromPrimary(session);
        if ("ad".equals(reason)) {
            TwitchTurboProxy.markAdSwitchActivated(session.channel);
        } else {
            TwitchTurboProxy.markRelayFallback(session.channel, reason);
        }
    }

    /**
     * Continues segment numbering from the last clean playlist the primary served so the switch
     * to the on-device ad swap is seamless for the player.
     */
    private static void seedAlignersFromPrimary(Session session) {
        Map<Integer, String> snapshots;
        synchronized (session) {
            snapshots = new HashMap<>(session.lastPrimaryPlaylists);
        }
        for (Map.Entry<Integer, String> e : snapshots.entrySet()) {
            ParsedMedia prim = parseMedia(e.getValue());
            if (prim.segments.isEmpty()) continue;
            SwapState state;
            synchronized (session) {
                if (session.swaps.containsKey(e.getKey())) continue;
                state = new SwapState();
                session.swaps.put(e.getKey(), state);
            }
            synchronized (state) {
                if (state.aligner == null) {
                    state.aligner = new Aligner();
                    state.aligner.seed(prim);
                    state.lastSource = "site";
                }
            }
        }
    }

    /** Detects ad segments or ad markers (e.g. twitch-stitched-ad dateranges) in a media playlist. */
    private static boolean hasAdSignals(String text) {
        if (text == null) return false;
        String[] lines = text.split("\n", -1);
        for (String raw : lines) {
            String l = raw.endsWith("\r") ? raw.substring(0, raw.length() - 1) : raw;
            if (l.startsWith("#EXT-X-DATERANGE:")) {
                String cls = attr(l, "CLASS=\"", "\"").toLowerCase(Locale.ROOT);
                if (cls.contains("ad")) return true;
            } else if (l.startsWith("#EXTINF:")) {
                int comma = l.indexOf(',');
                if (comma >= 0) {
                    String title = l.substring(comma + 1).trim();
                    if (!title.isEmpty() && !"live".equalsIgnoreCase(title)) return true;
                }
            }
        }
        return false;
    }

    private static FetchResult fetchPrimary(String url) {
        if (url == null) return new FetchResult(0, null, null);
        if (!url.startsWith("https://") && !url.startsWith("http://")) {
            return new FetchResult(0, null, null);
        }
        return httpRequest(url, Proxy.NO_PROXY, false, null, null);
    }

    private static String fetchPrimaryMaster(Session session) {
        String serverUrl = TwitchTurboProxy.primaryServerUrl();
        if (serverUrl == null || serverUrl.isEmpty()) return null;
        FetchResult res = fetchPrimary(TwitchTurboProxy.primaryMasterUrl(
                serverUrl, session.channel, TwitchTurboProxy.codecsFromUsherUrl(session.masterUrl)));
        if (res.code != 200 || res.text == null) return null;
        String trimmed = res.text.trim();
        if (!trimmed.startsWith("#EXTM3U") || !trimmed.contains("#EXT-X-STREAM-INF")) return null;
        return rewritePrimaryMaster(session, res.text);
    }

    private static String rewritePrimaryMaster(Session session, String body) {
        int port = server != null ? server.port : 0;
        Map<Integer, String> newUrls = new HashMap<>();
        int nextAuto = 0;
        StringBuilder out = new StringBuilder(body.length() + 256);
        String[] lines = body.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String raw = lines[i];
            String line = raw.endsWith("\r") ? raw.substring(0, raw.length() - 1) : raw;
            boolean cr = raw.endsWith("\r");
            String trimmed = line.trim();
            if (line.startsWith("#EXT-X-STREAM-INF:")) {
                out.append(line);
            } else if (!trimmed.isEmpty() && !trimmed.startsWith("#")
                    && (trimmed.startsWith("https://") || trimmed.startsWith("http://"))) {
                int idx = primaryMediaIndex(trimmed, newUrls, nextAuto);
                if (idx >= nextAuto) nextAuto = idx + 1;
                newUrls.put(idx, trimmed);
                out.append(localBase(port)).append("/ttv/").append(session.id)
                        .append("/media/").append(idx).append(".m3u8");
            } else {
                Matcher um = URI_ATTR_HTTP_PATTERN.matcher(line);
                StringBuffer sb = new StringBuffer();
                while (um.find()) {
                    String url = um.group(1);
                    if (isPrimaryServerUrl(url)) {
                        int idx = primaryMediaIndex(url, newUrls, nextAuto);
                        if (idx >= nextAuto) nextAuto = idx + 1;
                        newUrls.put(idx, url);
                        String replacement = "URI=\"" + localBase(port) + "/ttv/" + session.id
                                + "/media/" + idx + ".m3u8\"";
                        um.appendReplacement(sb, Matcher.quoteReplacement(replacement));
                    }
                }
                um.appendTail(sb);
                out.append(sb.toString());
            }
            if (cr) out.append('\r');
            if (i < lines.length - 1) out.append('\n');
        }
        synchronized (session) {
            session.primaryMediaUrls.clear();
            session.primaryMediaUrls.putAll(newUrls);
        }
        return out.toString();
    }

    private static int primaryMediaIndex(String url, Map<Integer, String> urls, int nextAuto) {
        try {
            URL u = new URL(url);
            String path = u.getPath();
            if (path != null) {
                Matcher m = PRIMARY_MEDIA_PATH.matcher(path);
                if (m.matches()) return parseIntSafe(m.group(1), nextAuto);
            }
        } catch (Throwable ignored) {
        }
        int idx = Math.max(0, nextAuto);
        while (urls.containsKey(idx)) idx++;
        return idx;
    }

    private static boolean isPrimaryServerUrl(String url) {
        if (url == null) return false;
        try {
            URL u = new URL(url);
            URL serverUrl = new URL(TwitchTurboProxy.primaryServerUrl());
            String host = u.getHost();
            String serverHost = serverUrl.getHost();
            return host != null && serverHost != null && host.equalsIgnoreCase(serverHost);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static FetchOutcome fetchMaster(Session session) {
        FetchResult res = fetchTwitch(session.masterUrl, true, false, null, null);
        boolean usedOriginal = res.code == 200 && res.text != null;
        if (!usedOriginal) {
            // The app's signed URL may have expired; fetch a fresh master with our own token.
            String ownUrl = buildUsherUrl(session.channel, "site", "h264", true);
            if (ownUrl != null) {
                res = fetchTwitch(ownUrl, true, false, null, null);
            }
        }
        if (res.code != 200 || res.text == null) return new FetchOutcome(null, res.viaHost);
        String scrubbed = scrub(res.text);
        String rewritten = rewriteMaster(session, scrubbed);
        return new FetchOutcome(rewritten, res.viaHost);
    }

    // ---------------------------------------------------------------------
    // VAFT v6.1 on-device swap: master playlist handling
    // ---------------------------------------------------------------------

    private static FetchResult directFetch(String url, boolean post, String body, Map<String, String> headers) {
        if (!isTwitchUrl(url)) return new FetchResult(0, null, null);
        return httpRequest(url, Proxy.NO_PROXY, post, body, headers);
    }

    private static String vaftCodecs(Session session) {
        // The player's usher URL carries its supported_codecs query value (possibly percent-encoded).
        // Decode once here; openSession/buildUsherUrl then encode it again when building their URLs.
        String codecs = TwitchTurboProxy.codecsFromUsherUrl(session.masterUrl);
        if (!codecs.isEmpty()) {
            codecs = TwitchTurboProxy.decodeQueryValue(codecs);
        }
        return codecs == null || codecs.isEmpty() ? "h264" : codecs;
    }

    private static boolean looksLikeMaster(String text) {
        if (text == null) return false;
        String trimmed = text.trim();
        return trimmed.startsWith("#EXTM3U") && trimmed.contains("#EXT-X-STREAM-INF");
    }

    private static boolean usableMaster(FetchResult res) {
        return res != null && res.code == 200 && res.text != null && looksLikeMaster(res.text);
    }

    private static FetchResult fetchVaftMasterRaw(Session session, String codecs) {
        // Upstream fetches Twitch directly (credentials omitted, no third-party proxy).
        FetchResult res = directFetch(session.masterUrl, false, null, null);
        if (!usableMaster(res)) {
            // The app's signed URL may have expired; fetch a fresh master with our own token.
            String ownUrl = buildUsherUrl(session.channel, "site", codecs, true);
            if (ownUrl != null) res = directFetch(ownUrl, false, null, null);
        }
        if (!usableMaster(res)) {
            // Network fallback through the existing relay transport.
            res = fetchTwitch(session.masterUrl, true, false, null, null);
        }
        return res;
    }

    private static FetchOutcome fetchMasterVaft(Session session) {
        String codecs = vaftCodecs(session);
        FetchResult res = fetchVaftMasterRaw(session, codecs);
        if (!usableMaster(res)) return new FetchOutcome(null, res != null ? res.viaHost : null);
        String rewritten = rewriteMaster(session, scrub(res.text));
        // A master playlist starts a new player session: its segment numbers start over with it.
        TwitchVaftSwap.noteMaster(session, codecs);
        return new FetchOutcome(rewritten, res.viaHost);
    }

    /** Keeps old variant indexes pointing at the same quality after the master was refreshed. */
    private static void alignVaftVariants(Session session, List<TwitchVaftSwap.Variant> old) {
        if (old == null || old.isEmpty()) return;
        synchronized (session) {
            List<TwitchVaftSwap.Variant> fresh = new ArrayList<>(session.vaftVariants);
            if (fresh.isEmpty()) return;
            List<TwitchVaftSwap.Variant> aligned = new ArrayList<>(old.size());
            for (int i = 0; i < old.size(); i++) {
                TwitchVaftSwap.Variant want = old.get(i);
                TwitchVaftSwap.Variant pick = want != null
                        ? TwitchVaftSwap.pickVariant(fresh, want) : null;
                if (pick == null && i < fresh.size()) pick = fresh.get(i);
                aligned.add(pick);
            }
            session.vaftVariants.clear();
            session.vaftVariants.addAll(aligned);
        }
    }

    /** Refreshes the variant URLs without resetting the swap timeline (media URL expiry). */
    static void refreshMasterVaft(Session session) {
        try {
            List<TwitchVaftSwap.Variant> old;
            synchronized (session) {
                old = new ArrayList<>(session.vaftVariants);
            }
            String codecs = vaftCodecs(session);
            FetchResult res = fetchVaftMasterRaw(session, codecs);
            if (!usableMaster(res)) return;
            rewriteMaster(session, scrub(res.text));
            alignVaftVariants(session, old);
        } catch (Throwable ignored) {
        }
    }

    private static String rewriteMaster(Session session, String body) {
        String[] lines = body.split("\n", -1);
        List<String> newUrls = new ArrayList<>();
        List<String> newCodecs = new ArrayList<>();
        List<TwitchVaftSwap.Variant> newVaft = new ArrayList<>();
        String pendingCodec = "";
        String pendingStreamInf = null;
        int port = server != null ? server.port : 0;
        StringBuilder out = new StringBuilder(body.length() + 256);
        for (int i = 0; i < lines.length; i++) {
            String raw = lines[i];
            String line = raw.endsWith("\r") ? raw.substring(0, raw.length() - 1) : raw;
            boolean cr = raw.endsWith("\r");
            String trimmed = line.trim();
            if (line.startsWith("#EXT-X-STREAM-INF:")) {
                Matcher cm = CODECS_PATTERN.matcher(line);
                pendingCodec = cm.find() ? cm.group(1) : "";
                pendingStreamInf = line;
                out.append(line);
            } else if (!trimmed.isEmpty() && !trimmed.startsWith("#")
                    && (trimmed.startsWith("https://") || trimmed.startsWith("http://"))) {
                int idx = addMediaUrl(newUrls, trimmed);
                if (newCodecs.size() <= idx) {
                    while (newCodecs.size() <= idx) newCodecs.add("");
                    newCodecs.set(idx, pendingCodec);
                }
                while (newVaft.size() <= idx) newVaft.add(null);
                TwitchVaftSwap.Variant variant = TwitchVaftSwap.variantFromStreamInf(trimmed, pendingStreamInf);
                if (variant == null) variant = new TwitchVaftSwap.Variant(trimmed, 0, 0, "", pendingCodec);
                newVaft.set(idx, variant);
                pendingCodec = "";
                pendingStreamInf = null;
                out.append(localBase(port)).append("/ttv/").append(session.id)
                        .append("/media/").append(idx).append(".m3u8");
            } else {
                Matcher um = URI_ATTR_PATTERN.matcher(line);
                StringBuffer sb = new StringBuffer();
                while (um.find()) {
                    String url = um.group(1);
                    if (isTwitchUrl(url)) {
                        int idx = addMediaUrl(newUrls, url);
                        while (newCodecs.size() <= idx) newCodecs.add("");
                        while (newVaft.size() <= idx) newVaft.add(null);
                        if (newVaft.get(idx) == null) {
                            newVaft.set(idx, new TwitchVaftSwap.Variant(url, 0, 0, "", ""));
                        }
                        String replacement = "URI=\"" + localBase(port) + "/ttv/" + session.id
                                + "/media/" + idx + ".m3u8\"";
                        um.appendReplacement(sb, Matcher.quoteReplacement(replacement));
                    }
                }
                um.appendTail(sb);
                out.append(sb.toString());
            }
            if (cr) out.append('\r');
            if (i < lines.length - 1) out.append('\n');
        }
        synchronized (session) {
            session.mediaUrls.clear();
            session.mediaUrls.addAll(newUrls);
            session.variantCodecs.clear();
            session.variantCodecs.addAll(newCodecs);
            session.vaftVariants.clear();
            for (int i = 0; i < newUrls.size(); i++) {
                TwitchVaftSwap.Variant v = i < newVaft.size() ? newVaft.get(i) : null;
                if (v == null) v = new TwitchVaftSwap.Variant(newUrls.get(i), 0, 0, "", "");
                session.vaftVariants.add(v);
            }
            session.swaps.clear();
        }
        return out.toString();
    }

    private static int addMediaUrl(List<String> urls, String url) {
        int existing = urls.indexOf(url);
        if (existing >= 0) return existing;
        urls.add(url);
        return urls.size() - 1;
    }

    private static String fetchAltMedia(Session session, int index) {
        if (index < 0) return null;
        String mediaUrl = null;
        String codec = "";
        synchronized (session) {
            if (index < session.mediaUrls.size()) {
                mediaUrl = session.mediaUrls.get(index);
                codec = index < session.variantCodecs.size() ? session.variantCodecs.get(index) : "";
            }
        }
        if (mediaUrl == null) {
            fetchMaster(session);
            synchronized (session) {
                if (index >= session.mediaUrls.size()) return null;
                mediaUrl = session.mediaUrls.get(index);
                codec = index < session.variantCodecs.size() ? session.variantCodecs.get(index) : "";
            }
        }
        FetchResult res = fetchTwitch(mediaUrl, true, false, null, null);
        if (res.code != 200 || res.text == null) {
            // Media playlist URLs expire too; refresh the master once and retry.
            fetchMaster(session);
            synchronized (session) {
                if (index >= session.mediaUrls.size()) return null;
                mediaUrl = session.mediaUrls.get(index);
                codec = index < session.variantCodecs.size() ? session.variantCodecs.get(index) : "";
            }
            res = fetchTwitch(mediaUrl, true, false, null, null);
            if (res.code != 200 || res.text == null) return null;
        }
        return processAltPlaylist(session, index, codec, res.text, session.guard);
    }

    private static String processAltPlaylist(Session session, int index, String codec, String rawText,
                                             boolean strict) {
        String text = scrub(rawText);
        String lowerCodec = codec == null ? "" : codec.toLowerCase(Locale.ROOT);
        boolean videoCodec = lowerCodec.isEmpty()
                || lowerCodec.startsWith("avc1")
                || lowerCodec.startsWith("hev1")
                || lowerCodec.startsWith("hvc1")
                || lowerCodec.startsWith("av01");
        ParsedMedia site = parseMedia(text);
        SwapState state;
        synchronized (session) {
            state = session.swaps.get(index);
            if (state == null) {
                state = new SwapState();
                session.swaps.put(index, state);
            }
        }
        synchronized (state) {
            if (!videoCodec || site.segments.isEmpty()) {
                if (!strict) return text;
                if (isMediaPlaylist(text) && !hasAdSignals(text)) {
                    state.lastSafe = text;
                    rememberServed(session, index, text);
                    return text;
                }
                return strictFallback(session, index, state, site, text);
            }
            ParsedMedia pbp = null;
            if (hasAd(site)) {
                String pbpText = getPbp(session.channel);
                if (pbpText != null) pbp = parseMedia(pbpText);
            }
            String out = blockAds(state, site, pbp, !strict);
            if (out != null && !(strict && hasAdSignals(out))) {
                state.lastSafe = out;
                if (strict) rememberServed(session, index, out);
                return out;
            }
            if (!strict) return out != null ? out : text;
            if (out == null && isMediaPlaylist(text) && !hasAdSignals(text)) {
                // Clean playlist before any swap has been needed (state.aligner is created lazily):
                // pass it through untouched and remember it as the last clean playlist.
                state.lastSafe = text;
                rememberServed(session, index, text);
                return text;
            }
            // Strict (ad guard) mode: never hand an ad-carrying playlist to the player. Serve the
            // last clean playlist until the on-device swap succeeds or the break ends.
            return strictFallback(session, index, state, site, text);
        }
    }

    private static void rememberServed(Session session, int index, String text) {
        synchronized (session) {
            session.lastServed.put(index, text);
        }
    }

    private static String strictFallback(Session session, int index, SwapState state, ParsedMedia site,
                                         String upstreamText) {
        if (state != null && state.lastSafe != null) return state.lastSafe;
        String last = lastServedFor(session, index);
        if (last != null) return last;
        // Nothing clean has been served yet for this variant (e.g. a preroll right at the start).
        // Returning an empty live playlist makes the Twitch player report that the stream ended, so
        // let the upstream playlist through this once (the ad stays this time, playback continues).
        if (upstreamText != null && isMediaPlaylist(upstreamText)) return upstreamText;
        int td = site != null && site.targetDuration != null ? site.targetDuration : 6;
        int seq = site != null ? Math.max(0, site.mediaSeq) : 0;
        return "#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:" + td
                + "\n#EXT-X-MEDIA-SEQUENCE:" + seq + "\n";
    }

    // ---------------------------------------------------------------------
    // Fallback HTTP proxy transport
    // ---------------------------------------------------------------------

    private static final class FetchResult {
        final int code;
        final String text;
        final String viaHost;

        FetchResult(int code, String text, String viaHost) {
            this.code = code;
            this.text = text;
            this.viaHost = viaHost;
        }
    }

    private static FetchResult fetchTwitch(String url, boolean allowProxy, boolean post, String body,
                                           Map<String, String> extraHeaders) {
        if (!isTwitchUrl(url)) return new FetchResult(0, null, null);
        boolean tryProxy = allowProxy && TwitchTurboProxy.shouldAttemptFallbackProxy();
        if (tryProxy) {
            int start = preferredProxyHostIndex;
            for (int offset = 0; offset < PROXY_HOSTS.length; offset++) {
                int idx = (start + offset) % PROXY_HOSTS.length;
                String host = PROXY_HOSTS[idx];
                long begin = System.currentTimeMillis();
                FetchResult result = httpRequest(url, new Proxy(Proxy.Type.HTTP,
                        new InetSocketAddress(host, PROXY_PORT)), post, body, extraHeaders);
                if (result.code > 0) {
                    long latency = Math.max(1L, System.currentTimeMillis() - begin);
                    preferredProxyHostIndex = idx;
                    TwitchTurboProxy.reportFallbackProxy(true, latency, host + ":" + PROXY_PORT, result.code);
                    return new FetchResult(result.code, result.text, host + ":" + PROXY_PORT);
                }
            }
            TwitchTurboProxy.reportFallbackProxy(false, -1L, null, 0);
        }
        FetchResult direct = httpRequest(url, Proxy.NO_PROXY, post, body, extraHeaders);
        return new FetchResult(direct.code, direct.text, null);
    }

    private static FetchResult httpRequest(String url, Proxy proxy, boolean post, String body,
                                           Map<String, String> extraHeaders) {
        HttpURLConnection conn = null;
        try {
            URL u = new URL(url);
            conn = (HttpURLConnection) u.openConnection(proxy);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setUseCaches(false);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setRequestProperty("Accept", "*/*");
            conn.setRequestProperty("Accept-Encoding", "identity");
            if (extraHeaders != null) {
                for (Map.Entry<String, String> entry : extraHeaders.entrySet()) {
                    conn.setRequestProperty(entry.getKey(), entry.getValue());
                }
            }
            if (post) {
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");
                byte[] payload = body == null ? new byte[0] : body.getBytes(StandardCharsets.UTF_8);
                conn.setFixedLengthStreamingMode(payload.length);
                OutputStream out = conn.getOutputStream();
                out.write(payload);
                out.close();
            } else {
                conn.setRequestMethod("GET");
            }
            int code = conn.getResponseCode();
            InputStream in = null;
            try {
                in = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
                String text = in != null ? readAll(in) : "";
                return new FetchResult(code, text, null);
            } finally {
                if (in != null) {
                    try {
                        in.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable ignored) {
            return new FetchResult(0, null, null);
        } finally {
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static String readAll(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder(4096);
        InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8);
        char[] buf = new char[4096];
        int n;
        while ((n = reader.read(buf)) > 0) {
            sb.append(buf, 0, n);
        }
        return sb.toString();
    }

    private static boolean isTwitchUrl(String url) {
        if (url == null) return false;
        try {
            URL u = new URL(url);
            if (!"https".equalsIgnoreCase(u.getProtocol())) return false;
            String host = u.getHost();
            if (host == null) return false;
            host = host.toLowerCase(Locale.ROOT);
            return host.endsWith(".ttvnw.net") || host.endsWith(".twitch.tv")
                    || "ttvnw.net".equals(host) || "twitch.tv".equals(host);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String scrub(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        String[] lines = text.replace("\u0000", "").split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String raw = lines[i];
            String check = raw.endsWith("\r") ? raw.substring(0, raw.length() - 1) : raw;
            if (check.toLowerCase(Locale.ROOT).contains("user-ip")) continue;
            if (check.startsWith("#EXT-X-DATERANGE:") && check.contains("CLASS=\"twitch-maf-ad\"")) continue;
            sb.append(raw);
            if (i < lines.length - 1) sb.append('\n');
        }
        return sb.toString();
    }

    // ---------------------------------------------------------------------
    // Token / picture-by-picture feed
    // ---------------------------------------------------------------------

    private static final class PlaybackToken {
        final String value;
        final String signature;
        final long expiresAt;

        PlaybackToken(String value, String signature, long expiresAt) {
            this.value = value;
            this.signature = signature;
            this.expiresAt = expiresAt;
        }
    }

    private static PlaybackToken requestToken(String channel, String playerType) {
        try {
            JSONObject variables = new JSONObject();
            variables.put("isLive", true);
            variables.put("login", channel);
            variables.put("isVod", false);
            variables.put("vodID", "");
            variables.put("playerType", playerType);
            variables.put("platform", "web");
            JSONObject persisted = new JSONObject();
            persisted.put("version", 1);
            persisted.put("sha256Hash", TOKEN_HASH);
            JSONObject extensions = new JSONObject();
            extensions.put("persistedQuery", persisted);
            JSONObject root = new JSONObject();
            root.put("operationName", "PlaybackAccessToken");
            root.put("variables", variables);
            root.put("extensions", extensions);

            Map<String, String> headers = new HashMap<>();
            headers.put("Client-ID", CLIENT_ID);
            headers.put("Origin", "https://www.twitch.tv");
            headers.put("Referer", "https://www.twitch.tv/");
            FetchResult res = fetchTwitch("https://gql.twitch.tv/gql", true, true, root.toString(), headers);
            if (res.code != 200 || res.text == null) return null;
            JSONObject json = new JSONObject(res.text);
            JSONObject data = json.optJSONObject("data");
            if (data == null) return null;
            JSONObject spat = data.optJSONObject("streamPlaybackAccessToken");
            if (spat == null) return null;
            String value = spat.optString("value", "");
            String signature = spat.optString("signature", "");
            if (value.isEmpty() || signature.isEmpty()) return null;
            long expiresAt = System.currentTimeMillis() + 8L * 60L * 1000L;
            try {
                JSONObject tokenJson = new JSONObject(value);
                long expSec = tokenJson.optLong("expires", 0L);
                if (expSec > 0L) {
                    expiresAt = Math.min(expiresAt, expSec * 1000L - 60_000L);
                }
            } catch (Throwable ignored) {
            }
            return new PlaybackToken(value, signature, expiresAt);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String urlEncode(String s) {
        try {
            return URLEncoder.encode(s == null ? "" : s, "UTF-8");
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String buildUsherUrl(String channel, String playerType, String codecs, boolean allowAudioOnly) {
        PlaybackToken token = requestToken(channel, playerType);
        if (token == null) return null;
        return buildUsherUrlWithToken(channel, playerType, codecs, allowAudioOnly, token);
    }

    private static String buildUsherUrlWithToken(String channel, String playerType, String codecs,
                                                 boolean allowAudioOnly, PlaybackToken token) {
        StringBuilder sb = new StringBuilder();
        sb.append("https://usher.ttvnw.net/api/v2/channel/hls/").append(channel).append(".m3u8?");
        if (allowAudioOnly) sb.append("allow_audio_only=true&");
        sb.append("allow_source=true");
        sb.append("&fast_bread=true");
        sb.append("&p=").append((int) (Math.random() * 10_000_000));
        sb.append("&platform=web");
        sb.append("&player_backend=mediaplayer");
        sb.append("&player_type=").append(urlEncode(playerType));
        sb.append("&playlist_include_framerate=true");
        sb.append("&reassignments_supported=true");
        sb.append("&sig=").append(urlEncode(token.signature));
        sb.append("&token=").append(urlEncode(token.value));
        sb.append("&supported_codecs=").append(urlEncode(codecs));
        sb.append("&transcode_mode=cbr_v1");
        return sb.toString();
    }

    private static final class PbpEntry {
        String url;
        long expiresAt;
        long at;
        String text;
        long failedUntil;
    }

    private static String getPbp(String channel) {
        PbpEntry entry;
        synchronized (PBP_ENTRIES) {
            entry = PBP_ENTRIES.get(channel);
            if (entry == null) {
                entry = new PbpEntry();
                PBP_ENTRIES.put(channel, entry);
            }
        }
        synchronized (entry) {
            long now = System.currentTimeMillis();
            if (entry.failedUntil > now) return null;
            if (entry.text != null && now - entry.at < PBP_MEDIA_MAX_AGE_MS) return entry.text;
            try {
                if (entry.url == null || now >= entry.expiresAt) {
                    PlaybackToken token = requestToken(channel, "picture-by-picture");
                    if (token == null) throw new IOException("no picture-by-picture token");
                    String usherUrl = buildUsherUrlWithToken(channel, "picture-by-picture",
                            "h264", false, token);
                    FetchResult res = fetchTwitch(usherUrl, true, false, null, null);
                    if (res.code != 200 || res.text == null) {
                        throw new IOException("picture-by-picture usher " + res.code);
                    }
                    String best = selectPbpVariant(res.text);
                    if (best == null) throw new IOException("no picture-by-picture variant");
                    entry.url = best;
                    entry.expiresAt = token.expiresAt;
                }
                FetchResult media = fetchTwitch(entry.url, true, false, null, null);
                if (media.code != 200 || media.text == null) {
                    entry.url = null;
                    throw new IOException("picture-by-picture playlist " + media.code);
                }
                entry.text = scrub(media.text);
                entry.at = System.currentTimeMillis();
                return entry.text;
            } catch (Throwable ignored) {
                entry.failedUntil = System.currentTimeMillis() + PBP_FAIL_COOLDOWN_MS;
                entry.text = null;
                return null;
            }
        }
    }

    private static String selectPbpVariant(String master) {
        String[] lines = master.split("\n");
        String best = null;
        int bestHeight = -1;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (!line.startsWith("#EXT-X-STREAM-INF:")) continue;
            String url = i + 1 < lines.length ? lines[i + 1].trim() : "";
            if (!isTwitchUrl(url)) continue;
            Matcher m = RESOLUTION_PATTERN.matcher(line);
            int h = m.find() ? parseIntSafe(m.group(1), 0) : 0;
            if (h > 0 && h <= 360 && h > bestHeight) {
                bestHeight = h;
                best = url;
            }
        }
        return best;
    }

    private static int parseIntSafe(String s, int def) {
        try {
            return Integer.parseInt(s);
        } catch (Throwable ignored) {
            return def;
        }
    }

    // ---------------------------------------------------------------------
    // VAFT-style ad swap (port of adswap.mjs)
    // ---------------------------------------------------------------------

    private static final Set<String> KEEP_RANGES = new HashSet<>();
    static {
        KEEP_RANGES.add("timestamp");
        KEEP_RANGES.add("twitch-session");
        KEEP_RANGES.add("twitch-trigger");
        KEEP_RANGES.add("twitch-assignment");
    }
    private static final double GRANULE_MS = 25.0;
    private static final double COVERED_MS = 150.0;
    private static final int SERVED_KEEP = 150;

    private static final class Segment {
        String url;
        double dur;
        String title;
        Long pdt;
        String pdtRaw;
        boolean disc;
        String map;
        String src;
        Integer seq;
        boolean forceDisc;
    }

    private static final class DateRange {
        String raw;
        String cls;
        String id;
        double dur;
    }

    private static final class ParsedMedia {
        int mediaSeq = 0;
        Integer targetDuration = null;
        String version = null;
        String elapsed = null;
        String total = null;
        final List<Segment> segments = new ArrayList<>();
        final List<DateRange> dateranges = new ArrayList<>();
        final List<String> prefetch = new ArrayList<>();
    }

    private static final class Served {
        final String url;
        final String map;

        Served(String url, String map) {
            this.url = url;
            this.map = map;
        }
    }

    private static final class SwapState {
        Aligner aligner = null;
        Integer sentTo = null;
        Integer discAt = null;
        String lastSafe = null; // last ad-free playlist handed to the player in strict (ad guard) mode
        String lastSource = null; // "site" or "pbp": source of the last segment handed to the player
    }

    private static final class Aligner {
        final Map<Long, Integer> nums = new HashMap<>();
        final Set<Long> dropped = new HashSet<>();
        final LinkedHashMap<Integer, Served> served = new LinkedHashMap<>();
        int next = 0;
        double lastEnd = Double.NEGATIVE_INFINITY;

        long key(long pdt) {
            return Math.round(pdt / GRANULE_MS);
        }

        Long find(Map<Long, Integer> map, long pdt) {
            long k = key(pdt);
            for (long d = 0; d <= 1; d++) {
                if (d == 0) {
                    if (map.containsKey(k)) return k;
                } else {
                    if (map.containsKey(k - d)) return k - d;
                    if (map.containsKey(k + d)) return k + d;
                }
            }
            return null;
        }

        Long findKey(Set<Long> set, long pdt) {
            long k = key(pdt);
            if (set.contains(k)) return k;
            if (set.contains(k - 1)) return k - 1;
            if (set.contains(k + 1)) return k + 1;
            return null;
        }

        void seed(ParsedMedia site) {
            Integer max = null;
            for (int i = 0; i < site.segments.size(); i++) {
                Segment s = site.segments.get(i);
                if (isAdSegment(s) || s.pdt == null) continue;
                int n = site.mediaSeq + i;
                nums.put(key(s.pdt), n);
                lastEnd = Math.max(lastEnd, s.pdt + Math.round(s.dur * 1000.0));
                if (max == null || n > max) max = n;
            }
            next = max == null ? site.mediaSeq : max + 1;
        }

        Integer[] number(List<Segment> segs) {
            Integer[] result = new Integer[segs.size()];
            for (int i = 0; i < segs.size(); i++) {
                Segment s = segs.get(i);
                if (s.pdt == null) {
                    result[i] = null;
                    continue;
                }
                Long hit = find(nums, s.pdt);
                if (hit != null) {
                    result[i] = nums.get(hit);
                    continue;
                }
                if (findKey(dropped, s.pdt) != null) {
                    result[i] = null;
                    continue;
                }
                double end = s.pdt + s.dur * 1000.0;
                if (end - lastEnd < COVERED_MS) {
                    dropped.add(key(s.pdt));
                    result[i] = null;
                    continue;
                }
                int n = next++;
                nums.put(key(s.pdt), n);
                lastEnd = Math.max(lastEnd, end);
                result[i] = n;
            }
            if (nums.size() > 600) {
                double cutoff = lastEnd / GRANULE_MS - 600.0 * 1000.0 / GRANULE_MS;
                Iterator<Long> it = nums.keySet().iterator();
                while (it.hasNext()) {
                    long k = it.next();
                    if (k < cutoff) it.remove();
                }
                Iterator<Long> dit = dropped.iterator();
                while (dit.hasNext()) {
                    long k = dit.next();
                    if (k < cutoff) dit.remove();
                }
            }
            return result;
        }
    }

    private static boolean isAdSegment(Segment s) {
        return s != null && s.title != null && !s.title.isEmpty()
                && !"live".equalsIgnoreCase(s.title);
    }

    private static boolean hasAd(ParsedMedia p) {
        for (Segment s : p.segments) {
            if (isAdSegment(s)) return true;
        }
        return false;
    }

    private static ParsedMedia parseMedia(String text) {
        ParsedMedia out = new ParsedMedia();
        Long pdtRaw = null;
        String map = null;
        Double extinf = null;
        String extinfTitle = null;
        boolean disc = false;
        String[] lines = text.split("\n", -1);
        for (String raw : lines) {
            String l = raw.endsWith("\r") ? raw.substring(0, raw.length() - 1) : raw;
            if (l.startsWith("#EXT-X-MEDIA-SEQUENCE:")) {
                out.mediaSeq = parseIntSafe(l.substring(22).trim(), 0);
            } else if (l.startsWith("#EXT-X-TARGETDURATION:")) {
                int td = parseIntSafe(l.substring(22).trim(), 0);
                out.targetDuration = td > 0 ? td : null;
            } else if (l.startsWith("#EXT-X-VERSION:")) {
                out.version = l.substring(15).trim();
            } else if (l.startsWith("#EXT-X-TWITCH-ELAPSED-SECS:")) {
                out.elapsed = l;
            } else if (l.startsWith("#EXT-X-TWITCH-TOTAL-SECS:")) {
                out.total = l;
            } else if (l.startsWith("#EXT-X-MAP:")) {
                map = l;
            } else if (l.startsWith("#EXT-X-DATERANGE:")) {
                DateRange dr = new DateRange();
                dr.raw = l;
                dr.cls = attr(l, "CLASS=\"", "\"");
                dr.id = attr(l, "ID=\"", "\"");
                dr.dur = parseDoubleSafe(attr(l, "DURATION=", ","), 0.0);
                out.dateranges.add(dr);
            } else if ("#EXT-X-DISCONTINUITY".equals(l)) {
                disc = true;
            } else if (l.startsWith("#EXT-X-PROGRAM-DATE-TIME:")) {
                String s = l.substring(25).trim();
                long parsed = parsePdt(s);
                if (parsed != Long.MIN_VALUE) {
                    pdtRaw = Long.valueOf(parsed);
                } else {
                    pdtRaw = null;
                }
            } else if (l.startsWith("#EXTINF:")) {
                String v = l.substring(8);
                int comma = v.indexOf(',');
                String durPart = comma >= 0 ? v.substring(0, comma) : v;
                extinf = parseDoubleSafe(durPart, 0.0);
                extinfTitle = comma >= 0 ? v.substring(comma + 1) : "";
            } else if (l.startsWith("#EXT-X-TWITCH-PREFETCH:")) {
                out.prefetch.add(l);
            } else if (!l.isEmpty() && !l.startsWith("#") && extinf != null) {
                Segment seg = new Segment();
                seg.url = l;
                seg.dur = extinf;
                seg.title = extinfTitle != null ? extinfTitle : "";
                Segment prev = out.segments.isEmpty() ? null : out.segments.get(out.segments.size() - 1);
                Long pdt;
                String pdtLine = null;
                if (pdtRaw != null) {
                    pdt = pdtRaw;
                    pdtLine = formatPdt(pdtRaw);
                } else if (prev != null && prev.pdt != null) {
                    long est = prev.pdt + Math.round(prev.dur * 1000.0);
                    pdt = est;
                    pdtLine = formatPdt(est);
                } else {
                    pdt = null;
                }
                seg.pdt = pdt;
                seg.pdtRaw = pdtLine;
                seg.disc = disc;
                seg.map = map;
                out.segments.add(seg);
                pdtRaw = null;
                extinf = null;
                extinfTitle = null;
                disc = false;
            }
        }
        return out;
    }

    private static String attr(String line, String start, String end) {
        int i = line.indexOf(start);
        if (i < 0) return "";
        int from = i + start.length();
        int j = line.indexOf(end, from);
        if (j < 0) j = line.length();
        return line.substring(from, j);
    }

    private static double parseDoubleSafe(String s, double def) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Throwable ignored) {
            return def;
        }
    }

    private static long parsePdt(String iso) {
        try {
            return Instant.parse(iso).toEpochMilli();
        } catch (Throwable ignored) {
            return Long.MIN_VALUE;
        }
    }

    private static String formatPdt(long ms) {
        try {
            return java.time.format.DateTimeFormatter.ISO_INSTANT.format(Instant.ofEpochMilli(ms));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static List<Segment> swapAds(ParsedMedia site, ParsedMedia pbp) {
        if (!hasAd(site) || pbp.segments.isEmpty()) return null;
        for (Segment s : site.segments) {
            if (s.pdt == null) return null;
        }
        for (Segment s : pbp.segments) {
            if (s.pdt == null) return null;
        }
        List<Segment> out = new ArrayList<>();
        List<Segment> segs = site.segments;
        int i = 0;
        while (i < segs.size()) {
            if (!isAdSegment(segs.get(i))) {
                Segment copy = copySegment(segs.get(i), "site");
                out.add(copy);
                i++;
                continue;
            }
            int j = i;
            while (j < segs.size() && isAdSegment(segs.get(j))) j++;
            long t0 = segs.get(i).pdt;
            long t1 = segs.get(j - 1).pdt + Math.round(segs.get(j - 1).dur * 1000.0);
            boolean toEdge = j == segs.size();
            for (Segment p : pbp.segments) {
                if (p.pdt + Math.round(p.dur * 1000.0) <= t0 + 50) continue;
                if (!toEdge && p.pdt >= t1 - 50) break;
                out.add(copySegment(p, "pbp"));
            }
            i = j;
        }
        if (out.isEmpty()) return null;
        return out;
    }

    private static Segment copySegment(Segment s, String src) {
        Segment c = new Segment();
        c.url = s.url;
        c.dur = s.dur;
        c.title = s.title;
        c.pdt = s.pdt;
        c.pdtRaw = s.pdtRaw;
        c.disc = s.disc;
        c.map = s.map;
        c.src = src;
        return c;
    }

    private static void markSent(SwapState state, ParsedMedia site) {
        int sent = site.mediaSeq + site.segments.size();
        state.sentTo = state.sentTo == null ? sent : Math.max(state.sentTo, sent);
    }

    private static String blockAds(SwapState state, ParsedMedia site, ParsedMedia pbp,
                                   boolean advanceOnFailure) {
        if (site.segments.isEmpty()) return null;
        boolean ad = hasAd(site);
        if (!ad && state.aligner == null) return null;
        List<Segment> merged = (ad && pbp != null) ? swapAds(site, pbp) : null;
        if (ad && merged == null) {
            // Non-strict mode serves the untouched playlist, so the player receives these numbers
            // and later swaps must continue after them. In strict mode nothing was served: keep
            // numbering continuous so the player can resume cleanly after the break.
            if (advanceOnFailure) markSent(state, site);
            return null;
        }
        // Lazily create aligner state.
        if (state.aligner == null) {
            state.aligner = new Aligner();
            state.aligner.seed(site);
        }
        if (state.sentTo != null) {
            state.aligner.next = Math.max(state.aligner.next, state.sentTo);
            state.discAt = state.aligner.next;
            state.sentTo = null;
        } else {
            state.discAt = null;
        }
        List<Segment> list = new ArrayList<>();
        if (merged != null) {
            list.addAll(merged);
        } else {
            for (Segment s : site.segments) list.add(copySegment(s, "site"));
        }
        Integer[] nums = state.aligner.number(list);
        List<Segment> numbered = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            if (nums[i] == null) continue;
            Segment s = list.get(i);
            s.seq = nums[i];
            s.forceDisc = state.discAt != null && nums[i].intValue() == state.discAt.intValue();
            numbered.add(s);
        }
        if (numbered.isEmpty()) {
            if (advanceOnFailure) markSent(state, site);
            return null;
        }
        // Mark a source switch that happens across a playlist boundary (e.g. the first new
        // segment after switching from the live stream to the picture-by-picture feed).
        String firstSrc = numbered.get(0).src;
        if (firstSrc != null && state.lastSource != null && !state.lastSource.equals(firstSrc)
                && !state.aligner.served.containsKey(numbered.get(0).seq)) {
            numbered.get(0).forceDisc = true;
        }
        state.lastSource = numbered.get(numbered.size() - 1).src;
        for (Segment s : numbered) {
            Served first = state.aligner.served.get(s.seq);
            if (first != null) {
                s.url = first.url;
                s.map = first.map;
            } else {
                state.aligner.served.put(s.seq, new Served(s.url, s.map));
            }
        }
        Iterator<Map.Entry<Integer, Served>> it = state.aligner.served.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Served> e = it.next();
            if (e.getKey() < state.aligner.next - SERVED_KEEP) it.remove();
            else break;
        }
        String text = render(site, pbp, numbered);
        if (text == null) {
            if (advanceOnFailure) markSent(state, site);
            return null;
        }
        return text;
    }

    private static String render(ParsedMedia site, ParsedMedia pbp, List<Segment> segs) {
        int from = 0;
        for (int i = 1; i < segs.size(); i++) {
            if (segs.get(i).seq != segs.get(i - 1).seq + 1) from = i;
        }
        List<Segment> list = segs.subList(from, segs.size());
        if (list.isEmpty()) return null;
        int td = Math.max(site.targetDuration != null ? site.targetDuration : 0,
                pbp != null && pbp.targetDuration != null ? pbp.targetDuration : 0);
        for (Segment s : list) {
            td = Math.max(td, (int) Math.ceil(s.dur));
        }
        List<String> lines = new ArrayList<>();
        lines.add("#EXTM3U");
        lines.add("#EXT-X-VERSION:" + (site.version != null ? site.version : "3"));
        lines.add("#EXT-X-TARGETDURATION:" + td);
        lines.add("#EXT-X-MEDIA-SEQUENCE:" + list.get(0).seq);
        lines.add("#EXT-X-TWITCH-LIVE-SEQUENCE:" + list.get(0).seq);
        if (site.elapsed != null) lines.add(site.elapsed);
        if (site.total != null) lines.add(site.total);
        for (DateRange r : site.dateranges) {
            if (KEEP_RANGES.contains(r.cls)) lines.add(r.raw);
        }
        String curMap = null;
        for (int i = 0; i < list.size(); i++) {
            Segment s = list.get(i);
            Segment prev = i > 0 ? list.get(i - 1) : null;
            boolean switched = i > 0 && prev != null && (
                    (s.src != null && !s.src.equals(prev.src))
                            || (s.pdt != null && prev.pdt != null
                            && s.pdt - (prev.pdt + prev.dur * 1000.0) > 300.0));
            if (switched || s.forceDisc || (i == 0 && s.disc && "site".equals(s.src))) {
                lines.add("#EXT-X-DISCONTINUITY");
            }
            if (s.map != null && !s.map.equals(curMap)) {
                lines.add(s.map);
                curMap = s.map;
            }
            if (s.pdtRaw != null) lines.add("#EXT-X-PROGRAM-DATE-TIME:" + s.pdtRaw);
            lines.add("#EXTINF:" + String.format(Locale.US, "%.3f", s.dur) + ","
                    + (s.title != null ? s.title : ""));
            lines.add(s.url);
        }
        Segment last = list.get(list.size() - 1);
        List<String> prefetch = "pbp".equals(last.src) && pbp != null ? pbp.prefetch : site.prefetch;
        lines.addAll(prefetch);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(lines.get(i));
        }
        sb.append('\n');
        return sb.toString();
    }
}
