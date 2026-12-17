/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6159
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.patches.casting;

import androidx.annotation.Nullable;

/** A device on the local network that plays the audio stream of the phone. */
interface Speaker {
    enum Source {
        STREAM,
        OTHER,
        NONE
    }

    /** Stable device identity. */
    String id();

    String name();

    String ip();

    /** The second line of the device in the speaker sheet. */
    String description();

    /** Whether to reload each track so the speaker can display its metadata. */
    boolean loadsEachTrack();

    /** Loads the stream without blocking the caller. */
    void playStream(String streamUrl, @Nullable TrackInfo track);

    void stop();

    /** Sets the volume in percent without blocking the caller. */
    void setVolume(int volume);

    /** Can block. Returns the volume in percent, or null if unknown. */
    @Nullable
    Integer getVolume();

    /** Can block. */
    Source getSource(String streamUrl);

    /** Can block. */
    boolean isStopped();

    /** Can block. Returns seconds played since loading the stream, or null if unknown. */
    @Nullable
    Double getPlayedSeconds();
}
