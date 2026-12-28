/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import app.zaxor.aurora.AuroraHookHealth;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Saves friends' new moments to the gallery, once per moment id. Android 10 and newer only, so no
 * storage permission. Only moments that Locket itself loads into history are seen.
 */
public final class LocketAutoSave {
    private static final String PREFS = "kx_auto_save";
    private static final long MAX_BYTES = 64L << 20;
    private static final long LOOKBACK_SECONDS = 3600;
    private static final Set<String> QUEUED = new HashSet<>();
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    private LocketAutoSave() {}

    /** Hook: constructor arguments of Locket's history photo model. Nothing is changed. */
    public static void historyPhoto(String id, String owner, String imageUrl, String videoUrl, long seconds,
                                    int nanos, String clientId, String ownerName, boolean own) {
        if (own || id == null || id.isEmpty() || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return;
        if (!LocketSettings.isActive(LocketPatchFeature.AUTO_SAVE)) return;
        Context context = LocketSettings.appContext();
        if (context == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long since = prefs.getLong("since", 0);
        if (since == 0) {
            since = System.currentTimeMillis() / 1000 - LOOKBACK_SECONDS;
            prefs.edit().putLong("since", since).apply();
        }
        if (!isNew(seconds, since)) return;
        String address = videoUrl != null && videoUrl.startsWith("https://") ? videoUrl : imageUrl;
        if (address == null || !address.startsWith("https://") || prefs.contains("id_" + id)) return;
        synchronized (QUEUED) {
            if (!QUEUED.add(id)) return;
        }
        ContentResolver resolver = context.getContentResolver();
        WORKER.execute(() -> {
            if (download(resolver, address, id)) {
                prefs.edit().putBoolean("id_" + id, true).apply();
                AuroraHookHealth.recordHookHit("locket_auto_save");
            } else {
                // Let a later load of the same moment try again.
                synchronized (QUEUED) {
                    QUEUED.remove(id);
                }
            }
        });
    }

    static boolean isNew(long seconds, long since) {
        return seconds >= since;
    }

    /** MIME type from the first bytes, or null when the file is not a photo or video. */
    static String mime(byte[] head, int length) {
        if (length < 12) return null;
        if (head[4] == 'f' && head[5] == 't' && head[6] == 'y' && head[7] == 'p') {
            String brand = "" + (char) head[8] + (char) head[9] + (char) head[10] + (char) head[11];
            if (brand.startsWith("hei") || brand.equals("mif1")) return "image/heic";
            if (brand.equals("avif")) return "image/avif";
            return "video/mp4";
        }
        return LocketSentPhoto.mime(length == head.length ? head : java.util.Arrays.copyOf(head, length));
    }

    private static boolean download(ContentResolver resolver, String address, String id) {
        HttpURLConnection connection = null;
        Uri uri = null;
        try {
            connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(20_000);
            if (connection.getResponseCode() != 200) return false;
            try (InputStream in = connection.getInputStream()) {
                byte[] buffer = new byte[65536];
                int filled = 0;
                for (int count; filled < 16 && (count = in.read(buffer, filled, buffer.length - filled)) >= 0; ) {
                    filled += count;
                }
                String mime = mime(buffer, filled);
                if (mime == null) return false;
                boolean video = mime.startsWith("video/");
                String extension = video ? "mp4" : mime.endsWith("jpeg") ? "jpg" : mime.substring(6);
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME,
                        "Locket_" + id.replaceAll("[^A-Za-z0-9_-]", "") + "." + extension);
                values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, video ? "Movies/Locket" : "Pictures/Locket");
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                uri = resolver.insert(video ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                        : MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return false;
                try (OutputStream out = resolver.openOutputStream(uri)) {
                    if (out == null) throw new IOException("No output stream");
                    long total = 0;
                    for (int count = filled; count >= 0; count = in.read(buffer)) {
                        if ((total += count) > MAX_BYTES) throw new IOException("Moment too large");
                        out.write(buffer, 0, count);
                    }
                }
                values.clear();
                values.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(uri, values, null, null);
                return true;
            }
        } catch (IOException | RuntimeException failed) {
            // Never leave a half-written entry behind.
            if (uri != null) resolver.delete(uri, null, null);
            return false;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
