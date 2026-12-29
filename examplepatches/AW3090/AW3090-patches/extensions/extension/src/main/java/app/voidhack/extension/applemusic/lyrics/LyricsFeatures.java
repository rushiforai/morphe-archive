package app.voidhack.extension.applemusic.lyrics;

/**
 * Feature gates flipped to {@code true} by the corresponding Morphe bytecode patches.
 */
public final class LyricsFeatures {
    private LyricsFeatures() {}

    public static boolean lrclib() {
        return false;
    }

    public static boolean localLyrics() {
        return false;
    }

    public static boolean externalLyrics() {
        return lrclib() || localLyrics();
    }

    public static boolean pronunciation() {
        return false;
    }

    public static boolean editor() {
        return false;
    }

    public static boolean blur() {
        return false;
    }

    public static boolean keepControlsVisible() {
        return false;
    }

    public static boolean frameRateLimit() {
        return false;
    }

    public static boolean landscapeLyricSize() {
        return false;
    }
}
