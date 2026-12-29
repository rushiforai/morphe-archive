package app.mapsvoice.extension.maps.byd;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import app.mapsvoice.extension.patchlog.PatchLog;

import java.util.Locale;

/**
 * Counts the GPS positions, to know whether "Match the car's GPS rate" helps (owner, 2026-12-28). A line a minute in the log (tag BydGps):
 * what the car gives, and what an app asking at Maps' rate gets. Android leaves out a position that comes sooner than the asked interval
 * less 100 ms after the last one, so the two can differ. Both listeners are passive: they start no GPS and only hear what Maps' requests bring.
 * <p>
 * Once per start, after {@link #TEST_AFTER} minutes with positions, GPS is asked every 100 ms for one minute: does the car give more then?
 * <p>
 * Only while Patch log records: without it nobody reads the lines. Never logs where the car is.
 */
public final class GpsCounter {
    private static final String TAG = "BydGps";
    static final long MINUTE_MS = 60_000, TEST_MS = 100;
    static final int TEST_AFTER = 3;

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static LocationManager manager;
    /** The fastest Maps asked, 0 before (main thread, like everything below). */
    private static long wanted;
    /** What is being counted, 0: not counting. */
    private static long asked;
    private static int minutes;
    private static boolean tested, silent;
    private static Listener test;
    private static Count car, maps, carAll, mapsAll;
    private static Listener carListener, mapsListener;
    private static final Runnable everyMinute = GpsCounter::minute;

    private GpsCounter() {
    }

    /** Positions and the time between them. No Android in here. */
    static final class Count {
        int fixes, gaps, pauses;
        long shortest = Long.MAX_VALUE, longest, sum;
        private long last = -1;

        void add(long ms) {
            fixes++;
            if (last >= 0) {
                long gap = ms - last;
                if (gap <= 10_000) {   // longer: GPS was off or lost, not its rate
                    gaps++;
                    sum += gap;
                    shortest = Math.min(shortest, gap);
                    longest = Math.max(longest, gap);
                    if (gap > 800) pauses++;
                }
            }
            last = ms;
        }

        /** An empty one that goes on from this one's last position. */
        Count next() {
            Count next = new Count();
            next.last = last;
            return next;
        }

        String text() {
            return fixes + (gaps == 0 ? "" : String.format(Locale.US, " (every %d ms, shortest %d, longest %d, over 0.8 s: %d)",
                    sum / gaps, shortest, longest, pauses));
        }
    }

    /** Maps asks for GPS every [ms] (after the patch's change). The fastest request counts: Maps makes slower ones beside it. */
    static void asks(long ms) {
        main.post(() -> {
            try {
                if (wanted != 0 && ms >= wanted) return;
                Context c = BydCar.context();
                if (c == null) return;
                wanted = ms;
                if (PatchLog.isOn(c)) start(ms);
            } catch (Throwable t) {
                Log.w(TAG, "GPS counter not started", t);
            }
        });
    }

    /** The switch in BYD Settings was changed: Maps' next request counts anew. */
    static void again() {
        main.post(() -> wanted = 0);
    }

    /** Patch log's recording was turned on or off. */
    public static void recording(boolean on) {
        main.post(() -> {
            try {
                if (!on) stop();
                else if (asked == 0 && wanted != 0) start(wanted);
            } catch (Throwable t) {
                Log.w(TAG, "GPS counter not " + (on ? "started" : "stopped"), t);
            }
        });
    }

    private static void stop() {
        main.removeCallbacks(everyMinute);
        asked = 0;
        for (Listener l : new Listener[]{carListener, mapsListener, test}) if (l != null) manager.removeUpdates(l);
        carListener = mapsListener = test = null;
    }

    private static void start(long ms) {
        Context c = BydCar.context();
        if (c == null) return;
        boolean first = asked == 0;
        if (manager == null) manager = (LocationManager) c.getSystemService(Context.LOCATION_SERVICE);
        if (manager == null) return;
        if (carListener != null) manager.removeUpdates(carListener);
        if (mapsListener != null) manager.removeUpdates(mapsListener);
        car = new Count();
        maps = new Count();
        carAll = new Count();
        mapsAll = new Count();
        carListener = new Listener() {
            @Override
            void fix(long at) {
                car.add(at);
                carAll.add(at);
            }
        };
        mapsListener = new Listener() {
            @Override
            void fix(long at) {
                maps.add(at);
                mapsAll.add(at);
            }
        };
        manager.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 0L, 0f, carListener, Looper.getMainLooper());
        manager.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, ms, 0f, mapsListener, Looper.getMainLooper());
        asked = ms;
        Log.i(TAG, "GPS counter: started, Maps asks every " + ms + " ms");
        if (first) main.postDelayed(everyMinute, MINUTE_MS);
    }

    private static void minute() {
        try {
            if (car.fixes > 0) {
                minutes++;
                silent = false;
                Log.i(TAG, "GPS counter, 1 min, asked every " + (test != null ? TEST_MS + " ms (speed test; Maps " + asked + " ms)" : asked + " ms")
                        + ": car gave " + car.text() + "; Maps gets " + maps.text());
                Log.i(TAG, "GPS counter, since the start: car gave " + carAll.text() + "; Maps gets " + mapsAll.text());
            } else if (!silent) {
                silent = true;   // once, not every minute in a garage
                Log.i(TAG, "GPS counter: no positions for a minute");
            }
            boolean gps = car.fixes > 0;
            car = car.next();
            maps = maps.next();
            if (test != null) {
                manager.removeUpdates(test);
                test = null;
                Log.i(TAG, "GPS speed test: done");
            } else if (!tested && gps && minutes >= TEST_AFTER) {
                tested = true;
                Listener asks = new Listener() {
                };
                manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, TEST_MS, 0f, asks, Looper.getMainLooper());
                test = asks;
                Log.i(TAG, "GPS speed test: asking every " + TEST_MS + " ms for a minute");
            }
        } catch (Throwable t) {
            Log.w(TAG, "GPS counter", t);
        }
        main.postDelayed(everyMinute, MINUTE_MS);
    }

    private abstract static class Listener implements LocationListener {
        void fix(long at) {
        }

        @Override
        public void onLocationChanged(Location location) {
            if (location != null && LocationManager.GPS_PROVIDER.equals(location.getProvider())) fix(location.getElapsedRealtimeNanos() / 1_000_000L);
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
    }
}
