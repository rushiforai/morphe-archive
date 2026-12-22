// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.imgur.api;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Albums and album covers from Imgur's API. Single images posted to Imgur's gallery have gallery links, which the apps
 * open as albums: a missing album is looked up as an image.
 */
public final class ImgurAlbums {
    /** The most an Imgur reply may hold: a transport refuses a larger one, other than with IOException. */
    public static final int MAX_REPLY_BYTES = 2 * 1024 * 1024;

    /** Imgur's API, {@code https://api.imgur.com/3/<path>}, sent the client ID; a fake in tests. */
    public interface Api {
        /** Imgur's reply, whatever its status. Throws only when there is none, such as for a lost connection. */
        Reply get(String path) throws IOException;
    }

    /** A reply's status and body. */
    public static final class Reply {
        public final int status;
        public final byte[] body;

        public Reply(int status, byte[] body) {
            this.status = status;
            this.body = body == null ? new byte[0] : body;
        }
    }

    private ImgurAlbums() {}

    /**
     * The album's response, {@code {"data":{album}}}, or an album holding only the image of that ID. Throws
     * IllegalStateException when Imgur refuses or has neither, and JSONException for an image it can't use.
     */
    public static byte[] album(String id, Api api) throws IOException, JSONException {
        checkId(id);
        Reply album = api.get("album/" + id);
        if (album.status == 200) return album.body;
        if (album.status != 404) throw new IllegalStateException("Imgur answered " + album.status + " for album " + id);
        Reply image = api.get("image/" + id);
        if (image.status != 200) throw new IllegalStateException("Imgur answered " + image.status + " for image " + id);
        return albumOf(image.body);
    }

    /**
     * The ID of the album's cover image, else of its first image with a valid ID, else of the image of that ID. Throws
     * IllegalStateException when there is none or Imgur refuses, and JSONException for a reply it can't read.
     */
    public static String cover(String id, Api api) throws IOException, JSONException {
        checkId(id);
        Reply album = api.get("album/" + id);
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
        Reply image = api.get("image/" + id);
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
