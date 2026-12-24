package fr.josselinonduty.snapchat.travel;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import fr.josselinonduty.snapchat.tools.LinkTools;
import fr.josselinonduty.snapchat.tools.Net;

/**
 * Geocoding + routing helpers for the Fake Traveler screens. Nominatim resolves addresses and
 * "lat, lon" coordinates; OSRM returns a road-following polyline for Routes and Schedules.
 */
public final class TravelGeo {
    private static final Pattern COORDS = Pattern.compile(
            "^\\s*(-?\\d{1,2}(?:\\.\\d+)?)\\s*[,;\\s]\\s*(-?\\d{1,3}(?:\\.\\d+)?)\\s*$");

    public static final class Place {
        public final String name;
        public final String fullName;
        public final double lat;
        public final double lon;

        public Place(String name, String fullName, double lat, double lon) {
            this.name = name;
            this.fullName = fullName;
            this.lat = lat;
            this.lon = lon;
        }
    }

    private TravelGeo() {}

    /** Accepts "lat, lon" / "lat lon" / "lat;lon". Returns null when not a coordinate pair. */
    public static double[] parseCoordinates(String query) {
        if (query == null) return null;
        try {
            Matcher m = COORDS.matcher(query.trim());
            if (!m.matches()) return null;
            double lat = Double.parseDouble(m.group(1));
            double lon = Double.parseDouble(m.group(2));
            if (Double.isNaN(lat) || Double.isNaN(lon) || lat < -90 || lat > 90 || lon < -180 || lon > 180) return null;
            return new double[]{lat, lon};
        } catch (Throwable t) {
            return null;
        }
    }

    public static String shortLabel(String displayName) {
        if (displayName == null) return "";
        String s = displayName;
        int comma = s.indexOf(',');
        if (comma > 0) s = s.substring(0, comma);
        s = s.trim();
        return s.length() > 34 ? s.substring(0, 34) + "…" : s;
    }

    /** Blocking search. Call from a worker thread. Returns null when nothing matched/offline. */
    public static Place geocode(String query) {
        final String q = query == null ? "" : query.trim();
        if (q.isEmpty()) return null;
        double[] c = parseCoordinates(q);
        if (c != null) {
            String label = String.format(Locale.US, "%.5f, %.5f", c[0], c[1]);
            return new Place(label, label, c[0], c[1]);
        }
        try {
            String url = "https://nominatim.openstreetmap.org/search?format=json&limit=1&q=" + LinkTools.urlEncode(q);
            Net.Response resp = Net.get(url, Net.MAP_UA, 1_000_000, 15000);
            if (resp.code == 200) {
                JSONArray arr = new JSONArray(resp.text());
                if (arr.length() > 0) {
                    JSONObject o = arr.getJSONObject(0);
                    String full = o.optString("display_name", q);
                    return new Place(shortLabel(full), full, o.getDouble("lat"), o.getDouble("lon"));
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Blocking OSRM driving route. Returns null on any failure. Call from a worker thread. */
    public static List<LocationSpoofer.LatLng> fetchRoute(List<LocationSpoofer.LatLng> stops) {
        if (stops == null || stops.size() < 2) return null;
        try {
            StringBuilder url = new StringBuilder("https://router.project-osrm.org/route/v1/driving/");
            for (int i = 0; i < stops.size(); i++) {
                if (i > 0) url.append(';');
                url.append(String.format(Locale.US, "%.6f,%.6f", stops.get(i).lon, stops.get(i).lat));
            }
            url.append("?overview=full&geometries=geojson&steps=false");
            Net.Response resp = Net.get(url.toString(), Net.MAP_UA, 2_000_000, 15000);
            if (resp.code != 200) return null;
            JSONObject root = new JSONObject(resp.text());
            if (!"Ok".equals(root.optString("code"))) return null;
            JSONArray routes = root.getJSONArray("routes");
            JSONArray coords = routes.getJSONObject(0).getJSONObject("geometry").getJSONArray("coordinates");
            List<LocationSpoofer.LatLng> pts = new ArrayList<>();
            for (int i = 0; i < coords.length(); i++) {
                JSONArray c = coords.getJSONArray(i);
                pts.add(new LocationSpoofer.LatLng(c.getDouble(1), c.getDouble(0)));
            }
            return pts.size() >= 2 ? pts : null;
        } catch (Throwable t) {
            return null;
        }
    }
}
