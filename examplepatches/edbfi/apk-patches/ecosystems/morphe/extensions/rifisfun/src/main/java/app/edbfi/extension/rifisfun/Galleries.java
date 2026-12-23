// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import app.edbfi.behaviour.reddit.api.PostPage;
import app.edbfi.behaviour.reddit.media.GalleryListing;
import app.edbfi.behaviour.reddit.media.GalleryRepair;
import app.edbfi.runtime.net.http.Http;
import app.edbfi.runtime.reddit.api.RedditApi;
import app.edbfi.runtime.reddit.media.ImageProbe;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * Answers the app's requests for one post from {@code /api/info.json?id=t3_<post>}, which Reddit refuses (403) for
 * every id, from the post's page {@code /comments/<post>.json?limit=1}, whose first element is the same listing. The
 * gallery viewer asks this way, and so does the inline v.redd.it player; so do the comment page's post refresh and
 * the reply screen's lock check for a post, which carry on without it when it fails.
 *
 * <p>In the gallery viewer, images Reddit marks as failed are repaired by {@link GalleryRepair}. The others never read
 * the images, so they don't wait for its requests. rif parses each answer once, so the probe remembers nothing.
 */
public final class Galleries {
    static final RequestHook.Handler HANDLER = new Handler();
    private static final ImageProbe PROBE = new ImageProbe(App.TIMEOUT_MS, false);

    private Galleries() {}

    /** Turned on by the "Fix galleries" patch. */
    public static boolean isEnabled() {
        return false;
    }

    /** The app's class that sends the gallery viewer's request, which R8 renamed: the patch puts its name here. */
    public static String viewerRequest() {
        return "";
    }

    private static final class Handler extends RequestHook.Handler {
        @Override
        protected boolean isOn() {
            return isEnabled();
        }

        @Override
        protected boolean handles(RequestHook.Request request) {
            return request.appUrl != null && request.appUrl.contains("/api/info") && PostPage.postId(request.appUrl) != null;
        }

        @Override
        protected void rewrite(RequestHook.Request request) throws Exception {
            request.url = PostPage.pageUrl(request.appUrl, PostPage.postId(request.appUrl));
        }

        @Override
        protected InputStream response(RequestHook.Request request, InputStream body) throws Exception {
            byte[] page = Http.read(body, RedditApi.MAX_BYTES);
            GalleryRepair.Probe probe = request.isSentBy(viewerRequest()) ? PROBE.lookup() : null;
            return new ByteArrayInputStream(GalleryListing.read(page, PostPage.postId(request.appUrl), probe));
        }
    }
}
