/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5671
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified for Nyandex (Copyright 2026 Nyandex contributors, GPL-3.0): adapted from Morphe's DiscordAppClient: runs on the
 * Nyandex Discord handler thread instead of an executor, logs with android.util.Log, takes the context and
 * the activity JSON from DiscordRpc/DiscordCore, and stays silent when the Discord app is not visible
 * (no <queries> entry, as on root-mount installs).
 * This is not the original Morphe code.
 */

package app.nyandex.extension.yandexmusic.discord;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.os.Handler;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import android.os.SystemClock;
import android.util.Log;

import java.util.UUID;

/**
 * Shows the status through the Discord app on this phone. This needs no login: the Discord app
 * shows it on the account it is logged in to. The frames are the SET_ACTIVITY command of the
 * Discord RPC (https://docs.discord.com/developers/topics/rpc).
 *
 * <p>All methods must be called on the handler thread; all events of the Discord app are handled
 * there too.
 */
final class DiscordAppClient {
    private static final String TAG = "NyandexDiscord";

    interface Listener {
        /** The connection is ready for activity updates. */
        void onAppReady();

        /** The Discord app refused to show the status (logged out, removed). */
        void onAppRefused();
    }

    static final String DISCORD_PACKAGE = "com.discord";

    private static final long RECONNECT_MIN_DELAY_MS = 1_000;
    private static final long RECONNECT_MAX_DELAY_MS = 60_000;
    private static final int RECONNECT_MAX_DOUBLINGS = 6;
    /** The Discord app may need to start first, which can take a while on slow phones. */
    private static final long READY_TIMEOUT_MS = 20_000;

    /** A "not found" is looked up again after this time, since the Discord app may be installed meanwhile. */
    private static final long NOT_FOUND_RECHECK_MS = 60_000;

    private static volatile ServiceInfo rpcService;
    private static volatile boolean rpcServiceLookedUp;
    private static volatile long rpcServiceLookedUpAt;

    private final Handler handler;
    private final Listener listener;

    /** Current binding, connected or still connecting. */
    private Binding binding;
    private boolean ready;
    /** The Discord app refused the connection: connecting again cannot succeed until {@link #disconnect()}. */
    private boolean refused;
    private int failedConnects;
    private Runnable reconnect;
    private Runnable readyTimeout;

    DiscordAppClient(Handler handler, Listener listener) {
        this.handler = handler;
        this.listener = listener;
    }

    /**
     * The RPC service of the Discord app. A found service is kept until binding fails; a missing
     * one is looked up again after a minute, and whenever the settings page asks. Null when the
     * Discord app is not installed, too old, or not visible to this app.
     */
    private static ServiceInfo rpcService(Context context) {
        if (rpcServiceLookedUp && rpcService == null
                && SystemClock.elapsedRealtime() - rpcServiceLookedUpAt > NOT_FOUND_RECHECK_MS) {
            rpcServiceLookedUp = false;
        }
        if (!rpcServiceLookedUp) {
            ServiceInfo service = null;
            try {
                ResolveInfo info = context.getPackageManager().resolveService(
                        new Intent(DiscordAppIpc.SERVICE_DESCRIPTOR).setPackage(DISCORD_PACKAGE), 0);
                if (info != null && info.serviceInfo != null && info.serviceInfo.exported) {
                    service = info.serviceInfo;
                }
            } catch (Throwable throwable) {
                // Not visible or not there: the login is used instead.
            }
            boolean changed = rpcServiceLookedUpAt == 0 || (service == null) != (rpcService == null);
            rpcService = service;
            rpcServiceLookedUp = true;
            rpcServiceLookedUpAt = SystemClock.elapsedRealtime();
            if (changed) Log.i(TAG, "Discord app RPC service " + (service != null ? "found" : "not available"));
        }
        return rpcService;
    }

    /** Look the Discord app up now; returns whether it can show the status. */
    static boolean lookUpAgain(Context context) {
        rpcServiceLookedUp = false;
        return context != null && rpcService(context) != null;
    }

    static boolean isDiscordAppInstalled(Context context) {
        return context != null && rpcService(context) != null;
    }

    /** Whether the Discord app can show the status, as far as known. */
    boolean isUsable() {
        return !refused && isDiscordAppInstalled(DiscordRpc.context());
    }

    boolean isReady() {
        return ready;
    }

    /** Connected, connecting or waiting to reconnect. */
    boolean isConnected() {
        return binding != null || reconnect != null;
    }

    /** Connect if not already connected, connecting or waiting to reconnect. */
    void connect() {
        if (!isUsable() || binding != null || reconnect != null) return;
        Context context = DiscordRpc.context();
        ServiceInfo service = context == null ? null : rpcService(context);
        if (service == null) return;
        Binding created = new Binding(context, service.applicationInfo.uid);
        binding = created;
        if (!created.bind(new ComponentName(service.packageName, service.name))) {
            // The Discord app may have been removed, so it is looked up again.
            rpcServiceLookedUp = false;
            if (!isDiscordAppInstalled(context)) {
                unbind();
                listener.onAppRefused();
                return;
            }
            onConnectionLost(created, "binding failed");
            return;
        }
        readyTimeout = () -> onConnectionLost(created, "not ready in time");
        handler.postDelayed(readyTimeout, READY_TIMEOUT_MS);
    }

    /** Let a refused Discord app be tried again (the settings or the login changed). */
    void allowRetry() {
        refused = false;
    }

    /** Remove the status and end the connection. */
    void disconnect() {
        cancelReconnect();
        failedConnects = 0;
        refused = false;
        Binding current = binding;
        if (current != null && ready && current.connection != null) {
            try {
                DiscordAppIpc.send(current.connection, frame(null));
            } catch (Throwable throwable) {
                Log.i(TAG, "Could not remove the status from the Discord app: " + throwable.getClass().getSimpleName());
            }
        }
        unbind();
    }

    /**
     * @param activity the activity JSON (without application id; the image as a URL), or null to
     *                 remove the status
     * @return whether it was sent; false if the connection is not ready
     */
    boolean send(String activity) {
        Binding current = binding;
        if (!ready || current == null || current.connection == null) return false;
        try {
            DiscordAppIpc.send(current.connection, frame(activity));
            return true;
        } catch (Throwable throwable) {
            Log.i(TAG, "Could not send the status to the Discord app: " + throwable.getClass().getSimpleName());
            onConnectionLost(current, "send failed");
            return false;
        }
    }

    private static String frame(String activity) {
        return DiscordCore.setActivityFrame(Process.myPid(), activity, UUID.randomUUID().toString());
    }

    private void onMessage(Binding source, String text) {
        if (binding != source) return;
        String event = DiscordCore.rpcEvent(text);
        if ("READY".equals(event)) {
            if (ready) return;
            Log.i(TAG, "Discord app RPC ready");
            ready = true;
            failedConnects = 0;
            cancelReadyTimeout();
            listener.onAppReady();
        } else if ("ERROR".equals(event) && !DiscordCore.isRpcRefusal(text)) {
            // The answer to one command (a cover Discord does not take, say): the connection stays.
            Log.i(TAG, "Discord app rejected an activity update");
        } else if ("ERROR".equals(event)) {
            Log.i(TAG, "Discord app refused the RPC connection");
            cancelReconnect();
            unbind();
            refused = true;
            listener.onAppRefused();
        }
        // Other messages answer the activity updates.
    }

    private void onConnectionLost(Binding source, String reason) {
        if (binding != source) return;
        Log.i(TAG, "Discord app RPC connection lost: " + reason);
        unbind();
        int doublings = Math.min(failedConnects++, RECONNECT_MAX_DOUBLINGS);
        scheduleReconnect(Math.min(RECONNECT_MIN_DELAY_MS << doublings, RECONNECT_MAX_DELAY_MS));
    }

    private void scheduleReconnect(long delayMs) {
        cancelReconnect();
        final Runnable[] self = new Runnable[1];
        self[0] = () -> {
            if (reconnect != self[0]) return;
            reconnect = null;
            connect();
        };
        reconnect = self[0];
        handler.postDelayed(self[0], delayMs);
    }

    /** Close the connection and unbind, without removing the status. */
    private void unbind() {
        ready = false;
        cancelReadyTimeout();
        Binding previous = binding;
        binding = null;
        if (previous != null) previous.unbind();
    }

    private void cancelReadyTimeout() {
        if (readyTimeout != null) {
            handler.removeCallbacks(readyTimeout);
            readyTimeout = null;
        }
    }

    private void cancelReconnect() {
        if (reconnect != null) {
            handler.removeCallbacks(reconnect);
            reconnect = null;
        }
    }

    /**
     * One binding of the RPC service with its connection. Events of an earlier binding are
     * ignored. Service events arrive on the main thread, callback events on a Binder thread;
     * both are handled on the handler thread.
     */
    private final class Binding implements ServiceConnection {
        private final Context context;
        private final DiscordAppIpc.Callback callback;
        private boolean bound;
        IBinder connection;

        Binding(Context context, int discordUid) {
            this.context = context;
            callback = new DiscordAppIpc.Callback(discordUid) {
                @Override
                void onMessage(String frame) {
                    if (frame != null) handler.post(() -> DiscordAppClient.this.onMessage(Binding.this, frame));
                }

                @Override
                void onClosed(int code, String reason) {
                    handler.post(() -> onConnectionLost(Binding.this, "closed with code " + code));
                }
            };
        }

        boolean bind(ComponentName component) {
            try {
                // The service returns its binder only for the intent with its action.
                Intent intent = new Intent(DiscordAppIpc.SERVICE_DESCRIPTOR).setComponent(component);
                bound = context.bindService(intent, this, Context.BIND_AUTO_CREATE);
            } catch (Throwable throwable) {
                Log.i(TAG, "Cannot bind the Discord app RPC service: " + throwable.getClass().getSimpleName());
            }
            return bound;
        }

        void unbind() {
            IBinder current = connection;
            connection = null;
            if (current != null) {
                try {
                    DiscordAppIpc.close(current);
                } catch (Throwable ignored) {
                    // The Discord app may already be gone.
                }
            }
            if (bound) {
                bound = false;
                try {
                    context.unbindService(this);
                } catch (Throwable ignored) {
                }
            }
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            handler.post(() -> {
                if (binding != this) return;
                try {
                    connection = DiscordAppIpc.openConnection(service, Long.parseLong(DiscordCore.APPLICATION_ID), callback);
                } catch (Throwable throwable) {
                    Log.i(TAG, "Could not open the Discord app RPC connection: " + throwable.getClass().getSimpleName());
                }
                if (connection == null) onConnectionLost(this, "no connection");
                // Otherwise the Discord app answers with READY or ERROR.
            });
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            handler.post(() -> onConnectionLost(this, "service disconnected"));
        }

        @Override
        public void onBindingDied(ComponentName name) {
            handler.post(() -> onConnectionLost(this, "binding died"));
        }

        @Override
        public void onNullBinding(ComponentName name) {
            handler.post(() -> onConnectionLost(this, "no service binder"));
        }
    }
}
