/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-03.
 */
package app.morphe.extension.music.patches.androidauto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.morphe.extension.shared.utils.Logger;

/**
 * Collects the songs of one playlist or album from its page and the continuations of its track shelf.
 * A continuation without a track shelf ends the list and keeps the songs read so far.
 */
final class AndroidAutoTrackPages {
    private final List<AndroidAutoPlaylistChildren.Track> tracks = new ArrayList<>();
    private final Set<String> continuations = new HashSet<>();
    private String playlistId;

    AndroidAutoTrackPages(String playlistId) {
        this.playlistId = playlistId;
    }

    /**
     * Reads one response of the load.
     *
     * @param continued whether the response answers a continuation request instead of the page request
     * @return the continuation with more songs, or an empty string when the songs are complete
     */
    String add(byte[] response, boolean continued) {
        AndroidAutoPlaylistChildren.Page page;
        try {
            page = AndroidAutoBrowseResponseParser.playlistPage(response);
        } catch (AndroidAutoBrowseResponseParser.UnrecognizedLayoutException ex) {
            // The page request must answer with songs, but what follows the songs is the page's other sections.
            if (!continued) throw ex;

            Logger.printDebug(() -> "Playlist continuation has no songs; keeping the " + tracks.size() + " read");
            return "";
        }

        if (!page.playlistId().isEmpty()) {
            if (!playlistId.isEmpty() && !playlistId.equals(page.playlistId())) {
                throw new IllegalArgumentException("Playlist changed during song pagination");
            }
            playlistId = page.playlistId();
        }
        tracks.addAll(page.tracks());

        String next = page.continuation();
        if (!next.isEmpty() && !continuations.add(next)) {
            throw new IllegalArgumentException("Repeated playlist continuation");
        }
        return next;
    }

    AndroidAutoPlaylistChildren.Page page() {
        return new AndroidAutoPlaylistChildren.Page(playlistId, List.copyOf(tracks), "");
    }
}
