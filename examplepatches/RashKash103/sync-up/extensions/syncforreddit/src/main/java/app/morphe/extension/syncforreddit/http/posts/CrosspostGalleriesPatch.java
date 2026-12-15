package app.morphe.extension.syncforreddit.http.posts;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Iterator;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.PatchedditInterceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Draws a crosspost of a gallery as the gallery, rather than as a link with no picture.
 *
 * <p><b>Reddit gives a crosspost none of the gallery.</b> Its own `url` points at the original's
 * `reddit.com/gallery/<id>`, its `thumbnail` is `default`, and it carries no `gallery_data`,
 * `media_metadata` or `preview`: all of that is only in the copy of the original under
 * `crosspost_parent_list`.
 *
 * <p><b>Sync reads that copy only to ask whether it is a gallery.</b> `PostParserHelper` (`Lc9/c;`)
 * reads the original's `is_gallery` first and, where it is true, writes the row as an album
 * pointing at the original's thread and skips everything else, picture included. Its ordinary
 * gallery path, taken where the post's own `is_gallery` is true, reads the first picture out of
 * `gallery_data` and `media_metadata` and draws it. So the gallery is copied onto the crosspost,
 * and the copy's `is_gallery` is answered false so that Sync takes the ordinary path.
 *
 * <p>The ordinary path then points the row at the crosspost's own thread, and opening it asks for
 * that thread, which passes through here as well and so carries the gallery too. Where the
 * crosspost was itself a gallery, nothing is changed.
 *
 * @noinspection unused
 */
public class CrosspostGalleriesPatch extends PatchedditInterceptor {
    private static final String PARENTS = "crosspost_parent_list";
    private static final String IS_GALLERY = "is_gallery";
    private static final String GALLERY = "gallery_data";
    private static final String METADATA = "media_metadata";

    /** A listing nests posts a few levels down and a thread's replies further; none reach this. */
    private static final int DEEP_ENOUGH = 64;

    @Override
    public boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    @NonNull
    @Override
    protected Response doIntercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if (!request.url().host().endsWith("reddit.com")) {
            return chain.proceed(request);
        }

        Response response = chain.proceed(request);
        if (!response.isSuccessful() || response.body() == null) {
            return response;
        }
        MediaType contentType = response.body().contentType();
        if (contentType != null && !"text".equals(contentType.type())
                && !contentType.subtype().contains("json")) {
            return response;
        }

        String original = response.body().string();
        response.close();

        // Asked of the whole answer first: most hold no crosspost, and parsing a listing only to
        // write it out again unchanged costs for nothing.
        if (!original.contains(PARENTS)) {
            return rebuilt(response, request, contentType, original);
        }
        try {
            String rewritten = written(original);
            return rebuilt(response, request, contentType,
                    rewritten != null ? rewritten : original);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "Could not fill in a crossposted gallery: " + ex);
            return rebuilt(response, request, contentType, original);
        }
    }

    /** @return The rewritten answer, or null where nothing in it was a crossposted gallery. */
    @Nullable
    static String written(String body) throws JSONException {
        if (body.isEmpty()) {
            return null;
        }
        if (body.charAt(0) == '[') {
            JSONArray listings = new JSONArray(body);
            return walk(listings, 0) ? listings.toString() : null;
        }
        if (body.charAt(0) == '{') {
            JSONObject listing = new JSONObject(body);
            return walk(listing, 0) ? listing.toString() : null;
        }
        return null;
    }

    private static boolean walk(Object node, int depth) throws JSONException {
        if (depth > DEEP_ENOUGH) {
            return false;
        }
        boolean changed = false;
        if (node instanceof JSONArray) {
            JSONArray items = (JSONArray) node;
            for (int i = 0; i < items.length(); i++) {
                changed |= walk(items.opt(i), depth + 1);
            }
            return changed;
        }
        if (!(node instanceof JSONObject)) {
            return false;
        }
        JSONObject object = (JSONObject) node;
        changed |= fill(object);

        for (Iterator<String> names = object.keys(); names.hasNext(); ) {
            String name = names.next();
            if (PARENTS.equals(name)) {
                // The original as Reddit sent it, which is the source and not a post to fill.
                continue;
            }
            Object value = object.opt(name);
            if (value instanceof JSONObject || value instanceof JSONArray) {
                changed |= walk(value, depth + 1);
            }
        }
        return changed;
    }

    /** Gives a crosspost of a gallery the gallery, where it has none of its own. */
    static boolean fill(JSONObject post) throws JSONException {
        JSONArray parents = post.optJSONArray(PARENTS);
        if (parents == null || parents.length() == 0) {
            return false;
        }
        JSONObject parent = parents.optJSONObject(0);
        if (parent == null || !parent.optBoolean(IS_GALLERY)) {
            return false;
        }
        if (post.optJSONObject(GALLERY) != null) {
            return false;
        }
        JSONObject gallery = parent.optJSONObject(GALLERY);
        JSONObject metadata = parent.optJSONObject(METADATA);
        if (!drawable(gallery, metadata)) {
            // Sync reads the first picture with getters that throw, so a gallery missing any of
            // it is left as Sync would have drawn it rather than taking the row down.
            return false;
        }
        post.put(GALLERY, gallery);
        post.put(METADATA, metadata);
        post.put(IS_GALLERY, true);
        parent.put(IS_GALLERY, false);

        // The small square some views draw beside the title, which Reddit wrote as `default`.
        String thumbnail = parent.optString("thumbnail", "");
        if (thumbnail.startsWith("http") && !post.optString("thumbnail", "").startsWith("http")) {
            post.put("thumbnail", thumbnail);
            post.put("thumbnail_width", parent.opt("thumbnail_width"));
            post.put("thumbnail_height", parent.opt("thumbnail_height"));
        }
        return true;
    }

    /** Whether the first picture is there in the shape Sync reads it. */
    private static boolean drawable(@Nullable JSONObject gallery, @Nullable JSONObject metadata) {
        if (gallery == null || metadata == null) {
            return false;
        }
        JSONArray items = gallery.optJSONArray("items");
        JSONObject first = items == null ? null : items.optJSONObject(0);
        String id = first == null ? null : first.optString("media_id", null);
        JSONObject picture = id == null ? null : metadata.optJSONObject(id);
        JSONArray sizes = picture == null ? null : picture.optJSONArray("p");
        if (sizes == null || sizes.length() == 0) {
            return false;
        }
        JSONObject largest = sizes.optJSONObject(sizes.length() - 1);
        return largest != null && largest.has("u") && largest.has("x") && largest.has("y");
    }

    private static Response rebuilt(Response response, Request request, MediaType contentType,
                                    String body) {
        return response.newBuilder()
                .request(request)
                .body(ResponseBody.create(body, contentType))
                .build();
    }
}
