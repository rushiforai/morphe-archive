// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.media;

import android.util.Log;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.rifisfun.media.RedditVideos;
import com.andrewshu.android.reddit.things.objects.ThreadMediaRedditVideo;
import com.bluelinelabs.logansquare.LoganSquare;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

/**
 * rif's metadata for a Reddit video, made from the video's ID ({@link RedditVideos}). rif takes it from Reddit's API,
 * which finds a video only by its post, and so none embedded in a comment.
 */
public final class RedditVideoLookup {
    private static final String TAG = "edbfi";
    // To connect, and for each read: the player waits for the playlist.
    private static final int TIMEOUT_MS = 4_000;
    // DASH playlists of Reddit videos are a few KB.
    private static final int MAX_PLAYLIST_BYTES = 256 * 1024;

    private RedditVideoLookup() {}

    /**
     * Called on the background thread of rif's own lookup, in place of its request to Reddit. A video without sound is a
     * GIF to rif, which loops it: the video's DASH playlist tells. One that can't be read leaves a video that plays once.
     * Null for any link but a Reddit-hosted video's. Never throws, which would crash rif.
     */
    public static ThreadMediaRedditVideo load(String link) {
        String playlist = RedditVideos.playlist(link);
        if (playlist == null) return null;
        String metadata = RedditVideos.metadata(link, isSilent(playlist));
        try {
            return LoganSquare.parse(metadata, ThreadMediaRedditVideo.class);
        } catch (IOException | RuntimeException error) {
            Log.w(TAG, "rif could not read " + metadata, error);
            return null;
        }
    }

    private static boolean isSilent(String playlist) {
        try {
            Http.Reply reply = Http.NETWORK.send("GET", playlist, Collections.<String, String>emptyMap(), null, TIMEOUT_MS,
                    MAX_PLAYLIST_BYTES);
            String text = new String(reply.body, StandardCharsets.UTF_8);
            if (!RedditVideos.isPlaylist(text)) throw new IOException("No playlist: HTTP " + reply.status);
            return !RedditVideos.hasAudio(text);
        } catch (IOException | RuntimeException error) {
            Log.w(TAG, "Could not read " + playlist, error);
            return false;
        }
    }
}
