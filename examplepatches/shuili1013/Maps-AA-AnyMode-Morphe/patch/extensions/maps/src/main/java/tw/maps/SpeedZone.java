package tw.maps;

import java.util.List;

import tw.maps.SpeedCameraData.Camera;

/**
 * A stretch where the average speed is measured, for one direction of travel: a road watched both ways has two.
 *
 * It hangs on one position of the data, [at] metres from its start: 0 when that is the start, [length] when it is
 * the end. A second position on the same road, [farAt] metres from the start (which may be beyond the end), tells
 * whether a route really follows that road.
 */
final class SpeedZone {
    /** The same after a refresh of the data as long as the stretch is. */
    final String id;
    /** The road as the source writes it, or "". */
    final String road;
    /** Metres, or NaN when only both ends are known. Then (lat, lng) is the start and (farLat, farLng) the end. */
    final double length;
    /** km/h, or 0 when unknown. */
    final int limit;
    /** Roughly the way it is driven at (lat, lng), in degrees. */
    final int heading;
    final double lat, lng, at;
    /** NaN when there is no such position. */
    final double farLat, farLng, farAt;
    /** Whether the length agrees with the positions of both ends. */
    final boolean checked;
    /** Latitude and longitude of the rows it was made from in turns. */
    private final double[] rows;

    SpeedZone(String id, String road, double length, int limit, int heading, double[] here, double at, double[] far, double farAt,
              boolean checked, List<double[]> rows) {
        this.id = id; this.road = road; this.length = length; this.limit = limit; this.heading = heading;
        this.lat = here[0]; this.lng = here[1]; this.at = at; this.checked = checked;
        this.farLat = far == null ? Double.NaN : far[0];
        this.farLng = far == null ? Double.NaN : far[1];
        this.farAt = far == null ? Double.NaN : farAt;
        this.rows = new double[2 * rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            this.rows[2 * i] = rows.get(i)[0];
            this.rows[2 * i + 1] = rows.get(i)[1];
        }
    }

    /** Whether (lat, lng) is at the start, or nearer to it than to the end. */
    boolean atStart() { return !(at >= length / 2); }

    /** Whether this camera of SpeedCameraData is a row of this zone, not another device at the same pole. */
    boolean covers(Camera c) {
        if (c.type != SpeedCameraData.Type.ZONE) return false;
        for (int i = 0; i < rows.length; i += 2) {
            if (Math.abs(rows[i] - c.lat) < 1e-6 && Math.abs(rows[i + 1] - c.lng) < 1e-6) return true;
        }
        return false;
    }
}
