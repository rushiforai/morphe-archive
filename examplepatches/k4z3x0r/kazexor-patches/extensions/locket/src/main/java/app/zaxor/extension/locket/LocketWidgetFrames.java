/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.AtomicFile;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;

/** Owns normalized local PNG frames and limits the decoded frame cache. */
final class LocketWidgetFrames {
    private static final int MAX_PNG_BYTES = 8 * 1024 * 1024;
    private static final int MAX_SIDE = 1024;
    private static final long CACHE_BYTES = 8L * 1024 * 1024;
    private static final Map<String, Bitmap> CACHE = new LinkedHashMap<>(8, .75f, true);

    private LocketWidgetFrames() {}

    static int[] boundIds(Context ctx) {
        TreeSet<Integer> all = new TreeSet<>();
        AppWidgetManager manager = AppWidgetManager.getInstance(ctx);
        if (manager == null) return new int[0];
        for (AppWidgetProviderInfo provider : manager.getInstalledProviders()) {
            if (!ctx.getPackageName().equals(provider.provider.getPackageName())) continue;
            for (int id : manager.getAppWidgetIds(provider.provider)) if (id > 0) all.add(id);
        }
        int[] ids = new int[all.size()];
        int index = 0;
        for (int id : all) ids[index++] = id;
        return ids;
    }

    static boolean isBound(Context ctx, int id) {
        return java.util.Arrays.binarySearch(boundIds(ctx), id) >= 0;
    }

    private static File file(Context ctx, int id) {
        if (id <= 0) throw new IllegalArgumentException("Invalid widget ID");
        return new File(ctx.getNoBackupFilesDir(), "locket-widget-frame-" + id + ".png");
    }

    static Bitmap decodeFrame(InputStream source) throws IOException {
        if (source == null) throw new IOException("Missing PNG data");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] data = new byte[8192];
        int count;
        while ((count = source.read(data)) != -1) {
            if (count == 0 || Thread.currentThread().isInterrupted() || output.size() + count > MAX_PNG_BYTES) {
                throw new IOException("PNG import interrupted or too large");
            }
            output.write(data, 0, count);
        }
        byte[] bytes = output.toByteArray();
        byte[] signature = {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};
        if (bytes.length < signature.length) throw new IOException("Invalid PNG");
        for (int i = 0; i < signature.length; ++i) {
            if (signature[i] != bytes[i]) throw new IOException("Invalid PNG signature");
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        int side = Math.max(options.outWidth, options.outHeight);
        if (Math.min(options.outWidth, options.outHeight) < 4 || side > 8192
                || !"image/png".equals(options.outMimeType)) throw new IOException("Unsupported PNG dimensions");
        options.inSampleSize = 1;
        while (side > MAX_SIDE * options.inSampleSize) options.inSampleSize *= 2;
        options.inJustDecodeBounds = false;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap frame = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        if (frame == null || !hasOpening(frame)) throw new IOException("PNG needs a transparent center");
        return frame;
    }

    private static boolean hasOpening(Bitmap frame) {
        int w = frame.getWidth(), h = frame.getHeight();
        if (!frame.hasAlpha() || w < 4 || h < 4) return false;
        for (int y : new int[]{h / 3, h / 2, 2 * h / 3}) {
            for (int x : new int[]{w / 3, w / 2, 2 * w / 3}) {
                if (android.graphics.Color.alpha(frame.getPixel(x, y)) > 32) return false;
            }
        }
        for (int x = 0; x < w; x++) {
            if (visible(frame, x, 0) || visible(frame, x, h - 1)) return true;
        }
        for (int y = 1; y < h - 1; y++) {
            if (visible(frame, 0, y) || visible(frame, w - 1, y)) return true;
        }
        int[] row = new int[w];
        for (int y = 0; y < h; y++) {
            frame.getPixels(row, 0, w, 0, y, w, 1);
            for (int pixel : row) if (android.graphics.Color.alpha(pixel) >= 64) return true;
        }
        return false;
    }

    private static boolean visible(Bitmap frame, int x, int y) {
        return android.graphics.Color.alpha(frame.getPixel(x, y)) >= 64;
    }

    static synchronized void store(Context ctx, int id, Bitmap frame, java.util.function.BooleanSupplier canCommit)
            throws IOException {
        File target = file(ctx, id);
        AtomicFile atomic = new AtomicFile(target);
        FileOutputStream output = atomic.startWrite();
        try {
            if (!frame.compress(Bitmap.CompressFormat.PNG, 100, output)) throw new IOException("PNG write failed");
            if (!canCommit.getAsBoolean()) throw new IOException("Widget frame import canceled");
            atomic.finishWrite(output);
        } catch (IOException | RuntimeException | OutOfMemoryError failure) {
            atomic.failWrite(output);
            throw failure;
        }
        remember(target, frame);
    }

    static synchronized boolean remove(Context ctx, int id) {
        File target = file(ctx, id);
        new AtomicFile(target).delete();
        CACHE.remove(target.getAbsolutePath());
        return !target.exists();
    }

    static synchronized Bitmap read(Context ctx, int id) {
        if (ctx == null || id <= 0) return null;
        File target = file(ctx, id);
        String key = target.getAbsolutePath();
        if (CACHE.containsKey(key)) return CACHE.get(key);
        Bitmap frame = null;
        try (InputStream in = new AtomicFile(target).openRead()) {
            frame = BitmapFactory.decodeStream(in);
        } catch (IOException | RuntimeException | OutOfMemoryError ignored) {
            // A missing or unreadable local frame must not interrupt widget updates.
        }
        remember(target, frame);
        return frame;
    }

    private static void remember(File target, Bitmap frame) {
        CACHE.put(target.getAbsolutePath(), frame);
        long bytes = 0;
        for (Bitmap entry : CACHE.values()) if (entry != null) bytes += entry.getAllocationByteCount();
        while (CACHE.size() > 8 || bytes > CACHE_BYTES) {
            Bitmap oldest = CACHE.remove(CACHE.keySet().iterator().next());
            if (oldest != null) bytes -= oldest.getAllocationByteCount();
        }
    }
}
