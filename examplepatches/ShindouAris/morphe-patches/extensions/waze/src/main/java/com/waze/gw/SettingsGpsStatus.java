package com.waze.gw;

import android.content.Context;
import android.location.GnssStatus;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

/** One foreground GPS page session. All callbacks and UI reads run on the main looper. */
final class SettingsGpsStatus extends GnssStatus.Callback implements LocationListener {
    private static final long STALE_MS = 8000L;
    private LocationManager manager;
    private String error;
    private boolean disabled;
    private long sampleTime = -1, accuracyTime = -1;
    private double accuracy;
    int satellites, used;
    double cn0;

    void start(Context context, Handler handler) {
        if (manager != null) return;
        manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (manager == null) {
            error = "settings.gps_unavailable";
            return;
        }
        try {
            disabled = !manager.isProviderEnabled(LocationManager.GPS_PROVIDER);
            if (!manager.registerGnssStatusCallback(this, handler)) {
                error = "settings.gps_unavailable";
                stop();
                return;
            }
            // Keep the receiver active even when the map is paused. Accuracy is informational only.
            manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, this, handler.getLooper());
        } catch (SecurityException denied) {
            error = "settings.gps_permission";
            stop();
        } catch (IllegalArgumentException | UnsupportedOperationException unavailable) {
            error = "settings.gps_unavailable";
            stop();
        }
    }

    void stop() {
        LocationManager previous = manager;
        manager = null;
        clear();
        if (previous == null) return;
        try { previous.unregisterGnssStatusCallback(this); } catch (SecurityException ignored) { }
        try { previous.removeUpdates(this); } catch (SecurityException ignored) { }
    }

    private void clear() {
        sampleTime = accuracyTime = -1;
        satellites = used = 0;
        cn0 = 0;
    }

    @Override public void onStopped() { clear(); }
    @Override public void onProviderEnabled(String provider) { disabled = false; }
    @Override public void onProviderDisabled(String provider) { disabled = true; clear(); }
    @Override public void onStatusChanged(String provider, int status, Bundle extras) { }

    @Override public void onLocationChanged(Location location) {
        if (manager == null || disabled) return;
        accuracyTime = location.getElapsedRealtimeNanos() / 1000000L;
        accuracy = location.hasAccuracy() ? location.getAccuracy() : -1;
    }

    @Override public void onSatelliteStatusChanged(GnssStatus status) {
        if (manager == null || disabled) return;
        // A multi-band receiver can report several signals for the same satellite.
        HashMap<Integer, Float> strongest = new HashMap<>();
        HashSet<Integer> inUse = new HashSet<>();
        for (int i = 0; i < status.getSatelliteCount(); i++) {
            int id = (status.getConstellationType(i) << 16) | status.getSvid(i);
            if (status.usedInFix(i)) inUse.add(id);
            float value = status.getCn0DbHz(i);
            if (!(value > 0 && value <= 63)) value = 0;
            Float previous = strongest.get(id);
            if (previous == null || value > previous) strongest.put(id, value);
        }
        satellites = strongest.size();
        used = inUse.size();
        float[] values = new float[satellites];
        int n = 0;
        for (float value : strongest.values()) if (value > 0) values[n++] = value;
        Arrays.sort(values, 0, n);
        int count = Math.min(4, n);
        double sum = 0;
        for (int i = 0; i < count; i++) sum += values[n - 1 - i];
        cn0 = count == 0 ? 0 : sum / count;
        sampleTime = SystemClock.elapsedRealtime();
    }

    long age(long now) { return sampleTime < 0 ? Long.MAX_VALUE : now - sampleTime; }
    boolean fresh(long now) { return age(now) <= STALE_MS; }

    double accuracy(long now) {
        return accuracyTime > 0 && accuracyTime <= now && now - accuracyTime <= STALE_MS
                && accuracy > 0 && !Double.isInfinite(accuracy) ? accuracy : -1;
    }

    // Display bands in dB-Hz, independent of position accuracy and the number used in a fix.
    int level(long now) {
        if (!fresh(now) || cn0 <= 0) return 0;
        return cn0 >= 40 ? 4 : cn0 >= 30 ? 3 : cn0 >= 20 ? 2 : 1;
    }

    String statusKey(long now) {
        if (error != null) return error;
        if (disabled) return "settings.gps_disabled";
        if (sampleTime < 0) return "settings.gps_waiting";
        if (!fresh(now)) return "settings.gps_stale";
        switch (level(now)) {
            case 4: return "settings.excellent";
            case 3: return "settings.good";
            case 2: return "settings.weak";
            case 1: return "settings.very_weak";
            default: return satellites > 0 ? "settings.gps_unrated" : "settings.gps_searching";
        }
    }
}
