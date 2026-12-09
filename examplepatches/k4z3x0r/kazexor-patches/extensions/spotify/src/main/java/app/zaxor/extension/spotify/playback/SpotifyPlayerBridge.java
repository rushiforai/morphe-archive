// extensions/spotify/src/main/java/app/zaxor/extension/spotify/playback/SpotifyPlayerBridge.java
// Java / Android API 26+ / Process-wide Esperanto & ContextPlayer state stream bridge
// Derived from spicetify/morphe-patches (GPL-3.0).

package app.zaxor.extension.spotify.playback;

import android.content.Context;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import app.zaxor.extension.spotify.SpotifyLogger;
import app.zaxor.extension.spotify.SpotifySettings;

@SuppressWarnings("unused")
public final class SpotifyPlayerBridge {

    public static final String NOT_CONNECTED = "bridge not connected";
    private static final String GET_STATE = "sp://esperanto/" + SpotifyEsperanto.CONTEXT_PLAYER + "/GetState";
    private static final long FIRST_REOPEN_MS = 1000L;
    private static final long LAST_REOPEN_MS = 60_000L;

    private static final ScheduledExecutorService THREAD = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread t = new Thread(task, "ZaxorSpotifyBridge");
        t.setDaemon(true);
        return t;
    });

    private static final Set<SpotifyCosmosRouter.Callback> LIVE = ConcurrentHashMap.newKeySet();
    private static final CopyOnWriteArrayList<StateListener> LISTENERS = new CopyOnWriteArrayList<>();
    private static final Object LOCK = new Object();

    private static volatile SpotifyCosmosRouter router;
    private static volatile Stream stream;
    private static volatile SpotifyEsperanto.PlayerState lastState;
    private static volatile String lastProblem;
    private static long reopenMs = FIRST_REOPEN_MS;
    private static boolean reopenDue;
    private static volatile boolean coreListenersRegistered;

    public interface Result {
        void done(byte[] body);
        void failed(String reason);
    }

    public interface StateListener {
        void onState(SpotifyEsperanto.PlayerState state);
    }

    private SpotifyPlayerBridge() {
    }

    /** Hooked at end of Spotify's NativeRouter holder constructor. Never throws into Spotify. */
    public static void onCosmos(Object routerOrHolder) {
        try {
            if (routerOrHolder == null) return;
            attach(SpotifyCosmosRouter.reflective(routerOrHolder));
            ensureCoreListeners();
            SpotifyLogger.info("Cosmos PlayerBridge attached (" + routerOrHolder.getClass().getSimpleName() + ")");
        } catch (Throwable e) {
            lastProblem = e.getMessage();
            SpotifyLogger.warn("Failed to attach Cosmos PlayerBridge", e);
        }
    }

    /** Hooked on router service shutdown. Never throws into Spotify. */
    public static void onShutdown(Object routerOrHolder) {
        try {
            SpotifyCosmosRouter.shutdown(routerOrHolder);
        } catch (Throwable e) {
            SpotifyLogger.warn("Cosmos PlayerBridge shutdown notice failed", e);
        }
    }

    private static void ensureCoreListeners() {
        if (coreListenersRegistered) return;
        synchronized (LOCK) {
            if (coreListenersRegistered) return;
            coreListenersRegistered = true;
            addStateListener(SpotifyPlaybackExtras::onPlayerState);
            addStateListener(SpotifyShufflePlus::onPlayerState);
            addStateListener(SpotifySleepTimer::onPlayerState);
            addStateListener(SpotifyTrackBookmarks::onPlayerState);
            addStateListener(SpotifyEarHealthGuard::onPlayerState);
            addStateListener(SpotifyWaveJEngines::onPlayerState);
            addStateListener(app.zaxor.extension.spotify.ui.SpotifyWaveVHelpers::onPlayerState);
        }
    }

    public static void attach(SpotifyCosmosRouter cosmos) {
        synchronized (LOCK) {
            SpotifyCosmosRouter old = router;
            closeStreamLocked();
            router = cosmos;
            lastProblem = null;
            reopenDue = false;
            reopenMs = FIRST_REOPEN_MS;
            if (old != null && old != cosmos) {
                if (old instanceof SpotifyCosmosRouter.Reflective) {
                    ((SpotifyCosmosRouter.Reflective) old).destroy();
                }
                for (SpotifyCosmosRouter.Callback live : LIVE) {
                    if (live instanceof Call && ((Call) live).sentThrough == old) {
                        ((Call) live).fail(NOT_CONNECTED);
                    }
                }
            }
            if (!LISTENERS.isEmpty()) {
                openStreamLocked();
            }
        }
    }

    public static boolean isConnected() {
        SpotifyCosmosRouter r = router;
        return r != null && !safeDestroyed(r);
    }

    public static String getDiagnosticSummary() {
        SpotifyEsperanto.PlayerState st = lastState;
        String track = st != null && st.trackUri != null ? st.trackUri : "idle";
        return "connected=" + isConnected() + ", listeners=" + LISTENERS.size()
                + ", track=" + track + (lastProblem != null ? ", lastErr=" + lastProblem : "");
    }

    public static SpotifyEsperanto.PlayerState lastState() {
        return lastState;
    }

    public static void post(Runnable r) {
        THREAD.execute(() -> {
            try {
                r.run();
            } catch (Throwable e) {
                SpotifyLogger.warn("Bridge task error", e);
            }
        });
    }

    public static void postDelayed(Runnable r, long delayMs) {
        THREAD.schedule(() -> {
            try {
                r.run();
            } catch (Throwable e) {
                SpotifyLogger.warn("Delayed bridge task error", e);
            }
        }, Math.max(0L, delayMs), TimeUnit.MILLISECONDS);
    }

    public static void call(String service, String method, byte[] body, Result result) {
        send("POST", "sp://esperanto/" + service + "/" + method, body == null ? new byte[0] : body, result);
    }

    private static void send(String action, String uri, byte[] body, Result result) {
        SpotifyCosmosRouter current = router;
        if (current == null || safeDestroyed(current)) {
            if (result != null) post(() -> result.failed(NOT_CONNECTED));
            return;
        }
        Call call = new Call(current, result);
        LIVE.add(call);
        try {
            call.started(current.resolve(action, uri, body, call));
        } catch (Throwable e) {
            call.fail(safeDestroyed(current) ? NOT_CONNECTED : String.valueOf(e));
        }
    }

    public static void addStateListener(StateListener listener) {
        if (listener == null) return;
        synchronized (LOCK) {
            LISTENERS.addIfAbsent(listener);
            if (stream == null && router != null && !safeDestroyed(router)) {
                openStreamLocked();
            }
        }
    }

    public static void removeStateListener(StateListener listener) {
        synchronized (LOCK) {
            LISTENERS.remove(listener);
            if (LISTENERS.isEmpty()) {
                closeStreamLocked();
            }
        }
    }

    private static void openStreamLocked() {
        SpotifyCosmosRouter current = router;
        if (current == null || safeDestroyed(current) || stream != null) return;
        Stream s = new Stream(current);
        stream = s;
        LIVE.add(s);
        try {
            s.started(current.resolve("SUB", GET_STATE, SpotifyEsperanto.getState(), s));
        } catch (Throwable e) {
            s.close();
            scheduleReopenLocked(current, String.valueOf(e));
        }
    }

    private static void closeStreamLocked() {
        Stream s = stream;
        stream = null;
        if (s != null) s.close();
    }

    private static void scheduleReopenLocked(SpotifyCosmosRouter failedOn, String reason) {
        lastProblem = reason;
        if (router != failedOn || LISTENERS.isEmpty() || reopenDue || safeDestroyed(failedOn)) return;
        reopenDue = true;
        long wait = reopenMs;
        reopenMs = Math.min(reopenMs * 2L, LAST_REOPEN_MS);
        postDelayed(() -> {
            synchronized (LOCK) {
                reopenDue = false;
                if (router == failedOn && stream == null && !LISTENERS.isEmpty()) {
                    openStreamLocked();
                }
            }
        }, wait);
    }

    private static boolean safeDestroyed(SpotifyCosmosRouter r) {
        try {
            return r.destroyed();
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static final class Call implements SpotifyCosmosRouter.Callback {
        final SpotifyCosmosRouter sentThrough;
        private final Result result;
        private final AtomicReference<SpotifyCosmosRouter.Cancel> cancelRef = new AtomicReference<>();
        private final AtomicBoolean finished = new AtomicBoolean(false);

        Call(SpotifyCosmosRouter sentThrough, Result result) {
            this.sentThrough = sentThrough;
            this.result = result;
        }

        void started(SpotifyCosmosRouter.Cancel cancel) {
            cancelRef.set(cancel);
            if (finished.get()) {
                cancelQuietly(cancelRef.getAndSet(null));
            }
        }

        @Override
        public void onResponse(int status, byte[] body) {
            if (!finish()) return;
            byte[] copy = body == null ? new byte[0] : body.clone();
            if (result == null) return;
            if (status == 200) {
                post(() -> result.done(copy));
            } else {
                post(() -> result.failed("HTTP " + status));
            }
        }

        @Override
        public void onError(Throwable error) {
            fail(error == null ? "unknown error" : String.valueOf(error));
        }

        void fail(String reason) {
            if (!finish()) return;
            if (result != null) post(() -> result.failed(reason));
        }

        private boolean finish() {
            if (!finished.compareAndSet(false, true)) return false;
            LIVE.remove(this);
            cancelQuietly(cancelRef.getAndSet(null));
            return true;
        }
    }

    private static final class Stream implements SpotifyCosmosRouter.Callback {
        private final SpotifyCosmosRouter onRouter;
        private final AtomicReference<SpotifyCosmosRouter.Cancel> cancelRef = new AtomicReference<>();
        private final AtomicBoolean closed = new AtomicBoolean(false);

        Stream(SpotifyCosmosRouter onRouter) {
            this.onRouter = onRouter;
        }

        void started(SpotifyCosmosRouter.Cancel cancel) {
            cancelRef.set(cancel);
            if (closed.get()) {
                cancelQuietly(cancelRef.getAndSet(null));
            }
        }

        void close() {
            if (!closed.compareAndSet(false, true)) return;
            LIVE.remove(this);
            cancelQuietly(cancelRef.getAndSet(null));
        }

        @Override
        public void onResponse(int status, byte[] body) {
            if (closed.get()) return;
            if (status != 200 || body == null) {
                synchronized (LOCK) {
                    if (stream == this) {
                        closeStreamLocked();
                        scheduleReopenLocked(onRouter, "GetState status " + status);
                    }
                }
                return;
            }
            byte[] copy = body.clone();
            post(() -> {
                if (closed.get()) return;
                try {
                    SpotifyEsperanto.PlayerState st = SpotifyEsperanto.parseState(copy);
                    synchronized (LOCK) {
                        reopenMs = FIRST_REOPEN_MS;
                        lastProblem = null;
                    }
                    lastState = st;
                    for (StateListener l : LISTENERS) {
                        try {
                            l.onState(st);
                        } catch (Throwable e) {
                            SpotifyLogger.warn("State listener error", e);
                        }
                    }
                } catch (Throwable e) {
                    SpotifyLogger.warn("Failed to parse ContextPlayerState", e);
                }
            });
        }

        @Override
        public void onError(Throwable error) {
            synchronized (LOCK) {
                if (stream == this) {
                    closeStreamLocked();
                    scheduleReopenLocked(onRouter, String.valueOf(error));
                }
            }
        }
    }

    private static void cancelQuietly(SpotifyCosmosRouter.Cancel c) {
        if (c == null) return;
        try {
            c.cancel();
        } catch (Throwable ignored) {
        }
    }
}
