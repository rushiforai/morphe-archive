package dev.materialtidal.extension.tidal.scrobble;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import dev.materialtidal.extension.tidal.jam.JamSessionManager;
import dev.materialtidal.extension.tidal.scrobble.ScrobbleModels.ScrobbleTrack;

/**
 * Dalvik bridge connecting TIDAL's playback broadcast dispatcher and player state to
 * {@link ScrobbleEngine}.
 *
 * <p>{@link #nativeGetCurrentPlaybackState()} is replaced at patch time with fingerprinted Dalvik
 * bytecode by {@code ScrobblePatch}.
 */
@SuppressWarnings("unused")
public final class ScrobbleTidalBridge {

    private static final String TAG = "MaterialTidalScrobble";
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static volatile boolean lifecycleRegistered;

    private ScrobbleTidalBridge() {
    }

    public static void onAppCreated(Application app) {
        if (app == null) {
            return;
        }
        try {
            ScrobblePrefs.init(app);
            ScrobbleEngine.getInstance().init(app);
            synchronized (ScrobbleTidalBridge.class) {
                if (!lifecycleRegistered) {
                    lifecycleRegistered = true;
                    app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                        @Override
                        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                        }

                        @Override
                        public void onActivityStarted(Activity activity) {
                        }

                        @Override
                        public void onActivityResumed(Activity activity) {
                            ScrobbleEngine.getInstance().flushQueueAsync(false);
                        }

                        @Override
                        public void onActivityPaused(Activity activity) {
                        }

                        @Override
                        public void onActivityStopped(Activity activity) {
                        }

                        @Override
                        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
                        }

                        @Override
                        public void onActivityDestroyed(Activity activity) {
                        }
                    });
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed initializing scrobbler", t);
        }
    }

    public static void onBroadcastAction(String action) {
        if (!ScrobbleConfig.isPatchInstalled() || !ScrobbleConfig.isScrobbleEnabled()) {
            return;
        }
        if (action == null) {
            return;
        }
        if (action.endsWith(".player.action.STATE_UPDATED") || action.endsWith(".action.CLEAR")) {
            MAIN_HANDLER.post(ScrobbleTidalBridge::pollCurrentPlaybackState);
        }
    }

    public static void pollCurrentPlaybackState() {
        if (!ScrobbleConfig.isPatchInstalled() || !ScrobbleConfig.isScrobbleEnabled()) {
            return;
        }
        if (JamSessionManager.isGuestMode()) {
            return;
        }
        try {
            Object[] snap = nativeGetCurrentPlaybackState();
            if (snap == null || snap.length < 9) {
                ScrobbleEngine.getInstance().onPlaybackStateUpdated(null, false, 0);
                return;
            }
            String trackId = asStr(snap[0]);
            String title = asStr(snap[1]);
            String artist = asStr(snap[2]);
            String album = asStr(snap[3]);
            String albumArtist = asStr(snap[4]);
            int durationSec = snap[5] instanceof Integer ? ((Integer) snap[5]).intValue() : 0;
            int trackNumber = snap[6] instanceof Integer ? ((Integer) snap[6]).intValue() : 0;
            boolean isPlaying = snap[7] instanceof Boolean && ((Boolean) snap[7]).booleanValue();
            int positionMs = snap[8] instanceof Integer ? ((Integer) snap[8]).intValue() : 0;

            ScrobbleTrack track = new ScrobbleTrack(
                    trackId,
                    title,
                    artist,
                    album,
                    albumArtist,
                    durationSec,
                    trackNumber,
                    System.currentTimeMillis() / 1000L
            );
            ScrobbleEngine.getInstance().onPlaybackStateUpdated(track, isPlaying, positionMs);
        } catch (Throwable t) {
            Log.w(TAG, "Error polling playback state for scrobbler", t);
        }
    }

    private static String asStr(Object o) {
        return o instanceof String ? (String) o : "";
    }

    /**
     * Replaced at patch time by {@code ScrobblePatch}.
     *
     * @return {@code [trackId, title, artist, album, albumArtist, durationSec(Integer), trackNumber(Integer), isPlaying(Boolean), positionMs(Integer)]}
     *         or {@code null} when no track is loaded.
     */
    public static Object[] nativeGetCurrentPlaybackState() {
        return null;
    }
}
