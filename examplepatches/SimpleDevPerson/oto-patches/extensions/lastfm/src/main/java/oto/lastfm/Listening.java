package oto.lastfm;

/** Counts wall time during advancing playback. All times are milliseconds, except the submitted timestamp. */
public final class Listening {
    public static final class Track {
        public final String artist;
        public final String title;
        public final String album;
        public final String albumArtist;
        public final long duration;

        public Track(String artist, String title, String album, String albumArtist, long duration) {
            this.artist = artist;
            this.title = title;
            this.album = album;
            this.albumArtist = albumArtist;
            this.duration = duration;
        }

        static boolean known(String value) {
            return value != null && !value.trim().isEmpty() && !value.equalsIgnoreCase("<unknown>");
        }

        boolean hasMetadata() { return known(artist) && known(title); }
    }

    public static final class Play {
        public final Track track;
        public final long timestamp;

        public Play(Track track, long timestamp) {
            this.track = track;
            this.timestamp = timestamp;
        }
    }

    private Track track;
    private long started = -1;
    private long lastTime;
    private long lastPosition;
    private long played;
    private boolean wasPlaying;
    private boolean queued;

    public void start(Track next) {
        track = next;
        started = -1;
        played = 0;
        wasPlaying = false;
        queued = false;
    }

    public void discontinuity() {
        wasPlaying = false;
    }

    public Play sample(long now, long wallTime, long position, boolean playing) {
        return sample(now, wallTime, position, playing, ScrobbleOptions.DEFAULT);
    }

    Play sample(long now, long wallTime, long position, boolean playing, ScrobbleOptions options) {
        if (track == null || track.duration <= 30_000 || track.duration < options.minimumSeconds * 1000L || queued) return null;
        if (!track.hasMetadata() && (!options.parseTitle || !Track.known(track.title))) return null;
        if (started < 0 && playing && position >= 0) started = wallTime / 1000;
        long elapsed = now - lastTime;
        long advanced = position - lastPosition;
        if (wasPlaying && position >= 0 && elapsed > 0 && advanced > 0) {
            // Samples also bound position jumps made outside the service seek entry point.
            if (advanced <= elapsed * 4 + 250) played += elapsed;
        }
        lastTime = now;
        lastPosition = position;
        wasPlaying = playing && position >= 0;
        if (played < options.threshold(track.duration)) return null;
        queued = true;
        return new Play(track, started);
    }
}
