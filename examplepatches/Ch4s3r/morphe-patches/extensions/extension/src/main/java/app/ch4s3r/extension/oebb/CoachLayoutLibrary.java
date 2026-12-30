package app.ch4s3r.extension.oebb;

import java.util.Collection;

public final class CoachLayoutLibrary {
    private static final double SEAT_COUNT_TOLERANCE = 0.15;
    private static final int MINIMUM_SEAT_COUNT_TOLERANCE = 3;

    private CoachLayoutLibrary() {
    }

    public static StoredLayout bestMatch(Collection<StoredLayout> knownLayouts, SeatCapacity capacity, int coachNumber) {
        if (capacity == null || capacity.total() == 0) {
            return null;
        }
        int allowedDifference = Math.max(MINIMUM_SEAT_COUNT_TOLERANCE, (int) Math.round(capacity.total() * SEAT_COUNT_TOLERANCE));
        StoredLayout best = null;
        for (StoredLayout layout : knownLayouts) {
            int difference = Math.abs(layout.seatCount - capacity.total());
            if (!layout.classes.equals(capacity.classes()) || difference > allowedDifference) {
                continue;
            }
            if (best == null || isBetter(layout, best, capacity, coachNumber)) {
                best = layout;
            }
        }
        return best;
    }

    private static boolean isBetter(StoredLayout candidate, StoredLayout current, SeatCapacity capacity, int coachNumber) {
        int candidateDifference = Math.abs(candidate.seatCount - capacity.total());
        int currentDifference = Math.abs(current.seatCount - capacity.total());
        if (candidateDifference != currentDifference) {
            return candidateDifference < currentDifference;
        }
        boolean candidateSamePosition = candidate.positionInSet == coachNumber % 10;
        boolean currentSamePosition = current.positionInSet == coachNumber % 10;
        return candidateSamePosition && !currentSamePosition;
    }
}
