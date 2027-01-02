package tw.maps;

/**
 * What a drive through average speed zones comes to on the screen: hands ZoneTracker the route and the positions, and
 * says what there is to show and when a zone has ended. Nothing of Maps in here, and nothing of how it is drawn.
 */
final class ZoneWatch {
    /** Off the route for this long, on the way to who knows where, there is nothing left to show. */
    static final long LOST_MS = 15_000;
    /** Outside a zone for less than this it is not entered anew: the route was lost, or is another. */
    static final long LEFT_MS = 60_000;
    /** So long what a zone came to stays after its end. */
    static final long ENDED_MS = 5000;

    /** Inside a zone. */
    static final class Inside {
        final RouteZones.Match match;
        /** km/h as shown, or -1 when the start was not driven past; and whether that is more than a guess, and over the limit. */
        final int average;
        final boolean sure, over;
        /** Metres to its end. */
        final int remaining;

        Inside(RouteZones.Match match, int average, boolean sure, boolean over, int remaining) {
            this.match = match; this.average = average; this.sure = sure; this.over = over; this.remaining = remaining;
        }
    }

    /** Just out of a zone, past its end. */
    static final class Ended {
        final RouteZones.Match match;
        /** Over all of it, as in [Inside]. */
        final int average;
        final boolean sure, over;
        private final long since;

        Ended(RouteZones.Match match, int average, boolean sure, long since) {
            this.match = match; this.average = average; this.sure = sure; this.since = since;
            over = match.zone.limit > 0 && average > match.zone.limit;
        }
    }

    /** The zone driven through at this moment, or null. There is one drive only; routes are made on any thread. */
    static volatile RouteZones.Driving driving;

    private final ZoneTracker tracker = new ZoneTracker();
    private RouteZones route;
    private long seen;
    /** The zone last driven in, and until when. */
    private String known;
    private long knownAt;
    /** Whether this position is the first in a zone, wherever in it that is. */
    boolean entered;
    /** Or null outside. */
    Inside inside;
    /** Null inside, and [ENDED_MS] after the end. */
    Ended ended;

    /** Navigation has ended, or zones are switched off. */
    void clear() {
        entered = false;
        tracker.route(null, Double.NaN);
        driving = null;
        route = null;
        inside = null;
        ended = null;
    }

    /** Whether there was something of a zone that has ended and now is long enough ago. */
    boolean expire(long time) {
        if (ended == null || time - ended.since < ENDED_MS) return false;
        ended = null;
        return true;
    }

    /**
     * [now] is the route driven, null when its zones are not known, and [at] the metres driven on it or NaN when off
     * it, at [time] of a clock that never goes back. Returns the zone whose end has just been passed, or null.
     */
    RouteZones.Match follow(RouteZones now, double at, long time) {
        if (now == null) {
            clear();
            return null;
        }
        // A new route begins about where the car is.
        if (now != route) {
            tracker.route(now, Double.isNaN(at) ? 0 : at);
            ended = null;
        }
        route = now;
        return follow(at, time);
    }

    /** Without a route: [now] is the zone the car has driven into, or null, and [at] the metres driven so far. */
    RouteZones.Match cruise(RouteZones.Match now, double at, long time) {
        if (route != null) clear();
        tracker.alone(now);
        return follow(at, time);
    }

    private RouteZones.Match follow(double at, long time) {
        expire(time);
        boolean left = tracker.at(at, time) == ZoneTracker.Event.LEFT;
        // Off the route it is still known where that was, and just then a new one is made.
        if (!Double.isNaN(at)) {
            seen = time;
            driving = tracker.driving();
        }
        inside = tracker.state != ZoneTracker.State.INSIDE || time - seen > LOST_MS ? null
                : new Inside(tracker.match, Double.isNaN(tracker.average) ? -1 : (int) Math.round(tracker.average),
                tracker.reliable, tracker.over, (int) tracker.remaining);
        entered = inside != null && (!inside.match.zone.id.equals(known) || time - knownAt >= LEFT_MS);
        if (inside != null) {
            known = inside.match.zone.id;
            knownAt = time;
            ended = null;
        }
        // Where the route turns off, the zone goes on without it: nothing has been passed there.
        if (!left || tracker.left.leaves) return null;
        if (inside == null) {
            double average = tracker.leftAverage;
            ended = new Ended(tracker.left, Double.isNaN(average) ? -1 : (int) Math.round(average), tracker.leftReliable, time);
        }
        return tracker.left;
    }
}
