package dev.jason.gboardpatches.extension.micunblock;

/**
 * Owns the "did we disable the microphone privacy toggle?" decision and the generation that
 * invalidates an in-flight start when dictation stops.
 *
 * <p>{@link #beginStart()} reserves ownership before the asynchronous unblock command runs.
 * {@link #beginStop()} invalidates that reservation even though the toggle has not been changed
 * yet. A late {@link #completeUnblock(long)} then fails, and the caller must undo the unblock.</p>
 */
final class MicUnblockGate {
    static final long START_ALREADY_UNBLOCKED = 0L;
    static final long START_IN_FLIGHT = -1L;

    private boolean unblockedByUs;
    private boolean startPending;
    private long generation;

    /** Returns a token for a new start, or one of the two sentinel values. */
    synchronized long beginStart() {
        if (unblockedByUs) {
            return START_ALREADY_UNBLOCKED;
        }
        if (startPending) {
            return START_IN_FLIGHT;
        }
        startPending = true;
        return ++generation;
    }

    synchronized boolean isStartCurrent(long token) {
        return startPending && generation == token;
    }

    /** Claims ownership after the unblock command succeeded. */
    synchronized boolean completeUnblock(long token) {
        if (!startPending || generation != token) {
            return false;
        }
        startPending = false;
        unblockedByUs = true;
        return true;
    }

    /** Releases a start that failed before changing the toggle. */
    synchronized void failStart(long token) {
        if (startPending && generation == token) {
            startPending = false;
        }
    }

    /** Invalidates any pending start and returns whether we must restore the microphone. */
    synchronized boolean beginStop() {
        generation++;
        startPending = false;
        if (!unblockedByUs) {
            return false;
        }
        unblockedByUs = false;
        return true;
    }

    /**
     * Retains ownership after a cancelled start could not reblock the microphone. The toggle is
     * still off, so any newer start or stop must know that it needs restoring.
     */
    synchronized void claimForRestoreRetry() {
        unblockedByUs = true;
    }

    synchronized boolean isUnblockedByUs() {
        return unblockedByUs;
    }
}
