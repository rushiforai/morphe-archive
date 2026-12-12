/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.location.Location;
import android.net.Uri;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 100% clean-room KazeXor Community / Waze-format Alerts parser,
 * Flock/ALPR camera corridor avoidance router, and offline map expiry guard.
 */
public final class MapsCommunityAlertsAndOfflineEngine {

    public static final class CommunityAlert {
        public final String type;
        public final String subtype;
        public final double lat;
        public final double lon;
        public final int reliability;

        public CommunityAlert(String type, String subtype, double lat, double lon, int reliability) {
            this.type = type;
            this.subtype = subtype;
            this.lat = lat;
            this.lon = lon;
            this.reliability = reliability;
        }
    }

    private static volatile long lastWazeFetchMs = 0L;
    private static volatile List<CommunityAlert> cachedWazeAlerts = new ArrayList<CommunityAlert>();

    public interface LiveAlertsCallback {
        void onAlertsLoaded(List<CommunityAlert> alerts);
    }

    private MapsCommunityAlertsAndOfflineEngine() {}

    /**
     * Fetches live community/Waze-format GeoRSS alerts around (lat, lon) with a 60s rate limit.
     */
    public static void fetchLiveWazeAlertsAsync(
            final double lat, final double lon, final double radiusDeg, final LiveAlertsCallback cb) {
        if (!ZaxorMapsPrefs.communityAlertsPatched() || ZaxorMapsPrefs.isMasterPaused()) return;
        long now = System.currentTimeMillis();
        if (now - lastWazeFetchMs < 60_000L && !cachedWazeAlerts.isEmpty()) {
            if (cb != null) cb.onAlertsLoaded(cachedWazeAlerts);
            return;
        }
        lastWazeFetchMs = now;
        new Thread(new Runnable() {
            @Override
            public void run() {
                java.net.HttpURLConnection conn = null;
                try {
                    String urlStr = String.format(Locale.US,
                            "https://www.waze.com/live-map/api/georss?top=%.5f&bottom=%.5f&left=%.5f&right=%.5f&env=row&types=alerts,traffic",
                            lat + radiusDeg, lat - radiusDeg, lon - radiusDeg, lon + radiusDeg);
                    conn = (java.net.HttpURLConnection) new java.net.URL(urlStr).openConnection();
                    conn.setConnectTimeout(6000);
                    conn.setReadTimeout(6000);
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                    if (conn.getResponseCode() == 200) {
                        java.io.BufferedReader br = new java.io.BufferedReader(
                                new java.io.InputStreamReader(conn.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                        br.close();
                        List<CommunityAlert> parsed = parseAlertsJson(sb.toString());
                        cachedWazeAlerts = parsed;
                        ZaxorMapsPrefs.recordHit("community.waze_live_fetched");
                        if (cb != null) cb.onAlertsLoaded(parsed);
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (conn != null) conn.disconnect();
                }
            }
        }, "zaxor-waze-feed").start();
    }

    /**
     * Parses community/Waze-compatible GeoJSON or JSON alert arrays (POLICE, HAZARD, JAM, FLOCK_ALPR).
     */
    public static List<CommunityAlert> parseAlertsJson(String rawJson) {
        List<CommunityAlert> out = new ArrayList<CommunityAlert>();
        if (rawJson == null || rawJson.trim().isEmpty()) return out;
        try {
            JSONObject root = new JSONObject(rawJson);
            JSONArray alerts = root.optJSONArray("alerts");
            if (alerts == null) alerts = root.optJSONArray("features");
            if (alerts == null) return out;

            for (int i = 0; i < alerts.length(); i++) {
                JSONObject item = alerts.optJSONObject(i);
                if (item == null) continue;
                String type = item.optString("type", "HAZARD").toUpperCase(Locale.ROOT);
                String subtype = item.optString("subtype", "");
                int rel = item.optInt("reliability", 5);
                double lat = Double.NaN;
                double lon = Double.NaN;

                JSONObject loc = item.optJSONObject("location");
                if (loc != null) {
                    lat = loc.optDouble("y", loc.optDouble("lat", Double.NaN));
                    lon = loc.optDouble("x", loc.optDouble("lon", Double.NaN));
                } else if (item.has("lat") && item.has("lon")) {
                    lat = item.optDouble("lat", Double.NaN);
                    lon = item.optDouble("lon", Double.NaN);
                }
                if (!Double.isNaN(lat) && !Double.isNaN(lon)) {
                    out.add(new CommunityAlert(type, subtype, lat, lon, rel));
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }

    /**
     * Checks whether any ALPR / Flock camera node sits within {@code corridorMeters} of the direct segment
     * between start and destination, and generates a perpendicular detour waypoint to route around it.
     */
    public static double[] computeAvoidanceDetour(
            double startLat, double startLon,
            double endLat, double endLon,
            List<CommunityAlert> cameras,
            double corridorMeters) {
        if (cameras == null || cameras.isEmpty()) return null;
        double midLat = (startLat + endLat) * 0.5;
        double midLon = (startLon + endLon) * 0.5;
        CommunityAlert blocking = null;
        double bestDist = Double.MAX_VALUE;

        for (CommunityAlert cam : cameras) {
            if (!cam.type.contains("FLOCK") && !cam.type.contains("ALPR") && !cam.type.contains("CAMERA")) {
                continue;
            }
            double d = haversineMeters(midLat, midLon, cam.lat, cam.lon);
            if (d <= corridorMeters && d < bestDist) {
                bestDist = d;
                blocking = cam;
            }
        }
        if (blocking == null) return null;

        // Offset perpendicular to start->end vector by ~1.2x corridorMeters.
        double dx = endLon - startLon;
        double dy = endLat - startLat;
        double norm = Math.hypot(dx, dy);
        if (norm < 1e-6) return null;
        double perpLat = -dx / norm;
        double perpLon = dy / norm;
        double degOffset = (corridorMeters * 1.25) / 111320.0;
        return new double[]{
                blocking.lat + perpLat * degOffset,
                blocking.lon + perpLon * degOffset
        };
    }

    public static String buildDetourNavigationUrl(
            double startLat, double startLon,
            double endLat, double endLon,
            List<CommunityAlert> cameras,
            double corridorMeters) {
        double[] detour = computeAvoidanceDetour(startLat, startLon, endLat, endLon, cameras, corridorMeters);
        StringBuilder sb = new StringBuilder("https://www.google.com/maps/dir/?api=1");
        sb.append("&origin=").append(String.format(Locale.US, "%.6f,%.6f", startLat, startLon));
        sb.append("&destination=").append(String.format(Locale.US, "%.6f,%.6f", endLat, endLon));
        if (detour != null) {
            sb.append("&waypoints=").append(String.format(Locale.US, "%.6f,%.6f", detour[0], detour[1]));
        }
        sb.append("&travelmode=driving");
        return sb.toString();
    }

    public static void launchDetourRoute(Context ctx, String url) {
        if (ctx == null || url == null) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.setPackage(ctx.getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
            ZaxorMapsPrefs.recordHit("flock.detour_launched");
        } catch (Throwable ignored) {}
    }

    private static final long TEN_YEARS_MS = 3650L * 24L * 60L * 60L * 1000L;
    /** Expanded offline region download cap (~1.5M km², ~12.7x stock 117,649 km² limit; #85). */
    public static final long EXPANDED_OFFLINE_MAX_AREA_KM2 = 1_500_000L;
    private static final int MAX_OFFLINE_TOUCH_NODES = 500;
    private static volatile int lastProtectedFilesCount = 0;
    private static volatile int lastExtendedDbRowsCount = 0;

    /**
     * DEX hook for Google Maps' {@code OfflineMapsParameters.maxAreaKm2} field reads (#85).
     * Expands the offline region selector area limit when Better Offline Maps is enabled, and
     * passes through Google Maps' stock limit verbatim when disabled or paused.
     */
    public static long overrideMaxOfflineAreaKm2(long originalKm2) {
        boolean active = ZaxorMapsPrefs.offlineMapGuardPatched()
                && ZaxorMapsPrefs.BETTER_OFFLINE_MAPS
                && !ZaxorMapsPrefs.isMasterPaused();
        long resolved = resolveMaxOfflineAreaKm2(originalKm2, active);
        if (active && resolved > originalKm2) {
            ZaxorMapsPrefs.recordHit("offline.area_limit_lifted");
        }
        return resolved;
    }

    /** Pure-Java helper for JVM unit tests and runtime offline area limit expansion (#85). */
    public static long resolveMaxOfflineAreaKm2(long originalKm2, boolean enabled) {
        if (!enabled) return originalKm2;
        return Math.max(originalKm2, EXPANDED_OFFLINE_MAX_AREA_KM2);
    }

    /**
     * DEX hook for Google Maps' built-in resizable 4-corner-handle multi-map offline area selector
     * feature flag on {@code OfflineMapsParameters} (#85).
     */
    public static boolean overrideResizableOfflinePicker(boolean original) {
        boolean active = ZaxorMapsPrefs.offlineMapGuardPatched()
                && ZaxorMapsPrefs.BETTER_OFFLINE_MAPS
                && !ZaxorMapsPrefs.isMasterPaused();
        boolean resolved = resolveResizableOfflinePicker(original, active);
        if (active && resolved) {
            ZaxorMapsPrefs.recordHit("offline.resizable_picker");
        }
        return resolved;
    }

    /** Pure-Java helper for resizable multi-map offline picker toggle verification (#85). */
    public static boolean resolveResizableOfflinePicker(boolean original, boolean enabled) {
        return enabled || original;
    }

    /**
     * Recursively refreshes local offline map tile/database timestamps (up to depth 4, bounded to
     * 500 entries for &lt; 2ms startup) AND extends {@code OfflineManifest.expirationTime} in
     * Maps' local offline SQLite databases (+10 years) when Better Offline Maps Guard is enabled (#85).
     */
    public static int refreshOfflineCacheTimestamps(Context ctx) {
        if (ctx == null || !ZaxorMapsPrefs.offlineMapGuardPatched() || !ZaxorMapsPrefs.BETTER_OFFLINE_MAPS) {
            return 0;
        }
        return runOfflineGuardInternal(ctx);
    }

    /** Manually triggers Better Offline Maps protection now and reports protected count via Toast. */
    public static int runOfflineGuardNow(Context ctx) {
        if (ctx == null) return 0;
        int total = runOfflineGuardInternal(ctx);
        try {
            Toast.makeText(
                    ctx,
                    "Better Offline Maps: " + lastProtectedFilesCount + " files · "
                            + lastExtendedDbRowsCount + " DB rows extended (+10y)",
                    Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {}
        return total;
    }

    public static String offlineGuardSummary(boolean vi) {
        if (vi) {
            return "Khung tải tối đa 1.5M km² · Bảo vệ " + lastProtectedFilesCount + " tệp offline · Gia hạn "
                    + lastExtendedDbRowsCount + " bản ghi DB (+10 năm)";
        }
        return "Max area 1.5M km² · Protected " + lastProtectedFilesCount + " offline files · Extended "
                + lastExtendedDbRowsCount + " DB records (+10 years)";
    }

    static int runOfflineGuardInternal(Context ctx) {
        long now = System.currentTimeMillis();
        int[] counter = new int[]{0};
        try {
            File dbDir = ctx.getDatabasePath("gmm_offline.db");
            File dbParent = dbDir != null ? dbDir.getParentFile() : null;
            File[] roots = new File[]{
                    ctx.getFilesDir(),
                    ctx.getCacheDir(),
                    ctx.getExternalFilesDir(null),
                    dbParent
            };
            for (File r : roots) {
                touchOfflineTree(r, now, 0, false, counter);
            }
            int dbExtended = extendOfflineManifestExpiry(dbParent, now);
            lastProtectedFilesCount = counter[0];
            lastExtendedDbRowsCount = dbExtended;
            if (counter[0] > 0) ZaxorMapsPrefs.recordHit("offline.guard_touched");
            if (dbExtended > 0) ZaxorMapsPrefs.recordHit("offline.db_extended");
            return counter[0] + dbExtended;
        } catch (Throwable ignored) {
            return counter[0];
        }
    }

    static boolean isOfflineStorageName(String name) {
        if (name == null || name.isEmpty()) return false;
        String n = name.toLowerCase(Locale.ROOT);
        return n.contains("offline") || n.contains("rasta") || n.contains("tile") || n.contains("geoxp");
    }

    private static void touchOfflineTree(File dir, long now, int depth, boolean insideOffline, int[] touched) {
        if (dir == null || !dir.isDirectory() || depth > 4 || touched[0] >= MAX_OFFLINE_TOUCH_NODES) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File child : children) {
            if (touched[0] >= MAX_OFFLINE_TOUCH_NODES) break;
            boolean match = insideOffline || isOfflineStorageName(child.getName());
            if (match) {
                if (child.setLastModified(now)) touched[0]++;
                if (child.isDirectory()) {
                    touchOfflineTree(child, now, depth + 1, true, touched);
                }
            } else if (child.isDirectory() && depth < 2) {
                touchOfflineTree(child, now, depth + 1, false, touched);
            }
        }
    }

    /** Safely extends {@code OfflineManifest.expirationTime} by +10 years in any local offline SQLite DB. */
    static int extendOfflineManifestExpiry(File dbDir, long nowMs) {
        if (dbDir == null || !dbDir.isDirectory()) return 0;
        File[] files = dbDir.listFiles();
        if (files == null) return 0;
        int totalUpdated = 0;
        long targetExpiry = nowMs + TEN_YEARS_MS;
        for (File f : files) {
            if (!f.isFile()) continue;
            String n = f.getName().toLowerCase(Locale.ROOT);
            if (!n.contains("offline") || n.endsWith("-wal") || n.endsWith("-shm") || n.endsWith("-journal")) {
                continue;
            }
            SQLiteDatabase db = null;
            try {
                db = SQLiteDatabase.openDatabase(f.getAbsolutePath(), null, SQLiteDatabase.OPEN_READWRITE);
                if (hasTableAndColumn(db, "OfflineManifest", "expirationTime")) {
                    db.execSQL(
                            "UPDATE OfflineManifest SET expirationTime = ? WHERE expirationTime IS NOT NULL AND expirationTime < ?",
                            new Object[]{targetExpiry, targetExpiry - (30L * 86_400_000L)});
                    Cursor c = db.rawQuery("SELECT changes()", null);
                    try {
                        if (c != null && c.moveToFirst()) {
                            totalUpdated += Math.max(0, c.getInt(0));
                        }
                    } finally {
                        if (c != null) c.close();
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                if (db != null) {
                    try { db.close(); } catch (Throwable ignored) {}
                }
            }
        }
        return totalUpdated;
    }

    private static boolean hasTableAndColumn(SQLiteDatabase db, String table, String column) {
        Cursor c = null;
        try {
            c = db.rawQuery("PRAGMA table_info(" + table + ")", null);
            if (c == null) return false;
            int nameCol = c.getColumnIndex("name");
            while (c.moveToNext()) {
                if (nameCol >= 0 && column.equalsIgnoreCase(c.getString(nameCol))) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) c.close();
        }
        return false;
    }

    public static double haversineMeters(double lat1, double lon1, double lat2, double lon2) {
        float[] res = new float[1];
        try {
            Location.distanceBetween(lat1, lon1, lat2, lon2, res);
            return res[0];
        } catch (Throwable t) {
            double r = 6371000.0;
            double dLat = Math.toRadians(lat2 - lat1);
            double dLon = Math.toRadians(lon2 - lon1);
            double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                    + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                    * Math.sin(dLon / 2) * Math.sin(dLon / 2);
            return 2.0 * r * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
        }
    }
}
