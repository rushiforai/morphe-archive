package app.variablenine.archive.net;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Sits in front of everything the Reddit app sends and looks for two requests: the
 * one that loads the Posts tab of a profile and the one that loads its Comments tab.
 * Everything else passes through after a single look at one header. (Once a post from
 * the archive has been put into a list, a third request is looked at as well: see
 * {@link Hydration}.)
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
            return Profile.load(chain, request, operation);
        }
        if ("PostsByIds".equals(operation) && Hydration.any()) return Hydration.guard(chain, request);
        return chain.proceed(request);
    }
}
