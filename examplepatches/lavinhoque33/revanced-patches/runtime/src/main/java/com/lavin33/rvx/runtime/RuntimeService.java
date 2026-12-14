/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-13
 * Modified by lavin33, 2026-12-04
 */

package com.lavin33.rvx.runtime;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import app.morphe.extension.shared.runtime.RuntimeProtocol;

public final class RuntimeService extends Service {
    static final String TAG = "RVXRuntime";
    static final int CAPABILITIES = RuntimeProtocol.appCapabilities(RuntimeProtocol.YOUTUBE)
            | RuntimeProtocol.appCapabilities(RuntimeProtocol.MUSIC);

    private static volatile RuntimeService activeService;

    private ClientChannel youtube;
    private ClientChannel music;

    private final RuntimeProtocol.Endpoint endpoint = new RuntimeProtocol.Endpoint() {
        @Override
        protected int capabilities() {
            return CAPABILITIES;
        }

        @Override
        protected boolean register(String pkg, IBinder callback, int capabilities) {
            if (!RuntimeProtocol.caller(RuntimeService.this, pkg)) {
                Log.w(TAG, "Registration rejected: unauthorized caller");
                return false;
            }

            ClientChannel channel = RuntimeProtocol.YOUTUBE.equals(pkg) ? youtube : music;
            long identity = Binder.clearCallingIdentity();
            try {
                return channel.register(callback, capabilities);
            } finally {
                Binder.restoreCallingIdentity(identity);
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        youtube = new ClientChannel(RuntimeProtocol.YOUTUBE);
        music = new ClientChannel(RuntimeProtocol.MUSIC);
        activeService = this;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return endpoint;
    }

    @Override
    public void onDestroy() {
        activeService = null;
        youtube.close();
        music.close();
        super.onDestroy();
    }

    static IBinder localBroker(String pkg) throws RemoteException {
        RuntimeService service = activeService;
        if (service == null) return null;
        ClientChannel channel;
        if (RuntimeProtocol.YOUTUBE.equals(pkg)) channel = service.youtube;
        else if (RuntimeProtocol.MUSIC.equals(pkg)) channel = service.music;
        else return null;
        ClientChannel.Client client = channel.current;
        if (client == null || (client.capabilities & RuntimeProtocol.LOCAL_PROVIDER) == 0) return null;
        return RuntimeProtocol.localBroker(client.callback);
    }

    static void deliverPendingVideoDelay() {
        RuntimeService service = activeService;
        if (service != null) {
            ClientChannel channel = service.youtube;
            channel.post(channel::deliverDelay);
        }
    }

    /** Owns one app's registration and serializes its outbound calls without blocking the other app. */
    private final class ClientChannel {
        private final String pkg;
        private final HandlerThread thread;
        private final Handler worker;
        private boolean closed;
        private volatile Client current;

        private ClientChannel(String pkg) {
            this.pkg = pkg;
            thread = new HandlerThread("RVXRuntime-" + pkg);
            thread.start();
            worker = new Handler(thread.getLooper());
        }

        private synchronized boolean post(Runnable task) {
            return !closed && worker.post(task);
        }

        private boolean register(IBinder callback, int capabilities) {
            Client client = new Client(callback, capabilities);
            try {
                // Verify the callback before acknowledging registration or displacing an existing client.
                if (!RuntimeProtocol.ping(callback)) {
                    Log.w(TAG, "Ping rejected: " + pkg);
                    return false;
                }

                callback.linkToDeath(client, 0);
            } catch (RemoteException | RuntimeException e) {
                Log.i(TAG, "Callback unavailable during registration: " + pkg);
                return false;
            }

            if (post(() -> activate(client))) return true;

            callback.unlinkToDeath(client, 0);
            return false;
        }

        private void activate(Client client) {
            if (!client.callback.isBinderAlive()) return;

            disconnect();
            current = client;
            Log.i(TAG, "Registered callback: " + pkg);
            Log.i(TAG, "Ping acknowledged: " + pkg);
            if (RuntimeProtocol.YOUTUBE.equals(pkg) && (client.capabilities & RuntimeProtocol.GHOST) == 0) {
                GhostService.disable(RuntimeService.this);
            }
            if ((client.capabilities & RuntimeProtocol.VIDEO_DELAY) != 0) deliverDelay();
        }

        private void deliverDelay() {
            if (current == null || (current.capabilities & RuntimeProtocol.VIDEO_DELAY) == 0) return;

            PendingVideoDelay store = PendingVideoDelay.get(RuntimeService.this);
            PendingVideoDelay.Request request = store.latest();
            if (request == null) return;

            try {
                if (!RuntimeProtocol.delay(current.callback, request.millis)) {
                    Log.w(TAG, "Video delay not acknowledged; still pending");
                    return;
                }
            } catch (RemoteException e) {
                onCallbackGone();
                return;
            }

            Log.i(TAG, "Video delay acknowledged: " + request.millis + " ms");
            store.acknowledge(request);
        }

        private void onCallbackGone() {
            Log.i(TAG, "Callback disconnected: " + pkg);
            disconnect();
        }

        private void disconnect() {
            if (current != null) {
                current.callback.unlinkToDeath(current, 0);
                current = null;
            }
        }

        private synchronized void close() {
            closed = true;
            worker.post(this::disconnect);
            thread.quitSafely();
        }

        private final class Client implements IBinder.DeathRecipient {
            private final IBinder callback;
            private final int capabilities;

            private Client(IBinder callback, int capabilities) {
                this.callback = callback;
                this.capabilities = capabilities;
            }

            @Override
            public void binderDied() {
                post(() -> {
                    if (current == this) onCallbackGone();
                });
            }
        }
    }
}
