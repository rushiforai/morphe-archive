package me.toidicakhia.extension.locket.unread;

/**
 * Local presentation only. This deliberately has no preferences, timestamps, or unread-store access.
 * The native Locket pill owns its plural resources and 99+ rendering policy.
 */
public final class UnreadCountSpoofer {
    public static final int MAX_COUNT = 100000;

    private UnreadCountSpoofer() {
    }

    /** Disabled is byte-for-byte stock count passthrough; otherwise only the incoming int is replaced. */
    public static int transform(boolean enabled, int configuredCount, int stockCount) {
        return enabled ? (configuredCount >= 0 && configuredCount <= MAX_COUNT ? configuredCount : stockCount)
                : stockCount;
    }

    /** User input is bounded for practical entry and clamped at both ends (0 still means native hide). */
    public static int clamp(int count) {
        return Math.min(MAX_COUNT, Math.max(0, count));
    }

    /** Mirrors the native du7.b branches for the settings preview without rendering a replacement pill. */
    public static String previewLabel(int count) {
        int localCount = clamp(count);
        if (localCount <= 0) {
            return "";
        }
        return localCount <= 0 ? "" : String.valueOf(localCount);
    }

    public static String previewDescription(int count) {
        int localCount = clamp(count);
        if (localCount == 0) {
            return "0 = hidden (native stock behavior)";
        }
        return previewLabel(clamp(count));
    }
}
