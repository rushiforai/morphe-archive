// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import app.edbfi.behaviour.reddit.links.ShareLinks.Reply;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Opens Reddit share links ({@code reddit.com/r/<sub>/s/<id>}). The app reads the share ID as a post ID; Reddit
 * answers the share link with a redirect to the real post. {@code app.edbfi.behaviour.reddit.links.ShareLinks} holds
 * the rules.
 */
public final class ShareLinks {
    private static final String LINK_HANDLER = "com.laurencedawson.reddit_sync.ui.activities.IntentActivity";
    // A link from another app reopens from the background, which Android allows only for a few seconds after
    // the app's last activity, so the redirect gets less time than other requests.
    private static final int TIMEOUT_MS = 4_000;

    private ShareLinks() {}

    /**
     * Called first by the app's link router. Returns true when it takes over the link: it then resolves the
     * redirect off the main thread and opens the result through the app's link handler. The app's own handling
     * reads the share ID as a post ID, so on failure it only reports the failure.
     */
    public static boolean open(Context context, String url, String userAgent) {
        if (context == null || !app.edbfi.behaviour.reddit.links.ShareLinks.isShareLink(url)) return false;
        // The caller may be an activity that finishes right away, so the result opens from the application.
        Context application = context.getApplicationContext();
        new Thread(() -> {
            String target = null;
            try {
                target = app.edbfi.behaviour.reddit.links.ShareLinks.resolve(url, request -> get(request, userAgent));
            } catch (Exception error) {
                Log.w(VolleyHook.TAG, "Could not resolve " + url, error);
            }
            String opened = target;
            new Handler(Looper.getMainLooper()).post(() -> openInApp(application, opened));
        }, "edbfi-share-link").start();
        return true;
    }

    /**
     * One GET of the share link with the app's Reddit User-Agent, through the system's proxy, without following the
     * redirect or reading the body.
     */
    private static Reply get(String url, String userAgent) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setUseCaches(false);
            connection.setRequestProperty("User-Agent", userAgent);
            int status = connection.getResponseCode();
            List<String> locations = new ArrayList<>();
            for (Map.Entry<String, List<String>> header : connection.getHeaderFields().entrySet()) {
                if ("Location".equalsIgnoreCase(header.getKey())) locations.addAll(header.getValue());
            }
            return new Reply(status, locations);
        } finally {
            connection.disconnect();
        }
    }

    private static void openInApp(Context app, String target) {
        if (target == null) {
            Toast.makeText(app, "Could not open the share link", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(target))
                .setClassName(app, LINK_HANDLER)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        app.startActivity(intent);
    }
}
