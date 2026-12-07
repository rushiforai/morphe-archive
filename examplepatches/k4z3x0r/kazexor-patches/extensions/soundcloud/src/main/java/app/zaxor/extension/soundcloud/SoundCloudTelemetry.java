// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudTelemetry.java
// Java / Android API 26+ / Smart telemetry blocker that preserves PlaybackSessionEvent for Play History & Top Fans
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud;

import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("unused")
public final class SoundCloudTelemetry {

    private static final AtomicInteger BLOCKED_COUNT = new AtomicInteger(0);

    private SoundCloudTelemetry() {
    }

    /**
     * Hook for {@code EventLoggerAnalyticsProvider.b(TrackingEvent)}.
     * Allows {@code PlaybackSessionEvent} (non-ad) through so Play History and Top Fans stay intact
     * while dropping UI, screen, ad, marketing, and diagnostic telemetry events.
     */
    public static boolean shouldTrackEvent(Object event) {
        if (!SoundCloudSettings.isActive("disable_telemetry")) {
            return true;
        }
        if (event != null && isAllowedPlaybackSessionEvent(event.getClass())) {
            return true;
        }
        BLOCKED_COUNT.incrementAndGet();
        return false;
    }

    /** Hook for {@code PlaybackPerformanceEvent} and {@code PlaybackErrorEvent} reporters. */
    public static boolean shouldTrackTelemetry() {
        if (!SoundCloudSettings.isActive("disable_telemetry")) {
            return true;
        }
        BLOCKED_COUNT.incrementAndGet();
        return false;
    }

    public static int getBlockedCount() {
        return BLOCKED_COUNT.get();
    }

    public static void resetForTesting() {
        BLOCKED_COUNT.set(0);
    }

    static boolean isAllowedPlaybackSessionEvent(Class<?> cls) {
        Class<?> current = cls;
        while (current != null && current != Object.class) {
            String name = current.getName();
            if (name.contains("AdPlaybackSessionEvent")) {
                return false;
            }
            if (name.contains("PlaybackSessionEvent")) {
                return true;
            }
            current = current.getSuperclass();
        }
        return false;
    }
}
