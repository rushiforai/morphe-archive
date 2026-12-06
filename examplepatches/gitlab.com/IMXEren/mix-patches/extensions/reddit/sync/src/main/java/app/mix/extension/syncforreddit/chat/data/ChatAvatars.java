/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.data;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.morphe.extension.shared.Utils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.Cache;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/** Loads Matrix media thumbnails (avatars, inline images) into chat rows. */
public final class ChatAvatars {
    public interface Callback {
        void complete(Bitmap bitmap);
    }

    // Decoded at the size shown, an avatar is a few dozen KB, so this holds a few hundred.
    private static final int CACHE_KB = 16 * 1024;
    private static final LruCache<String, Bitmap> CACHE = new LruCache<String, Bitmap>(CACHE_KB) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return Math.max(1, value.getByteCount() / 1024);
        }
    };
    /** Loads in flight, so rows showing the same picture share one download. */
    private static final Map<String, List<Callback>> WAITING = new HashMap<>();
    private static final ExecutorService IO = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final String DISK_CACHE = "mix_chat_media";
    private static final long DISK_CACHE_BYTES = 48L * 1024 * 1024;
    // Profile pictures and chat media are addressed by their content, so a stored copy never goes stale.
    private static final String KEEP = "public, max-age=2592000";
    private static OkHttpClient media;
    // Reddit's default avatars, avatar_default_0.png to avatar_default_7.png.
    private static final String DEFAULT_AVATAR = "https://www.redditstatic.com/avatars/defaults/v2/avatar_default_%d.png";
    private static final int DEFAULT_AVATARS = 8;

    private ChatAvatars() {}

    /** The picture at [url], decoded to fit [sizePx], already loaded or null. */
    public static Bitmap cached(String url, int sizePx) {
        String key = key(url, sizePx);
        return key == null ? null : CACHE.get(key);
    }

    public static void load(String url, int sizePx, Callback callback) {
        String key = key(url, sizePx);
        if (key == null) {
            callback.complete(null);
            return;
        }
        Bitmap cached = CACHE.get(key);
        if (cached != null) {
            callback.complete(cached);
            return;
        }
        synchronized (WAITING) {
            List<Callback> waiting = WAITING.get(key);
            if (waiting != null) {
                waiting.add(callback);
                return;
            }
            waiting = new ArrayList<>();
            waiting.add(callback);
            WAITING.put(key, waiting);
        }
        String account = CurrentAccount.name();
        IO.execute(() -> {
            Bitmap bitmap = account.equalsIgnoreCase(CurrentAccount.name()) ? fetch(url, sizePx) : null;
            if (bitmap != null) CACHE.put(key, bitmap);
            List<Callback> waiting;
            synchronized (WAITING) {
                waiting = WAITING.remove(key);
            }
            Bitmap result = account.equalsIgnoreCase(CurrentAccount.name()) ? bitmap : null;
            MAIN.post(() -> {
                if (waiting != null) for (Callback each : waiting) each.complete(result);
            });
        });
    }

    /**
     * The picture at [url] fitting [sizePx], loading it on the calling thread when it isn't loaded, for
     * work without a screen. Null when it can't be loaded. Not on the main thread.
     */
    public static Bitmap loadNow(String url, int sizePx) {
        Bitmap cached = cached(url, sizePx);
        if (cached != null || url == null || url.isEmpty()) return cached;
        Bitmap bitmap = fetch(url, sizePx);
        String key = key(url, sizePx);
        if (bitmap != null && key != null) CACHE.put(key, bitmap);
        return bitmap;
    }

    /** One of Reddit's coloured default Snoos, picked from [name] so a person always gets the same one. */
    public static String defaultFor(String name) {
        String plain = name == null ? "" : name.replaceFirst("(?i)^u/", "");
        return String.format(java.util.Locale.ROOT, DEFAULT_AVATAR,
                Math.floorMod(plain.toLowerCase(java.util.Locale.ROOT).hashCode(), DEFAULT_AVATARS));
    }

    private static String key(String url, int sizePx) {
        String account = CurrentAccount.name();
        if (url == null || url.isEmpty() || account == null) return null;
        return account + '\u0000' + sizePx + '\u0000' + url;
    }

    /** Hosts Reddit serves profile pictures from: uploaded icons, avatar headshots and defaults. */
    static boolean redditHost(String host) {
        return "styles.redditmedia.com".equals(host) || "i.redd.it".equals(host)
                || "www.redditstatic.com".equals(host);
    }

    /** Decodes [url] no smaller than [sizePx], skipping the pixels a small avatar never shows. */
    private static Bitmap fetch(String url, int sizePx) {
        byte[] bytes = bytes(url);
        if (bytes == null) return null;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 1;
        while (Math.min(bounds.outWidth, bounds.outHeight) / (options.inSampleSize * 2) >= sizePx)
            options.inSampleSize *= 2;
        Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        if (bitmap == null || Math.min(bitmap.getWidth(), bitmap.getHeight()) <= sizePx) return bitmap;
        float scale = sizePx / (float) Math.min(bitmap.getWidth(), bitmap.getHeight());
        Bitmap scaled = Bitmap.createScaledBitmap(bitmap, Math.max(1, Math.round(bitmap.getWidth() * scale)),
                Math.max(1, Math.round(bitmap.getHeight() * scale)), true);
        if (scaled != bitmap) bitmap.recycle();
        return scaled;
    }

    /** Reddit chat media or a Reddit-hosted image, with the chat token only for chat media. */
    static byte[] bytes(String url) {
        okhttp3.HttpUrl target = okhttp3.HttpUrl.parse(url);
        if (target == null || !"https".equals(target.scheme())) return null;
        Request.Builder builder = new Request.Builder().url(target);
        if ("matrix.redditspace.com".equals(target.host())
                && target.encodedPath().startsWith("/_matrix/media/v3/")) {
            String token = ChatRepository.mediaToken();
            if (token == null) return null;
            builder.header("Authorization", "Bearer " + token);
        } else if (!redditHost(target.host()) && !ChatGifs.host(target.host())) return null;
        Request request = builder.build();
        try (Response response = media().newCall(request).execute()) {
            if (!response.isSuccessful()) return null;
            ResponseBody body = response.body();
            return body == null ? null : body.bytes();
        } catch (IOException | RuntimeException ignored) {
            return null;
        }
    }

    /** Chat's client with a disk cache, so pictures seen before load without the network. */
    private static synchronized OkHttpClient media() {
        if (media == null) {
            File directory = new File(Utils.getContext().getCacheDir(), DISK_CACHE);
            media = ChatRepository.http().newBuilder()
                    .cache(new Cache(directory, DISK_CACHE_BYTES))
                    .addNetworkInterceptor(chain -> {
                        Response response = chain.proceed(chain.request());
                        String type = response.header("Content-Type", "");
                        if (!response.isSuccessful() || !type.startsWith("image/")) return response;
                        return response.newBuilder().removeHeader("Pragma").removeHeader("Expires")
                                .header("Cache-Control", KEEP).build();
                    })
                    .build();
        }
        return media;
    }
}
