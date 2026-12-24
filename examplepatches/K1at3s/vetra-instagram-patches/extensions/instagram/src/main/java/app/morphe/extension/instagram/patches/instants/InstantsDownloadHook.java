/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.instants;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.db.PikoInstantsDb;
import app.morphe.extension.instagram.entity.MediaData;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Records each view-once Instant as the app builds it, so it can be re-viewed and downloaded later
 * from {@link InstantsVaultActivity}.
 */
@SuppressWarnings("unused")
public class InstantsDownloadHook {

    /** The item constructor runs again whenever the app rebuilds an item. */
    private static volatile String sLastCapturedKey;
    private static final ExecutorService PREFETCH_POOL = Executors.newSingleThreadExecutor();

    /** Called from the per-instant item's constructor with that instant's Media. */
    public static void noteInstantMedia(Object media) {
        try {
            if (media == null) return;
            if (!SharedPref.getBooleanPref(Settings.INSTANTS_DOWNLOAD)) return;

            captureMedia(media);
        } catch (Throwable t) {
            Logger.printException(() -> "instants capture: noteInstantMedia failed", t);
        }
    }

    private static void captureMedia(Object media) {
        try {
            MediaData md = new MediaData(media);

            String id = safeStr(md::getMediaPkId);
            if (id == null || id.isEmpty()) {
                String postId = safeStr(md::getPostID);
                if (postId != null && !postId.isEmpty() && !"0".equals(postId)) {
                    id = postId;
                }
            }
            if (id == null || id.isEmpty()) return;

            String imageUrl = safeStr(() -> md.getImageLink());
            String videoUrl = safeStr(() -> md.getVideoLink());
            boolean hasImage = isHttpUrl(imageUrl);
            boolean hasVideo = isHttpUrl(videoUrl);
            // Never record an empty placeholder before Instagram populates the media's CDN URLs.
            if (!hasImage && !hasVideo) return;

            boolean isVideo = safeBool(() -> md.isVideo()) || hasVideo;
            String dedupKey = id + "|" + (hasVideo ? videoUrl : imageUrl);
            if (dedupKey.equals(sLastCapturedKey)) return;

            Context ctx = Utils.getContext();
            if (ctx == null) return;

            String username = safeStr(() -> md.getUserData().getUsername());
            String userId = safeStr(() -> md.getUserData().getUserId());
            // Skip Instagram's anonymous NUX/onboarding demo cards ("@Someone" stock photos)
            // which have neither a real sender username nor a user ID.
            boolean hasUser = (username != null && !username.isEmpty())
                    || (userId != null && !userId.isEmpty());
            if (!hasUser) return;

            Long takenAtMillis = safeTakenAtMillis(md);
            String shortcode = safeStr(md::getShortcode);

            PikoInstantsDb db = PikoInstantsDb.getInstance(ctx);
            db.upsert(id, username, userId, hasImage ? imageUrl : null,
                    hasVideo ? videoUrl : null, isVideo, takenAtMillis, shortcode);
            sLastCapturedKey = dedupKey;

            // Pre-cache the thumbnail while the ephemeral CDN URL is guaranteed live.
            if (hasImage) {
                prefetchThumb(ctx.getApplicationContext(), id, imageUrl);
            }
        } catch (Throwable t) {
            Logger.printException(() -> "instants capture: captureMedia failed", t);
        }
    }

    static File thumbCacheFile(Context ctx, String mediaId) {
        if (ctx == null || mediaId == null || mediaId.isEmpty()) return null;
        String safeName = mediaId.replaceAll("[^a-zA-Z0-9._-]", "_");
        return new File(new File(ctx.getCacheDir(), "instants_thumbs"), safeName + ".jpg");
    }

    private static void prefetchThumb(Context ctx, String mediaId, String imageUrl) {
        PREFETCH_POOL.execute(() -> {
            HttpURLConnection conn = null;
            try {
                File out = thumbCacheFile(ctx, mediaId);
                if (out == null || (out.isFile() && out.length() > 0)) return;
                File dir = out.getParentFile();
                if (dir != null && !dir.isDirectory() && !dir.mkdirs()) return;

                conn = (HttpURLConnection) new URL(imageUrl).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(15000);
                conn.setInstanceFollowRedirects(true);
                conn.setRequestProperty("User-Agent", "Instagram Android");
                if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) return;

                try (InputStream in = new BufferedInputStream(conn.getInputStream())) {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
                    byte[] data = bos.toByteArray();
                    Bitmap bmp = BitmapFactory.decodeByteArray(data, 0, data.length);
                    if (bmp == null) return;
                    try (FileOutputStream fos = new FileOutputStream(out)) {
                        bmp.compress(Bitmap.CompressFormat.JPEG, 85, fos);
                    } finally {
                        bmp.recycle();
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private static boolean isHttpUrl(String url) {
        return url != null && (url.startsWith("http://") || url.startsWith("https://"));
    }

    // ---- best-effort helpers ----

    private static Long safeTakenAtMillis(MediaData media) {
        try {
            Long seconds = media.getTakenAtSeconds();
            return seconds == null || seconds <= 0 ? null : Math.multiplyExact(seconds, 1000L);
        } catch (Exception | LinkageError e) {
            return null;
        }
    }

    private interface StrCall { String get() throws Exception; }
    private interface BoolCall { boolean get() throws Exception; }

    private static String safeStr(StrCall c) {
        try { return c.get(); } catch (Throwable t) { return null; }
    }

    private static boolean safeBool(BoolCall c) {
        try { return c.get(); } catch (Throwable t) { return false; }
    }
}
