package app.streamiocast.extension;

/**
 * Values that patches replace at patch time.
 */
@SuppressWarnings("unused")
public final class CastConfig {
    /** Stremio's own receiver, used by Stremio 1.x. */
    public static final String STREMIO_RECEIVER = "C0CAF481";

    /** Google's Default Media Receiver. */
    public static final String DEFAULT_MEDIA_RECEIVER = "CC1AD845";

    private CastConfig() {
    }

    /**
     * The Cast receiver application id. The "Cast to Chromecast" patch replaces the return value
     * with its "Receiver app ID" option.
     */
    public static String receiverId() {
        return STREMIO_RECEIVER;
    }

    /** The app's mpv binding class, such as is.xyz.mpv.MPVLib. The patch replaces it if it finds one. */
    public static String mpvLibClass() {
        return "";
    }

    /**
     * The obfuscated names of Stremio's player interface and track class (see {@link StremioPlayer}),
     * or "" if the patch did not find them. The patch replaces it.
     */
    public static String stremioPlayer() {
        return "";
    }

    /**
     * Stremio's icon-button function in its player control bar, as {@code class->method} (for
     * example {@code jn->c}). The patch replaces it.
     */
    public static String barButton() {
        return "";
    }
}
