package fr.josselinonduty.snapchat.vault;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

import fr.josselinonduty.snapchat.tools.Net;

/** Saves a downloaded stream into Pictures|Movies|Music|Download/SnapVault through MediaStore. */
public final class VaultSaver {
    private VaultSaver() {}

    public static String kindForMime(String mime) {
        if (Net.isImage(mime)) return "image";
        if (Net.isVideo(mime)) return "video";
        if (Net.isAudio(mime)) return "audio";
        return "download";
    }

    /**
     * Streams up to maxBytes from in into MediaStore. Returns a short human description of where
     * it was saved, or throws on failure.
     */
    public static String save(Context context, InputStream in, String displayName, String mime, long maxBytes) throws Exception {
        String kind = kindForMime(mime);
        Context app = context.getApplicationContext();
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver resolver = app.getContentResolver();
            Uri collection;
            String relative;
            if ("image".equals(kind)) {
                collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                relative = Environment.DIRECTORY_PICTURES + "/SnapVault";
            } else if ("video".equals(kind)) {
                collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                relative = Environment.DIRECTORY_MOVIES + "/SnapVault";
            } else if ("audio".equals(kind)) {
                collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                relative = Environment.DIRECTORY_MUSIC + "/SnapVault";
            } else {
                collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
                relative = Environment.DIRECTORY_DOWNLOADS + "/SnapVault";
            }
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mime == null || mime.isEmpty() ? "application/octet-stream" : mime);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, relative);
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri item = resolver.insert(collection, values);
            if (item == null) throw new java.io.IOException("MediaStore insert failed");
            long total = 0;
            try (OutputStream out = resolver.openOutputStream(item)) {
                if (out == null) throw new java.io.IOException("Cannot open output");
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > maxBytes) throw new java.io.IOException("File exceeds size limit");
                    out.write(buf, 0, n);
                }
                out.flush();
            } catch (Exception e) {
                try {
                    resolver.delete(item, null, null);
                } catch (Throwable ignored) {
                }
                throw e;
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(item, done, null, null);
            return relative + "/" + displayName + " (" + humanSize(total) + ")";
        } else {
            File base = Environment.getExternalStoragePublicDirectory(
                    "image".equals(kind) ? Environment.DIRECTORY_PICTURES
                            : "video".equals(kind) ? Environment.DIRECTORY_MOVIES
                            : "audio".equals(kind) ? Environment.DIRECTORY_MUSIC : Environment.DIRECTORY_DOWNLOADS);
            File dir = new File(base, "SnapVault");
            if (!dir.exists() && !dir.mkdirs()) throw new java.io.IOException("Cannot create SnapVault directory");
            File target = new File(dir, displayName);
            long total = 0;
            try (OutputStream out = new FileOutputStream(target)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > maxBytes) throw new java.io.IOException("File exceeds size limit");
                    out.write(buf, 0, n);
                }
            }
            android.media.MediaScannerConnection.scanFile(app, new String[]{target.getAbsolutePath()}, new String[]{mime}, null);
            return "SnapVault/" + displayName + " (" + humanSize(total) + ")";
        }
    }

    public static String humanSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.1f MB", bytes / 1048576.0);
    }

    public static String cleanFilename(String name) {
        if (name == null) return "download";
        String s = name.replaceAll("[\\\\/:*?\"<>|\\x00-\\x1f]", "_").trim();
        if (s.isEmpty()) s = "download";
        if (s.length() > 90) s = s.substring(0, 90);
        return s;
    }
}
