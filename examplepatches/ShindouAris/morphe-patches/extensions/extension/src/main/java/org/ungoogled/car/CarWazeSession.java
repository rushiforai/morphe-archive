package org.ungoogled.car;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.car.app.connection.CarConnection;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

/** Owns the car's Waze subscription while the host is presenting Maps. All callbacks run on main. */
final class CarWazeSession implements DefaultLifecycleObserver, Observer<Integer> {
    private final Context app;
    private final LifecycleOwner session;
    private final WazeModClient.Listener listener;
    private final boolean androidAuto;
    private final Runnable clearNotice;
    private LiveData<Integer> connection;
    private WazeModClient client;
    private boolean started;
    private boolean seenProjection;
    private boolean disconnected;

    CarWazeSession(Context context, LifecycleOwner session, WazeModClient.Listener listener,
                   boolean androidAuto, Runnable clearNotice) {
        this.app = context.getApplicationContext();
        this.session = session;
        this.listener = listener;
        this.androidAuto = androidAuto;
        this.clearNotice = clearNotice;
    }

    void start() {
        if (androidAuto) {
            connection = new CarConnection(app).getType();
            connection.observe(session, this);
        }
        session.getLifecycle().addObserver(this);
    }

    @Override public void onStart(@NonNull LifecycleOwner owner) {
        started = true;
        updateClient();
    }

    @Override public void onStop(@NonNull LifecycleOwner owner) {
        started = false;
        updateClient();
    }

    @Override public void onChanged(Integer type) {
        // Some hosts cannot report projection state. Use the session lifecycle until the
        // first confirmed projection, then also handle unplug without waiting for onDestroy.
        if (type != null && type == CarConnection.CONNECTION_TYPE_PROJECTION) {
            seenProjection = true;
            disconnected = false;
        } else if (seenProjection) {
            disconnected = true;
        }
        updateClient();
    }

    private void updateClient() {
        if (started && !disconnected) {
            if (client == null) {
                client = new WazeModClient(app, listener, androidAuto);
                client.connect();
            }
        } else if (client != null) {
            // Closing cancels the heartbeat. The phone uses the same UID, so a global
            // stop request here would also end its lease while Maps is still open.
            client.close();
            client = null;
            clearNotice.run();
        }
    }

    boolean isActive() {
        return client != null;
    }

    void reconnect() {
        if (client != null) client.connect();
    }

    @Override public void onDestroy(@NonNull LifecycleOwner owner) {
        close();
    }

    void close() {
        session.getLifecycle().removeObserver(this);
        if (connection != null) connection.removeObserver(this);
        started = false;
        updateClient();
    }
}
