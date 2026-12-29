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
import android.text.format.DateUtils;
import android.util.Log;

import app.voidhack.extension.applemusic.library.DiscordSettings;
import app.voidhack.extension.applemusic.library.DiscordStorefront;
import app.voidhack.extension.applemusic.recommendations.DiscordLookup;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class DiscordPresence {
    static final String TAG = "AppleMusicDiscord";
    private static final String APPLE_METADATA = "com.apple.android.music.playback.metadata.";
    private static DiscordPresence instance;

    private final Handler worker;
    private final Context context;
    private final DiscordIpc ipc;
    private final SharedPreferences preferences;
    private final String defaultId;
    private final DiscordArtworkCache artwork;
    private final List<Observer> sessions = new ArrayList<>();
    private final Runnable update = this::refresh;

    private DiscordPresence(Context context) {
        this.context = context;
        HandlerThread thread = new HandlerThread(TAG);
        thread.start();
        worker = new Handler(thread.getLooper());
        ipc = new DiscordIpc(context, worker);
        ThreadPoolExecutor io = new ThreadPoolExecutor(0, 1, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1),
                r -> new Thread(r, "Discord artwork"), new ThreadPoolExecutor.DiscardOldestPolicy());
        artwork = new DiscordArtworkCache(io, worker::post, new DiscordArtworkCache.Storage() {
            private SharedPreferences cache() {
                return context.getSharedPreferences("voidhack_discord_artwork_v1", Context.MODE_PRIVATE);
            }

            @Override public String read() { return cache().getString("entries", "[]"); }
            @Override public void write(String data) { cache().edit().putString("entries", data).apply(); }
        }, DiscordLookup::get, System::currentTimeMillis, this::scheduleUpdate);
        preferences = DiscordSettings.preferences(context);
        defaultId = DiscordSettings.defaultId(context);
        if (DiscordSettings.sharing(preferences)) artwork.preload();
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
        MediaMetadata selected = null;
        PlaybackState playback = null;
        if (DiscordSettings.sharing(preferences)) {
            boolean allowPaused = !DiscordSettings.hidePaused(preferences);
            for (int i = sessions.size() - 1; i >= 0; i--) {
                MediaController controller = sessions.get(i).controller;
                PlaybackState candidate = controller.getPlaybackState();
                if (candidate == null) continue;
                boolean playing = candidate.getState() == PlaybackState.STATE_PLAYING;
                if (!playing && (!allowPaused || selected != null
                        || candidate.getState() != PlaybackState.STATE_PAUSED)) continue;
                MediaMetadata metadata = controller.getMetadata();
                if (metadata == null || DiscordActivity.text(title(metadata)) == null) continue;
                selected = metadata;
                playback = candidate;
                if (playing) break;
            }
        }
        if (selected == null) {
            artwork.select(null, null, false);
            publish(id, null);
            return;
        }
        publish(id, activity(selected, playback));
    }

    private static String title(MediaMetadata metadata) {
        return first(metadata, MediaMetadata.METADATA_KEY_TITLE, MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
    }

    private void publish(String id, String activity) {
        boolean oauth = DiscordSettings.usesOAuth(preferences);
        ipc.setActivity(Long.parseUnsignedLong(id), oauth ? null : activity);
        DiscordOAuth.get(context).setActivity(id, oauth ? activity : null);
    }

    private String activity(MediaMetadata metadata, PlaybackState playback) {
        String mediaId = metadata.getString(APPLE_METADATA + "METADATA_KEY_MEDIA_ID");
        long persistentId = metadata.getLong(APPLE_METADATA + "PERSISTENT_ID");
        String storeId = DiscordArtwork.storeId(mediaId, persistentId);
        boolean playing = playback.getState() == PlaybackState.STATE_PLAYING;
        DiscordArtwork image = artwork.select(storeId == null ? null : DiscordStorefront.country(), storeId, playing);
        long duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
        DiscordActivity activity = new DiscordActivity(DiscordLine.NAME.read(preferences),
                DiscordLine.DETAILS.read(preferences), DiscordLine.STATE.read(preferences),
                DiscordLine.LARGE_TEXT.read(preferences), DiscordLine.SMALL_TEXT.read(preferences));
        try {
            return activity.track(title(metadata),
                    first(metadata, MediaMetadata.METADATA_KEY_ARTIST, MediaMetadata.METADATA_KEY_ALBUM_ARTIST,
                            MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE),
                    metadata.getString(MediaMetadata.METADATA_KEY_ALBUM), image, mediaId, persistentId,
                    playing, playback.getPosition(), duration, playback.getPlaybackSpeed(),
                    playback.getLastPositionUpdateTime(), SystemClock.elapsedRealtime(), System.currentTimeMillis(),
                    duration > 0 ? DateUtils.formatElapsedTime(duration / 1000) : null,
                    DiscordSettings.listenButton(context, preferences),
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
