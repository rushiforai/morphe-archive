package app.nicoid.castmigration;

import android.os.Looper;
import com.google.android.gms.cast.framework.CastSession;
import com.google.android.gms.cast.framework.SessionManager;
import com.google.android.gms.cast.framework.SessionManagerListener;
import java.io.IOException;
import java.util.Objects;

/** Adapts the Cast Framework lifecycle to the application's custom message service. */
public final class NicoidCastSession implements AutoCloseable, SessionManagerListener<CastSession> {
    public interface Listener {
        void onReady(String sessionId);
        void onSuspended(int reason);
        void onEnded(int reason);
        void onError(Exception failure);
        void onMessage(String message);
    }

    private final SessionManager manager;
    private final Listener listener;
    private CastSession attached;
    private CastSession observed;
    private boolean started;

    public NicoidCastSession(SessionManager manager, Listener listener) {
        this.manager = Objects.requireNonNull(manager);
        this.listener = Objects.requireNonNull(listener);
    }

    public void start(boolean attachExisting) {
        requireMainThread();
        if (started) return;
        manager.addSessionManagerListener(this, CastSession.class);
        started = true;
        if (attachExisting) attach(manager.getCurrentCastSession());
    }

    public boolean send(String message) {
        requireMainThread();
        CastSession session = attached;
        if (session == null || !session.isConnected()) return false;
        session.sendMessage(NicoidCastOptionsProvider.NAMESPACE, Objects.requireNonNull(message))
            .setResultCallback(result -> {
                if (attached == session && !result.isSuccess()) {
                    listener.onError(new IOException("Cast send status " + result.getStatusCode()));
                }
            });
        return true;
    }

    public boolean setVolume(double volume) throws IOException {
        requireMainThread();
        CastSession session = attached;
        if (session == null || !session.isConnected()) return false;
        if (!Double.isFinite(volume)) throw new IllegalArgumentException("Non-finite Cast volume");
        session.setVolume(Math.max(0, Math.min(1, volume)));
        return true;
    }

    public void disconnect() {
        requireMainThread();
        if (started) manager.endCurrentSession(true);
    }

    @Override
    public void close() {
        requireMainThread();
        if (!started) return;
        started = false;
        observed = null;
        try {
            manager.removeSessionManagerListener(this, CastSession.class);
        } finally {
            detach();
        }
    }

    private void attach(CastSession session) {
        if (!started || session == null || !session.isConnected() || session == attached) return;
        detach();
        observed = session;
        try {
            session.setMessageReceivedCallbacks(NicoidCastOptionsProvider.NAMESPACE,
                (device, channel, message) -> {
                    if (attached == session && NicoidCastOptionsProvider.NAMESPACE.equals(channel)) {
                        listener.onMessage(message);
                    }
                });
            attached = session;
        } catch (IOException | IllegalStateException failure) {
            listener.onError(failure);
            listener.onEnded(-1);
            return;
        }
        listener.onReady(session.getSessionId());
    }

    private void detach() {
        CastSession session = attached;
        attached = null;
        if (session == null) return;
        try {
            session.removeMessageReceivedCallbacks(NicoidCastOptionsProvider.NAMESPACE);
        } catch (IOException | IllegalStateException failure) {
            listener.onError(failure);
        }
    }

    private static void requireMainThread() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            throw new IllegalStateException("Cast calls require the Android main thread");
        }
    }

    @Override
    public void onSessionStarting(CastSession session) {
        if (started) observed = session;
    }

    @Override
    public void onSessionStarted(CastSession session, String sessionId) {
        attach(session);
    }

    @Override
    public void onSessionStartFailed(CastSession session, int error) {
        onConnectionFailure(session, "Cast start status ", error);
    }

    @Override
    public void onSessionEnding(CastSession session) {}

    @Override
    public void onSessionEnded(CastSession session, int error) {
        if (!started || observed != session) return;
        observed = null;
        if (attached == session) detach();
        listener.onEnded(error);
    }

    @Override
    public void onSessionResuming(CastSession session, String sessionId) {
        if (started) observed = session;
    }

    @Override
    public void onSessionResumed(CastSession session, boolean suspended) {
        attach(session);
    }

    @Override
    public void onSessionResumeFailed(CastSession session, int error) {
        onConnectionFailure(session, "Cast resume status ", error);
    }

    private void onConnectionFailure(CastSession session, String operation, int reason) {
        if (!started || observed != session) return;
        listener.onError(new IOException(operation + reason));
        onSessionEnded(session, reason);
    }

    @Override
    public void onSessionSuspended(CastSession session, int reason) {
        if (!started || observed != session) return;
        if (attached == session) detach();
        listener.onSuspended(reason);
    }
}
