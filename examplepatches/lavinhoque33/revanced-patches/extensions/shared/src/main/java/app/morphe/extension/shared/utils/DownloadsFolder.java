/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/2625
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.utils;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.annotation.Nullable;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Saves text files to the Downloads folder of the device, which needs no storage permission.
 */
public final class DownloadsFolder {

    private DownloadsFolder() {
    }

    /**
     * MediaStore.Downloads arrived in Android 10 and there is no legacy path here,
     * so saving is unavailable on older releases rather than failing at the field.
     */
    public static boolean isSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q;
    }

    public static String sanitizeFileName(String name) {
        return name.replaceAll("[\\\\/:*?\"<>|]", "_").replaceAll("\\s+", " ").trim();
    }

    /**
     * @param directoryName Folder in the Downloads folder.
     * @return The path to show to the user, or null if the file could not be saved.
     */
    @Nullable
    public static String save(Context context, String directoryName, String fileName,
                              String mimeType, String content) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return null;
        }

        ContentResolver resolver = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
        values.put(MediaStore.Downloads.MIME_TYPE, mimeType);
        values.put(MediaStore.Downloads.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS + "/" + directoryName);
        values.put(MediaStore.Downloads.IS_PENDING, 1);

        Uri insertUri;
        try {
            insertUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        } catch (Throwable ignored) {
            return null;
        }
        if (insertUri == null) {
            return null;
        }

        boolean written = false;
        try (OutputStream out = resolver.openOutputStream(insertUri)) {
            if (out == null) {
                resolver.delete(insertUri, null, null);
                return null;
            }
            out.write(content.getBytes(StandardCharsets.UTF_8));
            out.flush();
            written = true;
            return Environment.DIRECTORY_DOWNLOADS + "/" + directoryName + "/" + fileName;
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not save file", ex);
            try {
                resolver.delete(insertUri, null, null);
            } catch (Throwable ignored) {
            }
            return null;
        } finally {
            if (written) {
                try {
                    values.clear();
                    values.put(MediaStore.Downloads.IS_PENDING, 0);
                    resolver.update(insertUri, values, null, null);
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
