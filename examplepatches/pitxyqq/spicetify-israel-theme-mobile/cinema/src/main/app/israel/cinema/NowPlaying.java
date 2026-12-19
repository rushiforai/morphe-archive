package app.israel.cinema;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.browse.MediaBrowser;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.service.media.MediaBrowserService;
import android.util.Log;

/** Follows Spotify's own media session, through the media browser service it offers cars and watches. */
final class NowPlaying {
    private static final String SERVICE =
            "com.spotify.mediabrowserservice.mediabrowserservice.SpotifyMediaBrowserService";

    private final Context context;
    private final Runnable changed;
    private MediaBrowser browser;
    private MediaController controller;

    private final MediaController.Callback callback = new MediaController.Callback() {
        @Override public void onMetadataChanged(MediaMetadata metadata) { changed.run(); }
        @Override public void onPlaybackStateChanged(PlaybackState state) { changed.run(); }
        @Override public void onSessionDestroyed() { drop(); changed.run(); }
    };

    NowPlaying(Context context, Runnable changed) {
        this.context = context.getApplicationContext();
        this.changed = changed;
    }

    void start() {
        if (browser != null) return;
        ComponentName service = new ComponentName(context.getPackageName(), SERVICE);
        Intent intent = new Intent(MediaBrowserService.SERVICE_INTERFACE).setComponent(service);
        if (context.getPackageManager().resolveService(intent, 0) == null) return;
        try {
            browser = new MediaBrowser(context, service, new MediaBrowser.ConnectionCallback() {
                @Override public void onConnected() {
                    if (browser == null) return;
                    drop();
                    controller = new MediaController(context, browser.getSessionToken());
                    controller.registerCallback(callback, new Handler(Looper.getMainLooper()));
                    changed.run();
                }

                @Override public void onConnectionSuspended() { drop(); }

                @Override public void onConnectionFailed() {
                    Log.w("IsraelCinema", "Spotify's media browser refused the connection");
                }
            }, null);
            browser.connect();
        } catch (RuntimeException e) {
            Log.w("IsraelCinema", "Can't follow the playing song", e);
            browser = null;
        }
    }

    void stop() {
        drop();
        if (browser != null) browser.disconnect();
        browser = null;
    }

    private void drop() {
        if (controller != null) controller.unregisterCallback(callback);
        controller = null;
    }

    private PlaybackState state() {
        return controller == null ? null : controller.getPlaybackState();
    }

    private MediaMetadata metadata() {
        return controller == null ? null : controller.getMetadata();
    }

    boolean playing() {
        PlaybackState state = state();
        return state != null && state.getState() == PlaybackState.STATE_PLAYING;
    }

    /** Where the song is now, in milliseconds. */
    long position() {
        PlaybackState state = state();
        if (state == null) return 0;
        long position = state.getPosition();
        if (state.getState() == PlaybackState.STATE_PLAYING) {
            position += (long) ((SystemClock.elapsedRealtime() - state.getLastPositionUpdateTime()) * state.getPlaybackSpeed());
        }
        return Math.max(0, position);
    }

    long duration() {
        MediaMetadata metadata = metadata();
        return metadata == null ? 0 : Math.max(0, metadata.getLong(MediaMetadata.METADATA_KEY_DURATION));
    }

    String title() {
        return text(MediaMetadata.METADATA_KEY_TITLE);
    }

    String artist() {
        return text(MediaMetadata.METADATA_KEY_ARTIST);
    }

    private String text(String key) {
        MediaMetadata metadata = metadata();
        CharSequence value = metadata == null ? null : metadata.getText(key);
        return value == null ? "" : value.toString();
    }

    Bitmap artwork() {
        MediaMetadata metadata = metadata();
        if (metadata == null) return null;
        Bitmap art = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (art == null) art = metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);
        return art != null ? art : metadata.getDescription().getIconBitmap();
    }

    void toggle() {
        if (controller == null) return;
        if (playing()) controller.getTransportControls().pause();
        else controller.getTransportControls().play();
    }

    void next() {
        if (controller != null) controller.getTransportControls().skipToNext();
    }

    void previous() {
        if (controller != null) controller.getTransportControls().skipToPrevious();
    }

    void seek(long position) {
        if (controller != null) controller.getTransportControls().seekTo(position);
    }
}
