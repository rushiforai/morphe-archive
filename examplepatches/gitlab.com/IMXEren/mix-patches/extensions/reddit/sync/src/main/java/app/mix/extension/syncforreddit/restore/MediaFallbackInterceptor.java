/*
 * Copyright 2026 IMXEren, wchill.
 * https://gitlab.com/IMXEren/mix-patches
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.restore;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;
import android.util.LruCache;

import androidx.annotation.NonNull;

import app.mix.extension.syncforreddit.media.MediaLinks;
import app.mix.extension.syncforreddit.media.ProxyRoutes;
import app.mix.extension.syncforreddit.media.providers.GfycatMedia;
import app.mix.extension.syncforreddit.media.providers.ImgurMedia;
import app.mix.extension.reddit.ArchiveResponseCache;
import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.reddit.WaybackArchive;
import app.morphe.extension.shared.Utils;
import app.mix.extension.shared.fixes.redgifs.RedgifsTokenManager;

import app.mix.extension.syncforreddit.oauth.OAuthClientSettings;

import org.json.JSONArray;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.regex.Matcher;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public final class MediaFallbackInterceptor implements Interceptor {
    private static final LruCache<String, Boolean> unavailableImgur = new LruCache<>(128);
    private static boolean unavailableLoaded;
    private static final LruCache<String, JSONObject> redgifsUrls = new LruCache<>(128);
    private static final LruCache<String, MissingGif> unavailableRedgifs = new LruCache<>(128);
    private static final long UNAVAILABLE_GIF_TTL_MS = 60 * 60 * 1000L;
    private static byte[] deletedGifPng;
    private static byte[] notFoundGifPng;
    private static final LruCache<String, String> gfycatVideos = new LruCache<>(128);

    private static final int MIN_FULL_PREVIEW_WIDTH = 320;
    private static final long MAX_FRAME_SOURCE_BYTES = 16L << 20;
    /** Marks a card still with the full image it was reduced from. */
    private static final String ORIGINAL_PARAM = "mix_original";
    private static final LruCache<String, byte[]> frames = new LruCache<>(16);
    private static final java.util.concurrent.ConcurrentHashMap<String, Object> FRAME_LOCKS =
            new java.util.concurrent.ConcurrentHashMap<>();

    /** Answers Sync's image loader, which asks for stills: a removed video is answered with its first frame. */
    private final boolean stills;

    public MediaFallbackInterceptor() {
        this(false);
    }

    private MediaFallbackInterceptor(boolean stills) {
        this.stills = stills;
    }

    /**
     * A removed post's card loads Imgur's reduced still (the image's name plus "h"). It is marked with
     * the full image, which is what the archive holds when the still is gone.
     */
    public static String cardUrl(String link, String preview) {
        if (link == null || preview == null || !UndeleteSettings.undeleteEnabled()) return preview;
        Uri image = Uri.parse(link);
        Uri thumbnail = Uri.parse(preview);
        if (!"https".equals(image.getScheme()) || !"https".equals(thumbnail.getScheme())
                || !ImgurMedia.FILE_HOST.equals(image.getHost())
                || !ImgurMedia.FILE_HOST.equals(thumbnail.getHost()) || !MediaLinks.isImage(link))
            return preview;
        String filename = image.getLastPathSegment();
        String resized = thumbnail.getLastPathSegment();
        if (filename == null || resized == null) return preview;
        int extension = filename.lastIndexOf('.');
        if (extension < 0 || !resized.equals(filename.substring(0, extension) + "h"
                + filename.substring(extension)) || thumbnail.getQuery() != null) return preview;
        return thumbnail.buildUpon().appendQueryParameter(ORIGINAL_PARAM, link)
                .appendQueryParameter("mix_preview", "1").build().toString();
    }

    /** For Sync's image loader, which loads a GIF post's card from its .gifv link. */
    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        ArchiveResponseCache.initialize(Utils.getContext());
        return builder.addInterceptor(new MediaFallbackInterceptor(true));
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        String host = request.url().host();

        if ("GET".equals(request.method()) && "api.gfycat.com".equals(host)
                && request.url().encodedPath().startsWith("/v1/gfycats/")
                && UndeleteSettings.undeleteEnabled()) {
            String id = request.url().pathSegments().get(request.url().pathSize() - 1);
            String video = archivedGfycatVideo(id, request);
            if (video != null) {
                try {
                    JSONObject item = new JSONObject().put("mp4Url", video).put("mobileUrl", video);
                    return DeletedContentInterceptor.jsonResponse(request,
                            new JSONObject().put("gfyItem", item).toString());
                } catch (org.json.JSONException e) {
                    throw new IOException("Gfycat metadata invalid", e);
                }
            }
        }
        boolean image = ImgurMedia.FILE_HOST.equals(host) || "i.redd.it".equals(host)
                || redditPreview(host);
        boolean proxy = ProxyRoutes.HOST.equals(host);
        if ("GET".equals(request.method()) && proxy
                && request.url().encodedPath().startsWith(ProxyRoutes.VIDEO_PATH)) {

            String provider = request.url().encodedPath().substring(ProxyRoutes.VIDEO_PATH.length()).split("/", 2)[0];
            try {
                Response proxied = proxyVideo(chain, request);
                if (Diagnostics.tracing()) Diagnostics.trace("MixSyncMedia", "proxy video " + provider + " code=" + proxied.code());
                return proxied;
            } catch (IOException | RuntimeException error) {
                if (Diagnostics.tracing()) Diagnostics.trace("MixSyncMedia", "proxy video " + provider + " failed "
                        + error.getClass().getSimpleName());
                throw error;
            }
        }
        boolean imgurApiAlbum = "api.imgur.com".equals(host)
                && request.url().encodedPath().matches("/3/album/[A-Za-z0-9]+");
        if ("GET".equals(request.method()) && imgurApiAlbum && UndeleteSettings.undeleteEnabled()) {
            return imgurAlbum(chain, request);
        }
        if ("GET".equals(request.method()) && proxy
                && request.url().encodedPath().startsWith(ProxyRoutes.PREVIEW_PATH)) {
            String[] parts = request.url().encodedPath().substring(ProxyRoutes.PREVIEW_PATH.length())
                    .split("/", 2);
            if (parts.length == 2) {
                return providerPreview(chain, request, parts[0], Uri.decode(parts[1]));
            }
        }
        boolean gfycat = "gfycat.com".equals(host) || "www.gfycat.com".equals(host)
                || "thumbs.gfycat.com".equals(host);
        if ("GET".equals(request.method()) && gfycat && UndeleteSettings.undeleteEnabled()) {
            Response original;
            try {
                original = chain.proceed(request);
                if (original.isSuccessful() && isImage(original)) return original;
            } catch (IOException error) {
                return gfycatFallback(chain, request, null, error);
            }
            return gfycatFallback(chain, request, original, null);
        }
        if (!UndeleteSettings.undeleteEnabled()
                || !"GET".equals(request.method()) || !image && !proxy) return ImgurMedia.asMissing(chain.proceed(request));
        boolean reddit = "i.redd.it".equals(host) || redditPreview(host);
        Response response;
        try {
            response = chain.proceed(request);
        } catch (IOException error) {
            if (reddit) ArchiveMedia.markFailed(request.url().toString());
            throw error;
        }
        boolean video = ImgurMedia.FILE_HOST.equals(host) && ImgurMedia.isVideoFile(request.url().pathSize() == 1 ? request.url().pathSegments().get(0) : null);
        // Imgur redirects a removed video to its home page, which refuses the player's byte ranges.
        if (video && stills) return isVideo(response) ? response : archivedImgurStill(request, response);
        if (video) return isVideo(response) ? response : archivedImgurVideo(request, response);
        boolean imgurUnavailable = response.isSuccessful()
                && ImgurMedia.isRemovalNotice(host, response.header("ETag"));
        if (response.code() != 404 && !imgurUnavailable) {
            if (reddit && !response.isSuccessful()) ArchiveMedia.markFailed(request.url().toString());
            return response;
        }
        String original = image ? request.url().toString() : sourceUrl(request);
        if (redditPreview(host)) {
            original = request.url().newBuilder().query(null).build().toString();
        }
        if (imgurUnavailable) {
            String sourceUrl = request.url().queryParameter(ORIGINAL_PARAM);
            HttpUrl source = sourceUrl == null ? null : HttpUrl.parse(sourceUrl);
            if (source != null && source.isHttps() && ImgurMedia.FILE_HOST.equals(source.host())) {
                original = source.toString();
            }
        }
        if (original == null) return response;
        Response archive = WaybackArchive.fetch(original, request);
        if (archive != null && image && !isImage(archive)) {
            archive.close();
            archive = null;
        }
        if (archive == null && image && request.url().query() != null
                && !redditPreview(host)) {
            archive = WaybackArchive.fetch(request.url().newBuilder().query(null).build().toString(), request);
            if (archive != null && !isImage(archive)) {
                archive.close();
                archive = null;
            }
        }
        if (archive == null && redditPreview(host)) {
            archive = WaybackArchive.fetch(request.url().newBuilder().host("i.redd.it")
                    .query(null).build().toString(), request);
            if (archive != null && !isImage(archive)) {
                archive.close();
                archive = null;
            }
        }
        if (archive == null && imgurUnavailable) {
            String jpg = original.replaceFirst("(?i)\\.(?:jpeg|png|webp)(?:\\?.*)?$", ".jpg");
            if (!jpg.equals(original)) archive = WaybackArchive.fetch(jpg, request);
        }

        if (proxy && (archive == null || !isImage(archive))) {
            // An imgur.com page link: its archived page is not the image, the direct file is.
            for (String file : ImgurMedia.pageFiles(original)) {
                if (archive != null) archive.close();
                archive = WaybackArchive.fetch(file, request);
                if (archive != null && isImage(archive)) break;
            }
        }
        if (archive == null && imgurUnavailable) {
            // Imgur's still of a removed video, rebuilt from the archived video.
            Response frame = archivedVideoFrame(request);
            if (frame != null) {
                response.close();
                return frame;
            }
        }
        if (archive == null) {
            if (reddit && response.code() == 404 && WaybackArchive.confirmedMiss(original)) {
                ArchiveMedia.markMissing(request.url().toString());
            } else if (reddit) {
                ArchiveMedia.markFailed(request.url().toString());
            }
            return ImgurMedia.asMissing(response);
        }
        if (proxy && request.url().encodedPath().startsWith("/a/")) {
            try {
                String album = albumJson(original, archive, request.header("User-Agent"));
                archive.close();
                if (album != null) {
                    response.close();
                    return DeletedContentInterceptor.jsonResponse(request, album);
                }
            } catch (Exception error) {
                Log.w("MixSync", "Archived Imgur album conversion failed", error);
                archive.close();
            }
            return response;
        }
        String type = archive.header("Content-Type");
        if (type == null || !type.startsWith("image/")) {
            archive.close();
            return ImgurMedia.asMissing(response);
        }
        response.close();
        if (imgurUnavailable) {
            rememberUnavailable(original);
            Log.i("MixSync", "Recovered Imgur image from Wayback");
        } else if (redditPreview(host) || "i.redd.it".equals(host)) {
            Log.i("MixSync", "Recovered Reddit image from Wayback");
        }
        return archive.newBuilder().request(request).build();
    }

    public static boolean fullHeightForCard(String url, boolean fullHeight,
                                            boolean inComments, int previewWidth) {
        if (!fullHeight || inComments || previewWidth <= 0
                || previewWidth >= MIN_FULL_PREVIEW_WIDTH
                || !UndeleteSettings.undeleteEnabled()) return fullHeight;
        String key = imgurKey(url);
        return key == null || !isUnavailable(key);
    }

    public static void dropUnavailablePreview(Intent intent) {
        String content = imgurKey(intent.getStringExtra("url_content"));
        if (content != null && isUnavailable(content)) {
            intent.removeExtra("url_preview");
            Log.d("MixSync", "Skipped unavailable Imgur viewer preview");
        }
    }

    private static boolean redditPreview(String host) {
        return "preview.redd.it".equals(host) || "cf.preview.redd.it".equals(host);
    }

    private static String imgurKey(String url) {
        HttpUrl parsed = url == null ? null : HttpUrl.parse(url);
        return parsed != null && ImgurMedia.FILE_HOST.equals(parsed.host()) ? parsed.encodedPath() : null;
    }

    private static synchronized boolean isUnavailable(String key) {
        if (!unavailableLoaded) {
            String stored = Utils.getContext().getSharedPreferences("mix_media", Context.MODE_PRIVATE)
                    .getString("imgur_unavailable", "");
            if (stored != null && !stored.isEmpty()) {
                for (String path : stored.split("\n")) unavailableImgur.put(path, true);
            }
            unavailableLoaded = true;
        }
        return unavailableImgur.get(key) != null;
    }

    private static synchronized void rememberUnavailable(String url) {
        String key = imgurKey(url);
        if (key == null) return;
        isUnavailable(key);
        unavailableImgur.put(key, true);
        String paths = android.text.TextUtils.join("\n", unavailableImgur.snapshot().keySet());
        Utils.getContext().getSharedPreferences("mix_media", Context.MODE_PRIVATE)
                .edit().putString("imgur_unavailable", paths).apply();
    }

    private static Response imgurAlbum(Chain chain, Request request) throws IOException {
        Response original = chain.proceed(request);
        if (original.code() != 404) return original;
        Response archivedApi = WaybackArchive.fetch(request.url().toString(), request);
        if (archivedApi != null) {
            try (Response archive = archivedApi) {
                if (archive.body() != null) {
                    try {
                        JSONObject json = new JSONObject(archive.body().string());
                        if (json.getJSONObject("data").getJSONArray("images").length() > 0) {
                            original.close();
                            Log.i("MixSync", "Recovered Imgur album API from Wayback");
                            return DeletedContentInterceptor.jsonResponse(request, json.toString());
                        }
                    } catch (Exception parseError) {
                        Log.w("MixSync", "Cannot parse archived Imgur album " + request.url().encodedPath(), parseError);
                    }
                }
            }
        }
        String id = request.url().pathSegments().get(request.url().pathSize() - 1);
        String page = "https://imgur.com/a/" + id;
        Response archivedPage = WaybackArchive.fetch(page, request);
        if (archivedPage != null) {
            try (Response archive = archivedPage) {
                String album = albumJson(page, archive, request.header("User-Agent"));
                if (album != null) {
                    original.close();
                    Log.i("MixSync", "Recovered Imgur album from Wayback page");
                    return DeletedContentInterceptor.jsonResponse(request, album);
                }
            } catch (Exception pageError) {
                Log.w("MixSync", "Cannot restore archived Imgur album page " + page, pageError);
            }
        }
        return original;
    }

    /**
     * A Redgifs or Gfycat post's still, from the first source that has one: the provider (Redgifs,
     * or Gfycat's archived poster), the first frame of Gfycat's archived video, Reddit's own still,
     * then the first frame of Reddit's own copy of the video. Only when none has it is the post
     * shown as deleted.
     */
    private static Response providerPreview(Chain chain, Request request, String provider, String id)
            throws IOException {
        boolean gfycat = "gfycat".equals(provider);
        boolean restore = UndeleteSettings.undeleteEnabled();
        if (gfycat && restore) {
            Response archive = WaybackArchive.fetch("https://thumbs.gfycat.com/" + id + "-poster.jpg", request);
            if (archive != null && isImage(archive)) {
                Log.i("MixSync", "Recovered Gfycat poster from Wayback");
                return archive.newBuilder().request(request).build();
            }
            if (archive != null) archive.close();
            String video = archivedGfycatVideo(id, request);
            Response frame = video == null ? null : videoFrame(request, video);
            if (frame != null) {
                Log.i("MixSync", "Recovered Gfycat still from its archived video");
                return frame;
            }
        }
        RedgifsUnavailableException missing = null;
        if (!gfycat) {
            try {
                return redgifsPreview(chain, request, id);
            } catch (RedgifsUnavailableException unavailable) {
                missing = unavailable;
            } catch (IOException error) {
                Log.w("MixSync", "Redgifs still failed: " + error.getClass().getSimpleName());
            }
        }
        HttpUrl still = HttpUrl.parse(String.valueOf(request.url().queryParameter(ProxyRoutes.STILL)));
        if (still != null && still.isHttps() && (still.host().endsWith(".thumbs.redditmedia.com")
                || "preview.redd.it".equals(still.host()) || "external-preview.redd.it".equals(still.host()))) {
            Response thumbnail = chain.proceed(request.newBuilder().url(still).build());
            if (thumbnail.isSuccessful() && isImage(thumbnail)) {
                return thumbnail.newBuilder().request(request).build();
            }
            thumbnail.close();
        }
        HttpUrl video = HttpUrl.parse(String.valueOf(request.url().queryParameter(ProxyRoutes.FRAME)));
        if (video != null && video.isHttps() && "v.redd.it".equals(video.host())) {
            Response frame = videoFrame(request, video.toString());
            if (frame != null) {
                Log.i("MixSync", "Used the first frame of Reddit's video as the still");
                return frame;
            }
        }
        if (missing != null) return unavailableGifPreview(request, missing.status);
        if (!gfycat) throw new IOException("Redgifs still unavailable");
        try {
            return redgifsPreview(chain, request, id);
        } catch (RedgifsUnavailableException unavailable) {
            return unavailableGifPreview(request, unavailable.status);
        }
    }

    private static Response gfycatFallback(Chain chain, Request request, Response original,
                                           IOException error) throws IOException {
        String filename = request.url().pathSegments().get(request.url().pathSize() - 1);
        String id = filename.replaceFirst("-(poster|mobile)\\.jpg$", "");
        String archivedPoster = "thumbs.gfycat.com".equals(request.url().host())
                ? request.url().toString()
                : "https://thumbs.gfycat.com/" + id + "-poster.jpg";
        Response archive = WaybackArchive.fetch(archivedPoster, request);
        if (archive != null && isImage(archive)) {
            if (original != null) original.close();
            Log.i("MixSync", "Recovered Gfycat image from Wayback");
            return archive.newBuilder().request(request).build();
        }
        if (archive != null) archive.close();
        Response fallback = null;
        if (original != null) {
            MediaType type = original.body() == null ? null : original.body().contentType();
            fallback = original.newBuilder().body(ResponseBody.create(new byte[0], type)).build();
            original.close();
        }
        try {
            return redgifsPreview(chain, request, id);
        } catch (IOException migrationError) {
            Log.w("MixSync", "Gfycat to Redgifs migration failed for "
                    + request.url().encodedPath(), migrationError);
            if (fallback != null) return fallback;
            throw error;
        }
    }

    private static Response redgifsPreview(Chain chain, Request original, String id) throws IOException {
        String thumbnail = redgifsUrls(chain, original, id).optString("thumbnail");
        if (!thumbnail.startsWith("https://")) throw new IOException("Redgifs thumbnail unavailable");
        Request image = original.newBuilder().url(thumbnail).removeHeader("Authorization")
                .header("User-Agent", OAuthClientSettings.userAgent()).build();
        Response result = chain.proceed(image);
        if (result.isSuccessful() && isImage(result)) return result.newBuilder().request(original).build();
        int code = result.code();
        result.close();
        throw new IOException("Redgifs thumbnail HTTP " + code);
    }

    private static JSONObject redgifsUrls(Chain chain, Request original, String id) throws IOException {
        String key = id.toLowerCase(Locale.ROOT);
        JSONObject cached = redgifsUrls.get(key);
        if (cached != null) return cached;
        MissingGif missing = unavailableRedgifs.get(key);
        if (missing != null && SystemClock.elapsedRealtime() < missing.expiresAt) {
            throw new RedgifsUnavailableException(missing.status);
        }
        String userAgent = OAuthClientSettings.userAgent();
        String token;
        try {
            token = RedgifsTokenManager.refreshToken(chain, userAgent).getAccessToken();
        } catch (Exception e) {
            throw new IOException("Redgifs token unavailable", e);
        }
        Request metadata = original.newBuilder()
                .url("https://api.redgifs.com/v2/gifs/" + Uri.encode(key))
                .removeHeader("Range")
                .header("Authorization", "Bearer " + token)
                .header("User-Agent", userAgent).build();
        Response response = chain.proceed(metadata);
        if (response.code() == 401) {
            response.close();
            try {
                token = RedgifsTokenManager.refreshToken(chain, userAgent, true).getAccessToken();
            } catch (Exception e) {
                throw new IOException("Redgifs token refresh failed", e);
            }
            response = chain.proceed(metadata.newBuilder()
                    .header("Authorization", "Bearer " + token).build());
        }
        try (Response result = response) {
            if (result.code() == 404 || result.code() == 410) {
                unavailableRedgifs.put(key, new MissingGif(result.code(),
                        SystemClock.elapsedRealtime() + UNAVAILABLE_GIF_TTL_MS));
                Log.i("MixSync", "Redgifs GIF unavailable: " + key + " (HTTP " + result.code() + ")");
                throw new RedgifsUnavailableException(result.code());
            }
            if (!result.isSuccessful() || result.body() == null) {
                throw new IOException("Redgifs metadata HTTP " + result.code());
            }
            JSONObject gif = new JSONObject(result.body().string()).optJSONObject("gif");
            JSONObject urls = gif == null ? null : gif.optJSONObject("urls");
            if (urls == null) throw new IOException("Redgifs video URLs unavailable");
            redgifsUrls.put(key, urls);
            return urls;
        } catch (org.json.JSONException e) {
            throw new IOException("Redgifs metadata invalid", e);
        }
    }

    private static Response unavailableGifPreview(Request request, int status) throws IOException {
        return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").header("Content-Type", "image/png")
                .body(ResponseBody.create(unavailableGifImage(status), MediaType.get("image/png")))
                .build();
    }

    private static synchronized byte[] unavailableGifImage(int status) throws IOException {
        byte[] cached = status == 410 ? deletedGifPng : notFoundGifPng;
        if (cached != null) return cached;
        Bitmap bitmap = Bitmap.createBitmap(640, 360, Bitmap.Config.ARGB_8888);
        try {
            Canvas canvas = new Canvas(bitmap);
            canvas.drawColor(Color.rgb(17, 17, 17));
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setColor(Color.rgb(58, 61, 67));
            paint.setTextSize(84);
            canvas.drawText(status == 410 ? "410" : "404", 320, 162, paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(42);
            canvas.drawText(status == 410 ? "GIF Deleted" : "GIF Not Found", 320, 222, paint);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, bytes)) {
                throw new IOException("Could not render unavailable GIF placeholder");
            }
            byte[] png = bytes.toByteArray();
            if (status == 410) deletedGifPng = png;
            else notFoundGifPng = png;
            return png;
        } finally {
            bitmap.recycle();
        }
    }

    private static final class RedgifsUnavailableException extends IOException {
        final int status;

        RedgifsUnavailableException(int status) {
            this.status = status;
        }
    }

    private static final class MissingGif {
        final int status;
        final long expiresAt;

        MissingGif(int status, long expiresAt) {
            this.status = status;
            this.expiresAt = expiresAt;
        }
    }

    private static Response proxyVideo(Chain chain, Request request) throws IOException {
        if (!UndeleteSettings.undeleteEnabled()) throw new IOException("Restore content disabled");
        String[] parts = request.url().encodedPath().substring(ProxyRoutes.VIDEO_PATH.length())
                .split("/", 2);
        if (parts.length == 2 && parts[1].endsWith(".mp4")) {
            String id = Uri.decode(parts[1].substring(0, parts[1].length() - 4));
            if ("redgifs".equals(parts[0])) return redgifsVideo(chain, request, id);
            if ("gfycat".equals(parts[0])) return gfycatVideo(request, id);
        }
        throw new IOException("Invalid archived video URL");
    }

    private static Response redgifsVideo(Chain chain, Request original, String id) throws IOException {
        JSONObject urls = redgifsUrls(chain, original, id);
        String video = urls.optString("sd");
        if (!video.startsWith("https://")) video = urls.optString("hd");
        if (!video.startsWith("https://")) throw new IOException("Redgifs video unavailable");
        Request request = original.newBuilder().url(video).removeHeader("Authorization")
                .header("User-Agent", OAuthClientSettings.userAgent()).build();
        Response response = chain.proceed(request);
        if (response.isSuccessful() && isVideo(response)) {
            return response.newBuilder().request(original).build();
        }
        int code = response.code();
        response.close();
        throw new IOException("Redgifs video HTTP " + code);
    }

    private static String archivedGfycatVideo(String id, Request original) {
        String cached = gfycatVideos.get(id);
        if (cached != null) return cached;
        String userAgent = original.header("User-Agent");
        for (String candidate : new String[] {
                "https://thumbs.gfycat.com/" + id + "-mobile.mp4",
                "https://giant.gfycat.com/" + id + ".mp4"}) {
            String video = archivedVideo(candidate, original, userAgent, id);
            if (video != null) return video;
        }
        Response page = WaybackArchive.fetch("https://gfycat.com/" + id, original);
        if (page == null) return null;
        try (Response archived = page) {
            if (archived.body() == null) return null;
            Matcher urls = GfycatMedia.VIDEO_LINK.matcher(archived.body().string().replace("\\/", "/"));
            while (urls.find()) {
                String video = archivedVideo(urls.group(), original, userAgent, id);
                if (video != null) return video;
            }
        } catch (Exception e) {
            Log.w("WaybackArchive", "Gfycat page lookup failed", e);
        }
        return null;
    }

    private static String archivedVideo(String candidate, Request original, String userAgent, String id) {
        String url = WaybackArchive.archiveUrl(candidate, userAgent);
        if (url == null) return null;
        Request probe = original.newBuilder().header("Range", "bytes=0-0").build();
        Response video = WaybackArchive.fetch(candidate, probe);
        if (video == null) return null;
        try (Response archived = video) {
            if (!isVideo(archived)) return null;
            gfycatVideos.put(id, url);
            return url;
        }
    }

    private static Response gfycatVideo(Request original, String id) throws IOException {
        String video = archivedGfycatVideo(id, original);
        if (video == null) throw new IOException("Gfycat video not archived");
        Response response = WaybackArchive.replay(video, original);
        if (response == null) throw new IOException("Gfycat archived video unavailable");
        if (isVideo(response)) return response.newBuilder().request(original).build();
        response.close();
        throw new IOException("Gfycat archived video is not a video");
    }

    private static Response archivedImgurVideo(Request request, Response response) {
        String original = request.url().newBuilder().query(null).build().toString();
        String[] candidates = original.endsWith(".mp4") ? new String[] {original}
                : new String[] {original, original.replaceFirst("\\.\\w+$", ".mp4")};
        for (String candidate : candidates) {
            Response archive = WaybackArchive.fetch(candidate, request);
            if (archive == null) continue;
            if (isVideo(archive)) {
                response.close();
                Log.i("MixSync", "Recovered Imgur video from Wayback");
                return archive.newBuilder().request(request).build();
            }
            archive.close();
        }
        return response;
    }

    /**
     * A removed Imgur video asked for as a still: its archived video's first frame, else missing. Its
     * archived .jpg is not used: Imgur answered that with the whole GIF, often over 100 MB.
     */
    private static Response archivedImgurStill(Request request, Response response) {
        String file = request.url().pathSegments().get(0);
        // Sync asks for a size of the video, such as <id>h.gifv.
        String id = ImgurMedia.baseId(file.substring(0, file.indexOf('.')));
        String video = WaybackArchive.archiveUrl(ImgurMedia.file(id, ".mp4"), request.header("User-Agent"));
        Response still = video == null ? null : videoFrame(request, video);
        if (still == null) return ImgurMedia.asMissing(response);
        response.close();
        Log.i("MixSync", "Recovered Imgur video still from Wayback");
        return still;
    }

    /** The first frame of an archived Imgur video, for one of its stills such as the h.jpg poster. */
    private static Response archivedVideoFrame(Request request) {
        String id = ImgurMedia.stillId(request.url().pathSize() == 1 ? request.url().pathSegments().get(0) : null);
        if (id == null) return null;
        String video = WaybackArchive.archiveUrl(ImgurMedia.file(id, ".mp4"),
                request.header("User-Agent"));
        Response frame = video == null ? null : videoFrame(request, video);
        if (frame != null) Log.i("MixSync", "Recovered Imgur video still from Wayback");
        return frame;
    }

    /**
     * The first frame of an archived video, as a still. Archived videos are read from the device,
     * downloaded first when not there yet. Others are streamed only as far as the frame needs.
     * Requests for the same video at once share one download and one frame.
     */
    private static Response videoFrame(Request request, String videoUrl) {
        byte[] jpeg;
        synchronized (frameLock(videoUrl)) {
            jpeg = frames.get(videoUrl);
            if (jpeg == null) {
                jpeg = firstFrame(request, videoUrl);
                if (jpeg != null) frames.put(videoUrl, jpeg);
            }
        }
        FRAME_LOCKS.remove(videoUrl);
        if (jpeg == null) return null;
        return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").header("Content-Type", "image/jpeg")
                .body(ResponseBody.create(jpeg, MediaType.get("image/jpeg"))).build();
    }

    private static Object frameLock(String videoUrl) {
        Object lock = new Object();
        Object existing = FRAME_LOCKS.putIfAbsent(videoUrl, lock);
        return existing != null ? existing : lock;
    }

    private static byte[] firstFrame(Request request, String videoUrl) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            if (WaybackArchive.isReplay(videoUrl)) {
                // Reading a frame straight from the Wayback Machine stalls on its slow replay.
                byte[] video = WaybackArchive.cachedBody(videoUrl);
                if (video == null) video = download(request, videoUrl);
                if (video == null) return null;
                retriever.setDataSource(new BytesSource(video));
            } else {
                retriever.setDataSource(videoUrl, new java.util.HashMap<>());
            }
            Bitmap frame = retriever.getFrameAtTime(0);
            if (frame == null) return null;
            ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
            frame.compress(Bitmap.CompressFormat.JPEG, 90, jpeg);
            frame.recycle();
            return jpeg.toByteArray();
        } catch (RuntimeException error) {
            Log.w("MixSync", "Archived video frame failed: " + error.getClass().getSimpleName());
            return null;
        } finally {
            try {
                retriever.release();
            } catch (IOException | RuntimeException ignored) {
                // Nothing left to free.
            }
        }
    }

    /** A replayed file small enough to hold whole. */
    private static byte[] download(Request request, String replayUrl) {
        Response replay = WaybackArchive.replay(replayUrl, request.newBuilder().removeHeader("Range").build());
        if (replay == null || replay.body() == null) return null;
        try (Response response = replay) {
            long length = response.body().contentLength();
            return length > 0 && length <= MAX_FRAME_SOURCE_BYTES ? response.body().bytes() : null;
        } catch (IOException error) {
            Log.w("MixSync", "Archived video download failed: " + error.getClass().getSimpleName());
            return null;
        }
    }

    private static final class BytesSource extends android.media.MediaDataSource {
        private final byte[] bytes;

        BytesSource(byte[] bytes) {
            this.bytes = bytes;
        }

        @Override
        public int readAt(long position, byte[] buffer, int offset, int size) {
            if (position >= bytes.length) return -1;
            int count = (int) Math.min(size, bytes.length - position);
            System.arraycopy(bytes, (int) position, buffer, offset, count);
            return count;
        }

        @Override
        public long getSize() {
            return bytes.length;
        }

        @Override
        public void close() {
        }
    }

    private static boolean isVideo(Response response) {
        String type = response.header("Content-Type");
        return type != null && type.toLowerCase(Locale.ROOT).startsWith("video/");
    }

    private static boolean isImage(Response response) {
        String type = response.header("Content-Type");
        return type != null && type.toLowerCase(Locale.ROOT).startsWith("image/");
    }

    private static String sourceUrl(Request request) {
        try {
            String path = Uri.decode(request.url().encodedPath());
            int start = path.indexOf("https://");
            if (start < 0) return null;
            String url = path.substring(start);
            HttpUrl parsed = HttpUrl.parse(url);
            if (parsed == null) return null;
            String host = parsed.host();
            if (ImgurMedia.PAGE_HOST.equals(host) || ImgurMedia.FILE_HOST.equals(host)
                    || "i.redd.it".equals(host) || "preview.redd.it".equals(host)) {
                return parsed.toString();
            }
        } catch (Exception parseError) {
            Log.w("MixSync", "Cannot decode media proxy source " + request.url().encodedPath(), parseError);
        }
        return null;
    }

    private static String albumJson(String albumUrl, Response archive, String userAgent) throws Exception {
        HttpUrl parsed = HttpUrl.parse(albumUrl);
        if (parsed == null || !ImgurMedia.PAGE_HOST.equals(parsed.host())) return null;
        String html = archive.body().string();
        String json = null;
        int start = html.indexOf("window.postDataJSON = ");
        if (start >= 0) {
            start += "window.postDataJSON = ".length();
            int end = html.indexOf("</script>", start);
            if (end > start) json = html.substring(start, end).trim().replaceFirst(";\\s*$", "");
        }
        if (json == null) {
            start = html.indexOf("images      : ");
            if (start >= 0) {
                start += "images      : ".length();
                int end = html.indexOf("],\n", start);
                if (end > start) json = html.substring(start, end + 1);
            }
        }
        if (json == null) {
            Element cover = Jsoup.parse(html, albumUrl).select("meta[property=og:image]").first();
            if (cover == null) return null;
            HttpUrl image = HttpUrl.parse(cover.absUrl("content"));
            if (image != null && "web.archive.org".equals(image.host())) {
                String content = cover.attr("content");
                int embedded = content.indexOf("https://" + ImgurMedia.FILE_HOST + "/");
                image = embedded < 0 ? null : HttpUrl.parse(content.substring(embedded));
            }
            if (image == null || !"https".equals(image.scheme())
                    || !ImgurMedia.FILE_HOST.equals(image.host()) || image.pathSegments().size() != 1)
                return null;
            String filename = image.pathSegments().get(0);
            int dot = filename.lastIndexOf('.');
            if (dot < 1) return null;
            switch (filename.substring(dot + 1).toLowerCase(Locale.ROOT)) {
                case "jpg": case "jpeg": case "png": case "gif": case "webp": break;
                default: return null;
            }
            String original = image.newBuilder().query(null).build().toString();
            String snapshot = WaybackArchive.archiveUrl(original, userAgent);
            if (snapshot == null && original.endsWith(".jpeg")) {
                original = original.substring(0, original.length() - 5) + ".jpg";
                snapshot = WaybackArchive.archiveUrl(original, userAgent);
            }
            if (snapshot == null) return null;
            JSONObject item = new JSONObject().put("link", snapshot).put("width", 0).put("height", 0);
            return new JSONObject().put("data", new JSONObject().put("images", new JSONArray().put(item)))
                    .put("status", 200).put("success", true).toString();
        }
        JSONArray items = json.startsWith("[") ? new JSONArray(json)
                : new JSONObject(json).optJSONArray("items");
        if (items == null || items.length() == 0) return null;
        String archiveUrl = archive.request().url().toString();
        int timestampStart = archiveUrl.indexOf("/web/") + 5;
        int timestampEnd = archiveUrl.indexOf("if_/", timestampStart);
        if (timestampStart < 5 || timestampEnd <= timestampStart) return null;
        String timestamp = archiveUrl.substring(timestampStart, timestampEnd);
        JSONArray images = new JSONArray();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            String hash = item.optString("hash");
            String ext = item.optString("ext");
            if (hash.isEmpty() || !ext.startsWith(".")) continue;
            String original = ImgurMedia.file(hash, ext);
            JSONObject image = new JSONObject(item.toString());
            image.put("link", "https://web.archive.org/web/" + timestamp + "if_/" + original);
            image.put("width", item.optInt("width"));
            image.put("height", item.optInt("height"));
            images.put(image);
        }
        if (images.length() == 0) return null;
        return new JSONObject().put("data", new JSONObject().put("images", images))
                .put("status", 200).put("success", true).toString();
    }
}
