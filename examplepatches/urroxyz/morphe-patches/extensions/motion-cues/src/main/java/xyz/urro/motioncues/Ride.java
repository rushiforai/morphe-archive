package xyz.urro.motioncues;

/** Turns noisy activity readings into rides. No Android code, so tests can replay whole trips. */
final class Ride {
    enum Change { NONE, STARTED, ENDED }

    static final int CERTAIN = 75, LIKELY = 50;
    static final long CONFIRM_WITHIN = 3 * 60_000L;
    /** Long enough to sit through traffic lights, stations and jams. */
    static final long END_AFTER = 10 * 60_000L;

    boolean riding;
    long lastVehicle, likelySince;
    int steps;
    /** Someone opened the overlay themselves during this ride, so opening and closing it is up to them. */
    boolean byHand;

    /** One certain reading starts a ride, or two likely ones close together. */
    Change accept(Sample sample, long now) {
        boolean likely = sample.vehicle >= LIKELY;
        if (!riding) {
            boolean confirmed = likely && likelySince > 0 && now - likelySince <= CONFIRM_WITHIN;
            if (sample.vehicle >= CERTAIN || confirmed) {
                riding = true;
                lastVehicle = now;
                likelySince = 0;
                steps = 0;
                return Change.STARTED;
            }
            if (likely) likelySince = now;
            else if (sample.moving >= CERTAIN) likelySince = 0;
            return Change.NONE;
        }
        if (likely) {
            lastVehicle = now;
            steps = 0;
            return Change.NONE;
        }
        // A single reading can be someone changing seats, so it takes two to call it walking away.
        if (sample.moving >= CERTAIN && ++steps >= 2) return end();
        return expire(now);
    }

    /** Play services stops reporting while the phone lies still, so time has to end the ride too. */
    Change expire(long now) {
        return riding && (now - lastVehicle >= END_AFTER || now < lastVehicle) ? end() : Change.NONE;
    }

    /** Once per ride, or again if the app closed the overlay on its own at a long stop. */
    boolean shouldOpen(Change change, boolean inVehicle, boolean running, boolean automatic) {
        if (change != Change.NONE) byHand = false;
        if (riding && running && (!automatic || change == Change.STARTED)) byHand = true;
        boolean closed = change != Change.STARTED && (automatic || byHand);
        return riding && inVehicle && !running && !closed;
    }

    private Change end() {
        riding = false;
        steps = 0;
        likelySince = 0;
        return Change.ENDED;
    }
}
