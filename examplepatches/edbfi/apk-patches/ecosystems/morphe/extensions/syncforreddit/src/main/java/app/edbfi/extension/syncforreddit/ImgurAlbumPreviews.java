// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.runtime.net.http.Http;
import app.edbfi.runtime.syncforreddit.imageserver.RecentFailures;
import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Runs in the app's image client, after its own interceptor, while Fix Imgur is on. The app loads an Imgur album's
 * preview from its developer's image server, which refuses it (401). The preview becomes the thumbnail of the album's
 * cover, from Imgur ({@link Imgur#albumPreview}).
 */
final class ImgurAlbumPreviews implements Interceptor {
    private final Imgur.Api imgur;
    private final RecentFailures failed = new RecentFailures();

    ImgurAlbumPreviews(Imgur.Api imgur) {
        this.imgur = imgur;
    }

    /** Throws only IOException: anything else thrown here would crash the app on OkHttp's thread. */
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String url = request.url().toString();
        if (!Imgur.isAlbumPreview(url)) return chain.proceed(request);
        if (failed.has(url)) throw new IOException("Imgur album preview failed recently: " + url);
        try {
            String image = Imgur.albumPreview(url, imgur);
            // The app's interceptor set the User-Agent it sends Reddit; Imgur gets the system's own.
            Response response = chain.proceed(request.newBuilder().url(image).header("User-Agent", Http.systemUserAgent()).build());
            // Glide fails on any other answer: don't ask Imgur again each time the preview scrolls into view.
            if (response.code() / 100 != 2) failed.add(url);
            return response;
        } catch (IOException lost) {
            // A lost connection is tried again when the preview next shows.
            throw lost;
        } catch (Exception answer) {
            // Imgur's answer: no album or cover, a malformed or too large reply, a bad ID, an image OkHttp refuses.
            failed.add(url);
            throw new IOException("Imgur album preview failed: " + url, answer);
        }
    }
}
