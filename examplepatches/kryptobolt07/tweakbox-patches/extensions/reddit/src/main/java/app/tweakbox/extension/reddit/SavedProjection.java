package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import static app.tweakbox.extension.reddit.PersonalMedia.*;

/** Read the distinct Saved SDUI post cells and SavedComments nodes. */
final class SavedProjection {
    private SavedProjection() {}

    private static boolean hasIndicator(JSONObject cell, String value) {
        if (cell == null) return false;
        JSONArray indicators = cell.optJSONArray("indicators");
        if (indicators == null) indicators = cell.optJSONArray("statusIndicators");
        for (int i = 0; indicators != null && i < indicators.length(); i++) {
            Object indicator = indicators.opt(i);
            if (String.valueOf(indicator).contains(value)) return true;
        }
        return false;
    }

    static JSONObject metaSaved(JSONObject node, boolean comment) throws JSONException {
        JSONObject meta = new JSONObject();
        if (node == null) return meta;
        if (comment) {
            JSONObject parent = node.optJSONObject("postInfo");
            JSONObject sub = parent == null ? null : parent.optJSONObject("subreddit");
            String postId = parent == null ? "" : parent.optString("id", "");
            if (postId.startsWith("t3_")) meta.put("id", postId.substring(3));
            meta.put("title", parent == null ? "" : parent.optString("title", ""));
            String community = sub == null ? "" : prefix(sub.optString("prefixedName", sub.optString("name", "")));
            meta.put("subreddit", community);
            if (sub != null) {
                String subId = sub.optString("id", "");
                if (subId.startsWith("t5_")) meta.put("subreddit_id", subId);
            }
            long created = ThreadRecovery.epochSeconds(node.optString("createdAt", ""));
            meta.put("created_utc", Math.max(0, created));
            meta.put("score", node.optInt("score", 0));
            meta.put("tbx_comment_score", node.optInt("score", 0));
            meta.put("tbx_score_hidden", node.optBoolean("isScoreHidden", node.isNull("score")));
            String author = node.optString("author", "");
            if (author.isEmpty()) {
                JSONObject authorInfo = node.optJSONObject("authorInfo");
                author = authorInfo == null ? "" : authorInfo.optString("name", "");
            }
            meta.put("author", prefix(author));
            meta.put("is_self", true);
            if (!node.isNull("voteState")) meta.put(FeedFilter.VOTE, node.optString("voteState"));
            meta.put("over_18", hasIndicator(node, "NSFW"));
            return meta;
        }
        JSONArray cells = node.optJSONArray("cells");
        String body = "", community = "", author = "", color = "", icon = "", subId = "", createdRaw = "";
        int score = 0, comments = 0, width = 0, height = 0, duration = 0;
        boolean adult = false, spoiler = false, video = false, image = false, gif = false;
        String imageUrl = null, videoPath = null, videoDomain = null, linkUrl = null;
        JSONObject flair = null;
        for (int i = 0; cells != null && i < cells.length(); i++) {
            JSONObject cell = cells.optJSONObject(i);
            if (cell == null) continue;
            if (cell.optJSONObject("metadataCell") != null) cell = cell.optJSONObject("metadataCell");
            String kind = cell.optString("__typename", "");
            if ("TitleCell".equals(kind)) {
                meta.put("title", cell.optString("title", ""));
            } else if ("MetadataCell".equals(kind) || cell.has("authorName")) {
                author = prefix(cell.optString("authorName", ""));
                String link = cell.optString("detailsLink", "");
                String details = cell.optString("detailsString", "");
                community = !link.isEmpty() ? prefix(link) : prefix(details);
                String rawIcon = mediaUrl(cell.optString("iconPath", ""));
                icon = rawIcon == null ? "" : rawIcon;
                subId = cell.optString("joinSubredditId", "");
                JSONObject colorNode = cell.optJSONObject("color");
                color = cleanColor(colorNode == null ? cell.optString("rgbaColor", "") : colorNode.optString("rgbaColor", ""));
                createdRaw = cell.optString("createdAt", createdRaw);
                adult |= hasIndicator(cell, "NSFW");
                spoiler |= hasIndicator(cell, "SPOILER");
                if (linkUrl == null) linkUrl = mediaUrl(cell.optString("mediaPath", ""));
                if (videoDomain == null) videoDomain = cell.optString("mediaDomain", "");
            } else if ("IndicatorsCell".equals(kind)) {
                adult |= hasIndicator(cell, "NSFW");
                spoiler |= hasIndicator(cell, "SPOILER");
            } else if ("ActionCell".equals(kind)) {
                if (cell.has("score")) score = cell.optInt("score", 0);
                if (cell.has("commentCount")) comments = cell.optInt("commentCount", 0);
                if (!cell.isNull("voteState")) meta.put(FeedFilter.VOTE, cell.optString("voteState"));
                meta.put("tbx_score_hidden", cell.optBoolean("isScoreHidden"));
            } else if ("TextCell".equals(kind) || "PreviewTextCell".equals(kind)) {
                String text = cell.optString("text", cell.optString("preview", ""));
                if (!text.isEmpty()) body = text;
            } else if ("ImageCell".equals(kind) || "MediaCell".equals(kind)) {
                JSONObject media = cell.optJSONObject("media");
                JSONObject size = media == null ? null : media.optJSONObject("size");
                imageUrl = media == null ? null : mediaUrl(media.optString("path", ""));
                width = size == null ? 0 : size.optInt("width", 0);
                height = size == null ? 0 : size.optInt("height", 0);
                image |= imageUrl != null;
            } else if (kind.contains("Video") || kind.contains("Gif")) {
                JSONObject media = cell.optJSONObject("media");
                JSONObject size = media == null ? null : media.optJSONObject("size");
                JSONObject packaged = cell.optJSONObject("packagedMedia");
                JSONObject playback = packaged == null ? null : packaged.optJSONObject("playbackMp4s");
                videoPath = media == null ? null : media.optString("path", "");
                width = size == null ? 0 : size.optInt("width", 0);
                height = size == null ? 0 : size.optInt("height", 0);
                duration = playback == null ? 0 : playback.optInt("duration", 0);
                gif = cell.optBoolean("isGif");
                video |= videoPath != null && !videoPath.isEmpty();
            } else if ("GalleryCell".equals(kind)) {
                JSONArray items = cell.optJSONArray("items");
                if (items == null) items = cell.optJSONArray("media");
                JSONObject first = items == null ? null : items.optJSONObject(0);
                if (first != null) {
                    JSONObject nested = first.optJSONObject("media");
                    if (nested != null) first = nested;
                    String url = mediaUrl(first.optString("path", first.optString("url", "")));
                    if (url != null) {
                        imageUrl = url;
                        width = first.optInt("width", first.optInt("width", 0));
                        height = first.optInt("height", 0);
                        image = true;
                    }
                }
            } else if ("FlairCell".equals(kind)) {
                flair = cell.optJSONObject("flair");
            } else if (kind.contains("LinkCell") || "LinkCell".equals(kind)) {
                String url = cell.optString("url", cell.optString("outboundUrl", ""));
                if (!url.isEmpty()) linkUrl = url;
            }
            if (cell.has("statusIndicators") || cell.has("isNsfw")) {
                adult |= hasIndicator(cell, "NSFW") || cell.optBoolean("isNsfw");
                spoiler |= hasIndicator(cell, "SPOILER");
            }
        }
        long created = ThreadRecovery.epochSeconds(createdRaw);
        meta.put("author", author);
        meta.put("subreddit", community);
        if (subId.startsWith("t5_")) meta.put("subreddit_id", subId);
        meta.put("created_utc", Math.max(0, created));
        meta.put("score", score);
        meta.put("num_comments", comments);
        meta.put("over_18", adult);
        meta.put("spoiler", spoiler);
        if (!icon.isEmpty()) meta.put("tbx_icon", icon);
        if (color != null) meta.put("tbx_color", color);
        if (flair != null) {
            String text = flair.optString("text", "");
            if (!text.isEmpty()) meta.put("link_flair_text", text);
            String background = flair.optString("backgroundColor", "");
            if (background.isEmpty() && flair.optJSONObject("template") != null)
                background = flair.optJSONObject("template").optString("backgroundColor", "");
            if (!background.isEmpty()) meta.put("link_flair_background_color", background);
            String textColor = flair.optString("textColor", "");
            if (!textColor.isEmpty()) meta.put("link_flair_text_color", "light".equalsIgnoreCase(textColor) || "LIGHT".equalsIgnoreCase(textColor) ? "light" : "dark");
            meta.put("link_flair_type", "richtext".equalsIgnoreCase(flair.optString("type", "")) ? "richtext" : "text");
            String richtext = flair.optString("richtext", "");
            if (!richtext.isEmpty()) meta.put("link_flair_richtext", richtext);
        }
        if (video && videoPath != null) {
            meta.put("is_video", true);
            addVideo(meta, videoPath, width, height, duration, gif);
        } else if (image && imageUrl != null) {
            meta.put("post_hint", "image");
            meta.put("url", imageUrl);
            meta.put("domain", host(imageUrl));
            addPreview(meta, imageUrl, width, height);
        } else if (linkUrl != null && !linkUrl.isEmpty()) {
            meta.put("is_self", false);
            meta.put("url", linkUrl);
            meta.put("domain", host(linkUrl));
        } else {
            meta.put("is_self", true);
            meta.put("selftext", body);
            meta.put("domain", "self." + community);
            meta.put("url", "https://www.reddit.com/r/" + community + "/comments/" + node.optString("groupId", "") + "/");
        }
        return meta;
    }
}
