/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.upload;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Map;

import app.mix.extension.syncforreddit.upload.RedditMediaUpload.Staged;
import app.mix.extension.syncforreddit.web.RequestForms;
import app.mix.extension.syncforreddit.web.WebUploads;
import app.mix.extension.syncforreddit.fixes.CommentSubmission;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Reddit's OAuth comment API accepts a video but never finishes processing it, so comments carrying a
 * web-leased video are posted through the website's comment route instead. Never falls back to the
 * OAuth request: once either route answers, Reddit may already have created the comment.
 */
@SuppressWarnings("unused")
public final class VideoComments implements Interceptor {
    private static final String TAG = "MixSyncUpload";
    private static final String HOST = "oauth.reddit.com";
    private static final String COMMENT_PATH = "/api/comment";
    private static final String EDIT_PATH = "/api/editusertext";
    private static final String SUBMIT_PATH = "/api/submit";
    private static final String GALLERY_PATH = "/api/submit_gallery_post.json";
    private static final MediaType JSON = MediaType.get("application/json");

    private VideoComments() {
    }

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new VideoComments());
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String path = request.url().encodedPath();
        if (!"POST".equals(request.method()) || !HOST.equals(request.url().host()) || request.body() == null
                || !(COMMENT_PATH.equals(path) || EDIT_PATH.equals(path)
                || SUBMIT_PATH.equals(path) || GALLERY_PATH.equals(path))) {
            return chain.proceed(request);
        }
        String form = RequestForms.peek(request.url().toString());
        String text;
        String url;
        String items;
        if (GALLERY_PATH.equals(path)) {
            try {
                JSONObject json = new JSONObject(form == null ? "{}" : form);
                text = json.optString("text", null);
                url = json.optString("url", null);
                items = json.optJSONArray("items") == null ? null : json.getJSONArray("items").toString();
            } catch (JSONException error) {
                return error(request, "Invalid gallery submission");
            }
        } else {
            text = RequestForms.param(form, "text");
            url = RequestForms.param(form, "url");
            items = RequestForms.param(form, "items");
        }
        if (RedditMediaUpload.foreignIn(text, url, items)) {
            return error(request, "An upload in this draft belongs to another account.");
        }
        if (!COMMENT_PATH.equals(path) && !EDIT_PATH.equals(path)) {
            if (url != null && url.startsWith(RedditMediaUpload.GALLERY_PREFIX)) {
                return error(request, "This gallery upload is no longer available. Select the images again.");
            }
            return chain.proceed(request);
        }
        Map<String, Staged> staged = RedditMediaUpload.stagedIn(text);
        Staged video = null;
        for (Staged item : staged.values()) if (item.web()) video = item;
        if (video == null) return chain.proceed(request);

        if (EDIT_PATH.equals(path)) return error(request, "Videos can only be added to a new comment.");
        if (staged.size() > 1) return error(request, "A comment can contain only one video and no other media.");
        try {
            JSONObject thing = WebUploads.comment(RequestForms.param(form, "thing_id"),
                    MediaSubmissions.richText(text, staged).toString(), media(video).toString());
            return posted(request, thing);
        } catch (WebUploads.CommentUnconfirmed error) {
            Log.w(TAG, "video comment unconfirmed: " + error.getMessage());
            return error(request, CommentSubmission.VIDEO_UNCONFIRMED);
        } catch (IOException | JSONException error) {
            Log.w(TAG, "video comment failed: " + error.getClass().getSimpleName());
            return error(request, error.getMessage() == null ? "Video comment failed" : error.getMessage());
        }
    }

    private static Response posted(Request request, JSONObject thing) {
        if (thing != null) {
            try {
                return response(request, MediaSubmissions.wrapThing(new JSONObject().put("kind", "t1").put("data", thing)));
            } catch (JSONException ignored) {
                // Reddit already confirmed the write even if Sync can't use the returned row.
            }
        }
        return response(request, "{\"json\":{\"errors\":[]}}")
                .newBuilder().header(CommentSubmission.POSTED_HEADER, "true").build();
    }

    private static JSONArray media(Staged video) throws JSONException {
        return new JSONArray().put(new JSONObject()
                .put("id", video.assetId).put("type", "video").put("mimetype", video.mimeType)
                .put("url", video.location).put("uploadedUrl", video.location).put("videoUploadedUrl", video.location)
                .put("poster", video.posterLocation).put("posterUploadedUrl", video.posterLocation)
                .put("width", video.width).put("height", video.height).put("size", video.size));
    }

    private static Response error(Request request, String message) {
        try {
            JSONObject json = new JSONObject().put("json", new JSONObject().put("errors",
                    new JSONArray().put(new JSONArray().put("VIDEO_COMMENT").put(message).put("text"))));
            return response(request, json.toString());
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static Response response(Request request, String body) {
        return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                .body(ResponseBody.create(body, JSON)).build();
    }
}
