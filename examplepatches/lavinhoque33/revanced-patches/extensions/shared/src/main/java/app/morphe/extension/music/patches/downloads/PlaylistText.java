/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-28.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-11-08.
 */
package app.morphe.extension.music.patches.downloads;

/** Text of a playlist download that is decided without Android. */
final class PlaylistText {
    /** A failure toast is one line: the reason is cut here, the log has all of it. */
    static final int MAX_REASON = 60;

    private PlaylistText() {}

    /**
     * What failed, short enough for a toast: the first line of the exception's message, or its class name when it
     * has none, cut to {@link #MAX_REASON} characters.
     */
    static String failureReason(Throwable failure) {
        String message = failure.getMessage();
        String line = message == null ? "" : message.strip();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\r' || c == '\n') {
                line = line.substring(0, i).stripTrailing();
                break;
            }
        }
        if (line.isEmpty()) line = failure.getClass().getSimpleName();

        return line.length() <= MAX_REASON ? line : line.substring(0, MAX_REASON - 1) + "…";
    }

    /** How many tracks, as words: exactly one is singular. */
    static String tracksKey(int count) {
        return count == 1 ? "morphe_music_playlist_count_track_one" : "morphe_music_playlist_count_tracks";
    }

    /** How many downloaded playlists or albums, as words: exactly one is singular. */
    static String listsKey(int count) {
        return count == 1 ? "morphe_music_playlist_count_list_one" : "morphe_music_playlist_count_lists";
    }

    /** The number of tracks as words, such as "1 track" or "4 tracks". */
    static String tracksText(int count, StreamDownloads.Words words) {
        return words.text(tracksKey(count), count);
    }

    /** Music counts unavailable positions in the online total, but only playable ones can be saved. */
    static String libraryCount(int ready, int available, int positions, boolean pending, String songs,
                               StreamDownloads.Words words) {
        if (positions > available) {
            return words.text("morphe_music_playlist_saved_with_unavailable", ready, positions, positions - available);
        }
        return pending ? words.text("morphe_music_playlist_ready", ready, available) : songs;
    }

    /** The number of downloaded playlists or albums as words, such as "1 downloaded playlist or album". */
    static String listsText(int count, StreamDownloads.Words words) {
        return words.text(listsKey(count), count);
    }

    /** The question that asks whether to remove a song, naming the lists that hold it when there are some. */
    static String removeSongMessage(int lists, StreamDownloads.Words words) {
        if (lists == 0) return words.text("morphe_music_remove_song_message");

        return words.text("morphe_music_remove_song_message_lists", listsText(lists, words));
    }

    /** The toast that says a downloaded playlist or album was removed, with the songs it deleted. */
    static String removedText(int songs, StreamDownloads.Words words) {
        return words.text("morphe_music_remove_list_done", StreamDownloads.songsText(songs, words));
    }

    /** The text of a finished Device files download: its own singular string, as its translations take a number. */
    static String deviceFilesCompleteKey(int total) {
        return total == 1 ? "morphe_music_playlist_download_complete_one" : "morphe_music_playlist_download_complete";
    }

    /**
     * The text of a finished playlist download: {@code total} tracks were available and {@code skipped} were not. A
     * stream-only download that found every copy already saved, audio and videos, says so, because nothing was
     * downloaded. The videos the list has are counted; videos that failed are said last.
     */
    static String completion(DownloadMode mode, int downloaded, int total, int skipped,
                             VideoCopyDownloader.Outcome videos, StreamDownloads.Words words) {
        String done;
        if (mode.localFiles()) {
            done = words.text(deviceFilesCompleteKey(total), total);
        } else {
            String key = VideoCopyLogic.completionKey(downloaded, videos.saved(), videos.videos());
            String tracks = skipped == 0 ? tracksText(total, words)
                    : words.text("morphe_music_playlist_saved_tracks", total, total + skipped);
            done = videos.videos() > 0
                    ? words.text(key, tracks, StreamDownloads.videosText(videos.videos(), words))
                    : words.text(key, tracks);
        }
        if (mode.streamCopy() && videos.failed() > 0) {
            String failed = words.text("morphe_music_playlist_videos_failed",
                    StreamDownloads.videosText(videos.failed(), words));
            done += " (" + failed + ")";
        }
        if (skipped == 0) return done;

        return done + " (" + words.text("morphe_music_playlist_unavailable_skipped", skipped) + ")";
    }
}
