package org.ungoogled.ui;

import android.util.Log;

/**
 * Dispatches Maps' live guided route updates to independent consumers (Android Auto and TurnPreview)
 * without coupling TurnPreview to Android Auto's Car App Library classes.
 *
 * <p>Turn preview replays the retained route when it attaches; {@code publish()} and the replay
 * snapshot share one monotonically increasing sequence number handed out under ROUTE_LOCK, so a
 * stale replay can never overwrite a newer publish (for example a navigation end).
 */
public final class GuidanceBus {
    private static final String TAG = "UA-GUIDANCE";

    public interface Listener {
        void onGuidedRoute(Object guidedRoute);
    }

    interface SequencedListener {
        void onGuidedRoute(Object guidedRoute, long seq);
    }

    private static volatile Listener carListener;
    private static volatile SequencedListener turnPreviewListener;
    private static Object lastRoute;
    private static long lastRouteSeq;
    private static long nextSeq;
    private static final Object ROUTE_LOCK = new Object();
    private static volatile boolean retainLastRoute;

    private GuidanceBus() { }

    /** Called by Maps' guidance state publisher. */
    public static void publish(Object guidedRoute) {
        long seq;
        SequencedListener tp;
        synchronized (ROUTE_LOCK) {
            seq = ++nextSeq;
            lastRoute = (guidedRoute != null && retainLastRoute) ? guidedRoute : null;
            lastRouteSeq = seq;
            tp = turnPreviewListener;
        }
        dispatch(carListener, guidedRoute);
        dispatchSequenced(tp, guidedRoute, seq);
        if (Shapes.mobileSpeedCamerasPatched()) {
            MobileSpeedCameras.onCarGuidanceActive(guidedRoute != null);
        }
    }

    /** Enables or disables retaining the latest guided route for late TurnPreview attachment. */
    public static void setRetainLastRoute(boolean retain) {
        synchronized (ROUTE_LOCK) {
            retainLastRoute = retain;
            if (!retain) {
                lastRoute = null;
            }
        }
    }

    public static void setCarListener(Listener listener) {
        carListener = listener;
    }

    public static void setTurnPreviewListener(SequencedListener listener) {
        Object route;
        long seq;
        synchronized (ROUTE_LOCK) {
            turnPreviewListener = listener;
            route = lastRoute;
            seq = lastRouteSeq;
        }
        if (listener != null && seq > 0L) {
            dispatchSequenced(listener, route, seq);
        }
    }

    /** Replays the retained route to the attached turn preview listener with its publish sequence. */
    static void replayTurnPreview(SequencedListener listener) {
        if (listener == null) return;
        Object route;
        long seq;
        synchronized (ROUTE_LOCK) {
            if (turnPreviewListener != listener || lastRouteSeq <= 0L) return;
            route = lastRoute;
            seq = lastRouteSeq;
        }
        dispatchSequenced(listener, route, seq);
    }

    public static void clearTurnPreviewListener(SequencedListener listener) {
        synchronized (ROUTE_LOCK) {
            if (turnPreviewListener == listener) {
                turnPreviewListener = null;
            }
        }
    }

    /** Drops the retained route once Maps reports it ended, without touching a newer route. */
    static void clearLastRouteIfSame(Object expectedRoute) {
        if (expectedRoute == null) return;
        synchronized (ROUTE_LOCK) {
            if (lastRoute == expectedRoute) {
                lastRoute = null;
            }
        }
    }

    private static void dispatch(Listener listener, Object guidedRoute) {
        if (listener == null) return;
        try {
            listener.onGuidedRoute(guidedRoute);
        } catch (RuntimeException | LinkageError e) {
            Log.w(TAG, "Guidance listener failed", e);
        }
    }

    private static void dispatchSequenced(SequencedListener listener, Object guidedRoute, long seq) {
        if (listener == null) return;
        try {
            listener.onGuidedRoute(guidedRoute, seq);
        } catch (RuntimeException | LinkageError e) {
            Log.w(TAG, "Guidance listener failed", e);
        }
    }
}
