package app.streamiocast.extension;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.android.gms.cast.framework.CastContext;

/**
 * Which receiver app to cast to: the patch option ({@link CastConfig#receiverId()}), or Google's
 * Default Media Receiver once Stremio's receiver has failed on this phone. Stremio's receiver is a
 * legacy v2 receiver that newer Chromecast firmware may no longer run.
 */
public final class ReceiverChoice {
    private static final String PREFS = "app.streamiocast.cast";
    private static final String KEY_FALLBACK = "use_default_receiver";

    /** Fallback for the current cast only, after a stream failed to play. */
    private static volatile boolean temporaryFallback;

    /** The receiver id CastContext was last given (by the options or by {@link #apply}). */
    private static volatile String applied;

    private ReceiverChoice() {
    }

    /** Called when a new cast starts: a fallback after a playback error does not carry over. */
    public static void newCast() {
        temporaryFallback = false;
    }

    /** Whether the default receiver is in use because Stremio's did not start on this phone before. */
    public static boolean isRemembered(Context context) {
        return CastConfig.STREMIO_RECEIVER.equals(CastConfig.receiverId())
                && prefs(context).getBoolean(KEY_FALLBACK, false);
    }

    public static void forget(Context context) {
        prefs(context).edit().remove(KEY_FALLBACK).apply();
    }

    /** Records the id given to CastContext; {@link CastOptionsProvider} calls it too. */
    static void applied(String receiverId) {
        applied = receiverId;
    }

    /**
     * Gives CastContext the current receiver id if it has another one. Changing it ends the current
     * session: call it without one, or to end it on purpose (the switch to Google's receiver).
     */
    public static void apply(Context context, CastContext castContext) {
        String id = current(context);
        if (!id.equals(applied)) {
            castContext.setReceiverApplicationId(id);
            applied = id;
        }
    }

    public static String current(Context context) {
        String configured = CastConfig.receiverId();
        if (CastConfig.STREMIO_RECEIVER.equals(configured)
                && (temporaryFallback || prefs(context).getBoolean(KEY_FALLBACK, false))) {
            return CastConfig.DEFAULT_MEDIA_RECEIVER;
        }
        return configured;
    }

    /** Whether a failure with the current receiver can be retried with the default one. */
    public static boolean canFallBack(Context context) {
        return CastConfig.STREMIO_RECEIVER.equals(current(context));
    }

    /**
     * @param remember Whether to keep using the default receiver. Only when the device reports that it
     *                 cannot find Stremio's receiver: a stream that fails to play, or a session that
     *                 fails to start, may fail on any receiver.
     */
    public static void useFallback(Context context, boolean remember) {
        temporaryFallback = true;
        if (remember) prefs(context).edit().putBoolean(KEY_FALLBACK, true).apply();
    }

    /** The patch's settings (receiver choice, subtitle size). */
    static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
