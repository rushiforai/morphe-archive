package io.github.forsigh.waze.extension.audioapps.drive;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;

import java.util.ArrayList;
import java.util.List;

/**
 * Long trips: on drives of {@link #minKm()} km or more (default 100 km), a 15-minute break is
 * suggested every 2 hours, without any question at departure. Fuel is not planned here any more:
 * the driver asks for it with Waze's gas station button ({@link FuelSearch}).
 */
final class LongTrip {
    static final int MIN_KM = 100;
    static final double BREAK_EVERY_H = 2.0;
    static final int BREAK_MIN = 15;
    static final int FUEL = 1, REST = 2, BOTH = 3;

    /** Planned breaks: {along m, kind}. */
    private static volatile List<double[]> plan = new ArrayList<>();
    private static RouteTracker.Route plannedFor;
    /** Whole-trip distance (drivenBefore + along) of the last break announced on Android Auto. */
    private static double remindedTripAlong = -1;
    /** The trip so far: Waze's last route, its end, the car's place on it, metres driven on earlier routes. */
    private static RouteTracker.Route lastRoute;
    private static double[] lastEnd;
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
        if (!DriveConfig.on(DriveConfig.LONG_TRIP)) {
            Hud.clear("trip");
            plan = new ArrayList<>();
            plannedFor = null;
            return;
        }
        if (r != null) {
            double trip = drivenBefore + r.length();
            if (trip >= minKm() * 1000.0) {
                plan = shift(stops(trip, 1e6, 1e6, Weather.averageKmh(r)), drivenBefore);
                plannedFor = r;
            } else {
                plan = new ArrayList<>();
                plannedFor = null;
                Hud.clear("trip");
            }
        }
    }

    static void skipThisTrip() {
        skippedForTrip = true;
        plan = new ArrayList<>();
        plannedFor = null;
        Hud.clear("trip");
    }

    static int breakCount() {
        return plan.size();
    }

    static void onRoute(RouteTracker.Route r) {
        if (r == null) {
            Hud.clear("trip");
            plan = new ArrayList<>();
            plannedFor = null;
            lastRoute = null;
            lastEnd = null;
            lastAlong = -1;
            drivenBefore = 0;
            tripAvgKmh = 0;
            remindedTripAlong = -1;
            skippedForTrip = false;
            return;
        }
        int n = r.size() - 1;
        double[] end = {r.lat[n], r.lon[n]};
        RouteTracker.Route prev = lastRoute;
        boolean sameDest = prev != null && lastEnd != null
                && (Stops.dist(lastEnd[0], lastEnd[1], end[0], end[1]) < 1000 || Stops.chaining()); // next leg, same trip
        if (sameDest) {
            // a reroute to the same destination: the breaks keep counting from the trip's start
            RouteTracker.Fit from = RouteTracker.locateReadOnly(prev, r.lat[0], r.lon[0], Double.NaN, 300);
            drivenBefore += from != null ? from.along : Math.max(0, lastAlong);
        } else {
            drivenBefore = 0;
            remindedTripAlong = -1;
            skippedForTrip = false;
        }
        tripAvgKmh = effectiveAvgKmh(sameDest, tripAvgKmh, Weather.averageKmh(r));
        lastRoute = r;
        lastEnd = end;
        lastAlong = -1;
        double trip = drivenBefore + r.length();
        if (!DriveConfig.on(DriveConfig.LONG_TRIP) || skippedForTrip || trip < minKm() * 1000.0) {
            plan = new ArrayList<>();
            plannedFor = null;
            Hud.clear("trip");
            return;
        }
        // breaks only: an endless range leaves no fuel stop in the plan
        plan = shift(stops(trip, 1e6, 1e6, tripAvgKmh), drivenBefore);
        plannedFor = r;
        Stops.refreshTimelineWidget();
        StringBuilder at = new StringBuilder();
        for (double[] st : plan) at.append(at.length() == 0 ? "" : ", ").append(Math.round((drivenBefore + st[0]) / 1000));
        Drive.log("long trip: " + plan.size() + " break(s) planned at km [" + at + "] of " + Math.round(trip / 1000)
                + ", " + Math.round(drivenBefore / 1000) + " km already driven");
    }

    /** Keeps the whole-trip average speed across same-destination reroutes so breaks do not shift. Pure. */
    static double effectiveAvgKmh(boolean sameDest, double prevAvgKmh, double routeAvgKmh) {
        return sameDest && prevAvgKmh > 0 ? prevAvgKmh : routeAvgKmh;
    }

    /** True when this break's whole-trip position has not already been announced on Android Auto. Pure. */
    static boolean shouldRemindBreak(double tripAlong, double lastRemindedTripAlong) {
        return lastRemindedTripAlong < 0 || Math.abs(tripAlong - lastRemindedTripAlong) > 2000;
    }

    /** The stops of a whole trip moved onto a route that starts {@code drivenM} into it (pure, for tests). */
    static List<double[]> shift(List<double[]> tripStops, double drivenM) {
        List<double[]> out = new ArrayList<>();
        for (double[] st : tripStops) {
            double along = st[0] - drivenM;
            if (along >= -500) out.add(new double[] {along, st[1]});
        }
        return out;
    }

    /** The stops for a route of {@code lengthM}, a range left and a full-tank range (pure, for tests). */
    static List<double[]> stops(double lengthM, double rangeLeftKm, double fullRangeKm, double avgKmh) {
        List<double[]> fuel = new ArrayList<>();
        // Keep a 15% safety margin (min 50 km) so the driver can safely detour to a fuel station
        double margin = Math.max(50, fullRangeKm * 0.15) * 1000.0;
        double leg = Math.max(50_000, fullRangeKm * 1000.0 - margin);
        double at = rangeLeftKm * 1000.0 - margin;
        if (at < 10_000) at = 10_000; // nearly empty: the first station
        while (at < lengthM - 5_000 && rangeLeftKm * 1000.0 < lengthM + margin) {
            fuel.add(new double[] {at, FUEL});
            at += leg;
            if (fuel.size() > 20) break;
        }
        List<double[]> rest = new ArrayList<>();
        double every = avgKmh * BREAK_EVERY_H * 1000.0;
        for (double s = every; s < lengthM - 20_000 && rest.size() < 30; s += every) rest.add(new double[] {s, REST});
        // a break within half an hour of a fuel stop is taken there
        double near = avgKmh * 0.5 * 1000.0;
        List<double[]> out = new ArrayList<>();
        for (double[] f : fuel) out.add(f);
        for (double[] b : rest) {
            boolean merged = false;
            for (double[] f : out) {
                if (Math.abs(f[0] - b[0]) <= near) {
                    f[1] = BOTH;
                    merged = true;
                    break;
                }
            }
            if (!merged) out.add(b);
        }
        java.util.Collections.sort(out, new java.util.Comparator<double[]>() {
            @Override
            public int compare(double[] x, double[] y) {
                return Double.compare(x[0], y[0]);
            }
        });
        return out;
    }

    static void onFix(RouteTracker.Route r, RouteTracker.Fit at) {
        if (r != null && r == lastRoute && at != null) lastAlong = at.along;
        if (!DriveConfig.on(DriveConfig.LONG_TRIP) || r == null || r != plannedFor || at == null) {
            if (r == null) Hud.clear("trip");
            return;
        }
        double[] next = null;
        List<double[]> p = plan;
        for (int i = 0; i < p.size(); i++) {
            if (p.get(i)[0] >= at.along - 500) {
                next = p.get(i);
                break;
            }
        }
        if (next == null) {
            Hud.clear("trip");
            return;
        }
        double d = next[0] - at.along;
        if (d > 25_000) {
            Hud.clear("trip");
            return;
        }
        String what = next[1] == FUEL ? T.t("Fuel") : next[1] == REST ? T.t("Break") : T.t("Fuel and break");
        String text = T.f("Planned stop: %1$s in %2$s", what, RadarApi.distance((int) Math.max(0, d)));
        Hud.set("trip", text, Hud.BLUE, 35, 5000);
        double tripAlong = drivenBefore + next[0];
        // marked only once on screen: a car busy with another alert gets the notice at the next fix
        if (shouldRemindBreak(tripAlong, remindedTripAlong)
                && CarNotice.show(T.t("Planned stop"), what + " · " + RadarApi.distance((int) Math.max(0, d)), 7000)) {
            remindedTripAlong = tripAlong;
            Drive.log("long trip: stop at km " + Math.round(tripAlong / 1000) + " announced, " + Math.round(d / 1000) + " km ahead");
        }
    }
}
