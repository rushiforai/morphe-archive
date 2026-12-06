/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.restore;

import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;

import app.mix.extension.reddit.ArchiveResponseCache;
import app.mix.extension.reddit.WaybackArchive;
import app.mix.extension.syncforreddit.SyncTheme;
import app.mix.extension.syncforreddit.ui.Shimmer;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.HttpUrl;

/** Removes dead Reddit-hosted media from archived posts without removing the posts themselves. */
public final class ArchiveMedia {
    private static final LruCache<String, Boolean> available = new LruCache<>(512);
    private static final ExecutorService checks = Executors.newFixedThreadPool(6);
    private static final ConcurrentHashMap<String, Boolean> pending = new ConcurrentHashMap<>();
    private static final Map<View, String> views = new WeakHashMap<>();
    private static final Map<View, String> previews = new WeakHashMap<>();
    // Pictures that failed this session for a reason other than being gone. Retried after a restart.
    private static final LruCache<String, Boolean> failed = new LruCache<>(512);
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final java.util.Set<String> archived =
            java.util.Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final String MISS_PREFIX = "mix/media-missing/";
    // Sync draws a crosspost's media from the parent copy, so it goes with the post's own dead media.
    private static final String CROSSPOST_MEDIA = "crosspost_parent_list";
    private static final byte[] MISS = {1};
    private static final long MISS_TTL = TimeUnit.DAYS.toMillis(3650);
    private static int wrapperId;

    private ArchiveMedia() {
    }

    public static void schedule(JSONObject post, String userAgent) {
        String link = post == null ? null : link(post);
        if (link == null || link.isEmpty()) return;
        archived.add(link);
        if (post.optBoolean("is_self") || !candidate(post, link)) return;
        if (available.get(link) != null || pending.putIfAbsent(link, true) != null) return;
        JSONObject copy;
        try {
            copy = new JSONObject(post.toString());
        } catch (org.json.JSONException error) {
            pending.remove(link);
            return;
        }
        checks.execute(() -> {
            try {
                stripMissing(copy, userAgent);
            } finally {
                pending.remove(link);
                main.post(() -> updateViews(link));
            }
        });
    }

    public static boolean stripKnown(JSONObject post) {
        if (post == null || post.optBoolean("is_self")) return false;
        JSONObject metadata = post.optJSONObject("media_metadata");
        JSONObject gallery = post.optJSONObject("gallery_data");
        JSONArray items = gallery == null ? null : gallery.optJSONArray("items");
        if (metadata != null && items != null) {
            JSONArray kept = new JSONArray();
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.optJSONObject(i);
                JSONObject media = item == null ? null : metadata.optJSONObject(item.optString("media_id"));
                String source = media == null ? null : imageUrl(media.optJSONObject("s"));
                if (source == null || !knownMissing(source)) kept.put(item);
                else metadata.remove(item.optString("media_id"));
            }
            if (kept.length() == items.length()) return false;
            if (kept.length() == 0) return strip(post);
            try {
                gallery.put("items", kept);
                post.remove(CROSSPOST_MEDIA);
                return true;
            } catch (org.json.JSONException ignored) {
                return false;
            }
        }
        return knownMissing(link(post)) && strip(post);
    }

    private static boolean knownMissing(String url) {
        Boolean cached = available.get(url);
        if (cached != null) return !cached;
        if (ArchiveResponseCache.RESPONSES.get(MISS_PREFIX + url) == null) return false;
        available.put(url, false);
        return true;
    }

    /** Sync's card for [link] is being drawn by [view]. Archived posts shimmer until their picture shows. */
    public static void bind(View view, String link) {
        views.put(view, link);
        previews.remove(view);
    }

    /** The card's picture is [preview]. Known dead pictures drop the card's media box. */
    public static void preview(View view, String preview) {
        String key = previewKey(preview);
        if (key != null) previews.put(view, key);
        updateView(view);
    }

    /** Sync's picture request for [url] found nothing at Reddit or in the archive. */
    public static void markMissing(String url) {
        String key = previewKey(url);
        if (key == null) return;
        available.put(key, false);
        ArchiveResponseCache.RESPONSES.put(MISS_PREFIX + key, MISS, MISS_TTL);
        main.post(() -> {
            for (Map.Entry<View, String> entry : previews.entrySet()) {
                if (key.equals(entry.getValue())) updateView(entry.getKey());
            }
        });
    }

    /** Sync's picture request for [url] failed for another reason, so its card stops waiting for it. */
    public static void markFailed(String url) {
        String key = previewKey(url);
        if (key == null) return;
        failed.put(key, true);
        main.post(() -> {
            for (Map.Entry<View, String> entry : previews.entrySet()) {
                if (key.equals(entry.getValue())) updateView(entry.getKey());
            }
        });
    }

    private static String previewKey(String url) {
        HttpUrl parsed = url == null ? null : HttpUrl.parse(url);
        return parsed == null || !redditImageHost(parsed.host()) ? null
                : "preview:" + parsed.host() + parsed.encodedPath();
    }

    private static void updateViews(String link) {
        for (Map.Entry<View, String> entry : views.entrySet()) {
            if (link.equals(entry.getValue())) updateView(entry.getKey());
        }
    }

    private static View target(View view) {
        if (wrapperId == 0) wrapperId = view.getResources().getIdentifier(
                "image_wrapper", "id", view.getContext().getPackageName());
        return view.getParent() instanceof View parent && parent.getId() == wrapperId ? parent : view;
    }

    private static void updateView(View view) {
        String link = views.get(view);
        String preview = previews.get(view);
        View container = target(view);
        boolean archive = link != null && archived.contains(link);
        boolean missing = archive && Boolean.FALSE.equals(available.get(link))
                || preview != null && knownMissing(preview);
        container.setVisibility(missing ? View.GONE : View.VISIBLE);
        Drawable loading = archive && !missing && preview != null && failed.get(preview) == null
                && view instanceof ImageView image
                ? new Loading(image, link, SyncTheme.text(view.getContext(), true)) : null;
        if (container instanceof android.widget.FrameLayout frame) frame.setForeground(loading);
        else view.setForeground(loading);
    }

    /** Shimmers over an archived post's media until its picture is drawn or the media is found missing. */
    private static final class Loading extends Drawable {
        private final ImageView image;
        private final String link;
        private final int color;

        Loading(ImageView image, String link, int color) {
            this.image = image;
            this.link = link;
            this.color = color;
        }

        @Override
        public void draw(Canvas canvas) {
            if (!link.equals(views.get(image)) || image.getDrawable() != null
                    && !pending.containsKey(link)) return;
            Rect bounds = getBounds();
            Shimmer.draw(canvas, color, bounds.left, bounds.top, bounds.width(), bounds.height(), 0, false);
            invalidateSelf();
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @SuppressWarnings("deprecation") // Abstract in Drawable, so it must be implemented.
        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static String link(JSONObject post) {
        return post.optString("url_overridden_by_dest", post.optString("url"));
    }

    private static boolean candidate(JSONObject post, String link) {
        return candidate(link) || post.optJSONObject("gallery_data") != null;
    }

    private static boolean candidate(String link) {
        HttpUrl url = HttpUrl.parse(link);
        return url != null && ("i.redd.it".equals(url.host())
                || "www.reddit.com".equals(url.host()) && url.encodedPath().startsWith("/gallery/"));
    }

    private static boolean stripMissing(JSONObject post, String userAgent) {
        if (post == null || post.optBoolean("is_self")) return false;
        JSONObject metadata = post.optJSONObject("media_metadata");
        JSONObject gallery = post.optJSONObject("gallery_data");
        JSONArray items = gallery == null ? null : gallery.optJSONArray("items");
        if (metadata != null && items != null) {
            JSONArray kept = new JSONArray();
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.optJSONObject(i);
                JSONObject media = item == null ? null : metadata.optJSONObject(item.optString("media_id"));
                String source = media == null ? null : imageUrl(media.optJSONObject("s"));
                if (source == null || !missing(source, null, userAgent)) kept.put(item);
                else metadata.remove(item.optString("media_id"));
            }
            if (kept.length() == items.length()) {
                available.put(link(post), true);
                return false;
            }
            if (kept.length() > 0) {
                available.put(link(post), true);
                try {
                    gallery.put("items", kept);
                    post.remove(CROSSPOST_MEDIA);
                } catch (org.json.JSONException ignored) {
                    return false;
                }
                return true;
            }
            available.put(link(post), false);
            return strip(post);
        }

        String direct = link(post);
        HttpUrl url = HttpUrl.parse(direct);
        if (url == null || !"i.redd.it".equals(url.host())) return false;
        JSONObject preview = post.optJSONObject("preview");
        JSONArray images = preview == null ? null : preview.optJSONArray("images");
        JSONObject first = images == null ? null : images.optJSONObject(0);
        String source = imageUrl(first == null ? null : first.optJSONObject("source"));
        return missing(direct, source, userAgent) && strip(post);
    }

    private static String imageUrl(JSONObject image) {
        if (image == null) return null;
        String url = image.optString("u", image.optString("url"));
        return url.isEmpty() ? null : url.replace("&amp;", "&");
    }

    private static boolean missing(String direct, String preview, String userAgent) {
        Boolean cached = available.get(direct);
        if (cached != null) return !cached;
        if (knownMissing(direct)) return true;
        int directStatus = status(direct, userAgent);
        if (directStatus != 404) {
            if (directStatus == 200 || directStatus == 206) available.put(direct, true);
            return false;
        }
        if (preview != null) {
            int previewStatus = status(preview, userAgent);
            if (previewStatus != 404) {
                if (previewStatus == 200 || previewStatus == 206) available.put(direct, true);
                return false;
            }
        }
        HttpUrl url = HttpUrl.parse(direct);
        String first = url == null ? direct : url.newBuilder().query(null).build().toString();
        HttpUrl other = preview == null ? null : HttpUrl.parse(preview);
        if (other == null && url != null && "preview.redd.it".equals(url.host())) {
            other = url.newBuilder().host("i.redd.it").build();
        }
        String second = other == null ? null : other.newBuilder().query(null).build().toString();
        if (!noCapture(first, userAgent)
                || second != null && !second.equals(first) && !noCapture(second, userAgent)) return false;
        available.put(direct, false);
        ArchiveResponseCache.RESPONSES.put(MISS_PREFIX + direct, MISS, MISS_TTL);
        return true;
    }

    private static boolean noCapture(String url, String userAgent) {
        if (WaybackArchive.archiveUrl(url, userAgent) != null) return false;
        return WaybackArchive.confirmedMiss(url);
    }

    private static int status(String link, String userAgent) {
        HttpUrl url = HttpUrl.parse(link);
        if (url == null || !url.isHttps() || !redditImageHost(url.host())) return -1;
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(link).openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(4000);
            if (userAgent != null) connection.setRequestProperty("User-Agent", userAgent);
            int code = connection.getResponseCode();
            if ((code == 200 || code == 206) && connection.getContentLength() <= 2048)
                return 404;
            return code;
        } catch (Exception ignored) {
            return -1;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static boolean redditImageHost(String host) {
        return "i.redd.it".equals(host) || "preview.redd.it".equals(host) || "cf.preview.redd.it".equals(host);
    }

    private static boolean strip(JSONObject post) {
        String permalink = post.optString("permalink");
        if (permalink.isEmpty()) {
            String subreddit = post.optString("subreddit");
            String id = post.optString("id");
            if (subreddit.isEmpty() || id.isEmpty()) return false;
            permalink = "/r/" + subreddit + "/comments/" + id + "/";
        }
        // Sync sizes a media box from the thumbnail's size even when nothing else is left.
        for (String key : new String[]{"preview", "thumbnail", "thumbnail_width", "thumbnail_height", "media",
                "secure_media", "gallery_data", "media_metadata", "post_hint", "url_overridden_by_dest",
                CROSSPOST_MEDIA}) {
            post.remove(key);
        }
        try {
            post.put("is_self", true);
            post.put("is_gallery", false);
            post.put("url", "https://www.reddit.com" + permalink);
            post.put("domain", "self." + post.optString("subreddit"));
            post.put("thumbnail", "self");
            return true;
        } catch (org.json.JSONException ignored) {
            return false;
        }
    }
}
