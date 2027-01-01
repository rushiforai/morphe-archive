package app.voidhack.extension.applemusic.discord;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;
import app.voidhack.extension.applemusic.diagnostics.PatchLog;

/** All connection and playback state belongs to the worker looper. */
final class DiscordIpc {
    private static final long TIMEOUT_MS = 15_000;
    private static final long UPDATE_INTERVAL_MS = 4_000;
    private static final long INITIAL_RETRY_MS = 2_000;

    private final Context context;
    private final Handler worker;
    private long applicationId;
    private final Runnable publish = this::publish;
    private final Runnable retry = this::connect;
    private String desired;
    private Link link;
    private long retryMs = INITIAL_RETRY_MS;
    private long sequence;

    DiscordIpc(Context context, Handler worker) {
        this.context = context;
        this.worker = worker;
    }

    void setActivity(long id, String activity) {
        if (id == applicationId && Objects.equals(activity, desired)) return;
        boolean reconnect = id != applicationId || desired == null;
        applicationId = id;
        desired = activity;
        worker.removeCallbacks(publish);
        if (reconnect || desired == null) {
            worker.removeCallbacks(retry);
            retryMs = INITIAL_RETRY_MS;
        }
        if (link != null && (desired == null || link.id != id)) {
            if (!link.sentActivity) close();
            else if (link.pending != null) link.nonce = null;
        }
        if (link != null) publish();
        else if (reconnect) connect();
    }

    private void connect() {
        if (desired == null || link != null) return;
        Link next = new Link();
        link = next;
        Intent intent = new Intent(IRpcService.DESCRIPTOR).setPackage("com.discord");
        try {
            if (context.bindService(intent, next, Context.BIND_AUTO_CREATE)) {
                next.armTimeout();
                return;
            }
        } catch (SecurityException exception) {
            PatchLog.w(DiscordPresence.TAG, "Discord RPC binding denied", exception);
        }
        failed(next);
    }

    private void publish() {
        Link active = link;
        if (active == null || !active.ready || active.nonce != null) return;
        String activity = active.id == applicationId ? desired : null;
        if (activity != null) {
            if (activity.equals(active.acknowledged)) return;
            if (SystemClock.uptimeMillis() < active.nextUpdate) {
                worker.removeCallbacks(publish);
                worker.postAtTime(publish, active.nextUpdate);
                return;
            }
        }
        try {
            active.pending = activity;
            active.nonce = Long.toString(++sequence);
            JSONObject args = new JSONObject().put("pid", Process.myPid())
                    .put("activity", activity == null ? JSONObject.NULL : new JSONObject(activity));
            JSONObject command = new JSONObject().put("cmd", "SET_ACTIVITY")
                    .put("nonce", active.nonce).put("args", args);
            active.connection.sendFrame(command.toString());
            if (activity != null) active.sentActivity = true;
            active.nextUpdate = SystemClock.uptimeMillis() + UPDATE_INTERVAL_MS;
            active.armTimeout();
        } catch (JSONException | RemoteException | RuntimeException error) {
            PatchLog.w(DiscordPresence.TAG, "Could not send Discord activity", error);
            failed(active);
        }
    }

    private void failed(Link failed) {
        if (link != failed) return;
        close();
        if (desired != null) {
            worker.postDelayed(retry, retryMs);
            retryMs = Math.min(60_000, retryMs * 2);
        }
    }

    private void close() {
        Link old = link;
        link = null;
        worker.removeCallbacks(publish);
        worker.removeCallbacks(old.timeout);
        try {
            if (old.connection != null) old.connection.disconnect();
        } catch (RemoteException | RuntimeException ignored) {
            // The Discord process may already have exited.
        } finally {
            try {
                context.unbindService(old);
            } catch (IllegalArgumentException ignored) {
                // Binding may have failed before Android registered the connection.
            }
        }
    }

    private final class Link implements ServiceConnection {
        final long id = applicationId;
        boolean ready, sentActivity;
        IRpcConnection connection;
        String nonce, pending, acknowledged;
        long nextUpdate;
        final Runnable timeout = () -> failed(this);

        final IRpcCallback callback = new IRpcCallback.Stub() {
            @Override public void onFrame(String frame) { worker.post(() -> receive(frame)); }
            @Override public void onClose(int code, String reason) {
                worker.post(() -> {
                    if (link != Link.this) return;
                    if ("Not authenticated".equals(reason)) PatchLog.d(DiscordPresence.TAG, "Discord is signed out");
                    failed(Link.this);
                });
            }
        };

        @Override public void onServiceConnected(ComponentName name, IBinder service) {
            worker.post(() -> {
                if (link != this) return;
                try {
                    connection = IRpcService.Stub.asInterface(service).connect(id, "1", callback);
                    if (connection == null) failed(this);
                    else armTimeout();
                } catch (RemoteException | RuntimeException error) {
                    PatchLog.w(DiscordPresence.TAG, "Discord RPC connection failed", error);
                    failed(this);
                }
            });
        }

        private void receive(String frame) {
            if (link != this || frame == null) return;
            try {
                JSONObject message = new JSONObject(frame);
                String event = message.optString("evt");
                String command = message.optString("cmd");
                if ("DISPATCH".equals(command) && "READY".equals(event)) {
                    ready = true;
                    worker.removeCallbacks(timeout);
                    publish();
                } else if (nonce != null && nonce.equals(message.optString("nonce"))) {
                    if ("ERROR".equals(event)) {
                        JSONObject error = message.optJSONObject("data");
                        PatchLog.w(DiscordPresence.TAG, "Discord rejected activity (code "
                                + (error == null ? 0 : error.optInt("code")) + ")");
                        failed(this);
                    } else if ("SET_ACTIVITY".equals(command)) {
                        worker.removeCallbacks(timeout);
                        retryMs = INITIAL_RETRY_MS;
                        acknowledged = pending;
                        nonce = null;
                        if (acknowledged == null && (desired == null || id != applicationId)) {
                            close();
                            connect();
                        } else publish();
                    }
                }
            } catch (JSONException error) {
                PatchLog.w(DiscordPresence.TAG, "Invalid Discord RPC frame", error);
                failed(this);
            }
        }

        void armTimeout() {
            worker.removeCallbacks(timeout);
            worker.postDelayed(timeout, TIMEOUT_MS);
        }

        @Override public void onServiceDisconnected(ComponentName name) { worker.post(() -> failed(this)); }
        @Override public void onBindingDied(ComponentName name) { worker.post(() -> failed(this)); }
        @Override public void onNullBinding(ComponentName name) { worker.post(() -> failed(this)); }
    }
}
