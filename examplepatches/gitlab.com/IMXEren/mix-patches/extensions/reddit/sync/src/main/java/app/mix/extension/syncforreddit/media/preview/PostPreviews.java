/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.preview;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import app.mix.extension.syncforreddit.media.MediaLinks;
import app.mix.extension.syncforreddit.media.ProxyRoutes;
import app.mix.extension.syncforreddit.media.providers.GfycatMedia;
import app.mix.extension.syncforreddit.media.providers.ImgurMedia;
import app.mix.extension.syncforreddit.media.providers.RedgifsMedia;

/** Fills in the preview of a post whose media Reddit no longer previews, from its provider. */
public final class PostPreviews {
    private PostPreviews() {
    }

    /**
     * A live post from Reddit: Redgifs and Gfycat posts get the playable video Reddit no longer adds,
     * which feed autoplay needs, and the provider's own still, as Reddit's copy of it often fails to load.
     */
    public static boolean ensureMissingVideoPreview(JSONObject post) {
        if (post == null) return false;
        String link = link(post);
        return (RedgifsMedia.matches(link) || GfycatMedia.matches(link)) && ensure(post);
    }

    public static boolean ensure(JSONObject post) {
        if (post == null) return false;
        String link = link(post);
        boolean redgifs = RedgifsMedia.matches(link);
        boolean gfycat = GfycatMedia.matches(link);
        JSONObject preview = post.optJSONObject("preview");
        JSONArray images = preview == null ? null : preview.optJSONArray("images");
        if (!redgifs && !gfycat && images != null && images.length() > 0)
            return ImgurMedia.restoreArchivedImage(post, link, images);

        String id = redgifs ? RedgifsMedia.id(link) : gfycat ? GfycatMedia.id(link) : null;
        // Reddit's own still and video, read before the provider's replace them.
        String redditStill = images == null ? null : stillUrl(images);
        String redditVideo = videoUrl(post);
        boolean videoAdded = ensureVideo(post, id, redgifs);
        if (images != null && images.length() > 0 && !redgifs && !gfycat) return videoAdded;

        JSONObject embed = redgifs ? RedgifsMedia.embed(post) : null;
        String image = imageUrl(post);
        if (image == null && embed != null) {
            String thumbnail = embed.optString("thumbnail_url");
            if (MediaLinks.isImage(thumbnail)) image = thumbnail.replace("&amp;", "&");
        }
        if ((redgifs || gfycat) && id != null && !id.isEmpty()) {
            image = ProxyRoutes.preview(redgifs ? "redgifs" : "gfycat", id,
                    redditStill != null ? redditStill : image, redditVideo);
        }
        if (image == null) return videoAdded;
        try {
            int width = embed == null ? post.optInt("thumbnail_width") : embed.optInt("thumbnail_width");
            int height = embed == null ? post.optInt("thumbnail_height") : embed.optInt("thumbnail_height");
            if (width <= 0 || height <= 0) {
                width = 640;
                height = 360;
            }
            JSONObject source = new JSONObject().put("url", image)
                    .put("width", width).put("height", height);
            preview = post.optJSONObject("preview");
            if (preview == null) preview = new JSONObject();
            preview.put("images", new JSONArray().put(
                    new JSONObject().put("source", source)
                            .put("resolutions", new JSONArray().put(source))
                            .put("variants", new JSONObject())
                            .put("id", post.optString("id"))))
                    .put("enabled", true);
            post.put("preview", preview);
            if (gfycat) post.put("thumbnail", image);
            if (post.isNull("post_hint") && !redgifs && !gfycat) post.put("post_hint", "image");
            return true;
        } catch (Exception e) {
            Log.w("MixSync", "Cannot create post preview " + post.optString("id"), e);
            return false;
        }
    }


    private static boolean ensureVideo(JSONObject post, String id, boolean redgifs) {
        if (id == null || id.isEmpty()) return false;
        JSONObject preview = post.optJSONObject("preview");
        JSONObject media = post.optJSONObject("media");
        JSONObject redditVideo = media == null ? null : media.optJSONObject("reddit_video");
        JSONObject playable = preview == null ? null : preview.optJSONObject("reddit_video_preview");
        if ((redditVideo != null && !redditVideo.optString("hls_url").isEmpty())
                || (playable != null && !playable.optString("hls_url").isEmpty())) return false;
        try {
            if (preview == null) preview = new JSONObject();
            preview.put("reddit_video_preview", new JSONObject().put("hls_url",
                    ProxyRoutes.video(redgifs ? "redgifs" : "gfycat", id)));
            post.put("preview", preview);
            return true;
        } catch (Exception e) {
            Log.w("MixSync", "Cannot prepare video preview " + post.optString("id"), e);
            return false;
        }
    }

    private static String stillUrl(JSONArray images) {
        JSONObject first = images.optJSONObject(0);
        JSONObject source = first == null ? null : first.optJSONObject("source");
        String url = source == null ? "" : source.optString("url").replace("&amp;", "&");
        return url.startsWith("https://") && !url.contains(ProxyRoutes.HOST) ? url : null;
    }

    /** A direct file of Reddit's copy of the video, not its streaming playlist. */
    private static String videoUrl(JSONObject post) {
        JSONObject preview = post.optJSONObject("preview");
        JSONObject media = post.optJSONObject("media");
        for (JSONObject video : new JSONObject[]{
                preview == null ? null : preview.optJSONObject("reddit_video_preview"),
                media == null ? null : media.optJSONObject("reddit_video")}) {
            String url = video == null ? "" : video.optString("fallback_url");
            if (url.startsWith("https://v.redd.it/")) return url;
        }
        return null;
    }

    public static String link(JSONObject post) {
        String link = post.optString("url_overridden_by_dest");
        return link.isEmpty() ? post.optString("url") : link;
    }

    private static String imageUrl(JSONObject post) {
        String url = post.optString("url_overridden_by_dest");
        if (MediaLinks.isImage(url)) return url;
        // Imgur's own still, which the media fallback restores, rather than a thumbnail taken after removal.
        String still = ImgurMedia.videoStill(link(post));
        if (still != null) return still;
        url = post.optString("url");
        if (MediaLinks.isImage(url)) return url;
        String thumbnail = post.optString("thumbnail");
        return MediaLinks.isImage(thumbnail) ? thumbnail : null;
    }
}
