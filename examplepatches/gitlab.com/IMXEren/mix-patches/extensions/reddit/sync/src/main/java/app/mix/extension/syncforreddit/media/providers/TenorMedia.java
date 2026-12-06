/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.media.providers;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.view.View;

import app.mix.extension.syncforreddit.media.cache.MediaCache;
import app.mix.extension.syncforreddit.media.inline.InlineLinkedImages;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;

import okhttp3.Call;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public final class TenorMedia {
    private static final String TAG = "MixSyncTenor";
    private static final long MAX_POSTER_BYTES = 2 * 1024 * 1024;
    private static final String PAGE_HOST = "tenor.com";
    private static final Pattern MEDIA_HOST = Pattern.compile("media[0-9]*\\.tenor\\.com");
    private static final Map<String, Media> MEDIA = Collections.synchronizedMap(
            new LinkedHashMap<String, Media>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Media> eldest) {
                    return size() > 64;
                }
            });

    private TenorMedia() {
    }

    public static String holdUrl(String source) {
        String gif = gifFor(source);
        return gif != null ? gif : source;
    }

    /** Opens a Tenor page link in Sync's own viewer, resolving its GIF first when not known yet. */
    public static void open(View view, String source) {
        String expanded = expandedFor(source);
        if (expanded != null) {
            openViewer(view, expanded);
            return;
        }
        new Thread(() -> {
            String gif = null;
            try {
                prefetchTarget(source);
                gif = expandedFor(source);
            } catch (IOException | RuntimeException error) {
                Log.i(TAG, "openFailure=" + error.getClass().getSimpleName());
            }
            // Without a resolved GIF the page opens as Sync would have opened it.
            String target = gif != null ? gif : source;
            view.post(() -> openViewer(view, target));
        }, "tenor-open").start();
    }

    /** Hands a link to Sync's own link handling. Filled in by the patch. */
    public static void openViewer(View view, String url) {
        throw new IllegalStateException("Sync link bridge not installed");
    }

    public static String expandedFor(String source) {
        HttpUrl url = HttpUrl.parse(source);
        if (url == null || !isTenorLanding(source)) return null;
        Media media = MEDIA.get(landingKey(url));
        if (media == null) return null;
        return media.image.toString();
    }

    public static String inlineVideo(String source) {
        HttpUrl url = HttpUrl.parse(source);
        if (url == null || !isTenorLanding(source) || !animationsEnabled()) return null;
        Media media = MEDIA.get(landingKey(url));
        return media == null || media.inline == null ? null : media.inline.toString();
    }

    public static int[] inlineDimensions(String source) {
        HttpUrl url = HttpUrl.parse(source);
        if (url == null || !isTenorLanding(source) || !animationsEnabled()) return null;
        Media media = MEDIA.get(landingKey(url));
        return media == null || media.inline == null || media.width <= 0 || media.height <= 0
                ? null : new int[]{media.width, media.height};
    }

    public static void replayInline(String source) {
        if (source == null) return;
        HttpUrl url = HttpUrl.parse(source);
        if (url == null || !isTenorLanding(source) || !animationsEnabled()) return;
        Media media = MEDIA.get(landingKey(url));
        if (media != null && media.inline != null) {
            Log.d(TAG, "replaying cached inline media");
            InlineLinkedImages.videoReady(landingKey(url), media.inline.toString(),
                    media.width, media.height);
        }
    }

    /**
     * Resolves a landing page before it is displayed, so its preview gets its size and video at
     * once. Returns the file the preview will load: the inline video, or the still without it.
     */
    public static String prefetchTarget(String source) throws IOException {
        HttpUrl url = HttpUrl.parse(source);
        if (url == null || !isTenorLanding(source)) return null;
        String key = landingKey(url);
        Media media = MEDIA.get(key);
        if (media == null) {
            String html = MediaCache.fetchText(key, 65536);
            if (html == null) return null;
            media = media(html);
            if (media.image == null) return null;
            MEDIA.put(key, media);
        }
        HttpUrl target = animationsEnabled() ? media.inline : media.poster;
        return target == null ? null : target.toString();
    }

    public static String gifFor(String source) {
        HttpUrl url = HttpUrl.parse(source);
        if (url == null) return null;
        if (isTenorHost(url.host()) && !PAGE_HOST.equals(url.host())) return url.toString();
        Media media = isTenorLanding(source) ? MEDIA.get(landingKey(url)) : null;
        return media == null ? null : media.image.toString();
    }

    public static boolean animationsEnabled() {
        throw new IllegalStateException("Sync animation settings bridge not installed");
    }

    public static boolean isTenorModel(Object model) {
        return model instanceof String && isTenorPage((String) model);
    }

    public static void clickImage(View view, Object span) {
        throw new IllegalStateException("Sync image click bridge not installed");
    }

    public static void holdImage(View view, Object span) {
        throw new IllegalStateException("Sync image hold bridge not installed");
    }

    public static boolean isTenorPage(String source) {
        HttpUrl url = HttpUrl.parse(source);
        return url != null && url.isHttps() && isTenorHost(url.host());
    }

    public static boolean isTenorLanding(String source) {
        HttpUrl url = HttpUrl.parse(source);
        // Share links (tenor.com/<id>.gif) and page links (tenor.com/view/<slug>-<id>).
        return url != null && url.isHttps() && PAGE_HOST.equals(url.host())
                && (url.encodedPath().endsWith(".gif") || url.encodedPath().startsWith("/view/"));
    }

    private static String landingKey(HttpUrl url) {
        return url.newBuilder().fragment(null).build().toString();
    }

    private static boolean isTenorHost(String host) {
        return PAGE_HOST.equals(host) || MEDIA_HOST.matcher(host).matches();
    }

    public static Response resolve(Call.Factory factory, Call call, Response page) {
        try {
            HttpUrl source = call.request().url();
            if (!PAGE_HOST.equals(source.host())
                    || !page.isSuccessful() || page.body() == null
                    || page.body().contentType() == null
                    || !"text".equals(page.body().contentType().type())
                    || !"html".equals(page.body().contentType().subtype())) return page;
            String html = page.peekBody(65536).string();
            Media media = media(html);
            if (media.image == null) return page;
            // The still is the preview either way. With animations on, the GIF plays over it.
            if (animationsEnabled()) {
                MEDIA.put(landingKey(source), media);
                if (media.inline != null) InlineLinkedImages.videoReady(landingKey(source),
                        media.inline.toString(), media.width, media.height);
            }
            Response image = fetchImage(factory, call, media.poster);
            boolean webpPoster = image != null;
            if (image == null && !media.poster.equals(media.image))
                image = fetchImage(factory, call, media.image);
            if (image != null) {
                Response poster = image;
                if (!webpPoster && media.video != null) {
                    try {
                        poster = poster(image);
                    } catch (IOException | RuntimeException error) {
                        Log.i(TAG, "posterFallback=" + error.getClass().getSimpleName());
                    }
                }
                MEDIA.put(landingKey(source), media);
                Log.i(TAG, "posterStatus=" + poster.code() + " posterType="
                        + poster.body().contentType().subtype() + " video=" + (media.inline != null));
                page.close();
                return poster;
            }
        } catch (IOException | RuntimeException error) {
            Log.i(TAG, "resolveFailure=" + error.getClass().getSimpleName());
        }
        return page;
    }

    private static Response fetchImage(Call.Factory factory, Call call, HttpUrl url) throws IOException {
        Request request = call.request().newBuilder().url(url)
                .removeHeader("Authorization").removeHeader("Cookie").build();
        Response image = factory.newCall(request).execute();
        if (image.isSuccessful() && image.body() != null && image.body().contentType() != null
                && "image".equals(image.body().contentType().type())) return image;
        image.close();
        return null;
    }

    private static Response poster(Response image) throws IOException {
        if (!"image/gif".equals(image.body().contentType().toString())) return image;
        long length = image.body().contentLength();
        if (length <= 0 || length > MAX_POSTER_BYTES) return image;
        byte[] header = image.peekBody(10).bytes();
        if (header.length < 10 || header[0] != 'G' || header[1] != 'I' || header[2] != 'F')
            return image;
        int width = (header[6] & 255) | ((header[7] & 255) << 8);
        int height = (header[8] & 255) | ((header[9] & 255) << 8);
        if (width <= 0 || width > 2048 || height <= 0 || height > 2048) return image;
        byte[] bytes = image.peekBody(length + 1).bytes();
        if (bytes.length != length) return image;
        Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        if (bitmap == null) return image;
        try {
            if (bitmap.getWidth() <= 0 || bitmap.getWidth() > 2048
                    || bitmap.getHeight() <= 0 || bitmap.getHeight() > 2048) return image;
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) return image;
            Response response = image.newBuilder().header("Content-Type", "image/png")
                    .removeHeader("Content-Encoding").removeHeader("Content-Length")
                    .body(ResponseBody.create(output.toByteArray(), MediaType.get("image/png"))).build();
            image.close();
            return response;
        } finally {
            bitmap.recycle();
        }
    }

    private static Media media(String html) {
        HttpUrl image = null;
        HttpUrl fallback = null;
        HttpUrl video = null;
        int width = 0, height = 0;
        for (Element meta : Jsoup.parse(html).select("meta")) {
            String name = meta.attr("property");
            if (name.isEmpty()) name = meta.attr("name");
            if ("og:image:width".equalsIgnoreCase(name)) width = dimension(meta.attr("content"));
            if ("og:image:height".equalsIgnoreCase(name)) height = dimension(meta.attr("content"));
            HttpUrl url = HttpUrl.parse(meta.attr("content"));
            if (url == null || !url.isHttps() || !MEDIA_HOST.matcher(url.host()).matches())
                continue;
            if ("og:image".equalsIgnoreCase(name)) image = url;
            else if ("twitter:image".equalsIgnoreCase(name)) fallback = url;
            else if ("og:video".equalsIgnoreCase(name)
                    && url.encodedPath().endsWith(".mp4")) video = url;
        }
        image = image != null ? image : fallback;
        if (image == null) return new Media(null, video, null, null, 16, 9);
        // https://wiki.archiveteam.org/index.php/Tenor#Media
        HttpUrl still = variant(image, "A3", "tenor.webp");
        HttpUrl tiny = variant(image, "P1", "tenor.mp4");
        return new Media(image, video, still != null ? still : image,
                tiny != null ? tiny : video, width > 0 && height > 0 ? width : 16,
                width > 0 && height > 0 ? height : 9);
    }

    private static int dimension(String value) {
        try {
            int size = Integer.parseInt(value);
            return size > 0 && size <= 1024 ? size : 0;
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static HttpUrl variant(HttpUrl original, String format, String filename) {
        int index = "m".equals(original.pathSegments().get(0)) ? 1 : 0;
        if (original.pathSegments().size() <= index) return null;
        String id = original.pathSegments().get(index);
        if (id.length() < 5 || !"AAA".equals(id.substring(id.length() - 5, id.length() - 2)))
            return null;
        return new HttpUrl.Builder().scheme("https").host("media.tenor.com")
                .addPathSegment(id.substring(0, id.length() - 2) + format)
                .addPathSegment(filename).build();
    }

    private static final class Media {
        final HttpUrl image;
        final HttpUrl video;
        final HttpUrl poster;
        final HttpUrl inline;
        final int width;
        final int height;

        Media(HttpUrl image, HttpUrl video, HttpUrl poster, HttpUrl inline, int width, int height) {
            this.image = image;
            this.video = video;
            this.poster = poster;
            this.inline = inline;
            this.width = width;
            this.height = height;
        }
    }
}
