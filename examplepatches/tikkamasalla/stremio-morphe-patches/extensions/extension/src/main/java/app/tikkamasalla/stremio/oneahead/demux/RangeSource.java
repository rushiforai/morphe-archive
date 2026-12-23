package app.tikkamasalla.stremio.oneahead.demux;

/** Positional reads of a remote file. One call is at most one body fetched over the network. */
public interface RangeSource {
    /** Reads up to len bytes at pos. Returns the count read; 0 means the file ends at or before pos. */
    int read(long pos, byte[] dst, int off, int len) throws DemuxException;

    /** Total file size, or -1 until the first read has told us. */
    long length();

    /** Body bytes received so far. */
    long bytesFetched();

    /** HTTP requests issued so far, redirect hops included. */
    int requests();

    /** Nanoseconds spent inside read() so far, sleeps included; 0 when a source does not time itself. */
    default long readNanos() {
        return 0;
    }

    /** Nanoseconds slept waiting for the player, a cancel poll or a backoff (not pacing). */
    default long waitNanos() {
        return 0;
    }

    /** Nanoseconds slept to hold the byte pace cap. */
    default long paceNanos() {
        return 0;
    }

    /** The adaptive-pace summary line for this file, or null when the pace is fixed or nothing was paced. */
    default String paceLine(String file) {
        return null;
    }

    /**
     * Makes a read running on another thread end soon with a CANCELLED failure (drops the live connection);
     * until {@link #clearAbort()} every read fails the same way. Sources that never block for long may ignore it.
     */
    default void abort() {
    }

    /** Lets reads run again after an {@link #abort()} whose reader thread has ended. */
    default void clearAbort() {
    }

    /** SPEED-1: ranges asked for in one request, and where each one's bytes are in the answer. */
    final class Parts {
        final long[] at;
        final int[] len, off;
        int n;
        byte[] raw;

        Parts(int max) {
            at = new long[max];
            len = new int[max];
            off = new int[max];
        }

        void add(long from, int count) {
            at[n] = from;
            len[n++] = count;
        }
    }

    /**
     * SPEED-1: fetches all these ranges (ascending, apart) with one request. False when this source or its server does not do that;
     * nothing was delivered then and the caller reads the plain way.
     */
    default boolean readParts(Parts parts) throws DemuxException {
        return false;
    }

    /** Ranges {@link #readParts} fetched so far. */
    default int partsFetched() {
        return 0;
    }

    /** True when {@link #expect} makes a run of reads one request. */
    default boolean streams() {
        return false;
    }

    /**
     * SPEED-1: the reads that follow run on towards {@code end}, so a request may ask for all of it and the next reads take it from the
     * same answer. -1 ends that and closes the connection; whoever sets it must end it.
     */
    default void expect(long end) {
    }

    /** SPEED-1: bytes per second the next reads can count on (the pace in force, or the link's own speed when unpaced). */
    default long planBps() {
        return 20_000_000L;
    }

    /** SPEED-1: what one more request costs before its first byte, in milliseconds. */
    default double latencyMs() {
        return 130;
    }

    /** SPEED-1: the reading thread is about to stand still: no connection stays open meanwhile, the next read asks anew. */
    default void idle() {
    }
}
