// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import android.util.Log;
import app.edbfi.behaviour.imgur.api.ImgurAlbums;
import app.edbfi.behaviour.imgur.api.ImgurLinks;
import app.edbfi.behaviour.net.http.Http;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Answers Sync's Imgur requests from Imgur's own API, on Volley's network threads. Sync loads albums and single images
 * through its developer's mirror, {@code images.syncforreddit.com}, which no longer exists, and uploads through a
 * RapidAPI proxy that refuses its key (401). Its parsers already read the API's shapes.
 */
public final class ImgurAnswer {
    private static final String MIRROR = "https://images.syncforreddit.com/";
    private static final String ALBUM_MIRROR = MIRROR + "a/";
    private static final String IMAGE_MIRROR = MIRROR + "image/";
    private static final String UPLOAD = "https://imgur-apiv3.p.rapidapi.com/3/image";
    // Before each upload Sync asks its developer's GitHub repository whether uploads are on. Anything but
    // {"enabled":true}, a failed request or a deleted file included, cancels the upload.
    private static final String UPLOAD_SWITCH =
            "https://raw.githubusercontent.com/laurencedawson/reddit-sync-development/master/api/upload.json";
    private static final byte[] UPLOAD_ON = "{\"enabled\":true}".getBytes(StandardCharsets.UTF_8);
    /** The most of an answer Sync gets, which it read without a limit: as much as of a Reddit page. */
    private static final int MAX_REPLY_BYTES = 16 * 1024 * 1024;
    // An upload sends the whole image, and Imgur answers once it has processed it.
    private static final int UPLOAD_TIMEOUT_MS = 60_000;
    // An hour, as the app caches its own gallery answers. Without it the app would store an answer already expired: it
    // would ask again on every open and forget the album page it was on.
    private static final String KEPT = "max-age=3600";
    // Sync caches every upload's answer under the same key: never let one answer the next.
    private static final String NOT_KEPT = "no-store";

    private ImgurAnswer() {}

    static boolean handles(String url) {
        return url != null
                && (url.startsWith(ALBUM_MIRROR) || url.startsWith(IMAGE_MIRROR) || url.startsWith(UPLOAD)
                        || url.equals(UPLOAD_SWITCH));
    }

    /**
     * The answer to one of Sync's Imgur requests, or null for any other request, which Volley then sends itself. Never
     * null for an Imgur request: Sync's own go to hosts that no longer answer, and would send its old Imgur keys. A
     * failure becomes an error response, which Sync reports as a failed load or upload.
     */
    public static NetworkResponse answer(Request<?> request, String clientId, SyncHttp.Client client) {
        String url = request.getUrl();
        if (!handles(url)) return null;
        // Sync cancels the call its request has at that moment, which may have been the one before this.
        Http.Transport transport = new SyncHttp(client, call -> {
            request.setCall(call);
            if (request.isCanceled()) call.cancel();
        });
        try {
            if (url.equals(UPLOAD_SWITCH)) return response(UPLOAD_ON, NOT_KEPT);
            if (url.startsWith(UPLOAD)) return response(upload(request, clientId, transport), NOT_KEPT);
            return response(load(url, ImgurAlbums.over(transport, clientId, Answers.TIMEOUT_MS, MAX_REPLY_BYTES)), KEPT);
        } catch (Exception error) {
            if (!request.isCanceled()) Log.w(Answers.TAG, "Imgur request failed: " + url, error);
            return Answers.failure();
        }
    }

    private static NetworkResponse response(byte[] body, String cacheControl) {
        Map<String, String> headers = Answers.jsonHeaders();
        headers.put("Cache-Control", cacheControl);
        return new NetworkResponse(200, body, headers, false, 0);
    }

    private static byte[] upload(Request<?> request, String clientId, Http.Transport transport) throws Exception {
        byte[] form = request.getBody();
        if (form == null) throw new IllegalArgumentException("Upload without a body");
        Map<String, String> headers = ImgurAlbums.headers(clientId);
        headers.put("Content-Type", request.getBodyContentType());
        Http.Reply reply = transport.send("POST", ImgurAlbums.API + "image", headers, form, UPLOAD_TIMEOUT_MS, MAX_REPLY_BYTES);
        if (reply.status != 200) throw new IllegalStateException("Imgur answered " + reply.status + " for an upload");
        return reply.body;
    }

    /** The image or album one of Sync's mirror URLs names. */
    static byte[] load(String url, ImgurAlbums.Api api) throws Exception {
        String id = mirrorId(url);
        if (id == null) throw new IllegalArgumentException("Unexpected Imgur URL: " + url);
        return url.startsWith(IMAGE_MIRROR) ? ImgurAlbums.image(id, api) : ImgurAlbums.album(id, api);
    }

    /** The ID at the end of Sync's mirror URL, {@code …/a/<hash>/<id>}, or null. Imgur IDs are case-sensitive. */
    static String mirrorId(String url) {
        if (url == null || !url.startsWith(MIRROR)) return null;
        String id = url.substring(url.lastIndexOf('/') + 1);
        return ImgurLinks.isId(id) ? id : null;
    }
}
