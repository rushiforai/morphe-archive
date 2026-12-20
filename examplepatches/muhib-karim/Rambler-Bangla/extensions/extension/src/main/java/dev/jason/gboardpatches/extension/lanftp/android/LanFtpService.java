package dev.jason.gboardpatches.extension.lanftp.android;

import android.app.Service;
import android.content.*;
import android.net.*;
import android.os.*;
import android.util.Log;
import java.util.UUID;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.*;
import dev.jason.gboardpatches.extension.lanftp.config.LanFtpPreferences;
import dev.jason.gboardpatches.extension.lanftp.runtime.*;
import dev.jason.gboardpatches.extension.lanftp.runtime.fs.*;

public final class LanFtpService extends Service implements LanFtpActivityObserver {
    enum StartupFailureReason {
        LOCAL_NETWORK_PERMISSION("Local network permission is required to start FTP"),
        ALL_FILES_PERMISSION("All files access is required for the shared-storage root"),
        ROOT_PERMISSION("FTP root folder permission is unavailable; select the root folder again"),
        PRIVATE_WIFI("Connect the phone to a private Wi-Fi LAN first");
        private final String userMessage;
        StartupFailureReason(String m) { userMessage = m; }
    }

    static final class StartupFailureException extends IllegalStateException {
        private final StartupFailureReason reason;
        StartupFailureException(StartupFailureReason r, Throwable c) {
            super(java.util.Objects.requireNonNull(r, "reason").userMessage, c); this.reason = r;
        }
    }

    private static final String TAG = "GboardLanFtp";
    private static final long IDLE_TIMEOUT_CHECK_INTERVAL_MS = 30_000L;
    private static final long TRANSFER_SPEED_EXPIRY_REFRESH_MS = 2_100L;
    private static final AtomicReference<LanFtpService> ACTIVE_SERVICE = new AtomicReference<>();

    private final AtomicLong generation = new AtomicLong();
    private final Object runtimeLock = new Object();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final LanFtpLifecycleExecutor lifecycleExecutor = new LanFtpLifecycleExecutor(new LanFtpThreadFactory());

    private LanFtpEngine engine;
    private LanFtpStagingDocumentStore exportedStore;
    private LanFtpNetworkResolver.Snapshot networkSnapshot;
    private ConnectivityManager.NetworkCallback networkCallback;
    private LanFtpRuntimeLockController runtimeLocks;
    private LanFtpNotificationController notifications;
    private long idleTimeoutMs = LanFtpPreferences.DEFAULT_IDLE_TIMEOUT_MS, lastActivityElapsedMs, activePasswordRevision;
    private int sessionCount, transferCount;
    private volatile int latestStartId;
    private String endpoint = "";
    private volatile boolean failed, destroyed, configuredReadOnly = true;
    private LanFtpRuntimeEventPublisher runtimeEvents;

    private final Runnable idleCheck = new Runnable() {
        @Override public void run() { runContainedCallback("idle handler", this::runContained); }
        private void runContained() {
            if (destroyed) return;
            boolean stop;
            synchronized (runtimeLock) {
                stop = engine != null && sessionCount == 0 && transferCount == 0
                        && SystemClock.elapsedRealtime() - lastActivityElapsedMs >= idleTimeoutMs;
            }
            if (stop) requestOrderlyStop("Stopped after 15 minutes without FTP activity", false);
            else mainHandler.postDelayed(this, IDLE_TIMEOUT_CHECK_INTERVAL_MS);
        }
    };

    private final Runnable transferSpeedExpiryRefresh = () -> runContainedCallback("transfer status handler", () -> {
        String status; LanFtpSessionInfo tx;
        synchronized (runtimeLock) {
            if (engine == null || transferCount == 0 || destroyed) return;
            publishRunningStateLocked(true);
            status = runningNotificationStatusLocked(); tx = activeTransferLocked();
        }
        notifications.update(status, tx);
    });

    static boolean requestStart(Context context, LanFtpServerConfigSnapshot snapshot) {
        Context appContext = applicationContext(context);
        if (appContext == null) return false;
        SharedPreferences preferences = null;
        try {
            if (!LanFtpLocalNetworkPermission.isGranted(appContext) || snapshot == null || !snapshot.enabled() || snapshot.rootTreeUri().isEmpty()
                    || (LanFtpPreferences.isSharedStorageRoot(snapshot.rootTreeUri()) && !LanFtpAllFilesAccess.isGranted(appContext))) {
                requestStop(appContext); return false;
            }
            preferences = LanFtpPreferences.preferences(appContext);
            LanFtpPreferences.Snapshot priv = LanFtpPreferences.read(preferences);
            if (!snapshot.equals(priv.toConfigSnapshot())) throw new IllegalStateException("LAN FTP persisted configuration changed");
            startForegroundCommand(appContext, LanFtpServiceCommand.startIntent(appContext, snapshot, priv));
            return true;
        } catch (Throwable throwable) {
            if (preferences != null) LanFtpPreferences.setEnabled(preferences, false);
            logContainedFailure("Foreground-service start request failed", throwable);
            requestStop(appContext); return false;
        }
    }

    static void requestStop(Context context) {
        Context app = applicationContext(context);
        if (app == null) return;
        try { startForegroundCommand(app, LanFtpServiceCommand.stopIntent(app)); }
        catch (Throwable t) {
            Log.w(TAG, "Could not request LAN FTP stop", t);
            try { app.stopService(new Intent(app, LanFtpService.class)); } catch (Throwable ignored) {}
        }
    }

    @Override public void onCreate() {
        try {
            super.onCreate();
            runtimeEvents = new LanFtpRuntimeEventPublisher(this); ACTIVE_SERVICE.set(this);
            runtimeLocks = new LanFtpRuntimeLockController(this); notifications = new LanFtpNotificationController(this);
            notifications.startForeground(); publishRuntimeStatus(LanFtpRuntimeStatus.starting(), false);
            lastActivityElapsedMs = SystemClock.elapsedRealtime();
        } catch (Throwable throwable) { handleContainedCallbackFailure("service create", throwable); }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            latestStartId = startId;
            String action = intent == null ? "" : intent.getAction();
            if (LanFtpServiceCommand.ACTION_STOP.equals(action)) { requestOrderlyStop("Stopped by user", false); return START_NOT_STICKY; }
            if (!LanFtpServiceCommand.ACTION_START_OR_UPDATE.equals(action) || intent == null) {
                requestOrderlyStop("Stopped after process restart", false); return START_NOT_STICKY;
            }
            long requestedGeneration = generation.incrementAndGet();
            quiesceCurrentRuntime();
            failed = false;
            publishRuntimeStatus(LanFtpRuntimeStatus.starting(), false);
            if (notifications != null) { notifications.beginStart(); notifications.update("Applying LAN FTP configuration"); }
            LanFtpServerController.from(this).requestTileRefresh();
            Intent snapshotIntent = new Intent(intent);
            if (!lifecycleExecutor.replaceQueuedTask(() -> applySnapshotSafely(requestedGeneration, snapshotIntent, startId))) {
                failAndStop("Server is busy applying another configuration", new IllegalStateException("LAN FTP lifecycle queue is saturated"));
            }
        } catch (Throwable throwable) { handleContainedCallbackFailure("service start command", throwable); }
        return START_NOT_STICKY;
    }

    @Override public void onDestroy() {
        synchronized (runtimeLock) { destroyed = true; generation.incrementAndGet(); }
        quiesceCurrentRuntime();
        try { mainHandler.removeCallbacksAndMessages(null); } catch (Throwable t) { logContainedFailure("Destroy callback cancellation failed", t); }
        scheduleRuntimeShutdown(this::completeDestroyAfterRuntimeShutdown);
        try { lifecycleExecutor.shutdown(); } catch (Throwable t) { logContainedFailure("Lifecycle executor shutdown failed", t); }
        finally { try { super.onDestroy(); } catch (Throwable t) { logContainedFailure("Service superclass destroy failed", t); } }
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    private void completeDestroyAfterRuntimeShutdown() {
        boolean releasedActiveService = false;
        try { releasedActiveService = ACTIVE_SERVICE.compareAndSet(this, null); } catch (Throwable t) { logContainedFailure("Active-service release failed", t); }
        try { if (releasedActiveService && !failed) resetRuntimeStatus(); } catch (Throwable t) { logContainedFailure("Stopped-state publication failed", t); }
        if (releasedActiveService) { try { LanFtpServerController.from(this).requestTileRefresh(); } catch (Throwable t) { logContainedFailure("Final Tile refresh failed", t); } }
        try { if (releasedActiveService && notifications != null) notifications.stop(failed); } catch (Throwable t) { logContainedFailure("Foreground notification removal failed", t); }
    }

    @Override public void onTimeout(int startId, int fgsType) {
        runContainedCallback("foreground-service timeout", () -> requestOrderlyStop("Android foreground-service time limit reached", true));
    }

    @Override public void onSessionCountChanged(int count) { runContainedCallback("session-count observer", () -> updateSessionOrTransfer(count, true)); }
    @Override public void onTransferCountChanged(int count) { runContainedCallback("transfer-count observer", () -> updateSessionOrTransfer(count, false)); }

    private void updateSessionOrTransfer(int count, boolean sessionUpdate) {
        String status; LanFtpSessionInfo tx;
        synchronized (runtimeLock) {
            boolean attached = engine != null && !destroyed;
            lastActivityElapsedMs = SystemClock.elapsedRealtime();
            if (sessionUpdate) sessionCount = Math.max(0, count);
            else transferCount = attached ? Math.max(0, count) : 0;
            updateRuntimeLocksLocked();
            if (sessionUpdate || attached) publishRunningStateLocked(false);
            status = runningNotificationStatusLocked(); tx = activeTransferLocked();
        }
        if (!sessionUpdate && count <= 0) mainHandler.removeCallbacks(transferSpeedExpiryRefresh);
        notifications.update(status, tx);
        if (sessionUpdate) LanFtpServerController.from(this).requestTileRefresh();
    }

    @Override public void onSessionActivityChanged() { runContainedCallback("session-activity observer", this::updateSessionActivity); }

    private void updateSessionActivity() {
        String status; LanFtpSessionInfo tx;
        synchronized (runtimeLock) {
            lastActivityElapsedMs = SystemClock.elapsedRealtime(); publishRunningStateLocked(true);
            status = runningNotificationStatusLocked(); tx = activeTransferLocked();
        }
        notifications.update(status, tx);
        mainHandler.removeCallbacks(transferSpeedExpiryRefresh);
        mainHandler.postDelayed(
                transferSpeedExpiryRefresh, TRANSFER_SPEED_EXPIRY_REFRESH_MS);
    }

    private void applySnapshotSafely(long requestedGeneration, Intent intent, int startId) {
        try {
            quiesceCurrentRuntime(); shutdownRuntime();
            if (destroyed || requestedGeneration != generation.get()) return;
            if (!LanFtpLocalNetworkPermission.isGranted(this)) throw new StartupFailureException(StartupFailureReason.LOCAL_NETWORK_PERMISSION, null);
            LanFtpServiceCommand.Decoded command = LanFtpServiceCommand.decode(intent);
            LanFtpServerConfig config = command.config();
            boolean sharedRoot = LanFtpPreferences.isSharedStorageRoot(config.rootTreeUri());
            Uri rootUri = sharedRoot ? null : Uri.parse(config.rootTreeUri());
            if (sharedRoot) { if (!LanFtpAllFilesAccess.isGranted(this)) throw new StartupFailureException(StartupFailureReason.ALL_FILES_PERMISSION, null); }
            else if (!hasPersistedRootGrant(rootUri, config.readOnly())) throw new StartupFailureException(StartupFailureReason.ROOT_PERMISSION, null);
            LanFtpNetworkResolver.Snapshot network = LanFtpNetworkResolver.resolve(this);
            if (network == null) throw new StartupFailureException(StartupFailureReason.PRIVATE_WIFI, null);
            LanFtpLocalNetworkPreflight.verifyLanListenerAllowed(network.address);
            LanFtpDocumentStore store = sharedRoot ? new LocalLanFtpDocumentStore(Environment.getExternalStorageDirectory(), config.readOnly())
                    : new SafLanFtpDocumentStore(this, rootUri, config.readOnly(), () -> requestOrderlyStop("Root folder permission was revoked", true));
            LanFtpStagingDocumentStore staging = new LanFtpStagingDocumentStore(store);
            LanFtpEngine replacement = new LanFtpEngine(config, network.address.getHostAddress(),
                    new LanFtpFileSystemFactory(staging, config.username(), config.readOnly(), config.allowAnonymous()), this);
            synchronized (runtimeLock) {
                if (destroyed || requestedGeneration != generation.get()) return;
                engine = replacement; exportedStore = staging; networkSnapshot = network; configuredReadOnly = config.readOnly();
                idleTimeoutMs = command.idleTimeoutMs(); activePasswordRevision = command.passwordRevision();
                endpoint = network.endpoint(config.controlPort()); sessionCount = 0; transferCount = 0;
                lastActivityElapsedMs = SystemClock.elapsedRealtime(); failed = false;
            }
            replacement.start();
            registerNetworkCallback(network);
            boolean obsolete;
            synchronized (runtimeLock) {
                obsolete = destroyed || requestedGeneration != generation.get() || engine != replacement;
                if (!obsolete) { updateRuntimeLocksLocked(); publishRunningStateLocked(false); }
            }
            if (obsolete) { replacement.quiesce(); shutdownRuntime(); return; }
            mainHandler.removeCallbacks(idleCheck); mainHandler.postDelayed(idleCheck, IDLE_TIMEOUT_CHECK_INTERVAL_MS);
            synchronized (runtimeLock) { notifications.update(runningNotificationStatusLocked()); }
            LanFtpServerController.from(this).requestTileRefresh();
        } catch (Throwable throwable) { if (requestedGeneration == generation.get()) failAndStop(startupFailureReason(throwable), throwable); }
    }

    private void requestOrderlyStop(String reason, boolean publishFailure) {
        int requestedStopStartId = latestStartId; long requestedStopGeneration = generation.incrementAndGet();
        if (!publishFailure) publishRuntimeStatus(LanFtpRuntimeStatus.stopping(), false);
        quiesceCurrentRuntime();
        if (publishFailure) { failed = true; publishRuntimeStatus(LanFtpRuntimeStatus.failed(reason), false); notifications.updateFailure(reason); }
        scheduleRuntimeShutdown(() -> {
            if (requestedStopGeneration != generation.get()) return;
            if (!publishFailure) resetRuntimeStatus();
            stopSelfResult(requestedStopStartId);
        });
    }

    private void failAndStop(String reason, Throwable throwable) {
        int requestedStopStartId = latestStartId; long requestedStopGeneration = generation.incrementAndGet();
        quiesceCurrentRuntime(); failed = true;
        try { LanFtpPreferences.setEnabled(LanFtpPreferences.preferences(this), false); } catch (Throwable t) { logContainedFailure("Failed-state persistence failed", t); }
        logContainedFailure(reason, throwable);
        publishRuntimeStatus(LanFtpRuntimeStatus.failed(reason), false); notifications.updateFailure(reason);
        LanFtpServerController.from(this).requestTileRefresh();
        scheduleRuntimeShutdown(() -> { if (requestedStopGeneration != generation.get()) return; stopSelfResult(requestedStopStartId); });
    }

    private void scheduleRuntimeShutdown(Runnable afterShutdown) {
        long gen = generation.get(); int startId = latestStartId;
        Runnable cleanup = () -> {
            shutdownRuntime();
            if (afterShutdown != null) { try { afterShutdown.run(); } catch (Throwable t) { Log.w(TAG, "LAN FTP post-shutdown action failed", t); } }
        };
        try { lifecycleExecutor.replaceQueueWithShutdown(cleanup); }
        catch (Throwable t) { logContainedFailure("Runtime shutdown scheduling failed", t); startEmergencyShutdown(cleanup, gen, startId); }
    }

    private void startEmergencyShutdown(Runnable cleanup, long gen, int startId) {
        try {
            Thread t = new Thread(() -> {
                try { cleanup.run(); } catch (Throwable err) {
                    failed = true; logContainedFailure("Emergency cleanup task failed", err);
                    try { stopServiceAfterFailure(gen, startId); } catch (Throwable sf) { logContainedFailure("Emergency stopSelf failed", sf); }
                }
            }, "LanFtpEmergencyShutdown");
            t.setDaemon(true); t.start();
        } catch (Throwable t) {
            logContainedFailure("Emergency runtime shutdown failed", t);
            try { stopServiceAfterFailure(gen, startId); } catch (Throwable sf) { logContainedFailure("Emergency fallback stopSelf failed", sf); }
        }
    }

    private void shutdownRuntime() {
        try { mainHandler.removeCallbacks(idleCheck); mainHandler.removeCallbacks(transferSpeedExpiryRefresh); }
        catch (Throwable t) { logContainedFailure("Runtime callback cancellation failed", t); }
        LanFtpEngine currentEngine; LanFtpNetworkResolver.Snapshot net; ConnectivityManager.NetworkCallback cb;
        synchronized (runtimeLock) {
            currentEngine = engine; engine = null; exportedStore = null; net = networkSnapshot; networkSnapshot = null;
            cb = networkCallback; networkCallback = null; sessionCount = 0; transferCount = 0; endpoint = "";
            configuredReadOnly = true; activePasswordRevision = 0L;
        }
        try {
            if (currentEngine != null) { try { currentEngine.stop(); } catch (Throwable t) { logContainedFailure("FTP engine shutdown failed", t); } }
            if (net != null && cb != null) { try { net.manager.unregisterNetworkCallback(cb); } catch (Throwable t) { logContainedFailure("FTP network callback release failed", t); } }
        } finally { synchronized (runtimeLock) { if (runtimeLocks != null) runtimeLocks.release(); } }
    }

    private void quiesceCurrentRuntime() { LanFtpEngine cur; synchronized (runtimeLock) { cur = engine; } if (cur != null) { try { cur.quiesce(); } catch (Throwable t) { logContainedFailure("FTP runtime quiesce failed", t); } } }

    private void registerNetworkCallback(LanFtpNetworkResolver.Snapshot s) {
        ConnectivityManager.NetworkCallback cb = new ConnectivityManager.NetworkCallback() {
            @Override public void onLost(Network network) {
                runContainedCallback("network lost", () -> { if (s.network.equals(network)) requestOrderlyStop("Wi-Fi network was lost", true); });
            }
            @Override public void onLinkPropertiesChanged(Network n, LinkProperties p) {
                runContainedCallback("network properties changed", () -> {
                    if (!s.network.equals(n) || p == null) return;
                    for (LinkAddress a : p.getLinkAddresses()) if (s.address.equals(a.getAddress())) return;
                    requestOrderlyStop("Wi-Fi address changed", true);
                });
            }
        };
        s.manager.registerDefaultNetworkCallback(cb);
        synchronized (runtimeLock) { networkCallback = cb; }
    }

    private boolean hasPersistedRootGrant(Uri uri, boolean readOnly) {
        if (uri == null || !"content".equals(uri.getScheme())) return false;
        try {
            for (UriPermission p : getContentResolver().getPersistedUriPermissions()) {
                if (uri.equals(p.getUri()) && p.isReadPermission() && (readOnly || p.isWritePermission())) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private void publishRunningStateLocked(boolean progress) {
        if (engine == null || endpoint.isEmpty()) return;
        publishRuntimeStatus(LanFtpRuntimeStatus.running(endpoint, engine.sessionInfos(), transferCount,
                exportedStore == null || exportedStore.supportsRandomAccess(), activePasswordRevision), progress);
    }

    private void publishRuntimeStatus(LanFtpRuntimeStatus status, boolean progress) {
        if (runtimeEvents == null) LanFtpRuntimeRegistry.publish(status); else runtimeEvents.publish(status, progress);
    }

    private void resetRuntimeStatus() {
        if (runtimeEvents == null) LanFtpRuntimeRegistry.reset(); else runtimeEvents.reset();
    }

    private void updateRuntimeLocksLocked() {
        if (runtimeLocks == null) return;
        if (engine != null && !destroyed) runtimeLocks.acquire(); else runtimeLocks.release();
    }

    private String runningNotificationStatusLocked() {
        return endpoint.isEmpty() ? "LAN FTP stopped" : endpoint + (configuredReadOnly ? " • read-only" : " • read-write")
                + " • " + sessionCount + " clients • " + transferCount + " transfers";
    }

    private LanFtpSessionInfo activeTransferLocked() {
        if (engine == null || transferCount == 0) return null;
        LanFtpSessionInfo newest = null;
        for (LanFtpSessionInfo s : engine.sessionInfos()) {
            if (!s.isTransferActive()) continue;
            if (newest == null || s.lastActivityMillis() > newest.lastActivityMillis()
                    || (s.lastActivityMillis() == newest.lastActivityMillis() && (s.loginTimeMillis() > newest.loginTimeMillis()
                    || (s.loginTimeMillis() == newest.loginTimeMillis() && s.id().compareTo(newest.id()) > 0)))) newest = s;
        }
        return newest;
    }

    static boolean kickSession(String sessionId) {
        LanFtpService s = ACTIVE_SERVICE.get();
        if (s == null || sessionId == null) return false;
        try { LanFtpEngine cur; synchronized (s.runtimeLock) { cur = s.engine; } return cur != null && cur.kickSession(UUID.fromString(sessionId)); }
        catch (Throwable ignored) { return false; }
    }

    static boolean isServiceCreated() { return ACTIVE_SERVICE.get() != null; }
    private static void startForegroundCommand(Context ctx, Intent i) { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ctx.startForegroundService(i); else ctx.startService(i); }
    private static Context applicationContext(Context ctx) { if (ctx == null) return null; Context a = ctx.getApplicationContext(); return a != null ? a : ctx; }

    static String startupFailureReason(Throwable throwable) {
        boolean perm = false, io = false; Throwable cur = throwable;
        for (int d = 0; cur != null && d < 16; d++) {
            if (cur instanceof StartupFailureException sf) return sf.reason.userMessage;
            if (cur instanceof java.net.BindException) return "FTP control port is unavailable";
            perm |= cur instanceof SecurityException; io |= cur instanceof java.io.IOException;
            Throwable next = cur.getCause(); cur = next == cur ? null : next;
        }
        return perm ? "FTP storage or network permission is unavailable" : (io ? "FTP storage or network setup failed" : "FTP server could not start");
    }

    private void runContainedCallback(String boundary, Runnable cb) {
        try { cb.run(); } catch (Throwable throwable) { handleContainedCallbackFailure(boundary, throwable); }
    }

    private void handleContainedCallbackFailure(String boundary, Throwable throwable) {
        String safe = boundary == null || boundary.trim().isEmpty() ? "callback" : boundary;
        logContainedFailure("Contained " + safe + " failure", throwable);
        int requestedStopStartId = latestStartId; long requestedStopGeneration = generation.incrementAndGet();
        quiesceCurrentRuntime(); failed = true;
        String reason = "LAN FTP stopped after an internal " + safe + " failure";
        try { publishRuntimeStatus(LanFtpRuntimeStatus.failed(reason), false); } catch (Throwable t) { logContainedFailure("Failure-state publication failed", t); }
        try { if (notifications != null) notifications.updateFailure(reason); } catch (Throwable t) { logContainedFailure("Failure notification update failed", t); }
        try { scheduleRuntimeShutdown(() -> stopServiceAfterFailure(requestedStopGeneration, requestedStopStartId)); }
        catch (Throwable t) {
            logContainedFailure("Fail-closed shutdown request failed", t);
            startEmergencyShutdown(() -> { shutdownRuntime(); stopServiceAfterFailure(requestedStopGeneration, requestedStopStartId); }, requestedStopGeneration, requestedStopStartId);
        }
    }

    private void stopServiceAfterFailure(long requestedStopGeneration, int requestedStopStartId) {
        if (requestedStopGeneration != generation.get() || ACTIVE_SERVICE.get() != this) return;
        if (requestedStopStartId > 0) stopSelfResult(requestedStopStartId); else stopSelf();
    }

    private static void logContainedFailure(String b, Throwable t) {
        try { Log.w(TAG, b + " [" + (t == null ? "unknown" : t.getClass().getSimpleName()) + "]"); } catch (Throwable ignored) {}
    }

    private final class LanFtpThreadFactory implements ThreadFactory {
        @Override public Thread newThread(Runnable r) {
            Thread t = new Thread(() -> { try { r.run(); } catch (Throwable err) { handleContainedCallbackFailure("lifecycle worker", err); } }, "LanFtpLifecycle");
            t.setDaemon(true); return t;
        }
    }
}
