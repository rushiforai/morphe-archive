package app.tikkamasalla.stremio.oneahead.demux;

/**
 * A read pace that changes while a file is read. {@link HttpRangeSource} asks it for the rate that
 * applies to the next bytes (the same bytes-over-elapsed rule, only the rate varies), so a rate
 * change never rewrites what was already read.
 */
public interface PaceRate {
    /** Bytes per second that apply to the n bytes just received; 0 or less means unpaced. */
    long bytesPerSec(int n);

    /** A guard or backoff wait cut into the current request: an in-flight probe must stop pricing it. */
    default void noteGuardWait() {
    }

    /** One summary line for the file just read, or null when nothing was paced. */
    String statsLine(String file);

    /** True while the reader should run its next requests unpaced (a throughput probe). */
    default boolean wantsProbe() {
        return false;
    }

    /** One finished request: its bytes and its network time (pace and decode excluded). */
    default void noteRequest(long bytes, long netNanos, boolean unpaced) {
    }

    /** SPEED-1: the rate a whole read should be planned with; a short unpaced throughput probe does not count. */
    default long planBps() {
        return bytesPerSec(0);
    }
}
