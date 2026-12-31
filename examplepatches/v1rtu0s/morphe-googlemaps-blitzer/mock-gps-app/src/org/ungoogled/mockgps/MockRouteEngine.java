package org.ungoogled.mockgps;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Route geometry, vehicle acceleration kinematics, built-in verified Berlin test routes,
 * and parsers for custom OSRM routes, GPX tracks, and pasted map coordinates/URLs.
 */
public final class MockRouteEngine {
    private static final double EARTH_RADIUS_M = 6_371_000.0;
    public static final double ACCEL_MS2 = 3.0;
    public static final double BRAKE_DECEL_MS2 = 3.8;

    private static final Pattern MAP_COORD_PAIR_PATTERN = Pattern.compile(
            "(?:@|[?&](?:q|ll|destination|origin|saddr|daddr)=|geo:|^)\\s*(-?\\d{1,2}(?:\\.\\d+)?)\\s*[,\\s]\\s*(-?\\d{1,3}(?:\\.\\d+)?)");

    public static final class FixedTrap {
        public final String id;
        public final String name;
        public final int limitKmh;
        public final double lat;
        public final double lng;
        public final double distAlongRouteM;

        public FixedTrap(String id, String name, int limitKmh, double lat, double lng, double distAlongRouteM) {
            this.id = id;
            this.name = name;
            this.limitKmh = limitKmh;
            this.lat = lat;
            this.lng = lng;
            this.distAlongRouteM = distAlongRouteM;
        }
    }

    public static final class PlaceCandidate {
        public final double lat;
        public final double lng;
        public final String label;

        public PlaceCandidate(double lat, double lng, String label) {
            this.lat = lat;
            this.lng = lng;
            this.label = label;
        }
    }

    public static final class MockRoute {
        public final String id;
        public final String title;
        public final String subtitle;
        public final boolean custom;
        public final RouteGeometry geometry;
        public final FixedTrap[] traps;

        public MockRoute(String id, String title, String subtitle, boolean custom,
                         RouteGeometry geometry, FixedTrap[] traps) {
            this.id = id != null && !id.trim().isEmpty() ? id : "custom_" + System.currentTimeMillis();
            this.title = title != null && !title.trim().isEmpty() ? title : "Custom Route";
            this.subtitle = subtitle != null ? subtitle : formatRouteSummary(geometry.totalLengthM, traps);
            this.custom = custom;
            this.geometry = geometry;
            this.traps = traps != null ? traps : new FixedTrap[0];
        }

        public FixedTrap nextTrapAhead(double distanceM) {
            for (FixedTrap t : traps) {
                if (distanceM <= t.distAlongRouteM + 15.0) {
                    return t;
                }
            }
            return null;
        }

        public String shortLabel() {
            int arrow = title.indexOf('\u2192');
            if (arrow > 0 && arrow + 1 < title.length()) {
                return title.substring(arrow + 1).trim();
            }
            return title.length() > 30 ? title.substring(0, 29) + "\u2026" : title;
        }

        public MockRoute reversed(String newId) {
            int n = geometry.pointCount();
            double[] rev = new double[n * 2];
            for (int i = 0; i < n; i++) {
                int src = (n - 1 - i) * 2;
                rev[i * 2] = geometry.latLngs[src];
                rev[i * 2 + 1] = geometry.latLngs[src + 1];
            }
            RouteGeometry revGeom = RouteGeometry.build(rev);
            String revTitle;
            if (title.endsWith(" (Reverse)")) {
                revTitle = title.substring(0, title.length() - " (Reverse)".length());
            } else {
                String[] parts = title.split("\\s*\u2192\\s*", 2);
                if (parts.length == 2) {
                    String prefix = "";
                    String left = parts[0];
                    int dotIdx = left.indexOf(" \u00B7 ");
                    if (dotIdx >= 0) {
                        prefix = left.substring(0, dotIdx + 3);
                        left = left.substring(dotIdx + 3);
                    }
                    revTitle = prefix + parts[1] + " \u2192 " + left;
                } else {
                    revTitle = title + " (Reverse)";
                }
            }
            return new MockRoute(
                    newId,
                    revTitle,
                    formatRouteSummary(revGeom.totalLengthM, null) + " \u00B7 Reversed",
                    custom,
                    revGeom,
                    new FixedTrap[0]);
        }

        public JSONObject toJson() throws JSONException {
            JSONObject obj = new JSONObject();
            obj.put("id", id);
            obj.put("title", title);
            obj.put("subtitle", subtitle);
            obj.put("custom", custom);
            JSONArray pts = new JSONArray();
            for (int i = 0; i < geometry.latLngs.length; i += 2) {
                JSONArray p = new JSONArray();
                p.put(geometry.latLngs[i]);
                p.put(geometry.latLngs[i + 1]);
                pts.put(p);
            }
            obj.put("points", pts);
            JSONArray trapArr = new JSONArray();
            for (FixedTrap t : traps) {
                JSONObject to = new JSONObject();
                to.put("id", t.id);
                to.put("name", t.name);
                to.put("limitKmh", t.limitKmh);
                to.put("lat", t.lat);
                to.put("lng", t.lng);
                to.put("distAlongRouteM", t.distAlongRouteM);
                trapArr.put(to);
            }
            obj.put("traps", trapArr);
            return obj;
        }

        public static MockRoute fromJsonString(String raw) {
            if (raw == null || raw.trim().isEmpty()) return null;
            try {
                return fromJson(new JSONObject(raw));
            } catch (Throwable t) {
                return null;
            }
        }

        public static MockRoute fromJson(JSONObject obj) throws JSONException {
            if (obj == null) return null;
            JSONArray pts = obj.optJSONArray("points");
            if (pts == null || pts.length() < 2) return null;
            double[] coords = new double[pts.length() * 2];
            for (int i = 0; i < pts.length(); i++) {
                JSONArray p = pts.getJSONArray(i);
                double lat = p.optDouble(0, Double.NaN);
                double lng = p.optDouble(1, Double.NaN);
                if (!isValidLatLng(lat, lng)) {
                    throw new JSONException("Invalid coordinate pair at index " + i);
                }
                coords[i * 2] = lat;
                coords[i * 2 + 1] = lng;
            }
            RouteGeometry geom = RouteGeometry.build(coords);
            JSONArray trapArr = obj.optJSONArray("traps");
            FixedTrap[] traps;
            if (trapArr != null && trapArr.length() > 0) {
                traps = new FixedTrap[trapArr.length()];
                for (int i = 0; i < trapArr.length(); i++) {
                    JSONObject to = trapArr.getJSONObject(i);
                    traps[i] = new FixedTrap(
                            to.optString("id", ""),
                            to.optString("name", "Speed trap"),
                            to.optInt("limitKmh", 50),
                            to.getDouble("lat"),
                            to.getDouble("lng"),
                            to.getDouble("distAlongRouteM"));
                }
            } else {
                traps = new FixedTrap[0];
            }
            return new MockRoute(
                    obj.optString("id", "custom_route"),
                    obj.optString("title", "Custom Route"),
                    obj.optString("subtitle", formatRouteSummary(geom.totalLengthM, traps)),
                    obj.optBoolean("custom", true),
                    geom,
                    traps);
        }
    }

    /** Real fixed 50 km/h cameras verified on Blitzer.de directly along this westbound carriageway. */
    public static final FixedTrap[] FIXED_TRAPS = {
            new FixedTrap("759", "Ecke Sch\u00F6neberger Str.", 50, 52.502056, 13.376792, 365.0),
            new FixedTrap("105033", "George-C.-Marshall-Br\u00FCcke", 50, 52.505283, 13.371882, 866.0)
    };

    public static final String ROUTE_ID_DEFAULT = "berlin_reichpietschufer";
    public static final String ROUTE_ID_LOOP = "berlin_reichpietschufer_loop";
    public static final String ROUTE_TITLE = "Berlin \u00B7 Hallesches Ufer \u2192 Reichpietschufer";
    public static final String ROUTE_SUBTITLE = "1.09 km straight main road \u00B7 2 fixed 50 km/h speed traps";

    // Verified OSRM road centerline coordinates (lat, lng) along Hallesches Ufer -> Reichpietschufer FR Tiergarten
    private static final double[] PRESET_COORDS = {
            52.499369, 13.379749,
            52.499407, 13.379573,
            52.499460, 13.379407,
            52.499559, 13.379148,
            52.499628, 13.378984,
            52.499683, 13.378876,
            52.499740, 13.378779,
            52.499835, 13.378638,
            52.499932, 13.378504,
            52.500006, 13.378414,
            52.500080, 13.378331,
            52.500147, 13.378270,
            52.500214, 13.378211,
            52.500487, 13.378022,
            52.500735, 13.377848,
            52.500995, 13.377668,
            52.501254, 13.377487,
            52.501371, 13.377405,
            52.501563, 13.377221,
            52.501810, 13.376979,
            52.501849, 13.376943,
            52.501931, 13.376867,
            52.502008, 13.376792,
            52.502092, 13.376699,
            52.502227, 13.376546,
            52.502347, 13.376382,
            52.502432, 13.376241,
            52.502510, 13.376098,
            52.502570, 13.375975,
            52.502628, 13.375836,
            52.502696, 13.375665,
            52.502849, 13.375266,
            52.502912, 13.375109,
            52.502995, 13.374934,
            52.503059, 13.374820,
            52.503098, 13.374745,
            52.503166, 13.374610,
            52.503221, 13.374507,
            52.503296, 13.374381,
            52.503344, 13.374308,
            52.503392, 13.374238,
            52.503424, 13.374192,
            52.503484, 13.374114,
            52.503546, 13.374037,
            52.503626, 13.373950,
            52.503707, 13.373868,
            52.503965, 13.373626,
            52.504137, 13.373477,
            52.504188, 13.373435,
            52.504215, 13.373417,
            52.504240, 13.373401,
            52.504266, 13.373382,
            52.504290, 13.373362,
            52.504320, 13.373333,
            52.504362, 13.373292,
            52.504396, 13.373256,
            52.504492, 13.373149,
            52.504565, 13.373054,
            52.504639, 13.372952,
            52.504702, 13.372858,
            52.504764, 13.372758,
            52.504811, 13.372681,
            52.504864, 13.372583,
            52.505037, 13.372237,
            52.505051, 13.372208,
            52.505067, 13.372176,
            52.505107, 13.372080,
            52.505161, 13.371964,
            52.505231, 13.371786,
            52.505359, 13.371460,
            52.505460, 13.371206,
            52.505559, 13.370931,
            52.505648, 13.370682,
            52.505837, 13.370167,
            52.505889, 13.370003,
            52.506000, 13.369678,
            52.506058, 13.369496,
            52.506112, 13.369260,
            52.506203, 13.368862
    };

    public static final class RouteGeometry {
        public final double[] latLngs;
        public final double[] cumDistM;
        public final double totalLengthM;

        private RouteGeometry(double[] latLngs, double[] cumDistM, double totalLengthM) {
            this.latLngs = latLngs;
            this.cumDistM = cumDistM;
            this.totalLengthM = totalLengthM;
        }

        public int pointCount() {
            return latLngs.length / 2;
        }

        public double startLat() { return latLngs[0]; }
        public double startLng() { return latLngs[1]; }
        public double endLat() { return latLngs[latLngs.length - 2]; }
        public double endLng() { return latLngs[latLngs.length - 1]; }

        public static RouteGeometry build(double[] rawCoords) {
            if (rawCoords == null || rawCoords.length < 4 || (rawCoords.length & 1) != 0) {
                throw new IllegalArgumentException("Route requires at least 2 valid lat/lng points");
            }
            // Deduplicate zero-length vertices while preserving start and end geometry cleanly
            double[] clean = new double[rawCoords.length];
            int count = 0;
            clean[count++] = rawCoords[0];
            clean[count++] = rawCoords[1];
            for (int i = 2; i < rawCoords.length; i += 2) {
                double lat = rawCoords[i];
                double lng = rawCoords[i + 1];
                double prevLat = clean[count - 2];
                double prevLng = clean[count - 1];
                if (haversineM(prevLat, prevLng, lat, lng) >= 0.05) {
                    clean[count++] = lat;
                    clean[count++] = lng;
                }
            }
            if (count < 4) {
                clean[count++] = rawCoords[rawCoords.length - 2];
                clean[count++] = rawCoords[rawCoords.length - 1];
            }
            double[] coords = count == clean.length ? clean : Arrays.copyOf(clean, count);

            int n = coords.length / 2;
            double[] cum = new double[n];
            cum[0] = 0.0;
            double acc = 0.0;
            for (int i = 1; i < n; i++) {
                acc += haversineM(coords[(i - 1) * 2], coords[(i - 1) * 2 + 1], coords[i * 2], coords[i * 2 + 1]);
                cum[i] = acc;
            }
            return new RouteGeometry(coords, cum, acc);
        }

        private int segmentIndexAt(double d) {
            int n = pointCount();
            double clamped = Math.max(0.0, Math.min(totalLengthM, d));
            int lo = 0;
            int hi = n - 2;
            while (lo < hi) {
                int mid = (lo + hi + 1) >>> 1;
                if (cumDistM[mid] <= clamped) lo = mid;
                else hi = mid - 1;
            }
            return Math.max(0, Math.min(n - 2, lo));
        }

        private double segmentHeading(int segIdx) {
            return bearingDeg(
                    latLngs[segIdx * 2], latLngs[segIdx * 2 + 1],
                    latLngs[(segIdx + 1) * 2], latLngs[(segIdx + 1) * 2 + 1]);
        }

        /** @return {lat, lng, headingDeg} strictly locked onto the real road geometry. */
        public double[] sampleAtDistance(double distanceM) {
            int n = pointCount();
            double d = Math.max(0.0, Math.min(totalLengthM, distanceM));
            int i = segmentIndexAt(d);
            double segStart = cumDistM[i];
            double segEnd = cumDistM[i + 1];
            double segLen = Math.max(1e-6, segEnd - segStart);
            double f = Math.max(0.0, Math.min(1.0, (d - segStart) / segLen));

            double lat = latLngs[i * 2] + (latLngs[(i + 1) * 2] - latLngs[i * 2]) * f;
            double lng = latLngs[i * 2 + 1] + (latLngs[(i + 1) * 2 + 1] - latLngs[i * 2 + 1]) * f;

            double curH = segmentHeading(i);
            double heading = curH;
            double distFromStart = d - segStart;
            double distToEnd = segEnd - d;
            double apexWindow = Math.min(3.0, segLen * 0.25);

            if (i > 0 && distFromStart < apexWindow && apexWindow > 0.1) {
                double prevH = segmentHeading(i - 1);
                double diff = angleDiffDeg(prevH, curH);
                if (Math.abs(diff) < 120.0) {
                    heading = (prevH + diff * (0.5 + 0.5 * (distFromStart / apexWindow)) + 360.0) % 360.0;
                }
            } else if (i + 1 < n - 1 && distToEnd < apexWindow && apexWindow > 0.1) {
                double nextH = segmentHeading(i + 1);
                double diff = angleDiffDeg(curH, nextH);
                if (Math.abs(diff) < 120.0) {
                    heading = (curH + diff * (0.5 * (1.0 - (distToEnd / apexWindow))) + 360.0) % 360.0;
                }
            }

            return new double[]{lat, lng, heading};
        }
    }

    private static final RouteGeometry DEFAULT_ROUTE = RouteGeometry.build(PRESET_COORDS);
    private static final MockRoute PRESET_REICHPIETSCHUFER = new MockRoute(
            ROUTE_ID_DEFAULT, ROUTE_TITLE, ROUTE_SUBTITLE, false, DEFAULT_ROUTE, FIXED_TRAPS);
    private static final MockRoute PRESET_REICHPIETSCHUFER_LOOP = buildOutAndBackLoop();
    private static final List<MockRoute> PRESET_LIST = Collections.unmodifiableList(
            Arrays.asList(PRESET_REICHPIETSCHUFER, PRESET_REICHPIETSCHUFER_LOOP));

    private static MockRoute buildOutAndBackLoop() {
        int n = PRESET_COORDS.length / 2;
        double[] loop = new double[(n * 2 - 1) * 2];
        System.arraycopy(PRESET_COORDS, 0, loop, 0, PRESET_COORDS.length);
        int outIdx = PRESET_COORDS.length;
        for (int i = n - 2; i >= 0; i--) {
            loop[outIdx++] = PRESET_COORDS[i * 2];
            loop[outIdx++] = PRESET_COORDS[i * 2 + 1];
        }
        RouteGeometry loopGeom = RouteGeometry.build(loop);
        return new MockRoute(
                ROUTE_ID_LOOP,
                "Berlin \u00B7 Reichpietschufer Out & Back Loop",
                formatRouteSummary(loopGeom.totalLengthM, FIXED_TRAPS) + " \u00B7 Continuous loop",
                false,
                loopGeom,
                FIXED_TRAPS);
    }

    private MockRouteEngine() {}

    public static RouteGeometry defaultRoute() {
        return DEFAULT_ROUTE;
    }

    public static MockRoute defaultMockRoute() {
        return PRESET_REICHPIETSCHUFER;
    }

    public static List<MockRoute> presetRoutes() {
        return PRESET_LIST;
    }

    public static MockRoute findPreset(String id) {
        if (id == null) return null;
        for (MockRoute r : PRESET_LIST) {
            if (r.id.equals(id)) return r;
        }
        return null;
    }

    public static String formatDistance(double meters) {
        if (meters >= 1000.0) {
            return String.format(Locale.ROOT, "%.2f km", meters / 1000.0);
        }
        return String.format(Locale.ROOT, "%d m", Math.round(meters));
    }

    public static String formatRouteSummary(double meters, FixedTrap[] traps) {
        int trapCount = traps != null ? traps.length : 0;
        if (trapCount > 0) {
            return formatDistance(meters) + " \u00B7 " + trapCount + " fixed Blitzer";
        }
        return formatDistance(meters) + " \u00B7 Custom road route";
    }

    /**
     * Parses explicit coordinates or Google Maps share links / geo URIs into {lat, lng},
     * or returns null if the input appears to be an address/place query.
     */
    public static double[] parseCoordsFromText(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return null;

        // Direct "lat, lng" or "lat lng"
        String[] direct = trimmed.split("\\s*[,;\\s]+\\s*");
        if (direct.length == 2) {
            try {
                double lat = Double.parseDouble(direct[0]);
                double lng = Double.parseDouble(direct[1]);
                if (isValidLatLng(lat, lng)) {
                    return new double[]{lat, lng};
                }
            } catch (NumberFormatException ignored) {}
        }

        // URL / geo URI embedded coordinates (@lat,lng, ?q=lat,lng, destination=lat,lng, geo:lat,lng)
        Matcher m = MAP_COORD_PAIR_PATTERN.matcher(trimmed);
        while (m.find()) {
            try {
                double lat = Double.parseDouble(m.group(1));
                double lng = Double.parseDouble(m.group(2));
                if (isValidLatLng(lat, lng)) {
                    return new double[]{lat, lng};
                }
            } catch (NumberFormatException ignored) {}
        }
        return null;
    }

    public static boolean isValidLatLng(double lat, double lng) {
        return !Double.isNaN(lat) && !Double.isNaN(lng)
                && lat >= -90.0 && lat <= 90.0
                && lng >= -180.0 && lng <= 180.0;
    }

    /**
     * Parses an OSRM GeoJSON route payload (/route/v1/driving/... ?overview=full&geometries=geojson).
     */
    public static MockRoute parseOsrmRouteJson(String id, String title, String rawJson) throws JSONException {
        JSONObject root = new JSONObject(rawJson);
        String code = root.optString("code", "");
        if (!"Ok".equalsIgnoreCase(code)) {
            throw new JSONException(root.optString("message", "Routing engine returned: " + code));
        }
        JSONArray routes = root.optJSONArray("routes");
        if (routes == null || routes.length() == 0) {
            throw new JSONException("No drivable route found between these points");
        }
        JSONObject routeObj = routes.getJSONObject(0);
        JSONObject geomObj = routeObj.getJSONObject("geometry");
        JSONArray coordsArr = geomObj.getJSONArray("coordinates");
        if (coordsArr.length() < 2) {
            throw new JSONException("Route returned fewer than 2 road vertices");
        }
        double[] latLngs = new double[coordsArr.length() * 2];
        for (int i = 0; i < coordsArr.length(); i++) {
            JSONArray pair = coordsArr.getJSONArray(i);
            // GeoJSON coordinates are [longitude, latitude]
            double lng = pair.optDouble(0, Double.NaN);
            double lat = pair.optDouble(1, Double.NaN);
            if (!isValidLatLng(lat, lng)) {
                throw new JSONException("Invalid OSRM coordinate at index " + i);
            }
            latLngs[i * 2] = lat;
            latLngs[i * 2 + 1] = lng;
        }
        RouteGeometry geom = RouteGeometry.build(latLngs);
        double durationSec = routeObj.optDouble("duration", 0.0);
        String subtitle = formatDistance(geom.totalLengthM);
        if (durationSec > 5.0) {
            long mins = Math.max(1L, Math.round(durationSec / 60.0));
            subtitle += " \u00B7 ~" + mins + " min OSRM driving geometry";
        } else {
            subtitle += " \u00B7 OSRM driving geometry";
        }
        return new MockRoute(id, title, subtitle, true, geom, new FixedTrap[0]);
    }

    /**
     * Parses Nominatim /search JSON output into the best matching PlaceCandidate, or null if empty.
     */
    public static PlaceCandidate parseNominatimJson(String rawJson) throws JSONException {
        JSONArray arr = new JSONArray(rawJson);
        if (arr.length() == 0) return null;
        JSONObject first = arr.getJSONObject(0);
        double lat = Double.parseDouble(first.getString("lat"));
        double lng = Double.parseDouble(first.getString("lon"));
        String display = first.optString("display_name", "");
        String shortLabel = display;
        int comma = display.indexOf(',');
        if (comma > 0) {
            int second = display.indexOf(',', comma + 1);
            shortLabel = second > 0 ? display.substring(0, second).trim() : display;
        }
        if (shortLabel.isEmpty()) {
            shortLabel = String.format(Locale.ROOT, "%.4f, %.4f", lat, lng);
        }
        return new PlaceCandidate(lat, lng, shortLabel);
    }

    /**
     * Parses a standard GPX file (<trkpt>, <rtept>, or <wpt>) into a MockRoute offline.
     */
    public static MockRoute parseGpx(String id, String fallbackTitle, String gpxXml) throws Exception {
        if (gpxXml == null || gpxXml.trim().isEmpty()) {
            throw new IllegalArgumentException("Empty GPX file");
        }
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        try {
            dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            dbf.setFeature("http://xml.org/sax/features/external-general-entities", false);
            dbf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        } catch (Throwable ignored) {}
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.parse(new InputSource(new StringReader(gpxXml)));

        String trackName = firstTagText(doc, "name");
        String title = (trackName != null && !trackName.isEmpty()) ? trackName
                : (fallbackTitle != null && !fallbackTitle.isEmpty() ? fallbackTitle : "Imported GPX Route");

        List<Double> pts = collectGpxPoints(doc, "trkpt");
        if (pts.size() < 4) pts = collectGpxPoints(doc, "rtept");
        if (pts.size() < 4) pts = collectGpxPoints(doc, "wpt");
        if (pts.size() < 4) {
            throw new IllegalArgumentException("GPX file contains fewer than 2 track/route points");
        }
        double[] coords = new double[pts.size()];
        for (int i = 0; i < pts.size(); i++) coords[i] = pts.get(i);
        RouteGeometry geom = RouteGeometry.build(coords);
        return new MockRoute(
                id,
                title,
                formatDistance(geom.totalLengthM) + " \u00B7 GPX track (" + geom.pointCount() + " pts)",
                true,
                geom,
                new FixedTrap[0]);
    }

    private static String firstTagText(Document doc, String tag) {
        NodeList list = doc.getElementsByTagName(tag);
        if (list.getLength() > 0 && list.item(0) != null) {
            String t = list.item(0).getTextContent();
            return t != null ? t.trim() : "";
        }
        return "";
    }

    private static List<Double> collectGpxPoints(Document doc, String tag) {
        NodeList nodes = doc.getElementsByTagName(tag);
        List<Double> out = new ArrayList<>(nodes.getLength() * 2);
        for (int i = 0; i < nodes.getLength(); i++) {
            if (!(nodes.item(i) instanceof Element)) continue;
            Element el = (Element) nodes.item(i);
            String latS = el.getAttribute("lat");
            String lonS = el.getAttribute("lon");
            if (latS == null || lonS == null || latS.isEmpty() || lonS.isEmpty()) continue;
            try {
                double lat = Double.parseDouble(latS.trim());
                double lng = Double.parseDouble(lonS.trim());
                if (isValidLatLng(lat, lng)) {
                    out.add(lat);
                    out.add(lng);
                }
            } catch (NumberFormatException ignored) {}
        }
        return out;
    }

    /** Returns the next fixed speed trap ahead of distanceM (plus remaining meters), or null if all passed. */
    public static FixedTrap nextTrapAhead(double distanceM) {
        return PRESET_REICHPIETSCHUFER.nextTrapAhead(distanceM);
    }

    public static float stepVelocityMs(float currentSpeedMs, float targetSpeedMs, double dtSec) {
        if (dtSec <= 0.0) return currentSpeedMs;
        double diff = targetSpeedMs - currentSpeedMs;
        double maxDelta = (diff >= 0.0 ? ACCEL_MS2 : BRAKE_DECEL_MS2) * dtSec;
        if (Math.abs(diff) <= maxDelta) {
            return Math.max(0f, targetSpeedMs);
        }
        return (float) Math.max(0.0, currentSpeedMs + Math.copySign(maxDelta, diff));
    }

    public static double haversineM(double lat1, double lng1, double lat2, double lng2) {
        double rLat1 = Math.toRadians(lat1);
        double rLat2 = Math.toRadians(lat2);
        double dLat = rLat2 - rLat1;
        double dLng = Math.toRadians(lng2 - lng1);
        double sinLat = Math.sin(dLat * 0.5);
        double sinLng = Math.sin(dLng * 0.5);
        double a = sinLat * sinLat + Math.cos(rLat1) * Math.cos(rLat2) * sinLng * sinLng;
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0.0, 1.0 - a)));
        return EARTH_RADIUS_M * c;
    }

    public static double bearingDeg(double lat1, double lng1, double lat2, double lng2) {
        double rLat1 = Math.toRadians(lat1);
        double rLat2 = Math.toRadians(lat2);
        double dLng = Math.toRadians(lng2 - lng1);
        double y = Math.sin(dLng) * Math.cos(rLat2);
        double x = Math.cos(rLat1) * Math.sin(rLat2) - Math.sin(rLat1) * Math.cos(rLat2) * Math.cos(dLng);
        double deg = Math.toDegrees(Math.atan2(y, x));
        return (deg + 360.0) % 360.0;
    }

    public static double angleDiffDeg(double a, double b) {
        return ((b - a + 540.0) % 360.0) - 180.0;
    }
}
