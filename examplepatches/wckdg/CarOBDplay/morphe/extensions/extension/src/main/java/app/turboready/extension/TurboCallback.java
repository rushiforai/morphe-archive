package app.turboready.extension;

import android.content.Intent;
import android.media.Rating;
import android.media.session.MediaSession;
import android.net.Uri;
import android.os.Bundle;
import android.os.ResultReceiver;

/**
 * Wraps the app's MediaSession.Callback: our own custom action (the picture/panel button) is
 * handled here, everything else goes to the app's callback unchanged.
 */
final class TurboCallback extends MediaSession.Callback {
    final MediaSession.Callback app;

    TurboCallback(MediaSession.Callback app) {
        this.app = app;
    }

    @Override
    public void onCustomAction(String action, Bundle extras) {
        if (TurboStatus.ACTION_TOGGLE.equals(action)) {
            TurboStatus.onToggle();
        } else {
            app.onCustomAction(action, extras);
        }
    }

    // ----------------------------------------------------------------- unchanged, to the app

    @Override public void onCommand(String command, Bundle args, ResultReceiver cb) { app.onCommand(command, args, cb); }
    @Override public boolean onMediaButtonEvent(Intent mediaButtonIntent) { return app.onMediaButtonEvent(mediaButtonIntent); }
    @Override public void onPrepare() { app.onPrepare(); }
    @Override public void onPrepareFromMediaId(String mediaId, Bundle extras) { app.onPrepareFromMediaId(mediaId, extras); }
    @Override public void onPrepareFromSearch(String query, Bundle extras) { app.onPrepareFromSearch(query, extras); }
    @Override public void onPrepareFromUri(Uri uri, Bundle extras) { app.onPrepareFromUri(uri, extras); }
    @Override public void onPlay() { app.onPlay(); }
    @Override public void onPlayFromSearch(String query, Bundle extras) { app.onPlayFromSearch(query, extras); }
    @Override public void onPlayFromMediaId(String mediaId, Bundle extras) { app.onPlayFromMediaId(mediaId, extras); }
    @Override public void onPlayFromUri(Uri uri, Bundle extras) { app.onPlayFromUri(uri, extras); }
    @Override public void onSkipToQueueItem(long id) { app.onSkipToQueueItem(id); }
    @Override public void onPause() { app.onPause(); }
    @Override public void onSkipToNext() { app.onSkipToNext(); }
    @Override public void onSkipToPrevious() { app.onSkipToPrevious(); }
    @Override public void onFastForward() { app.onFastForward(); }
    @Override public void onRewind() { app.onRewind(); }
    @Override public void onStop() { app.onStop(); }
    @Override public void onSeekTo(long pos) { app.onSeekTo(pos); }
    @Override public void onSetRating(Rating rating) { app.onSetRating(rating); }
    @Override public void onSetPlaybackSpeed(float speed) { app.onSetPlaybackSpeed(speed); }
}
