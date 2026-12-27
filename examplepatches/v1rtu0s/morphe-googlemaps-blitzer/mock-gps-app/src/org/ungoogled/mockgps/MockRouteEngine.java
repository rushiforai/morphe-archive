package org.ungoogled.mockgps;

/**
 * Built-in, real-street test route in Berlin (Hallesches Ufer -> Reichpietschufer, ~1.09 km)
 * passing two live Blitzer.de fixed 50 km/h speed cameras at 365 m and 866 m.
 * Provides exact road-segment interpolation, smooth apex-only heading transitions,
 * and natural vehicle acceleration kinematics with zero network latency.
 */
public final class MockRouteEngine {
    private static final double EARTH_RADIUS_M = 6_371_000.0;
    public static final double ACCEL_MS2 = 3.0;
    public static final double BRAKE_DECEL_MS2 = 3.8;

    public static final class FixedTrap {
        public final String id;
        public final String name;
        public final int limitKmh;
        public final double lat;
        public final double lng;
        public final double distAlongRouteM;

        FixedTrap(String id, String name, int limitKmh, double lat, double lng, double distAlongRouteM) {
            this.id = id;
            this.name = name;
            this.limitKmh = limitKmh;
            this.lat = lat;
            this.lng = lng;
            this.distAlongRouteM = distAlongRouteM;
        }
    }

    /** Real fixed 50 km/h cameras verified on Blitzer.de directly along this westbound carriageway. */
    public static final FixedTrap[] FIXED_TRAPS = {
            new FixedTrap("759", "Ecke Sch\u00F6neberger Str.", 50, 52.502056, 13.376792, 365.0),
            new FixedTrap("105033", "George-C.-Marshall-Br\u00FCcke", 50, 52.505283, 13.371882, 866.0)
    };

    public static final String ROUTE_TITLE = "Berlin \u00B7 Hallesches Ufer \u2192 Reichpietschufer";
    public static final String ROUTE_SUBTITLE = "1.09 km straight main road \u00B7 2 fixed 50 km/h speed traps";

    // Verified OSRM road centerline coordinates (lat, lng) along Hallesches Ufer -> Reichpietschufer FR Tiergarten
    private static final double[] PRESET_COORDS = {
            52.499369, 13.379749,
            52.499407, 13.379573,
            52.499460, 13.379407,
            52.499559, 13.379148,
            52.499628, 13.378984,
            52.499683, 13.378876,
            52.499740, 13.378779,
            52.499835, 13.378638,
            52.499932, 13.378504,
            52.500006, 13.378414,
            52.500080, 13.378331,
            52.500147, 13.378270,
            52.500214, 13.378211,
            52.500487, 13.378022,
            52.500735, 13.377848,
            52.500995, 13.377668,
            52.501254, 13.377487,
            52.501371, 13.377405,
            52.501563, 13.377221,
            52.501810, 13.376979,
            52.501849, 13.376943,
            52.501931, 13.376867,
            52.502008, 13.376792,
            52.502092, 13.376699,
            52.502227, 13.376546,
            52.502347, 13.376382,
            52.502432, 13.376241,
            52.502510, 13.376098,
            52.502570, 13.375975,
            52.502628, 13.375836,
            52.502696, 13.375665,
            52.502849, 13.375266,
            52.502912, 13.375109,
            52.502995, 13.374934,
            52.503059, 13.374820,
            52.503098, 13.374745,
            52.503166, 13.374610,
            52.503221, 13.374507,
            52.503296, 13.374381,
            52.503344, 13.374308,
            52.503392, 13.374238,
            52.503424, 13.374192,
            52.503484, 13.374114,
            52.503546, 13.374037,
            52.503626, 13.373950,
            52.503707, 13.373868,
            52.503965, 13.373626,
            52.504137, 13.373477,
            52.504188, 13.373435,
            52.504215, 13.373417,
            52.504240, 13.373401,
            52.504266, 13.373382,
            52.504290, 13.373362,
            52.504320, 13.373333,
            52.504362, 13.373292,
            52.504396, 13.373256,
            52.504492, 13.373149,
            52.504565, 13.373054,
            52.504639, 13.372952,
            52.504702, 13.372858,
            52.504764, 13.372758,
            52.504811, 13.372681,
            52.504864, 13.372583,
            52.505037, 13.372237,
            52.505051, 13.372208,
            52.505067, 13.372176,
            52.505107, 13.372080,
            52.505161, 13.371964,
            52.505231, 13.371786,
            52.505359, 13.371460,
            52.505460, 13.371206,
            52.505559, 13.370931,
            52.505648, 13.370682,
            52.505837, 13.370167,
            52.505889, 13.370003,
            52.506000, 13.369678,
            52.506058, 13.369496,
            52.506112, 13.369260,
            52.506203, 13.368862
    };

    public static final class RouteGeometry {
        public final double[] latLngs;
        public final double[] cumDistM;
        public final double totalLengthM;

        private RouteGeometry(double[] latLngs, double[] cumDistM, double totalLengthM) {
            this.latLngs = latLngs;
            this.cumDistM = cumDistM;
            this.totalLengthM = totalLengthM;
        }

        public int pointCount() {
            return latLngs.length / 2;
        }

        public double startLat() { return latLngs[0]; }
        public double startLng() { return latLngs[1]; }
        public double endLat() { return latLngs[latLngs.length - 2]; }
        public double endLng() { return latLngs[latLngs.length - 1]; }

        public static RouteGeometry build(double[] coords) {
            int n = coords.length / 2;
            double[] cum = new double[n];
            cum[0] = 0.0;
            double acc = 0.0;
            for (int i = 1; i < n; i++) {
                acc += haversineM(coords[(i - 1) * 2], coords[(i - 1) * 2 + 1], coords[i * 2], coords[i * 2 + 1]);
                cum[i] = acc;
            }
            return new RouteGeometry(coords, cum, acc);
        }

        private int segmentIndexAt(double d) {
            int n = pointCount();
            double clamped = Math.max(0.0, Math.min(totalLengthM, d));
            int lo = 0;
            int hi = n - 2;
            while (lo < hi) {
                int mid = (lo + hi + 1) >>> 1;
                if (cumDistM[mid] <= clamped) lo = mid;
                else hi = mid - 1;
            }
            return Math.max(0, Math.min(n - 2, lo));
        }

        private double segmentHeading(int segIdx) {
            return bearingDeg(
                    latLngs[segIdx * 2], latLngs[segIdx * 2 + 1],
                    latLngs[(segIdx + 1) * 2], latLngs[(segIdx + 1) * 2 + 1]);
        }

        /** @return {lat, lng, headingDeg} strictly locked onto the real road geometry. */
        public double[] sampleAtDistance(double distanceM) {
            int n = pointCount();
            double d = Math.max(0.0, Math.min(totalLengthM, distanceM));
            int i = segmentIndexAt(d);
            double segStart = cumDistM[i];
            double segEnd = cumDistM[i + 1];
            double segLen = Math.max(1e-6, segEnd - segStart);
            double f = Math.max(0.0, Math.min(1.0, (d - segStart) / segLen));

            double lat = latLngs[i * 2] + (latLngs[(i + 1) * 2] - latLngs[i * 2]) * f;
            double lng = latLngs[i * 2 + 1] + (latLngs[(i + 1) * 2 + 1] - latLngs[i * 2 + 1]) * f;

            double curH = segmentHeading(i);
            double heading = curH;
            double distFromStart = d - segStart;
            double distToEnd = segEnd - d;
            double apexWindow = Math.min(3.0, segLen * 0.25);

            if (i > 0 && distFromStart < apexWindow && apexWindow > 0.1) {
                double prevH = segmentHeading(i - 1);
                double diff = angleDiffDeg(prevH, curH);
                if (Math.abs(diff) < 120.0) {
                    heading = (prevH + diff * (0.5 + 0.5 * (distFromStart / apexWindow)) + 360.0) % 360.0;
                }
            } else if (i + 1 < n - 1 && distToEnd < apexWindow && apexWindow > 0.1) {
                double nextH = segmentHeading(i + 1);
                double diff = angleDiffDeg(curH, nextH);
                if (Math.abs(diff) < 120.0) {
                    heading = (curH + diff * (0.5 * (1.0 - (distToEnd / apexWindow))) + 360.0) % 360.0;
                }
            }

            return new double[]{lat, lng, heading};
        }
    }

    private static final RouteGeometry DEFAULT_ROUTE = RouteGeometry.build(PRESET_COORDS);

    private MockRouteEngine() {}

    public static RouteGeometry defaultRoute() {
        return DEFAULT_ROUTE;
    }

    /** Returns the next fixed speed trap ahead of distanceM (plus remaining meters), or null if all passed. */
    public static FixedTrap nextTrapAhead(double distanceM) {
        for (FixedTrap t : FIXED_TRAPS) {
            if (distanceM <= t.distAlongRouteM + 15.0) {
                return t;
            }
        }
        return null;
    }

    public static float stepVelocityMs(float currentSpeedMs, float targetSpeedMs, double dtSec) {
        if (dtSec <= 0.0) return currentSpeedMs;
        double diff = targetSpeedMs - currentSpeedMs;
        double maxDelta = (diff >= 0.0 ? ACCEL_MS2 : BRAKE_DECEL_MS2) * dtSec;
        if (Math.abs(diff) <= maxDelta) {
            return Math.max(0f, targetSpeedMs);
        }
        return (float) Math.max(0.0, currentSpeedMs + Math.copySign(maxDelta, diff));
    }

    public static double haversineM(double lat1, double lng1, double lat2, double lng2) {
        double rLat1 = Math.toRadians(lat1);
        double rLat2 = Math.toRadians(lat2);
        double dLat = rLat2 - rLat1;
        double dLng = Math.toRadians(lng2 - lng1);
        double sinLat = Math.sin(dLat * 0.5);
        double sinLng = Math.sin(dLng * 0.5);
        double a = sinLat * sinLat + Math.cos(rLat1) * Math.cos(rLat2) * sinLng * sinLng;
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0.0, 1.0 - a)));
        return EARTH_RADIUS_M * c;
    }

    public static double bearingDeg(double lat1, double lng1, double lat2, double lng2) {
        double rLat1 = Math.toRadians(lat1);
        double rLat2 = Math.toRadians(lat2);
        double dLng = Math.toRadians(lng2 - lng1);
        double y = Math.sin(dLng) * Math.cos(rLat2);
        double x = Math.cos(rLat1) * Math.sin(rLat2) - Math.sin(rLat1) * Math.cos(rLat2) * Math.cos(dLng);
        double deg = Math.toDegrees(Math.atan2(y, x));
        return (deg + 360.0) % 360.0;
    }

    public static double angleDiffDeg(double a, double b) {
        return ((b - a + 540.0) % 360.0) - 180.0;
    }
}
