package me.toidicakhia.extension.locket.share;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Watermark-free full-quality media downloader for Locket photos (.jpg) and
 * videos (.mp4), saving directly to DCIM/Locket or Movies/Locket via MediaStore.
 */
@SuppressWarnings("unused")
public final class LocketMediaDownloader {
    private static final String TAG = "LocketMediaDownloader";

    private LocketMediaDownloader() {
    }

    public static boolean saveFileDirect(Context context, File source, boolean isVideo) {
        if (context == null || source == null || !source.exists()
                || !LocketSettings.isWatermarkFreeDownloadActive()) {
            return false;
        }
        try (InputStream in = new FileInputStream(source)) {
            return writeToMediaStore(context, in, isVideo);
        } catch (Throwable t) {
            LocketLogger.e(TAG, "Failed direct file save", t);
            return false;
        }
    }

    public static boolean downloadUrlDirect(Context context, String urlString, boolean isVideo) {
        if (context == null || urlString == null || urlString.isEmpty()
                || !LocketSettings.isWatermarkFreeDownloadActive()) {
            return false;
        }
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlString).openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            try (InputStream in = conn.getInputStream()) {
                return writeToMediaStore(context, in, isVideo);
            }
        } catch (Throwable t) {
            LocketLogger.e(TAG, "Failed direct URL download", t);
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static boolean writeToMediaStore(Context context, InputStream in, boolean isVideo)
            throws Exception {
        String ext = isVideo ? ".mp4" : ".jpg";
        String mime = isVideo ? "video/mp4" : "image/jpeg";
        String relDir = (isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_DCIM) + "/Locket";
        String filename = "Locket_" + System.currentTimeMillis() + ext;

        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
        values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, relDir);
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        }
        Uri collection = isVideo
                ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        Uri item = context.getContentResolver().insert(collection, values);
        if (item == null) {
            return false;
        }
        try (OutputStream out = context.getContentResolver().openOutputStream(item)) {
            if (out == null) return false;
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues done = new ContentValues();
            done.put(MediaStore.MediaColumns.IS_PENDING, 0);
            context.getContentResolver().update(item, done, null, null);
        }
        LocketLogger.d(TAG, "Saved watermark-free " + (isVideo ? "video" : "photo") + ": " + filename);
        return true;
    }
}
