package app.voidhack.extension.applemusic.discord;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;

import app.voidhack.extension.applemusic.library.DiscordSettings;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public final class DiscordPresence {
    static final String TAG = "AppleMusicDiscord";
    private static final String APPLE_METADATA = "com.apple.android.music.playback.metadata.";
    private static DiscordPresence instance;

    private final Handler worker;
    private final Context context;
    private final DiscordIpc ipc;
    private final SharedPreferences preferences;
    private final String defaultId;
    private final DiscordArtwork artwork = new DiscordArtwork();
    private final List<Observer> sessions = new ArrayList<>();
    private final Runnable update = this::refresh;

    private DiscordPresence(Context context) {
        this.context = context;
        HandlerThread thread = new HandlerThread(TAG);
        thread.start();
        worker = new Handler(thread.getLooper());
        ipc = new DiscordIpc(context, worker);
        preferences = DiscordSettings.preferences(context);
        defaultId = DiscordSettings.defaultId(context);
    }

    public static synchronized void observe(Context context, MediaSession session) {
        if (instance == null) instance = new DiscordPresence(context.getApplicationContext());
        DiscordPresence owner = instance;
        MediaController controller = session.getController();
        owner.worker.post(() -> owner.attach(controller));
    }

    public static synchronized void refreshSharing(Context context) {
        if (instance == null) instance = new DiscordPresence(context.getApplicationContext());
        instance.worker.post(instance::refresh);
    }

    private void attach(MediaController controller) {
        Observer observer = new Observer(controller);
        sessions.add(observer);
        controller.registerCallback(observer, worker);
        scheduleUpdate();
    }

    private void scheduleUpdate() {
        // Media3 commonly publishes metadata and playback changes in successive callbacks.
        worker.removeCallbacks(update);
        worker.post(update);
    }

    private void refresh() {
        String id = DiscordSettings.applicationId(preferences, defaultId);
        if (!DiscordSettings.sharing(preferences)) {
            publish(id, null);
            return;
        }
        String paused = null;
        for (int i = sessions.size() - 1; i >= 0; i--) {
            MediaController controller = sessions.get(i).controller;
            PlaybackState playback = controller.getPlaybackState();
            if (playback == null) continue;
            int state = playback.getState();
            if (state == PlaybackState.STATE_PLAYING) {
                String playing = activity(controller.getMetadata(), playback);
                if (playing != null) {
                    publish(id, playing);
                    return;
                }
            } else if (state == PlaybackState.STATE_PAUSED && paused == null && !DiscordSettings.hidePaused(preferences)) {
                paused = activity(controller.getMetadata(), playback);
            }
        }
        publish(id, paused);
    }

    private void publish(String id, String activity) {
        boolean oauth = DiscordSettings.usesOAuth(preferences);
        ipc.setActivity(Long.parseUnsignedLong(id), oauth ? null : activity);
        DiscordOAuth.get(context).setActivity(id, oauth ? activity : null);
    }

    private String activity(MediaMetadata metadata, PlaybackState playback) {
        if (metadata == null) return null;
        try {
            return DiscordActivity.track(
                    first(metadata, MediaMetadata.METADATA_KEY_TITLE, MediaMetadata.METADATA_KEY_DISPLAY_TITLE),
                    first(metadata, MediaMetadata.METADATA_KEY_ARTIST, MediaMetadata.METADATA_KEY_ALBUM_ARTIST,
                            MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE),
                    metadata.getString(MediaMetadata.METADATA_KEY_ALBUM),
                    artwork.from(metadata, context.getPackageName()),
                    metadata.getString(APPLE_METADATA + "METADATA_KEY_MEDIA_ID"),
                    metadata.getLong(APPLE_METADATA + "PERSISTENT_ID"),
                    playback.getState() == PlaybackState.STATE_PLAYING, playback.getPosition(),
                    metadata.getLong(MediaMetadata.METADATA_KEY_DURATION), playback.getPlaybackSpeed(),
                    playback.getLastPositionUpdateTime(), SystemClock.elapsedRealtime(), System.currentTimeMillis(),
                    preferences, DiscordSettings.listenButton(context, preferences),
                    DiscordSettings.projectButton(preferences));
        } catch (JSONException error) {
            Log.w(TAG, "Could not encode playback metadata", error);
            return null;
        }
    }

    private static String first(MediaMetadata metadata, String... keys) {
        for (String key : keys) {
            String value = metadata.getString(key);
            if (value != null && !value.isEmpty()) return value;
        }
        return null;
    }

    private final class Observer extends MediaController.Callback {
        final MediaController controller;

        Observer(MediaController controller) { this.controller = controller; }

        @Override public void onMetadataChanged(MediaMetadata metadata) { scheduleUpdate(); }
        @Override public void onPlaybackStateChanged(PlaybackState state) { scheduleUpdate(); }

        @Override public void onSessionDestroyed() {
            sessions.remove(this);
            controller.unregisterCallback(this);
            scheduleUpdate();
        }
    }
}
