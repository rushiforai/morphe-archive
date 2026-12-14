/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5671
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-02.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.discordrpc;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.pm.ServiceInfo;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.UUID;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.runtime.DiscordProtocol;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Shows the presence through the Discord app on this device. This needs no login,
 * the Discord app shows the presence on the account it is logged in to.
 * <p>
 * The frames are the SET_ACTIVITY command of the Discord RPC:
 * https://docs.discord.com/developers/topics/rpc
 * <p>
 * All methods must be called on the executor, and all events of the Discord app are handled there too.
 */
final class DiscordAppClient {

    interface Listener {
        /**
         * The connection is ready for activity updates.
         */
        void onReady();

        /**
         * The Discord app refused to show the presence, such as when it is logged out.
         */
        void onRefused();
    }

    private static final long RECONNECT_MIN_DELAY_MS = 1_000;
    private static final long RECONNECT_MAX_DELAY_MS = 60_000;
    private static final int RECONNECT_MAX_DOUBLINGS = 6;
    /**
     * The Discord app may need to start first, which can take a while on slow devices.
     */
    private static final long READY_TIMEOUT_MS = 20_000;

    private final ScheduledExecutorService executor;
    private final Listener listener;

    /**
     * Current binding, connected or still connecting.
     */
    @Nullable
    private Binding binding;
    private boolean ready;
    /**
     * The Discord app refused the connection, so connecting again can not succeed until {@link #disconnect()}.
     */
    private boolean refused;
    private int failedConnects;
    @Nullable
    private ScheduledFuture<?> reconnect;
    @Nullable
    private ScheduledFuture<?> readyTimeout;

    DiscordAppClient(ScheduledExecutorService executor, Listener listener) {
        this.executor = executor;
        this.listener = listener;
    }

    @Nullable
    private static ServiceInfo getRpcService() {
        Context context = Utils.getContext();
        return context == null ? null : DiscordProtocol.resolve(context);
    }

    static boolean isDiscordAppInstalled() {
        return DiscordRuntimeClient.isAvailable() || getRpcService() != null;
    }

    /**
     * @return If the Discord app can show the presence, as far as known.
     */
    boolean isUsable() {
        return !refused && (binding != null || isDiscordAppInstalled());
    }

    boolean isReady() {
        return ready;
    }

    boolean usesRuntime() {
        return binding != null && binding.runtime != null;
    }

    /**
     * @return If connected, connecting or waiting to reconnect.
     */
    boolean isConnected() {
        return binding != null || reconnect != null;
    }

    /**
     * Lets the next connect try again after the Discord app refused the presence,
     * such as when the user logged in to the Discord app since.
     */
    void allowRetry() {
        refused = false;
    }

    /**
     * Connects if not already connected, connecting or waiting to reconnect.
     */
    void connect() {
        if (refused || binding != null || reconnect != null) return;

        ServiceInfo direct = getRpcService();
        if (direct == null && !DiscordRuntimeClient.isAvailable()) return;
        Binding next = new Binding();
        binding = next;
        if (direct != null && next.bindDirect(direct)) {
            scheduleReadyTimeout(next);
        } else {
            initialBindingFailed(next, "binding failed");
        }
    }

    private void scheduleReadyTimeout(Binding next) {
        cancelReadyTimeout();
        readyTimeout = executor.schedule(() -> initialBindingFailed(next, "not ready in time"),
                READY_TIMEOUT_MS, TimeUnit.MILLISECONDS);
    }

    private void initialBindingFailed(Binding source, String reason) {
        if (binding != source) return;
        if (!ready && source.runtime == null && DiscordRuntimeClient.isAvailable()) {
            source.unbindDirect();
            source.runtime = new DiscordRuntimeClient.Request(
                    (uid, service) -> executor.execute(() -> {
                        if (binding != source) return;
                        if (service == null) onConnectionLost(source, "runtime binding lost");
                        else source.open(uid, service);
                    }));
            scheduleReadyTimeout(source);
        } else {
            onConnectionLost(source, reason);
        }
    }

    /**
     * Removes the presence and ends the connection.
     */
    void disconnect() {
        cancelReconnect();
        failedConnects = 0;
        refused = false;
        Binding current = binding;
        if (current != null && ready && current.connection != null) {
            try {
                DiscordAppIpc.send(current.connection, setActivityFrame(null));
            } catch (RemoteException | SecurityException | JSONException ex) {
                Logger.printInfo(() -> "Could not remove the activity from the Discord app");
            }
        }
        unbind();
    }

    /**
     * @param activity The activity, or null to remove the track from the profile.
     * @return If the activity was sent. False if the connection is not ready.
     */
    boolean send(@Nullable JSONObject activity) {
        Binding current = binding;
        if (!ready || current == null || current.connection == null) return false;
        try {
            DiscordAppIpc.send(current.connection, setActivityFrame(activity));
            return true;
        } catch (RemoteException | SecurityException | JSONException ex) {
            Logger.printInfo(() -> "Could not send the activity to the Discord app");
            onConnectionLost(current, "send failed");
            return false;
        }
    }

    private static String setActivityFrame(@Nullable JSONObject activity) throws JSONException {
        JSONObject arguments = new JSONObject()
                .put("pid", Process.myPid())
                .put("activity", activity == null ? JSONObject.NULL : activity);
        return new JSONObject()
                .put("cmd", "SET_ACTIVITY")
                .put("args", arguments)
                .put("nonce", UUID.randomUUID().toString())
                .toString();
    }

    private void onMessage(Binding source, String text) {
        if (binding != source) return;
        try {
            JSONObject message = new JSONObject(text);
            switch (message.optString("evt")) {
                case "READY":
                    if (ready) return;
                    Logger.printDebug(() -> source.runtime == null
                            ? "Discord app RPC ready"
                            : "Discord app RPC ready via RVX Runtime");
                    ready = true;
                    failedConnects = 0;
                    cancelReadyTimeout();
                    listener.onReady();
                    break;
                case "ERROR":
                    Logger.printInfo(() -> "Discord app refused the RPC connection");
                    cancelReconnect();
                    unbind();
                    refused = true;
                    listener.onRefused();
                    break;
                default:
                    // Answers to the activity updates.
                    break;
            }
        } catch (JSONException ex) {
            Logger.printInfo(() -> "Could not read the Discord app RPC message");
        }
    }

    private void onConnectionLost(Binding source, String reason) {
        if (binding != source) return;
        Logger.printDebug(() -> "Discord app RPC connection lost: " + reason);
        unbind();
        final int doublings = Math.min(failedConnects++, RECONNECT_MAX_DOUBLINGS);
        scheduleReconnect(Math.min(RECONNECT_MIN_DELAY_MS << doublings, RECONNECT_MAX_DELAY_MS));
    }

    private void scheduleReconnect(long delayMs) {
        cancelReconnect();
        reconnect = executor.schedule(() -> {
            reconnect = null;
            connect();
        }, delayMs, TimeUnit.MILLISECONDS);
    }

    /**
     * Closes the connection and unbinds, without removing the activity.
     */
    private void unbind() {
        ready = false;
        cancelReadyTimeout();
        Binding previous = binding;
        binding = null;
        if (previous != null) {
            previous.unbind();
        }
    }

    private void cancelReadyTimeout() {
        if (readyTimeout != null) {
            readyTimeout.cancel(false);
            readyTimeout = null;
        }
    }

    private void cancelReconnect() {
        if (reconnect != null) {
            reconnect.cancel(false);
            reconnect = null;
        }
    }

    /**
     * One binding of the RPC service with its connection. Events of a previous binding are ignored.
     * The service events arrive on the main thread and the callback events on a Binder thread,
     * and both are handled on the executor.
     */
    private final class Binding implements ServiceConnection {
        private final Context context = Utils.getContext();
        private int directUid;
        private boolean directlyBound;
        @Nullable
        private DiscordAppIpc.Callback callback;
        @Nullable
        private DiscordRuntimeClient.Request runtime;
        @Nullable
        IBinder connection;

        boolean bindDirect(ServiceInfo service) {
            directUid = service.applicationInfo.uid;
            directlyBound = true;
            try {
                return context.bindService(DiscordProtocol.bindIntent(service), this, Context.BIND_AUTO_CREATE);
            } catch (SecurityException denied) {
                Logger.printInfo(() -> "Not allowed to bind the Discord app RPC service directly");
                return false;
            }
        }

        private void open(int uid, IBinder service) {
            if (connection != null) return;
            callback = new DiscordAppIpc.Callback(uid) {
                @Override
                void onMessage(@Nullable String frame) {
                    if (frame != null) {
                        executor.execute(() -> {
                            if (callback == this) DiscordAppClient.this.onMessage(Binding.this, frame);
                        });
                    }
                }

                @Override
                void onClosed(int code, @Nullable String reason) {
                    executor.execute(() -> {
                        if (callback == this) initialBindingFailed(Binding.this, "closed with code " + code);
                    });
                }
            };
            try {
                connection = DiscordAppIpc.openConnection(service,
                        Long.parseLong(DiscordApplication.APPLICATION_ID), callback);
            } catch (RemoteException | SecurityException ex) {
                Logger.printInfo(() -> "Could not open the Discord app RPC connection");
            }
            if (connection == null) initialBindingFailed(this, "no connection");
            // Otherwise the Discord app answers with READY or ERROR.
        }

        private void closeConnection() {
            callback = null;
            IBinder previous = connection;
            connection = null;
            if (previous == null) return;

            try {
                DiscordAppIpc.close(previous);
            } catch (RemoteException | SecurityException ex) {
                Logger.printInfo(() -> "Could not close the Discord app RPC connection");
            }
        }

        void unbindDirect() {
            closeConnection();
            if (directlyBound) {
                directlyBound = false;
                context.unbindService(this);
            }
        }

        void unbind() {
            unbindDirect();
            if (runtime != null) runtime.release();
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            executor.execute(() -> {
                if (binding == this && directlyBound) open(directUid, service);
            });
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            directLost("service disconnected");
        }

        @Override
        public void onBindingDied(ComponentName name) {
            directLost("binding died");
        }

        @Override
        public void onNullBinding(ComponentName name) {
            directLost("no service binder");
        }

        private void directLost(String reason) {
            executor.execute(() -> {
                if (directlyBound) initialBindingFailed(this, reason);
            });
        }
    }
}
