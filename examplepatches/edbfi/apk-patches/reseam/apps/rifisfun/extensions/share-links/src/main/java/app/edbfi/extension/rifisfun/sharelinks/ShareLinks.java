// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.sharelinks;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import app.edbfi.behaviour.reddit.links.ShareLinks.Reply;
import app.edbfi.extension.shared.oauth.RedditUserAgent;
import app.reseam.runtime.Export;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Opens Reddit share links ({@code reddit.com/r/<sub>/s/<code>}, {@code /u/<name>/s/<code>}), which rif can't
 * classify: it shows them in its browser, or as a profile. Reddit answers a share link with a redirect to the post;
 * {@code app.edbfi.behaviour.reddit.links.ShareLinks} holds the rules.
 *
 * <p>Every entry point hands the link to rif's {@code RedditMailClickDummyActivity}, the invisible activity that
 * unwraps email links and routes a Reddit URL to the activity for its type. It stays open while the redirect is
 * fetched, so rif is in the foreground when it opens the result, and the user can back out; it then routes the result.
 */
public final class ShareLinks {
    private static final String TAG = "edbfi";
    private static final String PACKAGE = "com.andrewshu.android.reddit";
    private static final String ROUTER = PACKAGE + ".intentfilter.RedditMailClickDummyActivity";
    private static final String MAIN = PACKAGE + ".MainActivity";
    /** Marks rif's own handling of a link that didn't resolve, so it isn't handed over again. */
    private static final String UNRESOLVED = "app.edbfi.extension.rifisfun.SHARE_LINK_UNRESOLVED";
    private static final int TIMEOUT_MS = 20_000;

    private ShareLinks() {}

    /**
     * Called first by rif's in-app link opener with the link and the context it opens from. Returns true when it took
     * the link over. A caller without a context (a detached fragment) passes null; that link is left to rif, which
     * opens it with the application's context as before.
     */
    @Export
    public static boolean open(String url, Context context) {
        if (context == null || !isShareLink(url)) return false;
        // A relative link (/r/<sub>/s/<code>) is Reddit's, so the router and rif's fallback get it in full.
        String link = url.startsWith("/") ? "https://www.reddit.com" + url : url;
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(link)).setClassName(context, ROUTER);
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        return true;
    }

    /**
     * Called by the activities that take links from other apps, {@code MainActivity} and {@code
     * UserPathDummyActivity}, before they open the intent's link. Returns true when it handed the link over and
     * finished the activity.
     */
    @Export
    public static boolean forward(Activity activity) {
        Intent intent = activity.getIntent();
        if (intent == null || intent.getBooleanExtra(UNRESOLVED, false)) return false;
        Uri data = intent.getData();
        if (data == null || !isShareLink(data.toString())) return false;
        activity.startActivity(new Intent(Intent.ACTION_VIEW, data).setClassName(activity, ROUTER));
        activity.finish();
        return true;
    }

    /**
     * Called by {@code RedditMailClickDummyActivity} after {@code super.onCreate}, with rif's own User-Agent. Returns
     * true when it is resolving a share link: the activity then stays open, and opens the result in a new copy of
     * itself before it finishes.
     */
    @Export
    public static boolean resolve(Activity activity, String stockUserAgent) {
        Intent intent = activity.getIntent();
        Uri data = intent == null ? null : intent.getData();
        if (data == null || !isShareLink(data.toString())) return false;
        String url = data.toString();
        // The one rif sends Reddit: Spoof client's, or rif's own without it.
        String userAgent = RedditUserAgent.orElse(stockUserAgent);
        Waiter waiter = new Waiter(activity);
        activity.getApplication().registerActivityLifecycleCallbacks(waiter);
        new Thread(() -> {
            String target = null;
            try {
                target = app.edbfi.behaviour.reddit.links.ShareLinks.resolve(url, request -> get(request, userAgent));
            } catch (Exception error) {
                Log.w(TAG, "Could not resolve " + url, error);
            }
            String resolved = target;
            new Handler(Looper.getMainLooper()).post(() -> waiter.whenResumed(() -> finish(activity, url, resolved)));
        }, "edbfi-share-link").start();
        return true;
    }

    /**
     * Holds the result until the resolving activity is in the foreground. Should the user leave rif while the redirect
     * loads, Android may block the start, losing the link, or let it pull rif back over what the user went to; the
     * result opens when they come back instead.
     */
    private static final class Waiter implements Application.ActivityLifecycleCallbacks {
        private final Activity activity;
        private boolean resumed;
        private Runnable pending;

        Waiter(Activity activity) {
            this.activity = activity;
        }

        void whenResumed(Runnable action) {
            if (resumed) {
                action.run();
            } else {
                pending = action;
            }
        }

        @Override
        public void onActivityResumed(Activity resumedActivity) {
            if (resumedActivity != activity) return;
            resumed = true;
            Runnable action = pending;
            pending = null;
            if (action != null) action.run();
        }

        @Override
        public void onActivityPaused(Activity pausedActivity) {
            if (pausedActivity == activity) resumed = false;
        }

        @Override
        public void onActivityDestroyed(Activity destroyedActivity) {
            if (destroyedActivity != activity) return;
            pending = null;
            activity.getApplication().unregisterActivityLifecycleCallbacks(this);
        }

        @Override
        public void onActivityCreated(Activity created, Bundle state) {}

        @Override
        public void onActivityStarted(Activity started) {}

        @Override
        public void onActivityStopped(Activity stopped) {}

        @Override
        public void onActivitySaveInstanceState(Activity saving, Bundle state) {}
    }

    private static void finish(Activity activity, String url, String target) {
        // The user backed out, or the activity was recreated and resolves again.
        if (activity.isFinishing() || activity.isDestroyed()) return;
        Intent intent;
        if (target != null) {
            intent = new Intent(Intent.ACTION_VIEW, Uri.parse(target)).setClassName(activity, ROUTER);
        } else {
            Log.w(TAG, "No post for " + url);
            Toast.makeText(activity, "Could not open the share link", Toast.LENGTH_SHORT).show();
            // rif's own handling: its browser.
            intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url)).setClassName(activity, MAIN).putExtra(UNRESOLVED, true);
        }
        activity.startActivity(intent);
        activity.finish();
    }

    private static boolean isShareLink(String url) {
        return app.edbfi.behaviour.reddit.links.ShareLinks.isShareLink(url);
    }

    /**
     * One GET of the share link with rif's Reddit User-Agent, through the system's proxy, without following the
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
}
