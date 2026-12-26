package app.noam.extension.bump;

import android.location.Location;

/**
 * Every location Bump sends goes through one method. While you're at a fake spot, that method gets that
 * spot instead of the phone's real one. No mock location app is involved, so Bump has nothing to flag as
 * faked. The "Fake my location" switch turns on holding the map to move; picking a spot there (or typing
 * one in Noam's Patches) moves you, and "Back to my real location" or the switch going off moves you back.
 */
public final class FakeLocation {
    static final String KEY = "fake_location";
    static final String POINT_KEY = "fake_location_point";
    static final String ACTIVE_KEY = "fake_location_active";

    private FakeLocation() {
    }

    public static Location apply(Location real) {
        if (real == null || !faking()) return real;
        double[] point = parse(Utils.getString(POINT_KEY, ""));
        if (point == null) return real;
        Location fake = new Location(real.getProvider());
        fake.setLatitude(point[0]);
        fake.setLongitude(point[1]);
        fake.setAccuracy(10f);
        fake.setTime(real.getTime());
        fake.setElapsedRealtimeNanos(real.getElapsedRealtimeNanos());
        return fake;
    }

    static boolean faking() {
        return Utils.getBoolean(KEY, false) && Utils.getBoolean(ACTIVE_KEY, false);
    }

    static void moveTo(String spot) {
        Utils.setString(POINT_KEY, spot);
        Utils.setBoolean(ACTIVE_KEY, true);
    }

    /** A spot typed in Noam's Patches moves you there while the switch is on. */
    static void typed(String spot) {
        if (Utils.getBoolean(KEY, false)) moveTo(spot);
    }

    static void backToReal() {
        Utils.setBoolean(ACTIVE_KEY, false);
    }

    /** "32.0853, 34.7818" as copied from Google Maps, or null when it isn't a valid spot. */
    static double[] parse(String text) {
        String[] parts = text.trim().split("\\s*,\\s*|\\s+");
        if (parts.length != 2) return null;
        try {
            double latitude = Double.parseDouble(parts[0]);
            double longitude = Double.parseDouble(parts[1]);
            if (Math.abs(latitude) > 90 || Math.abs(longitude) > 180) return null;
            return new double[] {latitude, longitude};
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
