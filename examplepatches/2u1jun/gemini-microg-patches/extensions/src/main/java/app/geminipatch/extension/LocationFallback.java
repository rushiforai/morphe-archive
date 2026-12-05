package app.geminipatch.extension;

import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;

/**
 * Provides a non-blocking, OS-native LocationManager fallback for GMS FusedLocationProviderClient
 * when running under microG RE (app.revanced.android.gms), which does not implement
 * GoogleLocationManagerService (LocationServices.API -> statusCode=17 API_UNAVAILABLE).
 *
 * Returning a valid cached Location (or null if unavailable/unpermitted) lets Gemini's
 * LocationFetcher succeed or degrade cleanly to NULL_LOCATION instead of aborting chat sends.
 */
public final class LocationFallback {
    private static final long TWO_MINUTES_NANOS = 120_000_000_000L;
    private static final String PROVIDER_FUSED = "fused";

    private LocationFallback() {}

    public static Location getLastKnownLocation(Context context) {
        if (context == null) {
            return null;
        }
        try {
            boolean hasFine = context.checkSelfPermission("android.permission.ACCESS_FINE_LOCATION")
                    == PackageManager.PERMISSION_GRANTED;
            boolean hasCoarse = context.checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION")
                    == PackageManager.PERMISSION_GRANTED;
            if (!hasFine && !hasCoarse) {
                return null;
            }
            Object svc = context.getSystemService(Context.LOCATION_SERVICE);
            if (!(svc instanceof LocationManager)) {
                return null;
            }
            LocationManager lm = (LocationManager) svc;
            if (Build.VERSION.SDK_INT >= 28 && !lm.isLocationEnabled()) {
                return null;
            }
            String[] providers = hasFine
                    ? new String[] {
                        PROVIDER_FUSED,
                        LocationManager.GPS_PROVIDER,
                        LocationManager.NETWORK_PROVIDER,
                        LocationManager.PASSIVE_PROVIDER
                    }
                    : new String[] {
                        PROVIDER_FUSED,
                        LocationManager.NETWORK_PROVIDER,
                        LocationManager.PASSIVE_PROVIDER
                    };
            Location best = null;
            for (String provider : providers) {
                try {
                    if (!LocationManager.PASSIVE_PROVIDER.equals(provider) && !lm.isProviderEnabled(provider)) {
                        continue;
                    }
                    Location loc = lm.getLastKnownLocation(provider);
                    if (loc == null
                            || Double.isNaN(loc.getLatitude())
                            || Double.isNaN(loc.getLongitude())) {
                        continue;
                    }
                    if (best == null || isBetterLocation(loc, best)) {
                        best = loc;
                    }
                } catch (Throwable ignored) {
                    // Provider unsupported on this device or permission denied.
                }
            }
            return best;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static boolean isBetterLocation(Location candidate, Location currentBest) {
        if (currentBest == null) {
            return true;
        }
        long candNanos = candidate.getElapsedRealtimeNanos();
        long bestNanos = currentBest.getElapsedRealtimeNanos();
        long deltaNanos = candNanos - bestNanos;
        if (deltaNanos > TWO_MINUTES_NANOS) {
            return true;
        }
        if (deltaNanos < -TWO_MINUTES_NANOS) {
            return false;
        }
        if (candidate.hasAccuracy() && currentBest.hasAccuracy()) {
            float candAcc = candidate.getAccuracy();
            float bestAcc = currentBest.getAccuracy();
            if (candAcc < bestAcc) {
                return true;
            }
            if (candAcc > bestAcc) {
                return false;
            }
        }
        if (candNanos != bestNanos) {
            return candNanos > bestNanos;
        }
        return candidate.getTime() > currentBest.getTime();
    }
}
