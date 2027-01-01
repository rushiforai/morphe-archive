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

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Saves files to the Downloads folder of the device, which needs no storage permission.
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
        try {
            return saveStream(context, directoryName, fileName, mimeType,
                    out -> out.write(content.getBytes(StandardCharsets.UTF_8)), null);
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not save file", ex);
            return null;
        }
    }

    public interface Writer {
        void write(OutputStream stream) throws Exception;
    }

    interface Pending {
        OutputStream open() throws IOException;
        int publish();
        void delete();

        default void discard() {
            try {
                delete();
            } catch (RuntimeException ex) {
                Logger.printDebug(() -> "Could not remove incomplete download", ex);
            }
        }
    }

    /** A failed or cancelled writer must never publish a partial download. */
    public static String saveStream(Context context, String directoryName, String fileName, String mimeType,
                                    Writer writer, @Nullable ExportGuard guard) throws Exception {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) throw new IOException("Downloads unavailable");

        ContentResolver resolver = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
        values.put(MediaStore.Downloads.MIME_TYPE, mimeType);
        values.put(MediaStore.Downloads.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS + "/" + directoryName);
        values.put(MediaStore.Downloads.IS_PENDING, 1);

        Uri insertUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (insertUri == null) throw new IOException("Could not create download");

        writePending(new Pending() {
            @Override
            public OutputStream open() throws IOException {
                return resolver.openOutputStream(insertUri);
            }

            @Override
            public int publish() {
                values.clear();
                values.put(MediaStore.Downloads.IS_PENDING, 0);
                return resolver.update(insertUri, values, null, null);
            }

            @Override
            public void delete() {
                resolver.delete(insertUri, null, null);
            }
        }, writer, guard);
        return Environment.DIRECTORY_DOWNLOADS + "/" + directoryName + "/" + fileName;
    }

    static void writePending(Pending pending, Writer writer, @Nullable ExportGuard guard) throws Exception {
        boolean handedOff = false;
        try {
            try (OutputStream out = pending.open()) {
                if (out == null) throw new IOException("Could not open download");
                writer.write(out);
            }
            // Closing the provider stream may block. Authorization during the last write is not sufficient.
            if (guard != null) guard.check();
            if (pending.publish() != 1) throw new IOException("Could not publish download");
            // Recheck after the provider call and hand this exact URI to the still-cancellable job.
            if (guard != null) guard.retain(pending::discard);
            handedOff = true;
        } finally {
            if (!handedOff) pending.discard();
        }
    }
}
