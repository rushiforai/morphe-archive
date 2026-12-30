package app.southstar21.extension.youtubemusic.player;

import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Square album art: the framed cover in the full player, instead of the one across the whole top of
 * the screen YouTube Music gives some accounts. That look is one server flag, which the player's
 * parts read all over, some only as they're created. All of them read it through one method, and the
 * patch passes the id of each flag asked for there through {@link #flag}. With the setting on, the
 * look's id becomes one the server never sends, so the flag reads as its default: off.
 */
@SuppressWarnings("unused")
public final class SquareArt {
    /** The full-screen cover's flag, off by default. */
    static final long FULL_SCREEN_ART = 45762151L;
    /** No flag has this id. */
    static final long NO_FLAG = 0L;

    private static final int UNKNOWN = 0, OFF = 1, ON = 2;
    /** The setting as this start of the app found it: half the player in each look would break it. */
    private static volatile int state = UNKNOWN;

    private SquareArt() {
    }

    /** The patch makes this return true once it has found the method the flags are read through. */
    public static boolean isHooked() {
        return false;
    }

    /** Called for every flag YouTube Music reads, on any thread. Returns the id to read. */
    public static long flag(long id) {
        return id == FULL_SCREEN_ART ? swap(id, on()) : id;
    }

    static long swap(long id, boolean square) {
        return square && id == FULL_SCREEN_ART ? NO_FLAG : id;
    }

    private static boolean on() {
        int now = state;
        if (now == UNKNOWN) {
            // Too early for the settings: YouTube Music's own look, and asked again next time.
            if (Settings.context() == null) return false;
            now = Settings.squareArt() ? ON : OFF;
            state = now;
        }
        return now == ON;
    }
}
