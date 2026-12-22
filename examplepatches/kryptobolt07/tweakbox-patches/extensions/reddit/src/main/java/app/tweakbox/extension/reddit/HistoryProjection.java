package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import static app.tweakbox.extension.reddit.PersonalMedia.*;

/** Extract the fields shared by native post detail and Recent replies. */
final class HistoryProjection {
    private HistoryProjection() {}

    // ---- PostsByIds / AdaptivePDP GraphQL nodes ---------------------------------------------------------------------

    private static void addStillPreview(JSONObject meta, JSONObject still) throws JSONException {
        if (still == null) return;
        JSONArray resolutions = new JSONArray();
        JSONObject source = null;
        for (String name : new String[]{"small", "medium", "large", "xlarge", "xxlarge", "xxxlarge",
                "midlarge480", "xlargePlus720", "source"}) {
            JSONObject size = still.optJSONObject(name);
            if (size == null) continue;
            String url = mediaUrl(size.optString("url", ""));
            if (url == null) continue;
            JSONObject dims = size.optJSONObject("dimensions");
            int w = dims == null ? 0 : dims.optInt("width", 0);
            int h = dims == null ? 0 : dims.optInt("height", 0);
            if (w <= 0 || h <= 0) continue;
            JSONObject entry = new JSONObject().put("url", url).put("width", w).put("height", h);
            if ("source".equals(name)) source = entry;
            else resolutions.put(entry);
        }
        if (source == null && resolutions.length() > 0) {
            source = resolutions.optJSONObject(resolutions.length() - 1);
        }
        if (source == null) return;
        meta.put("preview", new JSONObject().put("images", new JSONArray().put(new JSONObject()
                .put("source", source).put("resolutions", resolutions))));
    }

    private static JSONObject rawGallery(JSONArray items) throws JSONException {
        JSONObject data = new JSONObject();
        JSONArray refs = new JSONArray();
        JSONObject metadata = new JSONObject();
        for (int i = 0; items != null && i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            JSONObject media = item == null ? null : item.optJSONObject("media");
            if (media == null) continue;
            String id = media.optString("id", "");
            String url = mediaUrl(media.optString("url", ""));
            if (url == null || id.isEmpty()) continue;
            int width = media.optInt("width", 0), height = media.optInt("height", 0);
            if (width <= 0 || height <= 0) continue;
            JSONObject entry = new JSONObject().put("status", "valid")
                    .put("e", "Image").put("m", media.optString("mimetype", "image/jpeg"))
                    .put("s", new JSONObject().put("u", url).put("x", width).put("y", height));
            JSONArray resolutions = new JSONArray();
            for (String name : new String[]{"small", "medium", "large", "xlarge", "xxlarge", "xxxlarge"}) {
                JSONObject size = media.optJSONObject(name);
                if (size == null) continue;
                String sizeUrl = mediaUrl(size.optString("url", ""));
                JSONObject dims = size.optJSONObject("dimensions");
                if (sizeUrl == null || dims == null) continue;
                resolutions.put(new JSONObject().put("u", sizeUrl).put("x", dims.optInt("width"))
                        .put("y", dims.optInt("height")));
            }
            if (resolutions.length() > 0) entry.put("p", resolutions);
            metadata.put(id, entry);
            refs.put(new JSONObject().put("media_id", id).put("id", item.optString("id", "")));
        }
        if (refs.length() == 0) return null;
        data.put("items", refs);
        return new JSONObject().put("gallery_data", data).put("media_metadata", metadata);
    }

    static JSONObject metaHistory(JSONObject node) throws JSONException {
        JSONObject meta = new JSONObject();
        if (node == null) return meta;
        String id = Archive.bare(node.optString("id", null), "t3_");
        if (id != null) meta.put("id", id);
        String title = node.optString("postTitle", node.optString("title", ""));
        meta.put("title", title);
        JSONObject author = node.optJSONObject("authorInfo");
        String authorName = author == null ? node.optString("author", "")
                : author.optString("name", prefix(author.optString("prefixedName", "")));
        meta.put("author", prefix(authorName));
        if (author != null) {
            String fullname = author.optString("id", "");
            if (fullname.startsWith("t2_")) meta.put("author_fullname", fullname);
            String avatar = null;
            JSONObject snoovatar = author.optJSONObject("snoovatarIcon");
            if (snoovatar != null) avatar = mediaUrl(snoovatar.optString("url", ""));
            if (avatar == null) {
                JSONObject small = author.optJSONObject("iconSmall");
                if (small != null) avatar = mediaUrl(small.optString("url", ""));
            }
            if (avatar != null) meta.put("tbx_avatar", avatar);
        }
        JSONObject sub = node.optJSONObject("subreddit");
        String community = sub == null ? ActivityMatching.community(node) : sub.optString("name", "");
        meta.put("subreddit", community);
        if (sub != null) {
            if (sub.optString("id", "").startsWith("t5_")) meta.put("subreddit_id", sub.optString("id"));
            JSONObject styles = sub.optJSONObject("styles");
            if (styles != null) {
                String icon = mediaUrl(styles.optString("icon", ""));
                if (icon == null && styles.optJSONObject("legacyIcon") != null)
                    icon = mediaUrl(styles.optJSONObject("legacyIcon").optString("url", ""));
                if (icon != null) meta.put("tbx_icon", icon);
                String color = cleanColor(styles.optString("primaryColor", ""));
                if (color == null) color = cleanColor(styles.optString("legacyPrimaryColor", ""));
                if (color != null) meta.put("tbx_color", color);
            }
        }
        meta.put("created_utc", Math.max(0, ThreadRecovery.epochSeconds(node.optString("createdAt", ""))));
        meta.put("score", node.optInt("score", 0));
        meta.put("num_comments", node.optInt("commentCount", 0));
        meta.put("tbx_score_hidden", node.optBoolean("isScoreHidden"));
        meta.put("over_18", node.optBoolean("isNsfw"));
        meta.put("spoiler", node.optBoolean("isSpoiler"));
        meta.put("is_self", node.optBoolean("isSelfPost"));
        JSONObject content = node.optJSONObject("content");
        if (content != null) {
            String body = content.optString("markdown", content.optString("preview", ""));
            if (!body.isEmpty()) meta.put("selftext", body);
        }
        String domain = node.optString("domain", "");
        if (!domain.isEmpty()) meta.put("domain", domain);
        JSONObject outbound = node.optJSONObject("outboundLink");
        String link = outbound != null ? outbound.optString("url", "") : node.optString("url", "");
        if (!link.isEmpty()) meta.put("url", mediaHost(host(link)) ? mediaUrl(link) : link);
        JSONObject media = node.optJSONObject("media");
        if (media != null) {
            addStillPreview(meta, media.optJSONObject("still"));
            JSONObject still = media.optJSONObject("still");
            JSONObject source = still == null ? null : still.optJSONObject("source");
            if (source != null) {
                String image = mediaUrl(source.optString("url", ""));
                if (image != null && "IMAGE".equalsIgnoreCase(media.optString("typeHint", ""))) meta.put("url", image);
            }
            JSONObject video = media.optJSONObject("video");
            if (video != null) {
                String embed = video.optString("embedHtml", "");
                String provider = video.optString("providerName", "");
                JSONObject attribution = video.optJSONObject("attribution");
                if (provider.isEmpty() && attribution != null) provider = attribution.optString("providerName", "");
                String watch = video.optString("url", "");
                if (!watch.isEmpty()) meta.put("url", watch);
                if (!embed.isEmpty() || !provider.isEmpty()) {
                    JSONObject oembed = new JSONObject().put("html", embed).put("provider_name", provider);
                    JSONObject thumb = still == null ? null : still.optJSONObject("source");
                    if (thumb != null) oembed.put("thumbnail_url", mediaUrl(thumb.optString("url", "")))
                            .put("thumbnail_width", thumb.optJSONObject("dimensions") == null ? 0 : thumb.optJSONObject("dimensions").optInt("width"))
                            .put("thumbnail_height", thumb.optJSONObject("dimensions") == null ? 0 : thumb.optJSONObject("dimensions").optInt("height"));
                    meta.put("media", new JSONObject().put("oembed", oembed));
                }
            }
            JSONObject packaged = media.optJSONObject("packagedMedia");
            if (packaged != null) {
                String idValue = mediaPathId(packaged.optString("url", ""));
                if (idValue != null) {
                    JSONObject dims = media.optJSONObject("dimensions");
                    if (dims == null) dims = packaged.optJSONObject("dimensions");
                    addVideo(meta, "https://v.redd.it/" + idValue + "/x", dims == null ? 720 : dims.optInt("width", 720),
                            dims == null ? 720 : dims.optInt("height", 720),
                            packaged.optInt("duration", 0), false);
                }
            }
        }
        JSONObject gallery = node.optJSONObject("gallery");
        JSONArray items = gallery == null ? null : gallery.optJSONArray("items");
        if (items != null && items.length() > 0) {
            JSONObject raw = rawGallery(items);
            if (raw != null) {
                meta.put("gallery_data", raw.getJSONObject("gallery_data"));
                meta.put("media_metadata", raw.getJSONObject("media_metadata"));
                meta.put("is_gallery", true);
            }
        }
        JSONObject thumbnail = node.optJSONObject("thumbnail");
        if (thumbnail != null) {
            String thumb = mediaUrl(thumbnail.optString("url", ""));
            JSONObject dims = thumbnail.optJSONObject("dimensions");
            if (thumb != null) {
                meta.put("thumbnail", thumb);
                if (dims != null) {
                    meta.put("thumbnail_width", dims.optInt("width", 140));
                    meta.put("thumbnail_height", dims.optInt("height", 140));
                }
            }
        }
        JSONObject flair = node.optJSONObject("flair");
        if (flair != null) {
            String text = flair.optString("text", "");
            if (!text.isEmpty()) meta.put("link_flair_text", text);
            JSONObject template = flair.optJSONObject("template");
            String background = template == null ? "" : template.optString("backgroundColor", "");
            if (!background.isEmpty()) meta.put("link_flair_background_color", background);
            String textColor = flair.optString("textColor", "");
            if (!textColor.isEmpty()) meta.put("link_flair_text_color", "LIGHT".equalsIgnoreCase(textColor) ? "light" : "dark");
            meta.put("link_flair_type", "richtext".equalsIgnoreCase(flair.optString("type", "")) ? "richtext" : "text");
            if (flair.has("richtext")) meta.put("link_flair_richtext", flair.optString("richtext", ""));
        }
        String selfText = meta.optString("selftext", "");
        if (meta.optBoolean("is_self") || meta.optString("url").contains("/comments/")) {
            meta.put("is_self", true);
            if (!selfText.isEmpty()) meta.put("selftext", selfText);
        }
        return meta;
    }
}
