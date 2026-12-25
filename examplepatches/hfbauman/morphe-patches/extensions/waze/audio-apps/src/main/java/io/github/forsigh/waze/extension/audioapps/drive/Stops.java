package io.github.forsigh.waze.extension.audioapps.drive;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;

/**
 * Several stops on one Waze trip.
 *
 * <p>Waze guides to one stop at a time (one native waypoint, then the destination). The assistant
 * keeps the other stops in a queue and hands the next one to Waze as soon as Waze reports its stop
 * done, so the driver stays on a single trip to the same destination:
 *
 * <ul>
 *   <li>Adding a stop the Waze way (search, "Add a stop", the stop categories, Android Auto) while
 *   Waze already has one puts the new place in the queue instead of replacing Waze's stop; the
 *   queue keeps the shortest order (cheapest insertion, straight-line distances).</li>
 *   <li>{@code onWaypointPositionChangedJNI} tells when Waze's stop is reached or removed: the next
 *   queued stop becomes Waze's stop. A car that stopped next to the stop and drove off also counts,
 *   in case Waze says nothing.</li>
 *   <li>A trip planned in {@link StopsActivity} starts as one drive to its last stop with the others
 *   chained in front of it (or, during a drive, in front of the current destination).</li>
 * </ul>
 *
 * <p>The planned list ({@link DriveConfig#STOPS}) and the live queue ({@link DriveConfig#STOPS_QUEUE})
 * are separate, so a plan made before leaving never mixes with the stops of another drive.
 */
public final class Stops {
    static final int NEAR_M = 120;
    static final int LEFT_M = 400;
    private static final long PUSH_DELAY_MS = 4000;
    private static final long NAV_START_DELAY_MS = 3000;
    /** Waze opens a waze:// link on its own pace (screen, route): its drive start may come late. */
    private static final long FALLBACK_GRACE_MS = 15_000;
    private static final long TRIP_START_GRACE_MS = 15_000;
    /** A stop goes before Waze's current stop only when that saves this much driving. */
    static final double REPLACE_GAIN_M = 1000;
    private static final String WIDGET_TAG = "forsigh_stops_bar";
    private static final String WAYPOINT_POSITION = "com.waze.jni.protos.navigate.WaypointPosition";

    static final class Stop {
        String name;
        double lat, lon;

        Stop(String name, double lat, double lon) {
            this.name = name;
            this.lat = lat;
            this.lon = lon;
        }
    }

    /** Planned before leaving, edited in {@link StopsActivity}. */
    private static final List<Stop> PLAN = new ArrayList<>();
    /** Stops of the current drive not handed to Waze yet, in visiting order. */
    private static final List<Stop> QUEUE = new ArrayList<>();
    private static boolean restored;

    /** The stop Waze guides to now (its native waypoint), or null. Main thread writes. */
    private static volatile Stop current;
    private static volatile boolean nearCurrent;
    /** The car drove away from Waze's stop but Waze still holds it: a new stop would only bring its "one stop max" question. */
    private static volatile boolean skippedHeld;
    private static volatile boolean navigating;
    private static volatile boolean navKnown;
    private static long ownFallbackAt = -FALLBACK_GRACE_MS;
    private static long ownTripStartAt = -TRIP_START_GRACE_MS;
    /** Waze's route when its navigation went off: the end of the drive clears only that one. */
    private static RouteTracker.Route routeAtEnd;
    /** A radar fix older than this is not taken for the car's place. */
    private static final long FIX_MAX_AGE_MS = 120_000;
    private static final long SETTLE_MS = 5000;
    private static volatile long pushedAt = -SETTLE_MS;

    /**
     * The drive's real destination while Waze is guided leg by leg (Waze's destination is then the
     * next queued stop, so its whole route goes through the chosen stops), or null.
     */
    private static volatile Stop finalDest;
    private static final String FINAL_KEY = "drv_stops_final";
    /** After a retarget, Waze's new drive is awaited this long before the next stop is handed over. */
    private static final long RETARGET_WAIT_MS = 12_000;
    /** A retarget Waze did not take is not tried again for this long (the stop is handed over anyway). */
    private static final long RETARGET_GUARD_MS = 60_000;
    private static long retargetAt = -RETARGET_GUARD_MS;
    private static String retargetKey = "";

    /** Places picked in Waze lately, to name Waze's stop when it reports only a position. */
    private static final List<Stop> RECENT = new ArrayList<>();
    private static final String RECENT_KEY = "drv_stops_recent";

    /** Candidate stop captured when Waze checks whether a waypoint can be added. */
    private static volatile Stop pendingCandidate;
    private static volatile long pendingAt;

    private static WeakReference<LinearLayout> widget;
    private static Method parseWaypoint, hasPosition, getPosition, getLat, getLon;

    private Stops() {
    }

    // region storage

    static synchronized void restore() {
        restored = true;
        read(DriveConfig.STOPS, PLAN);
        read(DriveConfig.STOPS_QUEUE, QUEUE);
        List<Stop> fin = new ArrayList<>();
        read(FINAL_KEY, fin);
        finalDest = fin.isEmpty() ? null : fin.get(0);
        synchronized (RECENT) {
            read(RECENT_KEY, RECENT); // the names of Waze's stops survive a Waze restart
        }
        // A killed/force-stopped session leaves STOPS_ACTIVE=true with no active drive: reset cleanly.
        if (DriveConfig.on(DriveConfig.STOPS_ACTIVE) && !navigating()) {
            DriveConfig.set(DriveConfig.STOPS_ACTIVE, false);
            QUEUE.clear();
            write(DriveConfig.STOPS_QUEUE, QUEUE);
            saveFinal(null);
        }
        refreshMap();
    }

    private static void read(String key, List<Stop> into) {
        into.clear();
        try {
            String json = DriveConfig.text(key);
            JSONArray a = new JSONArray(json.isEmpty() ? "[]" : json);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                into.add(new Stop(o.optString("n"), o.optDouble("la"), o.optDouble("lo")));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void write(String key, List<Stop> stops) {
        JSONArray a = new JSONArray();
        try {
            for (Stop s : stops) a.put(new JSONObject().put("n", s.name).put("la", s.lat).put("lo", s.lon));
        } catch (Throwable ignored) {
        }
        DriveConfig.set(key, a.toString());
    }

    private static void ensure() {
        if (!restored) restore();
    }

    /** The planned stops (copy). */
    static synchronized List<Stop> plan() {
        ensure();
        return new ArrayList<>(PLAN);
    }

    static synchronized void savePlan(List<Stop> stops) {
        ensure();
        PLAN.clear();
        PLAN.addAll(stops);
        write(DriveConfig.STOPS, PLAN);
        refreshMap();
    }

    /** The stops still to come after Waze's current stop (copy). */
    static synchronized List<Stop> queue() {
        ensure();
        return new ArrayList<>(QUEUE);
    }

    static synchronized void saveQueue(List<Stop> stops) {
        ensure();
        QUEUE.clear();
        QUEUE.addAll(stops);
        write(DriveConfig.STOPS_QUEUE, QUEUE);
        refreshWidget();
    }

    static Stop current() {
        return current;
    }

    private static void saveFinal(Stop s) {
        finalDest = s;
        List<Stop> l = new ArrayList<>();
        if (s != null) l.add(s);
        write(FINAL_KEY, l);
    }

    /** True while the drive is guided leg by leg through queued stops to {@link #finalDest}. */
    static boolean chaining() {
        return finalDest != null && guiding();
    }

    /** Remembers Waze's destination as the drive's real one before stops start to move it. */
    private static void captureFinal() {
        if (finalDest != null) return;
        double[] e = DriveNav.currentDestination();
        String name = DriveNav.currentDestinationName();
        if (e == null) {
            RouteTracker.Route r = Drive.route;
            if (r == null || r.size() < 2) return;
            e = new double[] {r.lat[r.size() - 1], r.lon[r.size() - 1]};
        }
        if (name == null || name.trim().isEmpty()) name = T.t("Destination");
        saveFinal(new Stop(name, e[0], e[1]));
        Drive.log("stops: destination kept for the stops: '" + name + "'");
    }

    /**
     * Makes Waze's destination the next stop after Waze's own (or the real destination), so Waze's
     * route goes through the chosen stops instead of its own way to the destination. Main thread.
     */
    private static void sync() {
        if (!navigating() || !guiding()) return;
        if (current == null) {
            PUSH.run();
            return;
        }
        Stop fin = finalDest;
        if (fin == null) return;
        List<Stop> q = queue();
        Stop want = q.isEmpty() ? fin : q.get(0);
        double[] end = DriveNav.currentDestination();
        if (end == null || dist(end[0], end[1], want.lat, want.lon) <= 300) return;
        // Waze's stop goes back in front of the queue: the drive restarts to the right end, then gets it again
        q.add(0, current);
        current = null;
        nearCurrent = false;
        saveQueue(q);
        PUSH.run();
    }

    /**
     * Before {@code next} goes to Waze with {@code rest} after it: Waze's destination must be the
     * first of {@code rest} (the real destination when none). True when the handover must wait for
     * Waze's new drive. Main thread.
     */
    private static boolean holdForDestination(List<Stop> rest) {
        Stop fin = finalDest;
        if (fin == null) return false;
        Stop want = rest.isEmpty() ? fin : rest.get(0);
        double[] end = DriveNav.currentDestination();
        if (end == null || dist(end[0], end[1], want.lat, want.lon) <= 300) return false;
        String key = String.format(java.util.Locale.ROOT, "%.4f,%.4f", want.lat, want.lon);
        long now = Drive.now();
        if (key.equals(retargetKey)) {
            if (now - retargetAt < RETARGET_WAIT_MS) {
                schedulePush(1500);
                return true;
            }
            if (now - retargetAt < RETARGET_GUARD_MS) return false; // Waze kept its end: hand the stop over anyway
        }
        retargetKey = key;
        retargetAt = now;
        ownTripStartAt = now; // the restart is not the end of the drive
        if (!DriveNav.restart(want.lat, want.lon, want.name)) return false;
        Drive.log("stops: Waze's destination moved to '" + want.name + "' (next leg)");
        schedulePush(NAV_START_DELAY_MS + 1500);
        return true;
    }

    static boolean guiding() {
        return DriveConfig.on(DriveConfig.STOPS_ACTIVE);
    }

    /** True when the stops screen should show the live trip rather than the pre-departure plan. Pure. */
    static boolean isLiveMode(boolean guiding, boolean navigating) {
        return guiding && navigating;
    }

    /** Waze is guiding a drive now (its own state; the route is the fallback before the first report). */
    static boolean navigating() {
        return navKnown ? navigating : Drive.route != null;
    }

    // endregion

    // region trip

    /**
     * Starts the planned stops as one trip. During a drive the stops go in front of the current
     * destination; otherwise the last stop becomes the destination. Main thread.
     */
    static void startTrip(Context context, List<Stop> stops) {
        ensure();
        if (stops == null || stops.isEmpty()) return;
        List<Stop> list = new ArrayList<>(stops);
        savePlan(new ArrayList<Stop>());
        if (navigating()) {
            captureFinal();
            DriveConfig.set(DriveConfig.STOPS_ACTIVE, true);
            List<Stop> q = queue();
            q.addAll(list);
            saveQueue(q);
            sync();
            Drive.log("stops: " + list.size() + " stop(s) added to the current drive");
            String queued = T.f("Queued stops (%1$d)", queue().size() + (current != null ? 1 : 0));
            Hud.set("stops", queued, Hud.GREEN, 45, 6000);
            CarNotice.show(T.t("Stops"), queued, 6000); // the car screen too: no 'next stop' notice follows
            return;
        }
        Stop destination = list.remove(list.size() - 1);
        saveQueue(list);
        saveFinal(list.isEmpty() ? null : destination);
        current = null;
        DriveConfig.set(DriveConfig.STOPS_ACTIVE, !list.isEmpty());
        Drive.MAIN.removeCallbacks(ENDED);
        ownTripStartAt = Drive.now();
        if (!DriveNav.navigate(context, destination.lat, destination.lon, destination.name)) {
            ownFallbackAt = Drive.now();
        }
        Drive.log("stops: trip to '" + destination.name + "' with " + list.size() + " stop(s) on the way");
    }

    /** Ends the guidance: the stops left are dropped (the drive they belonged to is over). */
    static void finish(String why) {
        if (guiding() || !queue().isEmpty()) Drive.log("stops: guidance over (" + why + ")");
        DriveConfig.set(DriveConfig.STOPS_ACTIVE, false);
        skippedHeld = false;
        saveQueue(new ArrayList<Stop>());
        saveFinal(null);
        Drive.MAIN.removeCallbacks(PUSH);
        Hud.clear("stops");
    }

    /** Waze has no stop any more (a new drive replaced the old one). Main thread. */
    private static void dropCurrent() {
        current = null;
        nearCurrent = false;
        skippedHeld = false;
        refreshWidget();
    }

    /**
     * Adds a stop to the current drive in the shortest order. With no Waze stop it becomes Waze's
     * stop; otherwise it joins the queue (or takes Waze's place when it clearly comes first, Waze's
     * stop then going back to the queue). Outside a drive it goes into the plan. Main thread.
     */
    static void addStop(Stop s, boolean quiet) {
        ensure();
        if (s == null) return;
        if (!navigating()) {
            List<Stop> p = plan();
            if (isDuplicate(s, null, p)) {
                Drive.log("stops: '" + s.name + "' already in the plan, ignored");
                return;
            }
            remember(s);
            p.add(s);
            savePlan(p);
            if (!quiet) Hud.set("stops", T.f("Stop added: %1$s (%2$d queued)", s.name, p.size()), Hud.GREEN, 45, 6000);
            return;
        }
        Stop now = current;
        List<Stop> q = queue();
        if (isDuplicate(s, now, q)) {
            Drive.log("stops: '" + s.name + "' already in the stops, ignored");
            return;
        }
        remember(s);
        captureFinal();
        DriveConfig.set(DriveConfig.STOPS_ACTIVE, true);
        // the car's place from a fresh fix only: an old one (GPS no longer listened to) is a wrong place
        Location f = Drive.fix;
        if (f != null && !recentFix(fixAgeMs(f))) f = null;
        if (f == null) {
            Location rf = RadarApi.lastFix();
            if (rf != null && recentFix(fixAgeMs(rf))) f = rf;
        }
        double la, lo;
        RouteTracker.Route rt = Drive.route;
        RouteTracker.Fit fit = Drive.onRoute;
        if (f != null) {
            la = f.getLatitude();
            lo = f.getLongitude();
        } else if (rt != null && rt.size() >= 2 && fit != null) {
            // the car's last place on this drive's route (a long tunnel keeps the GPS silent)
            double[] p = RouteTracker.pointAt(rt, fit.along);
            la = p[0];
            lo = p[1];
        } else if (rt != null && rt.size() >= 1) {
            la = rt.lat[0];
            lo = rt.lon[0];
        } else {
            la = Double.NaN;
            lo = Double.NaN;
        }
        double[] end = destination();
        if (now == null) {
            // Waze has no stop yet: hand it straight over when the queue is empty, else order and push first
            q.add(q.isEmpty() ? 0 : bestInsert(q, s, la, lo, end, false), s);
            saveQueue(q);
            PUSH.run();
        } else {
            List<Stop> seq = new ArrayList<>();
            seq.add(now);
            seq.addAll(q);
            int at = bestInsert(seq, s, la, lo, end, true);
            if (at == 0) {
                // Waze takes one stop only (a second one opens its "one stop max" dialog): the drive
                // starts again without Waze's stop, then s is handed over and Waze's stop queued after it
                q.add(0, now);
                q.add(0, s);
                saveQueue(q);
                current = null;
                if (!dropSkipped()) {
                    // no restart possible: keep Waze's current stop intact and queue s after it
                    List<Stop> restoredQ = queue();
                    restoredQ.remove(now);
                    current = now;
                    saveQueue(restoredQ);
                }
            } else {
                q.add(at - 1, s);
                saveQueue(q);
                sync();
            }
        }
        int total = queue().size() + (current != null ? 1 : 0);
        if (!quiet) {
            String added = T.f("Stop added: %1$s (%2$d queued)", s.name, total);
            Hud.set("stops", added, Hud.GREEN, 45, 6000);
            CarNotice.show(T.t("Stops"), added, 6000); // the driver on Android Auto sees it too
        }
        Drive.log("stops: '" + s.name + "' added, order: " + order());
    }

    private static String order() {
        StringBuilder sb = new StringBuilder();
        Stop c = current;
        if (c != null) sb.append('[').append(c.name).append(']');
        for (Stop s : queue()) sb.append(sb.length() > 0 ? " > " : "").append(s.name);
        return sb.toString();
    }

    /** The end of Waze's route (the destination), or null. */
    static double[] destination() {
        Stop fin = finalDest;
        if (fin != null && guiding() && !Double.isNaN(fin.lat)) return new double[] {fin.lat, fin.lon};
        RouteTracker.Route r = Drive.route;
        if (r == null || r.size() < 2) return null;
        int n = r.size() - 1;
        return new double[] {r.lat[n], r.lon[n]};
    }

    private static boolean pushNative(Stop s) {
        if (skippedHeld && dropSkipped()) {
            // s goes first once Waze has dropped its old stop ('no stop' or the new route pushes it)
            List<Stop> q = queue();
            q.add(0, s);
            saveQueue(q);
            return false;
        }
        current = s;
        nearCurrent = false;
        pushedAt = Drive.now();
        if (!DriveNav.addStop(s.lat, s.lon, s.name)) {
            Drive.log("stops: Waze refused '" + s.name + "', kept in the queue");
            current = null;
            List<Stop> q = queue();
            q.add(0, s);
            saveQueue(q);
            return false;
        }
        refreshWidget();
        return true;
    }

    /**
     * Waze keeps a stop the car drove away from (it would route back to it): the drive to the same
     * destination starts again without it. True when Waze took the new drive.
     */
    private static boolean dropSkipped() {
        skippedHeld = false;
        double[] end = DriveNav.currentDestination();
        if (end == null) return false;
        ownTripStartAt = Drive.now(); // the restart is not the end of the drive
        if (!DriveNav.restart(end[0], end[1], DriveNav.currentDestinationName())) return false;
        Drive.log("stops: Waze's stop dropped, drive to the destination restarted");
        return true;
    }

    private static void schedulePush(long delayMs) {
        Drive.MAIN.removeCallbacks(PUSH);
        Drive.MAIN.postDelayed(PUSH, delayMs);
    }

    /** Hands the first queued stop to Waze when Waze has none. */
    private static final Runnable PUSH = new Runnable() {
        @Override
        public void run() {
            if (!guiding() || current != null || !navigating()) return;
            List<Stop> q = queue();
            if (q.isEmpty()) return;
            Stop next = q.remove(0);
            if (holdForDestination(q)) return; // next stays first in the queue until Waze's new drive
            saveQueue(q);
            pushNative(next);
            if (current == null) return;
            String line = T.f("Next stop: %1$s", next.name) + (q.isEmpty() ? "" : " (+" + q.size() + ")");
            Hud.set("stops", line, Hud.BLUE, 40, 8000);
            CarNotice.show(T.t("Stops"), line, 6000);
            Drive.log("stops: next stop '" + next.name + "' handed to Waze, " + q.size() + " left");
        }
    };

    /**
     * Where {@code s} goes in {@code seq} (index 0 = before the first) for the least extra straight
     * line from the car at (la, lo) to {@code end} (null: no fixed end). With {@code firstIsFixed},
     * index 0 is chosen only when it saves {@link #REPLACE_GAIN_M}; ties go to the later index. Pure.
     */
    static int bestInsert(List<Stop> seq, Stop s, double la, double lo, double[] end, boolean firstIsFixed) {
        int n = seq.size();
        int best = n;
        double bestCost = Double.MAX_VALUE;
        boolean carValid = !Double.isNaN(la) && !Double.isNaN(lo);
        for (int i = n; i >= 0; i--) {
            if (i == 0 && firstIsFixed && n > 0 && !carValid) continue;
            Stop prev = i == 0 ? null : seq.get(i - 1);
            boolean prevValid = prev != null && !Double.isNaN(prev.lat) && !Double.isNaN(prev.lon);
            if (!prevValid && !carValid) continue;
            double pla = prevValid ? prev.lat : la;
            double plo = prevValid ? prev.lon : lo;
            double cost;
            if (i < n) {
                Stop nx = seq.get(i);
                if (Double.isNaN(nx.lat) || Double.isNaN(nx.lon)) continue;
                cost = dist(pla, plo, s.lat, s.lon) + dist(s.lat, s.lon, nx.lat, nx.lon) - dist(pla, plo, nx.lat, nx.lon);
            } else if (end != null) {
                cost = dist(pla, plo, s.lat, s.lon) + dist(s.lat, s.lon, end[0], end[1]) - dist(pla, plo, end[0], end[1]);
            } else {
                cost = dist(pla, plo, s.lat, s.lon);
            }
            if (i == 0 && firstIsFixed && n > 0) cost += REPLACE_GAIN_M;
            if (cost < bestCost - 1e-6) {
                bestCost = cost;
                best = i;
            }
        }
        return best;
    }

    // endregion

    // region native Waze hooks

    /**
     * Hook: {@code DriveToNativeManagerBase.p(lon, lat, title, ..., decided, waypoint, recents)}, the
     * single door of every Waze drive and stop. Returns true when the call is taken over: a second stop
     * while Waze already has one is queued instead of replacing Waze's stop. Never throws.
     */
    public static boolean onNativeNavigate(int lonE6, int latE6, String title, String venueId, String venueName,
                                           String id, String country, String state, String city, String street,
                                           String house, String context, boolean decided, boolean waypoint,
                                           boolean recents) {
        try {
            if (DriveNav.internal()) return false;
            double lat = latE6 / 1e6, lon = lonE6 / 1e6;
            if (lat == 0 && lon == 0) return false;
            String name = title == null || title.trim().isEmpty()
                    ? String.format(Locale.ROOT, "%.4f, %.4f", lat, lon) : title.trim();
            final Stop s = new Stop(name, lat, lon);
            if (!waypoint) {
                // the driver starts another drive: the stops of the old one are over
                Drive.MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        // our own deep-link fallback is not another drive
                        if (Drive.now() - ownFallbackAt <= FALLBACK_GRACE_MS) return;
                        dropCurrent(); // a new drive has no stop
                        if (guiding()) finish("new drive to " + s.name);
                    }
                });
                return false;
            }
            Drive.MAIN.post(new Runnable() {
                @Override
                public void run() {
                    remember(s);
                }
            });
            if (current == null) {
                // Waze's own single stop; known at once, so a second one added right after is queued
                current = s;
                nearCurrent = false;
                return false;
            }
            Drive.MAIN.post(new Runnable() {
                @Override
                public void run() {
                    addStop(s, false);
                }
            });
            return true;
        } catch (Throwable t) {
            Drive.log("stops: navigate hook failed " + t);
            return false;
        }
    }

    /** Hook: {@code onWaypointPositionChangedJNI(byte[])}, Waze's stop moved, was reached or removed. */
    public static void onWaypointPosition(byte[] bytes) {
        try {
            final double[] at = parsePosition(bytes);
            Drive.MAIN.post(new Runnable() {
                @Override
                public void run() {
                    onWaypoint(at);
                }
            });
        } catch (Throwable t) {
            Drive.log("stops: waypoint hook failed " + t);
        }
    }

    private static void onWaypoint(double[] at) {
        if (at == null) {
            Stop was = current;
            if (was != null && Drive.now() - pushedAt < SETTLE_MS) {
                // Waze clears its old stop while it takes the one just handed over: not a stop done
                Drive.log("stops: 'no stop' right after handing '" + was.name + "' over, ignored");
                return;
            }
            current = null;
            nearCurrent = false;
            skippedHeld = false;
            if (was != null) Drive.log("stops: Waze's stop '" + was.name + "' done");
            if (guiding()) schedulePush(PUSH_DELAY_MS);
        } else {
            Stop c = current;
            List<Stop> q = queue();
            Stop head = q.isEmpty() ? null : q.get(0);
            if (c != null && shouldIgnoreStaleWaypoint(at[0], at[1], pushedAt, Drive.now(), head)) {
                Drive.log("stops: stale waypoint callback for replaced '" + head.name + "', ignored");
                return;
            }
            if (c == null || Double.isNaN(c.lat) || dist(c.lat, c.lon, at[0], at[1]) > 300) {
                current = new Stop(nameNear(at[0], at[1]), at[0], at[1]);
                nearCurrent = false;
            }
        }
        refreshWidget();
    }

    /** True when an in-flight waypoint callback still refers to the stop just moved back to queue[0]. Pure. */
    static boolean shouldIgnoreStaleWaypoint(double atLat, double atLon, long pushedAtMs, long nowMs, Stop queueHead) {
        if (queueHead == null || Double.isNaN(queueHead.lat) || Double.isNaN(queueHead.lon)) return false;
        return nowMs - pushedAtMs < SETTLE_MS && dist(queueHead.lat, queueHead.lon, atLat, atLon) <= 300;
    }

    /** Hook: {@code onNavigationStateChangedJNI(boolean navigating, int)}. */
    public static void onNavigationState(final boolean nav, int unused) {
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                navigating = nav;
                navKnown = true;
                Drive.MAIN.removeCallbacks(ENDED);
                if (nav) {
                    if (guiding() && current == null) schedulePush(NAV_START_DELAY_MS);
                    return;
                }
                // a drive that comes back within seconds (Waze restarting it) is not over
                routeAtEnd = RouteTracker.current();
                Drive.MAIN.postDelayed(ENDED, ENDED_DELAY_MS);
            }
        });
    }

    private static final long ENDED_DELAY_MS = 10_000;

    private static final Runnable ENDED = new Runnable() {
        @Override
        public void run() {
            if (navigating) return;
            current = null;
            nearCurrent = false;
            boolean pastGrace = Drive.now() - ownTripStartAt > TRIP_START_GRACE_MS;
            if (guiding() && pastGrace) finish("drive ended");
            // a new drive's route that came in meanwhile (just before its 'navigating' signal) stays
            if (shouldClearRoute(routeAtEnd, RouteTracker.current(), pastGrace)) RouteTracker.clear();
            routeAtEnd = null;
            refreshWidget();
        }
    };

    /** The end of a drive clears Waze's route only when it is still the one live when the drive ended. Pure. */
    static boolean shouldClearRoute(Object routeAtEnd, Object current, boolean pastGrace) {
        return pastGrace && current != null && current == routeAtEnd;
    }

    /** A radar fix this old (ms) may still stand for the car's place. Pure. */
    static boolean recentFix(long ageMs) {
        return ageMs >= 0 && ageMs <= FIX_MAX_AGE_MS;
    }

    private static long fixAgeMs(Location f) {
        long wall = Math.abs(System.currentTimeMillis() - f.getTime());
        if (f.getElapsedRealtimeNanos() <= 0) return wall;
        return Math.min(wall, (android.os.SystemClock.elapsedRealtimeNanos() - f.getElapsedRealtimeNanos()) / 1_000_000L);
    }

    /** Waze's route changed: a drive with stops waiting and no Waze stop gets the next one. */
    static void onRoute(RouteTracker.Route r) {
        if (r != null && chaining() && r.size() >= 2 && Drive.now() - retargetAt > 30_000
                && Drive.now() - ownTripStartAt > TRIP_START_GRACE_MS
                && !knownEnd(r.lat[r.size() - 1], r.lon[r.size() - 1])) {
            finish("the driver chose another destination");
        } else if (r != null && guiding() && finalDest == null && current == null && !queue().isEmpty()
                && Drive.now() - ownTripStartAt > TRIP_START_GRACE_MS) {
            // stops left by an older drive (no destination kept for them): they do not belong to this one
            finish("stops of an older drive");
        }
        if (r != null && guiding() && current == null && !queue().isEmpty()) schedulePush(NAV_START_DELAY_MS);
        if (!queue().isEmpty()) refreshMap(); // the path to the queued stops ends at the route's end
    }

    /** True when a route ending at (la, lo) is one of this drive's: the destination, a queued stop or Waze's stop. */
    private static boolean knownEnd(double la, double lo) {
        Stop fin = finalDest;
        if (fin != null && dist(fin.lat, fin.lon, la, lo) <= 1000) return true;
        Stop c = current;
        if (c != null && !Double.isNaN(c.lat) && dist(c.lat, c.lon, la, lo) <= 1000) return true;
        for (Stop s : queue()) if (!Double.isNaN(s.lat) && dist(s.lat, s.lon, la, lo) <= 1000) return true;
        return false;
    }

    /** {latitude, longitude} of Waze's stop, or null when there is none. */
    private static double[] parsePosition(byte[] bytes) throws Exception {
        if (bytes == null || bytes.length == 0) return null;
        if (parseWaypoint == null) {
            Class<?> type = Class.forName(WAYPOINT_POSITION);
            parseWaypoint = type.getMethod("parseFrom", byte[].class);
            hasPosition = type.getMethod("hasPosition");
            getPosition = type.getMethod("getPosition");
        }
        Object msg = parseWaypoint.invoke(null, (Object) bytes);
        if (!Boolean.TRUE.equals(hasPosition.invoke(msg))) return null;
        Object pos = getPosition.invoke(msg);
        if (getLat == null) {
            getLat = pos.getClass().getMethod("getLatitude");
            getLon = pos.getClass().getMethod("getLongitude");
        }
        double la = ((Number) getLat.invoke(pos)).doubleValue() / 1e6;
        double lo = ((Number) getLon.invoke(pos)).doubleValue() / 1e6;
        if (la == 0 && lo == 0) return null;
        return new double[] {la, lo};
    }

    private static void remember(Stop s) {
        synchronized (RECENT) {
            RECENT.add(0, s);
            while (RECENT.size() > 12) RECENT.remove(RECENT.size() - 1);
            write(RECENT_KEY, RECENT);
        }
    }

    private static String nameNear(double la, double lo) {
        synchronized (RECENT) {
            for (Stop s : RECENT) if (dist(s.lat, s.lon, la, lo) < 300) return s.name;
        }
        for (Stop s : queue()) if (dist(s.lat, s.lon, la, lo) < 300) return s.name;
        return String.format(Locale.ROOT, "%.4f, %.4f", la, lo);
    }

    /**
     * Hook: entry of {@code com.waze.modules.navigation.y.a(com.waze.place.data.q)}.
     * Remembers the place the driver just selected in Waze's native search/Add-a-Stop flow.
     */
    public static void onWaypointCheck(Object genericPlace) {
        try {
            if (genericPlace == null) return;
            Object wazeAddr = Routes.call(genericPlace, "f");
            if (wazeAddr == null) return;
            Object coord = Routes.call(wazeAddr, "d");
            if (coord == null) return;
            Object laObj = Routes.call(coord, "a");
            Object loObj = Routes.call(coord, "b");
            if (!(laObj instanceof Number) || !(loObj instanceof Number)) return;
            double lat = ((Number) laObj).doubleValue();
            double lon = ((Number) loObj).doubleValue();
            if (lat == 0 && lon == 0) return;

            String name = "";
            Object item = Routes.call(genericPlace, "p");
            if (item != null) {
                Object t = Routes.call(item, "getTitle");
                if (t != null && !String.valueOf(t).trim().isEmpty()) name = String.valueOf(t).trim();
                else {
                    Object ad = Routes.call(item, "getAddress");
                    if (ad != null) name = String.valueOf(ad).trim();
                }
            }
            if (name.isEmpty()) {
                Object venueObj = Routes.call(wazeAddr, "c");
                String venue = venueObj == null ? "" : str(Routes.call(venueObj, "e"));
                Object addr = Routes.call(wazeAddr, "b");
                String street = addr == null ? "" : str(Routes.call(addr, "f"));
                String city = addr == null ? "" : str(Routes.call(addr, "a"));
                String formatted = addr == null ? "" : str(Routes.call(addr, "d"));
                String country = addr == null ? "" : str(Routes.call(addr, "b"));
                name = formatPlaceName(venue, street, city, formatted, country);
            }
            if (name.isEmpty()) name = String.format(Locale.ROOT, "%.4f, %.4f", lat, lon);
            pendingCandidate = new Stop(name, lat, lon);
            pendingAt = Drive.now();
        } catch (Throwable t) {
            Drive.log("stops: capture failed " + t);
        }
    }

    /** Formats a Waze SearchV2 place name: venue first, then street + city, then formatted, then country. Pure. */
    static String formatPlaceName(String venue, String street, String city, String serverFormatted, String country) {
        String v = str(venue);
        if (!v.isEmpty()) return v;
        String st = str(street);
        String ci = str(city);
        if (!st.isEmpty() && !ci.isEmpty()) return st + ", " + ci;
        if (!st.isEmpty()) return st;
        String sf = str(serverFormatted);
        if (!sf.isEmpty()) return sf;
        if (!ci.isEmpty()) return ci;
        return str(country);
    }

    private static volatile Object suggestWaypointResult;

    /**
     * Hook: return of {@code com.waze.modules.navigation.y.a(com.waze.place.data.q)}.
     * On Android Auto, Waze hides "Add a stop" whenever a waypoint is already active; returning
     * {@code Suggest} keeps the button visible so {@link #onNativeNavigate} can queue the stop.
     */
    public static Object onWaypointCheckResult(Object result) {
        try {
            if (result != null && Drive.carUp() && String.valueOf(result).contains("ALREADY_HAS_WAYPOINT")) {
                Object suggest = suggestWaypointResult;
                if (suggest == null) {
                    suggest = Class.forName("com.waze.modules.navigation.a.d").getField("a").get(null);
                    suggestWaypointResult = suggest;
                }
                if (suggest != null) return suggest;
            }
        } catch (Throwable t) {
            Drive.log("stops: waypoint result hook failed " + t);
        }
        return result;
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }

    /**
     * Hook: entry of {@code com.waze.modules.navigation.w.a(g.d.e)} (showAlreadyHasWaypointPopup).
     * Returns true when we intercepted the popup and showed our multi-stop dialog instead.
     */
    public static boolean interceptExtraStop() {
        try {
            final Stop cand = pendingCandidate;
            if (cand == null || Drive.now() - pendingAt > 10_000L) return false;
            final Activity a = Drive.screen();
            if (a == null || a.isFinishing() || a.isDestroyed()) return false;
            pendingCandidate = null;
            Drive.MAIN.post(new Runnable() {
                @Override
                public void run() {
                    showExtraStopDialog(a, cand);
                }
            });
            return true;
        } catch (Throwable t) {
            Drive.log("stops: intercept failed " + t);
            return false;
        }
    }

    private static void showExtraStopDialog(final Activity a, final Stop cand) {
        if (a.isFinishing() || a.isDestroyed()) return;
        try {
            if (current == null) {
                // Waze has a stop we were not told about: keep it as the current one, by name only
                current = new Stop(T.t("Current stop"), Double.NaN, Double.NaN);
            }
            StringBuilder msg = new StringBuilder(cand.name);
            msg.append("\n\n").append(T.t("Waze guides to one stop at a time: the next one is added to the route as soon as the current stop is done."));
            AlertDialog dlg = new AlertDialog.Builder(a, DriveUi.dialogTheme(a))
                    .setTitle(T.t("Add another stop"))
                    .setMessage(msg.toString())
                    .setPositiveButton(T.t("Add stop"), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            addStop(cand, false);
                            closeSearchIfOpen(a);
                        }
                    })
                    .setNeutralButton(T.t("Manage stops"), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            addStop(cand, true);
                            closeSearchIfOpen(a); // first: going back to the map closes what is above it
                            openManager(a);
                        }
                    })
                    .setNegativeButton(T.t("New drive"), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            finish("new drive to " + cand.name);
                            dropCurrent();
                            DriveNav.navigate(a, cand.lat, cand.lon, cand.name);
                            closeSearchIfOpen(a);
                        }
                    })
                    .show();
            DriveUi.styleDialog(a, dlg);
        } catch (Throwable t) {
            Drive.log("stops: dialog failed " + t);
        }
    }

    private static void closeSearchIfOpen(Activity a) {
        // back to the driving map, as after Waze's own "add stop": the place card and the search
        // results under it ("Y aller") are closed
        if (a == null) return;
        if (isMain(a)) {
            closeMapSearch(a, 3); // Waze's in-drive search lives inside the main screen
            return;
        }
        try {
            Intent back = new Intent(a, Class.forName("com.waze.MainActivity"));
            back.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            a.startActivity(back);
            // the place card sits above the main screen, whose search may still be open below it
            Drive.MAIN.postDelayed(new Runnable() {
                @Override
                public void run() {
                    Activity m = Drive.screen();
                    if (m != null && isMain(m)) closeMapSearch(m, 3);
                }
            }, 700);
        } catch (Throwable t) {
            if (!a.isFinishing()) a.finish();
        }
    }

    private static boolean isMain(Activity a) {
        for (Class<?> c = a.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getName().equals("com.waze.MainActivity")) return true;
        }
        return false;
    }

    /** True when a shown view, or a Compose node, carries this content description. */
    private static boolean hasNode(View v, String desc) {
        if (!v.isShown()) return false;
        if (desc.contentEquals(v.getContentDescription() == null ? "" : v.getContentDescription())) return true;
        android.view.accessibility.AccessibilityNodeProvider p = v.getAccessibilityNodeProvider();
        if (p != null) {
            // Compose answers no text lookup: its nodes are read one by one, by their small ids
            for (int id = 0; id < 4000; id++) {
                android.view.accessibility.AccessibilityNodeInfo n = p.createAccessibilityNodeInfo(id);
                if (n != null && n.isVisibleToUser() && n.getContentDescription() != null
                        && desc.contentEquals(n.getContentDescription())) return true;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) if (hasNode(g.getChildAt(i), desc)) return true;
        }
        return false;
    }

    /** Steps back out of the main screen's search (results, place card) while its field is shown. */
    private static void closeMapSearch(final Activity a, final int tries) {
        if (tries <= 0 || a.isFinishing() || a.isDestroyed()) return;
        try {
            boolean open = hasNode(a.getWindow().getDecorView(), "SEARCH_SCREEN_SEARCH_FIELD");
            Drive.log("stops: in-map search open=" + open);
            if (!open) return;
            a.onBackPressed();
            Drive.MAIN.postDelayed(new Runnable() {
                @Override
                public void run() {
                    closeMapSearch(a, tries - 1);
                }
            }, 350);
        } catch (Throwable t) {
            Drive.log("stops: search close failed " + t);
        }
    }

    /**
     * Hook: entry of {@code AddAStopWidget.j()}. Shows the queued stops, in order, inside Waze's
     * bottom ETA drawer while a trip with several stops is guided. Attaches to the parent container
     * because Waze sets {@code AddAStopWidget} to {@code GONE} whenever a waypoint is active.
     */
    public static void decorateAddStopWidget(final LinearLayout w) {
        try {
            if (w == null) return;
            widget = new WeakReference<>(w);
            View oldInW = w.findViewWithTag(WIDGET_TAG);
            if (oldInW != null) w.removeView(oldInW);
            ViewGroup parent = w.getParent() instanceof ViewGroup ? (ViewGroup) w.getParent() : null;
            if (parent != null) {
                View oldInParent = parent.findViewWithTag(WIDGET_TAG);
                if (oldInParent != null) parent.removeView(oldInParent);
            }
            List<Stop> q = queue();
            int breaks = LongTrip.breakCount();
            if (!guiding() || (q.isEmpty() && current == null && breaks == 0)) return;
            if (parent == null) {
                // During inflation before attachment to the ETA drawer: re-run once attached.
                w.post(new Runnable() {
                    @Override
                    public void run() {
                        if (w.getParent() instanceof ViewGroup) decorateAddStopWidget(w);
                    }
                });
                return;
            }

            final Context c = w.getContext();
            LinearLayout bar = new LinearLayout(c);
            bar.setTag(WIDGET_TAG);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(DriveUi.dp(c, 20));
            bg.setColor(DriveUi.cardSurface(c));
            bg.setStroke(DriveUi.dp(c, 1), DriveUi.isNight(c) ? 0x33FFFFFF : 0x1F000000);
            bar.setBackground(bg);
            int ph = DriveUi.dp(c, 14), pv = DriveUi.dp(c, 10);
            bar.setPadding(ph, pv, ph, pv);

            List<Stop> allStops = new ArrayList<>();
            if (current != null) allStops.add(current);
            allStops.addAll(q);
            double[] end = destination();
            RouteTracker.Route r = Drive.route;
            double carLa = Drive.fix != null ? Drive.fix.getLatitude() : (r != null && r.size() > 0 ? r.lat[0] : Double.NaN);
            double carLo = Drive.fix != null ? Drive.fix.getLongitude() : (r != null && r.size() > 0 ? r.lon[0] : Double.NaN);
            double endLa = end != null ? end[0] : Double.NaN;
            double endLo = end != null ? end[1] : Double.NaN;
            double avgKmh = r != null ? Weather.averageKmh(r) : 90.0;
            long totalWithStops = totalSecondsWithStops(allStops, carLa, carLo, endLa, endLo, avgKmh, breaks, LongTrip.BREAK_MIN, 10);

            LinearLayout texts = new LinearLayout(c);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView label = new TextView(c);
            String head = allStops.isEmpty()
                    ? T.f("Total with stops: %1$s", Routes.duration(totalWithStops))
                    : T.f("Queued stops (%1$d)", q.size()) + " · " + T.f("Total with stops: %1$s", Routes.duration(totalWithStops));
            label.setText(head);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            label.setTypeface(Typeface.DEFAULT_BOLD);
            label.setTextColor(DriveUi.textPrimary(c));
            texts.addView(label);
            TextView line = new TextView(c);
            line.setText(formatTimeline(allStops, carLa, carLo, endLa, endLo, avgKmh, breaks, LongTrip.BREAK_MIN, 10));
            line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            line.setTextColor(DriveUi.textMuted(c));
            line.setMaxLines(3);
            line.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(line);
            bar.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView action = DriveUi.chip(c, T.t("Manage stops"), DriveUi.accent(c), Color.WHITE);
            bar.addView(action);
            bar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openManager(c);
                }
            });

            ViewGroup.MarginLayoutParams lp = parent instanceof LinearLayout
                    ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    : new ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            int m = DriveUi.dp(c, 12);
            lp.setMargins(m, DriveUi.dp(c, 8), m, DriveUi.dp(c, 4));
            int idx = parent.indexOfChild(w);
            parent.addView(bar, idx >= 0 ? idx + 1 : parent.getChildCount(), lp);
        } catch (Throwable t) {
            Drive.log("stops widget: " + t);
        }
    }

    static void refreshTimelineWidget() {
        refreshWidget();
    }

    private static void refreshWidget() {
        refreshMap();
        StopsActivity.refreshIfShown();
        final LinearLayout w = widget == null ? null : widget.get();
        if (w == null) return;
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                decorateAddStopWidget(w);
            }
        });
    }

    private static final int MAP_COLOR = 0xFF7B1FA2;

    /**
     * The stops on Waze's maps (phone and car), numbered in visiting order: Waze's stop, then the
     * queue during a drive; the planned stops otherwise.
     */
    static void refreshMap() {
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                List<Stop> seq = new ArrayList<>();
                if (guiding()) {
                    Stop c = current;
                    if (c != null) seq.add(c);
                    seq.addAll(queue());
                } else {
                    seq.addAll(plan());
                }
                RadarApi.mapLabels("stops", mapLabels(seq));
                StopLegs.show(legPoints());
            }
        });
    }

    /**
     * The path Waze does not draw during a drive with queued stops: from Waze's stop (the car when
     * Waze has none) through the queue to the destination. Empty when there is nothing to add.
     */
    private static List<double[]> legPoints() {
        List<double[]> pts = new ArrayList<>();
        List<Stop> q = queue();
        double[] dest = destination();
        if (!guiding() || q.isEmpty() || dest == null) return pts;
        Stop c = current;
        Location f = Drive.fix;
        if (finalDest != null && c != null) {
            // Waze draws the car, its stop and the next one (its destination): the path starts there
            for (Stop s : q) if (!Double.isNaN(s.lat)) pts.add(new double[] {s.lat, s.lon});
            pts.add(dest);
            return pts;
        }
        if (c != null && !Double.isNaN(c.lat)) pts.add(new double[] {c.lat, c.lon});
        else if (f != null) pts.add(new double[] {f.getLatitude(), f.getLongitude()});
        else return pts;
        for (Stop s : q) if (!Double.isNaN(s.lat)) pts.add(new double[] {s.lat, s.lon});
        pts.add(dest);
        return pts;
    }

    /** Map labels {latE6, lonE6, color, "n · name"} for stops in order; unknown places are skipped. Pure. */
    static List<Object[]> mapLabels(List<Stop> seq) {
        List<Object[]> out = new ArrayList<>();
        for (int i = 0; i < seq.size(); i++) {
            Stop s = seq.get(i);
            if (Double.isNaN(s.lat) || Double.isNaN(s.lon)) continue;
            String name = s.name == null ? "" : s.name.trim();
            if (name.length() > 28) name = name.substring(0, 27) + "…";
            out.add(new Object[] {(int) Math.round(s.lat * 1e6), (int) Math.round(s.lon * 1e6), MAP_COLOR,
                    (i + 1) + (name.isEmpty() ? "" : " · " + name)});
        }
        return out;
    }

    static void openManager(Context c) {
        try {
            Intent i = new Intent(c, StopsActivity.class);
            if (!(c instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (Throwable t) {
            Drive.log("stops: open manager failed " + t);
        }
    }

    // endregion

    /** Backup for a silent Waze: stopped next to its stop, then drove away, the stop is done. */
    static void onFix(Location f, float sp) {
        Stop c = current;
        if (c == null || !guiding() || Double.isNaN(c.lat)) return;
        float[] d = new float[1];
        Location.distanceBetween(f.getLatitude(), f.getLongitude(), c.lat, c.lon, d);
        if (d[0] <= NEAR_M) {
            nearCurrent = true;
        } else if (nearCurrent && d[0] > LEFT_M && sp > 15 / 3.6f) {
            Drive.log("stops: left '" + c.name + "' without a word from Waze, next one");
            current = null;
            nearCurrent = false;
            skippedHeld = true;
            refreshWidget();
            schedulePush(1000);
        }
    }

    /**
     * The shortest order through the stops from a start point (straight-line distances): nearest
     * neighbour, then 2-opt until no swap shortens the drive. With {@code keepLast}, the last stop stays
     * the final destination. Pure, for tests.
     */
    static List<Stop> optimise(List<Stop> stops, double fromLat, double fromLon, boolean keepLast) {
        int n = stops.size();
        if (n < 3 && !(n == 2 && !keepLast)) return new ArrayList<>(stops);
        List<Stop> pool = new ArrayList<>(stops);
        Stop end = keepLast ? pool.remove(n - 1) : null;
        List<Stop> route = new ArrayList<>();
        double la = fromLat, lo = fromLon;
        while (!pool.isEmpty()) {
            int best = 0;
            double bd = Double.MAX_VALUE;
            for (int i = 0; i < pool.size(); i++) {
                double d = dist(la, lo, pool.get(i).lat, pool.get(i).lon);
                if (d < bd) {
                    bd = d;
                    best = i;
                }
            }
            Stop s = pool.remove(best);
            route.add(s);
            la = s.lat;
            lo = s.lon;
        }
        boolean improved = true;
        int guard = 0;
        while (improved && guard++ < 200) {
            improved = false;
            for (int i = 0; i < route.size() - 1; i++) {
                for (int j = i + 1; j < route.size(); j++) {
                    double before = length(route, fromLat, fromLon, end);
                    reverse(route, i, j);
                    if (length(route, fromLat, fromLon, end) + 1 < before) {
                        improved = true;
                    } else {
                        reverse(route, i, j);
                    }
                }
            }
        }
        if (end != null) route.add(end);
        return route;
    }

    static double length(List<Stop> route, double fromLat, double fromLon, Stop end) {
        double total = 0, la = fromLat, lo = fromLon;
        for (Stop s : route) {
            total += dist(la, lo, s.lat, s.lon);
            la = s.lat;
            lo = s.lon;
        }
        if (end != null) total += dist(la, lo, end.lat, end.lon);
        return total;
    }

    private static void reverse(List<Stop> l, int i, int j) {
        while (i < j) {
            Stop t = l.get(i);
            l.set(i, l.get(j));
            l.set(j, t);
            i++;
            j--;
        }
    }

    /** Shortest-order optimization for live queued stops ending at a fixed destination. Pure. */
    static List<Stop> optimiseWithDestination(List<Stop> stops, double startLat, double startLon,
                                              double destLat, double destLon) {
        if (stops == null || stops.size() < 2) return stops == null ? new ArrayList<Stop>() : new ArrayList<>(stops);
        List<Stop> withEnd = new ArrayList<>(stops.size() + 1);
        withEnd.addAll(stops);
        Stop sentinel = new Stop("", destLat, destLon);
        withEnd.add(sentinel);
        List<Stop> opt = optimise(withEnd, startLat, startLon, true);
        if (!opt.isEmpty() && opt.get(opt.size() - 1) == sentinel) opt.remove(opt.size() - 1);
        return opt;
    }

    static boolean isDuplicate(Stop s, Stop current, List<Stop> list) {
        if (s == null || Double.isNaN(s.lat) || Double.isNaN(s.lon)) return false;
        if (samePlace(s, current)) return true;
        if (list != null) {
            for (Stop x : list) {
                if (samePlace(s, x)) return true;
            }
        }
        return false;
    }

    private static boolean samePlace(Stop a, Stop b) {
        return a != null && b != null
                && !Double.isNaN(a.lat) && !Double.isNaN(a.lon)
                && !Double.isNaN(b.lat) && !Double.isNaN(b.lon)
                && dist(a.lat, a.lon, b.lat, b.lon) < 50.0;
    }

    static long totalSecondsWithStops(List<Stop> stops, double carLat, double carLon,
                                      double destLat, double destLon, double avgKmh,
                                      int breakCount, int breakMin, int fuelStopMin) {
        double mps = Math.max(20.0, avgKmh > 0 ? avgKmh : 90.0) / 3.6;
        double driveSec = 0;
        double prevLa = carLat, prevLo = carLon;
        if (stops != null) {
            for (Stop s : stops) {
                if (s != null && !Double.isNaN(prevLa) && !Double.isNaN(prevLo) && !Double.isNaN(s.lat) && !Double.isNaN(s.lon)) {
                    driveSec += dist(prevLa, prevLo, s.lat, s.lon) * 1.25 / mps;
                    prevLa = s.lat;
                    prevLo = s.lon;
                }
            }
        }
        if (!Double.isNaN(prevLa) && !Double.isNaN(prevLo) && !Double.isNaN(destLat) && !Double.isNaN(destLon)) {
            driveSec += dist(prevLa, prevLo, destLat, destLon) * 1.25 / mps;
        }
        int nStops = stops == null ? 0 : stops.size();
        long pauseSec = (long) nStops * Math.max(0, fuelStopMin) * 60L
                + (long) Math.max(0, breakCount) * Math.max(0, breakMin) * 60L;
        return Math.round(driveSec) + pauseSec;
    }

    /** Formats leg-by-leg driving durations and total trip time including pauses. Pure. */
    static String formatTimeline(List<Stop> stops, double carLat, double carLon,
                                 double destLat, double destLon, double avgKmh,
                                 int breakCount, int breakMin, int fuelStopMin) {
        double mps = Math.max(20.0, avgKmh > 0 ? avgKmh : 90.0) / 3.6;
        StringBuilder sb = new StringBuilder();
        double prevLa = carLat, prevLo = carLon;
        if (stops != null) {
            for (int i = 0; i < stops.size(); i++) {
                Stop s = stops.get(i);
                if (s == null) continue;
                if (sb.length() > 0) sb.append(" → ");
                sb.append(s.name);
                if (!Double.isNaN(prevLa) && !Double.isNaN(prevLo) && !Double.isNaN(s.lat) && !Double.isNaN(s.lon)) {
                    long legSec = Math.round(dist(prevLa, prevLo, s.lat, s.lon) * 1.25 / mps);
                    sb.append(" (").append(Routes.duration(legSec)).append(")");
                    prevLa = s.lat;
                    prevLo = s.lon;
                }
            }
        }
        if (!Double.isNaN(prevLa) && !Double.isNaN(prevLo) && !Double.isNaN(destLat) && !Double.isNaN(destLon)) {
            long lastSec = Math.round(dist(prevLa, prevLo, destLat, destLon) * 1.25 / mps);
            if (sb.length() > 0) sb.append(" → ");
            sb.append(T.t("Destination")).append(" (").append(Routes.duration(lastSec)).append(")");
        }
        long total = totalSecondsWithStops(stops, carLat, carLon, destLat, destLon, avgKmh, breakCount, breakMin, fuelStopMin);
        if (sb.length() == 0) return T.f("Total with stops: %1$s", Routes.duration(total));
        return T.f("Total with stops: %1$s", Routes.duration(total)) + " · " + sb;
    }

    static double dist(double la1, double lo1, double la2, double lo2) {
        double x = Math.toRadians(lo2 - lo1) * Math.cos(Math.toRadians((la1 + la2) / 2));
        double y = Math.toRadians(la2 - la1);
        return Math.sqrt(x * x + y * y) * 6_371_000;
    }
}
