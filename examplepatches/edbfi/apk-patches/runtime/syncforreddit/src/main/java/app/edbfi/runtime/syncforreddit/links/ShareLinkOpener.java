// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.links;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.reddit.links.ShareLinks;
import app.edbfi.runtime.syncforreddit.network.SyncHttp;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;

/**
 * Opens Reddit share links ({@code reddit.com/r/<sub>/s/<code>}) in Sync, which reads the share code as a post ID.
 * Reddit answers the share link with a redirect to the real post; {@link ShareLinks} holds the rules.
 */
public final class ShareLinkOpener {
    /** Sync's own link opener, through the call the patches give each edition's extension. */
    public interface Opener {
        /** Opens the link on top of the activity. */
        void open(Activity activity, String url);
    }

    private static final String TAG = "edbfi";
    private static final String LINK_HANDLER = "com.laurencedawson.reddit_sync.ui.activities.IntentActivity";
    // A link from another app may reopen from the background, which Android allows only for a few seconds after Sync's
    // last activity, so the redirect gets less time than other requests.
    private static final int TIMEOUT_MS = 4_000;

    private ShareLinkOpener() {}

    /**
     * Called first by Sync's link router with the link and the User-Agent Sync sends Reddit. Returns true when it takes
     * the link over: it then resolves the redirect off the main thread and opens the result through Sync. Sync's own
     * handling reads the share code as a post ID, so on failure it only reports the failure.
     */
    public static boolean open(Opener opener, SyncHttp.Client client, Context context, String link, String userAgent) {
        if (context == null || !ShareLinks.isShareLink(link)) return false;
        // The caller may be an activity that finishes right away, or that the user leaves before the reply.
        WeakReference<Activity> caller = new WeakReference<>(context instanceof Activity ? (Activity) context : null);
        Context application = context.getApplicationContext();
        new Thread(() -> {
            String target = null;
            try {
                target = ShareLinks.resolve(link, request -> get(new SyncHttp(client), request, userAgent));
            } catch (Exception error) {
                Log.w(TAG, "Could not resolve " + link, error);
            }
            String resolved = target;
            new Handler(Looper.getMainLooper()).post(() -> openResolved(opener, caller.get(), application, resolved));
        }, "edbfi-share-link").start();
        return true;
    }

    /** One GET of the share link with Sync's Reddit User-Agent, without following the redirect or reading the body. */
    private static Http.Reply get(Http.Transport transport, String url, String userAgent) throws IOException {
        Map<String, String> headers = userAgent == null ? Collections.<String, String>emptyMap()
                : Collections.singletonMap("User-Agent", userAgent);
        return transport.send("GET", url, headers, null, false, TIMEOUT_MS, 0);
    }

    private static void openResolved(Opener opener, Activity caller, Context application, String target) {
        if (target == null) {
            Toast.makeText(application, "Could not open the share link", Toast.LENGTH_SHORT).show();
            return;
        }
        if (caller != null && !caller.isFinishing() && !caller.isDestroyed()) {
            try {
                opener.open(caller, target);
                return;
            } catch (IllegalStateException error) {
                // Sync opens some pages, such as a wiki's, as a dialog, which an activity in the background refuses.
                Log.w(TAG, "Could not open " + target + " on the current screen", error);
            }
        }
        // Sync's activity for links from other apps, which finishes once it has opened the link.
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(target))
                .setClassName(application, LINK_HANDLER)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        application.startActivity(intent);
    }
}
