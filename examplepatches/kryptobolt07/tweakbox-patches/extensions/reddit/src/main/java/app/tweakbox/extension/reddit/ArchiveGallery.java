package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ArchiveMedia.*;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

final class ArchiveGallery {
    private ArchiveGallery() {}

    // ---- Galleries --------------------------------------------------------------------------------------------------

    /** Gallery pages in {@code gallery_data} order, skipping failed ones; {@code null} when the post is no gallery. */
    static List<Page> pages(JSONObject post) {
        JSONObject data = post.optJSONObject("gallery_data");
        JSONObject meta = post.optJSONObject("media_metadata");
        JSONArray items = data == null ? null : data.optJSONArray("items");
        if (items == null || meta == null || items.length() == 0) return null;
        List<Page> pages = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject ref = items.optJSONObject(i);
            String id = ref == null ? "" : ref.optString("media_id");
            JSONObject entry = meta.optJSONObject(id);
            Page page = entry == null ? null : page(id, entry, ref);
            if (page != null) pages.add(page);
        }
        return pages.isEmpty() ? null : pages;
    }

    /** A page from a {@code media_metadata} entry; {@code null} for failed, unprocessed or empty entries. */
    static Page page(String id, JSONObject entry, JSONObject ref) {
        if (entry == null || !valid(entry) || "RedditVideo".equals(entry.optString("e"))) return null;
        String mime = text(entry, "m");
        boolean animated = "AnimatedImage".equals(entry.optString("e")) || "image/gif".equals(mime);
        if (mime == null) mime = animated ? "image/gif" : "image/jpeg";
        List<Image> sizes = new ArrayList<>();
        JSONArray previews = entry.optJSONArray("p");
        for (int i = 0; previews != null && i < previews.length(); i++) {
            JSONObject size = previews.optJSONObject(i);
            String link = size == null ? null : url(size.optString("u"));
            if (link != null) sizes.add(new Image(link, size.optInt("x"), size.optInt("y")));
        }
        JSONObject s = entry.optJSONObject("s");
        String still = s == null ? null : url(s.optString("u"));
        if (still != null) sizes.add(new Image(still, s.optInt("x"), s.optInt("y")));
        Image last = sizes.isEmpty() ? null : sizes.get(sizes.size() - 1);
        String full = animated && s != null ? url(s.optString("gif")) : null;
        if (full == null) full = canonicalUrl(id, mime, still);
        if (full == null && last != null) full = last.url;
        if (full == null) return null;
        int width = s != null && s.optInt("x") > 0 ? s.optInt("x") : last == null ? 1 : last.width;
        int height = s != null && s.optInt("y") > 0 ? s.optInt("y") : last == null ? 1 : last.height;
        List<Image> blurred = new ArrayList<>();
        JSONArray obfuscated = entry.optJSONArray("o");
        for (int i = 0; obfuscated != null && i < obfuscated.length(); i++) {
            JSONObject size = obfuscated.optJSONObject(i);
            String link = size == null ? null : url(size.optString("u"));
            if (link != null) blurred.add(new Image(link, size.optInt("x"), size.optInt("y")));
        }
        return new Page(id, mime, animated, new Image(full, width, height), sizes, ref, blurred);
    }

    /** Reddit's own image url, {@code i.redd.it/<id>.<ext>}; only for plain uploaded ids with a known type. */
    private static String canonicalUrl(String id, String mime, String fallback) {
        String ext = mime == null ? null : mime.toLowerCase(Locale.ROOT).replace("image/", "");
        boolean known = "jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext) || "gif".equals(ext)
                || "webp".equals(ext);
        if (known && id != null && id.matches("[A-Za-z0-9]{1,40}")) {
            return "https://i.redd.it/" + id + "." + ext;
        }
        return fallback;
    }

    /** Reddit's {@code ImageAsset}: the full image plus every named size it has, and the obfuscated counterparts. */
    static JSONObject imageAsset(Page page) throws JSONException {
        JSONObject asset = new JSONObject()
                .put("__typename", "ImageAsset")
                .put("height", page.source.height)
                .put("id", page.id)
                .put("mimetype", page.mime)
                .put("status", "VALID")
                .put("url", page.source.url)
                .put("userId", JSONObject.NULL)
                .put("width", page.source.width);
        for (String[] named : STILL_SIZES) {
            Image match = exact(page.sizes, Integer.parseInt(named[1]));
            asset.put(named[0], match == null ? JSONObject.NULL : mediaSource(match));
            Image blurred = exact(page.blurred, Integer.parseInt(named[1]));
            asset.put("obfuscated_" + named[0], blurred == null ? JSONObject.NULL : mediaSource(blurred));
        }
        return asset;
    }

    /** A post's {@code gallery} ({@code PostGalleryItem}s in order), or {@code NULL} when it is no gallery. */
    static Object gallery(JSONObject post) throws JSONException {
        List<Page> pages = pages(effective(post));
        if (pages == null) return JSONObject.NULL;
        JSONArray items = new JSONArray();
        for (int i = 0; i < pages.size(); i++) {
            Page page = pages.get(i);
            JSONObject ref = page.ref;
            String outbound = ref == null ? null : url(ref.optString("outbound_url"));
            items.put(new JSONObject()
                    .put("__typename", "PostGalleryItem")
                    .put("adEvents", JSONObject.NULL)
                    .put("adUrl", JSONObject.NULL)
                    .put("callToAction", JSONObject.NULL)
                    .put("caption", ref == null ? JSONObject.NULL : orNull(text(ref, "caption")))
                    .put("displayAddress", outbound == null ? JSONObject.NULL : host(outbound))
                    .put("id", ref == null ? String.valueOf(i) : String.valueOf(ref.optLong("id", i)))
                    .put("media", imageAsset(page))
                    .put("outboundUrl", orNull(outbound))
                    .put("overlayData", JSONObject.NULL)
                    .put("subcaptionStrikethrough", JSONObject.NULL));
        }
        return new JSONObject().put("items", items);
    }

    // ---- Media inside bodies ----------------------------------------------------------------------------------------

    /**
     * The key of {@code mediaMetadata} a markdown token stands for: the id itself ({@code abc123},
     * {@code giphy|xyz}, {@code emote|t5_x|1}, also percent-encoded), or the image id in a Reddit image link such as
     * {@code https://preview.redd.it/abc123.png?width=640}. {@code null} when the body has no such media.
     */
    static String key(String token, JSONObject mediaMetadata) {
        if (token == null || mediaMetadata == null) return null;
        String value = token.trim().replace("%7C", "|").replace("%7c", "|");
        String link = url(value);
        if (link != null) {
            String host = host(link);
            if (!host.equals("preview.redd.it") && !host.equals("i.redd.it")
                    && !host.equals("external-preview.redd.it")) return null;
            String file = path(link).substring(path(link).lastIndexOf('/') + 1);
            int dot = file.lastIndexOf('.');
            value = dot < 0 ? file : file.substring(0, dot);
        }
        if (mediaMetadata.optJSONObject(value) != null) return value;
        for (Iterator<String> names = mediaMetadata.keys(); names.hasNext(); ) {
            String name = names.next();
            if (name.equalsIgnoreCase(value) && mediaMetadata.optJSONObject(name) != null) return name;
        }
        return null;
    }

    /**
     * The richtext element Reddit sends for markdown media: {@code {"e":"img","id":...}} for images and stickers,
     * {@code {"e":"gif","id":...}} for animated images such as {@code ![gif](giphy|xyz)}. {@code null} when the
     * metadata has no valid image for the token (videos included, whose asset shape is unconfirmed), so the caller
     * keeps the text.
     */
    static JSONObject mediaElement(String token, JSONObject mediaMetadata) throws JSONException {
        String key = key(token, mediaMetadata);
        if (key == null) return null;
        Page page = page(key, mediaMetadata.optJSONObject(key), null);
        if (page == null) return null;
        boolean gif = "AnimatedImage".equals(mediaMetadata.optJSONObject(key).optString("e")) || page.animated;
        return new JSONObject().put("e", gif ? "gif" : "img").put("id", key);
    }

    /** The {@code ImageAsset} of one body media entry, or {@code null} when it is not a usable image. */
    static JSONObject asset(String key, JSONObject mediaMetadata) throws JSONException {
        JSONObject entry = mediaMetadata == null ? null : mediaMetadata.optJSONObject(key);
        Page page = entry == null ? null : page(key, entry, null);
        return page == null ? null : imageAsset(page);
    }

    /** {@code richtextMedia} with every usable image of the metadata, in the metadata's order. */
    static JSONArray richtextMedia(JSONObject mediaMetadata) throws JSONException {
        List<String> keys = new ArrayList<>();
        for (Iterator<String> names = mediaMetadata == null ? Collections.<String>emptyIterator()
                : mediaMetadata.keys(); names.hasNext(); ) {
            keys.add(names.next());
        }
        return richtextMedia(mediaMetadata, keys);
    }

    /** {@code richtextMedia} for exactly the given media ids, in that order, skipping unusable ones. */
    static JSONArray richtextMedia(JSONObject mediaMetadata, Collection<String> ids) throws JSONException {
        JSONArray assets = new JSONArray();
        Set<String> seen = new LinkedHashSet<>();
        for (String id : ids) {
            if (!seen.add(id)) continue;
            JSONObject asset = asset(id, mediaMetadata);
            if (asset != null) assets.put(asset);
        }
        return assets;
    }

    /** The media ids a richtext document refers to ({@code img} and {@code gif} elements), in document order. */
    static List<String> usedIds(String richtext) {
        List<String> ids = new ArrayList<>();
        try {
            collect(new JSONObject(richtext).opt("document"), ids);
        } catch (JSONException ignored) {
            // not a document: nothing is referenced
        }
        return ids;
    }

    private static void collect(Object node, List<String> ids) {
        if (node instanceof JSONArray) {
            JSONArray array = (JSONArray) node;
            for (int i = 0; i < array.length(); i++) collect(array.opt(i), ids);
        } else if (node instanceof JSONObject) {
            JSONObject element = (JSONObject) node;
            String type = element.optString("e");
            if (("img".equals(type) || "gif".equals(type)) && !element.optString("id").isEmpty()) {
                ids.add(element.optString("id"));
            }
            collect(element.opt("c"), ids);
        }
    }
}
