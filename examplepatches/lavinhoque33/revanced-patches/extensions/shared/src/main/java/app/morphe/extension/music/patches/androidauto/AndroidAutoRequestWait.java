/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6138
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */
package app.morphe.extension.music.patches.androidauto;

import static app.morphe.extension.music.patches.androidauto.AndroidAutoPatch.mainHandler;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import androidx.annotation.Nullable;

import java.util.HashSet;
import java.util.Set;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/** Android scheduling and connectivity for pending Auto requests. */
final class AndroidAutoRequestWait implements AndroidAutoDeadline.NetworkWatch {
    private static final AndroidAutoRequestWait NETWORK = new AndroidAutoRequestWait();
    static final AndroidAutoDeadline.Timer TIMER = new AndroidAutoDeadline.Timer() {
        @Override public void post(Runnable task, long delayMs) { mainHandler.postDelayed(task, delayMs); }
        @Override public void remove(Runnable task) { mainHandler.removeCallbacks(task); }
    };

    private final Set<AndroidAutoDeadline> waiting = new HashSet<>();
    private boolean watching;

    private AndroidAutoRequestWait() {}

    static AndroidAutoDeadline create(boolean needsNetwork, Runnable expire) {
        return new AndroidAutoDeadline(TIMER, needsNetwork ? NETWORK : null, expire);
    }

    /** Unknown connectivity is treated as online, as for the network deadline. */
    static boolean offline() {
        Context context = Utils.getContext();
        if (context == null) return false;

        ConnectivityManager manager = context.getSystemService(ConnectivityManager.class);
        return manager != null && !hasInternet(manager, null);
    }

    @Override
    @SuppressLint("MissingPermission")
    public synchronized boolean watch(AndroidAutoDeadline deadline) {
        waiting.add(deadline);
        try {
            Context context = Utils.getContext();
            if (context == null) return true;
            ConnectivityManager manager = context.getSystemService(ConnectivityManager.class);
            if (!watching) {
                manager.registerDefaultNetworkCallback(new ConnectivityManager.NetworkCallback() {
                    @Override public void onLost(Network network) {
                        checkLoss(manager, network);
                    }

                    @Override public void onCapabilitiesChanged(Network network, NetworkCapabilities capabilities) {
                        if (!hasInternet(capabilities)) checkLoss(manager, null);
                    }
                }, mainHandler);
                watching = true;
            }
            // Register first so a loss between the initial check and subscription cannot be missed.
            return hasInternet(manager, null);
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Could not watch Android Auto network state", ex);
            return true;
        }
    }

    @Override public synchronized void unwatch(AndroidAutoDeadline deadline) {
        waiting.remove(deadline);
    }

    private void checkLoss(ConnectivityManager manager, @Nullable Network lost) {
        AndroidAutoDeadline[] requests;
        synchronized (this) {
            if (waiting.isEmpty() || hasInternet(manager, lost)) return;
            requests = waiting.toArray(new AndroidAutoDeadline[0]);
        }
        // Do not hold the watcher lock while entering individual deadline locks.
        for (AndroidAutoDeadline request : requests) request.networkLost();
    }

    @SuppressLint("MissingPermission")
    private static boolean hasInternet(ConnectivityManager manager, @Nullable Network lost) {
        try {
            Network active = manager.getActiveNetwork();
            // An old default can be reported briefly after onLost. A different live default is a handover.
            return active != null && !active.equals(lost) && hasInternet(manager.getNetworkCapabilities(active));
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Could not read Android Auto network state", ex);
            return true;
        }
    }

    private static boolean hasInternet(@Nullable NetworkCapabilities capabilities) {
        // Android's validation probe can be blocked even when Music is reachable.
        return capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
