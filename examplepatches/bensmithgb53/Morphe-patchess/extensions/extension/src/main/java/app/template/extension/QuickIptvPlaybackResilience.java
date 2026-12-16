package app.template.extension;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class QuickIptvPlaybackResilience {

    private static final String TAG = "QuickIptvMorphe";

    private static final short TUNED_CONNECT_TIMEOUT_MS = 10000;
    private static final short TUNED_READ_TIMEOUT_MS = 15000;
    private static final String DEFAULT_USER_AGENT = "QuickIPTVPlayer/1.0";

    private static final long WATCHDOG_INTERVAL_MS = 2000L;
    private static final int STALL_TICKS_THRESHOLD = 4; // 8s of 0 B/s buffering
    private static final long STABLE_PLAYBACK_RESET_MS = 10000L;
    private static final long MIN_RECONNECT_GAP_MS = 2500L;
    private static final int MAX_RECONNECT_ATTEMPTS = 25;
    private static final long[] BACKOFF_MS = {1000L, 2000L, 4000L, 8000L, 12000L, 15000L};

    private static final int STATE_IDLE = 1;
    private static final int STATE_BUFFERING = 2;
    private static final int STATE_READY = 3;
    private static final int STATE_ENDED = 4;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Object LOCK = new Object();
    private static final WeakHashMap<Object, PlayerState> STATES = new WeakHashMap<>();

    private static volatile boolean reflectionReady = false;
    private static Field fC33Player;
    private static Field fC33Url;
    private static Field fC33Active;
    private static Field fC33Released;
    private static Method mC33CancelRetry;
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

    public static void onPlayerControllerCreated(Object c33Obj) {
        if (c33Obj == null) {
            return;
        }
        ensureReflection(c33Obj);
        getOrCreateState(c33Obj);
        Log.i(TAG, "Playback resilience attached to player controller");
    }

    public static void onPlayUrl(Object c33Obj, String url) {
        if (c33Obj == null) {
            return;
        }
        ensureReflection(c33Obj);
        PlayerState state = getOrCreateState(c33Obj);
        synchronized (LOCK) {
            boolean urlChanged = url != null && !url.equals(state.lastUrl);
            state.lastUrl = url;
            state.lastPosMs = -1L;
            state.lastBufPosMs = -1L;
            state.stallTicks = 0;
            state.reconnectScheduled = false;
            if (state.reconnectRunnable != null) {
                MAIN_HANDLER.removeCallbacks(state.reconnectRunnable);
            }
            if (urlChanged) {
                state.reconnectAttempts = 0;
            }
        }
    }

    public static void onPlaybackStateChanged(Object c33Obj, int playbackState) {
        if (c33Obj == null) {
            return;
        }
        ensureReflection(c33Obj);
        PlayerState state = getOrCreateState(c33Obj);

        if (playbackState == STATE_READY) {
            cancelWatchdog(state);
            return;
        }

        if (playbackState == STATE_BUFFERING) {
            if (isActivePlayback(c33Obj)) {
                startWatchdog(state);
            } else {
                cancelWatchdog(state);
            }
            return;
        }

        if (playbackState == STATE_ENDED) {
            cancelWatchdog(state);
            if (isActivePlayback(c33Obj) && isPlayWhenReady(c33Obj)) {
                scheduleReconnect(state, "unexpected STATE_ENDED");
            }
            return;
        }

        if (playbackState == STATE_IDLE) {
            cancelWatchdog(state);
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
                state.stallTicks = 0;
                if (state.watchdogRunnable != null && state.watchdogScheduled) {
                    MAIN_HANDLER.removeCallbacks(state.watchdogRunnable);
                    state.watchdogScheduled = false;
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
        if (c33Obj == null || !isActivePlayback(c33Obj) || !isPlayWhenReady(c33Obj)) {
            cancelWatchdog(state);
            return;
        }

        int pbState = getPlaybackState(c33Obj);
        if (pbState != STATE_BUFFERING) {
            cancelWatchdog(state);
            return;
        }

        long pos = getCurrentPosition(c33Obj);
        long bufPos = getBufferedPosition(c33Obj);
        boolean triggerReconnect = false;

        synchronized (LOCK) {
            if (state.lastPosMs >= 0L && bufPos <= state.lastBufPosMs && pos <= state.lastPosMs) {
                state.stallTicks++;
                if (state.stallTicks >= STALL_TICKS_THRESHOLD) {
                    triggerReconnect = true;
                    state.stallTicks = 0;
                }
            } else {
                state.stallTicks = 0;
            }
            state.lastPosMs = pos;
            state.lastBufPosMs = bufPos;
            state.watchdogScheduled = false;
        }

        if (triggerReconnect) {
            scheduleReconnect(state, "0 B/s buffering stall (" + (STALL_TICKS_THRESHOLD * WATCHDOG_INTERVAL_MS) + "ms)");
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
            delayMs = BACKOFF_MS[idx];
            if (elapsedSinceLast < MIN_RECONNECT_GAP_MS) {
                delayMs = Math.max(delayMs, MIN_RECONNECT_GAP_MS - elapsedSinceLast);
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
        try {
            if (mC33CancelRetry != null) {
                mC33CancelRetry.invoke(c33Obj);
            }
            if (mC33Reconnect != null) {
                Log.i(TAG, "Executing stream reconnect now");
                mC33Reconnect.invoke(c33Obj);
            }
        } catch (Throwable t) {
            Log.w(TAG, "performReconnect failed: " + t.getMessage());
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
                fC33Active = c33Cls.getField("l");
                fC33Released = c33Cls.getField("n");
                mC33CancelRetry = c33Cls.getMethod("a");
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

    private static boolean isActivePlayback(Object c33Obj) {
        try {
            if (fC33Url == null || fC33Active == null || fC33Released == null) {
                return false;
            }
            Object url = fC33Url.get(c33Obj);
            boolean active = fC33Active.getBoolean(c33Obj);
            boolean released = fC33Released.getBoolean(c33Obj);
            return url != null && active && !released;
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
