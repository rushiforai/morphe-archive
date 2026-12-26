package android.location;

/**
 * Pure-Java Location shim with spherical/haversine distance & initial bearing calculations.
 */
public class Location {
    private static final double EARTH_RADIUS_M = 6_371_000.0;

    private String provider;
    private double latitude;
    private double longitude;
    private double altitude;
    private boolean hasAltitude;
    private float speed;
    private boolean hasSpeed;
    private float bearing;
    private boolean hasBearing;
    private float accuracy;
    private boolean hasAccuracy;
    private float bearingAccuracyDegrees;
    private boolean hasBearingAccuracy;
    private float speedAccuracyMetersPerSecond;
    private boolean hasSpeedAccuracy;
    private float verticalAccuracyMeters;
    private boolean hasVerticalAccuracy;
    private long time;
    private long elapsedRealtimeNanos;

    public Location(String provider) {
        this.provider = provider;
    }

    public Location(Location l) {
        set(l);
    }

    public void set(Location l) {
        if (l == null) return;
        this.provider = l.provider;
        this.latitude = l.latitude;
        this.longitude = l.longitude;
        this.altitude = l.altitude;
        this.hasAltitude = l.hasAltitude;
        this.speed = l.speed;
        this.hasSpeed = l.hasSpeed;
        this.bearing = l.bearing;
        this.hasBearing = l.hasBearing;
        this.accuracy = l.accuracy;
        this.hasAccuracy = l.hasAccuracy;
        this.bearingAccuracyDegrees = l.bearingAccuracyDegrees;
        this.hasBearingAccuracy = l.hasBearingAccuracy;
        this.speedAccuracyMetersPerSecond = l.speedAccuracyMetersPerSecond;
        this.hasSpeedAccuracy = l.hasSpeedAccuracy;
        this.verticalAccuracyMeters = l.verticalAccuracyMeters;
        this.hasVerticalAccuracy = l.hasVerticalAccuracy;
        this.time = l.time;
        this.elapsedRealtimeNanos = l.elapsedRealtimeNanos;
    }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public double getAltitude() { return altitude; }
    public void setAltitude(double altitude) { this.altitude = altitude; this.hasAltitude = true; }
    public boolean hasAltitude() { return hasAltitude; }
    public void removeAltitude() { this.altitude = 0.0; this.hasAltitude = false; }

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = speed; this.hasSpeed = true; }
    public boolean hasSpeed() { return hasSpeed; }
    public void removeSpeed() { this.speed = 0f; this.hasSpeed = false; }

    public float getBearing() { return bearing; }
    public void setBearing(float bearing) {
        float b = bearing % 360.0f;
        if (b < 0f) b += 360.0f;
        this.bearing = b;
        this.hasBearing = true;
    }
    public boolean hasBearing() { return hasBearing; }
    public void removeBearing() { this.bearing = 0f; this.hasBearing = false; }

    public float getAccuracy() { return accuracy; }
    public void setAccuracy(float accuracy) { this.accuracy = accuracy; this.hasAccuracy = true; }
    public boolean hasAccuracy() { return hasAccuracy; }
    public void removeAccuracy() { this.accuracy = 0f; this.hasAccuracy = false; }

    public float getBearingAccuracyDegrees() { return bearingAccuracyDegrees; }
    public void setBearingAccuracyDegrees(float bearingAccuracyDegrees) {
        this.bearingAccuracyDegrees = bearingAccuracyDegrees;
        this.hasBearingAccuracy = true;
    }
    public boolean hasBearingAccuracy() { return hasBearingAccuracy; }

    public float getSpeedAccuracyMetersPerSecond() { return speedAccuracyMetersPerSecond; }
    public void setSpeedAccuracyMetersPerSecond(float speedAccuracyMetersPerSecond) {
        this.speedAccuracyMetersPerSecond = speedAccuracyMetersPerSecond;
        this.hasSpeedAccuracy = true;
    }
    public boolean hasSpeedAccuracy() { return hasSpeedAccuracy; }

    public float getVerticalAccuracyMeters() { return verticalAccuracyMeters; }
    public void setVerticalAccuracyMeters(float verticalAccuracyMeters) {
        this.verticalAccuracyMeters = verticalAccuracyMeters;
        this.hasVerticalAccuracy = true;
    }
    public boolean hasVerticalAccuracy() { return hasVerticalAccuracy; }

    public long getTime() { return time; }
    public void setTime(long time) { this.time = time; }

    public long getElapsedRealtimeNanos() { return elapsedRealtimeNanos; }
    public void setElapsedRealtimeNanos(long elapsedRealtimeNanos) { this.elapsedRealtimeNanos = elapsedRealtimeNanos; }

    public float distanceTo(Location dest) {
        float[] res = new float[1];
        distanceBetween(latitude, longitude, dest.latitude, dest.longitude, res);
        return res[0];
    }

    public float bearingTo(Location dest) {
        float[] res = new float[2];
        distanceBetween(latitude, longitude, dest.latitude, dest.longitude, res);
        return res[1];
    }

    public static void distanceBetween(double startLat, double startLng,
                                       double endLat, double endLng, float[] results) {
        if (results == null || results.length < 1) {
            throw new IllegalArgumentException("results is null or has length < 1");
        }
        double lat1 = Math.toRadians(startLat);
        double lat2 = Math.toRadians(endLat);
        double dLat = lat2 - lat1;
        double dLng = Math.toRadians(endLng - startLng);
        double a = Math.sin(dLat * 0.5) * Math.sin(dLat * 0.5)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLng * 0.5) * Math.sin(dLng * 0.5);
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0.0, 1.0 - a)));
        results[0] = (float) (EARTH_RADIUS_M * c);
        if (results.length > 1) {
            double y = Math.sin(dLng) * Math.cos(lat2);
            double x = Math.cos(lat1) * Math.sin(lat2) - Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLng);
            float brg = (float) Math.toDegrees(Math.atan2(y, x));
            results[1] = brg;
            if (results.length > 2) {
                results[2] = brg;
            }
        }
    }
}
