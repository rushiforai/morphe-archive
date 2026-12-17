/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-11-13.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.crossfade;

import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;

import app.morphe.extension.music.patches.crossfade.CrossfadeEngine.NextAvailability;
import app.morphe.extension.music.patches.downloads.StreamShuffleBoundary;
import app.morphe.extension.music.patches.utils.MusicMediaSession;

/** Native MEDIA_NEXT capability, before notification presentation filters, never a gapless preload hint. */
public final class QueueAdvanceBridge {
    private static MediaSession session;
    private static MediaController controller;
    private static String tag;
    private static boolean local;
    private static PlaybackState playbackState;

    private QueueAdvanceBridge() { }

    /** Receives the native immutable state immediately before notification filtering/platform publication. */
    public static synchronized void capture(MediaSession owner, PlaybackState state) {
        if (owner != session) {
            session = owner;
            controller = owner == null ? null : owner.getController();
            tag = controller != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ? controller.getTag() : null;
        }
        MediaController.PlaybackInfo info = controller == null ? null : controller.getPlaybackInfo();
        int type = info == null ? 0 : info.getPlaybackType();
        local = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? localPlayer(tag, type)
                : type == MediaController.PlaybackInfo.PLAYBACK_TYPE_LOCAL;
        playbackState = state;
    }

    public static synchronized void release(MediaSession owner) {
        if (owner != session) return;
        session = null;
        controller = null;
        tag = null;
        local = false;
        playbackState = null;
    }

    /** A publication for the preceding load is not a no-next proof for its replacement. */
    public static synchronized void invalidate() {
        playbackState = null;
    }

    /** A manual Next action can remain advertised after the automatic playlist queue has ended. */
    public static NextAvailability automaticAvailability() {
        NextAvailability scoped = StreamShuffleBoundary.automaticAvailability();
        return scoped == NextAvailability.UNKNOWN ? availability() : scoped;
    }

    public static synchronized NextAvailability availability() {
        PlaybackState state = playbackState;
        // Metadata can arrive after the first state publication, so check the owner at the point of use.
        boolean active = local && session != null && session.isActive()
                && (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R || MusicMediaSession.isMetadataSession(session));
        return fromPlaybackState(active, state != null,
                state == null ? PlaybackState.STATE_NONE : state.getState(), state == null ? 0 : state.getActions());
    }

    static boolean localPlayer(String tag, int playbackType) {
        return "YouTube playerlib".equals(tag) && playbackType == MediaController.PlaybackInfo.PLAYBACK_TYPE_LOCAL;
    }

    static NextAvailability fromPlaybackState(boolean active, boolean published, int state, long actions) {
        if (!active || !published || actions == 0 || state == PlaybackState.STATE_NONE
                || state == PlaybackState.STATE_STOPPED || state == PlaybackState.STATE_ERROR
                || state == PlaybackState.STATE_CONNECTING) return NextAvailability.UNKNOWN;
        return (actions & PlaybackState.ACTION_SKIP_TO_NEXT) != 0
                ? NextAvailability.AVAILABLE : NextAvailability.UNAVAILABLE;
    }
}
