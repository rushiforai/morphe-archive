/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4891
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.patches.casting;

import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.MediaMetadata;
import android.media.VolumeProvider;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.view.View;

import androidx.annotation.Nullable;

import java.nio.ByteBuffer;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.utils.Logger;

@SuppressWarnings("unused")
public final class CastingPatch {

    /**
     * Set while the Google Cast entry of the speaker sheet clicks the Cast button.
     */
    private static boolean openingCastDialog;
    // This preference takes effect on app restart. Keep an existing route coherent until then.
    private static final boolean ENABLED = Settings.CASTING.get();

    private CastingPatch() {
    }

    /**
     * Injection point.
     *
     * @param isAvailable If Cast devices are available.
     * @return If the Cast buttons are shown.
     */
    public static boolean isCastButtonAvailable(boolean isAvailable) {
        return isAvailable || ENABLED;
    }

    /**
     * Injection point.
     *
     * @return If the click was handled and the Cast dialog of the app must not open.
     */
    public static boolean onCastButtonClick(View castButton) {
        try {
            if (!showsSpeakerSheetOnClick()) {
                return false;
            }

            SpeakerBottomSheet.show(castButton);
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "onCastButtonClick failure", ex);
            return false;
        }
    }

    /**
     * If a Cast button click now shows the speaker sheet instead of the Cast dialog.
     */
    public static boolean showsSpeakerSheetOnClick() {
        return ENABLED && !openingCastDialog && !SpeakerManager.isNativeCastActive();
    }

    /**
     * If the current Cast button click comes from the Google Cast entry of the speaker sheet.
     * Crossfade shows its casting disclaimer in between, and must click through the same way.
     */
    public static boolean isOpeningCastDialog() {
        return openingCastDialog;
    }

    /**
     * If the phone audio is streamed to a speaker. The phone is muted then, and only one
     * player's audio is streamed, so Crossfade turns itself off like when casting.
     */
    public static boolean isStreamingToSpeaker() {
        return ENABLED && SpeakerManager.isConnected();
    }

    /**
     * Opens the Cast dialog of the app.
     */
    public static void openCastDialog(View castButton) {
        openingCastDialog = true;
        try {
            castButton.performClick();
        } finally {
            openingCastDialog = false;
        }
    }

    /**
     * Injection point. Replaces the AudioTrack write of the ExoPlayer audio sink.
     */
    public static int writeAudio(AudioTrack track, ByteBuffer buffer, int sizeInBytes, int writeMode) {
        return ENABLED ? SpeakerManager.writeAudio(track, buffer, sizeInBytes, writeMode)
                : track.write(buffer, sizeInBytes, writeMode);
    }

    /**
     * Injection point. Replaces the AudioTrack volume change of the ExoPlayer audio sink.
     */
    public static int setVolume(AudioTrack track, float volume) {
        if (!ENABLED) {
            return track.setVolume(volume);
        }

        return SpeakerManager.setPlayerVolume(track, volume);
    }

    /**
     * Injection point.
     */
    public static boolean deferAudioFocusChange(AudioManager.OnAudioFocusChangeListener listener, int focusChange) {
        return ENABLED && SpeakerManager.deferAudioFocusChange(listener, focusChange);
    }

    /** Injection point. Lets stock replace the session volume provider without being overwritten on handoff. */
    public static void setPlaybackToRemote(MediaSession session, VolumeProvider provider) {
        if (ENABLED) {
            SpeakerManager.setPlaybackToRemote(session, provider);
        } else {
            session.setPlaybackToRemote(provider);
        }
    }

    /** Injection point. Records a stock change back to local playback. */
    public static void setPlaybackToLocal(MediaSession session, AudioAttributes attributes) {
        if (ENABLED) {
            SpeakerManager.setPlaybackToLocal(session, attributes);
        } else {
            session.setPlaybackToLocal(attributes);
        }
    }

    /**
     * Injection point.
     */
    public static void onSetMetadata(MediaSession session, @Nullable MediaMetadata metadata) {
        if (!ENABLED) {
            return;
        }

        try {
            SpeakerManager.onMetadata(session, metadata);
        } catch (Exception ex) {
            Logger.printException(() -> "onSetMetadata failure", ex);
        }
    }

    /**
     * Injection point.
     */
    public static void onSetPlaybackState(@Nullable PlaybackState state) {
        if (!ENABLED) {
            return;
        }

        try {
            SpeakerManager.onPlaybackState(state);
        } catch (Exception ex) {
            Logger.printException(() -> "onSetPlaybackState failure", ex);
        }
    }
}
