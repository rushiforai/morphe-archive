// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.medialinks;

import android.util.Log;
import app.edbfi.runtime.rifisfun.media.RedditVideoCache;
import app.reseam.runtime.Export;
import com.andrewshu.android.reddit.things.objects.ThreadMediaRedditVideo;
import java.util.HashMap;

/**
 * Unwraps Reddit's media viewer links ({@code reddit.com/media?url=<image or video URL>}) and video player links
 * ({@code reddit.com/link/<id>/video/<media ID>/player}), which rif opens as a post or can't play.
 * {@code app.edbfi.behaviour.reddit.links.MediaLinks} holds the link rules, and {@link RedditVideoCache} answers
 * rif's Reddit video cache for videos embedded in comments.
 */
public final class MediaLinks {
    private static final String TAG = "edbfi";
    private static final RedditVideoCache.Players PLAYERS = player -> reload(player);

    private MediaLinks() {}

    /**
     * Called first by rif's in-app link opener. Returns the image or video URL, or the link unchanged. Never throws.
     */
    @Export
    public static String unwrap(String url) {
        try {
            return app.edbfi.behaviour.reddit.links.MediaLinks.unwrap(url);
        } catch (RuntimeException error) {
            Log.w(TAG, "Fix media links failed", error);
            return url;
        }
    }

    /** Called by rif's Reddit video cache in place of its lookup: {@link RedditVideoCache#cachedVideo}. */
    @Export
    public static ThreadMediaRedditVideo cachedVideo(HashMap<?, ?> cache, String key, String link) {
        return RedditVideoCache.cachedVideo(cache, key, link);
    }

    /**
     * Called by rif's Reddit video players with the video the cache gave them, before they keep it: {@link
     * RedditVideoCache#describe}, which sets a waiting player up again through {@link #reload}.
     */
    @Export
    public static boolean describe(ThreadMediaRedditVideo video, Object player) {
        return RedditVideoCache.describe(video, player, PLAYERS);
    }

    /** rif's player's own call once its video's metadata is in: FixMediaLinksPatch.kt makes it call rif's. */
    @Export
    private static native void reload(Object player);
}
