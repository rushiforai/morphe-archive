/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketResultActivity.java
// Java / Android API 26+ / Transparent proxy Activity for SAF document pick/save & API 26-28 credential confirm

package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lightweight, non-exported translucent proxy {@link Activity} registered in {@code AndroidManifest.xml}
 * by {@code locketSettingsMenuPatch}. Handles {@code startActivityForResult} flows (SAF
 * {@code ACTION_OPEN_DOCUMENT} / {@code ACTION_CREATE_DOCUMENT} for settings backup/restore and
 * {@code KeyguardManager.createConfirmDeviceCredentialIntent} for App Lock on API 26–28) without
 * modifying {@code MainActivity.onActivityResult}.
 */
@SuppressWarnings("unused")
public final class LocketResultActivity extends Activity {

    public interface Callback {
        void onResult(int resultCode, Intent data);
    }

    private static final String EXTRA_REQUEST_ID = "lp_proxy_req_id";
    private static final String EXTRA_TARGET_INTENT = "lp_proxy_target_intent";
    private static final int SYSTEM_REQUEST_CODE = 0x4C50; // "LP"

    private static final Object LOCK = new Object();
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private static final Map<Integer, Callback> CALLBACKS = new HashMap<>();

    private static final long PROXY_RETURN_GRACE_MS = 1500L;
    private static final long MAX_IN_FLIGHT_GRACE_MS = 90_000L;

    private static volatile int inFlightCount;
    private static volatile long lastLaunchedRealtimeMs;
    private static volatile long lastCompletedRealtimeMs;

    private int requestId = -1;
    private boolean delivered;

    /** Returns {@code true} while a proxy request is launching or active so App Lock avoids self-relocking. */
    public static boolean isInFlight() {
        if (inFlightCount <= 0) {
            return false;
        }
        long startedAt = lastLaunchedRealtimeMs;
        if (startedAt <= 0L) {
            return true;
        }
        try {
            long elapsed = SystemClock.elapsedRealtime() - startedAt;
            return elapsed >= 0L && elapsed < MAX_IN_FLIGHT_GRACE_MS;
        } catch (RuntimeException ignored) {
            return true;
        }
    }

    /**
     * Returns {@code true} while a proxy request is active (bounded by {@value #MAX_IN_FLIGHT_GRACE_MS} ms
     * so a killed picker can never indefinitely suppress App Lock re-lock) or within
     * {@value #PROXY_RETURN_GRACE_MS} ms of completion.
     */
    public static boolean isInFlightOrRecentlyCompleted() {
        if (isInFlight()) {
            return true;
        }
        long doneAt = lastCompletedRealtimeMs;
        if (doneAt <= 0L) {
            return false;
        }
        long elapsed = SystemClock.elapsedRealtime() - doneAt;
        return elapsed >= 0L && elapsed < PROXY_RETURN_GRACE_MS;
    }

    /** Launches [targetIntent] through {@link LocketResultActivity} and invokes [callback] once on completion. */
    public static void launch(Activity host, Intent targetIntent, Callback callback) {
        if (host == null || host.isFinishing() || host.isDestroyed() || targetIntent == null) {
            if (callback != null) {
                callback.onResult(RESULT_CANCELED, null);
            }
            return;
        }
        int id = NEXT_ID.getAndIncrement();
        synchronized (LOCK) {
            if (callback != null) {
                CALLBACKS.put(Integer.valueOf(id), callback);
            }
            inFlightCount++;
            try {
                lastLaunchedRealtimeMs = SystemClock.elapsedRealtime();
            } catch (RuntimeException ignored) {
                // Pure JVM unit tests without Android SystemClock.
            }
        }
        Intent proxy = new Intent(host, LocketResultActivity.class);
        proxy.putExtra(EXTRA_REQUEST_ID, id);
        proxy.putExtra(EXTRA_TARGET_INTENT, targetIntent);
        try {
            host.startActivity(proxy);
            host.overridePendingTransition(0, 0);
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("ResultProxy", "Failed to launch LocketResultActivity: " + ex.getMessage());
            Callback failed = takeCallback(id);
            decrementInFlight();
            if (failed != null) {
                failed.onResult(RESULT_CANCELED, null);
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);

        Intent launchIntent = getIntent();
        if (launchIntent == null) {
            finishSilent();
            return;
        }
        requestId = launchIntent.getIntExtra(EXTRA_REQUEST_ID, -1);
        Intent target = launchIntent.getParcelableExtra(EXTRA_TARGET_INTENT);
        if (requestId < 0 || target == null || !hasCallback(requestId)) {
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
        if (isFinishing() && !delivered) {
            deliverOnce(RESULT_CANCELED, null);
        }
    }

    private void deliverOnce(int resultCode, Intent data) {
        if (delivered) {
            return;
        }
        delivered = true;
        Callback cb = takeCallback(requestId);
        decrementInFlight();
        if (cb != null) {
            try {
                cb.onResult(resultCode, data);
            } catch (RuntimeException ex) {
                LocketPatchesLogger.error("ResultProxy", "Callback threw exception", ex);
            }
        }
    }

    private void finishSilent() {
        finish();
        overridePendingTransition(0, 0);
    }

    private static boolean hasCallback(int id) {
        if (id < 0) {
            return false;
        }
        synchronized (LOCK) {
            return CALLBACKS.containsKey(Integer.valueOf(id));
        }
    }

    private static Callback takeCallback(int id) {
        if (id < 0) {
            return null;
        }
        synchronized (LOCK) {
            return CALLBACKS.remove(Integer.valueOf(id));
        }
    }

    private static void decrementInFlight() {
        synchronized (LOCK) {
            if (inFlightCount > 0) {
                inFlightCount--;
            }
            try {
                lastCompletedRealtimeMs = SystemClock.elapsedRealtime();
            } catch (RuntimeException ignored) {
                // Pure JVM unit tests without Android SystemClock.
            }
        }
    }
}
