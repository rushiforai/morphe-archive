package app.variablenine.archive.net;

import java.io.IOException;

import app.variablenine.archive.core.Features;
import app.variablenine.archive.core.Switches;
import app.variablenine.archive.core.Switches.Switch;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Sits in front of everything the Reddit app sends and looks for a few requests: the
 * two that load the Posts and the Comments tab of a profile, and the two that load the
 * comments of a post. Each pair belongs to one patch, and is passed through untouched
 * unless that patch was applied ({@link Features}) and what it does there was not
 * switched off ({@link Switches}). Everything else passes through
 * after a single look at one header. (Once a post from the archive has been put into a
 * list, one more request is looked at as well: see {@link Hydration}.)
 *
 * <p>It is the first interceptor of every client the app builds. It has to be the
 * first: the app's last one hands the request to another network library and never
 * calls the ones behind it, and the ones in between add the signed-in person's token.
 * Being first also means the answer has been unpacked and checked by all of the app's
 * own code before it gets here.</p>
 */
public final class ArchiveInterceptor implements Interceptor {

    /** One for all clients. A client that is built from another one copies its interceptors. */
    static final ArchiveInterceptor INSTANCE = new ArchiveInterceptor();

    private ArchiveInterceptor() {
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String operation;
        try {
            // Set by the app's GraphQL code on each of its requests, and on no other.
            operation = request.header("X-APOLLO-OPERATION-NAME");
        } catch (Throwable t) {
            operation = null;
        }
        // Spelled out here so that a request that is not ours loads none of our classes.
        if ("SubmittedComments".equals(operation) || "SubmittedPostsFeedSdui".equals(operation)) {
            return Features.profile() ? Profile.load(chain, request, operation) : chain.proceed(request);
        }
        if ("UserProfileDetails".equals(operation)) {
            return Features.profile() && Switches.on(Switch.PROFILE_MARK) ? ProfileHead.load(chain, request)
                    : chain.proceed(request);
        }
        if ("SubredditFeedSdui".equals(operation)) {
            return Features.community() ? Profile.load(chain, request, operation) : chain.proceed(request);
        }
        if ("PostsByIds".equals(operation)) {
            // Asked about one post alone, it is the page of that post that asks.
            if (Features.thread() && Switches.any(Switch.POST_TEXT, Switch.EDITS, Switch.NAMES)
                    && PostPage.alone(request)) {
                return PostPage.load(chain, request, operation);
            }
            return Hydration.any() ? Hydration.guard(chain, request) : chain.proceed(request);
        }
        if ("PostComments".equals(operation) || "GetCommentByIdWithChildren".equals(operation)) {
            return Features.thread()
                    && Switches.any(Switch.COMMENTS, Switch.UNLISTED, Switch.EDITS, Switch.NAMES)
                    ? PostPage.load(chain, request, operation) : chain.proceed(request);
        }
        return chain.proceed(request);
    }
}
