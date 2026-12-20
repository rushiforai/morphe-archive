package app.mapsvoice.extension.livecard.nowplaying;

/**
 * The media session extras the music apps' "Live card: Now playing support" sets and the card reads: the song's real
 * title and artist, and its lyrics. Spotify's and YouTube Music's support patches are in ytmusic-spotify-for-byd-destroyer
 * (until 1.2.9 they were here); the keys keep their app.mapsvoice names, so both sides must not change them.
 */
final class SessionExtras {
    static final String KEY_STATE = "app.mapsvoice.nowplaying.LYRICS_STATE";
    static final String KEY_TITLE = "app.mapsvoice.nowplaying.TITLE";
    static final String KEY_ARTIST = "app.mapsvoice.nowplaying.ARTIST";
    /** Every line of the lyrics (String[]) and their start times (long[], -1 = not timed). */
    static final String KEY_LINES = "app.mapsvoice.nowplaying.LYRICS_LINES";
    static final String KEY_TIMES = "app.mapsvoice.nowplaying.LYRICS_TIMES";
    static final String KEY_LYRICS_ID = "app.mapsvoice.nowplaying.LYRICS_ID";
    /** The line being sung (int, -1 = none yet). */
    static final String KEY_INDEX = "app.mapsvoice.nowplaying.LYRICS_INDEX";
    /** KEY_STATE values with lyrics. */
    static final String UNSYNCED = "unsynced", SYNCED = "synced";

    private SessionExtras() {
    }
}
