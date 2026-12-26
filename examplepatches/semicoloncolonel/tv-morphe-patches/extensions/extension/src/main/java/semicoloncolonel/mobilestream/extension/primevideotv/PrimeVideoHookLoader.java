package semicoloncolonel.mobilestream.extension.primevideotv;

import android.util.Log;

/**
 * Prime Video Android TV: loads libpvhook.so, the native hook that Skip ads and
 * Auto-skip share.
 *
 * The library installs a PLT/GOT import hook on libignite's memcpy/memmove
 * slots. For Skip ads it empties the regolith getVideoAds ad-decision response
 * (TV-show SGAI mid-rolls) and blanks the movie intraTitlePlaylist Remote ad
 * items inside the hooked copy. For Auto-skip it keeps the player's newest
 * timeline message, which AutoSkipper reads. Each patch calls its own method at
 * the start of the Application's onCreate, so each works without the other, and
 * a worker thread installs the hooks before the first playback session.
 *
 * Fail loud but never crash: a missing library is logged and the app still
 * runs.
 *
 * The native hook is a port of ajstrick81's Prime Video Android TV strip
 * (GPL-3.0, github.com/ajstrick81/morphe-androidtv-patches), built for arm64-v8a
 * and armeabi-v7a. Its source is in extensions-native/pvhook.
 */
@SuppressWarnings("unused")
public final class PrimeVideoHookLoader {
    private static final String TAG = "PrimeVideoHook";
    // The feature numbers in hooks.cpp.
    private static final int FEATURE_STRIP_ADS = 1;
    private static final int FEATURE_AUTO_SKIP = 2;
    private static volatile boolean loaded = false;

    private PrimeVideoHookLoader() {
    }

    /** Called at the start of the Application's onCreate by Skip ads. */
    public static void loadSkipAds() {
        load(FEATURE_STRIP_ADS);
    }

    /** Called at the start of the Application's onCreate by Auto-skip. */
    public static void loadAutoSkip() {
        load(FEATURE_AUTO_SKIP);
    }

    /** The player's newest timeline message, once, or null when none is waiting. */
    static byte[] nextTimeline() {
        return loaded ? takeTimeline() : null;
    }

    private static synchronized void load(int feature) {
        try {
            if (!loaded) {
                System.loadLibrary("pvhook");
                loaded = true;
                Log.i(TAG, "loaded libpvhook.so");
            }
            enable(feature);
        } catch (UnsatisfiedLinkError e) {
            Log.e(TAG, "could not load libpvhook.so", e);
        } catch (Throwable t) {
            Log.e(TAG, "unexpected failure loading libpvhook.so", t);
        }
    }

    private static native void enable(int feature);

    private static native byte[] takeTimeline();
}
