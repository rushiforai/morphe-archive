package io.github.forsigh.waze.extension.audioapps.drive;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;

import java.util.ArrayList;
import java.util.List;

/**
 * Long trips: on drives of {@link #minKm()} km or more (default 100 km), a 15-minute break is
 * suggested every 2 hours, without any question at departure. Fuel is not planned here any more:
 * the driver asks for it with Waze's gas station button ({@link FuelSearch}). A refuel within half an
 * hour of the break is that break, and the next 2 hours count from it. Main thread only.
 */
final class LongTrip {
    static final int MIN_KM = 100;
    static final double BREAK_EVERY_H = 2.0;
    static final int BREAK_MIN = 15;
    static final int REST = 2, BOTH = 3;
    /** A break this far behind the car is passed. */
    private static final double PASSED_M = 500;
    /** No break is suggested this close to the end of the trip. */
    private static final double LAST_M = 20_000;
    /** A stop farther than this from Waze's route has no place on it. */
    private static final double OFF_ROAD_M = 5000;
    /** A refuel that leaves the stops with the car this close to it is done, farther it was removed. */
    private static final double AT_STOP_M = 500;

    /** One break, or one refuel that can be one ({@link #BOTH}, with its stop). */
    static final class Break {
        /** Whole-trip distance: metres driven on earlier routes of the trip + metres along this one. */
        final double at;
        final int kind;
        final Stops.Stop stop;

        Break(double at, int kind, Stops.Stop stop) {
            this.at = at;
            this.kind = kind;
            this.stop = stop;
        }
    }

    /** The breaks ahead, and the last one taken ({@code base}, 0 = the trip's start) they count from. */
    static final class Plan {
        final double base;
        final List<Break> breaks;

        Plan(double base, List<Break> breaks) {
            this.base = base;
            this.breaks = breaks;
        }
    }

    private static volatile Plan plan = new Plan(0, new ArrayList<Break>());
    private static RouteTracker.Route plannedFor;
    /** The refuels ahead when the plan was made, and the whole-trip distance of the last one done (-1: none). */
    private static List<Stops.Stop> refuels = new ArrayList<>();
    private static double refuelled = -1;
    /** Whole-trip distance (drivenBefore + along) of the last break announced on Android Auto, and its refuel. */
    private static double remindedTripAlong = -1;
    private static Stops.Stop remindedStop;
    /** The trip so far: Waze's last route, its end, the car's place on it, metres driven on earlier routes. */
    private static RouteTracker.Route lastRoute;
    private static double[] lastEnd;
    /** Where the whole trip ends: Waze's route goes there once the last stop is reached or removed. */
    private static double[] tripDest;
    private static double lastAlong = -1;
    private static double drivenBefore;
    private static double tripAvgKmh;
    private static volatile boolean skippedForTrip;

    private LongTrip() {
    }

    static int minKm() {
        int v = DriveConfig.num(DriveConfig.LONG_TRIP_MIN_KM);
        return Math.max(30, Math.min(1000, v <= 0 ? MIN_KM : v));
    }

    static void configChanged(RouteTracker.Route r) {
        if (!DriveConfig.on(DriveConfig.LONG_TRIP)) noPlan();
        else if (r != null && r == lastRoute) replan();
    }

    /** No break any more; the last one taken is kept for the rest of the trip. */
    private static void noPlan() {
        plan = new Plan(plan.base, new ArrayList<Break>());
        plannedFor = null;
        refuels = new ArrayList<>();
        Hud.clear("trip");
    }

    static void skipThisTrip() {
        skippedForTrip = true;
        noPlan();
    }

    static int breakCount() {
        return plan.breaks.size();
    }

    static void onRoute(RouteTracker.Route r) {
        if (r == null) {
            newTrip();
            lastRoute = null;
            lastEnd = null;
            tripDest = null;
            lastAlong = -1;
            tripAvgKmh = 0;
            return;
        }
        int n = r.size() - 1;
        double[] end = {r.lat[n], r.lon[n]};
        RouteTracker.Route prev = lastRoute;
        boolean sameDest = prev != null && lastEnd != null
                && (Stops.dist(lastEnd[0], lastEnd[1], end[0], end[1]) < 1000 || Stops.chaining() // next leg, same trip
                || tripDest != null && Stops.dist(tripDest[0], tripDest[1], end[0], end[1]) < 1000);
        if (sameDest) {
            // a reroute to the same destination: the breaks keep counting from the trip's start
            RouteTracker.Fit from = RouteTracker.locateReadOnly(prev, r.lat[0], r.lon[0], Double.NaN, 300);
            drivenBefore += from != null ? from.along : Math.max(0, lastAlong);
        } else {
            newTrip();
        }
        tripAvgKmh = effectiveAvgKmh(sameDest, tripAvgKmh, Weather.averageKmh(r));
        lastRoute = r;
        lastEnd = end;
        tripDest = Stops.destination();
        lastAlong = -1;
        if (!DriveConfig.on(DriveConfig.LONG_TRIP)) {
            noPlan();
            return;
        }
        replan();
        if (plannedFor == null) return;
        Stops.refreshTimelineWidget();
        Drive.log("long trip: " + breakCount() + " break(s) planned at km [" + kms(plan) + "], "
                + Math.round(drivenBefore / 1000) + " km already driven, route of " + Math.round(r.length() / 1000));
    }

    private static void newTrip() {
        noPlan();
        plan = new Plan(0, new ArrayList<Break>());
        refuelled = -1;
        drivenBefore = 0;
        remindedTripAlong = -1;
        remindedStop = null;
        skippedForTrip = false;
    }

    /** The stops of the drive changed (added, removed, moved, reached). */
    static void stopsChanged() {
        try {
            if (lastRoute == null || !DriveConfig.on(DriveConfig.LONG_TRIP)) return;
            String before = kms(plan);
            replan();
            String now = kms(plan);
            if (!now.equals(before)) Drive.log("long trip: stops changed, break(s) now at km [" + now + "]");
        } catch (Throwable t) {
            Drive.log("long trip: " + t);
        }
    }

    private static String kms(Plan p) {
        StringBuilder at = new StringBuilder();
        for (Break b : p.breaks) {
            at.append(at.length() == 0 ? "" : ", ").append(Math.round(b.at / 1000)).append(b.kind == BOTH ? " fuel" : "");
        }
        return at.toString();
    }

    /** Plans the breaks again from the car's place, the stops still ahead and the breaks already taken. */
    private static void replan() {
        RouteTracker.Route r = lastRoute;
        double along = Math.max(0, lastAlong);
        double car = drivenBefore + along;
        List<Stops.Stop> stops = Stops.allLiveStops();
        List<Stops.Stop> ahead = new ArrayList<>();
        for (Stops.Stop s : stops) if (s.kind == Stops.KIND_FUEL) ahead.add(s);
        Plan old = plan;
        double[] at = Stops.carPosition();
        for (Stops.Stop s : refuels) {
            if (in(ahead, s) || !(Stops.dist(at[0], at[1], s.lat, s.lon) <= AT_STOP_M)) continue;
            refuelled = car;
            for (Break b : old.breaks) {
                if (b.kind == BOTH && same(b.stop, s)) {
                    old = new Plan(car, new ArrayList<Break>()); // the break was taken here
                    break;
                }
            }
        }
        refuels = ahead;
        double trip = drivenBefore + r.length();
        List<Break> fuel = new ArrayList<>();
        if (!ahead.isEmpty() || refuelled >= 0) {
            double[] places = places(r, along, stops, Stops.destination());
            trip = drivenBefore + places[stops.size()];
            for (int i = 0; i < stops.size(); i++) {
                Stops.Stop s = stops.get(i);
                if (s.kind == Stops.KIND_FUEL && !Double.isNaN(places[i])) fuel.add(new Break(drivenBefore + places[i], BOTH, s));
            }
        }
        if (skippedForTrip || trip < minKm() * 1000.0) {
            plan = new Plan(old.base, new ArrayList<Break>());
            plannedFor = null;
            Hud.clear("trip");
            return;
        }
        plan = plan(old, car, trip, tripAvgKmh * BREAK_EVERY_H * 1000.0, refuelled, fuel);
        plannedFor = r;
    }

    private static boolean in(List<Stops.Stop> stops, Stops.Stop s) {
        for (Stops.Stop x : stops) if (same(x, s)) return true;
        return false;
    }

    /** The same place: Waze gives a stop back with a slightly different position. */
    private static boolean same(Stops.Stop a, Stops.Stop b) {
        return a != null && b != null && Stops.dist(a.lat, a.lon, b.lat, b.lon) <= 300;
    }

    /** Keeps the whole-trip average speed across same-destination reroutes so breaks do not shift. Pure. */
    static double effectiveAvgKmh(boolean sameDest, double prevAvgKmh, double routeAvgKmh) {
        return sameDest && prevAvgKmh > 0 ? prevAvgKmh : routeAvgKmh;
    }

    /** True when this break's whole-trip position has not already been announced on Android Auto. Pure. */
    static boolean shouldRemindBreak(double tripAlong, double lastRemindedTripAlong) {
        return lastRemindedTripAlong < 0 || Math.abs(tripAlong - lastRemindedTripAlong) > 2000;
    }

    /**
     * The breaks still ahead of a car {@code car} metres into a trip of {@code trip} metres: one every
     * {@code every} metres (2 hours) from the last one taken. Of the refuels within half an hour of it,
     * the nearest to the 2 hours is the break: it moves the advised rhythm the least (the earlier one on
     * a tie: never longer at the wheel than needed). {@code done}: the last refuel done, or -1. Pure.
     */
    static Plan plan(Plan old, double car, double trip, double every, double done, List<Break> fuel) {
        double base = old.base;
        double late = -1; // where a break left for a refuel goes when its 2 hours are over
        for (Break b : old.breaks) {
            boolean passed = b.at < car - PASSED_M;
            if (b.kind == REST && passed) {
                base = b.at;
                late = -1;
            } else {
                if (late < 0) late = b.kind == REST ? b.at : car;
                if (!passed) break;
            }
        }
        double near = every * 0.5 / BREAK_EVERY_H;
        List<Break> out = new ArrayList<>();
        double from = base;
        while (every > 0 && out.size() < 30) {
            double due = from + every;
            boolean over = due < car - PASSED_M;
            if (over && late >= 0) due = late;
            Break best = done >= 0 && Math.abs(done - due) <= near ? new Break(done, BOTH, null) : null;
            for (Break f : fuel) {
                double gap = Math.abs(f.at - due);
                if (gap <= near && (best == null || gap < Math.abs(best.at - due) - 1)) best = f;
            }
            boolean taken = best != null && best.stop == null;
            if (taken || over && late < 0) {
                from = taken ? done : due;
                base = from;
                continue;
            }
            if (due >= trip - LAST_M) break;
            Break next = best != null ? best : new Break(due, REST, null);
            if (next.at >= trip - LAST_M) break; // refuels just before the end: enough, nothing to say
            out.add(next);
            from = next.at;
        }
        return new Plan(base, out);
    }

    /**
     * Metres along the route of each stop, in visiting order (NaN: no place there), then the length of
     * the whole trip. With stops waiting, Waze's own route ends at the next one, not at {@code dest}:
     * the places after its end are estimated as in {@link Stops#legDurationsSec}, until Waze routes there. Pure.
     */
    static double[] places(RouteTracker.Route r, double along, List<Stops.Stop> stops, double[] dest) {
        int n = stops.size(), last = r.size() - 1;
        double[] out = new double[n + 1];
        int end = -1; // the stop Waze's route ends at
        if (dest != null && Stops.dist(r.lat[last], r.lon[last], dest[0], dest[1]) > 1000) {
            for (int i = 0; i < n; i++) {
                if (Stops.dist(r.lat[last], r.lon[last], stops.get(i).lat, stops.get(i).lon) <= 1000) end = i;
            }
        }
        double from = Math.max(0, along - AT_STOP_M);
        boolean first = true;
        for (int i = 0; i < (end < 0 ? n : end); i++) {
            Stops.Stop s = stops.get(i);
            double p = Double.isNaN(s.lat) || Double.isNaN(s.lon) ? Double.NaN : firstPass(r, from, s.lat, s.lon);
            if (first && p < from) p = Double.NaN; // behind the car
            out[i] = Double.isNaN(p) ? p : Math.max(p, from);
            if (Double.isNaN(p)) continue;
            from = out[i];
            first = false;
        }
        out[n] = r.length();
        if (end < 0) return out;
        out[end] = r.length();
        double la = r.lat[last], lo = r.lon[last];
        for (int i = end + 1; i <= n; i++) {
            double nla = i < n ? stops.get(i).lat : dest[0], nlo = i < n ? stops.get(i).lon : dest[1];
            if (Double.isNaN(nla) || Double.isNaN(nlo)) {
                out[i] = Double.NaN;
                continue;
            }
            out[n] += Stops.dist(la, lo, nla, nlo) * 1.25;
            out[i] = out[n];
            la = nla;
            lo = nlo;
        }
        return out;
    }

    /**
     * Where the route first passes the place after {@code from}, or NaN: on a road driven out and back
     * the stop is on the way out even when the other carriageway is a few metres nearer.
     */
    private static double firstPass(RouteTracker.Route r, double from, double la, double lo) {
        int seg = 0;
        while (seg < r.size() - 2 && r.cum[seg + 1] <= from) seg++;
        RouteTracker.Fit best = RouteTracker.ahead(r, seg, la, lo, 0, r.length(), -1);
        if (best == null || best.lateral > OFF_ROAD_M) return Double.NaN;
        while (true) {
            double to = Math.min(best.along - 2000, r.cum[best.segment]);
            if (to <= from) return best.along;
            RouteTracker.Fit f = RouteTracker.ahead(r, seg, la, lo, 0, to - 200 - r.cum[seg + 1], -1);
            if (f == null || f.along < from || f.along > best.along - 1000 || f.lateral > best.lateral + 150) return best.along;
            best = f;
        }
    }

    static void onFix(RouteTracker.Route r, RouteTracker.Fit at) {
        if (r != null && r == lastRoute && at != null) lastAlong = at.along;
        if (!DriveConfig.on(DriveConfig.LONG_TRIP) || r == null || r != plannedFor || at == null) {
            if (r == null) Hud.clear("trip");
            return;
        }
        Break next = null;
        double car = drivenBefore + at.along;
        for (Break b : plan.breaks) {
            if (b.at >= car - PASSED_M) {
                next = b;
                break;
            }
        }
        if (next == null) {
            Hud.clear("trip");
            return;
        }
        double d = next.at - car;
        if (d > 25_000) {
            Hud.clear("trip");
            return;
        }
        String what = next.kind == REST ? T.t("Break") : T.t("Fuel and break");
        String text = T.f("Planned stop: %1$s in %2$s", what, RadarApi.distance((int) Math.max(0, d)));
        Hud.set("trip", text, Hud.BLUE, 35, 5000);
        // marked only once on screen: a car busy with another alert gets the notice at the next fix
        if (shouldRemindBreak(next.at, remindedTripAlong) && !same(next.stop, remindedStop) // a reroute moves a refuel
                && CarNotice.show(T.t("Planned stop"), what + " · " + RadarApi.distance((int) Math.max(0, d)), 7000)) {
            remindedTripAlong = next.at;
            remindedStop = next.stop;
            Drive.log("long trip: stop at km " + Math.round(next.at / 1000) + " announced, " + Math.round(d / 1000) + " km ahead");
        }
    }
}
