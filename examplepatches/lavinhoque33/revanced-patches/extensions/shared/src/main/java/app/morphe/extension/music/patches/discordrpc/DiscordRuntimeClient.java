/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.discordrpc;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.os.RemoteException;

import app.morphe.extension.shared.runtime.DiscordProtocol;
import app.morphe.extension.shared.runtime.RuntimeClient;
import app.morphe.extension.shared.runtime.RuntimeProtocol;
import app.morphe.extension.shared.utils.Utils;

/** Discovery uses only the companion. Actual Discord RPC and its callbacks remain peer-to-peer. */
final class DiscordRuntimeClient implements ServiceConnection {
    private static volatile boolean available;
    // All other state belongs to the main thread.
    private static DiscordRuntimeClient instance;
    private final Context context;
    private final int runtimeUid;
    private IBinder endpoint;
    private DiscordProtocol.Listener listener;
    private Request active;
    private int sequence;

    private DiscordRuntimeClient(Context context, int runtimeUid) {
        this.context = context;
        this.runtimeUid = runtimeUid;
    }

    static boolean isAvailable() {
        return available;
    }

    static void watch(Context context) {
        if (instance != null || !RuntimeClient.isMounted(context) || !RuntimeClient.status().discord) return;
        try {
            if (!RuntimeProtocol.trusted(context, RuntimeProtocol.PACKAGE)) return;
            int uid = context.getPackageManager().getApplicationInfo(RuntimeProtocol.PACKAGE, 0).uid;
            DiscordRuntimeClient next = new DiscordRuntimeClient(context.getApplicationContext(), uid);
            instance = next;
            next.bind();
        } catch (PackageManager.NameNotFoundException removed) {
            // The runtime was removed since the handshake.
        }
    }

    private void bind() {
        try {
            if (context.bindService(new Intent().setComponent(DiscordProtocol.BRIDGE), this, Context.BIND_AUTO_CREATE)) {
                return;
            }
        } catch (SecurityException denied) {
            // The runtime service is no longer available to Music.
        }
        stopWatching();
    }

    private void stopWatching() {
        if (instance != this) return;
        instance = null;
        context.unbindService(this);
        disconnected();
    }

    private void disconnected() {
        endpoint = null;
        listener = null;
        setAvailable(false);
        Request previous = active;
        active = null;
        if (previous != null) previous.result.accept(-1, null);
    }

    private static void setAvailable(boolean value) {
        if (available == value) return;
        available = value;
        DiscordRpcPatch.onDiscordAvailabilityChanged();
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        if (instance != this) return;
        if (!DiscordProtocol.BRIDGE.equals(name) || !RuntimeProtocol.trusted(context, RuntimeProtocol.PACKAGE)) {
            stopWatching();
            return;
        }

        endpoint = service;
        listener = new DiscordProtocol.Listener(runtimeUid) {
            @Override
            protected void availability(boolean value) {
                Utils.runOnMainThread(() -> {
                    if (listener == this) setAvailable(value);
                });
            }

            @Override
            protected void result(int lease, int uid, IBinder rpc) {
                Utils.runOnMainThread(() -> {
                    Request current = active;
                    if (listener != this || current == null || current.lease != lease) return;
                    if (rpc == null) active = null;
                    current.result.accept(uid, rpc);
                });
            }
        };
        try {
            DiscordProtocol.watch(service, listener);
        } catch (RemoteException dead) {
            disconnected();
        }
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        if (instance == this) disconnected();
    }

    @Override
    public void onBindingDied(ComponentName name) {
        if (instance != this) return;
        stopWatching();
        watch(context);
    }

    @Override
    public void onNullBinding(ComponentName name) {
        stopWatching();
    }

    interface Result {
        void accept(int uid, IBinder rpc);
    }

    static final class Request {
        private final Result result;
        private int lease;

        Request(Result result) {
            this.result = result;
            Utils.runOnMainThread(() -> {
                DiscordRuntimeClient current = instance;
                if (current == null || !available) {
                    result.accept(-1, null);
                } else {
                    current.acquire(this);
                }
            });
        }

        void release() {
            Utils.runOnMainThread(() -> {
                DiscordRuntimeClient current = instance;
                if (current != null && current.active == this) current.release(this);
            });
        }
    }

    private void acquire(Request request) {
        request.lease = sequence = sequence == Integer.MAX_VALUE ? 1 : sequence + 1;
        active = request;
        try {
            DiscordProtocol.bind(endpoint, listener, request.lease);
        } catch (RemoteException dead) {
            disconnected();
        }
    }

    private void release(Request request) {
        active = null;
        try {
            DiscordProtocol.release(endpoint, listener, request.lease);
        } catch (RemoteException dead) {
            disconnected();
        }
    }
}
