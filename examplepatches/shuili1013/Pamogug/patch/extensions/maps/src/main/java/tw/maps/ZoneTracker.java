package tw.maps;

import java.util.Collections;
import java.util.List;

import tw.maps.RouteZones.Match;

/**
 * Follows a drive through average speed zones: the average so far, how much is left, and when it is over. Fed with
 * the metres along the route and a clock that never goes back. Not for more than one thread at a time.
 */
final class ZoneTracker {
    enum State { NONE, BEFORE, INSIDE }

    enum Event { NONE, ENTERED, LEFT }

    /** 250 km/h: faster than that is a jump of the position, not a drive. */
    private static final double MAX_SPEED = 250 / 3.6, JUMP_M = 100;
    /** As far back as positions wander. */
    private static final double BACK_M = 50;
    /** A position that jumped is believed when it is there for the third time. */
    private static final int BELIEVED = 3;
    /** Positions further apart in time than this have a gap between them, as in SpeedCameraAlerter. */
    private static final long GAP_MS = 3500;
    /** Until this long after the start, the error of the first positions is most of the average. */
    private static final long SETTLED_MS = 5000;
    /** The end of the zone just left is no zone again when a new route begins a little before it. */
    private static final double ECHO_M = 500;

    State state = State.NONE;
    /** The zone ahead or the one inside, or null. */
    Match match;
    /** Metres to its start when before it, and to its end, or where the route leaves it, when inside. */
    double distance, remaining;
    /** km/h since the start of the zone, stops included, or NaN when it is not known when that was passed. */
    double average = Double.NaN;
    /** Whether [average], as it is shown (rounded), is over the limit; never when either is unknown. */
    boolean over;
    /** False while the numbers are held or doubtful: no position, one that jumped, or none when the zone began. */
    boolean reliable;

    /** The last zone left, with the average over all of it, or NaN. */
    Match left;
    double leftAverage = Double.NaN;
    boolean leftReliable;

    private RouteZones route;
    private List<Match> matches = Collections.emptyList();
    private int next;
    /** The last position believed, NaN for none, and its time. */
    private double metres = Double.NaN;
    private long time;
    /** When the zone was entered, in milliseconds, or NaN; and how wrong that may be. */
    private double entered = Double.NaN, unsure;
    private double jumped;
    private long jumpedAt;
    private int jumps;

    /**
     * A new route, or null for none. Inside a zone that it runs through as well, all goes on as before; otherwise
     * what was measured is dropped, without an event. [car] is the first position on it, or NaN. Returns whether it
     * goes on.
     */
    boolean route(RouteZones now, double car) {
        Match kept = null;
        if (now == null) {
            metres = Double.NaN;
        } else if (route != null && !Double.isNaN(metres)) {
            if (state == State.INSIDE) kept = now.carry(route, match, metres, car);
            metres = now.locate(route, metres, car);
        }
        route = now;
        matches = now == null ? Collections.emptyList() : now.matches;
        next = 0;
        jumps = 0;
        if (kept == null) {
            clear();
            return false;
        }
        matches = RouteZones.after(kept, matches);
        match = kept;
        return true;
    }

    /** Without a route: the zone the car has driven into, in metres of the drive, or null for none or no longer. */
    void alone(Match now) {
        if (route != null) route(null, Double.NaN);
        Match before = matches.isEmpty() ? null : matches.get(0);
        if (now == before) return;
        if (state == State.INSIDE && now != null && match == before && now.zone == before.zone && now.from == before.from) {
            // Only its end has moved.
            match = now;
            matches = Collections.singletonList(now);
            return;
        }
        clear();
        matches = now == null ? Collections.emptyList() : Collections.singletonList(now);
        next = 0;
    }

    /** The zone inside of and where in it, for the next route; or null. */
    RouteZones.Driving driving() {
        return state == State.INSIDE && route != null && !Double.isNaN(metres) ? new RouteZones.Driving(route, match, metres) : null;
    }

    private void clear() {
        state = State.NONE;
        match = null;
        average = entered = Double.NaN;
        distance = remaining = unsure = 0;
        over = reliable = false;
    }

    /**
     * The position in metres along the route, or NaN when there is none, at [now] milliseconds. Returns LEFT once for
     * each zone that was entered, also when the next one begins at once; [state] tells.
     */
    Event at(double at, long now) {
        if (Double.isNaN(at) || Double.isInfinite(at)) {
            reliable = false;
            return Event.NONE;
        }
        boolean known = !Double.isNaN(metres);
        if (known) {
            if (now <= time) return Event.NONE;
            if (!possible(at - metres, now - time)) {
                jumps = jumps > 0 && now > jumpedAt && possible(at - jumped, now - jumpedAt) ? jumps + 1 : 1;
                jumped = at;
                jumpedAt = now;
                if (jumps < BELIEVED) {
                    reliable = false;
                    return Event.NONE;
                }
                // Back before the start: that was never entered.
                if (state == State.INSIDE && at < match.from - BACK_M) clear();
                // Navigation may begin with a position of long ago: what was ahead of the car, but behind that, is ahead again.
                if (state != State.INSIDE) next = 0;
                // Nobody drove what was jumped over, so nobody knows when a start in there was passed.
                known = false;
            }
        }
        jumps = 0;
        Event event = Event.NONE;
        while (next < matches.size()) {
            Match m = matches.get(next);
            if (state != State.INSIDE) {
                match = m;
                if (at < m.from) {
                    state = State.BEFORE;
                    distance = m.from - at;
                    average = Double.NaN;
                    over = false;
                    reliable = true;
                    break;
                }
                boolean seen = known && metres < m.from;
                if (at >= m.to && !seen || !seen && left != null && left.zone.id.equals(m.zone.id) && m.to - at < ECHO_M) {
                    next++;
                    continue;
                }
                state = State.INSIDE;
                entered = seen && !m.joins ? when(m.from, at, now) : Double.NaN;
                // Without a gap the time between two positions is good to a fraction of a second.
                unsure = now - time > GAP_MS ? now - time : 0;
                if (event == Event.NONE) event = Event.ENTERED;
            }
            if (at < m.to) {
                remaining = Math.min(m.to - at, m.to - m.from);
                average = average(m, at, now);
                over = m.zone.limit > 0 && Math.round(average) > m.zone.limit;
                reliable = !Double.isNaN(average) && now - entered >= SETTLED_MS && unsure * 10 <= now - entered;
                break;
            }
            double end = known ? when(m.to, at, now) : now;
            left = m;
            leftAverage = average(m, m.to, end);
            leftReliable = !Double.isNaN(leftAverage) && (unsure + (now - time > GAP_MS ? now - time : 0)) * 10 <= end - entered;
            event = Event.LEFT;
            next++;
            state = State.NONE;
            entered = Double.NaN;
        }
        if (next >= matches.size()) clear();
        metres = at;
        time = now;
        return event;
    }

    private static boolean possible(double step, long ms) {
        return step >= -BACK_M && step <= Math.max(JUMP_M, MAX_SPEED * ms / 1000);
    }

    /** When [place] was passed, on the way from the last position to this one at a steady speed. */
    private double when(double place, double at, long now) {
        return at > metres ? time + (now - time) * Math.max(0, Math.min(1, (place - metres) / (at - metres))) : now;
    }

    private double average(Match m, double at, double now) {
        double seconds = (now - entered) / 1000;
        double speed = seconds > 0 ? Math.max(0, at - m.from) / seconds : Double.NaN;
        if (speed <= MAX_SPEED) return speed * 3.6;
        // The position jumped ahead inside the zone. It would come down to something believable later, and still be wrong.
        if (seconds * 1000 >= SETTLED_MS) entered = Double.NaN;
        return Double.NaN;
    }
}
