// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.imgur.api;

import app.edbfi.behaviour.net.http.Http;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Albums and album covers from Imgur's API. Single images posted to Imgur's gallery have gallery links, which the apps
 * open as albums: a missing album is looked up as an image.
 */
public final class ImgurAlbums {
    public static final String API = "https://api.imgur.com/3/";
    private static final int MAX_REPLY_BYTES = 2 * 1024 * 1024;

    /** Imgur's API, {@link #API} and the path, sent the client ID; a fake in tests. */
    public interface Api {
        /** Imgur's reply, whatever its status. Throws only when there is none, such as for a lost connection. */
        Http.Reply get(String path) throws IOException;
    }

    private ImgurAlbums() {}

    /**
     * Imgur's API over {@code transport}, waiting {@code timeoutMs} to connect and for each read. Too large an answer is
     * Imgur's, so no IOException.
     */
    public static Api over(Http.Transport transport, String clientId, int timeoutMs) {
        return path -> Http.answer(transport, "GET", API + path, headers(clientId), false, timeoutMs, MAX_REPLY_BYTES);
    }

    /** What Imgur's API is sent: the client ID and the system's own User-Agent, never the one the apps send Reddit. */
    public static Map<String, String> headers(String clientId) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Client-ID " + clientId);
        headers.put("Accept", "application/json");
        headers.put("User-Agent", Http.systemUserAgent());
        return headers;
    }

    /**
     * The album's response, {@code {"data":{album}}}, or an album holding only the image of that ID. Throws
     * IllegalStateException when Imgur refuses or has neither, and JSONException for an image it can't use.
     */
    public static byte[] album(String id, Api api) throws IOException, JSONException {
        checkId(id);
        Http.Reply album = api.get("album/" + id);
        if (album.status == 200) return album.body;
        if (album.status != 404) throw new IllegalStateException("Imgur answered " + album.status + " for album " + id);
        Http.Reply image = api.get("image/" + id);
        if (image.status != 200) throw new IllegalStateException("Imgur answered " + image.status + " for image " + id);
        return albumOf(image.body);
    }

    /**
     * The ID of the album's cover image, else of its first image with a valid ID, else of the image of that ID. Throws
     * IllegalStateException when there is none or Imgur refuses, and JSONException for a reply it can't read.
     */
    public static String cover(String id, Api api) throws IOException, JSONException {
        checkId(id);
        Http.Reply album = api.get("album/" + id);
        if (album.status == 200) {
            JSONObject data = data(album.body);
            Object cover = data.opt("cover");
            if (cover instanceof String && ImgurLinks.isId((String) cover)) return (String) cover;
            JSONArray images = data.optJSONArray("images");
            for (int i = 0; images != null && i < images.length(); i++) {
                JSONObject image = images.optJSONObject(i);
                Object imageId = image == null ? null : image.opt("id");
                if (imageId instanceof String && ImgurLinks.isId((String) imageId)) return (String) imageId;
            }
            throw new IllegalStateException("Imgur album " + id + " has no images");
        }
        if (album.status != 404) throw new IllegalStateException("Imgur answered " + album.status + " for album " + id);
        // Check the image exists: Imgur answers a missing image's thumbnail with its "removed" picture, not an error.
        Http.Reply image = api.get("image/" + id);
        if (image.status != 200) throw new IllegalStateException("Imgur answered " + image.status + " for image " + id);
        Object imageId = data(image.body).opt("id");
        if (imageId instanceof String && ImgurLinks.isId((String) imageId)) return (String) imageId;
        throw new IllegalStateException("Imgur image " + id + " has no ID");
    }

    /**
     * An image response, {@code {"data":{image}}}, as an album response holding only that image. rif's viewer keys the
     * album by its ID and crashes without one, so it gets the image's. Throws JSONException for an image without a
     * valid ID.
     */
    public static byte[] albumOf(byte[] imageResponse) throws JSONException {
        JSONObject image = data(imageResponse);
        Object id = image.opt("id");
        if (!(id instanceof String) || !ImgurLinks.isId((String) id)) throw new JSONException("Imgur image without an ID");
        JSONObject album = new JSONObject().put("id", id).put("cover", id);
        for (String key : new String[] {"datetime", "nsfw", "account_url"}) {
            if (image.has(key)) album.put(key, image.get(key));
        }
        album.put("images", new JSONArray().put(image));
        return new JSONObject().put("data", album).toString().getBytes(StandardCharsets.UTF_8);
    }

    /** The image's thumbnail of this size: Imgur's one-letter suffix, such as {@code m} (320 px) or {@code l} (640). */
    public static String thumbnail(String id, String size) {
        checkId(id);
        if (size == null || !size.matches("[sbtmlh]")) throw new IllegalArgumentException("No thumbnail size " + size);
        return "https://i.imgur.com/" + id + size + ".jpg";
    }

    private static void checkId(String id) {
        if (!ImgurLinks.isId(id)) throw new IllegalArgumentException("Not an Imgur ID: " + id);
    }

    private static JSONObject data(byte[] response) throws JSONException {
        if (response == null) throw new JSONException("No reply");
        return new JSONObject(new String(response, StandardCharsets.UTF_8)).getJSONObject("data");
    }
}
