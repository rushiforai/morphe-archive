package io.github.jibrilfr.truequeue.extension.queue;

import java.util.ArrayDeque;
import java.util.Deque;

/** Stops something that happens too often, which would mean that the app undoes it every time. */
final class RunLimiter {

    private final int maximum;
    private final long period;
    private final Deque<Long> runs = new ArrayDeque<>();

    /** Allows a number of runs in a period. */
    RunLimiter(int maximum, long period) {
        this.maximum = maximum;
        this.period = period;
    }

    /** @param now The present time, in the unit of the period. */
    boolean allows(long now) {
        while (!runs.isEmpty() && now - runs.peekFirst() >= period) runs.removeFirst();
        if (runs.size() >= maximum) return false;
        runs.addLast(now);
        return true;
    }
}
