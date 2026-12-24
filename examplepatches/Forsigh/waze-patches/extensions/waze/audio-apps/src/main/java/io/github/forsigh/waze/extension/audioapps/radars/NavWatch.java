package io.github.forsigh.waze.extension.audioapps.radars;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import io.github.forsigh.waze.extension.audioapps.DebugLog;
import io.github.forsigh.waze.extension.audioapps.drive.Drive;

/**
 * Says whether Waze is really navigating, so the camera alerts ({@link Radars}) and the driving
 * assistant ({@link Drive}) go on when Waze leaves the screen, as Waze's own voice does.
 *
 * <p>Two things are needed: Waze's own navigation state, and a route received since it is on. A route
 * alone may be a preview. The mod drops a route the car has left; Waze still navigates then (a detour
 * without network), so that is no end. An end counts after a short wait, since a reroute and the next
 * leg of a trip with stops look like one for a moment. Should the end never come, three hours without
 * the car moving nor a new route from Waze count as one.
 * Whatever stopped it, Waze's next word (navigation on, a route) starts it again.
 */
public final class NavWatch {
    private static final String TAG = "ForsighRoute";
    /** Waze's {@code cn} reasons for a pause between two routes, not an end. */
    private static final int NEW_ROUTE_RECEIVED = 8, NEW_ROUTE_REQUESTED = 9;
    static final long END_GRACE_MS = 15_000;
    static final long REROUTE_GRACE_MS = 120_000;
    /** Longer than a long stop on the way: Waze still navigates then, and says itself when it stops. */
    static final long IDLE_MS = 180 * 60_000L;
    /** More than the noise of a parked car's position (m/s): a traffic jam moves too. */
    private static final float MOVING_MS = 1f;

    // main thread, but for the volatile answer
    private static boolean on;
    /** A route came since the navigation is on. */
    private static boolean routed;
    private static int endReason;
    private static long offAt;
    private static long aliveAt;
    private static volatile boolean navigating;
    private static Handler handler;

    private NavWatch() {
    }

    /**
     * The one rule of both hubs: location stays on while a Waze screen is up on the phone or in the
     * car, or while a navigation is in progress without them. Pure.
     */
    public static boolean keepListening(boolean screenUp, boolean carUp, boolean navigating) {
        return screenUp || carUp || navigating;
    }

    /** True while a navigation is in progress: Waze's state (or the wait after it), a route, a sign of life. Pure. */
    static boolean inProgress(boolean on, long graceLeftMs, boolean hasRoute, long idleMs) {
        return hasRoute && (on || graceLeftMs > 0) && idleMs < IDLE_MS;
    }

    public static boolean navigating() {
        return navigating;
    }

    /** Hook: {@code onNavigationStateChangedJNI(boolean navigating, int reason)}. */
    public static void onNavigationState(final boolean nav, final int reason) {
        post(new Runnable() {
            @Override
            public void run() {
                long now = SystemClock.elapsedRealtime();
                if (nav) {
                    aliveAt = now;
                } else {
                    long end = now + (reason == NEW_ROUTE_RECEIVED || reason == NEW_ROUTE_REQUESTED
                            ? REROUTE_GRACE_MS : END_GRACE_MS);
                    offAt = on ? end : Math.min(offAt, end); // a real end during a reroute counts sooner
                    endReason = reason;
                }
                if (on != nav) routed = false;
                on = nav;
                CHECK.run();
            }
        });
    }

    /** Waze sent a route, or the route was dropped ({@link RouteTracker}). */
    static void onRoute(final boolean received) {
        post(new Runnable() {
            @Override
            public void run() {
                if (received) aliveAt = SystemClock.elapsedRealtime();
                CHECK.run();
            }
        });
    }

    /** Each fix a hub gets. Main thread. */
    public static void onSpeed(float speedMs) {
        // the handler's clock stops while the phone sleeps: a fix is the time to look
        if (navigating && !on && SystemClock.elapsedRealtime() >= offAt) CHECK.run();
        if (speedMs < MOVING_MS) return;
        aliveAt = SystemClock.elapsedRealtime();
        if (on && !navigating) CHECK.run(); // moving again after the long stop
    }

    /** Works the answer out, tells the hubs when it changed, and comes back when time alone may change it. */
    private static final Runnable CHECK = new Runnable() {
        @Override
        public void run() {
            long now = SystemClock.elapsedRealtime();
            long grace = on ? 0 : offAt - now;
            long idle = now - aliveAt;
            if (RouteTracker.active()) routed = true;
            boolean route = RouteTracker.active() || on && routed;
            boolean was = navigating;
            navigating = inProgress(on, grace, route, idle);
            handler.removeCallbacks(this);
            if (navigating) handler.postDelayed(this, on ? IDLE_MS - idle : Math.min(grace, IDLE_MS - idle));
            if (navigating == was) return;
            DebugLog.log(TAG, navigating ? "navigation: in progress" : "navigation: over ("
                    + (!route ? "no route" : idle >= IDLE_MS ? "nothing moved for " + IDLE_MS / 60_000 + " min"
                    : "Waze's reason " + endReason) + ")");
            try {
                Radars.refreshListening();
                Drive.navigationChanged();
            } catch (Throwable t) {
                Log.w(TAG, "navigation change", t);
            }
        }
    };

    private static void post(Runnable task) {
        try {
            main().post(task);
        } catch (Throwable t) {
            Log.w(TAG, "navigation state: " + t);
        }
    }

    private static synchronized Handler main() {
        if (handler == null) handler = new Handler(Looper.getMainLooper());
        return handler;
    }
}
