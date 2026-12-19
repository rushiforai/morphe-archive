package app.template.extension;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings("unused")
public final class QuickIptvPlaybackResilience {

    private static final String TAG = "QuickIptvMorphe";

    private static final short TUNED_CONNECT_TIMEOUT_MS = 10000;
    private static final short TUNED_READ_TIMEOUT_MS = 15000;
    private static final String DEFAULT_USER_AGENT = "QuickIPTVPlayer/1.0";

    private static final long WATCHDOG_INTERVAL_MS = 2000L;
    private static final int STALL_TICKS_THRESHOLD = 2; // 4s (2 ticks) without playback position advancing in STATE_READY
    private static final int BUFFERING_STALL_TICKS_THRESHOLD = 5; // 10s (5 ticks) without position or buffer advancing in STATE_BUFFERING
    private static final long STABLE_PLAYBACK_RESET_MS = 10000L;
    private static final long MIN_RECONNECT_GAP_MS = 2500L;
    private static final int MAX_RECONNECT_ATTEMPTS = 4;
    private static final long[] BACKOFF_MS = {1000L, 2000L, 4000L, 8000L};

    private static final int STATE_IDLE = 1;
    private static final int STATE_BUFFERING = 2;
    private static final int STATE_READY = 3;
    private static final int STATE_ENDED = 4;

    private static final long TIME_UNSET = Long.MIN_VALUE + 1L; // C.TIME_UNSET (0x8000000000000001L)

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Object LOCK = new Object();
    private static final WeakHashMap<Object, PlayerState> STATES = new WeakHashMap<>();
    private static final WeakHashMap<Object, WeakReference<Object>> PLAYER_TO_C33 = new WeakHashMap<>();
    private static final ConcurrentHashMap<String, String[]> STREAM_HEADERS = new ConcurrentHashMap<>();
    private static final ThreadLocal<String[]> PENDING_EXTVLCOPT = new ThreadLocal<>();
    private static volatile String activeStreamUrl = null;

    private static volatile boolean reflectionReady = false;
    private static Field fC33Player;
    private static Field fC33Url;
    private static Field fC33RetryCount;
    private static Field fC33SeekCount;
    private static Field fC33PausedInBg;
    private static Field fC33Released;
    private static Method mC33CancelRetry;
    private static Method mC33PlayUrl;
    private static Method mC33Reconnect;

    private static Method mPlayerGetState;
    private static Method mPlayerGetPlayWhenReady;
    private static Method mPlayerGetCurrentPos;
    private static Method mPlayerGetBufferedPos;

    private static Field fErrorCode;

    private static final class PlayerState {
        final WeakReference<Object> c33Ref;
        String lastUrl;
        long lastPosMs = -1L;
        long lastBufPosMs = -1L;
        int stallTicks = 0;
        int reconnectAttempts = 0;
        long lastReconnectAtMs = 0L;
        boolean watchdogScheduled = false;
        boolean reconnectScheduled = false;
        boolean userPaused = false;
        boolean wasFrozen = false;
        boolean hasStartedPlayback = false;
        Runnable watchdogRunnable;
        Runnable reconnectRunnable;
        Runnable stableResetRunnable;

        PlayerState(Object c33) {
            this.c33Ref = new WeakReference<>(c33);
        }
    }

    private QuickIptvPlaybackResilience() {
    }

    public static void tuneHttpDataSourceFactory(Object po0Obj) {
        if (po0Obj == null) {
            return;
        }
        try {
            Class<?> cls = po0Obj.getClass();
            Field fUa = cls.getField("b");
            Field fConnect = cls.getField("c");
            Field fRead = cls.getField("d");
            Field fRedirects = cls.getField("e");

            Object ua = fUa.get(po0Obj);
            if (!(ua instanceof String) || ((String) ua).isEmpty()) {
                fUa.set(po0Obj, DEFAULT_USER_AGENT);
            }
            fConnect.setShort(po0Obj, TUNED_CONNECT_TIMEOUT_MS);
            fRead.setShort(po0Obj, TUNED_READ_TIMEOUT_MS);
            fRedirects.setBoolean(po0Obj, true);

            Log.i(TAG, "Tuned HTTP DataSource: connect=" + TUNED_CONNECT_TIMEOUT_MS
                + "ms, read=" + TUNED_READ_TIMEOUT_MS + "ms, redirects=true");
        } catch (Throwable t) {
            Log.w(TAG, "tuneHttpDataSourceFactory failed: " + t.getMessage());
        }
    }

    public static void onPlayerControllerCreated(final Object c33Obj) {
        if (c33Obj == null) {
            return;
        }
        ensureReflection(c33Obj);
        getOrCreateState(c33Obj);
        attachPlayerLookupAndProxy(c33Obj);
        Log.i(TAG, "Playback resilience attached to player controller");
    }

    public static void onM3uLine(String line) {
        if (line == null || line.isEmpty()) {
            return;
        }
        String lower = line.toLowerCase(Locale.ROOT);
        if (lower.startsWith("#extinf:")) {
            PENDING_EXTVLCOPT.remove();
            return;
        }
        if (lower.startsWith("#extvlcopt:")) {
            String opt = line.substring("#EXTVLCOPT:".length()).trim();
            String optLower = opt.toLowerCase(Locale.ROOT);
            String[] pending = PENDING_EXTVLCOPT.get();
            if (pending == null) {
                pending = new String[2];
                PENDING_EXTVLCOPT.set(pending);
            }
            if (optLower.startsWith("http-user-agent=")) {
                String ua = opt.substring("http-user-agent=".length()).trim();
                if (!ua.isEmpty()) {
                    pending[0] = ua;
                }
            } else if (optLower.startsWith("http-cookie=")) {
                String cookie = opt.substring("http-cookie=".length()).trim();
                if (!cookie.isEmpty()) {
                    pending[1] = cookie;
                }
            }
            return;
        }
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            String[] pending = PENDING_EXTVLCOPT.get();
            if (pending != null) {
                PENDING_EXTVLCOPT.remove();
                if (pending[0] != null || pending[1] != null) {
                    STREAM_HEADERS.put(line, pending);
                }
            }
        }
    }

    static String[] getStreamHeaders(String url) {
        if (url == null) {
            return null;
        }
        String[] headers = STREAM_HEADERS.get(url);
        if (headers == null) {
            String active = activeStreamUrl;
            if (active != null && isSameHost(url, active)) {
                headers = STREAM_HEADERS.get(active);
            }
        }
        return headers;
    }

    public static void applyStreamHeaders(HttpURLConnection conn) {
        if (conn == null) {
            return;
        }
        URL urlObj = conn.getURL();
        if (urlObj == null) {
            return;
        }
        String reqUrl = urlObj.toString();
        String[] headers = STREAM_HEADERS.get(reqUrl);
        if (headers == null) {
            String active = activeStreamUrl;
            if (active != null && isSameHost(reqUrl, active)) {
                headers = STREAM_HEADERS.get(active);
            }
        }
        if (headers == null) {
            return;
        }
        if (headers[0] != null && !headers[0].isEmpty()) {
            conn.setRequestProperty("User-Agent", headers[0]);
        }
        if (headers[1] != null && !headers[1].isEmpty()) {
            conn.setRequestProperty("Cookie", headers[1]);
        }
    }

    private static boolean isSameHost(String urlA, String urlB) {
        try {
            String hostA = new URL(urlA).getHost();
            String hostB = new URL(urlB).getHost();
            return hostA != null && hostA.equalsIgnoreCase(hostB);
        } catch (Throwable t) {
            return false;
        }
    }

    public static void onChannelOpen(Object n43Obj, Object vu1Obj) {
        if (n43Obj == null) {
            return;
        }
        try {
            Object c33Obj = n43Obj.getClass().getField("c").get(n43Obj);
            if (c33Obj == null) {
                return;
            }
            ensureReflection(c33Obj);
            PlayerState state = getOrCreateState(c33Obj);
            String url = null;
            if (vu1Obj != null) {
                Object rawUrl = vu1Obj.getClass().getField("c").get(vu1Obj);
                if (rawUrl instanceof String) {
                    url = (String) rawUrl;
                }
            }
            synchronized (LOCK) {
                if (url != null) {
                    state.lastUrl = url;
                    activeStreamUrl = url;
                }
                state.lastPosMs = -1L;
                state.lastBufPosMs = -1L;
                state.stallTicks = 0;
                state.reconnectAttempts = 0;
                state.userPaused = false;
                state.wasFrozen = false;
                state.hasStartedPlayback = false;
                state.reconnectScheduled = false;
                if (state.reconnectRunnable != null) {
                    MAIN_HANDLER.removeCallbacks(state.reconnectRunnable);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "onChannelOpen failed: " + t.getMessage());
        }
    }

    public static String onPlayUrl(Object c33Obj, String url) {
        if (c33Obj == null) {
            return url;
        }
        ensureReflection(c33Obj);
        PlayerState state = getOrCreateState(c33Obj);
        if (url != null) {
            activeStreamUrl = url;
        }
        synchronized (LOCK) {
            boolean urlChanged = url != null && !url.equals(state.lastUrl);
            state.lastUrl = url;
            state.lastPosMs = -1L;
            state.lastBufPosMs = -1L;
            state.stallTicks = 0;
            state.userPaused = false;
            state.wasFrozen = false;
            state.reconnectScheduled = false;
            if (state.reconnectRunnable != null) {
                MAIN_HANDLER.removeCallbacks(state.reconnectRunnable);
            }
            if (urlChanged) {
                state.reconnectAttempts = 0;
            }
        }
        return QuickIptvStreamProxy.maybeProxyUrl(url);
    }

    public static void onPlaybackStateChanged(Object c33Obj, int playbackState) {
        if (c33Obj == null) {
            return;
        }
        ensureReflection(c33Obj);
        PlayerState state = getOrCreateState(c33Obj);

        if (playbackState == STATE_READY || playbackState == STATE_BUFFERING) {
            boolean shouldWatch;
            synchronized (LOCK) {
                shouldWatch = !state.userPaused && (isPlayWhenReady(c33Obj) || state.hasStartedPlayback);
            }
            if (isActivePlayback(c33Obj) && shouldWatch) {
                startWatchdog(state);
            } else {
                cancelWatchdog(state);
            }
            return;
        }

        if (playbackState == STATE_ENDED) {
            cancelWatchdog(state);
            if (isActivePlayback(c33Obj) && !isUserPaused(state)) {
                scheduleReconnect(state, "unexpected STATE_ENDED");
            }
            return;
        }

        if (playbackState == STATE_IDLE) {
            cancelWatchdog(state);
            boolean shouldRecoverIdle;
            synchronized (LOCK) {
                shouldRecoverIdle = state.hasStartedPlayback && !state.userPaused;
            }
            if (shouldRecoverIdle && isActivePlayback(c33Obj)) {
                scheduleReconnect(state, "unexpected STATE_IDLE");
            }
        }
    }

    public static void onIsPlayingChanged(Object c33Obj, boolean isPlaying) {
        if (c33Obj == null) {
            return;
        }
        ensureReflection(c33Obj);
        final PlayerState state = getOrCreateState(c33Obj);

        synchronized (LOCK) {
            if (state.stableResetRunnable != null) {
                MAIN_HANDLER.removeCallbacks(state.stableResetRunnable);
            }
            if (isPlaying) {
                state.userPaused = false;
                state.hasStartedPlayback = true;
                state.stallTicks = 0;
                if (state.reconnectScheduled) {
                    state.reconnectScheduled = false;
                    if (state.reconnectRunnable != null) {
                        MAIN_HANDLER.removeCallbacks(state.reconnectRunnable);
                    }
                    Log.i(TAG, "Playback resumed -> cancelled pending reconnect");
                }
                if (state.reconnectAttempts > 0) {
                    if (state.stableResetRunnable == null) {
                        state.stableResetRunnable = new Runnable() {
                            @Override
                            public void run() {
                                synchronized (LOCK) {
                                    state.reconnectAttempts = 0;
                                }
                                Log.i(TAG, "Playback stable for 10s -> reset reconnect counter");
                            }
                        };
                    }
                    MAIN_HANDLER.postDelayed(state.stableResetRunnable, STABLE_PLAYBACK_RESET_MS);
                }
            }
        }

        if (isPlaying) {
            if (isActivePlayback(c33Obj)) {
                startWatchdog(state);
            }
        } else if (isUserPaused(state)) {
            cancelWatchdog(state);
        } else if (isActivePlayback(c33Obj)) {
            int pbState = getPlaybackState(c33Obj);
            if (pbState == STATE_BUFFERING || pbState == STATE_READY) {
                startWatchdog(state);
            }
        }
    }

    public static void onSetPlayWhenReady(Object playerObj, boolean playWhenReady) {
        if (playerObj == null) {
            return;
        }
        Object c33Obj = findControllerForPlayer(playerObj);
        if (c33Obj == null) {
            return;
        }
        ensureReflection(c33Obj);
        PlayerState state = getOrCreateState(c33Obj);

        if (!playWhenReady) {
            if (!isPausedInBackground(c33Obj)) {
                synchronized (LOCK) {
                    state.userPaused = true;
                }
            } else {
                QuickIptvStreamProxy.cancelActiveSession();
            }
            cancelWatchdog(state);
            return;
        }

        boolean shouldRecoverNow = false;
        synchronized (LOCK) {
            state.userPaused = false;
            boolean posStalled = state.lastPosMs >= 0L && getCurrentPosition(c33Obj) <= state.lastPosMs;
            boolean frozen = state.wasFrozen
                || state.stallTicks > 0
                || posStalled
                || state.reconnectAttempts >= MAX_RECONNECT_ATTEMPTS;
            if (frozen && isActivePlayback(c33Obj)) {
                state.wasFrozen = false;
                state.stallTicks = 0;
                state.reconnectAttempts = 0;
                state.reconnectScheduled = false;
                if (state.reconnectRunnable != null) {
                    MAIN_HANDLER.removeCallbacks(state.reconnectRunnable);
                }
                shouldRecoverNow = true;
            }
        }

        if (!shouldRecoverNow && isActivePlayback(c33Obj)) {
            int pbState = getPlaybackState(c33Obj);
            if (pbState == STATE_ENDED || pbState == STATE_IDLE) {
                shouldRecoverNow = true;
            }
        }

        if (shouldRecoverNow) {
            Log.i(TAG, "Manual Play pressed while frozen -> reconnecting stream immediately");
            performReconnectNow(c33Obj);
            return;
        }

        if (isActivePlayback(c33Obj)) {
            int pbState = getPlaybackState(c33Obj);
            if (pbState == STATE_BUFFERING || pbState == STATE_READY) {
                startWatchdog(state);
            }
        }
    }

    public static boolean shouldInterceptError(Object c33Obj, Object ge3Result, Object playbackException) {
        if (c33Obj == null || ge3Result == null || playbackException == null) {
            return false;
        }
        String resultName = ge3Result.getClass().getName();
        // Only intercept terminal/non-retrying decisions (Lfe3; or Lce3;)
        if (!"fe3".equals(resultName) && !"ce3".equals(resultName)) {
            return false;
        }

        ensureReflection(c33Obj);
        if (!isActivePlayback(c33Obj)) {
            return false;
        }

        int errorCode = getErrorCode(playbackException);
        // Only recover from network/IO/source/timeout/parsing errors (1000..4999)
        if (errorCode < 1000 || errorCode >= 5000) {
            return false;
        }

        PlayerState state = getOrCreateState(c33Obj);
        synchronized (LOCK) {
            if (state.reconnectAttempts >= MAX_RECONNECT_ATTEMPTS) {
                Log.w(TAG, "Max reconnect attempts reached (" + MAX_RECONNECT_ATTEMPTS + "), letting error surface");
                return false;
            }
        }

        scheduleReconnect(state, "fatal/blocked errorCode=" + errorCode + " (" + resultName + ")");
        return true;
    }

    private static void startWatchdog(final PlayerState state) {
        synchronized (LOCK) {
            if (state.watchdogScheduled) {
                return;
            }
            if (state.watchdogRunnable == null) {
                state.watchdogRunnable = new Runnable() {
                    @Override
                    public void run() {
                        onWatchdogTick(state);
                    }
                };
            }
            state.watchdogScheduled = true;
            MAIN_HANDLER.postDelayed(state.watchdogRunnable, WATCHDOG_INTERVAL_MS);
        }
    }

    private static void cancelWatchdog(PlayerState state) {
        synchronized (LOCK) {
            state.stallTicks = 0;
            state.lastPosMs = -1L;
            state.lastBufPosMs = -1L;
            state.watchdogScheduled = false;
            if (state.watchdogRunnable != null) {
                MAIN_HANDLER.removeCallbacks(state.watchdogRunnable);
            }
        }
    }

    private static void onWatchdogTick(PlayerState state) {
        Object c33Obj = state.c33Ref.get();
        if (c33Obj == null || !isActivePlayback(c33Obj) || isUserPaused(state)) {
            cancelWatchdog(state);
            return;
        }
        boolean allowWatch;
        synchronized (LOCK) {
            allowWatch = isPlayWhenReady(c33Obj) || state.hasStartedPlayback;
        }
        if (!allowWatch) {
            cancelWatchdog(state);
            return;
        }

        int pbState = getPlaybackState(c33Obj);
        if (pbState != STATE_BUFFERING && pbState != STATE_READY) {
            cancelWatchdog(state);
            return;
        }

        long pos = getCurrentPosition(c33Obj);
        long bufPos = getBufferedPosition(c33Obj);
        boolean triggerReconnect = false;
        int threshold = (pbState == STATE_BUFFERING) ? BUFFERING_STALL_TICKS_THRESHOLD : STALL_TICKS_THRESHOLD;

        synchronized (LOCK) {
            boolean posStalled = state.lastPosMs >= 0L && pos <= state.lastPosMs;
            boolean bufAdvancing = (pbState == STATE_BUFFERING) && state.lastBufPosMs >= 0L && bufPos > state.lastBufPosMs;
            if (posStalled && !bufAdvancing) {
                state.stallTicks++;
                state.wasFrozen = true;
                if (state.stableResetRunnable != null) {
                    MAIN_HANDLER.removeCallbacks(state.stableResetRunnable);
                }
                if (state.stallTicks >= threshold) {
                    triggerReconnect = true;
                    state.stallTicks = 0;
                }
            } else {
                state.stallTicks = 0;
                if (state.lastPosMs >= 0L && pos > state.lastPosMs) {
                    state.wasFrozen = false;
                }
            }
            state.lastPosMs = pos;
            state.lastBufPosMs = bufPos;
            state.watchdogScheduled = false;
        }

        if (triggerReconnect) {
            scheduleReconnect(state, "playback position stalled for " + (threshold * WATCHDOG_INTERVAL_MS) + "ms (state=" + pbState + ")");
            return;
        }

        synchronized (LOCK) {
            if (!state.watchdogScheduled && state.watchdogRunnable != null) {
                state.watchdogScheduled = true;
                MAIN_HANDLER.postDelayed(state.watchdogRunnable, WATCHDOG_INTERVAL_MS);
            }
        }
    }

    private static void scheduleReconnect(final PlayerState state, final String reason) {
        final Object c33Obj = state.c33Ref.get();
        if (c33Obj == null || !isActivePlayback(c33Obj)) {
            return;
        }

        long delayMs;
        int attempt;
        synchronized (LOCK) {
            if (state.reconnectScheduled) {
                return;
            }
            if (state.reconnectAttempts >= MAX_RECONNECT_ATTEMPTS) {
                return;
            }
            long now = SystemClock.uptimeMillis();
            long elapsedSinceLast = now - state.lastReconnectAtMs;
            int idx = Math.min(state.reconnectAttempts, BACKOFF_MS.length - 1);
            if (state.reconnectAttempts == 0 && "unexpected STATE_ENDED".equals(reason) && elapsedSinceLast >= MIN_RECONNECT_GAP_MS) {
                delayMs = 0L;
            } else {
                delayMs = BACKOFF_MS[idx];
                if (elapsedSinceLast < MIN_RECONNECT_GAP_MS) {
                    delayMs = Math.max(delayMs, MIN_RECONNECT_GAP_MS - elapsedSinceLast);
                }
            }
            state.reconnectAttempts++;
            attempt = state.reconnectAttempts;
            state.reconnectScheduled = true;
            if (state.reconnectRunnable == null) {
                state.reconnectRunnable = new Runnable() {
                    @Override
                    public void run() {
                        performReconnect(state);
                    }
                };
            }
        }

        Log.i(TAG, "Scheduling stream reconnect #" + attempt + " in " + delayMs + "ms (" + reason + ")");
        MAIN_HANDLER.postDelayed(state.reconnectRunnable, delayMs);
    }

    private static void performReconnect(PlayerState state) {
        Object c33Obj = state.c33Ref.get();
        synchronized (LOCK) {
            state.reconnectScheduled = false;
            state.lastReconnectAtMs = SystemClock.uptimeMillis();
        }
        if (c33Obj == null || !isActivePlayback(c33Obj)) {
            return;
        }
        performReconnectNow(c33Obj);
    }

    private static void performReconnectNow(Object c33Obj) {
        try {
            if (mC33CancelRetry != null) {
                mC33CancelRetry.invoke(c33Obj);
            }
            if (fC33RetryCount != null) {
                fC33RetryCount.setInt(c33Obj, 0);
            }
            if (fC33SeekCount != null) {
                fC33SeekCount.setInt(c33Obj, 0);
            }
            Object urlObj = fC33Url != null ? fC33Url.get(c33Obj) : null;
            if (urlObj instanceof String && !((String) urlObj).isEmpty() && mC33PlayUrl != null) {
                Log.i(TAG, "Executing full stream reload with TIME_UNSET");
                mC33PlayUrl.invoke(c33Obj, (String) urlObj, TIME_UNSET);
            } else if (mC33Reconnect != null) {
                Log.i(TAG, "Executing stream reconnect now");
                mC33Reconnect.invoke(c33Obj);
            }
        } catch (Throwable t) {
            Log.w(TAG, "performReconnect failed: " + t.getMessage());
        }
    }

    private static void attachPlayerLookupAndProxy(Object c33Obj) {
        try {
            if (fC33Player == null) {
                return;
            }
            final Object player = fC33Player.get(c33Obj);
            if (player == null) {
                return;
            }
            synchronized (LOCK) {
                PLAYER_TO_C33.put(player, new WeakReference<>(c33Obj));
            }
            Class<?> fieldType = fC33Player.getType();
            if (fieldType.isInterface() && !Proxy.isProxyClass(player.getClass())) {
                Object proxy = Proxy.newProxyInstance(
                    player.getClass().getClassLoader(),
                    new Class<?>[]{fieldType},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxyObj, Method method, Object[] args) throws Throwable {
                            if ("P".equals(method.getName()) && args != null && args.length == 1 && args[0] instanceof Boolean) {
                                onSetPlayWhenReady(proxyObj, (Boolean) args[0]);
                            }
                            try {
                                return method.invoke(player, args);
                            } catch (InvocationTargetException e) {
                                throw e.getCause();
                            }
                        }
                    }
                );
                fC33Player.set(c33Obj, proxy);
                synchronized (LOCK) {
                    PLAYER_TO_C33.put(proxy, new WeakReference<>(c33Obj));
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "attachPlayerLookupAndProxy failed: " + t.getMessage());
        }
    }

    private static Object findControllerForPlayer(Object playerObj) {
        synchronized (LOCK) {
            WeakReference<Object> ref = PLAYER_TO_C33.get(playerObj);
            return ref != null ? ref.get() : null;
        }
    }

    private static boolean isUserPaused(PlayerState state) {
        synchronized (LOCK) {
            return state.userPaused;
        }
    }

    private static PlayerState getOrCreateState(Object c33Obj) {
        synchronized (LOCK) {
            PlayerState state = STATES.get(c33Obj);
            if (state == null) {
                state = new PlayerState(c33Obj);
                STATES.put(c33Obj, state);
            }
            return state;
        }
    }

    private static void ensureReflection(Object c33Obj) {
        if (reflectionReady) {
            return;
        }
        synchronized (LOCK) {
            if (reflectionReady) {
                return;
            }
            try {
                Class<?> c33Cls = c33Obj.getClass();
                fC33Player = c33Cls.getField("c");
                fC33Url = c33Cls.getField("h");
                fC33RetryCount = c33Cls.getField("i");
                fC33SeekCount = c33Cls.getField("j");
                fC33PausedInBg = c33Cls.getField("l");
                fC33Released = c33Cls.getField("n");
                mC33CancelRetry = c33Cls.getMethod("a");
                mC33PlayUrl = c33Cls.getMethod("b", String.class, long.class);
                mC33Reconnect = c33Cls.getMethod("c");

                Object player = fC33Player.get(c33Obj);
                if (player != null) {
                    Class<?> q41Cls = player.getClass();
                    mPlayerGetState = q41Cls.getMethod("r");
                    mPlayerGetPlayWhenReady = q41Cls.getMethod("q");
                    mPlayerGetCurrentPos = q41Cls.getMethod("k");
                    mPlayerGetBufferedPos = q41Cls.getMethod("e");
                }
                reflectionReady = true;
            } catch (Throwable t) {
                Log.w(TAG, "ensureReflection failed: " + t.getMessage());
            }
        }
    }

    private static boolean isPausedInBackground(Object c33Obj) {
        try {
            return fC33PausedInBg != null && fC33PausedInBg.getBoolean(c33Obj);
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isActivePlayback(Object c33Obj) {
        try {
            if (fC33Url == null || fC33PausedInBg == null || fC33Released == null) {
                return false;
            }
            Object url = fC33Url.get(c33Obj);
            boolean pausedInBg = fC33PausedInBg.getBoolean(c33Obj);
            boolean released = fC33Released.getBoolean(c33Obj);
            return url != null && !pausedInBg && !released;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isPlayWhenReady(Object c33Obj) {
        try {
            if (fC33Player == null || mPlayerGetPlayWhenReady == null) {
                return false;
            }
            Object player = fC33Player.get(c33Obj);
            return player != null && Boolean.TRUE.equals(mPlayerGetPlayWhenReady.invoke(player));
        } catch (Throwable t) {
            return false;
        }
    }

    private static int getPlaybackState(Object c33Obj) {
        try {
            if (fC33Player == null || mPlayerGetState == null) {
                return STATE_IDLE;
            }
            Object player = fC33Player.get(c33Obj);
            if (player == null) {
                return STATE_IDLE;
            }
            Object res = mPlayerGetState.invoke(player);
            return res instanceof Integer ? (Integer) res : STATE_IDLE;
        } catch (Throwable t) {
            return STATE_IDLE;
        }
    }

    private static long getCurrentPosition(Object c33Obj) {
        try {
            if (fC33Player == null || mPlayerGetCurrentPos == null) {
                return 0L;
            }
            Object player = fC33Player.get(c33Obj);
            if (player == null) {
                return 0L;
            }
            Object res = mPlayerGetCurrentPos.invoke(player);
            return res instanceof Long ? (Long) res : 0L;
        } catch (Throwable t) {
            return 0L;
        }
    }

    private static long getBufferedPosition(Object c33Obj) {
        try {
            if (fC33Player == null || mPlayerGetBufferedPos == null) {
                return 0L;
            }
            Object player = fC33Player.get(c33Obj);
            if (player == null) {
                return 0L;
            }
            Object res = mPlayerGetBufferedPos.invoke(player);
            return res instanceof Long ? (Long) res : 0L;
        } catch (Throwable t) {
            return 0L;
        }
    }

    private static int getErrorCode(Object playbackException) {
        try {
            if (fErrorCode == null) {
                fErrorCode = playbackException.getClass().getField("a");
            }
            return fErrorCode.getInt(playbackException);
        } catch (Throwable t) {
            return -1;
        }
    }
}
