package io.github.forsigh.waze.extension.audioapps.drive;

import android.content.Context;
import android.content.Intent;
import android.location.Location;

import org.json.JSONArray;
import org.json.JSONObject;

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
 *   <li>On both phone and Android Auto, {@link #onWaypointCheckResult} keeps Waze's native
 *   "Add a stop" flow and Compose confirmation sheet enabled even when Waze already has a stop;
 *   Waze closes Search natively and {@link #onNativeNavigate} queues the extra stop cleanly.</li>
 *   <li>{@code onWaypointPositionChangedJNI} and {@code onNavigationStateChangedJNI} (with Waze's
 *   {@code cn} end reasons) advance legs cleanly when a stop is reached or removed.</li>
 *   <li>The ETA drawer UI lives in {@link StopsEtaUi}, using Waze's native card tokens and
 *   OSRM leg durations from {@link StopLegs}.</li>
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
    private static final long FALLBACK_GRACE_MS = 15_000;
    private static final long TRIP_START_GRACE_MS = 15_000;
    private static final long ENDED_DELAY_MS = 10_000;
    private static final long USER_END_DELAY_MS = 2_500;
    /** A stop goes before Waze's current stop only when that saves this much driving. */
    static final double REPLACE_GAIN_M = 1000;
    private static final String WAYPOINT_POSITION = "com.waze.jni.protos.navigate.WaypointPosition";

    // Waze com.waze.navigate.cn navigation end/suspend reasons
    static final int REASON_REACHED_DEST = 1;
    static final int REASON_NEW_DEST = 4;
    static final int REASON_USER = 6;
    static final int REASON_NEW_ROUTE_RECEIVED = 8;
    static final int REASON_NEW_ROUTE_REQUESTED = 9;

    static final int NAV_OFF_IGNORE = 0;
    static final int NAV_OFF_ADVANCE_LEG = 1;
    static final int NAV_OFF_FAST_END = 2;
    static final int NAV_OFF_DEBOUNCED_END = 3;

    static final int KIND_STOP = 0;
    static final int KIND_FUEL = 1;
    static final int DEFAULT_FUEL_STOP_MIN = 8;

    static final class Stop {
        String name;
        double lat, lon;
        int kind;
        String meta;

        Stop(String name, double lat, double lon) {
            this(name, lat, lon, KIND_STOP, "");
        }

        Stop(String name, double lat, double lon, int kind, String meta) {
            this.name = name == null ? "" : name;
            this.lat = lat;
            this.lon = lon;
            this.kind = kind;
            this.meta = meta == null ? "" : meta;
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
    /** The car drove away from Waze's stop (or driver skipped/promoted) while Waze may still hold it. */
    private static volatile boolean skippedHeld;
    private static volatile boolean navigating;
    private static volatile boolean navKnown;
    private static long ownFallbackAt = -FALLBACK_GRACE_MS;
    private static long ownTripStartAt = -TRIP_START_GRACE_MS;
    /** Waze's route when its navigation went off: the end of the drive clears only that one. */
    private static RouteTracker.Route routeAtEnd;
    private static final long FIX_MAX_AGE_MS = 120_000;
    private static final long SETTLE_MS = 5000;
    private static volatile long pushedAt = -SETTLE_MS;
    /** Waze losing its stop this soon after asking for a route again did not reach it. */
    private static final long REROUTE_DROP_MS = 10_000;
    private static long rerouteAt = -REROUTE_DROP_MS;

    /**
     * The drive's real destination while Waze is guided leg by leg (Waze's destination is then the
     * next queued stop, so its whole route goes through the chosen stops), or null.
     */
    private static volatile Stop finalDest;
    private static final String FINAL_KEY = "drv_stops_final";
    private static final String CURRENT_KEY = "drv_stops_current";
    private static final long RETARGET_WAIT_MS = 12_000;
    private static final long RETARGET_GUARD_MS = 60_000;
    private static long retargetAt = -RETARGET_GUARD_MS;
    private static String retargetKey = "";

    /** Places picked in Waze lately, to name Waze's stop when it reports only a position. */
    private static final List<Stop> RECENT = new ArrayList<>();
    private static final String RECENT_KEY = "drv_stops_recent";

    /** Candidate stop captured when Waze checks whether a waypoint can be added. */
    private static volatile Stop pendingCandidate;
    private static volatile long pendingAt;

    private static volatile Object suggestWaypointResult;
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
        List<Stop> cur = new ArrayList<>();
        read(CURRENT_KEY, cur);
        current = cur.isEmpty() ? null : cur.get(0);
        synchronized (RECENT) {
            read(RECENT_KEY, RECENT);
        }
        if (DriveConfig.on(DriveConfig.STOPS_ACTIVE) && !navigating()) {
            DriveConfig.set(DriveConfig.STOPS_ACTIVE, false);
            QUEUE.clear();
            write(DriveConfig.STOPS_QUEUE, QUEUE);
            saveFinal(null);
            setCurrent(null);
        }
        refreshMap();
    }

    private static void read(String key, List<Stop> into) {
        parseStopsInto(DriveConfig.text(key), into);
    }

    /** Parses a JSON stop array (v1 without k/m and v2 with k/m). Pure. */
    static void parseStopsInto(String json, List<Stop> into) {
        into.clear();
        try {
            JSONArray a = new JSONArray(json == null || json.isEmpty() ? "[]" : json);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                into.add(new Stop(
                        o.optString("n"),
                        o.optDouble("la"),
                        o.optDouble("lo"),
                        o.optInt("k", KIND_STOP),
                        o.optString("m", "")));
            }
        } catch (Throwable ignored) {
        }
    }

    /** Serializes a stop list to JSON (omitting default k/m for compactness). Pure. */
    static String toJson(List<Stop> stops) {
        JSONArray a = new JSONArray();
        try {
            for (Stop s : stops) {
                JSONObject o = new JSONObject().put("n", s.name).put("la", s.lat).put("lo", s.lon);
                if (s.kind != KIND_STOP) o.put("k", s.kind);
                if (s.meta != null && !s.meta.isEmpty()) o.put("m", s.meta);
                a.put(o);
            }
        } catch (Throwable ignored) {
        }
        return a.toString();
    }

    private static void write(String key, List<Stop> stops) {
        DriveConfig.set(key, toJson(stops));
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

    /** All active stops in visiting order: Waze's current stop (if any) followed by queued stops. */
    static List<Stop> allLiveStops() {
        List<Stop> out = new ArrayList<>();
        Stop c = current;
        if (c != null) out.add(c);
        out.addAll(queue());
        return out;
    }

    /** True when either the active stop or any queued stop is a fuel stop. */
    static boolean hasFuelStop() {
        Stop c = current;
        if (c != null && c.kind == KIND_FUEL) return true;
        for (Stop s : queue()) {
            if (s != null && s.kind == KIND_FUEL) return true;
        }
        return false;
    }

    private static void saveFinal(Stop s) {
        finalDest = s;
        List<Stop> l = new ArrayList<>();
        if (s != null) l.add(s);
        write(FINAL_KEY, l);
    }

    private static void setCurrent(Stop s) {
        Drive.MAIN.removeCallbacks(HAND_BACK); // both were for the old one
        Drive.MAIN.removeCallbacks(SETTLED);
        current = s;
        List<Stop> l = new ArrayList<>();
        if (s != null) l.add(s);
        write(CURRENT_KEY, l);
    }

    /** Real destination name (saved final destination, or Waze's current destination). */
    static String destinationName() {
        Stop fin = finalDest;
        if (fin != null && guiding() && fin.name != null && !fin.name.trim().isEmpty()) {
            return fin.name.trim();
        }
        String n = DriveNav.currentDestinationName();
        return (n == null || n.trim().isEmpty()) ? T.t("Destination") : n.trim();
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
        q.add(0, current);
        setCurrent(null);
        nearCurrent = false;
        skippedHeld = true;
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
        String key = String.format(Locale.ROOT, "%.4f,%.4f", want.lat, want.lon);
        long now = Drive.now();
        if (key.equals(retargetKey)) {
            if (now - retargetAt < RETARGET_WAIT_MS) {
                schedulePush(1500);
                return true;
            }
            if (now - retargetAt < RETARGET_GUARD_MS) return false;
        }
        retargetKey = key;
        retargetAt = now;
        ownTripStartAt = now;
        if (!DriveNav.restart(want.lat, want.lon, want.name)) return false;
        skippedHeld = false; // restart dropped Waze's old native stop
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

    // region trip & live manipulation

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
            CarNotice.show(T.t("Stops"), queued, 6000);
            return;
        }
        Stop destination = list.remove(list.size() - 1);
        saveQueue(list);
        saveFinal(list.isEmpty() ? null : destination);
        setCurrent(null);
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
        retargetKey = "";
        saveQueue(new ArrayList<Stop>());
        saveFinal(null);
        setCurrent(null);
        Drive.MAIN.removeCallbacks(PUSH);
        Hud.clear("stops");
        StopsEtaUi.refresh();
    }

    /** Waze has no stop any more (a new drive replaced the old one). Main thread. */
    private static void dropCurrent() {
        setCurrent(null);
        nearCurrent = false;
        skippedHeld = false;
        refreshWidget();
    }

    /** Best current car position {lat, lon}, or {NaN, NaN} if unknown. */
    static double[] carPosition() {
        Location f = Drive.fix;
        if (f != null && !recentFix(fixAgeMs(f))) f = null;
        if (f == null) {
            Location rf = RadarApi.lastFix();
            if (rf != null && recentFix(fixAgeMs(rf))) f = rf;
        }
        RouteTracker.Route rt = Drive.route;
        RouteTracker.Fit fit = Drive.onRoute;
        if (f != null) return new double[] {f.getLatitude(), f.getLongitude()};
        if (rt != null && rt.size() >= 2 && fit != null) return RouteTracker.pointAt(rt, fit.along);
        if (rt != null && rt.size() >= 1) return new double[] {rt.lat[0], rt.lon[0]};
        return new double[] {Double.NaN, Double.NaN};
    }

    static void addStop(Stop s, boolean quiet) {
        if (s == null) return;
        List<Stop> one = new ArrayList<>(1);
        one.add(s);
        addStops(one, quiet);
    }

    /**
     * Atomically inserts one or more stops into the plan (outside a drive) or live queue (during a
     * drive) using cheapest straight-line insertion, persisting once and syncing Waze once.
     * Main thread.
     */
    static void addStops(List<Stop> batch, boolean quiet) {
        ensure();
        if (batch == null || batch.isEmpty()) return;
        if (!navigating()) {
            List<Stop> p = plan();
            int added = 0;
            Stop lastAdded = null;
            for (Stop s : batch) {
                if (s == null || isDuplicate(s, null, p)) continue;
                remember(s);
                p.add(s);
                added++;
                lastAdded = s;
            }
            if (added == 0) return;
            savePlan(p);
            if (!quiet && lastAdded != null) {
                String msg = added == 1
                        ? T.f("Stop added: %1$s (%2$d queued)", lastAdded.name, p.size())
                        : T.f("Queued stops (%1$d)", p.size());
                Hud.set("stops", msg, Hud.GREEN, 45, 6000);
            }
            return;
        }

        double[] car = carPosition();
        double la = car[0], lo = car[1];
        double[] end = destination();
        captureFinal();
        DriveConfig.set(DriveConfig.STOPS_ACTIVE, true);

        Stop now = current;
        List<Stop> q = queue();
        boolean replaceCurrent = false;
        Stop replacedNow = null;
        int added = 0;
        Stop lastAdded = null, present = null;

        for (Stop s : batch) {
            if (s == null) continue;
            if (isDuplicate(s, now, q)) {
                present = s;
                Drive.log("stops: '" + s.name + "' already in the stops, ignored");
                continue;
            }
            remember(s);
            if (now == null) {
                int at = q.isEmpty() ? 0 : bestInsert(q, s, la, lo, end, false);
                q.add(at, s);
            } else {
                List<Stop> seq = new ArrayList<>(q.size() + 1);
                seq.add(now);
                seq.addAll(q);
                int at = bestInsert(seq, s, la, lo, end, true);
                if (at == 0) {
                    q.add(0, now);
                    q.add(0, s);
                    if (!replaceCurrent) {
                        replaceCurrent = true;
                        replacedNow = now;
                    }
                    now = null;
                } else {
                    q.add(at - 1, s);
                }
            }
            added++;
            lastAdded = s;
        }

        if (added == 0) {
            if (allLiveStops().isEmpty()) DriveConfig.set(DriveConfig.STOPS_ACTIVE, false);
            if (!quiet && present != null) {
                String msg = T.f("Already in your stops: %1$s", present.name);
                Hud.set("stops", msg, Hud.BLUE, 45, 6000);
                CarNotice.show(T.t("Stops"), msg, 6000);
            }
            return;
        }

        if (replaceCurrent) {
            setCurrent(null);
            nearCurrent = false;
            retargetKey = "";
            saveQueue(q);
            if (!dropSkipped()) {
                // No restart possible: keep Waze's original stop active and keep new stops queued.
                List<Stop> restoredQ = queue();
                if (replacedNow != null) restoredQ.remove(replacedNow);
                setCurrent(replacedNow);
                saveQueue(restoredQ);
            } else {
                schedulePush(NAV_START_DELAY_MS + 1000);
            }
        } else {
            saveQueue(q);
            sync();
        }

        int total = queue().size() + (current != null ? 1 : 0);
        if (!quiet && lastAdded != null) {
            String msg = added == 1
                    ? T.f("Stop added: %1$s (%2$d queued)", lastAdded.name, total)
                    : T.f("Queued stops (%1$d)", total);
            Hud.set("stops", msg, Hud.GREEN, 45, 6000);
            CarNotice.show(T.t("Stops"), msg, 6000);
        }
        Drive.log("stops: added " + added + " stop(s), order: " + order());
    }

    /** Removes/skips Waze's active stop #1 and advances to the next queued stop or final destination. Main thread. */
    static void removeCurrentStop() {
        ensure();
        Stop was = current;
        if (was == null) return;
        Drive.log("stops: removing active stop '" + was.name + "'");
        setCurrent(null);
        nearCurrent = false;
        skippedHeld = true;
        retargetKey = "";
        List<Stop> q = queue();
        if (!q.isEmpty()) {
            String msg = T.f("Next stop: %1$s", q.get(0).name);
            Hud.set("stops", msg, Hud.BLUE, 40, 6000);
            CarNotice.show(T.t("Stops"), msg, 6000);
            sync();
        } else {
            Stop fin = finalDest;
            double[] dest = fin != null ? new double[] {fin.lat, fin.lon} : DriveNav.currentDestination();
            String destName = fin != null ? fin.name : DriveNav.currentDestinationName();
            finish("stop removed");
            if (dest != null) {
                ownTripStartAt = Drive.now();
                DriveNav.restart(dest[0], dest[1], destName);
            }
        }
        refreshWidget();
    }

    /** Removes a queued stop by index (0-based inside QUEUE) and retargets Waze if needed. Main thread. */
    static void removeQueuedStop(int index) {
        ensure();
        List<Stop> q = queue();
        if (index < 0 || index >= q.size()) return;
        Stop removed = q.remove(index);
        Drive.log("stops: removed queued stop '" + removed.name + "'");
        if (q.isEmpty() && current == null) {
            Stop fin = finalDest;
            double[] dest = fin != null ? new double[] {fin.lat, fin.lon} : DriveNav.currentDestination();
            String destName = fin != null ? fin.name : DriveNav.currentDestinationName();
            boolean chained = chaining(); // finish() ends it
            finish("last queued stop removed");
            if (dest != null && chained) {
                ownTripStartAt = Drive.now();
                DriveNav.restart(dest[0], dest[1], destName);
            }
            refreshWidget();
            return;
        }
        saveQueue(q);
        if (index == 0 && chaining()) {
            retargetKey = "";
            sync();
        }
    }

    /** Reorders a queued stop inside QUEUE and retargets Waze if index 0 changed. Main thread. */
    static void moveQueuedStop(int from, int to) {
        ensure();
        List<Stop> q = queue();
        if (from < 0 || from >= q.size() || to < 0 || to >= q.size() || from == to) return;
        Stop s = q.get(from);
        q.set(from, q.get(to));
        q.set(to, s);
        saveQueue(q);
        if ((from == 0 || to == 0) && chaining()) {
            retargetKey = "";
            sync();
        }
    }

    /** Promotes a queued stop ahead of Waze's current active stop #1. Main thread. */
    static void promoteQueuedToFirst(int queueIndex) {
        ensure();
        List<Stop> q = queue();
        if (queueIndex < 0 || queueIndex >= q.size()) return;
        Stop target = q.remove(queueIndex);
        Stop now = current;
        if (now == null) {
            q.add(0, target);
            saveQueue(q);
            PUSH.run();
            return;
        }
        q.add(0, now);
        q.add(0, target);
        setCurrent(null);
        nearCurrent = false;
        skippedHeld = true;
        retargetKey = "";
        saveQueue(q);
        String msg = T.f("Next stop: %1$s", target.name);
        Hud.set("stops", msg, Hud.BLUE, 40, 6000);
        CarNotice.show(T.t("Stops"), msg, 6000);
        sync();
    }

    /** Clears all extra queued stops while keeping Waze's current active stop (retargeting to finalDest). Main thread. */
    static void clearQueuedStops() {
        ensure();
        List<Stop> q = queue();
        if (q.isEmpty()) return;
        Stop now = current;
        Stop fin = finalDest;
        if (now == null) {
            finish("extra stops cleared");
            if (fin != null) {
                ownTripStartAt = Drive.now();
                DriveNav.restart(fin.lat, fin.lon, fin.name);
            }
            refreshWidget();
            return;
        }
        double[] curDest = DriveNav.currentDestination();
        boolean needsRetarget = fin != null && (curDest == null || dist(curDest[0], curDest[1], fin.lat, fin.lon) > 300);
        if (needsRetarget) {
            // Re-sync so Waze routes Stop #1 straight to finalDest rather than the cleared queued stop.
            List<Stop> solo = new ArrayList<>(1);
            solo.add(now);
            setCurrent(null);
            nearCurrent = false;
            skippedHeld = true;
            retargetKey = "";
            saveQueue(solo);
            sync();
        } else {
            saveQueue(new ArrayList<Stop>());
        }
        Drive.log("stops: extra queued stops cleared");
    }

    /** Reorders live queued stops for shortest distance toward the destination. Main thread. */
    static void optimiseLiveOrder() {
        ensure();
        List<Stop> q = queue();
        if (q.size() < 2) return;
        Stop oldFirst = q.get(0);
        Stop from = current;
        double[] car = carPosition();
        double la = from != null && !Double.isNaN(from.lat) ? from.lat
                : !Double.isNaN(car[0]) ? car[0] : q.get(0).lat;
        double lo = from != null && !Double.isNaN(from.lon) ? from.lon
                : !Double.isNaN(car[1]) ? car[1] : q.get(0).lon;
        double[] dest = destination();
        List<Stop> opt = dest != null
                ? optimiseWithDestination(q, la, lo, dest[0], dest[1])
                : optimise(q, la, lo, false);
        saveQueue(opt);
        if (chaining() && !samePlace(oldFirst, opt.get(0))) {
            retargetKey = "";
            sync();
        }
        Hud.set("stops", T.t("Shortest order"), Hud.BLUE, 40, 4000);
    }

    private static String order() {
        StringBuilder sb = new StringBuilder();
        Stop c = current;
        if (c != null) sb.append('[').append(c.name).append(']');
        for (Stop s : queue()) sb.append(sb.length() > 0 ? " > " : "").append(s.name);
        return sb.toString();
    }

    /** The end of Waze's route (the real final destination), or null. */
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
            List<Stop> q = queue();
            q.add(0, s);
            saveQueue(q);
            return false;
        }
        setCurrent(s);
        nearCurrent = false;
        pushedAt = Drive.now();
        if (!DriveNav.addStop(s.lat, s.lon, s.name)) {
            Drive.log("stops: Waze refused '" + s.name + "', kept in the queue");
            setCurrent(null);
            List<Stop> q = queue();
            q.add(0, s);
            saveQueue(q);
            return false;
        }
        refreshWidget();
        return true;
    }

    /**
     * Waze keeps a stop the car drove away from: restart the drive to the same destination without it.
     */
    private static boolean dropSkipped() {
        skippedHeld = false;
        double[] end = DriveNav.currentDestination();
        if (end == null) return false;
        ownTripStartAt = Drive.now();
        if (!DriveNav.restart(end[0], end[1], DriveNav.currentDestinationName())) return false;
        Drive.log("stops: Waze's stop dropped, drive to the destination restarted");
        return true;
    }

    private static void schedulePush(long delayMs) {
        Drive.MAIN.removeCallbacks(PUSH);
        Drive.MAIN.postDelayed(PUSH, delayMs);
    }

    /** Hands the first queued stop to Waze when Waze has none (peek before pop). */
    private static final Runnable PUSH = new Runnable() {
        @Override
        public void run() {
            if (!guiding() || current != null || !navigating()) return;
            List<Stop> q = queue();
            if (q.isEmpty()) return;
            Stop next = q.get(0);
            List<Stop> rest = new ArrayList<>(q.subList(1, q.size()));
            if (holdForDestination(rest)) return; // next stays persisted at index 0
            saveQueue(rest);
            pushNative(next);
            if (current == null) return;
            String line = T.f("Next stop: %1$s", next.name) + (rest.isEmpty() ? "" : " (+" + rest.size() + ")");
            Hud.set("stops", line, Hud.BLUE, 40, 8000);
            CarNotice.show(T.t("Stops"), line, 6000);
            Drive.log("stops: next stop '" + next.name + "' handed to Waze, " + rest.size() + " left");
        }
    };

    /** Waze's last word on a stop just handed over is "no stop" and the car is at it: it is reached. */
    private static final Runnable SETTLED = new Runnable() {
        @Override
        public void run() {
            Stop s = current;
            if (s != null && guiding() && !farFrom(s)) onWaypoint(null);
        }
    };

    /** Gives Waze its current stop again: a route requested while offline came back without it. */
    private static final Runnable HAND_BACK = new Runnable() {
        @Override
        public void run() {
            Stop s = current;
            if (s == null || !guiding()) return;
            pushedAt = Drive.now();
            if (DriveNav.addStop(s.lat, s.lon, s.name)) {
                Drive.log("stops: '" + s.name + "' handed to Waze again");
            }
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
     * Hook: {@code DriveToNativeManagerBase.p(lon, lat, title, ..., decided, waypoint, recents)}.
     * Returns true when a second stop while Waze already has one is queued instead of replacing it.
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
                Drive.MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        if (Drive.now() - ownFallbackAt <= FALLBACK_GRACE_MS) return;
                        dropCurrent();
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
                setCurrent(s);
                nearCurrent = false;
                Drive.MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        refreshWidget();
                    }
                });
                return false;
            }
            Drive.MAIN.post(new Runnable() {
                @Override
                public void run() {
                    addStop(s, false);
                    FuelSearch.closeSearch(2);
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
                Drive.log("stops: 'no stop' right after handing '" + was.name + "' over, ignored");
                Drive.MAIN.removeCallbacks(SETTLED);
                Drive.MAIN.postDelayed(SETTLED, pushedAt + SETTLE_MS - Drive.now());
                return;
            }
            if (was != null && guiding() && Drive.now() - rerouteAt < REROUTE_DROP_MS && farFrom(was)) {
                Drive.log("stops: Waze's new route lost '" + was.name + "', not reached");
                Drive.MAIN.removeCallbacks(HAND_BACK);
                Drive.MAIN.postDelayed(HAND_BACK, PUSH_DELAY_MS);
                return;
            }
            if (was != null && !farFrom(was)) refuelled(was);
            setCurrent(null);
            nearCurrent = false;
            skippedHeld = false;
            if (was != null) Drive.log("stops: Waze's stop '" + was.name + "' done");
            if (guiding()) {
                List<Stop> q = queue();
                if (!q.isEmpty()) {
                    String msg = T.f("Next stop: %1$s", q.get(0).name);
                    Hud.set("stops", msg, Hud.BLUE, 40, 6000);
                    CarNotice.show(T.t("Stops"), msg, 5000);
                }
                schedulePush(PUSH_DELAY_MS);
            }
        } else {
            Drive.MAIN.removeCallbacks(HAND_BACK);
            Drive.MAIN.removeCallbacks(SETTLED);
            Stop c = current;
            List<Stop> q = queue();
            Stop head = q.isEmpty() ? null : q.get(0);
            if (c != null && shouldIgnoreStaleWaypoint(at[0], at[1], pushedAt, Drive.now(), head)) {
                Drive.log("stops: stale waypoint callback for replaced '" + head.name + "', ignored");
                return;
            }
            if (c == null || Double.isNaN(c.lat) || dist(c.lat, c.lon, at[0], at[1]) > 300) {
                setCurrent(stopNear(at[0], at[1]));
                nearCurrent = false;
            }
        }
        refreshWidget();
    }

    /** After a fuel stop the full range counts again, not what the driver had left before it. */
    private static void refuelled(Stop s) {
        if (s.kind == KIND_FUEL) DriveConfig.set(DriveConfig.RANGE_LEFT, 0);
    }

    /** The car is known to be away from {@code s} and has not been at it. */
    private static boolean farFrom(Stop s) {
        double[] car = carPosition();
        return !nearCurrent && dist(car[0], car[1], s.lat, s.lon) > NEAR_M;
    }

    /** True when an in-flight waypoint callback still refers to the stop just moved back to queue[0]. Pure. */
    static boolean shouldIgnoreStaleWaypoint(double atLat, double atLon, long pushedAtMs, long nowMs, Stop queueHead) {
        if (queueHead == null || Double.isNaN(queueHead.lat) || Double.isNaN(queueHead.lon)) return false;
        return nowMs - pushedAtMs < SETTLE_MS && dist(queueHead.lat, queueHead.lon, atLat, atLon) <= 300;
    }

    /** Classifies Waze's {@code onNavigationStateChangedJNI(false, reason)} end reason. Pure. */
    static int classifyNavOffReason(int reason, boolean chaining) {
        if (reason == REASON_NEW_ROUTE_RECEIVED || reason == REASON_NEW_ROUTE_REQUESTED) {
            return NAV_OFF_IGNORE;
        }
        if (reason == REASON_REACHED_DEST && chaining) {
            return NAV_OFF_ADVANCE_LEG;
        }
        if (reason == REASON_USER) {
            return NAV_OFF_FAST_END;
        }
        return NAV_OFF_DEBOUNCED_END;
    }

    /** True when arriving with no queued stops left still needs a restart to {@code fin}. Pure. */
    static boolean shouldRestartToFinal(Stop fin, double[] curDest, double[] car) {
        if (fin == null || Double.isNaN(fin.lat) || Double.isNaN(fin.lon)) return false;
        if (curDest != null && curDest.length >= 2 && !Double.isNaN(curDest[0]) && !Double.isNaN(curDest[1])
                && dist(curDest[0], curDest[1], fin.lat, fin.lon) <= 300.0) {
            return false;
        }
        if (car != null && car.length >= 2 && !Double.isNaN(car[0]) && !Double.isNaN(car[1])
                && dist(car[0], car[1], fin.lat, fin.lon) <= 500.0) {
            return false;
        }
        return true;
    }

    /** Hook: {@code onNavigationStateChangedJNI(boolean navigating, int reason)}. */
    public static void onNavigationState(final boolean nav, final int reason) {
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                navigating = nav;
                navKnown = true;
                Drive.MAIN.removeCallbacks(ENDED);
                if (nav) {
                    if (guiding() && current == null) schedulePush(NAV_START_DELAY_MS);
                    refreshWidget();
                    return;
                }
                int action = classifyNavOffReason(reason, chaining());
                if (action == NAV_OFF_IGNORE) {
                    if (reason == REASON_NEW_ROUTE_REQUESTED) rerouteAt = Drive.now();
                    Drive.log("stops: nav suspend reason=" + reason + " ignored");
                    return;
                }
                if (action == NAV_OFF_ADVANCE_LEG) {
                    Drive.log("stops: reached leg dest, advancing next leg immediately");
                    setCurrent(null);
                    nearCurrent = false;
                    skippedHeld = false;
                    List<Stop> q = queue();
                    if (!q.isEmpty()) {
                        String msg = T.f("Next stop: %1$s", q.get(0).name);
                        Hud.set("stops", msg, Hud.BLUE, 40, 6000);
                        CarNotice.show(T.t("Stops"), msg, 5000);
                        List<Stop> rest = new ArrayList<>(q.subList(1, q.size()));
                        if (!holdForDestination(rest)) {
                            Stop want = rest.isEmpty() ? finalDest : rest.get(0);
                            double[] end = DriveNav.currentDestination();
                            if (want != null && (end == null || dist(end[0], end[1], want.lat, want.lon) > 300)) {
                                ownTripStartAt = Drive.now();
                                if (DriveNav.restart(want.lat, want.lon, want.name)) {
                                    schedulePush(NAV_START_DELAY_MS + 1500);
                                }
                            } else {
                                schedulePush(NAV_START_DELAY_MS);
                            }
                        }
                    } else {
                        Stop fin = finalDest;
                        double[] curDest = DriveNav.currentDestination();
                        double[] car = carPosition();
                        finish("last leg reached");
                        if (shouldRestartToFinal(fin, curDest, car)) {
                            ownTripStartAt = Drive.now();
                            DriveNav.restart(fin.lat, fin.lon, fin.name);
                        } else if (fin != null) {
                            Drive.log("stops: final destination reached, no restart");
                        }
                    }
                    refreshWidget();
                    return;
                }
                Drive.log("stops: navigation off, reason=" + reason);
                routeAtEnd = RouteTracker.current();
                // the driver's own stop is never a restart of ours: no grace
                if (action == NAV_OFF_FAST_END) ownTripStartAt = -TRIP_START_GRACE_MS;
                long delay = action == NAV_OFF_FAST_END ? USER_END_DELAY_MS : ENDED_DELAY_MS;
                Drive.MAIN.postDelayed(ENDED, delay);
            }
        });
    }

    private static final Runnable ENDED = new Runnable() {
        @Override
        public void run() {
            if (navigating) return;
            long graceLeft = TRIP_START_GRACE_MS - (Drive.now() - ownTripStartAt);
            if (graceLeft >= 0) { // our own restart may still bring the drive back
                Drive.MAIN.postDelayed(this, graceLeft + 1);
                return;
            }
            setCurrent(null);
            nearCurrent = false;
            if (guiding()) finish("drive ended");
            if (shouldClearRoute(routeAtEnd, RouteTracker.current())) RouteTracker.clear();
            routeAtEnd = null;
            refreshWidget();
        }
    };

    static boolean shouldClearRoute(Object routeAtEnd, Object current) {
        return current != null && current == routeAtEnd;
    }

    static boolean recentFix(long ageMs) {
        return ageMs >= 0 && ageMs <= FIX_MAX_AGE_MS;
    }

    private static long fixAgeMs(Location f) {
        long wall = Math.abs(System.currentTimeMillis() - f.getTime());
        if (f.getElapsedRealtimeNanos() <= 0) return wall;
        return Math.min(wall, (android.os.SystemClock.elapsedRealtimeNanos() - f.getElapsedRealtimeNanos()) / 1_000_000L);
    }

    static void onRoute(RouteTracker.Route r) {
        if (r != null && chaining() && r.size() >= 2 && Drive.now() - retargetAt > 30_000
                && Drive.now() - ownTripStartAt > TRIP_START_GRACE_MS
                && !knownEnd(r.lat[r.size() - 1], r.lon[r.size() - 1])) {
            finish("the driver chose another destination");
        } else if (r != null && guiding() && finalDest == null && current == null && !queue().isEmpty()
                && Drive.now() - ownTripStartAt > TRIP_START_GRACE_MS) {
            finish("stops of an older drive");
        }
        if (r != null && guiding() && current == null && !queue().isEmpty()) schedulePush(NAV_START_DELAY_MS);
        refreshMap();
        StopsEtaUi.refresh();
    }

    private static boolean knownEnd(double la, double lo) {
        Stop fin = finalDest;
        if (fin != null && dist(fin.lat, fin.lon, la, lo) <= 1000) return true;
        Stop c = current;
        if (c != null && !Double.isNaN(c.lat) && dist(c.lat, c.lon, la, lo) <= 1000) return true;
        for (Stop s : queue()) if (!Double.isNaN(s.lat) && dist(s.lat, s.lon, la, lo) <= 1000) return true;
        return false;
    }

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

    private static Stop stopNear(double la, double lo) {
        synchronized (RECENT) {
            for (Stop s : RECENT) {
                if (dist(s.lat, s.lon, la, lo) < 300) {
                    return new Stop(s.name, la, lo, s.kind, s.meta);
                }
            }
        }
        for (Stop s : queue()) {
            if (dist(s.lat, s.lon, la, lo) < 300) {
                return new Stop(s.name, la, lo, s.kind, s.meta);
            }
        }
        return new Stop(String.format(Locale.ROOT, "%.4f, %.4f", la, lo), la, lo);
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

    /**
     * Hook: return of {@code com.waze.modules.navigation.y.a(com.waze.place.data.q)}.
     * Unlocks Waze's native Add-a-Stop / Compose confirmation sheet on BOTH phone and Android Auto
     * even when Waze already has an active waypoint; {@link #onNativeNavigate} queues the extra stop
     * and Waze closes Search natively.
     */
    public static Object onWaypointCheckResult(Object result) {
        try {
            if (result != null && navigating() && String.valueOf(result).contains("ALREADY_HAS_WAYPOINT")) {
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
     * Fallback hook: entry of {@code com.waze.modules.navigation.w.a(g.d.e)}
     * (showAlreadyHasWaypointPopup). If any rare code path still reaches it, queue directly without
     * showing an intrusive Android AlertDialog.
     */
    public static boolean interceptExtraStop() {
        try {
            final Stop cand = pendingCandidate;
            if (cand == null || Drive.now() - pendingAt > 10_000L) return false;
            pendingCandidate = null;
            Drive.MAIN.post(new Runnable() {
                @Override
                public void run() {
                    addStop(cand, false);
                }
            });
            return true;
        } catch (Throwable t) {
            Drive.log("stops: intercept failed " + t);
            return false;
        }
    }

    static void refreshTimelineWidget() {
        refreshWidget();
    }

    private static void refreshWidget() {
        refreshMap();
        StopsActivity.refreshIfShown();
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                LongTrip.stopsChanged();
                StopsEtaUi.refresh();
            }
        });
    }

    private static final int MAP_COLOR = 0xFF7B1FA2;

    static void refreshMap() {
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                List<Stop> seq = new ArrayList<>();
                int startIndex = 1;
                if (guiding()) {
                    if (current != null) startIndex = 2; // Waze already draws its native pin for Stop #1
                    seq.addAll(queue());
                } else {
                    seq.addAll(plan());
                }
                RadarApi.mapLabels("stops", mapLabels(seq, startIndex));
                StopLegs.show(legPoints());
            }
        });
    }

    private static List<double[]> legPoints() {
        List<double[]> pts = new ArrayList<>();
        List<Stop> q = queue();
        double[] dest = destination();
        if (!guiding() || q.isEmpty() || dest == null) return pts;
        Stop c = current;
        double[] car = carPosition();
        if (finalDest != null && c != null) {
            for (Stop s : q) if (!Double.isNaN(s.lat)) pts.add(new double[] {s.lat, s.lon});
            pts.add(dest);
            return pts;
        }
        if (c != null && !Double.isNaN(c.lat)) pts.add(new double[] {c.lat, c.lon});
        else if (!Double.isNaN(car[0])) pts.add(car);
        else return pts;
        for (Stop s : q) if (!Double.isNaN(s.lat)) pts.add(new double[] {s.lat, s.lon});
        pts.add(dest);
        return pts;
    }

    /** Map labels {latE6, lonE6, color, "n · name"} for stops in order; unknown places are skipped. Pure. */
    static List<Object[]> mapLabels(List<Stop> seq) {
        return mapLabels(seq, 1);
    }

    /** Map labels starting at {@code startIndex} (e.g. 2 when Waze draws its own pin for Stop #1). Pure. */
    static List<Object[]> mapLabels(List<Stop> seq, int startIndex) {
        List<Object[]> out = new ArrayList<>();
        int base = Math.max(1, startIndex);
        for (int i = 0; i < seq.size(); i++) {
            Stop s = seq.get(i);
            if (Double.isNaN(s.lat) || Double.isNaN(s.lon)) continue;
            String name = s.name == null ? "" : s.name.trim();
            if (name.length() > 28) name = name.substring(0, 27) + "…";
            String prefix = s.kind == KIND_FUEL ? "⛽ " : "";
            int color = s.kind == KIND_FUEL ? 0xFF2E7D32 : MAP_COLOR;
            out.add(new Object[] {(int) Math.round(s.lat * 1e6), (int) Math.round(s.lon * 1e6), color,
                    (i + base) + " · " + prefix + name});
        }
        return out;
    }

    static void openManager(Context c) {
        try {
            Intent i = new Intent(c, StopsActivity.class);
            if (!(c instanceof android.app.Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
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
            refuelled(c);
            setCurrent(null);
            nearCurrent = false;
            skippedHeld = true;
            List<Stop> q = queue();
            if (!q.isEmpty()) {
                String msg = T.f("Next stop: %1$s", q.get(0).name);
                Hud.set("stops", msg, Hud.BLUE, 40, 6000);
                CarNotice.show(T.t("Stops"), msg, 5000);
            }
            refreshWidget();
            schedulePush(1000);
        }
    }

    // region pure routing & ETA helpers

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

    static boolean samePlace(Stop a, Stop b) {
        return a != null && b != null
                && !Double.isNaN(a.lat) && !Double.isNaN(a.lon)
                && !Double.isNaN(b.lat) && !Double.isNaN(b.lon)
                && dist(a.lat, a.lon, b.lat, b.lon) < 50.0;
    }

    /**
     * Per-leg driving durations in seconds for [car->stop0, stop0->stop1, ..., lastStop->dest],
     * using real OSRM durations from {@link StopLegs} whenever available and falling back to
     * straight-line * 1.25 / avgKmh otherwise.
     */
    static double[] legDurationsSec(List<Stop> allStops, double carLat, double carLon,
                                    double destLat, double destLon, double avgKmh) {
        int nStops = allStops == null ? 0 : allStops.size();
        double[] out = new double[nStops + 1];
        double mps = Math.max(20.0, avgKmh > 0 ? avgKmh : 90.0) / 3.6;
        double prevLa = carLat, prevLo = carLon;
        for (int i = 0; i < nStops; i++) {
            Stop s = allStops.get(i);
            if (s != null && !Double.isNaN(prevLa) && !Double.isNaN(prevLo)
                    && !Double.isNaN(s.lat) && !Double.isNaN(s.lon)) {
                double osrm = StopLegs.legDurationSec(prevLa, prevLo, s.lat, s.lon);
                out[i] = osrm > 0 ? osrm : dist(prevLa, prevLo, s.lat, s.lon) * 1.25 / mps;
                prevLa = s.lat;
                prevLo = s.lon;
            } else {
                out[i] = -1;
            }
        }
        if (!Double.isNaN(prevLa) && !Double.isNaN(prevLo) && !Double.isNaN(destLat) && !Double.isNaN(destLon)) {
            double osrm = StopLegs.legDurationSec(prevLa, prevLo, destLat, destLon);
            out[nStops] = osrm > 0 ? osrm : dist(prevLa, prevLo, destLat, destLon) * 1.25 / mps;
        } else {
            out[nStops] = -1;
        }
        return out;
    }

    /**
     * Total trip duration in seconds including driving + pauses. Only {@link #KIND_FUEL} stops add
     * {@code fuelStopMin} pause time; ordinary stops add 0 unless otherwise scheduled. Pure.
     */
    static long totalSecondsWithStops(List<Stop> stops, double carLat, double carLon,
                                      double destLat, double destLon, double avgKmh,
                                      int breakCount, int breakMin, int fuelStopMin) {
        double mps = Math.max(20.0, avgKmh > 0 ? avgKmh : 90.0) / 3.6;
        double driveSec = 0;
        long pauseSec = 0;
        double prevLa = carLat, prevLo = carLon;
        if (stops != null) {
            for (Stop s : stops) {
                if (s == null) continue;
                if (s.kind == KIND_FUEL) pauseSec += Math.max(0, fuelStopMin) * 60L;
                if (!Double.isNaN(prevLa) && !Double.isNaN(prevLo) && !Double.isNaN(s.lat) && !Double.isNaN(s.lon)) {
                    driveSec += dist(prevLa, prevLo, s.lat, s.lon) * 1.25 / mps;
                    prevLa = s.lat;
                    prevLo = s.lon;
                }
            }
        }
        if (!Double.isNaN(prevLa) && !Double.isNaN(prevLo) && !Double.isNaN(destLat) && !Double.isNaN(destLon)) {
            driveSec += dist(prevLa, prevLo, destLat, destLon) * 1.25 / mps;
        }
        pauseSec += (long) Math.max(0, breakCount) * Math.max(0, breakMin) * 60L;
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

    // endregion
}
