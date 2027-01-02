package tw.maps;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import tw.maps.SpeedCameraData.Camera;

/**
 * Finds the cameras a route passes. No Android and nothing of Maps in here, so it can be tested on its own.
 *
 * A route is a line of points in Maps' own coordinates: Mercator, the whole world 2^30 wide, zero at the
 * equator and Greenwich, x eastwards and y northwards. Positions along it are metres as Maps measures them,
 * which is what its events are placed by.
 */
final class RouteCameras {
    /** How far beside the line a camera may be: half of a wide carriageway, and the error of its position. */
    static final double ASIDE_M = 20;
    /** Within reach again this much further on is another pass, of a loop or after turning round. */
    private static final double ANOTHER_PASS_M = 200;
    /** The way the road runs is taken over this much before and after. */
    private static final double HEADING_M = 15;
    /** Together under the 1.1 km SpeedCameraData.near() sees at least, less ASIDE_M. */
    private static final double LOOK_AGAIN_M = 500, PIECE_M = 500;
    private static final double RADIANS = Math.PI / (1 << 29), EARTH_M = 2.001511821194711E7 / (1 << 29);

    /** One pass of one camera, [metres] from the start of the route. */
    static final class Pass {
        final Camera camera;
        final double metres, aside, heading;

        Pass(Camera camera, double metres, double aside, double heading) {
            this.camera = camera; this.metres = metres; this.aside = aside; this.heading = heading;
        }
    }

    private static final class Open {
        Pass best;
        double last;
    }

    /** This close to the line, and its heading known and this little off, a camera needs no road name to fit. */
    private static final double SURELY_ASIDE_M = 8, SURELY_OFF = 30;

    /** What the road is called from this point of the line on, or "" if unknown. */
    static final class Road {
        final int from;
        final String name;
        /** The manoeuvre at this point, "" if unknown; and all the roads it is on from there, as RoadNames writes them. */
        final String kind;
        final List<String> keys;

        Road(int from, String name) { this(from, name, "", RoadNames.read(name).isEmpty() ? Collections.emptyList() : Collections.singletonList(RoadNames.read(name))); }

        Road(int from, String name, String kind, List<String> keys) {
            this.from = from; this.name = name; this.kind = kind; this.keys = keys;
        }
    }

    final int[] x, y;
    /** Metres from the start to each point. */
    final double[] metres;

    /** [points] holds x and y in turns, each to be shifted left by [shift] (right if negative) and moved. */
    RouteCameras(int[] points, int shift, int moveX, int moveY) {
        int n = points.length / 2;
        x = new int[n];
        y = new int[n];
        metres = new double[n];
        for (int i = 0; i < n; i++) {
            int px = points[2 * i], py = points[2 * i + 1];
            x[i] = (shift < 0 ? px >> -shift : px << shift) + moveX;
            y[i] = (shift < 0 ? py >> -shift : py << shift) + moveY;
            if (i > 0) {
                double unit = unit((y[i - 1] + (double) y[i]) / 2);
                metres[i] = metres[i - 1] + Math.hypot((double) x[i] - x[i - 1], (double) y[i] - y[i - 1]) * unit;
            }
        }
    }

    static double x(double lng) { return Math.toRadians(lng) / RADIANS; }

    static double y(double lat) {
        double t = Math.tan(Math.toRadians(lat));
        return Math.log(t + Math.sqrt(t * t + 1)) / RADIANS;
    }

    private static double lng(double x) { return Math.toDegrees(x * RADIANS); }

    private static double lat(double y) { return Math.toDegrees(2 * Math.atan(Math.exp(y * RADIANS)) - Math.PI / 2); }

    /** Metres per unit there. */
    static double unit(double y) { return EARTH_M / Math.cosh(y * RADIANS); }

    int points() { return x.length; }

    double length() { return x.length == 0 ? 0 : metres[x.length - 1]; }

    List<Pass> passes(SpeedCameraData data) { return passes(data, new ArrayList<>()); }

    /**
     * Every pass of a camera that watches the way the route goes there, in order along the route. [roads], in order
     * too, help where the line alone does not tell the camera's road from one that crosses it or runs beside it.
     */
    List<Pass> passes(SpeedCameraData data, List<Road> roads) { return passes(data, roads, new HashSet<>()); }

    /** As above; the cameras on the road above or beneath are added to [elsewhere]. */
    List<Pass> passes(SpeedCameraData data, List<Road> roads, Set<String> elsewhere) {
        List<Pass> out = new ArrayList<>();
        double[] begins = begins(roads);
        Map<Camera, Open> open = new HashMap<>();
        List<Camera> near = null;
        double lookedAt = 0;
        for (int i = 1; i < x.length; i++) {
            double dx = (double) x[i] - x[i - 1], dy = (double) y[i] - y[i - 1], length = metres[i] - metres[i - 1];
            if (!(length > 0)) continue;
            int pieces = (int) Math.ceil(length / PIECE_M);
            for (int p = 0; p < pieces; p++) {
                double from = p / (double) pieces, to = (p + 1) / (double) pieces, start = metres[i - 1] + from * length;
                if (near == null || start - lookedAt > LOOK_AGAIN_M) {
                    near = data.near(lat(y[i - 1] + from * dy), lng(x[i - 1] + from * dx));
                    lookedAt = start;
                }
                for (Camera c : near) {
                    double cx = x(c.lng) - x[i - 1], cy = y(c.lat) - y[i - 1];
                    double t = Math.max(from, Math.min(to, (cx * dx + cy * dy) / (dx * dx + dy * dy)));
                    double aside = Math.hypot(cx - t * dx, cy - t * dy) * unit(y[i]);
                    if (aside > ASIDE_M) continue;
                    double at = metres[i - 1] + t * length, heading = heading(at);
                    if (!c.watches(heading) || onAnother(c, aside, heading, roads, i - 1)) continue;
                    Open pass = open.get(c);
                    if (pass != null && at - pass.last > ANOTHER_PASS_M) {
                        out.add(pass.best);
                        pass = null;
                    }
                    if (pass == null) open.put(c, pass = new Open());
                    pass.last = at;
                    if (pass.best == null || aside < pass.best.aside) pass.best = new Pass(c, at, aside, heading);
                }
            }
        }
        for (Open pass : open.values()) out.add(pass.best);
        out.removeIf(p -> {
            boolean other = p.camera.level.elsewhere(roads, begins, p.metres) || RoadLevels.beneath(p.camera.id) && CameraRoad.above(roads, begins, p.metres);
            if (other) elsewhere.add(p.camera.id);
            return other;
        });
        out.sort((a, b) -> Double.compare(a.metres, b.metres));
        return out;
    }


    /** Metres along the route at which each step begins, and at last its end. */
    double[] begins(List<Road> roads) {
        double[] out = new double[roads.size() + 1];
        for (int i = 0; i < roads.size(); i++) out[i] = points() == 0 ? 0 : metres[Math.min(roads.get(i).from, points() - 1)];
        out[roads.size()] = length();
        return out;
    }

    private static boolean onAnother(Camera c, double aside, double heading, List<Road> roads, int point) {
        if (c.road.isEmpty()) return false;
        double off = c.heading < 0 ? 180 : Math.abs(((heading - c.heading) % 360 + 540) % 360 - 180);
        if (aside <= SURELY_ASIDE_M && off <= SURELY_OFF) return false;
        Road here = null, next = null;
        for (Road r : roads) {
            if (r.from <= point) here = r; else { if (r.from <= point + 1) next = r; break; }
        }
        // One of several names of the road is enough.
        String key = RoadNames.read(c.road);
        if (here != null && here.keys.contains(key) || next != null && next.keys.contains(key)) return false;
        return here != null && RoadNames.differ(c.road, here.name)
                && (next == null || next.name.isEmpty() || RoadNames.differ(c.road, next.name));
    }

    private double heading(double at) {
        double[] a = point(at - HEADING_M), b = point(at + HEADING_M);
        return Math.toDegrees(Math.atan2(b[0] - a[0], b[1] - a[1]));
    }

    double[] point(double at) {
        int low = 0, high = x.length - 1;
        if (at <= 0) return new double[] {x[0], y[0]};
        if (at >= metres[high]) return new double[] {x[high], y[high]};
        while (high - low > 1) {
            int middle = (low + high) >>> 1;
            if (metres[middle] <= at) low = middle; else high = middle;
        }
        double t = (at - metres[low]) / (metres[high] - metres[low]);
        return new double[] {x[low] + t * ((double) x[high] - x[low]), y[low] + t * ((double) y[high] - y[low])};
    }
}
