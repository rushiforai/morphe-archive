package tw.maps;

import java.util.List;

/**
 * Which camera on the route comes next, how far it is, and which speed limit goes with it: what is shown beside
 * the speedometer. Nothing of Maps in here.
 */
final class CameraAhead {
    /** One on the route, [metres] from its start. */
    static final class Item {
        final long id;
        final int metres;
        final CameraPlace place;

        Item(long id, int metres, CameraPlace place) {
            this.id = id; this.metres = metres; this.place = place;
        }
    }

    /** From this many metres on, on fast roads and in town. */
    static final int REACH_FAST_M = 1000, REACH_M = 500;
    private static final int FAST_LIMIT = 70;
    private static final double FAST_SPEED = 60 / 3.6;

    /** Coming closer by more than this at once is another route or position, not driving. */
    private static final int JUMP_M = 200;
    /** Set back no further than this, it is still the one just passed. */
    private static final int SET_BACK_M = 100;

    private long near, limited, called, behind;
    private double away;
    /** The next one, or null when none is near enough, and the metres to it. */
    Item next;
    int distance;
    /** Whether that is near enough to have been announced. */
    boolean announced;
    /** Whether this update has passed the one that was next and announced: a camera, not the start of a zone. */
    boolean passed;
    /** That of the next one, or if that measures no speed, of the one behind it once it is announced; -1 for none. */
    int limit = -1;

    /** The one last passed, or 0. */
    long behind() { return behind; }

    /** The one that limit is of, or 0. */
    long limitOf() { return limit < 0 ? 0 : limited; }

    void clear() {
        next = null;
        near = limited = called = 0;
        announced = passed = false;
        limit = -1;
    }

    /** [items] in order along the route, being [at] metres on it and going [speed] m/s, or NaN. */
    void update(List<Item> items, double at, double speed) {
        passed = announced && passed(items, at);
        next = null;
        announced = false;
        limit = -1;
        for (Item i : items) {
            double metres = i.metres - at;
            if (i.id == behind && metres > SET_BACK_M) behind = 0;
            if (metres <= 0) continue;
            if (next == null) {
                boolean fast = i.place.limit >= FAST_LIMIT || speed >= FAST_SPEED;
                // Once shown it stays, also when slowing down.
                if (i.id != near && metres > Math.max(fast ? REACH_FAST_M : REACH_M, announced(i, speed))) return;
                next = i;
                distance = (int) metres;
                away = metres;
                near = i.id;
                announced = i.id == called || metres <= announced(i, speed);
                if (announced) called = i.id;
            }
            if (!i.place.speed || i.place.limit <= 0) continue;
            if (i != next && i.id != limited && metres > announced(i, speed)) return;
            limited = i.id;
            limit = i.place.limit;
            return;
        }
    }

    private boolean passed(List<Item> items, double at) {
        if (next.place.kind == CameraPlace.Kind.ZONE || next.id == behind) return false;
        for (Item i : items) {
            // Looked up again: a new route may begin elsewhere.
            if (i.id != next.id) continue;
            double metres = i.metres - at;
            if (metres > 0 || away - metres > JUMP_M) return false;
            behind = i.id;
            return true;
        }
        return false;
    }

    /** The metres before it at which Maps announces it at this speed. */
    private static double announced(Item i, double speed) {
        boolean slow = CameraEvents.slow(CameraEvents.type(i.place)[0]);
        double metres = speed > 0 ? speed * (slow ? NativeCameraEvents.SECONDS_BEFORE_RED_LIGHT : NativeCameraEvents.SECONDS_BEFORE) : 0;
        return Math.max(metres, slow ? NativeCameraEvents.METRES_BEFORE_RED_LIGHT : NativeCameraEvents.METRES_BEFORE);
    }

    /** Rounded as Maps rounds the distance to a turn: 10 m steps, 50 m from 300 m on, and 1.2 km. */
    static String text(int metres, boolean chinese) {
        String km = chinese ? " 公里" : " km";
        if (metres < 975) {
            int step = metres >= 300 ? 50 : 10;
            return (metres + step / 2) / step * step + (chinese ? " 公尺" : " m");
        }
        long tenths = Math.max(10, Math.round(metres / 100.0));
        return (tenths >= 100 ? String.valueOf(Math.round(metres / 1000.0)) : tenths / 10 + "." + tenths % 10) + km;
    }
}
