// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.app.Activity;
import android.content.Context;
import app.edbfi.runtime.syncforreddit.links.RandomLink;
import app.edbfi.runtime.syncforreddit.network.RandomAnswer;
import app.reseam.runtime.Export;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import java.util.List;

/** Sync's request for a random subreddit, answered before Volley sends it, and links to r/random. */
public final class RandomFeed {
    private static final RandomLink.Sync SYNC = new RandomLink.Sync() {
        @Override
        public String subreddit(String link) {
            return subredditName(link);
        }

        @Override
        public void request(Context application, Response.Listener<String> picked, Response.ErrorListener failed) {
            requestRandom(application, picked, failed);
        }

        @Override
        public List<String> filtered() {
            return filteredSubreddits();
        }

        @Override
        public void open(Activity activity, String url) {
            openPicked(activity, url);
        }
    };

    private RandomFeed() {}

    /** {@link RandomAnswer#answer}. */
    @Export
    public static NetworkResponse answer(Request<?> request) {
        return RandomAnswer.answer(request, Volley::client);
    }

    /** Called first by Sync's opener of subreddit links: {@link RandomLink#open}. */
    @Export
    public static boolean open(Context context, String link) {
        return RandomLink.open(SYNC, context, link);
    }

    /**
     * Whether the link that starts Sync is to a subreddit, which then is Sync's first feed. One to r/random isn't: Sync
     * hands it to its link opener, over the home feed.
     */
    @Export
    public static boolean isFeed(String link) {
        return isSubreddit(link) && !RandomLink.isRandom(SYNC, link);
    }

    // Sync's own, which the patch makes these call.

    @Export
    private static native boolean isSubreddit(String link);

    @Export
    private static native String subredditName(String link);

    @Export
    private static native void requestRandom(Context context, Response.Listener<String> picked, Response.ErrorListener failed);

    @Export
    private static native List<String> filteredSubreddits();

    @Export
    private static native void openPicked(Context context, String url);
}
