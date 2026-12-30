package app.southstar21.extension.youtubemusic.player;

/**
 * Seeking again and again while a previous or next button is held: where each skip goes. The media
 * session says where the song is up to a second late, so the skips add up here instead.
 */
final class HeldSeek {
    /** How long between two skips (ms). */
    static final long EVERY_MS = 450;
    /** Skips end this long before the song does (ms): past it, the next song would start. */
    private static final long END_MS = 1000;

    private final long from, step, duration;
    private long target;

    /**
     * @param from     where the song is (ms)
     * @param step     how far each skip goes (ms), below 0 to go back
     * @param duration the song's length (ms), or -1 if it isn't known
     */
    HeldSeek(long from, long step, long duration) {
        this.from = from;
        this.step = step;
        this.duration = duration;
        this.target = from;
    }

    /** Where the next skip goes, or -1 at the song's start or end: there's nothing left to skip. */
    long next() {
        long next = Math.max(0, target + step);
        if (duration > 0) next = Math.min(next, Math.max(0, duration - END_MS));
        if (next == target || step > 0 && next < target) return -1;
        target = next;
        return next;
    }

    /** How far the skips went altogether, e.g. "+30 s". */
    String label() {
        long seconds = Math.round(Math.abs(target - from) / 1000f);
        return (step > 0 ? "+" : "−") + seconds + " s";
    }
}
