package app.zaxor.extension.maps;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Clean, version-independent live mobile speed camera & enforcement trailer fetcher
 * using the public Blitzer.de / Atudo API (inspired by v1rtu0s/morphe-googlemaps-blitzer).
 *
 * Off by default until enabled in Speed & Safety Cameras. Feeds live traps directly into
 * Maps' unified speed-camera alert loop without any hardcoded obfuscated Maps classes.
 *
 * Privacy & resilience hardening:
 * - Quantizes query bounding boxes to a coarse 0.20° grid cell so exact GPS coordinates are not sent.
 * - Uses AtomicBoolean + failure backoff (60s) to prevent offline/tunnel thread storms.
 * - Disables HTTP redirects and caps response size (2 MB), trap count (500), and field bounds.
 */
public final class BlitzerMobileCameras {
    public static final class Trap {
        public final double lat;
        public final double lng;
        public final int maxSpeedKmh;
        public final int typeCode;
        public final String street;

        public Trap(double lat, double lng, int maxSpeedKmh, int typeCode, String street) {
            this.lat = lat;
            this.lng = lng;
            this.maxSpeedKmh = maxSpeedKmh;
            this.typeCode = typeCode;
            this.street = street != null ? street : "";
        }
    }

    private static final long POLL_INTERVAL_MS = 180_000L; // 3 minutes adaptive throttle
    private static final long FAILURE_BACKOFF_MS = 60_000L; // 1 minute backoff when offline
    private static final double GRID_STEP_DEG = 0.20;
    private static final double BOX_HALF_DEG = 0.20;
    private static final int MAX_RESPONSE_BYTES = 2 * 1024 * 1024;
    private static final int MAX_TRAPS = 500;
    private static final int MAX_STREET_LEN = 120;

    private static volatile List<Trap> cachedTraps = Collections.emptyList();
    private static volatile long lastFetchMs = 0L;
    private static volatile long lastAttemptMs = 0L;
    private static volatile double lastCellLat = Double.NaN;
    private static volatile double lastCellLng = Double.NaN;
    private static final AtomicBoolean FETCHING = new AtomicBoolean(false);

    private BlitzerMobileCameras() {}

    public static List<Trap> getCachedTraps() {
        if (ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.BLITZER_MOBILE) {
            return Collections.emptyList();
        }
        return cachedTraps;
    }

    public static int cachedCount() {
        return getCachedTraps().size();
    }

    static double snapToGridCenter(double deg) {
        return Math.floor(deg / GRID_STEP_DEG) * GRID_STEP_DEG + (GRID_STEP_DEG * 0.5);
    }

    public static void maybeRefreshAsync(Context ctx, final double lat, final double lng) {
        if (ctx == null || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.BLITZER_MOBILE) {
            cachedTraps = Collections.emptyList();
            return;
        }
        if (!Double.isFinite(lat) || !Double.isFinite(lng) || lat < -90.0 || lat > 90.0 || lng < -180.0 || lng > 180.0) {
            return;
        }
        final double cellLat = snapToGridCenter(lat);
        final double cellLng = snapToGridCenter(lng);
        long now = System.currentTimeMillis();
        if ((now - lastAttemptMs) < FAILURE_BACKOFF_MS && lastFetchMs < lastAttemptMs) {
            return;
        }
        boolean movedCell = Double.isNaN(lastCellLat) || Math.abs(cellLat - lastCellLat) > 1e-6
                || Math.abs(cellLng - lastCellLng) > 1e-6;
        if (!movedCell && (now - lastFetchMs) < POLL_INTERVAL_MS) {
            return;
        }
        if (!FETCHING.compareAndSet(false, true)) {
            return;
        }
        lastAttemptMs = now;
        Thread t = new Thread(() -> {
            try {
                double south = Math.max(-90.0, cellLat - BOX_HALF_DEG);
                double north = Math.min(90.0, cellLat + BOX_HALF_DEG);
                double west = Math.max(-180.0, cellLng - BOX_HALF_DEG);
                double east = Math.min(180.0, cellLng + BOX_HALF_DEG);
                List<Trap> traps = fetchBox(south, west, north, east);
                if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.BLITZER_MOBILE) {
                    cachedTraps = Collections.unmodifiableList(traps);
                    lastFetchMs = System.currentTimeMillis();
                    lastCellLat = cellLat;
                    lastCellLng = cellLng;
                    ZaxorMapsPrefs.recordHit("blitzer.fetch");
                } else {
                    cachedTraps = Collections.emptyList();
                }
            } catch (Throwable ignored) {
                lastAttemptMs = System.currentTimeMillis();
            } finally {
                FETCHING.set(false);
            }
        }, "zaxor-blitzer-poll");
        t.setDaemon(true);
        t.start();
    }

    public static List<Trap> fetchBox(double south, double west, double north, double east) throws Exception {
        String endpoint = String.format(Locale.US,
                "https://cdn2.atudo.net/api/4.0/pois.php?type=ts,0,1,2,3,4,5,6&z=13&box=%.2f,%.2f,%.2f,%.2f",
                south, west, north, east);
        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
        conn.setInstanceFollowRedirects(false);
        conn.setConnectTimeout(6000);
        conn.setReadTimeout(8000);
        conn.setRequestProperty("User-Agent", "ZaxorMaps/1.0");
        try {
            if (conn.getResponseCode() != 200) return Collections.emptyList();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int total = 0;
            try (InputStream in = conn.getInputStream()) {
                int n;
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > MAX_RESPONSE_BYTES) return Collections.emptyList();
                    out.write(buf, 0, n);
                }
            }
            return parsePoisJson(new String(out.toByteArray(), StandardCharsets.UTF_8));
        } finally {
            conn.disconnect();
        }
    }

    public static List<Trap> parsePoisJson(String json) {
        if (json == null || json.isEmpty() || json.length() > MAX_RESPONSE_BYTES) return Collections.emptyList();
        try {
            JSONObject root = new JSONObject(json);
            JSONArray pois = root.optJSONArray("pois");
            if (pois == null) return Collections.emptyList();
            int limit = Math.min(pois.length(), MAX_TRAPS);
            List<Trap> out = new ArrayList<>(limit);
            for (int i = 0; i < pois.length() && out.size() < MAX_TRAPS; i++) {
                JSONObject o = pois.optJSONObject(i);
                if (o == null) continue;
                double lat = parseDouble(o.optString("lat"));
                double lng = parseDouble(o.optString("lng"));
                if (!Double.isFinite(lat) || !Double.isFinite(lng)
                        || lat < -90.0 || lat > 90.0 || lng < -180.0 || lng > 180.0) {
                    continue;
                }
                int vmax = parseInt(o.optString("vmax"), 0);
                if (vmax < 0 || vmax > 300) vmax = 0;
                int type = parseInt(o.optString("type"), 0);
                String street = o.optString("street", "");
                if (street.length() > MAX_STREET_LEN) street = street.substring(0, MAX_STREET_LEN);
                out.add(new Trap(lat, lng, vmax, type, street));
            }
            return out;
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    private static double parseDouble(String s) {
        try { return Double.parseDouble(s); } catch (Throwable t) { return Double.NaN; }
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Throwable t) { return def; }
    }
}
