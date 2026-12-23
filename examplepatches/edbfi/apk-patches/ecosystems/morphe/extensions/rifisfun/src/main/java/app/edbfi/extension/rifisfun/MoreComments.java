// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import app.edbfi.runtime.net.http.Http;
import app.edbfi.runtime.reddit.api.CommentPages;
import app.edbfi.runtime.reddit.api.RedditApi;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;

/**
 * Answers the app's {@code POST /api/morechildren.json}, which Reddit refuses (403), from the comment pages
 * {@code /comments/<post>/_/<comment>.json}, which it still serves; {@link CommentPages} builds the
 * answer.
 *
 * <p>The app's own request becomes a GET of the first wanted comment's page, so it still goes through the app's
 * throttle and rate-limit reading; the other pages are fetched from the reply, with the request's token.
 */
public final class MoreComments {
    static final RequestHook.Handler HANDLER = new RequestHook.Handler() {
        @Override
        protected boolean isOn() {
            return isEnabled();
        }

        @Override
        protected boolean handles(RequestHook.Request request) {
            return MoreComments.handles(request.appUrl);
        }

        @Override
        protected void rewrite(RequestHook.Request request) {
            app.edbfi.behaviour.reddit.api.MoreComments.Wanted wanted =
                    app.edbfi.behaviour.reddit.api.MoreComments.wanted(request.form);
            request.url = app.edbfi.behaviour.reddit.api.MoreComments.pageUrl(origin(request.appUrl), null,
                    wanted.post, wanted.ids.get(0), false, wanted.sort);
            request.sendWithoutForm();
        }

        @Override
        protected InputStream response(final RequestHook.Request request, InputStream body) throws Exception {
            app.edbfi.behaviour.reddit.api.MoreComments.Wanted wanted =
                    app.edbfi.behaviour.reddit.api.MoreComments.wanted(request.form);
            final Thread caller = Thread.currentThread();
            return new ByteArrayInputStream(CommentPages.answer(Http.NETWORK, wanted, origin(request.appUrl),
                    null, Http.read(body, RedditApi.MAX_BYTES), request.headers(),
                    () -> request.isCancelled() || caller.isInterrupted()));
        }
    };

    private static final String PATH = "/api/morechildren";

    private MoreComments() {}

    /** Turned on by the "Fix load more comments" patch. */
    public static boolean isEnabled() {
        return false;
    }

    /** Whether the URL is the endpoint, with or without {@code .json}, on a Reddit API host. Cheap for other URLs. */
    static boolean handles(String url) {
        if (url == null || !url.contains(PATH)) return false;
        try {
            return app.edbfi.behaviour.reddit.api.MoreComments.isEndpoint(new URI(url).getPath())
                    && RequestHook.isRedditApi(url);
        } catch (URISyntaxException error) {
            return false;
        }
    }

    /** The scheme and host of the app's URL, where the comment pages are read with the same token. */
    static String origin(String url) {
        URI uri = URI.create(url);
        return uri.getScheme() + "://" + uri.getHost();
    }
}
