package app.morphed.extension.twitch.musicfilter;

/**
 * A song being taken out: its clean copy (16-bit, left and right), and where it is: the song sample under stream
 * sample s is s + offset + rate * (s - anchor) (rate: how much faster the song runs in the stream than in its copy, a
 * few parts in ten thousand at most, the streamer's clocks; see {@link Follower}); which copy that is (videoId), and
 * which retry it came from (round: the cancellers start afresh for a new one).
 */
public final class Playing {
    public final Song song;
    public final SongCopy copy;
    public final long offset;
    public final int round;
    public final double rate;
    public final long anchor;

    public Playing(Song song, SongCopy copy, long offset, int round) {
        this(song, copy, offset, round, 0.0, 0);
    }

    public Playing(Song song, SongCopy copy, long offset, int round, double rate, long anchor) {
        this.song = song;
        this.copy = copy;
        this.offset = offset;
        this.round = round;
        this.rate = rate;
        this.anchor = anchor;
    }

    /** The song sample (fractional) under stream sample start, by its own speed. */
    double at(long start) {
        return at(start, rate);
    }

    /** The song sample (fractional) under stream sample start, by this speed. */
    double at(long start, double speed) {
        return start + offset + speed * (start - anchor);
    }

    /** The same song from the same copy: song sample at under stream sample start, running at speed. */
    public Playing movedTo(long at, long start, double speed) {
        return new Playing(song, copy, at - start, round, speed, start);
    }

    /** Whether it is the same song (by Shazam's key, title and artist), wherever it is. */
    boolean sameSong(Playing other) {
        return song.equals(other.song);
    }
}
