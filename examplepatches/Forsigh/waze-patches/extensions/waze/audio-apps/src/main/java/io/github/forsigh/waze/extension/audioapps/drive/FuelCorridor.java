package io.github.forsigh.waze.extension.audioapps.drive;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;

/**
 * The stations up to 4 km off a route with their real detour, loaded in slices of
 * {@link #SLICE_M} the first time they are asked for and kept while the planner is open: changing
 * the range, the priority or a station does not download anything again. IO thread.
 */
final class FuelCorridor implements FuelPlan.Source {
    private static final double SLICE_M = 25_000;
    private static final double SAMPLE_M = 12_000;
    /** Stations kept per slice: the cheapest and the nearest to the route. */
    private static final int KEEP_CHEAP = 5, KEEP_NEAR = 3;
    /** Where the detour leaves the route and joins it again: far enough to use the exits before and after. */
    private static final double AROUND_M = 15_000;
    private static final int POINTS_PER_CALL = 10;

    final RouteTracker.Route route;
    final int type;
    private final double litres, l100;
    private final List<Fuel.Station> stations = new ArrayList<>();
    private final Set<Integer> loaded = new HashSet<>();

    FuelCorridor(RouteTracker.Route route, int type, double litres, double l100) {
        this.route = route;
        this.type = type;
        this.litres = litres;
        this.l100 = l100;
    }

    @Override
    public synchronized List<Fuel.Station> between(double fromM, double toM) {
        double len = route.length();
        double from = Math.max(0, fromM), to = Math.min(len, toM);
        List<Fuel.Station> out = new ArrayList<>();
        if (to < from) return out;
        int last = (int) (to / SLICE_M);
        for (int s = (int) (from / SLICE_M); s <= last; s++) {
            if (loaded.contains(s)) continue;
            int end = s;
            while (end < last && !loaded.contains(end + 1)) end++;
            load(s, end);
            s = end;
        }
        for (Fuel.Station st : stations) if (st.along >= from && st.along <= to) out.add(st);
        return out;
    }

    private void load(int first, int last) {
        double len = route.length(), end = Math.min(len, (last + 1) * SLICE_M);
        List<double[]> points = new ArrayList<>(); // {lat, lon, along}
        for (double s = first * SLICE_M; ; s += SAMPLE_M) {
            double at = Math.min(s, end);
            double[] p = RouteTracker.pointAt(route, at);
            points.add(new double[] {p[0], p[1], at});
            if (at >= end) break;
        }
        List<List<Fuel.Station>> slices = new ArrayList<>();
        for (int i = first; i <= last; i++) slices.add(new ArrayList<Fuel.Station>());
        Set<String> seen = new HashSet<>();
        boolean complete = true;

        // France answers for many points at once
        List<double[]> french = new ArrayList<>();
        for (double[] p : points) if (RadarApi.countryAt(p[0], p[1]).contains("fr")) french.add(p);
        for (int i = 0; i < french.size(); i += POINTS_PER_CALL) {
            List<double[]> some = french.subList(i, Math.min(french.size(), i + POINTS_PER_CALL));
            List<Fuel.Station> found = Fuel.franceAround(some, 10_000, type);
            if (found == null) {
                complete = false;
                continue;
            }
            for (Fuel.Station st : found) add(st, nearest(some, st), first, slices, seen);
        }
        for (double[] p : points) {
            boolean covered = false;
            for (List<Fuel.Station> slice : slices) {
                for (Fuel.Station st : slice) covered |= Stops.dist(p[0], p[1], st.lat, st.lon) < 10_000;
            }
            for (String cc : Fuel.orderCountriesFastFirst(RadarApi.countryAt(p[0], p[1]))) {
                if ("fr".equals(cc) || !Fuel.COUNTRIES.contains(cc)) continue;
                // no 15 MB national feed when a fast source already covers this spot
                if (covered && !Fuel.isFastCountry(cc) && !Fuel.isNationalCached(cc, type)) continue;
                List<Fuel.Station> found = Fuel.near(cc, p[0], p[1], 10_000, type);
                if (found == null) continue; // a national feed that failed is only tried again later
                for (Fuel.Station st : found) covered |= add(st, p, first, slices, seen) && Fuel.isFastCountry(cc);
            }
        }

        List<Fuel.Station> kept = new ArrayList<>();
        for (List<Fuel.Station> slice : slices) kept.addAll(best(slice));
        realDetours(kept);
        for (Fuel.Station st : kept) if (!known(st)) stations.add(st);
        if (complete) for (int i = first; i <= last; i++) loaded.add(i);
        Drive.log("fuel corridor: " + Math.round(first * SLICE_M / 1000) + "-" + Math.round(end / 1000) + " km, "
                + seen.size() + " stations, " + kept.size() + " kept" + (complete ? "" : ", incomplete"));
    }

    private static double[] nearest(List<double[]> points, Fuel.Station st) {
        double[] best = null;
        double bd = Double.MAX_VALUE;
        for (double[] p : points) {
            double d = Stops.dist(p[0], p[1], st.lat, st.lon);
            if (d < bd) {
                bd = d;
                best = p;
            }
        }
        return best;
    }

    private static String key(Fuel.Station st) {
        return st.cc + st.id + "|" + Math.round(st.lat * 1e4) + "," + Math.round(st.lon * 1e4);
    }

    private boolean known(Fuel.Station st) {
        for (Fuel.Station x : stations) if (key(x).equals(key(st))) return true;
        return false;
    }

    /** Places a station found around {@code p} on the route; true when it is close enough to it. */
    private boolean add(Fuel.Station st, double[] p, int first, List<List<Fuel.Station>> slices, Set<String> seen) {
        if (seen.contains(key(st))) return false;
        RouteTracker.Fit fit = RouteTracker.ahead(route, Fuel.segmentAt(route, p[2]), st.lat, st.lon, 15_000, 15_000, -1);
        if (fit == null || fit.lateral > 4_000) return false;
        int slice = (int) (fit.along / SLICE_M) - first;
        if (slice < 0 || slice >= slices.size()) return false;
        seen.add(key(st));
        Fuel.lastCc = st.cc;
        st.along = fit.along;
        st.detourM = 2 * fit.lateral * Fuel.ROAD_FACTOR;
        st.detourMin = st.detourM <= 350 ? 0 : Math.max(1, (int) Math.round(st.detourM / 750.0));
        st.cost = st.price * litres + st.detourM / 1000.0 * l100 / 100.0 * st.price;
        slices.get(slice).add(st);
        return true;
    }

    private static List<Fuel.Station> best(List<Fuel.Station> slice) {
        List<Fuel.Station> byCost = new ArrayList<>(slice), byDetour = new ArrayList<>(slice), out = new ArrayList<>();
        Collections.sort(byCost, new java.util.Comparator<Fuel.Station>() {
            @Override
            public int compare(Fuel.Station a, Fuel.Station b) {
                return Double.compare(a.cost, b.cost);
            }
        });
        Collections.sort(byDetour, new java.util.Comparator<Fuel.Station>() {
            @Override
            public int compare(Fuel.Station a, Fuel.Station b) {
                return Double.compare(a.detourM, b.detourM);
            }
        });
        out.addAll(byCost.subList(0, Math.min(KEEP_CHEAP, byCost.size())));
        for (Fuel.Station st : byDetour) {
            if (out.size() >= KEEP_CHEAP + KEEP_NEAR) break;
            if (!out.contains(st)) out.add(st);
        }
        return out;
    }

    /** Replaces the detours guessed from the distance to the route by the router's; the guess stays when it is silent. */
    private void realDetours(List<Fuel.Station> kept) {
        double len = route.length();
        for (int i = 0; i < kept.size(); i += StopLegs.DETOURS_PER_CALL) {
            List<Fuel.Station> some = kept.subList(i, Math.min(kept.size(), i + StopLegs.DETOURS_PER_CALL));
            List<double[]> pts = new ArrayList<>();
            for (Fuel.Station st : some) {
                pts.add(RouteTracker.pointAt(route, Math.max(0, st.along - AROUND_M)));
                pts.add(new double[] {st.lat, st.lon});
                pts.add(RouteTracker.pointAt(route, Math.min(len, st.along + AROUND_M)));
            }
            int[][] det = StopLegs.fetchDetours(pts);
            if (det == null) return;
            for (int k = 0; k < det.length; k++) {
                if (det[k] == null) continue;
                some.get(k).detourMin = (int) Math.round(det[k][0] / 60.0);
                some.get(k).detourM = det[k][1];
            }
        }
    }
}
