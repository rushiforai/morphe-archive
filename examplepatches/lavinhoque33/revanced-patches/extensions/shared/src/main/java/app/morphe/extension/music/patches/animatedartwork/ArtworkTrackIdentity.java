/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */
package app.morphe.extension.music.patches.animatedartwork;

import androidx.annotation.Nullable;

import java.util.regex.Pattern;

/** Matches session metadata to the loaded video, not the latest prefetched player response. */
record ArtworkTrackIdentity(String videoId, String title, String artist) {
    private static final Pattern YOUTUBE_ID = Pattern.compile("[A-Za-z0-9_-]{11}");

    @Nullable
    static String videoIdFromMediaId(@Nullable String mediaId) {
        return mediaId != null && YOUTUBE_ID.matcher(mediaId).matches() ? mediaId : null;
    }

    boolean matchesMetadata(@Nullable String metadataVideoId, String observedVideoId,
                            @Nullable ArtworkTrackIdentity lastTrack, @Nullable String songTitle) {
        if (videoId.isEmpty()) return false;
        if (metadataVideoId != null) return videoId.equals(metadataVideoId);
        if (!videoId.equals(observedVideoId)) return false;
        // Cold resume can publish the previous track first, before we have a lastTrack to compare against.
        // The accepted song response identifies the title even when the session omits its media ID.
        if (songTitle != null && !songTitle.isEmpty()) return title.equals(songTitle);
        if (lastTrack == null) return true;

        // Some versions omit the video ID in the session. Until both identities move, the app can
        // publish the old title with the new video ID, or the new title before the video ID changes.
        boolean sameTitleAndArtist = title.equals(lastTrack.title) && artist.equals(lastTrack.artist);
        return videoId.equals(lastTrack.videoId) == sameTitleAndArtist;
    }
}
