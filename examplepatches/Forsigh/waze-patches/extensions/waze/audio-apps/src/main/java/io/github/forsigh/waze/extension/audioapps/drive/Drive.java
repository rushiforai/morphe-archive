package io.github.forsigh.waze.extension.audioapps.drive;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import io.github.forsigh.waze.extension.audioapps.DebugLog;
import io.github.forsigh.waze.extension.audioapps.radars.NavWatch;
import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * The driving assistant's hub: one location stream (while a Waze screen, phone or car, is up or a
 * navigation is in progress, and a feature needs it), Waze's route, and a one-second tick. Each feature
 * is a small class fed from here; none of them may throw into Waze (every call is guarded).
 *
 * <p>Threads: location, route and tick run on the main thread; network work goes to {@link #io}.
 */
public final class Drive {
    static final String TAG = "ForsighDrive";
    static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ForsighDrive-io");
            t.setDaemon(true);
            return t;
        }
    });
    private static final ExecutorService FAST_IO = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ForsighDrive-ui");
            t.setDaemon(true);
            return t;
        }
    });

    private static final long PAUSE_DEBOUNCE_MS = 1500;
    private static boolean started;
    private static boolean carUp;
    private static Activity resumed;
    private static volatile Activity topActivity;
    private static LocationListener listener;
    /** A navigation goes on with no Waze screen, phone or car. */
    private static boolean background;

    /** The newest real fix, its speed (m/s) and heading. */
    static volatile Location fix;
    static volatile float speedMs;
    static volatile float bearing = Float.NaN;
    static volatile boolean moving;
    /** Where the car is on Waze's route (null: no route, or off it). */
    static volatile RouteTracker.Fit onRoute;
    static volatile RouteTracker.Route route;
    private static int offRouteFixes;
    /** True while the position is estimated (GPS lost in a tunnel). */
    static volatile boolean estimated;

    private Drive() {
    }

    static Context app() {
        try {
            Object a = Class.forName("android.app.AppGlobals").getMethod("getInitialApplication").invoke(null);
            return a instanceof Context ? (Context) a : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static void io(Runnable task) {
        try {
            IO.execute(task);
        } catch (Throwable t) {
            Log.w(TAG, "io: " + t);
        }
    }

    /** Interactive network/geocoder lane: never waits behind large background downloads. */
    static void fastIo(Runnable task) {
        try {
            FAST_IO.execute(task);
        } catch (Throwable t) {
            Log.w(TAG, "fastIo: " + t);
        }
    }

    static void log(String line) {
        DebugLog.log(TAG, line);
    }

    // region lifecycle

    /** Hook, MainActivity.onCreate: watches Waze's screens from now on. Safe to call again. */
    public static void startNow() {
        final Context context = app();
        if (context == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                start(context);
            }
        });
    }

    private static void start(Context context) {
        if (started) return;
        started = true;
        DebugLog.init(context);
        try {
            ((Application) context.getApplicationContext()).registerActivityLifecycleCallbacks(LIFECYCLE);
            Activity up = RadarApi.foreground();
            if (up != null) LIFECYCLE.onActivityResumed(up);
        } catch (Throwable t) {
            Log.w(TAG, "start: " + t);
        }
        Stats.load();
        Stops.restore();
        MAIN.postDelayed(TICK, 1000);
        log("driving assistant up");
    }

    /** The car session started (called by the car card): the hub runs without the phone screen. */
    public static void carStarted() {
        Context context = app();
        if (context == null) return;
        start(context);
        carUp = true;
        refreshListening();
    }

    public static void carEnded() {
        carUp = false;
        refreshListening();
        guard("walk", new Runnable() {
            @Override
            public void run() {
                WalkEnd.onCarEnded();
            }
        });
    }

    private static final Runnable PAUSE_STOP = new Runnable() {
        @Override
        public void run() {
            if (topActivity == null && !carUp) refreshListening();
        }
    };

    private static final Application.ActivityLifecycleCallbacks LIFECYCLE = new Application.ActivityLifecycleCallbacks() {
        @Override
        public void onActivityResumed(Activity activity) {
            MAIN.removeCallbacks(PAUSE_STOP);
            topActivity = activity;
            if (ownScreen(activity)) return;
            resumed = activity;
            refreshListening();
            if (Hud.isMapActivity(activity.getClass().getName())) Hud.attach(activity);
            else Hud.detach();
        }

        @Override
        public void onActivityPaused(Activity activity) {
            // Picture-in-Picture pauses the screen but the driver still drives with it: keep going.
            if (activity.isInPictureInPictureMode()) return;
            leave(activity);
        }

        private void leave(Activity activity) {
            if (resumed == activity) {
                Hud.detach();
                Routes.dismiss();
                Stats.flush();
                resumed = null;
            }
            if (topActivity == activity) {
                topActivity = null;
                MAIN.removeCallbacks(PAUSE_STOP);
                MAIN.postDelayed(PAUSE_STOP, PAUSE_DEBOUNCE_MS);
            }
        }

        @Override
        public void onActivityCreated(Activity a, Bundle b) {
        }

        @Override
        public void onActivityStarted(Activity a) {
        }

        @Override
        public void onActivityStopped(Activity a) {
            leave(a); // the PiP window was closed: what a pause would have stopped stops now
        }

        @Override
        public void onActivitySaveInstanceState(Activity a, Bundle b) {
        }

        @Override
        public void onActivityDestroyed(Activity a) {
        }
    };

    /** Thread-safe check for whether a Waze phone activity is currently in the foreground. */
    public static boolean hasScreen() {
        Activity a = topActivity;
        return a != null && !a.isFinishing() && !a.isDestroyed();
    }

    static boolean ownScreen(Activity activity) {
        return activity.getClass().getName().startsWith("io.github.forsigh.");
    }

    /** The Waze screen in front (not ours), or null. */
    static Activity screen() {
        return resumed;
    }

    static boolean carUp() {
        return carUp;
    }

    /** A setting changed in the panel. */
    static void configChanged(String key) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                refreshListening();
                if (DriveConfig.CONVOY.equals(key) || DriveConfig.CONVOY_CODE.equals(key)) Convoy.configChanged();
                if (DriveConfig.JAM_SPEED.equals(key) || DriveConfig.POLICE_CHECK.equals(key)) Events.refreshMap();
                if (DriveConfig.FUEL_ON.equals(key) || DriveConfig.FUEL_TYPE.equals(key)
                        || DriveConfig.FUEL_TANK.equals(key) || DriveConfig.FUEL_L100.equals(key)) {
                    Fuel.configChanged();
                }
                if (!DriveConfig.on(DriveConfig.SECTION)) Hud.clear("section");
                if (DriveConfig.LONG_TRIP.equals(key) || DriveConfig.LONG_TRIP_MIN_KM.equals(key)) {
                    LongTrip.configChanged(route);
                }
                if (DriveConfig.TUNNEL.equals(key)) {
                    Tunnel.stop();
                    Context context = app();
                    if (listener != null && context != null) Tunnel.start(context);
                }
            }
        });
    }

    private static void refreshListening() {
        Context context = app();
        if (context == null) return;
        boolean active = NavWatch.keepListening(topActivity != null, carUp, started && NavWatch.navigating());
        // ghost mode promises that no position is sent in the background
        Convoy.onActive(active && (topActivity != null || carUp || !DriveConfig.on(DriveConfig.GHOST)));
        boolean want = active && DriveConfig.anyLive();
        if (want) listen(context);
        else unlisten(context);
        boolean bg = want && topActivity == null && !carUp;
        if (bg == background) return;
        background = bg;
        if (bg) {
            if (!Tunnel.active()) Tunnel.stop(); // no gyroscope: the route gives the heading
            log("background: going on, navigation in progress");
        } else {
            if (want) Tunnel.start(context);
            else Stats.flush();
            log("background: over, " + (want ? "Waze is back" : "location off"));
        }
    }

    /** {@link NavWatch}: a navigation started or ended. Main thread. */
    public static void navigationChanged() {
        if (started) refreshListening();
    }

    @SuppressLint("MissingPermission")
    private static void listen(Context context) {
        if (listener != null) return;
        LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) return;
        listener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                onFix(location);
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {
            }

            @Override
            public void onProviderEnabled(String provider) {
            }

            @Override
            public void onProviderDisabled(String provider) {
            }
        };
        String provider = lm.getAllProviders().contains(LocationManager.GPS_PROVIDER)
                ? LocationManager.GPS_PROVIDER : "fused";
        try {
            lm.requestLocationUpdates(provider, 1000, 0, listener, Looper.getMainLooper());
            log("location on (" + provider + ")");
            Tunnel.start(context);
        } catch (Throwable t) {
            listener = null;
            Log.w(TAG, "no location: " + t);
        }
    }

    private static void unlisten(Context context) {
        if (listener == null) return;
        try {
            ((LocationManager) context.getSystemService(Context.LOCATION_SERVICE)).removeUpdates(listener);
        } catch (Throwable ignored) {
        }
        listener = null;
        Tunnel.stop();
        log("location off");
    }

    // endregion

    // region fixes

    private static void onFix(Location f) {
        Location prev = fix;
        if (prev != null && !estimated && f.getTime() <= prev.getTime()) return;
        if (f.hasAccuracy() && f.getAccuracy() > 80) return;
        float sp = f.hasSpeed() ? Math.max(0f, f.getSpeed()) : 0f;
        if (!f.hasSpeed() && prev != null) {
            long dt = f.getTime() - prev.getTime();
            if (dt > 500 && dt < 5000) sp = prev.distanceTo(f) * 1000f / dt;
        }
        float b;
        boolean mv;
        if (f.hasBearing() && sp > 2) {
            b = f.getBearing();
            mv = true;
        } else if (prev != null && prev.distanceTo(f) > 5) {
            b = prev.bearingTo(f);
            mv = true;
        } else {
            b = bearing;
            mv = false;
        }
        fix = f;
        speedMs = sp;
        bearing = b;
        moving = mv;
        boolean tunnelOver = estimated;
        estimated = false;
        NavWatch.onSpeed(sp);
        dispatch(f, prev, sp, b, mv, false);
        if (tunnelOver && background) Tunnel.stop(); // the gyroscope kept for the estimate
    }

    /** A dead-reckoned position from {@link Tunnel}: the features keep running, no new real fix. */
    static void onEstimated(Location f, float sp, float b) {
        Location prev = fix;
        fix = f;
        speedMs = sp;
        bearing = b;
        moving = sp > 1;
        estimated = true;
        dispatch(f, prev, sp, b, moving, true);
    }

    private static void dispatch(final Location f, final Location prev, final float sp, final float b,
                                 final boolean mv, final boolean est) {
        final RouteTracker.Route r = RouteTracker.current();
        route = r;
        RouteTracker.Fit me = null;
        if (r != null && r.size() >= 2) {
            double acc = f.hasAccuracy() ? f.getAccuracy() : 10;
            double maxLat = Math.max(40, Math.min(70, acc * 2.5));
            me = est ? RouteTracker.locateReadOnly(r, f.getLatitude(), f.getLongitude(), b, maxLat)
                    : RouteTracker.locate(r, f.getLatitude(), f.getLongitude(), b, maxLat);
            if (me == null && mv && !est && ++offRouteFixes >= 90) {
                offRouteFixes = 0;
                log("route: left for 90 fixes, considered finished");
                RouteTracker.clear();
                route = null;
            } else if (me != null) {
                offRouteFixes = 0;
            }
        }
        onRoute = me;
        if (!est) Tunnel.onRealFix(f, sp, b);
        final RouteTracker.Fit at = me;
        final int kmh = Math.round(sp * 3.6f);
        guard("stats", new Runnable() {
            @Override
            public void run() {
                if (!est) Stats.onFix(f, prev, sp);
            }
        });
        guard("events", new Runnable() {
            @Override
            public void run() {
                Events.onFix(r, at);
            }
        });
        guard("sections", new Runnable() {
            @Override
            public void run() {
                Sections.onFix(f, r, at, sp, b, mv);
            }
        });
        guard("trip", new Runnable() {
            @Override
            public void run() {
                LongTrip.onFix(r, at);
            }
        });
        guard("weather", new Runnable() {
            @Override
            public void run() {
                Weather.onFix(r, at, f);
            }
        });
        guard("fuel", new Runnable() {
            @Override
            public void run() {
                Fuel.onFix(r, at, f);
            }
        });
        guard("stops", new Runnable() {
            @Override
            public void run() {
                Stops.onFix(f, sp);
            }
        });
        guard("walk", new Runnable() {
            @Override
            public void run() {
                WalkEnd.onFix(r, f, sp);
            }
        });
        guard("convoy", new Runnable() {
            @Override
            public void run() {
                Convoy.onFix(f, sp, b);
            }
        });
    }

    /** Waze's route changed (a new trip, a reroute) or ended (null). */
    public static void onRoute(final RouteTracker.Route r) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                route = r;
                offRouteFixes = 0;
                guard("route-weather", new Runnable() {
                    @Override
                    public void run() {
                        Weather.onRoute(r);
                    }
                });
                guard("route-trip", new Runnable() {
                    @Override
                    public void run() {
                        LongTrip.onRoute(r);
                    }
                });
                guard("route-fuel", new Runnable() {
                    @Override
                    public void run() {
                        Fuel.onRoute(r);
                        FuelSearch.onRoute(r);
                    }
                });
                guard("route-walk", new Runnable() {
                    @Override
                    public void run() {
                        WalkEnd.onRoute(r);
                    }
                });
                guard("route-stats", new Runnable() {
                    @Override
                    public void run() {
                        Stats.onRoute(r);
                    }
                });
                guard("route-stops", new Runnable() {
                    @Override
                    public void run() {
                        Stops.onRoute(r);
                    }
                });
                if (r == null) Events.clear();
            }
        });
    }

    /** Called when Radarbot's merged camera table finishes loading or rebuilding. */
    public static void onCamerasUpdated() {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                guard("cameras-updated", new Runnable() {
                    @Override
                    public void run() {
                        Events.onCamerasUpdated();
                    }
                });
            }
        });
    }

    /** Called from Waze's banner arbiter when a live police alert is evaluated (free drive or route). */
    public static void onLivePolice(final int distanceM, final long reportId, final long subType, final int thumbsUp) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                guard("live-police", new Runnable() {
                    @Override
                    public void run() {
                        Events.onLivePolice(distanceM, reportId, subType, thumbsUp);
                    }
                });
            }
        });
    }

    static void guard(String what, Runnable task) {
        try {
            task.run();
        } catch (Throwable t) {
            Log.w(TAG, what + " failed", t);
        }
    }

    private static final Runnable TICK = new Runnable() {
        @Override
        public void run() {
            guard("tunnel", new Runnable() {
                @Override
                public void run() {
                    Tunnel.tick();
                }
            });
            guard("hud", new Runnable() {
                @Override
                public void run() {
                    Hud.tick();
                }
            });
            guard("convoy-tick", new Runnable() {
                @Override
                public void run() {
                    Convoy.tick();
                }
            });
            MAIN.postDelayed(this, 1000);
        }
    };

    /** Speed in km/h of the newest fix (raw GPS). */
    static int kmh() {
        return Math.round(speedMs * 3.6f);
    }

    /** Milliseconds on the boot clock, for timers that must not jump with the wall clock. */
    static long now() {
        return SystemClock.elapsedRealtime();
    }

    // endregion
}
