package org.ungoogled.car;

/** When to ask the DuoAuto server again and how long its answers hold, as the companion app does. */
final class CarHubProbePolicy {
    static final long MIN_DISPATCH_INTERVAL_MS = 1_000L;
    private static final long MAX_RESPONSE_AGE_MS = 5_000L;
    private static final long INCOMING_CONTEXT_TTL_MS = 10_000L;
    private static final long MOVING_REFRESH_INTERVAL_MS = 1_500L;
    private static final long FAST_REFRESH_INTERVAL_MS = 1_000L;
    private static final long STOPPED_REFRESH_INTERVAL_MS = 5_000L;
    private static final float FAST_REFRESH_ALERT_DISTANCE_M = 200.0f;
    private static final float HIGH_SPEED_REFRESH_DISTANCE_M = 75.0f;
    private static final float MOVING_REFRESH_DISTANCE_M = 100.0f;
    private static final float STOPPED_REFRESH_DISTANCE_M = 150.0f;
    private static final float MOVING_SPEED_KPH = 5.0f;
    private static final float HIGH_SPEED_KPH = 60.0f;
    private static final float STALE_RESPONSE_DISTANCE_M = 100.0f;
    private static final float STALE_RESPONSE_HEADING_DEGREES = 30.0f;
    private static final float MAX_LOCATION_SPEED_KPH = 200.0f;
    private static final long HEADING_TTL_MS = 600_000L;
    private static final long CURRENT_LIMIT_HOLD_MS = 300_000L;
    private static final float CURRENT_LIMIT_HOLD_DISTANCE_M = 500.0f;
    private static final float CURRENT_LIMIT_HOLD_HEADING_DELTA_DEGREES = 180.0f;

    private CarHubProbePolicy() {}

    static long refreshIntervalMs(float speedKph, float nextAlertDistanceM, boolean routeRecentlyChanged) {
        if (speedKph < MOVING_SPEED_KPH) return STOPPED_REFRESH_INTERVAL_MS;
        if (routeRecentlyChanged || nextAlertDistanceM <= FAST_REFRESH_ALERT_DISTANCE_M) {
            return FAST_REFRESH_INTERVAL_MS;
        }
        return MOVING_REFRESH_INTERVAL_MS;
    }

    static float refreshDistanceM(float speedKph) {
        if (speedKph >= HIGH_SPEED_KPH) return HIGH_SPEED_REFRESH_DISTANCE_M;
        if (speedKph >= MOVING_SPEED_KPH) return MOVING_REFRESH_DISTANCE_M;
        return STOPPED_REFRESH_DISTANCE_M;
    }

    static boolean canDispatch(long elapsedMs) {
        return elapsedMs >= MIN_DISPATCH_INTERVAL_MS;
    }

    static boolean isResponseStale(long ageMs, float movedM, float headingDeltaDegrees) {
        return ageMs < 0L || ageMs > MAX_RESPONSE_AGE_MS
                || movedM > STALE_RESPONSE_DISTANCE_M
                || headingDeltaDegrees > STALE_RESPONSE_HEADING_DEGREES;
    }

    static boolean isIncomingContextFresh(long ageMs, float headingDeltaDegrees) {
        return ageMs >= 0L && ageMs <= INCOMING_CONTEXT_TTL_MS
                && headingDeltaDegrees <= STALE_RESPONSE_HEADING_DEGREES;
    }

    static boolean isPlausibleLocationJump(float distanceM, long elapsedMs,
                                           float previousAccuracyM, float candidateAccuracyM) {
        if (elapsedMs <= 0L || distanceM < 0.0f) return false;
        float accuracyBudget = Math.max(0.0f, previousAccuracyM) + Math.max(0.0f, candidateAccuracyM) + 20.0f;
        return distanceM <= elapsedMs / 1_000.0f * MAX_LOCATION_SPEED_KPH / 3.6f + accuracyBudget;
    }

    static boolean isPersistedHeadingFresh(long nowMs, long savedAtMs) {
        return savedAtMs > 0L && nowMs >= savedAtMs && nowMs - savedAtMs <= HEADING_TTL_MS;
    }

    /** Moved further than the fixes' own noise: half the worse accuracy, kept within 8 to 30 m. */
    static boolean hasMovementEvidence(float distanceM, float previousAccuracyM, float candidateAccuracyM) {
        if (!Float.isFinite(distanceM) || distanceM < 0.0f) return false;
        float accuracyM = Math.max(previousAccuracyM, candidateAccuracyM);
        float noiseThresholdM = Math.max(8.0f, Math.min(30.0f,
                accuracyM > 0.0f && Float.isFinite(accuracyM) ? accuracyM * 0.5f : 8.0f));
        return distanceM >= noiseThresholdM;
    }

    static boolean canHoldCurrentLimit(long nowMs, long matchedAtMs, float distanceM,
                                       float headingDeltaDegrees, boolean routeChanged) {
        return matchedAtMs > 0L && nowMs >= matchedAtMs && nowMs - matchedAtMs < CURRENT_LIMIT_HOLD_MS
                && distanceM <= CURRENT_LIMIT_HOLD_DISTANCE_M
                && headingDeltaDegrees <= CURRENT_LIMIT_HOLD_HEADING_DELTA_DEGREES
                && !routeChanged;
    }

    static boolean isRouteChangeConfirmed(int probes, float movedM, long elapsedMs, float speedKph,
                                          int requiredProbes, float requiredDistanceM, long requiredTimeMs) {
        if (probes < requiredProbes) return false;
        if (movedM >= requiredDistanceM) return true;
        return speedKph >= MOVING_SPEED_KPH && elapsedMs >= requiredTimeMs;
    }

    static float headingDelta(float first, float second) {
        float delta = Math.abs(first - second) % 360.0f;
        return delta > 180.0f ? 360.0f - delta : delta;
    }
}
