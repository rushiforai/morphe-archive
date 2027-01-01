/*
 * Copyright 2026 Save Instants contributors
 *
 * Replaces HushGram's PictureFetch with a small one: the vault's thumbnails and full-size view.
 */
package app.saveinstants.extension;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.ThumbnailUtils;
import android.provider.MediaStore;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;

final class PictureFetch {
    /** An Instant's picture is a few hundred KB. Anything past this isn't one. */
    static final int MAX_BYTES = 8 * 1024 * 1024;

    private PictureFetch() {
    }

    @Nullable
    @SuppressWarnings("deprecation")
    static Bitmap offline(File file, boolean video, int size) {
        try {
            if (video) return ThumbnailUtils.createVideoThumbnail(file.getPath(), MediaStore.Video.Thumbnails.MINI_KIND);
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize(bounds, size);
            return BitmapFactory.decodeFile(file.getPath(), options);
        } catch (RuntimeException failure) {
            Logger.printDebug(() -> "Couldn't preview an offline copy: " + failure);
            return null;
        }
    }

    /**
     * The picture at [url], decoded at no less than [size] pixels across where it's that big, or
     * null when it can't be fetched or read. Blocks on the network: call it on a worker thread.
     * Never throws.
     */
    @Nullable
    static Bitmap fetch(Context context, String url, int size) {
        HttpURLConnection connection = null;
        try {
            connection = MediaUrls.open(url);
            byte[] bytes = readAll(connection.getInputStream());
            if (bytes == null) return null;
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize(bounds, size);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        } catch (Throwable failure) {
            Logger.printDebug(() -> "A picture wasn't fetched: " + failure);
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static int sampleSize(BitmapFactory.Options bounds, int size) {
        int step = 1;
        int larger = Math.max(bounds.outWidth, bounds.outHeight);
        while (size > 0 && larger / step / 2 >= size) step *= 2;
        return step;
    }

    @Nullable
    private static byte[] readAll(InputStream in) throws java.io.IOException {
        try (InputStream stream = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[16 * 1024];
            int read;
            while ((read = stream.read(buffer)) > 0) {
                out.write(buffer, 0, read);
                if (out.size() > MAX_BYTES) return null;
            }
            return out.toByteArray();
        }
    }
}
