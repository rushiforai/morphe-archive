/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-13.
 * Modified by lavin33, 2026-12-04.
 */

package com.lavin33.rvx.runtime;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Binder;
import android.os.DeadObjectException;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.os.SystemClock;
import android.util.Log;

import app.morphe.extension.music.patches.jam.ipc.BridgeProtocol;
import app.morphe.extension.music.patches.jam.ipc.IJamBridge;
import app.morphe.extension.music.patches.jam.ipc.IJamCompanion;
import app.morphe.extension.music.patches.jam.ipc.Trust;
import app.morphe.extension.shared.runtime.JamProtocol;
import app.morphe.extension.shared.runtime.RuntimeProtocol;

import java.util.concurrent.atomic.AtomicBoolean;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class JamRelayService extends Service {
    private static final String TAG = RuntimeService.TAG;
    private static final ComponentName LAYER_SERVICE = new ComponentName(JamProtocol.LAYER,
            JamProtocol.LAYER + ".JamService");
    private static final String PREFS = "jam_pair";
    private static final String CAP = "cap";
    private static final int CAP_LENGTH = 64;
    private static final int MAX_REQUEST = 32768;
    private static final long CONNECT_TIMEOUT_MS = 4000;

    private static volatile JamRelayService active;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Object lock = new Object();
    // The monitor protects connection state only. Neither direction holds it during IPC.
    private boolean musicBound;
    private Client client;
    private LayerConnection layer;

    private final JamProtocol.Relay relay = new JamProtocol.Relay() {
        @Override
        protected boolean register(String cap, IBinder bridge) {
            if (!RuntimeProtocol.caller(JamRelayService.this, RuntimeProtocol.MUSIC)
                    || bridge == null || !validCap(cap)) return false;

            SharedPreferences pairing = getSharedPreferences(PREFS, MODE_PRIVATE);
            if (!Trust.equal(pairing.getString(CAP, null), cap)) return false;

            Client next = new Client(cap, bridge);
            try {
                bridge.linkToDeath(next, 0);
            } catch (RemoteException e) {
                return false;
            }

            Client previous;
            boolean accepted;
            synchronized (lock) {
                accepted = musicBound && !next.dead && Trust.equal(pairing.getString(CAP, null), cap);
                previous = client;
                if (accepted) {
                    client = next;
                    ensureLayerLocked();
                    lock.notifyAll();
                }
            }
            if (!accepted) {
                next.unlink();
                return false;
            }
            if (previous != null) previous.unlink();
            Log.i(TAG, "Jam Music bridge registered");
            return true;
        }

        @Override
        public String call(String cap, String request) throws RemoteException {
            if (!RuntimeProtocol.caller(JamRelayService.this, RuntimeProtocol.MUSIC)) {
                throw new SecurityException("Unauthorized Jam caller");
            }
            if (!matches(JamRelayService.this, cap)) return pairingStale();

            String op = operation(request);
            if (op == null) return error("Invalid Jam request", null);

            LayerConnection binding = awaitLayer(cap);
            if (!matches(JamRelayService.this, cap)) return pairingStale();
            if (binding == null || !JamProtocol.trustedLayer(JamRelayService.this)) {
                return layerUnavailable("Jam Layer is unavailable");
            }

            IJamCompanion companion;
            synchronized (lock) {
                companion = layer == binding && client != null && Trust.equal(client.cap, cap)
                        ? binding.companion : null;
            }
            if (companion == null) return layerUnavailable("Jam Layer is unavailable");

            long identity = Binder.clearCallingIdentity();
            try {
                // Android enforces foreground-start eligibility for the bound runtime UID.
                if (("HOST".equals(op) || "JOIN".equals(op)) && !startLayer(cap)) {
                    return layerUnavailable("Could not start Jam Layer; open Jam in YouTube Music");
                }
                return companion.call(cap, request);
            } catch (SecurityException e) {
                return pairingStale();
            } finally {
                Binder.restoreCallingIdentity(identity);
            }
        }
    };

    static void paired(Context context, String cap) {
        if (!validCap(cap)) throw new IllegalArgumentException("Invalid Jam capability");

        context.getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(CAP, cap).apply();
        JamRelayService service = active;
        if (service != null) service.revokeOtherPairing(cap);
        Log.i(TAG, "Jam pairing approved");
    }

    static boolean matches(Context context, String cap) {
        return validCap(cap) && Trust.equal(context.getSharedPreferences(PREFS, MODE_PRIVATE)
                .getString(CAP, null), cap);
    }

    private static boolean validCap(String cap) {
        return cap != null && cap.length() == CAP_LENGTH;
    }

    /** Entry point for the Layer's reverse Binder. It never waits for a forward connection. */
    public static String callMusic(Context context, String cap, String request) throws RemoteException {
        if (!JamProtocol.layerCaller(context) || !matches(context, cap)) {
            throw new SecurityException("Unauthorized Jam bridge caller");
        }

        String op = operation(request);
        if (op == null) return error("Invalid Jam bridge request", null);

        JamRelayService service = active;
        Client target = service == null ? null : service.currentClient(cap);
        if (target == null) return error("YouTube Music is not connected", null);

        String response;
        long identity = Binder.clearCallingIdentity();
        try {
            response = target.bridge.call(cap, request);
        } catch (DeadObjectException e) {
            service.clientDied(target);
            throw e;
        } finally {
            Binder.restoreCallingIdentity(identity);
        }
        logQueueResult(target, op, response);
        return response;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        active = this;
    }

    @Override
    public IBinder onBind(Intent intent) {
        synchronized (lock) {
            musicBound = true;
        }
        return relay;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        dropMusicBinding();
        return false;
    }

    @Override
    public void onDestroy() {
        active = null;
        dropMusicBinding();
        super.onDestroy();
    }

    private Client currentClient(String cap) {
        synchronized (lock) {
            return client != null && Trust.equal(client.cap, cap) ? client : null;
        }
    }

    private void revokeOtherPairing(String cap) {
        Client former;
        synchronized (lock) {
            former = client;
            if (former == null || Trust.equal(former.cap, cap)) return;
            detachClientLocked();
        }
        former.unlink();
    }

    private void dropMusicBinding() {
        Client former;
        synchronized (lock) {
            musicBound = false;
            former = client;
            detachClientLocked();
        }
        if (former != null) {
            former.unlink();
            Log.i(TAG, "Jam Music bridge unbound");
        }
    }

    private void clientDied(Client deadClient) {
        synchronized (lock) {
            deadClient.dead = true;
            if (client != deadClient) return;
            detachClientLocked();
        }
        Log.i(TAG, "Jam Music bridge disconnected");
    }

    private void detachClientLocked() {
        client = null;
        LayerConnection former = layer;
        layer = null;
        if (former != null) main.post(former::unbind);
        lock.notifyAll();
    }

    private LayerConnection ensureLayerLocked() {
        if (layer == null) {
            LayerConnection binding = new LayerConnection();
            layer = binding;
            main.post(binding::bind);
        }
        return layer;
    }

    private LayerConnection awaitLayer(String cap) {
        synchronized (lock) {
            if (client == null || !Trust.equal(client.cap, cap)) return null;

            LayerConnection binding = ensureLayerLocked();
            long deadline = SystemClock.uptimeMillis() + CONNECT_TIMEOUT_MS;
            while (layer == binding && binding.companion == null) {
                long remaining = deadline - SystemClock.uptimeMillis();
                if (remaining <= 0) return null;
                try {
                    lock.wait(remaining);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
            return layer == binding ? binding : null;
        }
    }

    private boolean startLayer(String cap) {
        try {
            return startForegroundService(new Intent().setComponent(LAYER_SERVICE).putExtra(CAP, cap)) != null;
        } catch (IllegalStateException | SecurityException e) {
            Log.w(TAG, "Jam Layer foreground start rejected");
            return false;
        }
    }

    private static String operation(String request) {
        if (request == null || request.length() > MAX_REQUEST) return null;

        try {
            Object op = BridgeProtocol.validate(new JSONObject(request)).get("op");
            return op instanceof String name && !name.isEmpty() ? name : null;
        } catch (JSONException | IllegalArgumentException e) {
            return null;
        }
    }

    private static String pairingStale() {
        return error("Jam pairing changed; pair Jam Layer again", "pairingStale");
    }

    private static String layerUnavailable(String message) {
        return error(message, "layerUnavailable");
    }

    private static String error(String message, String marker) {
        try {
            JSONObject reply = new JSONObject().put("ok", false).put("error", message);
            if (marker != null) reply.put(marker, true);
            return BridgeProtocol.advertise(reply).toString();
        } catch (JSONException e) {
            throw new AssertionError(e);
        }
    }

    private static boolean isMutation(String op) {
        return switch (op) {
            case "ADD", "PLAY_NEXT", "REMOVE", "MOVE", "PLAY", "SEEK", "SKIP_NEXT", "SKIP_PREVIOUS" -> true;
            default -> false;
        };
    }

    private static void logQueueResult(Client target, String op, String response) {
        boolean snapshot = "SNAPSHOT".equals(op);
        // Layer samples the queue continuously. Decode only the first successful snapshot for diagnostics.
        if (response == null || (snapshot ? target.snapshotLogged.get() : !isMutation(op))) return;

        try {
            JSONObject result = new JSONObject(response);
            if (!result.optBoolean("ok")) return;
            if (snapshot) {
                JSONArray items = result.optJSONArray("items");
                if (items != null && target.snapshotLogged.compareAndSet(false, true)) {
                    Log.i(TAG, "Jam SNAPSHOT items=" + items.length());
                }
            } else {
                Log.i(TAG, "Jam mutation " + op);
            }
        } catch (JSONException e) {
            Log.w(TAG, "Invalid Jam queue response");
        }
    }

    private final class Client implements IBinder.DeathRecipient {
        private final String cap;
        private final IJamBridge bridge;
        private final AtomicBoolean snapshotLogged = new AtomicBoolean();
        private boolean dead;

        private Client(String cap, IBinder bridge) {
            this.cap = cap;
            this.bridge = IJamBridge.Stub.asInterface(bridge);
        }

        @Override
        public void binderDied() {
            clientDied(this);
        }

        private void unlink() {
            bridge.asBinder().unlinkToDeath(this, 0);
        }
    }

    private final class LayerConnection implements ServiceConnection {
        private IJamCompanion companion; // Guarded by lock.
        private boolean bindAttempted; // Main thread only.

        private void bind() {
            synchronized (lock) {
                if (layer != this) return;
            }
            if (!JamProtocol.trustedLayer(JamRelayService.this)) {
                unavailable();
                return;
            }

            bindAttempted = true;
            try {
                if (bindService(new Intent().setComponent(LAYER_SERVICE), this, BIND_AUTO_CREATE)) return;
            } catch (SecurityException | IllegalStateException e) {
                Log.w(TAG, "Jam Layer bind rejected");
            }
            unavailable();
        }

        private void unbind() {
            if (!bindAttempted) return;
            bindAttempted = false;
            try {
                unbindService(this);
            } catch (IllegalArgumentException e) {
                // The framework may not have registered a failed bind attempt.
            }
        }

        private void unavailable() {
            synchronized (lock) {
                if (layer == this) {
                    layer = null;
                    lock.notifyAll();
                }
            }
            unbind();
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            IJamCompanion connected = IJamCompanion.Stub.asInterface(binder);
            synchronized (lock) {
                if (layer != this) return;
                companion = connected;
                lock.notifyAll();
            }
            Log.i(TAG, "Jam Layer connected");
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            synchronized (lock) {
                if (layer != this) return;
                // Android reconnects this binding if the Layer process restarts.
                companion = null;
            }
            Log.i(TAG, "Jam Layer disconnected");
        }

        @Override
        public void onBindingDied(ComponentName name) {
            unavailable();
            Log.i(TAG, "Jam Layer binding died");
        }

        @Override
        public void onNullBinding(ComponentName name) {
            unavailable();
        }
    }
}
