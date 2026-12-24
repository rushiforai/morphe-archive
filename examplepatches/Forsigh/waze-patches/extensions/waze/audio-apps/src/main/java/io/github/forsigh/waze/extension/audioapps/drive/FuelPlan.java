package io.github.forsigh.waze.extension.audioapps.drive;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Where to refuel on a trip, from the stations of its corridor and the range of the car.
 *
 * <p>By default the tank is used as long as possible: each refuel is in the last
 * {@link Fuel#WINDOW_M} before the safe reach, and the trip has the fewest stops. With
 * {@code early}, the refuels may come sooner (and be one more) when the whole trip costs less.
 *
 * <p>Plans are compared as if the tank was full again after the trip, at a low price of the route:
 * a plan that ends with less fuel gets no credit for it.
 */
final class FuelPlan {
    /** What one more stop is worth, in currency: about 7 minutes at {@link Fuel#MINUTE_COST}. */
    static final double STOP_COST = 2.0;
    /** The refuels are only moved for at least this much, in currency. */
    static final double MIN_SAVING = 1.0;
    /** Other stations are offered this far around an early refuel. */
    private static final double AROUND_M = 30_000;
    private static final int MAX_LEGS = 6;
    private static final int MAX_OPTIONS = 4;

    /** The stations along the route, detours known. */
    interface Source {
        List<Fuel.Station> between(double fromM, double toM);
    }

    static final class Plan {
        /** Up to {@link #MAX_OPTIONS} options per leg, one of them {@link Fuel.Station#planned}. */
        final List<Fuel.Station> stations = new ArrayList<>();
        /** Fuel money saved by the earlier refuels, 0 when they are where they would be anyway. */
        double saved;
        int extraStops;
    }

    private FuelPlan() {
    }

    /**
     * Plans the refuels from {@code alongM} with {@code firstKm} of range left and {@code maxKm} per
     * full tank. {@code next}: after a station already chosen, where no stop at all is a fine plan;
     * otherwise the driver asked for fuel and gets at least one.
     */
    static Plan make(Source src, double alongM, double lengthM, int firstKm, int maxKm, int mode, boolean early,
                     boolean next, double tank, double l100) {
        int first = Math.max(10, firstKm), max = Math.max(10, maxKm);
        List<List<Fuel.Station>> pools = new ArrayList<>();
        List<Fuel.Station> picks = late(src, alongM, lengthM, first, max, mode, next, tank, l100, pools);
        Plan plan = new Plan();
        if (early && mode != FuelSearch.FASTEST) {
            List<Fuel.Station> all = Fuel.pruneExcessiveDetours(
                    src.between(alongM + 2_000, Math.max(alongM + 2_000, lengthM - 2_000)));
            if (!all.isEmpty() && Fuel.filterDominantCurrency(all).size() == all.size()) {
                double ref = lowPrice(all);
                List<Fuel.Station> best = cheapestChain(all, alongM, lengthM, first, max, tank, l100, ref, mode);
                if (best != null) {
                    double saved = score(picks, alongM, lengthM, first, max, tank, l100, ref, 0, 0)
                            - score(best, alongM, lengthM, first, max, tank, l100, ref, 0, 0);
                    boolean better = score(best, alongM, lengthM, first, max, tank, l100, ref, minuteCost(mode), STOP_COST)
                            < score(picks, alongM, lengthM, first, max, tank, l100, ref, minuteCost(mode), STOP_COST);
                    boolean reaches = reaches(picks, alongM, lengthM, first, max);
                    if (!reaches || (better && saved >= MIN_SAVING)) {
                        plan.saved = reaches ? saved : 0;
                        plan.extraStops = reaches ? best.size() - picks.size() : 0;
                        picks = best;
                        pools = around(all, best, alongM, first, max, tank, l100);
                    }
                }
            }
        }
        for (int i = 0; i < picks.size(); i++) plan.stations.addAll(options(pools.get(i), picks.get(i), i));
        return plan;
    }

    /**
     * The latest refuels: leg by leg, the station {@code mode} prefers in the last stretch before the
     * safe reach, among those that leave the fewest stops after them. {@code pools} gets the stations
     * of each leg.
     */
    private static List<Fuel.Station> late(Source src, double alongM, double lengthM, int firstKm, int maxKm, int mode,
                                           boolean next, double tank, double l100, List<List<Fuel.Station>> pools) {
        List<Fuel.Station> out = new ArrayList<>();
        double cur = Math.max(0, alongM);
        int range = firstKm;
        for (int leg = 0; leg < MAX_LEGS; leg++) {
            double[] w = Fuel.window(cur, lengthM, range);
            boolean arrives = w[2] > 0;
            if (arrives && (next || leg > 0)) break;
            double from = w[0], start = Math.min(from, cur + 2_000);
            List<Fuel.Station> pool = src.between(from, w[1]);
            while (pool.isEmpty() && from > start) { // no station that far: earlier rather than none
                double to = from;
                from = Math.max(start, from - Fuel.WINDOW_M);
                pool = src.between(from, to);
            }
            double used = maxKm - range + (w[1] - cur) / 1000.0;
            pool = priced(Fuel.pruneExcessiveDetours(Fuel.filterDominantCurrency(pool)), litres(used, maxKm, tank), l100);
            Fuel.Station pick = Fuel.pickByMode(fewestStopsAfter(pool, lengthM, maxKm), mode);
            if (pick != null) {
                out.add(pick);
                pools.add(pool);
            }
            if (arrives) break;
            cur = pick != null ? Math.max(cur + 1_000, pick.along) : Math.max(cur + 1_000, w[1]);
            if (cur >= lengthM - 2_000) break;
            range = maxKm;
        }
        return out;
    }

    private static List<Fuel.Station> fewestStopsAfter(List<Fuel.Station> pool, double lengthM, int maxKm) {
        List<Fuel.Station> out = new ArrayList<>();
        int fewest = Integer.MAX_VALUE;
        for (Fuel.Station st : pool) {
            int n = Fuel.estimateStopsNeeded(lengthM - st.along, maxKm, maxKm);
            if (n < fewest) {
                fewest = n;
                out.clear();
            }
            if (n == fewest) out.add(st);
        }
        return out;
    }

    /** Value of a detour minute when moving refuels: cheapest barely counts it, balanced does. */
    static double minuteCost(int mode) {
        return mode == FuelSearch.CHEAPEST ? 0.05 : Fuel.MINUTE_COST;
    }

    /** A price low on the route yet not its lowest: what filling up after the trip is counted at. */
    static double lowPrice(List<Fuel.Station> stations) {
        List<Double> prices = new ArrayList<>();
        for (Fuel.Station st : stations) prices.add(st.price);
        Collections.sort(prices);
        return prices.get(prices.size() / 10);
    }

    /**
     * The refuels (at least one) with the lowest {@link #score}, no stretch beyond the safe reach;
     * {@code stations} sorted or not. Null when they do not cover the trip.
     */
    static List<Fuel.Station> cheapestChain(List<Fuel.Station> stations, double alongM, double lengthM, int firstKm,
                                            int maxKm, double tank, double l100, double ref, int mode) {
        List<Fuel.Station> s = new ArrayList<>(stations);
        Collections.sort(s, new java.util.Comparator<Fuel.Station>() {
            @Override
            public int compare(Fuel.Station a, Fuel.Station b) {
                return Double.compare(a.along, b.along);
            }
        });
        int n = s.size(), last = -1;
        double[] best = new double[n];
        int[] before = new int[n];
        double total = Double.MAX_VALUE, reach = Fuel.reachM(maxKm);
        for (int i = 0; i < n; i++) {
            Fuel.Station st = s.get(i);
            best[i] = Double.MAX_VALUE;
            before[i] = -1;
            double stop = STOP_COST + st.detourMin * minuteCost(mode) + detourFuel(st, l100);
            if (st.along - alongM <= Fuel.reachM(firstKm)) {
                best[i] = stop + st.price * litres(maxKm - firstKm + (st.along - alongM) / 1000.0, maxKm, tank);
            }
            for (int j = i - 1; j >= 0 && st.along - s.get(j).along <= reach; j--) {
                if (best[j] == Double.MAX_VALUE) continue;
                double c = best[j] + stop + st.price * litres((st.along - s.get(j).along) / 1000.0, maxKm, tank);
                if (c < best[i]) {
                    best[i] = c;
                    before[i] = j;
                }
            }
            if (best[i] == Double.MAX_VALUE || lengthM - st.along > reach) continue;
            double end = best[i] + ref * litres((lengthM - st.along) / 1000.0, maxKm, tank);
            if (end < total) {
                total = end;
                last = i;
            }
        }
        if (last < 0) return null;
        List<Fuel.Station> out = new ArrayList<>();
        for (int i = last; i >= 0; i = before[i]) out.add(0, s.get(i));
        return out;
    }

    /** Cost of a trip with these refuels, the tank filled each time and once more at {@code ref} at the end. */
    static double score(List<Fuel.Station> picks, double alongM, double lengthM, int firstKm, int maxKm, double tank,
                        double l100, double ref, double minuteCost, double stopCost) {
        double cost = 0, pos = alongM, used = maxKm - firstKm;
        for (Fuel.Station st : picks) {
            cost += st.price * litres(used + (st.along - pos) / 1000.0, maxKm, tank) + detourFuel(st, l100)
                    + st.detourMin * minuteCost + stopCost;
            pos = st.along;
            used = 0;
        }
        return cost + ref * litres(used + (lengthM - pos) / 1000.0, maxKm, tank);
    }

    private static boolean reaches(List<Fuel.Station> picks, double alongM, double lengthM, int firstKm, int maxKm) {
        double pos = alongM, reach = Fuel.reachM(firstKm);
        for (Fuel.Station st : picks) {
            if (st.along - pos > reach) return false;
            pos = st.along;
            reach = Fuel.reachM(maxKm);
        }
        return lengthM - pos <= reach;
    }

    /** Litres that fill the tank after {@code usedKm} since it was full. */
    private static double litres(double usedKm, int maxKm, double tank) {
        return Math.max(0, Math.min(tank, tank * usedKm / maxKm));
    }

    private static double detourFuel(Fuel.Station st, double l100) {
        return st.detourM / 1000.0 * l100 / 100.0 * st.price;
    }

    /** Copies with the cost of this leg: the source keeps its own. */
    private static List<Fuel.Station> priced(List<Fuel.Station> stations, double litres, double l100) {
        List<Fuel.Station> out = new ArrayList<>();
        for (Fuel.Station st : stations) {
            Fuel.Station c = st.copy();
            c.cost = c.price * Math.max(5, litres) + detourFuel(c, l100);
            out.add(c);
        }
        return out;
    }

    /** The stations around each refuel of {@code picks} (replaced by their priced copies), still within reach. */
    private static List<List<Fuel.Station>> around(List<Fuel.Station> all, List<Fuel.Station> picks, double alongM,
                                                   int firstKm, int maxKm, double tank, double l100) {
        List<List<Fuel.Station>> out = new ArrayList<>();
        double pos = alongM, reach = Fuel.reachM(firstKm), used = maxKm - firstKm;
        for (int i = 0; i < picks.size(); i++) {
            Fuel.Station p = picks.get(i);
            List<Fuel.Station> near = new ArrayList<>();
            near.add(p);
            for (Fuel.Station st : all) {
                if (st != p && Math.abs(st.along - p.along) <= AROUND_M && st.along > pos + 2_000 && st.along - pos <= reach) {
                    near.add(st);
                }
            }
            near = priced(near, litres(used + (p.along - pos) / 1000.0, maxKm, tank), l100);
            picks.set(i, near.get(0));
            out.add(near);
            pos = p.along;
            reach = Fuel.reachM(maxKm);
            used = 0;
        }
        return out;
    }

    /** What the driver chooses from on a leg: the planned station, then the best of each kind. */
    private static List<Fuel.Station> options(List<Fuel.Station> pool, Fuel.Station planned, int leg) {
        List<Fuel.Station> out = new ArrayList<>();
        planned.planned = true;
        out.add(planned);
        for (int mode = FuelSearch.CHEAPEST; mode <= FuelSearch.BALANCED; mode++) {
            Fuel.Station st = Fuel.pickByMode(pool, mode);
            if (!out.contains(st)) out.add(st);
        }
        List<Fuel.Station> rest = new ArrayList<>(pool);
        rest.removeAll(out);
        while (out.size() < MAX_OPTIONS && !rest.isEmpty()) {
            Fuel.Station st = Fuel.pickByMode(rest, FuelSearch.CHEAPEST);
            rest.remove(st);
            out.add(st);
        }
        Fuel.assignRoles(out);
        for (Fuel.Station st : out) st.leg = leg;
        return out;
    }
}
