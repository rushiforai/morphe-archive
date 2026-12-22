package org.ungoogled.car;

import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.SystemClock;
import android.util.Log;

import com.wazemod.api.IWazeModData;
import com.wazemod.api.IWazeModListener;

import java.util.function.Consumer;

/**
 * Reads speed, speed limit and alerts from Waze Mod (V14+) on the same phone, through its Data API: a bound
 * service (action com.wazemod.api.action.BIND) the user lets an app use once, on Waze Mod's own screen
 * (com.wazemod.api.action.REQUEST_ACCESS).
 */
final class WazeModClient implements ServiceConnection {
    private static final String TAG = "UA-WAZE";
    private static final String DATA_DESCRIPTOR = "com.wazemod.api.IWazeModData";
    private static final int SYNC_BACKGROUND_SESSION = IBinder.FIRST_CALL_TRANSACTION + 5;
    private static final long HEARTBEAT_MS = 10_000L;
    private static final long STARTING_POLL_MS = 2_000L;
    private static final long STARTING_TIMEOUT_MS = 30_000L;

    interface Listener {
        /** New data, or null when there is none (no Waze Mod, or it went away). Called on a worker thread. */
        void onData(WazeData data);

        /** Waze Mod has not let Maps read its data yet: [request] opens its permission screen. */
        void onAccessNeeded(Intent request);

        /** The package selected for this connection, or null when there is no supported source. */
        default void onSourceChanged(String pkg) { }

        /** Background startup state for the selected Waze Mod source, if supported. */
        default void onStartupState(String state) { }
    }

    private final Context app;
    private final Listener listener;
    private final boolean allowBackgroundStart;
    private final HandlerThread thread = new HandlerThread("UA-waze");
    private final Handler worker;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final SharedPreferences.OnSharedPreferenceChangeListener sourceChanged;

    private String host;
    private boolean bound;
    private boolean closed;
    private IWazeModData service;
    private IBinder rawBinder;
    private Updates updates;
    private WidgetUpdates widgetUpdates;
    private boolean startupUnsupported;
    private boolean sentStartRequest;
    private long nextAttemptAt;
    private long startedAt = -1L;
    private int failures;
    private final Runnable heartbeatTask = this::syncBackgroundSession;

    private final class WidgetUpdates implements Consumer<WazeData> {
        @Override public void accept(WazeData data) {
            worker.post(() -> {
                if (widgetUpdates == this) listener.onData(data);
            });
        }
    }

    private final class Updates extends IWazeModListener.Stub {
        @Override
        public void onUpdate(Bundle snapshot) {
            if (snapshot == null) return;
            worker.post(() -> {
                if (updates == this) publish(snapshot);
            });
        }

        @Override
        public void onRevoked() {
            worker.post(() -> {
                if (updates != this) return;
                Log.i(TAG, "Waze Mod revoked the access");
                release();
                listener.onData(null);
                needAccess();
            });
        }
    }

    WazeModClient(Context context, Listener listener, boolean allowBackgroundStart) {
        this.app = context.getApplicationContext();
        this.listener = listener;
        this.allowBackgroundStart = allowBackgroundStart;
        thread.start();
        worker = new Handler(thread.getLooper());
        sourceChanged = (preferences, key) -> {
            if (WazeModSource.KEY.equals(key)) {
                connect();
            } else if (PhoneSpeedLimit.AUTO_START_WAZE.equals(key)
                    || PhoneSpeedLimit.MUTE_BACKGROUND_WAZE.equals(key)) {
                worker.post(this::syncBackgroundSession);
            }
        };
        WazeModSource.preferences(app).registerOnSharedPreferenceChangeListener(sourceChanged);
    }

    void connect() {
        worker.post(() -> {
            if (closed) return;
            String nextHost = WazeModSource.host(app);
            if (bound || widgetUpdates != null) {
                if (host != null && host.equals(nextHost)) {
                    // Android Auto stays bound while the phone upgrades a read-only grant.
                    syncBackgroundSession();
                    return;
                }
                disconnect();
            }
            host = nextHost;
            resetStartupState();
            listener.onSourceChanged(host);
            listener.onStartupState("");
            if (host == null) {
                Log.i(TAG, "no Waze Mod with the Data API");
                return;
            }
            if (WazeModSource.VIETMAP.equals(host)) {
                WidgetUpdates subscription = new WidgetUpdates();
                widgetUpdates = subscription;
                main.post(() -> VietmapWidget.get(app).subscribe(subscription));
                return;
            }
            try {
                bound = app.bindService(WazeModSource.bind(host), this, Context.BIND_AUTO_CREATE);
            } catch (SecurityException e) {
                needAccess();
                return;
            }
            Log.i(TAG, "binding " + host + ": " + bound);
        });
    }

    private void disconnect() {
        if (widgetUpdates != null) {
            WidgetUpdates subscription = widgetUpdates;
            widgetUpdates = null;
            main.post(() -> VietmapWidget.get(app).unsubscribe(subscription));
        }
        if (service != null) {
            try {
                service.unregisterListener(updates);
            } catch (RemoteException | RuntimeException ignored) {
            }
        }
        release();
        listener.onData(null);
    }

    void close() {
        WazeModSource.preferences(app).unregisterOnSharedPreferenceChangeListener(sourceChanged);
        worker.post(() -> {
            closed = true;
            disconnect();
        });
        thread.quitSafely();
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder binder) {
        worker.post(() -> {
            if (closed || !isCurrentHost(name)) return;
            IWazeModData api = IWazeModData.Stub.asInterface(binder);
            try {
                if (api.getApiVersion() < 1) {
                    Log.w(TAG, "unsupported Data API version");
                    release();
                    return;
                }
                service = api;
                rawBinder = binder;
                updates = new Updates();
                api.registerListener(updates);
                Bundle snapshot = api.getSnapshot();
                startupUnsupported = snapshot == null || !snapshot.containsKey("background_allowed");
                if (snapshot != null) publish(snapshot);
                Log.i(TAG, "connected to " + host);
                syncBackgroundSession();
            } catch (SecurityException e) {
                release();
                listener.onData(null);
                needAccess();
            } catch (RemoteException | RuntimeException e) {
                Log.w(TAG, "connecting to Waze Mod", e);
                release();
            }
        });
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        // Waze Mod stopped; the binding stays, and connects again when it is back.
        worker.post(() -> {
            if (!isCurrentHost(name)) return;
            worker.removeCallbacks(heartbeatTask);
            service = null;
            rawBinder = null;
            updates = null;
            listener.onStartupState("");
            listener.onData(null);
        });
    }

    @Override
    public void onBindingDied(ComponentName name) {
        worker.post(() -> {
            if (!isCurrentHost(name)) return;
            release();
            listener.onData(null);
            connect();
        });
    }

    @Override
    public void onNullBinding(ComponentName name) {
        worker.post(() -> {
            if (isCurrentHost(name)) release();
        });
    }

    private boolean isCurrentHost(ComponentName name) {
        return bound && name.getPackageName().equals(host);
    }

    private void publish(Bundle snapshot) {
        try {
            listener.onData(WazeData.from(snapshot));
        } catch (RuntimeException e) {
            Log.w(TAG, "reading a Waze Mod snapshot", e);
        }
    }

    private void needAccess() {
        if (host != null) listener.onAccessNeeded(WazeModSource.requestAccess(host));
    }

    private void release() {
        worker.removeCallbacks(heartbeatTask);
        resetStartupState();
        service = null;
        rawBinder = null;
        updates = null;
        listener.onStartupState("");
        if (bound) {
            bound = false;
            try {
                app.unbindService(this);
            } catch (RuntimeException ignored) {
            }
        }
    }

    private void resetStartupState() {
        startupUnsupported = false;
        sentStartRequest = false;
        nextAttemptAt = 0L;
        startedAt = -1L;
        failures = 0;
    }

    private void syncBackgroundSession() {
        worker.removeCallbacks(heartbeatTask);
        if (closed || !allowBackgroundStart || !bound || rawBinder == null || host == null
                || !WazeModSource.isWaze(host)
                || startupUnsupported) {
            return;
        }
        boolean autoStart = PhoneSpeedLimit.autoStartWaze(app);
        boolean mute = PhoneSpeedLimit.muteBackgroundWaze(app);
        if (!autoStart) {
            if (sentStartRequest) {
                try {
                    transactBackgroundSession(false, false);
                } catch (SecurityException revoked) {
                    release();
                    listener.onData(null);
                    needAccess();
                    return;
                }
                sentStartRequest = false;
            }
            failures = 0;
            nextAttemptAt = 0L;
            startedAt = -1L;
            listener.onStartupState("off");
            return;
        }

        sentStartRequest = true;
        Bundle response;
        try {
            response = transactBackgroundSession(mute, true);
        } catch (SecurityException e) {
            release();
            listener.onData(null);
            needAccess();
            return;
        }
        if (response == null) {
            startupUnsupported = true;
            listener.onStartupState("unsupported");
            return;
        }
        if (response.getInt("version", 0) != 2) {
            listener.onStartupState("incompatible");
            worker.postDelayed(heartbeatTask, HEARTBEAT_MS);
            return;
        }

        String state = response.getString("state", "unsupported");
        // A background service can also be refused asynchronously after PendingIntent.send().
        listener.onStartupState("stopped".equals(state) && failures >= 2 ? "start_blocked" : state);
        if ("consent_required".equals(state)) {
            // Keep the read-only subscription. Only an explicit tap may open the upgrade sheet.
            sentStartRequest = false;
            return;
        }
        if ("running".equals(state)) {
            failures = 0;
            nextAttemptAt = 0L;
            startedAt = -1L;
            worker.postDelayed(heartbeatTask, HEARTBEAT_MS);
            return;
        }

        if ("starting".equals(state)) {
            if (startedAt >= 0L && SystemClock.elapsedRealtime() - startedAt >= STARTING_TIMEOUT_MS) {
                listener.onStartupState("start_blocked");
            }
            worker.postDelayed(heartbeatTask, HEARTBEAT_MS);
            return;
        }
        if ("stopped".equals(state) || "error".equals(state) || "start_blocked".equals(state)) {
            long now = SystemClock.elapsedRealtime();
            if (now >= nextAttemptAt && response.containsKey("start")) {
                response.setClassLoader(PendingIntent.class.getClassLoader());
                @SuppressWarnings("deprecation")
                PendingIntent start = response.getParcelable("start");
                if (isTrustedStartIntent(start)) {
                    recordStartAttempt(now);
                    try {
                        sendStartOnce(start);
                        listener.onStartupState("starting");
                        worker.postDelayed(heartbeatTask, STARTING_POLL_MS);
                        return;
                    } catch (PendingIntent.CanceledException | RuntimeException denied) {
                        Log.w(TAG, "Background Waze startup blocked", denied);
                        listener.onStartupState("start_blocked");
                    }
                } else {
                    listener.onStartupState("incompatible");
                }
            }
        }
        worker.postDelayed(heartbeatTask, HEARTBEAT_MS);
    }

    private Bundle transactBackgroundSession(boolean mute, boolean requestStart) {
        IBinder binder = rawBinder;
        if (binder == null) return null;
        Parcel input = Parcel.obtain();
        Parcel output = Parcel.obtain();
        try {
            input.writeInterfaceToken(DATA_DESCRIPTOR);
            input.writeInt(2);
            input.writeInt(mute ? 1 : 0);
            input.writeInt(requestStart ? 1 : 0);
            if (!binder.transact(SYNC_BACKGROUND_SESSION, input, output, 0)) {
                return null;
            }
            output.readException();
            if (output.readInt() == 0) return null;
            return output.readBundle(PendingIntent.class.getClassLoader());
        } catch (SecurityException security) {
            throw security;
        } catch (RemoteException | RuntimeException error) {
            Log.w(TAG, "Syncing background Waze session", error);
            return null;
        } finally {
            input.recycle();
            output.recycle();
        }
    }

    // The phone and car have independent listeners, but Waze issues one single-use
    // PendingIntent for the same Maps UID. Only send that token once across both workers.
    private static PendingIntent lastStart;

    private static synchronized void sendStartOnce(PendingIntent start) throws PendingIntent.CanceledException {
        if (start.equals(lastStart)) return;
        start.send();
        lastStart = start;
    }

    private void recordStartAttempt(long now) {
        startedAt = now;
        nextAttemptAt = now + Math.min(60_000L, 5_000L << Math.min(failures++, 4));
    }

    private boolean isTrustedStartIntent(PendingIntent start) {
        if (start == null || host == null || !host.equals(start.getCreatorPackage())) return false;
        try {
            int hostUid = app.getPackageManager().getApplicationInfo(host, 0).uid;
            if (start.getCreatorUid() != hostUid) return false;
            return Build.VERSION.SDK_INT < 31 || start.isForegroundService();
        } catch (PackageManager.NameNotFoundException | RuntimeException ignored) {
            return false;
        }
    }
}
