// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.util.Log;
import app.edbfi.runtime.rifisfun.media.RedditVideoCache;
import com.andrewshu.android.reddit.things.objects.ThreadMediaRedditVideo;
import java.util.HashMap;

/**
 * Unwraps Reddit's media viewer links ({@code reddit.com/media?url=<image or video URL>}) and video player links
 * ({@code reddit.com/link/<id>/video/<media ID>/player}), which the app opens as a post or can't play.
 * {@code app.edbfi.behaviour.reddit.links.MediaLinks} holds the link rules, and {@link RedditVideoCache} answers
 * the app's Reddit video cache for videos embedded in comments.
 */
public final class MediaLinks {
    private static final RedditVideoCache.Players PLAYERS = player -> reload(player);

    private MediaLinks() {}

    /**
     * Called first by the app's in-app link opener. Returns the image or video URL, or the link unchanged. Never throws.
     */
    public static String unwrap(String url) {
        try {
            return app.edbfi.behaviour.reddit.links.MediaLinks.unwrap(url);
        } catch (RuntimeException error) {
            Log.w(App.TAG, "Fix media links failed", error);
            return url;
        }
    }

    /** Called by the app's Reddit video cache in place of its lookup: {@link RedditVideoCache#cachedVideo}. */
    public static ThreadMediaRedditVideo cachedVideo(HashMap<?, ?> cache, String key, String link) {
        return RedditVideoCache.cachedVideo(cache, key, link);
    }

    /**
     * Called by the app's Reddit video players with the video the cache gave them, before they keep it: {@link
     * RedditVideoCache#describe}, which sets a waiting player up again through {@link #reload}.
     */
    public static boolean describe(ThreadMediaRedditVideo video, Object player) {
        return RedditVideoCache.describe(video, player, PLAYERS);
    }

    /** The app's player's call once its video's metadata is in: FixMediaLinksPatch.kt makes it call the app's. */
    private static void reload(Object player) {}
}
