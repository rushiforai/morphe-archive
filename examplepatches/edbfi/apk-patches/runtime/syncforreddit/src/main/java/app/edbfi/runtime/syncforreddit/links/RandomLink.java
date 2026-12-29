// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.links;

import android.content.Context;
import android.widget.Toast;
import com.android.volley.Response;
import java.util.List;

/**
 * Opens a link to r/random as a link to a random subreddit. Sync's own sheet for it only tells the feeds its pick, so over
 * a post's comments nothing opened. It asks as the sheet does, with Sync's request, which
 * {@link app.edbfi.runtime.syncforreddit.network.RandomAnswer} answers.
 */
public final class RandomLink {
    /** What this needs of Sync, through the facade's calls that the patches fill in. */
    public interface Sync extends LateLink.Opener {
        /** The name of the subreddit a link is to. */
        String subreddit(String link);

        /** Sends Sync's request for a random subreddit. One listener runs, on the main thread, unless Sync cancels it. */
        void request(Context application, Response.Listener<String> picked, Response.ErrorListener failed);

        /** The subreddits the user filters out. */
        List<String> filtered();
    }

    /**
     * What the link that waits for its pick shows meanwhile. A later link to any subreddit ends it, so that tapping twice
     * opens one, and no pick opens over what the user went to since.
     */
    private static Toast waiting;

    private RandomLink() {}

    /** Not random_nsfw or randnsfw: they must never open a subreddit picked for Random. */
    public static boolean isRandom(Sync sync, String link) {
        return "random".equalsIgnoreCase(sync.subreddit(link));
    }

    /** Called first by Sync's opener of subreddit links, on the main thread. Returns true when it takes the link over. */
    public static boolean open(Sync sync, Context context, String link) {
        if (context == null) return false;
        if (waiting != null) waiting.cancel();
        waiting = null;
        if (!isRandom(sync, link)) return false;
        LateLink late = new LateLink(context);
        waiting = Toast.makeText(late.application, "Picking a random subreddit", Toast.LENGTH_LONG);
        waiting.show();
        pick(sync, late, waiting);
        return true;
    }

    /**
     * Ends when the user filters out every subreddit too: the request then fails, once each has come. Android may not let
     * a link from another app open its pick after about ten seconds. Another try then has the names at hand.
     */
    private static void pick(Sync sync, LateLink late, Toast picking) {
        sync.request(late.application, subreddit -> {
            if (waiting != picking) return;
            if (isFiltered(sync.filtered(), subreddit)) {
                pick(sync, late, picking);
                return;
            }
            waiting = null;
            picking.cancel();
            late.open(sync, "https://www.reddit.com/r/" + subreddit);
        }, error -> {
            if (waiting != picking) return;
            waiting = null;
            picking.cancel();
            // As Sync's sheet says it.
            Toast.makeText(late.application, "Error grabbing random subreddit", Toast.LENGTH_SHORT).show();
        });
    }

    /** As Sync compares them. */
    static boolean isFiltered(List<String> filtered, String subreddit) {
        for (String name : filtered) {
            if (subreddit.equalsIgnoreCase(name)) return true;
        }
        return false;
    }
}
