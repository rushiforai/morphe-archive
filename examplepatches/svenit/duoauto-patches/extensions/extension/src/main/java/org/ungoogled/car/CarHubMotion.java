package org.ungoogled.car;

import android.content.SharedPreferences;
import android.location.Location;
import android.os.SystemClock;

/**
 * Speed and heading from location fixes, as the companion app works them out: the speed from the distance
 * between fixes, checked against the reported speed and a plausible acceleration; the heading from the
 * direction actually moved, and the reported bearing only while moving and accurate to 45 degrees.
 */
final class CarHubMotion {
    private static final float MAX_DERIVED_DISTANCE_M = 250.0f;
    private static final float MIN_DERIVED_DISTANCE_M = 8.0f;
    private static final float MIN_HEADING_DISTANCE_M = 4.0f;
    private static final float MIN_HEADING_SPEED_KPH = 5.0f;
    static final float MIN_DERIVED_SPEED_KPH = 2.0f;
    private static final float MAX_DERIVED_SPEED_KPH = 200.0f;
    private static final float MAX_ACCEL_KPH_PER_SEC = 15.0f;
    static final long MAX_DERIVED_INTERVAL_MS = 30_000L;
    private static final long STOP_CONFIRMATION_MS = 5_000L;
    private static final long MAX_CACHED_SAMPLE_AGE_MS = 2_000L;
    private static final float STANDSTILL_SPEED_KPH = 1.8f;

    private final SharedPreferences store;
    private Location speedAnchor;
    private long speedAnchorAt;
    private float speedKph = -1.0f;
    private long filteredAt;
    private Float headingDegrees;

    CarHubMotion(SharedPreferences store) {
        this.store = store;
    }

    float speedKph() {
        return speedKph;
    }

    Float heading() {
        return headingDegrees;
    }

    void reset() {
        speedAnchor = null;
        speedAnchorAt = 0L;
        speedKph = -1.0f;
        filteredAt = 0L;
        headingDegrees = null;
    }

    void stale() {
        speedKph = -1.0f;
    }

    /** At start: the last fix, then the heading from the saved position or the saved heading. */
    void restore(Location lastKnown) {
        rememberHeading(lastKnown, null);
        long now = System.currentTimeMillis();
        if (headingDegrees == null) {
            try {
                long savedAt = store.getLong("last_location_at", 0L);
                double lat = Double.parseDouble(store.getString("last_location_lat", "NaN"));
                double lng = Double.parseDouble(store.getString("last_location_lng", "NaN"));
                if (savedAt > 0L && now - savedAt < 600_000L && Double.isFinite(lat) && Double.isFinite(lng)) {
                    Location saved = new Location("duoauto_saved");
                    saved.setLatitude(lat);
                    saved.setLongitude(lng);
                    if (saved.distanceTo(lastKnown) >= 3.0f) {
                        float bearing = normalized(saved.bearingTo(lastKnown));
                        if (Float.isFinite(bearing)) saveHeading(bearing);
                    }
                }
            } catch (RuntimeException ignored) {
            }
        }
        if (headingDegrees == null && store.contains("last_heading_degrees")) {
            float saved = store.getFloat("last_heading_degrees", -1.0f);
            if (CarHubProbePolicy.isPersistedHeadingFresh(now, store.getLong("last_heading_at", 0L))
                    && Float.isFinite(saved) && saved >= 0.0f && saved < 360.0f) {
                headingDegrees = saved;
            }
        }
        rememberSpeed(lastKnown, false);
    }

    void accept(Location location, Location previous) {
        rememberHeading(location, previous);
        rememberSpeed(location, true);
    }

    private void rememberSpeed(Location location, boolean liveSample) {
        long now = System.currentTimeMillis();
        boolean hasReported = location.hasSpeed() && Float.isFinite(location.getSpeed());
        float reportedKph = hasReported ? Math.max(0.0f, location.getSpeed() * 3.6f) : -1.0f;
        long reportedAgeMs = location.getElapsedRealtimeNanos() > 0L ? ageMs(location) : 0L;
        boolean useReported = hasReported && reportedKph <= MAX_DERIVED_SPEED_KPH
                && (liveSample || reportedAgeMs <= MAX_CACHED_SAMPLE_AGE_MS);
        boolean reportedMoving = reportedKph > 0.5f && reportedKph <= MAX_DERIVED_SPEED_KPH;
        float sample = speedKph >= 0.0f ? speedKph : 0.0f;
        boolean measured = false;
        Location previous = speedAnchor;
        boolean moveAnchor = previous == null;
        if (previous != null && speedAnchorAt > 0L && now > speedAnchorAt) {
            float distanceM = previous.distanceTo(location);
            long elapsedMs = elapsedBetween(previous, location, now - speedAnchorAt);
            float elapsedSec = elapsedMs / 1_000.0f;
            float derivedKph = distanceM / elapsedSec * 3.6f;
            float previousKph = speedKph >= 0.0f ? speedKph : 0.0f;
            float accelBudgetKph = MAX_ACCEL_KPH_PER_SEC * elapsedSec + 5.0f;
            boolean accurate = (!previous.hasAccuracy() || previous.getAccuracy() <= 100.0f)
                    && (!location.hasAccuracy() || location.getAccuracy() <= 100.0f);
            boolean moved = CarHubProbePolicy.hasMovementEvidence(distanceM,
                    previous.hasAccuracy() ? previous.getAccuracy() : 0.0f,
                    location.hasAccuracy() ? location.getAccuracy() : 0.0f);
            boolean withinCap = Float.isFinite(derivedKph) && derivedKph <= MAX_DERIVED_SPEED_KPH;
            boolean plausibleAccel = withinCap && Math.abs(derivedKph - previousKph) <= accelBudgetKph;
            boolean corroborated = reportedMoving && Math.abs(derivedKph - reportedKph) <= 20.0f;
            if (moved && distanceM <= MAX_DERIVED_DISTANCE_M && elapsedMs <= MAX_DERIVED_INTERVAL_MS
                    && accurate && derivedKph >= MIN_DERIVED_SPEED_KPH
                    && withinCap && (plausibleAccel || corroborated)) {
                sample = derivedKph;
                measured = true;
                moveAnchor = true;
            } else if (Float.isFinite(derivedKph) && !withinCap && distanceM >= MIN_DERIVED_DISTANCE_M) {
                moveAnchor = true;
            } else if (distanceM > MAX_DERIVED_DISTANCE_M || elapsedMs > MAX_DERIVED_INTERVAL_MS) {
                moveAnchor = true;
            } else if (elapsedMs >= STOP_CONFIRMATION_MS && distanceM < MIN_DERIVED_DISTANCE_M) {
                sample = 0.0f;
                measured = true;
                moveAnchor = true;
            }
        }
        if (useReported) {
            sample = reportedKph;
            measured = true;
            moveAnchor = true;
        }
        if (moveAnchor) {
            speedAnchor = new Location(location);
            speedAnchorAt = now;
        }
        store.edit()
                .putString("last_location_lat", Double.toString(location.getLatitude()))
                .putString("last_location_lng", Double.toString(location.getLongitude()))
                .putLong("last_location_at", now)
                .apply();
        if (measured) filter(sample, SystemClock.elapsedRealtime());
    }

    private void filter(float sampleKph, long atMs) {
        if (!Float.isFinite(sampleKph) || sampleKph < 0.0f || sampleKph > MAX_DERIVED_SPEED_KPH) return;
        if (filteredAt > 0L && atMs <= filteredAt) return;
        speedKph = sampleKph <= STANDSTILL_SPEED_KPH ? 0.0f : sampleKph;
        filteredAt = atMs;
    }

    private void rememberHeading(Location location, Location previous) {
        if (previous != null) {
            long elapsedMs = elapsedBetween(previous, location, Math.max(1L, location.getTime() - previous.getTime()));
            float movedM = previous.distanceTo(location);
            boolean accurate = (!previous.hasAccuracy() || previous.getAccuracy() <= 100.0f)
                    && (!location.hasAccuracy() || location.getAccuracy() <= 100.0f);
            if (elapsedMs > 0L && elapsedMs <= MAX_DERIVED_INTERVAL_MS
                    && movedM >= MIN_HEADING_DISTANCE_M && movedM <= MAX_DERIVED_DISTANCE_M
                    && accurate
                    && movedM / (elapsedMs / 1_000.0f) * 3.6f >= MIN_HEADING_SPEED_KPH
                    && CarHubProbePolicy.hasMovementEvidence(movedM,
                    previous.hasAccuracy() ? previous.getAccuracy() : 0.0f,
                    location.hasAccuracy() ? location.getAccuracy() : 0.0f)) {
                float bearing = normalized(previous.bearingTo(location));
                if (Float.isFinite(bearing)) {
                    saveHeading(bearing);
                    return;
                }
            }
        }
        boolean moving = speedKph >= MIN_DERIVED_SPEED_KPH;
        boolean accurate = !location.hasBearingAccuracy()
                || !Float.isFinite(location.getBearingAccuracyDegrees())
                || location.getBearingAccuracyDegrees() <= 45.0f;
        if (location.hasBearing() && Float.isFinite(location.getBearing())
                && location.getBearing() >= 0.0f && location.getBearing() < 360.0f && moving && accurate) {
            saveHeading(location.getBearing());
        }
    }

    private void saveHeading(float degrees) {
        headingDegrees = degrees;
        store.edit()
                .putFloat("last_heading_degrees", degrees)
                .putLong("last_heading_at", System.currentTimeMillis())
                .apply();
    }

    private static float normalized(float bearing) {
        return bearing < 0.0f ? bearing + 360.0f : bearing;
    }

    static long ageMs(Location location) {
        long elapsedNanos = location == null ? 0L : location.getElapsedRealtimeNanos();
        if (elapsedNanos <= 0L) return Long.MAX_VALUE;
        return Math.max(0L, (SystemClock.elapsedRealtimeNanos() - elapsedNanos) / 1_000_000L);
    }

    static long elapsedBetween(Location previous, Location current, long fallbackMs) {
        long previousNanos = previous.getElapsedRealtimeNanos();
        long currentNanos = current.getElapsedRealtimeNanos();
        if (previousNanos > 0L && currentNanos > previousNanos) {
            return Math.max(1L, (currentNanos - previousNanos) / 1_000_000L);
        }
        return Math.max(1L, fallbackMs);
    }
}
