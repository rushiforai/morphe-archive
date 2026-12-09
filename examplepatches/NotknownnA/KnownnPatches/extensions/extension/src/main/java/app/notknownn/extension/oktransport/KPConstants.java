package app.notknownn.extension.oktransport;

/**
 * Constants shared by the OK Transporte Madrid backup extension.
 *
 * <p>Framework-only: the extension is merged into the target app as a precompiled DEX, so it must
 * not reference app classes or add third-party dependencies.</p>
 */
final class KPConstants {

    /** Logcat tag required by the patch contract. */
    static final String TAG = "KnownnPatches";

    /** Name of the {@code @JavascriptInterface} object exposed to the page. */
    static final String BRIDGE_NAME = "knownnpatches";

    /** Web app host. The bridge only accepts calls while the WebView is on this origin. */
    static final String HOST = "oktransportemadrid.com";

    /** MIME type used for both SAF intents. */
    static final String MIME_JSON = "application/json";

    /** Suggested file name for ACTION_CREATE_DOCUMENT. */
    static final String DEFAULT_FILE_NAME = "oktransport-backup.json";

    /** Request codes. Chosen away from the app's ActivityResultRegistry codes. */
    static final int REQ_EXPORT = 0x4B50;
    static final int REQ_IMPORT = 0x4B51;

    /** Upper bound on the JSON handed to/from JS (characters). */
    static final int MAX_JSON_CHARS = 5_000_000;

    /** Upper bound on the UTF-8 payload read from disk (bytes). */
    static final int MAX_JSON_BYTES = 5_000_000;

    private KPConstants() {}
}
