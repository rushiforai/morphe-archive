package app.nicoid.castmigration;

import android.content.Context;
import android.util.Log;
import com.google.android.gms.cast.CastDevice;
import com.google.android.gms.cast.framework.CastContext;
import com.google.android.gms.cast.framework.CastSession;
import com.google.android.gms.cast.framework.SessionManager;
import java.io.IOException;

public final class NicoidCastServiceConnection implements NicoidCastSession.Listener {
    public interface ServiceCallbacks {
        void onCastReady(String id, CastDevice device, double volume);
        void onCastMessage(String message);
        void onCastDisconnected();
    }

    private final SessionManager manager;
    private final NicoidCastSession session;
    private final ServiceCallbacks target;
    private final NicoidCastRoutes routes;
    private boolean closing;

    private NicoidCastServiceConnection(Context context, ServiceCallbacks target) {
        this.target = target;
        CastContext cast = CastContext.getSharedInstance(context);
        manager = cast.getSessionManager();
        session = new NicoidCastSession(manager, this);
        routes = new NicoidCastRoutes(context, cast, ignored -> {});
    }

    public static NicoidCastServiceConnection create(Context context, ServiceCallbacks target) {
        try {
            return new NicoidCastServiceConnection(context, target);
        } catch (IllegalStateException failure) {
            Log.w("NicoidCast", "Cast initialization failed", failure);
            return null;
        }
    }

    public boolean select(String routeId) {
        if (!routes.canSelect(routeId)) return false;
        session.start(routes.isSelected(routeId));
        if (routes.select(routeId)) return true;
        session.close();
        return false;
    }

    public void send(String channel, String message) {
        if (!NicoidCastOptionsProvider.NAMESPACE.equals(channel)) {
            throw new IllegalArgumentException("Unexpected Cast channel");
        }
        session.send(message);
    }

    public void volume(double value) throws IOException {
        session.setVolume(value);
    }

    public void close() {
        if (closing) return;
        closing = true;
        try {
            session.disconnect();
        } finally {
            session.close();
            routes.close();
        }
    }

    @Override
    public void onReady(String id) {
        if (closing) return;
        CastSession current = manager.getCurrentCastSession();
        if (current != null && current.isConnected() && current.getCastDevice() != null) {
            target.onCastReady(id, current.getCastDevice(), current.getVolume());
        }
    }

    @Override
    public void onSuspended(int reason) {
        // Keep the service available while the framework attempts recovery.
    }

    @Override
    public void onEnded(int reason) {
        if (!closing) target.onCastDisconnected();
    }

    @Override
    public void onError(Exception failure) {
        Log.w("NicoidCast", "Cast operation failed", failure);
    }

    @Override
    public void onMessage(String message) {
        if (!closing) target.onCastMessage(message);
    }
}
