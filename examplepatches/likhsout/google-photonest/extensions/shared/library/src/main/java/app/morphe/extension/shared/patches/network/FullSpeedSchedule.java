package app.morphe.extension.shared.patches.network;

import java.util.Locale;

/**
 * Pure schedule, policy-gate, and formatting logic for the Full-Speed Background Network engine.
 *
 * <p>Kept free of Android framework dependencies so every boundary condition (overnight wrap-around,
 * 24h continuous, minute normalization, stock-first OFF invariant, and guard logic) can be verified
 * by offline JVM unit tests.
 */
public final class FullSpeedSchedule {

    public static final int MINUTES_PER_DAY = 24 * 60;
    public static final int DEFAULT_START_MINUTES = 23 * 60; // 23:00
    public static final int DEFAULT_END_MINUTES = 7 * 60;    // 07:00

    private FullSpeedSchedule() {
    }

    /**
     * Wraps any minute offset into the canonical {@code [0, 1440)} range.
     */
    public static int normalizeMinutes(int minutes) {
        int m = minutes % MINUTES_PER_DAY;
        return m < 0 ? m + MINUTES_PER_DAY : m;
    }

    /**
     * Returns {@code true} if {@code nowMinutes} lies inside {@code [startMinutes, endMinutes)}.
     *
     * <ul>
     *   <li>If {@code start == end}, the window spans the full 24 hours (always active).</li>
     *   <li>If {@code start < end}, same-day interval: {@code start <= now < end}.</li>
     *   <li>If {@code start > end}, overnight wrap-around: {@code now >= start || now < end}.</li>
     * </ul>
     */
    public static boolean isWithinWindow(int nowMinutes, int startMinutes, int endMinutes) {
        int now = normalizeMinutes(nowMinutes);
        int start = normalizeMinutes(startMinutes);
        int end = normalizeMinutes(endMinutes);
        if (start == end) {
            return true;
        }
        if (start < end) {
            return now >= start && now < end;
        }
        return now >= start || now < end;
    }

    /**
     * Returns the positive number of minutes until the next schedule boundary (window end if
     * currently active, or window start if currently outside), or {@code 0} when {@code start == end}.
     */
    public static int minutesUntilNextTransition(int nowMinutes, int startMinutes, int endMinutes) {
        int now = normalizeMinutes(nowMinutes);
        int start = normalizeMinutes(startMinutes);
        int end = normalizeMinutes(endMinutes);
        if (start == end) {
            return 0;
        }
        int target = isWithinWindow(now, start, end) ? end : start;
        int diff = target - now;
        if (diff <= 0) {
            diff += MINUTES_PER_DAY;
        }
        return diff;
    }

    /**
     * Evaluates whether Full-Speed Background Network boost should currently hold active locks
     * and foreground priority.
     *
     * <p>Stock-first invariant: whenever {@code enabled} is {@code false}, always returns {@code false}.
     */
    public static boolean shouldBoostNow(
            boolean enabled,
            boolean scheduleEnabled,
            int nowMinutes,
            int startMinutes,
            int endMinutes,
            boolean wifiOnly,
            boolean onWifi,
            boolean chargingOnly,
            boolean isCharging
    ) {
        if (!enabled) {
            return false;
        }
        if (wifiOnly && !onWifi) {
            return false;
        }
        if (chargingOnly && !isCharging) {
            return false;
        }
        if (scheduleEnabled && !isWithinWindow(nowMinutes, startMinutes, endMinutes)) {
            return false;
        }
        return true;
    }

    public static String formatTime(int minutes) {
        int norm = normalizeMinutes(minutes);
        int hour = norm / 60;
        int min = norm % 60;
        return String.format(Locale.US, "%02d:%02d", hour, min);
    }

    public static String formatWindow(int startMinutes, int endMinutes) {
        int start = normalizeMinutes(startMinutes);
        int end = normalizeMinutes(endMinutes);
        if (start == end) {
            return "24h (Always)";
        }
        return formatTime(start) + " – " + formatTime(end);
    }

    public static String formatBytes(long bytes) {
        if (bytes <= 0) {
            return "0 B";
        }
        if (bytes < 1024L) {
            return bytes + " B";
        }
        if (bytes < 1024L * 1024L) {
            return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        }
        if (bytes < 1024L * 1024L * 1024L) {
            return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
        }
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    public static String formatBytesPerSec(long bytesPerSec) {
        if (bytesPerSec <= 0) {
            return "0 B/s";
        }
        return formatBytes(bytesPerSec) + "/s";
    }

    /**
     * Returns {@code true} when a timed boost expiry timestamp is set and has not yet elapsed.
     */
    public static boolean isTimedBoostActive(long nowMs, long timedUntilMs) {
        return timedUntilMs > 0L && nowMs < timedUntilMs;
    }

    /**
     * Returns the rounded-up number of remaining minutes for an active timed boost, or {@code 0}
     * if unset or already expired.
     */
    public static int remainingMinutes(long nowMs, long timedUntilMs) {
        if (!isTimedBoostActive(nowMs, timedUntilMs)) {
            return 0;
        }
        long diffMs = timedUntilMs - nowMs;
        long mins = (diffMs / 60_000L) + (diffMs % 60_000L > 0L ? 1L : 0L);
        if (mins <= 1L) {
            return 1;
        }
        return mins >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) mins;
    }

    /**
     * Formats a non-negative duration in milliseconds into a compact human-readable string
     * (e.g. {@code "45s"}, {@code "12m"}, {@code "1h 24m"}).
     */
    public static String formatDuration(long elapsedMs) {
        if (elapsedMs <= 0L) {
            return "0s";
        }
        long totalSeconds = elapsedMs / 1_000L;
        if (totalSeconds < 60L) {
            return totalSeconds + "s";
        }
        long totalMinutes = totalSeconds / 60L;
        if (totalMinutes < 60L) {
            return totalMinutes + "m";
        }
        long hours = totalMinutes / 60L;
        long mins = totalMinutes % 60L;
        return mins == 0L ? (hours + "h") : (hours + "h " + mins + "m");
    }
}
