package app.zaxor.extension.chess.x0r;

import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.extension.chess.Features;

/**
 * Runtime privacy controller for AppsFlyer attribution and non-essential analytics beacons.
 * Keeps game synchronization, ratings, puzzles, and match history 100% functional.
 */
public final class TelemetryBlocker {
    private static final AtomicInteger BLOCKED_COUNT = new AtomicInteger(0);

    private TelemetryBlocker() {}

    public static boolean enabled() {
        return Features.blockTelemetryPatched() && Features.isEnabled(Features.BLOCK_TELEMETRY);
    }

    public static boolean shouldBlock() {
        if (!enabled()) return false;
        BLOCKED_COUNT.incrementAndGet();
        return true;
    }

    public static int blockedCount() {
        return BLOCKED_COUNT.get();
    }
}
