package com.waze.gw;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Coordinates Maps-requested headless Waze background sessions: lease renewal,
 * engine ownership, Android Auto car-session takeover, and mute state.
 */
public final class BackgroundSession {
    private static final String TAG = "WazeGW-BgSession";
    static final long LEASE_MS = 25_000L;
    private static final long PROJECTED_CLOSE_DELAY_MS = 1500L;
    // The service and Binder run in the same process. Never resurrect a lease after process death.
    private static long until;
    private static String pendingAction;
    private static PendingIntent pendingStart;
    private static final int REQUEST_CODE = 0x475753;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<Object> carSessions =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Runnable CLOSE_AFTER_PROJECTION = BackgroundSession::closeAfterProjection;
    private static Object projectedMainSession;
    private static long projectedDisconnectedAt = -1;

    private static Context appContext;
    private static long sequence;
    private static long ownerToken;
    private static Runnable shutdownAction;
    private static boolean pendingShutdown;
    private static boolean unsafeCarLifecycle;

    private static boolean muteRequested;
    private static long headlessAudioGeneration = 1;
    private static int activeClientUid = -1;
    private static volatile String lastEngineState = "stopped";
    private static volatile boolean engineStarting;

    private static final Runnable EXPIRE = () -> {
        Runnable request;
        synchronized (BackgroundSession.class) {
            if (pendingShutdown) return;
            if (remainingLeaseMs() > 0) {
                scheduleExpireLocked();
                return;
            }
            clearLease();
            if (ownerToken == 0 || shutdownAction == null) return;
            if (userPresent()) {
                adoptLocked();
                return;
            }
            pendingShutdown = true;
            request = shutdownAction;
        }
        try {
            request.run();
        } catch (Throwable failure) {
            Log.w(TAG, "Owned background shutdown failed", failure);
            synchronized (BackgroundSession.class) {
                adoptLocked();
            }
            markStopFailed();
        }
    };

    private BackgroundSession() { }

    static synchronized Bundle heartbeat(Context context, int uid, boolean mute, boolean requestStart) {
        Context app = context.getApplicationContext();
        if (!DataApiGrants.canControlUid(app, uid)) return status("consent_required");
        if (!requestStart) {
            if (uid == activeClientUid) releaseClient();
            return status("stopped");
        }
        if (activeClientUid != -1 && remainingLeaseMs() == 0) releaseClient();
        if (pendingShutdown || (ownerToken != 0 && activeClientUid == -1)
                || (activeClientUid != -1 && activeClientUid != uid)) return status("busy");
        if (!hasLocationPermission(app)) {
            if (uid == activeClientUid) releaseClient();
            return status("permission_required");
        }

        final boolean running;
        try {
            running = WazeHeadlessStartup.isEngineRunning();
        } catch (WazeHeadlessStartup.IncompatibleAbiException error) {
            return status("incompatible");
        } catch (RuntimeException error) {
            return status("error");
        }
        // Never acquire, mute or stop a user-owned engine, including one that is still starting.
        if (userPresent() || (running && ownerToken == 0)) {
            adoptLocked();
            return status(running ? "running" : "busy");
        }
        appContext = app;
        Gateway.clearBackgroundSessionShutdown();
        activeClientUid = uid;
        until = SystemClock.elapsedRealtime() + LEASE_MS;
        if (muteRequested != mute) {
            muteRequested = mute;
            invalidateHeadlessAudioLocked();
        }
        scheduleExpireLocked();
        BackgroundAudioGate.sync(app);
        if (running) return status("running");
        if (ownerToken != 0 || engineStarting) return status("starting");
        Bundle response = status(lastEngineState.equals("running") ? "stopped" : lastEngineState);
        if (pendingStart == null) {
            // Distinct PendingIntent identity, including after revocation and grant to the same UID.
            pendingAction = "com.wazemod.api.START." + java.util.UUID.randomUUID();
            Intent engineIntent = new Intent(app, BackgroundEngineService.class).setAction(pendingAction);
            pendingStart = PendingIntent.getForegroundService(app, REQUEST_CODE, engineIntent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_ONE_SHOT);
        }
        response.putParcelable("start", pendingStart);
        return response;
    }

    private static Bundle status(String state) {
        Bundle response = new Bundle();
        response.putInt("version", 2);
        response.putString("state", state);
        return response;
    }

    private static boolean userPresent() {
        return unsafeCarLifecycle || !carSessions.isEmpty() || BackgroundLifecycleProvider.hasAnyUserActivity()
                || HudLinkService.isConnected();
    }

    static synchronized void checkGrant(Context context) {
        if (activeClientUid != -1 && !DataApiGrants.canControlUid(context, activeClientUid)) releaseClient();
    }

    private static void cancelStart() {
        if (pendingStart != null) pendingStart.cancel();
        pendingStart = null;
        pendingAction = null;
    }

    private static void clearLease() {
        cancelStart();
        activeClientUid = -1;
        until = 0;
        muteRequested = false;
        invalidateHeadlessAudioLocked();
        MAIN.removeCallbacks(EXPIRE);
        if (appContext != null) BackgroundAudioGate.sync(appContext);
    }

    private static void releaseClient() {
        clearLease();
        if (ownerToken != 0 && shutdownAction != null && !pendingShutdown) MAIN.post(EXPIRE);
    }

    static synchronized void stopOwned(long token) {
        if (token != 0 && token == ownerToken) releaseClient();
    }

    static synchronized boolean isLeased() {
        return remainingLeaseMs() > 0;
    }

    private static long remainingLeaseMs() {
        return Math.max(0L, until - SystemClock.elapsedRealtime());
    }

    static synchronized boolean shouldMuteAudio() {
        return ownerToken != 0 && muteRequested && isLeased() && !userPresent();
    }

    // Consume the command exactly once on the service thread. A stale intent cannot borrow
    // another client's lease, even if delivered after the next session is already active.
    static synchronized long claimOwnership(Context context, Intent intent, boolean alreadyRunning) {
        if (intent == null || pendingAction == null || !pendingAction.equals(intent.getAction())) return 0;
        cancelStart();
        if (!isLeased() || !DataApiGrants.canControlUid(context, activeClientUid)
                || !hasLocationPermission(context) || alreadyRunning || userPresent()) {
            releaseClient();
            return 0;
        }
        ownerToken = ++sequence;
        cancelProjectionCloseLocked();
        return ownerToken;
    }

    static synchronized void abandon(long token) {
        if (token != 0 && ownerToken == token) adoptLocked();
    }

    static synchronized void watchOwnership(long token, Runnable request) {
        if (token == 0 || token != ownerToken) return;
        shutdownAction = request;
        if (activeClientUid == -1) MAIN.post(EXPIRE);
        else scheduleExpireLocked();
    }

    static void shutdownIfExpired(final long token, final Runnable action) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> shutdownIfExpired(token, action));
            return;
        }
        synchronized (BackgroundSession.class) {
            if (token == 0 || token != ownerToken) return;
            pendingShutdown = false;
            if (userPresent()) {
                adoptLocked();
                return;
            }
            if (remainingLeaseMs() > 0) {
                scheduleExpireLocked();
                return;
            }
            try {
                action.run();
            } catch (RuntimeException failure) {
                Log.w(TAG, "Owned native shutdown failed", failure);
                markStopFailed();
            } finally {
                adoptLocked();
            }
        }
    }

    private static void cancelProjectionCloseLocked() {
        projectedDisconnectedAt = -1;
        MAIN.removeCallbacks(CLOSE_AFTER_PROJECTION);
    }

    static synchronized void onUserTakeover() {
        // Phone navigation is now independent of the previous car session.
        cancelProjectionCloseLocked();
        Gateway.clearBackgroundSessionShutdown();
        adoptLocked();
    }

    static synchronized boolean isStopping() {
        return ownerToken != 0 && pendingShutdown;
    }

    static synchronized boolean isApiOwned() {
        return ownerToken != 0;
    }

    static synchronized long headlessAudioGeneration() {
        return HeadlessAlertAudio.isSessionEligible(
                ownerToken, remainingLeaseMs(), pendingShutdown, muteRequested, userPresent())
                ? headlessAudioGeneration : 0;
    }

    static synchronized void runHeadlessAudio(long generation, HeadlessAlertAudio.Callback callback)
            throws ReflectiveOperationException {
        if (generation != 0 && generation == headlessAudioGeneration()) {
            callback.run();
        }
    }

    private static void invalidateHeadlessAudioLocked() {
        headlessAudioGeneration++;
        HeadlessAlertAudio.clear();
    }

    static void setEngineStarting(boolean starting) {
        engineStarting = starting;
    }

    static void setEngineState(String state) {
        lastEngineState = state;
    }

    static void markStopFailed() {
        lastEngineState = "error";
    }

    /** Hooked at WazeCarAppService.onCreateSession(SessionInfo) return to detect Android Auto takeover. */
    public static void observeCarSession(Object session, Object appType, int displayType) {
        if (session == null) return;
        boolean projectedMain = displayType == 0
                && appType instanceof Enum<?>
                && "WAZE_MOBILE".equals(((Enum<?>) appType).name());
        try {
            Object lifecycle = session.getClass().getMethod("getLifecycle").invoke(session);
            ClassLoader loader = session.getClass().getClassLoader();
            Class<?> eventObserver = Class.forName("androidx.lifecycle.LifecycleEventObserver", false, loader);
            Class<?> lifecycleObserver = Class.forName("androidx.lifecycle.LifecycleObserver", false, loader);
            Object proxy = Proxy.newProxyInstance(
                    loader,
                    new Class<?>[]{eventObserver},
                    (self, method, args) -> {
                        switch (method.getName()) {
                            case "onStateChanged":
                                onCarLifecycleEvent(session, String.valueOf(args[1]), projectedMain);
                                return null;
                            case "hashCode":
                                return System.identityHashCode(self);
                            case "equals":
                                return self == args[0];
                            case "toString":
                                return "WazeModCarOwnership";
                            default:
                                throw new UnsupportedOperationException(method.getName());
                        }
                    });
            lifecycle.getClass().getMethod("addObserver", lifecycleObserver).invoke(lifecycle, proxy);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            synchronized (BackgroundSession.class) {
                unsafeCarLifecycle = true;
                adoptLocked();
            }
            Log.w(TAG, "Cannot observe Waze car session lifecycle", failure);
        }
    }

    private static void onCarLifecycleEvent(Object session, String event, boolean projectedMain) {
        synchronized (BackgroundSession.class) {
            if (projectedMain) {
                switch (event) {
                    case "ON_CREATE":
                    case "ON_START":
                    case "ON_RESUME":
                        projectedMainSession = session;
                        cancelProjectionCloseLocked();
                        break;
                    case "ON_DESTROY":
                        // Surface loss and ON_STOP can occur while the car is still connected.
                        if (projectedMainSession == session) {
                            projectedMainSession = null;
                            projectedDisconnectedAt = SystemClock.elapsedRealtime();
                            MAIN.postDelayed(CLOSE_AFTER_PROJECTION, PROJECTED_CLOSE_DELAY_MS);
                        }
                        break;
                    default:
                        break;
                }
            }
            if ("ON_START".equals(event) || "ON_RESUME".equals(event)) {
                carSessions.add(session);
                Gateway.clearBackgroundSessionShutdown();
                adoptLocked();
            } else if ("ON_STOP".equals(event) || "ON_DESTROY".equals(event)) {
                carSessions.remove(session);
            }
        }
        BackgroundAudioGate.sync(appContext);
    }

    static synchronized boolean projectedSessionEndedWithin(long windowMs) {
        return projectedDisconnectedAt >= 0
                && SystemClock.elapsedRealtime() - projectedDisconnectedAt <= windowMs;
    }

    private static synchronized void closeAfterProjection() {
        if (projectedMainSession != null || projectedDisconnectedAt < 0) return;
        if (ownerToken != 0 || Gateway.isExplicitShutdownRequested()
                || BackgroundLifecycleProvider.hasForegroundUserActivity()) {
            // Do not let a later onStop spend the old 60 s disconnect window.
            // Waze may keep guiding after that callback, with Mod voice otherwise latched off.
            cancelProjectionCloseLocked();
            return;
        }
        if (!Gateway.pref("aa_close_on_disconnect", true)) return;
        try {
            if (!WazeHeadlessStartup.isEngineRunning()) return;
            Log.i(TAG, "Closing Waze after the Android Auto session ended");
            Gateway.requestExplicitShutdown();
            WazeHeadlessStartup.invokeNativeShutdown();
        } catch (RuntimeException failure) {
            Log.w(TAG, "Android Auto disconnect shutdown failed", failure);
        }
    }

    private static void scheduleExpireLocked() {
        MAIN.removeCallbacks(EXPIRE);
        long delay = remainingLeaseMs();
        if (activeClientUid != -1 && !pendingShutdown) {
            MAIN.postDelayed(EXPIRE, Math.max(0L, delay));
        }
    }

    private static void adoptLocked() {
        if (activeClientUid != -1) clearLease();
        else invalidateHeadlessAudioLocked();
        ownerToken = 0;
        engineStarting = false;
        lastEngineState = "stopped";
        shutdownAction = null;
        pendingShutdown = false;
        MAIN.removeCallbacks(EXPIRE);
    }

    static boolean hasLocationPermission(Context context) {
        if (context == null) return false;
        return context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }
}
