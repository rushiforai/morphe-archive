/* Advertising ID hook adapted from Fakh Patches, copyright 2026 amfakh.
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.badfella.extension.linkedin;

/** Analytics blocking: MetricQueue.queueMetric returns early when this is true. */
@SuppressWarnings("unused")
public final class TrackingPatch {
    private static int blocked;

    /** Null retains LinkedIn's lookup; an empty ID replaces it while tracking is blocked. */
    public static String advertiserId() {
        return Settings.blockTracking() ? "" : null;
    }

    public static boolean blockTracking() {
        boolean block = Settings.blockTracking();
        // Log only now and then: tracking events are very frequent.
        if (block && (blocked++ % 50) == 0) Settings.debugLog("tracking events blocked: " + blocked);
        return block;
    }
}
