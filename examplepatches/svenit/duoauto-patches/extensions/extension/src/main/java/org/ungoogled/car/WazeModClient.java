package org.ungoogled.car;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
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

    interface Listener {
        /** New data, or null when there is none (no Waze Mod, or it went away). Called on a worker thread. */
        void onData(WazeData data);

        /** Waze Mod has not let Maps read its data yet: [request] opens its permission screen. */
        void onAccessNeeded(Intent request);
    }

    private final Context app;
    private final Listener listener;
    private final HandlerThread thread = new HandlerThread("UA-waze");
    private final Handler worker;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final SharedPreferences.OnSharedPreferenceChangeListener sourceChanged = (preferences, key) -> {
        if (WazeModSource.KEY.equals(key)) connect();
    };

    private String host;
    private boolean bound;
    private IWazeModData service;
    private Updates updates;
    private WidgetUpdates widgetUpdates;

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

    WazeModClient(Context context, Listener listener) {
        this.app = context.getApplicationContext();
        this.listener = listener;
        thread.start();
        worker = new Handler(thread.getLooper());
        WazeModSource.preferences(app).registerOnSharedPreferenceChangeListener(sourceChanged);
    }

    void connect() {
        worker.post(() -> {
            String nextHost = WazeModSource.host(app);
            if (bound || widgetUpdates != null) {
                if (host.equals(nextHost)) return;
                disconnect();
            }
            host = nextHost;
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
            if (WazeModSource.DUOAUTO.equals(host)) {
                WidgetUpdates subscription = new WidgetUpdates();
                widgetUpdates = subscription;
                CarHubClient.get(app).subscribe(subscription);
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
            if (WazeModSource.DUOAUTO.equals(host)) CarHubClient.get(app).unsubscribe(subscription);
            else main.post(() -> VietmapWidget.get(app).unsubscribe(subscription));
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
        worker.post(this::disconnect);
        thread.quitSafely();
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder binder) {
        worker.post(() -> {
            if (!isCurrentHost(name)) return;
            IWazeModData api = IWazeModData.Stub.asInterface(binder);
            try {
                if (api.getApiVersion() < 1) {
                    Log.w(TAG, "unsupported Data API version");
                    release();
                    return;
                }
                service = api;
                updates = new Updates();
                api.registerListener(updates);
                Bundle snapshot = api.getSnapshot();
                if (snapshot != null) publish(snapshot);
                Log.i(TAG, "connected to " + host);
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
            service = null;
            updates = null;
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
        service = null;
        updates = null;
        if (bound) {
            bound = false;
            try {
                app.unbindService(this);
            } catch (RuntimeException ignored) {
            }
        }
    }
}
