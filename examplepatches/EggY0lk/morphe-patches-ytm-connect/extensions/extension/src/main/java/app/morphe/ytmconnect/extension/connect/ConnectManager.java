package app.morphe.ytmconnect.extension.connect;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * YouTube Music Connect client (remote half).
 * Discovers Pear Desktop hosts on the LAN via UDP {@code connect-announce} broadcasts (port 47409),
 * then controls playback through Pear Desktop's API server plugin's HTTP API
 * ({@code http://<host>:<port>/api/v1/*}). Player state is polled over HTTP
 * (1s while playing, 5s while paused).
 */
public class ConnectManager {

    private static final String TAG = "ConnectManager";
    private static final int DISCOVER_PORT = 47409;
    private static final int DEFAULT_PORT = 26538;
    private static final long POLL_INTERVAL_PLAYING_MS = 1_000;
    private static final long POLL_INTERVAL_PAUSED_MS = 5_000;

    private static final String PREFS_NAME = "app.morphe.ytmconnect.prefs";
    private static final String KEY_HOST = "connect_host";
    private static final String KEY_PORT = "connect_port";
    private static final String KEY_CLIENT_ID = "client_id";
    private static final String KEY_LAST_DEVICE_ID = "last_device_id";
    private static final String KEY_LAST_DEVICE_NAME = "last_device_name";
    private static final String KEY_LAST_HOST = "last_host";
    private static final String KEY_LAST_PORT = "last_port";

    private static final long RECONNECT_BASE_MS = 1_000;
    private static final long RECONNECT_MAX_MS = 30_000;
    private static final int RECONNECT_JITTER_MS = 1_000;
    private static final int MAX_RECONNECT_ATTEMPTS = 3;

    private final Context context;
    private final SharedPreferences prefs;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final CopyOnWriteArrayList<Listener> listeners = new CopyOnWriteArrayList<>();

    private DatagramSocket discoverSocket;
    private boolean discovering = false;

    private String connectedDeviceId;
    private String connectedHost;
    private int connectedPort = DEFAULT_PORT;
    private String bearerToken;

    private volatile boolean pollerRunning = false;
    private Thread pollerThread;
    private volatile PlayerState lastState;

    private volatile boolean reconnecting = false;
    private int reconnectAttempt = 0;
    private volatile long reconnectNextRetryMillis = 0L;
    private boolean expectingClose = false;

    private String[] connectCandidateHosts;
    private int connectCandidateIndex;
    private String connectPendingDeviceId;
    private String connectPendingName;
    private int connectPendingPort;

    private Runnable reconnectCountdown;

    public interface Listener {
        void onDeviceFound(String deviceId, String name, String host, int port);
        void onDeviceLost(String deviceId);
        void onConnecting(String host);
        void onConnected(String deviceId);
        void onDisconnected();
        default void onReconnecting(int secondsRemaining) {}
        void onError(String message);
        void onState(PlayerState state);
        void onPositionChanged(int position);
        void onVolumeChanged(int volume, boolean muted);
        void onRepeatChanged(String mode);
        void onShuffleChanged(boolean enabled);
        void onVideoChanged(PlayerState.Song song);
    }

    public static class PlayerState {
        public Song song;
        public boolean isPlaying;
        public int position;
        public int volume;
        public boolean muted;
        public String repeat;
        public boolean shuffle;

        public static class Song {
            public String videoId;
            public String title;
            public String artist;
            public String thumbnail;
            public Integer duration;
        }
    }

    public static class LastDevice {
        public final String deviceId;
        public final String name;
        public final String host;
        public final int port;

        public LastDevice(String deviceId, String name, String host, int port) {
            this.deviceId = deviceId;
            this.name = name;
            this.host = host;
            this.port = port;
        }
    }

    public ConnectManager(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public synchronized String getClientId() {
        String cid = prefs.getString(KEY_CLIENT_ID, null);
        if (cid == null) {
            cid = UUID.randomUUID().toString();
            prefs.edit().putString(KEY_CLIENT_ID, cid).apply();
        }
        return cid;
    }

    public synchronized void saveLastDevice(String deviceId, String name, String host, int port) {
        prefs.edit()
                .putString(KEY_LAST_DEVICE_ID, deviceId)
                .putString(KEY_LAST_DEVICE_NAME, name != null ? name : "")
                .putString(KEY_LAST_HOST, host)
                .putInt(KEY_LAST_PORT, port)
                .apply();
    }

    public synchronized LastDevice getLastDevice() {
        String deviceId = prefs.getString(KEY_LAST_DEVICE_ID, null);
        if (deviceId == null) return null;
        String name = prefs.getString(KEY_LAST_DEVICE_NAME, null);
        String host = prefs.getString(KEY_LAST_HOST, null);
        int port = prefs.getInt(KEY_LAST_PORT, DEFAULT_PORT);
        return new LastDevice(deviceId, name, host, port);
    }

    public synchronized void clearLastDevice() {
        prefs.edit()
                .remove(KEY_LAST_DEVICE_ID)
                .remove(KEY_LAST_DEVICE_NAME)
                .remove(KEY_LAST_HOST)
                .remove(KEY_LAST_PORT)
                .apply();
    }

    public boolean hasLastDevice() {
        return prefs.contains(KEY_LAST_DEVICE_ID);
    }

    public synchronized void connectLastDevice() {
        LastDevice ld = getLastDevice();
        if (ld == null) return;
        if (bearerToken != null && ld.host.equals(connectedHost)) return;
        connect(ld.deviceId, ld.host, ld.port);
    }

    public String getSavedHost() {
        return prefs.getString(KEY_HOST, null);
    }

    public int getSavedPort() {
        return prefs.getInt(KEY_PORT, DEFAULT_PORT);
    }

    public synchronized void setHostPort(String host, int port) {
        prefs.edit().putString(KEY_HOST, host).putInt(KEY_PORT, port).apply();
    }

    public void addListener(Listener l) { listeners.add(l); }
    public void removeListener(Listener l) { listeners.remove(l); }

    public synchronized String connectedHost() { return connectedHost; }
    public boolean isReconnecting() { return reconnecting; }
    public int reconnectSecondsRemaining() {
        if (!reconnecting) return 0;
        long remaining = reconnectNextRetryMillis - System.currentTimeMillis();
        return remaining > 0 ? (int) ((remaining + 999) / 1000) : 0;
    }

    public synchronized void connect(String host, int port) {
        connect("manual:" + host, host, port);
    }

    public synchronized void connect(String deviceId, String host, int port) {
        stopReconnect();
        expectingClose = false;
        disconnectInner();
        connectedHost = host;
        connectedPort = port;
        connectedDeviceId = deviceId;
        bearerToken = null;
        lastState = null;
        final String connectHost = host;
        final int connectPort = port;
        final String connectDeviceId = deviceId;
        final String connectName = connectPendingName;

        main.post(() -> {
            for (Listener l : listeners) l.onConnecting(connectHost);
        });

        new Thread(() -> {
            try {
                checkStillConnecting(connectHost);
                String token = authenticate(connectDeviceId);
                checkStillConnecting(connectHost);
                bearerToken = token;
                PlayerState initial = pollStateAndDispatch();
                checkStillConnecting(connectHost);
                saveLastDevice(connectedDeviceId,
                        connectName != null ? connectName : "",
                        connectedHost, connectedPort);
                if (connectCandidateHosts != null) {
                    connectCandidateHosts = null;
                    connectPendingDeviceId = null;
                    connectPendingName = null;
                }
                discoveryConnecting = false;
                startPoller();
                main.post(() -> {
                    for (Listener l : listeners) l.onConnected(connectDeviceId);
                });
            } catch (Exception e) {
                Log.e(TAG, "connect failed", e);
                main.post(() -> {
                    if (expectingClose || connectedHost == null) return;
                    if (connectCandidateHosts != null) {
                        attemptNextConnectCandidate();
                        return;
                    }
                    // Only schedule reconnect for manually initiated connections,
                    // not for discovery-triggered attempts (those may be unreachable subnets).
                    if (discoveryConnecting) {
                        discoveryConnecting = false;
                        return;
                    }
                    disconnectInner();
                    connectedHost = null;
                    connectedDeviceId = null;
                    bearerToken = null;
                    for (Listener l : listeners) l.onError("connect: " + e.getMessage());
                    scheduleReconnect();
                });
            }
        }, "ConnectHttp").start();
    }

    public synchronized void disconnect() {
        expectingClose = true;
        stopReconnect();
        stopPoller();
        disconnectInner();
        connectedHost = null;
        connectedDeviceId = null;
        bearerToken = null;
        connectCandidateHosts = null;
        connectPendingDeviceId = null;
        connectPendingName = null;
        main.post(() -> {
            for (Listener l : listeners) l.onDisconnected();
        });
    }

    public synchronized void destroy() {
        disconnect();
        stopDiscovery();
    }

    private void disconnectInner() {
        stopPoller();
        connectedHost = null;
        connectedDeviceId = null;
        bearerToken = null;
        lastState = null;
    }

    private volatile boolean discoveryConnecting = false;

    /** Returns true if the IPv4 address is a private/local LAN address (not Tailscale/CGNAT/VPN). */
    private static boolean isLocalSubnet(String host) {
        if (host == null || host.isEmpty()) return false;
        // Exclude Tailscale CGNAT range 100.64.0.0/10
        if (host.startsWith("100.")) {
            try {
                int second = Integer.parseInt(host.split("\\.")[1]);
                if (second >= 64 && second <= 127) return false;
            } catch (NumberFormatException ignored) {}
        }
        // Accept private ranges: 10.x.x.x, 172.16-31.x.x, 192.168.x.x, localhost
        return host.startsWith("10.")
            || host.startsWith("192.168.")
            || host.startsWith("127.")
            || (host.startsWith("172.") && is172Range(host))
            || host.startsWith("0.0.0.0");
    }

    private static boolean is172Range(String host) {
        String[] parts = host.split("\\.");
        if (parts.length < 2) return false;
        try {
            int second = Integer.parseInt(parts[1]);
            return second >= 16 && second <= 31;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static void addConnectCandidate(List<String> candidates, String host) {
        if (host == null || host.isEmpty() || candidates.contains(host)) return;
        if (!isLocalSubnet(host)) return;
        candidates.add(host);
    }

    private synchronized void attemptNextConnectCandidate() {
        if (connectCandidateHosts == null || connectCandidateIndex >= connectCandidateHosts.length) {
            connectCandidateHosts = null;
            connectCandidateIndex = 0;
            connectPendingDeviceId = null;
            connectPendingName = null;
            discoveryConnecting = false;
            // All candidates failed - fall back to reconnect timer
            scheduleReconnect();
            return;
        }
        String host = connectCandidateHosts[connectCandidateIndex++];
        connect(connectPendingDeviceId, host, connectPendingPort);
    }

    private synchronized void startPoller() {
        if (pollerRunning) return;
        pollerRunning = true;
        pollerThread = new Thread(() -> {
            while (pollerRunning) {
                try {
                    pollStateAndDispatch();
                } catch (Exception e) {
                    main.post(() -> {
                        if (!pollerRunning || expectingClose || connectedHost == null) return;
                        stopPoller();
                        disconnectInner();
                        connectedHost = null;
                        connectedDeviceId = null;
                        bearerToken = null;
                        for (Listener l : listeners) l.onDisconnected();
                        scheduleReconnect();
                    });
                    return;
                }
                long interval = (lastState != null && lastState.isPlaying)
                        ? POLL_INTERVAL_PLAYING_MS : POLL_INTERVAL_PAUSED_MS;
                long end = System.currentTimeMillis() + interval;
                while (pollerRunning && System.currentTimeMillis() < end) {
                    try { Thread.sleep(200); } catch (InterruptedException e) { return; }
                }
            }
        }, "ConnectPoller");
        pollerThread.start();
    }

    private synchronized void stopPoller() {
        pollerRunning = false;
        if (pollerThread != null) {
            pollerThread.interrupt();
            pollerThread = null;
        }
    }

    private PlayerState pollStateAndDispatch() throws Exception {
        String base = String.format("http://%s:%d/api/v1", connectedHost, connectedPort);
        PlayerState.Song song = null;
        boolean isPlaying = false;
        int position = 0;
        String songBody = httpGet(base + "/song");
        JSONObject songJson = parseJsonLenient(songBody);
        if (songJson != null) {
            song = parseSong(songJson);
            isPlaying = !songJson.optBoolean("isPaused", true);
            position = songJson.optInt("elapsedSeconds", 0);
        }
        int volume = 100;
        boolean muted = false;
        String volBody = httpGet(base + "/volume");
        JSONObject volJson = parseJsonLenient(volBody);
        if (volJson != null) {
            volume = (int) Math.round(volJson.optDouble("state", 100));
            muted = volJson.optBoolean("isMuted", false);
        } else {
            try { volume = Integer.parseInt(volBody.trim()); } catch (NumberFormatException ignored) {}
        }
        String repeat = "NONE";
        String repBody = httpGet(base + "/repeat-mode");
        JSONObject repJson = parseJsonLenient(repBody);
        if (repJson != null) {
            repeat = repJson.optString("mode", "NONE");
        } else {
            repeat = repBody.trim();
        }
        boolean shuffle = false;
        String shufBody = httpGet(base + "/shuffle");
        JSONObject shufJson = parseJsonLenient(shufBody);
        if (shufJson != null) {
            shuffle = shufJson.optBoolean("state", false);
        } else {
            shuffle = Boolean.parseBoolean(shufBody.trim());
        }
        PlayerState state = new PlayerState();
        state.song = song;
        state.isPlaying = isPlaying;
        state.position = position;
        state.volume = volume;
        state.muted = muted;
        state.repeat = repeat;
        state.shuffle = shuffle;
        dispatchStateChanges(state);
        lastState = state;
        return state;
    }

    private void dispatchStateChanges(PlayerState now) {
        PlayerState prev = lastState;
        boolean fullChanged = (prev == null)
                || !sameSong(prev.song, now.song)
                || prev.isPlaying != now.isPlaying
                || prev.position != now.position
                || prev.volume != now.volume
                || prev.muted != now.muted
                || !eq(prev.repeat, now.repeat)
                || prev.shuffle != now.shuffle;
        main.post(() -> {
            if (fullChanged) {
                for (Listener l : listeners) l.onState(now);
            }
            if (prev == null || prev.position != now.position) {
                for (Listener l : listeners) l.onPositionChanged(now.position);
            }
            if (prev == null || prev.volume != now.volume || prev.muted != now.muted) {
                for (Listener l : listeners) l.onVolumeChanged(now.volume, now.muted);
            }
            if (prev == null || !eq(prev.repeat, now.repeat)) {
                for (Listener l : listeners) l.onRepeatChanged(now.repeat);
            }
            if (prev == null || prev.shuffle != now.shuffle) {
                for (Listener l : listeners) l.onShuffleChanged(now.shuffle);
            }
            if (prev == null || !sameSong(prev.song, now.song)) {
                for (Listener l : listeners) l.onVideoChanged(now.song);
            }
        });
    }

    private static boolean sameSong(PlayerState.Song a, PlayerState.Song b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return eq(a.videoId, b.videoId)
                && eq(a.title, b.title)
                && eq(a.artist, b.artist)
                && eq(a.thumbnail, b.thumbnail)
                && eq(a.duration, b.duration);
    }

    private static boolean eq(Object a, Object b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }

    /** Pauses the PC, then runs the next step, so switching apps cannot race the request. */
    public void pauseThen(Runnable next) {
        new Thread(() -> {
            try {
                httpRequest("POST", String.format("http://%s:%d/api/v1/pause", connectedHost, connectedPort), null);
            } catch (Exception e) {
                Log.e(TAG, "pause before transfer failed", e);
            }
            main.post(next);
        }, "ConnectPause").start();
    }

    public PlayerState lastState() { return lastState; }

    /** Plays the phone's current track on the PC. The phone has no videoId, so search by name. */
    public void sendTransfer(String query, int seconds) {
        new Thread(() -> {
            try {
                String base = String.format("http://%s:%d/api/v1", connectedHost, connectedPort);
                String found = httpRequest("POST", base + "/search", arg("query", query));
                java.util.regex.Matcher m = java.util.regex.Pattern
                        .compile("\"videoId\"\\s*:\\s*\"([\\w-]{11})\"").matcher(found);
                if (!m.find()) return;
                httpRequest("POST", base + "/queue",
                        arg("videoId", m.group(1)).put("insertPosition", "INSERT_AFTER_CURRENT_VIDEO"));
                Thread.sleep(1500);
                httpRequest("POST", base + "/next", null);
                Thread.sleep(2000);
                httpRequest("POST", base + "/seek-to", arg("seconds", seconds));
                httpRequest("POST", base + "/play", null);
            } catch (Exception e) {
                Log.e(TAG, "transfer failed", e);
            }
        }, "ConnectTransfer").start();
    }

    public void sendTogglePlay() { postCommand("toggle-play", null); }
    public void sendNext() { postCommand("next", null); }
    public void sendPrevious() { postCommand("previous", null); }
    public void sendMuteUnmute() { postCommand("toggle-mute", null); }
    public void sendVolume(int volume) { postCommand("volume", arg("volume", volume)); }

    private void checkStillConnecting(String host) throws IOException {
        synchronized (ConnectManager.this) {
            if (connectedHost == null || !connectedHost.equals(host) || expectingClose) {
                throw new IOException("connect superseded or cancelled");
            }
        }
    }

    private void handleTransportFailure(Exception e) {
        main.post(() -> {
            if (expectingClose || connectedHost == null) return;
            stopPoller();
            disconnectInner();
            connectedHost = null;
            connectedDeviceId = null;
            bearerToken = null;
            for (Listener l : listeners) l.onDisconnected();
            scheduleReconnect();
        });
    }

    private void postCommand(String endpoint, JSONObject body) {
        new Thread(() -> {
            try {
                String base = String.format("http://%s:%d/api/v1", connectedHost, connectedPort);
                httpRequest("POST", base + "/" + endpoint, body);
            } catch (Exception ex) {
                Log.e(TAG, "POST " + endpoint + " failed", ex);
                handleTransportFailure(ex);
            }
        }, "ConnectCommand").start();
    }

    private String httpRequest(String method, String urlStr, JSONObject body) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(10000);
        conn.setRequestMethod(method);
        conn.setRequestProperty("Accept", "application/json");
        if (bearerToken != null) {
            conn.setRequestProperty("Authorization", "Bearer " + bearerToken);
        }
        boolean hasBody = body != null
                && ("POST".equals(method) || "PATCH".equals(method) || "PUT".equals(method));
        if (hasBody) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
            conn.setRequestProperty("Content-Length", String.valueOf(bytes.length));
            try (OutputStream os = conn.getOutputStream()) {
                os.write(bytes);
            }
        }
        int responseCode = conn.getResponseCode();
        String bodyText = readResponse(conn);
        try { conn.disconnect(); } catch (Exception ignored) {}
        if (responseCode < 200 || responseCode >= 300) {
            throw new IOException("HTTP " + responseCode + ": " + bodyText);
        }
        return bodyText;
    }

    private String httpGet(String urlStr) throws Exception {
        return httpRequest("GET", urlStr, null);
    }

    private String readResponse(HttpURLConnection conn) throws IOException {
        InputStream in;
        try {
            in = conn.getInputStream();
        } catch (IOException e) {
            in = conn.getErrorStream();
        }
        if (in == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(in, StandardCharsets.UTF_8))) {
            char[] buf = new char[1024];
            int n;
            while ((n = r.read(buf)) > 0) sb.append(buf, 0, n);
        }
        return sb.toString();
    }

    private String authenticate(String clientId) throws Exception {
        String base = String.format("http://%s:%d", connectedHost, connectedPort);
        String body = httpRequest("POST", base + "/auth/" + clientId, null);
        JSONObject auth = parseJsonLenient(body);
        String token = auth != null ? auth.optString("accessToken", "") : "";
        if (token.isEmpty()) {
            throw new IOException("empty auth token");
        }
        return token;
    }

    private JSONObject parseJsonLenient(String text) {
        if (text == null) return null;
        String t = text.trim();
        if (t.isEmpty()) return null;
        try {
            return new JSONObject(t);
        } catch (Exception e) {
            return null;
        }
    }

    private static JSONObject arg(String k, Object v) {
        try { return new JSONObject().put(k, v); } catch (Exception e) { return new JSONObject(); }
    }

    private PlayerState.Song parseSong(JSONObject p) {
        if (p == null) return null;
        PlayerState.Song s = new PlayerState.Song();
        s.videoId = p.optString("videoId", null);
        s.title = p.optString("title", null);
        s.artist = p.optString("artist", null);
        s.thumbnail = p.optString("imageSrc", null);
        s.duration = p.optInt("songDuration", -1) < 0 ? null : p.optInt("songDuration");
        return s;
    }

    private void scheduleReconnect() {
        if (!hasLastDevice()) return;
        if (reconnectAttempt >= MAX_RECONNECT_ATTEMPTS) {
            // Max attempts reached - stop reconnecting, require manual reconnect
            reconnecting = false;
            reconnectNextRetryMillis = 0L;
            stopReconnectCountdown();
            main.post(() -> {
                for (Listener l : listeners) l.onError("connect: max attempts reached, please reconnect manually");
            });
            return;
        }
        reconnecting = true;
        reconnectAttempt++;
        long delay = Math.min(RECONNECT_BASE_MS * (1L << reconnectAttempt), RECONNECT_MAX_MS);
        delay += new Random().nextInt(RECONNECT_JITTER_MS + 1);
        reconnectNextRetryMillis = System.currentTimeMillis() + delay;
        main.removeCallbacks(reconnectCountdown);
        main.postDelayed(() -> attemptReconnect(), delay);
        startReconnectCountdown();
    }

    private void attemptReconnect() {
        if (!reconnecting) return;
        if (connectedHost != null) { reconnecting = false; reconnectNextRetryMillis = 0L; stopReconnectCountdown(); return; }
        LastDevice ld = getLastDevice();
        if (ld == null) { reconnecting = false; reconnectNextRetryMillis = 0L; stopReconnectCountdown(); return; }
        connect(ld.deviceId, ld.host, ld.port);
        // scheduleReconnect() handles scheduling the next attempt on failure
    }

    private void stopReconnect() {
        reconnecting = false;
        reconnectAttempt = 0;
        reconnectNextRetryMillis = 0L;
        stopReconnectCountdown();
    }

    private void startReconnectCountdown() {
        stopReconnectCountdown();
        reconnectCountdown = new Runnable() {
            @Override public void run() {
                long remaining = reconnectNextRetryMillis - System.currentTimeMillis();
                int seconds = remaining > 0 ? (int) ((remaining + 999) / 1000) : 0;
                if (seconds > 0) {
                    final int secs = seconds;
                    main.post(() -> {
                        for (Listener l : listeners) l.onReconnecting(secs);
                    });
                    main.postDelayed(this, 1000);
                }
            }
        };
        main.post(reconnectCountdown);
    }

    private void stopReconnectCountdown() {
        if (reconnectCountdown != null) {
            main.removeCallbacks(reconnectCountdown);
            reconnectCountdown = null;
        }
    }

    public synchronized void startDiscovery() {
        if (discovering) return;
        discovering = true;
        new Thread(() -> {
            DatagramSocket s = null;
            try {
                s = new DatagramSocket(DISCOVER_PORT);
                s.setBroadcast(true);
                s.setSoTimeout(1000);
                discoverSocket = s;
                byte[] buf = new byte[8192];
                while (discovering) {
                    DatagramPacket p = new DatagramPacket(buf, buf.length);
                    try {
                        s.receive(p);
                    } catch (java.net.SocketTimeoutException e) {
                        continue;
                    }
                    try {
                        String text = new String(p.getData(), 0, p.getLength(),
                                StandardCharsets.UTF_8);
                        JSONObject o = new JSONObject(text);
                        if (!"connect-announce".equals(o.optString("type"))) continue;
                        if (o.optInt("version", 0) != 1) continue;
                        String deviceId = o.optString("deviceId");
                        String name = o.optString("name", "Pear Desktop");
                        int port = o.optInt("port", DEFAULT_PORT);
                        String packetSource = p.getAddress().getHostAddress();
                        JSONArray hostsArray = o.optJSONArray("hosts");
                        String announcedHost = o.optString("host", null);
                        List<String> candidates = new ArrayList<>();
                        addConnectCandidate(candidates, packetSource);
                        if (hostsArray != null) {
                            for (int i = 0; i < hostsArray.length(); i++) {
                                addConnectCandidate(candidates, hostsArray.optString(i, null));
                            }
                        }
                        addConnectCandidate(candidates, announcedHost);
                        String[] connectCandidates = candidates.toArray(new String[0]);
                        main.post(() -> {
                            for (Listener l : listeners)
                                    l.onDeviceFound(deviceId, name, connectCandidates[0], port);
                            if (!expectingClose && connectedHost == null) {
                                LastDevice ld = getLastDevice();
                                if (ld != null && ld.deviceId.equals(deviceId)) {
                                    stopReconnect();
                                    connectCandidateHosts = connectCandidates;
                                    connectCandidateIndex = 0;
                                    connectPendingDeviceId = deviceId;
                                    connectPendingName = name;
                                    connectPendingPort = port;
                                    discoveryConnecting = true;
                                    attemptNextConnectCandidate();
                                }
                            }
                        });
                    } catch (Exception e) {
                        continue;
                    }
                }
            } catch (java.net.BindException e) {
                return;
            } catch (Exception e) {
                main.post(() -> {
                    for (Listener l : listeners) l.onError("discovery: " + e.getMessage());
                });
            } finally {
                if (s != null) s.close();
                discoverSocket = null;
            }
        }, "ConnectDiscovery").start();
    }

    public synchronized void stopDiscovery() {
        discovering = false;
        DatagramSocket s = discoverSocket;
        if (s != null) { s.close(); discoverSocket = null; }
    }

    /** Holds a single ConnectManager instance bound to the application context. */
    public static class ConnectManagerHolder {
        private static ConnectManager instance;

        public static ConnectManager get(Context c) {
            if (instance == null) instance = new ConnectManager(c.getApplicationContext());
            return instance;
        }
    }
}