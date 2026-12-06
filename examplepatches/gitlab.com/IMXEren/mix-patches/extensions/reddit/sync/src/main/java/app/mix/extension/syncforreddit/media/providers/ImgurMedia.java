/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.providers;

import android.net.Uri;
import android.util.Log;

import app.mix.extension.syncforreddit.media.MediaLinks;


import org.json.JSONArray;
import org.json.JSONObject;

import okhttp3.Response;
import okhttp3.ResponseBody;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ImgurMedia {
    /** Imgur's file host. imgur.com serves the pages. */
    public static final String FILE_HOST = "i.imgur.com";
    public static final String PAGE_HOST = "imgur.com";
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9]{5,8}");
    private static final Pattern STILL = Pattern.compile("([A-Za-z0-9]{5,8})\\.(?i:jpe?g|png)");
    private static final Pattern VIDEO = Pattern.compile("[A-Za-z0-9]{5,8}\\.(?i:gifv|mp4|webm)");
    /** Imgur's size suffixes, appended to an odd-length id. */
    private static final String SIZES = "hlmtsb";
    /** Imgur answers a removed file with 200 and this "no longer available" picture. */
    private static final String REMOVED_ETAG = "\"d835884373f4d6c8f24742ceabe74946\"";

    private ImgurMedia() {
    }

    public static boolean isRemovalNotice(String host, String etag) {
        return FILE_HOST.equals(host) && REMOVED_ETAG.equals(etag);
    }

    /** A removed file answered as the 404 it is, so anything showing it treats it as gone. */
    public static Response asMissing(Response response) {
        if (!response.isSuccessful()
                || !isRemovalNotice(response.request().url().host(), response.header("ETag"))) return response;
        response.close();
        return response.newBuilder().code(404).message("Not Found")
                .body(ResponseBody.create(new byte[0], null)).build();
    }

    public static boolean isVideoFile(String file) {
        return file != null && VIDEO.matcher(file).matches();
    }

    /** The id of the video a still such as its h.jpg poster belongs to, or null. */
    public static String stillId(String file) {
        Matcher still = STILL.matcher(file == null ? "" : file);
        return still.matches() ? baseId(still.group(1)) : null;
    }

    /** A file name's id without its size suffix: a 6 or 8 character name is a 5 or 7 character id. */
    public static String baseId(String name) {
        return name.length() % 2 == 0 && SIZES.indexOf(name.charAt(name.length() - 1)) >= 0
                ? name.substring(0, name.length() - 1) : name;
    }

    /** The direct files an imgur.com page link may have shown, most common first. */
    public static String[] pageFiles(String page) {
        Uri url = page == null ? null : Uri.parse(page);
        String id = url == null || !PAGE_HOST.equals(url.getHost()) || url.getPathSegments().size() != 1
                ? null : url.getPathSegments().get(0);
        if (id == null || !ID.matcher(id).matches()) return new String[0];
        return new String[] {file(id, ".jpg"), file(id, ".png"), file(id, ".gif")};
    }

    public static String file(String id, String extension) {
        return "https://" + FILE_HOST + "/" + id + extension;
    }

    public static boolean restoreArchivedImage(JSONObject post, String link, JSONArray images) {
        Uri imageLink = Uri.parse(link);
        if (!post.optBoolean("archived") || !"https".equals(imageLink.getScheme())
                || !FILE_HOST.equals(imageLink.getHost()) || !MediaLinks.isImage(link))
            return false;
        JSONObject first = images.optJSONObject(0);
        JSONObject source = first == null ? null : first.optJSONObject("source");
        if (source == null) return false;
        Uri previewLink = Uri.parse(source.optString("url"));
        if (!"https".equals(previewLink.getScheme())
                || !"external-preview.redd.it".equals(previewLink.getHost())) return false;
        try {
            int width = post.optInt("thumbnail_width");
            int height = post.optInt("thumbnail_height");
            if (width > 0 && height > 0) {
                source.put("width", width);
                source.put("height", height);
            }
            String image = Uri.parse(link).buildUpon()
                    .appendQueryParameter("mix_preview", "1").build().toString();
            source.put("url", image);
            first.put("resolutions", new JSONArray().put(source));
            post.put("thumbnail", image);
            return true;
        } catch (Exception e) {
            Log.w("MixSync", "Cannot restore archived Imgur preview", e);
            return false;
        }
    }

    /**
     * Points a removed post's Imgur video preview at Imgur's own still, which the media fallback
     * restores, since Reddit regenerates that preview from Imgur's removal notice.
     */
    public static boolean restoreRemovedVideoPreview(JSONObject post, String link) {
        String still = videoStill(link);
        if (still == null) return false;
        boolean changed = false;
        try {
            JSONObject preview = post.optJSONObject("preview");
            JSONArray images = preview == null ? null : preview.optJSONArray("images");
            JSONObject first = images == null ? null : images.optJSONObject(0);
            JSONObject source = first == null ? null : first.optJSONObject("source");
            if (source != null && !still.equals(source.optString("url"))) {
                source.put("url", still);
                first.put("resolutions", new JSONArray().put(source));
                first.put("variants", new JSONObject());
                changed = true;
            }
            // Reddit's thumbnail, taken from the removal notice once Imgur removed the video.
            if (post.optString("thumbnail").startsWith("http") && !still.equals(post.optString("thumbnail"))) {
                post.put("thumbnail", still);
                changed = true;
            }
            // Imgur's embed thumbnail.
            for (String field : new String[]{"media", "secure_media"}) {
                JSONObject media = post.optJSONObject(field);
                JSONObject oembed = media == null ? null : media.optJSONObject("oembed");
                if (oembed != null && oembed.has("thumbnail_url")
                        && !still.equals(oembed.optString("thumbnail_url"))) {
                    oembed.put("thumbnail_url", still);
                    changed = true;
                }
            }
            return changed;
        } catch (Exception e) {
            Log.w("MixSync", "Cannot restore removed Imgur video preview", e);
            return false;
        }
    }

    /** The MP4 an Imgur video link plays, whichever of its forms (gifv, mp4, webm) the link names. */
    public static String video(String link) {
        Uri video = link == null ? null : Uri.parse(link);
        String file = video == null ? null : video.getLastPathSegment();
        if (!FILE_HOST.equals(video == null ? null : video.getHost()) || !isVideoFile(file)) return null;
        return file(file.substring(0, file.indexOf('.')), ".mp4");
    }

    public static String videoStill(String link) {
        Uri video = Uri.parse(link);
        String file = video.getLastPathSegment();
        if (!FILE_HOST.equals(video.getHost()) || !isVideoFile(file)) return null;
        return file(file.substring(0, file.indexOf('.')), "h.jpg");
    }
}
