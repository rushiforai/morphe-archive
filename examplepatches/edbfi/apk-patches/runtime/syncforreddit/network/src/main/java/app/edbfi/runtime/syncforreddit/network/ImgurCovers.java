// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import app.edbfi.behaviour.imgur.api.ImgurAlbums;
import app.edbfi.behaviour.imgur.api.ImgurLinks;
import app.edbfi.runtime.net.http.Http;
import app.edbfi.runtime.syncforreddit.imageserver.ImageServer;
import app.edbfi.runtime.syncforreddit.imageserver.RecentFailures;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONObject;

/**
 * Imgur album covers. Runs in Sync's image client, after its own interceptor. Sync loads an album's preview from its
 * developer's image server, {@code …?url=imgur-album-<id>}, which refuses it (401). The preview becomes the thumbnail of
 * the album's cover, from Imgur, through the rest of the image client, so Sync's DNS setting and Glide's cancelling apply.
 */
public final class ImgurCovers implements Interceptor {
    private static final String PREVIEW = ImageServer.PREFIX + "imgur-album-";
    // The cover an earlier Reseam bundle gave posts. Sync keeps a post's thumbnail URL in its database.
    private static final String SAVED_COVER = "https://imgur.com/a/";

    // Glide's few threads wait for a cover, up to two requests each: a hanging Imgur must not hold other images up.
    private static final int API_TIMEOUT_S = 4;

    private final String clientId;
    private final RecentFailures failed = new RecentFailures();

    ImgurCovers(String clientId) {
        this.clientId = clientId;
    }

    /** Adds album covers to Sync's image client as it is built, asked for with this Imgur client ID. */
    public static void addTo(OkHttpClient.Builder builder, String clientId) {
        builder.addInterceptor(new ImgurCovers(clientId));
    }

    /**
     * The thumbnail URL of a post that links an Imgur album and got no thumbnail from Reddit: the album's preview, as
     * Sync asks for one in comments. Null for any other post, whose thumbnail Sync reads itself. A post marked NSFW or
     * spoiler never gets one.
     */
    public static String postThumbnail(JSONObject post) {
        if (post == null || post.optBoolean("over_18") || post.optBoolean("spoiler")) return null;
        String thumbnail = post.optString("thumbnail");
        if (!thumbnail.isEmpty() && !thumbnail.equals("default")) return null;
        String url = post.optString("url");
        String album = ImgurLinks.isPage(url) ? ImgurLinks.albumIdOrNull(url) : null;
        return album == null ? null : PREVIEW + album;
    }

    /** The album ID, not checked, of a preview's or a saved cover's URL, or null for any other URL. */
    static String album(String url) {
        for (String prefix : new String[] {PREVIEW, SAVED_COVER}) {
            if (url.startsWith(prefix)) return url.substring(prefix.length());
        }
        return null;
    }

    /** Throws only IOException: anything else thrown here would crash Sync on OkHttp's thread. */
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String url = request.url().toString();
        String album = album(url);
        if (album == null) return chain.proceed(request);
        if (failed.has(url)) throw new IOException("Imgur album preview failed recently: " + url);
        try {
            // Glide caches the thumbnail under the preview's URL, so each album is looked up once.
            String image = ImgurAlbums.thumbnail(ImgurAlbums.cover(album, path -> ask(chain, path)), "m");
            // Sync's interceptor set the User-Agent it sends Reddit; Imgur gets the system's own.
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

    /** One request to Imgur's API. Too large an answer is Imgur's, not a lost connection. */
    private ImgurAlbums.Reply ask(Chain chain, String path) throws IOException {
        Chain api = chain.withConnectTimeout(API_TIMEOUT_S, TimeUnit.SECONDS).withReadTimeout(API_TIMEOUT_S, TimeUnit.SECONDS);
        try (Response response = api.proceed(ImgurAnswer.request(path, clientId).build())) {
            return new ImgurAlbums.Reply(response.code(),
                    Http.read(response.body().byteStream(), ImgurAlbums.MAX_REPLY_BYTES));
        } catch (Http.TooLarge tooLarge) {
            throw new IllegalStateException(tooLarge);
        }
    }
}
