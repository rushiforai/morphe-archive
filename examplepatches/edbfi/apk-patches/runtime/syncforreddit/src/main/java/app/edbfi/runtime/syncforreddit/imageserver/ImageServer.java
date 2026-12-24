// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.imageserver;

import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * The last of what patches add to Sync's image client. Sync loads some previews from its developer's image server,
 * {@code https://ap.syncforreddit.com/image?url=<link>}, which refuses links it hasn't cached (401). The parts patches
 * add before this answer theirs; any other image server link fails here on the phone, so nothing sends the links people
 * scroll past to that server. Failing here costs nothing to repeat, so nothing here remembers it.
 */
public final class ImageServer implements Interceptor {
    /** The start of every link Sync sends its image server. */
    public static final String PREFIX = "https://ap.syncforreddit.com/image?url=";

    private ImageServer() {}

    /** Adds this to Sync's image client as it is built, after every other part. */
    public static void addTo(OkHttpClient.Builder builder) {
        builder.addInterceptor(new ImageServer());
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String url = request.url().toString();
        if (url.startsWith(PREFIX)) throw new IOException("Sync's image server is gone: " + url);
        return chain.proceed(request);
    }
}
