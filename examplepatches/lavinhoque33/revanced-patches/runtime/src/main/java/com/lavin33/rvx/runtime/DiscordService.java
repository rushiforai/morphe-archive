/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package com.lavin33.rvx.runtime;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.ServiceInfo;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PatternMatcher;
import android.os.RemoteException;

import app.morphe.extension.shared.runtime.DiscordProtocol;
import app.morphe.extension.shared.runtime.RuntimeProtocol;

/** Binds only Discord's Social SDK service, on behalf of the genuine mounted Music app. */
public final class DiscordService extends Service {
    private final Handler main = new Handler(Looper.getMainLooper());
    // All state below is confined to the main thread.
    private Client client;
    private boolean destroyed;

    private final BroadcastReceiver packages = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Client current = client;
            if (current != null) current.packageChanged(Intent.ACTION_PACKAGE_REMOVED.equals(intent.getAction()));
        }
    };

    private final DiscordProtocol.Endpoint endpoint = new DiscordProtocol.Endpoint() {
        @Override
        protected boolean authenticMusic() {
            return RuntimeProtocol.caller(DiscordService.this, RuntimeProtocol.MUSIC);
        }

        @Override
        protected void request(IBinder callback, int lease) {
            main.post(() -> handleRequest(callback, lease));
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        return endpoint;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        clearClient();
        return false;
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        clearClient();
        super.onDestroy();
    }

    private void handleRequest(IBinder peer, int lease) {
        if (destroyed) return;
        if (lease == 0) {
            if (client == null) {
                Client next = new Client(peer);
                try {
                    peer.linkToDeath(next, 0);
                } catch (RemoteException dead) {
                    return;
                }
                client = next;
                watchPackages();
            }
            if (client.peer == peer) client.publishAvailability();
        } else if (client != null && client.peer == peer) {
            if (lease > 0) client.bind(lease);
            else if (client.binding != null && client.binding.lease == -lease) client.release();
        }
    }

    private void watchPackages() {
        IntentFilter filter = new IntentFilter(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addAction(Intent.ACTION_PACKAGE_REPLACED);
        filter.addAction(Intent.ACTION_PACKAGE_CHANGED);
        filter.addDataScheme("package");
        filter.addDataSchemeSpecificPart(DiscordProtocol.DISCORD_PACKAGE, PatternMatcher.PATTERN_LITERAL);
        // Only protected system broadcasts match this filter.
        registerReceiver(packages, filter);
    }

    private void clearClient() {
        Client previous = client;
        if (previous == null) return;
        client = null;
        previous.peer.unlinkToDeath(previous, 0);
        previous.release();
        unregisterReceiver(packages);
    }

    private final class Client implements IBinder.DeathRecipient {
        final IBinder peer;
        Binding binding;

        Client(IBinder peer) {
            this.peer = peer;
        }

        @Override
        public void binderDied() {
            main.post(() -> {
                if (client == this) clearClient();
            });
        }

        void packageChanged(boolean removed) {
            Binding previous = binding;
            release();
            publishAvailability(!removed && DiscordProtocol.resolve(DiscordService.this) != null);
            if (previous != null && client == this) result(previous.lease, -1, null);
        }

        void publishAvailability() {
            publishAvailability(DiscordProtocol.resolve(DiscordService.this) != null);
        }

        private void publishAvailability(boolean available) {
            try {
                DiscordProtocol.availability(peer, available);
            } catch (RemoteException dead) {
                clearClient();
            }
        }

        void bind(int lease) {
            release();
            ServiceInfo service = DiscordProtocol.resolve(DiscordService.this);
            if (service == null) {
                result(lease, -1, null);
                return;
            }

            binding = new Binding(this, lease, service);
            binding.start(service);
        }

        void release() {
            Binding previous = binding;
            binding = null;
            if (previous != null) unbindService(previous);
        }

        void result(int lease, int uid, IBinder service) {
            try {
                DiscordProtocol.result(peer, lease, uid, service);
            } catch (RemoteException dead) {
                clearClient();
            }
        }
    }

    private final class Binding implements ServiceConnection {
        private final Client owner;
        private final int lease;
        private final int uid;
        private final ComponentName component;

        Binding(Client owner, int lease, ServiceInfo service) {
            this.owner = owner;
            this.lease = lease;
            uid = service.applicationInfo.uid;
            component = new ComponentName(service.packageName, service.name);
        }

        void start(ServiceInfo service) {
            try {
                if (bindService(DiscordProtocol.bindIntent(service), this, BIND_AUTO_CREATE)) return;
            } catch (SecurityException denied) {
                // The service may have changed between resolving it and binding.
            }
            lost();
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (owner.binding != this) return;
            if (!component.equals(name)) {
                lost();
                return;
            }
            owner.result(lease, uid, service);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            lost();
        }

        @Override
        public void onBindingDied(ComponentName name) {
            lost();
        }

        @Override
        public void onNullBinding(ComponentName name) {
            lost();
        }

        private void lost() {
            if (owner.binding != this) return;
            owner.release();
            owner.result(lease, -1, null);
        }
    }
}
