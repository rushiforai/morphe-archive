/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5609
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-02.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.discordrpc;

import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.PlaybackState;

import androidx.annotation.Nullable;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

@SuppressWarnings("unused")
public final class DiscordRpcPatch {

    /**
     * Name of the activity, shown as "Listening to (name)".
     */
    public enum ActivityName {
        YOUTUBE_MUSIC("YouTube Music"),
        YOUTUBE_MUSIC_RVX("YouTube Music RVX"),
        YT_MUSIC("YT Music"),
        YT_MUSIC_RVX("YT Music RVX"),
        ARTIST(null),
        SONG_TITLE(null);

        /**
         * The fixed name, or null if the name is from the track.
         */
        @Nullable
        private final String text;

        ActivityName(@Nullable String text) {
            this.text = text;
        }

        String getText(DiscordTrack track) {
            if (text != null) return text;
            return this == ARTIST ? track.artist : track.title;
        }
    }

    /**
     * Created the first time it is needed, so nothing runs while the patch is off. Main thread only.
     */
    @Nullable
    private static DiscordRpcManager manager;

    /**
     * The newest playback of the media session, so the presence can show a track that already plays
     * when the patch is turned on. The media session holds the same objects. Main thread only.
     */
    @Nullable
    private static MediaMetadata latestMetadata;
    @Nullable
    private static PlaybackState latestPlaybackState;

    private static final String SETTING_KEY_PREFIX = "morphe_music_discord_rpc_";

    private DiscordRpcPatch() {
    }

    /** Set by the bytecode patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    /** Main-thread callback after the mounted-app runtime handshake. Discovery does not open an RPC connection. */
    public static void runtimeReady(Context context) {
        DiscordRuntimeClient.watch(context);
    }

    static void onDiscordAvailabilityChanged() {
        if (!Settings.DISCORD_RPC_ENABLED.get()) return;
        if (manager != null) {
            manager.onDiscordAvailabilityChanged();
        } else if (DiscordRuntimeClient.isAvailable() && latestMetadata != null && !DiscordAuth.isLoggedIn()) {
            onSettingsChanged();
        }
    }

    /**
     * Injection point.
     */
    public static void onSetMetadata(@Nullable MediaMetadata metadata) {
        try {
            if (metadata != null && isTrackMetadata(metadata)) {
                latestMetadata = metadata;
            }
            DiscordRpcManager current = getManager();
            if (current != null && metadata != null) {
                current.onSetMetadata(metadata);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onSetMetadata failure", ex);
        }
    }

    /**
     * Injection point.
     */
    public static void onSetPlaybackState(@Nullable PlaybackState state) {
        try {
            latestPlaybackState = state;
            DiscordRpcManager current = getManager();
            if (current != null && state != null) {
                current.onSetPlaybackState(state);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onSetPlaybackState failure", ex);
        }
    }

    /**
     * Applies a changed setting, a login or a logout at once: shows the presence of the playing track,
     * shows it with the new text, or removes it.
     */
    public static void onSettingsChanged() {
        Utils.verifyOnMainThread();
        try {
            DiscordRpcManager current = getManager();
            if (current == null) return;

            replayPlayback(current);
            current.refresh();
        } catch (Exception ex) {
            Logger.printException(() -> "onSettingsChanged failure", ex);
        }
    }

    private static void replayPlayback(DiscordRpcManager current) {
        if (latestMetadata != null) current.onSetMetadata(latestMetadata);
        if (latestPlaybackState != null) current.onSetPlaybackState(latestPlaybackState);
    }

    /**
     * Called after the user changed a setting in the settings screen.
     * Credentials and the login state are not exported, and are not what the presence shows.
     */
    public static void onSettingChanged(Setting<?> setting) {
        if (setting.includeWithImportExport && setting.key.startsWith(SETTING_KEY_PREFIX)) {
            onSettingsChanged();
        }
    }

    /**
     * The video id of the playing track arrived, which may be after its metadata.
     */
    static void onVideoIdChanged() {
        Utils.verifyOnMainThread();
        DiscordRpcManager current = getManager();
        if (current != null) {
            current.onVideoIdChanged();
        }
    }

    /**
     * @return If the metadata is of a track. The app also sets metadata without an artist while a track plays,
     *         and that is not a new track.
     */
    static boolean isTrackMetadata(MediaMetadata metadata) {
        return metadata.getString(MediaMetadata.METADATA_KEY_TITLE) != null
                && metadata.getString(MediaMetadata.METADATA_KEY_ARTIST) != null;
    }

    /**
     * @return If the Discord app is installed, which shows the presence without a login.
     */
    public static boolean isDiscordAppInstalled() {
        return DiscordAppClient.isDiscordAppInstalled();
    }

    /**
     * Creates the manager on first use with an available transport, and then keeps it while enabled.
     */
    @Nullable
    private static DiscordRpcManager getManager() {
        // The setting is read first, so nothing else runs while the patch is off.
        if (Settings.DISCORD_RPC_ENABLED.get()) {
            if (manager == null && (DiscordAuth.isLoggedIn() || DiscordAppClient.isDiscordAppInstalled())) {
                manager = new DiscordRpcManager();
            }
            return manager;
        }

        if (manager != null) {
            manager.disconnect();
        }
        return null;
    }
}
