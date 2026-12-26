package app.noam.extension.bump;

/**
 * Friends' songs without a music account. Bump asks its server for them either way, and draws them covered until
 * Spotify is connected. Only that cover goes: nothing is sent, and a friend who doesn't share has no song to show.
 */
public final class Music {
    static final String KEY = "friends_music";

    private Music() {
    }

    /** Whether Bump should draw friends' songs uncovered, whatever is connected. */
    public static boolean show() {
        return Utils.getBoolean(KEY, false);
    }
}
