package io.github.kelsios.artistfix;

import java.util.ArrayDeque;

/** Keeps lookups below the roughly 20 calls a minute that Apple documents. */
final class AppleLimiter {

    private static final int CALLS_PER_MINUTE = 18;
    private static final long MINUTE_MS = 60_000L;
    /** Kept free for artists the user opens. Most checks need two to five calls, some eleven. */
    private static final int RESERVED = 4;
    /** The same while the user goes from one artist to the next. */
    private static final int RESERVED_WHILE_BROWSING = 11;
    private static final long BROWSING_MS = 3L * MINUTE_MS;

    private final ArrayDeque<Long> calls = new ArrayDeque<>();

    /**
     * How many calls have to be possible before a check in advance may make one.
     *
     * @param openedAtMs when the user opened or searched for an artist the last time
     */
    static int neededAhead(long nowMs, long openedAtMs) {
        return 1 + (ArtistBook.age(nowMs, openedAtMs) < BROWSING_MS ? RESERVED_WHILE_BROWSING : RESERVED);
    }

    /** @return false when the call must not be made now */
    synchronized boolean take(long nowMs) {
        forgetOld(nowMs);
        if (calls.size() >= CALLS_PER_MINUTE) {
            return false;
        }
        calls.addLast(nowMs);
        return true;
    }

    /** For a call that did not get as far as Apple. */
    synchronized void giveBack() {
        calls.pollLast();
    }

    /** How long to wait until {@code wanted} calls can be made in a row. */
    synchronized long waitFor(int wanted, long nowMs) {
        forgetOld(nowMs);
        int tooMany = calls.size() + wanted - CALLS_PER_MINUTE;
        if (tooMany <= 0) {
            return 0L;
        }
        int i = 0;
        for (long at : calls) {
            if (++i == tooMany) {
                return Math.max(0L, at + MINUTE_MS - nowMs);
            }
        }
        return MINUTE_MS;
    }

    private void forgetOld(long nowMs) {
        while (!calls.isEmpty() && (nowMs < calls.peekFirst() || nowMs - calls.peekFirst() >= MINUTE_MS)) {
            calls.removeFirst();
        }
    }
}
