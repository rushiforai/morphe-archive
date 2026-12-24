/*
 * Ported from ShindouAris/morphe-patches (GPLv3), dev v1.18.0-dev.4 (4f2513c), and the
 * Waze Mod upstream traffic sync commit 3fb2764. Modified for Forsigh Patches' 5.30 port.
 */
package io.github.forsigh.waze.extension.googletraffic;

final class TrafficHeading {
    private static final long MAX_AGE_MS = 8_000;
    private static final double MIN_STEP_METERS = 12;
    private static final double METERS_PER_DEGREE = 111_320;

    static final class Position {
        final double lat, lon, north, east;

        Position(double lat, double lon, double north, double east) {
            this.lat = lat;
            this.lon = lon;
            this.north = north;
            this.east = east;
        }

        boolean hasHeading() { return north != 0 || east != 0; }
    }

    private double lat = Double.NaN, lon = Double.NaN;
    private double anchorLat, anchorLon;
    private long anchorTime = -1;
    private double previousNorth, previousEast;
    private double north, east;

    synchronized void update(double lat, double lon, long now) {
        this.lat = lat;
        this.lon = lon;
        if (anchorTime < 0 || now - anchorTime >= MAX_AGE_MS) {
            resetDirection();
            setAnchor(lat, lon, now);
            return;
        }
        long elapsed = now - anchorTime;
        if (elapsed < 250) return;
        double dn = (lat - anchorLat) * METERS_PER_DEGREE;
        double de = ViewportTiles.wrapLongitude(lon - anchorLon) * METERS_PER_DEGREE
                * Math.cos(Math.toRadians((lat + anchorLat) / 2));
        double distance = Math.hypot(dn, de);
        if (distance < MIN_STEP_METERS) return;
        setAnchor(lat, lon, now);
        if (distance > elapsed * .08 + 15 || distance < elapsed * .002) {
            resetDirection();
            return;
        }
        double stepNorth = dn / distance, stepEast = de / distance;
        boolean agrees = stepNorth * previousNorth + stepEast * previousEast >= .8;
        north = agrees ? stepNorth : 0;
        east = agrees ? stepEast : 0;
        previousNorth = stepNorth;
        previousEast = stepEast;
    }

    synchronized Position position(long now) {
        boolean fresh = anchorTime >= 0 && now - anchorTime < MAX_AGE_MS;
        return new Position(lat, lon, fresh ? north : 0, fresh ? east : 0);
    }

    private void resetDirection() {
        north = east = previousNorth = previousEast = 0;
    }

    private void setAnchor(double lat, double lon, long time) {
        anchorLat = lat;
        anchorLon = lon;
        anchorTime = time;
    }
}

