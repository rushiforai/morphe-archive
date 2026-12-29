package dev.materialtidal.extension.tidal.jam;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.util.Log;
import android.widget.Toast;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import dev.materialtidal.extension.tidal.jam.JamModels.DiscoveredJam;
import dev.materialtidal.extension.tidal.jam.JamModels.JamParticipant;
import dev.materialtidal.extension.tidal.jam.JamModels.JamPermissions;
import dev.materialtidal.extension.tidal.jam.JamModels.JamSessionState;
import dev.materialtidal.extension.tidal.jam.JamModels.JamTrack;
import dev.materialtidal.extension.tidal.jam.JamModels.JoinTarget;
import dev.materialtidal.extension.tidal.jam.JamModels.TrackAttribution;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Singleton state machine orchestrating both:
 * <ul>
 *     <li><b>Variant A (Host):</b> Local Wi-Fi HTTP/SSE server + QR code + browser UI + LAN beacon
 *         + optional Internet WebSocket relay.</li>
 *     <li><b>Variant B (Guest):</b> App-to-App Shared Queue client over LAN raw sockets (HTTP+SSE)
 *         or Internet WebSocket relay, with Track Swipe &amp; Context Menu routing.</li>
 * </ul>
 */
public final class JamSessionManager {

    public interface StateListener {
        void onJamStateChanged(JamSessionState state);
    }

    public interface Callback {
        void onSuccess();

        void onError(String message);
    }

    public interface SearchCallback {
        void onResults(List<JamTrack> tracks);

        void onError(String message);
    }

    private static final String TAG = "MaterialTidalJam";
    private static final String HOST_PARTICIPANT_ID = "host";
    private static final String PROFILE_PREFS_NAME = "materialtidal_jam_profile";
    private static final String KEY_PROFILE_NAME = "tidal_display_name";
    private static final String KEY_PROFILE_AVATAR = "tidal_avatar_url";
    private static final long PROFILE_REFRESH_INTERVAL_MS = 10 * 60 * 1000L;
    private static final long PARTICIPANT_TIMEOUT_MS = 50_000L;
    private static final long MAIN_THREAD_TIMEOUT_MS = 4000L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO_EXEC = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "JamIo");
        t.setDaemon(true);
        return t;
    });

    private static final Set<StateListener> LISTENERS = new CopyOnWriteArraySet<>();
    private static final JamLanDiscovery DISCOVERY = new JamLanDiscovery();
    private static final AtomicLong REVISION_GEN = new AtomicLong(1L);

    private static volatile JamSessionState state;
    private static volatile int mode = JamModels.MODE_IDLE;
    private static volatile String guestTransport = ""; // "lan" | "relay"
    private static volatile String guestBaseUrl = "";
    private static volatile String guestToken = "";
    private static volatile String guestParticipantId = "";
    private static volatile String guestDisplayName = "";
    private static volatile boolean relayConnected;

    private static JamHttpServer httpServer;
    private static JamRelayClient relayClient;
    private static ScheduledExecutorService hostTicker;
    private static ScheduledExecutorService guestPoller;
    private static Thread guestSseThread;
    private static AtomicBoolean guestStopFlag;

    private static WifiManager.WifiLock wifiLock;
    private static WifiManager.MulticastLock multicastLock;
    private static PowerManager.WakeLock cpuWakeLock;

    // Cached TIDAL account profile (display name + avatar URL)
    private static volatile String cachedTidalName = "";
    private static volatile String cachedTidalAvatarUrl = "";
    private static volatile long lastProfileFetchMs = 0L;
    private static volatile boolean profilePrefsLoaded = false;
    private static final AtomicBoolean profileFetchInFlight = new AtomicBoolean(false);

    // Host-side live tracking
    private static final Map<String, JamParticipant> hostParticipants = new ConcurrentHashMap<>();
    private static final Map<String, TrackAttribution> trackAttributionByTrackId = new ConcurrentHashMap<>();
    private static final Map<String, TrackAttribution> trackAttributionByQueueUid = new ConcurrentHashMap<>();
    private static final Set<String> knownInitialQueueUids = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static volatile boolean initialQueueCaptured = false;
    private static String lastStateSignature = "";
    private static int lastPushedPositionMs = -1;
    private static boolean lastPushedPlaying;

    private JamSessionManager() {
    }

    // ---- Listener & Query Helpers ----

    public static void addListener(StateListener listener) {
        if (listener != null) {
            LISTENERS.add(listener);
        }
    }

    public static void removeListener(StateListener listener) {
        if (listener != null) {
            LISTENERS.remove(listener);
        }
    }

    public static int getMode() {
        return mode;
    }

    public static boolean isSessionActive() {
        return mode != JamModels.MODE_IDLE;
    }

    public static boolean isHosting() {
        return mode == JamModels.MODE_HOST;
    }

    public static boolean isGuestMode() {
        return mode == JamModels.MODE_GUEST;
    }

    public static boolean matchesCurrentSession(JoinTarget target) {
        if (target == null || !target.isValid()) {
            return false;
        }
        JamSessionState st = state;
        if (mode == JamModels.MODE_IDLE || st == null) {
            return false;
        }
        if (target.sessionCode != null && !target.sessionCode.isEmpty()
                && st.sessionCode != null
                && target.sessionCode.equalsIgnoreCase(st.sessionCode)) {
            return true;
        }
        if (target.kind == JoinTarget.KIND_LAN && !target.baseUrl.isEmpty()) {
            String curBase = st.lanUrl != null ? st.lanUrl : guestBaseUrl;
            if (curBase != null && curBase.startsWith(target.baseUrl)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isRelayConnected() {
        return relayConnected;
    }

    public static String getGuestTransport() {
        return guestTransport;
    }

    public static String getGuestParticipantId() {
        return guestParticipantId;
    }

    public static JamSessionState getCurrentState() {
        return state;
    }

    public static int getParticipantCount() {
        JamSessionState st = state;
        return st != null && st.participants != null ? st.participants.size() : 0;
    }

    private static void ensureProfilePrefsLoaded() {
        if (profilePrefsLoaded) {
            return;
        }
        Context ctx = JamTidalBridge.getSafeContext();
        if (ctx == null) {
            return;
        }
        synchronized (JamSessionManager.class) {
            if (profilePrefsLoaded) {
                return;
            }
            try {
                SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PROFILE_PREFS_NAME, Context.MODE_PRIVATE);
                cachedTidalName = nonNull(sp.getString(KEY_PROFILE_NAME, ""));
                cachedTidalAvatarUrl = nonNull(sp.getString(KEY_PROFILE_AVATAR, ""));
                profilePrefsLoaded = true;
            } catch (Throwable ignored) {
            }
        }
    }

    private static void saveProfilePrefs(String name, String avatarUrl) {
        Context ctx = JamTidalBridge.getSafeContext();
        if (ctx == null) {
            return;
        }
        try {
            ctx.getApplicationContext().getSharedPreferences(PROFILE_PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_PROFILE_NAME, nonNull(name))
                    .putString(KEY_PROFILE_AVATAR, nonNull(avatarUrl))
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static void preloadTidalUserProfile() {
        ensureProfilePrefsLoaded();
        long now = System.currentTimeMillis();
        if (!cachedTidalName.isEmpty() && !cachedTidalAvatarUrl.isEmpty() && (now - lastProfileFetchMs) < PROFILE_REFRESH_INTERVAL_MS) {
            return;
        }
        if (!profileFetchInFlight.compareAndSet(false, true)) {
            return;
        }
        IO_EXEC.execute(() -> {
            try {
                fetchAndStoreTidalProfile();
            } finally {
                profileFetchInFlight.set(false);
            }
        });
    }

    private static void ensureTidalProfileLoadedSync(long timeoutMs) {
        ensureProfilePrefsLoaded();
        long now = System.currentTimeMillis();
        if (!cachedTidalName.isEmpty() && !cachedTidalAvatarUrl.isEmpty() && (now - lastProfileFetchMs) < PROFILE_REFRESH_INTERVAL_MS) {
            return;
        }
        CountDownLatch latch = new CountDownLatch(1);
        IO_EXEC.execute(() -> {
            try {
                if (profileFetchInFlight.compareAndSet(false, true)) {
                    try {
                        fetchAndStoreTidalProfile();
                    } finally {
                        profileFetchInFlight.set(false);
                    }
                }
            } finally {
                latch.countDown();
            }
        });
        try {
            latch.await(Math.max(200L, timeoutMs), TimeUnit.MILLISECONDS);
        } catch (InterruptedException ignored) {
        }
    }

    private static void fetchAndStoreTidalProfile() {
        try {
            JamTidalApiClient.TidalUserProfile profile = JamTidalApiClient.fetchMyUserProfile();
            if (profile != null) {
                boolean changed = false;
                if (!profile.displayName.isEmpty() && !profile.displayName.equals(cachedTidalName)) {
                    cachedTidalName = profile.displayName;
                    changed = true;
                }
                if (!profile.avatarUrl.isEmpty() && !profile.avatarUrl.equals(cachedTidalAvatarUrl)) {
                    cachedTidalAvatarUrl = profile.avatarUrl;
                    changed = true;
                }
                lastProfileFetchMs = System.currentTimeMillis();
                if (changed) {
                    saveProfilePrefs(cachedTidalName, cachedTidalAvatarUrl);
                    if (mode == JamModels.MODE_HOST) {
                        JamParticipant host = hostParticipants.get(HOST_PARTICIPANT_ID);
                        if (host != null) {
                            host.name = getEffectiveDisplayName();
                            host.avatarUrl = cachedTidalAvatarUrl;
                        }
                        refreshHostState(true);
                    } else {
                        notifyListeners();
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed fetching TIDAL user profile: " + t.getMessage());
        }
    }

    public static String getEffectiveDisplayName() {
        String custom = JamConfig.getHostDisplayName();
        if (custom != null && !custom.isEmpty()) {
            return custom;
        }
        ensureProfilePrefsLoaded();
        if (cachedTidalName != null && !cachedTidalName.trim().isEmpty()) {
            return cachedTidalName.trim();
        }
        String model = Build.MODEL;
        if (model != null && !model.trim().isEmpty()) {
            return model.trim();
        }
        return "TIDAL Jam";
    }

    public static String getEffectiveAvatarUrl() {
        ensureProfilePrefsLoaded();
        return cachedTidalAvatarUrl != null ? cachedTidalAvatarUrl : "";
    }

    public static TrackAttribution getTrackAttribution(String queueUid, String trackId) {
        if (!isSessionActive()) {
            return null;
        }
        JamSessionState st = state;
        if (st != null && st.queue != null) {
            if (queueUid != null && !queueUid.isEmpty()) {
                for (JamTrack t : st.queue) {
                    if (queueUid.equals(t.queueUid) && t.addedBy != null && !t.addedBy.isEmpty()) {
                        return new TrackAttribution(t.addedBy, t.addedById, t.addedByAvatarUrl);
                    }
                }
            }
            if (trackId != null && !trackId.isEmpty()) {
                for (JamTrack t : st.queue) {
                    if (trackId.equals(t.trackId) && t.addedBy != null && !t.addedBy.isEmpty()) {
                        return new TrackAttribution(t.addedBy, t.addedById, t.addedByAvatarUrl);
                    }
                }
            }
        }
        if (mode == JamModels.MODE_HOST) {
            if (queueUid != null && !queueUid.isEmpty()) {
                TrackAttribution a = trackAttributionByQueueUid.get(queueUid);
                if (a != null && !a.addedBy.isEmpty()) {
                    return a;
                }
            }
            if (trackId != null && !trackId.isEmpty()) {
                TrackAttribution a = trackAttributionByTrackId.get(trackId);
                if (a != null && !a.addedBy.isEmpty()) {
                    return a;
                }
            }
        }
        return null;
    }

    public static boolean shouldInterceptLocalSwipeAdd() {
        return MaterialYouConfig.isJamSessionPatchInstalled()
                && mode == JamModels.MODE_GUEST
                && JamConfig.isRouteSwipesToJamEnabled();
    }

    public static void startNearbyScan(JamLanDiscovery.DiscoveryListener listener) {
        acquireMulticastLock();
        DISCOVERY.startListening(listener);
    }

    public static void stopNearbyScan() {
        DISCOVERY.stopListening();
        if (mode != JamModels.MODE_HOST) {
            releaseMulticastLock();
        }
    }

    public static List<DiscoveredJam> getNearbyJams() {
        return DISCOVERY.getDiscoveredJams();
    }

    // ---- Host Lifecycle (Variant A + LAN/Relay Variant B) ----

    public static void startHosting(Callback callback) {
        IO_EXEC.execute(() -> {
            try {
                stopSessionInternal(false);
                ensureTidalProfileLoadedSync(1800L);

                String sessionId = UUID.randomUUID().toString();
                String code = JamModels.generateSessionCode();
                String token = JamModels.generateJoinToken();
                String hostName = getEffectiveDisplayName();
                String hostAvatar = getEffectiveAvatarUrl();
                long now = System.currentTimeMillis();

                JamSessionState initial = new JamSessionState();
                initial.sessionId = sessionId;
                initial.sessionCode = code;
                initial.joinToken = token;
                initial.hostName = hostName;
                initial.mode = JamModels.MODE_HOST;
                initial.permissions = new JamPermissions(
                        JamConfig.isAllowGuestPlaybackControl(),
                        JamConfig.isAllowGuestQueueEdit(),
                        JamConfig.isAllowGuestPlayNext()
                );
                initial.stateUpdatedAtMs = now;
                initial.revision = REVISION_GEN.incrementAndGet();

                hostParticipants.clear();
                trackAttributionByTrackId.clear();
                trackAttributionByQueueUid.clear();
                knownInitialQueueUids.clear();
                initialQueueCaptured = false;
                hostParticipants.put(HOST_PARTICIPANT_ID,
                        new JamParticipant(HOST_PARTICIPANT_ID, hostName, "host", "app", hostAvatar, now));

                JamHttpServer server = new JamHttpServer(HOST_DELEGATE);
                int boundPort = server.start(JamConfig.getPreferredPort());
                String lanIp = JamRawHttpClient.resolveLocalIpv4();
                initial.lanUrl = JamRawHttpClient.isUsableLanIp(lanIp)
                        ? ("http://" + lanIp + ":" + boundPort + "/?t=" + token)
                        : "";

                String relayUrl = JamConfig.getRelayServerUrl();
                if (relayUrl != null && !relayUrl.isEmpty()) {
                    initial.relayRoomUrl = JamModels.buildAppDeepLink("", 0, token, code, relayUrl);
                }

                synchronized (JamSessionManager.class) {
                    httpServer = server;
                    state = initial;
                    mode = JamModels.MODE_HOST;
                    lastStateSignature = "";
                }

                acquireCpuWakeLock();
                acquireWifiLock();
                acquireMulticastLock();
                syncForegroundService();
                refreshHostState(true);

                DISCOVERY.startBeaconing(JamSessionManager::buildHostBeacon);

                if (relayUrl != null && !relayUrl.isEmpty()) {
                    JamRelayClient rc = new JamRelayClient();
                    relayClient = rc;
                    rc.connectAsHost(relayUrl, code, token, HOST_RELAY_HANDLER);
                }

                hostTicker = Executors.newSingleThreadScheduledExecutor(r -> {
                    Thread t = new Thread(r, "JamHostTicker");
                    t.setDaemon(true);
                    return t;
                });
                hostTicker.scheduleAtFixedRate(() -> {
                    try {
                        refreshHostState(false);
                    } catch (Throwable t) {
                        Log.w(TAG, "Host sync tick error", t);
                    }
                }, 1000, 1000, TimeUnit.MILLISECONDS);

                notifyListeners();
                if (callback != null) {
                    MAIN_HANDLER.post(callback::onSuccess);
                }
            } catch (Throwable t) {
                Log.e(TAG, "Failed starting Jam host", t);
                stopSessionInternal(true);
                if (callback != null) {
                    String msg = t.getMessage() != null ? t.getMessage() : "Could not start Jam server";
                    MAIN_HANDLER.post(() -> callback.onError(msg));
                }
            }
        });
    }

    public static void updateHostPermissions() {
        if (mode != JamModels.MODE_HOST) {
            return;
        }
        JamSessionState st = state;
        if (st != null) {
            st.permissions = new JamPermissions(
                    JamConfig.isAllowGuestPlaybackControl(),
                    JamConfig.isAllowGuestQueueEdit(),
                    JamConfig.isAllowGuestPlayNext()
            );
            refreshHostState(true);
        }
    }

    public static void kickParticipant(String participantId) {
        if (mode != JamModels.MODE_HOST || participantId == null || HOST_PARTICIPANT_ID.equals(participantId)) {
            return;
        }
        hostParticipants.remove(participantId);
        refreshHostState(true);
    }

    public static void hostRemoveTrack(int queueIndex) {
        if (mode != JamModels.MODE_HOST || queueIndex < 0) {
            return;
        }
        IO_EXEC.execute(() -> {
            runOnMainSync(() -> {
                JamTidalBridge.nativeRemoveQueueItem(queueIndex);
                return null;
            });
            refreshHostState(true);
        });
    }

    private static DiscoveredJam buildHostBeacon() {
        JamSessionState st = state;
        JamHttpServer srv = httpServer;
        if (mode != JamModels.MODE_HOST || st == null || srv == null || !srv.isRunning()) {
            return null;
        }
        DiscoveredJam b = new DiscoveredJam();
        String lanIp = JamRawHttpClient.resolveLocalIpv4();
        if (!JamRawHttpClient.isUsableLanIp(lanIp)) {
            return null;
        }
        b.sessionId = st.sessionId;
        b.sessionCode = st.sessionCode;
        b.hostName = st.hostName;
        b.hostIp = lanIp;
        b.port = srv.getPort();
        b.joinToken = st.joinToken;
        b.participantCount = st.participants.size();
        if (st.currentTrack != null) {
            b.currentTrackTitle = st.currentTrack.title;
            b.currentTrackArtist = st.currentTrack.artist;
        }
        return b;
    }

    private static void refreshHostState(boolean forcePush) {
        if (mode != JamModels.MODE_HOST) {
            return;
        }
        JamSessionState cur = state;
        if (cur == null) {
            return;
        }

        // Prune stale guests
        long now = System.currentTimeMillis();
        for (Iterator<Map.Entry<String, JamParticipant>> it = hostParticipants.entrySet().iterator(); it.hasNext(); ) {
            JamParticipant p = it.next().getValue();
            if (!HOST_PARTICIPANT_ID.equals(p.id) && (now - p.lastSeenMs > PARTICIPANT_TIMEOUT_MS)) {
                it.remove();
            }
        }

        final class SnapshotData {
            String stateName = "IDLE";
            int posMs;
            int durMs;
            int currentIdx = -1;
            boolean isShuffled;
            String repeatMode = "OFF";
            boolean hasPrev;
            boolean hasNext;
            List<String[]> extractedItems = Collections.emptyList();
            int rawSize;
        }

        SnapshotData snapData = runOnMainSync(() -> {
            SnapshotData d = new SnapshotData();
            try {
                Object[] snap = JamTidalBridge.nativeGetPlaybackSnapshot();
                if (snap != null && snap.length >= 5) {
                    if (snap[0] instanceof String) d.stateName = (String) snap[0];
                    if (snap[1] instanceof Integer) d.posMs = (Integer) snap[1];
                    if (snap[2] instanceof Integer) d.durMs = (Integer) snap[2];
                    if (snap[3] instanceof Integer) d.currentIdx = (Integer) snap[3];
                    if (snap.length >= 6 && snap[5] instanceof Boolean) d.isShuffled = (Boolean) snap[5];
                    if (snap.length >= 7 && snap[6] instanceof String) d.repeatMode = (String) snap[6];
                    if (snap.length >= 8 && snap[7] instanceof Integer) {
                        int flags = (Integer) snap[7];
                        d.hasPrev = (flags & 1) != 0;
                        d.hasNext = (flags & 2) != 0;
                    }
                    if (snap[4] instanceof List) {
                        List<?> live = (List<?>) snap[4];
                        d.rawSize = live.size();
                        int startIdx = (d.currentIdx >= 0 && d.currentIdx < d.rawSize) ? Math.max(0, d.currentIdx - 10) : 0;
                        int endIdx = Math.min(d.rawSize, startIdx + 70);
                        if (endIdx > startIdx) {
                            List<String[]> copied = new ArrayList<>(endIdx - startIdx);
                            for (int i = startIdx; i < endIdx; i++) {
                                Object rawItem = null;
                                try {
                                    rawItem = live.get(i);
                                } catch (Throwable ignored) {
                                }
                                if (rawItem == null) {
                                    copied.add(null);
                                    continue;
                                }
                                try {
                                    copied.add(JamTidalBridge.nativeExtractQueueItem(rawItem));
                                } catch (Throwable ignored) {
                                    copied.add(null);
                                }
                            }
                            d.extractedItems = copied;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            return d;
        });

        String stateName = snapData != null ? snapData.stateName : "IDLE";
        int posMs = snapData != null ? snapData.posMs : 0;
        int durMs = snapData != null ? snapData.durMs : 0;
        int currentIdx = snapData != null ? snapData.currentIdx : -1;
        boolean isShuffled = snapData != null && snapData.isShuffled;
        String repeatMode = (snapData != null && snapData.repeatMode != null && !snapData.repeatMode.isEmpty())
                ? snapData.repeatMode : "OFF";
        boolean hasPrev = snapData != null && snapData.hasPrev;
        boolean hasNext = snapData != null && snapData.hasNext;
        int total = snapData != null ? snapData.rawSize : 0;
        List<String[]> extractedItems = snapData != null ? snapData.extractedItems : Collections.emptyList();

        boolean isPlaying = stateName != null && stateName.toUpperCase(Locale.ROOT).contains("PLAY");
        JamTrack currentTrack = null;
        List<JamTrack> queue = new ArrayList<>();
        int start = (currentIdx >= 0 && currentIdx < total) ? Math.max(0, currentIdx - 10) : 0;
        String currentHostName = getEffectiveDisplayName();
        String currentHostAvatar = getEffectiveAvatarUrl();
        JamParticipant hostP = hostParticipants.get(HOST_PARTICIPANT_ID);
        if (hostP != null) {
            hostP.name = currentHostName;
            hostP.avatarUrl = currentHostAvatar;
        }

        boolean captureInitialNow = !initialQueueCaptured;
        for (int offset = 0; offset < extractedItems.size(); offset++) {
            int i = start + offset;
            String[] s = extractedItems.get(offset);
            if (s == null || s.length < 9) continue;
            JamTrack t = new JamTrack();
            t.queueUid = nonNull(s[0]);
            t.trackId = nonNull(s[1]);
            t.title = nonNull(s[2]);
            t.artist = nonNull(s[3]);
            t.album = nonNull(s[4]);
            t.coverUuid = nonNull(s[5]);
            t.durationSec = parseIntSafe(s[6], 0);
            t.explicit = "1".equals(s[7]);
            t.isActive = "1".equals(s[8]);
            t.queueIndex = i;
            t.isCurrent = (currentIdx >= 0 && i == currentIdx);

            if (captureInitialNow && !t.queueUid.isEmpty()) {
                knownInitialQueueUids.add(t.queueUid);
            }

            TrackAttribution attr = !t.queueUid.isEmpty() ? trackAttributionByQueueUid.get(t.queueUid) : null;
            if (attr == null && !t.trackId.isEmpty()) {
                attr = trackAttributionByTrackId.get(t.trackId);
                if (attr != null && !t.queueUid.isEmpty()) {
                    trackAttributionByQueueUid.put(t.queueUid, attr);
                }
            }
            if (attr == null && !captureInitialNow && t.isActive && !t.queueUid.isEmpty()
                    && !knownInitialQueueUids.contains(t.queueUid)) {
                attr = new TrackAttribution(currentHostName, HOST_PARTICIPANT_ID, currentHostAvatar);
                trackAttributionByQueueUid.put(t.queueUid, attr);
            }
            if (attr != null) {
                t.addedBy = attr.addedBy;
                t.addedById = attr.addedById;
                t.addedByAvatarUrl = attr.avatarUrl;
            }
            if (t.isCurrent) {
                currentTrack = t;
                if (durMs <= 0 && t.durationSec > 0) {
                    durMs = t.durationSec * 1000;
                }
            }
            queue.add(t);
        }
        if (captureInitialNow && (!queue.isEmpty() || total > 0)) {
            initialQueueCaptured = true;
        }

        // Prune attribution map entries not currently visible in queue (keep fresh adds for 15s).
        if (!queue.isEmpty()) {
            Set<String> presentIds = Collections.newSetFromMap(new LinkedHashMap<>());
            Set<String> presentUids = Collections.newSetFromMap(new LinkedHashMap<>());
            for (JamTrack t : queue) {
                presentIds.add(t.trackId);
                if (!t.queueUid.isEmpty()) {
                    presentUids.add(t.queueUid);
                }
            }
            for (String k : new ArrayList<>(trackAttributionByTrackId.keySet())) {
                if (!presentIds.contains(k)) {
                    TrackAttribution existing = trackAttributionByTrackId.get(k);
                    if (existing == null || (now - existing.createdAtMs) > 15_000L) {
                        trackAttributionByTrackId.remove(k);
                    }
                }
            }
            for (String k : new ArrayList<>(trackAttributionByQueueUid.keySet())) {
                if (!presentUids.contains(k)) {
                    trackAttributionByQueueUid.remove(k);
                }
            }
        }

        List<JamParticipant> pList = new ArrayList<>(hostParticipants.values());
        pList.sort((a, b) -> {
            if ("host".equals(a.role)) return -1;
            if ("host".equals(b.role)) return 1;
            return Long.compare(a.joinedAtMs, b.joinedAtMs);
        });

        JamSessionState next = new JamSessionState();
        next.sessionId = cur.sessionId;
        next.sessionCode = cur.sessionCode;
        next.joinToken = cur.joinToken;
        next.hostName = getEffectiveDisplayName();
        next.mode = JamModels.MODE_HOST;
        JamHttpServer srv = httpServer;
        if (srv != null && srv.isRunning()) {
            String lanIp = JamRawHttpClient.resolveLocalIpv4();
            next.lanUrl = JamRawHttpClient.isUsableLanIp(lanIp)
                    ? ("http://" + lanIp + ":" + srv.getPort() + "/?t=" + cur.joinToken)
                    : "";
        } else {
            next.lanUrl = cur.lanUrl;
        }
        next.relayRoomUrl = cur.relayRoomUrl;
        next.isPlaying = isPlaying;
        next.positionMs = Math.max(0, posMs);
        next.durationMs = Math.max(0, durMs);
        next.isShuffled = isShuffled;
        next.repeatMode = repeatMode;
        next.hasPrevious = hasPrev || (currentIdx > 0);
        next.hasNext = hasNext || (currentIdx >= 0 && currentIdx + 1 < total);
        next.stateUpdatedAtMs = now;
        next.currentTrack = currentTrack;
        next.queue = queue;
        next.participants = pList;
        next.permissions = new JamPermissions(
                JamConfig.isAllowGuestPlaybackControl(),
                JamConfig.isAllowGuestQueueEdit(),
                JamConfig.isAllowGuestPlayNext()
        );

        StringBuilder sig = new StringBuilder();
        sig.append(next.hostName).append('|')
                .append(nonNull(next.lanUrl)).append('|')
                .append(next.isPlaying ? '1' : '0')
                .append(next.isShuffled ? '1' : '0')
                .append(next.repeatMode).append('|')
                .append(next.hasPrevious ? '1' : '0')
                .append(next.hasNext ? '1' : '0').append('|')
                .append(next.permissions.allowGuestPlaybackControl ? '1' : '0')
                .append(next.permissions.allowGuestQueueEdit ? '1' : '0')
                .append(next.permissions.allowGuestPlayNext ? '1' : '0').append('|')
                .append(next.currentTrack != null ? next.currentTrack.trackId : "").append('|');
        for (JamTrack t : next.queue) {
            sig.append(t.queueUid).append(':').append(t.addedBy).append(':').append(t.addedByAvatarUrl).append(',');
        }
        sig.append('|');
        for (JamParticipant p : next.participants) {
            sig.append(p.id).append(':').append(p.name).append(':').append(p.avatarUrl).append(',');
        }
        String signature = sig.toString();

        boolean positionJumped = false;
        if (lastPushedPlaying == next.isPlaying && lastPushedPositionMs >= 0) {
            int expected = lastPushedPlaying ? (lastPushedPositionMs + 1000) : lastPushedPositionMs;
            positionJumped = Math.abs(next.positionMs - expected) > 1800;
        }
        boolean changed = forcePush || !signature.equals(lastStateSignature) || positionJumped;
        next.revision = changed ? REVISION_GEN.incrementAndGet() : cur.revision;
        state = next;

        if (changed) {
            lastStateSignature = signature;
            lastPushedPositionMs = next.positionMs;
            lastPushedPlaying = next.isPlaying;
            String pubJson = next.toPublicJson();
            if (srv != null) {
                srv.pushState(pubJson);
            }
            JamRelayClient rc = relayClient;
            if (rc != null && rc.isConnected()) {
                rc.sendStateUpdate(pubJson);
            }
            syncForegroundService();
            notifyListeners();
        }
    }

    // ---- Host Delegate (used by JamHttpServer & JamRelayClient) ----

    private static final JamHttpServer.JamHostDelegate HOST_DELEGATE = new JamHttpServer.JamHostDelegate() {
        @Override
        public JamSessionState getStateSnapshot() {
            return state;
        }

        @Override
        public List<JamTrack> searchTracks(String query, int limit) throws IOException {
            return JamTidalApiClient.searchTracks(query, limit);
        }

        @Override
        public String addTrack(JamTrack track, boolean playNext, String participantId, String participantName) {
            return addTrack(track, playNext, participantId, participantName, "");
        }

        @Override
        public String addTrack(JamTrack track, boolean playNext, String participantId, String participantName, String participantAvatarUrl) {
            if (track == null || track.trackId == null || track.trackId.trim().isEmpty()) {
                return "Missing trackId";
            }
            JamSessionState cur = state;
            if (playNext && cur != null && cur.permissions != null && !cur.permissions.allowGuestPlayNext
                    && !HOST_PARTICIPANT_ID.equals(participantId)) {
                playNext = false;
            }
            JamTrack enriched = JamTidalApiClient.fetchTrackDetails(track.trackId.trim());
            JamTrack source = copyTrack(enriched != null ? enriched : track);
            // Fill any missing fields from submitted track without mutating API cache entries.
            if (source.title == null || source.title.isEmpty()) source.title = nonNull(track.title);
            if (source.artist == null || source.artist.isEmpty()) source.artist = nonNull(track.artist);
            if (source.album == null || source.album.isEmpty()) source.album = nonNull(track.album);
            if (source.coverUuid == null || source.coverUuid.isEmpty()) source.coverUuid = nonNull(track.coverUuid);
            if (source.durationSec <= 0) source.durationSec = track.durationSec;

            int trackIdInt = parseIntSafe(source.trackId, 0);
            if (trackIdInt <= 0) {
                return "Invalid TIDAL track ID";
            }
            String[] fields = new String[]{
                    nonNull(source.title),
                    nonNull(source.version),
                    nonNull(source.album),
                    nonNull(source.coverUuid),
                    nonNull(source.artist),
            };
            int[] nums = new int[]{
                    trackIdInt,
                    Math.max(0, source.durationSec),
                    Math.max(0, source.trackNumber),
                    Math.max(1, source.volumeNumber),
                    Math.max(0, source.albumId),
                    Math.max(0, source.artistId),
            };
            Object built = JamTidalBridge.buildTrack(
                    fields,
                    nums,
                    source.explicit,
                    source.audioModes,
                    source.mediaTags
            );
            if (built == null) {
                return "Failed to build TIDAL track model";
            }
            String cleanName = (participantName != null && !participantName.trim().isEmpty())
                    ? participantName.trim() : "Guest";
            String resolvedAvatar = participantAvatarUrl != null ? participantAvatarUrl.trim() : "";
            if (resolvedAvatar.isEmpty() && participantId != null && !participantId.isEmpty()) {
                JamParticipant p = hostParticipants.get(participantId);
                if (p != null && p.avatarUrl != null && !p.avatarUrl.isEmpty()) {
                    resolvedAvatar = p.avatarUrl;
                }
            }
            String cleanTrackId = source.trackId.trim();
            TrackAttribution pendingAttr = new TrackAttribution(
                    cleanName,
                    participantId != null ? participantId : "",
                    resolvedAvatar,
                    System.currentTimeMillis()
            );
            TrackAttribution previousAttr = trackAttributionByTrackId.put(cleanTrackId, pendingAttr);

            final boolean doPlayNext = playNext;
            Boolean ok = runOnMainSync(() -> JamTidalBridge.nativeEnqueueTrack(built, doPlayNext));
            if (ok == null || !ok) {
                if (previousAttr != null) {
                    trackAttributionByTrackId.put(cleanTrackId, previousAttr);
                } else {
                    trackAttributionByTrackId.remove(cleanTrackId);
                }
                return "Could not enqueue track on host";
            }
            refreshHostState(true);
            return null;
        }

        @Override
        public String removeTrack(int queueIndex, String queueUid, String participantId) {
            JamSessionState cur = state;
            if (cur == null) return "Session not active";
            boolean isHost = HOST_PARTICIPANT_ID.equals(participantId);
            boolean allowAny = isHost || (cur.permissions != null && cur.permissions.allowGuestQueueEdit);

            int targetIdx = queueIndex;
            JamTrack matched = null;
            for (JamTrack t : cur.queue) {
                if (queueUid != null && !queueUid.isEmpty() && queueUid.equals(t.queueUid)) {
                    targetIdx = t.queueIndex;
                    matched = t;
                    break;
                }
                if (targetIdx >= 0 && t.queueIndex == targetIdx) {
                    matched = t;
                    break;
                }
            }
            if (targetIdx < 0 || (matched != null && matched.isCurrent)) {
                return "Cannot remove currently playing track";
            }
            boolean isOwn = matched != null && participantId != null && !participantId.isEmpty()
                    && participantId.equals(matched.addedById);
            if (!allowAny && !isOwn) {
                return "FORBIDDEN:Host has disabled editing other guests' queue items";
            }
            final int fallbackIdx = targetIdx;
            final String uidToMatch = queueUid != null ? queueUid : "";
            String rmErr = runOnMainSync(() -> {
                Object[] snap = JamTidalBridge.nativeGetPlaybackSnapshot();
                if (snap == null || snap.length < 5 || !(snap[4] instanceof List)) {
                    return "Queue unavailable";
                }
                List<?> live = (List<?>) snap[4];
                int curIdx = (snap[3] instanceof Integer) ? (Integer) snap[3] : -1;
                int resolved = resolveLiveQueueIndex(live, uidToMatch, fallbackIdx);
                if (resolved < 0 || resolved >= live.size()) {
                    return "Track no longer in queue";
                }
                if (resolved == curIdx) {
                    return "Cannot remove currently playing track";
                }
                JamTidalBridge.nativeRemoveQueueItem(resolved);
                return null;
            });
            if (rmErr != null) {
                return rmErr;
            }
            refreshHostState(true);
            return null;
        }

        @Override
        public String addTracksBatch(
                List<JamTrack> tracks,
                boolean playNext,
                String participantId,
                String participantName,
                String participantAvatarUrl
        ) {
            if (tracks == null || tracks.isEmpty()) {
                return "Missing tracks";
            }
            JamSessionState cur = state;
            if (playNext && cur != null && cur.permissions != null && !cur.permissions.allowGuestPlayNext
                    && !HOST_PARTICIPANT_ID.equals(participantId)) {
                playNext = false;
            }
            String cleanName = (participantName != null && !participantName.trim().isEmpty())
                    ? participantName.trim() : "Guest";
            String resolvedAvatar = participantAvatarUrl != null ? participantAvatarUrl.trim() : "";
            if (resolvedAvatar.isEmpty() && participantId != null && !participantId.isEmpty()) {
                JamParticipant p = hostParticipants.get(participantId);
                if (p != null && p.avatarUrl != null && !p.avatarUrl.isEmpty()) {
                    resolvedAvatar = p.avatarUrl;
                }
            }
            int limit = Math.min(tracks.size(), 50);
            List<Object> builtList = new ArrayList<>(limit);
            List<String> addedIds = new ArrayList<>(limit);
            long now = System.currentTimeMillis();
            for (int i = 0; i < limit; i++) {
                JamTrack track = tracks.get(i);
                if (track == null || track.trackId == null || track.trackId.trim().isEmpty()) {
                    continue;
                }
                Object built = buildNativeTrackFromJam(track);
                if (built == null) {
                    continue;
                }
                String cleanTrackId = track.trackId.trim();
                trackAttributionByTrackId.put(
                        cleanTrackId,
                        new TrackAttribution(cleanName, participantId != null ? participantId : "", resolvedAvatar, now)
                );
                builtList.add(built);
                addedIds.add(cleanTrackId);
            }
            if (builtList.isEmpty()) {
                return "Failed to build TIDAL track models";
            }
            final boolean doPlayNext = playNext;
            Boolean ok = runOnMainSync(() -> JamTidalBridge.nativeEnqueueTracks(builtList, doPlayNext));
            if (ok == null || !ok) {
                for (String id : addedIds) {
                    trackAttributionByTrackId.remove(id);
                }
                return "Could not enqueue tracks on host";
            }
            refreshHostState(true);
            return null;
        }

        @Override
        public String playTrackNow(
                JamTrack track,
                String participantId,
                String participantName,
                String participantAvatarUrl
        ) {
            JamSessionState cur = state;
            if (cur == null) return "Session not active";
            boolean isHost = HOST_PARTICIPANT_ID.equals(participantId);
            if (!isHost && (cur.permissions == null || !cur.permissions.allowGuestPlaybackControl)) {
                return "FORBIDDEN:Host has disabled guest playback controls";
            }
            if (track == null || track.trackId == null || track.trackId.trim().isEmpty()) {
                return "Missing trackId";
            }
            Object built = buildNativeTrackFromJam(track);
            if (built == null) {
                return "Failed to build TIDAL track model";
            }
            String cleanName = (participantName != null && !participantName.trim().isEmpty())
                    ? participantName.trim() : "Guest";
            String resolvedAvatar = participantAvatarUrl != null ? participantAvatarUrl.trim() : "";
            if (resolvedAvatar.isEmpty() && participantId != null && !participantId.isEmpty()) {
                JamParticipant p = hostParticipants.get(participantId);
                if (p != null && p.avatarUrl != null && !p.avatarUrl.isEmpty()) {
                    resolvedAvatar = p.avatarUrl;
                }
            }
            String cleanTrackId = track.trackId.trim();
            TrackAttribution previousAttr = trackAttributionByTrackId.put(
                    cleanTrackId,
                    new TrackAttribution(cleanName, participantId != null ? participantId : "", resolvedAvatar, System.currentTimeMillis())
            );
            String err = runOnMainSync(() -> {
                Object[] beforeSnap = JamTidalBridge.nativeGetPlaybackSnapshot();
                boolean wasEmpty = true;
                if (beforeSnap != null && beforeSnap.length >= 5 && beforeSnap[4] instanceof List) {
                    wasEmpty = ((List<?>) beforeSnap[4]).isEmpty();
                }
                boolean enqueued = JamTidalBridge.nativeEnqueueTrack(built, true);
                if (!enqueued) {
                    return "Could not play track on host";
                }
                if (!wasEmpty) {
                    Object[] afterSnap = JamTidalBridge.nativeGetPlaybackSnapshot();
                    if (afterSnap != null && afterSnap.length >= 5 && afterSnap[4] instanceof List) {
                        int curIdx = (afterSnap[3] instanceof Integer) ? (Integer) afterSnap[3] : -1;
                        int size = ((List<?>) afterSnap[4]).size();
                        int targetIdx = curIdx + 1;
                        if (targetIdx >= 0 && targetIdx < size) {
                            JamTidalBridge.nativePlayQueuePosition(targetIdx);
                        } else {
                            JamTidalBridge.nativePlaybackAction(JamTidalBridge.PLAYBACK_NEXT, 0);
                        }
                    } else {
                        JamTidalBridge.nativePlaybackAction(JamTidalBridge.PLAYBACK_NEXT, 0);
                    }
                }
                return null;
            });
            if (err != null) {
                if (previousAttr != null) {
                    trackAttributionByTrackId.put(cleanTrackId, previousAttr);
                } else {
                    trackAttributionByTrackId.remove(cleanTrackId);
                }
                return err;
            }
            refreshHostState(true);
            return null;
        }

        private Object buildNativeTrackFromJam(JamTrack track) {
            JamTrack enriched = JamTidalApiClient.fetchTrackDetails(track.trackId.trim());
            JamTrack source = copyTrack(enriched != null ? enriched : track);
            if (source.title == null || source.title.isEmpty()) source.title = nonNull(track.title);
            if (source.artist == null || source.artist.isEmpty()) source.artist = nonNull(track.artist);
            if (source.album == null || source.album.isEmpty()) source.album = nonNull(track.album);
            if (source.coverUuid == null || source.coverUuid.isEmpty()) source.coverUuid = nonNull(track.coverUuid);
            if (source.durationSec <= 0) source.durationSec = track.durationSec;

            int trackIdInt = parseIntSafe(source.trackId, 0);
            if (trackIdInt <= 0) {
                return null;
            }
            String[] fields = new String[]{
                    nonNull(source.title),
                    nonNull(source.version),
                    nonNull(source.album),
                    nonNull(source.coverUuid),
                    nonNull(source.artist),
            };
            int[] nums = new int[]{
                    trackIdInt,
                    Math.max(0, source.durationSec),
                    Math.max(0, source.trackNumber),
                    Math.max(1, source.volumeNumber),
                    Math.max(0, source.albumId),
                    Math.max(0, source.artistId),
            };
            return JamTidalBridge.buildTrack(
                    fields,
                    nums,
                    source.explicit,
                    source.audioModes,
                    source.mediaTags
            );
        }

        @Override
        public String reorderQueue(List<String> orderedUids, String participantId) {
            JamSessionState cur = state;
            if (cur == null) return "Session not active";
            boolean isHost = HOST_PARTICIPANT_ID.equals(participantId);
            boolean allowAny = isHost || (cur.permissions != null && cur.permissions.allowGuestQueueEdit);
            if (!allowAny) {
                return "FORBIDDEN:Host has disabled editing the Jam queue";
            }
            if (orderedUids == null || orderedUids.isEmpty()) {
                return "Missing queue order";
            }
            String err = runOnMainSync(() -> {
                Object[] snap = JamTidalBridge.nativeGetPlaybackSnapshot();
                if (snap == null || snap.length < 5 || !(snap[4] instanceof List)) {
                    return "Queue unavailable";
                }
                List<?> live = (List<?>) snap[4];
                if (live.isEmpty()) {
                    return null;
                }
                int curIdx = (snap[3] instanceof Integer) ? (Integer) snap[3] : -1;
                String currentUid = "";
                Map<String, Object> itemByUid = new LinkedHashMap<>();
                List<String> liveUids = new ArrayList<>(live.size());
                for (int i = 0; i < live.size(); i++) {
                    Object item = live.get(i);
                    String uid = "";
                    try {
                        String[] s = JamTidalBridge.nativeExtractQueueItem(item);
                        if (s != null && s.length > 0 && s[0] != null) uid = s[0];
                    } catch (Throwable ignored) {
                    }
                    liveUids.add(uid);
                    if (!uid.isEmpty()) {
                        itemByUid.put(uid, item);
                        if (i == curIdx) {
                            currentUid = uid;
                        }
                    }
                }
                Set<String> windowSet = Collections.newSetFromMap(new LinkedHashMap<>());
                int firstSlot = -1;
                for (String uid : orderedUids) {
                    if (itemByUid.containsKey(uid) && windowSet.add(uid)) {
                        int idx = liveUids.indexOf(uid);
                        if (firstSlot < 0 || (idx >= 0 && idx < firstSlot)) {
                            firstSlot = idx;
                        }
                    }
                }
                if (windowSet.isEmpty() || firstSlot < 0) {
                    return "No matching queue items";
                }
                List<Object> reordered = new ArrayList<>(live.size());
                boolean inserted = false;
                for (int i = 0; i < live.size(); i++) {
                    if (i == firstSlot && !inserted) {
                        for (String uid : orderedUids) {
                            if (windowSet.remove(uid)) {
                                reordered.add(itemByUid.get(uid));
                            }
                        }
                        inserted = true;
                    }
                    String uid = liveUids.get(i);
                    if (uid.isEmpty() || !orderedUids.contains(uid)) {
                        reordered.add(live.get(i));
                    }
                }
                if (!inserted) {
                    for (String uid : orderedUids) {
                        Object item = itemByUid.get(uid);
                        if (item != null && !reordered.contains(item)) {
                            reordered.add(item);
                        }
                    }
                }
                int newCurPos = curIdx;
                if (!currentUid.isEmpty()) {
                    for (int i = 0; i < reordered.size(); i++) {
                        try {
                            String[] s = JamTidalBridge.nativeExtractQueueItem(reordered.get(i));
                            if (s != null && s.length > 0 && currentUid.equals(s[0])) {
                                newCurPos = i;
                                break;
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
                boolean ok = JamTidalBridge.nativeReorderQueue(reordered, Math.max(0, newCurPos));
                return ok ? null : "Could not reorder queue";
            });
            if (err != null) {
                return err;
            }
            refreshHostState(true);
            return null;
        }

        @Override
        public String playQueueIndex(int queueIndex, String participantId) {
            return playQueueIndex(queueIndex, "", participantId);
        }

        @Override
        public String playQueueIndex(int queueIndex, String queueUid, String participantId) {
            JamSessionState cur = state;
            if (cur == null) return "Session not active";
            boolean isHost = HOST_PARTICIPANT_ID.equals(participantId);
            if (!isHost && (cur.permissions == null || !cur.permissions.allowGuestPlaybackControl)) {
                return "FORBIDDEN:Host has disabled guest playback controls";
            }
            if (queueIndex < 0 && (queueUid == null || queueUid.isEmpty())) {
                return "Invalid queue index";
            }
            final int requestedIdx = queueIndex;
            final String uidToMatch = queueUid != null ? queueUid : "";
            String playErr = runOnMainSync(() -> {
                Object[] snap = JamTidalBridge.nativeGetPlaybackSnapshot();
                if (snap == null || snap.length < 5 || !(snap[4] instanceof List)) {
                    return "Queue unavailable";
                }
                List<?> live = (List<?>) snap[4];
                int resolved = resolveLiveQueueIndex(live, uidToMatch, requestedIdx);
                if (resolved < 0 || resolved >= live.size()) {
                    return "Invalid queue index";
                }
                JamTidalBridge.nativePlayQueuePosition(resolved);
                return null;
            });
            if (playErr != null) {
                return playErr;
            }
            refreshHostState(true);
            return null;
        }

        @Override
        public String playbackControl(String action, int positionMs, String participantId) {
            JamSessionState cur = state;
            if (cur == null) return "Session not active";
            boolean isHost = HOST_PARTICIPANT_ID.equals(participantId);
            if (!isHost && (cur.permissions == null || !cur.permissions.allowGuestPlaybackControl)) {
                return "FORBIDDEN:Host has disabled guest playback controls";
            }
            int code;
            String act = action != null ? action.toLowerCase(Locale.ROOT) : "";
            switch (act) {
                case "play": code = JamTidalBridge.PLAYBACK_PLAY; break;
                case "pause": code = JamTidalBridge.PLAYBACK_PAUSE; break;
                case "toggle": code = JamTidalBridge.PLAYBACK_TOGGLE; break;
                case "next": code = JamTidalBridge.PLAYBACK_NEXT; break;
                case "previous":
                case "prev": code = JamTidalBridge.PLAYBACK_PREVIOUS; break;
                case "seek": code = JamTidalBridge.PLAYBACK_SEEK; break;
                case "shuffle": code = JamTidalBridge.PLAYBACK_TOGGLE_SHUFFLE; break;
                case "repeat": code = JamTidalBridge.PLAYBACK_CYCLE_REPEAT; break;
                case "repeat_off": code = JamTidalBridge.PLAYBACK_REPEAT_OFF; break;
                case "repeat_all": code = JamTidalBridge.PLAYBACK_REPEAT_ALL; break;
                case "repeat_one": code = JamTidalBridge.PLAYBACK_REPEAT_ONE; break;
                default: return "Unknown playback action";
            }
            final int c = code;
            runOnMainSync(() -> {
                JamTidalBridge.nativePlaybackAction(c, Math.max(0, positionMs));
                return null;
            });
            refreshHostState(true);
            return null;
        }

        @Override
        public JamParticipant registerParticipant(String name, String clientType) {
            return registerParticipant(name, clientType, "", "");
        }

        @Override
        public JamParticipant registerParticipant(String name, String clientType, String avatarUrl) {
            return registerParticipant(name, clientType, avatarUrl, "");
        }

        @Override
        public JamParticipant registerParticipant(String name, String clientType, String avatarUrl, String existingParticipantId) {
            String cleanName = (name != null && !name.trim().isEmpty()) ? name.trim() : "Guest";
            String cleanType = "app".equalsIgnoreCase(clientType) ? "app" : "web";
            String cleanAvatar = avatarUrl != null ? avatarUrl.trim() : "";
            long now = System.currentTimeMillis();
            if (existingParticipantId != null && !existingParticipantId.trim().isEmpty()
                    && !HOST_PARTICIPANT_ID.equals(existingParticipantId.trim())) {
                JamParticipant existing = hostParticipants.get(existingParticipantId.trim());
                if (existing != null) {
                    existing.name = cleanName;
                    existing.clientType = cleanType;
                    if (!cleanAvatar.isEmpty()) {
                        existing.avatarUrl = cleanAvatar;
                    }
                    existing.lastSeenMs = now;
                    refreshHostState(true);
                    return existing;
                }
            }
            String pid = UUID.randomUUID().toString().substring(0, 12);
            JamParticipant p = new JamParticipant(pid, cleanName, "guest", cleanType, cleanAvatar, now);
            hostParticipants.put(pid, p);
            refreshHostState(true);
            return p;
        }

        @Override
        public void unregisterParticipant(String participantId) {
            if (participantId != null && !HOST_PARTICIPANT_ID.equals(participantId)) {
                hostParticipants.remove(participantId);
                refreshHostState(true);
            }
        }

        @Override
        public void touchParticipant(String participantId) {
            if (participantId == null || participantId.isEmpty()) return;
            JamParticipant p = hostParticipants.get(participantId);
            if (p != null) {
                p.lastSeenMs = System.currentTimeMillis();
            }
        }

        @Override
        public boolean validateToken(String token) {
            JamSessionState cur = state;
            if (cur == null || cur.joinToken == null || cur.joinToken.isEmpty()) {
                return false;
            }
            return cur.joinToken.equals(token);
        }
    };

    private static final JamRelayClient.HostRpcHandler HOST_RELAY_HANDLER = new JamRelayClient.HostRpcHandler() {
        @Override
        public Map<String, Object> handleRpc(String op, Map<String, Object> payload) throws Exception {
            Map<String, Object> resp = new LinkedHashMap<>();
            switch (op) {
                case "join": {
                    String name = JamJson.str(payload, "name", "Guest");
                    String avatarUrl = JamJson.str(payload, "avatarUrl", "");
                    JamParticipant p = HOST_DELEGATE.registerParticipant(name, "app", avatarUrl);
                    resp.put("participantId", p.id);
                    resp.put("participant", p.toMap());
                    JamSessionState st = state;
                    resp.put("state", st != null ? st.toMap(false) : null);
                    return resp;
                }
                case "leave": {
                    HOST_DELEGATE.unregisterParticipant(JamJson.str(payload, "participantId", ""));
                    resp.put("ok", true);
                    return resp;
                }
                case "search": {
                    String q = JamJson.str(payload, "query", "");
                    int lim = JamJson.intVal(payload, "limit", 25);
                    List<JamTrack> tracks = HOST_DELEGATE.searchTracks(q, lim);
                    List<Map<String, Object>> items = new ArrayList<>(tracks.size());
                    for (JamTrack t : tracks) items.add(t.toMap());
                    resp.put("items", items);
                    return resp;
                }
                case "queue_add": {
                    Map<String, Object> tm = JamJson.obj(payload, "track");
                    JamTrack t = tm != null ? JamTrack.fromMap(tm) : JamTrack.fromMap(payload);
                    String err = HOST_DELEGATE.addTrack(
                            t,
                            JamJson.boolVal(payload, "playNext", false),
                            JamJson.str(payload, "participantId", ""),
                            JamJson.str(payload, "participantName", "Guest"),
                            JamJson.str(payload, "participantAvatarUrl", "")
                    );
                    if (err != null) throw new IllegalStateException(err);
                    resp.put("ok", true);
                    return resp;
                }
                case "queue_add_batch": {
                    List<JamTrack> tracks = parseTrackList(JamJson.arr(payload, "tracks"));
                    String err = HOST_DELEGATE.addTracksBatch(
                            tracks,
                            JamJson.boolVal(payload, "playNext", false),
                            JamJson.str(payload, "participantId", ""),
                            JamJson.str(payload, "participantName", "Guest"),
                            JamJson.str(payload, "participantAvatarUrl", "")
                    );
                    if (err != null) throw new IllegalStateException(err);
                    resp.put("ok", true);
                    return resp;
                }
                case "queue_play_now": {
                    Map<String, Object> tm = JamJson.obj(payload, "track");
                    JamTrack t = tm != null ? JamTrack.fromMap(tm) : JamTrack.fromMap(payload);
                    String err = HOST_DELEGATE.playTrackNow(
                            t,
                            JamJson.str(payload, "participantId", ""),
                            JamJson.str(payload, "participantName", "Guest"),
                            JamJson.str(payload, "participantAvatarUrl", "")
                    );
                    if (err != null) throw new IllegalStateException(err);
                    resp.put("ok", true);
                    return resp;
                }
                case "queue_remove": {
                    String err = HOST_DELEGATE.removeTrack(
                            JamJson.intVal(payload, "queueIndex", -1),
                            JamJson.str(payload, "queueUid", ""),
                            JamJson.str(payload, "participantId", "")
                    );
                    if (err != null) throw new IllegalStateException(err);
                    resp.put("ok", true);
                    return resp;
                }
                case "queue_reorder": {
                    List<Object> arr = JamJson.arr(payload, "uids");
                    List<String> uids = new ArrayList<>();
                    if (arr != null) {
                        for (Object o : arr) {
                            if (o != null) {
                                String s = String.valueOf(o).trim();
                                if (!s.isEmpty()) uids.add(s);
                            }
                        }
                    }
                    String err = HOST_DELEGATE.reorderQueue(uids, JamJson.str(payload, "participantId", ""));
                    if (err != null) throw new IllegalStateException(err);
                    resp.put("ok", true);
                    return resp;
                }
                case "queue_play": {
                    String err = HOST_DELEGATE.playQueueIndex(
                            JamJson.intVal(payload, "queueIndex", -1),
                            JamJson.str(payload, "queueUid", ""),
                            JamJson.str(payload, "participantId", "")
                    );
                    if (err != null) throw new IllegalStateException(err);
                    resp.put("ok", true);
                    return resp;
                }
                case "playback_control": {
                    String err = HOST_DELEGATE.playbackControl(
                            JamJson.str(payload, "action", ""),
                            JamJson.intVal(payload, "positionMs", 0),
                            JamJson.str(payload, "participantId", "")
                    );
                    if (err != null) throw new IllegalStateException(err);
                    resp.put("ok", true);
                    return resp;
                }
                default:
                    throw new IllegalArgumentException("Unknown op: " + op);
            }
        }

        @Override
        public void onConnectionChanged(boolean connected) {
            relayConnected = connected;
            if (connected) {
                JamSessionState st = state;
                JamRelayClient rc = relayClient;
                if (st != null && rc != null) {
                    rc.sendStateUpdate(st.toPublicJson());
                }
            }
            notifyListeners();
        }
    };

    // ---- Guest Lifecycle (Variant B App-to-App) ----

    public static void joinFromInput(String rawInput, String displayName, Callback callback) {
        JoinTarget target = JamModels.parseJoinInput(rawInput);
        if (!target.isValid()) {
            if (callback != null) {
                MAIN_HANDLER.post(() -> callback.onError("Invalid Jam link or room code"));
            }
            return;
        }
        if (target.kind == JoinTarget.KIND_LAN) {
            joinLanJam(target.baseUrl, target.token, displayName, callback);
        } else if (target.kind == JoinTarget.KIND_RELAY) {
            joinRelayJam(target.baseUrl, target.sessionCode, target.token, displayName, callback);
        } else if (target.kind == JoinTarget.KIND_ROOM_CODE) {
            // Try matching nearby LAN jam first
            for (DiscoveredJam j : getNearbyJams()) {
                if (target.sessionCode.equalsIgnoreCase(JamModels.normalizeSessionCode(j.sessionCode))) {
                    joinLanJam(j.baseUrl(), j.joinToken, displayName, callback);
                    return;
                }
            }
            // Otherwise fall back to configured relay server
            String relayUrl = JamConfig.getRelayServerUrl();
            if (!relayUrl.isEmpty()) {
                joinRelayJam(relayUrl, target.sessionCode, "", displayName, callback);
            } else if (callback != null) {
                MAIN_HANDLER.post(() -> callback.onError(
                        "No Wi-Fi Jam with code " + target.sessionCode + " found"));
            }
        }
    }

    public static void joinLanJam(String baseUrl, String token, String displayName, Callback callback) {
        IO_EXEC.execute(() -> {
            try {
                stopSessionInternal(false);
                ensureTidalProfileLoadedSync(1800L);
                String cleanBase = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
                String name = (displayName != null && !displayName.trim().isEmpty())
                        ? displayName.trim() : getEffectiveDisplayName();
                String avatarUrl = getEffectiveAvatarUrl();

                Map<String, Object> joinBody = new LinkedHashMap<>();
                joinBody.put("name", name);
                joinBody.put("clientType", "app");
                joinBody.put("avatarUrl", avatarUrl);
                JamRawHttpClient.HttpResponse resp = JamRawHttpClient.postJson(
                        cleanBase + "/api/join",
                        token,
                        JamJson.stringify(joinBody)
                );
                if (!resp.isSuccessful()) {
                    throw new IOException(extractError(resp.body, "HTTP " + resp.statusCode));
                }
                Map<String, Object> json = JamJson.parseObject(resp.body);
                String pid = JamJson.str(json, "participantId", "");
                Map<String, Object> stMap = JamJson.obj(json, "state");
                JamSessionState st = stMap != null ? JamSessionState.fromMap(stMap) : new JamSessionState();
                st.mode = JamModels.MODE_GUEST;
                st.lanUrl = cleanBase + "/?t=" + token;

                synchronized (JamSessionManager.class) {
                    mode = JamModels.MODE_GUEST;
                    guestTransport = "lan";
                    guestBaseUrl = cleanBase;
                    guestToken = token != null ? token : "";
                    guestParticipantId = pid;
                    guestDisplayName = name;
                    state = st;
                    guestStopFlag = new AtomicBoolean(false);
                }

                acquireCpuWakeLock();
                acquireWifiLock();
                syncForegroundService();
                JamGuestPlaybackController.getInstance().activateWithState(st);
                startGuestSseLoop(guestStopFlag, cleanBase, guestToken, pid);
                notifyListeners();
                if (callback != null) {
                    MAIN_HANDLER.post(callback::onSuccess);
                }
            } catch (Throwable t) {
                stopSessionInternal(true);
                if (callback != null) {
                    String msg = t.getMessage() != null ? t.getMessage() : "Could not join Jam";
                    MAIN_HANDLER.post(() -> callback.onError(msg));
                }
            }
        });
    }

    public static void joinRelayJam(
            String relayUrl,
            String roomCode,
            String token,
            String displayName,
            Callback callback
    ) {
        IO_EXEC.execute(() -> {
            try {
                stopSessionInternal(false);
                ensureTidalProfileLoadedSync(1800L);
                String name = (displayName != null && !displayName.trim().isEmpty())
                        ? displayName.trim() : getEffectiveDisplayName();
                String avatarUrl = getEffectiveAvatarUrl();

                CountDownLatch connectedLatch = new CountDownLatch(1);
                AtomicReference<String> connErr = new AtomicReference<>(null);
                JamRelayClient rc = new JamRelayClient();
                synchronized (JamSessionManager.class) {
                    relayClient = rc;
                    mode = JamModels.MODE_GUEST;
                    guestTransport = "relay";
                    guestBaseUrl = relayUrl;
                    guestToken = token != null ? token : "";
                    guestDisplayName = name;
                }
                rc.connectAsGuest(relayUrl, roomCode, token, new JamRelayClient.GuestEventHandler() {
                    @Override
                    public void onStateUpdate(String stateJson) {
                        JamSessionState next = JamSessionState.fromJson(stateJson);
                        if (next != null) {
                            if (next.ended) {
                                handleHostEndedJam();
                                return;
                            }
                            next.mode = JamModels.MODE_GUEST;
                            state = next;
                            JamGuestPlaybackController.getInstance().onRemoteStateUpdated(next);
                            notifyListeners();
                        }
                    }

                    @Override
                    public void onConnectionChanged(boolean connected, String reason) {
                        relayConnected = connected;
                        if (connected) {
                            connectedLatch.countDown();
                        } else if (connectedLatch.getCount() > 0 && reason != null && !reason.isEmpty()) {
                            connErr.compareAndSet(null, reason);
                            connectedLatch.countDown();
                        }
                        notifyListeners();
                    }
                });

                if (!connectedLatch.await(8, TimeUnit.SECONDS)) {
                    throw new IOException(connErr.get() != null ? connErr.get() : "Relay connection timed out");
                }

                Map<String, Object> joinPayload = new LinkedHashMap<>();
                joinPayload.put("name", name);
                joinPayload.put("clientType", "app");
                joinPayload.put("avatarUrl", avatarUrl);
                Map<String, Object> joinResp = rc.sendRpc("join", joinPayload);
                guestParticipantId = JamJson.str(joinResp, "participantId", "");
                Map<String, Object> stMap = JamJson.obj(joinResp, "state");
                if (stMap != null) {
                    JamSessionState st = JamSessionState.fromMap(stMap);
                    st.mode = JamModels.MODE_GUEST;
                    state = st;
                }
                acquireCpuWakeLock();
                acquireWifiLock();
                syncForegroundService();
                JamGuestPlaybackController.getInstance().activateWithState(state);
                notifyListeners();
                if (callback != null) {
                    MAIN_HANDLER.post(callback::onSuccess);
                }
            } catch (Throwable t) {
                stopSessionInternal(true);
                if (callback != null) {
                    String msg = t.getMessage() != null ? t.getMessage() : "Could not join Relay Jam";
                    MAIN_HANDLER.post(() -> callback.onError(msg));
                }
            }
        });
    }

    private static void startGuestSseLoop(AtomicBoolean stop, String baseUrl, String token, String pid) {
        Thread t = new Thread(() -> {
            String sseUrl;
            try {
                sseUrl = baseUrl + "/api/events?t=" + URLEncoder.encode(token, StandardCharsets.UTF_8.name())
                        + "&pid=" + URLEncoder.encode(pid, StandardCharsets.UTF_8.name());
            } catch (Exception e) {
                sseUrl = baseUrl + "/api/events";
            }
            while (!stop.get() && mode == JamModels.MODE_GUEST) {
                JamRawHttpClient.streamSse(sseUrl, token, new JamRawHttpClient.SseListener() {
                    @Override
                    public void onConnected() {
                        stopGuestPoller();
                    }

                    @Override
                    public void onEvent(String eventName, String data) {
                        if ("ended".equals(eventName)) {
                            handleHostEndedJam();
                            return;
                        }
                        if ("state".equals(eventName) && data != null) {
                            JamSessionState next = JamSessionState.fromJson(data);
                            if (next != null) {
                                if (next.ended) {
                                    handleHostEndedJam();
                                    return;
                                }
                                next.mode = JamModels.MODE_GUEST;
                                state = next;
                                JamGuestPlaybackController.getInstance().onRemoteStateUpdated(next);
                                syncForegroundService();
                                notifyListeners();
                            }
                        }
                    }

                    @Override
                    public void onDisconnected(Throwable error) {
                        if (!stop.get()) {
                            startGuestFallbackPoller(stop, baseUrl, token, pid);
                        }
                    }
                }, stop);
                if (stop.get()) break;
                try {
                    Thread.sleep(2500);
                } catch (InterruptedException ie) {
                    break;
                }
            }
        }, "JamGuestSse");
        t.setDaemon(true);
        guestSseThread = t;
        t.start();
    }

    private static synchronized void startGuestFallbackPoller(AtomicBoolean stop, String baseUrl, String token, String pid) {
        if (guestPoller != null || stop.get()) return;
        guestPoller = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "JamGuestPoll");
            t.setDaemon(true);
            return t;
        });
        guestPoller.scheduleAtFixedRate(() -> {
            if (stop.get() || mode != JamModels.MODE_GUEST) return;
            try {
                JamRawHttpClient.HttpResponse resp = JamRawHttpClient.get(
                        baseUrl + "/api/state?pid=" + pid, token);
                if (resp.isSuccessful()) {
                    JamSessionState next = JamSessionState.fromJson(resp.body);
                    if (next != null) {
                        if (next.ended) {
                            handleHostEndedJam();
                            return;
                        }
                        next.mode = JamModels.MODE_GUEST;
                        state = next;
                        JamGuestPlaybackController.getInstance().onRemoteStateUpdated(next);
                        syncForegroundService();
                        notifyListeners();
                    }
                }
            } catch (Throwable ignored) {
            }
        }, 1, 2500, TimeUnit.MILLISECONDS);
    }

    private static synchronized void stopGuestPoller() {
        if (guestPoller != null) {
            guestPoller.shutdownNow();
            guestPoller = null;
        }
    }

    // ---- Guest Actions ----

    public static void guestSearch(String query, int limit, SearchCallback callback) {
        IO_EXEC.execute(() -> {
            try {
                List<JamTrack> results;
                if ("relay".equals(guestTransport) && relayClient != null) {
                    Map<String, Object> req = new LinkedHashMap<>();
                    req.put("query", query);
                    req.put("limit", limit);
                    Map<String, Object> resp = relayClient.sendRpc("search", req);
                    results = parseTrackList(JamJson.arr(resp, "items"));
                } else if ("lan".equals(guestTransport)) {
                    String qEnc = URLEncoder.encode(query != null ? query : "", StandardCharsets.UTF_8.name());
                    JamRawHttpClient.HttpResponse resp = JamRawHttpClient.get(
                            guestBaseUrl + "/api/search?q=" + qEnc + "&limit=" + limit + "&pid=" + guestParticipantId,
                            guestToken
                    );
                    if (!resp.isSuccessful()) {
                        throw new IOException(extractError(resp.body, "Search failed (" + resp.statusCode + ")"));
                    }
                    results = parseTrackList(JamJson.arr(JamJson.parseObject(resp.body), "items"));
                } else {
                    results = Collections.emptyList();
                }
                if (callback != null) {
                    final List<JamTrack> out = results;
                    MAIN_HANDLER.post(() -> callback.onResults(out));
                }
            } catch (Throwable t) {
                if (callback != null) {
                    String msg = t.getMessage() != null ? t.getMessage() : "Search error";
                    MAIN_HANDLER.post(() -> callback.onError(msg));
                }
            }
        });
    }

    public static void guestAddTrack(JamTrack track, boolean playNext, Callback callback) {
        IO_EXEC.execute(() -> {
            try {
                Map<String, Object> req = new LinkedHashMap<>();
                req.put("track", track.toMap());
                req.put("playNext", playNext);
                req.put("participantId", guestParticipantId);
                req.put("participantName", guestDisplayName);
                req.put("participantAvatarUrl", getEffectiveAvatarUrl());
                if ("relay".equals(guestTransport) && relayClient != null) {
                    relayClient.sendRpc("queue_add", req);
                } else if ("lan".equals(guestTransport)) {
                    JamRawHttpClient.HttpResponse resp = JamRawHttpClient.postJson(
                            guestBaseUrl + "/api/queue/add", guestToken, JamJson.stringify(req));
                    if (!resp.isSuccessful()) {
                        throw new IOException(extractError(resp.body, "HTTP " + resp.statusCode));
                    }
                }
                if (callback != null) MAIN_HANDLER.post(callback::onSuccess);
            } catch (Throwable t) {
                if (callback != null) {
                    String msg = t.getMessage() != null ? t.getMessage() : "Failed adding track";
                    MAIN_HANDLER.post(() -> callback.onError(msg));
                }
            }
        });
    }

    public static void guestRemoveTrack(int queueIndex, String queueUid, Callback callback) {
        IO_EXEC.execute(() -> {
            try {
                Map<String, Object> req = new LinkedHashMap<>();
                req.put("queueIndex", queueIndex);
                req.put("queueUid", queueUid != null ? queueUid : "");
                req.put("participantId", guestParticipantId);
                if ("relay".equals(guestTransport) && relayClient != null) {
                    relayClient.sendRpc("queue_remove", req);
                } else if ("lan".equals(guestTransport)) {
                    JamRawHttpClient.HttpResponse resp = JamRawHttpClient.postJson(
                            guestBaseUrl + "/api/queue/remove", guestToken, JamJson.stringify(req));
                    if (!resp.isSuccessful()) {
                        throw new IOException(extractError(resp.body, "HTTP " + resp.statusCode));
                    }
                }
                if (callback != null) MAIN_HANDLER.post(callback::onSuccess);
            } catch (Throwable t) {
                if (callback != null) {
                    String msg = t.getMessage() != null ? t.getMessage() : "Failed removing track";
                    MAIN_HANDLER.post(() -> callback.onError(msg));
                }
            }
        });
    }

    public static void guestPlayQueueIndex(int queueIndex, Callback callback) {
        guestPlayQueueIndex(queueIndex, "", callback);
    }

    public static void guestPlayQueueIndex(int queueIndex, String queueUid, Callback callback) {
        IO_EXEC.execute(() -> {
            try {
                Map<String, Object> req = new LinkedHashMap<>();
                req.put("queueIndex", queueIndex);
                req.put("queueUid", queueUid != null ? queueUid : "");
                req.put("participantId", guestParticipantId);
                if ("relay".equals(guestTransport) && relayClient != null) {
                    relayClient.sendRpc("queue_play", req);
                } else if ("lan".equals(guestTransport)) {
                    JamRawHttpClient.HttpResponse resp = JamRawHttpClient.postJson(
                            guestBaseUrl + "/api/queue/play", guestToken, JamJson.stringify(req));
                    if (!resp.isSuccessful()) {
                        throw new IOException(extractError(resp.body, "HTTP " + resp.statusCode));
                    }
                }
                if (callback != null) MAIN_HANDLER.post(callback::onSuccess);
            } catch (Throwable t) {
                if (callback != null) {
                    String msg = t.getMessage() != null ? t.getMessage() : "Playback control failed";
                    MAIN_HANDLER.post(() -> callback.onError(msg));
                }
            }
        });
    }

    public static void guestAddTracksBatch(List<JamTrack> tracks, boolean playNext, Callback callback) {
        if (tracks == null || tracks.isEmpty()) {
            return;
        }
        IO_EXEC.execute(() -> {
            try {
                List<Map<String, Object>> trackMaps = new ArrayList<>(tracks.size());
                for (JamTrack t : tracks) {
                    if (t != null) trackMaps.add(t.toMap());
                }
                Map<String, Object> req = new LinkedHashMap<>();
                req.put("tracks", trackMaps);
                req.put("playNext", playNext);
                req.put("participantId", guestParticipantId);
                req.put("participantName", guestDisplayName);
                req.put("participantAvatarUrl", getEffectiveAvatarUrl());
                if ("relay".equals(guestTransport) && relayClient != null) {
                    relayClient.sendRpc("queue_add_batch", req);
                } else if ("lan".equals(guestTransport)) {
                    JamRawHttpClient.HttpResponse resp = JamRawHttpClient.postJson(
                            guestBaseUrl + "/api/queue/add-batch", guestToken, JamJson.stringify(req));
                    if (resp.statusCode == 404) {
                        for (JamTrack t : tracks) {
                            Map<String, Object> single = new LinkedHashMap<>();
                            single.put("track", t.toMap());
                            single.put("playNext", playNext);
                            single.put("participantId", guestParticipantId);
                            single.put("participantName", guestDisplayName);
                            single.put("participantAvatarUrl", getEffectiveAvatarUrl());
                            JamRawHttpClient.postJson(guestBaseUrl + "/api/queue/add", guestToken, JamJson.stringify(single));
                        }
                    } else if (!resp.isSuccessful()) {
                        throw new IOException(extractError(resp.body, "HTTP " + resp.statusCode));
                    }
                }
                if (callback != null) MAIN_HANDLER.post(callback::onSuccess);
            } catch (Throwable t) {
                if (callback != null) {
                    String msg = t.getMessage() != null ? t.getMessage() : "Failed adding tracks";
                    MAIN_HANDLER.post(() -> callback.onError(msg));
                }
            }
        });
    }

    public static void guestPlayTrackNow(JamTrack track, Callback callback) {
        if (track == null) {
            return;
        }
        IO_EXEC.execute(() -> {
            try {
                Map<String, Object> req = new LinkedHashMap<>();
                req.put("track", track.toMap());
                req.put("participantId", guestParticipantId);
                req.put("participantName", guestDisplayName);
                req.put("participantAvatarUrl", getEffectiveAvatarUrl());
                if ("relay".equals(guestTransport) && relayClient != null) {
                    relayClient.sendRpc("queue_play_now", req);
                } else if ("lan".equals(guestTransport)) {
                    JamRawHttpClient.HttpResponse resp = JamRawHttpClient.postJson(
                            guestBaseUrl + "/api/queue/play-now", guestToken, JamJson.stringify(req));
                    if (!resp.isSuccessful()) {
                        throw new IOException(extractError(resp.body, "HTTP " + resp.statusCode));
                    }
                }
                if (callback != null) MAIN_HANDLER.post(callback::onSuccess);
            } catch (Throwable t) {
                if (callback != null) {
                    String msg = t.getMessage() != null ? t.getMessage() : "Playback control failed";
                    MAIN_HANDLER.post(() -> callback.onError(msg));
                }
            }
        });
    }

    public static void guestReorderQueue(List<String> orderedUids, Callback callback) {
        if (orderedUids == null || orderedUids.isEmpty()) {
            return;
        }
        IO_EXEC.execute(() -> {
            try {
                Map<String, Object> req = new LinkedHashMap<>();
                req.put("uids", orderedUids);
                req.put("participantId", guestParticipantId);
                if ("relay".equals(guestTransport) && relayClient != null) {
                    relayClient.sendRpc("queue_reorder", req);
                } else if ("lan".equals(guestTransport)) {
                    JamRawHttpClient.HttpResponse resp = JamRawHttpClient.postJson(
                            guestBaseUrl + "/api/queue/reorder", guestToken, JamJson.stringify(req));
                    if (!resp.isSuccessful()) {
                        throw new IOException(extractError(resp.body, "HTTP " + resp.statusCode));
                    }
                }
                if (callback != null) MAIN_HANDLER.post(callback::onSuccess);
            } catch (Throwable t) {
                if (callback != null) {
                    String msg = t.getMessage() != null ? t.getMessage() : "Reorder failed";
                    MAIN_HANDLER.post(() -> callback.onError(msg));
                }
            }
        });
    }

    public static void guestPlaybackControl(String action, int positionMs, Callback callback) {
        IO_EXEC.execute(() -> {
            try {
                Map<String, Object> req = new LinkedHashMap<>();
                req.put("action", action);
                req.put("positionMs", positionMs);
                req.put("participantId", guestParticipantId);
                if ("relay".equals(guestTransport) && relayClient != null) {
                    relayClient.sendRpc("playback_control", req);
                } else if ("lan".equals(guestTransport)) {
                    JamRawHttpClient.HttpResponse resp = JamRawHttpClient.postJson(
                            guestBaseUrl + "/api/playback/control", guestToken, JamJson.stringify(req));
                    if (!resp.isSuccessful()) {
                        throw new IOException(extractError(resp.body, "HTTP " + resp.statusCode));
                    }
                }
                if (callback != null) MAIN_HANDLER.post(callback::onSuccess);
            } catch (Throwable t) {
                if (callback != null) {
                    String msg = t.getMessage() != null ? t.getMessage() : "Playback control failed";
                    MAIN_HANDLER.post(() -> callback.onError(msg));
                }
            }
        });
    }

    public static void enqueueTrackFromGuestApp(Object rawTrackObj, boolean playNext) {
        if (rawTrackObj == null || mode != JamModels.MODE_GUEST) {
            return;
        }
        String[] meta;
        try {
            meta = JamTidalBridge.nativeExtractTrackMetadata(rawTrackObj);
        } catch (Throwable t) {
            Log.w(TAG, "Failed extracting track metadata for Jam", t);
            return;
        }
        if (meta == null || meta.length < 12 || meta[0] == null || meta[0].isEmpty()) {
            return;
        }
        JamTrack track = new JamTrack();
        track.trackId = nonNull(meta[0]);
        track.title = nonNull(meta[1]);
        track.version = nonNull(meta[2]);
        track.artist = nonNull(meta[3]);
        track.album = nonNull(meta[4]);
        track.coverUuid = nonNull(meta[5]);
        track.durationSec = parseIntSafe(meta[6], 0);
        track.explicit = "1".equals(meta[7]);
        track.albumId = parseIntSafe(meta[8], 0);
        track.artistId = parseIntSafe(meta[9], 0);
        track.trackNumber = parseIntSafe(meta[10], 0);
        track.volumeNumber = parseIntSafe(meta[11], 1);

        boolean de = "de".equals(Locale.getDefault().getLanguage());
        JamSessionState st = state;
        String host = (st != null && st.hostName != null && !st.hostName.isEmpty()) ? st.hostName : "Host";
        guestAddTrack(track, playNext, new Callback() {
            @Override
            public void onSuccess() {
                String msg = de
                        ? (playNext ? "Als Nächstes in " + host + "s Jam" : "Zu " + host + "s Jam hinzugefügt")
                        : (playNext ? "Playing next in " + host + "'s Jam" : "Added to " + host + "'s Jam");
                showToast(msg);
            }

            @Override
            public void onError(String message) {
                showToast(message != null ? message : "Jam error");
            }
        });
    }

    // ---- Stop / Leave ----

    public static void stopSession() {
        IO_EXEC.execute(() -> stopSessionInternal(true));
    }

    private static void handleHostEndedJam() {
        if (mode != JamModels.MODE_GUEST) {
            return;
        }
        boolean de = "de".equals(Locale.getDefault().getLanguage());
        showToast(de ? "Host hat den Jam beendet" : "Host ended the Jam");
        stopSession();
    }

    private static synchronized void stopSessionInternal(boolean notify) {
        int prevMode = mode;
        JamSessionState prevState = state;
        String prevTransport = guestTransport;
        String prevBase = guestBaseUrl;
        String prevTok = guestToken;
        String prevPid = guestParticipantId;

        if (prevMode == JamModels.MODE_HOST) {
            try {
                if (prevState != null) {
                    Map<String, Object> endedMap = prevState.toMap(false);
                    endedMap.put("ended", true);
                    String endedJson = JamJson.stringify(endedMap);
                    if (httpServer != null) {
                        httpServer.pushEnded();
                    }
                    if (relayClient != null && relayClient.isConnected()) {
                        relayClient.sendStateUpdate(endedJson);
                    }
                    try {
                        Thread.sleep(80);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        mode = JamModels.MODE_IDLE;
        state = null;
        guestTransport = "";
        guestBaseUrl = "";
        guestToken = "";
        guestParticipantId = "";
        relayConnected = false;

        if (prevMode == JamModels.MODE_GUEST) {
            JamGuestPlaybackController.getInstance().deactivate();
        }

        if (guestStopFlag != null) {
            guestStopFlag.set(true);
            guestStopFlag = null;
        }
        stopGuestPoller();
        if (guestSseThread != null) {
            guestSseThread.interrupt();
            guestSseThread = null;
        }
        if (prevMode == JamModels.MODE_GUEST && !prevPid.isEmpty()) {
            if ("lan".equals(prevTransport) && !prevBase.isEmpty()) {
                try {
                    Map<String, Object> body = new LinkedHashMap<>();
                    body.put("participantId", prevPid);
                    JamRawHttpClient.postJson(prevBase + "/api/leave", prevTok, JamJson.stringify(body), 1500, 1500);
                } catch (Throwable ignored) {
                }
            }
        }
        if (hostTicker != null) {
            hostTicker.shutdownNow();
            hostTicker = null;
        }
        DISCOVERY.stopBeaconing();
        if (httpServer != null) {
            httpServer.stop();
            httpServer = null;
        }
        if (relayClient != null) {
            relayClient.close();
            relayClient = null;
        }
        hostParticipants.clear();
        trackAttributionByTrackId.clear();
        trackAttributionByQueueUid.clear();
        knownInitialQueueUids.clear();
        initialQueueCaptured = false;
        lastStateSignature = "";
        lastPushedPositionMs = -1;
        JamForegroundService.stop(JamTidalBridge.getAppContext());
        releaseCpuWakeLock();
        releaseWifiLock();
        releaseMulticastLock();
        if (notify) {
            notifyListeners();
        }
    }

    // ---- Internal Helpers ----

    private static void notifyListeners() {
        JamSessionState snapshot = state;
        MAIN_HANDLER.post(() -> {
            for (StateListener l : LISTENERS) {
                try {
                    l.onJamStateChanged(snapshot);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void showToast(String text) {
        Context ctx = JamTidalBridge.getSafeContext();
        if (ctx == null || text == null) return;
        MAIN_HANDLER.post(() -> {
            try {
                Toast.makeText(ctx, text, Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
            }
        });
    }

    private interface MainTask<T> {
        T run();
    }

    private static <T> T runOnMainSync(MainTask<T> task) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            return task.run();
        }
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<T> out = new AtomicReference<>(null);
        MAIN_HANDLER.post(() -> {
            try {
                out.set(task.run());
            } catch (Throwable t) {
                Log.w(TAG, "Main thread task error", t);
            } finally {
                latch.countDown();
            }
        });
        try {
            latch.await(MAIN_THREAD_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException ignored) {
        }
        return out.get();
    }

    private static void syncForegroundService() {
        try {
            Context ctx = JamTidalBridge.getAppContext();
            JamSessionState st = state;
            int curMode = mode;
            if (ctx == null || curMode == JamModels.MODE_IDLE || st == null) {
                return;
            }
            int count = st.participants != null ? Math.max(1, st.participants.size()) : 1;
            JamForegroundService.startOrUpdate(
                    ctx,
                    curMode == JamModels.MODE_HOST,
                    st.hostName,
                    st.sessionCode,
                    count
            );
        } catch (Throwable ignored) {
        }
    }

    private static void acquireCpuWakeLock() {
        try {
            if (cpuWakeLock != null && cpuWakeLock.isHeld()) return;
            Context ctx = JamTidalBridge.getAppContext();
            if (ctx == null) return;
            PowerManager pm = (PowerManager) ctx.getApplicationContext().getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                cpuWakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MaterialTidal:JamSessionCpu");
                cpuWakeLock.setReferenceCounted(false);
                cpuWakeLock.acquire();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void releaseCpuWakeLock() {
        try {
            if (cpuWakeLock != null && cpuWakeLock.isHeld()) {
                cpuWakeLock.release();
            }
        } catch (Throwable ignored) {
        }
        cpuWakeLock = null;
    }

    private static void acquireWifiLock() {
        try {
            if (wifiLock != null && wifiLock.isHeld()) return;
            Context ctx = JamTidalBridge.getAppContext();
            if (ctx == null) return;
            WifiManager wm = (WifiManager) ctx.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wm != null) {
                int lockMode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                        ? WifiManager.WIFI_MODE_FULL_LOW_LATENCY
                        : WifiManager.WIFI_MODE_FULL_HIGH_PERF;
                wifiLock = wm.createWifiLock(lockMode, "MaterialTidal:JamWifi");
                wifiLock.setReferenceCounted(false);
                wifiLock.acquire();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void releaseWifiLock() {
        try {
            if (wifiLock != null && wifiLock.isHeld()) {
                wifiLock.release();
            }
        } catch (Throwable ignored) {
        }
        wifiLock = null;
    }

    private static void acquireMulticastLock() {
        try {
            if (multicastLock != null && multicastLock.isHeld()) return;
            Context ctx = JamTidalBridge.getAppContext();
            if (ctx == null) return;
            WifiManager wm = (WifiManager) ctx.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wm != null) {
                multicastLock = wm.createMulticastLock("MaterialTidal:JamMcast");
                multicastLock.setReferenceCounted(false);
                multicastLock.acquire();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void releaseMulticastLock() {
        try {
            if (multicastLock != null && multicastLock.isHeld()) {
                multicastLock.release();
            }
        } catch (Throwable ignored) {
        }
        multicastLock = null;
    }

    @SuppressWarnings("unchecked")
    private static List<JamTrack> parseTrackList(List<Object> arr) {
        if (arr == null || arr.isEmpty()) return Collections.emptyList();
        List<JamTrack> list = new ArrayList<>(arr.size());
        for (Object item : arr) {
            if (item instanceof Map) {
                list.add(JamTrack.fromMap((Map<String, Object>) item));
            }
        }
        return list;
    }

    private static String extractError(String body, String fallback) {
        try {
            Map<String, Object> m = JamJson.parseObject(body);
            String err = JamJson.str(m, "error", null);
            if (err != null && !err.isEmpty()) return err;
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static JamTrack copyTrack(JamTrack src) {
        JamTrack t = new JamTrack();
        if (src == null) return t;
        t.trackId = nonNull(src.trackId);
        t.title = nonNull(src.title);
        t.version = nonNull(src.version);
        t.artist = nonNull(src.artist);
        t.album = nonNull(src.album);
        t.coverUuid = nonNull(src.coverUuid);
        t.durationSec = src.durationSec;
        t.explicit = src.explicit;
        t.albumId = src.albumId;
        t.artistId = src.artistId;
        t.trackNumber = src.trackNumber;
        t.volumeNumber = src.volumeNumber;
        if (src.audioModes != null) {
            t.audioModes.addAll(src.audioModes);
        }
        if (src.mediaTags != null) {
            t.mediaTags.addAll(src.mediaTags);
        }
        t.addedBy = nonNull(src.addedBy);
        t.addedById = nonNull(src.addedById);
        t.addedByAvatarUrl = nonNull(src.addedByAvatarUrl);
        t.queueUid = nonNull(src.queueUid);
        t.queueIndex = src.queueIndex;
        t.isCurrent = src.isCurrent;
        t.isActive = src.isActive;
        return t;
    }

    private static int resolveLiveQueueIndex(List<?> live, String uid, int fallbackIdx) {
        if (uid != null && !uid.isEmpty()) {
            for (int i = 0; i < live.size(); i++) {
                Object item = live.get(i);
                if (item == null) continue;
                try {
                    String[] s = JamTidalBridge.nativeExtractQueueItem(item);
                    if (s != null && s.length > 0 && uid.equals(s[0])) {
                        return i;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return fallbackIdx;
    }

    private static String nonNull(String s) {
        return s != null ? s : "";
    }

    private static int parseIntSafe(String s, int fallback) {
        if (s == null || s.isEmpty()) return fallback;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
