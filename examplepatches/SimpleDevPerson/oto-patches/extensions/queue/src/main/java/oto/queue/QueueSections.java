package oto.queue;

import java.util.List;
import java.util.Objects;
import java.util.function.ToLongFunction;

public final class QueueSections {
    public static final int MANUAL = 1;
    public static final int UPCOMING = 2;
    public static final int MANUAL_EMPTY = 4;
    public static final int UPCOMING_EMPTY = 8;
    private static final long NONE = -1;
    static final QueueSections HIDDEN = new QueueSections(NONE, NONE, NONE);

    private final long firstInQueue;
    private final long firstUpcoming;
    private final long emptyFooter;

    private QueueSections(long firstInQueue, long firstUpcoming, long emptyFooter) {
        this.firstInQueue = firstInQueue;
        this.firstUpcoming = firstUpcoming;
        this.emptyFooter = emptyFooter;
    }

    public static <T> QueueSections forTimeline(List<T> playing, ToLongFunction<T> id, int current) {
        boolean hasCurrent = current >= 0 && current < playing.size();
        long firstInQueue = hasCurrent ? id.applyAsLong(playing.get(0)) : NONE;
        int historyEnd = QueueOrder.historyEnd(playing, id, hasCurrent ? current : -1);
        if (historyEnd >= 0 && firstInQueue == NONE) firstInQueue = id.applyAsLong(playing.get(0));
        long lastInQueue = historyEnd >= 0 ? id.applyAsLong(playing.get(historyEnd)) : NONE;
        for (int i = historyEnd + 1; i < playing.size(); i++) {
            long occurrence = id.applyAsLong(playing.get(i));
            if (!QueueOrder.pending(occurrence) && !QueueOrder.consumed(occurrence)) {
                return new QueueSections(firstInQueue, occurrence, NONE);
            }
            if (firstInQueue == NONE) firstInQueue = occurrence;
            lastInQueue = occurrence;
        }
        return new QueueSections(firstInQueue, NONE, lastInQueue);
    }

    public int before(long occurrence) {
        if (occurrence == NONE) return 0;
        if (occurrence == firstInQueue) return MANUAL;
        if (occurrence == firstUpcoming) return UPCOMING | (firstInQueue == NONE ? MANUAL_EMPTY : 0);
        return 0;
    }

    public int after(long occurrence) {
        if (occurrence == NONE || occurrence != emptyFooter) return 0;
        return UPCOMING_EMPTY;
    }

    @Override public boolean equals(Object other) {
        if (!(other instanceof QueueSections)) return false;
        QueueSections sections = (QueueSections) other;
        return firstInQueue == sections.firstInQueue && firstUpcoming == sections.firstUpcoming
                && emptyFooter == sections.emptyFooter;
    }

    @Override public int hashCode() {
        return Objects.hash(firstInQueue, firstUpcoming, emptyFooter);
    }
}
