package app.streamiocast.extension;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

/**
 * Called from Stremio's external player contract (ActivityResultContract.createIntent).
 * The patch calls {@link #onCreateIntent(Context)} at the start of createIntent and passes every
 * intent the method returns through {@link #wrap(Intent)}.
 */
@SuppressWarnings("unused")
public final class CastHook {
    static final String TAG = "StremioCast";

    /** The stream uri is the intent data; these carry the rest. */
    static final String EXTRA_POSITION_MS = "app.streamiocast.POSITION_MS";
    static final String EXTRA_ORIGINAL_INTENT = "app.streamiocast.ORIGINAL_INTENT";
    /** Opened by {@link CastButton} over Stremio's own player, not instead of an external player. */
    static final String EXTRA_FROM_PLAYER = "app.streamiocast.FROM_PLAYER";
    /** Subtitle to show on the Chromecast: its link, label, language and delay in ms. */
    static final String EXTRA_SUBTITLE_URL = "app.streamiocast.SUBTITLE_URL";
    static final String EXTRA_SUBTITLE_LABEL = "app.streamiocast.SUBTITLE_LABEL";
    static final String EXTRA_SUBTITLE_LANGUAGE = "app.streamiocast.SUBTITLE_LANGUAGE";
    static final String EXTRA_SUBTITLE_DELAY_MS = "app.streamiocast.SUBTITLE_DELAY_MS";

    private static volatile Context appContext;

    private CastHook() {
    }

    public static void onCreateIntent(Context context) {
        if (context != null && appContext == null) {
            appContext = context.getApplicationContext();
        }
    }

    /**
     * @return An intent for {@link CastActivity} if {@code original} is Stremio's external player
     * intent, otherwise {@code original} unchanged.
     */
    public static Intent wrap(Intent original) {
        try {
            Context context = appContext;
            if (context == null || !isExternalPlayerIntent(original)) {
                return original;
            }

            Uri uri = original.getData();
            long positionMs = original.getIntExtra("position", original.getIntExtra("startfrom", 0));
            Log.i(TAG, "External player intent for " + uri + " at " + positionMs + " ms, sending to CastActivity");

            Intent cast = new Intent(Intent.ACTION_VIEW);
            cast.setClassName(context.getPackageName(), CastActivity.class.getName());
            cast.setData(uri);
            cast.putExtra(EXTRA_POSITION_MS, positionMs);
            cast.putExtra(EXTRA_ORIGINAL_INTENT, original);
            return cast;
        } catch (Throwable t) {
            Log.e(TAG, "wrap failed, using the original intent", t);
            return original;
        }
    }

    static boolean isOwnActivity(android.app.Activity activity) {
        return activity instanceof CastActivity;
    }

    /**
     * Stremio builds it as ACTION_VIEW with type video/* and the return_result extra. Other intents of
     * the same contract (such as YouTube links) have no video type and are left alone.
     */
    static boolean isExternalPlayerIntent(Intent intent) {
        return intent != null
                && Intent.ACTION_VIEW.equals(intent.getAction())
                && "video/*".equals(intent.getType())
                && intent.getData() != null
                && intent.hasExtra("return_result")
                && intent.getComponent() == null;
    }
}
