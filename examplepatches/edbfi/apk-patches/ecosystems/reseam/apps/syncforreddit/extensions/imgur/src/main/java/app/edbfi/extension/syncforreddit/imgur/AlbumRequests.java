// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.imgur;

import app.edbfi.behaviour.imgur.api.ImgurAlbums;
import app.edbfi.behaviour.imgur.api.ImgurCache;
import app.edbfi.behaviour.imgur.api.ImgurLinks;
import app.reseam.runtime.Export;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONException;

public final class AlbumRequests {
    private static final String API = "https://api.imgur.com/3/";
    // Sync's developer's mirror of Imgur's API, which no longer exists: …/a/<hash>/<id> and …/image/<hash>/<id>.
    private static final String MIRROR = "https://images.syncforreddit.com/";
    private static final Pattern ALBUM = Pattern.compile("/3/album/([A-Za-z0-9]+)");
    private static final int MAX_IMAGE_METADATA = 2 * 1024 * 1024;

    private AlbumRequests() {}

    /**
     * Imgur's API URL for the app's mirror URL of an album or image. Any other URL, or one without an ID, is returned
     * as it was.
     */
    @Export
    public static String apiUrl(String mirrorUrl) {
        if (mirrorUrl == null) return null;
        String kind = mirrorUrl.startsWith(MIRROR + "a/") ? "album/"
                : mirrorUrl.startsWith(MIRROR + "image/") ? "image/" : null;
        String id = mirrorUrl.substring(mirrorUrl.lastIndexOf('/') + 1);
        return kind != null && ImgurLinks.isId(id) ? API + kind + id : mirrorUrl;
    }

    @Export
    public static OkHttpClient forMetadata(OkHttpClient client) {
        OkHttpClient.Builder builder = client.newBuilder();
        builder.interceptors().add(0, AlbumRequests::read);
        return builder.build();
    }

    private static Response read(Interceptor.Chain chain) throws IOException {
        Request request = chain.request();
        Response response = chain.proceed(request);
        HttpUrl url = request.url();
        if (!url.isHttps() || !"api.imgur.com".equals(url.host()) || url.port() != 443
                || !request.method().equals("GET") || !url.equals(response.request().url())) {
            return response;
        }
        Matcher album = ALBUM.matcher(url.encodedPath());
        if (response.code() == 404 && album.matches()) {
            // Without the image either, the app gets the album's answer, cached by the same rule.
            ResponseBody albumBody;
            try {
                albumBody = response.peekBody(MAX_IMAGE_METADATA);
            } finally {
                response.close();
            }
            Request imageRequest = request.newBuilder()
                    .url(url.newBuilder().encodedPath("/3/image/" + album.group(1)).build())
                    .removeHeader("If-None-Match").removeHeader("If-Modified-Since").build();
            Response image = chain.proceed(imageRequest);
            if (image.code() != 200) {
                image.close();
                response = response.newBuilder().body(albumBody).build();
            } else {
                response = albumOfImage(request, image);
            }
        }
        // One Cache-Control field, which Sync's Volley cache reads as all of Imgur's meant.
        String policy = ImgurCache.cacheControl(response.code(), response.headers("Cache-Control"),
                response.headers("Pragma"), response.header("Expires") != null);
        return policy == null ? response : response.newBuilder().header("Cache-Control", policy).build();
    }

    /** The image's answer as an album of one, under the album request. Closes the image's answer. */
    private static Response albumOfImage(Request request, Response image) throws IOException {
        try (image; ResponseBody body = image.peekBody(MAX_IMAGE_METADATA + 1L)) {
            if (body.contentLength() > MAX_IMAGE_METADATA) throw new IOException("Imgur image metadata too large");
            byte[] json = ImgurAlbums.albumOf(body.bytes());
            // The response is cached under the album URL. The image's validators apply to its own URL.
            return image.newBuilder().request(request).removeHeader("ETag").removeHeader("Last-Modified")
                    .removeHeader("Content-Length").removeHeader("Content-Encoding")
                    .body(ResponseBody.create(json, body.contentType())).build();
        } catch (JSONException invalidImage) {
            throw new IOException("Invalid Imgur image metadata", invalidImage);
        }
    }
}
