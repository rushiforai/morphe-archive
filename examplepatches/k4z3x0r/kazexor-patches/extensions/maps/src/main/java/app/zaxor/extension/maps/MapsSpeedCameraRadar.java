/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/maps/src/main/java/app/zaxor/extension/maps/MapsSpeedCameraRadar.java
// Java / Android API 26+ / 100% Clean-Room Offline OSM Speed Camera, ALPR Radar, Heading-Cone Filter & Speeding Chime

package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.location.Location;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.SystemClock;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 100% clean-room KazeXor offline OSM Speed Camera &amp; ALPR/Flock radar, Waze-style speeding
 * chime, and unified clean-room external road-alert broadcast receiver.
 *
 * <p>Uses spherical forward azimuth with a {@code ±45°} travel-cone filter so opposite-lane
 * cameras do not cause false alarms, plus strict cooldown hysteresis and {@link MapsAppLock} /
 * Master Pause enforcement.
 */
public final class MapsSpeedCameraRadar {
    public static final String ACTION_EXTERNAL_ROAD_ALERT = "app.zaxor.maps.ROAD_ALERT";
    public static final String PREFS_FILE = "zaxor_maps_camera_radar";
    public static final String KEY_CAMERAS_JSON = "camera_nodes_json";

    public static final String TYPE_SPEED = "SPEED";
    public static final String TYPE_RED_LIGHT = "RED_LIGHT";
    public static final String TYPE_AVG_SPEED = "AVG_SPEED";
    public static final String TYPE_ALPR = "ALPR";

    public static final int MAX_CAMERAS = 10_000;
    public static final int MAX_DATASET_CHARS = 1_048_576;
    public static final float FORWARD_CONE_DEG = 45.0f;
    private static final float MIN_HEADING_SPEED_MS = 2.8f; // ~10 km/h
    private static final long CAMERA_CHIME_COOLDOWN_MS = 12_000L;
    private static final long SPEED_CHIME_COOLDOWN_MS = 15_000L;
    private static final int SPEEDING_HYSTERESIS_KMH = 3;
    private static final long EXTERNAL_ALERT_TTL_MS = 20_000L;

    private static final Pattern GPX_CAM_WPT = Pattern.compile(
            "<wpt\\b[^>]*lat=[\"']([-+]?[0-9]+(?:\\.[0-9]+)?)[\"'][^>]*lon=[\"']([-+]?[0-9]+(?:\\.[0-9]+)?)[\"'][^>]*>(.*?)</wpt>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern XML_NAME_TAG = Pattern.compile(
            "<name\\b[^>]*>(.*?)</name>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern DIGITS_LIMIT = Pattern.compile("\\b([1-9][0-9]|1[0-5][0-9])\\b");

    public static final class CameraNode {
        public final double lat;
        public final double lng;
        public final String type;
        public final int limitKmh;
        public final float directionDeg; // -1 if omnidirectional
        public final String label;

        public CameraNode(double lat, double lng, String type, int limitKmh, float directionDeg, String label) {
            this.lat = lat;
            this.lng = lng;
            this.type = normalizeType(type);
            this.limitKmh = (limitKmh >= 10 && limitKmh <= 160) ? limitKmh : 0;
            this.directionDeg = (directionDeg >= 0f && directionDeg < 360f) ? directionDeg : -1f;
            this.label = MapsLocalPlacesVault.sanitize(label, 64);
        }
    }

    public static final class AlertMatch {
        public final CameraNode camera;
        public final int distanceMeters;
        public final boolean shouldChime;

        public AlertMatch(CameraNode camera, int distanceMeters, boolean shouldChime) {
            this.camera = camera;
            this.distanceMeters = distanceMeters;
            this.shouldChime = shouldChime;
        }
    }

    public static final class ExternalAlert {
        public final String label;
        public final int speedLimitKmh;
        public final int distanceMeters;
        public final long receivedElapsedMs;

        public ExternalAlert(String label, int speedLimitKmh, int distanceMeters, long receivedElapsedMs) {
            this.label = MapsLocalPlacesVault.sanitize(label, 32);
            this.speedLimitKmh = (speedLimitKmh >= 10 && speedLimitKmh <= 160) ? speedLimitKmh : -1;
            this.distanceMeters = distanceMeters >= 0 ? Math.min(distanceMeters, 10_000) : -1;
            this.receivedElapsedMs = receivedElapsedMs;
        }
    }

    private static volatile List<CameraNode> cachedCameras = Collections.emptyList();
    private static volatile boolean camerasLoaded;
    private static volatile AlertMatch activeMatch;
    private static volatile ExternalAlert externalAlert;
    private static volatile boolean speedingChimeActive;
    private static volatile int activeOverspeedKmh;
    private static volatile int activePostedLimitKmh;
    private static volatile long lastCameraChimeMs;
    private static volatile long lastSpeedChimeMs;
    private static BroadcastReceiver externalReceiver;

    private MapsSpeedCameraRadar() {}

    public static String normalizeType(String raw) {
        if (raw == null) return TYPE_SPEED;
        String up = raw.trim().toUpperCase(Locale.ROOT);
        if (up.contains("ALPR") || up.contains("FLOCK") || up.contains("LPR")) return TYPE_ALPR;
        if (up.contains("RED") || up.contains("LIGHT") || up.contains("SIGNAL")) return TYPE_RED_LIGHT;
        if (up.contains("AVG") || up.contains("AVERAGE") || up.contains("ZONE")) return TYPE_AVG_SPEED;
        return TYPE_SPEED;
    }

    /** Computes spherical initial bearing in [0, 360) degrees from point A to point B. */
    public static float computeBearingDegrees(double lat1, double lng1, double lat2, double lng2) {
        double rLat1 = Math.toRadians(lat1);
        double rLat2 = Math.toRadians(lat2);
        double dLng = Math.toRadians(lng2 - lng1);
        double y = Math.sin(dLng) * Math.cos(rLat2);
        double x = Math.cos(rLat1) * Math.sin(rLat2) - Math.sin(rLat1) * Math.cos(rLat2) * Math.cos(dLng);
        double deg = Math.toDegrees(Math.atan2(y, x));
        return (float) ((deg + 360.0) % 360.0);
    }

    /** Smallest angular separation in [0, 180] degrees between two headings. */
    public static float angularDiffDegrees(float a, float b) {
        float diff = Math.abs((a - b) % 360f);
        return diff > 180f ? (360f - diff) : diff;
    }

    /** Parses user-supplied OSM/JSON/CSV/GPX camera datasets cleanly (zero external network needed). */
    public static List<CameraNode> parseCameraDataset(String raw) {
        if (raw == null || raw.isEmpty() || raw.length() > MAX_DATASET_CHARS) return Collections.emptyList();
        String trimmed = raw.trim();
        if (trimmed.startsWith("[") || trimmed.startsWith("{")) {
            return parseJsonCameras(trimmed);
        }
        if (trimmed.contains("<wpt")) {
            return parseGpxCameras(trimmed);
        }
        return parseCsvCameras(trimmed);
    }

    private static List<CameraNode> parseJsonCameras(String json) {
        List<CameraNode> out = new ArrayList<>();
        try {
            JSONArray arr;
            if (json.startsWith("[")) {
                arr = new JSONArray(json);
            } else {
                JSONObject root = new JSONObject(json);
                arr = root.optJSONArray("elements");
                if (arr == null) arr = root.optJSONArray("cameras");
                if (arr == null) return out;
            }
            int n = Math.min(arr.length(), MAX_CAMERAS);
            for (int i = 0; i < n; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                double lat = o.optDouble("lat", Double.NaN);
                double lng = o.optDouble("lon", o.optDouble("lng", Double.NaN));
                if (!MapsLocalPlacesVault.isValidCoord(lat, lng)) continue;
                JSONObject tags = o.optJSONObject("tags");
                String type = o.optString("type", "");
                int limit = o.optInt("limit", 0);
                float dir = (float) o.optDouble("dir", -1.0);
                String label = o.optString("label", "");
                if (tags != null) {
                    String surv = tags.optString("surveillance:type", "");
                    String hwy = tags.optString("highway", "");
                    if ("ALPR".equalsIgnoreCase(surv) || tags.has("manufacturer") && tags.optString("manufacturer").toLowerCase(Locale.ROOT).contains("flock")) {
                        type = TYPE_ALPR;
                    } else if ("speed_camera".equalsIgnoreCase(hwy)) {
                        type = TYPE_SPEED;
                    }
                    if (limit <= 0) {
                        limit = parseLimitFromText(tags.optString("maxspeed", ""));
                    }
                    if (dir < 0f && tags.has("direction")) {
                        try { dir = Float.parseFloat(tags.optString("direction", "-1")); } catch (NumberFormatException ignored) {}
                    }
                    if (label.isEmpty()) label = tags.optString("name", "");
                }
                out.add(new CameraNode(lat, lng, type, limit, dir, label));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private static List<CameraNode> parseCsvCameras(String csv) {
        List<CameraNode> out = new ArrayList<>();
        String[] lines = csv.split("\\r?\\n");
        for (String line : lines) {
            if (out.size() >= MAX_CAMERAS) break;
            String s = line.trim();
            if (s.isEmpty() || s.startsWith("#") || s.toLowerCase(Locale.ROOT).startsWith("lat")) continue;
            String[] cols = s.split(",");
            if (cols.length < 2) continue;
            try {
                double lat = Double.parseDouble(cols[0].trim());
                double lng = Double.parseDouble(cols[1].trim());
                if (!MapsLocalPlacesVault.isValidCoord(lat, lng)) continue;
                String type = cols.length >= 3 ? cols[2].trim() : TYPE_SPEED;
                int limit = cols.length >= 4 ? parseLimitFromText(cols[3].trim()) : 0;
                float dir = -1f;
                if (cols.length >= 5) {
                    try { dir = Float.parseFloat(cols[4].trim()); } catch (NumberFormatException ignored) {}
                }
                String label = cols.length >= 6 ? cols[5].trim() : "";
                out.add(new CameraNode(lat, lng, type, limit, dir, label));
            } catch (NumberFormatException ignored) {}
        }
        return out;
    }

    private static List<CameraNode> parseGpxCameras(String gpx) {
        List<CameraNode> out = new ArrayList<>();
        Matcher m = GPX_CAM_WPT.matcher(gpx);
        while (m.find() && out.size() < MAX_CAMERAS) {
            try {
                double lat = Double.parseDouble(m.group(1));
                double lng = Double.parseDouble(m.group(2));
                if (!MapsLocalPlacesVault.isValidCoord(lat, lng)) continue;
                String body = m.group(3);
                Matcher nm = XML_NAME_TAG.matcher(body);
                String name = nm.find() ? nm.group(1) : "";
                int limit = parseLimitFromText(name);
                out.add(new CameraNode(lat, lng, name, limit, -1f, name));
            } catch (NumberFormatException ignored) {}
        }
        return out;
    }

    private static int parseLimitFromText(String raw) {
        if (raw == null || raw.isEmpty()) return 0;
        Matcher m = DIGITS_LIMIT.matcher(raw);
        if (!m.find()) return 0;
        try {
            return Integer.parseInt(m.group(1));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    public static String serializeCameras(List<CameraNode> list) {
        JSONArray arr = new JSONArray();
        if (list != null) {
            int n = Math.min(list.size(), MAX_CAMERAS);
            for (int i = 0; i < n; i++) {
                CameraNode c = list.get(i);
                if (c == null) continue;
                try {
                    JSONObject o = new JSONObject();
                    o.put("lat", c.lat);
                    o.put("lon", c.lng);
                    o.put("type", c.type);
                    if (c.limitKmh > 0) o.put("limit", c.limitKmh);
                    if (c.directionDeg >= 0f) o.put("dir", c.directionDeg);
                    if (!c.label.isEmpty()) o.put("label", c.label);
                    arr.put(o);
                } catch (Throwable ignored) {}
            }
        }
        return arr.toString();
    }

    /** Pure-Java deterministic camera & speeding evaluator (used both at runtime and in unit tests). */
    public static AlertMatch evaluateCameras(
            List<CameraNode> nodes,
            double lat,
            double lng,
            float speedMs,
            float bearingDeg,
            boolean hasBearing,
            int radiusM,
            long nowMs
    ) {
        if (nodes == null || nodes.isEmpty() || !MapsLocalPlacesVault.isValidCoord(lat, lng)) {
            return null;
        }
        int effectiveRadius = ZaxorMapsPrefs.clampRadarRadiusM(radiusM);
        boolean filterCone = hasBearing && speedMs >= MIN_HEADING_SPEED_MS;
        CameraNode best = null;
        double bestDist = Double.MAX_VALUE;

        for (CameraNode cam : nodes) {
            if (cam == null) continue;
            // Fast bounding-box rejection (~0.02 deg ~= 2.2 km)
            if (Math.abs(cam.lat - lat) > 0.025 || Math.abs(cam.lng - lng) > 0.025) continue;
            double dist = MapsGpxRecorder.haversineMeters(lat, lng, cam.lat, cam.lng);
            if (dist > effectiveRadius) continue;
            if (filterCone) {
                float bearingToCam = computeBearingDegrees(lat, lng, cam.lat, cam.lng);
                if (angularDiffDegrees(bearingDeg, bearingToCam) > FORWARD_CONE_DEG) continue;
                if (cam.directionDeg >= 0f && angularDiffDegrees(bearingDeg, cam.directionDeg) > 65.0f) continue;
            }
            if (dist < bestDist) {
                bestDist = dist;
                best = cam;
            }
        }
        if (best == null) return null;
        boolean chime = (lastCameraChimeMs == 0L || nowMs < lastCameraChimeMs || (nowMs - lastCameraChimeMs) >= CAMERA_CHIME_COOLDOWN_MS);
        if (chime) {
            lastCameraChimeMs = nowMs;
        }
        return new AlertMatch(best, (int) Math.round(bestDist), chime);
    }

    /** Evaluates Waze-style speeding chime hysteresis & cooldown against effective posted speed limit. */
    public static boolean evaluateSpeedingChime(int currentKmh, int postedLimitKmh, long nowMs) {
        if (postedLimitKmh < 10 || currentKmh < 0 || currentKmh > 300) {
            speedingChimeActive = false;
            return false;
        }
        if (currentKmh >= postedLimitKmh + SPEEDING_HYSTERESIS_KMH) {
            speedingChimeActive = true;
            activeOverspeedKmh = currentKmh;
            activePostedLimitKmh = postedLimitKmh;
            if (lastSpeedChimeMs == 0L || nowMs < lastSpeedChimeMs || (nowMs - lastSpeedChimeMs) >= SPEED_CHIME_COOLDOWN_MS) {
                lastSpeedChimeMs = nowMs;
                return true;
            }
            return false;
        }
        if (currentKmh <= postedLimitKmh) {
            speedingChimeActive = false;
        }
        return false;
    }

    public static void onLocationFix(Context ctx, Location loc) {
        if (ctx == null || loc == null || !ZaxorMapsPrefs.speedCameraRadarPatched() || ZaxorMapsPrefs.isMasterPaused()) {
            activeMatch = null;
            speedingChimeActive = false;
            return;
        }
        ensureLoaded(ctx);
        long now = SystemClock.elapsedRealtime();
        float speedMs = loc.hasSpeed() ? Math.max(0f, loc.getSpeed()) : 0f;
        int curKmh = Math.round(speedMs * 3.6f);

        if (ZaxorMapsPrefs.onlineCameraFeedsPatched()
                && (ZaxorMapsPrefs.OSM_LIVE_CAMERAS || ZaxorMapsPrefs.BLITZER_LIVE_CAMERAS)) {
            MapsOnlineCameraFeedAndVoiceEngine.fetchNearbyOsmCamerasAsync(ctx, loc.getLatitude(), loc.getLongitude());
        }
        if (ZaxorMapsPrefs.SPEED_CAM_RADAR_ENABLED
                || (ZaxorMapsPrefs.onlineCameraFeedsPatched()
                        && (ZaxorMapsPrefs.OSM_LIVE_CAMERAS || ZaxorMapsPrefs.BLITZER_LIVE_CAMERAS))) {
            List<CameraNode> combined = cachedCameras;
            List<MapsOnlineCameraFeedAndVoiceEngine.OnlineCameraPoint> liveOnline =
                    MapsOnlineCameraFeedAndVoiceEngine.getCachedCameras();
            if (liveOnline != null && !liveOnline.isEmpty()) {
                List<CameraNode> merged = new ArrayList<CameraNode>(cachedCameras.size() + liveOnline.size());
                merged.addAll(cachedCameras);
                for (MapsOnlineCameraFeedAndVoiceEngine.OnlineCameraPoint p : liveOnline) {
                    String cat = "red_light".equals(p.kind) ? TYPE_RED_LIGHT : TYPE_SPEED;
                    merged.add(new CameraNode(p.lat, p.lon, cat, p.maxSpeedKmh, -1f, p.source + " " + p.kind));
                }
                combined = merged;
            }
            AlertMatch match = evaluateCameras(
                    combined, loc.getLatitude(), loc.getLongitude(),
                    speedMs, loc.getBearing(), loc.hasBearing(),
                    ZaxorMapsPrefs.SPEED_CAM_RADIUS_M, now);
            activeMatch = match;
            if (match != null && match.shouldChime) {
                playChime(ToneGenerator.TONE_PROP_BEEP2, 160);
                ZaxorMapsPrefs.recordHit("speed_cam_radar.alert");
            }
        } else {
            activeMatch = null;
        }

        if (ZaxorMapsPrefs.SPEEDING_CHIME_ENABLED) {
            int limit = resolveEffectiveSpeedLimit(now);
            if (evaluateSpeedingChime(curKmh, limit, now)) {
                playChime(ToneGenerator.TONE_PROP_ACK, 180);
                ZaxorMapsPrefs.recordHit("speeding_chime.triggered");
            }
        } else {
            speedingChimeActive = false;
        }
    }

    private static int resolveEffectiveSpeedLimit(long nowMs) {
        int vmLimit = MapsVietmapWidget.latestSpeedLimitKmh();
        if (vmLimit > 0) return vmLimit;
        AlertMatch m = activeMatch;
        if (m != null && m.camera.limitKmh > 0) return m.camera.limitKmh;
        ExternalAlert ext = currentExternalAlert(nowMs);
        if (ext != null && ext.speedLimitKmh > 0) return ext.speedLimitKmh;
        return ZaxorMapsPrefs.SPEED_ALERT_KMH > 0 ? ZaxorMapsPrefs.SPEED_ALERT_KMH : -1;
    }

    private static ExternalAlert currentExternalAlert(long nowMs) {
        ExternalAlert a = externalAlert;
        if (a == null) return null;
        long age = nowMs - a.receivedElapsedMs;
        return (age >= 0L && age <= EXTERNAL_ALERT_TTL_MS) ? a : null;
    }

    public static String hudBadge() {
        if (!ZaxorMapsPrefs.speedCameraRadarPatched() || ZaxorMapsPrefs.isMasterPaused()) return "";
        StringBuilder sb = new StringBuilder(32);
        AlertMatch m = activeMatch;
        if (m != null) {
            sb.append(TYPE_ALPR.equals(m.camera.type) ? "ALPR " : "CAM ");
            if (m.camera.limitKmh > 0) sb.append(m.camera.limitKmh).append(' ');
            sb.append(MapsVietmapWidgetReader.formatDistance(m.distanceMeters));
        }
        ExternalAlert ext = currentExternalAlert(SystemClock.elapsedRealtime());
        if (ext != null) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(ext.label.isEmpty() ? "ALT" : ext.label);
            if (ext.distanceMeters >= 0) {
                sb.append(' ').append(MapsVietmapWidgetReader.formatDistance(ext.distanceMeters));
            }
        }
        if (speedingChimeActive && activePostedLimitKmh > 0) {
            if (sb.length() > 0) sb.append(' ');
            sb.append("OVER ").append(activeOverspeedKmh).append('/').append(activePostedLimitKmh);
        }
        return sb.toString();
    }

    public static boolean isAlertActive() {
        return activeMatch != null || speedingChimeActive || currentExternalAlert(SystemClock.elapsedRealtime()) != null;
    }

    public static synchronized void onForegroundResume(Activity activity) {
        if (activity == null || !ZaxorMapsPrefs.speedCameraRadarPatched() || ZaxorMapsPrefs.isMasterPaused()) {
            onForegroundPause(activity);
            return;
        }
        ensureLoaded(activity);
        if (ZaxorMapsPrefs.EXTERNAL_ALERT_BRIDGE && externalReceiver == null) {
            BroadcastReceiver rx = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent intent) {
                    if (intent == null || !ACTION_EXTERNAL_ROAD_ALERT.equals(intent.getAction())) return;
                    if (ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.EXTERNAL_ALERT_BRIDGE) return;
                    String label = intent.getStringExtra("label");
                    int limit = intent.getIntExtra("speed_limit_kmh", -1);
                    int dist = intent.getIntExtra("distance_m", -1);
                    externalAlert = new ExternalAlert(label, limit, dist, SystemClock.elapsedRealtime());
                    ZaxorMapsPrefs.recordHit("external_alert.received");
                    MapsLiveHud.refreshIfAttached();
                }
            };
            if (MapsAndroid18CompatGuard.safeRegisterReceiver(
                    activity.getApplicationContext(), rx, new IntentFilter(ACTION_EXTERNAL_ROAD_ALERT), true)) {
                externalReceiver = rx;
            }
        }
    }

    public static synchronized void onForegroundPause(Context ctx) {
        if (externalReceiver != null && ctx != null) {
            try {
                ctx.getApplicationContext().unregisterReceiver(externalReceiver);
            } catch (Throwable ignored) {}
            externalReceiver = null;
        }
    }

    private static void ensureLoaded(Context ctx) {
        if (camerasLoaded || ctx == null) return;
        SharedPreferences p = ctx.getApplicationContext().getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE);
        cachedCameras = parseCameraDataset(p.getString(KEY_CAMERAS_JSON, ""));
        camerasLoaded = true;
    }

    public static int cameraCount(Context ctx) {
        ensureLoaded(ctx);
        return cachedCameras.size();
    }

    public static int importDataset(Context ctx, String raw) {
        if (ctx == null) return 0;
        List<CameraNode> parsed = parseCameraDataset(raw);
        if (parsed.isEmpty()) return 0;
        cachedCameras = parsed;
        camerasLoaded = true;
        ctx.getApplicationContext().getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
                .edit().putString(KEY_CAMERAS_JSON, serializeCameras(parsed)).apply();
        ZaxorMapsPrefs.recordHit("speed_cam_radar.imported");
        return parsed.size();
    }

    public static void clearCameras(Context ctx) {
        cachedCameras = Collections.emptyList();
        camerasLoaded = true;
        activeMatch = null;
        if (ctx != null) {
            ctx.getApplicationContext().getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
                    .edit().remove(KEY_CAMERAS_JSON).apply();
        }
    }

    public static void resetStateForTest() {
        cachedCameras = Collections.emptyList();
        camerasLoaded = false;
        activeMatch = null;
        externalAlert = null;
        speedingChimeActive = false;
        lastCameraChimeMs = 0L;
        lastSpeedChimeMs = 0L;
    }

    private static void playChime(int toneType, int durationMs) {
        ToneGenerator tg = null;
        try {
            tg = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75);
            tg.startTone(toneType, durationMs);
        } catch (Throwable ignored) {
        } finally {
            if (tg != null) {
                final ToneGenerator toRelease = tg;
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                    try { toRelease.release(); } catch (Throwable ignored) {}
                }, durationMs + 120L);
            }
        }
    }

    public static void showRadarDialog(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(14 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        TextView info = new TextView(activity);
        info.setText(vi
                ? "Dữ liệu hiện có: " + cameraCount(activity) + " điểm camera (OSM/CSV/GPX)\nBán kính cảnh báo: " + ZaxorMapsPrefs.SPEED_CAM_RADIUS_M + "m (góc nón ±45°)"
                : "Loaded cameras: " + cameraCount(activity) + " (OSM/CSV/GPX)\nAlert radius: " + ZaxorMapsPrefs.SPEED_CAM_RADIUS_M + "m (±45° forward cone)");
        box.addView(info);

        final EditText dataInput = new EditText(activity);
        dataInput.setHint(vi ? "Dán JSON OSM / CSV (lat,lng,SPEED,60) / GPX để nạp offline..."
                : "Paste OSM JSON / CSV (lat,lng,SPEED,60) / GPX to load offline...");
        dataInput.setMinLines(3);
        box.addView(dataInput);

        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Radar Camera Tốc Độ & ALPR Offline" : "Offline Speed Camera & ALPR Radar")
                .setView(box)
                .setPositiveButton(vi ? "Nạp Dữ Liệu" : "Import Data", (d, w) -> {
                    int n = importDataset(activity, dataInput.getText().toString());
                    Toast.makeText(activity,
                            n > 0 ? (vi ? "Đã nạp " + n + " điểm camera!" : "Imported " + n + " cameras!")
                                    : (vi ? "Không đọc được dữ liệu hợp lệ" : "No valid cameras found"),
                            Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(vi ? "Xóa Hết" : "Clear All", (d, w) -> {
                    clearCameras(activity);
                    Toast.makeText(activity, vi ? "Đã xóa kho camera" : "Cleared camera store", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dlg);
        dlg.show();
    }
}
