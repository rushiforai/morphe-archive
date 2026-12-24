package io.github.forsigh.waze.extension.audioapps.radars;

import io.github.forsigh.waze.extension.audioapps.DebugLog;

import java.lang.reflect.Method;
import java.util.List;

/**
 * The route Waze is guiding along, as the polyline its native side reports
 * ({@code ActiveNavigationRouteNativeManagerBase.onRouteGeometryUpdatedJNI}, a protobuf of integer
 * positions). With a route the question "is this camera ahead on my road" has an exact answer: the
 * camera sits on the polyline, and the distance to it is the distance along the polyline, bends
 * included. Radarbot gets the same answer from a routing server; here Waze already has the road.
 * <p>
 * The message is read through Waze's own generated classes by reflection, so a renamed obfuscated
 * base class cannot break it: only the public protobuf message names are used, and a failure leaves
 * the radars on their free-driving mode.
 */
public final class RouteTracker {
    private static final String TAG = "ForsighRadars";
    private static final String GEOMETRY = "com.waze.jni.protos.navigate.PolylineGeometry";

    /** One immutable polyline: points, and the distance along it at each point. */
    public static final class Route {
        public final double[] lat;
        public final double[] lon;
        public final double[] cum;
        final double cosLat;
        /** Segment the car was last on: the next search starts there. */
        volatile int progress;
        /** Consecutive GPS fixes that missed this route (main thread only). */
        int offFixes;

        Route(double[] lat, double[] lon) {
            this.lat = lat;
            this.lon = lon;
            this.cum = new double[lat.length];
            double mid = lat.length == 0 ? 0 : lat[lat.length / 2];
            this.cosLat = Math.cos(Math.toRadians(mid));
            float[] buf = new float[1];
            for (int i = 1; i < lat.length; i++) {
                android.location.Location.distanceBetween(lat[i - 1], lon[i - 1], lat[i], lon[i], buf);
                cum[i] = cum[i - 1] + buf[0];
            }
        }

        public int size() {
            return lat.length;
        }

        public double length() {
            return cum.length == 0 ? 0 : cum[cum.length - 1];
        }
    }

    /** Where a point falls on the route. */
    public static final class Fit {
        /** Metres along the route. */
        public final double along;
        /** Metres between the point and the route. */
        public final double lateral;
        /** Index of the segment the point projects on. */
        public final int segment;
        /** Direction of travel on that segment (degrees). */
        public final double bearing;

        Fit(double along, double lateral, int segment, double bearing) {
            this.along = along;
            this.lateral = lateral;
            this.segment = segment;
            this.bearing = bearing;
        }
    }

    private static volatile Route route;
    private static volatile Method mParseFrom;
    private static volatile Method mGetPositionList;
    private static volatile Method mGetLat;
    private static volatile Method mGetLon;

    private RouteTracker() {
    }

    public static Route current() {
        return route;
    }

    public static boolean active() {
        Route r = route;
        return r != null && r.size() >= 2;
    }

    /** A new route (or the same one, reshaped): replaces the old one. */
    static void onGeometry(byte[] bytes, boolean dump) {
        try {
            Method parse = mParseFrom;
            Method getList = mGetPositionList;
            if (parse == null || getList == null) {
                Class<?> type = Class.forName(GEOMETRY);
                parse = type.getMethod("parseFrom", byte[].class);
                getList = type.getMethod("getPositionList");
                mParseFrom = parse;
                mGetPositionList = getList;
            }
            Object message = parse.invoke(null, (Object) bytes);
            List<?> positions = (List<?>) getList.invoke(message);
            int n = positions == null ? 0 : positions.size();
            if (n < 2) {
                DebugLog.log(TAG, "route: geometry with " + n + " point(s), ignored");
                return;
            }
            Method getLat = mGetLat;
            Method getLon = mGetLon;
            if (getLat == null || getLon == null) {
                Class<?> posType = positions.get(0).getClass();
                getLat = posType.getMethod("getLatitude");
                getLon = posType.getMethod("getLongitude");
                mGetLat = getLat;
                mGetLon = getLon;
            }
            double[] lat = new double[n];
            double[] lon = new double[n];
            for (int i = 0; i < n; i++) {
                Object p = positions.get(i);
                double la = ((Number) getLat.invoke(p)).doubleValue() / 1e6;
                double lo = ((Number) getLon.invoke(p)).doubleValue() / 1e6;
                if (Double.isNaN(la) || Double.isNaN(lo) || Math.abs(la) > 90 || Math.abs(lo) > 180) {
                    DebugLog.log(TAG, "route: coordinates out of range, ignored (unit changed?)");
                    return;
                }
                lat[i] = la;
                lon[i] = lo;
            }
            Route r = new Route(lat, lon);
            route = r;
            DebugLog.log(TAG, "route: " + n + " points, " + Math.round(r.length()) + " m");
            NavWatch.onRoute(true);
            try {
                io.github.forsigh.waze.extension.audioapps.drive.Drive.onRoute(r);
            } catch (Throwable t) {
                DebugLog.log(TAG, "route: driving assistant failed: " + t);
            }
            if (dump) {
                // test builds only: lets the drive simulator follow the exact road Waze guides along
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < n; i++) {
                    sb.append(String.format(java.util.Locale.ROOT, "%.6f,%.6f;", lat[i], lon[i]));
                    if (sb.length() > 3000 || i == n - 1) {
                        android.util.Log.i("ForsighRouteDump", sb.toString());
                        sb.setLength(0);
                    }
                }
            }
        } catch (Throwable t) {
            DebugLog.log(TAG, "route: geometry unreadable: " + t);
        }
    }

    /** Navigation over (arrived, cancelled): back to free driving. */
    public static void clear() {
        if (route != null) DebugLog.log(TAG, "route: cleared");
        route = null;
        NavWatch.onRoute(false);
        try {
            io.github.forsigh.waze.extension.audioapps.drive.Drive.onRoute(null);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Where the car is on the route, searching from where it was last: forward first (a car moves
     * ahead), then the whole route (a reroute, a jump, or an opposite-carriageway ambiguity). Null
     * when the car is farther than {@code maxLateral} metres from every segment.
     */
    public static Fit locate(Route r, double lat, double lon, double bearing, double maxLateral) {
        Fit best = locateInternal(r, lat, lon, bearing, maxLateral);
        if (best != null) {
            r.progress = best.segment;
        }
        return best;
    }

    /** Read-only counterpart of {@link #locate}, safe to call from Waze's banner arbiter thread. */
    public static Fit locateReadOnly(Route r, double lat, double lon, double bearing, double maxLateral) {
        return locateInternal(r, lat, lon, bearing, maxLateral);
    }

    private static Fit locateInternal(Route r, double lat, double lon, double bearing, double maxLateral) {
        int n = r.size();
        if (n < 2) return null;
        int prog = r.progress;
        int from = Math.max(0, prog - 8);
        int to = Math.min(n - 1, prog + 400);
        boolean hasBearing = !Double.isNaN(bearing);
        Fit best = scan(r, lat, lon, from, to, bearing, false, 75.0, maxLateral);
        boolean poorFit = best == null || best.lateral > Math.min(maxLateral, 25.0)
                || (hasBearing && angleBetween(best.bearing, bearing) > 75.0);
        if (poorFit && (from > 0 || to < n - 1)) {
            Fit full = scan(r, lat, lon, 0, n - 1, bearing, false, 75.0, maxLateral);
            if (betterFit(full, best, bearing, maxLateral)) {
                best = full;
            }
        }
        if (best == null || best.lateral > maxLateral) return null;
        if (hasBearing && angleBetween(best.bearing, bearing) > 105.0) return null;
        return best;
    }

    private static boolean betterFit(Fit candidate, Fit current, double bearing, double maxLateral) {
        if (candidate == null || candidate.lateral > maxLateral) return false;
        if (current == null || current.lateral > maxLateral) return true;
        if (!Double.isNaN(bearing)) {
            boolean candOk = angleBetween(candidate.bearing, bearing) <= 90.0;
            boolean currOk = angleBetween(current.bearing, bearing) <= 90.0;
            if (candOk != currOk) return candOk;
        }
        return candidate.lateral < current.lateral;
    }

    /**
     * A camera's place on the route, searching from {@code backMeters} behind the car's segment to
     * {@code reachMeters} ahead of it. When {@code camHeading >= 0}, segments facing the same way
     * as the camera are preferred over opposite-direction crossings or loops.
     */
    public static Fit ahead(Route r, int fromSegment, double lat, double lon,
                     double backMeters, double reachMeters, int camHeading) {
        int n = r.size();
        if (n < 2) return null;
        int anchor = Math.min(n - 1, Math.max(0, fromSegment));
        int start = Math.max(0, anchor - 1);
        double backLimit = r.cum[anchor] - Math.max(0, backMeters);
        while (start > 0 && r.cum[start] > backLimit) start--;
        double forwardLimit = r.cum[Math.min(n - 1, anchor + 1)] + reachMeters + 200;
        int end = Math.max(start + 1, anchor);
        while (end < n - 1 && r.cum[end] < forwardLimit) end++;
        boolean bidirectional = camHeading >= 360;
        double pref = camHeading < 0 ? Double.NaN : (bidirectional ? camHeading - 360 : camHeading);
        return scan(r, lat, lon, start, end, pref, bidirectional, 60.0, 50.0);
    }

    /**
     * Closest segment of [from, to] to the point. When {@code preferredBearing} is not NaN, an
     * aligned segment (within {@code dirTolDeg} and {@code dirLateralMax} metres) beats a closer
     * opposite-direction segment (divided highway, overpass, out-and-back loop).
     */
    private static Fit scan(Route r, double lat, double lon, int from, int to,
                            double preferredBearing, boolean bidirectional, double dirTolDeg, double dirLateralMax) {
        int n = r.size();
        if (n < 2) return null;
        if (from >= to) {
            from = Math.max(0, Math.min(from, n - 2));
            to = Math.min(n - 1, from + 1);
        }
        boolean checkDir = !Double.isNaN(preferredBearing);
        double dirMaxD2 = dirLateralMax * dirLateralMax;

        double bestAnyD2 = Double.MAX_VALUE;
        int bestAnyI = -1;
        double bestAnyT = 0;
        double bestAnyBearing = 0;

        double bestDirD2 = Double.MAX_VALUE;
        int bestDirI = -1;
        double bestDirT = 0;
        double bestDirBearing = 0;
        double bestDirAngle = Double.MAX_VALUE;

        double k = r.cosLat * 111320.0;
        double m = 110574.0;
        for (int i = from; i < to && i + 1 < n; i++) {
            double ax = (r.lon[i] - lon) * k, ay = (r.lat[i] - lat) * m;
            double bx = (r.lon[i + 1] - lon) * k, by = (r.lat[i + 1] - lat) * m;
            double dx = bx - ax, dy = by - ay;
            double len2 = dx * dx + dy * dy;
            if (len2 < 1e-4) continue; // duplicate vertex: has no direction
            double t = Math.max(0, Math.min(1, -(ax * dx + ay * dy) / len2));
            double px = ax + t * dx, py = ay + t * dy;
            double d2 = px * px + py * py;
            if (d2 < bestAnyD2 || (checkDir && d2 <= dirMaxD2 && d2 <= bestDirD2 + 1.0)) {
                double segBearing = Math.toDegrees(Math.atan2(dx, dy));
                segBearing = (segBearing + 360) % 360;
                if (d2 < bestAnyD2) {
                    bestAnyD2 = d2;
                    bestAnyI = i;
                    bestAnyT = t;
                    bestAnyBearing = segBearing;
                }
                if (checkDir && d2 <= dirMaxD2) {
                    double ang = angleBetween(segBearing, preferredBearing);
                    if (bidirectional) {
                        ang = Math.min(ang, angleBetween(segBearing, (preferredBearing + 180.0) % 360.0));
                    }
                    if (ang <= dirTolDeg
                            && (d2 < bestDirD2 - 1.0 || (d2 <= bestDirD2 + 1.0 && ang < bestDirAngle))) {
                        bestDirD2 = d2;
                        bestDirI = i;
                        bestDirT = t;
                        bestDirBearing = segBearing;
                        bestDirAngle = ang;
                    }
                }
            }
        }
        int bestI = bestDirI >= 0 ? bestDirI : bestAnyI;
        if (bestI < 0) return null;
        double bestT = bestDirI >= 0 ? bestDirT : bestAnyT;
        double bestD2 = bestDirI >= 0 ? bestDirD2 : bestAnyD2;
        double bestBearing = bestDirI >= 0 ? bestDirBearing : bestAnyBearing;
        double segLen = r.cum[bestI + 1] - r.cum[bestI];
        return new Fit(r.cum[bestI] + bestT * segLen, Math.sqrt(bestD2), bestI, bestBearing);
    }

    /** The point {@code along} metres from the route's start, clamped to its ends: {lat, lon, bearing}. */
    public static double[] pointAt(Route r, double along) {
        int n = r.size();
        if (n == 0) return null;
        if (n == 1 || along <= 0) return new double[] {r.lat[0], r.lon[0], n > 1 ? bearing(r, 0) : 0};
        if (along >= r.length()) return new double[] {r.lat[n - 1], r.lon[n - 1], bearing(r, n - 2)};
        int lo = 0, hi = n - 1;
        while (hi - lo > 1) {
            int mid = (lo + hi) >>> 1;
            if (r.cum[mid] <= along) lo = mid; else hi = mid;
        }
        double seg = r.cum[hi] - r.cum[lo];
        double t = seg <= 0 ? 0 : (along - r.cum[lo]) / seg;
        return new double[] {r.lat[lo] + (r.lat[hi] - r.lat[lo]) * t, r.lon[lo] + (r.lon[hi] - r.lon[lo]) * t, bearing(r, lo)};
    }

    /** Compass bearing of segment {@code i} (degrees). */
    public static double bearing(Route r, int i) {
        double dx = (r.lon[i + 1] - r.lon[i]) * r.cosLat, dy = r.lat[i + 1] - r.lat[i];
        return (Math.toDegrees(Math.atan2(dx, dy)) + 360) % 360;
    }

    private static double angleBetween(double a, double b) {
        return Math.abs(((a - b) % 360 + 540) % 360 - 180);
    }
}
