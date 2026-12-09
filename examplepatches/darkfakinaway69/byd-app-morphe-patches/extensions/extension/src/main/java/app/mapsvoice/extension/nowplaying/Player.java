package app.mapsvoice.extension.nowplaying;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.MediaMetadata;
import android.media.browse.MediaBrowser;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Maps' side of the "Now playing card": connects to the music app's player (its MediaBrowserService, like Android
 * Auto does) and keeps its media controller. Everything runs on the main thread.
 * <p>
 * YouTube Music only accepts apps on its allowlist; the same patch, applied to YouTube Music, adds Maps to it.
 */
final class Player {
    interface Listener {
        /**
         * The song, its state, the session's extras (lyrics from YouTube Music) or the connection changed. Each is
         * null when nothing is known.
         */
        void onPlayerChanged(MediaMetadata metadata, PlaybackState state, Bundle extras);
    }

    private static final String BROWSER_SERVICE = "android.media.browse.MediaBrowserService";
    private static final String STOCK_YOUTUBE_MUSIC = "com.google.android.apps.youtube.music";
    /** Wait before connecting again after a refusal or a lost player. */
    private static final long RETRY_MS = 15_000;

    private final Context context;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final List<Listener> listeners = new ArrayList<>();
    private MediaBrowser browser;
    private MediaController controller;
    private MediaMetadata metadata;
    private PlaybackState state;
    private Bundle extras;
    private boolean wanted;
    /** The music app connected to (for its icon on the card). */
    private String connectedPackage;
    private final Runnable retry = this::connect;

    private final MediaController.Callback callback = new MediaController.Callback() {
        @Override
        public void onMetadataChanged(MediaMetadata m) {
            metadata = m;
            notifyListeners();
        }

        @Override
        public void onPlaybackStateChanged(PlaybackState s) {
            state = s;
            notifyListeners();
        }

        @Override
        public void onExtrasChanged(Bundle e) {
            extras = e;
            notifyListeners();
        }

        @Override
        public void onSessionDestroyed() {
            Log.i(NowPlaying.TAG, "the music app's player closed");
            drop();
            later();
        }
    };

    Player(Context context) {
        this.context = context.getApplicationContext();
    }

    void addListener(Listener l) {
        if (!listeners.contains(l)) listeners.add(l);
        l.onPlayerChanged(metadata, state, extras);
    }

    void removeListener(Listener l) {
        listeners.remove(l);
    }

    /** Maps is on screen: keep a connection. */
    void start() {
        if (wanted) return;
        wanted = true;
        connect();
    }

    /** Maps is in the background: let the music app go. */
    void stop() {
        wanted = false;
        main.removeCallbacks(retry);
        drop();
    }

    private void connect() {
        main.removeCallbacks(retry);
        if (!wanted || browser != null) return;
        ComponentName service = findService();
        if (service == null) {
            Log.i(NowPlaying.TAG, "no music app found" + (TextUtils.isEmpty(NowPlaying.musicApp())
                    ? "" : " (" + NowPlaying.musicApp() + ")"));
            later();
            return;
        }
        try {
            final MediaBrowser[] b = new MediaBrowser[1];
            b[0] = new MediaBrowser(context, service, new MediaBrowser.ConnectionCallback() {
                @Override
                public void onConnected() {
                    if (browser != b[0]) return;
                    try {
                        controller = new MediaController(context, b[0].getSessionToken());
                        controller.registerCallback(callback, main);
                        metadata = controller.getMetadata();
                        state = controller.getPlaybackState();
                        extras = controller.getExtras();
                        connectedPackage = service.getPackageName();
                        Log.i(NowPlaying.TAG, "connected to " + connectedPackage);
                        notifyListeners();
                    } catch (Throwable t) {
                        Log.w(NowPlaying.TAG, "no media controller", t);
                        drop();
                        later();
                    }
                }

                @Override
                public void onConnectionFailed() {
                    if (browser != b[0]) return;
                    Log.w(NowPlaying.TAG, service.getPackageName() + " refused the connection (is YouTube Music "
                            + "patched with \"Now playing card\" too?)");
                    browser = null;
                    drop();
                    later();
                }

                @Override
                public void onConnectionSuspended() {
                    if (browser != b[0]) return;
                    browser = null;
                    drop();
                    later();
                }
            }, null);
            browser = b[0];
            browser.connect();
        } catch (Throwable t) {
            Log.w(NowPlaying.TAG, "could not connect to " + service, t);
            browser = null;
            later();
        }
    }

    private void later() {
        main.removeCallbacks(retry);
        if (wanted) main.postDelayed(retry, RETRY_MS);
    }

    private void drop() {
        if (controller != null) {
            try {
                controller.unregisterCallback(callback);
            } catch (Throwable ignored) {
            }
            controller = null;
        }
        if (browser != null) {
            try {
                browser.disconnect();
            } catch (Throwable ignored) {
            }
            browser = null;
        }
        if (metadata != null || state != null || extras != null) {
            metadata = null;
            state = null;
            extras = null;
            notifyListeners();
        }
    }

    private void notifyListeners() {
        for (Listener l : new ArrayList<>(listeners)) {
            try {
                l.onPlayerChanged(metadata, state, extras);
            } catch (Throwable t) {
                Log.w(NowPlaying.TAG, "card update failed", t);
            }
        }
    }

    /** The music app's player: the patch option's app, else YouTube Music (a renamed, patched one first). */
    private ComponentName findService() {
        try {
            PackageManager pm = context.getPackageManager();
            List<ResolveInfo> all = pm.queryIntentServices(new Intent(BROWSER_SERVICE), 0);
            String wantedApp = NowPlaying.musicApp();
            ComponentName stock = null;
            for (ResolveInfo info : all) {
                if (info.serviceInfo == null) continue;
                String pkg = info.serviceInfo.packageName;
                ComponentName c = new ComponentName(pkg, info.serviceInfo.name);
                if (!TextUtils.isEmpty(wantedApp)) {
                    if (wantedApp.equals(pkg)) return c;
                } else if (pkg.contains("youtube.music")) {
                    if (!STOCK_YOUTUBE_MUSIC.equals(pkg)) return c;
                    stock = c;
                }
            }
            return stock;
        } catch (Throwable t) {
            Log.w(NowPlaying.TAG, "could not look for the music app", t);
            return null;
        }
    }

    String connectedPackage() {
        return connectedPackage;
    }

    // Controls.

    void playPause() {
        MediaController c = controller;
        if (c == null) return;
        if (isPlaying(state)) c.getTransportControls().pause();
        else c.getTransportControls().play();
    }

    void previous() {
        if (controller != null) controller.getTransportControls().skipToPrevious();
    }

    void next() {
        if (controller != null) controller.getTransportControls().skipToNext();
    }

    void seekTo(long ms) {
        if (controller != null) controller.getTransportControls().seekTo(Math.max(0, ms));
    }

    static boolean isPlaying(PlaybackState s) {
        return s != null && (s.getState() == PlaybackState.STATE_PLAYING
                || s.getState() == PlaybackState.STATE_BUFFERING
                || s.getState() == PlaybackState.STATE_CONNECTING);
    }

    /** Where the song is now, from the last reported position and the time since. */
    static long position(PlaybackState s) {
        if (s == null) return 0;
        long pos = s.getPosition();
        if (s.getState() == PlaybackState.STATE_PLAYING && s.getLastPositionUpdateTime() > 0) {
            long since = SystemClock.elapsedRealtime() - s.getLastPositionUpdateTime();
            pos += (long) (since * s.getPlaybackSpeed());
        }
        return Math.max(0, pos);
    }

    /** Whether the player takes this action (players that report none take them all). */
    static boolean can(PlaybackState s, long action) {
        return s == null || s.getActions() == 0 || (s.getActions() & action) != 0;
    }
}
