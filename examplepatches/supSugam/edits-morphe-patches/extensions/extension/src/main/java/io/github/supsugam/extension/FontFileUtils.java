package io.github.supsugam.extension;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Handles reading raw font bytes and writing exported font files to Downloads. */
final class FontFileUtils {
    private static final String EXPORT_SUBDIR = "Edits Fonts";
    private static final int BUFFER_SIZE = 8192;

    static final class FontData {
        final byte[] bytes;
        final String baseName;
        final String extension;
        final String mimeType;
        final String formatLabel;

        FontData(byte[] bytes, String baseName, String extension, String mimeType, String formatLabel) {
            this.bytes = bytes;
            this.baseName = baseName;
            this.extension = extension;
            this.mimeType = mimeType;
            this.formatLabel = formatLabel;
        }

        String fileName() {
            return baseName + "." + extension;
        }
    }

    private FontFileUtils() {
    }

    static byte[] readFileBytes(File file) throws IOException {
        try (InputStream in = new FileInputStream(file)) {
            return readStreamBytes(in);
        }
    }

    static byte[] readStreamBytes(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[BUFFER_SIZE];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    static Uri saveToDownloads(Context context, FontData font) throws IOException {
        if (Build.VERSION.SDK_INT >= 29) {
            return saveViaMediaStore(context, font);
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), EXPORT_SUBDIR);
        if (!dir.exists() && !dir.mkdirs()) {
            dir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), EXPORT_SUBDIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
        }
        File target = new File(dir, font.fileName());
        try (FileOutputStream out = new FileOutputStream(target)) {
            out.write(font.bytes);
        }
        return Uri.fromFile(target);
    }

    private static Uri saveViaMediaStore(Context context, FontData font) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, font.fileName());
        values.put(MediaStore.MediaColumns.MIME_TYPE, font.mimeType);
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + EXPORT_SUBDIR);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);

        Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (uri == null) {
            throw new IOException("MediaStore rejected download entry");
        }
        try (OutputStream out = resolver.openOutputStream(uri)) {
            if (out == null) {
                throw new IOException("Unable to open MediaStore output stream");
            }
            out.write(font.bytes);
        } catch (IOException e) {
            resolver.delete(uri, null, null);
            throw e;
        }
        ContentValues ready = new ContentValues();
        ready.put(MediaStore.MediaColumns.IS_PENDING, 0);
        resolver.update(uri, ready, null, null);
        return uri;
    }
}
