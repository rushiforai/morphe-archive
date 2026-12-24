package com.inc.eleventh.extension;

import android.location.Location;

public final class LocationHelper {

    private static boolean isReady = false;
    private static double BASE_LAT = 0.0;
    private static double BASE_LON = 0.0;

    private LocationHelper() {}

    public static void setBaseLat(double lat) {
        BASE_LAT = lat;
        isReady = true;
    }

    public static void setBaseLon(double lon) {
        BASE_LON = lon;
        isReady = true;
    }

    public static double getBaseLat() {
        return BASE_LAT;
    }

    public static double getBaseLon() {
        return BASE_LON;
    }

    /** Default ≈ 5 m — di-override Patch Options. */
    public static double getRadius() {
        return 0.000045;
    }

    /**
     * Default 5.0f — di-override Patch Options agar sama dengan radius (meter).
     */
    public static float getAccuracy() {
        return 5.0f;
    }

    public static double getLat(Location original) {
        if (isReady) {
            return addRandom(BASE_LAT);
        }
        return original != null ? original.getLatitude() : 0.0;
    }

    public static double getLon(Location original) {
        if (isReady) {
            return addRandom(BASE_LON);
        }
        return original != null ? original.getLongitude() : 0.0;
    }

    private static double addRandom(double base) {
        return base + (Math.random() - 0.5) * getRadius();
    }
}