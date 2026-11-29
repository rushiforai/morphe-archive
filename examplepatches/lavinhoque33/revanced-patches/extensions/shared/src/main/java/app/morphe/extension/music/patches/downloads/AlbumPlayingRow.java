/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28.
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * The row of an album page that shows the now-playing indicator instead of its track number. Stock draws the
 * indicator in the number cell of the playing row, so the number of that row cannot be read (see
 * {@link AlbumTrackNumbers}), and the page's rows tell no track or video id of their own. The row still has a place
 * in the page: when every other visible row shows a number and those numbers follow each other, the row without one
 * is the track at its place. That alone is a guess about the row; it is only used when the playing video is that
 * same track, so both the order of the rows and the playback must name it. The playing video may be the music video
 * of the track (a saved pair, video id to song id) or an alias of it. Anything else leaves the row without a number:
 * two rows without numbers, numbers that skip, a playing video that is not a track of the album or is named by two of
 * them. Pure logic, so it can be tested without Android.
 */
final class AlbumPlayingRow {
    /** No row. */
    static final int NONE = -1;

    private AlbumPlayingRow() {}

    /** The place (top to bottom) of the only row without a number, or {@link #NONE} when no or several have none. */
    static int lonePlace(int[] numbersByTop, int count) {
        int found = NONE;
        for (int place = 0; place < count; place++) {
            if (numbersByTop[place] != AlbumTrackNumbers.UNKNOWN) continue;
            if (found != NONE) return NONE;

            found = place;
        }
        return found;
    }

    /**
     * Whether the row at {@code place}, which shows no number, is the track {@code playingNumber} by the order of the
     * other rows: every other row shows a number, they are consecutive, and the number the order gives that place is
     * the playing one.
     *
     * @param playingNumber The number of the playing track in the album's track list, or
     *                      {@link AlbumTrackNumbers#UNKNOWN}.
     */
    static boolean agrees(int[] numbersByTop, int count, int place, int playingNumber) {
        if (playingNumber == AlbumTrackNumbers.UNKNOWN || place < 0 || place >= count
                || numbersByTop[place] != AlbumTrackNumbers.UNKNOWN) {
            return false;
        }

        boolean hasOffset = false;
        int offset = 0;
        for (int other = 0; other < count; other++) {
            if (other == place) continue;

            int number = numbersByTop[other];
            if (number == AlbumTrackNumbers.UNKNOWN) return false;

            if (!hasOffset) {
                offset = number - other;
                hasOffset = true;
            } else if (number - other != offset) {
                return false;
            }
        }
        return hasOffset && offset + place == playingNumber;
    }

    /**
     * The number (place in the track list plus one) of the track the playing video is, or
     * {@link AlbumTrackNumbers#UNKNOWN} when it is none or not clearly one. The video is the track itself, its
     * alias that has the stream copy, or the music video that was saved as the video of the track.
     *
     * @param songOfVideo The saved music videos, video id to the id of the song they belong to.
     * @param canonicalId The id a stream copy is stored under for an id: the id itself unless it is an alias.
     */
    static int playingNumber(List<String> tracks, @Nullable String playingId, Map<String, String> songOfVideo,
                             UnaryOperator<String> canonicalId) {
        if (playingId == null || playingId.isEmpty()) return AlbumTrackNumbers.UNKNOWN;

        String song = songOfVideo.get(playingId);
        String[] candidates = {playingId, canonicalId.apply(playingId), song,
                song == null ? null : canonicalId.apply(song)};
        int found = AlbumTrackNumbers.UNKNOWN;
        for (String candidate : candidates) {
            int index = candidate == null ? -1 : tracks.indexOf(candidate);
            if (index < 0) continue;

            boolean listedTwice = tracks.lastIndexOf(candidate) != index;
            boolean otherTrack = found != AlbumTrackNumbers.UNKNOWN && found != index + 1;
            if (listedTwice || otherTrack) return AlbumTrackNumbers.UNKNOWN;

            found = index + 1;
        }
        return found;
    }
}
