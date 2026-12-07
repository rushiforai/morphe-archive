// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketResultActivity.java
// Java / Android API 26+ / Transparent proxy Activity for SAF document pick/save & API 26-29 credential confirm

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lightweight, non-exported translucent proxy {@link Activity} registered in {@code AndroidManifest.xml}
 * by {@code locketSettingsMenuPatch}. Handles {@code startActivityForResult} flows (SAF
 * {@code ACTION_OPEN_DOCUMENT} / {@code ACTION_CREATE_DOCUMENT} for settings backup/restore and
 * {@code KeyguardManager.createConfirmDeviceCredentialIntent} for App Lock on API 26–29) without
 * modifying {@code MainActivity.onActivityResult}.
 *
 * <p>Tracks Keyguard device-credential confirmations separately from general SAF pickers so
 * {@link LocketAppLock} still shields Recents snapshots and enforces background lock timeouts
 * while external document/photo pickers are open.
 */
@SuppressWarnings("unused")
public final class LocketResultActivity extends Activity {

    public interface Callback {
        void onResult(int resultCode, Intent data);
    }

    private static final class PendingRequest {
        final Callback callback;
        final boolean keyguardAuth;
        final long createdAtElapsedMs;
        boolean attached;

        PendingRequest(Callback callback, boolean keyguardAuth, long createdAtElapsedMs) {
            this.callback = callback;
            this.keyguardAuth = keyguardAuth;
            this.createdAtElapsedMs = createdAtElapsedMs;
        }
    }

    private static final String EXTRA_REQUEST_ID = "lp_proxy_req_id";
    private static final String EXTRA_TARGET_INTENT = "lp_proxy_target_intent";
    private static final int SYSTEM_REQUEST_CODE = 0x4C50; // "LP"

    private static final Object LOCK = new Object();
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private static final Map<Integer, PendingRequest> REQUESTS = new HashMap<>();

    private static final long PROXY_RETURN_GRACE_MS = 1500L;
    static final long UNATTACHED_WATCHDOG_MS = 10_000L;

    private static volatile Handler mainHandler;
    private static volatile int inFlightCount;
    private static volatile long lastCompletedRealtimeMs;
    private static volatile int keyguardInFlightCount;
    private static volatile long lastKeyguardCompletedRealtimeMs;

    private int requestId = -1;
    private boolean delivered;

    /** Returns {@code true} while any proxy request (SAF or Keyguard) is launching or active. */
    public static boolean isInFlight() {
        sweepExpiredUnattachedRequests(safeElapsedRealtimeMs());
        return inFlightCount > 0;
    }

    /**
     * Returns {@code true} while any proxy request is active or within {@value #PROXY_RETURN_GRACE_MS} ms
     * of completion.
     */
    public static boolean isInFlightOrRecentlyCompleted() {
        sweepExpiredUnattachedRequests(safeElapsedRealtimeMs());
        if (inFlightCount > 0) {
            return true;
        }
        long doneAt = lastCompletedRealtimeMs;
        if (doneAt <= 0L) {
            return false;
        }
        long elapsed = safeElapsedRealtimeMs() - doneAt;
        return elapsed >= 0L && elapsed < PROXY_RETURN_GRACE_MS;
    }

    /**
     * Returns {@code true} only while an {@link LocketAppLock} Keyguard PIN/pattern/password
     * confirmation is active or within {@value #PROXY_RETURN_GRACE_MS} ms of completion, so general
     * SAF document/photo pickers never suppress Recents shielding or App Lock timeouts.
     */
    public static boolean isKeyguardAuthInFlightOrRecentlyCompleted() {
        sweepExpiredUnattachedRequests(safeElapsedRealtimeMs());
        if (keyguardInFlightCount > 0) {
            return true;
        }
        long doneAt = lastKeyguardCompletedRealtimeMs;
        if (doneAt <= 0L) {
            return false;
        }
        long elapsed = safeElapsedRealtimeMs() - doneAt;
        return elapsed >= 0L && elapsed < PROXY_RETURN_GRACE_MS;
    }

    /** Launches [targetIntent] through {@link LocketResultActivity} (general SAF/picker flow). */
    public static void launch(Activity host, Intent targetIntent, Callback callback) {
        launchInternal(host, targetIntent, callback, false);
    }

    /** Launches a Keyguard device-credential confirmation intent for {@link LocketAppLock}. */
    public static void launchKeyguardConfirm(Activity host, Intent targetIntent, Callback callback) {
        launchInternal(host, targetIntent, callback, true);
    }

    private static void launchInternal(
            Activity host,
            Intent targetIntent,
            Callback callback,
            boolean keyguardAuth
    ) {
        if (host == null || host.isFinishing() || host.isDestroyed() || targetIntent == null) {
            if (callback != null) {
                callback.onResult(RESULT_CANCELED, null);
            }
            return;
        }
        int id = NEXT_ID.getAndIncrement();
        long nowElapsed = safeElapsedRealtimeMs();
        synchronized (LOCK) {
            REQUESTS.put(Integer.valueOf(id), new PendingRequest(callback, keyguardAuth, nowElapsed));
            inFlightCount++;
            if (keyguardAuth) {
                keyguardInFlightCount++;
            }
        }
        scheduleUnattachedWatchdog(id);
        Intent proxy = new Intent(host, LocketResultActivity.class);
        proxy.putExtra(EXTRA_REQUEST_ID, id);
        proxy.putExtra(EXTRA_TARGET_INTENT, targetIntent);
        try {
            host.startActivity(proxy);
            host.overridePendingTransition(0, 0);
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("ResultProxy", "Failed to launch LocketResultActivity: " + ex.getMessage());
            PendingRequest failed = takeRequest(id);
            if (failed != null) {
                decrementInFlight(failed.keyguardAuth);
                if (failed.callback != null) {
                    failed.callback.onResult(RESULT_CANCELED, null);
                }
            }
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);

        Intent launchIntent = getIntent();
        if (launchIntent == null) {
            finishSilent();
            return;
        }
        requestId = launchIntent.getIntExtra(EXTRA_REQUEST_ID, -1);
        if (requestId >= 0) {
            synchronized (LOCK) {
                PendingRequest pending = REQUESTS.get(Integer.valueOf(requestId));
                if (pending != null) {
                    pending.attached = true;
                }
            }
        }
        Intent target = launchIntent.getParcelableExtra(EXTRA_TARGET_INTENT);
        if (requestId < 0 || target == null) {
            deliverOnce(RESULT_CANCELED, null);
            finishSilent();
            return;
        }

        if (savedInstanceState == null) {
            try {
                startActivityForResult(target, SYSTEM_REQUEST_CODE);
            } catch (RuntimeException ex) {
                LocketPatchesLogger.warn("ResultProxy", "Target activity launch failed: " + ex.getMessage());
                deliverOnce(RESULT_CANCELED, null);
                finishSilent();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SYSTEM_REQUEST_CODE) {
            deliverOnce(resultCode, data);
            finishSilent();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (!isChangingConfigurations() && !delivered) {
            deliverOnce(RESULT_CANCELED, null);
        }
    }

    private void deliverOnce(int resultCode, Intent data) {
        if (delivered) {
            return;
        }
        delivered = true;
        PendingRequest req = takeRequest(requestId);
        if (req == null) {
            return;
        }
        decrementInFlight(req.keyguardAuth);
        if (req.callback != null) {
            try {
                req.callback.onResult(resultCode, data);
            } catch (RuntimeException ex) {
                LocketPatchesLogger.error("ResultProxy", "Callback threw exception", ex);
            }
        }
    }

    private void finishSilent() {
        finish();
        overridePendingTransition(0, 0);
    }

    private static PendingRequest takeRequest(int id) {
        if (id < 0) {
            return null;
        }
        synchronized (LOCK) {
            return REQUESTS.remove(Integer.valueOf(id));
        }
    }

    private static void decrementInFlight(boolean keyguardAuth) {
        synchronized (LOCK) {
            if (inFlightCount > 0) {
                inFlightCount--;
            }
            if (keyguardAuth && keyguardInFlightCount > 0) {
                keyguardInFlightCount--;
            }
            long now = safeElapsedRealtimeMs();
            lastCompletedRealtimeMs = now;
            if (keyguardAuth) {
                lastKeyguardCompletedRealtimeMs = now;
            }
        }
    }

    /**
     * Sweeps any {@link PendingRequest} whose {@code onCreate} never ran within
     * {@value #UNATTACHED_WATCHDOG_MS} ms so {@code inFlightCount}/{@code keyguardInFlightCount}
     * can never stick above zero if Android drops or blocks {@code startActivity}.
     */
    static int sweepExpiredUnattachedRequests(long nowElapsedMs) {
        List<PendingRequest> expired = null;
        synchronized (LOCK) {
            if (REQUESTS.isEmpty()) {
                return 0;
            }
            Iterator<Map.Entry<Integer, PendingRequest>> it = REQUESTS.entrySet().iterator();
            while (it.hasNext()) {
                PendingRequest req = it.next().getValue();
                long age = nowElapsedMs - req.createdAtElapsedMs;
                if (!req.attached && (age < 0L || age >= UNATTACHED_WATCHDOG_MS)) {
                    it.remove();
                    if (inFlightCount > 0) {
                        inFlightCount--;
                    }
                    if (req.keyguardAuth && keyguardInFlightCount > 0) {
                        keyguardInFlightCount--;
                    }
                    if (expired == null) {
                        expired = new ArrayList<>();
                    }
                    expired.add(req);
                }
            }
        }
        if (expired == null || expired.isEmpty()) {
            return 0;
        }
        LocketPatchesLogger.warn("ResultProxy",
                "Swept " + expired.size() + " unattached proxy request(s) after watchdog timeout");
        for (PendingRequest req : expired) {
            if (req.callback != null) {
                try {
                    req.callback.onResult(RESULT_CANCELED, null);
                } catch (RuntimeException ex) {
                    LocketPatchesLogger.error("ResultProxy", "Watchdog cancel callback threw", ex);
                }
            }
        }
        return expired.size();
    }

    private static void scheduleUnattachedWatchdog(final int id) {
        try {
            Handler h = mainHandler;
            if (h == null) {
                Looper main = Looper.getMainLooper();
                if (main == null) {
                    return;
                }
                h = new Handler(main);
                mainHandler = h;
            }
            h.postDelayed(() -> {
                PendingRequest expired = null;
                synchronized (LOCK) {
                    PendingRequest req = REQUESTS.get(Integer.valueOf(id));
                    if (req != null && !req.attached) {
                        REQUESTS.remove(Integer.valueOf(id));
                        if (inFlightCount > 0) {
                            inFlightCount--;
                        }
                        if (req.keyguardAuth && keyguardInFlightCount > 0) {
                            keyguardInFlightCount--;
                        }
                        expired = req;
                    }
                }
                if (expired != null) {
                    LocketPatchesLogger.warn("ResultProxy",
                            "Unattached proxy request #" + id + " timed out after " + UNATTACHED_WATCHDOG_MS + "ms");
                    if (expired.callback != null) {
                        try {
                            expired.callback.onResult(RESULT_CANCELED, null);
                        } catch (RuntimeException ex) {
                            LocketPatchesLogger.error("ResultProxy", "Watchdog cancel callback threw", ex);
                        }
                    }
                }
            }, UNATTACHED_WATCHDOG_MS);
        } catch (RuntimeException ignored) {
            // Pure-JVM unit tests without Android Looper.
        }
    }

    private static long safeElapsedRealtimeMs() {
        try {
            return SystemClock.elapsedRealtime();
        } catch (RuntimeException ignored) {
            return System.currentTimeMillis();
        }
    }
}
