package io.github.forsigh.waze.extension.audioapps.radars;

import android.app.Activity;
import android.content.Context;
import android.location.Location;

import java.util.List;

/**
 * What the driving assistant borrows from the camera feed: units as Waze shows them, the country
 * boxes, the foreground screen and the car session. One door, so the radar classes stay package-private.
 */
public final class RadarApi {
    private RadarApi() {
    }

    /** Distance as Waze shows it ("850 m", "1,2 km", "0.6 mi"). */
    public static String distance(int meters) {
        return Texts.distance(meters);
    }

    /** A km/h value in Waze's speed unit. */
    public static int speed(int kmh) {
        return Texts.speed(kmh);
    }

    /** "km/h" or "mph". */
    public static String speedUnit() {
        return Texts.speedUnit();
    }

    public static boolean imperial() {
        return Texts.imperial();
    }

    /** Countries (ISO 3166 alpha-2, lower case) whose coarse box holds the point. */
    public static List<String> countryAt(double lat, double lon) {
        return Radars.countryAt(lat, lon);
    }

    /** The Waze screen in front, or null. */
    public static Activity foreground() {
        return Radars.foreground();
    }

    /** True while Waze's Android Auto screen is up. */
    public static boolean carActive() {
        return CarCard.active();
    }

    /** True while the radar card is on the car screen (the car shows one alert at a time). */
    public static boolean carRadarShown() {
        return CarCard.radarShown();
    }

    /** True while the car screen holds the radar card or one of Waze's own alerts. */
    public static boolean carBusy() {
        return CarCard.busy();
    }

    public static boolean camerasOn(Context context) {
        return Radars.enabled(context);
    }

    /** The newest fix the camera feed saw, or null. */
    public static Location lastFix() {
        return Radars.lastFix();
    }

    /** Hands a dead-reckoned position to the camera feed while the GPS is lost (tunnels). */
    public static void syntheticFix(Location fix) {
        Radars.onSynthetic(fix);
    }

    /** Bottom edge (px, window coordinates) of the phone radar card in the side column, 0 when none. */
    public static int phoneCardBottom() {
        return Radars.cardBottom();
    }

    /** Repositions the phone radar card if orientation or window size changed. Main thread. */
    public static void repositionCard() {
        Radars.repositionCard();
    }

    /**
     * Average-speed sections starting within {@code radiusM} of a point: {startLat, startLon, endLat,
     * endLon (1e-6 degrees), limit km/h, start heading (compass, -1 unknown)}. Empty with the cameras off.
     */
    public static List<int[]> sectionsNear(double lat, double lon, int radiusM) {
        return Radars.sectionsNear(lat, lon, radiusM);
    }

    /**
     * Labels on Waze's maps (phone and car) for one group, replacing its previous ones; each label is
     * {Integer latE6, Integer lonE6, Integer argbColor, String text}. Null or empty takes them away.
     */
    public static void mapLabels(String group, List<Object[]> labels) {
        MapIcons.setLabels(group, labels);
    }

    /** Drivers who move on Waze's maps. */
    public interface Drivers {
        /**
         * Where they are at {@code now}: {Double latitude, Double longitude, Double heading, Integer argbColor,
         * String name}. Asked for every frame, on the map's drawing thread.
         */
        List<Object[]> at(long now);
    }

    /** Draws an arrow like this driver's for each of them, the name above, and moves it smoothly; null ends it. */
    public static void mapDrivers(Drivers drivers) {
        DriverLayer.set(drivers);
    }

    public interface LabelTap {
        void onTap(String key);
    }

    public static void onMapLabelTap(final LabelTap listener) {
        MapIcons.setLabelTap(listener == null ? null : new MapIcons.LabelTap() {
            @Override
            public void onTap(String key) {
                listener.onTap(key);
            }
        });
    }

    public static void fitMapArea(List<double[]> points) {
        MapIcons.fitArea(points);
    }

    /** Gives the map framed by {@link #fitMapArea} back to Waze's car tracking. */
    public static void followCar() {
        MapIcons.followCar();
    }

    /**
     * Route-like lines on Waze's maps (phone and car) for one group, replacing its previous ones; each
     * line is {latE6, lonE6, latE6, lonE6, ...}. Null or empty takes them away.
     */
    public static void mapLines(String group, List<int[]> lines) {
        MapIcons.setLines(group, lines);
    }

    /** True once Radarbot camera data has been loaded into memory. */
    public static boolean camerasLoaded() {
        return Radars.camerasLoaded();
    }

    /** True when every Radarbot country feed covering the latest GPS fix is loaded in memory. */
    public static boolean currentCountryLoaded() {
        return Radars.currentCountryLoaded();
    }

    /** True when a known fixed camera for cars lies within {@code radiusM} of the point. */
    public static boolean hasCameraNear(double lat, double lon, int radiusM) {
        return Radars.hasFixedCameraNear(lat, lon, radiusM, Float.NaN);
    }

    /** True when a fixed camera for cars lies within {@code radiusM}, respecting {@code bearingOrNaN}. */
    public static boolean hasFixedCameraNear(double lat, double lon, int radiusM, float bearingOrNaN) {
        return Radars.hasFixedCameraNear(lat, lon, radiusM, bearingOrNaN);
    }

    /** True when a fixed camera for cars lies near the point along the route (or radially off-route). */
    public static boolean hasFixedCameraNearRoute(RouteTracker.Route r, double lat, double lon,
                                                  int routeRadiusM, int radialFallbackM) {
        return Radars.hasFixedCameraNearRoute(r, lat, lon, routeRadiusM, radialFallbackM);
    }

    /** True when a fixed camera for cars lies ahead matching {@code routeMeters} within {@code minTolM}. */
    public static boolean hasFixedCameraAheadAt(int routeMeters, int minTolM) {
        return Radars.aheadAt(routeMeters, minTolM) != null;
    }

    /** Unique key of the nearest known camera within {@code radiusM}, or 0 when none. */
    public static long nearestCameraKey(double lat, double lon, int radiusM) {
        List<int[]> found = Radars.near(lat, lon, radiusM, 1);
        if (found.isEmpty()) return 0L;
        int[] c = found.get(0);
        return (((long) c[0]) << 32) | (c[1] & 0xFFFFFFFFL);
    }

    /** Camera type title as the card shows it. */
    public static String cameraTitle(int[] cam) {
        return Radars.title(cam);
    }
}
