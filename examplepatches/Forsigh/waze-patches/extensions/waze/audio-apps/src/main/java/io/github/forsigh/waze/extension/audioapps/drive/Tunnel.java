package io.github.forsigh.waze.extension.audioapps.drive;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.os.SystemClock;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;

/**
 * Position while the GPS is lost (tunnels, covered roads): dead reckoning from the last good fix.
 *
 * <p>On Waze's route the car is moved along the route at its last speed (the road's shape gives the
 * heading). Off route it goes straight on, the heading turned by the phone's gyroscope (the game
 * rotation vector: no magnetometer, which a tunnel's steel disturbs). The estimate feeds the
 * assistant's features and the camera alerts, so a camera inside a tunnel still counts down; Waze's
 * own map keeps its native estimate. It stops at the first real fix, after {@link #MAX_MS} or
 * {@link #MAX_M} metres.
 */
final class Tunnel {
    private static final long LOST_AFTER_MS = 3000;
    private static final long MAX_MS = 4 * 60_000L;
    private static final double MAX_M = 6000;
    private static final float MIN_SPEED = 20 / 3.6f;

    private static Location lastReal;
    private static long lastRealAt;
    private static float lastSpeed;
    private static float lastBearing = Float.NaN;
    private static double startAlong = -1;
    private static RouteTracker.Route startRoute;
    private static boolean active;
    private static long activeSince;
    private static double estimatedM;
    private static double estLat = Double.NaN, estLon = Double.NaN;
    private static long lastTickAt;

    private static SensorManager sensors;
    private static float yawAtFix = Float.NaN;
    private static volatile float yaw = Float.NaN;
    private static volatile boolean uprightMount;
    private static final float[] ROT = new float[9];
    private static final float[] ROT_REMAPPED = new float[9];
    private static final float[] ORI = new float[3];

    private static final SensorEventListener GYRO = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent e) {
            try {
                SensorManager.getRotationMatrixFromVector(ROT, e.values);
                // Upright dashboard/vent mount (pitch near 90°): remap axes to avoid azimuth gimbal lock
                if (!active) uprightMount = Math.abs(ROT[7]) > 0.7f;
                if (uprightMount) {
                    SensorManager.remapCoordinateSystem(ROT, SensorManager.AXIS_X, SensorManager.AXIS_Z, ROT_REMAPPED);
                    SensorManager.getOrientation(ROT_REMAPPED, ORI);
                } else {
                    SensorManager.getOrientation(ROT, ORI);
                }
                yaw = (float) Math.toDegrees(ORI[0]);
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void onAccuracyChanged(Sensor s, int accuracy) {
        }
    };

    private Tunnel() {
    }

    static void start(Context context) {
        if (!DriveConfig.on(DriveConfig.TUNNEL) || sensors != null) return;
        try {
            sensors = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
            Sensor s = sensors == null ? null : sensors.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR);
            if (s != null) sensors.registerListener(GYRO, s, SensorManager.SENSOR_DELAY_UI);
        } catch (Throwable t) {
            sensors = null;
        }
    }

    static void stop() {
        if (sensors != null) {
            try {
                sensors.unregisterListener(GYRO);
            } catch (Throwable ignored) {
            }
        }
        sensors = null;
        active = false;
        lastReal = null;
        startRoute = null;
        startAlong = -1;
        estLat = Double.NaN;
        estLon = Double.NaN;
        lastTickAt = 0;
        Hud.clear("tunnel");
    }

    static void onRealFix(Location f, float sp, float bearing) {
        if (active) {
            Drive.log("tunnel: GPS back after " + Math.round(estimatedM) + " m estimated");
            Hud.clear("tunnel");
        }
        active = false;
        lastReal = f;
        lastRealAt = SystemClock.elapsedRealtime();
        lastSpeed = sp;
        lastBearing = bearing;
        yawAtFix = yaw;
        estLat = Double.NaN;
        estLon = Double.NaN;
        lastTickAt = 0;
        RouteTracker.Fit at = Drive.onRoute;
        startRoute = Drive.route;
        startAlong = at == null ? -1 : at.along;
    }

    /** Advances (lat, lon) incrementally along {@code bearingDeg} at {@code speedMs} for {@code dtMs}. Pure. */
    static double[] stepOffRoute(double lat, double lon, double bearingDeg, double speedMs, long dtMs) {
        if (dtMs <= 0 || speedMs <= 0) return new double[] {lat, lon};
        double dist = speedMs * (dtMs / 1000.0);
        double rad = Math.toRadians(bearingDeg);
        double newLat = lat + dist * Math.cos(rad) / 110_574.0;
        double cosLat = Math.max(0.1, Math.cos(Math.toRadians(lat)));
        double newLon = lon + dist * Math.sin(rad) / (111_320.0 * cosLat);
        return new double[] {newLat, newLon};
    }

    /** Every second: once the GPS has been silent while the car was moving, estimate. */
    static void tick() {
        if (!DriveConfig.on(DriveConfig.TUNNEL) || lastReal == null) return;
        long now = SystemClock.elapsedRealtime();
        long silent = now - lastRealAt;
        if (!active) {
            if (silent < LOST_AFTER_MS || lastSpeed < MIN_SPEED) return;
            active = true;
            activeSince = now;
            estLat = lastReal.getLatitude();
            estLon = lastReal.getLongitude();
            lastTickAt = lastRealAt;
            Drive.log("tunnel: GPS lost at " + Math.round(lastSpeed * 3.6f) + " km/h, estimating");
        }
        double travelled = lastSpeed * (silent / 1000.0);
        estimatedM = travelled;
        if (now - activeSince > MAX_MS || travelled > MAX_M) {
            if (active) Hud.clear("tunnel");
            active = false;
            lastReal = null;
            return;
        }
        double lat, lon;
        float bearing;
        RouteTracker.Route r = startRoute;
        if (r != null && startAlong >= 0 && r == RouteTracker.current()) {
            double[] p = RouteTracker.pointAt(r, startAlong + travelled);
            lat = p[0];
            lon = p[1];
            bearing = (float) p[2];
        } else {
            float b = lastBearing;
            if (Float.isNaN(b)) return;
            if (!Float.isNaN(yaw) && !Float.isNaN(yawAtFix)) {
                // the phone is fixed in its mount: its yaw change is the car's turn
                b = (b + (yaw - yawAtFix) + 360) % 360;
            }
            long dt = Math.max(0, now - lastTickAt);
            lastTickAt = now;
            double[] next = stepOffRoute(estLat, estLon, b, lastSpeed, dt);
            estLat = next[0];
            estLon = next[1];
            lat = estLat;
            lon = estLon;
            bearing = b;
        }
        Location est = new Location("forsigh-estimate");
        est.setLatitude(lat);
        est.setLongitude(lon);
        est.setSpeed(lastSpeed);
        est.setBearing(bearing);
        est.setAccuracy(25);
        // on the fix's own clock: the real fix that follows is newer, whatever the phone's wall clock says
        est.setTime(lastReal.getTime() + silent);
        est.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
        Hud.set("tunnel", T.t("GPS lost: estimated position"), Hud.BLUE, 25, 2500);
        Drive.onEstimated(est, lastSpeed, bearing);
        try {
            if (RadarApi.camerasOn(Drive.app())) RadarApi.syntheticFix(est);
        } catch (Throwable ignored) {
        }
    }

    static boolean active() {
        return active;
    }
}
