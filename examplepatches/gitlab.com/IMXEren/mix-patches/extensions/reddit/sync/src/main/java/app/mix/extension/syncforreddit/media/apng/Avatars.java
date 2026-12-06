/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.apng;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.TransitionDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.LruCache;
import android.view.View;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Plays animated profile pictures. Reddit serves them as animated PNGs, which Sync's image loader shows
 * still.
 */
@SuppressWarnings("unused")
public final class Avatars {
    private static final int TIMEOUT_MS = 15_000;
    private static final int MAX_BYTES = 4 << 20;
    private static final int MAX_KNOWN = 1000;
    private static final int CACHE_BYTES = 8 << 20;
    // Avatars are small, so frames are drawn at about this size in pixels.
    private static final int FRAME_PX = 128;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService LOADER = Executors.newFixedThreadPool(2);
    /** Whether each picture is animated, so stills are only checked once. */
    private static final Map<String, Boolean> animated = Collections.synchronizedMap(new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > MAX_KNOWN;
        }
    });
    private static final LruCache<String, Entry> entries = new LruCache<>(CACHE_BYTES) {
        @Override
        protected int sizeOf(String key, Entry value) {
            return value.animation.bytes + value.poster.getAllocationByteCount();
        }
    };
    private static final java.util.Set<String> loading = Collections.synchronizedSet(new java.util.HashSet<>());
    /** The picture each avatar view shows now, as rows are reused. Main thread only. */
    private static final Map<ImageView, String> shown = new WeakHashMap<>();

    private Avatars() {
    }

    /**
     * Records that [view] shows the profile picture [url], before or after its still is loaded. True when
     * the animated picture is shown, so the still needn't be loaded. An animated picture not decoded yet
     * replaces the still once it is.
     */
    public static boolean bind(ImageView view, String url) {
        if (!enabledNative()) return false;
        shown.put(view, url);
        if (url == null || !isPng(url) || Boolean.FALSE.equals(animated.get(url))) return false;
        Entry cached = entries.get(url);
        if (cached != null) {
            show(view, cached);
            return true;
        }
        if (loading.add(url)) LOADER.execute(() -> load(url));
        return false;
    }

    private static boolean isPng(String url) {
        int query = url.indexOf('?');
        return (query < 0 ? url : url.substring(0, query)).toLowerCase(java.util.Locale.ROOT).endsWith(".png");
    }

    private static void load(String url) {
        try {
            if (!Boolean.TRUE.equals(animated.get(url))) {
                byte[] head = read(url, Apng.HEAD_BYTES);
                boolean moving = head != null && Apng.animated(head, head.length);
                if (head != null) animated.put(url, moving);
                if (!moving) return;
            }
            byte[] data = read(url, MAX_BYTES);
            Apng.Animation animation = data == null ? null : Apng.parse(data);
            Bitmap first = animation == null ? null : new Apng.Player(animation, FRAME_PX, true).render();
            if (first == null) {
                animated.put(url, false);
                return;
            }
            Entry entry = new Entry(animation, first.copy(Bitmap.Config.ARGB_8888, false));
            entries.put(url, entry);
            MAIN.post(() -> {
                for (Map.Entry<ImageView, String> view : new java.util.ArrayList<>(shown.entrySet())) {
                    if (url.equals(view.getValue())) show(view.getKey(), entry);
                }
            });
        } catch (IOException | RuntimeException error) {
            Log.w("MixSync", "Animated avatar unavailable: " + error.getClass().getSimpleName());
        } finally {
            loading.remove(url);
        }
    }

    /** The first [limit] bytes of [url], or null when it can't be read. */
    private static byte[] read(String url, int limit) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while (output.size() < limit && (read = input.read(buffer, 0, Math.min(buffer.length, limit - output.size()))) > 0) {
                    output.write(buffer, 0, read);
                }
                return output.toByteArray();
            }
        } finally {
            connection.disconnect();
        }
    }

    private static void show(ImageView view, Entry entry) {
        clearNative(view);
        // Sync's own image views only draw a few drawable types, among them a transition, whose first
        // layer is drawn until it is started.
        Drawable avatar = new AnimatedApng(entry.animation, new Apng.Player(entry.animation, FRAME_PX, true), entry.poster, false);
        view.setImageDrawable(new TransitionDrawable(new Drawable[]{avatar, avatar}));
    }

    /** A parsed animated picture and its first frame, shown at once while the next is drawn. */
    private static final class Entry {
        final Apng.Animation animation;
        final Bitmap poster;

        Entry(Apng.Animation animation, Bitmap poster) {
            this.animation = animation;
            this.poster = poster;
        }
    }

    // Bridge to Sync, written during patching.

    /** Whether the Animated profile pictures patch is applied. */
    public static boolean enabledNative() {
        return false;
    }

    /** Cancels Sync's image load into [view]. */
    public static void clearNative(View view) {
        throw new UnsupportedOperationException();
    }
}
