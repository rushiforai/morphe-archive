package io.github.wertos97.extension.hudview;

import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Thread-safe holder of the active Waze route geometry used by the HUD corridor mask. */
public final class NavStore {
    private static final String TAG = "HudView";
    private static final NavStore INSTANCE = new NavStore();
    private static final int MAX_ROUTE_POINTS = 20000;
    private static final long ROUTE_LOG_INTERVAL_MS = 2000L;

    public static NavStore get() {
        return INSTANCE;
    }

    private final Object routeLock = new Object();
    private volatile boolean navigating;
    private volatile boolean debugRouteActive;
    private volatile RouteData route = RouteData.EMPTY;
    private List<RouteData.Pt> geometry = Collections.emptyList();
    private List<RouteData.TrafficSpan> spans = Collections.emptyList();
    private long lastRouteLogMs;
    private String lastRouteSource = "";
    private int lastSpanCount = -1;

    private NavStore() {
    }

    // ------------------------------------------------------------------ Waze hooks

    void onNavigationState(boolean active, int code) {
        if (active) {
            navigating = true;
            Log.i(TAG, "navigation state: ACTIVE code=" + code);
        } else {
            Log.i(TAG, "navigation state: inactive code=" + code);
            resetNavigation();
        }
    }

    void onRouteGeometry(byte[] data) {
        try {
            Object geometryProto = Proto.parse("com.waze.jni.protos.navigate.PolylineGeometry", data);
            List<RouteData.Pt> points = parsePoints(geometryProto);
            if (points.isEmpty()) {
                Log.w(TAG, "route geometry update: no valid points (" + (data == null ? 0 : data.length) + " bytes)");
                return;
            }
            RouteData updated;
            synchronized (routeLock) {
                geometry = points;
                debugRouteActive = false;
                updated = new RouteData(geometry, spans);
                route = updated;
            }
            logRoute("geometry", updated);
        } catch (Throwable t) {
            Log.e(TAG, "onRouteGeometry parse failed", t);
        }
    }

    void onNavigationRoute(byte[] data) {
        try {
            Object navRoute = Proto.parse("com.waze.jni.protos.navigate.NavigationRoute", data);
            if (navRoute == null) return;
            List<RouteData.Pt> points = parsePoints(Proto.invoke(navRoute, "getGeometry"));
            List<RouteData.Pt> fallbackGeometry;
            synchronized (routeLock) {
                fallbackGeometry = geometry;
            }
            List<RouteData.TrafficSpan> newSpans =
                    parseTrafficSpans(navRoute, points.isEmpty() ? fallbackGeometry : points);
            RouteData updated;
            synchronized (routeLock) {
                if (!points.isEmpty()) geometry = points;
                spans = newSpans;
                debugRouteActive = false;
                updated = new RouteData(geometry, spans);
                route = updated;
            }
            logRoute("navigationRoute", updated);
        } catch (Throwable t) {
            Log.e(TAG, "onNavigationRoute parse failed", t);
        }
    }

    void resetNavigation() {
        navigating = false;
        debugRouteActive = false;
        synchronized (routeLock) {
            geometry = Collections.emptyList();
            spans = Collections.emptyList();
            route = RouteData.EMPTY;
        }
    }

    // ------------------------------------------------------------------ debug-only injection

    void setDebugRoute(List<RouteData.Pt> pts) {
        if (pts == null || pts.size() < 2) return;
        List<RouteData.Pt> copy = new ArrayList<>(Math.min(pts.size(), MAX_ROUTE_POINTS));
        for (int i = 0; i < pts.size() && copy.size() < MAX_ROUTE_POINTS; i++) {
            copy.add(pts.get(i));
        }
        RouteData updated;
        synchronized (routeLock) {
            debugRouteActive = true;
            navigating = true;
            geometry = copy;
            spans = Collections.emptyList();
            updated = new RouteData(geometry, spans);
            route = updated;
        }
        logRoute("debug", updated);
    }

    void debugClear() {
        resetNavigation();
        Log.i(TAG, "debug route cleared");
    }

    // ------------------------------------------------------------------ snapshot

    public Snapshot snapshot() {
        Snapshot s = new Snapshot();
        s.navigating = navigating;
        s.debugRouteActive = debugRouteActive;
        s.route = route;
        return s;
    }

    public boolean isNavigating() {
        return navigating;
    }

    public static final class Snapshot {
        public boolean navigating;
        public boolean debugRouteActive;
        public RouteData route;

        public boolean hasRoute() {
            return route != null && route.pts.size() >= 2;
        }
    }

    // ------------------------------------------------------------------ protobuf parsing

    static List<RouteData.Pt> parsePoints(Object geometry) {
        if (geometry == null) return Collections.emptyList();
        List<RouteData.Pt> out = new ArrayList<>();
        try {
            Object listObj = Proto.invoke(geometry, "getPositionList");
            if (!(listObj instanceof List)) return out;
            List<?> positions = (List<?>) listObj;
            for (Object p : positions) {
                if (p == null) continue;
                if (out.size() >= MAX_ROUTE_POINTS) break;
                int rawLat = Proto.invokeInt(p, "getLatitude");
                int rawLon = Proto.invokeInt(p, "getLongitude");
                if (rawLat == 0 && rawLon == 0) continue;
                double lat = rawLat / 1000000.0;
                double lon = rawLon / 1000000.0;
                if (lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0) continue;
                out.add(new RouteData.Pt(lat, lon));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static List<RouteData.TrafficSpan> parseTrafficSpans(Object navRoute, List<RouteData.Pt> routePoints) {
        List<RouteData.TrafficSpan> out = new ArrayList<>();
        try {
            Object listObj = Proto.invoke(navRoute, "getEventsList");
            if (!(listObj instanceof List)) return out;
            for (Object event : (List<?>) listObj) {
                if (event == null) continue;
                String type = Proto.enumName(Proto.invoke(event, "getAlertType"));
                String sub = Proto.enumName(Proto.invoke(event, "getAlertSubType"));
                int roadInfo = Proto.invokeInt(event, "getRoadInfoSeverity");
                int severity = eventSeverity(type, sub, roadInfo);
                if (severity <= 0) continue;
                // The ratio range maps directly onto the current route polyline and avoids
                // over-wide event geometry covering the whole route.
                List<RouteData.Pt> pts = parseEventRatioSlice(event, routePoints);
                if (pts.size() < 2) pts = parsePoints(Proto.invoke(event, "getGeometry"));
                if (pts.size() < 2) pts = parseEventEndpoints(event);
                if (pts.size() >= 2) {
                    out.add(new RouteData.TrafficSpan(pts, severity));
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static List<RouteData.Pt> parseEventEndpoints(Object event) {
        List<RouteData.Pt> out = new ArrayList<>();
        try {
            RouteData.Pt start = parsePosition(Proto.invoke(event, "getPosStart"));
            RouteData.Pt end = parsePosition(Proto.invoke(event, "getPosEnd"));
            if (start != null && end != null
                    && (Math.abs(start.lat - end.lat) > 1e-7 || Math.abs(start.lon - end.lon) > 1e-7)) {
                out.add(start);
                out.add(end);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static RouteData.Pt parsePosition(Object pos) {
        if (pos == null) return null;
        try {
            int rawLat = Proto.invokeInt(pos, "getLatitude");
            int rawLon = Proto.invokeInt(pos, "getLongitude");
            if (rawLat == 0 && rawLon == 0) return null;
            double lat = rawLat / 1000000.0;
            double lon = rawLon / 1000000.0;
            if (lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0) return null;
            return new RouteData.Pt(lat, lon);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static List<RouteData.Pt> parseEventRatioSlice(Object event, List<RouteData.Pt> routePoints) {
        List<RouteData.Pt> out = new ArrayList<>();
        if (routePoints == null || routePoints.size() < 2) return out;
        try {
            double r0 = Proto.invokeDouble(event, "getRatioOnRoadStart");
            double r1 = Proto.invokeDouble(event, "getRatioOnRoadEnd");
            if (!(r0 >= 0.0 && r0 <= 1.0) || !(r1 >= 0.0 && r1 <= 1.0)) return out;
            if (r0 > r1) {
                double t = r0;
                r0 = r1;
                r1 = t;
            }
            if (r1 - r0 < 1e-4) return out;
            double[] cum = new double[routePoints.size()];
            for (int i = 1; i < routePoints.size(); i++) {
                RouteData.Pt a = routePoints.get(i - 1);
                RouteData.Pt b = routePoints.get(i);
                cum[i] = cum[i - 1] + Geo.distance(a.lat, a.lon, b.lat, b.lon);
            }
            double total = cum[cum.length - 1];
            if (total <= 0.0) return out;
            double d0 = r0 * total;
            double d1 = r1 * total;
            for (int i = 0; i < routePoints.size(); i++) {
                if (cum[i] >= d0 && cum[i] <= d1) out.add(routePoints.get(i));
            }
            if (out.size() < 2) {
                out.clear();
                out.add(pointAtDistance(routePoints, cum, d0));
                out.add(pointAtDistance(routePoints, cum, d1));
            }
        } catch (Throwable ignored) {
            out.clear();
        }
        return out;
    }

    private static RouteData.Pt pointAtDistance(List<RouteData.Pt> pts, double[] cum, double d) {
        int n = pts.size();
        if (d <= 0.0) return pts.get(0);
        if (d >= cum[n - 1]) return pts.get(n - 1);
        for (int i = 1; i < n; i++) {
            if (cum[i] >= d) {
                double span = cum[i] - cum[i - 1];
                double t = span <= 1e-9 ? 0.0 : (d - cum[i - 1]) / span;
                RouteData.Pt a = pts.get(i - 1);
                RouteData.Pt b = pts.get(i);
                return new RouteData.Pt(a.lat + (b.lat - a.lat) * t, a.lon + (b.lon - a.lon) * t);
            }
        }
        return pts.get(n - 1);
    }

    /** 0 = no congestion colour, 1 = slow, 2 = heavy, 3 = standstill, 4 = closed. */
    static int eventSeverity(String type, String sub, int roadInfoSeverity) {
        if ("ROAD_CLOSED".equals(type) || "SYSTEM_ROAD_CLOSED".equals(type)
                || (sub != null && sub.startsWith("ROAD_CLOSED"))) {
            return 4;
        }
        boolean jamType = "JAM".equals(type);
        boolean trafficInfo = "TRAFFIC_INFO".equals(type);
        boolean jamSubtype = sub != null && sub.startsWith("JAM_");
        // Generic TRAFFIC_INFO without a jam subtype/severity is not a jam; treating every
        // such event as congestion painted the whole route with the pulse overlay.
        if (!jamType && !jamSubtype && !(trafficInfo && roadInfoSeverity > 0)) return 0;
        if (sub != null) {
            if (sub.contains("STAND_STILL")) return 4;
            if (sub.contains("HEAVY")) return 3;
            if (sub.contains("MODERATE")) return 2;
            if (sub.contains("LIGHT")) return 1;
        }
        if (roadInfoSeverity > 0) return Math.max(1, Math.min(4, roadInfoSeverity));
        return jamType ? 2 : 0;
    }

    private void logRoute(String source, RouteData r) {
        long now = System.currentTimeMillis();
        int count = r == null ? 0 : r.pts.size();
        int spanCount = r == null ? 0 : r.spans.size();
        boolean changed = !source.equals(lastRouteSource) || spanCount != lastSpanCount;
        if (!changed && lastRouteLogMs != 0 && now - lastRouteLogMs < ROUTE_LOG_INTERVAL_MS) return;
        lastRouteLogMs = now;
        lastRouteSource = source;
        lastSpanCount = spanCount;
        long total = r == null ? 0 : Math.round(r.totalMeters);
        Log.i(TAG, "route update[" + source + "]: pts=" + count + " len=" + total + "m"
                + " spans=" + spanCount + " navigating=" + navigating + " debug=" + debugRouteActive);
    }
}
