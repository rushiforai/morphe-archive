package app.nicoid.castmigration;

import android.os.Looper;
import com.google.android.gms.cast.Cast;
import com.google.android.gms.cast.framework.CastSession;
import com.google.android.gms.cast.framework.SessionManager;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.Status;
import java.io.IOException;
import java.util.Objects;

/** Public API surface for the existing custom receiver's message channel. */
public final class CastSessionChannel {
    private final SessionManager sessions;
    private final String namespace;
    private CastSession observed;

    public CastSessionChannel(SessionManager sessions, String namespace) {
        this.sessions = Objects.requireNonNull(sessions);
        this.namespace = Objects.requireNonNull(namespace);
    }

    public void observe(Cast.MessageReceivedCallback callback) throws IOException {
        CastSession session = connected();
        Objects.requireNonNull(callback);
        if (observed != session) clearObserver();
        session.setMessageReceivedCallbacks(namespace, callback);
        observed = session;
    }

    public PendingResult<Status> send(String message) {
        return connected().sendMessage(namespace, Objects.requireNonNull(message));
    }

    public void setVolume(double volume) throws IOException {
        connected().setVolume(volume);
    }

    public void clearObserver() throws IOException {
        requireMainThread();
        CastSession session = observed;
        if (session != null && session.isConnected()) session.removeMessageReceivedCallbacks(namespace);
        observed = null;
    }

    private CastSession connected() {
        requireMainThread();
        CastSession session = sessions.getCurrentCastSession();
        if (session == null || !session.isConnected()) throw new IllegalStateException("No connected Cast session");
        return session;
    }

    private static void requireMainThread() {
        if (Looper.myLooper() != Looper.getMainLooper()) throw new IllegalStateException("Cast methods require the main thread");
    }
}
