package io.github.wertos97.extension.hudview;

/** Local geometry helpers. All angles are radians unless stated otherwise. */
final class Geo {
    static final double EARTH_RADIUS_M = 6371000.0;
    static final double DEG = Math.PI / 180.0;

    private Geo() {
    }

    static double distance(double lat1, double lon1, double lat2, double lon2) {
        double p1 = lat1 * DEG;
        double p2 = lat2 * DEG;
        double dp = (lat2 - lat1) * DEG;
        double dl = (lon2 - lon1) * DEG;
        double a = Math.sin(dp / 2) * Math.sin(dp / 2)
                + Math.cos(p1) * Math.cos(p2) * Math.sin(dl / 2) * Math.sin(dl / 2);
        return 2 * EARTH_RADIUS_M * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0.0, 1.0 - a)));
    }

    /** East/north offsets in metres from (lat0, lon0) to (lat, lon). Equirectangular, good for < 2 km. */
    static double eastMeters(double lat0, double lon0, double lat, double lon) {
        return (lon - lon0) * DEG * EARTH_RADIUS_M * Math.cos(lat0 * DEG);
    }

    static double northMeters(double lat0, double lon0, double lat, double lon) {
        return (lat - lat0) * DEG * EARTH_RADIUS_M;
    }
}
