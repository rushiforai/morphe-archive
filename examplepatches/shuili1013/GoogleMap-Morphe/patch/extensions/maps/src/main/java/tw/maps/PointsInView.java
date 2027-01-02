package tw.maps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import tw.maps.SpeedCameraData.Camera;

/** Which points are where the map is, and some way around, so that not every move of it changes them. */
final class PointsInView {
    /** Further out they would be on top of each other: about a district of a city is on the screen then. */
    static final float FROM_ZOOM = 13;
    static final int MOST = 150;
    /** Of the size of the screen on each side. */
    private static final double AROUND = 0.6;
    private static final double METRES_PER_DEGREE = 111_320;

    static final class Mark {
        final String id;
        final CameraPlace.Kind kind;
        final double lat, lng;

        Mark(String id, CameraPlace.Kind kind, double lat, double lng) {
            this.id = id; this.kind = kind; this.lat = lat; this.lng = lng;
        }
    }

    final double lat, lng;
    /** Half of what is on the screen, in degrees of latitude: the longer side, as the map may be turned. */
    final double half;
    final boolean near;

    private PointsInView(double lat, double lng, double half, boolean near) {
        this.lat = lat; this.lng = lng; this.half = half; this.near = near;
    }

    /** With a map of 256 dp for the whole world at zoom 0, as all of these are. */
    static PointsInView of(double lat, double lng, float zoom, float wideDp, float highDp) {
        double metres = 156_543.034 * Math.cos(Math.toRadians(lat)) / Math.pow(2, zoom);
        return new PointsInView(lat, lng, Math.max(wideDp, highDp) / 2 * metres / METRES_PER_DEGREE, zoom >= FROM_ZOOM);
    }

    /** Whether what was found for this is still right for [now]. */
    boolean covers(PointsInView now) {
        if (near != now.near) return false;
        if (!near) return true;
        double most = half * (1 + AROUND);
        return Math.abs(now.lat - lat) + now.half <= most && Math.abs(now.lng - lng) * shrink() + now.half <= most && now.half > half / 2;
    }

    private double shrink() { return Math.cos(Math.toRadians(lat)); }

    /** The nearest to the middle if there are too many. Of the lists only those that are switched on. */
    List<Mark> find(Points points, boolean speed, boolean tech) {
        if (!near) return Collections.emptyList();
        List<Mark> out = new ArrayList<>();
        double most = half * (1 + AROUND), shrink = shrink();
        for (Points.Point point : points.points) {
            List<Camera> on = new ArrayList<>(1);
            for (Camera c : point.cameras) {
                if (c.local ? tech : speed) if (Math.abs(c.lat - lat) <= most && Math.abs(c.lng - lng) * shrink <= most) on.add(c);
            }
            if (on.isEmpty()) continue;
            CameraPlace.Kind kind = point.zone != null ? CameraPlace.Kind.ZONE : new CameraPlace(0, on).kind;
            // Along a zone there are several, elsewhere it is one in two lists.
            Set<String> there = new HashSet<>();
            for (Camera c : on) {
                String place = Math.round(c.lat * 1e4) + "," + Math.round(c.lng * 1e4);
                if (there.add(place) && (point.zone != null || there.size() == 1)) out.add(new Mark(c.id + "@" + place, kind, c.lat, c.lng));
            }
        }
        if (out.size() <= MOST) return out;
        out.sort((a, b) -> Double.compare(away(a, shrink), away(b, shrink)));
        return out.subList(0, MOST);
    }

    private double away(Mark m, double shrink) { return Math.hypot(m.lat - lat, (m.lng - lng) * shrink); }
}
