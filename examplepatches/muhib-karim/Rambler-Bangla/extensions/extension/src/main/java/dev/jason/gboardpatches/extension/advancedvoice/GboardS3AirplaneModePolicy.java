package dev.jason.gboardpatches.extension.advancedvoice;

/**
 * Gboard treats airplane mode as "no network" for its S3 recognizer, even when Wi-Fi is on.
 * Allows S3 only when Gboard's network state shows a usable connection.
 */
public final class GboardS3AirplaneModePolicy {
    private GboardS3AirplaneModePolicy() {}

    public static boolean shouldOverride(boolean stockResult, boolean airplaneModeOn, String networkStateName) {
        return !stockResult && airplaneModeOn && ("METERED".equals(networkStateName)
                || "NON_METERED".equals(networkStateName) || "PROXIED".equals(networkStateName));
    }
}
