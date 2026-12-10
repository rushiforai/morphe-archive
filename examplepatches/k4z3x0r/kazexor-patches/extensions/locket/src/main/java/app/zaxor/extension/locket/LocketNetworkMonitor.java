/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketNetworkMonitor.java
// Java / Android API 26+ / Live metered / cellular network state monitor & JS CommandChannel publisher

package app.zaxor.extension.locket;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tracks active network metered / cellular state via {@link ConnectivityManager} (API 26+) and
 * publishes live changes over {@link LocketJsChannel} ({@code event.type = "cellular"}) for
 * {@link LocketPatchFeature#VIDEO_PLAYBACK_CONTROL}.
 */
@SuppressWarnings("unused")
public final class LocketNetworkMonitor {

    private static final AtomicBoolean REGISTERED = new AtomicBoolean(false);

    private static volatile Context appContext;
    private static volatile ConnectivityManager connectivityManager;
    private static volatile ConnectivityManager.NetworkCallback registeredCallback;
    private static volatile boolean metered;

    private LocketNetworkMonitor() {
    }

    /**
     * Idempotently registers a process-wide default {@link ConnectivityManager.NetworkCallback},
     * refreshes cached metered state, and pushes updates to JS.
     */
    public static void init(Context context) {
        if (context == null) {
            return;
        }
        try {
            Context app = context.getApplicationContext();
            Context effective = app != null ? app : context;
            appContext = effective;

            Object rawService = effective.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (!(rawService instanceof ConnectivityManager)) {
                return;
            }
            final ConnectivityManager cm = (ConnectivityManager) rawService;
            connectivityManager = cm;

            boolean current = queryMeteredSafe(cm, null);
            boolean previous = metered;
            metered = current;

            if (REGISTERED.compareAndSet(false, true)) {
                ConnectivityManager.NetworkCallback callback = new ConnectivityManager.NetworkCallback() {
                    @Override
                    public void onAvailable(Network network) {
                        onNetworkStateUpdated(cm, null);
                    }

                    @Override
                    public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
                        onNetworkStateUpdated(cm, networkCapabilities);
                    }

                    @Override
                    public void onLost(Network network) {
                        onNetworkStateUpdated(cm, null);
                    }
                };
                try {
                    cm.registerDefaultNetworkCallback(callback);
                    registeredCallback = callback;
                    LocketPatchesLogger.debug("NetworkMonitor",
                            "Registered default NetworkCallback (initial metered=" + current + ")");
                } catch (Throwable regErr) {
                    REGISTERED.set(false);
                    registeredCallback = null;
                    LocketPatchesLogger.warn("NetworkMonitor",
                            "registerDefaultNetworkCallback skipped: " + regErr.getMessage());
                }
                pushCurrentStateToJs();
            } else if (current != previous) {
                pushCurrentStateToJs();
            }
        } catch (Throwable t) {
            LocketPatchesLogger.warn("NetworkMonitor", "init failed safely: " + t.getMessage());
        }
    }

    /** Reverse path: unregisters the active {@link ConnectivityManager.NetworkCallback} if present. */
    static void shutdown() {
        ConnectivityManager cm = connectivityManager;
        ConnectivityManager.NetworkCallback cb = registeredCallback;
        registeredCallback = null;
        REGISTERED.set(false);
        if (cm != null && cb != null) {
            try {
                cm.unregisterNetworkCallback(cb);
            } catch (Throwable ignored) {
                // Already unregistered or unavailable.
            }
        }
    }

    /** Returns the current or cached metered network state ({@code false} fallback when unavailable). */
    public static boolean isActiveNetworkMetered() {
        try {
            ConnectivityManager cm = connectivityManager;
            if (cm == null) {
                Context ctx = appContext != null ? appContext : LocketJsChannel.resolveAppContext();
                if (ctx != null) {
                    Object rawService = ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
                    if (rawService instanceof ConnectivityManager) {
                        cm = (ConnectivityManager) rawService;
                        connectivityManager = cm;
                    }
                }
            }
            if (cm != null) {
                boolean current = queryMeteredSafe(cm, null);
                metered = current;
                return current;
            }
        } catch (Throwable ignored) {
            // Fall back to last known volatile state (false on cold uninitialized JVM).
        }
        return metered;
    }

    /** Publishes {@code { type: "cellular", key: "", value: 1.0 | 0.0 }} over {@link LocketJsChannel}. */
    public static void pushCurrentStateToJs() {
        boolean currentMetered = isActiveNetworkMetered();
        boolean sent = LocketJsChannel.emit("cellular", "", currentMetered ? 1.0d : 0.0d);
        if (sent) {
            LocketPatchesLogger.debug("NetworkMonitor", "Pushed cellular=" + currentMetered);
        }
    }

    private static void onNetworkStateUpdated(ConnectivityManager cm, NetworkCapabilities capsHint) {
        try {
            boolean updated = queryMeteredSafe(cm, capsHint);
            boolean prev = metered;
            metered = updated;
            if (updated != prev) {
                LocketPatchesLogger.debug("NetworkMonitor",
                        "Metered network state changed: " + prev + " -> " + updated);
                LocketJsChannel.emit("cellular", "", updated ? 1.0d : 0.0d);
            }
        } catch (Throwable ignored) {
            // Never propagate callback exceptions into ConnectivityThread.
        }
    }

    private static boolean queryMeteredSafe(ConnectivityManager cm, NetworkCapabilities capsHint) {
        if (cm == null) {
            return metered;
        }
        try {
            if (cm.isActiveNetworkMetered()) {
                return true;
            }
            NetworkCapabilities caps = capsHint;
            if (caps == null) {
                Network active = cm.getActiveNetwork();
                if (active != null) {
                    caps = cm.getNetworkCapabilities(active);
                }
            }
            if (caps != null) {
                if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)) {
                    return true;
                }
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                        && !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                        && !caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
                    return true;
                }
            }
            return false;
        } catch (Throwable ignored) {
            return metered;
        }
    }
}
