/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Written by lavinhoque33, 2026-12-02.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.utils;

import android.media.session.MediaController;
import android.media.session.MediaSession;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.utils.Logger;

/**
 * Skips tracks through the media session of YouTube Music. A media key sent through AudioManager goes to
 * whichever app last played audio, which can be another media app, so nothing in this fork sends one.
 * <p>
 * Used by the miniplayer buttons, by the automatic advance of Track crossfade and by the audio/video switch.
 * Both skip commands reach the same native next/previous handler as the media key of a headset does.
 */
@SuppressWarnings("unused")
public final class MusicMediaSession {
    /**
     * The session that YouTube Music published metadata to last. Nothing is sent before that,
     * as there is no session of YouTube Music to send it to.
     */
    private static volatile WeakReference<MediaSession> sessionRef = new WeakReference<>(null);

    private MusicMediaSession() {
    }

    /**
     * Injection point. Called right before YouTube Music publishes metadata to its media session.
     */
    public static void onMediaSessionMetadata(MediaSession session) {
        if (sessionRef.get() != session) {
            sessionRef = new WeakReference<>(session);
        }
    }

    /** Before Android 11 the controller tag is not public. Match the session that receives Music's metadata. */
    public static boolean isMetadataSession(MediaSession session) {
        return session != null && sessionRef.get() == session;
    }

    /**
     * @return If the command was sent to the media session of YouTube Music.
     */
    public static boolean skipToNext() {
        return skip(true);
    }

    /**
     * @return If the command was sent to the media session of YouTube Music.
     */
    public static boolean skipToPrevious() {
        return skip(false);
    }

    /** Pause only Music before opening the current track in YouTube. */
    public static void pause() {
        MediaSession session = sessionRef.get();
        if (session != null) session.getController().getTransportControls().pause();
    }

    private static boolean skip(boolean next) {
        try {
            MediaSession session = sessionRef.get();
            if (session == null) {
                Logger.printDebug(() -> "No YouTube Music media session to skip with");
                return false;
            }

            MediaController.TransportControls controls = session.getController().getTransportControls();
            if (next) {
                controls.skipToNext();
            } else {
                controls.skipToPrevious();
            }
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "skip failure", ex);
            return false;
        }
    }
}
