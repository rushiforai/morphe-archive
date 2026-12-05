// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.imageserver;

import app.reseam.runtime.Export;
import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * The last of what patches add to Sync's image client. Sync loads some previews from its developer's image server,
 * {@code https://ap.syncforreddit.com/image?url=<link>}, which refuses links it hasn't cached (401). Fix Tenor previews
 * and website previews answer theirs before this; any other image server link fails here on the phone, so nothing
 * sends the links people scroll past to that server. The failure costs nothing to repeat, so nothing remembers it.
 */
public final class ImageServer implements Interceptor {
    static final String PREFIX = "https://ap.syncforreddit.com/image?url=";

    private ImageServer() {}

    /** Adds this to Sync's image client as it is built, after every other part. */
    @Export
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
