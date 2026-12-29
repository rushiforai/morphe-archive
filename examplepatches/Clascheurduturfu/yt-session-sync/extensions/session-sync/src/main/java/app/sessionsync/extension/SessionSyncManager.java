package app.sessionsync.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Coordinates cross-device HTTP GET/PUT sync on top of Morphe's PlaybackSessionPatch.
 */
@SuppressWarnings("unused")
public final class SessionSyncManager {
    private static final String TAG = "YtSessionSync";
    private static final long PUSH_DEBOUNCE_MS = 10_000L;
    private static final long WARM_PULL_COOLDOWN_MS = 6_000L;
    private static final long INITIAL_WAIT_TIMEOUT_MS = 2_500L;
    private static final long RESTORE_POLL_MS = 150L;
    private static final long STARTUP_DEADLINE_MS = 10_000L;
    private static final int CONNECT_TIMEOUT_MS = 2_500;
    private static final int READ_TIMEOUT_MS = 3_000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "YtSessionSyncIO");
        t.setDaemon(true);
        return t;
    });

    private static volatile Context appContext;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile boolean lifecycleRegistered;

    private static volatile boolean initialFetchInFlight;
    private static volatile long initialFetchStartedAt;
    private static volatile JSONObject pendingRemoteJson;
    private static volatile long pendingRemoteUpdatedAt;
    private static volatile boolean pendingRemoteCleared;

    private static volatile boolean nextSaveIsFlush;
    private static volatile boolean explicitDismissPending;
    private static volatile boolean applyingRemote;

    private static volatile long lastPushElapsed;
    private static volatile String lastPushedVideoId = "";
    private static volatile long lastPushedPosMs = -1L;
    private static volatile long lastWarmPullElapsed;

    private static final Application.ActivityLifecycleCallbacks WARM_LIFECYCLE =
            new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity activity, Bundle state) {}
                @Override public void onActivityStarted(Activity activity) {}
                @Override public void onActivityResumed(Activity activity) {
                    if (activity != currentActivity.get()) return;
                    if (initialFetchInFlight) return;
                    Context ctx = appContext;
                    if (ctx == null || !SessionSyncConfig.isConfigured(ctx)) return;
                    if (!SessionSyncBridge.isRestoreEnabled()) return;
                    long now = SystemClock.elapsedRealtime();
                    if (now - lastWarmPullElapsed < WARM_PULL_COOLDOWN_MS) return;
                    if (!SessionSyncBridge.isPlayerIdle()) return;
                    lastWarmPullElapsed = now;
                    fetchRemoteAsync(activity, true);
                }
                @Override public void onActivityPaused(Activity activity) {}
                @Override public void onActivityStopped(Activity activity) {}
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
                @Override public void onActivityDestroyed(Activity activity) {}
            };

    private SessionSyncManager() {}

    /** Hooked at end of PlaybackSessionPatch.initializeActivity(Activity, Bundle). */
    public static void onActivityInitialized(Activity activity, Bundle state) {
        try {
            if (activity == null) return;
            appContext = activity.getApplicationContext();
            currentActivity = new WeakReference<>(activity);
            if (!lifecycleRegistered) {
                lifecycleRegistered = true;
                activity.getApplication().registerActivityLifecycleCallbacks(WARM_LIFECYCLE);
            }

            if (!SessionSyncConfig.isConfigured(appContext) || !SessionSyncBridge.isRestoreEnabled()) {
                return;
            }
            Log.i(TAG, "onActivityInitialized v" + SessionSyncConfig.VERSION + " — pulling remote session");

            Intent intent = activity.getIntent();
            boolean isLauncherLaunch = intent != null
                    && Intent.ACTION_MAIN.equals(intent.getAction())
                    && intent.getData() == null;
            if (!isLauncherLaunch) return;

            // Keep Morphe's startup restore path armed even if local saved == null,
            // so a remote session from PC/Tesla can populate it.
            SessionSyncBridge.setCheckingStartup(true);
            SessionSyncBridge.setStartupDeadline(SystemClock.elapsedRealtime() + STARTUP_DEADLINE_MS);
            initialFetchInFlight = true;
            initialFetchStartedAt = SystemClock.elapsedRealtime();
            lastWarmPullElapsed = initialFetchStartedAt;
            pendingRemoteJson = null;
            pendingRemoteCleared = false;

            fetchRemoteAsync(activity, false);
        } catch (Throwable t) {
            Log.e(TAG, "onActivityInitialized failure", t);
            initialFetchInFlight = false;
        }
    }

    /**
     * Hooked at index 0 of PlaybackSessionPatch.restoreIfReady(Activity).
     * Returns true to defer Morphe's restore until our quick remote GET finishes
     * or until the account provider is ready to bind a remote snapshot.
     */
    public static boolean shouldDeferRestore(Activity activity) {
        try {
            Context ctx = appContext != null ? appContext
                    : (activity != null ? activity.getApplicationContext() : null);
            if (ctx == null || !SessionSyncConfig.isConfigured(ctx)) return false;

            // Apply a pending remote clear right away.
            if (pendingRemoteCleared) {
                pendingRemoteCleared = false;
                applyingRemote = true;
                try {
                    SessionSyncBridge.setSavedSnapshot(null);
                    SessionSyncBridge.deleteLocalSessionFile(ctx);
                    SessionSyncBridge.setCheckingStartup(false);
                    SessionSyncConfig.setLocalUpdatedAt(ctx, pendingRemoteUpdatedAt);
                } finally {
                    applyingRemote = false;
                }
                return false;
            }

            // Apply a pending remote snapshot as soon as Morphe's account provider attaches.
            JSONObject pending = pendingRemoteJson;
            if (pending != null) {
                String account = SessionSyncBridge.getCurrentAccount();
                if (account == null || account.isEmpty()) {
                    // Wait briefly for account provider, Morphe's own deadline bounds this.
                    scheduleRestorePoll(activity);
                    return true;
                }
                pendingRemoteJson = null;
                applyRemoteSnapshotOnMain(ctx, pending, account, pendingRemoteUpdatedAt);
                return false;
            }

            if (initialFetchInFlight) {
                long elapsed = SystemClock.elapsedRealtime() - initialFetchStartedAt;
                if (elapsed < INITIAL_WAIT_TIMEOUT_MS) {
                    scheduleRestorePoll(activity);
                    return true;
                }
                // Timed out waiting for remote — proceed with whatever local snapshot exists.
                initialFetchInFlight = false;
            }
        } catch (Throwable t) {
            Log.e(TAG, "shouldDeferRestore failure", t);
            initialFetchInFlight = false;
        }
        return false;
    }

    /** Hooked at index 0 of PlaybackSessionPatch.save(boolean flush). */
    public static void onSaveInvoked(boolean flush) {
        nextSaveIsFlush = flush;
    }

    /** Hooked at index 0 of PlaybackSessionPatch.onMiniplayerDismissed(). */
    public static void onMiniplayerDismissed() {
        explicitDismissPending = true;
    }

    /**
     * Hooked at index 0 of PlaybackSessionPatch.update(PlaybackSessionSnapshot).
     * Returns true to block Morphe's local overwrite/clear (e.g. when Ignore Shorts
     * is enabled so opening a Short preserves the active video and queue).
     */
    public static boolean shouldBlockSessionUpdate(Object snapshot) {
        boolean flush = nextSaveIsFlush;
        nextSaveIsFlush = false;
        boolean dismissed = explicitDismissPending;
        explicitDismissPending = false;

        try {
            if (applyingRemote) return false;
            Context ctx = appContext;
            if (ctx == null) {
                ctx = SessionSyncBridge.getAppContextFallback();
                if (ctx != null) appContext = ctx;
            }

            if (ctx != null && SessionSyncConfig.isIgnoreShortsEnabled(ctx)) {
                if (snapshot != null && "SHORT".equals(SessionSyncBridge.getSnapshotKind(snapshot))) {
                    String shortId = SessionSyncBridge.getSnapshotVideoId(snapshot);
                    Log.i(TAG, "Ignoring Short session update (keeping saved video/queue): " + shortId);
                    return true;
                }
                if (snapshot == null && !dismissed && SessionSyncBridge.isCurrentVideoShort()) {
                    Log.i(TAG, "Blocking Short-triggered session clear (keeping saved video/queue)");
                    return true;
                }
            }

            handleSessionUpdated(ctx, snapshot, flush, dismissed);
        } catch (Throwable t) {
            Log.e(TAG, "shouldBlockSessionUpdate failure", t);
        }
        return false;
    }

    /** Backwards-compatible entry point (unused when shouldBlockSessionUpdate is hooked). */
    public static void onSessionUpdated(Object snapshot) {
        shouldBlockSessionUpdate(snapshot);
    }

    private static void handleSessionUpdated(Context ctx, Object snapshot, boolean flush, boolean dismissed) {
        try {
            if (ctx == null || !SessionSyncConfig.isConfigured(ctx)) return;

            long now = System.currentTimeMillis();
            if (snapshot == null) {
                if (!dismissed) return;
                SessionSyncConfig.setLocalUpdatedAt(ctx, now);
                lastPushedVideoId = "";
                lastPushedPosMs = -1L;
                JSONObject cleared = new JSONObject();
                cleared.put("version", 1);
                cleared.put("cleared", true);
                cleared.put("device", SessionSyncConfig.getDeviceName(ctx));
                cleared.put("updatedAt", now);
                pushJsonAsync(ctx, cleared.toString(), "cleared");
                return;
            }

            String videoId = SessionSyncBridge.getSnapshotVideoId(snapshot);
            long posMs = SessionSyncBridge.getSnapshotPositionMs(snapshot);
            if (videoId.isEmpty()) return;

            SessionSyncConfig.setLocalUpdatedAt(ctx, now);

            long elapsed = SystemClock.elapsedRealtime();
            boolean videoChanged = !videoId.equals(lastPushedVideoId);
            boolean posMoved = Math.abs(posMs - lastPushedPosMs) >= 2_000L;
            if (flush && !videoChanged && Math.abs(posMs - lastPushedPosMs) < 500L && (elapsed - lastPushElapsed < 2_000L)) {
                return;
            }
            if (!flush && !videoChanged && (elapsed - lastPushElapsed < PUSH_DEBOUNCE_MS || !posMoved)) {
                return;
            }

            String rawJson = SessionSyncBridge.snapshotToJson(snapshot);
            if (rawJson == null || rawJson.isEmpty()) return;

            JSONObject obj = new JSONObject(rawJson);
            // Strip Android-internal account ID on the wire so web/Tesla clients stay compatible & private.
            obj.put("account", "*");
            String title = SessionSyncBridge.getVideoTitle();
            if (!title.isEmpty()) obj.put("title", title);
            long duration = SessionSyncBridge.getVideoLengthMs();
            if (duration > 0) obj.put("duration", duration);
            obj.put("device", SessionSyncConfig.getDeviceName(ctx));
            obj.put("updatedAt", now);

            lastPushElapsed = elapsed;
            lastPushedVideoId = videoId;
            lastPushedPosMs = posMs;

            pushJsonAsync(ctx, obj.toString(), videoId + " @" + formatSeconds(posMs / 1000L));
        } catch (Throwable t) {
            Log.e(TAG, "onSessionUpdated failure", t);
        }
    }

    private static void fetchRemoteAsync(Activity activity, boolean warmResume) {
        final Context ctx = activity.getApplicationContext();
        final String url = SessionSyncConfig.getSyncUrl(ctx);
        final String auth = SessionSyncConfig.getAuthHeader(ctx);
        final String myDevice = SessionSyncConfig.getDeviceName(ctx);
        final long localTs = SessionSyncConfig.getLocalUpdatedAt(ctx);

        IO.execute(() -> {
            try {
                HttpResult res = httpRequest("GET", url, auth, null);
                if (res.code == 204 || res.code == 404) {
                    SessionSyncConfig.setLastPullStatus(ctx, "empty (" + res.code + ")");
                    finishInitialFetch(activity, warmResume, false);
                    return;
                }
                if (res.code < 200 || res.code >= 300 || res.body == null || res.body.trim().isEmpty()) {
                    SessionSyncConfig.setLastPullStatus(ctx, "HTTP " + res.code);
                    finishInitialFetch(activity, warmResume, false);
                    return;
                }

                JSONObject remote = new JSONObject(res.body);
                long remoteTs = remote.optLong("updatedAt", 0L);
                String remoteDev = remote.optString("device", "remote");
                boolean remoteCleared = remote.optBoolean("cleared", false);

                if (remoteTs <= localTs && localTs > 0L) {
                    Log.i(TAG, "Remote GET (" + (warmResume ? "warm" : "cold") + "): up to date (local newer)");
                    SessionSyncConfig.setLastPullStatus(ctx, "up to date (local newer)");
                    finishInitialFetch(activity, warmResume, false);
                    return;
                }

                if (remoteCleared) {
                    Log.i(TAG, "Remote GET (" + (warmResume ? "warm" : "cold") + "): cleared by " + remoteDev);
                    SessionSyncConfig.setLastPullStatus(ctx, "cleared by " + remoteDev);
                    pendingRemoteCleared = true;
                    pendingRemoteUpdatedAt = remoteTs;
                    finishInitialFetch(activity, warmResume, false);
                    return;
                }

                String vid = remote.optString("video", "");
                long pos = remote.optLong("position", 0L);
                if (vid.length() != 11) {
                    SessionSyncConfig.setLastPullStatus(ctx, "invalid remote video");
                    finishInitialFetch(activity, warmResume, false);
                    return;
                }

                String kind = remote.optString("kind", "VIDEO");
                if (SessionSyncConfig.isIgnoreShortsEnabled(ctx) && "SHORT".equals(kind)) {
                    Log.i(TAG, "Remote GET (" + (warmResume ? "warm" : "cold") + "): ignoring remote Short " + vid);
                    SessionSyncConfig.setLastPullStatus(ctx, "ignored remote Short (" + vid + ")");
                    finishInitialFetch(activity, warmResume, false);
                    return;
                }

                String pullMsg = String.format(
                        Locale.US, "pulled %s @%s (%s)", vid, formatSeconds(pos / 1000L), remoteDev);
                Log.i(TAG, "Remote GET (" + (warmResume ? "warm" : "cold") + "): " + pullMsg);
                SessionSyncConfig.setLastPullStatus(ctx, pullMsg);
                pendingRemoteJson = remote;
                pendingRemoteUpdatedAt = remoteTs;
                finishInitialFetch(activity, warmResume, true);
            } catch (Throwable t) {
                Log.w(TAG, "Remote GET failed: " + t.getMessage());
                SessionSyncConfig.setLastPullStatus(ctx, "err: " + shortErr(t));
                finishInitialFetch(activity, warmResume, false);
            }
        });
    }

    private static void finishInitialFetch(Activity activity, boolean warmResume, boolean gotRemoteSession) {
        MAIN.post(() -> {
            initialFetchInFlight = false;
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            if (warmResume) {
                if (!gotRemoteSession || !SessionSyncBridge.isPlayerIdle()) return;
                SessionSyncBridge.clearDismissedVideo();
                SessionSyncBridge.setCheckingStartup(true);
                SessionSyncBridge.setStartupDeadline(SystemClock.elapsedRealtime() + STARTUP_DEADLINE_MS);
                SessionSyncBridge.invokeRestoreIfReady(activity);
                return;
            }
            if (gotRemoteSession) {
                SessionSyncBridge.clearDismissedVideo();
                SessionSyncBridge.setCheckingStartup(true);
                SessionSyncBridge.setStartupDeadline(SystemClock.elapsedRealtime() + STARTUP_DEADLINE_MS);
                SessionSyncBridge.invokeRestoreIfReady(activity);
            } else {
                // No remote session — let Morphe restore local snapshot if present, else disarm.
                if (SessionSyncBridge.getSavedSnapshot() != null) {
                    SessionSyncBridge.setStartupDeadline(SystemClock.elapsedRealtime() + STARTUP_DEADLINE_MS);
                    SessionSyncBridge.invokeRestoreIfReady(activity);
                } else {
                    SessionSyncBridge.setCheckingStartup(false);
                }
            }
        });
    }

    private static void applyRemoteSnapshotOnMain(Context ctx, JSONObject remote, String account, long remoteTs) {
        applyingRemote = true;
        try {
            JSONObject normalized = new JSONObject();
            normalized.put("version", 1);
            normalized.put("account", account);
            normalized.put("video", remote.getString("video"));
            normalized.put("position", Math.max(0L, remote.optLong("position", 0L)));
            normalized.put("kind", remote.optString("kind", "VIDEO"));
            normalized.put("playlist", remote.optString("playlist", ""));
            normalized.put("keptQueue", remote.optBoolean("keptQueue", false));
            if (remote.has("captions") && !remote.isNull("captions")) {
                normalized.put("captions", remote.optBoolean("captions"));
            }
            if (remote.has("queue") && !remote.isNull("queue")) {
                normalized.put("queue", remote.getJSONObject("queue"));
            }

            String json = normalized.toString();
            Object snapshot = SessionSyncBridge.snapshotFromJson(json);
            if (snapshot != null) {
                SessionSyncBridge.setSavedSnapshot(snapshot);
                SessionSyncBridge.writeLocalSessionFile(ctx, json);
                SessionSyncConfig.setLocalUpdatedAt(ctx, remoteTs);
                lastPushedVideoId = remote.getString("video");
                lastPushedPosMs = Math.max(0L, remote.optLong("position", 0L));
                lastPushElapsed = SystemClock.elapsedRealtime();
            }
        } catch (Throwable t) {
            Log.e(TAG, "applyRemoteSnapshotOnMain failure", t);
        } finally {
            applyingRemote = false;
        }
    }

    private static void pushJsonAsync(Context ctx, String body, String label) {
        final String url = SessionSyncConfig.getSyncUrl(ctx);
        final String auth = SessionSyncConfig.getAuthHeader(ctx);
        IO.execute(() -> {
            try {
                HttpResult res = httpRequest("PUT", url, auth, body);
                if (res.code >= 200 && res.code < 300) {
                    Log.i(TAG, "Remote PUT ok: " + label);
                    SessionSyncConfig.setLastPushStatus(ctx, "ok (" + label + ")");
                } else {
                    Log.w(TAG, "Remote PUT HTTP " + res.code + " for " + label);
                    SessionSyncConfig.setLastPushStatus(ctx, "HTTP " + res.code);
                }
            } catch (Throwable t) {
                Log.w(TAG, "Remote PUT failed: " + t.getMessage());
                SessionSyncConfig.setLastPushStatus(ctx, "err: " + shortErr(t));
            }
        });
    }

    /** Triggered from Settings UI "Test sync now". */
    public static void testSyncNow(Context ctx, Consumer<String> onResult) {
        final Context app = ctx.getApplicationContext();
        if (!SessionSyncConfig.isConfigured(app)) {
            onResult.accept("Sync URL not configured");
            return;
        }
        final String url = SessionSyncConfig.getSyncUrl(app);
        final String auth = SessionSyncConfig.getAuthHeader(app);
        IO.execute(() -> {
            String msg;
            try {
                HttpResult res = httpRequest("GET", url, auth, null);
                if (res.code == 204 || res.code == 404) {
                    msg = "Connected OK (no remote session yet)";
                } else if (res.code >= 200 && res.code < 300 && res.body != null) {
                    JSONObject obj = new JSONObject(res.body);
                    if (obj.optBoolean("cleared", false)) {
                        msg = "Connected OK (remote session cleared)";
                    } else {
                        String vid = obj.optString("video", "?");
                        long pos = obj.optLong("position", 0L) / 1000L;
                        String dev = obj.optString("device", "remote");
                        String title = obj.optString("title", vid);
                        msg = "OK: " + title + " @" + formatSeconds(pos) + " (" + dev + ")";
                    }
                } else {
                    msg = "Sync failed: HTTP " + res.code;
                }
                SessionSyncConfig.setLastPullStatus(app, msg);
            } catch (Throwable t) {
                msg = "Sync error: " + shortErr(t);
                SessionSyncConfig.setLastPullStatus(app, msg);
            }
            final String finalMsg = msg;
            MAIN.post(() -> onResult.accept(finalMsg));
        });
    }

    private static void scheduleRestorePoll(Activity activity) {
        MAIN.postDelayed(() -> {
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                SessionSyncBridge.invokeRestoreIfReady(activity);
            }
        }, RESTORE_POLL_MS);
    }

    private static HttpResult httpRequest(String method, String urlStr, String authHeader, String body) throws Exception {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod(method);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setUseCaches(false);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "YtSessionSync/" + SessionSyncConfig.VERSION);
            if (authHeader != null && !authHeader.isEmpty()) {
                conn.setRequestProperty("Authorization", authHeader);
            }
            if (body != null) {
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                conn.setFixedLengthStreamingMode(bytes.length);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(bytes);
                }
            }
            int code = conn.getResponseCode();
            InputStream is = (code >= 200 && code < 400) ? conn.getInputStream() : conn.getErrorStream();
            String resp = is == null ? "" : readAll(is);
            return new HttpResult(code, resp);
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String readAll(InputStream is) throws Exception {
        try (InputStream in = is; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            int total = 0;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > 256 * 1024) break;
                out.write(buf, 0, n);
            }
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    private static String formatSeconds(long totalSec) {
        long s = Math.max(0L, totalSec);
        long h = s / 3600L;
        long m = (s % 3600L) / 60L;
        long sec = s % 60L;
        return h > 0
                ? String.format(Locale.US, "%d:%02d:%02d", h, m, sec)
                : String.format(Locale.US, "%d:%02d", m, sec);
    }

    private static String shortErr(Throwable t) {
        String name = t.getClass().getSimpleName();
        String msg = t.getMessage();
        if (msg == null || msg.isEmpty()) return name;
        return msg.length() > 60 ? msg.substring(0, 60) : msg;
    }

    private static final class HttpResult {
        final int code;
        final String body;
        HttpResult(int code, String body) {
            this.code = code;
            this.body = body;
        }
    }
}
