package tw.maps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import tw.maps.SpeedCameraData.Camera;

/**
 * The average speed zones a route runs through, in metres along it. Made once for every route.
 *
 * A zone is found by a position the route passes; its start and end are reckoned from there along the route. As the
 * data has no line of the road, a second position on it shows whether the route is still on it: wherever the straight
 * line to that is longer than what is left of the road, it is not.
 *
 * Streets run beneath and beside expressways, past the same poles. So on an expressway or a freeway the route is in a
 * zone only for as long as its steps name that road, and on any other road it joins one after the start only where
 * they do. Better a joined zone missed than one shown on another road.
 */
final class RouteZones {
    /** As RouteCameras.ASIDE_M; further off only when the other position confirms it, or the road's name. */
    private static final double ASIDE_M = RouteCameras.ASIDE_M, CONFIRMED_ASIDE_M = 60;
    /** Within reach again this much further on is another pass, as in RouteCameras. */
    private static final double ANOTHER_PASS_M = 200;
    /** The way the route goes is taken over this much of the zone's side of the position. */
    private static final double WAY_M = 300, FAR_WAY_M = 1000;
    private static final double STEP_M = 50;
    /** A route in a zone for less than this only crosses the road or turns off at once. */
    static final double MIN_M = 200;
    /** Another name for less than this is a bridge or a junction. */
    private static final double OTHER_ROAD_M = 150;
    /** A route that passes the start on a street and gets on to the expressway later: so straight along it. */
    private static final double STRAIGHT = 0.9;
    /** An old and a new route this close are one, and have to be for so long to say anything. */
    private static final double SAME_LINE_M = 40, SAME_FOR_M = 300;
    /** The last position on the old route is no further from the first one on the new, with some time in between. */
    private static final double ELSEWHERE_M = 1000;

    /** One zone on the route. */
    static final class Match {
        final SpeedZone zone;
        /**
         * Metres from the start of the route. [from] is below zero when the route begins inside the zone, and [to]
         * beyond the end of a route that ends inside.
         */
        final double from, to;
        /** Whether the route comes in after the start, so that there is no average; and whether it leaves before the end. */
        final boolean joins, leaves;

        Match(SpeedZone zone, double from, double to, boolean joins, boolean leaves) {
            this.zone = zone; this.from = from; this.to = to; this.joins = joins; this.leaves = leaves;
        }
    }

    /** A zone being driven through: the route so far, the zone on it, and how far along it the car is. */
    static final class Driving {
        final RouteZones on;
        final Match match;
        final double at;

        Driving(RouteZones on, Match match, double at) {
            this.on = on; this.match = match; this.at = at;
        }
    }

    final RouteCameras path;
    private final SpeedZones zones;
    /** As the steps have them; and where along the route each begins, the end of the route being the last. */
    private final List<RouteCameras.Road> roads;
    private final double[] begins;
    /** In order along the route, never overlapping. */
    final List<Match> matches;

    RouteZones(RouteCameras path, SpeedZones zones, List<RouteCameras.Road> roads) { this(path, zones, roads, null); }

    /**
     * [driving], or null: a route made anew inside a zone passes no start, and may not name the road at first. The drive
     * so far says that it is in there, however little of it is left.
     */
    RouteZones(RouteCameras path, SpeedZones zones, List<RouteCameras.Road> roads, Driving driving) {
        this.path = path;
        this.zones = zones;
        this.roads = roads;
        begins = path.begins(roads);
        List<Match> found = new ArrayList<>();
        if (path.points() > 1) {
            int west = Integer.MAX_VALUE, east = Integer.MIN_VALUE, south = Integer.MAX_VALUE, north = Integer.MIN_VALUE;
            for (int i = 0; i < path.x.length; i++) {
                west = Math.min(west, path.x[i]);
                east = Math.max(east, path.x[i]);
                south = Math.min(south, path.y[i]);
                north = Math.max(north, path.y[i]);
            }
            int[] box = {west, east, south, north};
            for (SpeedZone z : zones.zones) {
                List<double[]> here = passes(z.lat, z.lng, box);
                List<double[]> far = Double.isNaN(z.farLat) ? Collections.emptyList() : passes(z.farLat, z.farLng, box);
                if (here.isEmpty() && far.isEmpty()) continue;
                On on = new On(z);
                if (Double.isNaN(z.length)) between(z, on, here, far, found); else reckon(z, on, here, far, found);
            }
        }
        found.sort((a, b) -> Double.compare(a.from, b.from));
        // One after the other: a pole says where a zone starts, its end is reckoned, so the end gives way.
        for (int i = 0; i + 1 < found.size(); i++) {
            Match a = found.get(i), b = found.get(i + 1);
            if (a.to <= b.from) continue;
            if (b.zone.atStart() && !b.joins && b.from - a.from >= MIN_M) {
                found.set(i, new Match(a.zone, a.from, b.from, a.joins, a.leaves));
            } else if (b.to - a.to >= MIN_M) {
                found.set(i + 1, new Match(b.zone, a.to, b.to, b.joins, b.leaves));
            } else {
                found.remove(i-- + 1);
            }
        }
        // Such a route begins at the car.
        Match kept = driving == null ? null : carry(found, driving.on, driving.match, driving.at, 0);
        matches = Collections.unmodifiableList(kept == null ? found : after(kept, found));
    }

    /** The zone driven through and those that come after it. */
    static List<Match> after(Match kept, List<Match> matches) {
        List<Match> all = new ArrayList<>();
        all.add(kept);
        for (Match m : matches) if (!m.zone.id.equals(kept.zone.id) && m.to > kept.to || m.from >= kept.to) all.add(m);
        return all;
    }

    /**
     * Whether this camera is a row of a zone, and so not to be announced as a place of its own: on the route the zone is,
     * and one that the route is not in would be announced on the street beneath its road.
     */
    boolean replaces(Camera c) {
        for (SpeedZone z : zones.zones) if (z.covers(c)) return true;
        return false;
    }

    // ---- finding them --------------------------------------------------------------------

    /** Where the route passes a position: metres along it and beside it, the nearest of each pass. */
    private List<double[]> passes(double lat, double lng, int[] box) {
        double px = RouteCameras.x(lng), py = RouteCameras.y(lat), unit = RouteCameras.unit(py), reach = CONFIRMED_ASIDE_M / unit;
        if (box != null && (px < box[0] - reach || px > box[1] + reach || py < box[2] - reach || py > box[3] + reach)) return Collections.emptyList();
        List<double[]> out = new ArrayList<>(2);
        double last = Double.NEGATIVE_INFINITY;
        for (int i = 1; i < path.x.length; i++) {
            double ax = path.x[i - 1], ay = path.y[i - 1], bx = path.x[i], by = path.y[i];
            if (Math.min(ax, bx) - reach > px || Math.max(ax, bx) + reach < px || Math.min(ay, by) - reach > py || Math.max(ay, by) + reach < py) continue;
            double dx = bx - ax, dy = by - ay, square = dx * dx + dy * dy;
            double t = square > 0 ? Math.max(0, Math.min(1, ((px - ax) * dx + (py - ay) * dy) / square)) : 0;
            double aside = Math.hypot(px - ax - t * dx, py - ay - t * dy) * unit;
            if (aside > CONFIRMED_ASIDE_M) continue;
            double at = path.metres[i - 1] + t * (path.metres[i] - path.metres[i - 1]);
            if (at - last > ANOTHER_PASS_M) out.add(new double[] {at, aside});
            else if (aside < out.get(out.size() - 1)[1]) out.set(out.size() - 1, new double[] {at, aside});
            last = at;
        }
        return out;
    }

    /** Metres in a straight line from the point [at] metres along the route to a position. */
    private double line(double at, double lat, double lng) { return line(path.point(at), RouteCameras.x(lng), RouteCameras.y(lat)); }

    private static double line(double[] p, double x, double y) { return Math.hypot(p[0] - x, p[1] - y) * RouteCameras.unit((p[1] + y) / 2); }

    /** Zones known by both ends only: the route has to pass both, one soon after the other. */
    private void between(SpeedZone z, On on, List<double[]> starts, List<double[]> ends, List<Match> out) {
        double straight = straight(z);
        for (double[] s : starts) {
            for (double[] e : ends) {
                double length = e[0] - s[0];
                if (s[1] > ASIDE_M || e[1] > ASIDE_M || length < straight - 2 * ASIDE_M || length > 1.5 * straight + 100) continue;
                double[] all = on.around(s[0], on.limited);
                if (all == null || all[1] < e[0]) continue;
                out.add(new Match(z, s[0], e[0], false, false));
                break;
            }
        }
    }

    private void reckon(SpeedZone z, On on, List<double[]> heres, List<double[]> fars, List<Match> out) {
        double apart = z.farAt - z.at, slack = 150 + 0.1 * Math.abs(apart);
        int first = out.size();
        for (double[] h : heres) {
            boolean confirmed = false, reverse = false;
            for (double[] f : fars) {
                confirmed |= Math.abs(f[0] - h[0] - apart) <= slack;
                reverse |= Math.abs(f[0] - h[0] + apart) <= slack;
            }
            double from = h[0] - z.at, to = from + z.length;
            // Without steps nothing but both positions tells an expressway from the street beneath.
            if (confirmed && add(z, on, from, to, h[0], h[0] + apart, false, out)) continue;
            if (reverse || on.limited && roads.isEmpty()) continue;
            // Some positions are a little beside the road: where the step names it, that is no other one.
            if (on.around(h[0], h[1] > ASIDE_M) != null) {
                if (goes(z, h[0], z.atStart()) && !turns(z, h[0], heres)) add(z, on, from, to, h[0], h[0], false, out);
            } else if (on.limited && z.atStart()) {
                double up = on.next(h[0]);
                if (up < to - MIN_M && line(up, z.lat, z.lng) >= STRAIGHT * (up - h[0]) - h[1] && goes(z, up, true)) add(z, on, from, to, up, up, true, out);
            }
        }
        // Begun or joined after that position, but on the way past the other.
        for (double[] f : fars) {
            double from = f[0] - z.farAt, to = from + z.length;
            boolean known = f[1] > ASIDE_M || to < MIN_M || from > path.length() || on.around(f[0], true) == null;
            for (int i = first; i < out.size(); i++) known |= Math.abs(out.get(i).from - from) <= slack;
            for (double[] h : heres) known |= Math.abs(f[0] - h[0] + apart) <= slack;
            if (known) continue;
            // Towards it, and away from the first one: or the other way round for a zone that hangs on its end.
            double before = Math.max(0, f[0] - FAR_WAY_M), after = Math.min(path.length(), f[0] + FAR_WAY_M);
            double other = straight(z);
            if (apart > 0 ? f[0] - before < STEP_M || line(before, z.lat, z.lng) >= other : after - f[0] < STEP_M || line(after, z.lat, z.lng) >= other) continue;
            add(z, on, from, to, f[0], f[0], true, out);
        }
    }

    /** Which steps of the route are on the road of a zone, as far as their names tell. */
    private final class On {
        /** Whether that road is an expressway or a freeway. */
        final boolean limited;
        /** One for each step: 1 if it names the road, -1 if it is another one, 0 if that is not to be told. */
        final int[] is;

        On(SpeedZone z) {
            String road = RoadNames.read(z.road);
            limited = RoadNames.limited(road);
            is = new int[roads.size()];
            for (int i = 0; i < is.length; i++) is[i] = named(road, i);
            if (!limited) return;
            // The road may go by another name for a bridge, or by none, but nobody leaves it other than by an exit.
            for (int i = 1, on = is.length > 0 && is[0] == 1 ? 0 : -1; i < is.length; i++) {
                boolean exit = roads.get(i).kind.equals("OFF_RAMP");
                if (on >= 0 && (is[i] == 1 || exit)) for (int k = on + 1; k < i; k++) is[k] = 1;
                if (is[i] == 1) {
                    on = i;
                } else if (ramp(i) || !roads.get(i).keys.isEmpty() && begins[i + 1] - begins[i] >= OTHER_ROAD_M) {
                    on = -1;
                }
            }
            // A ramp goes by the name of the road it leads to; with a step of its own for merging, or for the last ramp, it ends there.
            for (int i = 0; i + 1 < is.length; i++) {
                if (is[i] == 1 && ramp(i) && is[i + 1] == 1 && (ramp(i + 1) || roads.get(i + 1).kind.equals("MERGE"))
                        && (i == 0 || is[i - 1] != 1)) is[i] = -1;
            }
            for (int i = 0; i < is.length; i++) if (is[i] == 0) is[i] = -1;
        }

        private boolean ramp(int i) { return roads.get(i).kind.endsWith("_RAMP"); }

        private int named(String road, int i) {
            List<String> keys = roads.get(i).keys;
            if (road.isEmpty() || keys.isEmpty()) return 0;
            if (keys.contains(road)) return 1;
            if (limited) return 0;
            if (begins[i + 1] - begins[i] < OTHER_ROAD_M) return 0;
            boolean street = road.charAt(0) == 'S', other = false;
            for (String k : keys) {
                if (RoadNames.limited(k)) return -1;
                if (k.charAt(0) != road.charAt(0)) continue;
                // 民生陸橋(中山路) may be 中山路 or not.
                if (street && (k.contains(road.substring(1)) || road.contains(k.substring(1)))) return 0;
                other = true;
            }
            return other ? -1 : 0;
        }

        /**
         * From where to where the route stays on the road around [at], by the names; or null. [surely]: only where they
         * say so. Infinite where it does so at the beginning or to the end of the route: a zone may reach beyond that.
         */
        double[] around(double at, boolean surely) {
            if (is.length == 0) return surely ? null : new double[] {Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY};
            int i = 0;
            while (i + 1 < is.length && begins[i + 1] <= at) i++;
            int least = surely ? 1 : 0;
            if (is[i] < least) return null;
            int a = i, b = i;
            while (a > 0 && is[a - 1] >= least) a--;
            while (b + 1 < is.length && is[b + 1] >= least) b++;
            return new double[] {begins[a] <= 0 ? Double.NEGATIVE_INFINITY : begins[a], begins[b + 1] >= path.length() ? Double.POSITIVE_INFINITY : begins[b + 1]};
        }

        /** Where the route next gets on to the road, or infinity. */
        double next(double at) {
            for (int i = 0; i < is.length; i++) if (is[i] == 1 && begins[i] >= at) return begins[i];
            return Double.POSITIVE_INFINITY;
        }

        /** Whether a step surely is on another road at [at]. The first one of a new route often has no name at all. */
        boolean off(double at) {
            if (is.length == 0) return false;
            int i = 0;
            while (i + 1 < is.length && begins[i + 1] <= at) i++;
            return is[i] < 0 && !(i == 0 && roads.get(0).keys.isEmpty());
        }
    }

    /** Whether the route follows the road the zone's way at its own position, the zone being [ahead] of it or behind. */
    private boolean goes(SpeedZone z, double at, boolean ahead) {
        boolean guided = !Double.isNaN(z.farLat);
        double most = guided ? Math.min(FAR_WAY_M, Math.abs(z.farAt - z.at) / 2) : WAY_M;
        double a = ahead ? at : Math.max(0, at - most), b = ahead ? Math.min(path.length(), at + most) : at;
        if (b - a < STEP_M) return false;
        if (guided) return line(ahead ? b : a, z.farLat, z.farLng) < line(at, z.farLat, z.farLng);
        double[] p = path.point(a), q = path.point(b);
        double way = Math.toDegrees(Math.atan2(q[0] - p[0], q[1] - p[1]));
        return Math.abs(((way - z.heading) % 360 + 540) % 360 - 180) < 90;
    }

    /** Whether the route passes the end of a zone's other direction here, only to turn and come back for this one. */
    private boolean turns(SpeedZone z, double at, List<double[]> heres) {
        if (Double.isNaN(z.farLat)) return false;
        for (double[] h : heres) {
            double on = z.atStart() ? h[0] - at : at - h[0];
            if (on <= 0 || on >= z.length) continue;
            double near = z.atStart() ? Math.min(path.length(), at + ANOTHER_PASS_M / 2) : Math.max(0, at - ANOTHER_PASS_M / 2);
            boolean closer = line(near, z.farLat, z.farLng) < line(at, z.farLat, z.farLng);
            if (!closer) return true;
        }
        return false;
    }

    /**
     * Adds the zone as far as the route is in it. From [sure] to [too] (in either order) it is known to be. False if it
     * is not at all. [joined]: it does not pass the start, and so has to be on the road by name all along.
     */
    private boolean add(SpeedZone z, On on, double from, double to, double sure, double too, boolean joined, List<Match> out) {
        double low = Math.min(sure, too), high = Math.max(sure, too);
        double[] road = on.around(low, joined);
        if (road == null) road = on.around(low = high, joined);
        if (road == null) return false;
        double in = Math.max(from, road[0]), end = Math.min(to, road[1]);
        // [low] is at one position and [high] at the other, or both at one, which then says nothing of the way there.
        for (double at = high + STEP_M; at < Math.min(end, path.length()); at += STEP_M) {
            if (onRoad(z, at, at - from)) continue;
            end = at;
            break;
        }
        for (double at = low - STEP_M; at > Math.max(in, 0); at -= STEP_M) {
            if (onRoad(z, at, at - from)) continue;
            in = at;
            break;
        }
        // It turned out to join, or begins inside: then so much is not enough.
        if ((in > from || from < -STEP_M) && !joined) return add(z, on, from, to, sure, too, true, out);
        if (end - Math.max(in, 0) < MIN_M || in > path.length() - MIN_M) return false;
        out.add(new Match(z, in, end, in > from, end < to));
        return true;
    }

    /** Whether the route can still be on the road of the zone at [at], which would be [metres] from its start. */
    private boolean onRoad(SpeedZone z, double at, double metres) {
        double[] p = path.point(at);
        if (Double.isNaN(z.farLat)) return near(p, z.lat, z.lng, Math.abs(metres - z.at));
        // The positions may be a little further apart than the posts have it; that is no turn-off.
        double extra = Math.max(0, straight(z) - Math.abs(z.farAt - z.at));
        return near(p, z.lat, z.lng, Math.abs(metres - z.at) + extra) && near(p, z.farLat, z.farLng, Math.abs(metres - z.farAt) + extra);
    }

    /** Metres in a straight line between the two positions of a zone. */
    private static double straight(SpeedZone z) { return SpeedZones.metres(new double[] {z.lat, z.lng}, new double[] {z.farLat, z.farLng}); }

    private static boolean near(double[] p, double lat, double lng, double road) {
        return line(p, RouteCameras.x(lng), RouteCameras.y(lat)) <= road + SpeedZones.tolerance(road);
    }

    // ---- a new route while in one --------------------------------------------------------

    /**
     * Metres along this route of the point [at] metres along the one before, below zero if it lies just behind; or NaN.
     * [car] is where the drive goes on, NaN if unknown: a route that comes by twice is not to be taken up at the other pass.
     */
    double locate(RouteZones before, double at, double car) {
        if (path.points() < 2 || before.path.points() < 2) return Double.NaN;
        double[] p = before.path.point(at);
        double found = Double.NaN, last = Double.NEGATIVE_INFINITY;
        for (int i = 1; i < path.x.length; i++) {
            double ax = path.x[i - 1], ay = path.y[i - 1], dx = path.x[i] - ax, dy = path.y[i] - ay, square = dx * dx + dy * dy;
            double t = square > 0 ? Math.max(0, Math.min(1, ((p[0] - ax) * dx + (p[1] - ay) * dy) / square)) : 0;
            if (line(p, ax + t * dx, ay + t * dy) > SAME_LINE_M) continue;
            // Coming within reach; the nearest is a little further on.
            double metres = path.metres[i - 1] + t * (path.metres[i] - path.metres[i - 1]);
            double best = line(path.point(metres), p[0], p[1]);
            for (double m = metres; m <= metres + 2 * SAME_LINE_M; m += 5) {
                double d = line(path.point(m), p[0], p[1]);
                if (d < best) {
                    best = d;
                    metres = m;
                }
            }
            boolean another = metres - last > ANOTHER_PASS_M;
            last = metres;
            if (!another) continue;
            if (Double.isNaN(car)) {
                found = metres;
                break;
            }
            if (Math.abs(metres - car) <= ELSEWHERE_M && !(Math.abs(metres - car) >= Math.abs(found - car))) found = metres;
        }
        if (found > 0) return found;
        // Reckoned a moment later than the last position, it begins further on.
        double[] start = path.point(0);
        double gap = line(start, p[0], p[1]);
        double[] old = before.path.point(at + gap);
        return gap <= SAME_FOR_M && line(old, start[0], start[1]) <= SAME_LINE_M ? -gap : Double.NaN;
    }

    /**
     * [old], a zone of the route [before] that is [at] metres along it, as it lies on this route; or null when this
     * one does not run through it.
     */
    Match carry(RouteZones before, Match old, double at, double car) { return carry(matches, before, old, at, car); }

    private Match carry(List<Match> matches, RouteZones before, Match old, double at, double car) {
        double here = locate(before, at, car), left = old.to - at;
        Match same = null;
        for (Match m : matches) if (same == null && m.zone.id.equals(old.zone.id) && m.from < (Double.isNaN(here) ? MIN_M : here + MIN_M)) same = m;
        if (Double.isNaN(here)) return same;
        double from = here - (at - old.from), along = Math.max(0, -here);
        On on = new On(old.zone);
        while (along < left && here + along <= path.length() && !on.off(here + along)
                && apart(before.path.point(at + along), path.point(here + along)) <= SAME_LINE_M + 0.02 * along) along += STEP_M / 2;
        // Where the new route ends, inside the zone, there is nothing more to compare.
        boolean whole = along >= left - STEP_M || here + along > path.length();
        if (whole && !old.leaves) return new Match(old.zone, from, old.to - old.from + from, old.joins, false);
        if (same != null) return new Match(old.zone, from, same.to, old.joins, same.leaves);
        if (whole) return new Match(old.zone, from, old.to - old.from + from, old.joins, true);
        return along >= SAME_FOR_M ? new Match(old.zone, from, here + along, old.joins, true) : null;
    }

    private static double apart(double[] a, double[] b) { return line(a, b[0], b[1]); }
}
