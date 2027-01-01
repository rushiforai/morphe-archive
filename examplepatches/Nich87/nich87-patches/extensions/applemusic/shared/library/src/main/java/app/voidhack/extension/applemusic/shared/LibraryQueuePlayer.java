package app.voidhack.extension.applemusic.shared;

import android.app.Activity;
import android.content.ComponentName;
import android.media.MediaMetadata;
import android.media.browse.MediaBrowser;
import android.media.session.MediaController;
import android.media.session.PlaybackState;

import java.util.List;

public final class LibraryQueuePlayer extends MediaBrowser.ConnectionCallback {
    private static final int INSERTION_TYPE_REPLACE = 1;
    private static final int INSERTION_TYPE_KEEP_AND_REPLACE = 6;
    private static final String BUILDER =
            "com.apple.android.music.playback.queue.StorePlaybackQueueItemProvider$Builder";

    private static final String SERVICE = "com.apple.android.music.player.MediaPlaybackService";
    private static final String CATALOG_ID = "com.apple.android.music.playback.metadata.METADATA_KEY_MEDIA_ID";
    private final Activity activity;
    private final MediaBrowser browser;
    private final Runnable changed;
    private MediaController controller;
    private MediaMetadata metadata;
    private PlaybackState playback;
    private boolean closed;

    private final MediaController.Callback callback = new MediaController.Callback() {
        @Override public void onMetadataChanged(MediaMetadata value) {
            metadata = value;
            if (!closed) changed.run();
        }

        @Override public void onPlaybackStateChanged(PlaybackState value) {
            playback = value;
            if (!closed) changed.run();
        }

        @Override public void onSessionDestroyed() { detach(); }
    };

    public LibraryQueuePlayer(Activity activity, Runnable changed) {
        this.activity = activity;
        this.changed = changed;
        browser = new MediaBrowser(activity, new ComponentName(activity, SERVICE), this, null);
    }

    public void connect() {
        try {
            browser.connect();
        } catch (IllegalStateException | SecurityException ignored) {
            // Starting a store queue does not require a browser connection.
        }
    }

    @Override public void onConnected() {
        if (closed) return;
        controller = new MediaController(activity, browser.getSessionToken());
        controller.registerCallback(callback);
        metadata = controller.getMetadata();
        playback = controller.getPlaybackState();
        changed.run();
    }

    @Override public void onConnectionSuspended() { detach(); }
    @Override public void onConnectionFailed() { detach(); }

    private void detach() {
        if (controller != null) controller.unregisterCallback(callback);
        controller = null;
        metadata = null;
        playback = null;
        if (!closed) changed.run();
    }

    public void close() {
        closed = true;
        detach();
        browser.disconnect();
    }

    public String currentId() { return metadata == null ? null : metadata.getString(CATALOG_ID); }
    public String title() { return field(MediaMetadata.METADATA_KEY_TITLE, MediaMetadata.METADATA_KEY_DISPLAY_TITLE); }
    public String artist() { return field(MediaMetadata.METADATA_KEY_ARTIST, MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE); }

    private String field(String name, String fallback) {
        if (metadata == null) return null;
        String value = metadata.getString(name);
        return value == null || value.isEmpty() ? metadata.getString(fallback) : value;
    }

    public boolean playing() {
        return playback != null && (playback.getState() == PlaybackState.STATE_PLAYING
                || playback.getState() == PlaybackState.STATE_BUFFERING);
    }

    public void toggle() {
        if (controller == null) return;
        if (playing()) controller.getTransportControls().pause();
        else controller.getTransportControls().play();
    }

    public void skip(boolean forward) {
        if (controller == null) return;
        if (forward) controller.getTransportControls().skipToNext();
        else controller.getTransportControls().skipToPrevious();
    }

    public boolean play(List<String> catalogIds) {
        if (closed || activity.isFinishing() || activity.isDestroyed() || catalogIds.isEmpty()) return false;
        if (catalogIds.get(0).equals(currentId())) {
            toggle();
            return true;
        }

        // Apple filters unavailable tracks before applying the start index.
        String[] ids = catalogIds.toArray(new String[0]);
        for (String id : ids) {
            if (id == null || !id.matches("[1-9][0-9]{0,18}")) return false;
        }
        try {
            Object builder = MusicReflection.create(BUILDER, (Object) ids);
            MusicReflection.call(builder, "startItemIndex", 0);
            // Recommendations and history insert songs ahead of the current queue.
            start(activity, MusicReflection.call(builder, "build"), INSERTION_TYPE_KEEP_AND_REPLACE);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    public static boolean playLibrary(Activity activity, Object provider) {
        if (activity.isFinishing() || activity.isDestroyed() || provider == null) return false;
        try {
            // Use the normal playlist action, including Apple's prompt for manually queued songs.
            start(activity, provider, INSERTION_TYPE_REPLACE);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    private static void start(Activity activity, Object provider, int insertion) throws ReflectiveOperationException {
        String player = MusicReflection.binding("com.apple.android.music.player.I0",
                "com.apple.android.music.player.L0", "xtf", "quf");
        MusicReflection.invoke(player, MusicReflection.binding("D", "B"),
                insertion, -1, activity, provider, false);
    }
}
