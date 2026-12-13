/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.location.LocationManager;

import java.util.Locale;

/**
 * 100% clean-room KazeXor deep telemetry endpoint filter and Location Provider selector
 * (Fused / Hardware GPS-only / Network-UnifiedNlp).
 */
public final class MapsDeepPrivacyAndLocationEngine {

    public static final String PROVIDER_AUTO = "auto";
    public static final String PROVIDER_GPS_ONLY = "gps";
    public static final String PROVIDER_NETWORK_ONLY = "network";

    private static final String[] TELEMETRY_HOST_FRAGMENTS = new String[]{
            "play.googleapis.com/log",
            "app-measurement.com",
            "firebaselogging",
            "crashlytics.com",
            "clearcut",
            "clientmetrics",
    };

    private MapsDeepPrivacyAndLocationEngine() {}

    /**
     * Checks whether an outbound URL targets known telemetry/analytics endpoints when
     * Deep Telemetry Blocker is enabled.
     */
    public static boolean isBlockedTelemetryUrl(String url) {
        if (url == null || !ZaxorMapsPrefs.deepTelemetryPatched() || ZaxorMapsPrefs.isMasterPaused()) {
            return false;
        }
        if (!ZaxorMapsPrefs.REMOVE_TELEMETRY) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        for (String frag : TELEMETRY_HOST_FRAGMENTS) {
            if (lower.contains(frag)) {
                ZaxorMapsPrefs.recordHit("privacy.telemetry_blocked");
                return true;
            }
        }
        return false;
    }

    /**
     * Resolves the effective Android {@link LocationManager} provider name according to user preference.
     */
    public static String resolveLocationProvider(String requestedProvider) {
        if (!ZaxorMapsPrefs.locationProviderPatched() || ZaxorMapsPrefs.isMasterPaused()) {
            return requestedProvider;
        }
        String mode = normalizeProviderMode(ZaxorMapsPrefs.LOCATION_PROVIDER_MODE);
        if (PROVIDER_GPS_ONLY.equals(mode)) {
            ZaxorMapsPrefs.recordHit("location.gps_only");
            return LocationManager.GPS_PROVIDER;
        }
        if (PROVIDER_NETWORK_ONLY.equals(mode)) {
            ZaxorMapsPrefs.recordHit("location.network_only");
            return LocationManager.NETWORK_PROVIDER;
        }
        return requestedProvider;
    }

    public static String normalizeProviderMode(String raw) {
        if (PROVIDER_GPS_ONLY.equalsIgnoreCase(raw)) return PROVIDER_GPS_ONLY;
        if (PROVIDER_NETWORK_ONLY.equalsIgnoreCase(raw)) return PROVIDER_NETWORK_ONLY;
        return PROVIDER_AUTO;
    }

    /**
     * Checks whether a requested provider should report as enabled under the current
     * Hardware GPS-Only or Network-Only mode. Always returns true in Auto mode.
     */
    public static boolean isProviderAllowed(String provider) {
        if (provider == null || !ZaxorMapsPrefs.locationProviderPatched() || ZaxorMapsPrefs.isMasterPaused()) {
            return true;
        }
        String mode = normalizeProviderMode(ZaxorMapsPrefs.LOCATION_PROVIDER_MODE);
        if (PROVIDER_GPS_ONLY.equals(mode)) {
            if (LocationManager.NETWORK_PROVIDER.equalsIgnoreCase(provider)) {
                ZaxorMapsPrefs.recordHit("location.network_blocked");
                return false;
            }
        } else if (PROVIDER_NETWORK_ONLY.equals(mode)) {
            if (LocationManager.GPS_PROVIDER.equalsIgnoreCase(provider)) {
                ZaxorMapsPrefs.recordHit("location.gps_blocked");
                return false;
            }
        }
        return true;
    }
}
