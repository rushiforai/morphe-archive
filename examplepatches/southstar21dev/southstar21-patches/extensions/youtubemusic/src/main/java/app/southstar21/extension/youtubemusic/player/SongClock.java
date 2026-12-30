package app.southstar21.extension.youtubemusic.player;

/**
 * Where the playing song is, worked out from the last word on it. YouTube Music can be late to say
 * that a new song began (its media session waits up to a second between updates), which is just
 * when a fade in counts. So a song that ran past its end has gone over to the next one, and a new
 * audio track without a word since plays a song from its start.
 */
final class SongClock {
    /** How long the word on a new song may take: past it, what was last said stands. */
    static final long LATE_MS = 3000;
    /** This close to its end when a new track comes, a song is over. */
    private static final long END_MS = 2000;

    private SongClock() {
    }

    /**
     * The position in the song (ms).
     *
     * @param now      the time now, on the clock of {@code saidAt} and {@code trackAt}
     * @param saidAt   when {@code said} was the position
     * @param playing  whether it has moved on since
     * @param duration the song's length, or 0 if unknown
     * @param trackAt  when the newest audio track came, or 0 before the first
     * @param live     whether changes are said right away (then a new track with nothing said is
     *                 a seek or a new output, unless the song was at its end)
     */
    static long position(long now, long saidAt, long said, boolean playing, float speed, long duration,
                         long trackAt, boolean live) {
        long position = said + (playing ? (long) ((now - saidAt) * speed) : 0);
        if (playing && trackAt > saidAt && now - trackAt < LATE_MS) {
            long then = said + (long) ((trackAt - saidAt) * speed);
            if (!live || duration > 0 && then >= duration - END_MS) return (long) ((now - trackAt) * speed);
        }
        if (playing && duration > 0 && position >= duration && position - duration < LATE_MS) {
            return position - duration;
        }
        return Math.max(0, position);
    }
}
