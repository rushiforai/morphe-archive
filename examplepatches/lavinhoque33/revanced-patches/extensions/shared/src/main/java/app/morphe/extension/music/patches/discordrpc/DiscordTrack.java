/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.discordrpc;

import java.util.Objects;

/**
 * The playing track, as the presence shows it. The video id is part of it, so switching between the
 * song and the video of a track updates the button and the artwork.
 */
final class DiscordTrack {
    final String title;
    final String artist;
    final String album;
    final String videoId;
    final long durationMs;

    DiscordTrack(String title, String artist, String album, String videoId, long durationMs) {
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.videoId = videoId;
        this.durationMs = durationMs;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof DiscordTrack track)) return false;
        return durationMs == track.durationMs
                && title.equals(track.title)
                && artist.equals(track.artist)
                && album.equals(track.album)
                && videoId.equals(track.videoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, artist, album, videoId, durationMs);
    }
}
