// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.links;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import java.lang.ref.WeakReference;

/**
 * Opens a link that Sync had to wait for. The link may come from an activity that finishes right away, as Sync's for links
 * from other apps does, or that the user leaves or rotates meanwhile.
 */
public final class LateLink {
    /** Sync's own link opener, through the facade's call that the patches fill in. */
    public interface Opener {
        /** Opens the link on top of the activity. */
        void open(Activity activity, String url);
    }

    private static final String TAG = "edbfi";
    private static final String LINK_HANDLER = "com.laurencedawson.reddit_sync.ui.activities.IntentActivity";

    final Context application;
    private final WeakReference<Activity> caller;

    LateLink(Context context) {
        application = context.getApplicationContext();
        caller = new WeakReference<>(context instanceof Activity ? (Activity) context : null);
    }

    /** Opens {@code url} on top of the activity, or as a link from another app once that is gone. On the main thread. */
    void open(Opener opener, String url) {
        Activity activity = caller.get();
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            try {
                opener.open(activity, url);
                return;
            } catch (IllegalStateException error) {
                // Sync opens some pages, such as a wiki's, as a dialog, which an activity in the background refuses.
                Log.w(TAG, "Could not open " + url + " on the current screen", error);
            }
        }
        // Sync's activity for links from other apps, which finishes once it has opened the link.
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .setClassName(application, LINK_HANDLER)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        application.startActivity(intent);
    }
}
