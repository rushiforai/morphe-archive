// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.net.Uri;
import app.edbfi.runtime.rifisfun.media.RedditVideoLookup;
import app.reseam.runtime.Export;
import com.andrewshu.android.reddit.things.objects.ThreadMediaRedditVideo;

/**
 * Unwraps Reddit's media viewer links ({@code reddit.com/media?url=<image or video URL>}) and video player links
 * ({@code reddit.com/link/<id>/video/<media ID>/player}), which the app opens as a post or can't play.
 * {@code app.edbfi.behaviour.reddit.links.MediaLinks} holds the link rules, and {@link RedditVideoLookup} finds videos
 * embedded in comments for the app.
 */
public final class MediaLinks {
    private MediaLinks() {}

    /** Called first by the app's in-app link opener. Returns the image or video URL, or the link unchanged. */
    @Export
    public static String unwrap(String url) {
        return app.edbfi.behaviour.reddit.links.MediaLinks.unwrap(url);
    }

    /** Called first by the app's lookup of a Reddit video, on its background thread: {@link RedditVideoLookup#load}. */
    @Export
    public static ThreadMediaRedditVideo load(Uri link) {
        return RedditVideoLookup.load(String.valueOf(link));
    }
}
