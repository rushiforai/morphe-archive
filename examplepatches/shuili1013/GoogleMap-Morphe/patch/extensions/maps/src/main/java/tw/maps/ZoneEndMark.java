package tw.maps;

/**
 * What the marker at the end of an average speed zone shows: the flag alone, and once the car is in the zone and the
 * marker can be seen, for some seconds what it is, and then how far it is.
 */
enum ZoneEndMark {
    CLOSED, WORDS, DISTANCE;

    static final int WORDS_MS = 4000;
    /** So long it takes to open, to close and to change its width; and until it has begun, its label being changed first. */
    static final int MOVING_MS = 500, BEGINS_MS = 350;

    /** After it could be seen for [ms]. */
    static ZoneEndMark at(long ms) { return ms < WORDS_MS ? WORDS : DISTANCE; }

    /** Which of [steps] pictures it has after moving for [ms]: fast at first and slower to the end. */
    static int step(long ms, int steps) {
        double left = 1 - Math.max(0, Math.min(1, ms / (double) MOVING_MS));
        return (int) Math.round((1 - left * left * left) * (steps - 1));
    }
}
